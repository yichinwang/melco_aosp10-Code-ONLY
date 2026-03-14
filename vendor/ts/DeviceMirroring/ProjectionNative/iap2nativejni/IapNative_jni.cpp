/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file     IapNative_jni.cpp
/// @brief    iap lib jni interface
/// @details  ap lib jni interface
/// @version 1.0
/// @author  wangbaoli
/// @date    2018-06-13
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-13               wangbaoli         Create.
/////////////////////////////////////////////////////////////////

#include <android/log.h>
#include <android_runtime/AndroidRuntime.h>
#include <assert.h>
#include <hidl/HidlSupport.h>
#include <hidl/LegacySupport.h>
#include <hidl/Status.h>
#include <jni.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <utils/misc.h>
#include <vendor/ts/iapinterface/iap2service/1.0/IIapInterface.h>
#include <vendor/ts/iapinterface/iap2service/1.0/IIapInterfaceCallback.h>
#include <vendor/ts/iapinterface/iap2service/1.0/types.h>
#include <list>
#include <vector>
#include "../iap2service/1.0/iapservice/iPod_CarPlay.h"
#include "../iap2service/common/TypeConvert.h"
#include "../iap2service/1.0/iapservice/util/Iap2Log.h"
#include "IapNativeCallback.h"
#include "IapNativeClient.h"

using ::android::sp;
using ::android::hardware::hidl_array;
using ::android::hardware::hidl_memory;
using ::android::hardware::hidl_string;
using ::android::hardware::hidl_vec;
using ::android::hardware::Return;
using ::android::hardware::Void;
using vendor::ts::iapinterface::iap2service::V1_0::IAP_KEY_TYPE_H;
using vendor::ts::iapinterface::iap2service::V1_0::IAP_PLAY_MODE_REPEAT_H;
using vendor::ts::iapinterface::iap2service::V1_0::IAP_PLAY_MODE_SHUFFLE_H;
using vendor::ts::iapinterface::iap2service::V1_0::IAPConfig_H;
using vendor::ts::iapinterface::iap2service::V1_0::IIapInterface;
using vendor::ts::iapinterface::iap2service::V1_0::IIapInterfaceCallback;
using vendor::ts::iapinterface::iap2service::V1_0::OOBBTPairingInfo_H;
using vendor::ts::iapinterface::iap2service::V1_0::CarPlayStartSessionInfo_H;

