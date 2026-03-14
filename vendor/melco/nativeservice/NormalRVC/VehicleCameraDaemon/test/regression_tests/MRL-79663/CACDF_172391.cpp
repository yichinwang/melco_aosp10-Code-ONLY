/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Base/MockIChecker.h"
#include "Camera/CameraHandler/MockIBufferProvider.h"
#include "EngineeringMode/DisplayControl/DisplayControl.h"
#include "EngineeringMode/EMConfiguration/EMDisplayControl.h"
#include "NativeWindow/NativeWindowMockHolder.h"
#include "QualitySettings/MockIQualitySettings.h"
#include "Renderer/CameraRenderer.h"
#include "Renderer/CroppingHandler/MockIInitialCrop.h"
#include "Renderer/MockIDisplayInfoProvider.h"
#include "Renderer/MockIScalingSettings.h"
#include "Renderer/MockISurfaceHolder.h"
#include "Renderer/MockISurfaceHolderProvider.h"

#include <gtest/gtest.h>

using namespace ::testing;

namespace {
const uint32_t mWidth{0};
const uint32_t mHeight{0};

const uint32_t WIDTH{1024};
const uint32_t HEIGHT{768};

const Resolution DISPLAY_RESOLUTION_1024x768{1024, 768};

const int32_t MIN_UNDEQUEUED_BUFFERS{1};

private_handle_t PRIVATE_HANDLE{42};
ANativeWindowBuffer ANATIVE_WINDOW_BUFFER{reinterpret_cast<native_handle_t*>(&PRIVATE_HANDLE)};

const int32_t NO_CROP_OFFSET{0};
const int32_t NO_CROP_DOWN{0};
const int32_t NO_CROP_DIVISION_RATIO{1};

const uint32_t leftCrop{639};
const uint32_t rightCrop{4};
const uint32_t noCrop{0};
}  // namespace

namespace com::mitsubishielectric::ahu::normalrvc {

class CACDF_172391 {
protected:
    MockIDisplayInfoProvider mDisplayInfoProvider;
    MockIChecker<ECameraTarget> mAnalogueCameraChecker;
    MockIInitialCrop mInitialCrop;
    MockIBufferProvider mBufferProvider;
    NativeWindowMockHolder mNativeWindow;
    sp<Surface> mSurface;

    std::shared_ptr<MockISurfaceHolder> mSurfaceHolder{new MockISurfaceHolder};

    std::shared_ptr<CameraRenderer> mCameraRenderer;

    MockIQualitySettings mMockIQualitySettings;
    std::shared_ptr<MockIScalingSettings> mMockIScalingSettings{
        std::make_shared<MockIScalingSettings>()};

    std::shared_ptr<DisplayControl> mDisplayControl;

public:
    CACDF_172391() {}

    void setUpSequence()
    {
        setUpExpectations();

        mCameraRenderer = std::make_shared<CameraRenderer>(
            ECameraTarget::MainCam, mDisplayInfoProvider, mAnalogueCameraChecker, mInitialCrop,
            mSurfaceHolder, EOptionCamType::OC_TRAILER);

        mDisplayControl = std::make_shared<DisplayControl>(mCameraRenderer, mMockIQualitySettings,
                                                           mMockIScalingSettings);

        int qErr;
        EXPECT_TRUE(mCameraRenderer->connectToBufferProvider(&mBufferProvider, qErr));

        auto mEMDisplayControl = std::make_shared<EMDisplayControl>(mWidth, mHeight);

        EXPECT_TRUE(mDisplayControl->setDisplayControl(mEMDisplayControl));  // set display control

        EXPECT_EQ(mDisplayControl->setRight(rightCrop),
                  android::binder::Status::ok());  // change cropping manually

        EXPECT_TRUE(mEMDisplayControl->setRight(noCrop));  // change display control for reset

        EXPECT_TRUE(mEMDisplayControl->setLeft(leftCrop));

        EXPECT_TRUE(
            mDisplayControl->setDisplayControl(mEMDisplayControl));  // reset  display control

        int _aidl_return;
        EXPECT_TRUE(mCameraRenderer->getLeft(_aidl_return));  // check if cropping was reseted
        EXPECT_EQ(_aidl_return, static_cast<const int>(leftCrop));
    }

