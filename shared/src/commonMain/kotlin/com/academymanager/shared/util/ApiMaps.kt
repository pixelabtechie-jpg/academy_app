package com.academymanager.shared.util

/** Readers for the untyped maps OperationsRepository returns. Missing or mistyped values read as empty. */
internal fun Map<*, *>?.text(key: String): String = (this?.get(key) as? String).orEmpty().trim()

internal fun Map<*, *>?.number(key: String): Double? = (this?.get(key) as? Number)?.toDouble()

internal fun Map<*, *>?.amount(key: String): Double = number(key) ?: 0.0

internal fun Map<*, *>?.count(key: String): Int = number(key)?.toInt() ?: 0

internal fun Map<*, *>?.flag(key: String): Boolean = this?.get(key) as? Boolean ?: false

internal fun Map<*, *>?.child(key: String): Map<*, *>? = this?.get(key) as? Map<*, *>

internal fun Map<*, *>?.rows(key: String): List<Map<*, *>> =
    (this?.get(key) as? List<*>).orEmpty().filterIsInstance<Map<*, *>>()

internal fun Map<*, *>?.texts(key: String): List<String> =
    (this?.get(key) as? List<*>).orEmpty().filterIsInstance<String>().filter { it.isNotBlank() }

/** "SA" for "Sandesh A"; used where no photo is available. */
internal fun initialsOf(name: String): String =
    name.split(" ").mapNotNull { it.firstOrNull()?.uppercase() }.take(2).joinToString("")

/** "LEVEL_COMPLETION" -> "Level completion". */
internal fun prettyCode(code: String): String =
    code.lowercase().replace('_', ' ').replaceFirstChar { it.uppercase() }
