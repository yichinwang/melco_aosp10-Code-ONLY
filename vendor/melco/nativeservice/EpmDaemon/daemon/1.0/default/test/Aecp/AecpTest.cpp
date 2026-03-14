/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Aecp.h"
#include "Defs.h"

#include "MockAecpLogger.h"
#include "MockIAecpResponseHandler.h"
#include "MockIAecpSequenceIdGenerator.h"
#include "MockIAecpTimeoutControl.h"
#include "MockIAvtpSocket.h"
#include "MockLoggingConfig.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace {

constexpr uint16_t STATUS_IN_PROGRESS = 9;

}  // namespace

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

using ::testing::_;
using ::testing::NiceMock;
using ::testing::Return;
using ::testing::SaveArg;
using ::testing::Test;

/**
 * AecpTest - class to test Aecp.
 */
class AecpTest : public Test {
public:
    AecpTest()
        : mAecp{mAvtpSocketMock, mTimeoutControl, mResponseTimeoutControl, mLoggingConfig,
                mAecpLogger}
    {
    }

protected:
    virtual ~AecpTest() override;

    NiceMock<MockIAvtpSocket> mAvtpSocketMock;
    NiceMock<MockIAecpTimeoutControl> mTimeoutControl;
    NiceMock<MockIAecpTimeoutControl> mResponseTimeoutControl;
    NiceMock<MockLoggingConfig> mLoggingConfig;
    NiceMock<MockAecpLogger> mAecpLogger;

    Aecp mAecp;

    MockIAecpResponseHandler mListener;
};

AecpTest::~AecpTest() {}

TEST_F(AecpTest, SendTest)
{
    const uint16_t sequenceId{456};
    const AecpHeader aecpHeader{.sequenceId = sequenceId};
    const std::vector<uint8_t> data = {1, 2, 3};

    EXPECT_CALL(mTimeoutControl, createTask_rvr(sequenceId, DEFAULT_AVDECC_TIMEOUT, _)).Times(1);
    EXPECT_CALL(mAvtpSocketMock, send(_)).Times(1);

    mAecp.send(aecpHeader, data, DEFAULT_AVDECC_TIMEOUT);
}

TEST_F(AecpTest, SendResponseTimeoutTest)
{
    const uint16_t sequenceId{456};
    const AecpHeader aecpHeader{.sequenceId = sequenceId};
    const std::vector<uint8_t> data = {1, 2, 3};

    EXPECT_CALL(mResponseTimeoutControl, createTask_rvr(sequenceId, RESPONSE_AVDECC_TIMEOUT, _))
        .Times(1);
    EXPECT_CALL(mTimeoutControl, createTask_rvr(sequenceId, DEFAULT_AVDECC_TIMEOUT, _)).Times(1);
    EXPECT_CALL(mAvtpSocketMock, send(_)).Times(1);

    mAecp.send(aecpHeader, data, DEFAULT_AVDECC_TIMEOUT, RESPONSE_AVDECC_TIMEOUT);
}

TEST_F(AecpTest, send_loggingEnabled)
{
    ON_CALL(mLoggingConfig, isLoggingEnabled()).WillByDefault(Return(true));

    EXPECT_CALL(mAecpLogger, logOutcomingPacket(_, _)).Times(1);

    mAecp.send({}, {}, DEFAULT_AVDECC_TIMEOUT);
}

TEST_F(AecpTest, send_loggingDisabled)
{
    ON_CALL(mLoggingConfig, isLoggingEnabled()).WillByDefault(Return(false));

    EXPECT_CALL(mAecpLogger, logOutcomingPacket(_, _)).Times(0);

    mAecp.send({}, {}, DEFAULT_AVDECC_TIMEOUT);
}

TEST_F(AecpTest, SubscribeListenerIsNotSubscribed)
{
    const uint16_t flagCommand = 1;

    mAecp.subscribe(flagCommand, mListener);
}

TEST_F(AecpTest, SubscribeListenerIsSubscribed)
{
    const uint16_t flagCommand = 1;
    MockIAecpResponseHandler listener1;
    MockIAecpResponseHandler listener2;

    mAecp.subscribe(flagCommand, listener1);
    mAecp.subscribe(flagCommand, listener2);
}

TEST_F(AecpTest, OnReceiveDataSizeIsLowerThanAecpHeader)
{
    const uint16_t flagCommand = 1;
    const uint8_t status = 1;
    const std::vector<uint8_t> data = {1};

    EXPECT_CALL(mListener, onReceive(_, _, _)).Times(0);

    mAecp.subscribe(flagCommand, mListener);
    mAecp.onReceive(status, data);
}

TEST_F(AecpTest, OnReceiveWithoutHandlers)
{
    const uint8_t status = 1;
    const std::vector<uint8_t> data(16, 1);

    EXPECT_CALL(mListener, onReceive(_, _, _)).Times(0);

    mAecp.onReceive(status, data);
}

