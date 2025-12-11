package net.dankito.datafinder.ui.service

import net.codinux.kotlin.concurrent.collections.ConcurrentList
import net.codinux.kotlin.concurrent.collections.ConcurrentMap

open class SimpleConcurrentCache<K, V>(protected val maxSize: Int = Int.MAX_VALUE) {

    private val cache = ConcurrentMap<K, V>()

    private val insertionOrder = ConcurrentList<K>()


    open fun get(key: K): V? = cache.get(key)

    open fun put(key: K, value: V) {
        cache[key] = value

        insertionOrder.add(key)

        if (insertionOrder.size > maxSize) {
            val keyToRemove = insertionOrder.removeAt(0)
            cache.remove(keyToRemove)
        }
    }

}