/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Camera/FrameRateManager/FrameRateManager.h"
#include "Base/Dispatcher/MockIDispatcher.h"
#include "Camera/CameraHandler/MockICameraEventController.h"
#include <gtest/gtest.h>
#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

TEST(FrameRateManagerTest, onFrame)
{
    unsigned int framerate{60u};
    auto oneFrameDuration =
        std::chrono::duration_cast<std::chrono::microseconds>(std::chrono::seconds{1}) / framerate;

    std::shared_ptr<MockICameraEventController> frameProcessor(new MockICameraEventController);
    MockIDispatcher dispatcher;
    FrameRateManager framerateManager(dispatcher, framerate);

    dispatcher.delegateCalls();
    framerateManager.connectToCamera(frameProcessor);
    EXPECT_CALL(*frameProcessor, processFrame()).Times(1);
    framerateManager.onFrame();
    EXPECT_EQ(dispatcher.getTimeout(), oneFrameDuration);
    dispatcher.run();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
