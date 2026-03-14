/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DTC/DTCManager/VideoInputStatusHandler.h"
#include "Camera/CameraControl/MockICameraMaintenanceCtrl.h"
#include "Camera/SwitchController/ICameraSwitchController.h"
#include "Camera/SwitchController/MockICameraSwitchController.h"
#include "CpuComInteraction/CpuComInteractionConstants.h"
#include "CpuComInteraction/MockIDTCNotificationSender.h"
#include "DTC/CameraFailureDetection/MockIDtcCodeProvider.h"
#include "DTC/DTCManager/VideoInputStatusHandler.h"
#include "DTC/DTCSubscription/MockIDTCChangeListener.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>
#include <vector>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using ::testing::_;
using ::testing::Mock;
using ::testing::Return;

namespace {
const std::vector<uint8_t> PAYLOAD_DTC_OCCUR{0xA8, 0x0B, 0x00, 0x01};
}  // namespace

class VideoInputStatusHandlerTest : public ::testing::Test {
protected:
    VideoInputStatusHandlerTest()
        : mMockDtcNotificationSender{}
        , mMockDtcChangedListener{}
        , mCameraSwitchController{std::make_shared<MockICameraSwitchController>()}
        , mCameraMaintenanceCtrl{std::make_shared<MockICameraMaintenanceCtrl>()}
        , mVideoInputStatusHandler{mMockDtcNotificationSender, mMockDtcChangedListener,
                                   mCameraSwitchController, mMockDtcCodeProvider}
    {
    }

protected:
    MockIDTCNotificationSender mMockDtcNotificationSender;
    MockIDTCChangeListener mMockDtcChangedListener;
    std::shared_ptr<MockICameraSwitchController> mCameraSwitchController;
    std::shared_ptr<MockICameraMaintenanceCtrl> mCameraMaintenanceCtrl;
    MockIDtcCodeProvider mMockDtcCodeProvider;

    DtcCode mDtcCode{DTC_CODE_HIGH, DTC_CODE_MIDDLE, DTC_CODE_LOW};
    VideoInputStatusHandler mVideoInputStatusHandler;
};

TEST_F(VideoInputStatusHandlerTest,
       Unavailable_signal_received_for_main_camera_when_activated_main_camera)
{
    EXPECT_CALL(mMockDtcCodeProvider, getDtcCode(FailureDetectionType::VideoInputMissing))
        .WillOnce(Return(mDtcCode));
    EXPECT_CALL(mMockDtcNotificationSender, sendDTCNotification(mDtcCode, EDTCStatus::OCCUR))
        .WillOnce(Return(true));
    EXPECT_CALL(mMockDtcChangedListener, onVideoInputStatusChanged(true));

    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraActivated, ECameraTarget::MainCam});
    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraInputUnavailable, ECameraTarget::MainCam});
}

TEST_F(VideoInputStatusHandlerTest,
       Unavailable_signal_received_for_sub_camera_when_activated_sub_camera)
{
    EXPECT_CALL(mMockDtcCodeProvider, getDtcCode(_)).Times(0);
    EXPECT_CALL(mMockDtcNotificationSender, sendDTCNotification(_, _)).Times(0);
    EXPECT_CALL(mMockDtcChangedListener, onVideoInputStatusChanged(true));

    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraActivated, ECameraTarget::OptionCam1});
    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraInputUnavailable, ECameraTarget::OptionCam1});
}

TEST_F(VideoInputStatusHandlerTest,
       Available_signal_received_for_main_camera_when_activated_main_camera)
{
    EXPECT_CALL(mMockDtcCodeProvider, getDtcCode(FailureDetectionType::VideoInputMissing))
        .WillOnce(Return(mDtcCode));
    EXPECT_CALL(mMockDtcNotificationSender, sendDTCNotification(mDtcCode, EDTCStatus::RESTORE))
        .WillOnce(Return(true));
    EXPECT_CALL(mMockDtcChangedListener, onVideoInputStatusChanged(false));

    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraActivated, ECameraTarget::MainCam});
    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraInputAvailable, ECameraTarget::MainCam});
}

