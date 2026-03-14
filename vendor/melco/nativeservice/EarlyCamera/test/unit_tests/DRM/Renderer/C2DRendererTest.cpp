/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <drm_fourcc.h>
#include <gtest/gtest.h>

#include "C2D2/C2D2FunctionMockHolder.h"

#include "DRM/Renderer/c2d/C2DRenderer.h"
#include "DRM/helpers/ColorFormats/DRMColorFormatInfo.h"

using ::testing::_;
using ::testing::Return;
using ::testing::SetArgPointee;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

const Resolution16_t CAMERA_RESOLUTION(1024, 768);
const size_t NBUFFERS = 5;

class C2DRendererTest : public ::testing::Test {
protected:
    C2D2FunctionMockHolder mC2D2MockHolder;

    std::vector<IonBufferMemObject> mDummyCameraBuffers;
    std::vector<IonBufferDRMObject> mDummyDisplayBuffers;

    uint32 mDummyNumber = 100;
    uint32* mDummyPointer = &mDummyNumber;

    DRMColorFormatInfo mDRMColorFormat{DRM_FORMAT_ABGR8888};
    QCarCamColorFormatInfo mQCarCamColorFormat{QCARCAM_FMT_UYVY_8};

    void fillTestCameraBuffers()
    {
        for (size_t i = 0; i < NBUFFERS; i++) {
            mDummyCameraBuffers.push_back(IonBufferMemObject(
                i, i + 1, nullptr, mQCarCamColorFormat.copy(), CAMERA_RESOLUTION));
        }
    }

    void fillTestDisplayBuffers()
    {
        for (size_t i = 0; i < NBUFFERS; i++) {
            mDummyDisplayBuffers.push_back(IonBufferDRMObject(
                i, i + 1, nullptr, mDRMColorFormat.copy(), CAMERA_RESOLUTION, 0, i + 1));
        }
    }
};

TEST_F(C2DRendererTest, initCameraContext_success)
{
    fillTestCameraBuffers();

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDriverInit)
        .WillOnce(Return(C2D_STATUS_OK));

    for (auto& buffer : mDummyCameraBuffers) {
        EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(),
                    c2dMapAddr(buffer.getIonMapFD(), buffer.getMappedPointer(), _, _, _, _))
            .WillOnce(DoAll(SetArgPointee<5>(mDummyPointer), Return(C2D_STATUS_OK)));
    }

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dCreateSurface(_, _, _, _))
        .WillRepeatedly(DoAll(SetArgPointee<0>(mDummyNumber), Return(C2D_STATUS_OK)));

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDestroySurface(mDummyNumber))
        .Times(NBUFFERS);

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dUnMapAddr(mDummyPointer)).Times(NBUFFERS);

    std::unique_ptr<C2DRenderer> mRenderer = std::make_unique<C2DRenderer>();
    EXPECT_TRUE(mRenderer->initDriver());
    EXPECT_TRUE(mRenderer->initCameraContext(mDummyCameraBuffers, QCARCAM_FMT_UYVY_8,
                                             ClippingRect(0, 0, 0, 0), ClippingRect(0, 0, 0, 0),
                                             EResizeMode::KeepAspectRatio));

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDriverDeInit)
        .WillOnce(Return(C2D_STATUS_OK));

    mRenderer->deinit();
}

TEST_F(C2DRendererTest, initCameraContext_failureSufrace)
{
    fillTestCameraBuffers();

    EXPECT_EQ(mDummyCameraBuffers.size(), NBUFFERS);

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDriverInit)
        .WillOnce(Return(C2D_STATUS_OK));

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(),
                c2dMapAddr(mDummyCameraBuffers[0].getIonMapFD(),
                           mDummyCameraBuffers[0].getMappedPointer(), _, _, _, _))
        .WillOnce(DoAll(SetArgPointee<5>(mDummyPointer), Return(C2D_STATUS_OK)));

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dCreateSurface(_, _, _, _))
        .WillRepeatedly(DoAll(SetArgPointee<0>(mDummyNumber), Return(C2D_STATUS_NOT_SUPPORTED)));

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDestroySurface(_)).Times(0);

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dUnMapAddr(mDummyPointer)).Times(1);

    std::unique_ptr<C2DRenderer> mRenderer = std::make_unique<C2DRenderer>();
    EXPECT_TRUE(mRenderer->initDriver());
    EXPECT_FALSE(mRenderer->initCameraContext(mDummyCameraBuffers, QCARCAM_FMT_UYVY_8,
                                              ClippingRect(0, 0, 0, 0), ClippingRect(0, 0, 0, 0),
                                              EResizeMode::KeepAspectRatio));

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDriverDeInit)
        .WillOnce(Return(C2D_STATUS_OK));

    mRenderer->deinit();
}

