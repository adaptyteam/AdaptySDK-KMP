// Checks contract/ and the KMP SDK against cross_platform.yaml. Run the Gradle tests first: they log the requests KMP sends.
//   ./gradlew :adapty:testDebugUnitTest :adapty:jvmTest && npm ci --prefix contract && npm run check --prefix contract
import { createHash } from 'node:crypto'
import { existsSync, readFileSync, readdirSync } from 'node:fs'
import { dirname, join } from 'node:path'
import { fileURLToPath } from 'node:url'
import Ajv from 'ajv/dist/2020.js'
import { parse } from 'yaml'

const contract = dirname(fileURLToPath(import.meta.url))
const root = dirname(contract)
const read = (...path) => readFileSync(join(...path), 'utf8')
const files = (dir, extension) =>
  existsSync(dir) ? readdirSync(dir, { recursive: true }).filter(f => f.endsWith(extension)).map(f => f.replaceAll('\\', '/')).sort() : []
const problems = []
const failOnProblems = () => {
  if (problems.length === 0) return
  console.error([...new Set(problems)].join('\n'))
  process.exit(1)
}

const yaml = read(root, 'cross_platform.yaml')
// ajv rejects `nullable` next to a $ref; `nullable: false` is the default, so it can go.
const schema = parse(yaml, (key, value) => (key === 'nullable' && value === false ? undefined : value))
const ajv = new Ajv({ allErrors: true, strictTypes: false, validateFormats: false })
const sections = Object.keys(schema).filter(key => typeof schema[key] === 'object')
ajv.addVocabulary(['example', ...sections.filter(section => section !== '$defs')])
ajv.addSchema(schema)

const validators = {}
for (const section of sections) {
  for (const [name, entry] of Object.entries(schema[section])) {
    try {
      if (!ajv.validateSchema(entry)) problems.push(`cross_platform.yaml: ${name}: ${ajv.errorsText()}`)
      const validate = ajv.compile({ $ref: `${schema.$id}#/${section}/${name}` })
      if (section === '$events') validators[`events/${entry.properties.id.const}`] = validate
      if (section === '$requests' && name.endsWith('.Request')) validators[`requests/${entry.properties.method.const}`] = validate
      if (section === '$requests' && name.endsWith('.Response')) {
        const method = schema.$requests[name.replace(/Response$/, 'Request')].properties.method.const
        validators[`responses/${method}`] = validate
      }
    } catch (error) {
      problems.push(`cross_platform.yaml: ${name}: ${error.message}`)
    }
  }
}
failOnProblems()

function violations(what, id, payload) {
  const validate = validators[id]
  if (!validate) return [`${what}: '${id}' is not in cross_platform.yaml`]
  return validate(payload) ? [] : validate.errors.map(e => `${what}: ${e.instancePath || '/'} ${e.message}`)
}

// Known problems live in contract/baseline/*.txt. A new one fails, and so does a line that no longer applies.
function compareWithBaseline(name, actual) {
  const listed = new Set(read(contract, 'baseline', name).split('\n').map(l => l.trim()).filter(l => l && !l.startsWith('#')))
  const found = new Set(actual)
  for (const line of found) if (!listed.has(line)) problems.push(`new, fix it or add it to contract/baseline/${name}: ${line}`)
  for (const line of listed) if (!found.has(line)) problems.push(`no longer seen, remove it from contract/baseline/${name}: ${line}`)
}

// Property names and enum values of the yaml.
const names = new Set()
;(function collect(node) {
  if (node === null || typeof node !== 'object') return
  if (node.properties) Object.keys(node.properties).forEach(name => names.add(name))
  for (const value of [node.const, ...(Array.isArray(node.enum) ? node.enum : [])]) if (typeof value === 'string') names.add(value)
  Object.values(node).forEach(collect)
})(schema)

// 1. Fixtures match the yaml.
const covered = new Set()
const fixtureViolations = []
const fixtures = new Set()
for (const kind of ['requests', 'responses', 'events']) {
  for (const file of files(join(contract, kind), '.json')) {
    const path = `${kind}/${file}`
    const id = dirname(path)
    try {
      const { payload } = JSON.parse(read(contract, path))
      if (payload === undefined) throw new Error('no payload')
      covered.add(id)
      fixtures.add(JSON.stringify(payload))
      fixtureViolations.push(...violations(path, id, kind === 'requests' ? { ...payload, method: file.split('/')[0] } : payload))
    } catch (error) {
      problems.push(`${path}: ${error.message}`)
    }
  }
}
compareWithBaseline('known_violations.txt', fixtureViolations)

// 2. The requests the KMP tests send, and the responses and events they use, match the yaml. The tests log them. Some
// methods are sent on one platform only.
// Test data repeats the same objects a lot, so list positions and map keys are written as *. It also has explicit nulls
// where the native SDKs leave the field out.
const testDataViolations = []
const withoutNulls = (key, value) => (value === null ? undefined : value)
const shorten = line => line.replace(/ \/\S*/, path => path.replace(/[^/ ]+/g, part => (names.has(part) ? part : '*')))
for (const task of ['testDebugUnitTest', 'jvmTest']) {
  const results = join(root, 'adapty/build/test-results', task)
  const logged = files(results, '.xml').flatMap(f =>
    [...read(results, f).replaceAll(']]]]><![CDATA[>', ']]>').matchAll(/contract-(request|response|event) (\S+) (.*)/g)])
  for (const kind of ['request', 'response', 'event']) {
    if (!logged.some(([, k]) => k === kind)) problems.push(`no ${kind}s logged by :adapty:${task}, run it first`)
  }
  for (const [, kind, name, data] of logged) {
    const id = `${kind}s/${name}`
    const payload = JSON.parse(data)
    covered.add(id)
    if (kind === 'request') problems.push(...violations(`request sent by ${task}: ${name}`, id, { ...payload, method: name }))
    else if (!fixtures.has(JSON.stringify(payload))) {
      const testData = JSON.parse(data, withoutNulls)
      const found = violations(`${kind} in KMP tests: ${name}`, id, kind === 'event' ? { ...testData, id: name } : testData)
      testDataViolations.push(...found.map(shorten))
    }
  }
}
compareWithBaseline('test_data_violations.txt', testDataViolations)

// 3. Every request is sent by a test, and every response and event has a fixture or is used by a test.
compareWithBaseline('uncovered.txt', Object.keys(validators).filter(id => !covered.has(id)))

// 4. Every property, method, event and enum value of the yaml is named somewhere in the KMP sources.
const sources = join(root, 'adapty/src/commonMain')
const words = new Set(files(sources, '.kt').flatMap(f => read(sources, f).match(/\w+/g)))
compareWithBaseline('not_in_kmp.txt', [...names].filter(name => !name.match(/\w+/g).every(word => words.has(word))))

// 5. The yaml is the one contract/ was last reviewed against.
const source = JSON.parse(read(contract, 'CONTRACT_SOURCE'))
const sha256 = createHash('sha256').update(yaml).digest('hex')
if (sha256 !== source.schema_sha256 || !schema.$id.includes(`/${source.schema_version}/`)) {
  problems.push(
    'cross_platform.yaml changed since contract/CONTRACT_SOURCE was recorded. Review its diff against the KMP request and ' +
      'response classes, the fixtures and the baselines, then update CONTRACT_SOURCE (schema_sha256: shasum -a 256 cross_platform.yaml).',
  )
}

failOnProblems()
console.log(`cross_platform.yaml ${source.schema_version}: ${covered.size} of ${Object.keys(validators).length} requests, responses and events checked`)
