// -*- C++ -*-
/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "vendor.mitsubishielectric.ahu.hardware.gnss@1.0-impl"

#include "VpdCallback-ubx.h"

#include <functional>

#include <log/log.h>

#include <vehiclepwrmgr/libvehiclepwrmux.h>

namespace vendor {
namespace mitsubishielectric {
namespace ahu {
namespace hardware {
namespace gnss {
namespace V1_0 {
namespace implementation {
namespace ubx {

using com::mitsubishielectric::ahu::vehiclepwrmgr::lib::ClientCreatorMux;

VpdCallback::VpdCallback(const ::android::sp<libgnssins::Batch>& batch) :
    mBatch{batch},
    mVpdClient{ClientCreatorMux::CreateNativeClient()}
{}

void
VpdCallback::onSystemStateChange(EVpdState state)
{
    switch (state) {
    case EVpdState::APP_STOP:
        if (mBatch != nullptr) {
            auto afterCb = std::bind([](int /* result */, auto& vpdClient) {
                if (vpdClient == nullptr) {
                    return;
                }
                vpdClient->stopProcessingComplete();
            }, std::placeholders::_1, mVpdClient);
            mBatch->submitMsg({libgnssins::MSG_ID_STOP,
                               {nullptr, std::move(afterCb)}});
        }
        break;
    case EVpdState::APP_RESUME:
    case EVpdState::APP_RESTART:
        if (mBatch != nullptr) {
            mBatch->submitMsg({libgnssins::MSG_ID_START, {}});
        }
        break;
    default:
        break;
    }
}

}  // namespace ubx
}  // namespace implementation
}  // namespace V1_0
}  // namespace gnss
}  // namespace hardware
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace vendor
