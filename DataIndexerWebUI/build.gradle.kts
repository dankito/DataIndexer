import com.github.gradle.node.npm.task.NpxTask

plugins {
    kotlin("jvm")
    kotlin("plugin.allopen")

    id("io.quarkus")

    id("com.github.node-gradle.node") version "7.1.0"
}


kotlin {
    jvmToolchain(21)

    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21
        javaParameters = true
    }

    compilerOptions {
        // avoid "variable has been optimised out" in debugging mode
        if (System.getProperty("idea.debugger.dispatch.addr") != null) {
            freeCompilerArgs.add("-Xdebug")
        }
    }
}


val quarkusVersion: String by project

val klfVersion: String by project
val logFormatterVersion: String by project
val lokiLoggerVersion: String by project

dependencies {
    implementation(enforcedPlatform("io.quarkus.platform:quarkus-bom:$quarkusVersion"))
    implementation("io.quarkus:quarkus-kotlin")

    implementation("io.quarkus:quarkus-rest")
    implementation("io.quarkus:quarkus-rest-jackson")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")

    implementation("io.quarkus:quarkus-smallrye-health")
    implementation("io.quarkus:quarkus-smallrye-openapi")
    implementation("io.quarkus:quarkus-micrometer-registry-prometheus")

    implementation(project(":data-indexer-api"))
    implementation(project(":data-indexer-lib"))
    implementation(project(":LuceneFullTextSearchService"))
    implementation(project(":tika-file-content-extractor"))
    // required for native image to get Tika working
    implementation("io.quarkus:quarkus-awt")
    implementation("io.quarkiverse.tika:quarkus-tika:2.2.1")

    implementation("net.codinux.log:klf-graal:$klfVersion")
    implementation("net.codinux.log:quarkus-log-formatter:$logFormatterVersion")
    implementation("net.codinux.log:quarkus-loki-log-appender:$lokiLoggerVersion")
    implementation("net.codinux.log.kubernetes:codinux-kubernetes-info-retriever:$lokiLoggerVersion")


    testImplementation("io.quarkus:quarkus-junit5")
    testImplementation("io.rest-assured:rest-assured")
}


allOpen {
    annotation("jakarta.ws.rs.Path")
    annotation("jakarta.enterprise.context.ApplicationScoped")
    annotation("jakarta.persistence.Entity")
    annotation("io.quarkus.test.junit.QuarkusTest")
}

tasks.withType<Test> {
    systemProperty("java.util.logging.manager", "org.jboss.logmanager.LogManager")
    jvmArgs("--add-opens", "java.base/java.lang=ALL-UNNAMED")
}


val buildWebAppTask = tasks.register<NpxTask>("buildWebApp") {
    dependsOn("yarnSetup")
    group = "frontend"
    description = "Transpiles Svelte components to standard JavaScript and CSS files and copies them to src/resources/META-INF/resources"

    workingDir.set(File("$projectDir/../UI/WebUI"))

    command.set("bun")
    args.addAll("run", "buildQuarkusDist")
}

tasks.named("processResources") {
    dependsOn(buildWebAppTask)
}
