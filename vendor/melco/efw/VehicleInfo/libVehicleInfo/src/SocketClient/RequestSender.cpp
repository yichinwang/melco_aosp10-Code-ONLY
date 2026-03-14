/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "RequestSender.h"

#include "Formater.h"
#include "libVehicleInfoLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace lib {

using Socket = com::mitsubishielectric::ahu::common::Socket;

RequestSender::RequestSender(Socket& transceiver)
    : mTransceiver{transceiver}
{
}

void RequestSender::send(const std::vector<uint8_t>& data)
{
    MLOGI(LogFuncId::VIL, LogId::RequestSender_send, common::formatCollection(data).c_str());
    if (mTransceiver.valid()) {
        mTransceiver.write(data);
    }
    else {
        MLOGW(LogFuncId::VIL, LogId::RequestSender_send_invalidSocket);
    }
}

}  // namespace lib
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
