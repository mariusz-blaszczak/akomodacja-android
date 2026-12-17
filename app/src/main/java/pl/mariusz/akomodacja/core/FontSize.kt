package pl.mariusz.akomodacja.core

/** Passage size in print points, kept in half points so that steps stay exact. */
@JvmInline
value class FontSize private constructor(val halfPoints: Int) {
    val label: String get() = if (halfPoints % 2 == 0) "${halfPoints / 2} pt" else "${halfPoints / 2},5 pt"
    val canShrink: Boolean get() = halfPoints > MIN
    val canGrow: Boolean get() = halfPoints < MAX

    fun smaller() = of(halfPoints - 1)
    fun larger() = of(halfPoints + 1)

    /** Physical size on the screen: 1 pt is 1/72 inch. */
    fun toPixels(dpi: Float): Float = halfPoints / 2f * dpi / 72f

    companion object {
        private const val MIN = 6
        private const val MAX = 28
        val Default = FontSize(12)

        fun of(halfPoints: Int) = FontSize(halfPoints.coerceIn(MIN, MAX))
    }
}

/** Some phones report a wrong physical density. If it is far from the nominal one, the nominal one is used. */
fun trustedDpi(reported: Float, nominal: Int): Float =
    if (reported / nominal in 0.75f..1.33f) reported else nominal.toFloat()
