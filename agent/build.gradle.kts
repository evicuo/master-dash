plugins {
    java
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:26.3.build.+")
    implementation(project(":protocol"))
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

plugins {
    id("com.gradleup.shadow") version "9.6.1"
}