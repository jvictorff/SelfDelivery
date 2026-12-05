import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Módulo Kotlin puro (JVM): sem Android SDK no classpath.
// Se alguém tentar importar android.* ou androidx.* aqui, o código não compila.
// É isso que garante a regra de dependência da Clean Architecture na prática.
plugins {
    `java-library`
    alias(libs.plugins.kotlin.jvm)
}

// Mesmo nível de bytecode do módulo :app (Java 17), para o app poder consumir este módulo.
java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
}

dependencies {
    // Flow e suspend fazem parte do contrato do domínio (ex.: repositórios que emitem atualizações).
    api(libs.kotlinx.coroutines.core)

    testImplementation(platform(libs.junit.bom))
    testImplementation(kotlin("test"))
    testImplementation(libs.junit.jupiter.params)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
}

tasks.test {
    useJUnitPlatform()
}
