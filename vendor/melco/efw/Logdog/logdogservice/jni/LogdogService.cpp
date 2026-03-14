/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <iostream>
#include <string>

#include <mitsubishielectric/ahu/logdogd/1.0/ILogdogDaemonIf.h>
#include <mitsubishielectric/ahu/logdogd/1.0/ILogdogDaemonWrapper.h>

#include "JniWrapper.h"
#include "LogdogService.h"
#include "LogdogCyclic.h"
#include "LogConstants.h"
#include "ScopedJniEnv.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogservice {

using android::sp;
using android::wp;
using android::hardware::Return;
using android::hardware::hidl_string;
using android::hardware::hidl_death_recipient;
using android::hidl::base::V1_0::IBase;

using namespace mitsubishielectric::ahu::logdoglib;

/**
 * Variable holding a pointer to JavaVM.
 */
JavaVM *sJvm = NULL;

/**
 * Holding an instance ('this') of the caller's class.
 */
static jobject sObj = NULL;

/**
 * Holding jclass of the caller's class.
 */
static jclass sCls = NULL;

// Binder death notifier informing of LogdogDaemon death.
struct LogdogDaemonDeathRecipient : hidl_death_recipient {
    virtual void serviceDied( uint64_t cookie __unused, const wp<IBase>& who __unused) {
        LogdogCyclic::getInstance(LOGDOG_FID).write(
            LogdogCyclicData(LOGID_LSN_SERVICE_DIED_CALLED),
            LOG_LEVEL_INFO);

        mDaemonIf = nullptr;
    }
};

sp<LogdogDaemonDeathRecipient> mLogdogDaemonDied = nullptr;

/**
 * Acquires JNIEnv and jclass.
 *
 * @param env [out] JNIEnv
 * @param pCls [out] jclass
 */
int getEnvAndClass(std::unique_ptr<ScopedJniEnv>& env, jclass *pCls) {
    int res = JNI_OK;
    // checking parameter
    if(pCls == NULL) {
        LogdogCyclic::getInstance(LOGDOG_FID).write(
            LogdogCyclicData(LOGID_LSN_GET_ENV_AND_CLASS_ERROR),
            LOG_LEVEL_WARN);
        res = JNI_ERR;
    }
    else {
        // getting JNIEnv out of holding JavaVM
        env = std::unique_ptr<ScopedJniEnv>(new ScopedJniEnv(sJvm));
        if (env->getEnv() == nullptr) {
            res = JNI_ERR;
        } else {
            // getting caller's jclass
            *pCls = sCls;
        }
    }
    return res;
}

bool isDaemonIfAvailable() {
    if (mDaemonIf == nullptr) {
        return false;
    }
    return isDaemonIfNotGuarded();
}

bool isDaemonIfNotGuarded() {
    for (int count = 0; count < CHECK_IF_GUARD_MAX_COUNT; count++) {
        if (!gjni.ifIfGuarded) {
            LogdogCyclic::getInstance(LOGDOG_FID).write(
                LogdogCyclicData(LOGID_LSN_CONFIRMED_DAEMON_IF_NOT_GUARDED)
                .put(count)
                .make(), LOG_LEVEL_INFO);

            return true;
        }
        usleep(CHECK_IF_GUARD_SLEEP_INTERVAL * 1000);
    }

    LogdogCyclic::getInstance(LOGDOG_FID).write(
        LogdogCyclicData(LOGID_LSN_TIMEOUT_CHECKING_DAEMON_IF_GUARDED),
        LOG_LEVEL_INFO);

    gjni.ifIfGuarded = false;
    return true;
}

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
    LogdogCyclic::getInstance(LOGDOG_FID).write(
        LogdogCyclicData(LOGID_LSN_INIT_NATIVE_SERVICE)
        .put(isSystemReset)
        .put(needsCallback)
        .make(), LOG_LEVEL_INFO);

    // (1) Saving env and class variables for callback to Java layer
    if (sObj == NULL) {
        sObj = env->NewGlobalRef(instance);
    }
    if (sCls == NULL) {
        sCls = (jclass)env->NewGlobalRef(env->FindClass(LOGDOG_SERVICE_CONTROLLER_CLASS_NAME));
    }

    // (2) Establishes connection to Logdog daemon interface.
    bool result = false;
    if (isDaemonIfNotGuarded()) {
        result = createLogdogDaemonInterface(isSystemReset, needsCallback);
    }
    return result;
}

