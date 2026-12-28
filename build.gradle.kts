plugins {
    id("java")
    id("org.jetbrains.kotlin.jvm") version "1.9.24"
    id("org.jetbrains.intellij.platform") version "2.0.0-beta9"
}
val toolVersion: String by project
group = "io.github.kituin"
version = project.version

repositories {
    mavenCentral()
    maven {
        name = "kituinMavenReleases"
        url = uri("https://maven.kituin.fun/releases")
    }
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    intellijPlatform {
        val type = providers.gradleProperty("platformType")
        val version = providers.gradleProperty("platformVersion")

        create(type, version)
        instrumentationTools()

    }
    implementation("io.github.kituin:ModMultiVersionTool:${toolVersion}")
}

val skillFiles = fileTree("skills") {
    include("modmultiversion/SKILL.md", "modmultiversion/agents/openai.yaml", "modmultiversion/references/*.md")
}

tasks {
    buildPlugin {
        from(skillFiles) {
            into("skills")
        }
    }
    val skillZip by registering(Zip::class) {
        archiveFileName.set("modmultiversion-skill.zip")
        destinationDirectory.set(layout.buildDirectory.dir("distributions"))
        from(skillFiles)
    }
    assemble {
        dependsOn(skillZip)
    }

    // Set the JVM compatibility versions
    withType<JavaCompile> {
        sourceCompatibility = "17"
        targetCompatibility = "17"
    }
    withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile> {
        kotlinOptions.jvmTarget = "17"
    }
    patchPluginXml {
        sinceBuild.set("232")
        // Omit the upper bound entirely. An empty XML attribute is invalid.
        untilBuild.set(provider { null })
    }

    signPlugin {
        certificateChain.set(System.getenv("CERTIFICATE_CHAIN"))
        privateKey.set(System.getenv("PRIVATE_KEY"))
        password.set(System.getenv("PRIVATE_KEY_PASSWORD"))
    }

    publishPlugin {
        token.set(System.getenv("PUBLISH_TOKEN"))
    }
}
