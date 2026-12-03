plugins {
    id("java")
    kotlin("jvm") version "2.1.20" apply false
}

repositories {
    mavenCentral()
}

dependencies {
    val lombok = "org.projectlombok:lombok:1.18.42"
    annotationProcessor(lombok)
    compileOnly(lombok)

    implementation("io.vavr:vavr:0.10.7")
    implementation("org.apache.commons:commons-geometry-core:1.0")
    // https://www.baeldung.com/jgrapht
    implementation("org.jgrapht:jgrapht-core:1.5.2")
    // https://mvnrepository.com/artifact/com.squareup.okhttp3/okhttp
    implementation("com.squareup.okhttp3:okhttp:5.3.2")
    // https://mvnrepository.com/artifact/org.ojalgo/ojalgo
    implementation("org.ojalgo:ojalgo:56.1.1")

    // Source: https://mvnrepository.com/artifact/org.joml/joml
    implementation("org.joml:joml:1.10.9")
}
