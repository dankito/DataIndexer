package net.dankito.datafinder.serialization

import kotlin.reflect.KClass

class NoOpSerializer : Serializer {

    override fun serialize(obj: Any): String {
        throw NotImplementedError()
    }

    override fun <T : Any> deserialize(serializedObject: String, typeClass: KClass<T>, genericType1: KClass<*>?, genericType2: KClass<*>?): T {
        throw NotImplementedError()
    }

}