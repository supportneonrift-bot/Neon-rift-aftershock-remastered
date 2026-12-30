#include "neonrift_engine.hpp"
#include <android/log.h>
#include <sstream>

#define LOG_TAG "NeonRift.Engine"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO,  LOG_TAG, __VA_ARGS__)
#define LOGW(...) __android_log_print(ANDROID_LOG_WARN,  LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

namespace neonrift {

Engine& Engine::instance() {
    static Engine engine;
    return engine;
}

void Engine::onCreate() {
    running_ = true;
    LOGI("Engine::onCreate – native bootstrap OK");
}

void Engine::onResume() {
    LOGI("Engine::onResume");
}

void Engine::onPause() {
    LOGI("Engine::onPause");
}

void Engine::onDestroy() {
    running_ = false;
    LOGI("Engine::onDestroy");
}

void Engine::onSurfaceReady(int width, int height) {
    surfaceWidth_ = width;
    surfaceHeight_ = height;
    LOGI("Engine::onSurfaceReady %dx%d", width, height);
}

std::string Engine::processBridgeMessage(const std::string& bridgeId, const std::string& json) {
    // En Fase 2 solo registramos y encolamos.
    // Las fases 5 y 6 implementarán el parseo JSON real y las respuestas.
    LOGI("Bridge message from [%s]: %.120s%s",
         bridgeId.c_str(),
         json.c_str(),
         json.size() > 120 ? "..." : "");

    pushPendingMessage(bridgeId, json);

    // Respuesta inmediata de acuse (el motor real responderá async)
    std::ostringstream oss;
    oss << "{\"type\":\"ack\",\"bridge\":\"" << bridgeId << "\",\"status\":\"queued\"}";
    return oss.str();
}

void Engine::pushPendingMessage(const std::string& bridgeId, const std::string& json) {
    std::lock_guard<std::mutex> lock(queueMutex_);
    pendingMessages_.emplace(bridgeId, json);
}

bool Engine::popPendingMessage(std::string& outBridgeId, std::string& outJson) {
    std::lock_guard<std::mutex> lock(queueMutex_);
    if (pendingMessages_.empty()) return false;
    auto& front = pendingMessages_.front();
    outBridgeId = front.first;
    outJson = front.second;
    pendingMessages_.pop();
    return true;
}

} // namespace neonrift
