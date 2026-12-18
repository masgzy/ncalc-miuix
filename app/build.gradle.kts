plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose") // Compose compiler (Kotlin 2.4.21, aligned via root buildscript)
}

android {
    namespace = "io.github.masgzy.ncalcplus"
    compileSdk {
        version = release(37) { minorApiLevel = 2 } // miuix 0.9.4 requires compiling against API 37+
    }

    defaultConfig {
        applicationId = "io.github.masgzy.ncalcplus"
        minSdk = 27 // Android 8.1 (watch, 385x320 @ 88ppi)
        targetSdk = 36
        versionCode = 4
        versionName = "1.0.0-alpha.4+sig"
    }

    // CI signing: Gradle reads env vars provided by GitHub Actions secrets
    // (KEYSTORE_FILE is exported by the workflow after decoding KEYSTORE_BASE64).
    signingConfigs {
        System.getenv("KEYSTORE_FILE")?.takeIf { file(it).exists() }?.let { ks ->
            create("ci") {
                storeFile = file(ks)
                storePassword = System.getenv("KEYSTORE_PASSWORD")
                keyAlias = System.getenv("KEY_ALIAS")
                keyPassword = System.getenv("KEY_PASSWORD") ?: storePassword
            }
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.findByName("ci") // null -> unsigned APK
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
        create("ci") {
            initWith(getByName("release"))
            applicationIdSuffix = ".ci"
            versionNameSuffix = "-ci"
            matchingFallbacks += listOf("release")
            signingConfig = signingConfigs.findByName("ci")
                ?: throw GradleException("CI build requires CI_KEYSTORE_FILE / CI_KEYSTORE_PASSWORD / CI_KEY_ALIAS / CI_KEY_PASSWORD")
        }
    }

    lint {
        // Release lint-vital analysis is memory-heavy and not needed here;
        // the CI pipeline runs lintDebug separately (non-blocking).
        checkReleaseBuilds = false
    }

    packaging {
        resources {
            excludes += setOf(
                "/META-INF/{AL2.0,LGPL2.1}",
                "META-INF/DEPENDENCIES",
                "META-INF/versions/9/OSGI-INF/MANIFEST.MF",
            )
        }
    }
}

dependencies {
    // CAS engine (prebuilt AAR, from the original ncalc project)
    implementation(project(":symja"))

    // HyperOS-style Compose UI (miuix 0.9.4; androidx.compose 1.12 aligned transitively)
    implementation("top.yukonga.miuix.kmp:miuix-ui-android:0.9.4")
    implementation("top.yukonga.miuix.kmp:miuix-preference-android:0.9.4")

    implementation("androidx.activity:activity-compose:1.13.0")
}
