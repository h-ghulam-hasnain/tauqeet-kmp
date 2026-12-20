plugins {
    kotlin("multiplatform") version "2.1.21" apply false
    kotlin("jvm") version "2.1.21" apply false
}

allprojects {
    repositories {
        mavenCentral()
        google()
    }
}