/**
 * Establishes connection to Logdog daemon interface:
 * (1) calling ILogdogDaemonWrapper.createLogdogDaemonInterface() to pass own callback class and to get a new ILogdogDaemon I/F
 * (2) receiving a new ILogdogDaemon I/F in the lambda callback function
 * (3) calling startInterface() to establish a bidirectional I/F in the lambda callback function
 *
 * @param isSystemReset [in] true if called on System reset, false otherwise
 * @param needsCallback [in] false if called on time update or by ISM (no callback needed), true otherwise
 * @return JNI_OK(0): success, JNI_ERR(-1): failure
 */
int createLogdogDaemonInterface(jboolean isSystemReset, jboolean needsCallback) {
    LogdogCyclic::getInstance(LOGDOG_FID).write(
        LogdogCyclicData(LOGID_LSN_CREATE_DAEMON_INTERFACE)
        .put(isSystemReset)
        .put(needsCallback)
        .make(), LOG_LEVEL_INFO);

    gjni.isSystemReset = isSystemReset;
    gjni.needsCallback = needsCallback;
    if ((mDaemonIf == nullptr) || gjni.isSystemReset || gjni.needsCallback) {
        gjni.ifIfGuarded = true;
        logdogd::V1_0::ILogdogDaemonWrapper::getService()->createLogdogDaemonInterface(mCallback,
            // lambda callback function
            [] (const jint result, const sp<logdogd::V1_0::ILogdogDaemonIf>& daemonif) {
                if (result == JNI_OK) {
                    // saves a new ILogdogDaemon I/F
                    mDaemonIf = daemonif;

                    if (mDaemonIf != nullptr) {
                        LogdogCyclic::getInstance(LOGDOG_FID).write(
                            LogdogCyclicData(LOGID_LSN_CALLBACK_CREATE_DAEMON_INTERFACE)
                            .put(gjni.isSystemReset)
                            .put(gjni.needsCallback)
                            .make(), LOG_LEVEL_INFO);

                        // calls startInterface() to establish bidirectional I/F
                        if (gjni.needsCallback) {
                            LogdogCyclic::getInstance(LOGDOG_FID).write(
                                LogdogCyclicData(LOGID_LSN_CALLING_START_INTERFACE)
                                .put(gjni.isSystemReset)
                                .make(), LOG_LEVEL_INFO);

                            mDaemonIf->startInterface(gjni.isSystemReset);
                        }
                        gjni.isWatchingDaemonActive = true;
                    }
                    else {
                        LogdogCyclic::getInstance(LOGDOG_FID).write(
                            LogdogCyclicData(LOGID_LSN_DAEMON_RETURNED_NULL_INTERFACE),
                            LOG_LEVEL_WARN);
                    }
                }
                else {
                    LogdogCyclic::getInstance(LOGDOG_FID).write(
                        LogdogCyclicData(LOGID_LSN_CREATE_DAEMON_INTERFACE_ERROR),
                        LOG_LEVEL_WARN);
                }
                gjni.ifIfGuarded = false;
            }
        );

        // Creates a binder death notifier for LogdogDaemon
        if (mLogdogDaemonDied == nullptr) {
            mLogdogDaemonDied = new LogdogDaemonDeathRecipient();
        }

        // Registers the death notifier
        if (mLogdogDaemonDied != nullptr) {
            mDaemonIf->linkToDeath(mLogdogDaemonDied, 0x451F /* cookie */);
        }
    }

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

    const char* charTagString = env->GetStringUTFChars(tagString, NULL);
    std::string strTagString = "";
    if (charTagString != nullptr) {
        strTagString = charTagString;
    }

    LogdogCyclic::getInstance(LOGDOG_FID).write(
        LogdogCyclicData(LOGID_LSN_REQUEST_BACKUP)
        .put(triggerKind)
        .put(outputKind)
        .put(priority)
        .put(isInterrupt)
        .put(LOG_STRING_MAX_LENGTH, strTagString)
        .make(), LOG_LEVEL_INFO);

    jint retval = JNI_ERR;
    if (isDaemonIfAvailable()) {
        mDaemonIf->requestBackup(triggerKind, outputKind, priority, isInterrupt, strTagString);
        retval = JNI_OK;
    }
    else {
        LogdogCyclic::getInstance(LOGDOG_FID).write(
            LogdogCyclicData(LOGID_LSN_REQUEST_BACKUP_ERROR),
            LOG_LEVEL_WARN);
    }
    env->ReleaseStringUTFChars(tagString, charTagString);
    return retval;
}

