package net.dankito.datafinder.ui.config

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.KotlinModule
import io.quarkus.jackson.ObjectMapperCustomizer
import jakarta.inject.Singleton
import net.dankito.datafinder.index.DataIndex
import net.dankito.datafinder.index.DataIndexMixIn
import net.dankito.datetime.serialization.KmpDateTimeModule

@Singleton
class JacksonObjectMapperCustomizer : ObjectMapperCustomizer {

    override fun customize(objectMapper: ObjectMapper) {
        objectMapper.findAndRegisterModules()
        objectMapper.registerModule(KotlinModule.Builder().build())
        objectMapper.registerModule(KmpDateTimeModule()) // findAndRegisterModules() works for KmpDateTimeModule only in JVM but not in native mode, so add explicitly

        objectMapper.addMixIn(DataIndex::class.java, DataIndexMixIn::class.java)

        objectMapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)

        objectMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL)
    }

}