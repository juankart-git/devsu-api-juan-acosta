plugins {
    id("org.springframework.boot") version "4.0.0"
    id("io.spring.dependency-management") version "1.1.6"
}

sourceSets {
    main {
        java.setSrcDirs(listOf(
            "application/src/main/java",
            "domain/src/main/java",
            "infrastructure/driven-adapters/src/main/java",
            "infrastructure/entry-points/src/main/java",
            "infrastructure/helpers/src/main/java"
        ))
        resources.setSrcDirs(listOf("application/src/main/resources"))
    }
    test {
        java.setSrcDirs(listOf("src/test/java"))
        resources.setSrcDirs(listOf("src/test/resources"))
    }
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-webflux")
    implementation("org.springframework.boot:spring-boot-starter-data-r2dbc")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-amqp")
    implementation("org.springframework.security:spring-security-crypto")
    implementation("org.postgresql:r2dbc-postgresql")
    implementation("io.github.resilience4j:resilience4j-circuitbreaker:2.3.0")
    implementation("io.github.resilience4j:resilience4j-reactor:2.3.0")
    implementation("org.springdoc:springdoc-openapi-starter-webflux-ui:3.0.3")

    compileOnly("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")


    runtimeOnly("org.postgresql:postgresql")
    developmentOnly("io.r2dbc:r2dbc-h2")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("io.projectreactor:reactor-test")
    testImplementation("org.testcontainers:junit-jupiter:1.21.3")
    testImplementation("org.testcontainers:postgresql:1.21.3")
    testImplementation("org.testcontainers:rabbitmq:1.21.3")
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}

