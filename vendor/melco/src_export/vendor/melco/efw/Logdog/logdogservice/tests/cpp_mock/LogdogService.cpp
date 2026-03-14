/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <iostream>
#include <string>

#include "LogdogService.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogservice {

/**
 * Variable holding a pointer to JavaVM.
 */
JavaVM *sJvm = NULL;

bool extLoggingEnabled;

/**
 * Holding an instance ('this') of the caller's class.
 */
static jobject sObj = NULL;

/**
 * Holding jclass of the caller's class.
 */
static jclass sCls = NULL;

/**
 * (1) Sets caller's instance and class to variables. <br>
 * (2) Establishes connection to Logdog daemon interface.
 *
 * @param env [in] JNIEnv interface pointer
 * @param instance [in] pointer to implicit object ('this') on Java side
 * @param isSystemReset [in] true if called on System reset, false otherwise
 * @param needsCallback [in] false if called on time update or by ISM (no callback needed), true otherwise
 * @return JNI_OK(0): success, JNI_ERR(-1): failure
 */
JNIEXPORT jint JNICALL nativeInitNativeService(JNIEnv *env, jobject instance, jboolean isSystemReset, jboolean needsCallback) {
    return JNI_OK;
}

////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
// Interface methods to Logdog daemon
////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
/**
 * Requests LogdogDaemon for dumping Snapshot log
 *
 * @param env [in] JNIEnv interface pointer
 * @param instance [in] pointer to implicit object (this) on Java side
 * @param triggerKind [in] Backup trigger type
 * @param outputKind [in] Output media type for backup request
 * @param priority [in] priority in which log acquisition will be processed (PRIORITY_RESET, PRIORITY_HIGH, PRIORITY_LOW)
 * @param isInterrupt [in] true: current log processing will be interrupted with this request (only effective if priority = RESET)
 * @param tagString [in] string to be used as the postfix of the Snapshot Log file name
 * @return JNI_OK(0): success, JNI_ERR(-1): failure
 */
JNIEXPORT jint JNICALL nativeRequestBackup(JNIEnv *env, jobject instance, jint triggerKind, jint outputKind, jint priority, jboolean isInterrupt, jstring tagString) {
    if (outputKind == 5)
        return JNI_ERR;
    return JNI_OK;
}

/**
 * Request for store EventLog to eMMC
 *
 * @param env [in] JNIEnv interface pointer
 * @param instance [in] pointer to implicit object (this) on Java side
 * @return JNI_OK(0): success, JNI_ERR(-1): failure
 */
JNIEXPORT jint JNICALL nativeBackupEventLog(JNIEnv *env, jobject instance) {
    return JNI_OK;
}

/**
 * Requests LogdogDaemon for processing screen capture image
 *
 * @param env [in] JNIEnv interface pointer
 * @param instance [in] pointer to implicit object (this) on Java side
 * @param outputKind [in] Output media type for screenshot
 * @return JNI_OK(0): success, JNI_ERR(-1): failure
 */
JNIEXPORT jint JNICALL nativeRequestScreenshot(JNIEnv *env, jobject instance, jint outputKind) {
    if (outputKind == 5)
        return JNI_ERR;
    return JNI_OK;
}

/**
 * Native implementation of the service method notifyTimeUpdate()
 *
 * @param env [in] JNIEnv interface pointer
 * @param instance [in] pointer to implicit object (this) on Java side
 * @return JNI_OK(0): success, JNI_ERR(-1): failure
 */
JNIEXPORT jint JNICALL nativeNotifyTimeUpdate(JNIEnv *env, jobject instance) {
    jint retval = JNI_OK;
    static int counter = 0;

    if (counter % 2 == 1)
        retval = JNI_ERR;
    counter++;
    return retval;
}

/**
 * Notifies collected info directory location to Logdog daemon.
 *
 * @param env [in] JNIEnv interface pointer
 * @param instance [in] pointer to implicit object (this) on Java side
 * @param requestNo [in] request number
 * @param infoDirName [in] system info directory name
 * @return JNI_OK(0): success, JNI_ERR(-1): failure
 */
JNIEXPORT jint JNICALL nativeNotifyCollectedInfo(JNIEnv *env, jobject instance, jint requestNo, jstring infoDirName) {
    if (requestNo == 5)
        return JNI_ERR;
    return JNI_OK;
}

