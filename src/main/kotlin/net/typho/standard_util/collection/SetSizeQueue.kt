package net.typho.standard_util.collection

import java.util.Queue

/**
 * Deletes the oldest entry on overflow
 */
@Suppress("UNCHECKED_CAST")
open class SetSizeQueue<E : Any>(
    capacity: Int
) : Queue<E>, List<E> {
    @JvmField
    val array = arrayOfNulls<Any?>(capacity)
    var head = 0
        protected set
    override var size = 0
        protected set

    init {
        require(capacity > 0)
    }

    override fun add(element: E): Boolean {
        val index = (head + size) % array.size
        array[index] = element

        if (size < array.size) {
            size++
        } else {
            head = (head + 1) % array.size
        }

        return true
    }

    override fun offer(element: E) = add(element)

    override fun remove(): E {
        if (isEmpty()) {
            throw NoSuchElementException()
        }

        val element = array[head] as E
        array[head] = null
        head = (head + 1) % array.size
        size--

        return element
    }

    fun removeLast(): E {
        if (isEmpty()) {
            throw NoSuchElementException()
        }

        val index = (head + size - 1) % array.size
        val element = array[index] as E
        array[index] = null
        size--

        return element
    }

    override fun remove(element: E): Boolean {
        throw UnsupportedOperationException()
    }

    override fun poll(): E? {
        if (isEmpty()) {
            return null
        }

        val element = array[head] as E
        array[head] = null
        head = (head + 1) % array.size
        size--

        return element
    }

    override fun element(): E {
        if (isEmpty()) {
            throw NoSuchElementException()
        }

        return array[head] as E
    }

    override fun peek(): E? {
        if (isEmpty()) {
            return null
        }

        return array[head] as E
    }

    override fun addAll(elements: Collection<E>): Boolean {
        elements.forEach { add(it) }
        return elements.isNotEmpty()
    }

    override fun clear() {
        array.fill(null)
        head = 0
        size = 0
    }

    override fun iterator() = object : MutableIterator<E> {
        var index = 0

        override fun remove() {
            throw UnsupportedOperationException()
        }

        override fun hasNext() = index < size

        override fun next(): E {
            if (!hasNext()) {
                throw NoSuchElementException()
            }

            return get(index++)
        }
    }

    override fun removeAll(elements: Collection<E>): Boolean {
        throw UnsupportedOperationException()
    }

    override fun retainAll(elements: Collection<E>): Boolean {
        throw UnsupportedOperationException()
    }

    override fun isEmpty() = size == 0

    override fun contains(element: E) = any { it == element }

    override fun containsAll(elements: Collection<E>) = elements.all { contains(it) }

    override fun get(index: Int) = array[(head + index) % array.size] as E

    override fun indexOf(element: E) = iterator().asSequence().indexOf(element)

    override fun lastIndexOf(element: E) = iterator().asSequence().lastIndexOf(element)

    override fun listIterator() = listIterator(0)

    override fun listIterator(index: Int) = object : ListIterator<E> {
        var pos = index

        init {
            require(pos in 0..size)
        }

        override fun hasNext() = pos < size

        override fun hasPrevious() = pos > 0

        override fun next(): E {
            if (!hasNext()) {
                throw NoSuchElementException()
            }

            return get(pos++)
        }

        override fun nextIndex() = pos

        override fun previous(): E {
            if (!hasPrevious()) {
                throw NoSuchElementException()
            }

            return get(pos++)
        }

        override fun previousIndex() = pos - 1
    }

    override fun subList(fromIndex: Int, toIndex: Int): List<E> {
        throw UnsupportedOperationException()
    }
}