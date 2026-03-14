/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#ifndef com_mitsubishielectric_ahu_normalrvc_CACDF_164922_H_
#define com_mitsubishielectric_ahu_normalrvc_CACDF_164922_H_

#include "Base/Dispatcher/Dispatcher.h"
#include "Camera/CameraEventSubscription/MockICameraEventChangedListener.h"
#include "Camera/CameraHandler/CameraEventController.h"
#include "Camera/CameraHandler/CameraHandler.h"
#include "Camera/CameraHandler/ErrorProcessing/MockICameraErrorHandler.h"
#include "Camera/CameraHandler/ErrorProcessing/MockIQCarCamEventSubscriber.h"
#include "Camera/CameraHandler/MockICameraHandler.h"
#include "Camera/CameraHandler/MockIQCarCamWrapper.h"
#include "Camera/EventQueue/MockIEventQueuePusher.h"
#include "Camera/FrameRateManager/FrameRateManager.h"
#include "Camera/FrameRateManager/MockIFrameRateManager.h"
#include "Renderer/MockIBufferConsumer.h"
#include "Renderer/MockISurfaceControl.h"
#include "Renderer/MockISurfaceErrorHandler.h"
#include "Renderer/MockISurfaceHolder.h"

namespace com::mitsubishielectric::ahu::normalrvc {

using testing::_;
using testing::DoAll;
using testing::Return;
using testing::SetArgReferee;
using std::chrono_literals::operator""ms;
using std::chrono::duration_cast;
using std::chrono::microseconds;
using std::chrono::seconds;

class CACDF_164922 {
public:
    CACDF_164922()
        : mFrameRateManager{mFrameRateDispatcher}
        , mQCarCamWrapper{std::make_shared<MockIQCarCamWrapper>()}
    {
    }

    void setUpSequence_with_CameraHandler(const int repeat_times)
    {
        mCameraHandler = std::make_shared<CameraHandler>(
            ECameraTarget::MainCam, mBufferConsumer, mFrameRateManager, mSurfaceErrorHandler,
            mQCarCamWrapper, mQCarCamEventSubscriber, QCARCAM_INPUT_TYPE_EXT_REAR);
        MockICameraEventChangedListener mICameraEventChangedListener;
        mCameraEventController = std::make_shared<CameraEventController>(
            ECameraTarget::MainCam, mEventQueuePusher, mICameraEventChangedListener, mCameraHandler,
            mICameraErrorHandler);

        const std::chrono::microseconds frame_rate = duration_cast<microseconds>(seconds{1}) / 60;
        mFrameRateManager.connectToCamera(mCameraEventController);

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

        EXPECT_CALL(*mQCarCamWrapper, queryInputs(_, _))
            .WillOnce(
                DoAll(SetArgReferee<0>(inputsArr), SetArgReferee<1>(2), Return(QCARCAM_RET_OK)));

        EXPECT_CALL(*mQCarCamWrapper, queryInputs(_, _))
            .WillOnce(DoAll(SetArgReferee<1>(inputsArr.size()), Return(QCARCAM_RET_OK)))
            .RetiresOnSaturation();

        EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraOpened))
            .RetiresOnSaturation();
        EXPECT_CALL(mICameraEventChangedListener, onCameraEvent(ECameraEvent::ECameraOpened));
        EXPECT_CALL(*mQCarCamWrapper, open(QCARCAM_INPUT_TYPE_EXT_REAR)).WillOnce(Return(true));

        mCameraEventController->open();