#ifdef __cplusplus
extern "C" {
#endif

using namespace android;

#define N_REFS 12 /*最大局部引用数量   虚拟机默认支持创建16个局部引用*/

#define IAP_JNIREG_CLASS "com/mitsubishielectric/ahu/appservice/smartprojection/ipod/IapNativeManager"
// #define IAP_JNIREG_CLASS  "com/mitsubishielectric/ahu/appservice/smartprojection/ipod/ipodjnitest/IapNativeManager"

#define IPOD_ID3_INFO_CLASS \
    "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Z"

#define IPOD_MEDIA_INFO_CLASS "(Ljava/util/ArrayList;IIIIIII)V"

#define CARPLAY_RECENT_INFO_CLASS "(Ljava/util/ArrayList;IIII)V"
#define CARPLAY_RECENT_LIST_CLASS \
    "(Ljava/lang/String;Ljava/lang/String;IILjava/lang/String;Ljava/lang/String;IJII)V"

#define CARPLAY_FAVORITE_INFO_CLASS "(Ljava/util/ArrayList;IIII)V"
#define CARPLAY_FAVORITE_LIST_CLASS \
    "(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;Ljava/lang/String;I)V"

static IapNativeClient *gIapNativeClient;
static sp<IIapInterface> gIapInterface;
static sp<IapNativeCallback> gIpodCallback;

JNIEnv *gJNIEnv;
jclass gJclazz;

static const char *TAG = "iap_nativeJni";

static void IapService_death() {
    Iap2Log::d("IapService_death called!");
    gIapInterface = nullptr;
    if (gIapNativeClient != nullptr) {
        gIapInterface = gIapNativeClient->getIapBinder();
        Iap2Log::d("IapService_death reconnect iapservice!");
    }
}

/**
 * @brief  iap binder init
 * @note
 * @retval
 */
static bool IapService_init() {
    if (gIapNativeClient != nullptr) {
        delete gIapNativeClient;
        gIapNativeClient = nullptr;
    }

    if (gIapNativeClient == nullptr) {
        gIapNativeClient = new IapNativeClient();
        gIapNativeClient->setServiceDeathListener(IapService_death);
        gIapInterface = gIapNativeClient->getIapBinder();
        Iap2Log::d("IapService_init getIapBinder done!");
    }

    if (gIpodCallback == nullptr) {
        gIpodCallback = new IapNativeCallback();
    }

    if (gIapNativeClient == nullptr || gIapInterface == nullptr) {
        Iap2Log::d("gIapNativeClient is null!");
        return false;
    }

    return gIapNativeClient->isConnect();
}

static void IapService_uninit() {
    if (gIapNativeClient != nullptr) {
        delete gIapNativeClient;
        gIapNativeClient = nullptr;
    }

    if (gIapNativeClient != nullptr) {
        delete gIapNativeClient;
        gIapNativeClient = nullptr;
    }

    if (gIpodCallback != nullptr) {
        gIpodCallback = nullptr;
    }

    if (gIapInterface != nullptr) {
        gIapInterface = nullptr;
    }

    Iap2Log::d("IapService_uninit called!");
}

/**
 * @brief
 * @note
 * @param  *env:
 * @param  *eapinfo:
 * @param  eapInfoArray:
 * @retval
 */
int analysisEapInfo(JNIEnv *env, EAPInfo_T *eapinfo, jobject eapInfoArray) {
    int ret = -1;

    if (eapinfo == nullptr) {
        Iap2Log::d("analysisEapInfo eapinfo is null!");
        return ret;
    }

    jclass cls_arraylist = env->GetObjectClass(eapInfoArray);

    if (cls_arraylist == nullptr) {
        Iap2Log::d("analysisEapInfo GetObjectClass arraylist is null!\n");
        return ret;
    }

    jmethodID arraylist_get = env->GetMethodID(cls_arraylist, "get", "(I)Ljava/lang/Object;");
    jmethodID arraylist_size = env->GetMethodID(cls_arraylist, "size", "()I");
    jint len = env->CallIntMethod(eapInfoArray, arraylist_size);

    for (int i = 0; i < len; i++) {
        jobject obj_eap = env->CallObjectMethod(eapInfoArray, arraylist_get, i);
        jclass cls_eap = env->GetObjectClass(obj_eap);
        // mEapId
        jfieldID mEapIdFieldID = env->GetFieldID(cls_eap, "mEapId", "I");
        jint mEapId = env->GetIntField(obj_eap, mEapIdFieldID);
        // mNativeTransportId
        jfieldID mNativeTransportIdFieldID = env->GetFieldID(cls_eap, "mNativeTransportId", "I");
        jint mNativeTransportId = env->GetIntField(obj_eap, mNativeTransportIdFieldID);
        // mEapMatchAction
        jfieldID mEapMatchActionFieldID = env->GetFieldID(cls_eap, "mEapMatchAction", "I");
        jint mEapMatchAction = env->GetIntField(obj_eap, mEapMatchActionFieldID);
        // mIsIap2ForNative
        jfieldID mIsIap2ForNativeFieldID = env->GetFieldID(cls_eap, "mIsIap2ForNative", "I");
        jint mIsIap2ForNative = env->GetIntField(obj_eap, mIsIap2ForNativeFieldID);
        // mSupportCarPlay
        jfieldID mSupportCarPlayFieldID = env->GetFieldID(cls_eap, "mSupportCarPlay", "I");
        jint mSupportCarPlay = env->GetIntField(obj_eap, mSupportCarPlayFieldID);
        // mEapName
        jfieldID mEapNameFieldID = env->GetFieldID(cls_eap, "mEapName", "Ljava/lang/String;");
        jstring mEapName = (jstring)env->GetObjectField(obj_eap, mEapNameFieldID);
        const char *c_mEapName = env->GetStringUTFChars(mEapName, JNI_FALSE);
        int len = strlen(c_mEapName) + 1;
        char *nameStr = new char[len + 1];

        if (nameStr == nullptr) {
            Iap2Log::d("analysisEapInfo new nameStr failed!");
            return ret;
        }

        memset(nameStr, 0, len + 1);
        strncpy(nameStr, c_mEapName, len);
        eapinfo[i].EAPName = reinterpret_cast<uint8_t *>(nameStr);
        eapinfo[i].EAPID = mEapId;
        eapinfo[i].NativeTransportID = mNativeTransportId;
        eapinfo[i].EAPMatchAction = mEapMatchAction;
        eapinfo[i].IsIAP2orNative = mIsIap2ForNative;
        eapinfo[i].SupportCarPlay = mSupportCarPlay;
        env->ReleaseStringUTFChars(mEapName, c_mEapName);
    }

    return len;
}

/**
 * @brief  create iapdevice to iaplib
 * @note
 * @param  *env:
 * @param  clazz:
 * @param  iapConfig: iap config paramter
 * @retval
 */
JNIEXPORT jint JNICALL native_Iap_CreateIapDevice(JNIEnv *env, jclass clazz, jobject iapConfig) {
    Iap2Log::d("native_Iap_CreateIapDevice called now!");
    int ret = -1;

    if (!((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
          (gIapInterface != nullptr))) {
        Iap2Log::d("connect iap service failed!");
        return ret;
    }

    IAPConfig_T miPodConfig;
    AccessoryInfo_T miPodAccessoryInfo;
    VehicleInfo_T miPodVehicleInfo;
    memset(&miPodConfig, 0, sizeof(IAPConfig_T));
    memset(&miPodAccessoryInfo, 0, sizeof(AccessoryInfo_T));
    memset(&miPodVehicleInfo, 0, sizeof(VehicleInfo_T));
    jclass iapConfigClass = env->GetObjectClass(iapConfig);

    if (iapConfigClass == nullptr) {
        Iap2Log::d("native_Iap_CreateIapDevice get object class failed!\n");
        return ret;
    }

    // deviceNode
    jfieldID deviceNodeFiledId =
        env->GetFieldID(iapConfigClass, "mDeviceNode", "Ljava/lang/String;");

    if (deviceNodeFiledId == nullptr) {
        Iap2Log::d("native_Iap_CreateIapDevice GetFieldID mDeviceNode filed!");
        return ret;
    }

    jstring deviceNode = (jstring)env->GetObjectField(iapConfig, deviceNodeFiledId);
    const char *c_DeviceNode = env->GetStringUTFChars(deviceNode, JNI_FALSE);
    miPodConfig.devNode = reinterpret_cast<const uint8_t *>(c_DeviceNode);
    // serial number
    jfieldID serialNumFileId = env->GetFieldID(iapConfigClass, "mSerialNum", "Ljava/lang/String;");

    if (serialNumFileId == nullptr) {
        Iap2Log::d("native_Iap_CreateIapDevice GetFieldID mSerialNum filed!");
        return ret;
    }

    jstring serialNum = (jstring)env->GetObjectField(iapConfig, serialNumFileId);
    const char *c_SerialNum = env->GetStringUTFChars(serialNum, JNI_FALSE);
    miPodConfig.serialNum = reinterpret_cast<const uint8_t *>(c_SerialNum);
    // mTransport
    jfieldID transportFiledId = env->GetFieldID(iapConfigClass, "mTransport", "I");

    if (transportFiledId == nullptr) {
        Iap2Log::d("native_Iap_CreateIapDevice GetFieldID mTransport filed!");
        return ret;
    }

    jint transport = env->GetIntField(iapConfig, transportFiledId);
    miPodConfig.transport = transport;
    // mConnectMode
    jfieldID connectModeFiledID = env->GetFieldID(iapConfigClass, "mConnectMode", "I");

    if (connectModeFiledID == nullptr) {
        Iap2Log::d("native_Iap_CreateIapDevice GetFieldID mConnectMode filed!");
        return ret;
    }

    jint connectMode = env->GetIntField(iapConfig, connectModeFiledID);
    miPodConfig.connectMode = connectMode;
    // isWirelessCarPlayActive
    jfieldID wirelessCPFiledID = env->GetFieldID(iapConfigClass, "mWirelessCarPlayActive", "I");

    if (wirelessCPFiledID == nullptr) {
        Iap2Log::d("native_Iap_CreateIapDevice GetFieldID isWirelessCarPlayActive filed!");
        return ret;
    }

    jint isWirelessCarPlayActive = env->GetIntField(iapConfig, wirelessCPFiledID);
    miPodConfig.isWirelessCarPlayActive = isWirelessCarPlayActive;
    // mIapPortNum
    jfieldID iapPortNumFileId = env->GetFieldID(iapConfigClass, "mIapPortNum", "I");

    if (iapPortNumFileId == nullptr) {
        Iap2Log::d("native_Iap_CreateIapDevice GetFieldID mIapPortNum filed!");
        return ret;
    }

    jint iapPortNum = env->GetIntField(iapConfig, iapPortNumFileId);
    miPodConfig.iapPortNum = iapPortNum;

    // mHubPortNum
    jfieldID hubPortNumFileId = env->GetFieldID(iapConfigClass, "mHubPortNum", "I");

    if (hubPortNumFileId == nullptr) {
        Iap2Log::d("native_Iap_CreateIapDevice GetFieldID mHubPortNum filed!");
        return ret;
    }
    jint hubPortNum = env->GetIntField(iapConfig, hubPortNumFileId);
    miPodConfig.hubPortNum = hubPortNum;

    // mAccessoryName
    jfieldID accessoryNameFileId =
        env->GetFieldID(iapConfigClass, "mAccessoryName", "Ljava/lang/String;");

    if (accessoryNameFileId == nullptr) {
        Iap2Log::d("native_Iap_CreateIapDevice GetFieldID mAccessoryName filed!");
        return ret;
    }

    jstring accessoryName = (jstring)env->GetObjectField(iapConfig, accessoryNameFileId);
    const char *c_AccessoryName = env->GetStringUTFChars(accessoryName, JNI_FALSE);
    miPodAccessoryInfo.Name = reinterpret_cast<const uint8_t *>(c_AccessoryName);
    // mAccessoryModel
    jfieldID accessoryModelFileId =
        env->GetFieldID(iapConfigClass, "mAccessoryModel", "Ljava/lang/String;");

    if (accessoryModelFileId == nullptr) {
        Iap2Log::d("native_Iap_CreateIapDevice GetFieldID mAccessoryModel filed!");
        return ret;
    }

    jstring accessoryModel = (jstring)env->GetObjectField(iapConfig, accessoryModelFileId);
    const char *c_AccessoryModel = env->GetStringUTFChars(accessoryModel, JNI_FALSE);
    miPodAccessoryInfo.Model = reinterpret_cast<const uint8_t *>(c_AccessoryModel);
    // mAccessoryManufacturer
    jfieldID accessoryManufacturerFileId =
        env->GetFieldID(iapConfigClass, "mAccessoryManufacturer", "Ljava/lang/String;");

    if (accessoryManufacturerFileId == nullptr) {
        Iap2Log::d("native_Iap_CreateIapDevice GetFieldID mAccessoryManufacturer filed!");
        return ret;
    }

    jstring manufacturer = (jstring)env->GetObjectField(iapConfig, accessoryManufacturerFileId);
    const char *c_AccessoryManufacturer = env->GetStringUTFChars(manufacturer, JNI_FALSE);
    miPodAccessoryInfo.Manufacturer = reinterpret_cast<const uint8_t *>(c_AccessoryManufacturer);
    // mAccessorySerialNumber
    jfieldID accessorySerialNumberFileId =
        env->GetFieldID(iapConfigClass, "mAccessorySerialNumber", "Ljava/lang/String;");

    if (accessorySerialNumberFileId == nullptr) {
        Iap2Log::d("native_Iap_CreateIapDevice GetFieldID mAccessoryManufacturer filed!");
        return ret;
    }

    jstring accessorySerialNum =
        (jstring)env->GetObjectField(iapConfig, accessorySerialNumberFileId);
    const char *c_AccessorySerialNum = env->GetStringUTFChars(accessorySerialNum, JNI_FALSE);
    miPodAccessoryInfo.SerialNumber = reinterpret_cast<const uint8_t *>(c_AccessorySerialNum);
    // mAccessoryPid
    jfieldID accessoryPid = env->GetFieldID(iapConfigClass, "mAccessoryPid", "I");

    if (accessoryPid == nullptr) {
        Iap2Log::d("native_Iap_CreateIapDevice GetFieldID mAccessoryPid filed!");
        return ret;
    }

    jint pid = env->GetIntField(iapConfig, accessoryPid);
    miPodAccessoryInfo.pid = pid;
    // mAccessoryVid
    jfieldID accessoryVid = env->GetFieldID(iapConfigClass, "mAccessoryVid", "I");

    if (accessoryVid == nullptr) {
        Iap2Log::d("native_Iap_CreateIapDevice GetFieldID mAccessoryVid filed!");
        return ret;
    }

    jint vid = env->GetIntField(iapConfig, accessoryVid);
    miPodAccessoryInfo.vid = vid;
    // mAccessoryFwVersion
    jfieldID accessoryFwVersionFileId =
        env->GetFieldID(iapConfigClass, "mAccessoryFwVersion", "Ljava/lang/String;");

    if (accessoryFwVersionFileId == nullptr) {
        Iap2Log::d("native_Iap_CreateIapDevice GetFieldID mAccessoryFwVersion filed!");
        return ret;
    }

    jstring accessoryFwVersion = (jstring)env->GetObjectField(iapConfig, accessoryFwVersionFileId);
    const char *c_accessoryFwVersion = env->GetStringUTFChars(accessoryFwVersion, JNI_FALSE);
    miPodAccessoryInfo.fw_ver.version = reinterpret_cast<const uint8_t *>(c_accessoryFwVersion);
    // mAccessoryHwVersion
    jfieldID accessoryHwVersionFileId =
        env->GetFieldID(iapConfigClass, "mAccessoryHwVersion", "Ljava/lang/String;");

    if (accessoryHwVersionFileId == nullptr) {
        Iap2Log::d("native_Iap_CreateIapDevice GetFieldID mAccessoryHwVersion filed!");
        return ret;
    }

    jstring accessoryHwVersion = (jstring)env->GetObjectField(iapConfig, accessoryHwVersionFileId);
    const char *c_accessoryHwVersion = env->GetStringUTFChars(accessoryHwVersion, JNI_FALSE);
    miPodAccessoryInfo.hw_ver.version = reinterpret_cast<const uint8_t *>(c_accessoryHwVersion);
    // mVehicleEngineType
    jfieldID vehicleEngineTypeFileID = env->GetFieldID(iapConfigClass, "mVehicleEngineType", "I");

    if (vehicleEngineTypeFileID == nullptr) {
        Iap2Log::d("native_Iap_CreateIapDevice GetFieldID mVehicleEngineType filed!");
        return ret;
    }

    jint vehicleEngineType = env->GetIntField(iapConfig, vehicleEngineTypeFileID);
    miPodVehicleInfo.EngineType = vehicleEngineType;
    // mVehicleDisplayName
    jfieldID vehicleDisplayNameFileId =
        env->GetFieldID(iapConfigClass, "mVehicleDisplayName", "Ljava/lang/String;");

    if (vehicleDisplayNameFileId == nullptr) {
        Iap2Log::d("native_Iap_CreateIapDevice GetFieldID mVehicleDisplayName filed!");
        return ret;
    }

    jstring vehicleDisplayName = (jstring)env->GetObjectField(iapConfig, vehicleDisplayNameFileId);
    const char *c_vehicleDisplayName = env->GetStringUTFChars(vehicleDisplayName, JNI_FALSE);
    miPodVehicleInfo.DisplayName = reinterpret_cast<const uint8_t *>(c_vehicleDisplayName);
    // mEapInfoNum
    jfieldID eapInfoNumFileID = env->GetFieldID(iapConfigClass, "mEapInfoNum", "I");

    if (eapInfoNumFileID == nullptr) {
        Iap2Log::d("native_Iap_CreateIapDevice GetFieldID mEapInfoNum filed!");
        return ret;
    }

    jint eapInfoNum = env->GetIntField(iapConfig, eapInfoNumFileID);
    miPodConfig.eapInfoNum = eapInfoNum;

    // mEapInfoList
    if (miPodConfig.eapInfoNum > 0) {
        EAPInfo_T *eapInfo = new EAPInfo_T[miPodConfig.eapInfoNum];

        if (eapInfo == nullptr) {
            Iap2Log::d("native_Iap_CreateIapDevice new eapinfog failed!\n");
            return ret;
        }

        jfieldID eapInfoFieldID =
            env->GetFieldID(iapConfigClass, "mEapInfoList", "Ljava/util/ArrayList;");
        jobject eapInfoArrayList = env->GetObjectField(iapConfig, eapInfoFieldID);
        int n = analysisEapInfo(env, eapInfo, eapInfoArrayList);

        if (n < 0) {
            Iap2Log::d("native_Iap_CreateIapDevice analysisEapInfo failed!");
            delete[] eapInfo;
            eapInfo = NULL;
            return ret;
        }

        miPodConfig.eapInfo = eapInfo;
    } else {
        miPodConfig.eapInfo = nullptr;
    }

    // mRouteGuidance
    jfieldID routeGuidanceFieldID =
        env->GetFieldID(iapConfigClass, "mRouteGuidance",
                        "Lcom/mitsubishielectric/ahu/appservice/smartprojection/ipod/IapDeviceConfig$RouteGuidance;");

    if (routeGuidanceFieldID == nullptr) {
        Iap2Log::d("native_Iap_CreateIapDevice routeGuidanceFieldID is null!");
        return ret;
    }

    jobject routeGuidance = env->GetObjectField(iapConfig, routeGuidanceFieldID);

    if (routeGuidance != nullptr) {
        RouteGuidanceDisplayInfo_T rg;
        memset(&rg, 0, sizeof(RouteGuidanceDisplayInfo_T));
        jclass rgClass = env->GetObjectClass(routeGuidance);
        // mMaxCurrentRoadNameLength
        jfieldID rg_maxCurrentRoadNameLengthField =
            env->GetFieldID(rgClass, "mMaxCurrentRoadNameLength", "I");
        jint mMaxCurrentRoadNameLength =
            env->GetIntField(routeGuidance, rg_maxCurrentRoadNameLengthField);
        rg.uMaxCurrentRoadNameLength = mMaxCurrentRoadNameLength;
        // mMaxDestinationNameLength
        jfieldID rg_maxDestinationNameLengthField =
            env->GetFieldID(rgClass, "mMaxDestinationNameLength", "I");
        jint mMaxDestinationNameLength =
            env->GetIntField(routeGuidance, rg_maxDestinationNameLengthField);
        rg.uMaxDestinationNameLength = mMaxDestinationNameLength;
        // mMaxAfterManeuverRoadNameLength
        jfieldID rg_maxAfterManeuverRoadNameLengthField =
            env->GetFieldID(rgClass, "mMaxAfterManeuverRoadNameLength", "I");
        jint mMaxAfterManeuverRoadNameLength =
            env->GetIntField(routeGuidance, rg_maxAfterManeuverRoadNameLengthField);
        rg.uMaxAfterManeuverRoadNameLength = mMaxAfterManeuverRoadNameLength;
        // mMaxManeuverDescriptionLength
        jfieldID rg_maxManeuverDescriptionLengthField =
            env->GetFieldID(rgClass, "mMaxManeuverDescriptionLength", "I");
        jint mMaxManeuverDescriptionLength =
            env->GetIntField(routeGuidance, rg_maxManeuverDescriptionLengthField);
        rg.uMaxManeuverDescriptionLength = mMaxManeuverDescriptionLength;
        // mMaxGuidanceManeuverCapacity
        jfieldID rg_maxGuidanceManeuverCapacityField =
            env->GetFieldID(rgClass, "mMaxGuidanceManeuverCapacity", "I");
        jint mMaxGuidanceManeuverCapacity =
            env->GetIntField(routeGuidance, rg_maxGuidanceManeuverCapacityField);
        rg.uMaxGuidanceManeuverCapacity = mMaxGuidanceManeuverCapacity;
        // mName
        jfieldID rg_mNameField = env->GetFieldID(rgClass, "mName", "Ljava/lang/String;");
        jstring mName = (jstring)env->GetObjectField(routeGuidance, rg_mNameField);
        const char *c_mName = env->GetStringUTFChars(mName, JNI_FALSE);
        int n = strlen(c_mName);
        memcpy(rg.sName, c_mName, n);
        env->ReleaseStringUTFChars(mName, c_mName);
        miPodConfig.routeGuidanceInfo = &rg;
    } else {
        Iap2Log::d("native_Iap_CreateIapDevice GetObjectField routeGuidance is null!\n");
        miPodConfig.routeGuidanceInfo = nullptr;
    }

    miPodConfig.accessoryInfo = &miPodAccessoryInfo;
    miPodConfig.vehicle = &miPodVehicleInfo;
    IAPConfig_H config;
    TypeConvert::IapConfigStruToHidlStru(miPodConfig, &config);
    Return<uint32_t> val = gIapInterface->Iap_CreateDevice(config, gIpodCallback);
    if (!val.isOk()) {
        Iap2Log::d("Iap_CreateDevice binder called failed!\n");
        ret = -1;
    } else {
        ret = val;
    }
    Iap2Log::d(
             "call native_Iap_CreateIapDevice now:transportMode = %d, devNode = %s, port = %d, ret = %d\n",
             miPodConfig.transport, miPodConfig.devNode, miPodConfig.iapPortNum, ret);

    if (miPodConfig.eapInfoNum > 0) {
        for (int i = 0; i < miPodConfig.eapInfoNum; i++) {
            if (miPodConfig.eapInfo->EAPName != nullptr) {
                delete[] miPodConfig.eapInfo->EAPName;
                miPodConfig.eapInfo->EAPName = nullptr;
            }
        }
    }
    TypeConvert::releaseIapConfigStru(&config);
    env->ReleaseStringUTFChars(deviceNode, c_DeviceNode);
    env->ReleaseStringUTFChars(serialNum, c_SerialNum);
    env->ReleaseStringUTFChars(accessoryName, c_AccessoryName);
    env->ReleaseStringUTFChars(accessoryModel, c_AccessoryModel);
    env->ReleaseStringUTFChars(manufacturer, c_AccessoryManufacturer);
    env->ReleaseStringUTFChars(accessorySerialNum, c_AccessorySerialNum);
    env->ReleaseStringUTFChars(accessoryFwVersion, c_accessoryFwVersion);
    env->ReleaseStringUTFChars(accessoryHwVersion, c_accessoryHwVersion);
    env->ReleaseStringUTFChars(vehicleDisplayName, c_vehicleDisplayName);
    return ret;
}

/**
 * @brief  check ipod device is create
 * @note
 * @param  *env:
 * @param  clazz:
 * @param  devnode:
 * @param  connectMode:
 * @param  portID:
 * @retval
 */
JNIEXPORT jint JNICALL native_Iap_isCreateIpodDevice(JNIEnv *env, jclass clazz, jstring devnode,
                                                     jint connectMode, jint portID) {
    Return<bool> bret = false;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        const char *cstrNode = env->GetStringUTFChars(devnode, JNI_FALSE);
        int len = strlen(cstrNode);
        hidl_vec<uint8_t> deviceNode;
        TypeConvert::charToVecInt8(cstrNode, len, deviceNode);
        bret = gIapInterface->Iap_isCreateDevice(deviceNode, connectMode, portID);
        if (!bret.isOk()) {
            Iap2Log::d("Iap_isCreateDevice called failed!\n");
            env->ReleaseStringUTFChars(devnode, cstrNode);
            deviceNode.resize(0);
            return -1;
        }
        env->ReleaseStringUTFChars(devnode, cstrNode);
        deviceNode.resize(0);
    } else {
        Iap2Log::d("connect iap service failed!");
    }
    return static_cast<bool>(bret) ? 0 : -1;
}

/**
 * @brief
 * @note
 * @retval
 */
JNIEXPORT jint JNICALL native_Iap_GetiAPVersion(JNIEnv *env, jclass clazz, jint handle) {
    Return<uint8_t> ret = 0;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        ret = gIapInterface->Iap_GetiAPVersion(handle);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_GetiAPVersion called failed!\n");
            return -1;
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return ret;
}

/**
 * @brief
 * @note
 * @param  *env:
 * @param  clazz:
 * @param  handle:
 * @retval
 */
JNIEXPORT jint JNICALL native_Iap_Init(JNIEnv *env, jclass clazz, jint handle) {
    Return<uint32_t> ret = 0;
    gJclazz = (jclass)env->NewGlobalRef(clazz);
    gIpodCallback->setJNIEnv(gJclazz);
    // gIapInterface->Iap_RegisterCallback(gIpodCallback);

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        ret = gIapInterface->Iap_Init(handle);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_Init called failed!\n");
            return -1;
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    Iap2Log::d("native_Iap_Init called ,resule = %d\n", static_cast<int>(ret));
    return ret;
}

/**
 * @brief
 * @note
 * @param  *env:
 * @param  thiz:
 * @param  handle:
 * @retval
 */
JNIEXPORT jint JNICALL native_Iap_Init_Auth(JNIEnv *env, jobject thiz, jint handle) {
    Return<uint32_t> ret = 0;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        ret = gIapInterface->Iap_Init_Auth(handle);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_Init_Auth called failed!\n");
            return -1;
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return ret;
}

/**
 * @brief
 * @note
 * @param  *env:
 * @param  thiz:
 * @param  handle:
 * @retval
 */
JNIEXPORT jint JNICALL native_Iap_Init_Play(JNIEnv *env, jobject thiz, jint handle) {
    Return<uint32_t> ret = 0;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        ret = gIapInterface->Iap_Init_Play(handle);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_Init_Play called failed!\n");
            return -1;
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return ret;
}

/**
 * @brief
 * @note
 * @param  *env:
 * @param  clazz:
 * @param  handle:
 * @retval
 */
JNIEXPORT jint JNICALL native_Iap_DeInit(JNIEnv *env, jclass clazz, jint handle) {
    Return<uint32_t> ret = 0;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        ret = gIapInterface->Iap_DeInit(handle);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_DeInit called failed!\n");
            return -1;
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return ret;
}

/**
 * @brief
 * @note
 * @param  *env:
 * @param  thiz:
 * @param  handle:
 * @retval
 */
JNIEXPORT jstring JNICALL native_Iap_GetDeviceName(JNIEnv *env, jobject thiz, jint handle) {
    jstring name = nullptr;
    int ret = -1;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        hidl_string resultStr;
        uint32_t res = 0;
        Return<void> val =
            gIapInterface->Iap_GetDeviceName(handle, [&](uint32_t result, const hidl_string &name) {
                res = result;
                resultStr = name;
            });
        if (!val.isOk()) {
            Iap2Log::d("native_Iap_GetDeviceName binder transaction failed!");
            return NULL;
        }
        if (res == IAP_RET_OK) {
            name = (env)->NewStringUTF(resultStr.c_str());
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }
    return name;
}

/**
 * @brief  control play by Key or TP
 * @note
 * @param  *env:
 * @param  clazz:
 * @param  handle:
 * @param  KeyValue:
 * @retval
 */
JNIEXPORT jint JNICALL native_Iap_PlayControl(JNIEnv *env, jclass clazz, jint handle,
                                              jint KeyValue) {
    Return<uint32_t> ret = 0;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        ret = gIapInterface->Iap_PlayControl(handle, (IAP_KEY_TYPE_H)KeyValue);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_PlayControl called failed!\n");
            return -1;
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return ret;
}

jstring char_to_jstring(JNIEnv *env, const char *str) {
    // jsize len = strlen(str);
    // jclass string_cls = env->FindClass("java/lang/String");
    // jstring string_encode = env->NewStringUTF("utf-8");
    // jmethodID string_construct = env->GetMethodID(string_cls, "<init>",
    // "([BLjava/lang/String;)V");
    // jbyteArray barr = env->NewByteArray(len);
    // char *tmpStr = const_cast<char *>(str);
    // env->SetByteArrayRegion(barr, 0, len, reinterpret_cast<jbyte *>(tmpStr));
    // jstring jni_string;
    // jni_string = (jstring)env->NewObject(string_cls, string_construct, barr, string_encode);
    // env->DeleteLocalRef(barr);
    // env->DeleteLocalRef(string_cls);
    // env->DeleteLocalRef(string_encode);

    // jsize len = strlen(str);
    // char* buf = (char*) malloc(len);
    // memcpy(buf,str,len);
    // jstring  jni_string = env->NewStringUTF(buf);
    // free(buf);
    jstring jni_string = env->NewStringUTF(str);
    return jni_string;
}

JNIEXPORT jint JNICALL native_Iap_PlaySong(JNIEnv *env, jclass clazz, jint handle,
                                           jint trackIndex) {
    Return<uint32_t> ret = 0;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        ret = gIapInterface->Iap_PlaySong(handle, trackIndex);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_PlaySong called failed!\n");
            return -1;
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return ret;
}

u_int64_t char2uint64(const char *p) {
    u_int64_t item_id = 0;
    const char *temp = p;

    while (*temp != '\0') {
        item_id = item_id * 10 + (*temp - '0');
        temp++;
    }

    return item_id;
}

JNIEXPORT jint JNICALL native_Iap_PlaySongList(JNIEnv *env, jclass clazz, jint handle,
                                               jint startIndex, jobjectArray pids) {
    Iap2Log::d("native_Iap_PlaySongList called! handle=%d,index=%d\n", handle, startIndex);
    Return<uint32_t> ret = 0;
    jsize count = env->GetArrayLength(pids);
    hidl_vec<uint64_t> pidVec;
    pidVec.resize(count);
    for (jsize i = 0; i < count; i++) {
        jobject keyObj = env->GetObjectArrayElement(pids, i);
        const char *tmp = env->GetStringUTFChars(reinterpret_cast<jstring>(keyObj), NULL);

        if (tmp == NULL) {
            return -ENOMEM;
        }

        pidVec[i] = char2uint64(tmp);
        env->ReleaseStringUTFChars(reinterpret_cast<jstring>(keyObj), tmp);
    }

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        ret = gIapInterface->Iap_PlaySongList(handle, startIndex, pidVec);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_PlayCurrentAllSongs called failed!\n");
            pidVec.resize(0);
            return -1;
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }
    pidVec.resize(0);
    return ret;
}