TEST_F(C2DRendererTest, initCameraContext_failureMap)
{
    fillTestCameraBuffers();

    EXPECT_EQ(mDummyCameraBuffers.size(), NBUFFERS);

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDriverInit)
        .WillOnce(Return(C2D_STATUS_OK));

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dMapAddr(_, _, _, _, _, _))
        .WillOnce(Return(C2D_STATUS_NOT_SUPPORTED));

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dCreateSurface(_, _, _, _)).Times(0);

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDestroySurface(_)).Times(0);

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dUnMapAddr(mDummyPointer)).Times(0);

    std::unique_ptr<C2DRenderer> mRenderer = std::make_unique<C2DRenderer>();
    EXPECT_TRUE(mRenderer->initDriver());
    EXPECT_FALSE(mRenderer->initCameraContext(mDummyCameraBuffers, QCARCAM_FMT_UYVY_8,
                                              ClippingRect(0, 0, 0, 0), ClippingRect(0, 0, 0, 0),
                                              EResizeMode::KeepAspectRatio));

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDriverDeInit)
        .WillOnce(Return(C2D_STATUS_OK));

    mRenderer->deinit();
}

TEST_F(C2DRendererTest, initDisplayContext_success)
{
    fillTestDisplayBuffers();

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDriverInit)
        .WillOnce(Return(C2D_STATUS_OK));

    for (auto& buffer : mDummyDisplayBuffers) {
        EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(),
                    c2dMapAddr(buffer.getIonMapFD(), buffer.getMappedPointer(), _, _, _, _))
            .WillOnce(DoAll(SetArgPointee<5>(mDummyPointer), Return(C2D_STATUS_OK)));
    }

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dCreateSurface(_, _, _, _))
        .WillRepeatedly(DoAll(SetArgPointee<0>(mDummyNumber), Return(C2D_STATUS_OK)));

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDestroySurface(mDummyNumber))
        .Times(NBUFFERS);

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dUnMapAddr(mDummyPointer)).Times(NBUFFERS);

    std::unique_ptr<C2DRenderer> mRenderer = std::make_unique<C2DRenderer>();
    EXPECT_TRUE(mRenderer->initDriver());
    EXPECT_TRUE(mRenderer->initDisplayContext(mDummyDisplayBuffers, DRM_FORMAT_ARGB8888));

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDriverDeInit)
        .WillOnce(Return(C2D_STATUS_OK));

    mRenderer->deinit();
}

TEST_F(C2DRendererTest, initDisplayContext_failureSufrace)
{
    fillTestDisplayBuffers();

    EXPECT_EQ(mDummyDisplayBuffers.size(), NBUFFERS);

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDriverInit)
        .WillOnce(Return(C2D_STATUS_OK));

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(),
                c2dMapAddr(mDummyDisplayBuffers[0].getIonMapFD(),
                           mDummyDisplayBuffers[0].getMappedPointer(), _, _, _, _))
        .WillOnce(DoAll(SetArgPointee<5>(mDummyPointer), Return(C2D_STATUS_OK)));

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dCreateSurface(_, _, _, _))
        .WillRepeatedly(DoAll(SetArgPointee<0>(mDummyNumber), Return(C2D_STATUS_NOT_SUPPORTED)));

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDestroySurface(_)).Times(0);

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dUnMapAddr(mDummyPointer)).Times(1);

    std::unique_ptr<C2DRenderer> mRenderer = std::make_unique<C2DRenderer>();
    EXPECT_TRUE(mRenderer->initDriver());
    EXPECT_FALSE(mRenderer->initDisplayContext(mDummyDisplayBuffers, DRM_FORMAT_ARGB8888));

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDriverDeInit)
        .WillOnce(Return(C2D_STATUS_OK));

    mRenderer->deinit();
}

