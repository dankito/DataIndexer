plugins {
    kotlin("jvm")
}


kotlin {
    jvmToolchain(21)

    compilerOptions {
        javaParameters = true
    }
}


val luceneUtilsVersion: String by project
val luceneVersion: String by project

val coroutinesVersion: String by project

val assertKVersion: String by project

dependencies {
    implementation(project(":data-indexer-api"))

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:$coroutinesVersion")

    implementation("net.dankito.search:lucene-utils:$luceneUtilsVersion")
    // Lucene 9 does not work in native mode:
    //         > WARNING: A restricted method in java.lang.foreign.Linker has been called
    //         > WARNING: java.lang.foreign.Linker::downcallHandle has been called by the unnamed module
    //         > WARNING: Use --enable-native-access=ALL-UNNAMED to avoid a warning for this module
//    implementation("org.apache.lucene:lucene-codecs:$luceneVersion")
//    implementation("org.apache.lucene:lucene-analysis-common:$luceneVersion")
//    // required for org.apache.lucene.codecs.idversion.IDVersionPostingsFormat
//    implementation("org.apache.lucene:lucene-sandbox:$luceneVersion")

    implementation(libs.klf)


    testImplementation(kotlin("test"))

    testImplementation("com.willowtreeapps.assertk:assertk:$assertKVersion")

    testImplementation(libs.logback)
}