JNIEXPORT jint JNICALL native_Iap_PlayCurrentAllSongs(JNIEnv *env, jclass clazz, jint handle,
                                                      jint bchangemode) {
    Return<uint32_t> ret = 0;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        bool bchange = bchangemode == 1 ? true : false;
        ret = gIapInterface->Iap_PlayCurrentAllSongs(handle, bchange);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_PlayCurrentAllSongs called failed!\n");
            return -1;
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return ret;
}

JNIEXPORT jint JNICALL native_Iap_ShufflePlayCurrentAllSongs(JNIEnv *env, jclass clazz, jint handle,
                                                             jint bchangemode) {
    Return<uint32_t> ret = 0;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        bool bchange = bchangemode == 1 ? true : false;
        ret = gIapInterface->Iap_ShufflePlayCurrentAllSongs(handle, bchange);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_ShufflePlayCurrentAllSongs called failed!\n");
            return -1;
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return ret;
}

JNIEXPORT jobject JNICALL native_Iap_GetSubContentsAllMediaItems(JNIEnv *env, jclass clazz,
                                                                 jint handle, jint startIndex,
                                                                 jint count) {
    Iap2Log::d("native_Iap_GetSubContentsAllMediaItems called!");
    IPODMusicList musiclist;
    int ret = -1;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        Return<void> val = gIapInterface->Iap_GetSubContentsAllMediaItems(
            handle, startIndex, count, [&](uint32_t result, const IPODMusicList_H &data) {
                ret = result;
                if (ret == 0) {
                    TypeConvert::HidlStruToIpodMusicList(data, &musiclist);
                }
            });
        if (!val.isOk()) {
            Iap2Log::d("native_Iap_GetSubContentsAllMediaItems binder transaction failed!");
            return NULL;
        }
    } else {
        Iap2Log::d("connect iap service failed!");
        musiclist.elements.clear();
        return NULL;
    }
    if (ret != IAP_RET_OK) {
        Iap2Log::d("Iap_GetSubContentsAllMediaItems result failed!\n");
        return NULL;
    }
    Iap2Log::d("native_Iap_GetSubContentsAllMediaItems Iap_GetMediaList ret = %d!", ret);
    jclass ipod_media_cls =
        env->FindClass("com/mitsubishielectric/ahu/appservice/smartprojection/common/data/IpodMediaInfo");

    if (ipod_media_cls == NULL) {
        Iap2Log::d("native_Iap_GetSubContentsAllMediaItems find IpodMediaInfo class failed!");

        musiclist.elements.clear();
        return NULL;
    }

    jmethodID ipod_media_costruct =
        env->GetMethodID(ipod_media_cls, "<init>", IPOD_MEDIA_INFO_CLASS);

    if (ipod_media_costruct == NULL) {
        Iap2Log::d("Iap_GetSubContentsAllMediaItems find ipod_media_costruct jmethodID failed!");

        musiclist.elements.clear();
        return NULL;
    }

    jclass list_cls = env->FindClass("java/util/ArrayList");

    if (list_cls == NULL) {
        Iap2Log::d("native_Iap_GetSubContentsAllMediaItems find arraylist class failed!");

        musiclist.elements.clear();
        return NULL;
    }

    jmethodID list_costruct = env->GetMethodID(list_cls, "<init>", "()V");
    jobject array_list_obj = env->NewObject(list_cls, list_costruct);
    jmethodID array_list_add = env->GetMethodID(list_cls, "add", "(Ljava/lang/Object;)Z");
    jclass music_cls = env->FindClass("com/mitsubishielectric/ahu/appservice/smartprojection/common/data/MusicList");

    if (music_cls == NULL) {
        Iap2Log::d("native_Iap_GetSubContentsAllMediaItems find MusicList class failed!");

        musiclist.elements.clear();
        return NULL;
    }

    jmethodID music_costruct = env->GetMethodID(
        music_cls, "<init>", "(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;Ljava/lang/String;)V");
    char buf[TMP_CACHE_SIZE] = {0};
    for (std::list<IPODMusicSource>::iterator iter = musiclist.elements.begin();
         iter != musiclist.elements.end(); ++iter) {
        // if (env->PushLocalFrame(N_REFS) != 0) {
        //     LOGD_TAG(TAG, "%s handle = %d   memory out !!!!!\n", __FUNCTION__, handle);

        //     if (musiclist != nullptr) {
        //         musiclist->elements.clear();
        //         delete musiclist;
        //     }

        //     return nullptr;
        // } else {
        int index = iter->index;
        memset(buf, 0, sizeof(buf));
        snprintf(buf, sizeof(buf), "%llu", iter->id);
        jstring id = char_to_jstring(env, buf);
        jstring name = char_to_jstring(env, iter->name.c_str());
        jstring sort = char_to_jstring(env, iter->sort.c_str());
        jstring koname = char_to_jstring(env, iter->koName.c_str());
        jobject music_source_obj = env->NewObject(music_cls, music_costruct, name, id, index, sort, koname);
        env->CallBooleanMethod(array_list_obj, array_list_add, music_source_obj);
        env->DeleteLocalRef(music_source_obj);
        env->DeleteLocalRef(id);
        env->DeleteLocalRef(name);
        env->DeleteLocalRef(sort);
        env->DeleteLocalRef(koname);
        // env->PopLocalFrame(NULL);
        // }
    }

    jobject music_list_obj = env->NewObject(ipod_media_cls, ipod_media_costruct, array_list_obj,
                                            musiclist.size, musiclist.totalnum, musiclist.start,
                                            musiclist.end, musiclist.level, musiclist.categorytype);
    env->DeleteLocalRef(array_list_obj);
    musiclist.elements.clear();
    env->DeleteLocalRef(ipod_media_cls);
    env->DeleteLocalRef(list_cls);
    env->DeleteLocalRef(music_cls);
    return music_list_obj;
}

JNIEXPORT jint JNICALL native_Iap_SetPlayPosition(JNIEnv *env, jclass clazz, jint handle,
                                                  jlong position) {
    int ret = 0;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        Return<void> ret = gIapInterface->Iap_SetPlayPosition(handle, (uint32_t)position);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_SetPlayPosition binder called failed!\n");
            return -1;
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return ret;
}

JNIEXPORT jint JNICALL native_Iap_GetSampleRate(JNIEnv *env, jclass clazz, jint handle) {
    Return<uint32_t> ret = 0;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        ret = gIapInterface->Iap_GetSampleRate(handle);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_GetSampleRate binder called failed!\n");
            return -1;
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return ret;
}

JNIEXPORT jint JNICALL native_Iap_SetSampleRate(JNIEnv *env, jclass clazz, jint handle,
                                                jint SampleRate) {
    Return<uint32_t> ret = 0;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        ret = gIapInterface->Iap_SetSampleRate(handle, SampleRate);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_SetSampleRate binder called failed!\n");
            return -1;
        }
    } else {
        Iap2Log::d("connect iap service failed!\n");
    }

    return ret;
}

JNIEXPORT jlong JNICALL native_Iap_GetPlayPosition(JNIEnv *env, jclass clazz, jint handle) {
    Return<uint32_t> ret = 0;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        ret = gIapInterface->Iap_GetPlayPosition(handle);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_GetPlayPosition binder called failed!\n");
            return -1;
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return (int64_t)ret;
}

JNIEXPORT jlong JNICALL native_Iap_GetSongDuration(JNIEnv *env, jclass clazz, jint handle) {
    Return<uint32_t> ret = 0;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        ret = gIapInterface->Iap_GetSongDuration(handle);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_GetSongDuration binder called failed!\n");
            return -1;
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return ret;
}

JNIEXPORT jlong JNICALL native_Iap_GetChapterIndex(JNIEnv *env, jclass clazz, jint handle) {
    Return<uint32_t> ret = 0;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        ret = gIapInterface->Iap_GetChapterIndex(handle);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_GetChapterIndex binder called failed!\n");
            return -1;
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return ret;
}

JNIEXPORT jlong JNICALL native_Iap_GetChapterCount(JNIEnv *env, jclass clazz, jint handle) {
    Return<uint32_t> ret = 0;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        ret = gIapInterface->Iap_GetChapterCount(handle);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_GetChapterCount binder called failed!\n");
            return -1;
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return ret;
}

// JNIEXPORT jbyteArray JNICALL native_Iap_GetPBText(JNIEnv *env, jclass clazz,
//        jint index) {
//    int ret = -1;
//    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() && (gIapInterface !=
//    nullptr)) {
//        ret = gIapInterface->Iap_GetPBText();
//    } else {
//        LOGD_TAG(TAG,"connect iap service failed!");
//    }
//    return ret;
//}

JNIEXPORT jlong JNICALL native_Iap_GetNowPlayingTrackIndex(JNIEnv *env, jclass clazz, jint handle) {
    Return<uint32_t> ret = 0;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        ret = gIapInterface->Iap_GetNowPlayingTrackIndex(handle);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_GetNowPlayingTrackIndex binder called failed!\n");
            return -1;
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return ret;
}

JNIEXPORT jlong JNICALL native_Iap_GetNumPlayingTracks(JNIEnv *env, jclass clazz, jint handle) {
    Return<uint32_t> ret = 0;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        ret = gIapInterface->Iap_GetNumPlayingTracks(handle);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_GetNumPlayingTracks binder called failed!\n");
            return -1;
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return ret;
}

