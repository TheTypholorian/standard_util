package net.typho.standard_util.gui

data class ElementOffset(
    @JvmField
    val drag: Anchor,
    @JvmField
    val to: RelativePosition
) {
    fun getOffset(origin: Anchor, bounds: GuiSize): GuiPoint {
        return origin.get(bounds) - drag.get(bounds) + to.pos
    }
}