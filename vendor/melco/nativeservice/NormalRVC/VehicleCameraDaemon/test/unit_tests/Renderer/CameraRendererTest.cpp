/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "Renderer/CameraRenderer.h"

#include <com/mitsubishielectric/ahu/normalrvc/IEMDisplayControl.h>

#include "Base/MockIChecker.h"
#include "Camera/CameraHandler/MockIBufferProvider.h"
#include "NativeWindow/NativeWindowMockHolder.h"
#include "Renderer/CroppingHandler/MockIInitialCrop.h"
#include "Renderer/MockIDisplayInfoProvider.h"
#include "Renderer/MockISurfaceHolder.h"
#include "Renderer/MockISurfaceHolderProvider.h"

#include <gui/SurfaceControl.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using testing::_;
using testing::DefaultValue;
using testing::DoAll;
using testing::Return;
using testing::SetArgPointee;
using testing::SetArgReferee;

using namespace android;

const int32_t MIN_UNDEQUEUED_BUFFERS{1};

const int32_t NO_CROP_OFFSET{0};
const int32_t NO_CROP_DOWN{0};
const int32_t NO_CROP_DIVISION_RATIO{1};
const int32_t DEINTERLACE_OFFSET{24};
const int32_t DEINTERLACE_DOWN{3};
const int32_t DEINTERLACE_DIVISION_RATIO{1};

class CameraRendererTest : public testing::Test {
protected:
    MockIBufferProvider mBufferProvider;
    MockIDisplayInfoProvider mDisplayInfoProvider;
    MockIChecker<ECameraTarget> mAnalogueCameraChecker;
    MockIInitialCrop mInitialCrop;

    std::shared_ptr<MockISurfaceHolder> mSurfaceHolder{new MockISurfaceHolder};

    ANativeWindowBuffer* mWindowBuf;
    NativeWindowMockHolder mNativeWindow;
    sp<Surface> mSurface;

    qcarcam_field_t mFieldType = QCARCAM_FIELD_ODD;
    void SetUp() override
    {
        ASSERT_TRUE(mSurfaceHolder);
        mWindowBuf = new ANativeWindowBuffer{.handle = new native_handle_t{}};
        ASSERT_TRUE(mWindowBuf);

        sp<SurfaceControl> surfaceControl{new android::SurfaceControl{}};
        DefaultValue<sp<SurfaceControl>>::Set(surfaceControl);
        mSurface = new Surface{};

        ASSERT_TRUE(mSurface);
    }

    void TearDown() override
    {
        delete mWindowBuf;
        DefaultValue<android::sp<android::SurfaceControl>>::Clear();
    }

    void expectDisplayResolution(Resolution& displayResolution)
    {
        EXPECT_CALL(mDisplayInfoProvider, getDisplayResolution(_))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<0>(displayResolution), Return(true)));
    }

    void expectBufferSize(const unsigned width, const unsigned height)
    {
        EXPECT_CALL(*mSurface, query(mSurface.get(), _, _))
            .WillOnce(DoAll(SetArgPointee<2>(MIN_UNDEQUEUED_BUFFERS), Return(OK)));

        EXPECT_CALL(mNativeWindow.getNativeWindowMock(),
                    native_window_set_buffer_count(mSurface.get(), MAX_BUFFERS))
            .WillOnce(Return(OK))
            .RetiresOnSaturation();

        EXPECT_CALL(mNativeWindow.getNativeWindowMock(),
                    native_window_set_buffers_dimensions(mSurface.get(), 720u, 507u))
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

        EXPECT_CALL(*mSurface, queueBuffer(mSurface.get(), mWindowBuf, NO_FENCE))
            .WillRepeatedly(Return(OK));

        EXPECT_CALL(*mSurface, dequeueBuffer(mSurface.get(), _, _))
            .WillRepeatedly(
                DoAll(SetArgPointee<1>(mWindowBuf), SetArgPointee<2>(NO_FENCE), Return(OK)));

        EXPECT_CALL(*mSurface, cancelBuffer(mSurface.get(), _, _)).WillRepeatedly(Return(OK));

        EXPECT_CALL(mBufferProvider, submitBuffers(_)).WillOnce(Return(true));

        EXPECT_CALL(mBufferProvider, getBufferWidth()).WillRepeatedly(Return(width));
        EXPECT_CALL(mBufferProvider, getBufferHeight()).WillRepeatedly(Return(height));
    }

    void surfaceExpectations()
    {
        EXPECT_CALL(*mSurfaceHolder, isSurfaceVisible()).WillRepeatedly(Return(true));
        EXPECT_CALL(*mSurfaceHolder, hideSurface()).WillRepeatedly(Return(true));
        EXPECT_CALL(*mSurfaceHolder, showSurface()).WillRepeatedly(Return(true));
        EXPECT_CALL(*mSurfaceHolder, operatorBool()).WillRepeatedly(Return(true));
        EXPECT_CALL(*mSurfaceHolder, getSurface()).WillRepeatedly(Return(mSurface));
    }
    testing::Matcher<android_native_rect_t> IsCrop(const android_native_rect_t& cropRect)
    {
        return testing::AllOf(testing::Field(&android_native_rect_t::left, cropRect.left),
                              testing::Field(&android_native_rect_t::top, cropRect.top),
                              testing::Field(&android_native_rect_t::right, cropRect.right),
                              testing::Field(&android_native_rect_t::bottom, cropRect.bottom));
    }
};