/**
 * Request for store EventLog to eMMC
 *
 * @param env [in] JNIEnv interface pointer
 * @param instance [in] pointer to implicit object (this) on Java side
 * @return JNI_OK(0): success, JNI_ERR(-1): failure
 */
JNIEXPORT jint JNICALL nativeBackupEventLog(JNIEnv *env, jobject instance) {
    LogdogCyclic::getInstance(LOGDOG_FID).write(
        LogdogCyclicData(LOGID_LSN_BACKUP_EVENT_LOG),
        LOG_LEVEL_INFO);

    jint retval = JNI_ERR;
    if (isDaemonIfAvailable()) {
        mDaemonIf->backupEventLog();
        retval = JNI_OK;
    }
    else {
        LogdogCyclic::getInstance(LOGDOG_FID).write(
            LogdogCyclicData(LOGID_LSN_BACKUP_EVENT_LOG_ERROR),
            LOG_LEVEL_WARN);
    }
    return retval;
}

/*
 * [Callback function from Logdog daemon] <br>
 * Notifies the client of the start of backup request.
 *
 * @param isStarted [in] Specifies whether backup started successfully (true) or unsuccessfully (false).  In the latter case, subsequent backup processing will not be executed.
 * @param enabledExtraInfo [in] Additional info to backup enabled
 * @param outputKind [in] Output media type for backup request
 * @param kindExtraInfo [in] Additional info to backup type
 * @param triggerKind [in] Backup trigger type
 * @param isShowPopup [in] Specify whether to display the popup (true) or not (false).
 */
Return<void> DaemonCallback::notifyBackupStart(const bool isStarted, const int enabledExtraInfo, const int outputKind, const int kindExtraInfo, const int triggerKind, const bool isShowPopup) {
    LogdogCyclic::getInstance(LOGDOG_FID).write(
        LogdogCyclicData(LOGID_LSN_NOTIFY_BACKUP_START)
        .put(isStarted)
        .put(enabledExtraInfo)
        .put(outputKind)
        .put(kindExtraInfo)
        .put(triggerKind)
        .put(isShowPopup)
        .make(), LOG_LEVEL_INFO);

    jint error = JNI_ERR;
    // getting JNIEnv pointer and jclass
    std::unique_ptr<ScopedJniEnv> jniEnv = nullptr;
    jclass jcls;
    if (getEnvAndClass(jniEnv, &jcls) == JNI_OK) {
        JNIEnv *env = jniEnv->getEnv();
        // getting jmethodID of the callback function
        jmethodID mid = env->GetMethodID(jcls, "notifyBackupStartCtrl", "(ZIIIIZ)V");
        if (mid) {
            // notifying the result
            env->CallVoidMethod(sObj, mid, isStarted, enabledExtraInfo, outputKind, kindExtraInfo, triggerKind, isShowPopup);
            error = JNI_OK;
        }
    }

    if (error == JNI_ERR) {
        LogdogCyclic::getInstance(LOGDOG_FID).write(
            LogdogCyclicData(LOGID_LSN_NOTIFY_BACKUP_START_ERROR),
            LOG_LEVEL_WARN);
    }
    return Return<void>();
}

/**
 * [Callback function from Logdog daemon] <br>
 * Notifies the controller of the nativeRequestBackup() result.
 *
 * @param isSuccess [in] Specifies whether backup is completed successfully (true) or unsuccessfully (false).
 * @param enabledExtraInfo [in] Additional info to backup enabled
 * @param outputKind [in] Output media type for backup request
 * @param kindExtraInfo [in] Additional info to backup type
 * @param triggerKind [in] Backup trigger type
 * @param directoryName [in] Directory name of the acquired log
 * @param isShowPopup [in] Specify whether to display the popup (true) or not (false).
 */