TEST_F(C2DRendererTest, initDisplayContext_failureMap)
{
    fillTestDisplayBuffers();

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDriverInit)
        .WillOnce(Return(C2D_STATUS_OK));

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dMapAddr(_, _, _, _, _, _))
        .WillOnce(Return(C2D_STATUS_NOT_SUPPORTED));

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dCreateSurface(_, _, _, _)).Times(0);

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDestroySurface(_)).Times(0);

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dUnMapAddr(_)).Times(0);

    std::unique_ptr<C2DRenderer> mRenderer = std::make_unique<C2DRenderer>();
    EXPECT_TRUE(mRenderer->initDriver());
    EXPECT_FALSE(mRenderer->initDisplayContext(mDummyDisplayBuffers, DRM_FORMAT_ARGB8888));

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDriverDeInit)
        .WillOnce(Return(C2D_STATUS_OK));

    mRenderer->deinit();
}

TEST_F(C2DRendererTest, draw_success)
{
    fillTestCameraBuffers();
    fillTestDisplayBuffers();

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDriverInit)
        .WillOnce(Return(C2D_STATUS_OK));

    ASSERT_EQ(mDummyCameraBuffers.size(), NBUFFERS);
    ASSERT_EQ(mDummyDisplayBuffers.size(), NBUFFERS);

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dMapAddr(_, _, _, _, _, _))
        .WillRepeatedly(DoAll(SetArgPointee<5>(mDummyPointer), Return(C2D_STATUS_OK)));

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dCreateSurface(_, _, _, _))
        .WillRepeatedly(DoAll(SetArgPointee<0>(mDummyNumber), Return(C2D_STATUS_OK)));

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDestroySurface(mDummyNumber))
        .Times(NBUFFERS * 2);

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dUnMapAddr(mDummyPointer))
        .Times(NBUFFERS * 2);

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDriverDeInit)
        .WillOnce(Return(C2D_STATUS_OK));

    std::unique_ptr<C2DRenderer> mRenderer = std::make_unique<C2DRenderer>();

    EXPECT_TRUE(mRenderer->initDriver());

    EXPECT_TRUE(mRenderer->initDisplayContext(mDummyDisplayBuffers, DRM_FORMAT_ARGB8888));
    EXPECT_TRUE(mRenderer->initCameraContext(mDummyCameraBuffers, QCARCAM_FMT_UYVY_8,
                                             ClippingRect(0, 0, 0, 0), ClippingRect(0, 0, 0, 0),
                                             EResizeMode::KeepAspectRatio));

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dUpdateSurface(mDummyNumber, _, _, _))
        .Times(NBUFFERS);

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDraw(mDummyNumber, _, _, _, _, _, 1))
        .Times(NBUFFERS);

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dFlush(mDummyNumber, _))
        .WillRepeatedly(Return(C2D_STATUS_OK));

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dWaitTimestamp(_)).Times(NBUFFERS);

    for (size_t i = 0; i < NBUFFERS; i++) {
        EXPECT_TRUE(mRenderer->drawBuffer(mDummyCameraBuffers[i], mDummyDisplayBuffers[i]));
    }
}

