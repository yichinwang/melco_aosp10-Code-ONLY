/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Camera/CameraHandler/CameraHandler.h"

#include <gtest/gtest.h>

#include "Camera/CameraHandler/ErrorProcessing/MockIQCarCamEventSubscriber.h"
#include "Camera/CameraHandler/MockIQCarCamWrapper.h"
#include "Camera/EventQueue/MockIEventQueuePusher.h"
#include "Camera/FrameRateManager/MockIFrameRateManager.h"
#include "Renderer/MockIBufferConsumer.h"
#include "Renderer/MockISurfaceControl.h"
#include "Renderer/MockISurfaceErrorHandler.h"
#include "Renderer/MockISurfaceHolder.h"

#include <memory>

using testing::_;
using testing::DoAll;
using ::testing::Expectation;
using testing::Return;
using testing::SetArgReferee;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class CameraHandlerTest : public testing::Test {
protected:
    MockIBufferConsumer mBufferConsumer;
    MockIFrameRateManager mFrameStats;
    std::shared_ptr<MockIQCarCamWrapper> mQCarCamWrapper = std::make_shared<MockIQCarCamWrapper>();
    MockIQCarCamEventSubscriber mQCarCamEventSubscriber;
    MockISurfaceErrorHandler mSurfaceErrorHandler;
    Resolution mResolution;
    qcarcam_frame_info_t mFrameInfo{-1, 0, 0, 0, 0, 0, QCARCAM_FIELD_UNKNOWN};

    CameraHandler mCameraHandler{
        ECameraTarget::MainCam,     mBufferConsumer, mFrameStats,
        mSurfaceErrorHandler,       mQCarCamWrapper, mQCarCamEventSubscriber,
        QCARCAM_INPUT_TYPE_EXT_REAR};

    void SetUp() override { ASSERT_TRUE(mQCarCamWrapper); }
};

TEST_F(CameraHandlerTest, PositiveCase)
{
    std::vector<qcarcam_input_t> inputsArr = {{QCARCAM_INPUT_TYPE_EXT_REAR,
                                               "",
                                               "",
                                               {{100, 100, 0.1}, {200, 200, 0.1}},
                                               2,
                                               {QCARCAM_FMT_MIPIRAW_10, QCARCAM_FMT_MIPIRAW_12},
                                               2,
                                               0},
                                              {QCARCAM_INPUT_TYPE_ANALOG_MEDIA,
                                               "",
                                               "",
                                               {{100, 100, 0.1}, {200, 200, 0.1}},
                                               2,
                                               {QCARCAM_FMT_MIPIRAW_10, QCARCAM_FMT_MIPIRAW_12},
                                               2,
                                               0}};
    const std::vector<void*> mBuffer{reinterpret_cast<void*>(1), reinterpret_cast<void*>(2),
                                     reinterpret_cast<void*>(3), reinterpret_cast<void*>(4),
                                     reinterpret_cast<void*>(5), reinterpret_cast<void*>(6)};

    Expectation firstQueryInputsCall =
        EXPECT_CALL(*mQCarCamWrapper, queryInputs(_, _))
            .WillOnce(DoAll(SetArgReferee<1>(inputsArr.size()), Return(QCARCAM_RET_OK)));
    EXPECT_CALL(*mQCarCamWrapper, queryInputs(_, _))
        .After(firstQueryInputsCall)
        .WillOnce(DoAll(SetArgReferee<0>(inputsArr), SetArgReferee<1>(2), Return(QCARCAM_RET_OK)));
    EXPECT_CALL(*mQCarCamWrapper, open(QCARCAM_INPUT_TYPE_EXT_REAR)).WillOnce(Return(true));
    EXPECT_CALL(*mQCarCamWrapper, start()).WillOnce(Return(QCARCAM_RET_OK));
    EXPECT_CALL(*mQCarCamWrapper, getFrame(_, _, _)).WillOnce(Return(QCARCAM_RET_OK));
    EXPECT_CALL(*mQCarCamWrapper, stop()).WillOnce(Return(QCARCAM_RET_OK));
    EXPECT_CALL(*mQCarCamWrapper, close()).WillOnce(Return(QCARCAM_RET_OK));
    EXPECT_CALL(mBufferConsumer, connectToBufferProvider(_, _)).WillOnce(Return(true));
    EXPECT_CALL(mBufferConsumer, processBuffer(_, _, _)).WillOnce(Return(true));
    EXPECT_CALL(mBufferConsumer, disconnectFromBufferProvider()).WillOnce(Return());
    EXPECT_CALL(mFrameStats, onFrame()).WillRepeatedly(Return());

    EXPECT_CALL(mQCarCamEventSubscriber, subscribe(_));

    EXPECT_TRUE(mCameraHandler.open());
    EXPECT_FALSE(mCameraHandler.isSupportedResolution(mResolution.width, mResolution.height));
    EXPECT_TRUE(mCameraHandler.open());
    EXPECT_TRUE(mCameraHandler.start());
    EXPECT_TRUE(mCameraHandler.isStarted());
    EXPECT_TRUE(mCameraHandler.processFrame());
    EXPECT_TRUE(mCameraHandler.submitBuffers(mBuffer));
    EXPECT_TRUE(mCameraHandler.releaseBuffer(0u));
    EXPECT_GT(mCameraHandler.getBufferWidth(), 0u);
    EXPECT_GT(mCameraHandler.getBufferHeight(), 0u);
    EXPECT_TRUE(mCameraHandler.getCurrentResolution(mResolution));
    EXPECT_TRUE(mCameraHandler.isSupportedResolution(mResolution.width, mResolution.height));
    EXPECT_TRUE(mCameraHandler.stop());
    EXPECT_CALL(mQCarCamEventSubscriber, unsubscribe(_));
    EXPECT_TRUE(mCameraHandler.close());
}

