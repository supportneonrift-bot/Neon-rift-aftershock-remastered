# NEON RIFT Aftershock – Fase 2: Estructura Android y compilación inicial

## Qué incluye este ZIP

Estructura base del proyecto Android nativo lista para compilar.

### Árbol de archivos

```
settings.gradle
build.gradle
gradle.properties
app/build.gradle
app/proguard-rules.pro
app/src/main/AndroidManifest.xml
app/src/main/java/com/neonid/neonriftaftershock/MainActivity.java
app/src/main/cxx/CMakeLists.txt
app/src/main/cxx/neonrift_engine.hpp
app/src/main/cxx/neonrift_engine.cxx
app/src/main/cxx/jni_bridge.cxx
app/src/main/assets/bridge/supabase.html
app/src/main/assets/bridge/gamerelay.html
app/src/main/res/values/strings.xml
app/src/main/res/values/themes.xml
app/src/main/res/values/colors.xml
app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml
.github/workflows/build.yml
docs/PHASE2.md
```

## Qué hace

- Java puro (sin Kotlin)
- C++17 + NDK + CMake
- MainActivity con ciclo de vida y dos WebViews ocultos (puentes)
- Comunicación Java ↔ C++ vía JNI (mensajes JSON asíncronos)
- Stubs de `supabase.html` y `gamerelay.html`
- Workflow de GitHub Actions que genera el APK debug

## Cómo probar en el Honor X7c (Android 14)

1. Sube este contenido a un repositorio de GitHub (sin carpeta raíz extra).
2. Activa Actions → el workflow `Build Neon Rift APK` se ejecutará en push.
3. Descarga el artifact `neonrift-debug-apk`.
4. Instálalo en el Honor X7c (`adb install -r app-debug.apk` o desde archivos).
5. Al abrir la app:
   - Debe arrancar en landscape inmersivo.
   - En Logcat (tag `NeonRift` y `NeonRift.Engine`) verás:
     - `MainActivity onCreate – Neon Rift native bootstrap`
     - `Engine::onCreate – native bootstrap OK`
     - Mensajes `bridge_ready` de ambos puentes.

Si la app se cierra o no aparece el log de Engine, envía el Logcat completo.

## Próxima fase (solo después de confirmación)

Fase 3: Superficie real + comunicación Java-C++ más robusta (preparación para SDL3).
