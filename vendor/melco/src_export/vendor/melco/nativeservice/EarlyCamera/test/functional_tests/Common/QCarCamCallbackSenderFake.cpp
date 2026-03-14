/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "QCarCamCallbackSenderFake.h"
#include "Common/QCarCamResourcesHolder.h"
#include "QCarCam/QCarCamWrapper.h"
#include <qcarcam_types.h>

#include "Log/LogConstants.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

using namespace testing;

using namespace std::chrono_literals;

// no delay stop event may overlap frame processing events in DRM
const auto TIME_TO_SEND{10ms};

QCarCamCallbackSenderFake::~QCarCamCallbackSenderFake() { stopQCarCamThread(); }

void QCarCamCallbackSenderFake::expectFrameReady()
{
    mFakeSenderThread.doTask(
        [] {
            auto handle = QCarCamResourcesHolder::getInstance().getHandle();
            auto payload = QCarCamResourcesHolder::getInstance().getPayload();
            auto callBack = QCarCamResourcesHolder::getInstance().getCallBack();

            if (callBack && callBack->ptr_value) {
                auto callBackFunc =
                    reinterpret_cast<void (*)(qcarcam_hndl_t, qcarcam_event_t,
                                              qcarcam_event_payload_t*)>(callBack->ptr_value);

                ASSERT_TRUE(callBackFunc);
                callBackFunc(handle, QCARCAM_EVENT_FRAME_READY, &payload);
            }
        },
        TIME_TO_SEND);
}

void QCarCamCallbackSenderFake::expectInputAvailable()
{
    mFakeSenderThread.doTask([] {
        auto handle = QCarCamResourcesHolder::getInstance().getHandle();
        auto payload = QCarCamResourcesHolder::getInstance().getPayload();
        auto callBack = QCarCamResourcesHolder::getInstance().getCallBack();

        payload.uint_payload = static_cast<unsigned int>(QCARCAM_INPUT_SIGNAL_VALID);

        if (callBack && callBack->ptr_value) {
            auto callBackFunc = reinterpret_cast<void (*)(
                qcarcam_hndl_t, qcarcam_event_t, qcarcam_event_payload_t*)>(callBack->ptr_value);

            ASSERT_TRUE(callBackFunc);
            callBackFunc(handle, QCARCAM_EVENT_INPUT_SIGNAL, &payload);
        }
    });
}

void QCarCamCallbackSenderFake::expectInputUnavailable()
{
    mFakeSenderThread.doTask(
        [] {
            auto handle = QCarCamResourcesHolder::getInstance().getHandle();
            auto payload = QCarCamResourcesHolder::getInstance().getPayload();
            auto callBack = QCarCamResourcesHolder::getInstance().getCallBack();

            payload.uint_payload = static_cast<unsigned int>(QCARCAM_INPUT_SIGNAL_LOST);

            if (callBack && callBack->ptr_value) {
                auto callBackFunc =
                    reinterpret_cast<void (*)(qcarcam_hndl_t, qcarcam_event_t,
                                              qcarcam_event_payload_t*)>(callBack->ptr_value);

                ASSERT_TRUE(callBackFunc);
                callBackFunc(handle, QCARCAM_EVENT_INPUT_SIGNAL, &payload);
            }
        },
        TIME_TO_SEND);
}

void QCarCamCallbackSenderFake::expectError(std::chrono::milliseconds timeSend)
{
    mFakeSenderThread.doTask(
        [] {
            auto handle = QCarCamResourcesHolder::getInstance().getHandle();
            auto payload = QCarCamResourcesHolder::getInstance().getPayload();
            auto callBack = QCarCamResourcesHolder::getInstance().getCallBack();

            if (callBack && callBack->ptr_value) {
                auto callBackFunc =
                    reinterpret_cast<void (*)(qcarcam_hndl_t, qcarcam_event_t,
                                              qcarcam_event_payload_t*)>(callBack->ptr_value);

                ASSERT_TRUE(callBackFunc);
                callBackFunc(handle, QCARCAM_EVENT_ERROR, &payload);
            }
        },
        timeSend);
}

void QCarCamCallbackSenderFake::expectQCarCamStart()
{
    auto& qcarcam = mQCarCamMockHolder.getQCarCamMock();
    auto handle = QCarCamResourcesHolder::getInstance().getHandle();
    EXPECT_CALL(qcarcam, qcarcam_start(handle))
        .WillOnce(Invoke([this](auto handle) {
            mFakeSenderThread.start();

            return QCARCAM_RET_OK;
        }))
        .RetiresOnSaturation();
}

void QCarCamCallbackSenderFake::expectQCarCamStartFailed()
{
    auto& qcarcam = mQCarCamMockHolder.getQCarCamMock();
    auto handle = QCarCamResourcesHolder::getInstance().getHandle();
    EXPECT_CALL(qcarcam, qcarcam_start(handle))
        .Times(ATTEMPT)
        .WillRepeatedly(Return(QCARCAM_RET_FAILED))
        .RetiresOnSaturation();
}

void QCarCamCallbackSenderFake::expectQCarCamStop()
{
    auto& qcarcam = mQCarCamMockHolder.getQCarCamMock();
    auto handle = QCarCamResourcesHolder::getInstance().getHandle();
    EXPECT_CALL(qcarcam, qcarcam_stop(handle))
        .WillOnce(Return(QCARCAM_RET_OK))
        .RetiresOnSaturation();
}

void QCarCamCallbackSenderFake::stopQCarCamThread() { mFakeSenderThread.stop(); }

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
