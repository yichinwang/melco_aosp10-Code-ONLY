/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FirmwareMsgHolder.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const uint8_t END_OF_SINGLE_FRAME{0x7f};
const uint8_t END_OF_MULTIPLE_FRAME{0xff};
const uint8_t END_OF_FRAME_POSITION{1};
}  // namespace

FirmwareMsgHolder::FirmwareMsgHolder(
    IFirwareRequestMsgListGenerator& firwareRequestMsgListGenerator,
    ILvdsMsgSender& lvdsMsgSender,
    ILvdsMsgReceiver& lvdsMsgReceiver,
    ICpuComClient& cpuComClient)
    : mFirwareRequestMsgListGenerator{firwareRequestMsgListGenerator}
    , mLvdsMsgSender{lvdsMsgSender}
    , mLvdsMsgReceiver{lvdsMsgReceiver}
    , mCpuComClient{cpuComClient}
{
}

std::unique_ptr<IFirmwareMsg> FirmwareMsgHolder::getMessage()
{
    std::lock_guard<std::mutex> lock(mMutex);

    std::unique_ptr<IFirmwareMsg> result;
    if (!mMessageList.empty()) {
        result = std::move(mMessageList.front());
        mMessageList.pop_front();
    }

    return result;
};

void FirmwareMsgHolder::addMsg(std::vector<uint8_t>&& item)
{
    std::lock_guard<std::mutex> lock(mMutex);

    if (item.size() > END_OF_FRAME_POSITION) {
        uint8_t payloadItem = item.at(END_OF_FRAME_POSITION);

        bool isLastChunk =
            (payloadItem == END_OF_SINGLE_FRAME || payloadItem == END_OF_MULTIPLE_FRAME);

        mFirwareRequestMsgListGenerator.addFirmwareChunk(std::move(item));

        if (isLastChunk) {
            mMessageList = mFirwareRequestMsgListGenerator.generateMsgListAndClear();
        }
    }
}

void FirmwareMsgHolder::addMsg(IFirmwareResponseMsgHandler& responseHandler,
                               IFirmwareUpdateStateHandler& stateHandler,
                               uint8_t requestServiceId)
{
    std::lock_guard<std::mutex> lock(mMutex);

    mMessageList.push_back(std::make_unique<FirmwareResponseMsg>(mLvdsMsgSender, mLvdsMsgReceiver,
                                                                 mCpuComClient, responseHandler,
                                                                 stateHandler, requestServiceId));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com