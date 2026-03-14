/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Camera/CameraHandler/ErrorProcessing/QCarCamEventMonitor.h"
#include "Camera/CameraHandler/ErrorProcessing/MockIQCarCamEventListener.h"
#include "Camera/CameraHandler/MockIQCarCamWrapper.h"

#include <gtest/gtest.h>
#include <qcarcam_types.h>

#include <memory>

using namespace com::mitsubishielectric::ahu::normalrvc;

using ::testing::_;
using ::testing::Mock;
using ::testing::Return;
using ::testing::SaveArg;

class QCarCamEventMonitorTest : public testing::Test {
protected:
    using QCarCamCallback = void (*)(qcarcam_hndl_t, qcarcam_event_t, qcarcam_event_payload_t*);

    QCarCamEventMonitorTest()
        : mEventMonitor{QCarCamEventMonitor::getInstance()}
        , mSubscriber{mEventMonitor}
    {
    }
    void subscribeForEvents()
    {
        EXPECT_CALL(*mQWrapper, setParam(QCARCAM_PARAM_EVENT_MASK, _))
            .WillOnce(DoAll(SaveArg<1>(&mMaskData), Return(QCARCAM_RET_OK)));
        EXPECT_CALL(*mQWrapper, setParam(QCARCAM_PARAM_EVENT_CB, _))
            .WillOnce(DoAll(SaveArg<1>(&mCallbackData), Return(QCARCAM_RET_OK)));

        mSubscriber.subscribe(mQWrapper);

        ASSERT_TRUE(mCallbackData.ptr_value);
        EXPECT_EQ(mMaskData.uint_value,
                  static_cast<unsigned>(QCARCAM_EVENT_FRAME_READY | QCARCAM_EVENT_INPUT_SIGNAL |
                                        QCARCAM_EVENT_ERROR));
    }

    void SetUp() override { ASSERT_TRUE(mQWrapper); }

    QCarCamEventMonitor& mEventMonitor;
    IQCarCamEventSubscriber& mSubscriber;
    std::shared_ptr<MockIQCarCamWrapper> mQWrapper = std::make_shared<MockIQCarCamWrapper>();
    qcarcam_param_value_t mCallbackData, mMaskData;
};

TEST_F(QCarCamEventMonitorTest, subscribe)
{
    subscribeForEvents();

    EXPECT_CALL(*mQWrapper, setParam(QCARCAM_PARAM_EVENT_MASK, _))
        .WillRepeatedly(DoAll(SaveArg<1>(&mMaskData), Return(QCARCAM_RET_TIMEOUT)));
    EXPECT_CALL(*mQWrapper, setParam(QCARCAM_PARAM_EVENT_CB, _))
        .WillRepeatedly(DoAll(SaveArg<1>(&mCallbackData), Return(QCARCAM_RET_OK)));

    mSubscriber.subscribe(mQWrapper);

    EXPECT_CALL(*mQWrapper, setParam(QCARCAM_PARAM_EVENT_CB, _))
        .WillOnce(DoAll(SaveArg<1>(&mCallbackData), Return(QCARCAM_RET_TIMEOUT)));

    mSubscriber.subscribe(mQWrapper);
}

TEST_F(QCarCamEventMonitorTest, unsubscribe)
{
    EXPECT_CALL(*mQWrapper, setParam(QCARCAM_PARAM_EVENT_MASK, _))
        .WillOnce(DoAll(SaveArg<1>(&mMaskData), Return(QCARCAM_RET_OK)));
    EXPECT_CALL(*mQWrapper, setParam(QCARCAM_PARAM_EVENT_CB, _))
        .WillOnce(DoAll(SaveArg<1>(&mCallbackData), Return(QCARCAM_RET_OK)));

    mSubscriber.unsubscribe(mQWrapper);

    EXPECT_CALL(*mQWrapper, setParam(QCARCAM_PARAM_EVENT_CB, _))
        .WillOnce(DoAll(SaveArg<1>(&mMaskData), Return(QCARCAM_RET_OK)));
    EXPECT_CALL(*mQWrapper, setParam(QCARCAM_PARAM_EVENT_MASK, _))
        .WillRepeatedly(DoAll(SaveArg<1>(&mCallbackData), Return(QCARCAM_RET_TIMEOUT)));

    mSubscriber.unsubscribe(mQWrapper);

    EXPECT_CALL(*mQWrapper, setParam(QCARCAM_PARAM_EVENT_CB, _))
        .WillOnce(DoAll(SaveArg<1>(&mCallbackData), Return(QCARCAM_RET_TIMEOUT)));

    mSubscriber.unsubscribe(mQWrapper);

    EXPECT_FALSE(mCallbackData.ptr_value);
    EXPECT_EQ(mMaskData.uint_value, 0u);
}

TEST_F(QCarCamEventMonitorTest, add_removeEventListener)
{
    MockIQCarCamEventListener listener;
    mEventMonitor.addEventListener(mQWrapper, listener);

    subscribeForEvents();

    auto callbackFunc = reinterpret_cast<QCarCamCallback>(mCallbackData.ptr_value);

    qcarcam_hndl_t handle = reinterpret_cast<void*>(0xABCD);
    qcarcam_event_t eventId = QCARCAM_EVENT_ERROR;
    qcarcam_event_payload_t payload{10u, {}, {}};

    EXPECT_CALL(listener, onQCarCamEvent(eventId, payload.uint_payload));
    EXPECT_CALL(*mQWrapper, isEqual(handle)).WillOnce(Return(true));

    callbackFunc(handle, eventId, &payload);

    mEventMonitor.removeEventListener(mQWrapper, listener);

    EXPECT_CALL(listener, onQCarCamEvent(eventId, payload.uint_payload)).Times(0);
    EXPECT_CALL(*mQWrapper, isEqual(handle)).Times(0);

    callbackFunc(handle, eventId, &payload);
}

TEST_F(QCarCamEventMonitorTest, add_removeEventListener_invalid_handle)
{
    MockIQCarCamEventListener listener;
    mEventMonitor.addEventListener(mQWrapper, listener);

    EXPECT_CALL(listener, onQCarCamEvent(_, _)).Times(0);
    mEventMonitor.addEventListener(mQWrapper, listener);

    subscribeForEvents();

    auto callbackFunc = reinterpret_cast<QCarCamCallback>(mCallbackData.ptr_value);

    qcarcam_hndl_t handle = reinterpret_cast<void*>(0xABCD);
    qcarcam_event_t eventId = QCARCAM_EVENT_ERROR;
    qcarcam_event_payload_t payload{10u, {}, {}};

    EXPECT_CALL(listener, onQCarCamEvent(_, _)).Times(0);
    EXPECT_CALL(*mQWrapper, isEqual(handle)).WillOnce(Return(false));

    callbackFunc(handle, eventId, &payload);

    mEventMonitor.removeEventListener(mQWrapper, listener);
}

TEST_F(QCarCamEventMonitorTest, Destructor_test)
{
    MockIQCarCamEventListener first_listener;
    MockIQCarCamEventListener second_listener;

    EXPECT_CALL(*mQWrapper, isEqual(_)).Times(0);
    EXPECT_CALL(*mQWrapper, setParam(_, _)).WillRepeatedly(Return(QCARCAM_RET_OK));
    mEventMonitor.addEventListener(mQWrapper, first_listener);
    mEventMonitor.addEventListener(mQWrapper, second_listener);
    mEventMonitor.removeEventListener(mQWrapper, second_listener);
}
