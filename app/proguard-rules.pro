# Keep Whodunit puzzle models, engine, data & services intact under R8
-keep class com.zerocade.whodunit.engine.** { *; }
-keep class com.zerocade.whodunit.data.** { *; }
-keep class com.zerocade.whodunit.services.** { *; }
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