    void setUpExpectations()
    {
        EXPECT_CALL(mDisplayInfoProvider, getDisplayResolution(_))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<0>(DISPLAY_RESOLUTION_1024x768), Return(true)));

        EXPECT_CALL(mMockIQualitySettings, setBrightness(_)).Times(2).WillRepeatedly(Return(true));
        EXPECT_CALL(mMockIQualitySettings, getDisplayQualitySettings(_, _, _))
            .Times(2)
            .WillRepeatedly(Return(true));
        EXPECT_CALL(mMockIQualitySettings, setDisplayQualitySettings(_, _, _))
            .Times(2)
            .WillRepeatedly(Return(true));
        EXPECT_CALL(*mMockIScalingSettings, setAppear(_)).Times(2).WillRepeatedly(Return(true));
        EXPECT_CALL(*mMockIScalingSettings, setScaling(_)).Times(2).WillRepeatedly(Return(true));

        EXPECT_CALL(*mSurfaceHolder, operatorBool()).WillRepeatedly(Return(true));

        mSurface = new Surface{};
        EXPECT_CALL(*mSurfaceHolder, getSurface()).WillRepeatedly(Return(mSurface));

        EXPECT_CALL(*mSurfaceHolder, setPosition(_, _))
            .WillRepeatedly(Return(android::OK))
            .RetiresOnSaturation();

        EXPECT_CALL(*mSurfaceHolder, setSize(_, _)).WillRepeatedly(Return(android::OK));

        EXPECT_CALL(mBufferProvider, getBufferWidth()).WillRepeatedly(Return(WIDTH));
        EXPECT_CALL(mBufferProvider, getBufferHeight()).WillRepeatedly(Return(HEIGHT));
        EXPECT_CALL(mInitialCrop, getInitialCrop())
            .WillRepeatedly(Return(CropType{NO_CROP_OFFSET, NO_CROP_DOWN, NO_CROP_DIVISION_RATIO}));

        EXPECT_CALL(mBufferProvider, submitBuffers(_)).WillOnce(Return(true));

        EXPECT_CALL(*mSurface, query(mSurface.get(), _, _))
            .WillOnce(DoAll(SetArgPointee<2>(MIN_UNDEQUEUED_BUFFERS), Return(OK)));

        EXPECT_CALL(mNativeWindow.getNativeWindowMock(),
                    native_window_set_buffer_count(mSurface.get(), MAX_BUFFERS))
            .WillRepeatedly(Return(OK))
            .RetiresOnSaturation();

        EXPECT_CALL(mNativeWindow.getNativeWindowMock(),
                    native_window_set_buffers_dimensions(mSurface.get(), WIDTH, HEIGHT))
            .WillOnce(Return(OK))
            .RetiresOnSaturation();

        EXPECT_CALL(mNativeWindow.getNativeWindowMock(),
                    native_window_set_scaling_mode(mSurface.get(), 1))
            .WillOnce(Return(OK))
            .RetiresOnSaturation();

        EXPECT_CALL(mNativeWindow.getNativeWindowMock(),
                    native_window_api_connect(mSurface.get(), NATIVE_WINDOW_API_CAMERA))
            .WillOnce(Return(OK))
            .RetiresOnSaturation();

        EXPECT_CALL(*mSurface, queueBuffer(mSurface.get(), &ANATIVE_WINDOW_BUFFER, NO_FENCE))
            .WillRepeatedly(Return(OK));

        EXPECT_CALL(*mSurface, dequeueBuffer(mSurface.get(), _, _))
            .WillRepeatedly(DoAll(SetArgPointee<1>(&ANATIVE_WINDOW_BUFFER),
                                  SetArgPointee<2>(NO_FENCE), Return(OK)));
    }
};

TEST(CACDF_172391, test)
{
    CACDF_172391 test;
    test.setUpSequence();
}

}  // namespace com::mitsubishielectric::ahu::normalrvc
