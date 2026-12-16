plugins {
    id("java")
    id("jacoco")
    id("org.sonarqube") version "6.3.1.5724"
}

group = "com.devsu.bank"
version = "1.0.0"

sonar {
    properties {
        property("sonar.projectKey", "devsu-bank")
        property("sonar.projectName", "Devsu Bank API")
        property("sonar.host.url", System.getenv("SONAR_HOST_URL") ?: "http://127.0.0.1:9000")
    }
}

subprojects {
    apply(plugin = "java")
    apply(plugin = "jacoco")

    group = rootProject.group
    version = rootProject.version

    repositories {
        mavenCentral()
    }

    java {
        toolchain {
            languageVersion.set(JavaLanguageVersion.of(21))
        }
    }

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
    }

    sonar {
        properties {
            property("sonar.coverage.jacoco.xmlReportPaths", layout.buildDirectory.file("reports/jacoco/test/jacocoTestReport.xml").get().asFile.absolutePath)
        }
    }

    tasks.named<Test>("test") {
        exclude("**/integration/**")
        finalizedBy("jacocoTestReport")
    }

    tasks.register<Test>("integrationTest") {
        group = "verification"
        description = "Ejecuta las pruebas de integración."
        testClassesDirs = sourceSets["test"].output.classesDirs
        classpath = sourceSets["test"].runtimeClasspath
        include("**/integration/**")
        shouldRunAfter(tasks.named("test"))
    }

    tasks.named<JacocoReport>("jacocoTestReport") {
        dependsOn(tasks.named("test"))
        reports {
            xml.required.set(true)
            html.required.set(true)
        }
    }

    tasks.named<JacocoCoverageVerification>("jacocoTestCoverageVerification") {
        dependsOn(tasks.named("test"))
        violationRules {
            rule {
                limit {
                    counter = "LINE"
                    value = "COVEREDRATIO"
                    minimum = "0.8001".toBigDecimal()
                }
                limit {
                    counter = "BRANCH"
                    value = "COVEREDRATIO"
                    minimum = "0.8001".toBigDecimal()
                }
            }
        }
    }

    tasks.named("check") {
        dependsOn("jacocoTestCoverageVerification")
    }
}

tasks.named("sonar") {
    dependsOn(subprojects.map { it.tasks.named("jacocoTestReport") })
}
