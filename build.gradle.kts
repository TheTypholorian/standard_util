plugins {
    kotlin("jvm") version "2.4.21"
    id("net.typho.typho_publish") version "1.0.5"
}

group = "net.typho"
version = "1.2.2"

repositories {
    mavenCentral()
}

dependencies {
    api("org.joml:joml:1.10.9")
}

kotlin {
    jvmToolchain(21)
}