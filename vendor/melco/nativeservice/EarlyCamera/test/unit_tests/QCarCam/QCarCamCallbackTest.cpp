/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "QCarCamCallback.h"
#include "MockIQCarCamEventSubscriber.h"
#include "QCarCamMockHolder.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

const uint32_t UNDEFINED_INPUT_SIGNAL{3};

using ::testing::_;
using ::testing::Return;

class QCarCamCallbackTest : public ::testing::Test {
public:
    MockIQCarCamEventSubscriber mCallBackListener;
    QCarCamCallback& mCallBack{QCarCamCallback::getInstance()};
};

TEST_F(QCarCamCallbackTest, notification_failed_non_listener)
{
    qcarcam_event_payload_t payload;
    EXPECT_CALL(mCallBackListener, processEvent(_)).Times(0);

    payload.uint_payload = QCARCAM_INPUT_SIGNAL_VALID;
    mCallBack.onQCarCamEvent(HANDLER, QCARCAM_EVENT_INPUT_SIGNAL, &payload);
}

TEST_F(QCarCamCallbackTest, notification_failed_wrong_handle)
{
    qcarcam_event_payload_t payload;
    mCallBack.setCallBackSubscriber(&mCallBackListener);
    EXPECT_CALL(mCallBackListener, isEligibleHandle(_)).WillOnce(Return(false));
    EXPECT_CALL(mCallBackListener, processEvent(_)).Times(0);

    payload.uint_payload = QCARCAM_INPUT_SIGNAL_VALID;
    mCallBack.onQCarCamEvent(HANDLER, QCARCAM_EVENT_INPUT_SIGNAL, &payload);
}

TEST_F(QCarCamCallbackTest, notification_failed_payload_nullptr)
{
    qcarcam_event_payload_t* payload{nullptr};
    mCallBack.setCallBackSubscriber(&mCallBackListener);
    EXPECT_CALL(mCallBackListener, isEligibleHandle(_)).WillOnce(Return(true));
    EXPECT_CALL(mCallBackListener, processEvent(_)).Times(0);

    mCallBack.onQCarCamEvent(HANDLER, QCARCAM_EVENT_INPUT_SIGNAL, payload);
}

TEST_F(QCarCamCallbackTest, successfully_frame_ready_notified)
{
    qcarcam_event_payload_t payload;
    mCallBack.setCallBackSubscriber(&mCallBackListener);
    EXPECT_CALL(mCallBackListener, isEligibleHandle(_)).WillOnce(Return(true));
    EXPECT_CALL(mCallBackListener, processEvent(EQCarCamEvent::EFrameReadyEvent)).Times(1);

    mCallBack.onQCarCamEvent(HANDLER, QCARCAM_EVENT_FRAME_READY, &payload);
}

TEST_F(QCarCamCallbackTest, successfully_event_error_notified)
{
    qcarcam_event_payload_t payload;
    mCallBack.setCallBackSubscriber(&mCallBackListener);
    EXPECT_CALL(mCallBackListener, isEligibleHandle(_)).WillOnce(Return(true));
    EXPECT_CALL(mCallBackListener, processEvent(EQCarCamEvent::EErrorEvent)).Times(1);

    mCallBack.onQCarCamEvent(HANDLER, QCARCAM_EVENT_ERROR, &payload);
}

TEST_F(QCarCamCallbackTest, successfully_unavailable_input_notified)
{
    qcarcam_event_payload_t payload;
    mCallBack.setCallBackSubscriber(&mCallBackListener);
    EXPECT_CALL(mCallBackListener, isEligibleHandle(_)).WillOnce(Return(true));
    EXPECT_CALL(mCallBackListener, processEvent(EQCarCamEvent::EInputUnavailableEvent)).Times(1);

    payload.uint_payload = QCARCAM_INPUT_SIGNAL_LOST;
    mCallBack.onQCarCamEvent(HANDLER, QCARCAM_EVENT_INPUT_SIGNAL, &payload);
}

TEST_F(QCarCamCallbackTest, successfully_available_input_notified)
{
    qcarcam_event_payload_t payload;
    mCallBack.setCallBackSubscriber(&mCallBackListener);
    EXPECT_CALL(mCallBackListener, isEligibleHandle(_)).WillOnce(Return(true));
    EXPECT_CALL(mCallBackListener, processEvent(EQCarCamEvent::EInputAvailableEvent)).Times(1);

    payload.uint_payload = QCARCAM_INPUT_SIGNAL_VALID;
    mCallBack.onQCarCamEvent(HANDLER, QCARCAM_EVENT_INPUT_SIGNAL, &payload);
}

TEST_F(QCarCamCallbackTest, notified_undefined_wrong_event)
{
    qcarcam_event_payload_t payload;
    mCallBack.setCallBackSubscriber(&mCallBackListener);
    EXPECT_CALL(mCallBackListener, isEligibleHandle(_)).WillOnce(Return(true));
    EXPECT_CALL(mCallBackListener, processEvent(EQCarCamEvent::EUndefinedEvent)).Times(1);

    mCallBack.onQCarCamEvent(HANDLER, QCARCAM_EVENT_VENDOR, &payload);
}

TEST_F(QCarCamCallbackTest, notified_undefined_wrong_payload)
{
    qcarcam_event_payload_t payload;
    mCallBack.setCallBackSubscriber(&mCallBackListener);
    EXPECT_CALL(mCallBackListener, isEligibleHandle(_)).WillOnce(Return(true));
    EXPECT_CALL(mCallBackListener, processEvent(EQCarCamEvent::EUndefinedEvent)).Times(1);

    payload.uint_payload = UNDEFINED_INPUT_SIGNAL;
    mCallBack.onQCarCamEvent(HANDLER, QCARCAM_EVENT_INPUT_SIGNAL, &payload);
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
