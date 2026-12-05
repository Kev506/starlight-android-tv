# Compose Custom YouTube Player

* [Maven Central](https://central.sonatype.com/artifact/io.github.kev506/compose-custom-youtube-player)
* [License](http://apache.org)

A stripped-down, highly customizable YouTube Player wrapper built natively for **Jetpack Compose** on **Android TV and Google TV**. This library removes cluttered YouTube web UI controls and gives you full control over playback via native Android states, complete with dynamic subtitle and caption language management.

---

## 🚀 Features

- **Built for Android TV & Google TV:** Targets Android 10 (API 29) and higher.
- **100% Jetpack Compose:** Integrates directly into your Compose UI hierarchies without manually managing `AndroidView` lifecycles.
- **Custom Native Seekbar Support:** Includes built-in timestamp intervals for smooth UI synchronization.
- **Persistent Captions Control:** Programmatically override, disable, or dynamically switch closed caption tracks to match your in-app language preferences.
- **Smart Language Fallbacks:** Queries the video's metadata tracklist to match your target language, gracefully falling back to English if unavailable.
- **Configuration Cache Compliant:** Optimized for fast builds using modern Gradle structures.

---

## 📦 Installation

Add the dependency to your app-level `build.gradle.kts` file:

```kotlin
dependencies {
    implementation("io.github.kev506:compose-custom-youtube-player:2.0.7")
}
```

*(Ensure `mavenCentral()` is included in your `settings.gradle.kts` repositories block.)*

---

## 🛠️ Usage

### 1. Basic Player Setup

Pass your state configuration directly into `YouTubePlayerScreen`:

```kotlin
@Composable
fun VideoPlayerScreen(videoId: String) {
    // Example: Collecting user preferences from DataStore
    val config by context.dataStoreConfigFlow.collectAsStateWithLifecycle(initialValue = null)

    config?.let { currentConfig ->
        YouTubePlayerScreen(
            videoId = videoId,
            areCaptionsVisible = currentConfig.areCaptionsVisible,
            language = currentConfig.language, // In-app setting or system default (e.g., "en")
            setBackInProgress = { inProgress ->
                // Optional: Handle back navigation state changes
            }
        )
    }
}
```

### 2. Parameters

| Parameter            | Type                | Default | Description                                                                                                  |
|:---------------------|:--------------------|:--------|:-------------------------------------------------------------------------------------------------------------|
| `videoId`            | `String`            | —       | The unique YouTube video ID to load and play.                                                                |
| `areCaptionsVisible` | `Boolean`           | `true`  | Programmatically forces captions to display or hides them completely from the video player.                  |
| `language`           | `String`            | `"en"`  | Preferred ISO language track code. Automatically falls back to English (`"en"`) if the track is unavailable. |
| `setBackInProgress`  | `(Boolean) -> Unit` | `{}`    | Callback triggered when back navigation handling is active.                                                  |

---

## 📄 License

```text
Copyright 2026 Kevin Andrews

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://apache.org

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```