TEST_F(VideoInputStatusHandlerTest,
       Available_signal_received_for_sub_camera_when_activated_sub_camera)
{
    EXPECT_CALL(mMockDtcCodeProvider, getDtcCode(_)).Times(0);
    EXPECT_CALL(mMockDtcNotificationSender, sendDTCNotification(_, _)).Times(0);
    EXPECT_CALL(mMockDtcChangedListener, onVideoInputStatusChanged(false));

    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraActivated, ECameraTarget::OptionCam1});
    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraInputAvailable, ECameraTarget::OptionCam1});
}

TEST_F(VideoInputStatusHandlerTest,
       Undefined_signal_received_for_main_camera_when_activated_main_camera)
{
    EXPECT_CALL(mMockDtcCodeProvider, getDtcCode(_)).Times(0);
    EXPECT_CALL(mMockDtcNotificationSender, sendDTCNotification(_, _)).Times(0);
    EXPECT_CALL(mMockDtcChangedListener, onVideoInputStatusChanged(_)).Times(0);

    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraActivated, ECameraTarget::MainCam});
}

TEST_F(VideoInputStatusHandlerTest,
       Unavailable_signal_received_for_sub_camera_when_activated_main_camera)
{
    EXPECT_CALL(mMockDtcCodeProvider, getDtcCode(_)).Times(0);
    EXPECT_CALL(mMockDtcNotificationSender, sendDTCNotification(_, _)).Times(0);
    EXPECT_CALL(mMockDtcChangedListener, onVideoInputStatusChanged(_)).Times(0);

    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraActivated, ECameraTarget::MainCam});

    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraInputUnavailable, ECameraTarget::OptionCam1});
}

TEST_F(VideoInputStatusHandlerTest,
       Unavailable_signal_received_for_main_camera_with_none_target_when_activated_main_camera)
{
    EXPECT_CALL(mMockDtcCodeProvider, getDtcCode(_)).Times(0);
    EXPECT_CALL(mMockDtcNotificationSender, sendDTCNotification(_, _)).Times(0);
    EXPECT_CALL(mMockDtcChangedListener, onVideoInputStatusChanged(_)).Times(0);

    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraActivated, ECameraTarget::MainCam});

    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraInputUnavailable, ECameraTarget::NONE});
}

TEST_F(VideoInputStatusHandlerTest,
       Unavailable_signal_received_for_main_camera_when_stopped_main_camera)
{
    EXPECT_CALL(mMockDtcCodeProvider, getDtcCode(_)).Times(0);
    EXPECT_CALL(mMockDtcNotificationSender, sendDTCNotification(_, _)).Times(0);
    EXPECT_CALL(mMockDtcChangedListener, onVideoInputStatusChanged(_)).Times(0);

    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraActivated, ECameraTarget::MainCam});
    mVideoInputStatusHandler.onCameraEvent({ECameraEvent::ECameraStopped, ECameraTarget::MainCam});

    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraInputUnavailable, ECameraTarget::MainCam});
}

