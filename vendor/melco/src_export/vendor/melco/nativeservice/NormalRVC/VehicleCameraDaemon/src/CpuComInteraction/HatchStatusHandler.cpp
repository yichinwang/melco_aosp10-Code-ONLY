/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HatchStatusHandler.h"
#include "Log/VehicleCameraDaemonLog.h"

using std::array;
using std::vector;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

const common::CpuCommand& HatchStatusHandler::getCommand() const
{
    return HATCH_STATUS_NOTIFICATION;
}

const common::CpuCommand& HatchStatusHandler::getRequestCommand() const
{
    return HATCH_STATUS_REQUEST;
}

bool HatchStatusHandler::process(const vector<uint8_t>& payload)
{
    bool result{true};

    if (HATCH_STATUS_DATA_SIZE != payload.size()) {
        MLOGW(LogFuncId::NRVC, LogId::HatchStatusHandler_process_Data_size_is_wrong,
              payload.size());

        result = false;
    }
    else {
        MLOGI(LogFuncId::NRVC, LogId::HatchStatusHandler_process, payload[HATCH_STATUS_DATA]);

        uint8_t currHatchStatus{HATCH_UNDEFINED};
        switch (payload[HATCH_STATUS_DATA]) {
        case HATCH_OPENED:
            currHatchStatus = HATCH_OPENED;
            break;
        case HATCH_CLOSED:
            currHatchStatus = HATCH_CLOSED;
            break;
        default:
            MLOGW(LogFuncId::NRVC, LogId::HatchStatusHandler_process_HatchStatus_is_unknown);
            result = false;
        }

        if (currHatchStatus != mHatchOpenedStatus) {
            mHatchOpenedStatus = currHatchStatus;
            MLOGD(LogFuncId::NRVC, LogId::HatchStatusHandler_process_onHatchOpenedStatusSet,
                  static_cast<uint8_t>(mHatchOpenedStatus));
            if (mHatchOpenedStatus != HATCH_UNDEFINED) {
                notifyListeners<&IHatchStatusInternalListener::onHatchStatusChanged>(
                    mHatchOpenedStatus == HATCH_OPENED);
            }
        }
    }

    return result;
}

bool HatchStatusHandler::getHatchOpenedStatus(bool& hatchOpenedStatus) const
{
    bool result{true};

    if (HATCH_UNDEFINED == mHatchOpenedStatus) {
        MLOGD(LogFuncId::NRVC,
              LogId::HatchStatusHandler_getHatchOpenedStatus_HatchStatus_is_not_init_yet);
        result = false;
    }
    else {
        hatchOpenedStatus = HATCH_OPENED == mHatchOpenedStatus;
    }

    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
