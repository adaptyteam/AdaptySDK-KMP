import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * cross_platform.yaml (converted to JSON at build time) and the files of contract/, with a
 * validator for the JSON-Schema keywords the yaml uses. A keyword or keyword value it does not
 * support, or a $ref that does not resolve, fails ContractTest instead of being skipped.
 */
internal object Contract {

    val schema: JsonObject = Json.parseToJsonElement(contractSchemaJson).jsonObject

    const val KNOWN_VIOLATIONS = "baseline/known_violations.txt"
    const val UNCOVERED = "baseline/uncovered.txt"
    const val SOURCE = "CONTRACT_SOURCE"

    private val annotations = setOf(
        "description", "title", "default", "format", "example", "examples", "contentEncoding", "deprecated", "\$comment",
    )
    private val types = setOf("object", "array", "string", "boolean", "null", "number", "integer")

    fun lines(file: String): Set<String> = contractFiles.getValue(file).lines()
        .map { it.trim() }
        .filter { it.isNotBlank() && !it.startsWith("#") }
        .toSet()

    /** Methods of $requests (by their method const) and ids of $events (by their id const). */
    val methods: List<String> = schema.section("\$requests")
        .filterKeys { it.endsWith(".Request") }
        .values.mapNotNull { it.constOf("method") }
    val events: List<String> = schema.section("\$events").values.mapNotNull { it.constOf("id") }

    fun pointer(kind: String, name: String): String? = when (kind) {
        "requests" -> requestKey(name)?.let { "#/\$requests/$it" }
        "responses" -> requestKey(name)?.let { "#/\$requests/${it.removeSuffix(".Request")}.Response" }
        "events" -> schema.section("\$events").entries.firstOrNull { it.value.constOf("id") == name }
            ?.let { "#/\$events/${it.key}" }
        else -> null
    }

    /** "<what>: <json path>: <message>" for every violation of the schema at [pointer]. */
    fun validate(what: String, pointer: String, value: JsonElement): List<String> =
        mutableListOf<String>().also { check(resolve(pointer), value, "$", it) }.map { "$what: $it" }

    /** Fails the calling test when KMP sends a request that breaks cross_platform.yaml. */
    fun checkSentRequest(method: String, data: String) {
        val what = "requests/$method"
        val request = withMethod(Json.parseToJsonElement(data).jsonObject, method)
        val pointer = pointer("requests", method)
        val violations = pointer?.let { validate(what, it, request) } ?: listOf("$what: no requests schema in cross_platform.yaml")
        if (violations.isNotEmpty()) throw AssertionError("KMP sent a request that breaks cross_platform.yaml:\n${violations.joinToString("\n")}")
    }

    /** A request payload as cross_platform.yaml describes it: KMP passes the method beside the payload, not in it. */
    fun withMethod(payload: JsonObject, method: String): JsonObject = JsonObject(payload + ("method" to JsonPrimitive(method)))

    /** Places where cross_platform.yaml uses a keyword or keyword value this validator does not support, or a $ref that does not resolve. */
    fun schemaProblems(): List<String> {
        val found = mutableListOf<String>()
        fun walk(node: JsonElement, at: String) {
            if (node !is JsonObject) {
                if ((node as? JsonPrimitive)?.booleanOrNull == null) found += "$at: a schema must be an object or a boolean"
                return
            }
            node.forEach { (keyword, value) ->
                val supported: Boolean? = when (keyword) {
                    "properties" -> (value is JsonObject).also { if (it) value.jsonObject.forEach { (name, sub) -> walk(sub, "$at/properties/$name") } }
                    "items", "additionalProperties", "propertyNames" -> true.also { walk(value, "$at/$keyword") }
                    "oneOf", "anyOf" -> (value is JsonArray).also { if (it) value.jsonArray.forEachIndexed { i, sub -> walk(sub, "$at/$keyword/$i") } }
                    "type" -> value is JsonPrimitive && value.isString && value.content in types
                    "required" -> value is JsonArray && value.all { it is JsonPrimitive && it.isString }
                    "enum" -> value is JsonArray
                    "nullable" -> value is JsonPrimitive && value.booleanOrNull != null
                    "minimum" -> value.isNumber()
                    "pattern" -> value is JsonPrimitive && value.isString && runCatching { regex(value.content) }.isSuccess
                    "\$ref" -> value is JsonPrimitive && value.isString && runCatching { resolve(value.content) }.isSuccess
                    in annotations, "const" -> true
                    else -> null
                }
                when (supported) {
                    null -> found += "$at: unsupported keyword $keyword"
                    false -> found += "$at/$keyword: unsupported value $value"
                    true -> Unit
                }
            }
        }
        schema.filterValues { it is JsonObject }.forEach { (section, entries) ->
            entries.jsonObject.forEach { (name, sub) -> walk(sub, "#/$section/$name") }
        }
        return found
    }

    private fun requestKey(method: String): String? = schema.section("\$requests").entries
        .firstOrNull { it.key.endsWith(".Request") && it.value.constOf("method") == method }?.key

    private fun JsonObject.section(name: String): JsonObject = getValue(name).jsonObject

    private fun JsonElement.constOf(property: String): String? =
        (this as? JsonObject)?.get("properties")?.jsonObject?.get(property)?.jsonObject?.get("const")?.jsonPrimitive?.content

