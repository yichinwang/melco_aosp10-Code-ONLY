/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComInteraction/CpuComClient.h"
#include "Base/Dispatcher/MockIDispatcher.h"
#include "Base/Dispatcher/MockIDispatcherFactory.h"
#include "CpuComInteraction/CpuComInteractionConstants.h"
#include "CpuComInteraction/InteractionStatusHandler.h"
#include "CpuComInteraction/MockICpuComHandler.h"
#include "CpuComInteraction/ReverseGearHandler.h"
#include "CpuComInteraction/ShiftLeverPositionHandler.h"
#include "CpuComm/MockICpuCom.h"
#include "DTC/DTCClearNotificationHandler.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>
#include <mock_CpuCom.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using testing::_;
using testing::NiceMock;
using testing::Return;

using namespace std::chrono_literals;

class CpuComClientTest : public ::testing::Test {
protected:
    NiceMock<MockICpuComHandler> mReverseGearHandler;
    NiceMock<MockICpuComHandler> mShiftLeverPositionHandler;
    NiceMock<MockICpuComHandler> mIgnStatusHandler;
    NiceMock<MockICpuComHandler> mDtcClearHandler;

    std::shared_ptr<cpucom::mock_ICpuCom> mMockICpuCom;
    CpuComProxy mCpuComProxyValid;
    CpuComProxy mCpuComProxyInvalid;

    MockIDispatcherFactory mDispatcherFactory;
    MockIDispatcher* mDispatcher;

    std::unique_ptr<CpuComClient> mCpuComClientValid;
    std::unique_ptr<CpuComClient> mCpuComClientInvalid;
    std::unique_ptr<CpuComClient> mCpuComClientNoSeparateThread;

    void makeExpectationsOnActivate()
    {
        // On activation:
        EXPECT_CALL(*mMockICpuCom, subscribe(mReverseGearHandler.getCommand(), _)).Times(1);
        EXPECT_CALL(*mMockICpuCom, subscribe(mShiftLeverPositionHandler.getCommand(), _)).Times(1);
        EXPECT_CALL(*mMockICpuCom, subscribe(mIgnStatusHandler.getCommand(), _)).Times(1);
        EXPECT_CALL(*mMockICpuCom, subscribe(mDtcClearHandler.getCommand(), _)).Times(1);

        // On deactivation during destruction:
        EXPECT_CALL(*mMockICpuCom, unsubscribe(mReverseGearHandler.getCommand(), _)).Times(1);
        EXPECT_CALL(*mMockICpuCom, unsubscribe(mShiftLeverPositionHandler.getCommand(), _))
            .Times(1);
        EXPECT_CALL(*mMockICpuCom, unsubscribe(mIgnStatusHandler.getCommand(), _)).Times(1);
        EXPECT_CALL(*mMockICpuCom, unsubscribe(mDtcClearHandler.getCommand(), _)).Times(1);

        // On activation & destruction:
        EXPECT_CALL(*mMockICpuCom, setErrorCallback(_)).Times(2);

        EXPECT_CALL(*mMockICpuCom, send(mReverseGearHandler.getRequestCommand(), _)).Times(1);
        EXPECT_CALL(*mMockICpuCom, send(mShiftLeverPositionHandler.getRequestCommand(), _))
            .Times(1);
        EXPECT_CALL(*mMockICpuCom, send(mIgnStatusHandler.getRequestCommand(), _)).Times(1);
        EXPECT_CALL(*mMockICpuCom, send(mDtcClearHandler.getRequestCommand(), _)).Times(0);
    }

public:
    CpuComClientTest()
        : mReverseGearHandler{REVERSE_GEAR_NOTIFICATION, REVERSE_GEAR_REQUEST}
        , mShiftLeverPositionHandler{SHIFT_LEVER_POSITION_NOTIFICATION,
                                     SHIFT_LEVER_POSITION_REQUEST}
        , mIgnStatusHandler{INTERACTION_STATUS_NOTIFICATION, INTERACTION_STATUS_REQUEST}
        , mDtcClearHandler{DTC_CLEAR_NOTIFICATION, NA_REQUEST}

        , mMockICpuCom{getMockICpuCom()}
        , mCpuComProxyValid{cpucom::ICpuCom::create()}
        , mCpuComProxyInvalid{nullptr}
        , mDispatcher{new MockIDispatcher()}
    {
    }

    void SetUp() override
    {
        EXPECT_CALL(mDispatcherFactory, createDispatcher())
            .WillOnce(Return(::testing::ByMove(std::unique_ptr<IDispatcher>{mDispatcher})));
        mCpuComClientValid = std::make_unique<CpuComClient>(mCpuComProxyValid, mDispatcherFactory);

        EXPECT_CALL(mDispatcherFactory, createDispatcher())
            .WillOnce(Return(::testing::ByMove(std::unique_ptr<IDispatcher>{nullptr})));
        mCpuComClientInvalid =
            std::make_unique<CpuComClient>(mCpuComProxyInvalid, mDispatcherFactory);

        EXPECT_CALL(mDispatcherFactory, createDispatcher())
            .WillOnce(Return(::testing::ByMove(std::unique_ptr<IDispatcher>{nullptr})));
        mCpuComClientNoSeparateThread =
            std::make_unique<CpuComClient>(mCpuComProxyValid, mDispatcherFactory);

        mReverseGearHandler.delegateCalls();
        mShiftLeverPositionHandler.delegateCalls();
        mIgnStatusHandler.delegateCalls();
        mDtcClearHandler.delegateCalls();

        mCpuComClientValid->addListeners(
            {mReverseGearHandler, mShiftLeverPositionHandler, mIgnStatusHandler, mDtcClearHandler});
        mCpuComClientInvalid->addListeners(
            {mReverseGearHandler, mShiftLeverPositionHandler, mIgnStatusHandler, mDtcClearHandler});
        mCpuComClientNoSeparateThread->addListeners(
            {mReverseGearHandler, mShiftLeverPositionHandler, mIgnStatusHandler, mDtcClearHandler});
    }
};

