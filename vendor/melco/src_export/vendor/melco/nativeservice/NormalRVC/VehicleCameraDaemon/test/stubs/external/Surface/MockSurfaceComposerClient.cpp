/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MockSurfaceComposerClient.h"
#include "gui/SurfaceComposerClient.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

static std::weak_ptr<MockSurfaceComposerClient> spMockSurfaceComposerClient;

std::shared_ptr<MockSurfaceComposerClient> getMockSurfaceComposerClientPtr()
{
    auto mockPtr{spMockSurfaceComposerClient.lock()};
    if (mockPtr == nullptr) {
        mockPtr = std::make_shared<MockSurfaceComposerClient>();
        spMockSurfaceComposerClient = mockPtr;
    }
    return mockPtr;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

namespace android {

sp<SurfaceControl> SurfaceComposerClient::createSurface(const String8& name,
                                                        uint32_t w,
                                                        uint32_t h,
                                                        PixelFormat format)
{
    {
        auto mockPtr{com::mitsubishielectric::ahu::normalrvc::spMockSurfaceComposerClient.lock()};
        if (mockPtr == nullptr)
            return mDefaultMock_SurfaceComposerClient.createSurface(name, w, h, format);
        return mockPtr->createSurface(name, w, h, format);
    }
}

}  // namespace android
