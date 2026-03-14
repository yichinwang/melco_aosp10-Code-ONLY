/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ChangeMessageSender.h"

#include "IChangeMessageProvider.h"
#include "ICpuComChangeSender.h"
#include "VehicleInfoDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

ChangeMessageSender::ChangeMessageSender(ICpuComChangeSender& sender)
    : mCpuComChangeSender{sender}
    , mChangeMessageProvider{nullptr}
    , mMessageListener{nullptr}
{
}

auto ChangeMessageSender::setChangeMessageProvider(IChangeMessageProvider& changeMessageProvider)
    -> void
{
    mChangeMessageProvider = &changeMessageProvider;
}

auto ChangeMessageSender::subscribe(IChangeMessageSenderListener& listener) -> void
{
    mMessageListener = &listener;
}

auto ChangeMessageSender::unsubscribe(IChangeMessageSenderListener& listener) -> void
{
    if (mMessageListener == &listener) {
        mMessageListener = nullptr;
    }
}

auto ChangeMessageSender::getMessage() -> std::unique_ptr<ChangeRequestMsg>
{
    std::unique_ptr<ChangeRequestMsg> msg;

    if (mChangeMessageProvider != nullptr) {
        msg = mChangeMessageProvider->build();
    }
    else {
        MLOGW(LogFuncId::VID,
              LogId::ChangeMessageSender_getMessage_ChangeMessageProvider_is_not_set);
    }
    return msg;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

auto ChangeMessageSender::notifyListener(std::unique_ptr<ChangeRequestMsg> msg) -> void
{
    if (mMessageListener != nullptr) {
        mMessageListener->onMsgSend(std::move(msg));
    }
    else {
        MLOGW(LogFuncId::VID,
              LogId::ChangeMessageSender_notifyListener_ChangeMessageSenderListener_is_not_set);
    }
}

auto ChangeMessageSender::sendMsg(std::unique_ptr<ChangeRequestMsg> msg) -> void
{
    if (msg != nullptr) {
        auto rawMsg = msg->getRawMsg();
        if (!rawMsg.empty()) {
            mCpuComChangeSender.send(rawMsg);
            msg->setRequestTimepoint(std::chrono::steady_clock::now());
            msg->incrementSentRequestsCounterByOne();
            notifyListener(std::move(msg));
        }
    }
}

auto ChangeMessageSender::operator()() -> void
{
    auto msg = getMessage();
    sendMsg(std::move(msg));
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