Return<void> DaemonCallback::notifyBackupResult(const bool isSuccess, const int enabledExtraInfo, const int outputKind, const int kindExtraInfo, const int triggerKind, const hidl_string& fileName, const bool isShowPopup) {
    LogdogCyclic::getInstance(LOGDOG_FID).write(
        LogdogCyclicData(LOGID_LSN_NOTIFY_BACKUP_RESULT)
        .put(isSuccess)
        .put(enabledExtraInfo)
        .put(outputKind)
        .put(kindExtraInfo)
        .put(triggerKind)
        .put(LOG_STRING_MAX_LENGTH, fileName)
        .put(isShowPopup)
        .make(), LOG_LEVEL_INFO);

    jint error = JNI_ERR;
    // getting JNIEnv pointer and jclass
    std::unique_ptr<ScopedJniEnv> jniEnv = nullptr;
    jclass jcls;
    if (getEnvAndClass(jniEnv, &jcls) == JNI_OK) {
        JNIEnv *env = jniEnv->getEnv();
        jstring jFileName = env->NewStringUTF(fileName.c_str());
        // getting jmethodID of the callback function
        jmethodID mid = env->GetMethodID(jcls, "notifyBackupResultCtrl", "(ZIIIILjava/lang/String;Z)V");
        if (mid) {
            // notifying the result
            env->CallVoidMethod(sObj, mid, isSuccess, enabledExtraInfo, outputKind, kindExtraInfo, triggerKind, jFileName, isShowPopup);
            error = JNI_OK;
        }
        env->DeleteLocalRef(jFileName);
    }

    if (error == JNI_ERR) {
        LogdogCyclic::getInstance(LOGDOG_FID).write(
            LogdogCyclicData(LOGID_LSN_NOTIFY_BACKUP_RESULT_ERROR),
            LOG_LEVEL_WARN);
    }
    return Return<void>();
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
    LogdogCyclic::getInstance(LOGDOG_FID).write(
        LogdogCyclicData(LOGID_LSN_REQUEST_SCREEN_CAPTURE)
        .put(outputKind)
        .make(), LOG_LEVEL_INFO);

    jint retval = JNI_ERR;
    if (isDaemonIfAvailable()) {
        mDaemonIf->requestScreenshot(outputKind);
        retval = JNI_OK;
    }
    else {
        LogdogCyclic::getInstance(LOGDOG_FID).write(
            LogdogCyclicData(LOGID_LSN_REQUEST_SCREEN_CAPTURE_ERROR),
            LOG_LEVEL_WARN);
    }
    return retval;
}

/**
 * [Callback function from Logdog daemon] <br>
 * Notifies the controller of the RequestScreenshot() result
 *
 * @param isSuccess [in] Capturing screenshot completed successfully (true), unsuccessfully (false)
 * @param enabledExtraInfo [in] Additional info to backup enabled
 * @param outputKind [in] Output media type for screenshot
 * @param directoryName [in] Directory name of the captured screenshot
 * @param isShowPopup [in] Specify whether to display the popup (true) or not (false).
 */
Return<void> DaemonCallback::notifyRequestScreenshotResult(const bool isSuccess, const int enabledExtraInfo, const int outputKind, const hidl_string& directoryName, const bool isShowPopup) {
    LogdogCyclic::getInstance(LOGDOG_FID).write(
        LogdogCyclicData(LOGID_LSN_GET_SCREENSHOT_RESULT)
        .put(isSuccess)
        .put(enabledExtraInfo)
        .put(outputKind)
        .put(LOG_STRING_MAX_LENGTH, directoryName)
        .put(isShowPopup)
        .make(), LOG_LEVEL_INFO);

    jint error = JNI_ERR;
    // getting JNIEnv pointer and jclass
    std::unique_ptr<ScopedJniEnv> jniEnv = nullptr;
    jclass jcls;
    if (getEnvAndClass(jniEnv, &jcls) == JNI_OK) {
        JNIEnv *env = jniEnv->getEnv();
        jstring jDirectoryName = env->NewStringUTF(directoryName.c_str());
        // getting jmethodID of the callback function
        jmethodID mid = env->GetMethodID(jcls, "notifyGetScreenshotResultCtrl", "(ZIILjava/lang/String;Z)V");
        if (mid) {
            // notifying the result
            env->CallVoidMethod(sObj, mid, isSuccess, enabledExtraInfo, outputKind, jDirectoryName, isShowPopup);
            error = JNI_OK;
        }
        env->DeleteLocalRef(jDirectoryName);
    }

    if (error == JNI_ERR) {
        LogdogCyclic::getInstance(LOGDOG_FID).write(
            LogdogCyclicData(LOGID_LSN_GET_SCREENSHOT_RESULT_ERROR),
            LOG_LEVEL_WARN);
    }

    return Return<void>();
}

/**
 * Native implementation of the service method notifyTimeUpdate()
 *
 * @param env [in] JNIEnv interface pointer
 * @param instance [in] pointer to implicit object (this) on Java side
 * @return JNI_OK(0): success, JNI_ERR(-1): failure
 */
