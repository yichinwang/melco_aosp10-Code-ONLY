/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define EXTINPKEY_PACKAGE_NAME \
    "com/mitsubishielectric/ahu/efw/externalinputkeyservice/IExternalInputKeyServiceImpl"

#include <map>
#include <vector>

#include "EIKLibProvider.h"
#include "Error.h"
#include "externalinputkey_jni.h"
#include "libExternalInputKey.h"

#include "EIKServiceClientProvider.h"

namespace extinpkey = com::mitsubishielectric::ahu::extinpkey;
namespace common = com::mitsubishielectric::ahu::common;

static constexpr int ERR_FAILED = -1;
static constexpr int ERR_SUCCESS = -1;

static jobject extKeyServiceObj = NULL;
static jclass extKeyServiceClz = NULL;
static JavaVM* sJvm = NULL;

using EIKLibProviderPtr = std::shared_ptr<extinpkey::EIKLibProvider>;

std::map<int, EIKLibProviderPtr> mEIKLibProviders;

std::unique_ptr<extinpkey::EIKServiceClientProvider> mEIKServiceClientProvider;

jint JNI_OnLoad(JavaVM* vm, void*)
{
    sJvm = vm;
    return JNI_VERSION_1_6;
}

EIKLibProviderPtr get_provider(int pid)
{
    EIKLibProviderPtr pEIKLibProvider = nullptr;
    auto it = mEIKLibProviders.find(pid);
    if (it != mEIKLibProviders.end()) {
        pEIKLibProvider = it->second;
    }
    return pEIKLibProvider;
}

JNIEXPORT void JNICALL
Java_com_mitsubishielectric_ahu_efw_externalinputkeyservice_IExternalInputKeyServiceImpl_addProviderNative(
    JNIEnv*,
    jobject,
    jint pid)
{
    mEIKLibProviders.insert(std::make_pair(
        pid, std::make_shared<extinpkey::EIKLibProvider>(pid, onKeyPressCB, onLongKeyPressCB,
                                                         onShortKeyPressCB, onMonitorKeyCB)));
}

JNIEXPORT jboolean JNICALL
Java_com_mitsubishielectric_ahu_efw_externalinputkeyservice_IExternalInputKeyServiceImpl_isProviderExistsNative(
    JNIEnv*,
    jobject,
    jint pid)
{
    return mEIKLibProviders.find(pid) != mEIKLibProviders.end();
}

JNIEXPORT void JNICALL
Java_com_mitsubishielectric_ahu_efw_externalinputkeyservice_IExternalInputKeyServiceImpl_removeProviderNative(
    JNIEnv*,
    jobject,
    jint pid)
{
    mEIKLibProviders.erase(pid);
}

JNIEXPORT jint JNICALL
Java_com_mitsubishielectric_ahu_efw_externalinputkeyservice_IExternalInputKeyServiceImpl_initNativeResource(
    JNIEnv* env,
    jobject obj)
{
    extinpkey::InitializeLibExternalInputKeyLogMessages();
    extKeyServiceObj = env->NewGlobalRef(obj);
    extKeyServiceClz =
        static_cast<jclass>(env->NewGlobalRef(env->FindClass(EXTINPKEY_PACKAGE_NAME)));
    return ERR_SUCCESS;
}

JNIEXPORT jint JNICALL
Java_com_mitsubishielectric_ahu_efw_externalinputkeyservice_IExternalInputKeyServiceImpl_terminateNativeResource(
    JNIEnv*,
    jobject)
{
    extinpkey::TerminateLibExternalInputKeyLogMessages();
    return ERR_SUCCESS;
}

JNIEXPORT jint JNICALL
Java_com_mitsubishielectric_ahu_efw_externalinputkeyservice_IExternalInputKeyServiceImpl_suspendKeyEventsNotificationNative(
    JNIEnv*,
    jobject,
    jint pid,
    jint key)
{
    int result = ERR_FAILED;
    EIKLibProviderPtr pEIKLibProvider = get_provider(pid);
    if (pEIKLibProvider != nullptr) {
        result = pEIKLibProvider->suspendKeyEventsNotification(key);
    }
    else {
    }
    return result;
}

