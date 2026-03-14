/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComClient.h"

#include "CpuCommands.h"

#include <BootDaemonLog.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

CpuComClient::CpuComClient(std::shared_ptr<cpucom::v2::ICpuCom> cpuCom2,
                           IEventReceiver& eventReceiver)
    : mCpuCom2{cpuCom2}
    , mEarlyStartCompleteSender{mCpuCom2}
    , mDispStatusSender{mCpuCom2}
    , mShutdownAnimationSender{mCpuCom2}
    , mSwitchOnStatusRequestSender{cpuCom2}
    , mCpuComListener{mCpuCom2}
    , mShutdownAnimationRequestReceiver{eventReceiver}
    , mSwitchOnStatusNotificationReceiver{eventReceiver}
    , mConnected{false}
{
    mCpuCom2->initialize(
        std::bind(&CpuComClient::onError, this, std::placeholders::_1, std::placeholders::_2),
        std::bind(&CpuComClient::onConnectionClosed, this));
}

void CpuComClient::connect()
{
    if (!mConnected.load()) {
        mCpuCom2->connect();
        mConnected = true;
    }

    mCpuComListener.subscribe(DISPLAY_SHUTDOWN_ANIMATION_REQUEST,
                              mShutdownAnimationRequestReceiver);
    mCpuComListener.subscribe(CANCEL_SHUTDOWN_ANIMATION_REQUEST, mShutdownAnimationRequestReceiver);
    mCpuComListener.subscribe(SWITCHON_STATUS_NOTIFICATION, mSwitchOnStatusNotificationReceiver);

    mSwitchOnStatusRequestSender.sendSwitchOnStatusRequest();
}

IEarlyStartCompleteSender& CpuComClient::getEarlyStartCompleteSender()
{
    return mEarlyStartCompleteSender;
}

IDispStatusSender& CpuComClient::getDispStatusSender() { return mDispStatusSender; }

IShutdownAnimationStatusSender& CpuComClient::getShutdownAnimationStatusSender()
{
    return mShutdownAnimationSender;
}

ISwitchOnStatusRequestSender& CpuComClient::getSwitchOnStatusRequestSender()
{
    return mSwitchOnStatusRequestSender;
}

// LCOV_EXCL_START
// Following methods are excluded from a unit test coverage report because they cannot be called
void CpuComClient::onError(com::mitsubishielectric::ahu::common::CpuCommand command, int errorCode)
{
    MLOGW(LogFuncId::BOOTD, LogId::CpuComListener_onError, command.first, command.second,
          errorCode);
}

void CpuComClient::onConnectionClosed() {}
// LCOV_EXCL_STOP

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
