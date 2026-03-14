/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "events_jni_log.h"
#include "touch_events_jni.h"
#include "libtouchmonitor/libTouchMonitor.h"
#include "libtouchmonitor/ITouchEventListener.h"
#include <linux/input.h>
#include <string>
#include <vector>
#include "ThreadPool.h"

namespace libTouchMonitor = com::mitsubishielectric::ahu::touchmonitordaemon;
using namespace com::mitsubishielectric::ahu::common;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace fcaeventnotificationservice {

JNIEnv* gJNIEnv = nullptr;
// Worker thread attached to Java VM used to call java methods.
std::shared_ptr<ThreadPool> gJavaThread;

jobject gTouchMonitorAdapterInstance;
jmethodID gOnTouchEvent = nullptr;

class TouchEventListener : public libTouchMonitor::ITouchEventListener {
    public:
    void onTouchEvent(const std::vector<input_event>& events) {
        auto lambda = [events]() {

            std::vector<jint> codes;
            std::vector<jlong> values;

            for (const auto& event : events)
            {
                codes.push_back(static_cast<jint>(event.code));
                values.push_back(static_cast<jlong>(event.value));
            }

            jintArray eventCodes = gJNIEnv->NewIntArray(codes.size());
            jlongArray eventValues = gJNIEnv->NewLongArray(values.size());
            gJNIEnv->SetIntArrayRegion(eventCodes, 0, codes.size(), codes.data());
            gJNIEnv->SetLongArrayRegion(eventValues, 0, values.size(), values.data());

            gJNIEnv->CallVoidMethod(gTouchMonitorAdapterInstance, gOnTouchEvent,
                    eventCodes, eventValues);
        };
        gJavaThread->push(lambda);
    }
};

std::unique_ptr<libTouchMonitor::ITouchMonitor> mTouchMonitorInstance;
std::shared_ptr<TouchEventListener> mTouchEventListener;

} // namespace fcaeventnotificationservice
} // namespace ahu
} // namespace mitsubishielectric
} // namespace com

using namespace com::mitsubishielectric::ahu::fcaeventnotificationservice;

std::string gClassName = "com/mitsubishielectric/ahu/appservice/fcaeventnotificationservice/handlers/TouchEventsHandler";

JNIEXPORT void JNICALL initializeConnection(JNIEnv* env, jobject obj) {
    gTouchMonitorAdapterInstance = static_cast<jobject>(env->NewGlobalRef(obj));

    mTouchMonitorInstance = libTouchMonitor::ITouchMonitor::create();
    mTouchEventListener = std::make_shared<TouchEventListener>();

    if (mTouchMonitorInstance && mTouchEventListener) {
        mTouchMonitorInstance->subscribe(mTouchEventListener);
    }
}

JNIEXPORT void JNICALL terminateConnection(JNIEnv* env, jobject ) {
    env->DeleteGlobalRef(gTouchMonitorAdapterInstance);

    if(mTouchMonitorInstance) {
        mTouchMonitorInstance->unsubscribe();
    }
}

JNIEXPORT jint JNI_OnLoad(JavaVM* jvm, void*) {
    EventsLog::InitializeEventsLogMessages();

    JNIEnv* env;
    if (jvm->GetEnv(reinterpret_cast<void**>(&env), JNI_VERSION_1_6) != JNI_OK) {
        MLOGE(FunctionID::event_notification_manager, EventsLog::LOG_ID_TOUCH_JENV_ERROR);
        return JNI_ERR;
    }

    // Find class. JNI_OnLoad is called from the correct class loader context for this to work.
    jclass localClassReference = env->FindClass(gClassName.c_str());

    if (localClassReference == nullptr) {
        MLOGE(FunctionID::event_notification_manager, EventsLog::LOG_ID_TOUCH_JAVA_CLASS_ERROR);
        return JNI_ERR;
    }

    // Register class' native methods.
    static const JNINativeMethod methods[] = {
        {"initializeConnection", "()V", reinterpret_cast<void*>(initializeConnection)},
        {"terminateConnection", "()V", reinterpret_cast<void*>(terminateConnection)},
    };
    int jniMethodsAmount = sizeof(methods) / sizeof(JNINativeMethod);
    int rc = env->RegisterNatives(localClassReference, methods, jniMethodsAmount);
    if (rc != JNI_OK) {
        MLOGE(FunctionID::event_notification_manager, EventsLog::LOG_ID_TOUCH_NATIVE_METHODS_ERROR);
        return rc;
    }

    // Initialize java methods
    gOnTouchEvent = env->GetMethodID(localClassReference, "onTouchEvent", "([I[J)V");

    // Start worker thread and attach it to the current jvm
    gJavaThread.reset(new ThreadPool(1));
    auto result = gJavaThread->push([jvm]() {
        JavaVMAttachArgs args = {JNI_VERSION_1_6, 0, 0};
        return jvm->AttachCurrentThread(&gJNIEnv, &args);
    });
    if (result.get() != JNI_OK) {
        MLOGE(FunctionID::event_notification_manager, EventsLog::LOG_ID_TOUCH_WORKER_THREAD_ERROR);
        return JNI_ERR;
    }

    return JNI_VERSION_1_6;
}

void JNI_OnUnload(JavaVM* jvm, void*)
{
    // Detach current worker thread from the current jvm
    auto result = gJavaThread->push([jvm]() { return jvm->DetachCurrentThread(); });
    result.wait();

    gJavaThread.reset();
    EventsLog::TerminateEventsLogMessages();
}
