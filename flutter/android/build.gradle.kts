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

tasks.register<Delete>("clean") {
    delete(rootProject.layout.buildDirectory)
}

// CI diagnostics: surface the real failure cause as a GitHub Actions
// annotation (readable via the public annotations API, unlike job logs).
gradle.buildFinished {
    val failure = this.failure
    if (failure != null) {
        val chain = generateSequence(failure as Throwable) { it.cause }
            .joinToString(" <- ") { "${it.javaClass.simpleName}: ${it.message}" }
            .replace("%", "%25").replace("\n", "%0A").replace("\r", "%0D")
            .take(3500)
        println("::error::BUILD_FAILURE $chain")
    } else {
        println("::notice::BUILD_OK gradle=${gradle.gradleVersion}")
    }
}
