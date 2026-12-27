package app.mero.lock

/** The 24 accent colours offered in settings. Index 0 is Mero red, the app's own colour. */
object Palette {
    val colors: List<Int> = listOf(
        0xFFC8322A.toInt(), // Mero red
        0xFFE0533F.toInt(), // coral
        0xFFF07C33.toInt(), // orange
        0xFFF2A93B.toInt(), // amber
        0xFFE8C547.toInt(), // gold
        0xFFB7C93B.toInt(), // lime
        0xFF7FB93B.toInt(), // leaf
        0xFF3FA34D.toInt(), // green
        0xFF2E9E7E.toInt(), // jade
        0xFF1F9A9A.toInt(), // teal
        0xFF2196B5.toInt(), // cyan
        0xFF2F7FD1.toInt(), // blue
        0xFF3F5FD0.toInt(), // indigo
        0xFF5B4BD1.toInt(), // iris
        0xFF7B4BD1.toInt(), // violet
        0xFF9B4BD1.toInt(), // purple
        0xFFB84BB0.toInt(), // orchid
        0xFFD24B92.toInt(), // magenta
        0xFFD94B6B.toInt(), // rose
        0xFFB0453B.toInt(), // brick
        0xFF8A5A3B.toInt(), // mocha
        0xFF6E6A5E.toInt(), // stone
        0xFF4F5B66.toInt(), // slate
        0xFF9AA0A6.toInt(), // silver
    )

    fun color(index: Int): Int = colors[index.coerceIn(0, colors.size - 1)]
}
