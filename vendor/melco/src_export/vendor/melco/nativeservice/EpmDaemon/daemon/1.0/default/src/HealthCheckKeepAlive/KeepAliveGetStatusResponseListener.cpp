/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "KeepAliveGetStatusResponseListener.h"
#include "EndpointPowerControl.h"
#include "GetStateRequestSender.h"
#include "HealthCheckKeepAliveControl.h"
#include "ISystemLogSizeKeeper.h"
#include "KeepAliveGetStateResponseListener.h"
#include "LinkStatusNotifier.h"

#include "Defs.h"
#include "EDeviceResetReason.h"
#include "ELinkState.h"
#include "EpmdLog.h"
#include "GetStatusResponse.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

constexpr static int TIMEOUT_VALUE{30};

KeepAliveGetStatusResponseListener::KeepAliveGetStatusResponseListener(
    std::shared_ptr<IGetStateResponseListener> listener,
    IGetStateRequestSender& sender,
    IHealthCheckKeepAliveControl& keepAliveControl,
    IEndpointPowerControl& endpointPowerControl,
    ILinkStateChangeListener& notifier,
    ISystemLogSizeKeeper& systemLogSizeKeeper)
    : mGetStateResponseListener{listener}
    , mGetStateRequestSender{sender}
    , mHealthCheckKeepAliveControl{keepAliveControl}
    , mEndpointPowerControl{endpointPowerControl}
    , mLinkStatusNotifier{notifier}
    , mSystemLogSizeKeeper{systemLogSizeKeeper}
{
}

void KeepAliveGetStatusResponseListener::onGetStatusResponse(uint16_t sequenceId,
                                                             const GetStatusResponse& response)
{
    if (response.activeExcecutable == FW_FILE_PATH) {
        mCount = 0;
        mGetStateRequestSender.sendGetStateRequest(mGetStateResponseListener);
        mSystemLogSizeKeeper.updateCurrentLogFileSize(response.curSizeOfSystemLog);
    }
    else if (response.activeExcecutable == BOOTLOADER_FILE_PATH &&
             response.deviceResetReason == EDeviceResetReason::SOFTWARE) {
        MLOGI(LogId::KeepAliveGetStatusResponseListener_onGetStatusResponseLinkDown, sequenceId);
        mCount = 0;
        mSystemLogSizeKeeper.updateCurrentLogFileSize(0U);
        mLinkStatusNotifier.onLinkStateChange(ELinkState::LINK_DOWN);
    }
    else {
        mCount++;
        MLOGW(LogId::KeepAliveGetStatusResponseListener_bootloader_reset_not_sw, sequenceId, mCount,
              toString(response.deviceResetReason));
        handleErrorResponse();
    }
}

void KeepAliveGetStatusResponseListener::onGetStatusTimeout(uint16_t sequenceId)
{
    mCount++;
    MLOGW(LogId::KeepAliveGetStatusResponseListener_onGetStatusTimeout, sequenceId, mCount);
    handleErrorResponse();
}

void KeepAliveGetStatusResponseListener::onGetStatusError(uint16_t sequenceId, EErrorCode error)
{
    mCount++;
    MLOGW(LogId::KeepAliveGetStatusResponseListener_onGetStatusError, sequenceId,
          static_cast<uint8_t>(error), mCount);
    handleErrorResponse();
}

void KeepAliveGetStatusResponseListener::handleErrorResponse()
{
    mSystemLogSizeKeeper.updateCurrentLogFileSize(0U);
    if (mCount >= TIMEOUT_VALUE) {
        MLOGW(LogId::KeepAliveGetStatusResponseListener_TimeoutReached);
        mEndpointPowerControl.resetEndpoint();
        mHealthCheckKeepAliveControl.stopHealthCheck();
        mCount = 0;
    }
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