TEST_F(VideoInputStatusHandlerTest,
       Available_signal_received_after_unavailable_for_main_camera_when_activated_main_camera)
{
    EXPECT_CALL(mMockDtcCodeProvider, getDtcCode(FailureDetectionType::VideoInputMissing))
        .WillOnce(Return(mDtcCode));
    EXPECT_CALL(mMockDtcNotificationSender, sendDTCNotification(mDtcCode, EDTCStatus::OCCUR))
        .WillOnce(Return(true));
    EXPECT_CALL(mMockDtcChangedListener, onVideoInputStatusChanged(true));

    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraActivated, ECameraTarget::MainCam});
    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraInputUnavailable, ECameraTarget::MainCam});

    EXPECT_CALL(mMockDtcCodeProvider, getDtcCode(_)).Times(0);
    EXPECT_CALL(*mCameraSwitchController, getMaintenanceControl(ECameraTarget::MainCam))
        .WillOnce(Return(mCameraMaintenanceCtrl));
    EXPECT_CALL(*mCameraMaintenanceCtrl, stopStartMaintenance()).Times(1);

    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraInputAvailable, ECameraTarget::MainCam});

    EXPECT_CALL(mMockDtcCodeProvider, getDtcCode(FailureDetectionType::VideoInputMissing))
        .Times(2)
        .WillRepeatedly(Return(mDtcCode));

    EXPECT_CALL(mMockDtcNotificationSender, sendDTCNotification(mDtcCode, EDTCStatus::RESTORE))
        .Times(2)
        .WillRepeatedly(Return(true));

    EXPECT_CALL(mMockDtcChangedListener, onVideoInputStatusChanged(false)).Times(2);

    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraStopStartMaintenanceIsSuccessful, ECameraTarget::MainCam});
    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraInputAvailable, ECameraTarget::MainCam});
}

TEST_F(VideoInputStatusHandlerTest,
       Available_signal_received_after_unavailable_for_sub_camera_when_activated_sub_camera)
{
    EXPECT_CALL(mMockDtcCodeProvider, getDtcCode(_)).Times(0);
    EXPECT_CALL(mMockDtcNotificationSender, sendDTCNotification(_, _)).Times(0);
    EXPECT_CALL(mMockDtcChangedListener, onVideoInputStatusChanged(true));

    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraActivated, ECameraTarget::OptionCam1});
    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraInputUnavailable, ECameraTarget::OptionCam1});

    EXPECT_CALL(mMockDtcCodeProvider, getDtcCode(_)).Times(0);
    EXPECT_CALL(mMockDtcNotificationSender, sendDTCNotification(_, _)).Times(0);
    EXPECT_CALL(mMockDtcChangedListener, onVideoInputStatusChanged(_)).Times(0);
    EXPECT_CALL(*mCameraSwitchController, getMaintenanceControl(ECameraTarget::OptionCam1))
        .Times(1)
        .WillOnce(Return(mCameraMaintenanceCtrl));
    EXPECT_CALL(*mCameraMaintenanceCtrl, stopStartMaintenance()).Times(1);

    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraInputAvailable, ECameraTarget::OptionCam1});

    EXPECT_CALL(mMockDtcCodeProvider, getDtcCode(_)).Times(0);
    EXPECT_CALL(mMockDtcNotificationSender, sendDTCNotification(_, _)).Times(0);
    EXPECT_CALL(mMockDtcChangedListener, onVideoInputStatusChanged(false)).Times(2);

    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraStopStartMaintenanceIsSuccessful, ECameraTarget::OptionCam1});
    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraInputAvailable, ECameraTarget::OptionCam1});
}

TEST_F(
    VideoInputStatusHandlerTest,
    Available_signal_received_after_unavailable_for_sub_camera_when_activated_sub_camera_different_events_order)
{
    EXPECT_CALL(mMockDtcCodeProvider, getDtcCode(_)).Times(0);
    EXPECT_CALL(mMockDtcNotificationSender, sendDTCNotification(_, _)).Times(0);
    EXPECT_CALL(mMockDtcChangedListener, onVideoInputStatusChanged(true));

    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraActivated, ECameraTarget::OptionCam1});
    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraInputUnavailable, ECameraTarget::OptionCam1});

    EXPECT_CALL(mMockDtcCodeProvider, getDtcCode(_)).Times(0);
    EXPECT_CALL(mMockDtcNotificationSender, sendDTCNotification(_, _)).Times(0);
    EXPECT_CALL(mMockDtcChangedListener, onVideoInputStatusChanged(_)).Times(0);
    EXPECT_CALL(*mCameraSwitchController, getMaintenanceControl(ECameraTarget::OptionCam1))
        .Times(2)
        .WillRepeatedly(Return(mCameraMaintenanceCtrl));
    EXPECT_CALL(*mCameraMaintenanceCtrl, stopStartMaintenance()).Times(2);

    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraInputAvailable, ECameraTarget::OptionCam1});

    EXPECT_CALL(mMockDtcCodeProvider, getDtcCode(_)).Times(0);
    EXPECT_CALL(mMockDtcNotificationSender, sendDTCNotification(_, _)).Times(0);
    EXPECT_CALL(mMockDtcChangedListener, onVideoInputStatusChanged(false));

    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraInputAvailable, ECameraTarget::OptionCam1});
    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraStopStartMaintenanceIsSuccessful, ECameraTarget::OptionCam1});
}

