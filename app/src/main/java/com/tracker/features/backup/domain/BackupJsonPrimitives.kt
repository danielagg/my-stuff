package com.tracker.features.backup.domain

import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.longOrNull
import java.time.LocalDate

internal data class OptionalDate(val value: LocalDate?)

internal fun JsonObject.optionalLocalDate(key: String): OptionalDate? {
    val el = this[key]
    if (el == null || el is JsonNull) return OptionalDate(null)
    val str = (el as? JsonPrimitive)?.takeIf { it.isString }?.content ?: return null
    val parsed = runCatching { LocalDate.parse(str) }.getOrNull() ?: return null
    return OptionalDate(parsed)
}

internal fun JsonObject.requiredNonBlankString(key: String): String? =
    optionalString(key)?.trim()?.takeIf { it.isNotEmpty() }

internal fun JsonObject.optionalNonBlankString(key: String): String? =
    optionalString(key)?.trim()?.takeIf { it.isNotEmpty() }

internal fun JsonObject.optionalString(key: String): String? =
    (this[key] as? JsonPrimitive)?.takeIf { it.isString }?.content

internal fun JsonObject.requiredInt(key: String): Int? =
    (this[key] as? JsonPrimitive)?.takeIf { !it.isString }?.intOrNull

internal fun JsonObject.optionalInt(key: String): Int? = requiredInt(key)

internal fun JsonObject.optionalLong(key: String): Long? =
    (this[key] as? JsonPrimitive)?.takeIf { !it.isString }?.longOrNull

internal fun JsonObject.optionalBoolean(key: String): Boolean? =
    (this[key] as? JsonPrimitive)?.takeIf { !it.isString }?.booleanOrNull
