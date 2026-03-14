/////////////////////////////////////////////////////////////////
/// Copyright (C) 2018-2018 ThunderSoft Co., Ltd.
/// All rights reserved.
/////////////////////////////////////////////////////////////////
/// @file     IapNativeCallback.h
/// @brief    iap server callback interface
/// @details  iap server callback interface
/// @version 1.0
/// @author  wangbaoli
/// @date    2018-06-13
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-13               wangbaoli         Create.
/////////////////////////////////////////////////////////////////

#include "IapNativeCallback.h"
#include <binder/IPCThreadState.h>
#include <binder/Parcel.h>
#include <cutils/compiler.h>
#include <cutils/properties.h>
#include <utils/Atomic.h>
#include <utils/String16.h>
#include <utils/threads.h>
#include "../iap2service/common/TypeConvert.h"
#include "../iap2service/1.0/iapservice/util/Iap2Log.h"

static const char *TAG = "iap_NativeCallBack";

IapNativeCallback::IapNativeCallback() { mJclazz = NULL; }

IapNativeCallback::~IapNativeCallback() {}

Return<void> IapNativeCallback::onIapEventNotify(int32_t deviceID, uint32_t infoType,
                                                 uint32_t infoData1, uint32_t infiData2) {
    Iap2Log::d("onIapEventNotify deviceID = %d ,infoType = %d,data1 = %u,data2 = %u", deviceID,
             infoType, infoData1, infiData2);
    bool needsDetach = true;
    JNIEnv *mJniEnv = getJNIEnv(&needsDetach);

    if (mJniEnv == NULL) {
        Iap2Log::e("onIapEventNotify callback,bug mJniEnv is null!");
        return Void();
    }

    if (mJclazz == NULL) {
        Iap2Log::e("onIapEventNotify find class is null!");
        return Void();
    }

    jmethodID javaCallback = mJniEnv->GetStaticMethodID(mJclazz, "onIapEventNotify", "(IIJJ)V");

    if (javaCallback == NULL) {
        Iap2Log::e("onIapEventNotify get method is null!");
        return Void();
    }

    mJniEnv->CallStaticVoidMethod(mJclazz, javaCallback, deviceID, static_cast<int>(infoType),
                                  infoData1, infiData2);

    if (needsDetach) {
        Iap2Log::e("onIapEventNotify needs detach!");
        detachJNI();
    }
    return Void();
}
Return<void> IapNativeCallback::onEapRecvDataNotify(int32_t deviceID, uint16_t sessionID,
                                                    const hidl_vec<uint8_t> &data,
                                                    uint32_t datalen) {
    Iap2Log::d("onEapRecvDataNotify sessionID = %d", sessionID);
    bool needsDetach = true;
    JNIEnv *mJniEnv = getJNIEnv(&needsDetach);

    if (mJniEnv == NULL) {
        Iap2Log::e("onEapRecvDataNotify callback,bug mJniEnv is null!");
        return Void();
    }

    if (mJclazz == NULL) {
        Iap2Log::e("onEapRecvDataNotify find class is null!");
        return Void();
    }

    jmethodID javaCallback = mJniEnv->GetStaticMethodID(mJclazz, "onEapRecvDataNotify", "(I[BI)V");

    if (javaCallback == NULL) {
        Iap2Log::e("onEapRecvDataNotify get method is null!");
        return Void();
    }

    jbyteArray jbarray = mJniEnv->NewByteArray(datalen);
    uint8_t *buffer = new uint8_t[datalen + 1];
    if (buffer == nullptr) {
        Iap2Log::e("onEapRecvDataNotify new data buffer failed!!!");
        return Void();
    }
    memset(buffer, 0, datalen + 1);
    TypeConvert::vecInt8ToChar(data, reinterpret_cast<char *>(buffer), datalen);
    mJniEnv->SetByteArrayRegion(jbarray, 0, datalen, reinterpret_cast<jbyte *>(buffer));
    mJniEnv->CallStaticVoidMethod(mJclazz, javaCallback, deviceID, jbarray,
                                  static_cast<int>(sessionID));
    mJniEnv->DeleteLocalRef(jbarray);
    delete[] buffer;
    if (needsDetach) {
        Iap2Log::e("onEapRecvDataNotify needs detach!");
        detachJNI();
    }
    return Void();
}

