@file:Suppress("NOTHING_TO_INLINE")

package net.typho.standard_util.collection

import net.typho.standard_util.string.subView
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.contract

inline fun <V> List<V>.parsingIterator() = ParsingIterator.OfList(this)

inline fun <V> List<V>.parsingIterator(startIndex: Int, endIndex: Int) = ParsingIterator.OfList(this, startIndex until endIndex)

inline fun <V> List<V>.parsingIterator(range: IntRange) = ParsingIterator.OfList(this, range)

inline fun <V> Array<V>.parsingIterator() = ParsingIterator.OfArray(this)

inline fun <V> Array<V>.parsingIterator(startIndex: Int, endIndex: Int) = ParsingIterator.OfArray(this, startIndex until endIndex)

inline fun <V> Array<V>.parsingIterator(range: IntRange) = ParsingIterator.OfArray(this, range)

inline fun CharSequence.parsingIterator() = ParsingIterator.OfChars(this)

inline fun CharSequence.parsingIterator(startIndex: Int, endIndex: Int) = ParsingIterator.OfChars(this, startIndex until endIndex)

inline fun CharSequence.parsingIterator(range: IntRange) = ParsingIterator.OfChars(this, range)

@OptIn(ExperimentalContracts::class)
abstract class ParsingIterator<V, C>(
    @JvmField
    val range: IntRange,
    @JvmField
    var index: Int
) : ListIterator<V> {
    open class OfList<V> @JvmOverloads constructor(
        @JvmField
        val list: List<V>,
        range: IntRange = list.indices,
        index: Int = range.first
    ) : ParsingIterator<V, List<V>>(range, index) {
        override fun get(index: Int) = list[index]

        override fun getRange(range: IntRange) = list.subList(range.first, range.last - 1)

        override fun fork(range: IntRange, index: Int) = ListFork(this, range, index)

        override fun currentMatches(values: List<V>): Boolean {
            if ((index + values.size) !in range) {
                return false
            }

            repeat(values.size) { i ->
                if (get(index + i) != values[i]) {
                    return false
                }
            }

            return true
        }

        open class ListFork<V>(
            @JvmField
            val parent: ParsingIterator<V, List<V>>,
            range: IntRange,
            index: Int
        ) : Fork<V, List<V>>(range, index) {
            override fun get(index: Int) = parent[index]

            override fun getRange(range: IntRange) = parent.getRange(range)

            override fun fork(range: IntRange, index: Int) = ListFork(this, range, index)

            override fun currentMatches(values: List<V>): Boolean {
                if ((index + values.size) !in range) {
                    return false
                }

                repeat(values.size) { i ->
                    if (get(index + i) != values[i]) {
                        return false
                    }
                }

                return true
            }

            override fun merge(): ParsingIterator<V, List<V>> {
                parent.index = index
                return parent
            }
        }
    }

    open class OfArray<V> @JvmOverloads constructor(
        @JvmField
        val array: Array<V>,
        range: IntRange = array.indices,
        index: Int = range.first
    ) : ParsingIterator<V, Array<V>>(range, index) {
        override fun get(index: Int) = array[index]

        override fun getRange(range: IntRange) = array.copyOfRange(range.first, range.last - 1)

        override fun fork(range: IntRange, index: Int) = ArrayFork(this, range, index)

        override fun currentMatches(values: Array<V>): Boolean {
            if ((index + values.size) !in range) {
                return false
            }

            repeat(values.size) { i ->
                if (get(index + i) != values[i]) {
                    return false
                }
            }

            return true
        }

        open class ArrayFork<V>(
            @JvmField
            val parent: ParsingIterator<V, Array<V>>,
            range: IntRange,
            index: Int
        ) : Fork<V, Array<V>>(range, index) {
            override fun get(index: Int) = parent[index]

            override fun getRange(range: IntRange) = parent.getRange(range)

            override fun fork(range: IntRange, index: Int) = ArrayFork(this, range, index)

            override fun currentMatches(values: Array<V>): Boolean {
                if ((index + values.size) !in range) {
                    return false
                }

                repeat(values.size) { i ->
                    if (get(index + i) != values[i]) {
                        return false
                    }
                }

                return true
            }

            override fun merge(): ParsingIterator<V, Array<V>> {
                parent.index = index
                return parent
            }
        }
    }

    open class OfChars @JvmOverloads constructor(
        @JvmField
        val text: CharSequence,
        range: IntRange = text.indices,
        index: Int = range.first
    ) : ParsingIterator<Char, CharSequence>(range, index) {
        override fun get(index: Int) = text[index]

        override fun getRange(range: IntRange) = text.subView(range)

        override fun fork(range: IntRange, index: Int) = CharFork(this, range, index)

        override fun currentMatches(values: CharSequence): Boolean {
            if ((index + values.length) !in range) {
                return false
            }

            repeat(values.length) { i ->
                if (get(index + i) != values[i]) {
                    return false
                }
            }

            return true
        }

        open class CharFork(
            @JvmField
            val parent: ParsingIterator<Char, CharSequence>,
            range: IntRange,
            index: Int
        ) : Fork<Char, CharSequence>(range, index) {
            override fun get(index: Int) = parent[index]

            override fun getRange(range: IntRange) = parent.getRange(range)

            override fun fork(range: IntRange, index: Int) = CharFork(this, range, index)

            override fun currentMatches(values: CharSequence): Boolean {
                if ((index + values.length) !in range) {
                    return false
                }

                repeat(values.length) { i ->
                    if (get(index + i) != values[i]) {
                        return false
                    }
                }

                return true
            }

            override fun merge(): ParsingIterator<Char, CharSequence> {
                parent.index = index
                return parent
            }
        }
    }

    override fun hasNext() = index in range

    override fun hasPrevious() = index in range

    override fun next(): V {
        if (!hasNext()) {
            throw NoSuchElementException()
        }

        return get(index++)
    }

    fun nextOrNull(): V? {
        if (!hasNext()) {
            return null
        }

        return get(index++)
    }

    fun skip(amount: Int) {
        if ((index + amount) !in range) {
            throw NoSuchElementException()
        }

        index += amount
    }

    fun peek(): V {
        if (index !in range) {
            throw NoSuchElementException()
        }

        return get(index)
    }

    fun peekOrNull(): V? {
        if (index !in range) {
            return null
        }

        return get(index)
    }

    abstract fun currentMatches(values: C): Boolean

    override fun nextIndex() = index

    override fun previous(): V {
        if (!hasPrevious()) {
            throw NoSuchElementException()
        }

        return get(index--)
    }

    override fun previousIndex() = index - 1

    abstract operator fun get(index: Int): V

    abstract fun getRange(range: IntRange): C

    fun <R : Any> takeUntilNull(function: (index: Int, value: V) -> R?): List<R>? {
        contract {
            callsInPlace(function)
        }

        val list = mutableListOf<R>()
        var i = 0

        while (index in range) {
            val value = function(i++, next()) ?: return list
            list.add(value)
        }

        return null
    }

    fun <R : Any> takeUntilNullOrEnd(function: (index: Int, value: V) -> R?): List<R> {
        contract {
            callsInPlace(function)
        }

        val list = mutableListOf<R>()
        var i = 0

        while (index in range) {
            val value = function(i++, next()) ?: break
            list.add(value)
        }

        return list
    }

    fun <R : Any> peekUntilNull(function: (index: Int, value: V) -> R?): List<R>? {
        contract {
            callsInPlace(function)
        }

        val list = mutableListOf<R>()
        var i = 0

        while (index in range) {
            val value = function(i++, peek()) ?: return list
            list.add(value)
            next()
        }

        return null
    }

    fun <R : Any> peekUntilNullOrEnd(function: (index: Int, value: V) -> R?): List<R> {
        contract {
            callsInPlace(function)
        }

        val list = mutableListOf<R>()
        var i = 0

        while (index in range) {
            val value = function(i++, peek()) ?: break
            list.add(value)
            next()
        }

        return list
    }

    fun nextUntil(predicate: (index: Int, value: V) -> Boolean): C? {
        contract {
            callsInPlace(predicate)
        }

        val start = index
        var i = 0

        while (index in range) {
            val value = next()

            if (predicate(i++, value)) {
                return getRange(start..index)
            }
        }

        return null
    }

    fun nextUntilOrEnd(predicate: (index: Int, value: V) -> Boolean): C {
        contract {
            callsInPlace(predicate)
        }

        val start = index
        var i = 0

        while (index in range) {
            val value = next()

            if (predicate(i++, value)) {
                break
            }
        }

        return getRange(start..index)
    }

    fun takeUntil(predicate: (index: Int, value: V) -> Boolean): C? {
        contract {
            callsInPlace(predicate)
        }

        val start = index
        var i = 0

        while (index in range) {
            val value = peek()

            if (predicate(i++, value)) {
                return getRange(start..index)
            }

            next()
        }

        return null
    }

    fun takeUntilOrEnd(predicate: (index: Int, value: V) -> Boolean): C {
        contract {
            callsInPlace(predicate)
        }

        val start = index
        var i = 0

        while (index in range) {
            val value = peek()

            if (predicate(i++, value)) {
                break
            }

            next()
        }

        return getRange(start..index)
    }

    fun skipUntil(predicate: (index: Int, value: V) -> Boolean): Int? {
        contract {
            callsInPlace(predicate)
        }

        var skipped = 0
        var i = 0

        while (index in range) {
            val value = peek()

            if (predicate(i++, value)) {
                return skipped
            }

            next()
            skipped++
        }

        return null
    }

    fun skipUntilOrEnd(predicate: (index: Int, value: V) -> Boolean): Int {
        contract {
            callsInPlace(predicate)
        }

        var skipped = 0
        var i = 0

        while (index in range) {
            val value = peek()

            if (predicate(i++, value)) {
                break
            }

            next()
            skipped++
        }

        return skipped
    }

    fun <R : Any> takeUntilNull(function: (value: V) -> R?) = takeUntilNull { index, value -> function(value) }

    fun <R : Any> takeUntilNullOrEnd(function: (value: V) -> R?) = takeUntilNullOrEnd { index, value -> function(value) }

    fun <R : Any> peekUntilNull(function: (value: V) -> R?) = peekUntilNull { index, value -> function(value) }

    fun <R : Any> peekUntilNullOrEnd(function: (value: V) -> R?) = peekUntilNullOrEnd { index, value -> function(value) }

    fun nextUntil(predicate: (value: V) -> Boolean) = nextUntil { index, value -> predicate(value) }

    fun nextUntilOrEnd(predicate: (value: V) -> Boolean) = nextUntilOrEnd { index, value -> predicate(value) }

    fun takeUntil(predicate: (value: V) -> Boolean) = takeUntil { index, value -> predicate(value) }

    fun takeUntilOrEnd(predicate: (value: V) -> Boolean) = takeUntilOrEnd { index, value -> predicate(value) }

    fun skipUntil(predicate: (value: V) -> Boolean) = skipUntil { index, value -> predicate(value) }

    fun skipUntilOrEnd(predicate: (value: V) -> Boolean) = skipUntilOrEnd { index, value -> predicate(value) }

    fun fork() = fork(range, index)

    fun fork(range: IntRange) = fork(range, index)

    fun fork(index: Int) = fork(range, index)

    abstract fun fork(range: IntRange, index: Int): Fork<V, C>

    override fun toString(): String {
        return "ParsingIterator(index=${index}, range=$range)"
    }

    abstract class Fork<V, C>(
        range: IntRange,
        index: Int
    ) : ParsingIterator<V, C>(range, index) {
        abstract fun merge(): ParsingIterator<V, C>
    }
}