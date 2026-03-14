/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#ifndef com_mitsubishielectric_ahu_normalrvc_CACDF_160021_H_
#define com_mitsubishielectric_ahu_normalrvc_CACDF_160021_H_

#include "AutomaticMode/HighSpeedTimer.h"
#include "Base/CameraDaemonConstants.h"
#include "Base/Dispatcher/MockIDispatcher.h"
#include "Base/GreaterOrEqualLimit.h"
#include "Camera/CameraControl/MockICameraModeContext.h"

#include <gtest/gtest.h>

#include <chrono>
#include <memory>
#include <thread>

using namespace ::testing;
using namespace std::chrono_literals;

namespace {
const unsigned STOP_CAMERA_SPEED{128};  // 12.8 km/h
const std::chrono::microseconds STOP_CAMERA_DELAY{10s};
const unsigned EXCEEDING_SPEED{200};  // 20 km/h
const unsigned WORKING_SPEED{50};     // 5 km/h
}  // namespace

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class CACDF_160021 {
public:
    CACDF_160021() = default;

    void initializeDispatcher()
    {
        mDispatcher = std::make_shared<MockIDispatcher>();
        mDispatcher->delegateCalls();
    }

    void initializeHighSpeedTimer()
    {
        mHighSpeedTimer = std::make_unique<HighSpeedTimer>(mDispatcher, mSpeedChecker,
                                                           STOP_CAMERA_DELAY, mCameraModeContext);
    }

    void SetUpSequence()
    {
        initializeDispatcher();
        initializeHighSpeedTimer();
    }

    std::shared_ptr<MockIDispatcher> mDispatcher;
    std::shared_ptr<IChecker<SpeedData>> mSpeedChecker{
        std::make_shared<GreaterOrEqualLimit>(STOP_CAMERA_SPEED, VEHICLE_SPEED_VSO_SNA_VALUE)};
    std::shared_ptr<MockICameraModeContext> mCameraModeContext{
        std::make_shared<MockICameraModeContext>()};
    std::unique_ptr<HighSpeedTimer> mHighSpeedTimer;
};

TEST(CACDF_160021, test)
{
    CACDF_160021 testSuite;

    testSuite.SetUpSequence();
    EXPECT_CALL(*testSuite.mDispatcher, RunAsync(STOP_CAMERA_DELAY, _)).Times(1);
    EXPECT_CALL(*testSuite.mDispatcher, RemoveAsyncTask(_)).Times(1);
    testSuite.mHighSpeedTimer->onCameraImageShown(ECameraTarget::MainCam);
    testSuite.mHighSpeedTimer->onSpeed({EXCEEDING_SPEED, VEHICLE_SPEED_VSO_SNA_VALUE - 10});
    std::this_thread::sleep_for(STOP_CAMERA_DELAY + 1s);
    testSuite.mHighSpeedTimer->onShiftLeverPositionNotified(EShiftLeverPosition::REVERSE);
    testSuite.mDispatcher->run();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

#endif  // com_mitsubishielectric_ahu_normalrvc_CACDF_160021_H_