JNIEXPORT jint JNICALL nativeNotifyTimeUpdate(JNIEnv *env, jobject instance) {
    LogdogCyclic::getInstance(LOGDOG_FID).write(
        LogdogCyclicData(LOGID_LSN_NOTIFY_TIME_UPDATE),
        LOG_LEVEL_INFO);

    jint retval = JNI_ERR;
    if (isDaemonIfAvailable()) {
        mDaemonIf->notifyTimeUpdate();
        retval = JNI_OK;
    }
    else {
        LogdogCyclic::getInstance(LOGDOG_FID).write(
            LogdogCyclicData(LOGID_LSN_NOTIFY_TIME_UPDATE_ERROR),
            LOG_LEVEL_WARN);
    }
    return retval;
}

/**
 * [Request function from Logdog daemon] <br>
 * Requests Logdog service to collect screencapture and/or system resource info
 *
 * @param requestNo [in] request number
 * @param needsScreenCapture [in] whether screen capture is needed
 * @param needsSystemResource [in] whether system resource is needed
 * @param isShipment [in] whether build image is shipment status or not
 */
Return<void> DaemonCallback::daemonReqCollectInfo(const int requestNo, const bool needsScreenCapture, const bool needsSystemResource, const bool isShipment) {
    LogdogCyclic::getInstance(LOGDOG_FID).write(
        LogdogCyclicData(LOGID_LSN_DAEMON_REQUEST_COLLECT_INFO)
        .put(requestNo)
        .make(), LOG_LEVEL_INFO);

    jint error = JNI_ERR;
    // getting JNIEnv pointer and jclass
    std::unique_ptr<ScopedJniEnv> jniEnv = nullptr;
    jclass jcls;
    if (getEnvAndClass(jniEnv, &jcls) == JNI_OK) {
        JNIEnv *env = jniEnv->getEnv();
        // getting jmethodID of the callback function
        jmethodID mid = env->GetMethodID(jcls, "daemonReqCollectInfoCtrl", "(IZZZ)V");
        if (mid) {
            // notifying the result
             env->CallVoidMethod(sObj, mid, requestNo, needsScreenCapture, needsSystemResource, isShipment);
            error = JNI_OK;
        }
    }

    if (error == JNI_ERR) {
        LogdogCyclic::getInstance(LOGDOG_FID).write(
            LogdogCyclicData(LOGID_LSN_DAEMON_REQUEST_COLLECT_INFO_ERROR),
            LOG_LEVEL_INFO);
    }

    return Return<void>();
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

    const char* charInfoDirName = env->GetStringUTFChars(infoDirName, NULL);
    std::string strInfoDirName = "";
    if (charInfoDirName != nullptr) {
        strInfoDirName = charInfoDirName;
    }

    LogdogCyclic::getInstance(LOGDOG_FID).write(
        LogdogCyclicData(LOGID_LSN_NOTIFY_COLLECTED_INFO)
        .put(requestNo)
        .put(LOG_STRING_MAX_LENGTH, strInfoDirName)
        .make(), LOG_LEVEL_INFO);

    jint retval = JNI_ERR;
    if (isDaemonIfAvailable()) {
        mDaemonIf->notifyCollectInfo(requestNo, strInfoDirName);
        retval = JNI_OK;
    }
    else {
        LogdogCyclic::getInstance(LOGDOG_FID).write(
            LogdogCyclicData(LOGID_LSN_NOTIFY_COLLECTED_INFO_ERROR),
            LOG_LEVEL_INFO);
    }
    env->ReleaseStringUTFChars(infoDirName, charInfoDirName);
    return retval;
}

/**
 * Requests Firewall service manager to open/close the port for the pin ruleset
 *
 * @param open [in] true: open the port, false: close the port
 */
