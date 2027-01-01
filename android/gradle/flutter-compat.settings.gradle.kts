// Временная адаптация сборки Flutter 3.50.4 к API Gradle 10.
// Меняем только локальные копии. Исходники SDK и пакеты Pub остаются общими.
val output = settingsDir.resolve(".gradle/flutter-compat")

fun prepareModule(source: File, target: File, adapt: (File, String) -> String) {
    val inputs = source.listFiles()!!.filter {
        it.name in setOf("build.gradle", "build.gradle.kts", "settings.gradle.kts", "gradle.properties")
    } + source.resolve("src/main").walkTopDown().filter { it.isFile }
    for (input in inputs) {
        val destination = target.resolve(input.relativeTo(source))
        val bytes = when (input.extension) {
            "kt", "gradle" -> adapt(input, input.readText()).toByteArray()
            else -> input.readBytes()
        }
        if (!destination.isFile || !destination.readBytes().contentEquals(bytes)) {
            destination.parentFile.mkdirs()
            destination.writeBytes(bytes)
        }
    }
}

val flutterSource = settings.extra["flutterGradleSource"] as File
prepareModule(flutterSource, output.resolve("gradle")) { input, text ->
    when (input.name) {
        "PluginHandler.kt" -> text
            .replace("Api\", pluginProject)", "Api\", project.dependencies.project(pluginProject.path))")
            .replace("\"implementation\", dependencyProject)", "\"implementation\", pluginProject.dependencies.project(dependencyProject.path))")
        "BaseFlutterTask.kt" -> text.replace(
            "open class BaseFlutterTask : DefaultTask() {",
            """abstract class BaseFlutterTask : DefaultTask() {
                @get:javax.inject.Inject
                @get:Internal
                abstract val execOperations: org.gradle.process.ExecOperations"""
        )
        "BaseFlutterTaskHelper.kt" -> text
            .replace("import org.gradle.kotlin.dsl.support.serviceOf", "")
            .replace("baseFlutterTask.project.serviceOf<ExecOperations>()", "baseFlutterTask.execOperations")
        else -> text
    }
}

// Загрузчик Flutter добавляет Android-модули после pluginManagement.
gradle.settingsEvaluated {
    for ((name, version) in mapOf("geolocator_android" to "5.3.1", "workmanager_android" to "0.10.10")) {
        val module = findProject(":$name") ?: continue
        val source = module.projectDir
        if (source.parentFile.name != "$name-$version") continue
        val target = output.resolve("$name-$version/android")
        prepareModule(source, target) { input, text ->
            if (input.name != "build.gradle") text else text
                .replace(Regex("""(?m)^(\s*(?:group|version|namespace)) '"""), "$1 = '")
                .replace("namespace(\"com.baseflow.geolocator\")", "namespace = \"com.baseflow.geolocator\"")
        }
        module.projectDir = target
    }
}