JNIEXPORT jint JNICALL
Java_com_mitsubishielectric_ahu_efw_externalinputkeyservice_IExternalInputKeyServiceImpl_suspendKeyEventsNotificationListNative(
    JNIEnv* env,
    jobject,
    jint pid,
    jintArray keyCodes)
{
    int result = ERR_FAILED;
    jsize lenKeyCode = env->GetArrayLength(keyCodes);
    std::vector<int> keyList;
    jint* keyCodeArray = env->GetIntArrayElements(keyCodes, NULL);

    for (int i = 0; i < lenKeyCode; i++) {
        keyList.push_back(keyCodeArray[i]);
    }

    env->ReleaseIntArrayElements(keyCodes, keyCodeArray, JNI_ABORT);

    EIKLibProviderPtr pEIKLibProvider = get_provider(pid);
    if (pEIKLibProvider.get() != nullptr) {
        result = pEIKLibProvider->suspendKeyEventsNotification(keyList);
    }
    else {
    }

    return result;
}

JNIEXPORT jint JNICALL
Java_com_mitsubishielectric_ahu_efw_externalinputkeyservice_IExternalInputKeyServiceImpl_subscribeMonitorAllKeysNative(
    JNIEnv*,
    jobject,
    jint pid,
    jint listenerId)
{
    int result = ERR_FAILED;
    EIKLibProviderPtr pEIKLibProvider = get_provider(pid);
    if (pEIKLibProvider != nullptr) {
        result = pEIKLibProvider->subscribeMonitorAllKeys(listenerId);
    }
    else {
    }
    return result;
}

JNIEXPORT jint JNICALL
Java_com_mitsubishielectric_ahu_efw_externalinputkeyservice_IExternalInputKeyServiceImpl_subscribeKeyPressNative(
    JNIEnv*,
    jobject,
    jint pid,
    jint keyCode,
    jint keyPrio,
    jint listenerId)
{
    int result = ERR_FAILED;
    EIKLibProviderPtr pEIKLibProvider = get_provider(pid);
    if (pEIKLibProvider != nullptr) {
        result = pEIKLibProvider->subscribeKey(keyCode, keyPrio, listenerId);
    }
    else {
    }
    return result;
}

JNIEXPORT jint JNICALL
Java_com_mitsubishielectric_ahu_efw_externalinputkeyservice_IExternalInputKeyServiceImpl_subscribeKeyLongPressNative(
    JNIEnv*,
    jobject,
    jint pid,
    jint key,
    jint listenerId)
{
    int result = ERR_FAILED;
    EIKLibProviderPtr pEIKLibProvider = get_provider(pid);
    if (pEIKLibProvider != nullptr) {
        result = pEIKLibProvider->subscribeKeyLongPress(key, listenerId);
    }
    else {
    }
    return result;
}

JNIEXPORT jint JNICALL
Java_com_mitsubishielectric_ahu_efw_externalinputkeyservice_IExternalInputKeyServiceImpl_subscribeKeyShortPressNative(
    JNIEnv*,
    jobject,
    jint pid,
    jint key,
    jint listenerId)
{
    int result = ERR_FAILED;
    EIKLibProviderPtr pEIKLibProvider = get_provider(pid);
    if (pEIKLibProvider != nullptr) {
        result = pEIKLibProvider->subscribeKeyShortPress(key, listenerId);
    }
    else {
    }
    return result;
}

JNIEXPORT jint JNICALL
Java_com_mitsubishielectric_ahu_efw_externalinputkeyservice_IExternalInputKeyServiceImpl_subscribeMonitorKeyNative(
    JNIEnv*,
    jobject,
    jint pid,
    jint key,
    jint listenerId)
{
    int result = ERR_FAILED;
    EIKLibProviderPtr pEIKLibProvider = get_provider(pid);
    if (pEIKLibProvider != nullptr) {
        result = pEIKLibProvider->subscribeMonitorKey(key, listenerId);
    }
    else {
    }
    return result;
}

JNIEXPORT jint JNICALL
Java_com_mitsubishielectric_ahu_efw_externalinputkeyservice_IExternalInputKeyServiceImpl_subscribeKeyListNative(
    JNIEnv* env,
    jobject,
    jint pid,
    jintArray keyCodes,
    jintArray keyPrios,
    jint listenerId)
{
    int result = ERR_FAILED;
    jsize lenKeyCode = env->GetArrayLength(keyCodes);
    jsize lenKeyPrio = env->GetArrayLength(keyPrios);
    if (lenKeyCode == lenKeyPrio) {
        std::vector<extinpkey::KeyPriority> keyPriority;
        jint* keyCodeArray = env->GetIntArrayElements(keyCodes, NULL);
        jint* keyPrioArray = env->GetIntArrayElements(keyPrios, NULL);

        for (int i = 0; i < lenKeyCode; i++) {
            keyPriority.push_back(
                std::make_pair(static_cast<extinpkey::EKey>(keyCodeArray[i]),
                               static_cast<extinpkey::EKeyPriority>(keyPrioArray[i])));
        }

        env->ReleaseIntArrayElements(keyCodes, keyCodeArray, JNI_ABORT);
        env->ReleaseIntArrayElements(keyPrios, keyPrioArray, JNI_ABORT);

        EIKLibProviderPtr pEIKLibProvider = get_provider(pid);
        if (pEIKLibProvider.get() != nullptr) {
            result = pEIKLibProvider->subscribeKeyList(keyPriority, listenerId);
        }
        else {
        }
    }
    else {
    }
    return result;
}

