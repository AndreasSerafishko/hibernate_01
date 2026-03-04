plugins {
    id("java")
    id("application")
}

group = "org.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.hibernate.orm:hibernate-core:6.4.2.Final")

    // ❌ БЫЛО (устаревший артефакт):
    // implementation("mysql:mysql-connector-java:8.0.33")

    // ✅ СТАЛО (актуальный для Java 9+):
    implementation("com.mysql:mysql-connector-j:8.2.0")

    implementation("jakarta.persistence:jakarta.persistence-api:3.1.0")
    implementation("org.slf4j:slf4j-simple:2.0.12")
    // ... остальные зависимости
}

application {
    mainClass = "org.example.Main"

    // ✅ Минимально необходимый набор:
    applicationDefaultJvmArgs = listOf(
        "--add-opens=java.sql/java.sql=ALL-UNNAMED"
    )
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
    sourceCompatibility = "21"
    targetCompatibility = "21"
}

tasks.test {
    useJUnitPlatform()
}