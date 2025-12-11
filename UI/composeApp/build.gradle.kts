import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.composeHotReload)
}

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


kotlin {
    @OptIn(ExperimentalKotlinGradlePluginApi::class)
    compilerOptions {
        // suppresses compiler warning: [EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING] 'expect'/'actual' classes (including interfaces, objects, annotations, enums, and 'actual' typealiases) are in Beta.
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }


    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_21)
        }
    }
    
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }
    
    jvm()
    
    js {
        browser()
        binaries.executable()
    }
    
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
        binaries.executable()
    }

    applyDefaultHierarchyTemplate()


    // to fix errors:
    // com.android.build.gradle.internal.tasks.CheckDuplicatesRunnable
    // Caused by: java.lang.RuntimeException: Duplicate class com.google.common.util.concurrent.ListenableFuture found in
    // Duplicate class org.apache.commons.logging.LogConfigurationException found in
    configurations.all {
        exclude(group = "com.google.guava", module = "listenablefuture")
        exclude(group = "commons-logging", module = "commons-logging")
    }
    
    sourceSets {
        commonMain.dependencies {
            implementation(project(":data-indexer-api"))

            implementation(libs.kmpBase)
            implementation(libs.klf)
            implementation(libs.logformatter)
            implementation(libs.concurrentCollections)

            // UI
            implementation(libs.filekit)

            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.materialIconsExtended)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(compose.components.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }


        val javaCommonMain by creating {
            dependsOn(commonMain.get())

            dependencies {
                implementation(project(":tika-file-content-extractor"))
                implementation(project(":LuceneFullTextSearchService"))
            }
        }
        val javaCommonTest by creating {
            dependsOn(commonTest.get())
        }
        androidMain {
            dependsOn(javaCommonMain)

            dependencies {
                implementation(libs.jcodec.android)

                implementation(compose.preview)
                implementation(libs.androidx.activity.compose)
            }
        }
        androidUnitTest {
            dependsOn(javaCommonTest)
        }
        jvmMain {
            dependsOn(javaCommonMain)

            dependencies {
                implementation(libs.jcodec.javase)
                implementation(libs.logback)

                implementation(compose.desktop.currentOs)
                implementation(libs.kotlinx.coroutinesSwing)
            }
        }
        jvmTest {
            dependsOn(javaCommonTest)
        }
    }
}

android {
    namespace = "net.dankito.datafinder.ui"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "net.dankito.datafinder.ui"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
            excludes += "META-INF/LICENSE.md"
            excludes += "META-INF/NOTICE.md"
            excludes += "META-INF/DEPENDENCIES"
            excludes += "META-INF/versions/9/OSGI-INF/MANIFEST.MF"
        }
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    debugImplementation(compose.uiTooling)
}

compose.desktop {
    application {
        mainClass = "net.dankito.datafinder.ui.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "net.dankito.datafinder.ui"
            packageVersion = "1.0.0"

            linux {
                modules("jdk.security.auth") // required by FileKit
            }
        }
    }
}