JNIEXPORT jint JNICALL
Java_com_mitsubishielectric_ahu_efw_externalinputkeyservice_IExternalInputKeyServiceImpl_subscribeMonitorKeyListNative(
    JNIEnv* env,
    jobject,
    jint pid,
    jintArray keyCodes,
    jint listenerId)
{
    int result = ERR_FAILED;
    jsize lenKeyCode = env->GetArrayLength(keyCodes);
    std::vector<extinpkey::EKey> keys;
    jint* keyCodeArray = env->GetIntArrayElements(keyCodes, NULL);
    for (int i = 0; i < lenKeyCode; i++) {
        keys.push_back((static_cast<extinpkey::EKey>(keyCodeArray[i])));
    }

    env->ReleaseIntArrayElements(keyCodes, keyCodeArray, JNI_ABORT);

    EIKLibProviderPtr pEIKLibProvider = get_provider(pid);
    if (pEIKLibProvider.get() != nullptr) {
        result = pEIKLibProvider->subscribeMonitorKeyList(keys, listenerId);
    }
    else {
    }
    return result;
}

JNIEXPORT jint JNICALL
Java_com_mitsubishielectric_ahu_efw_externalinputkeyservice_IExternalInputKeyServiceImpl_resumeKeyEventsNotificationNative(
    JNIEnv*,
    jobject,
    jint pid,
    jint key)
{
    int result = ERR_FAILED;
    EIKLibProviderPtr pEIKLibProvider = get_provider(pid);
    if (pEIKLibProvider != nullptr) {
        result = pEIKLibProvider->resumeKeyEventsNotification(key);
    }
    else {
    }
    return result;
}

JNIEXPORT jint JNICALL
Java_com_mitsubishielectric_ahu_efw_externalinputkeyservice_IExternalInputKeyServiceImpl_resumeKeyEventsNotificationListNative(
    JNIEnv* env,
    jobject,
    jint pid,
    jintArray keyCodes)
{
    int result = ERR_FAILED;
    jsize lenKeyCode = env->GetArrayLength(keyCodes);
    std::vector<int> keyList;
    jint* keyCodeArray = env->GetIntArrayElements(keyCodes, NULL);

    for (int i = 0; i < lenKeyCode; i++) {
        keyList.push_back(keyCodeArray[i]);
    }

    env->ReleaseIntArrayElements(keyCodes, keyCodeArray, JNI_ABORT);

    EIKLibProviderPtr pEIKLibProvider = get_provider(pid);
    if (pEIKLibProvider.get() != nullptr) {
        result = pEIKLibProvider->resumeKeyEventsNotification(keyList);
    }
    else {
    }

    return result;
}

JNIEXPORT int JNICALL
Java_com_mitsubishielectric_ahu_efw_externalinputkeyservice_IExternalInputKeyServiceImpl_unsubscribeMonitorAllKeysNative(
    JNIEnv*,
    jobject,
    jint pid,
    jint listenerId)
{
    int result = common::Error::ERR_FAILED;
    EIKLibProviderPtr pEIKLibProvider = get_provider(pid);
    if (pEIKLibProvider != nullptr) {
        result = pEIKLibProvider->unsubscribeMonitorAllKeys(listenerId);
    }
    else {
    }
    return result;
}

JNIEXPORT int JNICALL
Java_com_mitsubishielectric_ahu_efw_externalinputkeyservice_IExternalInputKeyServiceImpl_unsubscribeKeyPressNative(
    JNIEnv*,
    jobject,
    jint pid,
    jint key,
    jint listenerId)
{
    int result = common::Error::ERR_FAILED;
    EIKLibProviderPtr pEIKLibProvider = get_provider(pid);
    if (pEIKLibProvider != nullptr) {
        result = pEIKLibProvider->unsubscribeKey(key, listenerId);
    }
    else {
    }
    return result;
}