TEST_F(CpuComClientTest, activate_ClientIsValid)
{
    makeExpectationsOnActivate();
    ASSERT_TRUE(mCpuComClientValid->activate());
}

TEST_F(CpuComClientTest, activate_ClientIsInvalid)
{
    ASSERT_FALSE(mCpuComClientInvalid->activate());
}

TEST_F(CpuComClientTest, deactivate_Subscribed)
{
    makeExpectationsOnActivate();

    mCpuComClientValid->activate();
    mCpuComClientValid->deactivate();
}

TEST_F(CpuComClientTest, deactivate_NotSubscribed)
{
    EXPECT_CALL(*mMockICpuCom, unsubscribe(mReverseGearHandler.getCommand(), _)).Times(0);
    EXPECT_CALL(*mMockICpuCom, unsubscribe(mShiftLeverPositionHandler.getCommand(), _)).Times(0);
    EXPECT_CALL(*mMockICpuCom, unsubscribe(mIgnStatusHandler.getCommand(), _)).Times(0);
    EXPECT_CALL(*mMockICpuCom, unsubscribe(mDtcClearHandler.getCommand(), _)).Times(0);
    EXPECT_CALL(*mMockICpuCom, setErrorCallback(_)).Times(0);

    mCpuComClientValid->deactivate();
}

TEST_F(CpuComClientTest, sendRequests_Subscribed)
{
    makeExpectationsOnActivate();
    mCpuComClientValid->activate();

    EXPECT_CALL(*mMockICpuCom, send(mReverseGearHandler.getRequestCommand(), _)).Times(1);
    EXPECT_CALL(*mMockICpuCom, send(mShiftLeverPositionHandler.getRequestCommand(), _)).Times(1);
    EXPECT_CALL(*mMockICpuCom, send(mIgnStatusHandler.getRequestCommand(), _)).Times(1);
    EXPECT_CALL(*mMockICpuCom, send(mDtcClearHandler.getRequestCommand(), _)).Times(0);

    ASSERT_TRUE(mCpuComClientValid->sendRequests());
}

TEST_F(CpuComClientTest, sendRequests_NotSubscribed)
{
    EXPECT_CALL(*mMockICpuCom, send(mReverseGearHandler.getRequestCommand(), _)).Times(0);
    EXPECT_CALL(*mMockICpuCom, send(mShiftLeverPositionHandler.getRequestCommand(), _)).Times(0);
    EXPECT_CALL(*mMockICpuCom, send(mIgnStatusHandler.getRequestCommand(), _)).Times(0);
    EXPECT_CALL(*mMockICpuCom, send(mDtcClearHandler.getRequestCommand(), _)).Times(0);

    ASSERT_FALSE(mCpuComClientValid->sendRequests());
}

TEST_F(CpuComClientTest, onReceiveCommand)
{
    makeExpectationsOnActivate();
    ASSERT_TRUE(mCpuComClientValid->activate());

    mDispatcher->delegateCalls();

    std::vector<uint8_t> commandData{0};

    EXPECT_CALL(mReverseGearHandler, process(commandData)).WillOnce(Return(true));
    EXPECT_CALL(*mDispatcher, RunAsync(0us, _));
    mCpuComClientValid->onReceiveCommand(REVERSE_GEAR_NOTIFICATION, commandData);
    mDispatcher->run();

    EXPECT_CALL(mShiftLeverPositionHandler, process(commandData)).WillOnce(Return(true));
    EXPECT_CALL(*mDispatcher, RunAsync(0us, _));
    mCpuComClientValid->onReceiveCommand(SHIFT_LEVER_POSITION_NOTIFICATION, commandData);
    mDispatcher->run();

    EXPECT_CALL(mIgnStatusHandler, process(commandData)).WillOnce(Return(true));
    EXPECT_CALL(*mDispatcher, RunAsync(0us, _));
    mCpuComClientValid->onReceiveCommand(INTERACTION_STATUS_NOTIFICATION, commandData);
    mDispatcher->run();

    EXPECT_CALL(mDtcClearHandler, process(commandData)).WillOnce(Return(true));
    EXPECT_CALL(*mDispatcher, RunAsync(0us, _));
    mCpuComClientValid->onReceiveCommand(DTC_CLEAR_NOTIFICATION, commandData);
    mDispatcher->run();
}

TEST_F(CpuComClientTest, onReceiveCommandNoSeparateThread)
{
    makeExpectationsOnActivate();
    ASSERT_TRUE(mCpuComClientNoSeparateThread->activate());

    std::vector<uint8_t> commandData{0};

    EXPECT_CALL(mReverseGearHandler, process(commandData)).WillOnce(Return(true));
    EXPECT_CALL(mShiftLeverPositionHandler, process(commandData)).WillOnce(Return(true));
    EXPECT_CALL(mIgnStatusHandler, process(commandData)).WillOnce(Return(true));
    EXPECT_CALL(mDtcClearHandler, process(commandData)).WillOnce(Return(true));

    mCpuComClientNoSeparateThread->onReceiveCommand(REVERSE_GEAR_NOTIFICATION, commandData);
    mCpuComClientNoSeparateThread->onReceiveCommand(SHIFT_LEVER_POSITION_NOTIFICATION, commandData);
    mCpuComClientNoSeparateThread->onReceiveCommand(INTERACTION_STATUS_NOTIFICATION, commandData);
    mCpuComClientNoSeparateThread->onReceiveCommand(DTC_CLEAR_NOTIFICATION, commandData);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
