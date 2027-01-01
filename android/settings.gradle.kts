pluginManagement {
    val flutterSdkPath =
        run {
            val properties = java.util.Properties()
            file("local.properties").inputStream().use { properties.load(it) }
            val flutterSdkPath = properties.getProperty("flutter.sdk")
            require(flutterSdkPath != null) { "flutter.sdk not set in local.properties" }
            flutterSdkPath
        }

    val flutterGradle = file("$flutterSdkPath/packages/flutter_tools/gradle")
    val versionFile = file("$flutterSdkPath/bin/cache/flutter.version.json")
    val pinnedFlutter = Regex(""""frameworkVersion"\s*:\s*"3\.50\.4"""")
    if (versionFile.isFile && pinnedFlutter.containsMatchIn(versionFile.readText())) {
        settings.extra["flutterGradleSource"] = flutterGradle
        settings.apply(from = "gradle/flutter-compat.settings.gradle.kts")
        includeBuild(".gradle/flutter-compat/gradle")
    } else {
        includeBuild(flutterGradle)
    }

    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("dev.flutter.flutter-plugin-loader") version "1.0.0"
    id("com.android.application") version "9.5.3" apply false
    // Kotlin встроен в AGP. Обновляем компилятор без применения отдельного плагина.
    id("org.jetbrains.kotlin.android") version "2.4.21" apply false
}

include(":app")
