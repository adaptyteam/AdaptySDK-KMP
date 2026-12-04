package com.adapty.kmp.internal.utils

import com.adapty.kmp.internal.logger
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.double
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.int
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.long
import kotlinx.serialization.json.longOrNull


internal fun getEmptyJsonObjectString(): String = "{}"

internal val jsonInstance = Json {
    encodeDefaults = true
    prettyPrint = true
    ignoreUnknownKeys = true
    explicitNulls = false
}

internal inline fun <reified T> String?.decodeJsonString(): T? {
    return try {
        val json = jsonInstance
        val jsonString = this ?: return null
        val jsonElement = json.parseToJsonElement(jsonString).jsonObject
        json.decodeFromJsonElement<T>(jsonElement)
    } catch (e: Exception) {
        logger.log("JsonUtils decodeJsonString error: $e")
        return null
    }
}

internal fun Map<String, Any?>?.toJsonObject(): JsonObject = buildJsonObject {
    if (this@toJsonObject == null) return@buildJsonObject
    for ((key, value) in this@toJsonObject) {
        put(key, value.toJsonElement())
    }
}

internal fun Any?.toJsonElement(): JsonElement = when (this) {
    null -> JsonNull
    is Boolean -> JsonPrimitive(this)
    is Number -> JsonPrimitive(this)
    is String -> JsonPrimitive(this)
    else -> JsonPrimitive(this.toString())
}

internal fun String.convertJsonToMapOfAny(): Map<String, Any> = runCatching {
    if (this.isEmpty()) return emptyMap()
    jsonInstance.parseToJsonElement(this).jsonObject.toMapOfAny()
}.getOrNull() ?: emptyMap()


internal fun JsonObject.toMapOfAny(): Map<String, Any> = this.mapValues { (_, value) ->
    when (value) {
        is JsonPrimitive -> value.toTypedValue() ?: value.content
        is JsonObject -> value.toMapOfAny()
        is JsonArray -> value.toListOfAny()
    }
}

private fun JsonArray.toListOfAny(): List<Any?> = map { element ->
    when (element) {
        is JsonPrimitive -> element.toTypedValue()
        is JsonObject -> element.toMapOfAny()
        is JsonArray -> element.toListOfAny()
    }
}

internal fun JsonObject.toMapOfAnyOrNull(): Map<String, Any?> = mapValues { (_, value) -> value.toAnyOrNull() }

private fun JsonElement.toAnyOrNull(): Any? = when (this) {
    is JsonPrimitive -> toTypedValue()
    is JsonObject -> toMapOfAnyOrNull()
    is JsonArray -> map { it.toAnyOrNull() }
}

/** A string, boolean, `Int`, `Long` or `Double`, or `null` for a JSON null. */
private fun JsonPrimitive.toTypedValue(): Any? = when {
    this is JsonNull -> null
    isString -> content
    booleanOrNull != null -> boolean
    intOrNull != null -> int
    longOrNull != null -> long
    doubleOrNull != null -> double
    else -> content
}

/** The string under [key] when this is an object holding one, e.g. a type discriminator. */
internal fun JsonElement.stringOrNull(key: String): String? =
    ((this as? JsonObject)?.get(key) as? JsonPrimitive)?.takeIf { it.isString }?.content

/** Encodes a JSON-like value; throws [IllegalArgumentException] for a value JSON can't hold. */
internal fun Any?.toJsonElementOrThrow(): JsonElement = when (this) {
    null -> JsonNull
    is Boolean -> JsonPrimitive(this)
    is String -> JsonPrimitive(this)
    is Double -> {
        require(isFinite()) { "$this is not a valid JSON number" }
        JsonPrimitive(this)
    }
    is Float -> {
        require(isFinite()) { "$this is not a valid JSON number" }
        JsonPrimitive(this)
    }
    is Number -> JsonPrimitive(this)
    is Map<*, *> -> JsonObject(entries.associate { (key, value) ->
        require(key is String) { "Map key $key is not a String" }
        key to value.toJsonElementOrThrow()
    })
    is Iterable<*> -> JsonArray(map { it.toJsonElementOrThrow() })
    is Array<*> -> JsonArray(map { it.toJsonElementOrThrow() })
    else -> throw IllegalArgumentException("${this::class.simpleName} is not a JSON value")
}
