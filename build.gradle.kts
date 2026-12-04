plugins {
    kotlin("jvm") version "2.1.21"
    application
    `maven-publish`
}
group = "io.github.hafzalbz"
version = "0.1.0"
repositories { mavenCentral() }
application { mainClass.set("io.github.hafzalbz.Smoke") }
java { withSourcesJar() }
tasks.named<Jar>("sourcesJar") { exclude("pdf-remover-engine/**") }

val documentationJar by tasks.registering(Jar::class) {
    archiveClassifier.set("javadoc")
    from("README.md")
}

publishing {
    publications {
        create<MavenPublication>("library") {
            artifactId = "pdf-password-remover-kotlin"
            from(components["java"])
            artifact(documentationJar)
            pom {
                name.set("PDF Password Remover for Kotlin")
                description.set("Unlock local PDFs with a supplied password and bundled QPDF.")
                url.set("https://github.com/HafzalBZ/pdf-password-remover-kotlin")
                licenses {
                    license {
                        name.set("MIT License")
                        url.set("https://opensource.org/license/mit")
                    }
                }
                developers {
                    developer {
                        id.set("HafzalBZ")
                        name.set("HafzalBZ")
                        url.set("https://github.com/HafzalBZ")
                    }
                }
                scm {
                    connection.set("scm:git:https://github.com/HafzalBZ/pdf-password-remover-kotlin.git")
                    developerConnection.set("scm:git:ssh://git@github.com/HafzalBZ/pdf-password-remover-kotlin.git")
                    url.set("https://github.com/HafzalBZ/pdf-password-remover-kotlin")
                }
            }
        }
    }
}
