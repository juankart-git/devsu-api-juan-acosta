plugins {
    java
}

repositories {
    mavenCentral()
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

dependencies {
    testImplementation("com.intuit.karate:karate-junit5:1.4.1")
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.2")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.10.2")
}

tasks.test {
    useJUnitPlatform()
    // Las pruebas llaman servicios externos y no deben reutilizar resultados anteriores.
    outputs.upToDateWhen { false }
    listOf("clientesBaseUrl", "cuentasBaseUrl").forEach { property ->
        System.getProperty(property)?.let { systemProperty(property, it) }
    }
    testLogging {
        events("passed", "skipped", "failed")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
}
