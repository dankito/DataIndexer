plugins {
    kotlin("jvm")
}


kotlin {
    jvmToolchain(21)

    compilerOptions {
        javaParameters = true
    }
}


val coroutinesVersion: String by project

val klfVersion: String by project
val stopwatchVersion: String by project

val assertKVersion: String by project


dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:$coroutinesVersion")

    implementation("net.codinux.log:klf:$klfVersion")

    implementation("net.codinux.util:stopwatch:$stopwatchVersion")
    

    testImplementation(kotlin("test"))

    testImplementation("com.willowtreeapps.assertk:assertk:$assertKVersion")
}