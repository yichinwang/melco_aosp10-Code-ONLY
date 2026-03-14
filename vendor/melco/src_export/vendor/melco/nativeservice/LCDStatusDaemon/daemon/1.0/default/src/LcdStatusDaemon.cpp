/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LcdStatusDaemon.h"

#include "IFilePoller.h"
#include "ILcdStatusNotificator.h"
#include "LcdStatusDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace lcdstatus {
namespace daemon {
namespace V1_0 {
namespace implementation {

LcdStatusDaemon::LcdStatusDaemon(ILcdStatusNotificator& notificator, IFilePoller& filePoller)
    : mNotificator(notificator)
    , mFilePoller(filePoller)
{
    mFilePoller.start();
}

LcdStatusDaemon::~LcdStatusDaemon() { mFilePoller.stop(); }

Return<void> LcdStatusDaemon::subscribeLcdStatusListener(
    const android::sp<ILcdStatusListener>& listener)
{
    if (listener != nullptr) {
        MLOGI(LogId::Daemon_subscribeLcdStatusListener);
        mNotificator.addListener(listener);
    } else {
        MLOGW(LogId::Daemon_subscribeLcdStatusListener_nullListener);
    }

    return Void();
}

Return<void> LcdStatusDaemon::unsubscribeLcdStatusListener(
    const android::sp<ILcdStatusListener>& listener)
{
    if (listener != nullptr) {
        MLOGI(LogId::Daemon_unsubscribeLcdStatusListener);
        mNotificator.removeListener(listener);
    } else {
        MLOGW(LogId::Daemon_unsubscribeLcdStatusListener_nullListener);
    }

    return Void();
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace lcdstatus
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com