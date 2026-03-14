/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FirmwareMsg.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

FirmwareMsg::FirmwareMsg(ILvdsMsgSender& sender,
                         ELvdsMsgIds commandId,
                         std::vector<uint8_t>&& firmwareData,
                         std::chrono::microseconds interval)
    : mLvdsMsgSender{sender}
    , mCommandId{commandId}
    , mFirmwareData{std::move(firmwareData)}
    , mInterval{interval}
{
}

bool FirmwareMsg::process()
{
    bool result{false};

    if (!mFirmwareData.empty() &&
        mLvdsMsgSender.sendMessageWithPayload(mCommandId, mFirmwareData)) {
        result = true;
    }

    return result;
}

const ELvdsMsgIds& FirmwareMsg::getCommand() const { return mCommandId; }

std::chrono::microseconds FirmwareMsg::getInterval() const { return mInterval; };

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