        EXPECT_CALL(mBufferConsumer, connectToBufferProvider(_, _)).WillOnce(Return(true));
        EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraStarted));
        EXPECT_CALL(mICameraEventChangedListener, onCameraEvent(ECameraEvent::ECameraStarted));
        EXPECT_CALL(*mQCarCamWrapper, start()).WillOnce(Return(QCARCAM_RET_OK));
        mCameraEventController->start();
        std::this_thread::sleep_for(frame_rate - 1ms);  // little less time than frame

        mCameraEventController->pauseFrame(true);

        EXPECT_CALL(mBufferConsumer, processBuffer(_, _, _)).WillRepeatedly(Return(true));
        EXPECT_CALL(*mQCarCamWrapper, getFrame(_, _, _)).WillRepeatedly(Return(QCARCAM_RET_OK));

        EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraDeactivated))
            .Times(repeat_times);
        EXPECT_CALL(mICameraEventChangedListener, onCameraEvent(ECameraEvent::ECameraDeactivated))
            .Times(repeat_times);
        EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraStopped)).Times(repeat_times);
        EXPECT_CALL(mICameraEventChangedListener, onCameraEvent(ECameraEvent::ECameraStopped))
            .Times(repeat_times);
        EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraActivatedManually))
            .Times(repeat_times);
        EXPECT_CALL(mICameraEventChangedListener,
                    onCameraEvent(ECameraEvent::ECameraActivatedManually))
            .Times(repeat_times);
        EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraStarted)).Times(repeat_times);
        EXPECT_CALL(mICameraEventChangedListener, onCameraEvent(ECameraEvent::ECameraStarted))
            .Times(repeat_times);
        EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraImageShown)).Times(1);
        EXPECT_CALL(mICameraEventChangedListener, onCameraEvent(ECameraEvent::ECameraImageShown))
            .Times(1);

        for (int i = 0; i < repeat_times; i++) {
            mCameraEventController->pauseFrame(true);
            mCameraEventController->forceEvent(ECameraEvent::ECameraDeactivated);
            mCameraEventController->forceEvent(ECameraEvent::ECameraStopped);
            mCameraEventController->forceEvent(ECameraEvent::ECameraActivatedManually);
            mCameraEventController->forceEvent(ECameraEvent::ECameraStarted);
            mCameraEventController->pauseFrame(false);
        }

        std::this_thread::sleep_for(frame_rate + 10ms);

        mFrameRateDispatcher.Stop();
    }

    void setUpSequence_with_CameraHandlerMock()
    {
        mCameraHandlerMock = std::make_shared<MockICameraHandler>();
        mCameraEventController = std::make_shared<CameraEventController>(
            ECameraTarget::MainCam, mEventQueuePusher, mICameraEventChangedListener,
            mCameraHandlerMock, mICameraErrorHandler);

        const std::chrono::microseconds frame_rate = duration_cast<microseconds>(seconds{1}) / 60;
        mFrameRateManager.connectToCamera(mCameraEventController);

        EXPECT_CALL(*mCameraHandlerMock, open()).WillOnce(Return(true));
        EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraOpened))
            .RetiresOnSaturation();
        EXPECT_CALL(mICameraEventChangedListener, onCameraEvent(ECameraEvent::ECameraOpened));

        mCameraEventController->open();

        EXPECT_CALL(*mCameraHandlerMock, start()).WillOnce(Return(true));
        EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraStarted));
        EXPECT_CALL(mICameraEventChangedListener, onCameraEvent(ECameraEvent::ECameraStarted));

        mCameraEventController->start();

        // perform pause while frame is comming
        EXPECT_CALL(*mCameraHandlerMock, pauseFrame(true));

        EXPECT_CALL(*mCameraHandlerMock, processFrame())
            .WillOnce(DoAll([]() { std::this_thread::sleep_for(5ms); }, Return(true)));
        EXPECT_CALL(*mCameraHandlerMock, isFramePaused()).WillOnce(Return(true));

        // CameraHandler start will start process frames
        mFrameRateManager.onFrame();
        mCameraEventController->pauseFrame(true);

        std::this_thread::sleep_for(frame_rate + 10ms);

        EXPECT_CALL(*mCameraHandlerMock, pauseFrame(true)).RetiresOnSaturation();

        EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraDeactivated));
        EXPECT_CALL(mICameraEventChangedListener, onCameraEvent(ECameraEvent::ECameraDeactivated));
        EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraStopped));
        EXPECT_CALL(mICameraEventChangedListener, onCameraEvent(ECameraEvent::ECameraStopped));
        EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraActivatedManually));
        EXPECT_CALL(mICameraEventChangedListener,
                    onCameraEvent(ECameraEvent::ECameraActivatedManually));
        EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraStarted));
        EXPECT_CALL(mICameraEventChangedListener, onCameraEvent(ECameraEvent::ECameraStarted));

        EXPECT_CALL(*mCameraHandlerMock, pauseFrame(false));
        EXPECT_CALL(*mCameraHandlerMock, processFrame()).WillRepeatedly(Return(true));
        EXPECT_CALL(*mCameraHandlerMock, isFramePaused()).WillOnce(Return(false));
        EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraImageShown));
        EXPECT_CALL(mICameraEventChangedListener, onCameraEvent(ECameraEvent::ECameraImageShown));

        mCameraEventController->pauseFrame(true);
        mCameraEventController->forceEvent(ECameraEvent::ECameraDeactivated);
        mCameraEventController->forceEvent(ECameraEvent::ECameraStopped);
        mCameraEventController->forceEvent(ECameraEvent::ECameraActivatedManually);
        mCameraEventController->forceEvent(ECameraEvent::ECameraStarted);
        mCameraEventController->pauseFrame(false);

        // internal call in camera handler
        mFrameRateManager.onFrame();

        std::this_thread::sleep_for(frame_rate + 10ms);

        mFrameRateDispatcher.Stop();
    }

    Dispatcher mFrameRateDispatcher;
    FrameRateManager mFrameRateManager;
    MockISurfaceErrorHandler mSurfaceErrorHandler;
    MockIBufferConsumer mBufferConsumer;
    std::shared_ptr<MockIQCarCamWrapper> mQCarCamWrapper;
    MockIQCarCamEventSubscriber mQCarCamEventSubscriber;
    Resolution mResolution;
    qcarcam_frame_info_t mFrameInfo{-1, 0, 0, 0, 0, 0, QCARCAM_FIELD_UNKNOWN};

    std::shared_ptr<CameraHandler> mCameraHandler;
    MockICameraErrorHandler mICameraErrorHandler;
    std::shared_ptr<MockICameraHandler> mCameraHandlerMock;

    std::shared_ptr<MockIEventQueuePusher<ECameraEvent>> mEventQueuePusher =
        std::make_shared<MockIEventQueuePusher<ECameraEvent>>();

    MockICameraEventChangedListener mICameraEventChangedListener;

    std::shared_ptr<CameraEventController> mCameraEventController;
};

TEST(CACDF_164922, test_flags_many_times)
{
    CACDF_164922 testSuite;

    testSuite.setUpSequence_with_CameraHandler(100);
}

TEST(CACDF_164922, test_pause_processFrame_race)
{
    CACDF_164922 testSuite;

    testSuite.setUpSequence_with_CameraHandlerMock();
}

}  // namespace com::mitsubishielectric::ahu::normalrvc

#endif  // com_mitsubishielectric_ahu_normalrvc_CACDF_CACDF_151995_H_