JNIEXPORT jobject JNICALL native_Iap_GetTrackInfo(JNIEnv *env, jclass clazz, jint handle,
                                                  jint trackindex) {
    int64_t ret = -1;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        uint64_t curPid = 0;
        int mediaType = 0;
        hidl_string resAppName;
        hidl_string resAppBundID;
        Return<void> val = gIapInterface->Iap_GetCurrentTrackPid(
            handle, [&](uint32_t result, uint64_t pid, uint32_t type,
                                const hidl_string &appName, const hidl_string &appBundID) {
                ret = result;
                curPid = pid;
                mediaType = static_cast<int>(type);
                resAppName = appName;
                resAppBundID = appBundID;
            });
        if (!val.isOk()) {
            Iap2Log::d("native_Iap_GetTrackInfo binder transaction failed!");
            return nullptr;
        }
        if (ret != IAP_RET_OK) {
            return nullptr;
        }
        Iap2Log::d("native_Iap_GetTrackInfo resAppName = %s, resAppBundID = %s\n",
                 resAppName.c_str(), resAppBundID.c_str());
        Iap2Log::d("native_Iap_GetTrackInfo getCurrentTrackPid pid = %llu, mediaType = %d\n",
                 curPid, mediaType);
        IAP_TAG_ST mTrackInfo;
        memset(&mTrackInfo, 0, sizeof(mTrackInfo));

        Return<void> val1 = gIapInterface->Iap_GetTrackInfo(
            handle, trackindex, [&](uint32_t result, const IAP_TAG_ST_H &data) {
                ret = result;
                if (ret == IAP_RET_OK) {
                    TypeConvert::HidlStruToIapTagStru(data, &mTrackInfo);
                }
            });
        if (!val1.isOk()) {
            Iap2Log::d("native_Iap_GetTrackInfo Iap_GetTrackInfo binder transaction failed!");
            return nullptr;
        }
        if (ret != IAP_RET_OK) {
            return nullptr;
        }

        Iap2Log::d("native_Iap_GetTrackInfo Title = %s\n", mTrackInfo.Title);
        Iap2Log::d("native_Iap_GetTrackInfo Album = %s\n", mTrackInfo.Album);
        Iap2Log::d("native_Iap_GetTrackInfo Artist = %s\n", mTrackInfo.Artist);
        jclass mclazz = env->FindClass("com/mitsubishielectric/ahu/appservice/smartprojection/common/data/IpodId3Info");

        if (mclazz == NULL) {
            Iap2Log::d("native_Iap_GetTrackInfo findClass IpodId3Info is NULL\n");
        }

        char ipod_id3_class[BUFFER_SIZE_1024] = {0};
        snprintf(ipod_id3_class, sizeof(ipod_id3_class), "%sLjava/lang/String;ILjava/lang/String;Ljava/lang/String;)V",
                 IPOD_ID3_INFO_CLASS);
        jmethodID constructor = env->GetMethodID(mclazz, "<init>", ipod_id3_class);

        if (constructor == NULL) {
            Iap2Log::d("native_Iap_GetTrackInfo constructor is NULL\n");
        }

        jstring Title = env->NewStringUTF(reinterpret_cast<char *>(mTrackInfo.Title));
        jstring Album = env->NewStringUTF(reinterpret_cast<char *>(mTrackInfo.Album));
        jstring Artist = env->NewStringUTF(reinterpret_cast<char *>(mTrackInfo.Artist));
        jstring Genre = env->NewStringUTF(reinterpret_cast<char *>(mTrackInfo.Genre));
        jstring Composer = env->NewStringUTF(reinterpret_cast<char *>(mTrackInfo.Composer));
        jstring AppName = env->NewStringUTF(resAppName.c_str());
        jstring AppBundID = env->NewStringUTF(resAppBundID.c_str());
        jboolean canSeek = true;
        char buf[TMP_CACHE_SIZE] = {0};
        snprintf(buf, sizeof(buf), "%llu", curPid);
        jstring pidStr = char_to_jstring(env, buf);
        jobject stub_object = env->NewObject(mclazz, constructor, Title, Album, Artist, Genre,
                                             Composer, canSeek, pidStr, mediaType, AppName, AppBundID);

        if (stub_object == nullptr) {
            Iap2Log::d("native_Iap_GetTrackInfo new trackid3info class failed !\n");
        } else {
            Iap2Log::d("native_Iap_GetTrackInfo ok !\n");
        }
        env->DeleteLocalRef(mclazz);
        env->DeleteLocalRef(Title);
        env->DeleteLocalRef(Album);
        env->DeleteLocalRef(Artist);
        env->DeleteLocalRef(Genre);
        env->DeleteLocalRef(Composer);
        env->DeleteLocalRef(pidStr);
        env->DeleteLocalRef(AppName);
        env->DeleteLocalRef(AppBundID);
        return stub_object;
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return nullptr;
}
JNIEXPORT jint JNICALL native_Iap_SetShuffle(JNIEnv *env, jclass clazz, jint handle,
                                             jint playmode_shuffle) {
    Return<uint32_t> ret = 0;
    IAP_PLAY_MODE_SHUFFLE shuffle = (IAP_PLAY_MODE_SHUFFLE)playmode_shuffle;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        ret = gIapInterface->Iap_SetShuffle(handle, (IAP_PLAY_MODE_SHUFFLE_H)shuffle);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_SetShuffle binder called failed!\n");
            return -1;
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return ret;
}
JNIEXPORT jint JNICALL native_Iap_GetShuffle(JNIEnv *env, jclass clazz, jint handle) {
    int ret = -1;
    int error = -1;
    uint32_t shuffle = IAP_PLAY_MODE_SHUFFLE_OFF;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        Return<void> val = gIapInterface->Iap_GetShuffle(
            handle, [&](uint32_t result, IAP_PLAY_MODE_SHUFFLE_H mode) {
                ret = result;
                shuffle = (uint32_t)mode;
            });
        if (!val.isOk()) {
            Iap2Log::d("native_Iap_GetShuffle binder transaction failed!");
            return error;
        }
        if (ret != IAP_RET_OK) {
            return error;
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return (jint)shuffle;
}
JNIEXPORT jint JNICALL native_Iap_SetRepeat(JNIEnv *env, jclass clazz, jint handle,
                                            jint playmode_repeat) {
    Return<uint32_t> ret = 0;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        ret = gIapInterface->Iap_SetRepeat(handle, (IAP_PLAY_MODE_REPEAT_H)playmode_repeat);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_SetRepeat binder called failed!\n");
            return -1;
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return ret;
}
JNIEXPORT jint JNICALL native_Iap_GetRepeat(JNIEnv *env, jclass clazz, jint handle) {
    int ret = -1;
    int error = -1;
    uint32_t repeat = IAP_PLAY_MODE_REPEAT_OFF;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        Return<void> val =
            gIapInterface->Iap_GetRepeat(handle, [&](uint32_t result, IAP_PLAY_MODE_REPEAT_H mode) {
                ret = result;
                repeat = (uint32_t)mode;
            });
        if (!val.isOk()) {
            Iap2Log::d("native_Iap_GetRepeat binder transaction failed!");
            return error;
        }
        if (ret != IAP_RET_OK) {
            return error;
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return (jint)repeat;
}
// native_Iap_GetArtwork
JNIEXPORT jlong JNICALL native_Iap_GetArtworkSize(JNIEnv *env, jclass clazz, jint handle) {
    Return<uint32_t> ret = 0;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        uint32_t TrackIndex = 0;
        ret = gIapInterface->Iap_GetArtworkSize(handle, TrackIndex);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_GetArtworkSize binder called failed!\n");
            return -1;
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return ret;
}

JNIEXPORT jint JNICALL native_Iap_ResetMediaList(JNIEnv *env, jclass clazz, jint handle) {
    int ret = -1;
    uint32_t num = 0;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        Return<void> val =
            gIapInterface->Iap_ResetMediaList(handle, [&](uint32_t result, uint32_t count) {
                ret = result;
                num = count;
            });
        if (!val.isOk()) {
            Iap2Log::d("native_Iap_ResetMediaList binder transaction failed!");
            return num;
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    if (ret == IAP_RET_OK) {
        return num;
    } else {
        Iap2Log::d("Iap_ResetMediaList failed! err = %d\n", ret);
    }

    return -1;
}

JNIEXPORT jint JNICALL native_Iap_SelectMediaList(JNIEnv *env, jclass clazz, jint handle, int index,
                                                  int level) {
    int ret = -1;
    uint32_t num = 0;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        Return<void> val = gIapInterface->Iap_SelectMediaList(handle, index, level,
                                                              [&](uint32_t result, uint32_t count) {
                                                                  ret = result;
                                                                  num = count;
                                                              });
        if (!val.isOk()) {
            Iap2Log::d("native_Iap_SelectMediaList binder transaction failed!");
            return num;
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    if (ret == IAP_RET_OK) {
        return num;
    } else {
        Iap2Log::d("native_Iap_SelectMediaList failed! err = %d\n", ret);
    }

    return -1;
}

JNIEXPORT jobject JNICALL native_Iap_GetMediaList(JNIEnv *env, jclass clazz, jint handle,
                                                  jint startIndex, jint count) {
    Iap2Log::d("native_Iap_GetMediaList called!");
    int ret = -1;
    IPODMusicList musiclist;
    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        Return<void> val = gIapInterface->Iap_GetMediaList(
            handle, startIndex, count, [&](uint32_t result, const IPODMusicList_H &data) {
                ret = result;
                if (ret == 0) {
                    TypeConvert::HidlStruToIpodMusicList(data, &musiclist);
                }
            });
        if (!val.isOk()) {
            Iap2Log::d("native_Iap_GetMediaList binder transaction failed!");
            return NULL;
        }
    } else {
        Iap2Log::d("connect iap service failed!");
        musiclist.elements.clear();
        return NULL;
    }
    if (ret != 0) {
        Iap2Log::d("native_Iap_GetMediaList binder transaction failed,Tried all the times!");
        return NULL;
    }
    Iap2Log::d("native_Iap_GetMediaList Iap_GetMediaList ret = %d!", ret);
    jclass ipod_media_cls =
        env->FindClass("com/mitsubishielectric/ahu/appservice/smartprojection/common/data/IpodMediaInfo");

    if (ipod_media_cls == NULL) {
        Iap2Log::d("native_Iap_GetMediaList find IpodMediaInfo class failed!");
        musiclist.elements.clear();
        return NULL;
    }

    jmethodID ipod_media_costruct =
        env->GetMethodID(ipod_media_cls, "<init>", IPOD_MEDIA_INFO_CLASS);

    if (ipod_media_costruct == NULL) {
        Iap2Log::d("native_Iap_GetMediaList find ipod_media_costruct jmethodID failed!");
        musiclist.elements.clear();
        return NULL;
    }

    jclass list_cls = env->FindClass("java/util/ArrayList");

    if (list_cls == NULL) {
        Iap2Log::d("native_Iap_GetMediaList find arraylist class failed!");
        musiclist.elements.clear();
        return NULL;
    }

    jmethodID list_costruct = env->GetMethodID(list_cls, "<init>", "()V");
    jobject array_list_obj = env->NewObject(list_cls, list_costruct);
    jmethodID array_list_add = env->GetMethodID(list_cls, "add", "(Ljava/lang/Object;)Z");
    jclass music_cls = env->FindClass("com/mitsubishielectric/ahu/appservice/smartprojection/common/data/MusicList");

    if (music_cls == NULL) {
        Iap2Log::d("native_Iap_GetMediaList find MusicList class failed!");
        musiclist.elements.clear();
        return NULL;
    }

    jmethodID music_costruct = env->GetMethodID(
        music_cls, "<init>", "(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;Ljava/lang/String;)V");

    char buf[TMP_CACHE_SIZE] = {0};
    for (std::list<IPODMusicSource>::iterator iter = musiclist.elements.begin();
         iter != musiclist.elements.end(); ++iter) {
        // if (env->PushLocalFrame(N_REFS) != 0) {
        //     LOGD_TAG(TAG, "%s handle = %d   memory out !!!!!\n", __FUNCTION__, handle);
        //     if (musiclist != nullptr) {
        //         musiclist->elements.clear();
        //         delete musiclist;
        //     }
        //     return NULL;
        // } else {
        int index = iter->index;
        memset(buf, 0, sizeof(buf));
        snprintf(buf, sizeof(buf), "%llu", iter->id);
        jstring id = char_to_jstring(env, buf);
        jstring name = char_to_jstring(env, iter->name.c_str());
        jstring sort = char_to_jstring(env, iter->sort.c_str());
        jstring koname = char_to_jstring(env, iter->koName.c_str());
        jobject music_source_obj = env->NewObject(music_cls, music_costruct, name, id, index, sort, koname);
        env->CallBooleanMethod(array_list_obj, array_list_add, music_source_obj);
        env->DeleteLocalRef(music_source_obj);
        env->DeleteLocalRef(id);
        env->DeleteLocalRef(name);
        env->DeleteLocalRef(sort);
        env->DeleteLocalRef(koname);
        // env->PopLocalFrame(NULL);
        // }
    }

    Iap2Log::d("native_Iap_GetMediaList musiclist.subcontents = %d\n", musiclist.subcontents);
    jobject music_list_obj =
        env->NewObject(ipod_media_cls, ipod_media_costruct, array_list_obj, musiclist.size,
                       musiclist.totalnum, musiclist.start, musiclist.end, musiclist.level,
                       musiclist.categorytype, musiclist.subcontents);
    env->DeleteLocalRef(array_list_obj);
    musiclist.elements.clear();
    env->DeleteLocalRef(ipod_media_cls);
    env->DeleteLocalRef(list_cls);
    env->DeleteLocalRef(music_cls);
    return music_list_obj;
}

JNIEXPORT jobject JNICALL native_Iap_GetNowPlayingList(JNIEnv *env, jclass clazz, jint handle,
                                                       jint startIndex, jint count) {
    Iap2Log::d("native_Iap_GetNowPlayingList called!");
    int ret = -1;
    IPODMusicList musiclist;
    TypeConvert::InitMusicList(&musiclist);

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        Return<void> val = gIapInterface->Iap_GetNowPlayingList(
            handle, startIndex, count, [&](uint32_t result, const IPODMusicList_H &data) {
                ret = result;
                if (ret == 0) {
                    TypeConvert::HidlStruToIpodMusicList(data, &musiclist);
                }
            });
        if (!val.isOk()) {
            Iap2Log::d("native_Iap_GetNowPlayingList binder transaction failed!");
            return NULL;
        }
    } else {
        Iap2Log::d("connect iap service failed!");
        musiclist.elements.clear();
        return NULL;
    }

    Iap2Log::d("native_Iap_GetNowPlayingList Iap_GetMediaList ret = %d!", ret);
    jclass ipod_media_cls =
        env->FindClass("com/mitsubishielectric/ahu/appservice/smartprojection/common/data/IpodMediaInfo");

    if (ipod_media_cls == NULL) {
        Iap2Log::d("native_Iap_GetNowPlayingList find IpodMediaInfo class failed!");
        musiclist.elements.clear();
        return NULL;
    }

    jmethodID ipod_media_costruct =
        env->GetMethodID(ipod_media_cls, "<init>", IPOD_MEDIA_INFO_CLASS);

    if (ipod_media_costruct == NULL) {
        Iap2Log::d("native_Iap_GetNowPlayingList find ipod_media_costruct jmethodID failed!");
        musiclist.elements.clear();
        return NULL;
    }

    jclass list_cls = env->FindClass("java/util/ArrayList");

    if (list_cls == NULL) {
        Iap2Log::d("native_Iap_GetNowPlayingList find arraylist class failed!");
        musiclist.elements.clear();
        return NULL;
    }

    jmethodID list_costruct = env->GetMethodID(list_cls, "<init>", "()V");
    jobject array_list_obj = env->NewObject(list_cls, list_costruct);
    jmethodID array_list_add = env->GetMethodID(list_cls, "add", "(Ljava/lang/Object;)Z");
    jclass music_cls = env->FindClass("com/mitsubishielectric/ahu/appservice/smartprojection/common/data/MusicList");

    if (music_cls == NULL) {
        Iap2Log::d("native_Iap_GetNowPlayingList find MusicList class failed!");
        musiclist.elements.clear();
        return NULL;
    }

    jmethodID music_costruct = env->GetMethodID(
        music_cls, "<init>", "(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;Ljava/lang/String;)V");

    char buf[TMP_CACHE_SIZE] = {0};
    for (std::list<IPODMusicSource>::iterator iter = musiclist.elements.begin();
         iter != musiclist.elements.end(); ++iter) {
        // if (env->PushLocalFrame(N_REFS) != 0) {
        //     LOGD_TAG(TAG, "%s handle = %d   memory out !!!!!\n", __FUNCTION__, handle);
        //     if (musiclist != nullptr) {
        //         musiclist->elements.clear();
        //         delete musiclist;
        //     }
        //     return NULL;
        // } else {
        int index = iter->index;
        memset(buf, 0, sizeof(buf));
        snprintf(buf, sizeof(buf), "%llu", iter->id);
        jstring id = char_to_jstring(env, buf);
        jstring name = char_to_jstring(env, iter->name.c_str());
        jstring sort = char_to_jstring(env, iter->sort.c_str());
        jstring koname = char_to_jstring(env, iter->koName.c_str());
        jobject music_source_obj = env->NewObject(music_cls, music_costruct, name, id, index, sort, koname);
        env->CallBooleanMethod(array_list_obj, array_list_add, music_source_obj);
        env->DeleteLocalRef(music_source_obj);
        env->DeleteLocalRef(id);
        env->DeleteLocalRef(name);
        env->DeleteLocalRef(sort);
        env->DeleteLocalRef(koname);
        // env->PopLocalFrame(NULL);
        // }
    }

    Iap2Log::d("native_Iap_GetNowPlayingList musiclist.subcontents = %d\n",
             musiclist.subcontents);
    jobject music_list_obj =
        env->NewObject(ipod_media_cls, ipod_media_costruct, array_list_obj, musiclist.size,
                       musiclist.totalnum, musiclist.start, musiclist.end, musiclist.level,
                       musiclist.categorytype, musiclist.subcontents);
    env->DeleteLocalRef(array_list_obj);
    musiclist.elements.clear();
    env->DeleteLocalRef(ipod_media_cls);
    env->DeleteLocalRef(list_cls);
    env->DeleteLocalRef(music_cls);
    return music_list_obj;
}

JNIEXPORT void JNICALL native_Iap_StartUSBDeviceModeAudio(JNIEnv *env, jclass clazz, jint handle) {
    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        Return<void> ret = gIapInterface->Iap_StartUSBDeviceModeAudio(handle);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_StartUSBDeviceModeAudio binder called failed!\n");
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }
}

JNIEXPORT void JNICALL native_Iap_StopUSBDeviceModeAudio(JNIEnv *env, jclass clazz, jint handle) {
    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        Return<void> ret = gIapInterface->Iap_StopUSBDeviceModeAudio(handle);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_StopUSBDeviceModeAudio binder called failed!\n");
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }
}

JNIEXPORT void JNICALL native_Iap_StartMediaLibraryAccess(JNIEnv *env, jclass clazz, jint handle) {
    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        Return<void> ret = gIapInterface->Iap_StartMediaLibraryAccess(handle);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_StartMediaLibraryAccess binder called failed!\n");
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }
}

JNIEXPORT void JNICALL native_Iap_StopMediaLibraryAccess(JNIEnv *env, jclass clazz, jint handle) {
    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        Return<void> ret = gIapInterface->Iap_StopMediaLibraryAccess(handle);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_StopMediaLibraryAccess binder called failed!\n");
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }
}

JNIEXPORT void JNICALL native_Iap_BTComponentInfo(JNIEnv *env, jobject clazz, jint handle,
                                                  jint TrackIndex) {
    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        Return<void> ret = gIapInterface->Iap_BTComponentInfo(handle, TrackIndex);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_BTComponentInfo binder called failed!\n");
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }
}

JNIEXPORT void JNICALL native_Iap_StartBTConnectionUpdates(JNIEnv *env, jclass clazz, jint handle) {
    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        Return<void> ret = gIapInterface->Iap_StartBTConnectionUpdates(handle);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_StartBTConnectionUpdates binder called failed!\n");
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }
}

JNIEXPORT void JNICALL native_Iap_StopBTConnectionUpdates(JNIEnv *env, jclass clazz, jint handle) {
    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        Return<void> ret = gIapInterface->Iap_StopBTConnectionUpdates(handle);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_StopBTConnectionUpdates binder called failed!\n");
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }
}

