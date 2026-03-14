/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because this class has no logic inside and is
// used as a holder for other objects.

#include "SetRequestHandling.h"

#include "MessageSizeCriteria.h"
#include "SignalCountCriteria.h"
#include "UniqueSignalCriteria.h"

#include "CanSignalRangeCheckerFloat.h"
#include "CanSignalRangeCheckerInt.h"
#include "CanSignalRangeCheckerInt64.h"
#include "CanSignalRangeCheckerRaw.h"

#include <chrono>

using std::chrono::milliseconds;
using std::chrono::seconds;

const milliseconds CHANGE_MESSAGE_SEND_PERIOD{100};
const milliseconds DOS_MEASUREMENT_CHECK_PERIOD{seconds{1}};

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

SetRequestHandling::SetRequestHandling(ICanSignalConfigProvider& canSignalConfigProvider,
                                       IChangeMessageConfigProvider& changeMessageConfigProvider,
                                       ICpuComChangeSender& cpuComChangeSender,
                                       IVidDataConvertor& vidDataConvertor)
    : mChangeMessageSender{cpuComChangeSender}
    , mChangeMessageSenderAction{[this] { this->mChangeMessageSender(); }}
    , mNotificationActionInvoker{mChangeMessageSenderAction}
    , mChangeRequestStorage{mNotificationActionInvoker}
    , mCanChangeProcessor{mChangeSignalBuilder, mChangeRequestStorage, canSignalConfigProvider}
    , mFreeSequenceNumberChecker{mSequenceGenerator, mCanChangeProcessor}
    , mTxConvertionDecorator{mFreeSequenceNumberChecker, vidDataConvertor}
    //, mCanSignalRangeChecker{mTxConvertionDecorator, mTypeMapping,
    //                         canSignalConfigProvider.getCanSignalConfig()}
    //, mDosMeasurementDecorator{mCanSignalRangeChecker}
    , mDosMeasurementDecorator{mTxConvertionDecorator}
    , mChangeMessageTimer{CHANGE_MESSAGE_SEND_PERIOD, mNotificationActionInvoker}
    , mDosMeasurementTimer{DOS_MEASUREMENT_CHECK_PERIOD, mDosMeasurementDecorator}
{
    using common::ParamType;

    mTypeMapping.emplace(ParamType::TYPE_FLOAT,
                         std::make_unique<CanSignalRangeCheckerFloat>(mDataPacker));
    mTypeMapping.emplace(ParamType::TYPE_INT,
                         std::make_unique<CanSignalRangeCheckerInt>(mDataPacker));
    mTypeMapping.emplace(ParamType::TYPE_INT64,
                         std::make_unique<CanSignalRangeCheckerInt64>(mDataPacker));
    mTypeMapping.emplace(ParamType::TYPE_RAW, std::make_unique<CanSignalRangeCheckerRaw>());

    mChangeRequestStorage.addSendingCriteria(std::make_shared<MessageSizeCriteria>(
        static_cast<uint16_t>(changeMessageConfigProvider.getMaxDataSize())));

    mChangeRequestStorage.addSendingCriteria(std::make_shared<SignalCountCriteria>(
        static_cast<uint8_t>(changeMessageConfigProvider.getMaxParamCount())));

    mChangeRequestStorage.addSendingCriteria(std::make_shared<UniqueSignalCriteria>());

    mChangeMessageTimer.start();
    mDosMeasurementTimer.start();
}

SetRequestHandling::~SetRequestHandling()
{
    mChangeMessageTimer.stop();
    mDosMeasurementTimer.stop();
}

auto SetRequestHandling::setSetResponseSender(ISetResponseSender& setResponseSender) -> void
{
    mSetRequestHandler =
        std::make_unique<SetRequestHandler>(mDosMeasurementDecorator, setResponseSender);
    mSetRequestReceiver = std::make_shared<SetRequestReceiver>(*mSetRequestHandler.get());
    mChangeMessageProvider =
        std::make_unique<ChangeMessageBuilder>(mChangeRequestStorage, mSequenceGenerator);
    mChangeMessageSender.setChangeMessageProvider(*mChangeMessageProvider.get());
}

auto SetRequestHandling::getSequenceNumberGenerator() -> ISequenceNumberGenerator&
{
    return mSequenceGenerator;
}

auto SetRequestHandling::getChangeMessageSenderSubscription() -> IChangeMessageSenderSubscription&
{
    return mChangeMessageSender;
}

auto SetRequestHandling::getChangeMessageSender() -> IChangeMessageSender&
{
    return mChangeMessageSender;
}

std::shared_ptr<IRawMessageReceiver> SetRequestHandling::getSetRequestReceiver()
{
    return mSetRequestReceiver;
}

IVehiclePowerStateListener& SetRequestHandling::getDosMeasurementDecorator()
{
    return mDosMeasurementDecorator;
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