Return<void> IapNativeCallback::onIpodEvent(int32_t deviceID, uint32_t infoType,
                                            const hidl_vec<uint8_t> &buffer, uint32_t buflen) {
    Iap2Log::d("onIpodEvent deviceID = %d,infoType = %d", deviceID, infoType);
    bool needsDetach = true;
    JNIEnv *mJniEnv = getJNIEnv(&needsDetach);

    if (mJniEnv == NULL) {
        Iap2Log::e("onIpodEvent callback,bug mJniEnv is null!");
        return Void();
    }

    if (mJclazz == NULL) {
        Iap2Log::e("onIpodEvent find class is null!");
        return Void();
    }

    jmethodID javaCallback =
        mJniEnv->GetStaticMethodID(mJclazz, "onIpodEvent", "(Ljava/lang/String;II)V");

    if (javaCallback == NULL) {
        Iap2Log::e("onIpodEvent get method is null!");
        return Void();
    }
    uint8_t *tmpBuffer = new uint8_t[buflen + 1];
    if (tmpBuffer == nullptr) {
        Iap2Log::e("onEapRecvDataNotify new data buffer failed!!!");
        return Void();
    }
    memset(tmpBuffer, 0, buflen + 1);
    TypeConvert::vecInt8ToChar(buffer, reinterpret_cast<char *>(tmpBuffer), buflen);
    jstring str_arg = mJniEnv->NewStringUTF(reinterpret_cast<char *>(tmpBuffer));
    mJniEnv->CallStaticVoidMethod(mJclazz, javaCallback, str_arg, static_cast<int>(infoType),
                                  deviceID);
    mJniEnv->DeleteLocalRef(str_arg);
    delete[] tmpBuffer;
    if (needsDetach) {
        Iap2Log::e("onIpodEvent needs detach!");
        detachJNI();
    }
    return Void();
}

Return<void> IapNativeCallback::onRouteGuidanceEvent(int32_t deviceID, uint32_t routeGuidanceState,
                                            uint32_t routeGuidanceManeuverTotalCount,
                                            const hidl_vec<uint8_t> &currentRoadName,
                                            uint32_t currentRoadNameLen
                                            ) {
    Iap2Log::d("onRouteGuidanceEvent  currentRoadNameLen = %d ", currentRoadNameLen);
    bool needsDetach = true;
    JNIEnv *mJniEnv = getJNIEnv(&needsDetach);

    if (mJniEnv == NULL) {
        Iap2Log::e("onRouteGuidanceEvent callback,bug mJniEnv is null!");
        return Void();
    }

    if (mJclazz == NULL) {
        Iap2Log::e("onRouteGuidanceEvent find class is null!");
        return Void();
    }

    jmethodID javaCallback =
        mJniEnv->GetStaticMethodID(mJclazz, "onRouteGuidanceEvent", "(Ljava/lang/String;III)V");

    if (javaCallback == NULL) {
        Iap2Log::e("onRouteGuidanceEvent get method is null!");
        return Void();
    }

    jstring str_currentRoadName = NULL;
    uint8_t *tmpCurrentRoadName = NULL;

    if (currentRoadNameLen > 0) {
        tmpCurrentRoadName = new uint8_t[currentRoadNameLen + 1];
        if (tmpCurrentRoadName == nullptr) {
            Iap2Log::e("onRouteGuidanceEvent new tmpCurrentRoadName buffer failed!!!");
            return Void();
        }
        memset(tmpCurrentRoadName, 0, currentRoadNameLen + 1);
        TypeConvert::vecInt8ToChar(currentRoadName, reinterpret_cast<char *>(tmpCurrentRoadName),
            currentRoadNameLen);
        str_currentRoadName = mJniEnv->NewStringUTF(reinterpret_cast<char *>(tmpCurrentRoadName));
    }

    mJniEnv->CallStaticVoidMethod(mJclazz, javaCallback, str_currentRoadName,
                                routeGuidanceState, routeGuidanceManeuverTotalCount,
                                     deviceID);

    if (currentRoadNameLen > 0) {
        mJniEnv->DeleteLocalRef(str_currentRoadName);
        delete[] tmpCurrentRoadName;
    }

    if (needsDetach) {
        Iap2Log::e("onRouteGuidanceEvent needs detach!");
        detachJNI();
    }
    return Void();
}