TEST_F(VideoInputStatusHandlerTest,
       Available_signal_received_after_unavailable_for_main_camera_when_activated_sub_camera)
{
    EXPECT_CALL(mMockDtcCodeProvider, getDtcCode(FailureDetectionType::VideoInputMissing))
        .WillOnce(Return(mDtcCode));
    EXPECT_CALL(mMockDtcNotificationSender, sendDTCNotification(mDtcCode, EDTCStatus::OCCUR))
        .WillOnce(Return(true));
    EXPECT_CALL(mMockDtcChangedListener, onVideoInputStatusChanged(true));

    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraActivated, ECameraTarget::MainCam});
    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraInputUnavailable, ECameraTarget::MainCam});

    EXPECT_CALL(mMockDtcCodeProvider, getDtcCode(_)).Times(0);
    EXPECT_CALL(mMockDtcNotificationSender, sendDTCNotification(_, _)).Times(0);
    EXPECT_CALL(mMockDtcChangedListener, onVideoInputStatusChanged(_)).Times(0);
    EXPECT_CALL(*mCameraSwitchController, getMaintenanceControl(_)).Times(0);
    EXPECT_CALL(*mCameraMaintenanceCtrl, stopStartMaintenance()).Times(0);

    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraActivated, ECameraTarget::OptionCam1});
    mVideoInputStatusHandler.onCameraEvent({ECameraEvent::ECameraStopped, ECameraTarget::MainCam});
    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraInputAvailable, ECameraTarget::MainCam});

    EXPECT_CALL(mMockDtcCodeProvider, getDtcCode(_)).Times(0);
    EXPECT_CALL(mMockDtcNotificationSender, sendDTCNotification(_, _)).Times(0);
    EXPECT_CALL(mMockDtcChangedListener, onVideoInputStatusChanged(false));

    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraInputAvailable, ECameraTarget::OptionCam1});
}

TEST_F(VideoInputStatusHandlerTest,
       Available_signal_received_after_unavailable_for_sub_camera_when_activated_main_camera)
{
    EXPECT_CALL(mMockDtcCodeProvider, getDtcCode(_)).Times(0);
    EXPECT_CALL(mMockDtcNotificationSender, sendDTCNotification(_, _)).Times(0);
    EXPECT_CALL(mMockDtcChangedListener, onVideoInputStatusChanged(true));

    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraActivated, ECameraTarget::OptionCam1});
    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraInputUnavailable, ECameraTarget::OptionCam1});

    EXPECT_CALL(mMockDtcCodeProvider, getDtcCode(_)).Times(0);
    EXPECT_CALL(mMockDtcNotificationSender, sendDTCNotification(_, _)).Times(0);
    EXPECT_CALL(mMockDtcChangedListener, onVideoInputStatusChanged(_)).Times(0);
    EXPECT_CALL(*mCameraSwitchController, getMaintenanceControl(_)).Times(0);
    EXPECT_CALL(*mCameraMaintenanceCtrl, stopStartMaintenance()).Times(0);

    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraActivated, ECameraTarget::MainCam});
    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraStopped, ECameraTarget::OptionCam1});
    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraInputAvailable, ECameraTarget::OptionCam1});

    EXPECT_CALL(mMockDtcCodeProvider, getDtcCode(FailureDetectionType::VideoInputMissing))
        .WillOnce(Return(mDtcCode));
    EXPECT_CALL(mMockDtcNotificationSender, sendDTCNotification(mDtcCode, EDTCStatus::RESTORE))
        .WillOnce(Return(true));
    EXPECT_CALL(mMockDtcChangedListener, onVideoInputStatusChanged(false));

    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraInputAvailable, ECameraTarget::MainCam});
}

