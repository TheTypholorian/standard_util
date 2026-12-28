package net.typho.standard_util.collection

import java.util.Queue

/**
 * Deletes the oldest entry on overflow
 */
@Suppress("UNCHECKED_CAST")
open class SetSizeQueue<E : Any>(
    capacity: Int
) : Queue<E> {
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

    override fun remove(element: E?): Boolean {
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
        private var index = 0

        override fun hasNext() = index < size

        override fun next(): E {
            if (!hasNext()) {
                throw NoSuchElementException()
            }

            return array[(head + index++) % array.size] as E
        }

        override fun remove() {
            throw UnsupportedOperationException()
        }
    }

    override fun removeAll(elements: Collection<E?>): Boolean {
        throw UnsupportedOperationException()
    }

    override fun retainAll(elements: Collection<E?>): Boolean {
        throw UnsupportedOperationException()
    }

    override fun isEmpty() = size == 0

    override fun contains(element: E) = any { it == element }

    override fun containsAll(elements: Collection<E>) = elements.all { contains(it) }
}