JNIEXPORT int JNICALL
Java_com_mitsubishielectric_ahu_efw_externalinputkeyservice_IExternalInputKeyServiceImpl_unsubscribeKeyLongPressNative(
    JNIEnv*,
    jobject,
    jint pid,
    jint key,
    jint listenerId)
{
    int result = common::Error::ERR_FAILED;
    EIKLibProviderPtr pEIKLibProvider = get_provider(pid);
    if (pEIKLibProvider != nullptr) {
        result = pEIKLibProvider->unsubscribeKeyLongPress(key, listenerId);
    }
    else {
    }
    return result;
}

JNIEXPORT int JNICALL
Java_com_mitsubishielectric_ahu_efw_externalinputkeyservice_IExternalInputKeyServiceImpl_unsubscribeKeyShortPressNative(
    JNIEnv*,
    jobject,
    jint pid,
    jint key,
    jint listenerId)
{
    int result = common::Error::ERR_FAILED;
    EIKLibProviderPtr pEIKLibProvider = get_provider(pid);
    if (pEIKLibProvider != nullptr) {
        result = pEIKLibProvider->unsubscribeKeyShortPress(key, listenerId);
    }
    else {
    }
    return result;
}

JNIEXPORT int JNICALL
Java_com_mitsubishielectric_ahu_efw_externalinputkeyservice_IExternalInputKeyServiceImpl_unsubscribeMonitorKeyNative(
    JNIEnv*,
    jobject,
    jint pid,
    jint key,
    jint listenerId)
{
    int result = common::Error::ERR_FAILED;
    EIKLibProviderPtr pEIKLibProvider = get_provider(pid);
    if (pEIKLibProvider != nullptr) {
        result = pEIKLibProvider->unsubscribeMonitorKey(key, listenerId);
    }
    else {
    }
    return result;
}

JNIEXPORT int JNICALL
Java_com_mitsubishielectric_ahu_efw_externalinputkeyservice_IExternalInputKeyServiceImpl_unsubscribeAllKeysNative(
    JNIEnv*,
    jobject,
    jint pid)
{
    int result = common::Error::ERR_FAILED;
    EIKLibProviderPtr pEIKLibProvider = get_provider(pid);
    if (pEIKLibProvider != nullptr) {
        result = pEIKLibProvider->unsubscribeAllKey();
    }
    else {
    }
    return result;
}

JNIEXPORT int JNICALL
Java_com_mitsubishielectric_ahu_efw_externalinputkeyservice_IExternalInputKeyServiceImpl_unsubscribeMonitorKeyListNative(
    JNIEnv* env,
    jobject,
    jint pid,
    jintArray keyCodes,
    jint listenerId)
{
    jsize lenKeyCode = env->GetArrayLength(keyCodes);
    std::vector<extinpkey::EKey> keys;
    jint* keyCodeArray = env->GetIntArrayElements(keyCodes, NULL);
    for (int i = 0; i < lenKeyCode; i++) {
        keys.push_back((static_cast<extinpkey::EKey>(keyCodeArray[i])));
    }

    env->ReleaseIntArrayElements(keyCodes, keyCodeArray, JNI_ABORT);

    int result = common::Error::ERR_FAILED;
    EIKLibProviderPtr pEIKLibProvider = get_provider(pid);
    if (pEIKLibProvider != nullptr) {
        result = pEIKLibProvider->unsubscribeMonitorKeyList(keys, listenerId);
    }
    else {
    }
    return result;
}

JNIEXPORT jint JNICALL
Java_com_mitsubishielectric_ahu_efw_externalinputkeyservice_IExternalInputKeyServiceImpl_initServiceClient(
    JNIEnv*,
    jobject)
{
    if (mEIKServiceClientProvider == nullptr) {
        mEIKServiceClientProvider = std::make_unique<extinpkey::EIKServiceClientProvider>(
            onAndroidFwKeyPressCB, onSecondPartyAppKeyPressCB);
    }
    return ERR_SUCCESS;
}

JNIEXPORT void JNICALL
Java_com_mitsubishielectric_ahu_efw_externalinputkeyservice_IExternalInputKeyServiceImpl_requestKeyEventProcessing(
    JNIEnv*,
    jobject,
    jint key,
    jint value)
{
    if (mEIKServiceClientProvider != nullptr) {
        mEIKServiceClientProvider->requestKeyEventProcessing(
            static_cast<extinpkey::SecondPartyAppKey>(key), value);
    }
}

