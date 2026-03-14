/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#ifndef com_mitsubishielectric_ahu_normalrvc_CACAQ_18633_H_
#define com_mitsubishielectric_ahu_normalrvc_CACAQ_18633_H_

#include "Camera/CameraHandler/CameraHandler.h"
#include "Camera/CameraHandler/ErrorProcessing/MockIQCarCamEventSubscriber.h"
#include "Camera/CameraHandler/MockIQCarCamWrapper.h"
#include "Camera/FrameRateManager/MockIFrameRateManager.h"
#include "Renderer/MockIBufferConsumer.h"
#include "Renderer/MockISurfaceErrorHandler.h"

#include <gtest/gtest.h>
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

class CACAQ_18633 : public testing::Test {
protected:
    MockIBufferConsumer mBufferConsumer;
    MockIFrameRateManager mFrameRateManager;
    MockISurfaceErrorHandler mSurfaceErrorHandler;
    std::shared_ptr<MockIQCarCamWrapper> mQCarCamWrapper = std::make_shared<MockIQCarCamWrapper>();
    MockIQCarCamEventSubscriber mQCarCamEventSubscriber;

    std::unique_ptr<CameraHandler> mCameraHandler;

    void SetUp() override
    {
        ASSERT_NE(mQCarCamWrapper, nullptr);

        EXPECT_CALL(mBufferConsumer, processBuffer(_, _, _)).WillRepeatedly(Return(false));

        mCameraHandler = std::make_unique<CameraHandler>(
            ECameraTarget::MainCam, mBufferConsumer, mFrameRateManager, mSurfaceErrorHandler,
            mQCarCamWrapper, mQCarCamEventSubscriber, QCARCAM_INPUT_TYPE_EXT_REAR);
    }

    void cameraInitAndStartExpectations()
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
            .WillOnce(
                DoAll(SetArgReferee<0>(inputsArr), SetArgReferee<1>(2), Return(QCARCAM_RET_OK)));
        EXPECT_CALL(*mQCarCamWrapper, open(QCARCAM_INPUT_TYPE_EXT_REAR)).WillOnce(Return(true));
        EXPECT_CALL(*mQCarCamWrapper, start()).WillOnce(Return(QCARCAM_RET_OK));
        EXPECT_CALL(mBufferConsumer, connectToBufferProvider(_, _)).WillOnce(Return(true));
        EXPECT_CALL(mFrameRateManager, onFrame()).WillRepeatedly(Return());

        EXPECT_CALL(mQCarCamEventSubscriber, subscribe(_));

        EXPECT_TRUE(mCameraHandler->open());
        EXPECT_TRUE(mCameraHandler->start());
        EXPECT_TRUE(mCameraHandler->isStarted());
    }

    void cameraRestartAndProcessFrameExpectations()
    {
        EXPECT_CALL(*mQCarCamWrapper, start()).WillOnce(Return(QCARCAM_RET_OK));
        EXPECT_CALL(*mQCarCamWrapper, getFrame(_, _, _)).WillOnce(Return(QCARCAM_RET_OK));
        EXPECT_CALL(mBufferConsumer, connectToBufferProvider(_, _)).WillOnce(Return(true));

        EXPECT_TRUE(mCameraHandler->open());
        EXPECT_TRUE(mCameraHandler->start());
        EXPECT_CALL(mBufferConsumer, processBuffer(_, _, _)).WillOnce(Return(true));
        EXPECT_TRUE(mCameraHandler->processFrame());
    }

    void cameraStopExpectations()
    {
        EXPECT_CALL(mBufferConsumer, disconnectFromBufferProvider()).WillOnce(Return());
        EXPECT_CALL(*mQCarCamWrapper, stop()).WillOnce(Return(QCARCAM_RET_OK));

        EXPECT_TRUE(mCameraHandler->stop());
    }
};

TEST_F(CACAQ_18633, check_if_frame_was_processed_after_camera_restart)
{
    // emulating closing camera after successful start
    cameraInitAndStartExpectations();
    cameraStopExpectations();

    // //camera should process frame correctly on ECameraStarted event
    cameraRestartAndProcessFrameExpectations();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

#endif  // com_mitsubishielectric_ahu_normalrvc_CACAQ_18633_H_
