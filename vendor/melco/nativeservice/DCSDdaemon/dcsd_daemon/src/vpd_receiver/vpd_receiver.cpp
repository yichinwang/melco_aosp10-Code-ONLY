/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "vpd_receiver.h"
#include "gpio_interrupt_handler.h"

#include "debug_logger.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

VpdReceiver::VpdReceiver(INativeClient& nativeClient)
    : nativeClient_{nativeClient}
    , vpdState_{EVpdState::APP_START_NA}
{

    nativeClient_.subscribe(this);
}

VpdReceiver::~VpdReceiver() = default;

void VpdReceiver::onSystemStateChange(EVpdState state)
{
    MLOGI(log::id, log::VpdReceiverOnSystemStateChange, static_cast<int>(state));

    std::lock_guard<std::mutex> lock(vpdMutex_);
    vpdState_ = state;
    notifyListeners();

    if (state == EVpdState::APP_STOP) {
        nativeClient_.stopProcessingComplete();
    }
}

void VpdReceiver::addProtocolHandler(std::weak_ptr<ProtocolHandler> listener)
{
    std::lock_guard<std::mutex> lock(vpdMutex_);
    protocolHandler_ = listener;
    if (vpdState_ != EVpdState::APP_START_NA) {
        auto listener_ptr = listener.lock();
        if (listener_ptr) {
            listener_ptr->onSystemStateChange(vpdState_);
        }
    }
}
void VpdReceiver::addLVDSSerializer(std::weak_ptr<LVDSSerializer> listener)
{
    std::lock_guard<std::mutex> lock(vpdMutex_);
    lVDSSerializer_ = listener;
    if (vpdState_ != EVpdState::APP_START_NA) {
        auto listener_ptr = listener.lock();
        if (listener_ptr) {
            listener_ptr->onSystemStateChange(vpdState_);
        }
    }
}
void VpdReceiver::notifyListeners()
{
    InterruptHandler::onSystemStateChange(vpdState_);
    auto proto_ptr = protocolHandler_.lock();
    if (proto_ptr) {
        proto_ptr->onSystemStateChange(vpdState_);
    }
    auto lvds_ptr = lVDSSerializer_.lock();
    if (lvds_ptr) {
        lvds_ptr->onSystemStateChange(vpdState_);
    }
}

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
