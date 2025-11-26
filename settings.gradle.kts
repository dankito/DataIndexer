pluginManagement {
    val kotlinVersion: String by settings
    val quarkusVersion: String by settings

    repositories {
        mavenCentral()
        gradlePluginPortal()
    }

    plugins {
        kotlin("jvm") version kotlinVersion
        kotlin("plugin.allopen") version kotlinVersion

        id("io.quarkus") version quarkusVersion
    }
}


plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}


include("data-indexer-api")
include("data-indexer-lib")

include("tika-file-content-extractor")
project(":tika-file-content-extractor").projectDir = file("ContentExtractors/tika-file-content-extractor")

include("LuceneFullTextSearchService")
project(":LuceneFullTextSearchService").projectDir = file("FullTextSearch/LuceneFullTextSearchService")

include("DataIndexerWebUI")