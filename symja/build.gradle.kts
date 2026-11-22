// Exposes the prebuilt Symja CAS engine AAR as a normal Gradle module.
configurations.maybeCreate("default")
artifacts.add("default", file("symja_android_library-release.aar"))
