/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SystemStatusMsg.h"

#include <cstring>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

SystemStatusMsg::SystemStatusMsg(ILvdsMsgSender& sender,
                                 ILvdsMsgConverter<SystemStatusData>& converter,
                                 ILvdsMsgReceiver& lvdsMsgReceiver)
    : LvdsMsgBase<SystemStatusData>(sender, converter, ELvdsMsgIds::SystemStatus)
    , mConverter{converter}
    , mLvdsMsgReceiver{lvdsMsgReceiver}
    , mSystemStatus{}
{
}

bool SystemStatusMsg::update(SystemStatusData& outData)
{
    outData = mSystemStatus;
    return true;
}

bool SystemStatusMsg::process()
{
    auto result = false;

    do {
        std::vector<uint8_t> payloadData;
        result = mLvdsMsgReceiver.receive(ELvdsMsgIds::SystemStatus, payloadData);
        if (!result) {
            break;
        }

        result = mConverter.convert(payloadData, mSystemStatus);
        if (!result) {
            break;
        }

        notifyListeners<&ISystemStatusHandler::onSystemStatus>(mSystemStatus);
    } while (false);

    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
