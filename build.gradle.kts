// Top-level build file — plugin versions for all modules.
// AGP 9 has built-in Kotlin support (no org.jetbrains.kotlin.android plugin).
// KGP is pinned to 2.4.21 via buildscript classpath (AGP 9 default is 2.2.10;
// the Compose compiler plugin below is built against 2.4.21).

buildscript {
    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.4.21")
    }
}

plugins {
    id("com.android.application") version "9.5.2" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.21" apply false
}
