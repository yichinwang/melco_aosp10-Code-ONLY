/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <nativehelper/scoped_bytes.h>
// #include <nativehelper/JniConstants.h>
// #include <nativehelper/ScopedBytes.h>

#include "LargeDataTrans.h"
#include "../inc/private/VCPUUpdater.h"

using com::mitsubishielectric::ahu::largedatatrans::ILargeDataTrans;
using com::mitsubishielectric::ahu::largedatatrans::RequestResult;
using com::mitsubishielectric::ahu::largedatatrans::TransferID;

namespace {
const TransferID kSendTransferID = {0x82, 0x03};
const size_t kLDTSendMaxBlockSize = 3072;
} //namespace

std::vector<uint8_t> jbyteArrayToVector(JNIEnv *env, jbyteArray array)
{
    ScopedBytesRO bytes{env, array};

    const uint8_t* buf = reinterpret_cast<const uint8_t*>(bytes.get());
    jint len = env->GetArrayLength(array);

    return std::vector<uint8_t>{buf, buf + len};
}

JNIEXPORT jboolean JNICALL Java_com_mitsubishielectric_ahu_appservice_ota_common_updater_vcpu_VCPUUpdater_writeBufferViaLDTNative
  (JNIEnv *env, jobject, jbyteArray buffer)
{
    jboolean ret = JNI_FALSE;
    std::vector<uint8_t> data = jbyteArrayToVector(env, buffer);

    auto resultFuture = ILargeDataTrans::create()->send(kSendTransferID, std::move(data), kLDTSendMaxBlockSize);

    resultFuture.wait();

    if (resultFuture.get() == RequestResult::Succeeded) {
        ret = JNI_TRUE;
    }
    return ret;
}
