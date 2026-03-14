/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ChangeNotificationHandler.h"
#include "ChangeNotificatorFloat.h"
#include "ChangeNotificatorInt.h"
#include "ChangeNotificatorInt64.h"
#include "ChangeNotificatorRaw.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace lib {

ChangeNotificationHandler::ChangeNotificationHandler()
    : mNotificationProcessor(mNotificationQueue)
{
    mNotificationProcessor.addNotificator(common::ParamType::TYPE_RAW,
                                          std::make_unique<ChangeNotificatorRaw>());
    mNotificationProcessor.addNotificator(common::ParamType::TYPE_INT,
                                          std::make_unique<ChangeNotificatorInt>(mDataPacker));
    mNotificationProcessor.addNotificator(common::ParamType::TYPE_INT64,
                                          std::make_unique<ChangeNotificatorInt64>(mDataPacker));
    mNotificationProcessor.addNotificator(common::ParamType::TYPE_FLOAT,
                                          std::make_unique<ChangeNotificatorFloat>(mDataPacker));
    mThread = std::thread(std::ref(mNotificationProcessor));
}

ChangeNotificationHandler::~ChangeNotificationHandler()
{
    mNotificationProcessor.stop();

    // LCOV_EXCL_START - impossible to trigger d-tor with not joinable mThread.
    if (mThread.joinable()) {
        mThread.join();
    }
    // LCOV_EXCL_STOP
}

INotificationHandler& ChangeNotificationHandler::getNotificationHandler()
{
    return mNotificationQueue;
}

IListenerHolder& ChangeNotificationHandler::getListenerHolder() { return mNotificationProcessor; }

}  // namespace lib
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
