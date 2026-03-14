/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#ifndef com_mitsubishielectric_ahu_normalrvc_CACDF_143838_H_
#define com_mitsubishielectric_ahu_normalrvc_CACDF_143838_H_

#include "Base/MockIChecker.h"
#include "Base/Notifications/MockListenerContainer.h"
#include "Camera/CameraControl/MockICameraActor.h"
#include "ConfigProvider/MockITransmissionTypeChecker.h"
#include "ConfigProvider/VehicleSpeed/MockIVehicleSpeedHandlerHolder.h"
#include "CpuComInteraction/IgnitionAdapter.h"
#include "Settings/MockISettingsUnit.h"
#include <gtest/gtest.h>

#include "AutomaticMode/EFFC4LO.h"
#include "AutomaticMode/FFCViewAWDStatusJudge.h"
#include "AutomaticMode/HighSpeedFFC4LOTimer.h"
#include "AutomaticMode/IReverseGearStatusListener.h"
#include "Base/Dispatcher/MockIDispatcher.h"
#include "Base/StateMachine/IActorDisable.h"
#include "Camera/CameraControl/FFC4LOCameraStateDecorator.h"
#include "Camera/CameraControl/MockICameraModeContext.h"
#include "Camera/ECameraTarget.h"
#include "CpuComInteraction/ShiftLeverPositionConverter.h"
#include "ISMInteraction/IsmDaemonListener.h"
#include "ServiceProvider/MockICameraServiceActivator.h"

#include <thread>
using namespace ::testing;
using namespace std::chrono_literals;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const std::chrono::microseconds sStartCameraDelay{750ms};
const std::chrono::microseconds sStopCameraDelay{100ms};
const unsigned sStopCameraSpeedConvertedFromMiles{128};  // 12.8 km/h * 10

}  // namespace

class CACDF_143838 {
public:
    CACDF_143838()
    {
        mCameraRoleSubscription.switchCameraRole();
        mIgnitionSubscription.onIgnitionChanged(EIgnitionSR22::RUN);
    }

    void setUpSequence()
    {
        EXPECT_CALL(*mReverseActor, enable()).WillOnce(Return(true));
        mShiftPositionSubscription.onShiftLeverPositionNotified(EShiftLeverPositionSR22::REVERSE);
        std::this_thread::sleep_for(800ms);
        SettingsVariant variant;
        variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);
        EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::SVC_DELAY))
            .WillOnce(Return(variant));

        EXPECT_CALL(*mChatteringActor, enable()).WillOnce(Return(true));
        mShiftPositionSubscription.onShiftLeverPositionNotified(EShiftLeverPositionSR22::NEUTRAL);
        std::this_thread::sleep_for(50ms);
        CameraDisplayViewData ffcView{EDisplayView::VIEW_8, EImageDefeat::NOT_PRESSED,
                                      EImageMoreCamsSts::NOT_PRESSED, EAuxCamSts::NOT_PRESSED};
        mFFCViewAWD4LOSubscription.onCameraDisplayNotification(ffcView);

        mFFCViewAWD4LOSubscription.onAWDStatusChanged(EAWDStatus::LO_4);

        mHighSpeedTimerSubscription.onFFCViewAWD4LOStatusChanged(EFFC4LO::FFC4LO);
        mHighSpeedTimerSubscription.onCameraImageShown(ECameraTarget::MainCam);
        mHighSpeedTimerSubscription.onSpeed(SpeedData{sStopCameraSpeedConvertedFromMiles, 0});

        std::this_thread::sleep_for(800ms);

        CameraDisplayViewData nonFfcView{EDisplayView::VIEW_6, EImageDefeat::NOT_PRESSED,
                                         EImageMoreCamsSts::NOT_PRESSED, EAuxCamSts::NOT_PRESSED};
        mFFCViewAWD4LOSubscription.onCameraDisplayNotification(nonFfcView);

        EXPECT_CALL(*mReverseActor, disable()).WillOnce(Return(true));
        mHighSpeedTimerSubscription.onFFCViewAWD4LOStatusChanged(EFFC4LO::NonFFC4LO);
        std::this_thread::sleep_for(800ms);
    }

private:
    std::shared_ptr<MockICameraActor> mReverseActor{new MockICameraActor};
    std::shared_ptr<MockICameraActor> mChatteringActor{new MockICameraActor};
    std::shared_ptr<MockIDispatcher> mDispatcher{std::make_shared<MockIDispatcher>()};
    std::shared_ptr<MockICameraModeContext> mCameraModeContext{
        std::make_shared<MockICameraModeContext>()};
    MockISettingsUnit mSettingsUnit;
    std::shared_ptr<MockIChecker<SpeedData>> mSpeedChecker{
        std::make_shared<MockIChecker<SpeedData>>()};
    MockIVehicleSpeedHandlerHolder mVehicleSpeedHandlerHolder;
    MockITransmissionTypeChecker mTransmissiomTypeChecker;
    MockListenerContainer<ICameraDisplayNotificationListener> mCameraDisplaViewNotifier;
    FFCViewAWDStatusJudge mFFCViewAWD4LOSubscription;
    ShiftLeverPositionConverter mShiftPositionSubscription;
    IgnitionAdapter<EIgnitionSR22, EIgnitionSR22::RUN> mIgnitionSubscription;
    MockListenerContainer<IActorDisable> mActorDisableSubscription;
    HighSpeedFFC4LOTimer mHighSpeedTimerSubscription{mDispatcher, mSpeedChecker, sStopCameraDelay,
                                                     mCameraModeContext};
    MockListenerContainer<IReverseGearStatusListener> mReverseGearSubscription;
    MockICameraServiceActivator mCameraServiceActivator;
    IsmDaemonListener mCameraRoleSubscription{mCameraServiceActivator};
};

TEST(CACDF_143838,
     DISABLED_test)  // Test disabled until AutomaticStateMachine Refactoring would be finished
{
    CACDF_143838 testSuite;

    testSuite.setUpSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

#endif  // com_mitsubishielectric_ahu_normalrvc_CACDF_143838_H_
