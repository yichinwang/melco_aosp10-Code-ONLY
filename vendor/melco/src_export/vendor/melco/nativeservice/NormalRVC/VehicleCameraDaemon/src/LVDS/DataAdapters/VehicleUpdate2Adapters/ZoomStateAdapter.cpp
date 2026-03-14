/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ZoomStateAdapter.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const uint8_t PRESSED_SENT_COUNT{2};
}  // namespace

ZoomStateAdapter::ZoomStateAdapter()
    : mZoomViewReq(EZoomViewReq::Default)
    , mSentCount{0}
{
}

EZoomViewReq ZoomStateAdapter::getZoomState()
{
    std::lock_guard<std::mutex> lock(mMutex);

    EZoomViewReq ret = mZoomViewReq;
    if ((mSentCount > 0) && (mZoomViewReq != EZoomViewReq::Pressed)) {
        ret = EZoomViewReq::Pressed;
        mSentCount--;
    }
    return ret;
}

void ZoomStateAdapter::setZoomState(EZoomViewReq state)
{
    std::lock_guard<std::mutex> lock(mMutex);

    mZoomViewReq = state;
    if (state == EZoomViewReq::Pressed) {
        mSentCount = PRESSED_SENT_COUNT;
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
