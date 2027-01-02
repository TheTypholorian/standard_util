@file:Suppress("NOTHING_TO_INLINE")

package net.typho.standard_util.collection

import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.contract

inline fun <V> List<V>.parsingIterator() = ParsingIterator(this)

inline fun <V> List<V>.parsingIterator(startIndex: Int, endIndex: Int) = ParsingIterator(this, startIndex until endIndex)

inline fun <V> List<V>.parsingIterator(range: IntRange) = ParsingIterator(this, range)

@OptIn(ExperimentalContracts::class)
open class ParsingIterator<V> @JvmOverloads constructor(
    @JvmField
    val list: List<V>,
    @JvmField
    val range: IntRange = list.indices,
    @JvmField
    var index: Int = range.first
) : ListIterator<V> {
    override fun hasNext() = index in range

    override fun hasPrevious() = index in range

    override fun next(): V {
        if (!hasNext()) {
            throw NoSuchElementException()
        }

        return list[index++]
    }

    fun nextOrNull(): V? {
        if (!hasNext()) {
            return null
        }

        return list[index++]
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

        return list[index]
    }

    fun peekOrNull(): V? {
        if (index !in range) {
            return null
        }

        return list[index]
    }

    fun currentMatches(list: List<V>): Boolean {
        if ((index + list.size) !in range) {
            return false
        }

        repeat(list.size) { i ->
            if (this.list[index + i] != list[i]) {
                return false
            }
        }

        return true
    }

    fun indexOfNext(value: V) = list.subList(index, list.size).indexOf(value)

    override fun nextIndex() = index

    override fun previous(): V {
        if (!hasPrevious()) {
            throw NoSuchElementException()
        }

        return list[index--]
    }

    override fun previousIndex() = index - 1

    operator fun get(index: Int) = list[index]

    fun <R : Any> takeUntilNull(function: (index: Int, value: V) -> R?): List<R>? {
        contract {
            callsInPlace(function)
        }

        val list = mutableListOf<R>()
        var i = 0

        while (index in range) {
            val value = function(i++, next()) ?: break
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
            val value = function(i++, peek()) ?: break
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

    fun nextUntil(predicate: (index: Int, value: V) -> Boolean): List<V>? {
        contract {
            callsInPlace(predicate)
        }

        val start = index
        var i = 0

        while (index in range) {
            val value = next()

            if (predicate(i++, value)) {
                return list.subList(start, index - 1)
            }
        }

        return null
    }

    fun nextUntilOrEnd(predicate: (index: Int, value: V) -> Boolean): List<V> {
        contract {
            callsInPlace(predicate)
        }

        val start = index
        var i = 0

        while (index in range) {
            val value = next()

            if (predicate(i++, value)) {
                return list.subList(start, index - 1)
            }
        }

        return list.subList(start, index)
    }

    fun takeUntil(predicate: (index: Int, value: V) -> Boolean): List<V>? {
        contract {
            callsInPlace(predicate)
        }

        val start = index
        var i = 0

        while (index in range) {
            val value = peek()

            if (predicate(i++, value)) {
                return list.subList(start, index)
            }

            next()
        }

        return null
    }

    fun takeUntilOrEnd(predicate: (index: Int, value: V) -> Boolean): List<V> {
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

        return list.subList(start, index)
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

    @JvmOverloads
    fun fork(range: IntRange = this.range, index: Int = this.index) = Child(list, range, index)

    override fun toString(): String {
        return "ParsingIterator(index=$index, range=$range)"
    }

    open inner class Child @JvmOverloads constructor(
        input: List<V>,
        range: IntRange = input.indices,
        index: Int = range.first
    ) : ParsingIterator<V>(input, range, index) {
        fun merge(): ParsingIterator<V> {
            val parent = this@ParsingIterator
            parent.index = index
            return parent
        }
    }
}