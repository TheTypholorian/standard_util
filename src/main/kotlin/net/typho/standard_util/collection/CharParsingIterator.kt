@file:Suppress("NOTHING_TO_INLINE")

package net.typho.standard_util.collection

import net.typho.standard_util.string.countWhile
import net.typho.standard_util.string.indexOf
import net.typho.standard_util.string.subView
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.contract

inline fun CharSequence.parsingIterator() = CharParsingIterator(this)

inline fun CharSequence.parsingIterator(startIndex: Int, endIndex: Int) = CharParsingIterator(this, startIndex until endIndex)

inline fun CharSequence.parsingIterator(range: IntRange) = CharParsingIterator(this, range)

@OptIn(ExperimentalContracts::class)
open class CharParsingIterator @JvmOverloads constructor(
    @JvmField
    val text: CharSequence,
    @JvmField
    val range: IntRange = text.indices,
    @JvmField
    var index: Int = range.first
) : ListIterator<Char> {
    fun toCharView() = text.subView(range)

    override fun hasNext() = index in range

    override fun hasPrevious() = index in range

    override fun next(): Char {
        if (!hasNext()) {
            throw NoSuchElementException()
        }

        return text[index++]
    }

    fun nextOrNull(): Char? {
        if (!hasNext()) {
            return null
        }

        return text[index++]
    }

    fun skip(amount: Int) {
        if ((index + amount) !in range) {
            throw NoSuchElementException()
        }

        index += amount
    }

    fun peek(): Char {
        if (index !in range) {
            throw NoSuchElementException()
        }

        return text[index]
    }

    fun peekOrNull(): Char? {
        if (index !in range) {
            return null
        }

        return text[index]
    }

    fun currentMatches(text: CharSequence): Boolean {
        return (index + text.length) in range && this.text.startsWith(text, startIndex = index)
    }

    @JvmOverloads
    fun indexOfNext(char: Char, ignoreCase: Boolean = false) = text.indexOf(char, startIndex = index, ignoreCase = ignoreCase)

    @JvmOverloads
    fun indexOfNext(text: CharSequence, ignoreCase: Boolean = false) = this.text.indexOf(text, startIndex = index, ignoreCase = ignoreCase)

    override fun nextIndex() = index

    override fun previous(): Char {
        if (!hasPrevious()) {
            throw NoSuchElementException()
        }

        return text[index--]
    }

    override fun previousIndex() = index - 1

    operator fun get(index: Int) = text[index]

    fun nextUntil(predicate: (index: Int, char: Char) -> Boolean): CharSequence? {
        contract {
            callsInPlace(predicate)
        }

        val start = index
        var i = 0

        while (index in range) {
            val char = next()

            if (predicate(i++, char)) {
                return text.subView(start, index)
            }
        }

        return null
    }

    fun nextUntilOrEnd(predicate: (index: Int, char: Char) -> Boolean): CharSequence {
        contract {
            callsInPlace(predicate)
        }

        val start = index
        var i = 0

        while (index in range) {
            val char = next()

            if (predicate(i++, char)) {
                return text.subView(start, index)
            }
        }

        return text.subView(start..index)
    }

    fun takeUntil(predicate: (index: Int, char: Char) -> Boolean): CharSequence? {
        contract {
            callsInPlace(predicate)
        }

        val start = index
        var i = 0

        while (index in range) {
            val char = peek()

            if (predicate(i++, char)) {
                return text.subView(start..index)
            }

            next()
        }

        return null
    }

    fun takeUntilOrEnd(predicate: (index: Int, char: Char) -> Boolean): CharSequence {
        contract {
            callsInPlace(predicate)
        }

        val start = index
        var i = 0

        while (index in range) {
            val char = peek()

            if (predicate(i++, char)) {
                break
            }

            next()
        }

        return text.subView(start..index)
    }

    fun skipUntil(predicate: (index: Int, char: Char) -> Boolean): Int? {
        contract {
            callsInPlace(predicate)
        }

        var skipped = 0
        var i = 0

        while (index in range) {
            val char = peek()

            if (predicate(i++, char)) {
                return skipped
            }

            next()
            skipped++
        }

        return null
    }

    fun skipUntilOrEnd(predicate: (index: Int, char: Char) -> Boolean): Int {
        contract {
            callsInPlace(predicate)
        }

        var skipped = 0
        var i = 0

        while (index in range) {
            val char = peek()

            if (predicate(i++, char)) {
                break
            }

            next()
            skipped++
        }

        return skipped
    }

    fun nextUntil(predicate: (value: Char) -> Boolean) = nextUntil { index, value -> predicate(value) }

    fun nextUntilOrEnd(predicate: (value: Char) -> Boolean) = nextUntilOrEnd { index, value -> predicate(value) }

    fun takeUntil(predicate: (value: Char) -> Boolean) = takeUntil { index, value -> predicate(value) }

    fun takeUntilOrEnd(predicate: (value: Char) -> Boolean) = takeUntilOrEnd { index, value -> predicate(value) }

    fun skipUntil(predicate: (value: Char) -> Boolean) = skipUntil { index, value -> predicate(value) }

    fun skipUntilOrEnd(predicate: (value: Char) -> Boolean) = skipUntilOrEnd { index, value -> predicate(value) }

    @JvmOverloads
    fun fork(range: IntRange = this.range, index: Int = this.index) = Child(text, range, index)

    fun forkTrim(): CharParsingIterator {
        val range = IntRange(
            text.countWhile { it.isWhitespace() },
            text.length - text.countWhile { it.isWhitespace() } - 1
        )
        return CharParsingIterator(
            text,
            range,
            this.index.coerceIn(range)
        )
    }

    override fun toString(): String {
        return "CharSequenceParsingIterator(index=$index, range=$range)"
    }

    open inner class Child @JvmOverloads constructor(
        text: CharSequence,
        range: IntRange = text.indices,
        index: Int = range.first
    ) : CharParsingIterator(text, range, index) {
        fun merge(): CharParsingIterator {
            val parent = this@CharParsingIterator
            parent.index = index
            return parent
        }
    }
}