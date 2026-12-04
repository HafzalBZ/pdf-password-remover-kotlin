plugins {
    kotlin("jvm") version "2.1.21"
    application
    `maven-publish`
}
group = "io.github.hafzalbz"
version = "0.1.0"
repositories { mavenCentral() }
application { mainClass.set("io.github.hafzalbz.Smoke") }
publishing {
    publications {
        create<MavenPublication>("library") {
            artifactId = "pdf-password-remover-kotlin"
            from(components["java"])
        }
    }
}
