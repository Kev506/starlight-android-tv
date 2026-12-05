import com.vanniktech.maven.publish.AndroidSingleVariantLibrary
import com.vanniktech.maven.publish.Checksum
import com.vanniktech.maven.publish.JavadocJar
import com.vanniktech.maven.publish.SourcesJar

plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.vanniktech.maven.publish") version "0.37.0"
}

kotlin {
    compilerOptions {
        languageVersion = org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_2_5
    }
}

android {
    namespace = "com.starlight.video_player"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        minSdk = 29
        consumerProguardFiles("proguard-rules.pro")
    }

    buildFeatures {
        compose = true
    }

    buildTypes {
        release {
            isDefault = true
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        encoding = "UTF-8"
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

val libraryGroupId = "io.github.kev506"
val libraryArtifactId = "compose-custom-youtube-player"
val libraryVersion = "2.0.8"
val userName = providers.gradleProperty("mavenCentralUsername")
val password = providers.gradleProperty("mavenCentralPassword")
val developerName = providers.gradleProperty("name")
val developerEmail = providers.gradleProperty("email")

mavenPublishing {
    configure(
        AndroidSingleVariantLibrary(
            javadocJar = JavadocJar.Javadoc(),
            sourcesJar = SourcesJar.Sources(),
            variant = "release",
        )
    )

    checksums(Checksum.MD5, Checksum.SHA1, Checksum.SHA256, Checksum.SHA512)
    excludeSignatureChecksums(false)

    coordinates(libraryGroupId, libraryArtifactId, libraryVersion)

    pom {
        name.set("Compose Custom YouTube Player")
        description.set("A stripped down YouTube Player custom wrapper for Jetpack Compose with subtitle controls. *Android/Google TV only*")
        url.set("https://github.com/Kev506")
        licenses {
            license {
                name.set("The Apache License, Version 2.0")
                url.set("https://apache.org")
            }
        }
        developers {
            developer {
                id.set(userName)
                name.set(developerName)
                email.set(developerEmail)
            }
        }
        scm {
            connection.set("scm:git:://github.com")
            developerConnection.set("scm:git:ssh://://github.com")
            url.set("https://github.com/Kev506")
        }
    }

    publishToMavenCentral()
    signAllPublications()
}

dependencies {
    implementation("androidx.core:core-ktx:1.19.1")
    implementation("com.google.android.material:material:1.14.0")

    api(platform("androidx.compose:compose-bom:2026.12.00"))
    api("androidx.compose.runtime:runtime-saveable:1.13.1")
    api("androidx.compose.runtime:runtime-livedata:1.13.1")
    api("androidx.activity:activity-compose:1.13.0")
    api("androidx.compose.material3:material3:1.5.0")
    api("androidx.compose.ui:ui")

    implementation("androidx.tv:tv-foundation:1.0.0")
    implementation("androidx.tv:tv-material:1.1.0")
}