Return<void> DaemonCallback::requestPinRuleset(const bool open) {
    LogdogCyclic::getInstance(LOGDOG_FID).write(
        LogdogCyclicData(LOGID_LSN_REQUEST_PIN_RULESET)
        .put(open)
        .make(), LOG_LEVEL_INFO);

    jint error = JNI_ERR;
    // getting JNIEnv pointer and jclass
    std::unique_ptr<ScopedJniEnv> jniEnv = nullptr;
    jclass jcls;
    if (getEnvAndClass(jniEnv, &jcls) == JNI_OK) {
        JNIEnv *env = jniEnv->getEnv();
        // getting jmethodID of the callback function

        jmethodID mid = env->GetMethodID(jcls, "requestPinRulesetCtrl", "(Z)V");
        if (mid) {
            // notifying the result
            env->CallVoidMethod(sObj, mid, open);
            error = JNI_OK;
        }

    }
    if (error == JNI_ERR) {
        LogdogCyclic::getInstance(LOGDOG_FID).write(
            LogdogCyclicData(LOGID_LSN_REQUEST_PIN_RULESET_ERROR),
            LOG_LEVEL_INFO);
    }

    return Return<void>();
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
    LogdogCyclic::getInstance(LOGDOG_FID).write(
        LogdogCyclicData(LOGID_LSN_NOTIFY_PIN_RULESET_RESULT)
        .put(open)
        .put(result)
        .make(), LOG_LEVEL_INFO);

    jint retval = JNI_ERR;
    if (isDaemonIfAvailable()) {
        mDaemonIf->notifyPinRulesetResult(open, result);
        retval = JNI_OK;
    }
    else {
        LogdogCyclic::getInstance(LOGDOG_FID).write(
            LogdogCyclicData(LOGID_LSN_NOTIFY_PIN_RULESET_RESULT_ERROR),
            LOG_LEVEL_WARN);
    }
    return retval;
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
    LogdogCyclic::getInstance(LOGDOG_FID).write(
        LogdogCyclicData(LOGID_LSN_SET_EXTLOGGING_ENABLED)
        .put(enabled)
        .make(), LOG_LEVEL_INFO);

    jint retval = JNI_ERR;
    if (isDaemonIfAvailable()) {
        mDaemonIf->setExtLoggingEnabled(enabled);
        retval = JNI_OK;
    }
    else {
        LogdogCyclic::getInstance(LOGDOG_FID).write(
            LogdogCyclicData(LOGID_LSN_SET_EXTLOGGING_ENABLED_ERROR),
            LOG_LEVEL_WARN);
    }
    return retval;
}

/**
 * Native implementation of the service method getExtLoggingEnabled()
 *
 * @param env [in] JNIEnv interface pointer
 * @param instance [in] pointer to implicit object (this) on Java side
 * @return JNI_OK(0): success, JNI_ERR(-1): failure
 */
JNIEXPORT jint JNICALL nativeGetExtLoggingEnabled(JNIEnv *env, jobject instance) {
    LogdogCyclic::getInstance(LOGDOG_FID).write(
        LogdogCyclicData(LOGID_LSN_GET_EXTLOGGING_ENABLED),
        LOG_LEVEL_INFO);

    jint retval = JNI_ERR;
    if (isDaemonIfAvailable()) {
        mDaemonIf->getExtLoggingEnabled();
        retval = JNI_OK;
    }
    else {
        LogdogCyclic::getInstance(LOGDOG_FID).write(
            LogdogCyclicData(LOGID_LSN_GET_EXTLOGGING_ENABLED_ERROR),
            LOG_LEVEL_WARN);
    }
    return retval;
}

/**
 * [Callback function from Logdog daemon] <br>
 * Notifies the client of the value of External Logging Enabled
 *
 * @param enabled [in] External Logging enabled
 */
Return<void> DaemonCallback::notifyExtLoggingEnabled(const bool enabled) {
    LogdogCyclic::getInstance(LOGDOG_FID).write(
        LogdogCyclicData(LOGID_LSN_NOTIFY_EXTLOGGING_ENABLED)
        .put(enabled)
        .make(), LOG_LEVEL_INFO);

    jint error = JNI_ERR;
    // getting JNIEnv pointer and jclass
    std::unique_ptr<ScopedJniEnv> jniEnv = nullptr;
    jclass jcls;
    if (getEnvAndClass(jniEnv, &jcls) == JNI_OK) {
        JNIEnv *env = jniEnv->getEnv();
        // getting jmethodID of the callback function
        jmethodID mid = env->GetMethodID(jcls, "notifyExtLoggingEnabledCtrl", "(Z)V");
        if (mid) {
            // notifying the result
            env->CallVoidMethod(sObj, mid, enabled);
            error = JNI_OK;
        }
    }

    if (error == JNI_ERR) {
        LogdogCyclic::getInstance(LOGDOG_FID).write(
            LogdogCyclicData(LOGID_LSN_NOTIFY_EXTLOGGING_ENABLED_ERROR),
            LOG_LEVEL_WARN);
    }

    return Return<void>();
}

