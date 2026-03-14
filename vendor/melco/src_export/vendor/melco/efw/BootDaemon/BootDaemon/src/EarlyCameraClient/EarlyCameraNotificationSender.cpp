/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyCameraNotificationSender.h"

#include <BootDaemonLog.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

EarlyCameraNotificationSender::EarlyCameraNotificationSender(
    earlycameralib::IEarlyBootDaemonClient* nativeClient)
    : mNativeClient{nativeClient}
{
}

void EarlyCameraNotificationSender::disconnect()
{
    if (mNativeClient != nullptr) {
        MLOGI(LogFuncId::BOOTD, LogId::EarlyCameraNotificationSender_sendDisconnect);
        mNativeClient->disconnect();
    }
    else {
        MLOGW(LogFuncId::BOOTD, LogId::EarlyCameraNotificationSender_disconnect_NullClient);
    }
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
