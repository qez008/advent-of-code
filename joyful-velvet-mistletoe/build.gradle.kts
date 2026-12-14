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

    implementation("com.ezylang:EvalEx:3.8.0")
    implementation("com.squareup.okhttp3:okhttp:5.3.2")
    implementation("io.vavr:vavr:0.10.7")
    implementation("org.apache.commons:commons-math3:3.6.1")
    implementation("org.apache.commons:commons-geometry-core:1.0")
    implementation("org.ejml:ejml-ddense:0.46.1")
    implementation("org.jgrapht:jgrapht-core:1.5.2")  // https://www.baeldung.com/jgrapht
    implementation("org.joml:joml:1.10.9")
    implementation("org.ojalgo:ojalgo:56.1.1")
}