// native_Iap_SetAccessoryInfo
JNIEXPORT jint JNICALL native_Iap_SetAccessoryBTMACAddress(JNIEnv *env, jclass clazz,
                                                           jstring btAddr, jint handle) {
    Return<uint32_t> ret = 0;
    if (btAddr == NULL) {
        Iap2Log::e("native_Iap_SetAccessoryBTMACAddress btaddr is null!");
        return ret;
    }
    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        const char *cstrBtAddr = env->GetStringUTFChars(btAddr, JNI_FALSE);
        char *tmpPtr = new char[strlen(cstrBtAddr) + 1];

        if (tmpPtr == nullptr) {
            Iap2Log::d("native_Iap_SetAccessoryBTMACAddress new tmpPtr failed!");
            return ret;
        }

        memset(tmpPtr, 0, strlen(cstrBtAddr) + 1);
        strncpy(tmpPtr, cstrBtAddr, strlen(cstrBtAddr));
        int size = strlen(tmpPtr);
        Iap2Log::d("native_Iap_SetAccessoryBTMACAddress tmpPtr=%s size=%d", tmpPtr, size);
        hidl_vec<uint8_t> vecdata;
        TypeConvert::charToVecInt8(tmpPtr, size, vecdata);
        ret = gIapInterface->Iap_SetAccessoryBTMACAddress(handle, vecdata, size);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_SetAccessoryBTMACAddress binder called failed!\n");
            (env)->ReleaseStringUTFChars(btAddr, cstrBtAddr);
            delete[] tmpPtr;
            vecdata.resize(0);
            return -1;
        }
        (env)->ReleaseStringUTFChars(btAddr, cstrBtAddr);
        delete[] tmpPtr;
        vecdata.resize(0);
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return ret;
}

JNIEXPORT jint JNICALL native_Iap_GetA2DPConnectionStatus(JNIEnv *env, jclass clazz, jint handle) {
    Return<uint8_t> ret = 0;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        ret = gIapInterface->Iap_GetA2DPConnectionStatus(handle);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_GetA2DPConnectionStatus binder called failed!\n");
            return -1;
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return ret;
}

JNIEXPORT jint JNICALL native_Iap_GetHFPConnectionStatus(JNIEnv *env, jclass clazz, jint handle) {
    Return<uint8_t> ret = 0;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        ret = gIapInterface->Iap_GetHFPConnectionStatus(handle);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_GetHFPConnectionStatus binder called failed!\n");
            return -1;
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return ret;
}

JNIEXPORT jlong JNICALL native_Iap_GetBtProfile(JNIEnv *env, jclass clazz, jint handle) {
    Return<uint32_t> ret = 0;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        ret = gIapInterface->Iap_GetBTProfile(handle);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_GetBTProfile binder called failed!\n");
            return -1;
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return ret;
}

JNIEXPORT jint JNICALL native_Iap_GetPlayStatus(JNIEnv *env, jclass clazz, jint handle) {
    Return<uint32_t> ret = 0;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        ret = static_cast<int>(gIapInterface->Iap_GetPlayStatus(handle));
        if (!ret.isOk()) {
            Iap2Log::d("Iap_GetPlayStatus binder called failed!\n");
            return -1;
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return ret;
}

JNIEXPORT jbyteArray JNICALL native_Iap_GetCertificationData(JNIEnv *env, jclass clazz) {
    int ret = -1;
    uint8_t certification[TMP_CACHE_SIZE] = {0};
    int len = sizeof(certification);
    memset(certification, 0, len);
    hidl_vec<uint8_t> vec;
    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        Return<void> val = gIapInterface->Iap_GetCertificationData(
            [&](uint32_t result, const hidl_vec<uint8_t> &data, uint32_t size) {
                ret = result;
                vec = data;
                len = size;
            });
        if (!val.isOk()) {
            Iap2Log::d("native_Iap_GetCertificationData binder transaction failed!");
            return NULL;
        }
        Iap2Log::d("native_Iap_GetCertificationData result = %d\n", ret);
        TypeConvert::vecInt8ToChar(vec, reinterpret_cast<char *>(certification), len);
        jbyteArray jbarray = env->NewByteArray(len);
        env->SetByteArrayRegion(jbarray, 0, len, reinterpret_cast<jbyte *>(certification));
        vec.resize(0);
        return jbarray;
    } else {
        Iap2Log::d("connect iap service failed!");
    }
    vec.resize(0);
    return NULL;
}

JNIEXPORT jint JNICALL native_Iap_SetLocationInfo(JNIEnv *env, jclass clazz, jint handle,
                                                  jbyteArray jdata, jint size) {
    Return<uint32_t> ret = 0;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        unsigned char *dataArray = new unsigned char[size];
        memset(dataArray, 0, size);
        env->GetByteArrayRegion(jdata, 0, size, reinterpret_cast<jbyte *>(dataArray));
        hidl_vec<uint8_t> vec;
        TypeConvert::charToVecInt8(reinterpret_cast<char *>(dataArray), size, vec);
        ret = gIapInterface->Iap_SetLocationInfo(handle, vec, size);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_SetLocationInfo binder called failed!\n");
            delete[] dataArray;
            vec.resize(0);
            return -1;
        }
        Iap2Log::d("native_Iap_SetLocationInfo result = %d\n", static_cast<int>(ret));
        delete[] dataArray;
        vec.resize(0);
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return ret;
}

JNIEXPORT jbyteArray JNICALL native_Iap_Tele_GetRemoteId(JNIEnv *env, jclass clazz, jint handle) {
    int ret = -1;
    uint8_t remoteID[TMP_CACHE_SIZE] = {0};
    uint16_t len = sizeof(remoteID);
    hidl_vec<uint8_t> vec;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        Return<void> val = gIapInterface->Iap_Tele_GetRemoteID(
            handle, [&](uint32_t result, const hidl_vec<uint8_t> &data, uint32_t size) {
                ret = result;
                vec = data;
                len = size;
            });
        if (!val.isOk()) {
            Iap2Log::d("native_Iap_Tele_GetRemoteId binder transaction failed!");
            return NULL;
        }
        if (ret != IAP_RET_OK) {
            Iap2Log::d("Iap_Tele_GetRemoteID failed! ret = %d\n", ret);
            return NULL;
        }
        TypeConvert::vecInt8ToChar(vec, reinterpret_cast<char *>(remoteID), len);
        jbyteArray jbarray = env->NewByteArray(len);
        env->SetByteArrayRegion(jbarray, 0, len, reinterpret_cast<jbyte *>(remoteID));
        vec.resize(0);
        return jbarray;
    } else {
        Iap2Log::d("connect iap service failed!");
    }
    vec.resize(0);
    return NULL;
}

JNIEXPORT jbyteArray JNICALL native_Iap_Tele_GetDisplayName(JNIEnv *env, jclass clazz,
                                                            jint handle) {
    int ret = -1;
    uint8_t name[TMP_CACHE_SIZE] = {0};
    uint16_t len = sizeof(name);
    hidl_vec<uint8_t> vec;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        Return<void> val = gIapInterface->Iap_Tele_GetDisplayName(
            handle, [&](uint32_t result, const hidl_vec<uint8_t> &data, uint32_t size) {
                ret = result;
                vec = data;
                len = size;
            });
        if (!val.isOk()) {
            Iap2Log::d("native_Iap_Tele_GetDisplayName binder transaction failed!");
            return NULL;
        }
        if (ret != IAP_RET_OK) {
            Iap2Log::d("Iap_Tele_GetDisplayName failed! ret = %d\n", ret);
            return NULL;
        }
        TypeConvert::vecInt8ToChar(vec, name, TMP_CACHE_SIZE);
        jbyteArray jbarray = env->NewByteArray(len);
        env->SetByteArrayRegion(jbarray, 0, len, reinterpret_cast<jbyte *>(name));
        vec.resize(0);
        return jbarray;
    } else {
        Iap2Log::d("connect iap service failed!");
    }
    vec.resize(0);
    return NULL;
}

JNIEXPORT jbyteArray JNICALL native_Iap_Tele_GetCallUuid(JNIEnv *env, jclass clazz, jint handle) {
    int ret = -1;
    uint8_t name[TMP_CACHE_SIZE] = {0};
    uint16_t len = sizeof(name);
    hidl_vec<uint8_t> vec;
    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        Return<void> val = gIapInterface->Iap_Tele_GetCallUUID(
            handle, [&](uint32_t result, const hidl_vec<uint8_t> &data, uint32_t size) {
                ret = result;
                vec = data;
                len = size;
            });
        if (!val.isOk()) {
            Iap2Log::d("native_Iap_Tele_GetCallUuid binder transaction failed!");
            return NULL;
        }
        if (ret != IAP_RET_OK) {
            Iap2Log::d("native_Iap_Tele_GetCallUuid failed! ret = %d\n", ret);
            return NULL;
        }
        TypeConvert::vecInt8ToChar(vec, reinterpret_cast<char *>(name), TMP_CACHE_SIZE);
        jbyteArray jbarray = env->NewByteArray(len);
        env->SetByteArrayRegion(jbarray, 0, len, reinterpret_cast<jbyte *>(name));
        vec.resize(0);
        return jbarray;
    } else {
        Iap2Log::d("connect iap service failed!");
    }
    vec.resize(0);
    return NULL;
}

JNIEXPORT jbyteArray JNICALL native_Iap_Tele_GetLabel(JNIEnv *env, jclass clazz, jint handle) {
    int ret = -1;
    uint8_t label[512] = {0};
    uint16_t len = sizeof(label);
    hidl_vec<uint8_t> vec;
    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        Return<void> val = gIapInterface->Iap_Tele_GetLabel(
            handle, [&](uint32_t result, const hidl_vec<uint8_t> &data, uint32_t size) {
                ret = result;
                vec = data;
                len = size;
            });
        if (!val.isOk()) {
            Iap2Log::d("native_Iap_Tele_GetLabel binder transaction failed!");
            return NULL;
        }
        if (ret != IAP_RET_OK) {
            Iap2Log::d("native_Iap_Tele_GetLabel failed! ret = %d\n", ret);
            return NULL;
        }
        TypeConvert::vecInt8ToChar(vec, label, sizeof(label));
        jbyteArray jbarray = env->NewByteArray(len);
        env->SetByteArrayRegion(jbarray, 0, len, reinterpret_cast<jbyte *>(label));
        vec.resize(0);
        return jbarray;
    } else {
        Iap2Log::d("connect iap service failed!");
    }
    vec.resize(0);
    return NULL;
}

JNIEXPORT jbyteArray JNICALL native_Iap_Tele_GetCarrierName(JNIEnv *env, jclass clazz,
                                                            jint handle) {
    int ret = -1;
    uint8_t carrier[TMP_CACHE_SIZE] = {0};
    uint16_t len = sizeof(carrier);
    hidl_vec<uint8_t> vec;
    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        Return<void> val = gIapInterface->Iap_Tele_GetCarrierName(
            handle, [&](uint32_t result, const hidl_vec<uint8_t> &data, uint32_t size) {
                ret = result;
                vec = data;
                len = size;
            });
        if (!val.isOk()) {
            Iap2Log::d("native_Iap_Tele_GetCarrierName binder transaction failed!");
            return NULL;
        }
        if (ret != IAP_RET_OK) {
            Iap2Log::d("native_Iap_Tele_GetCarrierName failed! ret = %d\n", ret);
            return NULL;
        }
        TypeConvert::vecInt8ToChar(vec, carrier, sizeof(carrier));
        jbyteArray jbarray = env->NewByteArray(len);
        env->SetByteArrayRegion(jbarray, 0, len, reinterpret_cast<jbyte *>(carrier));
        vec.resize(0);
        return jbarray;
    } else {
        Iap2Log::d("connect iap service failed!");
    }
    vec.resize(0);
    return NULL;
}

JNIEXPORT jint JNICALL native_Iap_Eap_SendData(JNIEnv *env, jclass clazz, jint handle,
                                               jint sessionID, jbyteArray data, jint len) {
    Return<uint32_t> ret = 0;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        unsigned char *dataArray = new unsigned char[len + 1];
        memset(dataArray, 0, len + 1);
        env->GetByteArrayRegion(data, 0, len, reinterpret_cast<jbyte *>(dataArray));
        hidl_vec<uint8_t> vec;
        TypeConvert::charToVecInt8(reinterpret_cast<char *>(dataArray), len, vec);
        ret = gIapInterface->Iap_EAP_SendData(handle, sessionID, vec, len);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_EAP_SendData binder called failed!\n");
            delete[] dataArray;
            vec.resize(0);
            return -1;
        }
        Iap2Log::d("native_Iap_GetCertificationData result = %d\n", static_cast<int>(ret));
        delete[] dataArray;
        vec.resize(0);
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return ret;
}

// native_Iap_StartInfoUpdate
JNIEXPORT jint JNICALL native_Iap_StartInfoUpdate(JNIEnv *env, jclass clazz, jint handle) {
    Return<uint32_t> ret = 0;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        ret = gIapInterface->Iap_StartInfoUpdate(handle);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_StartInfoUpdate binder called failed!\n");
            return -1;
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return ret;
}

// native_Iap_GetSigData
JNIEXPORT jint JNICALL native_Iap_StartTelephony(JNIEnv *env, jclass clazz, jint handle) {
    Return<uint32_t> ret = 0;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        ret = gIapInterface->Iap_StartTelephony(handle);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_StartTelephony binder called failed!\n");
            return -1;
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return ret;
}

JNIEXPORT jint JNICALL native_Iap_StopTelephony(JNIEnv *env, jclass clazz, jint handle) {
    Return<uint32_t> ret = 0;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        ret = gIapInterface->Iap_StopTelephony(handle);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_StopTelephony binder called failed!\n");
            return -1;
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return ret;
}

JNIEXPORT jint JNICALL native_Iap_StartIpodAudio(JNIEnv *env, jclass clazz, jint handle,
                                                 jint cardid) {
    Return<uint32_t> ret = 0;
    Iap2Log::d("native_Iap_StartIpodAudio called!");

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        ret = gIapInterface->Iap_StartIpodAudio(handle, cardid);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_StartIpodAudio binder called failed!\n");
            return -1;
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return ret;
}

JNIEXPORT jint JNICALL native_Iap_StopIpodAudio(JNIEnv *env, jclass clazz, jint handle) {
    Return<uint32_t> ret = 0;
    Iap2Log::d("native_Iap_StopIpodAudio called!");

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        ret = gIapInterface->Iap_StopIpodAudio(handle);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_StopIpodAudio binder called failed!\n");
            return -1;
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return ret;
}

JNIEXPORT void JNICALL native_Iap_UsbRoleSwitch(JNIEnv *env, jclass clazz, jint mode) {
    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        Return<void> ret;
        if (mode == USB_MODE_HOST) {
            ret = gIapInterface->Iap_UsbRoleSwitch(USB_MODE_HOST);
        } else {
            ret = gIapInterface->Iap_UsbRoleSwitch(USB_MODE_DEVICE);
        }
        if (!ret.isOk()) {
            Iap2Log::d("Iap_UsbRoleSwitch binder called failed!\n");
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }
}

JNIEXPORT void JNICALL native_Iap_ExecShellCmd(JNIEnv *env, jclass clazz, jstring cmd) {
    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        const char *cstrCmd = env->GetStringUTFChars(cmd, JNI_FALSE);
        int len = strlen(cstrCmd);
        hidl_vec<uint8_t> vec;
        TypeConvert::charToVecInt8(cstrCmd, len, vec);
        Return<void> ret = gIapInterface->Iap_execShellCmd(vec);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_execShellCmd binder called failed!\n");
        }
        env->ReleaseStringUTFChars(cmd, cstrCmd);
        vec.resize(0);
    } else {
        Iap2Log::d("connect iap service failed!");
    }
}
JNIEXPORT void JNICALL native_Iap_OobSetAccessoryBtDevClass(JNIEnv *env, jclass clazz, jint handle,
                                                            jint devClass) {
    Return<uint32_t> ret = 0;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        ret = gIapInterface->Iap_OobSetAccessoryBtDevClass(handle, devClass);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_OobSetAccessoryBtDevClass binder called failed!\n");
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }
}
JNIEXPORT void JNICALL native_Iap_OobSetCompletionInfo(JNIEnv *env, jclass clazz, jint handle,
                                                       jint compRes) {
    Return<int32_t> ret = -1;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        ret = gIapInterface->Iap_OobSetCompletionInfo(handle, compRes);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_OobSetCompletionInfo binder called failed!\n");
        }
    } else {
        Iap2Log::d("connect iap service failed!");
    }
}