    private fun resolve(ref: String): JsonElement {
        require(ref.startsWith("#/")) { "Only local refs are supported: $ref" }
        return ref.removePrefix("#/").split("/").fold(schema as JsonElement) { node, token ->
            node.jsonObject[token.replace("~1", "/").replace("~0", "~")] ?: error("Unresolvable ref $ref")
        }
    }

    private fun check(schema: JsonElement, value: JsonElement, path: String, errors: MutableList<String>) {
        if (schema !is JsonObject) {
            if (schema.jsonPrimitive.booleanOrNull == false) errors += "$path: not allowed"
            return
        }
        if (value is JsonNull && schema["nullable"]?.jsonPrimitive?.booleanOrNull == true) return
        schema["type"]?.jsonPrimitive?.content?.let { type ->
            if (!value.hasType(type)) {
                errors += "$path: ${value.typeName()} found, $type expected"
                return
            }
        }
        schema["\$ref"]?.let { check(resolve(it.jsonPrimitive.content), value, path, errors) }
        schema["const"]?.let { if (!it.sameAs(value)) errors += "$path: must be $it, found $value" }
        schema["enum"]?.let { options -> if (options.jsonArray.none { it.sameAs(value) }) errors += "$path: $value is not one of $options" }
        if (value is JsonPrimitive && value.isString) {
            schema["pattern"]?.jsonPrimitive?.content?.let {
                if (!regex(it).containsMatchIn(value.content)) errors += "$path: \"${value.content}\" does not match $it"
            }
        }
        if (value.isNumber()) {
            schema["minimum"]?.let {
                if (value.jsonPrimitive.doubleOrNull!! < it.jsonPrimitive.doubleOrNull!!) errors += "$path: $value is below the minimum $it"
            }
        }
        if (value is JsonObject) {
            schema["required"]?.jsonArray?.forEach {
                if (it.jsonPrimitive.content !in value) errors += "$path: required property '${it.jsonPrimitive.content}' missing"
            }
            val properties = schema["properties"]?.jsonObject
            val additional = schema["additionalProperties"]
            value.forEach { (key, child) ->
                (properties?.get(key) ?: additional)?.let { check(it, child, "$path.$key", errors) }
            }
            schema["propertyNames"]?.let { names -> value.keys.forEach { check(names, JsonPrimitive(it), "$path.$it", errors) } }
        }
        if (value is JsonArray) {
            schema["items"]?.let { item -> value.forEachIndexed { i, child -> check(item, child, "$path[$i]", errors) } }
        }
        schema["oneOf"]?.let { checkBranches("oneOf", it.jsonArray, value, path, errors) }
        schema["anyOf"]?.let { checkBranches("anyOf", it.jsonArray, value, path, errors) }
    }

    private fun checkBranches(keyword: String, branches: JsonArray, value: JsonElement, path: String, errors: MutableList<String>) {
        val results = branches.map { branch -> mutableListOf<String>().also { check(branch, value, path, it) } }
        val matching = results.count { it.isEmpty() }
        when {
            matching == 1 || (keyword == "anyOf" && matching > 1) -> Unit
            matching > 1 -> errors += "$path: matches $matching $keyword branches, expected exactly one"
            else -> {
                errors += "$path: matches none of the ${branches.size} $keyword branches"
                results.forEachIndexed { i, branchErrors -> errors += branchErrors.map { "$keyword[$i] $it" } }
            }
        }
    }

    /** The yaml's pattern as an ECMA-262 regex: an unescaped `$` outside a class is the end of input, as on JS (on the JVM it also matches before a final newline). */
    private fun regex(pattern: String): Regex {
        val out = StringBuilder()
        var escaped = false
        var inClass = false
        pattern.forEach { c ->
            when {
                escaped -> out.append(c).also { escaped = false }
                c == '\\' -> out.append(c).also { escaped = true }
                c == '[' -> out.append(c).also { inClass = true }
                c == ']' -> out.append(c).also { inClass = false }
                c == '$' && !inClass -> out.append("(?![\\s\\S])")
                else -> out.append(c)
            }
        }
        return Regex(out.toString())
    }

    private fun JsonElement.isNumber() =
        this is JsonPrimitive && this !is JsonNull && !isString && booleanOrNull == null && doubleOrNull != null

    private fun JsonElement.hasType(type: String): Boolean = when (type) {
        "object" -> this is JsonObject
        "array" -> this is JsonArray
        "string" -> this is JsonPrimitive && isString
        "boolean" -> this is JsonPrimitive && !isString && booleanOrNull != null
        "null" -> this is JsonNull
        "number" -> isNumber()
        "integer" -> isNumber() && jsonPrimitive.doubleOrNull!!.let { it == kotlin.math.floor(it) && !it.isInfinite() }
        else -> error("Unknown type '$type' in cross_platform.yaml")
    }

    private fun JsonElement.typeName(): String = listOf("null", "boolean", "integer", "number", "string", "array", "object")
        .first { hasType(it) }

    private fun JsonElement.sameAs(other: JsonElement): Boolean =
        if (isNumber() && other.isNumber()) jsonPrimitive.doubleOrNull == other.jsonPrimitive.doubleOrNull else this == other
}
