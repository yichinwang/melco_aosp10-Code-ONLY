/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "QCarCamEventSubscriber.h"
#include "MockIQCarCamEventListener.h"
#include "MockIQCarCamWrapper.h"
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

using ::testing::_;
using ::testing::DoAll;
using ::testing::Return;
using ::testing::SaveArg;

class QCarCamEventSubscriberTest : public ::testing::Test {
protected:
    MockIQCarCamWrapper mQCarCamWrapper;
    MockIQCarCamEventListener mQCarCamEventListener;
    QCarCamEventSubscriber mQCarCamEventSubscriber{mQCarCamWrapper};
};

TEST_F(QCarCamEventSubscriberTest, subscribe_success)
{
    void* callbackParam;

    EXPECT_CALL(mQCarCamWrapper, setCallback(_))
        .WillOnce(DoAll(SaveArg<0>(&callbackParam), Return(true)));
    EXPECT_CALL(mQCarCamWrapper,
                setEventMask(static_cast<qcarcam_event_t>(
                    QCARCAM_EVENT_FRAME_READY | QCARCAM_EVENT_INPUT_SIGNAL | QCARCAM_EVENT_ERROR)))
        .WillOnce(Return(true));

    mQCarCamEventSubscriber.subscribe();

    ASSERT_NE(callbackParam, nullptr);

    // destructor
    EXPECT_CALL(mQCarCamWrapper, setCallback(_)).WillOnce(Return(true));

    EXPECT_CALL(mQCarCamWrapper, setEventMask(static_cast<qcarcam_event_t>(0)))
        .WillOnce(Return(true));
}

TEST_F(QCarCamEventSubscriberTest, subscribe_callback_failed)
{
    void* callbackParam;

    EXPECT_CALL(mQCarCamWrapper, setCallback(_))
        .WillOnce(DoAll(SaveArg<0>(&callbackParam), Return(false)));
    EXPECT_CALL(mQCarCamWrapper,
                setEventMask(static_cast<qcarcam_event_t>(
                    QCARCAM_EVENT_FRAME_READY | QCARCAM_EVENT_INPUT_SIGNAL | QCARCAM_EVENT_ERROR)))
        .Times(0);

    mQCarCamEventSubscriber.subscribe();

    ASSERT_NE(callbackParam, nullptr);

    // destructor
    EXPECT_CALL(mQCarCamWrapper, setCallback(_)).WillOnce(Return(true));

    EXPECT_CALL(mQCarCamWrapper, setEventMask(static_cast<qcarcam_event_t>(0)))
        .WillOnce(Return(true));
}

TEST_F(QCarCamEventSubscriberTest, subscribe_event_failed)
{
    void* callbackParam;

    EXPECT_CALL(mQCarCamWrapper, setCallback(_))
        .Times(2)
        .WillRepeatedly(DoAll(SaveArg<0>(&callbackParam), Return(true)));
    EXPECT_CALL(mQCarCamWrapper,
                setEventMask(static_cast<qcarcam_event_t>(
                    QCARCAM_EVENT_FRAME_READY | QCARCAM_EVENT_INPUT_SIGNAL | QCARCAM_EVENT_ERROR)))
        .WillOnce(Return(false));
    EXPECT_CALL(mQCarCamWrapper, setEventMask(static_cast<qcarcam_event_t>(0)))
        .WillOnce(Return(true));

    mQCarCamEventSubscriber.subscribe();

    ASSERT_EQ(callbackParam, nullptr);

    // destructor
    EXPECT_CALL(mQCarCamWrapper, setCallback(_)).WillOnce(Return(true));

    EXPECT_CALL(mQCarCamWrapper, setEventMask(static_cast<qcarcam_event_t>(0)))
        .WillOnce(Return(true));
}

TEST_F(QCarCamEventSubscriberTest, unsubscribe_success)
{
    void* callbackParam;

    EXPECT_CALL(mQCarCamWrapper, setCallback(_))
        .WillOnce(DoAll(SaveArg<0>(&callbackParam), Return(true)));
    EXPECT_CALL(mQCarCamWrapper, setEventMask(static_cast<qcarcam_event_t>(0)))
        .WillOnce(Return(true));

    mQCarCamEventSubscriber.unsubscribe();

    ASSERT_EQ(callbackParam, nullptr);

    // destructor
    EXPECT_CALL(mQCarCamWrapper, setCallback(_)).WillOnce(Return(true));

    EXPECT_CALL(mQCarCamWrapper, setEventMask(static_cast<qcarcam_event_t>(0)))
        .WillOnce(Return(true));
}

TEST_F(QCarCamEventSubscriberTest, unsubscribe_callback_and_events_failed)
{
    void* callbackParam;

    EXPECT_CALL(mQCarCamWrapper, setCallback(_))
        .WillOnce(DoAll(SaveArg<0>(&callbackParam), Return(false)));
    EXPECT_CALL(mQCarCamWrapper, setEventMask(static_cast<qcarcam_event_t>(0)))
        .WillOnce(Return(false));

    mQCarCamEventSubscriber.unsubscribe();

    ASSERT_EQ(callbackParam, nullptr);

    // destructor
    EXPECT_CALL(mQCarCamWrapper, setCallback(_)).WillOnce(Return(true));

    EXPECT_CALL(mQCarCamWrapper, setEventMask(static_cast<qcarcam_event_t>(0)))
        .WillOnce(Return(true));
}

TEST_F(QCarCamEventSubscriberTest, processEvent_notification_success)
{
    EXPECT_TRUE(mQCarCamEventSubscriber.addListener(mQCarCamEventListener));
    EXPECT_CALL(mQCarCamEventListener, onQCarCamEvent(EQCarCamEvent::EInputAvailableEvent))
        .Times(1);
    mQCarCamEventSubscriber.processEvent(EQCarCamEvent::EInputAvailableEvent);
    EXPECT_TRUE(mQCarCamEventSubscriber.removeListener(mQCarCamEventListener));
}

TEST_F(QCarCamEventSubscriberTest, processEvent_notification_failed_non_listener)
{
    EXPECT_CALL(mQCarCamEventListener, onQCarCamEvent(EQCarCamEvent::EInputAvailableEvent))
        .Times(0);
    mQCarCamEventSubscriber.processEvent(EQCarCamEvent::EInputAvailableEvent);
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
