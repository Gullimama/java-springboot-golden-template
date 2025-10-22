plugins {
    java
    id("org.springframework.boot") version "3.3.0"
    id("io.spring.dependency-management") version "1.1.4"
    id("com.diffplug.spotless") version "6.23.3"
    id("com.github.spotbugs") version "6.0.7"
    id("org.owasp.dependencycheck") version "8.4.3"
    id("com.google.cloud.tools.jib") version "3.4.0"
    id("org.graalvm.buildtools.native") version "0.9.28"
}

allprojects {
    group = "com.example"
    version = "1.0.0"
    
    repositories {
        mavenCentral()
        gradlePluginPortal()
    }
}

subprojects {
    apply(plugin = "java")
    apply(plugin = "org.springframework.boot")
    apply(plugin = "io.spring.dependency-management")
    apply(plugin = "com.diffplug.spotless")
    apply(plugin = "com.github.spotbugs")
    apply(plugin = "org.owasp.dependencycheck")
    apply(plugin = "com.google.cloud.tools.jib")
    
    java {
        toolchain {
            languageVersion = JavaLanguageVersion.of(21)
        }
    }
    
    dependencies {
        implementation(platform("com.example:common-bom:1.0.0"))
        testImplementation("org.springframework.boot:spring-boot-starter-test")
        testImplementation("org.testcontainers:junit-jupiter")
        testImplementation("org.testcontainers:postgresql")
        testImplementation("org.testcontainers:kafka")
    }
    
    tasks.withType<Test> {
        useJUnitPlatform()
    }
    
    spotless {
        java {
            googleJavaFormat()
            removeUnusedImports()
        }
    }
    
    spotbugs {
        effort = "max"
        reportLevel = "low"
    }
    
    dependencyCheck {
        failBuildOnCVSS = 7.0
        suppressionFile = "dependency-check-suppressions.xml"
    }
}
