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

val assertKVersion: String by project

dependencies {
    implementation(project(":data-indexer-api"))

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:$coroutinesVersion")

    implementation(libs.klf)


    testImplementation(kotlin("test"))

    testImplementation("com.willowtreeapps.assertk:assertk:$assertKVersion")
}