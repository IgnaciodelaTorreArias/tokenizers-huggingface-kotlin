# HuggingFace Tokenizers

Kotlin Multiplatform bindings for [huggingface/tokenizers](https://github.com/huggingface/tokenizers) using protobufs for communication and C-ABI.

## Supported targets

- linux-arm64
- linux-x64
- osx-arm64 (only JVM)
- osx-x64 (only JVM)
- win-x64
- win-arm64

## Usage

### Configuration JVM

```kotlin
// settings.gradle.kts
rootProject.name = "example"
```

```kotlin
// build.gradle.kts
plugins {
    kotlin("jvm") version "2.4.0"
    id("com.gradleup.shadow") version "9.4.1"
    application
}

group = "com.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("io.github.ignaciodelatorrearias:huggingface-tokenizers-jvm:0.2.31")
}

kotlin {
    jvmToolchain(22)
}

application {
    // Kotlin
    mainClass = "com.example.MainKt"
    // Java
    mainClass = "com.example.Main"
    applicationDefaultJvmArgs = listOf("--enable-native-access=ALL-UNNAMED")
}

tasks.named<Jar>("shadowJar") {
    manifest {
        // Kotlin
        attributes["Main-Class"] = "com.example.MainKt"
        // Java
        attributes["Main-Class"] = "com.example.Main"
    }
}
```

```kotlin
// src\main\kotlin\Main.kt
package com.example

import io.github.ignaciodelatorrearias.huggingface.tokenizers.Tokenizer

fun main() {
    Tokenizer("tokenizer.json").use { tk ->
        println(tk.encode("hello",true)[0])
    }
}
```

```Java
// src\main\java\com\example\Main.java
package com.example;

import io.github.ignaciodelatorrearias.huggingface.tokenizers.Tokenizer;

public class Main {
    public static void main(String[] args) {
        try (Tokenizer tk = new Tokenizer("tokenizer.json")) {
            System.out.println(tk.encode("Hello, World!", true).getFirst());
        }
    }
}
```

#### Build & Run

```Bash
# Shadow
./gradlew shadowJar
java --enable-native-access=ALL-UNNAMED -jar .\build\libs\example-1.0-SNAPSHOT-all.jar
# Application
./gradelw run
```

### Kotlin native

```kotlin
// build.gradle.kts
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget
plugins {
    kotlin("multiplatform") version "2.4.0"
    id("io.github.ignaciodelatorrearias.ferrus-nexus-extract") version "0.0.1"
}

group = "com.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

kotlin {
    mingwX64()
    linuxX64()
    applyDefaultHierarchyTemplate()
    targets.withType<KotlinNativeTarget>().configureEach {
        binaries {
            executable {
                entryPoint = "com.example.main"
            }
        }
    }
    sourceSets {
        val commonMain by getting {
            dependencies {
                implementation("io.github.ignaciodelatorrearias:huggingface-tokenizers:0.2.31")
            }
        }
    }
}
```

```Bash
./gradlew runDebugExecutableMingwX64
```
