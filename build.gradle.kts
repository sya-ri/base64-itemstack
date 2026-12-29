import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import dev.s7a.gradle.minecraft.server.tasks.LaunchMinecraftServerTask
import dev.s7a.gradle.minecraft.server.tasks.LaunchMinecraftServerTask.JarUrl
import net.minecrell.pluginyml.bukkit.BukkitPluginDescription

plugins {
    java
    `maven-publish`
    signing
    id("dev.yumi.gradle.licenser") version "4.0.0"
    id("com.gradleup.shadow") version "9.6.1" apply false
    id("de.eldoria.plugin-yml.bukkit") version "0.9.0" apply false
    id("dev.s7a.gradle.minecraft.server") version "4.0.2" apply false
}

group = "dev.s7a"
version = "1.0.0"

license {
    rule(file("LICENSE"))
}

val spigotApi = "org.spigotmc:spigot-api:26.4.1-R0.1-SNAPSHOT"

allprojects {
    tasks.withType<JavaCompile>().configureEach {
        options.release.set(17)
    }

    repositories {
        mavenCentral()
        maven("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
    }
}

dependencies {
    compileOnly(spigotApi)
    compileOnly("org.jetbrains:annotations:26.1.0")
}

val sourceJar = tasks.register<Jar>("sourceJar") {
    archiveClassifier.set("sources")
    from(sourceSets["main"].allSource)
}

publishing {
    repositories {
        maven {
            url = uri(
                if (version.toString().endsWith("SNAPSHOT")) {
                    "https://s01.oss.sonatype.org/content/repositories/snapshots/"
                } else {
                    "https://s01.oss.sonatype.org/service/local/staging/deploy/maven2/"
                }
            )
            credentials {
                username = providers.gradleProperty("credentials.username").orNull
                password = providers.gradleProperty("credentials.password").orNull
            }
        }
    }
    publications {
        register<MavenPublication>("maven") {
            groupId = "dev.s7a"
            artifactId = "base64-itemstack"
            from(components["java"])
            artifact(sourceJar.get())
            pom {
                packaging = "pom"
                name.set("base64-itemstack")
                description.set("ItemStack and Base64 (string) conversion library for Spigot")
                url.set("https://github.com/sya-ri/base64-itemstack")
                licenses {
                    license {
                        name.set("MIT License")
                        url.set("https://github.com/sya-ri/base64-itemstack/blob/master/LICENSE")
                    }
                }
                developers {
                    developer {
                        id.set("sya-ri")
                        name.set("sya-ri")
                        email.set("contact@s7a.dev")
                    }
                }
                scm {
                    url.set("https://github.com/sya-ri/base64-itemstack.git")
                }
            }
        }
    }
}

signing {
    sign(publishing.publications["maven"])
}

project(":test") {
    apply(plugin = "java")
    apply(plugin = "com.gradleup.shadow")
    apply(plugin = "de.eldoria.plugin-yml.bukkit")
    apply(plugin = "dev.s7a.gradle.minecraft.server")

    dependencies {
        compileOnly(spigotApi)
        implementation(project(":"))
    }

    configure<BukkitPluginDescription> {
        main = "dev.s7a.base64.Main"
        version = rootProject.version.toString()
        apiVersion = "1.13"
    }

    val pluginJar = tasks.named<ShadowJar>("shadowJar") {
        archiveClassifier.set("")
    }

    tasks.register<LaunchMinecraftServerTask>("testPlugin") {
        dependsOn("build")

        doFirst {
            copy {
                from(pluginJar.flatMap { it.archiveFile })
                into(layout.buildDirectory.dir("MinecraftServer/plugins"))
            }
        }

        jarUrl.set(JarUrl.Paper("26.3"))
        agreeEula.set(true)
    }

    tasks.build {
        dependsOn(pluginJar)
    }
}
