/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ChangeNotificationProcessor.h"
#include "IChangeNotificator.h"
#include <ParamType.h>
#include <libVehicleInfoLog.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace lib {

ChangeNotificationProcessor::ChangeNotificationProcessor(
    INotificationQueueReader& notificationQueueReader)
    : mNotificationQueueReader{notificationQueueReader}
    , mExitFlag{false}
{
}

void ChangeNotificationProcessor::setListener(std::weak_ptr<IVehicleInfoListener> listener)
{
    for (auto& ptr : mNotificators) {
        ptr.second->setListener(listener);
    }
}

void ChangeNotificationProcessor::addNotificator(common::ParamType paramType,
                                                 std::unique_ptr<IChangeNotificator> notificator)
{
    mNotificators.insert(std::make_pair(paramType, std::move(notificator)));
}

void ChangeNotificationProcessor::operator()()
{
    while (!mExitFlag) {
        if (mNotificationQueueReader.waitNotEmpty()) {
            processNotification();
        }
    }
}

void ChangeNotificationProcessor::processNotification()
{
    auto notification = mNotificationQueueReader.readQueue();
    auto it = mNotificators.find(notification.mType);
    if (it != mNotificators.end()) {
        it->second->notifyChange(notification.mName, notification.mData);
    }
    else {
        MLOGW(LogFuncId::VIL, LogId::ChangeNotificationProcessor_operatorCall_notificatorNotSet,
              static_cast<int>(notification.mType));
    }
}

void ChangeNotificationProcessor::stop()
{
    mExitFlag = true;
    mNotificationQueueReader.stop();
}

}  // namespace lib
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com