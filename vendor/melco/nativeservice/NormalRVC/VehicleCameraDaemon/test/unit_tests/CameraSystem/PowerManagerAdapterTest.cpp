/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraSystem/PowerManagerAdapter.h"
#include "Camera/EventQueue/MockIEventQueue.h"
#include "CameraSystem/MockICameraSystemHandler.h"
#include "PowerManagement/MockNativeClient.h"
#include <ClientCreator.h>

#include <gmock/gmock.h>
#include <gtest/gtest.h>
#include <memory>
#include <thread>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using vehiclepwrmgr::common::EVpdState;
using vehiclepwrmgr::lib::ClientCreator;
using vehiclepwrmgr::lib::INativeClient;

using namespace std::chrono_literals;

class PowerManagerAdapterTest : public ::testing::Test {
protected:
    void SetUp() override
    {
        EXPECT_CALL(*mNativeClient, subscribe(::testing::_)).Times(1);
        EXPECT_CALL(*mNativeClient, unsubscribe()).Times(1);

        mPwrMgrAdapter = std::make_unique<PowerManagerAdapter>(
            std::unique_ptr<INativeClient>(ClientCreator::CreateNativeClient()));

        mPwrMgrAdapter->addListener(mCameraSystemHandler);
        mPwrMgrAdapter->init();
    }

    void TearDown() { mPwrMgrAdapter->removeListener(mCameraSystemHandler); }

protected:
    std::shared_ptr<MockINativeClient> mNativeClient{getMockINativeClient()};
    MockICameraSystemHandler mCameraSystemHandler;
    std::unique_ptr<PowerManagerAdapter> mPwrMgrAdapter;
};

TEST_F(PowerManagerAdapterTest, onSystemStateChange_stop_when_not_started)
{
    EXPECT_CALL(mCameraSystemHandler, onPowerStateChanged(true)).Times(0);
    EXPECT_CALL(mCameraSystemHandler, onPowerStateChanged(false));
    EXPECT_CALL(*mNativeClient, stopProcessingComplete());

    mPwrMgrAdapter->onSystemStateChange(EVpdState::APP_STOP);
}

TEST_F(PowerManagerAdapterTest, onSystemStateChange_stop_when_started_success)
{
    mPwrMgrAdapter->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));
    mPwrMgrAdapter->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraDeactivated, ECameraTarget::MainCam));

    EXPECT_CALL(mCameraSystemHandler, onPowerStateChanged(true)).Times(0);
    EXPECT_CALL(mCameraSystemHandler, onPowerStateChanged(false));
    EXPECT_CALL(*mNativeClient, stopProcessingComplete());

    std::thread thr = std::thread{[this] {
        std::this_thread::sleep_for(100ms);
        mPwrMgrAdapter->onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraClosed, ECameraTarget::MainCam));
    }};

    mPwrMgrAdapter->onSystemStateChange(EVpdState::APP_STOP);

    thr.join();
}

TEST_F(PowerManagerAdapterTest, DISABLED_onSystemStateChange_stop_when_started_failure_wrong_event)
{
    mPwrMgrAdapter->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraOpened, ECameraTarget::MainCam));
    mPwrMgrAdapter->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraActivated, ECameraTarget::MainCam));
    mPwrMgrAdapter->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));

    EXPECT_CALL(mCameraSystemHandler, onPowerStateChanged(true)).Times(0);
    EXPECT_CALL(mCameraSystemHandler, onPowerStateChanged(false));
    EXPECT_CALL(*mNativeClient, stopProcessingComplete()).Times(0);

    std::thread thr = std::thread{[this] {
        std::this_thread::sleep_for(100ms);
        mPwrMgrAdapter->onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraDeactivated, ECameraTarget::MainCam));
    }};

    mPwrMgrAdapter->onSystemStateChange(EVpdState::APP_STOP);

    thr.join();
}

TEST_F(PowerManagerAdapterTest, DISABLED_onSystemStateChange_stop_when_started_failure_no_event)
{
    mPwrMgrAdapter->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraOpened, ECameraTarget::MainCam));
    mPwrMgrAdapter->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraActivated, ECameraTarget::MainCam));
    mPwrMgrAdapter->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));

    EXPECT_CALL(mCameraSystemHandler, onPowerStateChanged(true)).Times(0);
    EXPECT_CALL(mCameraSystemHandler, onPowerStateChanged(false));
    EXPECT_CALL(*mNativeClient, stopProcessingComplete()).Times(0);

    mPwrMgrAdapter->onSystemStateChange(EVpdState::APP_STOP);
}

TEST_F(PowerManagerAdapterTest, onSystemStateChange_coldboot)
{
    EXPECT_CALL(*mNativeClient, stopProcessingComplete()).Times(0);
    EXPECT_CALL(mCameraSystemHandler, onPowerStateChanged(true)).Times(1);
    EXPECT_CALL(mCameraSystemHandler, onPowerStateChanged(false)).Times(0);

    mPwrMgrAdapter->onSystemStateChange(EVpdState::APP_START_COLDBOOT);
}

TEST_F(PowerManagerAdapterTest, onSystemStateChange_resume)
{
    EXPECT_CALL(*mNativeClient, stopProcessingComplete()).Times(0);
    EXPECT_CALL(mCameraSystemHandler, onPowerStateChanged(true));
    EXPECT_CALL(mCameraSystemHandler, onPowerStateChanged(false)).Times(0);

    mPwrMgrAdapter->onSystemStateChange(EVpdState::APP_RESUME);
}

TEST_F(PowerManagerAdapterTest, onSystemStateChange_restart)
{
    EXPECT_CALL(*mNativeClient, stopProcessingComplete()).Times(0);
    EXPECT_CALL(mCameraSystemHandler, onPowerStateChanged(true));
    EXPECT_CALL(mCameraSystemHandler, onPowerStateChanged(false)).Times(0);

    mPwrMgrAdapter->onSystemStateChange(EVpdState::APP_RESTART);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
