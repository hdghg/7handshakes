package io.github.hdghg.sevenhandshakes.data.source.gratitude

/** Stars one contact got in reviews written to it ([received]) and gave in reviews it wrote ([given]). */
data class StarTotals(
    val received: Int,
    val given: Int,
)