Return<void> IapNativeCallback::onRouteGuidanceManeuverEvent(int32_t deviceID,
                                uint32_t maneuverType,
                                const hidl_vec<uint8_t> &distanceBetweenManeuverDisplayString,
                                uint32_t distanceBetweenManeuverDisplayStringLen,
                                uint32_t distanceBetweenManeuverDisplayUnits,
                                uint32_t drivingSide,
                                uint32_t junctionElementExitAngle) {
    Iap2Log::d("onRouteGuidanceManeuverEvent  = %d ",
        distanceBetweenManeuverDisplayStringLen);
    bool needsDetach = true;
    JNIEnv *mJniEnv = getJNIEnv(&needsDetach);

    if (mJniEnv == NULL) {
        Iap2Log::d("onRouteGuidanceManeuverEvent callback,bug mJniEnv is null!");
        return Void();
    }

    if (mJclazz == NULL) {
        Iap2Log::e("onRouteGuidanceManeuverEvent find class is null!");
        return Void();
    }

    jmethodID javaCallback =
        mJniEnv->GetStaticMethodID(mJclazz, "onRouteGuidanceManeuverEvent",
            "(Ljava/lang/String;[II)V");

    if (javaCallback == NULL) {
        Iap2Log::e("onRouteGuidanceManeuverEvent get method is null!");
        return Void();
    }

    int tempBuffer[4];
    tempBuffer[0] = maneuverType;
    tempBuffer[1] = distanceBetweenManeuverDisplayUnits;
    tempBuffer[2] = drivingSide;
    tempBuffer[3] = junctionElementExitAngle;

    jintArray jiarray = mJniEnv->NewIntArray(4);
    mJniEnv->SetIntArrayRegion(jiarray, 0, 4, reinterpret_cast<jint *>(tempBuffer));

    jstring str_distanceBetweenManeuverDisplayString = NULL;
    uint8_t *tmpDistanceBetweenManeuverDisplayString = NULL;

    if (distanceBetweenManeuverDisplayStringLen > 0) {
        tmpDistanceBetweenManeuverDisplayString = new uint8_t[distanceBetweenManeuverDisplayStringLen + 1];
        if (tmpDistanceBetweenManeuverDisplayString == nullptr) {
            Iap2Log::e("new tmpDistanceBetweenManeuverDisplayString buffer failed!!!");
            return Void();
        }
        memset(tmpDistanceBetweenManeuverDisplayString, 0, distanceBetweenManeuverDisplayStringLen + 1);

        TypeConvert::vecInt8ToChar(
            distanceBetweenManeuverDisplayString,
            reinterpret_cast<char *>(tmpDistanceBetweenManeuverDisplayString),
            distanceBetweenManeuverDisplayStringLen);
        str_distanceBetweenManeuverDisplayString =
        mJniEnv->NewStringUTF(reinterpret_cast<char *>(tmpDistanceBetweenManeuverDisplayString));
        Iap2Log::e("After TypeConvert tmpDistanceBetweenManeuverDisplayString");
    }

    mJniEnv->CallStaticVoidMethod(mJclazz, javaCallback,
                                    str_distanceBetweenManeuverDisplayString,
                                    jiarray,
                                    deviceID);
    mJniEnv->DeleteLocalRef(jiarray);
    Iap2Log::e("After CallStaticVoidMethod");
    if (distanceBetweenManeuverDisplayStringLen > 0) {
        mJniEnv->DeleteLocalRef(str_distanceBetweenManeuverDisplayString);
        delete[] tmpDistanceBetweenManeuverDisplayString;
    }

    if (needsDetach) {
        Iap2Log::e("onRouteGuidanceManeuverEvent needs detach!");
        detachJNI();
    }
    return Void();
}