TEST_F(C2DRendererTest, draw_failure)
{
    fillTestCameraBuffers();
    fillTestDisplayBuffers();

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDriverInit)
        .WillOnce(Return(C2D_STATUS_OK));

    ASSERT_EQ(mDummyCameraBuffers.size(), NBUFFERS);
    ASSERT_EQ(mDummyDisplayBuffers.size(), NBUFFERS);

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dMapAddr(_, _, _, _, _, _))
        .WillRepeatedly(DoAll(SetArgPointee<5>(mDummyPointer), Return(C2D_STATUS_OK)));

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dCreateSurface(_, _, _, _))
        .WillRepeatedly(DoAll(SetArgPointee<0>(mDummyNumber), Return(C2D_STATUS_OK)));

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDestroySurface(mDummyNumber))
        .Times(NBUFFERS * 2);

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dUnMapAddr(mDummyPointer))
        .Times(NBUFFERS * 2);

    std::unique_ptr<C2DRenderer> mRenderer = std::make_unique<C2DRenderer>();

    EXPECT_TRUE(mRenderer->initDriver());

    EXPECT_TRUE(mRenderer->initDisplayContext(mDummyDisplayBuffers, DRM_FORMAT_ARGB8888));
    EXPECT_TRUE(mRenderer->initCameraContext(mDummyCameraBuffers, QCARCAM_FMT_UYVY_8,
                                             ClippingRect(0, 0, 0, 0), ClippingRect(0, 0, 0, 0),
                                             EResizeMode::KeepAspectRatio));

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dUpdateSurface(mDummyNumber, _, _, _))
        .Times(NBUFFERS);

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDraw(mDummyNumber, _, _, _, _, _, 1))
        .WillRepeatedly(Return(C2D_STATUS_ERROR));

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dFlush(mDummyNumber, _)).Times(0);

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dWaitTimestamp(_)).Times(0);

    for (size_t i = 0; i < NBUFFERS; i++) {
        EXPECT_FALSE(mRenderer->drawBuffer(mDummyCameraBuffers[i], mDummyDisplayBuffers[i]));
    }

    mRenderer->deinit();
}

TEST_F(C2DRendererTest, draw_failure_flash)
{
    fillTestCameraBuffers();
    fillTestDisplayBuffers();

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDriverInit)
        .WillOnce(Return(C2D_STATUS_OK));

    ASSERT_EQ(mDummyCameraBuffers.size(), NBUFFERS);
    ASSERT_EQ(mDummyDisplayBuffers.size(), NBUFFERS);

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dMapAddr(_, _, _, _, _, _))
        .WillRepeatedly(DoAll(SetArgPointee<5>(mDummyPointer), Return(C2D_STATUS_OK)));

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dCreateSurface(_, _, _, _))
        .WillRepeatedly(DoAll(SetArgPointee<0>(mDummyNumber), Return(C2D_STATUS_OK)));

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDestroySurface(mDummyNumber))
        .Times(NBUFFERS * 2);

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dUnMapAddr(mDummyPointer))
        .Times(NBUFFERS * 2);

    std::unique_ptr<C2DRenderer> mRenderer = std::make_unique<C2DRenderer>();

    EXPECT_TRUE(mRenderer->initDriver());

    EXPECT_TRUE(mRenderer->initDisplayContext(mDummyDisplayBuffers, DRM_FORMAT_ARGB8888));
    EXPECT_TRUE(mRenderer->initCameraContext(mDummyCameraBuffers, QCARCAM_FMT_UYVY_8,
                                             ClippingRect(0, 0, 0, 0), ClippingRect(0, 0, 0, 0),
                                             EResizeMode::KeepAspectRatio));

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dUpdateSurface(mDummyNumber, _, _, _))
        .Times(NBUFFERS);

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDraw(mDummyNumber, _, _, _, _, _, 1))
        .Times(NBUFFERS);

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dFlush(mDummyNumber, _))
        .WillRepeatedly(Return(C2D_STATUS_OUT_OF_MEMORY));

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dWaitTimestamp(_)).Times(0);

    for (size_t i = 0; i < NBUFFERS; i++) {
        EXPECT_FALSE(mRenderer->drawBuffer(mDummyCameraBuffers[i], mDummyDisplayBuffers[i]));
    }

    mRenderer->deinit();
}

TEST_F(C2DRendererTest, initDriver_Failed)
{
    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDriverInit)
        .WillOnce(Return(C2D_STATUS_NOT_SUPPORTED));

    C2DRenderer mRenderer;
    EXPECT_FALSE(mRenderer.initDriver());

    EXPECT_FALSE(mRenderer.initDisplayContext(mDummyDisplayBuffers, DRM_FORMAT_ARGB8888));
    EXPECT_FALSE(mRenderer.initCameraContext(mDummyCameraBuffers, QCARCAM_FMT_UYVY_8,
                                             ClippingRect(0, 0, 0, 0), ClippingRect(0, 0, 0, 0),
                                             EResizeMode::KeepAspectRatio));

    mRenderer.deinit();
}

