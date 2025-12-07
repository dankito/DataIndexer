plugins {
    kotlin("jvm")
}


kotlin {
    jvmToolchain(21)

    compilerOptions {
        javaParameters = true
    }
}


val tikaVersion: String by project
val imageioJpeg2000Version: String by project

val coroutinesVersion: String by project

val assertKVersion: String by project

dependencies {
    implementation(project(":data-indexer-api"))

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:$coroutinesVersion")

    implementation("org.apache.tika:tika-core:$tikaVersion")
    implementation("org.apache.tika:tika-parsers-standard-package:$tikaVersion")
    implementation("com.github.jai-imageio:jai-imageio-jpeg2000:$imageioJpeg2000Version")
    implementation("org.apache.tika:tika-langdetect:$tikaVersion")
    implementation("org.apache.tika:tika-langdetect-optimaize:$tikaVersion")
//    implementation("org.apache.tika:tika-langdetect-opennlp:$tikaVersion")

    // Bridge Apache POI's Log4j API calls into SLF4J
    implementation("org.apache.logging.log4j:log4j-to-slf4j:2.25.2")

    implementation(libs.klf)

    implementation(libs.stopwatch)


    testImplementation(kotlin("test"))

    testImplementation("com.willowtreeapps.assertk:assertk:$assertKVersion")

    testImplementation(libs.logback)
}