TEST_F(CameraRendererTest, simplest_buffer_process_test)
{
    EXPECT_CALL(mDisplayInfoProvider, getDisplayResolution(_)).Times(1).WillOnce(Return(true));
    CameraRenderer mCameraRenderer{ECameraTarget::MainCam, mDisplayInfoProvider,
                                   mAnalogueCameraChecker, mInitialCrop,
                                   mSurfaceHolder,         EOptionCamType::OC_TRAILER};

    surfaceExpectations();

    EXPECT_CALL(mBufferProvider, getBufferWidth()).WillRepeatedly(Return(1000u));
    EXPECT_CALL(mBufferProvider, getBufferHeight()).WillRepeatedly(Return(1000u));
    EXPECT_CALL(mInitialCrop, getInitialCrop()).WillRepeatedly(Return(CropType{1, 1, 1}));

    EXPECT_CALL(*mSurface, dequeueBuffer(mSurface.get(), _, _))
        .WillRepeatedly(DoAll(SetArgPointee<1>(mWindowBuf), SetArgPointee<2>(0), Return(0)));
    EXPECT_CALL(mBufferProvider, submitBuffers(_)).WillOnce(Return(true));
    int qErr;
    mCameraRenderer.connectToBufferProvider(&mBufferProvider, qErr);
    mCameraRenderer.processBuffer(0, mFieldType, qErr);
}

TEST_F(CameraRendererTest, analog_camera_crop_default_upscaling_LessDisplay)
{
    const int cameraWith = 720;
    const int cameraHeight = 507;

    const int cameraExpectedWith = 1024;
    const int cameraExpectedHeight = 768;

    android_native_rect_t expectedCropRect = {.left = 0, .top = 24, .right = 720, .bottom = 504};
    Resolution displayResolution = {.width = 1024, .height = 768};

    expectDisplayResolution(displayResolution);

    CameraRenderer mCameraRenderer{ECameraTarget::MainCam, mDisplayInfoProvider,
                                   mAnalogueCameraChecker, mInitialCrop,
                                   mSurfaceHolder,         EOptionCamType::OC_TRAILER};

    surfaceExpectations();
    expectBufferSize(cameraWith, cameraHeight);

    EXPECT_CALL(mInitialCrop, getInitialCrop())
        .WillRepeatedly(
            Return(CropType{DEINTERLACE_OFFSET, DEINTERLACE_DOWN, DEINTERLACE_DIVISION_RATIO}));

    EXPECT_CALL(mNativeWindow.getNativeWindowMock(),
                native_window_set_crop(mSurface.get(), Pointee(IsCrop(expectedCropRect))))
        .WillRepeatedly(Return(OK));

    EXPECT_CALL(mBufferProvider, getBufferInputDesc())
        .WillRepeatedly(Return(QCARCAM_INPUT_TYPE_ANALOG_MEDIA));

    EXPECT_CALL(mAnalogueCameraChecker, compare(ECameraTarget::MainCam))
        .Times(3)
        .WillRepeatedly(Return(true));

    int qErr;
    mCameraRenderer.connectToBufferProvider(&mBufferProvider, qErr);
    mCameraRenderer.processBuffer(0, mFieldType, qErr);

    EXPECT_CALL(*mSurfaceHolder, setSize(cameraExpectedWith, cameraExpectedHeight))
        .WillOnce(Return(android::OK));
    EXPECT_CALL(*mSurfaceHolder, setPosition(0, 0)).WillRepeatedly(Return(android::OK));

    mCameraRenderer.setAppear(IEMDisplayControl::APPEAR_DEFAULT);
}

