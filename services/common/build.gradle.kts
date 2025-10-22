plugins {
    `java-library`
    `maven-publish`
}

dependencies {
    // Spring Boot BOM
    api(platform("org.springframework.boot:spring-boot-dependencies:3.3.0"))
    
    // Spring Cloud BOM
    api(platform("org.springframework.cloud:spring-cloud-dependencies:2023.0.0"))
    
    // Spring AI
    api(platform("org.springframework.ai:spring-ai-bom:1.0.0-M4"))
    
    // OpenTelemetry
    api(platform("io.opentelemetry:opentelemetry-bom:1.32.0"))
    
    // Micrometer
    api(platform("io.micrometer:micrometer-bom:1.12.0"))
    
    // Testcontainers
    api(platform("org.testcontainers:testcontainers-bom:1.19.3"))
    
    // Common dependencies
    api("org.springframework.boot:spring-boot-starter")
    api("org.springframework.boot:spring-boot-starter-web")
    api("org.springframework.boot:spring-boot-starter-webflux")
    api("org.springframework.boot:spring-boot-starter-data-jpa")
    api("org.springframework.boot:spring-boot-starter-data-r2dbc")
    api("org.springframework.boot:spring-boot-starter-data-redis")
    api("org.springframework.boot:spring-boot-starter-validation")
    api("org.springframework.boot:spring-boot-starter-actuator")
    api("org.springframework.boot:spring-boot-starter-security")
    api("org.springframework.boot:spring-boot-starter-oauth2-resource-server")
    
    // Spring Cloud
    api("org.springframework.cloud:spring-cloud-starter-gateway")
    api("org.springframework.cloud:spring-cloud-starter-openfeign")
    api("org.springframework.cloud:spring-cloud-starter-circuitbreaker-resilience4j")
    api("org.springframework.cloud:spring-cloud-starter-loadbalancer")
    
    // Spring AI
    api("org.springframework.ai:spring-ai-openai-spring-boot-starter")
    api("org.springframework.ai:spring-ai-pgvector-store-spring-boot-starter")
    
    // Database
    api("org.postgresql:postgresql")
    api("io.r2dbc:r2dbc-postgresql")
    api("org.flywaydb:flyway-core")
    api("org.flywaydb:flyway-database-postgresql")
    
    // Cache
    api("org.springframework.boot:spring-boot-starter-data-redis")
    
    // Search
    api("org.springframework.data:spring-data-opensearch")
    
    // Messaging
    api("org.springframework.kafka:spring-kafka")
    api("io.confluent:kafka-avro-serializer:7.4.0")
    
    // Object Storage
    api("io.minio:minio:8.5.7")
    
    // Observability
    api("io.micrometer:micrometer-registry-prometheus")
    api("io.micrometer:micrometer-tracing-bridge-otel")
    api("io.opentelemetry:opentelemetry-exporter-jaeger")
    api("io.opentelemetry:opentelemetry-exporter-zipkin")
    
    // Resilience
    api("io.github.resilience4j:resilience4j-spring-boot3")
    api("io.github.resilience4j:resilience4j-reactor")
    
    // Feature Flags
    api("io.getunleash:unleash-client-java:9.0.0")
    
    // GraphQL
    api("org.springframework:spring-webmvc")
    api("org.springframework.graphql:spring-graphql")
    api("org.springframework.graphql:spring-graphql-webmvc-starter")
    
    // OpenAPI
    api("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.2.0")
    
    // Testing
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.security:spring-security-test")
    testImplementation("org.springframework.graphql:spring-graphql-test")
    testImplementation("org.testcontainers:junit-jupiter")
    testImplementation("org.testcontainers:postgresql")
    testImplementation("org.testcontainers:kafka")
    testImplementation("org.testcontainers:opensearch")
    testImplementation("org.testcontainers:minio")
    testImplementation("io.rest-assured:rest-assured")
    testImplementation("io.rest-assured:json-schema-validator")
    testImplementation("org.awaitility:awaitility")
    testImplementation("com.github.tomakehurst:wiremock-jre8")
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            from(components["java"])
        }
    }
}