/**
 * Starts infinite loop for watching Logdog daemon state
 *
 * @return JNI_OK(0): success, JNI_ERR(-1): failure
 */
JNIEXPORT jint JNICALL nativeStartWatchingDaemonState(JNIEnv *env, jobject instance) {
    LogdogCyclic::getInstance(LOGDOG_FID).write(
        LogdogCyclicData(LOGID_LSN_START_WATCHING_DAEMON_STATE)
        .put(gjni.isLoopStarted)
        .make(), LOG_LEVEL_INFO);

    if (gjni.isLoopStarted) {
        return JNI_OK;
    }

    gjni.isLoopStarted = true;
    while (true) {
        if (gjni.isWatchingDaemonActive) {
            if (mDaemonIf == nullptr) {
                LogdogCyclic::getInstance(LOGDOG_FID).write(
                    LogdogCyclicData(LOGID_LSN_RESTART_DAEMON_INTERFACE),
                    LOG_LEVEL_INFO);

                // waiting for logdogd initialization procedure will be completed
                usleep(1000 * 1000);

                // reconnecting logdogd
                // in this case only logdogd has been crashed (not of System reset case)
                if (isDaemonIfNotGuarded()) {
                    createLogdogDaemonInterface(false, true);
                }
            }
        }
        usleep(WATCHING_DAEMON_STATE_INTERVAL * 1000);
    }
}

// new callback interfaces (Daemon --> Service): not yet implemented
Return<void> DaemonCallback::notifyLogStartResult(const bool result, const int kindExtraInfo, const bool isShowPopup) {
    LogdogCyclic::getInstance(LOGDOG_FID).write(
        LogdogCyclicData(LOGID_LSN_NOTIFY_BACKUP_START)
        .put(result)
        .put(kindExtraInfo)
        .put(true)
        .make(), LOG_LEVEL_INFO);

    jint error = JNI_ERR;
    // getting JNIEnv pointer and jclass
    std::unique_ptr<ScopedJniEnv> jniEnv = nullptr;
    jclass jcls;
    if (getEnvAndClass(jniEnv, &jcls) == JNI_OK) {
        JNIEnv *env = jniEnv->getEnv();
        // getting jmethodID of the callback function
        jmethodID mid = env->GetMethodID(jcls, "notifyBackupStartCtrlDiag", "(ZIZ)V");
        if (mid) {
            // notifying the result
            env->CallVoidMethod(sObj, mid, result, kindExtraInfo, isShowPopup);
            error = JNI_OK;
        }
    }

    if (error == JNI_ERR) {
        LogdogCyclic::getInstance(LOGDOG_FID).write(
            LogdogCyclicData(LOGID_LSN_NOTIFY_BACKUP_START_ERROR),
            LOG_LEVEL_WARN);
    }
    return Return<void>();
}
Return<void> DaemonCallback::notifyLogEndResult(const bool logResult, const bool moveResult, const int outputKind, const int kindExtraInfo, const hidl_string& fileName, const bool isShowPopup, const bool isBackupSkipped) {
    LogdogCyclic::getInstance(LOGDOG_FID).write(
        LogdogCyclicData(LOGID_LSN_NOTIFY_BACKUP_RESULT)
        .put(logResult)
        .put(moveResult)
        .put(outputKind)
        .put(kindExtraInfo)
        .put(LOG_STRING_MAX_LENGTH, fileName)
        .put(true)
        .put(isBackupSkipped)
        .make(), LOG_LEVEL_INFO);

    jint error = JNI_ERR;
    // getting JNIEnv pointer and jclass
    std::unique_ptr<ScopedJniEnv> jniEnv = nullptr;
    jclass jcls;
    if (getEnvAndClass(jniEnv, &jcls) == JNI_OK) {
        JNIEnv *env = jniEnv->getEnv();
        jstring jFileName = env->NewStringUTF(fileName.c_str());
        // getting jmethodID of the callback function
        jmethodID mid = env->GetMethodID(jcls, "notifyBackupResultCtrlDiag", "(ZZIILjava/lang/String;ZZ)V");
        if (mid) {
            // notifying the result
            env->CallVoidMethod(sObj, mid, logResult, moveResult, outputKind, kindExtraInfo, jFileName, isShowPopup, isBackupSkipped);
            error = JNI_OK;
        }
        env->DeleteLocalRef(jFileName);
    }

    if (error == JNI_ERR) {
        LogdogCyclic::getInstance(LOGDOG_FID).write(
            LogdogCyclicData(LOGID_LSN_NOTIFY_BACKUP_RESULT_ERROR),
            LOG_LEVEL_WARN);
    }
    return Return<void>();
}
Return<void> DaemonCallback::notifyScreenCaptureEndResult(const bool result, const int outputKind, const hidl_string& fileName, const bool isShowPopup) {
    LogdogCyclic::getInstance(LOGDOG_FID).write(
        LogdogCyclicData(LOGID_LSN_GET_SCREENSHOT_RESULT)
        .put(result)
        .put(outputKind)
        .put(LOG_STRING_MAX_LENGTH, fileName)
        .put(true)
        .make(), LOG_LEVEL_INFO);

    jint error = JNI_ERR;
    // getting JNIEnv pointer and jclass
    std::unique_ptr<ScopedJniEnv> jniEnv = nullptr;
    jclass jcls;
    if (getEnvAndClass(jniEnv, &jcls) == JNI_OK) {
        JNIEnv *env = jniEnv->getEnv();
        jstring jDirectoryName = env->NewStringUTF(fileName.c_str());
        // getting jmethodID of the callback function
        jmethodID mid = env->GetMethodID(jcls, "notifyGetScreenshotResultCtrlDiag", "(ZILjava/lang/String;Z)V");
        if (mid) {
            // notifying the result
            env->CallVoidMethod(sObj, mid, result, outputKind, jDirectoryName, isShowPopup);
            error = JNI_OK;
        }
        env->DeleteLocalRef(jDirectoryName);
    }

    if (error == JNI_ERR) {
        LogdogCyclic::getInstance(LOGDOG_FID).write(
            LogdogCyclicData(LOGID_LSN_GET_SCREENSHOT_RESULT_ERROR),
            LOG_LEVEL_WARN);
    }

    return Return<void>();
}