JNIEXPORT jobject JNICALL native_Iap_OobGetLinkKey(JNIEnv *env, jclass clazz, jint handle) {
    Iap2Log::d("native_Iap_OobGetLinkKey called!");
    int ret = -1;
    OOBBTPairingInfo_t info;
    OOBBTPairingInfo_H Oobdata;
    TypeConvert::InitOobBtPairingInfo(Oobdata);
    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        Return<void> val = gIapInterface->Iap_OobGetLinkKey(
            handle, [&](int32_t result, const OOBBTPairingInfo_H &data) {
                ret = result;
                Oobdata.linkKey = data.linkKey;
                Oobdata.linkKeyLen = data.linkKeyLen;
                Oobdata.macAddr = data.macAddr;
                Oobdata.macAddrLen = data.macAddrLen;
            });
        if (!val.isOk()) {
            Iap2Log::d("native_Iap_OobGetLinkKey binder transaction failed!");
            return NULL;
        }
        TypeConvert::HidlStruToOOBBTPairingInfo(Oobdata, &info);
    } else {
        Iap2Log::d("connect iap service failed!");
        return NULL;
    }

    jclass oob_linkkey_cls =
        env->FindClass("com/mitsubishielectric/ahu/appservice/smartprojection/common/data/CarPlayOobLinkKey");

    if (oob_linkkey_cls == NULL) {
        Iap2Log::d("native_Iap_OobGetLinkKey find CarPlayOobLinkkey class failed!");
        return NULL;
    }

    char tmpLinkKeyBuf[IPOD_BT_LINK_KEY_LEN * 2] = {0};
    Iap2Log::d("linkKeyLen=%d", info.linkKeyLen);
    int i;

    for (i = 0; i < info.linkKeyLen; i++) {
        snprintf(tmpLinkKeyBuf + (i * 2), sizeof(tmpLinkKeyBuf), "%02x", info.linkKey[i]);
    }

    jstring jLinkKeyStr = char_to_jstring(env, tmpLinkKeyBuf);
    const char *linkKeyStr = env->GetStringUTFChars(jLinkKeyStr, JNI_FALSE);
    Iap2Log::d("linkKeyStr=%s", linkKeyStr);
    char tmpMacAddrBuf[IPOD_BT_MAC_ADDR_LEN * 3] = {0};
    Iap2Log::d("macAddrLen=%d", info.macAddrLen);
    int size = 0;
    for (i = 0; i < info.macAddrLen; i++) {
        size = sizeof(tmpMacAddrBuf) - (i * 3);
        if (size > 0) {
            if (i == (info.macAddrLen -1)) {
                snprintf(tmpMacAddrBuf + (i * 3), size, "%02x", info.macAddr[i]);
            } else {
                snprintf(tmpMacAddrBuf + (i * 3), size, "%02x:", info.macAddr[i]);
            }
        }
    }

    jstring jMacAddrStr = char_to_jstring(env, tmpMacAddrBuf);
    const char *macAddrstr = env->GetStringUTFChars(jMacAddrStr, JNI_FALSE);
    Iap2Log::d("macAddrstr=%s", macAddrstr);
    jmethodID oob_linkkey_construct =
        env->GetMethodID(oob_linkkey_cls, "<init>", "(Ljava/lang/String;Ljava/lang/String;)V");
    jobject oob_linkkey_obj =
        env->NewObject(oob_linkkey_cls, oob_linkkey_construct, jLinkKeyStr, jMacAddrStr);
    env->DeleteLocalRef(oob_linkkey_cls);
    env->DeleteLocalRef(jLinkKeyStr);
    env->DeleteLocalRef(jMacAddrStr);
    return oob_linkkey_obj;
}

JNIEXPORT jint JNICALL native_Iap_setAccWifiInfo(JNIEnv *env, jclass clazz, jint jHandle,
                                                 jstring jSsid, jstring jPasswd,
                                                 jint jsecurity_channel) {
    Return<int32_t> ret = -1;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        const char *cstrSsid = env->GetStringUTFChars(jSsid, JNI_FALSE);
        char *ssidPtr = new char[strlen(cstrSsid) + 1];
        memset(ssidPtr, 0, strlen(cstrSsid) + 1);
        strncpy(ssidPtr, cstrSsid, strlen(cstrSsid));
        int ssidLen = strlen(cstrSsid);
        const char *cstrPasswd = env->GetStringUTFChars(jPasswd, JNI_FALSE);
        char *passwdPtr = new char[strlen(cstrPasswd) + 1];
        memset(passwdPtr, 0, strlen(cstrPasswd) + 1);
        strncpy(passwdPtr, cstrPasswd, strlen(cstrPasswd));
        int passwdLen = strlen(cstrPasswd);
        uint8_t channel = jsecurity_channel & 0xff;
        uint8_t security = (jsecurity_channel >> 8) & 0xff;
        hidl_vec<uint8_t> vecSsid;
        TypeConvert::charToVecInt8(ssidPtr, ssidLen, vecSsid);
        hidl_vec<uint8_t> vecPasswd;
        TypeConvert::charToVecInt8(passwdPtr, passwdLen, vecPasswd);
        ret = gIapInterface->Iap_setAccWifiInfo(jHandle, vecSsid, ssidLen, vecPasswd, passwdLen,
                                                security, channel);
        if (!ret.isOk()) {
            Iap2Log::d("Iap_setAccWifiInfo binder called failed!\n");
        }
        env->ReleaseStringUTFChars(jSsid, cstrSsid);
        env->ReleaseStringUTFChars(jPasswd, cstrPasswd);
        delete[] ssidPtr;
        delete[] passwdPtr;
        vecSsid.resize(0);
        vecPasswd.resize(0);
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return ret;
}

JNIEXPORT jint JNICALL native_Iap_upCarPlayNetInf(JNIEnv *env, jclass clazz, jint isWifiConnected,
                                                  jint usbPort) {
    int ret = -1;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        gIapInterface->Iap_upCarPlayNetInf(isWifiConnected, usbPort);
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return 0;
}

JNIEXPORT jint JNICALL native_Iap_Call_InitiateCall(JNIEnv *env, jclass clazz, jint jHandle,
                                                    jintArray val, jbyteArray destinationId,
                                                    jbyteArray addressBook) {
    int ret = -1;
    jboolean isCopy;
    jint *dst = env->GetIntArrayElements(val, &isCopy);
    int type = dst[0];
    int service = dst[1];
    env->ReleaseIntArrayElements(val, dst, 0);
    dst = NULL;
    jsize destinationLen = env->GetArrayLength(destinationId);
    jsize addressBookLen = env->GetArrayLength(addressBook);

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        unsigned char *dataArray = new unsigned char[destinationLen + 1];

        if (dataArray == NULL) {
            Iap2Log::d("native_Iap_Call_InitiateCall new data array failed!");
            return ret;
        }

        memset(dataArray, 0, destinationLen + 1);
        env->GetByteArrayRegion(destinationId, 0, destinationLen,
                                reinterpret_cast<jbyte *>(dataArray));
        unsigned char *addressBookArray = new unsigned char[addressBookLen + 1];

        if (addressBookArray == NULL) {
            Iap2Log::d("native_Iap_Call_InitiateCall new addressBookArray failed!");
            delete[] dataArray;
            return ret;
        }

        memset(addressBookArray, 0, addressBookLen + 1);
        env->GetByteArrayRegion(addressBook, 0, addressBookLen,
                                reinterpret_cast<jbyte *>(addressBookArray));
        hidl_vec<uint8_t> vecDestination;
        TypeConvert::charToVecInt8(reinterpret_cast<char *>(dataArray), destinationLen,
                                   vecDestination);
        hidl_vec<uint8_t> vecAddress;
        TypeConvert::charToVecInt8(reinterpret_cast<char *>(addressBookArray), addressBookLen,
                                   vecAddress);
        ret = gIapInterface->Iap_Call_InitiateCall(jHandle, type, vecDestination, destinationLen,
                                                   service, vecAddress, addressBookLen);
        delete[] dataArray;
        delete[] addressBookArray;
        vecDestination.resize(0);
        vecAddress.resize(0);
    } else {
        Iap2Log::d("native_Iap_Call_InitiateCall connect iap service failed!");
    }

    return ret;
}

JNIEXPORT jint JNICALL native_Iap_Call_AcceptCall(JNIEnv *env, jclass clazz, jint jHandle,
                                                  jint acceptAction, jbyteArray callUuid) {
    int ret = -1;
    jsize len = env->GetArrayLength(callUuid);

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        unsigned char *dataArray = new unsigned char[len + 1];

        if (dataArray == NULL) {
            Iap2Log::d("native_Iap_Call_AcceptCall new data array failed!");
            return ret;
        }

        memset(dataArray, 0, len + 1);
        env->GetByteArrayRegion(callUuid, 0, len, reinterpret_cast<jbyte *>(dataArray));
        hidl_vec<uint8_t> vecCallUuid;
        TypeConvert::charToVecInt8(reinterpret_cast<char *>(dataArray), len, vecCallUuid);
        ret = gIapInterface->Iap_Call_AcceptCall(jHandle, acceptAction, vecCallUuid, len);
        delete[] dataArray;
        vecCallUuid.resize(0);
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return ret;
}

JNIEXPORT jint JNICALL native_Iap_Call_EndCall(JNIEnv *env, jclass clazz, jint jHandle,
                                               jint acceptAction, jbyteArray callUuid) {
    int ret = -1;
    jsize len = env->GetArrayLength(callUuid);

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        unsigned char *dataArray = new unsigned char[len + 1];

        if (dataArray == NULL) {
            Iap2Log::d("native_Iap_Call_AcceptCall new data array failed!");
            return ret;
        }

        memset(dataArray, 0, len + 1);
        env->GetByteArrayRegion(callUuid, 0, len, reinterpret_cast<jbyte *>(dataArray));
        hidl_vec<uint8_t> vecCallUuid;
        TypeConvert::charToVecInt8(reinterpret_cast<char *>(dataArray), len, vecCallUuid);
        ret = gIapInterface->Iap_Call_EndCall(jHandle, acceptAction, vecCallUuid, len);
        delete[] dataArray;
        vecCallUuid.resize(0);
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return ret;
}

JNIEXPORT jint JNICALL native_Iap_Call_SwapCalls(JNIEnv *env, jclass clazz, jint jHandle) {
    int ret = -1;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        ret = gIapInterface->Iap_Call_SwapCalls(jHandle);
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return ret;
}

JNIEXPORT jint JNICALL native_Iap_Call_MergeCalls(JNIEnv *env, jclass clazz, jint jHandle) {
    int ret = -1;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        ret = gIapInterface->Iap_Call_MergeCalls(jHandle);
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return ret;
}

JNIEXPORT jint JNICALL native_Iap_Call_HoldStatusUpdate(JNIEnv *env, jclass clazz, jint jHandle,
                                                        jint holdStatus, jbyteArray callUuid) {
    int ret = -1;
    jsize len = env->GetArrayLength(callUuid);

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        unsigned char *dataArray = new unsigned char[len + 1];

        if (dataArray == NULL) {
            Iap2Log::d("native_Iap_Call_AcceptCall new data array failed!");
            return ret;
        }

        memset(dataArray, 0, len + 1);
        env->GetByteArrayRegion(callUuid, 0, len, reinterpret_cast<jbyte *>(dataArray));
        hidl_vec<uint8_t> vecCallUuid;
        TypeConvert::charToVecInt8(reinterpret_cast<char *>(dataArray), len, vecCallUuid);
        ret = gIapInterface->Iap_Call_HoldStatusUpdate(jHandle, holdStatus, vecCallUuid, len);
        delete[] dataArray;
        vecCallUuid.resize(0);
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return ret;
}

JNIEXPORT jint JNICALL native_Iap_Call_MuteStatusUpdate(JNIEnv *env, jclass clazz, jint jHandle,
                                                        jint muteStatus) {
    int ret = -1;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        ret = gIapInterface->Iap_Call_MuteStatusUpdate(jHandle, muteStatus);
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return ret;
}

JNIEXPORT jint JNICALL native_Iap_Call_SendDtmf(JNIEnv *env, jclass clazz, jint jHandle, jint tone,
                                                jbyteArray callUuid) {
    int ret = -1;
    jsize len = env->GetArrayLength(callUuid);

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        unsigned char *dataArray = new unsigned char[len + 1];

        if (dataArray == NULL) {
            Iap2Log::d("native_Iap_Call_AcceptCall new data array failed!");
            return ret;
        }

        memset(dataArray, 0, len + 1);
        env->GetByteArrayRegion(callUuid, 0, len, reinterpret_cast<jbyte *>(dataArray));
        hidl_vec<uint8_t> vecData;
        TypeConvert::charToVecInt8(reinterpret_cast<char *>(dataArray), len, vecData);
        ret = gIapInterface->Iap_Call_SendDTMF(jHandle, tone, vecData, len);
        delete[] dataArray;
        vecData.resize(0);
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return ret;
}

JNIEXPORT jint JNICALL native_Iap_StartVehicleStatus(JNIEnv *env, jclass clazz, jint jHandle,
        jint engineType, jint isLowFuelWarning, jint rangeWarningValid, jint rangeTypeValid) {
    int ret = -1;
    LOGD_TAG(TAG, "native_Iap_StartVehicleStatus engineType:%d ", engineType);
    LOGD_TAG(TAG, "native_Iap_StartVehicleStatus isLowFuelWarning:%d ", isLowFuelWarning);
    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        ret = gIapInterface->Iap_StartVehicleStatus(jHandle, engineType, isLowFuelWarning,
            rangeWarningValid, rangeTypeValid);
    } else {
        LOGD_TAG(TAG, "connect iap service failed!");
    }

    return ret;
}

JNIEXPORT jint JNICALL native_Iap_StartCommunicationsUpdates(JNIEnv *env, jclass clazz,
                                                             jint jHandle) {
    int ret = -1;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        ret = gIapInterface->Iap_StartCommunicationsUpdates(jHandle);
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return ret;
}

/**
 * @brief
 * @note
 * @param  *env:
 * @param  clazz:
 * @param  handle:
 * @retval
 */
