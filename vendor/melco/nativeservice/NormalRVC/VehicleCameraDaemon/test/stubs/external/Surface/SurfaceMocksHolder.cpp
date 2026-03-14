/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Surface/SurfaceMocksHolder.h"

namespace com::mitsubishielectric::ahu::normalrvc {

static std::array<std::weak_ptr<android::Surface>, static_cast<uint8_t>(MockSurfaceKind::Count)>
    spSurfaces;

android::sp<android::Surface> getMockHMISurfacePtr()
{
    return getMockSurfacePtr(MockSurfaceKind::HMI);
}

android::sp<android::Surface> getMockCameraSurfacePtr()
{
    return getMockSurfacePtr(MockSurfaceKind::Camera);
}

android::sp<android::Surface> getMockBackgroundSurfacePtr()
{
    return getMockSurfacePtr(MockSurfaceKind::Background);
}

android::sp<android::Surface> getMockSurfacePtr(MockSurfaceKind surfaceKind)
{
    auto mockPtr{spSurfaces.at(static_cast<uint8_t>(surfaceKind)).lock()};

    if (mockPtr == nullptr) {
        mockPtr = std::make_shared<android::Surface>();
        spSurfaces.at(static_cast<uint8_t>(surfaceKind)) = mockPtr;
    }

    return mockPtr;
}

}  // namespace com::mitsubishielectric::ahu::normalrvc
