package com.example.campusassist.util

/** Returns a new set with [item] added if absent, or removed if present. */
fun Set<String>.toggle(item: String): Set<String> = if (item in this) this - item else this + item