JNIEXPORT jint JNICALL
Java_com_mitsubishielectric_ahu_efw_externalinputkeyservice_IExternalInputKeyServiceImpl_subscribeAndroidFwKeyEvents(
    JNIEnv*,
    jobject)
{
    int result = ERR_FAILED;

    if (mEIKServiceClientProvider != nullptr) {
        result = mEIKServiceClientProvider->subscribeAndroidFwKeyEvents();
    }
    return result;
}

JNIEXPORT jint JNICALL
Java_com_mitsubishielectric_ahu_efw_externalinputkeyservice_IExternalInputKeyServiceImpl_subscribeSecondPartyAppKeyEvents(
    JNIEnv*,
    jobject)
{
    int result = ERR_FAILED;

    if (mEIKServiceClientProvider != nullptr) {
        result = mEIKServiceClientProvider->subscribeSecondPartyAppKeyEvents();
    }
    return result;
}

int getEnvAndClass(JNIEnv** env, jclass* pCls)
{
    int result = ERR_FAILED;
    int getEnvStat = sJvm->GetEnv(reinterpret_cast<void**>(env), JNI_VERSION_1_6);
    if (getEnvStat == JNI_EDETACHED) {
        if (sJvm->AttachCurrentThread(env, NULL) == JNI_OK) {
            *pCls = extKeyServiceClz;
            result = ERR_SUCCESS;
        }
        else {
        }
    }
    else if (getEnvStat == JNI_OK) {
        *pCls = extKeyServiceClz;
        result = ERR_SUCCESS;
    }
    else {
    }
    return result;
}

int onKeyPressCB(int pid, int key, int priority, int value)
{
    jclass jcls;
    JNIEnv* env;
    int result = getEnvAndClass(&env, &jcls);
    if (result == ERR_SUCCESS) {
        jmethodID mid = env->GetMethodID(jcls, "onKeyCB", "(IIII)V");
        if (mid) {
            env->CallVoidMethod(extKeyServiceObj, mid, pid, key, priority, value);
        }
        else {
            result = ERR_FAILED;
        }
    }
    return result;
}

int onLongKeyPressCB(int pid, int key)
{
    jclass jcls;
    JNIEnv* env;
    int result = getEnvAndClass(&env, &jcls);
    if (result == ERR_SUCCESS) {
        jmethodID mid = env->GetMethodID(jcls, "onKeyLongPressCB", "(II)V");
        if (mid) {
            env->CallVoidMethod(extKeyServiceObj, mid, pid, key);
        }
        else {
            result = ERR_FAILED;
        }
    }
    return result;
}

int onShortKeyPressCB(int pid, int key)
{
    jclass jcls;
    JNIEnv* env;
    int result = getEnvAndClass(&env, &jcls);
    if (result == ERR_SUCCESS) {
        jmethodID mid = env->GetMethodID(jcls, "onKeyShortPressCB", "(II)V");
        if (mid) {
            env->CallVoidMethod(extKeyServiceObj, mid, pid, key);
        }
        else {
            result = ERR_FAILED;
        }
    }
    return result;
}

int onMonitorKeyCB(int pid, int key, int listenerId, int value)
{
    jclass jcls;
    JNIEnv* env;
    int result = getEnvAndClass(&env, &jcls);
    if (result == ERR_SUCCESS) {
        jmethodID mid = env->GetMethodID(jcls, "onMonitorKeyCB", "(IIII)V");
        if (mid) {
            env->CallVoidMethod(extKeyServiceObj, mid, pid, key, listenerId, value);
        }
        else {
            result = ERR_FAILED;
        }
    }
    return result;
}

int onSecondPartyAppKeyPressCB(int key, int value)
{
    jclass jcls;
    JNIEnv* env;
    int result = getEnvAndClass(&env, &jcls);
    if (result == ERR_SUCCESS) {
        jmethodID mid = env->GetMethodID(jcls, "onSecondPartyAppKeyPressCB", "(II)V");
        if (mid) {
            env->CallVoidMethod(extKeyServiceObj, mid, key, value);
        }
        else {
            result = ERR_FAILED;
        }
    }
    return result;
}
int onAndroidFwKeyPressCB(int key, int value)
{
    jclass jcls;
    JNIEnv* env;
    int result = getEnvAndClass(&env, &jcls);
    if (result == ERR_SUCCESS) {
        jmethodID mid = env->GetMethodID(jcls, "onAndroidFwKeyPressCB", "(II)V");
        if (mid) {
            env->CallVoidMethod(extKeyServiceObj, mid, key, value);
        }
        else {
            result = ERR_FAILED;
        }
    }
    return result;
}