TEST_F(AecpTest, OnReceiveHandlerReceivesData_StatusSuccess)
{
    const uint16_t flagCommand = 257;
    const uint8_t status = 0;
    const std::vector<uint8_t> data(16, 1);

    EXPECT_CALL(mListener, onReceive(_, _, _)).Times(1);

    mAecp.subscribe(flagCommand, mListener);
    mAecp.onReceive(status, data);
}

TEST_F(AecpTest, OnReceiveHandlerReceivesData_withFlagEqToOne)
{
    const uint16_t flagCommand = 0x7fff;
    const uint8_t status = 0;
    const std::vector<uint8_t> data(16, 0xff);

    EXPECT_CALL(mListener, onReceive(_, _, _)).Times(1);

    mAecp.subscribe(flagCommand, mListener);
    mAecp.onReceive(status, data);
}

TEST_F(AecpTest, OnReceive_statusTimeout)
{
    const std::vector<uint8_t> data(16, 1);

    EXPECT_CALL(mTimeoutControl, rescheduleTask(_)).Times(1);
    mAecp.onReceive(STATUS_IN_PROGRESS, data);
}

TEST_F(AecpTest, OnTimeout_withExistHandler)
{
    const uint16_t flagCommand{123};
    const uint16_t sequenceId{456};

    const AecpHeader header{.flagCommand = flagCommand, .sequenceId = sequenceId};
    const std::vector<uint8_t> data = {1, 2, 3};

    std::function<void()> callbackPtr;

    mAecp.subscribe(flagCommand, mListener);
    EXPECT_CALL(mTimeoutControl, createTask_rvr(sequenceId, DEFAULT_AVDECC_TIMEOUT, _))
        .WillOnce(SaveArg<2>(&callbackPtr));
    mAecp.send(header, data, DEFAULT_AVDECC_TIMEOUT);

    EXPECT_CALL(mResponseTimeoutControl, terminateTask(header.sequenceId)).Times(1);
    EXPECT_CALL(mListener, onTimeout(_)).Times(1);
    callbackPtr();
}

TEST_F(AecpTest, OnTimeout_withoutHandler)
{
    const uint16_t flagCommand{123};
    const uint16_t sequenceId{456};

    const AecpHeader header{.flagCommand = flagCommand, .sequenceId = sequenceId};
    const std::vector<uint8_t> data = {1, 2, 3};

    std::function<void()> callbackPtr;

    EXPECT_CALL(mTimeoutControl, createTask_rvr(sequenceId, DEFAULT_AVDECC_TIMEOUT, _))
        .WillOnce(SaveArg<2>(&callbackPtr));
    mAecp.send(header, data, DEFAULT_AVDECC_TIMEOUT);

    EXPECT_CALL(mResponseTimeoutControl, terminateTask(header.sequenceId)).Times(1);
    EXPECT_CALL(mListener, onTimeout(_)).Times(0);
    callbackPtr();
}

TEST_F(AecpTest, OnResponseTimeout_withExistHandler)
{
    const uint16_t flagCommand{123};
    const uint16_t sequenceId{456};

    const AecpHeader header{.flagCommand = flagCommand, .sequenceId = sequenceId};
    const std::vector<uint8_t> data = {1, 2, 3};

    std::function<void()> callbackPtr;

    mAecp.subscribe(flagCommand, mListener);
    EXPECT_CALL(mResponseTimeoutControl, createTask_rvr(sequenceId, RESPONSE_AVDECC_TIMEOUT, _))
        .WillOnce(SaveArg<2>(&callbackPtr));
    mAecp.send(header, data, DEFAULT_AVDECC_TIMEOUT, RESPONSE_AVDECC_TIMEOUT);

    EXPECT_CALL(mTimeoutControl, terminateTask(header.sequenceId)).Times(1);
    EXPECT_CALL(mListener, onTimeout(_)).Times(1);
    callbackPtr();
}

TEST_F(AecpTest, OnResponseTimeout_withoutHandler)
{
    const uint16_t flagCommand{123};
    const uint16_t sequenceId{456};

    const AecpHeader header{.flagCommand = flagCommand, .sequenceId = sequenceId};
    const std::vector<uint8_t> data = {1, 2, 3};

    std::function<void()> callbackPtr;

    EXPECT_CALL(mResponseTimeoutControl, createTask_rvr(sequenceId, RESPONSE_AVDECC_TIMEOUT, _))
        .WillOnce(SaveArg<2>(&callbackPtr));
    mAecp.send(header, data, DEFAULT_AVDECC_TIMEOUT, RESPONSE_AVDECC_TIMEOUT);

    EXPECT_CALL(mTimeoutControl, terminateTask(header.sequenceId)).Times(1);
    EXPECT_CALL(mListener, onTimeout(_)).Times(0);
    callbackPtr();
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
