# Prevent Proguard from stripping away the Javascript Bridge callbacks
-keepattributes JavascriptInterface
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

# Keep custom player code intact so evaluateJavascript can find the method targets
-keep class com.starlight.video_player.** { *; }