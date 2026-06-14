import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    kotlin("multiplatform") version "2.4.0"
    id("com.squareup.wire") version "6.4.0"
    id("com.vanniktech.maven.publish") version "0.36.0"
}

group = "io.github.ignaciodelatorrearias"
version = "0.0.231"

repositories {
    mavenCentral()
}

wire {
    sourcePath {
        srcDir("tokenizers_proto/protos")
    }
    kotlin {}
}

kotlin {
    jvm ()
    mingwX64()
    linuxX64()
    linuxArm64()
    macosArm64()
    applyDefaultHierarchyTemplate()
    targets.withType<KotlinNativeTarget>().configureEach {
        compilations.getByName("main") {
            cinterops {
                val libTokenizers by creating {
                    definitionFile.set(project.file("src/nativeInterop/cinterop/libtokenizers_proto.def"))
                }
            }
        }
    }
    sourceSets {
        val commonMain by getting {
            dependencies {
                implementation("com.squareup.wire:wire-runtime:6.4.0")
            }
        }
        val jvmMain by getting {
            dependencies {
                implementation("com.fizzed:jne:4.11.0")
            }
        }
    }
}
tasks.withType<KotlinCompile>().configureEach {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_22
    }
}
tasks.withType<JavaCompile>().configureEach {
    options.release = 22
}
mavenPublishing {
    publishToMavenCentral()
    coordinates(group.toString(), rootProject.name, version.toString())
    pom {
        name.set("Hugging Face Tokenizers")
        description.set("Kotlin multiplatform bindings for huggingface's tokenizers library")
        inceptionYear.set("2026")
        url.set("https://github.com/IgnaciodelaTorreArias/tokenizers-huggingface-kotlin/")
        licenses {
            license {
                name.set("The Apache License, Version 2.0")
                url.set("http://www.apache.org/licenses/LICENSE-2.0.txt")
                distribution.set("http://www.apache.org/licenses/LICENSE-2.0.txt")
            }
        }
        developers {
            developer {
                id.set("IgnaciodelaTorreArias")
                name.set("Ignacio de la Torre Arias")
                url.set("https://github.com/IgnaciodelaTorreArias/")
            }
        }
        scm {
            url.set("https://github.com/IgnaciodelaTorreArias/tokenizers-huggingface-kotlin/")
            connection.set("scm:git:git://github.com/IgnaciodelaTorreArias/tokenizers-huggingface-kotlin.git")
            developerConnection.set("scm:git:ssh://git@github.com/IgnaciodelaTorreArias/tokenizers-huggingface-kotlin.git")
        }
    }
    signAllPublications()
}