TEST_F(CameraHandlerTest, FailedFrameMethods)
{
    std::vector<qcarcam_input_t> inputsArr = {{QCARCAM_INPUT_TYPE_EXT_REAR,
                                               "",
                                               "",
                                               {{100, 100, 0.1}, {200, 200, 0.1}},
                                               2,
                                               {QCARCAM_FMT_MIPIRAW_10, QCARCAM_FMT_MIPIRAW_12},
                                               2,
                                               0},
                                              {QCARCAM_INPUT_TYPE_ANALOG_MEDIA,
                                               "",
                                               "",
                                               {{100, 100, 0.1}, {200, 200, 0.1}},
                                               2,
                                               {QCARCAM_FMT_MIPIRAW_10, QCARCAM_FMT_MIPIRAW_12},
                                               2,
                                               0}};
    const std::vector<void*> mBuffer{reinterpret_cast<void*>(1), reinterpret_cast<void*>(2),
                                     reinterpret_cast<void*>(3), reinterpret_cast<void*>(4),
                                     reinterpret_cast<void*>(5), reinterpret_cast<void*>(6)};

    const std::vector<void*> mEmptyBuffer;

    Expectation firstQueryInputsCall =
        EXPECT_CALL(*mQCarCamWrapper, queryInputs(_, _))
            .WillOnce(DoAll(SetArgReferee<1>(inputsArr.size()), Return(QCARCAM_RET_OK)));
    EXPECT_CALL(*mQCarCamWrapper, queryInputs(_, _))
        .After(firstQueryInputsCall)
        .WillOnce(DoAll(SetArgReferee<0>(inputsArr), SetArgReferee<1>(2), Return(QCARCAM_RET_OK)));
    EXPECT_CALL(*mQCarCamWrapper, open(QCARCAM_INPUT_TYPE_EXT_REAR)).WillOnce(Return(true));
    EXPECT_TRUE(mCameraHandler.open());  // Successfull open() , for tests

    EXPECT_CALL(mBufferConsumer, connectToBufferProvider(_, _)).WillOnce(Return(true));
    EXPECT_CALL(*mQCarCamWrapper, start()).WillOnce(Return(QCARCAM_RET_OK));
    EXPECT_CALL(*mQCarCamWrapper, close()).Times(0);
    EXPECT_TRUE(mCameraHandler.start());  // Successfull start() , for tests

    EXPECT_FALSE(mCameraHandler.close());  // Try close() CameraHandler before stop()

    // subbmitFrame() tests
    EXPECT_FALSE(mCameraHandler.submitBuffers(mEmptyBuffer));
    EXPECT_CALL(*mQCarCamWrapper, setBuffers(_)).WillOnce(Return(QCARCAM_RET_FAILED));
    EXPECT_FALSE(mCameraHandler.submitBuffers(mBuffer));

    // processFrame() and pauseFrame() tests
    mCameraHandler.pauseFrame(true);
    EXPECT_CALL(*mQCarCamWrapper, getFrame(_, _, _))
        .WillOnce(Return(QCARCAM_RET_FAILED))
        .WillOnce(DoAll(SetArgReferee<0>(mFrameInfo), Return(QCARCAM_RET_OK)))
        .WillOnce(Return(QCARCAM_RET_OK));
    EXPECT_FALSE(mCameraHandler.processFrame());
    mCameraHandler.pauseFrame(false);
    EXPECT_FALSE(mCameraHandler.processFrame());
    EXPECT_FALSE(mCameraHandler.processFrame());
    EXPECT_TRUE(mCameraHandler.processFrame());
}