/**
 * Native implementation of the service method NotifyPinRulesetResult()
 *
 * @param env [in] JNIEnv interface pointer
 * @param instance [in] pointer to implicit object (this) on Java side
 * @param open [in] true: open the port, false: close the port
 * @param result [in] Result of opening/closing ruleset
 * @return JNI_OK(0): success, JNI_ERR(-1): failure
 */
JNIEXPORT jint JNICALL nativeNotifyPinRulesetResult(JNIEnv *env, jobject instance, jboolean open, jboolean result) {
    if (!result)
        return JNI_ERR;
    return JNI_OK;
}

/**
 * Native implementation of the service method setExtLoggingEnabled()
 *
 * @param env [in] JNIEnv interface pointer
 * @param instance [in] pointer to implicit object (this) on Java side
 * @param enabled [in] External logging enabled
 * @return JNI_OK(0): success, JNI_ERR(-1): failure
 */
JNIEXPORT jint JNICALL nativeSetExtLoggingEnabled(JNIEnv *env, jobject instance, jboolean enabled) {
    extLoggingEnabled = enabled;
    if (enabled)
        return JNI_OK;
    return JNI_ERR;
}

/**
 * Native implementation of the service method getExtLoggingEnabled()
 *
 * @param env [in] JNIEnv interface pointer
 * @param instance [in] pointer to implicit object (this) on Java side
 * @return JNI_OK(0): success, JNI_ERR(-1): failure
 */
JNIEXPORT jint JNICALL nativeGetExtLoggingEnabled(JNIEnv *env, jobject instance) {
    if (extLoggingEnabled)
        return JNI_OK;
    return JNI_ERR;
}

/**
 * Starts infinite loop for watching Logdog daemon state
 *
 * @return JNI_OK(0): success, JNI_ERR(-1): failure
 */
JNIEXPORT jint JNICALL nativeStartWatchingDaemonState(JNIEnv *env, jobject instance) {
    return JNI_OK;
}

////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
// Preparation

/**
 * JNI method table
 */
static const JNINativeMethod gMethodTable[] = {
    {"nativeInitNativeService", "(ZZ)I", (void*)nativeInitNativeService},
    {"nativeRequestBackup", "(IIIZLjava/lang/String;)I", (void*)nativeRequestBackup},
    {"nativeBackupEventLog", "()I", (void*)nativeBackupEventLog},
    {"nativeRequestScreenshot", "(I)I", (void*)nativeRequestScreenshot},
    {"nativeNotifyTimeUpdate", "()I", (void*)nativeNotifyTimeUpdate},
    {"nativeNotifyCollectedInfo", "(ILjava/lang/String;)I", (void*)nativeNotifyCollectedInfo},
    {"nativeNotifyPinRulesetResult", "(ZZ)I", (void*)nativeNotifyPinRulesetResult},
    {"nativeSetExtLoggingEnabled", "(Z)I", (void*)nativeSetExtLoggingEnabled},
    {"nativeGetExtLoggingEnabled", "()I", (void*)nativeGetExtLoggingEnabled},
    {"nativeStartWatchingDaemonState", "()I", (void*)nativeStartWatchingDaemonState},
};

/**
 * Initialization procedure called when native library is loaded.
 *
 * @param vm [in] pointer to JavaVM objct
 * @param reserved [in] not in use
 * @return JNI_VERSION_1_6: JNI version required for native library, JNI_ERR: failure
 */
extern "C" jint JNI_OnLoad(JavaVM* vm, void* /*reserved*/) {
    int retval = JNI_ERR;

    sJvm = vm;
    JNIEnv* env;
    if (vm->GetEnv(reinterpret_cast<void**>(&env), JNI_VERSION_1_6) != JNI_OK) {
        // error
    }
    else {
        //auto clazz = FindClassOrDie(env, LOGDOG_SERVICE_CONTROLLER_CLASS_NAME);
        //gjni.LogdogServiceController.mClass = MakeGlobalRefOrDie(env, clazz);
        //RegisterMethodsOrDie(env, LOGDOG_SERVICE_CONTROLLER_CLASS_NAME, gMethodTable, METHODS_NUM(gMethodTable));

        jclass jni_class = env->FindClass("com/mitsubishielectric/ahu/efw/logdogservice/LogdogServiceController");
        env->RegisterNatives(jni_class, gMethodTable, METHODS_NUM(gMethodTable));

        retval = JNI_VERSION_1_6;
    }
    return retval;
}

} // namespace logdogservice
} // namespace ahu
} // namespace mitsubishielectric
