/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GetStatusResponseListener.h"

#include "Defs.h"
#include "EDeviceResetReason.h"
#include "ELogFileState.h"
#include "EpmdLog.h"
#include "GetStatusResponse.h"
#include "IEpmdInternalEventListener.h"
#include "IReadMetaInfoResponseListener.h"
#include "IReadMetaInfoSender.h"
#include "IResultNotifier.h"
#include "ISystemLogSizeKeeper.h"

#include <memory>
#include <utility>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

GetStatusResponseListener::GetStatusResponseListener(
    IReadMetaInfoSender& sender,
    std::shared_ptr<IReadMetaInfoResponseListener> listener,
    IResultNotifier& notifier,
    IEpmdInternalEventListener& internalEventListener,
    std::shared_ptr<ISystemLogSizeKeeper> systemLogSizeKeeper)
    : mReadMetaInfoSender{sender}
    , mReadMetaInfoResponseListener{listener}
    , mResultNotifier{notifier}
    , mEpmdInternalEventListener{internalEventListener}
    , mSystemLogSizeKeeper{systemLogSizeKeeper}
{
}

void GetStatusResponseListener::onGetStatusResponse(uint16_t sequenceId,
                                                    const GetStatusResponse& response)
{
    ECheckStartupResult checkStartupResult;

    if (response.activeExcecutable == FW_FILE_PATH) {
        checkStartupResult = ECheckStartupResult::NO_ERROR_NORMAL_OPERATION;
    }
    else if ((response.activeExcecutable == BOOTLOADER_FILE_PATH) &&
             (response.deviceResetReason == EDeviceResetReason::SOFTWARE)) {
        checkStartupResult = ECheckStartupResult::NO_ERROR_UNDER_UPDATE;
    }
    else {
        checkStartupResult = ECheckStartupResult::FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED;
    }

    MLOGI(LogId::GetStatusResponseListener_onGetStatusResponse, sequenceId,
          static_cast<uint8_t>(response.deviceResetReason), response.curSizeOfSystemLog,
          static_cast<uint8_t>(response.logFileState),
          toString(checkStartupResult) + " " + response.activeExcecutable);

    mResultNotifier.onCheckStartupResult(checkStartupResult, true);
    mEpmdInternalEventListener.onStartupResult(checkStartupResult);
}

void GetStatusResponseListener::onGetStatusTimeout(uint16_t sequenceId)
{
    MLOGW(LogId::GetStatusResponseListener_onGetStatusTimeout, sequenceId);
    /**
     * At this point, GetStatus is considered as not supported. For this reason,
     * we should update logFileSize to 0 to prevent reading log file.
     */
    mSystemLogSizeKeeper->updateCurrentLogFileSize(0);
    mReadMetaInfoSender.requestMetaInfo(mReadMetaInfoResponseListener);
}

void GetStatusResponseListener::onGetStatusError(uint16_t sequenceId, EErrorCode error)
{
    MLOGW(LogId::GetStatusResponseListener_onGetStatusError, sequenceId,
          static_cast<uint8_t>(error));
    mSystemLogSizeKeeper->updateCurrentLogFileSize(0);
    mReadMetaInfoSender.requestMetaInfo(mReadMetaInfoResponseListener);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
