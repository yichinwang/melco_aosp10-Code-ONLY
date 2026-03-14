/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DTCClearNotificationHandler.h"
#include "CpuComInteraction/CpuComInteractionConstants.h"
#include "Log/VehicleCameraDaemonLog.h"

using std::array;
using std::vector;

namespace {
constexpr uint8_t CLEAR_TYPE_ALL_CLEAR = 0x01;
}

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

const common::CpuCommand& DTCClearNotificationHandler::getCommand() const
{
    return DTC_CLEAR_NOTIFICATION;
}

const common::CpuCommand& DTCClearNotificationHandler::getRequestCommand() const
{
    return NA_REQUEST;
}

bool DTCClearNotificationHandler::process(const vector<uint8_t>& payload)
{
    bool result{true};

    size_t msgSize = payload.size();

    if ((msgSize >= DTC_CLEAR_MIN_PAYLOAD_DATA_SIZE) &&
        (msgSize <= DTC_CLEAR_MAX_PAYLOAD_DATA_SIZE)) {
        if (::CLEAR_TYPE_ALL_CLEAR == payload[0]) {
            MLOGW(LogFuncId::NRVC, DTCClearNotificationHandler_process_notification_recieved);

            notifyListeners<&IDTCRequestListener::onDTCClearRequest>();
        }
        else {
            MLOGW(LogFuncId::NRVC, DTCClearNotificationHandler_process_unsupported_clear_type,
                  static_cast<uint8_t>(payload[0]));
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::DTCClearNotificationHandler_process_Data_size_is_wrong,
              payload.size());

        result = false;
    }

    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
