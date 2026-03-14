/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyServicesSender.h"

#include <BootDaemonLog.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

EarlyServicesSender::EarlyServicesSender(earlymainlib::IBootdClient* nativeClient)
    : mNativeClient{nativeClient}
{
}

void EarlyServicesSender::bootDaemonReady()
{
    if (mNativeClient != nullptr) {
        MLOGI(LogFuncId::BOOTD, LogId::EarlyServicesSender_sendBootdReady);
        mNativeClient->bootDaemonReady();
    }
    else {
        MLOGW(LogFuncId::BOOTD, LogId::EarlyServicesSender_bootdReadyNullClient);
    }
}

void EarlyServicesSender::terminationRequest()
{
    if (mNativeClient != nullptr) {
        MLOGI(LogFuncId::BOOTD, LogId::EarlyServicesSender_sendTerminationRequest);
        mNativeClient->terminationRequest();
    }
    else {
        MLOGW(LogFuncId::BOOTD, LogId::EarlyServicesSender_terminationRequestNullClient);
    }
}

void EarlyServicesSender::disconnect()
{
    if (mNativeClient != nullptr) {
        MLOGI(LogFuncId::BOOTD, LogId::EarlyServicesSender_disconnect);
        mNativeClient->disconnect();
    }
    else {
        MLOGW(LogFuncId::BOOTD, LogId::EarlyServicesSender_disconnectNullClient);
    }
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
