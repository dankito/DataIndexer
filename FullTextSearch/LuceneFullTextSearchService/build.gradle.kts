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

val klfVersion: String by project

val assertKVersion: String by project

dependencies {
    implementation(project(":data-indexer-api"))

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:$coroutinesVersion")

    implementation("net.dankito.search:lucene-utils:$luceneUtilsVersion")
    implementation("org.apache.lucene:lucene-codecs:$luceneVersion")
    implementation("org.apache.lucene:lucene-analysis-common:$luceneVersion")
    // required for org.apache.lucene.codecs.idversion.IDVersionPostingsFormat
    implementation("org.apache.lucene:lucene-sandbox:$luceneVersion")

    implementation("net.codinux.log:klf:$klfVersion")


    testImplementation(kotlin("test"))

    testImplementation("com.willowtreeapps.assertk:assertk:$assertKVersion")
}