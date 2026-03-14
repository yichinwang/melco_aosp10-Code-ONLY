/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComInteraction/CameraDisplayModeHandler.h"
#include "Camera/EventQueue/EventTypes/InternalCameraEvent.h"
#include "ConfigProvider/Config.h"
#include "CpuComInteraction/MockICameraDisplayModeNotifier.h"
#include "CpuComInteraction/MockITGWDisplayStatusProvider.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using testing::_;
using testing::Return;

class CameraDisplayModeHandlerTest : public ::testing::Test {
protected:
    MockICameraDisplayModeNotifier mMockICameraDisplayModeNotifier;
    MockITGWDisplayStatusProvider mTGWDisplayStatusProvider;
};

TEST_F(CameraDisplayModeHandlerTest, onCameraEvent_CameraStarted_FFC)
{
    CameraDisplayModeHandler mCameraDisplayModeHandler{
        CamType::CT_FFC, mMockICameraDisplayModeNotifier, mTGWDisplayStatusProvider};
    EXPECT_CALL(mTGWDisplayStatusProvider, getTGWDisplayStatus(_))
        .WillOnce(Return(ETgwCameraDispStat::DISP_SURROUND_VIEW_CAMERA));

    std::vector<uint8_t> displayStatusPayload;

    displayStatusPayload.push_back(
        static_cast<uint8_t>(ETgwCameraDispStat::DISP_SURROUND_VIEW_CAMERA));
    displayStatusPayload.push_back(static_cast<uint8_t>(ECameraDisplaySts::DEFAULT));
    displayStatusPayload.push_back(static_cast<uint8_t>(ETrailerViewReq::DEFAULT));

    EXPECT_CALL(mMockICameraDisplayModeNotifier, notifyCameraDisplayMode(displayStatusPayload))
        .Times(1)
        .WillOnce(Return(true));
    mCameraDisplayModeHandler.onCameraEvent({ECameraEvent::ECameraStarted, ECameraTarget::MainCam});
}

TEST_F(CameraDisplayModeHandlerTest, onCameraEvent_CameraStarted_SVC)
{
    CameraDisplayModeHandler mCameraDisplayModeHandler{
        CamType::CT_SVC, mMockICameraDisplayModeNotifier, mTGWDisplayStatusProvider};
    EXPECT_CALL(mTGWDisplayStatusProvider, getTGWDisplayStatus(_))
        .WillOnce(Return(ETgwCameraDispStat::DISP_SURROUND_VIEW_CAMERA));

    std::vector<uint8_t> displayStatusPayload;

    displayStatusPayload.push_back(
        static_cast<uint8_t>(ETgwCameraDispStat::DISP_SURROUND_VIEW_CAMERA));
    displayStatusPayload.push_back(static_cast<uint8_t>(ECameraDisplaySts::DEFAULT));
    displayStatusPayload.push_back(static_cast<uint8_t>(ETrailerViewReq::DEFAULT));

    EXPECT_CALL(mMockICameraDisplayModeNotifier, notifyCameraDisplayMode(displayStatusPayload))
        .Times(1)
        .WillOnce(Return(true));
    mCameraDisplayModeHandler.onCameraEvent({ECameraEvent::ECameraStarted, ECameraTarget::MainCam});
}

TEST_F(CameraDisplayModeHandlerTest, onCameraEvent_CameraStarted_SVC_DJCarline)
{
    CameraDisplayModeHandler mCameraDisplayModeHandler{
        CamType::CT_SVC, mMockICameraDisplayModeNotifier, mTGWDisplayStatusProvider};
    EXPECT_CALL(mTGWDisplayStatusProvider, getTGWDisplayStatus(_))
        .WillOnce(Return(ETgwCameraDispStat::DISP_SURROUND_VIEW_CAMERA));

    std::vector<uint8_t> displayStatusPayload;

    displayStatusPayload.push_back(
        static_cast<uint8_t>(ETgwCameraDispStat::DISP_SURROUND_VIEW_CAMERA));
    displayStatusPayload.push_back(static_cast<uint8_t>(ECameraDisplaySts::DEFAULT));
    displayStatusPayload.push_back(static_cast<uint8_t>(ETrailerViewReq::DEFAULT));

    EXPECT_CALL(mMockICameraDisplayModeNotifier, notifyCameraDisplayMode(displayStatusPayload))
        .Times(1)
        .WillOnce(Return(true));
    mCameraDisplayModeHandler.onCameraEvent({ECameraEvent::ECameraStarted, ECameraTarget::MainCam});
}