TEST_F(C2DRendererTest, NoInputBuffersPassed)
{
    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDriverInit)
        .WillOnce(Return(C2D_STATUS_OK));

    C2DRenderer mRenderer;
    EXPECT_TRUE(mRenderer.initDriver());

    EXPECT_FALSE(mRenderer.initDisplayContext(mDummyDisplayBuffers, DRM_FORMAT_ARGB8888));
    EXPECT_FALSE(mRenderer.initCameraContext(mDummyCameraBuffers, QCARCAM_FMT_UYVY_8,
                                             ClippingRect(0, 0, 0, 0), ClippingRect(0, 0, 0, 0),
                                             EResizeMode::KeepAspectRatio));

    EXPECT_FALSE(mRenderer.drawBuffer(
        IonBufferMemObject(0, 0, nullptr, mQCarCamColorFormat.copy(), CAMERA_RESOLUTION),
        IonBufferDRMObject(0, 0, nullptr, mDRMColorFormat.copy(), CAMERA_RESOLUTION, 0, 0)));

    mRenderer.deinit();
}

TEST_F(C2DRendererTest, IncorrectColorFormats)
{
    fillTestCameraBuffers();
    fillTestDisplayBuffers();

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDriverInit)
        .WillOnce(Return(C2D_STATUS_OK));

    C2DRenderer mRenderer;
    EXPECT_TRUE(mRenderer.initDriver());

    EXPECT_FALSE(mRenderer.initDisplayContext(mDummyDisplayBuffers, 0));
    EXPECT_FALSE(mRenderer.initCameraContext(mDummyCameraBuffers, QCARCAM_FMT_MAX,
                                             ClippingRect(0, 0, 0, 0), ClippingRect(0, 0, 0, 0),
                                             EResizeMode::KeepAspectRatio));

    for (size_t i = 0; i < NBUFFERS; i++) {
        EXPECT_FALSE(mRenderer.drawBuffer(mDummyCameraBuffers[i], mDummyDisplayBuffers[i]));
    }

    mRenderer.deinit();
}

TEST_F(C2DRendererTest, operations_order)
{
    fillTestCameraBuffers();
    fillTestDisplayBuffers();

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDriverInit)
        .WillOnce(Return(C2D_STATUS_OK));

    C2DRenderer mRenderer;

    EXPECT_FALSE(mRenderer.initDisplayContext(mDummyDisplayBuffers, DRM_FORMAT_RGBA8888));
    EXPECT_FALSE(mRenderer.initCameraContext(mDummyCameraBuffers, QCARCAM_FMT_YUYV_8,
                                             ClippingRect(0, 0, 0, 0), ClippingRect(0, 0, 0, 0),
                                             EResizeMode::KeepAspectRatio));

    EXPECT_TRUE(mRenderer.initDriver());
    EXPECT_TRUE(mRenderer.initDriver());

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dMapAddr(_, _, _, _, _, _))
        .WillRepeatedly(DoAll(SetArgPointee<5>(mDummyPointer), Return(C2D_STATUS_OK)));

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dCreateSurface(_, _, _, _))
        .WillRepeatedly(DoAll(SetArgPointee<0>(mDummyNumber), Return(C2D_STATUS_OK)));

    EXPECT_TRUE(mRenderer.initDisplayContext(mDummyDisplayBuffers, DRM_FORMAT_RGBA8888));
    EXPECT_FALSE(mRenderer.initDisplayContext(mDummyDisplayBuffers, DRM_FORMAT_RGBA8888));

    EXPECT_TRUE(mRenderer.initCameraContext(mDummyCameraBuffers, QCARCAM_FMT_YUYV_8,
                                            ClippingRect(0, 0, 0, 0), ClippingRect(0, 0, 0, 0),
                                            EResizeMode::KeepAspectRatio));
    EXPECT_FALSE(mRenderer.initCameraContext(mDummyCameraBuffers, QCARCAM_FMT_YUYV_8,
                                             ClippingRect(0, 0, 0, 0), ClippingRect(0, 0, 0, 0),
                                             EResizeMode::KeepAspectRatio));

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDestroySurface(mDummyNumber))
        .Times(NBUFFERS * 2);

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dUnMapAddr(mDummyPointer))
        .Times(NBUFFERS * 2);

    mRenderer.deinit();

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDriverInit)
        .WillOnce(Return(C2D_STATUS_OK));

    EXPECT_TRUE(mRenderer.initDriver());
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
