#pragma once

#include <string>
#include <functional>
#include <mutex>
#include <queue>
#include <atomic>

namespace neonrift {

/**
 * Motor principal (stub de Fase 2).
 * En fases posteriores aquí vivirá el bucle de juego, render SDL3,
 * sistemas de entidades, mods, etc.
 */
class Engine {
public:
    static Engine& instance();

    void onCreate();
    void onResume();
    void onPause();
    void onDestroy();
    void onSurfaceReady(int width, int height);

    /**
     * Procesa un mensaje JSON proveniente de un puente (Supabase o GameRelay).
     * Nunca bloquea el hilo de render. Devuelve respuesta inmediata si es posible,
     * o cadena vacía si la respuesta será asíncrona.
     */
    std::string processBridgeMessage(const std::string& bridgeId, const std::string& json);

    // Cola de mensajes pendientes (para el bucle principal)
    void pushPendingMessage(const std::string& bridgeId, const std::string& json);
    bool popPendingMessage(std::string& outBridgeId, std::string& outJson);

private:
    Engine() = default;
    ~Engine() = default;
    Engine(const Engine&) = delete;
    Engine& operator=(const Engine&) = delete;

    std::mutex queueMutex_;
    std::queue<std::pair<std::string, std::string>> pendingMessages_;
    std::atomic<bool> running_{false};
    int surfaceWidth_ = 0;
    int surfaceHeight_ = 0;
};

} // namespace neonrift
