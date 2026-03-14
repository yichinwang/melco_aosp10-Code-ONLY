/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ChangeNotificationReceiver.h"
#include <CyclicNotification.h>
#include <Log.h>
#include <libVehicleInfoLog.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace lib {

using namespace common;

ChangeNotificationReceiver::ChangeNotificationReceiver(INotificationHandler& notificationHandler)
    : mNotificationHandler{notificationHandler}
{
}

void ChangeNotificationReceiver::onReceive(common::MessageType messageType,
                                           const std::vector<uint8_t>& data)
{
    if (messageType == common::MessageType::NOTIFY_CHANGES) {
        CyclicNotification notification;
        deserialize(data, notification);
        mNotificationHandler.handle(notification);
    }
    else {
        MLOGW(LogFuncId::VIL, LogId::ChangeNotificationReceiver_invalidMessageType,
              static_cast<int>(messageType));
    }
}

}  // namespace lib
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com