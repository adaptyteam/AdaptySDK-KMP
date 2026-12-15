import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.fail

class ContractTest {

    private val fixtureKinds = listOf("requests/", "responses/", "events/")

    @Test
    fun `cross_platform yaml uses only what the validator supports and every ref resolves`() {
        assertEquals(emptyList(), Contract.schemaProblems(), "Fix the yaml or teach Contract.check these")
    }

    @Test
    fun `every contract fixture matches cross_platform yaml`() {
        val violations = contractFiles.filterKeys { path -> fixtureKinds.any { path.startsWith(it) } }
            .flatMap { (path, text) ->
                val parts = path.split("/")
                if (parts.size != 3 || !path.endsWith(".json")) return@flatMap listOf("$path: expected <kind>/<method or event id>/<case>.json")
                val (kind, name) = parts
                val payload = runCatching { Json.parseToJsonElement(text).jsonObject.getValue("payload") }
                    .getOrElse { return@flatMap listOf("$path: not a JSON object with a payload: $it") }
                    .let { if (kind == "requests") Contract.withMethod(it.jsonObject, name) else it }
                Contract.pointer(kind, name)?.let { Contract.validate(path, it, payload) }
                    ?: listOf("$path: no $kind schema for '$name' in cross_platform.yaml")
            }
            .toSet()
        val known = Contract.lines(Contract.KNOWN_VIOLATIONS)
        assertBaseline(Contract.KNOWN_VIOLATIONS, violations, known)
    }

    @Test
    fun `every method and event of cross_platform yaml has a fixture or is listed as uncovered`() {
        val all = Contract.methods.map { "responses/$it" } + Contract.events.map { "events/$it" }
        val covered = contractFiles.keys.map { it.substringBeforeLast("/") }.toSet()
        assertBaseline(Contract.UNCOVERED, all.filterNot { it in covered }.toSet(), Contract.lines(Contract.UNCOVERED))
    }

    @Test
    fun `cross_platform yaml is the version the contract was last reviewed against`() {
        val recorded = Json.parseToJsonElement(contractFiles.getValue(Contract.SOURCE)).jsonObject
            .getValue("schema_sha256").jsonPrimitive.content
        if (recorded != contractSchemaSha256) fail(
            "cross_platform.yaml changed since contract/${Contract.SOURCE} was recorded. Before updating it, review against " +
                "the new yaml: the fixtures under contract/, every line of contract/${Contract.KNOWN_VIOLATIONS} and " +
                "contract/${Contract.UNCOVERED}, and the KMP request and response DTOs of the changed methods and events. " +
                "Then set schema_sha256 to the output of `shasum -a 256 cross_platform.yaml`."
        )
    }

    private fun assertBaseline(file: String, actual: Set<String>, expected: Set<String>) {
        val problems = (actual - expected).map { "new, fix it or add it to contract/$file: $it" } +
            (expected - actual).map { "no longer seen, remove it from contract/$file: $it" }
        if (problems.isNotEmpty()) fail(problems.joinToString("\n"))
    }
}
