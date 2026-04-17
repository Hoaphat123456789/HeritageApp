package com.hh.app.libbase.common.extension

/**
 * Insert [item] into [this] list at every [interval] positions.
 * Example: [A, B, C, D, E] with interval=2 → [A, B, item, C, D, item, E]
 */
fun <T> MutableList<T>.insertAtInterval(item: T, interval: Int): MutableList<T> {
    val numInsertions = (size - 1) / interval
    for (i in 1..numInsertions) {
        add(i * interval + i - 1, item)
    }
    return this
}

fun <T> List<T>.safeGet(index: Int): T? = if (index in indices) this[index] else null

fun <T> List<T>.isNotNullOrEmpty(): Boolean = !isNullOrEmpty()