JNIEXPORT jint JNICALL native_Iap_CarPlayStartSession(JNIEnv *env, jclass clazz,
    jint jHandle, jobject startSessionInfo) {
    LOGD_TAG(TAG, "call native_Iap_CarPlayStartSession now!");

    Return<uint32_t> ret = -1;
    gJclazz = (jclass)env->NewGlobalRef(clazz);
    gIpodCallback->setJNIEnv(gJclazz);

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {

        CarPlayStartSessionInfo_T mstartSessionInfo;
        memset(&mstartSessionInfo, 0, sizeof(CarPlayStartSessionInfo_T));
        jclass startSessionInfoClass = env->GetObjectClass(startSessionInfo);
        if (startSessionInfoClass == nullptr) {
            Iap2Log::d("native_Iap_CarPlayStartSession get object class failed!\n");
            return ret;
        }
        // isUsbConnected
        jfieldID isUsbConnectedId = env->GetFieldID(startSessionInfoClass, "mIsUsbConnected", "I");
        if (isUsbConnectedId == nullptr) {
            Iap2Log::d("native_Iap_CarPlayStartSession GetFieldID isUsbConnectedId failed!");
            return ret;
        }
        mstartSessionInfo.isUsbConnected = env->GetIntField(startSessionInfo, isUsbConnectedId);

        // listenPort
        jfieldID listenPortId = env->GetFieldID(startSessionInfoClass, "mListenPort", "I");
        if (listenPortId == nullptr) {
            Iap2Log::d("native_Iap_CarPlayStartSession GetFieldID listenPortId failed!");
            return ret;
        }
        mstartSessionInfo.listenPort = env->GetIntField(startSessionInfo, listenPortId);

        // publicKey
        jfieldID publicKeyId = env->GetFieldID(startSessionInfoClass, "mPublicKey", "Ljava/lang/String;");
        if (publicKeyId == nullptr) {
            Iap2Log::d("native_Iap_CarPlayStartSession GetFieldID publicKeyId failed!");
            return ret;
        }
        jstring publicKey = (jstring)env->GetObjectField(startSessionInfo, publicKeyId);
        const char *c_PublicKey = env->GetStringUTFChars(publicKey, JNI_FALSE);
        mstartSessionInfo.publicKey = reinterpret_cast<const uint8_t*>(c_PublicKey);

        // accessoryBtAddr
        jfieldID accessoryBtAddrId = env->GetFieldID(startSessionInfoClass, "mAccessoryBtAddr", "Ljava/lang/String;");
        if (accessoryBtAddrId == nullptr) {
            Iap2Log::d("native_Iap_CarPlayStartSession GetFieldID accessoryBtAddrId failed!");
            return ret;
        }
        jstring accessoryBtAddr = (jstring)env->GetObjectField(startSessionInfo, accessoryBtAddrId);
        const char *c_AccessoryBtAddr = env->GetStringUTFChars(accessoryBtAddr, JNI_FALSE);
        mstartSessionInfo.accessoryBtAddr = reinterpret_cast<const uint8_t*>(c_AccessoryBtAddr);
        // wifissid
        jfieldID wifissidId = env->GetFieldID(startSessionInfoClass, "mWifissid", "Ljava/lang/String;");
        if (wifissidId == nullptr) {
            Iap2Log::d("native_Iap_CarPlayStartSession GetFieldID wifissidId failed!");
            return ret;
        }
        jstring wifissid = (jstring)env->GetObjectField(startSessionInfo, wifissidId);
        const char *c_Wifissid = env->GetStringUTFChars(wifissid, JNI_FALSE);
        mstartSessionInfo.wifissid = reinterpret_cast<const uint8_t*>(c_Wifissid);
        // apPasswd
        jfieldID apPasswdId = env->GetFieldID(startSessionInfoClass, "mApPasswd", "Ljava/lang/String;");
        if (apPasswdId == nullptr) {
            Iap2Log::d("native_Iap_CarPlayStartSession GetFieldID apPasswdId failed!");
            return ret;
        }
        jstring apPasswd = (jstring)env->GetObjectField(startSessionInfo, apPasswdId);
        const char *c_ApPasswd = env->GetStringUTFChars(apPasswd, JNI_FALSE);
        mstartSessionInfo.apPasswd = reinterpret_cast<const uint8_t*>(c_ApPasswd);
        // channel
        jfieldID channelId = env->GetFieldID(startSessionInfoClass, "mChannel", "I");
        if (channelId == nullptr) {
            Iap2Log::d("native_Iap_CarPlayStartSession GetFieldID channelId failed!");
            return ret;
        }
        mstartSessionInfo.channel = env->GetIntField(startSessionInfo, channelId);

        // securityType
        jfieldID securityTypeId = env->GetFieldID(startSessionInfoClass, "mSecurityType", "I");
        if (securityTypeId == nullptr) {
            Iap2Log::d("native_Iap_CarPlayStartSession GetFieldID securityTypeId failed!");
            return ret;
        }
        mstartSessionInfo.securityType = env->GetIntField(startSessionInfo, securityTypeId);

        // version
        jfieldID carplayStackVersionId = env->GetFieldID(startSessionInfoClass, "mCarplayStackVersion",
        "Ljava/lang/String;");
        if (carplayStackVersionId == nullptr) {
            Iap2Log::d("native_Iap_CarPlayStartSession GetFieldID mCarplayStackVersion failed!");
            return ret;
        }
        jstring version = (jstring)env->GetObjectField(startSessionInfo, carplayStackVersionId);
        const char *c_version = env->GetStringUTFChars(version, JNI_FALSE);
        mstartSessionInfo.version = reinterpret_cast<const uint8_t*>(c_version);

        // IP Address
        jfieldID ipAddressId = env->GetFieldID(startSessionInfoClass, "mIpV6Address", "Ljava/lang/String;");
        if (ipAddressId == nullptr) {
            Iap2Log::d("native_Iap_CarPlayStartSession GetFieldID ipAddressId failed!");
            return ret;
        }
        jstring ipAddress = (jstring)env->GetObjectField(startSessionInfo, ipAddressId);
        const char *c_IpAddress = env->GetStringUTFChars(ipAddress, JNI_FALSE);
        mstartSessionInfo.ipAddress = reinterpret_cast<const uint8_t*>(c_IpAddress);

        LOGD_TAG(TAG, "native_Iap_CarPlayStartSession isUsbConnected: %d, listenPort:%d, publicKey:%s",
            mstartSessionInfo.isUsbConnected, mstartSessionInfo.listenPort, mstartSessionInfo.publicKey);
        LOGD_TAG(TAG, "native_Iap_CarPlayStartSession accessoryBtAddr:%s, wifissid: %s, apPasswd:%s, channel:%d, " \
        "carplayStackVersion:%s, ipAddress: %s",
            mstartSessionInfo.accessoryBtAddr, mstartSessionInfo.wifissid, mstartSessionInfo.apPasswd,
            mstartSessionInfo.channel, mstartSessionInfo.version, mstartSessionInfo.ipAddress);
        CarPlayStartSessionInfo_H startInfo;
        TypeConvert::StartInfoStruToHidlStru(mstartSessionInfo, &startInfo);
        ret = gIapInterface->Iap_CarPlayStartSession(jHandle, startInfo);
        LOGD_TAG(TAG, "after call Iap_CarPlayStartSession ret:%d", (int)ret);
        if (!ret.isOk()) {
            LOGD_TAG(TAG, "Iap_CarPlayStartSession called failed!\n");
        }
        env->ReleaseStringUTFChars(publicKey, c_PublicKey);
        env->ReleaseStringUTFChars(accessoryBtAddr, c_AccessoryBtAddr);
        env->ReleaseStringUTFChars(wifissid, c_Wifissid);
        env->ReleaseStringUTFChars(apPasswd, c_ApPasswd);
        env->ReleaseStringUTFChars(version, c_version);
        env->ReleaseStringUTFChars(ipAddress, c_IpAddress);
    } else {
        LOGD_TAG(TAG, "connect iap service failed!");
    }

    LOGD_TAG(TAG, "native_Iap_CarPlayStartSession called ,result = %d \n", (int)ret);
    return ret;
}

JNIEXPORT jint JNICALL native_Iap_StopCommunicationsUpdates(JNIEnv *env, jclass clazz,
                                                            jint jHandle) {
    int ret = -1;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        ret = gIapInterface->Iap_StopCommunicationsUpdates(jHandle);
    } else {
        Iap2Log::d("connect iap service failed!");
    }

    return ret;
}
JNIEXPORT jint JNICALL native_Iap_UpdateSystemConfig(JNIEnv *env, jclass clazz, jint jHandle,
                                                     jint type, jint data) {
    Iap2Log::d("native_Iap_UpdateSystemConfig called!");
    int ret = -1;
    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        ret = gIapInterface->Iap_UpdateSystemConfig(jHandle, type, data);
    } else {
        Iap2Log::d("connect iap service failed!");
    }
    return ret;
}

JNIEXPORT jint JNICALL native_Iap_addRouteForWirrelessCarPlay(JNIEnv *env, jclass clazz, jint jHandle) {
    Iap2Log::d("native_Iap_addRouteForWirrelessCarPlay called!");
    int ret = -1;
    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        ret = gIapInterface->Iap_addRouteForWirrelessCarPlay(jHandle);
    } else {
        Iap2Log::d("connect iap service failed!");
    }
    return ret;
}

JNIEXPORT jint JNICALL native_Iap_deleteRouteForWirrelessCarPlay(JNIEnv *env, jclass clazz, jint jHandle) {
    Iap2Log::d("native_Iap_deleteRouteForWirrelessCarPlay called!");
    int ret = -1;
    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        ret = gIapInterface->Iap_deleteRouteForWirrelessCarPlay(jHandle);
    } else {
        Iap2Log::d("connect iap service failed!");
    }
    return ret;
}

JNIEXPORT jint JNICALL native_Iap_RequestAppLaunch(JNIEnv *env, jclass clazz, jstring AppBundID,
                                                   jint jHandle, jint AppLaunchMethod) {
    Iap2Log::d("native_Iap_RequestAppLaunch");
    int ret = -1;

    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        const char *cstrAppBundID = env->GetStringUTFChars(AppBundID, JNI_FALSE);
        int len = strlen(cstrAppBundID);

        hidl_vec<uint8_t> hidlAppBundID;
        TypeConvert::charToVecInt8(cstrAppBundID, len, hidlAppBundID);

        ret = gIapInterface->Iap_RequestAppLaunch(jHandle, hidlAppBundID, len, AppLaunchMethod);
        Iap2Log::d("Iap_RequestAppLaunch result = %d\n", ret);
        gIapInterface->Iap_GetiAPVersion(jHandle);
        env->ReleaseStringUTFChars(AppBundID, cstrAppBundID);
    } else {
        Iap2Log::d("connect iap service failed!");
    }
    return ret;
}

JNIEXPORT jobject JNICALL native_Iap_GetCarPlayRecentList(JNIEnv *env, jclass clazz, jint handle,
                                                          jint startIndex, jint count) {
    Iap2Log::d("native_Iap_GetCarPlayRecentList called!");
    int ret = -1;
    CarPlayRecentList recentlist;
    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        Return<void> val = gIapInterface->Iap_GetCarPlayRecentList(
            handle, startIndex, count, [&](uint32_t result, const CARPLAYRecentList_H &data) {
                ret = result;
                if (ret == 0) {
                    TypeConvert::HidlStruToCarPlayRecentList(data, &recentlist);
                }
            });
        if (!val.isOk()) {
            Iap2Log::d("native_Iap_GetCarPlayRecentList binder transaction failed!");
            return NULL;
        }
    } else {
        Iap2Log::d("connect iap service failed!");
        recentlist.elements.clear();
        return NULL;
    }
    if (ret != 0) {
        Iap2Log::d(
                 "native_Iap_GetCarPlayRecentList binder transaction failed,Tried all the times!");
        return NULL;
    }
    Iap2Log::d("native_Iap_GetCarPlayRecentList Iap_GetCarPlayRecentList ret = %d!", ret);
    for (std::list<CarPlayRecentSource>::iterator iter = recentlist.elements.begin();
         iter != recentlist.elements.end(); ++iter) {
        Iap2Log::d(
            "native_Iap_GetCarPlayRecentList index = %d, phoneNumber = %s, name = %s, label = %s",
            iter->index, iter->phoneNumber.c_str(), iter->name.c_str(), iter->label.c_str());
    }

    jclass carplay_recent_cls =
        env->FindClass("com/mitsubishielectric/ahu/appservice/smartprojection/common/data/CarPlayRecentInfo");

    if (carplay_recent_cls == NULL) {
        Iap2Log::d("native_Iap_GetCarPlayRecentList find CarPlayRecentInfo class failed!");
        recentlist.elements.clear();
        return NULL;
    }

    jmethodID carplay_recent_costruct =
        env->GetMethodID(carplay_recent_cls, "<init>", CARPLAY_RECENT_INFO_CLASS);

    if (carplay_recent_costruct == NULL) {
        Iap2Log::d(
                 "native_Iap_GetCarPlayRecentList find carplay_recent_costruct jmethodID failed!");
        recentlist.elements.clear();
        return NULL;
    }

    jclass list_cls = env->FindClass("java/util/ArrayList");

    if (list_cls == NULL) {
        Iap2Log::d("native_Iap_GetCarPlayRecentList find arraylist class failed!");
        recentlist.elements.clear();
        return NULL;
    }

    jmethodID list_costruct = env->GetMethodID(list_cls, "<init>", "()V");
    jobject array_list_obj = env->NewObject(list_cls, list_costruct);
    jmethodID array_list_add = env->GetMethodID(list_cls, "add", "(Ljava/lang/Object;)Z");

    jclass recent_cls =
        env->FindClass("com/mitsubishielectric/ahu/appservice/smartprojection/common/data/CarPlayRecentItem");
    if (recent_cls == NULL) {
        Iap2Log::d("native_Iap_GetCarPlayRecentList find CarPlayRecentItem class failed!");
        recentlist.elements.clear();
        return NULL;
    }

    jmethodID recent_costruct = env->GetMethodID(recent_cls, "<init>", CARPLAY_RECENT_LIST_CLASS);

    for (std::list<CarPlayRecentSource>::iterator iter = recentlist.elements.begin();
         iter != recentlist.elements.end(); ++iter) {
        int index = iter->index;
        jstring name = char_to_jstring(env, iter->name.c_str());
        jstring phoneNumber = char_to_jstring(env, iter->phoneNumber.c_str());
        int type = iter->type;
        jstring label = char_to_jstring(env, iter->label.c_str());
        jstring abId = char_to_jstring(env, iter->addressBookID.c_str());
        int service = iter->service;
        jlong unixTimeStamp = iter->unixTimestamp;
        int duration = iter->duration;
        int occurrences = iter->occurrences;

        jobject recent_source_obj =
            env->NewObject(recent_cls, recent_costruct, name, phoneNumber, index, type, label, abId,
                           service, unixTimeStamp, duration, occurrences);

        env->CallBooleanMethod(array_list_obj, array_list_add, recent_source_obj);
        env->DeleteLocalRef(recent_source_obj);
        env->DeleteLocalRef(name);
        env->DeleteLocalRef(phoneNumber);
        env->DeleteLocalRef(label);
        env->DeleteLocalRef(abId);
        // env->PopLocalFrame(NULL);
        // }
    }

    jobject recent_list_obj =
        env->NewObject(carplay_recent_cls, carplay_recent_costruct, array_list_obj, recentlist.size,
                       recentlist.totalnum, recentlist.start, recentlist.end);
    env->DeleteLocalRef(array_list_obj);
    recentlist.elements.clear();
    env->DeleteLocalRef(carplay_recent_cls);
    env->DeleteLocalRef(list_cls);
    env->DeleteLocalRef(recent_cls);
    return recent_list_obj;
}

JNIEXPORT jobject JNICALL native_Iap_GetCarPlayFavoriteList(JNIEnv *env, jclass clazz, jint handle,
                                                            jint startIndex, jint count) {
    Iap2Log::d("native_Iap_GetCarPlayFavoriteList called!");
    int ret = -1;
    CarPlayFavoriteList favoritelist;
    if ((gIapNativeClient != nullptr) && gIapNativeClient->isConnect() &&
        (gIapInterface != nullptr)) {
        Return<void> val = gIapInterface->Iap_GetCarPlayFavoriteList(
            handle, startIndex, count, [&](uint32_t result, const CARPLAYFavoriteList_H &data) {
                ret = result;
                if (ret == 0) {
                    TypeConvert::HidlStruToCarPlayFavoriteList(data, &favoritelist);
                }
            });
        if (!val.isOk()) {
            Iap2Log::d("native_Iap_GetCarPlayFavoriteList binder transaction failed!");
            return NULL;
        }
    } else {
        Iap2Log::d("connect iap service failed!");
        favoritelist.elements.clear();
        return NULL;
    }
    if (ret != 0) {
        Iap2Log::d(
            "native_Iap_GetCarPlayFavoriteList binder transaction failed,Tried all the times!");
        return NULL;
    }
    Iap2Log::d("native_Iap_GetCarPlayFavoriteList Iap_GetCarPlayFavoriteList ret = %d!", ret);
    for (std::list<CarPlayFavoriteSource>::iterator iter = favoritelist.elements.begin();
         iter != favoritelist.elements.end(); ++iter) {
        Iap2Log::d("native_Iap_GetCarPlayFavoriteList index = %d, phoneNumber = %s, name = %s!",
                 iter->index, iter->phoneNumber.c_str(), iter->name.c_str());
    }

    jclass carplay_favorite_cls =
        env->FindClass("com/mitsubishielectric/ahu/appservice/smartprojection/common/data/CarPlayFavoriteInfo");

    if (carplay_favorite_cls == NULL) {
        Iap2Log::d("native_Iap_GetCarPlayFavoriteList find CarPlayFavoriteInfo class failed!");
        favoritelist.elements.clear();
        return NULL;
    }

    jmethodID carplay_favorite_costruct =
        env->GetMethodID(carplay_favorite_cls, "<init>", CARPLAY_FAVORITE_INFO_CLASS);

    if (carplay_favorite_costruct == NULL) {
        Iap2Log::d(
            "native_Iap_GetCarPlayFavoriteList find carplay_favorite_costruct jmethodID failed!");
        favoritelist.elements.clear();
        return NULL;
    }

    jclass list_cls = env->FindClass("java/util/ArrayList");

    if (list_cls == NULL) {
        Iap2Log::d("native_Iap_GetCarPlayFavoriteList find arraylist class failed!");
        favoritelist.elements.clear();
        return NULL;
    }

    jmethodID list_costruct = env->GetMethodID(list_cls, "<init>", "()V");
    jobject array_list_obj = env->NewObject(list_cls, list_costruct);
    jmethodID array_list_add = env->GetMethodID(list_cls, "add", "(Ljava/lang/Object;)Z");

    jclass favorite_cls =
        env->FindClass("com/mitsubishielectric/ahu/appservice/smartprojection/common/data/CarPlayFavoriteItem");
    if (favorite_cls == NULL) {
        Iap2Log::d("native_Iap_GetCarPlayFavoriteList find CarPlayFavoriteItem class failed!");
        favoritelist.elements.clear();
        return NULL;
    }

    jmethodID favorite_costruct =
        env->GetMethodID(favorite_cls, "<init>", CARPLAY_FAVORITE_LIST_CLASS);

    for (std::list<CarPlayFavoriteSource>::iterator iter = favoritelist.elements.begin();
         iter != favoritelist.elements.end(); ++iter) {
        int index = iter->index;
        jstring name = char_to_jstring(env, iter->name.c_str());
        jstring phoneNumber = char_to_jstring(env, iter->phoneNumber.c_str());
        jstring label = char_to_jstring(env, iter->label.c_str());
        jstring abId = char_to_jstring(env, iter->addressBookID.c_str());
        int service = iter->service;
        jobject favorite_source_obj = env->NewObject(favorite_cls, favorite_costruct, name,
                                                     phoneNumber, index, label, abId, service);
        env->CallBooleanMethod(array_list_obj, array_list_add, favorite_source_obj);
        env->DeleteLocalRef(favorite_source_obj);
        env->DeleteLocalRef(name);
        env->DeleteLocalRef(phoneNumber);
        env->DeleteLocalRef(label);
        env->DeleteLocalRef(abId);
        // env->PopLocalFrame(NULL);
        // }
    }

    jobject favorite_list_obj = env->NewObject(
        carplay_favorite_cls, carplay_favorite_costruct, array_list_obj, favoritelist.size,
        favoritelist.totalnum, favoritelist.start, favoritelist.end);
    env->DeleteLocalRef(array_list_obj);
    favoritelist.elements.clear();
    env->DeleteLocalRef(carplay_favorite_cls);
    env->DeleteLocalRef(list_cls);
    env->DeleteLocalRef(favorite_cls);
    return favorite_list_obj;
}