TEST_F(CameraRendererTest, analog_camera_crop_default_default_LessDisplay)
{
    const int cameraWith = 720;
    const int cameraHeight = 507;

    const int cameraExpectedWith = 720;
    const int cameraExpectedHeight = 480;

    android_native_rect_t expectedCropRect = {.left = 0, .top = 24, .right = 720, .bottom = 504};
    Resolution displayResolution = {.width = 1024, .height = 768};

    expectDisplayResolution(displayResolution);

    CameraRenderer mCameraRenderer{ECameraTarget::MainCam, mDisplayInfoProvider,
                                   mAnalogueCameraChecker, mInitialCrop,
                                   mSurfaceHolder,         EOptionCamType::OC_TRAILER};

    surfaceExpectations();
    expectBufferSize(cameraWith, cameraHeight);

    EXPECT_CALL(mInitialCrop, getInitialCrop())
        .WillRepeatedly(
            Return(CropType{DEINTERLACE_OFFSET, DEINTERLACE_DOWN, DEINTERLACE_DIVISION_RATIO}));

    EXPECT_CALL(mNativeWindow.getNativeWindowMock(),
                native_window_set_crop(mSurface.get(), Pointee(IsCrop(expectedCropRect))))
        .WillRepeatedly(Return(OK));

    EXPECT_CALL(mBufferProvider, getBufferInputDesc())
        .WillRepeatedly(Return(QCARCAM_INPUT_TYPE_ANALOG_MEDIA));

    EXPECT_CALL(*mSurfaceHolder, setPosition(_, _)).WillRepeatedly(Return(android::OK));

    int qErr;
    mCameraRenderer.connectToBufferProvider(&mBufferProvider, qErr);
    mCameraRenderer.processBuffer(0, mFieldType, qErr);

    EXPECT_CALL(*mSurfaceHolder, setSize(cameraExpectedWith, cameraExpectedHeight))
        .WillRepeatedly(Return(android::OK));
    EXPECT_CALL(*mSurfaceHolder, setPosition(152, 143)).WillRepeatedly(Return(android::OK));

    mCameraRenderer.setScaling(IEMDisplayControl::SCALING_DEFAULT);
    mCameraRenderer.setAppear(IEMDisplayControl::APPEAR_DEFAULT);
}

TEST_F(CameraRendererTest, digital_camera_crop_default_upscaling_LessDisplay)
{
    const int cameraWith = 720;
    const int cameraHeight = 507;

    const int cameraExpectedWith = 1024;
    const int cameraExpectedHeight = 721;

    android_native_rect_t expectedCropRect = {.left = 0, .top = 0, .right = 720, .bottom = 507};
    Resolution displayResolution = {.width = 1024, .height = 768};
    expectDisplayResolution(displayResolution);

    CameraRenderer mCameraRenderer{ECameraTarget::MainCam, mDisplayInfoProvider,
                                   mAnalogueCameraChecker, mInitialCrop,
                                   mSurfaceHolder,         EOptionCamType::OC_TRAILER};

    surfaceExpectations();
    // camera size
    expectBufferSize(cameraWith, cameraHeight);

    EXPECT_CALL(mInitialCrop, getInitialCrop())
        .WillRepeatedly(Return(CropType{NO_CROP_OFFSET, NO_CROP_DOWN, NO_CROP_DIVISION_RATIO}));

    EXPECT_CALL(mNativeWindow.getNativeWindowMock(),
                native_window_set_crop(mSurface.get(), Pointee(IsCrop(expectedCropRect))))
        .WillRepeatedly(Return(OK));

    EXPECT_CALL(mBufferProvider, getBufferInputDesc())
        .WillRepeatedly(Return(QCARCAM_INPUT_TYPE_ANALOG_MEDIA));

    EXPECT_CALL(mAnalogueCameraChecker, compare(ECameraTarget::MainCam))
        .Times(3)
        .WillRepeatedly(Return(false));

    EXPECT_CALL(*mSurfaceHolder, setPosition(_, _)).WillRepeatedly(Return(android::OK));

    int qErr;
    mCameraRenderer.connectToBufferProvider(&mBufferProvider, qErr);
    mCameraRenderer.processBuffer(0, mFieldType, qErr);

    EXPECT_CALL(*mSurfaceHolder, setSize(cameraExpectedWith, cameraExpectedHeight))
        .WillOnce(Return(android::OK));
    EXPECT_CALL(*mSurfaceHolder, setPosition(0, 23)).WillRepeatedly(Return(android::OK));

    mCameraRenderer.setAppear(IEMDisplayControl::APPEAR_DEFAULT);
}
}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
