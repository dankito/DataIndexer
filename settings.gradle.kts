rootProject.name = "DataFinder"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")


pluginManagement {
    val kotlinVersion: String by settings
    val quarkusVersion: String by settings

    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }

    plugins {
        kotlin("jvm") version kotlinVersion
        kotlin("plugin.allopen") version kotlinVersion

        id("io.quarkus") version quarkusVersion
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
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

include("composeApp")
project(":composeApp").projectDir = file("UI/composeApp")