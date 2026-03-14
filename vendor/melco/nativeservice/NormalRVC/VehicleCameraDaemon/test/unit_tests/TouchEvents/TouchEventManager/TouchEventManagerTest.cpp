/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Camera/CameraHandler/MockICameraResolution.h"
#include "Camera/SwitchController/MockICameraResolutionProvider.h"
#include "ConfigProvider/MockIOptionCamTypeProvider.h"
#include "CpuComInteraction/MockICpuComClient.h"
#include "Renderer/MockIDisplayInfoProvider.h"

#include "TouchEvents/TouchEventManager/TouchEventManager.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using ::testing::_;
using ::testing::Mock;
using ::testing::Return;
using ::testing::SetArgReferee;

namespace {
constexpr Resolution DISPLAY_RESOLUTION_1920x1200{1920, 1200};
constexpr Resolution DISPLAY_RESOLUTION_1024x768{1024, 768};

constexpr Resolution CAMERA_RESOLUTION_1280x800{1280, 800};
constexpr Resolution CAMERA_RESOLUTION_1024x768{1024, 768};
constexpr Resolution CAMERA_RESOLUTION_640x480{640, 480};

const Point DEFAULT_TOUCH_POINT{600, 400};

const std::vector<uint8_t> DATA_DISPRES_1920x1200_CAMRES_1280x800{TCH_PSD, 0x01, 0x90, 0x01, 0x0a};
const std::vector<uint8_t> DATA_DISPRES_1024x768_CAMRES_1024x768{TCH_PSD, 0x02, 0x58, 0x01, 0x90};
const std::vector<uint8_t> DATA_DISPRES_1920x1200_CAMRES_1024x768{TCH_PSD, 0x01, 0x19, 0x01, 0x00};
const std::vector<uint8_t> DATA_DISPRES_1024x768_CAMRES_640x480{TCH_PSD, 0x01, 0x77, 0x00, 0xFA};

InternalCameraEvent DEFAULT_CAMERA_TARGET{ECameraEvent::ECameraImageShown, ECameraTarget::MainCam};
InternalCameraEvent SUB_CAMERA_TARGET{ECameraEvent::ECameraImageShown, ECameraTarget::OptionCam2};
}  // namespace

class TouchEventManagerTest : public ::testing::Test {
protected:
    TouchEventManagerTest()
        : mMockICameraResolution{std::make_shared<MockICameraResolution>()}
    {
    }

    void setExpectations(const Resolution& dispRes,
                         const Resolution& camRes,
                         const std::vector<uint8_t>& data)
    {
        EXPECT_CALL(mMockIDisplayInfoProvider, getDisplayResolution(_))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<0>(dispRes), Return(true)));

        mTouchEventManager = std::make_unique<TouchEventManager>(
            mMockCpuComClient, mMockICameraResolutionProvider, mMockIDisplayInfoProvider,
            mMockIOptionCamTypeProvider);

        std::vector<EOptionCamType> orderedOptions{EOptionCamType::OC_AUX1,
                                                   EOptionCamType::OC_TRAILER};

        EXPECT_CALL(mMockIOptionCamTypeProvider, getOrderedOptionCameras())
            .WillRepeatedly(Return(orderedOptions));

        EXPECT_CALL(mMockICameraResolutionProvider, getCameraResolution(_))
            .Times(1)
            .WillOnce(Return(mMockICameraResolution));

        EXPECT_CALL(*mMockICameraResolution, getCurrentResolution(_))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<0>(camRes), Return(true)));

        EXPECT_CALL(mMockCpuComClient, sendCommand(TOUCH_EVENT_NOTIFICATION, data))
            .WillOnce(::testing::Return(true));
    }

protected:
    MockICpuComClient mMockCpuComClient;
    MockIDisplayInfoProvider mMockIDisplayInfoProvider;
    MockICameraResolutionProvider mMockICameraResolutionProvider;
    MockIOptionCamTypeProvider mMockIOptionCamTypeProvider;
    std::shared_ptr<MockICameraResolution> mMockICameraResolution;

    std::unique_ptr<TouchEventManager> mTouchEventManager;
};

// CAM201-3-2-2
// WL only case, ERadioDisplayType::TYPE_3.
TEST_F(TouchEventManagerTest, DispRes1920x1200_CamRes1280x800)
{
    setExpectations(DISPLAY_RESOLUTION_1920x1200, CAMERA_RESOLUTION_1280x800,
                    DATA_DISPRES_1920x1200_CAMRES_1280x800);

    mTouchEventManager->onCameraEvent(DEFAULT_CAMERA_TARGET);
    mTouchEventManager->OnTouchEvent(true, DEFAULT_TOUCH_POINT);
}

// CAM201-3-2-3
// WL, MX and Promaster case, ERadioDisplayType::TYPE_2.
// HDCC, DT case, ERadioDisplayType is not supported.
TEST_F(TouchEventManagerTest, DispRes1024x768_CamRes1024x768)
{
    setExpectations(DISPLAY_RESOLUTION_1024x768, CAMERA_RESOLUTION_1024x768,
                    DATA_DISPRES_1024x768_CAMRES_1024x768);

    mTouchEventManager->onCameraEvent(DEFAULT_CAMERA_TARGET);
    mTouchEventManager->OnTouchEvent(true, DEFAULT_TOUCH_POINT);
}

// CAM201-3-2-4
// MX case, ERadioDisplayType is any.
// HDCC, DT case, ERadioDisplayType is not supported.
TEST_F(TouchEventManagerTest, DispResAny_To1024x768)
{
    setExpectations(DISPLAY_RESOLUTION_1920x1200, CAMERA_RESOLUTION_1024x768,
                    DATA_DISPRES_1920x1200_CAMRES_1024x768);

    mTouchEventManager->onCameraEvent(DEFAULT_CAMERA_TARGET);
    mTouchEventManager->OnTouchEvent(true, DEFAULT_TOUCH_POINT);
}

// CAM201-3-2-3
// HDCC/Trailer, DT/Trailer case, ERadioDisplayType is not supported
TEST_F(TouchEventManagerTest, DispRes1024x768_CamRes640x480)
{
    setExpectations(DISPLAY_RESOLUTION_1024x768, CAMERA_RESOLUTION_640x480,
                    DATA_DISPRES_1024x768_CAMRES_640x480);

    mTouchEventManager->onCameraEvent(DEFAULT_CAMERA_TARGET);
    mTouchEventManager->OnTouchEvent(true, DEFAULT_TOUCH_POINT);
}

TEST_F(TouchEventManagerTest, DispRes1024x768_CamRes640x480_SubCamera)
{
    setExpectations(DISPLAY_RESOLUTION_1024x768, CAMERA_RESOLUTION_640x480,
                    DATA_DISPRES_1024x768_CAMRES_640x480);

    mTouchEventManager->onCameraEvent(SUB_CAMERA_TARGET);
    mTouchEventManager->OnTouchEvent(true, DEFAULT_TOUCH_POINT);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