TEST_F(CameraHandlerTest, FailedPauseResumeCamera)
{
    std::vector<qcarcam_input_t> inputsArr = {{QCARCAM_INPUT_TYPE_EXT_REAR,
                                               "",
                                               "",
                                               {{100, 100, 0.1}, {200, 200, 0.1}},
                                               2,
                                               {QCARCAM_FMT_MIPIRAW_10, QCARCAM_FMT_MIPIRAW_12},
                                               2,
                                               0},
                                              {QCARCAM_INPUT_TYPE_ANALOG_MEDIA,
                                               "",
                                               "",
                                               {{100, 100, 0.1}, {200, 200, 0.1}},
                                               2,
                                               {QCARCAM_FMT_MIPIRAW_10, QCARCAM_FMT_MIPIRAW_12},
                                               2,
                                               0}};

    Expectation firstQueryInputsCall =
        EXPECT_CALL(*mQCarCamWrapper, queryInputs(_, _))
            .WillOnce(DoAll(SetArgReferee<1>(inputsArr.size()), Return(QCARCAM_RET_OK)));
    EXPECT_CALL(*mQCarCamWrapper, queryInputs(_, _))
        .After(firstQueryInputsCall)
        .WillOnce(DoAll(SetArgReferee<0>(inputsArr), SetArgReferee<1>(2), Return(QCARCAM_RET_OK)));
    EXPECT_CALL(*mQCarCamWrapper, open(QCARCAM_INPUT_TYPE_EXT_REAR)).WillOnce(Return(true));
    EXPECT_TRUE(mCameraHandler.open());
    EXPECT_CALL(mBufferConsumer, connectToBufferProvider(_, _)).WillOnce(Return(true));
    EXPECT_CALL(*mQCarCamWrapper, start()).WillOnce(Return(QCARCAM_RET_OK));
    EXPECT_TRUE(mCameraHandler.start());
}

