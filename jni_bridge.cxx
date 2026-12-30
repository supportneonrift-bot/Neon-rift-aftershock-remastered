#include <jni.h>
#include <string>
#include "neonrift_engine.hpp"

extern "C" {

JNIEXPORT void JNICALL
Java_com_neonid_neonriftaftershock_MainActivity_nativeOnCreate(JNIEnv*, jobject) {
    neonrift::Engine::instance().onCreate();
}

JNIEXPORT void JNICALL
Java_com_neonid_neonriftaftershock_MainActivity_nativeOnResume(JNIEnv*, jobject) {
    neonrift::Engine::instance().onResume();
}

JNIEXPORT void JNICALL
Java_com_neonid_neonriftaftershock_MainActivity_nativeOnPause(JNIEnv*, jobject) {
    neonrift::Engine::instance().onPause();
}

JNIEXPORT void JNICALL
Java_com_neonid_neonriftaftershock_MainActivity_nativeOnDestroy(JNIEnv*, jobject) {
    neonrift::Engine::instance().onDestroy();
}

JNIEXPORT void JNICALL
Java_com_neonid_neonriftaftershock_MainActivity_nativeOnSurfaceReady(JNIEnv*, jobject, jint width, jint height) {
    neonrift::Engine::instance().onSurfaceReady(width, height);
}

JNIEXPORT jstring JNICALL
Java_com_neonid_neonriftaftershock_MainActivity_nativeProcessBridgeMessage(
        JNIEnv* env, jobject, jstring bridgeId, jstring jsonMessage) {

    const char* bridgeC = env->GetStringUTFChars(bridgeId, nullptr);
    const char* jsonC   = env->GetStringUTFChars(jsonMessage, nullptr);

    std::string result = neonrift::Engine::instance().processBridgeMessage(
            bridgeC ? bridgeC : "",
            jsonC   ? jsonC   : "");

    if (bridgeC) env->ReleaseStringUTFChars(bridgeId, bridgeC);
    if (jsonC)   env->ReleaseStringUTFChars(jsonMessage, jsonC);

    return env->NewStringUTF(result.c_str());
}

} // extern "C"
