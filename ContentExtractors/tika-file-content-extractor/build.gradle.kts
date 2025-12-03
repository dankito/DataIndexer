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

val stopwatchVersion: String by project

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

    implementation(libs.klf)

    implementation("net.codinux.util:stopwatch:$stopwatchVersion")


    testImplementation(kotlin("test"))

    testImplementation("com.willowtreeapps.assertk:assertk:$assertKVersion")
}