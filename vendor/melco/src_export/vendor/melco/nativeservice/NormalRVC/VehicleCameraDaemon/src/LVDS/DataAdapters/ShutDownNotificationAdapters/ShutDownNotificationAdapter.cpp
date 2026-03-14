/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShutDownNotificationAdapter.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

bool ShutDownNotificationAdapter::getShutDownState() const { return mShutDownState; }

void ShutDownNotificationAdapter::updateShutDownNotification(bool shutDownValue)
{
    mShutDownState = shutDownValue;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
