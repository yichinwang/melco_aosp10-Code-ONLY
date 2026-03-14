/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LvdsMsgSender.h"
#include "Log/RvcmI2cLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

LvdsMsgSender::LvdsMsgSender(IQCarCamAdapter& qcarCamAdapter)
    : mQcarCamAdapter(qcarCamAdapter)
{
}

bool LvdsMsgSender::send(ELvdsMsgIds cmdId, const std::vector<uint8_t>& msg)
{
    bool ret = false;
    qcarcam_param_value_t param{0};
    size_t lvdsMessageSize = sizeof(param.lvds_message);
    size_t bytesToCopy = msg.size() < lvdsMessageSize ? msg.size() : lvdsMessageSize;
    memcpy(&param.lvds_message, &msg[0], bytesToCopy);

    ret = mQcarCamAdapter.send(cmdId, param);
    if (ret) {
        LogRvcmI2c(cmdId, static_cast<uint8_t>(bytesToCopy), msg);
    }

    return ret;
}

bool LvdsMsgSender::sendMessageWithPayload(ELvdsMsgIds msgId, std::vector<uint8_t> payload)
{
    return send(msgId, payload);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