// ----------------------------------------------------------------------------
/*
 * JNI registration.
 */
static JNINativeMethod gMethods[] = {
    {"native_Iap_CreateIpodDevice", "(Lcom/mitsubishielectric/ahu/appservice/smartprojection/ipod/IapDeviceConfig;)I",
     reinterpret_cast<void *>(native_Iap_CreateIapDevice)},
    {"native_Iap_isCreateIpodDevice", "(Ljava/lang/String;II)I",
     reinterpret_cast<void *>(native_Iap_isCreateIpodDevice)},
    {"native_Iap_GetIapVersion", "(I)I", reinterpret_cast<void *>(native_Iap_GetiAPVersion)},
    {"native_Iap_Init", "(I)I", reinterpret_cast<void *>(native_Iap_Init)},
    {"native_Iap_Init_Auth", "(I)I", reinterpret_cast<void *>(native_Iap_Init_Auth)},
    {"native_Iap_Init_Play", "(I)I", reinterpret_cast<void *>(native_Iap_Init_Play)},
    {"native_Iap_DeInit", "(I)I", reinterpret_cast<void *>(native_Iap_DeInit)},
    {"native_Iap_GetIpodName", "(I)Ljava/lang/String;",
     reinterpret_cast<void *>(native_Iap_GetDeviceName)},
    {"native_Iap_PlayControl", "(II)I", reinterpret_cast<void *>(native_Iap_PlayControl)},
    {"native_Iap_PlaySong", "(II)I", reinterpret_cast<void *>(native_Iap_PlaySong)},
    {"native_Iap_PlaySongList", "(II[Ljava/lang/String;)I",
     reinterpret_cast<void *>(native_Iap_PlaySongList)},
    {"native_Iap_PlayCurrentAllSongs", "(II)I",
     reinterpret_cast<void *>(native_Iap_PlayCurrentAllSongs)},
    {"native_Iap_ShufflePlayCurrentAllSongs", "(II)I",
     reinterpret_cast<void *>(native_Iap_ShufflePlayCurrentAllSongs)},
    {"native_Iap_GetSubContentsAllMediaItems",
     "(III)Lcom/mitsubishielectric/ahu/appservice/smartprojection/common/data/IpodMediaInfo;",
     reinterpret_cast<void *>(native_Iap_GetSubContentsAllMediaItems)},
    {"native_Iap_SetPlayPosition", "(IJ)I", reinterpret_cast<void *>(native_Iap_SetPlayPosition)},
    {"native_Iap_GetSampleRate", "(I)I", reinterpret_cast<void *>(native_Iap_GetSampleRate)},
    {"native_Iap_GetSongDuration", "(I)J", reinterpret_cast<void *>(native_Iap_GetSongDuration)},
    {"native_Iap_GetPlayPosition", "(I)J", reinterpret_cast<void *>(native_Iap_GetPlayPosition)},
    {"native_Iap_GetChapterIndex", "(I)J", reinterpret_cast<void *>(native_Iap_GetChapterIndex)},
    {"native_Iap_GetChapterCount", "(I)J", reinterpret_cast<void *>(native_Iap_GetChapterCount)},
    {"native_Iap_GetNowPlayingTrackIndex", "(I)J",
     reinterpret_cast<void *>(native_Iap_GetNowPlayingTrackIndex)},
    {"native_Iap_GetNumPlayingTracks", "(I)J",
     reinterpret_cast<void *>(native_Iap_GetNumPlayingTracks)},
    {"native_Iap_SetShuffle", "(II)I", reinterpret_cast<void *>(native_Iap_SetShuffle)},
    {"native_Iap_GetShuffle", "(I)I", reinterpret_cast<void *>(native_Iap_GetShuffle)},
    {"native_Iap_SetRepeat", "(II)I", reinterpret_cast<void *>(native_Iap_SetRepeat)},
    {"native_Iap_GetRepeat", "(I)I", reinterpret_cast<void *>(native_Iap_GetRepeat)},
    {"native_Iap_GetPlayStatus", "(I)I", reinterpret_cast<void *>(native_Iap_GetPlayStatus)},
    {"native_Iap_GetArtworkSize", "(I)J", reinterpret_cast<void *>(native_Iap_GetArtworkSize)},
    {"native_Iap_ResetMediaList", "(I)I", reinterpret_cast<void *>(native_Iap_ResetMediaList)},
    {"native_Iap_SelectMediaList", "(III)I", reinterpret_cast<void *>(native_Iap_SelectMediaList)},
    {"native_Iap_BtComponentInfo", "(II)V", reinterpret_cast<void *>(native_Iap_BTComponentInfo)},
    {"native_Iap_StartBtConnectionUpdates", "(I)V",
     reinterpret_cast<void *>(native_Iap_StartBTConnectionUpdates)},
    {"native_Iap_StopBtConnectionUpdates", "(I)V",
     reinterpret_cast<void *>(native_Iap_StopBTConnectionUpdates)},
    {"native_Iap_SetAccessoryBtMacAddress", "(Ljava/lang/String;I)I",
     reinterpret_cast<void *>(native_Iap_SetAccessoryBTMACAddress)},
    {"native_Iap_GetA2dpConnectionStatus", "(I)I",
     reinterpret_cast<void *>(native_Iap_GetA2DPConnectionStatus)},
    {"native_Iap_GetHfpConnectionStatus", "(I)I",
     reinterpret_cast<void *>(native_Iap_GetHFPConnectionStatus)},
    {"native_Iap_GetBtProfile", "(I)J", reinterpret_cast<void *>(native_Iap_GetBtProfile)},
    {"native_Iap_upCarPlayNetInf", "(II)I", reinterpret_cast<void *>(native_Iap_upCarPlayNetInf)},
    {"native_Iap_UsbRoleSwitch", "(I)V", reinterpret_cast<void *>(native_Iap_UsbRoleSwitch)},
    {"native_Iap_StartIpodAudio", "(II)I", reinterpret_cast<void *>(native_Iap_StartIpodAudio)},
    {"native_Iap_StopIpodAudio", "(I)I", reinterpret_cast<void *>(native_Iap_StopIpodAudio)},
    {"native_Iap_GetTrackInfo", "(II)Lcom/mitsubishielectric/ahu/appservice/smartprojection/common/data/IpodId3Info;",
     reinterpret_cast<void *>(native_Iap_GetTrackInfo)},
    {"native_Iap_GetMediaList",
        "(III)Lcom/mitsubishielectric/ahu/appservice/smartprojection/common/data/IpodMediaInfo;",
     reinterpret_cast<void *>(native_Iap_GetMediaList)},
    {"native_Iap_GetNowPlayingList",
        "(III)Lcom/mitsubishielectric/ahu/appservice/smartprojection/common/data/IpodMediaInfo;",
     reinterpret_cast<void *>(native_Iap_GetNowPlayingList)},
    {"native_Iap_ExecShellCmd", "(Ljava/lang/String;)V",
     reinterpret_cast<void *>(native_Iap_ExecShellCmd)},
    {"native_Iap_StartInfoUpdate", "(I)I", reinterpret_cast<void *>(native_Iap_StartInfoUpdate)},
    {"native_Iap_StartTelephony", "(I)I", reinterpret_cast<void *>(native_Iap_StartTelephony)},
    {"native_Iap_StopTelephony", "(I)I", reinterpret_cast<void *>(native_Iap_StopTelephony)},
    {"native_Iap_GetCertificationData", "()[B",
     reinterpret_cast<void *>(native_Iap_GetCertificationData)},
    {"native_Iap_SetLocationInfo", "(I[BI)I", reinterpret_cast<void *>(native_Iap_SetLocationInfo)},
    {"native_Iap_Tele_GetRemoteId", "(I)[B", reinterpret_cast<void *>(native_Iap_Tele_GetRemoteId)},
    {"native_Iap_Tele_GetDisplayName", "(I)[B",
     reinterpret_cast<void *>(native_Iap_Tele_GetDisplayName)},
    {"native_Iap_Tele_GetCallUuid", "(I)[B", reinterpret_cast<void *>(native_Iap_Tele_GetCallUuid)},
    {"native_Iap_Tele_GetLabel", "(I)[B", reinterpret_cast<void *>(native_Iap_Tele_GetLabel)},
    {"native_Iap_Tele_GetCarrierName", "(I)[B",
     reinterpret_cast<void *>(native_Iap_Tele_GetCarrierName)},
    {"native_Iap_Eap_SendData", "(II[BI)I", reinterpret_cast<void *>(native_Iap_Eap_SendData)},
    {"native_Iap_OobSetAccessoryBtDevClass", "(II)I",
     reinterpret_cast<void *>(native_Iap_OobSetAccessoryBtDevClass)},
    {"native_Iap_OobSetCompletionInfo", "(II)I",
     reinterpret_cast<void *>(native_Iap_OobSetCompletionInfo)},
    {"native_Iap_OobGetLinkKey",
        "(I)Lcom/mitsubishielectric/ahu/appservice/smartprojection/common/data/CarPlayOobLinkKey;",
     reinterpret_cast<void *>(native_Iap_OobGetLinkKey)},
    {"native_Iap_setAccWifiInfo", "(ILjava/lang/String;Ljava/lang/String;I)I",
     reinterpret_cast<void *>(native_Iap_setAccWifiInfo)},
    {"native_Iap_Call_InitiateCall", "(I[I[B[B)I",
     reinterpret_cast<void *>(native_Iap_Call_InitiateCall)},
    {"native_Iap_Call_AcceptCall", "(II[B)I", reinterpret_cast<void *>(native_Iap_Call_AcceptCall)},
    {"native_Iap_Call_EndCall", "(II[B)I", reinterpret_cast<void *>(native_Iap_Call_EndCall)},
    {"native_Iap_Call_SwapCalls", "(I)I", reinterpret_cast<void *>(native_Iap_Call_SwapCalls)},
    {"native_Iap_Call_MergeCalls", "(I)I", reinterpret_cast<void *>(native_Iap_Call_MergeCalls)},
    {"native_Iap_Call_HoldStatusUpdate", "(II[B)I",
     reinterpret_cast<void *>(native_Iap_Call_HoldStatusUpdate)},
    {"native_Iap_Call_MuteStatusUpdate", "(II)I",
     reinterpret_cast<void *>(native_Iap_Call_MuteStatusUpdate)},
    {"native_Iap_Call_SendDtmf", "(II[B)I", reinterpret_cast<void *>(native_Iap_Call_SendDtmf)},
    {"native_Iap_StartCommunicationsUpdates", "(I)I",
     reinterpret_cast<void *>(native_Iap_StartCommunicationsUpdates)},
    {"native_Iap_StopCommunicationsUpdates", "(I)I",
     reinterpret_cast<void *>(native_Iap_StopCommunicationsUpdates)},
    {"native_Iap_RequestAppLaunch", "(Ljava/lang/String;II)I",
     reinterpret_cast<void *>(native_Iap_RequestAppLaunch)},
    {"native_Iap_GetCarPlayRecentList",
     "(III)Lcom/mitsubishielectric/ahu/appservice/smartprojection/common/data/CarPlayRecentInfo;",
     reinterpret_cast<void *>(native_Iap_GetCarPlayRecentList)},
    {"native_Iap_GetCarPlayFavoriteList",
     "(III)Lcom/mitsubishielectric/ahu/appservice/smartprojection/common/data/CarPlayFavoriteInfo;",
     reinterpret_cast<void *>(native_Iap_GetCarPlayFavoriteList)},
    {"native_Iap_UpdateSystemConfig", "(III)I",
     reinterpret_cast<void *>(native_Iap_UpdateSystemConfig)},
    {"native_Iap_StartVehicleStatus", "(IIIII)I",
          reinterpret_cast<void *>(native_Iap_StartVehicleStatus)},
    {"native_Iap_CarPlayStartSession",
     "(ILcom/mitsubishielectric/ahu/appservice/smartprojection/ipod/CarPlayStartSessionInfo;)I",
     reinterpret_cast<void *>(native_Iap_CarPlayStartSession)},
     {"native_Iap_addRouteForWirrelessCarPlay", "(I)I",
     reinterpret_cast<void *>(native_Iap_addRouteForWirrelessCarPlay)},
    {"native_Iap_deleteRouteForWirrelessCarPlay", "(I)I",
     reinterpret_cast<void *>(native_Iap_deleteRouteForWirrelessCarPlay)},
};
static int registerNativeMethods(JNIEnv *env, const char *className, JNINativeMethod *methods,
                                 int numMethods) {
    jclass clazz;
    clazz = env->FindClass(className);

    if (clazz == NULL) {
        Iap2Log::d("registerNativeMethods clazz is null!");
        return JNI_FALSE;
    }

    Iap2Log::d("RegisterNatives className = %s \n", className);
    Iap2Log::d("RegisterNatives numMethods = %d \n", numMethods);
    int ret = env->RegisterNatives(clazz, methods, numMethods);

    if (ret < 0) {
        Iap2Log::d("RegisterNatives failed! err code = %d \n", ret);
        return JNI_FALSE;
    }

    // iap lib initialization
    bool bRet = IapService_init();
    return JNI_TRUE;
}
/**
 * Register the native method.
 */
static int registerNatives(JNIEnv *env) {
    if (!registerNativeMethods(env, IAP_JNIREG_CLASS, gMethods,
                               sizeof(gMethods) / sizeof(gMethods[0]))) {
        Iap2Log::d("registerNativeMethods failed!");
        return JNI_FALSE;
    }

    return JNI_TRUE;
}
/**
 * If you want to achieve dynamic registration, this method must achieve dynamic
 * registration work here.
 */
JNIEXPORT jint JNICALL JNI_OnLoad(JavaVM *vm, void *reserved) {
    JNIEnv *env = NULL;
    jint result = -1;

    if (vm->GetEnv(reinterpret_cast<void **>(&env), JNI_VERSION_1_4) != JNI_OK) {
        return -1;
    }

    assert(env != NULL);

    if (!registerNatives(env)) {
        return -1;
    }

    result = JNI_VERSION_1_4;
    return result;
}
JNIEXPORT void JNICALL JNI_OnUnload(JavaVM *vm, void *reserved) {
    Iap2Log::d("JNI_OnUnload");
    IapService_uninit();
}
#ifdef __cplusplus
}
#endif