TEST_F(VideoInputStatusHandlerTest, stopstartUnsuccessful_Successful)
{
    EXPECT_CALL(mMockDtcCodeProvider, getDtcCode(FailureDetectionType::VideoInputMissing))
        .WillOnce(Return(mDtcCode));
    EXPECT_CALL(mMockDtcNotificationSender, sendDTCNotification(mDtcCode, EDTCStatus::OCCUR))
        .WillOnce(Return(true));
    EXPECT_CALL(mMockDtcChangedListener, onVideoInputStatusChanged(true));

    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraActivated, ECameraTarget::MainCam});
    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraInputUnavailable, ECameraTarget::MainCam});

    EXPECT_CALL(mMockDtcCodeProvider, getDtcCode(_)).Times(0);
    EXPECT_CALL(mMockDtcNotificationSender, sendDTCNotification(_, _)).Times(0);
    EXPECT_CALL(mMockDtcChangedListener, onVideoInputStatusChanged(_)).Times(0);
    EXPECT_CALL(*mCameraSwitchController, getMaintenanceControl(ECameraTarget::MainCam))
        .Times(1)
        .WillOnce(Return(mCameraMaintenanceCtrl));
    EXPECT_CALL(*mCameraMaintenanceCtrl, stopStartMaintenance()).Times(1);

    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraInputAvailable, ECameraTarget::MainCam});

    EXPECT_CALL(mMockDtcCodeProvider, getDtcCode(_)).Times(0);
    EXPECT_CALL(mMockDtcNotificationSender, sendDTCNotification(_, _)).Times(0);
    EXPECT_CALL(mMockDtcChangedListener, onVideoInputStatusChanged(_)).Times(0);
    EXPECT_CALL(*mCameraSwitchController, getMaintenanceControl(_)).Times(0);
    EXPECT_CALL(*mCameraMaintenanceCtrl, stopStartMaintenance()).Times(0);

    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraStopStartMaintenanceIsUnsuccessful, ECameraTarget::MainCam});

    EXPECT_CALL(mMockDtcCodeProvider, getDtcCode(_)).Times(0);
    EXPECT_CALL(mMockDtcNotificationSender, sendDTCNotification(_, _)).Times(0);
    EXPECT_CALL(mMockDtcChangedListener, onVideoInputStatusChanged(_)).Times(0);
    EXPECT_CALL(*mCameraSwitchController, getMaintenanceControl(ECameraTarget::MainCam))
        .WillOnce(Return(mCameraMaintenanceCtrl));
    EXPECT_CALL(*mCameraMaintenanceCtrl, stopStartMaintenance()).Times(1);

    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraInputAvailable, ECameraTarget::MainCam});

    EXPECT_CALL(mMockDtcCodeProvider, getDtcCode(FailureDetectionType::VideoInputMissing))
        .Times(2)
        .WillRepeatedly(Return(mDtcCode));
    EXPECT_CALL(mMockDtcNotificationSender, sendDTCNotification(mDtcCode, EDTCStatus::RESTORE))
        .Times(2)
        .WillRepeatedly(Return(true));
    EXPECT_CALL(mMockDtcChangedListener, onVideoInputStatusChanged(false)).Times(2);

    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraStopStartMaintenanceIsSuccessful, ECameraTarget::MainCam});

    mVideoInputStatusHandler.onCameraEvent(
        {ECameraEvent::ECameraInputAvailable, ECameraTarget::MainCam});
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