TEST_F(CameraDisplayModeHandlerTest, onCameraEvent_CameraStarted_DRVC)
{
    CameraDisplayModeHandler mCameraDisplayModeHandler{
        CamType::CT_DRVC, mMockICameraDisplayModeNotifier, mTGWDisplayStatusProvider};
    EXPECT_CALL(mTGWDisplayStatusProvider, getTGWDisplayStatus(_))
        .WillOnce(Return(ETgwCameraDispStat::DISP_DIGITAL_RVC_CAMERA));

    std::vector<uint8_t> displayStatusPayload;

    displayStatusPayload.push_back(
        static_cast<uint8_t>(ETgwCameraDispStat::DISP_DIGITAL_RVC_CAMERA));
    displayStatusPayload.push_back(static_cast<uint8_t>(ECameraDisplaySts::DEFAULT));
    displayStatusPayload.push_back(static_cast<uint8_t>(ETrailerViewReq::DEFAULT));

    EXPECT_CALL(mMockICameraDisplayModeNotifier, notifyCameraDisplayMode(displayStatusPayload))
        .Times(1)
        .WillOnce(Return(true));
    mCameraDisplayModeHandler.onCameraEvent({ECameraEvent::ECameraStarted, ECameraTarget::MainCam});
}

TEST_F(CameraDisplayModeHandlerTest, onCameraEvent_CameraStarted_ARVC)
{
    CameraDisplayModeHandler mCameraDisplayModeHandler{
        CamType::CT_ARVC, mMockICameraDisplayModeNotifier, mTGWDisplayStatusProvider};
    EXPECT_CALL(mTGWDisplayStatusProvider, getTGWDisplayStatus(_))
        .WillOnce(Return(ETgwCameraDispStat::DISP_ANALOG_RVC_CAMERA));

    std::vector<uint8_t> displayStatusPayload;

    displayStatusPayload.push_back(
        static_cast<uint8_t>(ETgwCameraDispStat::DISP_ANALOG_RVC_CAMERA));
    displayStatusPayload.push_back(static_cast<uint8_t>(ECameraDisplaySts::DEFAULT));
    displayStatusPayload.push_back(static_cast<uint8_t>(ETrailerViewReq::DEFAULT));

    EXPECT_CALL(mMockICameraDisplayModeNotifier, notifyCameraDisplayMode(displayStatusPayload))
        .Times(1)
        .WillOnce(Return(true));
    mCameraDisplayModeHandler.onCameraEvent({ECameraEvent::ECameraStarted, ECameraTarget::MainCam});
}

TEST_F(CameraDisplayModeHandlerTest, onCameraEvent_CameraStopped)
{
    CameraDisplayModeHandler mCameraDisplayModeHandler{
        CamType::CT_DRVC, mMockICameraDisplayModeNotifier, mTGWDisplayStatusProvider};
    std::vector<uint8_t> displayStatusPayload;

    EXPECT_CALL(mMockICameraDisplayModeNotifier, notifyCameraDisplayMode(_))
        .WillRepeatedly(Return(true));
    EXPECT_CALL(mTGWDisplayStatusProvider, getTGWDisplayStatus(_))
        .WillRepeatedly(Return(ETgwCameraDispStat::DISP_DIGITAL_RVC_CAMERA));

    testing::Mock::VerifyAndClearExpectations(&mMockICameraDisplayModeNotifier);

    displayStatusPayload.push_back(static_cast<uint8_t>(ETgwCameraDispStat::DISP_NON_CAMERA));
    displayStatusPayload.push_back(static_cast<uint8_t>(ECameraDisplaySts::DEFAULT));
    displayStatusPayload.push_back(static_cast<uint8_t>(ETrailerViewReq::DEFAULT));

    EXPECT_CALL(mMockICameraDisplayModeNotifier, notifyCameraDisplayMode(displayStatusPayload))
        .Times(1)
        .WillOnce(Return(true));
    mCameraDisplayModeHandler.onCameraEvent({ECameraEvent::ECameraStopped, ECameraTarget::MainCam});
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
