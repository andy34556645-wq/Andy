#include <jni.h>
#include <cmath>
#include <cstdint>

namespace {
struct TomatoState {
    std::uint32_t seed = 0x7f4a7c15u;
};

float clamp01(float x) {
    return x < 0.f ? 0.f : (x > 1.f ? 1.f : x);
}
}

extern "C" JNIEXPORT jlong JNICALL
Java_com_ejemplo_tomate_TomateEngine_nativeCreate(JNIEnv*, jclass) {
    return reinterpret_cast<jlong>(new TomatoState());
}

extern "C" JNIEXPORT void JNICALL
Java_com_ejemplo_tomate_TomateEngine_nativeDestroy(JNIEnv*, jclass, jlong handle) {
    delete reinterpret_cast<TomatoState*>(handle);
}

extern "C" JNIEXPORT void JNICALL
Java_com_ejemplo_tomate_TomateEngine_nativeFrame(
        JNIEnv* env, jclass, jlong handle, jfloat seconds, jboolean talking, jfloatArray output) {
    if (handle == 0 || output == nullptr || env->GetArrayLength(output) < 4) return;

    const float t = seconds;
    const float blinkPhase = std::fmod(t, 3.7f);
    const float blink = blinkPhase > 3.47f
            ? clamp01((3.7f - blinkPhase) / 0.11f) * clamp01((blinkPhase - 3.47f) / 0.11f)
            : 0.f;
    const float mouth = talking ? 0.5f + 0.5f * std::sin(t * 15.f) : 0.f;
    const float tilt = std::sin(t * 1.4f) * 2.2f;
    const float pupil = std::sin(t * 0.8f) * 1.3f;
    const jfloat frame[4] = {1.f - blink * 0.9f, mouth, tilt, pupil};
    env->SetFloatArrayRegion(output, 0, 4, frame);
}