TEST_F(CameraHandlerTest, FailedStartCamera)
{
    std::vector<qcarcam_input_t> inputsArr = {{QCARCAM_INPUT_TYPE_EXT_REAR,
                                               "",
                                               "",
                                               {{100, 100, 0.1}, {200, 200, 0.1}},
                                               2,
                                               {QCARCAM_FMT_MIPIRAW_10, QCARCAM_FMT_MIPIRAW_12},
                                               2,
                                               0},
                                              {QCARCAM_INPUT_TYPE_ANALOG_MEDIA,
                                               "",
                                               "",
                                               {{100, 100, 0.1}, {200, 200, 0.1}},
                                               2,
                                               {QCARCAM_FMT_MIPIRAW_10, QCARCAM_FMT_MIPIRAW_12},
                                               2,
                                               0}};

    Expectation firstQueryInputsCall =
        EXPECT_CALL(*mQCarCamWrapper, queryInputs(_, _))
            .WillOnce(DoAll(SetArgReferee<1>(inputsArr.size()), Return(QCARCAM_RET_OK)));
    EXPECT_CALL(*mQCarCamWrapper, queryInputs(_, _))
        .After(firstQueryInputsCall)
        .WillOnce(DoAll(SetArgReferee<0>(inputsArr), SetArgReferee<1>(2), Return(QCARCAM_RET_OK)));
    EXPECT_CALL(*mQCarCamWrapper, open(QCARCAM_INPUT_TYPE_EXT_REAR))
        .WillOnce(Return(false))
        .WillOnce(Return(true));
    EXPECT_FALSE(mCameraHandler.open());  // Failed open()
    EXPECT_TRUE(mCameraHandler.open());   // Successfull open() , for tests

    EXPECT_CALL(mBufferConsumer, connectToBufferProvider(_, _))
        .WillOnce(Return(false))
        .WillOnce(Return(true));
    EXPECT_CALL(*mQCarCamWrapper, start()).WillOnce(Return(QCARCAM_RET_FAILED));
    EXPECT_FALSE(mCameraHandler.start());
    EXPECT_FALSE(mCameraHandler.start());  // Failed start()

    EXPECT_CALL(mBufferConsumer, connectToBufferProvider(_, _)).WillOnce(Return(true));
    EXPECT_CALL(*mQCarCamWrapper, start()).WillOnce(Return(QCARCAM_RET_OK));
    EXPECT_TRUE(mCameraHandler.start());
    EXPECT_FALSE(mCameraHandler.start());  // Try start() again
}

TEST_F(CameraHandlerTest, FailedOpenCamera)
{
    EXPECT_CALL(*mQCarCamWrapper, queryInputs(_, _))
        .WillOnce(Return(QCARCAM_RET_OK))
        .WillOnce(Return(QCARCAM_RET_FAILED))
        .WillOnce(Return(QCARCAM_RET_FAILED));

    EXPECT_FALSE(mCameraHandler.open());
    EXPECT_FALSE(mCameraHandler.open());
    EXPECT_FALSE(mCameraHandler.start());
    EXPECT_EQ(mCameraHandler.getBufferInputDesc(), QCARCAM_INPUT_MAX);
    EXPECT_TRUE(mCameraHandler.close());
    EXPECT_FALSE(mCameraHandler.isSupportedResolution(200, 100));
    EXPECT_FALSE(mCameraHandler.releaseBuffer(1u));
}

TEST_F(CameraHandlerTest, NullQCarCamWrapper)
{
    CameraHandler mCameraHandlerNull{
        ECameraTarget::MainCam,     mBufferConsumer, mFrameStats,
        mSurfaceErrorHandler,       nullptr,         mQCarCamEventSubscriber,
        QCARCAM_INPUT_TYPE_EXT_REAR};

    const std::vector<void*> mBuffer{reinterpret_cast<void*>(1), reinterpret_cast<void*>(2),
                                     reinterpret_cast<void*>(3), reinterpret_cast<void*>(4),
                                     reinterpret_cast<void*>(5), reinterpret_cast<void*>(6)};

    EXPECT_FALSE(mCameraHandlerNull.open());
    EXPECT_FALSE(mCameraHandlerNull.releaseBuffer(1u));
    EXPECT_FALSE(mCameraHandler.submitBuffers(mBuffer));
}

