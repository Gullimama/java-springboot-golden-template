dependencies {
    implementation(project(":services:common"))
    
    // Spring Boot
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    
    // GraphQL
    implementation("org.springframework.graphql:spring-graphql")
    implementation("org.springframework.graphql:spring-graphql-webmvc-starter")
    
    // Database
    implementation("org.postgresql:postgresql")
    implementation("org.flywaydb:flyway-core")
    implementation("org.flywaydb:flyway-database-postgresql")
    
    // Search
    implementation("org.springframework.data:spring-data-opensearch")
    
    // Object Storage
    implementation("io.minio:minio")
    
    // Messaging
    implementation("org.springframework.kafka:spring-kafka")
    
    // OpenAPI
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui")
    
    // Testing
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.kafka:spring-kafka-test")
    testImplementation("org.testcontainers:junit-jupiter")
    testImplementation("org.testcontainers:postgresql")
    testImplementation("org.testcontainers:kafka")
    testImplementation("org.testcontainers:opensearch")
    testImplementation("org.testcontainers:minio")
}
