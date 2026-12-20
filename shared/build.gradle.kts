import dev.petuska.npm.publish.task.NpmPublishTask

plugins {
    kotlin("multiplatform")
    kotlin("plugin.serialization") version "2.1.21"
    kotlin("plugin.js-plain-objects") version "2.1.21"
    id("com.vanniktech.maven.publish") version "0.28.0"
    id("org.jetbrains.dokka") version "2.0.0"
    kotlin("npm-publish") version "3.7.0"
}

group = property("TAUQEET_GROUP").toString()
version = property("TAUQEET_VERSION").toString()

kotlin {
    explicitApi()

    jvm {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        }
    }

    iosX64()
    iosArm64()
    iosSimulatorArm64()

    js(IR) {
        browser {
            testTask {
                useMocha {
                    timeout = "30s"
                }
            }
        }
        nodejs {
            testTask {
                useMocha {
                    timeout = "30s"
                }
            }
        }
        binaries.library()
        generateTypeScriptDefinitions()
    }

    sourceSets {
        val commonMain by getting {
            dependencies {
                api("org.jetbrains.kotlinx:kotlinx-datetime:0.6.0")
                implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.3")
                implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.0")
            }
        }
        val commonTest by getting {
            dependencies {
                implementation(kotlin("test"))
            }
        }
        val jsTest by getting {
            dependencies {
                implementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.0")
            }
        }
    }
}

mavenPublishing {
    configure(com.vanniktech.maven.publish.KotlinMultiplatform(
        javadocJar = com.vanniktech.maven.publish.JavadocJar.Dokka("dokkaGeneratePublicationHtml"),
        sourcesJar = true
    ))

    publishToMavenCentral(com.vanniktech.maven.publish.SonatypeHost.CENTRAL_PORTAL)
    val hasSigningKey = project.findProperty("signingInMemoryKey") != null ||
        project.findProperty("signing.keyId") != null ||
        !System.getenv("ORG_GRADLE_PROJECT_signingInMemoryKey").isNullOrBlank()
    if (hasSigningKey) {
        signAllPublications()
    }

    coordinates(
        groupId = project.group.toString(),
        artifactId = "tauqeet-kmp",
        version = project.version.toString()
    )

    pom {
        name.set("Tauqeet KMP")
        description.set("High-precision Islamic prayer-times & Qibla calculation library for Kotlin Multiplatform.")
        inceptionYear.set("2026")
        url.set("https://github.com/h-ghulam-hasnain/tauqeet-kmp")

        licenses {
            license {
                name.set("MIT License")
                url.set("https://opensource.org/licenses/MIT")
                distribution.set("repo")
            }
        }

        developers {
            developer {
                id.set("h-ghulam-hasnain")
                name.set("Hasnain Ghulam")
                email.set("ghulamhasnain.pro@gmail.com")
                url.set("https://github.com/h-ghulam-hasnain")
            }
        }

        scm {
            connection.set("scm:git:git://github.com/h-ghulam-hasnain/tauqeet-kmp.git")
            developerConnection.set("scm:git:ssh://github.com/h-ghulam-hasnain/tauqeet-kmp.git")
            url.set("https://github.com/h-ghulam-hasnain/tauqeet-kmp")
        }
    }
}

npmPublish {
    registries {
        npmjs {
            authToken = System.getenv("NPM_TOKEN")
        }
    }
    packages {
        named("js") {
            version = project.version.toString()
            packageName = "@h-ghulam-hasnain/tauqeet-kmp"
            readme = file("../README.md")
            packageJson {
                license = "MIT"
                homepage = "https://github.com/h-ghulam-hasnain/tauqeet-kmp#readme"
                description = "High-precision Islamic prayer-times & Qibla calculation library for Kotlin Multiplatform."
                repository {
                    type = "git"
                    url = "git+https://github.com/h-ghulam-hasnain/tauqeet-kmp.git"
                }
                bugs {
                    url = "https://github.com/h-ghulam-hasnain/tauqeet-kmp/issues"
                }
                files.addAll(
                    listOf(
                        "*.js",
                        "*.js.map",
                        "*.d.ts",
                        "README.md"
                    )
                )
                "sideEffects" by false
                "exports" by mapOf(
                    "." to mapOf(
                        "types" to "./tauqeet-kmp-shared.d.ts",
                        "default" to "./tauqeet-kmp-shared.js"
                    )
                )
                publishConfig {
                    registry = "https://registry.npmjs.org/"
                    access = "public"
                }
            }
        }
    }
}

tasks.withType<NpmPublishTask>().configureEach {
    val nodeHomePath = System.getenv("NODE_HOME")
    if (!nodeHomePath.isNullOrBlank()) {
        nodeHome.set(file(nodeHomePath))
        node.set(file("$nodeHomePath/bin/node"))
        npm.set(file("$nodeHomePath/bin/npm"))
    }
}
