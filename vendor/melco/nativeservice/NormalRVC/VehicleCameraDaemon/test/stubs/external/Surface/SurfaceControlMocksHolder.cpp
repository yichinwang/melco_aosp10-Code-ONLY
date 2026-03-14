/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SurfaceControlMocksHolder.h"
#include <gmock/gmock.h>

namespace com::mitsubishielectric::ahu::normalrvc {

static std::array<std::weak_ptr<android::SurfaceControl>,
                  static_cast<uint8_t>(MockSurfaceKind::Count)>
    spSurfaceControls;

android::sp<android::SurfaceControl> getMockSurfaceControlPtr(MockSurfaceKind surfaceKind)
{
    auto mockPtr{spSurfaceControls.at(static_cast<uint8_t>(surfaceKind)).lock()};

    if (mockPtr == nullptr) {
        mockPtr = std::make_shared<android::SurfaceControl>();
        if (surfaceKind == MockSurfaceKind::HMI) {
            ON_CALL(*mockPtr, show())
                .WillByDefault(testing::Return(0));
            ON_CALL(*mockPtr, hide())
                .WillByDefault(testing::Return(0));
        }
        spSurfaceControls.at(static_cast<uint8_t>(surfaceKind)) = mockPtr;
    }

    return mockPtr;
}

}  // namespace com::mitsubishielectric::ahu::normalrvc