TEST_F(CameraHandlerTest, submitBuffersTest)
{
    qcarcam_color_fmt_t mFMTColors[8]{
        QCARCAM_FMT_MIPIRAW_8, QCARCAM_FMT_MIPIRAW_10, QCARCAM_FMT_MIPIRAW_12, QCARCAM_FMT_UYVY_8,
        QCARCAM_FMT_UYVY_10,   QCARCAM_FMT_UYVY_12,    QCARCAM_FMT_RGB_888,    QCARCAM_FMT_YUYV_10};
    for (int i = 0; i < 8; i++) {
        CameraHandler mLocalCameraHandler{
            ECameraTarget::MainCam,     mBufferConsumer, mFrameStats,
            mSurfaceErrorHandler,       mQCarCamWrapper, mQCarCamEventSubscriber,
            QCARCAM_INPUT_TYPE_EXT_REAR};
        std::vector<qcarcam_input_t> inputsArr = {{QCARCAM_INPUT_TYPE_EXT_REAR,
                                                   "",
                                                   "",
                                                   {{100, 100, 0.1}, {200, 200, 0.1}},
                                                   2,
                                                   {mFMTColors[i]},
                                                   2,
                                                   0},
                                                  {QCARCAM_INPUT_TYPE_ANALOG_MEDIA,
                                                   "",
                                                   "",
                                                   {{100, 100, 0.1}, {200, 200, 0.1}},
                                                   2,
                                                   {mFMTColors[i]},
                                                   2,
                                                   0}};
        const std::vector<void*> mBuffer{reinterpret_cast<void*>(1), reinterpret_cast<void*>(2),
                                         reinterpret_cast<void*>(3), reinterpret_cast<void*>(4),
                                         reinterpret_cast<void*>(5), reinterpret_cast<void*>(6)};

        Expectation firstQueryInputsCall =
            EXPECT_CALL(*mQCarCamWrapper, queryInputs(_, _))
                .WillOnce(DoAll(SetArgReferee<1>(inputsArr.size()), Return(QCARCAM_RET_OK)));
        EXPECT_CALL(*mQCarCamWrapper, queryInputs(_, _))
            .After(firstQueryInputsCall)
            .WillOnce(
                DoAll(SetArgReferee<0>(inputsArr), SetArgReferee<1>(2), Return(QCARCAM_RET_OK)));
        EXPECT_CALL(*mQCarCamWrapper, open(QCARCAM_INPUT_TYPE_EXT_REAR)).WillOnce(Return(true));
        EXPECT_CALL(*mQCarCamWrapper, start()).WillOnce(Return(QCARCAM_RET_OK));
        EXPECT_CALL(*mQCarCamWrapper, stop()).WillOnce(Return(QCARCAM_RET_OK));
        EXPECT_CALL(*mQCarCamWrapper, close()).WillOnce(Return(QCARCAM_RET_OK));
        EXPECT_CALL(mBufferConsumer, connectToBufferProvider(_, _)).WillOnce(Return(true));
        EXPECT_CALL(mBufferConsumer, processBuffer(_, _, _)).WillOnce(Return(true));
        EXPECT_CALL(mBufferConsumer, disconnectFromBufferProvider()).WillOnce(Return());

        EXPECT_TRUE(mLocalCameraHandler.open());
        EXPECT_TRUE(mLocalCameraHandler.start());
        EXPECT_TRUE(mLocalCameraHandler.isStarted());
        EXPECT_TRUE(mLocalCameraHandler.processFrame());
        EXPECT_TRUE(mLocalCameraHandler.submitBuffers(mBuffer));
        EXPECT_TRUE(mLocalCameraHandler.stop());
        EXPECT_CALL(mQCarCamEventSubscriber, unsubscribe(_));
        EXPECT_TRUE(mLocalCameraHandler.close());
    }
}

TEST_F(CameraHandlerTest, nullInput)
{
    Expectation firstQueryInputsCall =
        EXPECT_CALL(*mQCarCamWrapper, queryInputs(_, _))
            .WillOnce(DoAll(SetArgReferee<1>(1), Return(QCARCAM_RET_OK)));
    EXPECT_CALL(*mQCarCamWrapper, queryInputs(_, _))
        .After(firstQueryInputsCall)
        .WillOnce(DoAll(SetArgReferee<1>(0), Return(QCARCAM_RET_OK)));

    EXPECT_FALSE(mCameraHandler.open());
}

TEST_F(CameraHandlerTest, CameraNotOpened)
{
    EXPECT_FALSE(mCameraHandler.isStarted());
    EXPECT_FALSE(mCameraHandler.processFrame());
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
