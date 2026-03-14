/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "events_jni_log.h"
#include "key_events_jni.h"
#include "IExternalInputKeyServiceClient.h"
#include "ExternalInputKeyListener.h"
#include "libExternalInputKey.h"
#include "ThreadPool.h"

namespace libKeyMonitor = com::mitsubishielectric::ahu::extinpkey;
using namespace com::mitsubishielectric::ahu::common;
namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace fcaeventnotificationservice {

JNIEnv* gJNIEnv = nullptr;
// Worker thread attached to Java VM used to call java methods.
std::shared_ptr<ThreadPool> gJavaThread;

jobject gKeyEventsHandlerInstance;
jmethodID gOnKeyEventJavaMethod = nullptr;

class KeyListener : public libKeyMonitor::IKeyListener {
    public:
    int onKeyPress(const libKeyMonitor::EKey key, const libKeyMonitor::EKeyPriority priority,
            const libKeyMonitor::EKeyEvent keyEvent) {
        auto lambda = [key, priority, keyEvent]() {

            gJNIEnv->CallVoidMethod(gKeyEventsHandlerInstance, gOnKeyEventJavaMethod,
                    static_cast<int>(key), static_cast<int>(priority), keyEvent);
        };
        gJavaThread->push(lambda);

        return 0;
    }
};

std::unique_ptr<libKeyMonitor::IExternalInputKeyServiceClient> mEisClient;
std::shared_ptr<KeyListener> mKeyListener;

} // namespace fcaeventnotificationservice
} // namespace ahu
} // namespace mitsubishielectric
} // namespace com

using namespace com::mitsubishielectric::ahu::fcaeventnotificationservice;

JNIEXPORT void JNICALL startMonitoring(JNIEnv* env, jobject obj) {
    gKeyEventsHandlerInstance = static_cast<jobject>(env->NewGlobalRef(obj));

    if (mEisClient && mKeyListener) {
        mEisClient->subscribeMonitorAllKeys(mKeyListener.get());

        // do not subscribe to unsupported keys
        mEisClient->unsubscribeMonitorKey(libKeyMonitor::EKey::TUNE_SCROLL, mKeyListener.get());
        mEisClient->unsubscribeMonitorKey(libKeyMonitor::EKey::VOLUME, mKeyListener.get());
    }
}

JNIEXPORT void JNICALL stopMonitoring(JNIEnv* env, jobject ) {
    env->DeleteGlobalRef(gKeyEventsHandlerInstance);

    if(mEisClient) {
        mEisClient->unsubscribeMonitorAllKeys(mKeyListener.get());
    }
}

JNIEXPORT jint JNI_OnLoad(JavaVM* jvm, void*) {
    EventsLog::InitializeEventsLogMessages();

    JNIEnv* env;
    if (jvm->GetEnv(reinterpret_cast<void**>(&env), JNI_VERSION_1_6) != JNI_OK) {
        MLOGE(FunctionID::event_notification_manager, EventsLog::LOG_ID_KEY_JENV_ERROR);
        return JNI_ERR;
    }

    jclass localClassReference = env->FindClass(
            "com/mitsubishielectric/ahu/appservice/fcaeventnotificationservice/handlers/KeyEventsHandler");

    if (localClassReference == nullptr) {
        MLOGE(FunctionID::event_notification_manager, EventsLog::LOG_ID_KEY_JAVA_CLASS_ERROR);
        return JNI_ERR;
    }

    // Register native methods
    static const JNINativeMethod methods[] = {
        {"startMonitoring", "()V", reinterpret_cast<void*>(startMonitoring)},
        {"stopMonitoring", "()V", reinterpret_cast<void*>(stopMonitoring)},
    };

    int rc = env->RegisterNatives(localClassReference, methods,
            sizeof(methods) / sizeof(JNINativeMethod));
    if (rc != JNI_OK) {
        MLOGE(FunctionID::event_notification_manager, EventsLog::LOG_ID_KEY_NATIVE_METHODS_ERROR);
        return rc;
    }

    // Initialize java methods
    gOnKeyEventJavaMethod = env->GetMethodID(localClassReference, "onKeyEvent", "(III)V");

    // Start worker thread and attach it to the current jvm
    gJavaThread.reset(new ThreadPool(1));
    auto result = gJavaThread->push([jvm]() {
        JavaVMAttachArgs args = {JNI_VERSION_1_6, 0, 0};
        return jvm->AttachCurrentThread(&gJNIEnv, &args);
    });
    if (result.get() != JNI_OK) {
        MLOGE(FunctionID::event_notification_manager, EventsLog::LOG_ID_KEY_WORKER_THREAD_ERROR);
        return JNI_ERR;
    }

    libKeyMonitor::InitializeLibExternalInputKeyLogMessages();
    mEisClient = libKeyMonitor::IExternalInputKeyServiceClient::create();
    mKeyListener = std::make_shared<KeyListener>();

    return JNI_VERSION_1_6;
}

void JNI_OnUnload(JavaVM* jvm, void*)
{
    // Detach current worker thread from the current jvm
    auto result = gJavaThread->push([jvm]() { return jvm->DetachCurrentThread(); });
    result.wait();

    gJavaThread.reset();

    libKeyMonitor::TerminateLibExternalInputKeyLogMessages();
    EventsLog::TerminateEventsLogMessages();
}
