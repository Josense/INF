#include <hermes/hermes.h>
#include <jni.h>
#include <jsi/jsi.h>

namespace jsi = facebook::jsi;

// JavaScript 调用 nativeAdd 时，Hermes 同步进入这个 C++ 函数。
static jsi::Value add(jsi::Runtime& runtime, const jsi::Value&,
                      const jsi::Value* args, size_t count) {
    if (count != 2 || !args[0].isNumber() || !args[1].isNumber()) {
        throw jsi::JSError(runtime, "nativeAdd expects two numbers");
    }
    return jsi::Value(args[0].getNumber() + args[1].getNumber());
}

// JNI 仅负责从 Android 启动示例。JS 和 C++ 之间通过 JSI 通信。
extern "C" JNIEXPORT jdouble JNICALL
Java_com_josense_inf_jsi_JsiDemo_run(
        JNIEnv* env, jobject, jint a, jint b) {
    try {
        // 每次演示在同一线程内创建、使用和释放独立的 runtime。
        auto runtime = facebook::hermes::makeHermesRuntime();
        auto nativeAdd = jsi::Function::createFromHostFunction(
                *runtime, jsi::PropNameID::forAscii(*runtime, "nativeAdd"), 2, add);
        auto global = runtime->global();
        global.setProperty(*runtime, "nativeAdd", std::move(nativeAdd));
        global.setProperty(*runtime, "a", a);
        global.setProperty(*runtime, "b", b);

        auto script = std::make_shared<jsi::StringBuffer>("nativeAdd(a, b)");
        return runtime->evaluateJavaScript(script, "add.js").asNumber();
    } catch (const std::exception& error) {
        env->ThrowNew(env->FindClass("java/lang/IllegalStateException"), error.what());
        return 0;
    }
}
