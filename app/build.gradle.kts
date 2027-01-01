import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.parcelize)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
}

kotlin {
    compilerOptions {
        allWarningsAsErrors.set(true)
    }
}

val buildTime = providers.gradleProperty("buildTime").orNull?.toLong() ?: System.currentTimeMillis()
val buildDate: String = DateTimeFormatter.ofPattern("yyyy.MM.dd").withZone(ZoneId.of("Europe/Berlin")).format(Instant.ofEpochMilli(buildTime))

android {
    namespace = "digital.boll.privatedns"
    compileSdk = 37
    compileSdkMinor = 1

    defaultConfig {
        applicationId = "digital.boll.privatedns"
        ndk { abiFilters += listOf("arm64-v8a", "x86_64") }
        minSdk = 33
        targetSdk = 37
        versionCode = libs.versions.appVersionCode.get().toInt()
        versionName = buildDate
        buildConfigField("long", "BUILD_TIME", "${buildTime}L")

        base.archivesName = "PrivateDNS"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }
    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-SNAPSHOT"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    androidResources {
        generateLocaleConfig = true
        localeFilters += setOf("en", "de", "fr", "it", "es", "pl", "nl", "pt")
    }
    packaging {
        dex {
            useLegacyPackaging = true
        }
    }
    lint {
        lintConfig = file("lint.xml")
        informational.addAll(setOf(
            "GradleDependency",
            "NewerVersionAvailable",
            "AndroidGradlePluginVersion",
            "MissingTranslation",
        ))
        warningsAsErrors = true
        abortOnError = true
    }
}

dependencies {
    implementation(libs.androidx.annotation)
    implementation(libs.androidx.core)
    implementation(libs.androidx.datastore.prefs)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigationevent.compose)
    implementation(libs.androidx.versionedparcelable)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.kotlinx.coroutines)
    implementation(libs.kotlinx.serialization.json)

    implementation(libs.reorderable)

    implementation(libs.timber)

    implementation(libs.shizuku.api)
    implementation(libs.shizuku.provider)

    compileOnly(libs.hidden.api.stub)
    implementation(libs.hidden.api.bypass)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    ksp(libs.kotlin.metadata.jvm)
}

tasks.named("lint") {
    dependsOn(
        "lintDebug",
        "lintRelease",
    )
}