Return<void> DaemonCallback::notifyPeriodicLoggingTimeout(const int periodicTimeout) {
    LogdogCyclic::getInstance(LOGDOG_FID).write(
        LogdogCyclicData(LOGID_LSN_NOTIFY_PERIODIC_LOGGING_TIMEOUT)
        .put(periodicTimeout)
        .put(true)
        .make(), LOG_LEVEL_INFO);

    jint error = JNI_ERR;
    // getting JNIEnv pointer and jclass
    std::unique_ptr<ScopedJniEnv> jniEnv = nullptr;
    jclass jcls;
    if (getEnvAndClass(jniEnv, &jcls) == JNI_OK) {
        JNIEnv *env = jniEnv->getEnv();
        // getting jmethodID of the callback function
        jmethodID mid = env->GetMethodID(jcls, "notifyPeriodicLoggingTimeoutDiag", "(I)V");
        if (mid) {
            // notifying the result
            env->CallVoidMethod(sObj, mid, periodicTimeout);
            error = JNI_OK;
        }
    }

    if (error == JNI_ERR) {
        LogdogCyclic::getInstance(LOGDOG_FID).write(
            LogdogCyclicData(LOGID_LSN_NOTIFY_PERIODIC_LOGGING_TIMEOUT_ERROR),
            LOG_LEVEL_WARN);
    }
    return Return<void>();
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
    LogdogCyclic::getInstance(LOGDOG_FID).write(
        LogdogCyclicData(LOGID_LSN_JNI_ON_LOAD),
        LOG_LEVEL_INFO);

    int retval = JNI_ERR;

    sJvm = vm;
    JNIEnv* env;
    if (vm->GetEnv(reinterpret_cast<void**>(&env), JNI_VERSION_1_6) != JNI_OK) {
        LogdogCyclic::getInstance(LOGDOG_FID).write(
            LogdogCyclicData(LOGID_LSN_JNI_ON_LOAD_ERROR),
            LOG_LEVEL_WARN);
    }
    else {
        auto clazz = FindClassOrDie(env, LOGDOG_SERVICE_CONTROLLER_CLASS_NAME);
        gjni.LogdogServiceController.mClass = MakeGlobalRefOrDie(env, clazz);
        RegisterMethodsOrDie(env, LOGDOG_SERVICE_CONTROLLER_CLASS_NAME, gMethodTable, METHODS_NUM(gMethodTable));
        retval = JNI_VERSION_1_6;
    }
    mCallback = new DaemonCallback();
    LogdogCyclic::getInstance(LOGDOG_FID).initialize();
    return retval;
}

} // namespace logdogservice
} // namespace ahu
} // namespace mitsubishielectric
