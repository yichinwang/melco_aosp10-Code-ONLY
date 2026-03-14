/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "../inc/private/VersionResolver.h"
#include <vdm_api.h>

#define LOG_NDEBUG 1
#define LOG_TAG "WifiUpdateServiceJNI"

#include <unistd.h>
#include <log/log.h>

JNIEXPORT jstring JNICALL Java_com_mitsubishielectric_ahu_appservice_ota_rb_engmode_RbClientVersion_getVersion
  (JNIEnv *env, jobject obj)
{
    ALOGD("getVersion %s\n", VDM_getVersion());

    return env->NewStringUTF(VDM_getVersion());
}