Return<void> IapNativeCallback::onCallStateEvent(int32_t deviceID, uint32_t status,
                                            const hidl_vec<uint8_t> &remoteId, uint32_t remoteIdLen,
                                            const hidl_vec<uint8_t> &displayName, uint32_t displayNameLen,
                                            const hidl_vec<uint8_t> &uuid, uint32_t uuidLen,
                                            uint64_t startTimestamp, bool isConferenced) {
    Iap2Log::d("onCallStateEvent remoteIdLen = %d %d %d", remoteIdLen, displayNameLen, uuidLen);
    bool needsDetach = true;
    JNIEnv *mJniEnv = getJNIEnv(&needsDetach);

    if (mJniEnv == NULL) {
        Iap2Log::d("onCallStateEvent callback,bug mJniEnv is null!");
        return Void();
    }

    if (mJclazz == NULL) {
        Iap2Log::e("onCallStateEvent find class is null!");
        return Void();
    }

    jmethodID javaCallback =
        mJniEnv->GetStaticMethodID(mJclazz, "onCallStateEvent",
            "(ILjava/lang/String;Ljava/lang/String;JZ)V");

    if (javaCallback == NULL) {
        Iap2Log::e("onCallStateEvent get method is null!");
        return Void();
    }

    // displayName.
    jstring str_displayname = NULL;
    uint8_t *tmpDisplayNameBuffer = NULL;

    if (displayNameLen > 0) {
        tmpDisplayNameBuffer = new uint8_t[displayNameLen + 1];
        if (tmpDisplayNameBuffer == nullptr) {
            Iap2Log::e("onCallStateEvent new DisplayName buffer failed!!!");
            return Void();
        }
        memset(tmpDisplayNameBuffer, 0, displayNameLen + 1);
        TypeConvert::vecInt8ToChar(displayName, reinterpret_cast<char *>(tmpDisplayNameBuffer), displayNameLen);
        str_displayname = mJniEnv->NewStringUTF(reinterpret_cast<char *>(tmpDisplayNameBuffer));
    }

    // uuid.
    jstring str_uuid = NULL;
    uint8_t *tmpUuidBuffer = NULL;

    if (uuidLen > 0) {
        tmpUuidBuffer = new uint8_t[uuidLen + 1];
        if (tmpUuidBuffer == nullptr) {
            Iap2Log::e("onCallStateEvent new Uuid buffer failed!!!");
            return Void();
        }
        memset(tmpUuidBuffer, 0, uuidLen + 1);
        TypeConvert::vecInt8ToChar(uuid, reinterpret_cast<char *>(tmpUuidBuffer), uuidLen);
        str_uuid = mJniEnv->NewStringUTF(reinterpret_cast<char *>(tmpUuidBuffer));
    }

    int deviceId_status = 0;
    deviceId_status = (deviceID << 8) | status;

    mJniEnv->CallStaticVoidMethod(mJclazz, javaCallback, deviceId_status, str_displayname,
         str_uuid, startTimestamp, isConferenced);

    if (displayNameLen > 0) {
        mJniEnv->DeleteLocalRef(str_displayname);
        delete[] tmpDisplayNameBuffer;
    }

    if (uuidLen > 0) {
        mJniEnv->DeleteLocalRef(str_uuid);
        delete[] tmpUuidBuffer;
    }

    if (needsDetach) {
        Iap2Log::e("onCallStateEvent needs detach!");
        detachJNI();
    }
    return Void();
}

void IapNativeCallback::setJNIEnv(jclass clazz) { mJclazz = clazz; }

JNIEnv *IapNativeCallback::getJNIEnv(bool *needsDetach) {
    *needsDetach = false;
    JNIEnv *env = AndroidRuntime::getJNIEnv();

    if (env == NULL) {
        JavaVMAttachArgs args = {JNI_VERSION_1_4, NULL, NULL};
        JavaVM *vm = AndroidRuntime::getJavaVM();
        int result = vm->AttachCurrentThread(&env, reinterpret_cast<void *>(&args));

        if (result != JNI_OK) {
            Iap2Log::d("thread attach failed: %#x", result);
            return NULL;
        }

        *needsDetach = true;
    }

    return env;
}

void IapNativeCallback::detachJNI() {
    JavaVM *vm = AndroidRuntime::getJavaVM();
    int result = vm->DetachCurrentThread();

    if (result != JNI_OK) {
        Iap2Log::e("thread detach failed: %#x", result);
    }
}
