package com.tracker.features.backup.domain

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.intOrNull

object BackupParser {
    private val RECOGNIZED_DATA_KEYS = setOf(
        "dailyTasks",
        "monthlyTasks",
        "milestones",
        "groceries",
        "birthdays",
        "settings"
    )

    private val KNOWN_TOP_LEVEL_KEYS = RECOGNIZED_DATA_KEYS + setOf(
        "schemaVersion",
        "exportedAtIso"
    )

    fun parse(rawJson: String): BackupParseResult {
        val root = parseRootObject(rawJson)
            ?: return BackupParseResult.InvalidFile("This file is not valid JSON.")

        if (root.keys.none { it in RECOGNIZED_DATA_KEYS }) {
            return BackupParseResult.InvalidFile("This file does not look like a My Stuff backup.")
        }

        val warnings = mutableListOf<String>()
        var droppedItemsCount = 0

        checkSchemaVersion(root, warnings)
        checkUnknownSections(root, warnings)

        val dailyResult = parseSection(root, "dailyTasks", warnings, BackupSectionParsers::parseDailyTask)
        val monthlyResult = parseSection(root, "monthlyTasks", warnings, BackupSectionParsers::parseMonthlyTask)
        val milestonesResult = parseSection(root, "milestones", warnings, BackupSectionParsers::parseMilestone)
        val groceriesResult = parseSection(root, "groceries", warnings, BackupSectionParsers::parseGrocery)
        val birthdaysResult = parseSection(root, "birthdays", warnings, BackupSectionParsers::parseBirthday)

        droppedItemsCount += dailyResult.dropped +
            monthlyResult.dropped +
            milestonesResult.dropped +
            groceriesResult.dropped +
            birthdaysResult.dropped

        val appearance = parseSettingsSection(root["settings"], warnings)

        val snapshot = BackupSnapshot(
            dailyTasks = dailyResult.items,
            monthlyTasks = monthlyResult.items,
            milestones = milestonesResult.items,
            groceries = groceriesResult.items,
            birthdays = birthdaysResult.items,
            appearance = appearance
        )

        return BackupParseResult.Parsed(
            snapshot = snapshot,
            warnings = warnings,
            droppedItemsCount = droppedItemsCount
        )
    }

    private fun parseRootObject(rawJson: String): JsonObject? {
        val element = runCatching { Json.parseToJsonElement(rawJson) }.getOrNull() ?: return null
        return element as? JsonObject
    }

    private fun checkSchemaVersion(root: JsonObject, warnings: MutableList<String>) {
        val versionPrimitive = root["schemaVersion"] as? JsonPrimitive
        val version = versionPrimitive?.takeIf { !it.isString }?.intOrNull
        when {
            version == null ->
                warnings += "Backup is missing schemaVersion; attempting best-effort restore."
            version > BackupSerializer.CURRENT_SCHEMA_VERSION ->
                warnings += "Backup is from a newer version (v$version); unrecognized fields were skipped."
            version < 1 ->
                warnings += "Backup has an unrecognized schema version (v$version); attempting best-effort restore."
        }
    }

    private fun checkUnknownSections(root: JsonObject, warnings: MutableList<String>) {
        root.keys
            .filter { it !in KNOWN_TOP_LEVEL_KEYS }
            .forEach { key -> warnings += "Ignored unrecognized section: $key" }
    }

    private fun <T> parseSection(
        root: JsonObject,
        sectionName: String,
        warnings: MutableList<String>,
        itemParser: (JsonObject, Int) -> T?
    ): SectionParseResult<T> {
        val element = root[sectionName]
        if (element == null || element is JsonNull) {
            return SectionParseResult(emptyList(), 0)
        }
        val array = element as? JsonArray
        if (array == null) {
            warnings += "Skipped malformed section: $sectionName"
            return SectionParseResult(emptyList(), 0)
        }

        val items = mutableListOf<T>()
        var dropped = 0
        array.forEachIndexed { index, itemElement ->
            val obj = itemElement as? JsonObject
            val parsed = if (obj != null) itemParser(obj, index) else null
            if (parsed != null) {
                items += parsed
            } else {
                dropped++
            }
        }

        if (dropped > 0) {
            val noun = if (dropped == 1) "item" else "items"
            warnings += "Skipped $dropped incompatible $noun in $sectionName"
        }

        return SectionParseResult(items, dropped)
    }

    private fun parseSettingsSection(
        element: JsonElement?,
        warnings: MutableList<String>
    ): BackupAppearance? {
        if (element == null || element is JsonNull) return null
        val obj = element as? JsonObject
        if (obj == null) {
            warnings += "Skipped malformed section: settings"
            return null
        }
        return BackupSectionParsers.parseAppearance(obj, warnings)
    }

    private data class SectionParseResult<T>(
        val items: List<T>,
        val dropped: Int
    )
}
