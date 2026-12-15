package com.example.campusassist.util

/**
 * Extension function returning a new set with [item] added if absent, or removed if present (toggle operation).
 */
fun Set<String>.toggle(item: String): Set<String> = if (item in this) this - item else this + item
