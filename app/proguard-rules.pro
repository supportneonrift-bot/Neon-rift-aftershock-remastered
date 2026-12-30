# Neon Rift – ProGuard rules (Fase 2)
-keep class com.neonid.neonriftaftershock.** { *; }
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
