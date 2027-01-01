allprojects {
    repositories {
        google()
        mavenCentral()
    }
}

val newBuildDir: Directory =
    rootProject.layout.buildDirectory
        .dir("../../build")
        .get()
rootProject.layout.buildDirectory.value(newBuildDir)

subprojects {
    val newSubprojectBuildDir: Directory = newBuildDir.dir(project.name)
    project.layout.buildDirectory.value(newSubprojectBuildDir)
}
subprojects {
    project.evaluationDependsOn(":app")
}

// geolocator_android 5.3.1 задаёт Java 8. Собираем его Java-код с тем же
// уровнем байткода, что и приложение, чтобы JBR 25 не использовал устаревшие опции.
project(":geolocator_android") {
    pluginManager.withPlugin("com.android.library") {
        extensions.getByType<com.android.build.api.variant.LibraryAndroidComponentsExtension>()
            .finalizeDsl { library ->
                library.compileOptions.sourceCompatibility = JavaVersion.VERSION_17
                library.compileOptions.targetCompatibility = JavaVersion.VERSION_17
            }
    }
}

tasks.register<Delete>("clean") {
    delete(rootProject.layout.buildDirectory)
}
