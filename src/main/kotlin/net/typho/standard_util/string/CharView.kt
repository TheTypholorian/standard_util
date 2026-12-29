@file:Suppress("NOTHING_TO_INLINE")

package net.typho.standard_util.string

inline fun CharSequence.subView(startIndex: Int, endIndex: Int) = CharView(this, startIndex until endIndex)

inline fun CharSequence.subView(range: IntRange) = CharView(this, range)

data class CharView(
    @JvmField
    val text: CharSequence,
    @JvmField
	val range: IntRange
) : CharSequence {
    override val length = range.last - range.first

    override fun get(index: Int): Char {
        if (index !in indices) {
            throw IndexOutOfBoundsException(index.toString())
        }

        return this@CharView.text[range.first + index]
    }

    override fun subSequence(startIndex: Int, endIndex: Int) = subSequence(startIndex until endIndex)

    fun subSequence(range: IntRange): CharView {
        if (range.first !in indices) {
            throw IndexOutOfBoundsException(range.toString())
        }

        if (range.last !in indices) {
            throw IndexOutOfBoundsException(range.toString())
        }

        return CharView(this@CharView.text, (this.range.first + range.first)..(this.range.first + range.last))
    }

    @JvmOverloads
    fun offset(offset: Int, text: CharSequence = this@CharView.text) = CharView(text, (range.first + offset)..(range.last + offset))

    fun subView(startIndex: Int, endIndex: Int) = subSequence(startIndex, endIndex)

    fun subView(range: IntRange) = subSequence(range)

    fun matches(text: CharSequence): Boolean {
        if (length != text.length) {
            return false
        }

        repeat(text.length) {
            if (text[it] != get(it)) {
                return false
            }
        }

        return true
    }

    override fun toString(): String {
        return text.substring(range.first, range.last)
    }
}