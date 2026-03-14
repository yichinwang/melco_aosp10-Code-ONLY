/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because this class has no logic inside and is
// used as a holder for other objects.

#include "CyclicDataHandler.h"
#include "IAndroidPropertySystem.h"
#include "ICyclicConfigProvider.h"
#include "ICyclicDataLogger.h"
#include "ICyclicDataSubscription.h"
#include "IDataUpdate.h"
#include "IDataValidatorUpdate.h"
#include "ISubscriptionNotificationSender.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

CyclicDataHandler::CyclicDataHandler(ICyclicConfigProvider& cyclicConfigProvider,
                                     IDataUpdate& dataUpdate,
                                     IDataValidatorUpdate& dataValidatorUpdate,
                                     ISubscriptionNotificationSender& notificationSender,
                                     IAndroidPropertySystem& androidPropertySystem)
    : mCyclicConfigProvider(cyclicConfigProvider)
    , mDataUpdate(dataUpdate)
    , mDataValidatorUpdate(dataValidatorUpdate)
    , mNotificationSender(notificationSender)
    , mRawCyclicDataLoggerConfToggleChecker(std::make_shared<RawCyclicDataLoggerConfToggleChecker>(
                                            mRawCyclicDataLoggerLogdog,
                                            mCyclicConfigProvider))
    , mCyclicDataLoggers{std::make_shared<RawCyclicDataLogdogSerialToggleChecker>(
                             mRawCyclicDataLoggerLogdogSerial,
                             androidPropertySystem),
                         mRawCyclicDataLoggerConfToggleChecker}
    , mCyclicDataLogger{mCyclicDataLoggers}
    , mDataUpdater(mDataUpdate,
                   mDataValidatorUpdate,
                   mCyclicConfigProvider,
                   mNotificationSender,
                   mCyclicDataLogger,
                   mRawCyclicDataLoggerConfToggleChecker)
{
}

ICyclicDataReceiver& CyclicDataHandler::getCyclicDataReceiver() { return mDataUpdater; }

IConfigStatusListener& CyclicDataHandler::getConfigStatusListener() { return mDataUpdater; }

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
