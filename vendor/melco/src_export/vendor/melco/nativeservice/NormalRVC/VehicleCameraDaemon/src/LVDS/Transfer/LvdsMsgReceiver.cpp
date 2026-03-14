/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LvdsMsgReceiver.h"
#include "Log/RvcmI2cLog.h"

#include <cstring>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

LvdsMsgReceiver::LvdsMsgReceiver(IQCarCamAdapter& qCarCamAdapter)
    : mQCarCamAdapter{qCarCamAdapter}
{
}

bool LvdsMsgReceiver::receive(ELvdsMsgIds cmdId, std::vector<uint8_t>& msgData)
{
    // TODO: test
    auto result = false;

    qcarcam_param_value_t param{0};
    result = mQCarCamAdapter.receive(cmdId, param);
    if (result) {
        msgData.resize(sizeof(param.lvds_message) - 1);
        memcpy(&msgData[0], &param.lvds_message[1], msgData.size());
        LogRvcmI2c(cmdId, param.lvds_message[0], msgData);
    }
    return result;
}

bool LvdsMsgReceiver::receiveMessageWithPayload(ELvdsMsgIds msgId, std::vector<uint8_t>& payload)
{
    return receive(msgId, payload);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
