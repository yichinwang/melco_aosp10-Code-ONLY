/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LcdStatusNotificator.h"

#include "LcdStatusDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace lcdstatus {
namespace daemon {
namespace V1_0 {
namespace implementation {

LcdStatusNotificator::LcdStatusNotificator()
    : mCurrentStatus{ELcdStatus::OK}
{
}

void LcdStatusNotificator::addListener(const android::sp<ILcdStatusListener>& listener)
{
    if (listener != nullptr) {
        MLOGI(LogId::Notifier_addListener);
        mListeners.push_back(listener);
        listener->onLcdStatusChanged(mCurrentStatus);
    } else {
        MLOGW(LogId::Notifier_addListener_nullListener);
    }
}

void LcdStatusNotificator::notifyStatusChanged(ELcdStatus status)
{
    mCurrentStatus = status;
    for (const auto& listener : mListeners) {
        MLOGI(LogId::Notifier_notifyStatusChanged);
        listener->onLcdStatusChanged(status);
    }
}

void LcdStatusNotificator::removeListener(const android::sp<ILcdStatusListener>& listener)
{
    if (listener != nullptr) {
        for (auto iterator = mListeners.begin(); iterator != mListeners.end(); ++iterator) {
            if (*iterator == listener) {
                MLOGI(LogId::Notifier_removeListener);
                mListeners.erase(iterator);
                break;
            }
        }
    } else {
        MLOGW(LogId::Notifier_removeListener_nullListener);
    }
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace lcdstatus
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
