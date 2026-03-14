/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "StartStopCommandSender.h"
#include "StartStopCommon.h"

#include "Defs.h"
#include "MockAecpSender.h"
#include "MockIAecpSequenceIdGenerator.h"
#include "MockResultNotifier.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

using ::testing::_;
using ::testing::Matcher;
using ::testing::Return;
using ::testing::Test;

MATCHER_P(StartStopCommandEqual, comm, "")
{
    return arg.flagCommand == comm.flagCommand && arg.descriptorType == comm.descriptorType &&
           arg.descriptorIndex == comm.descriptorIndex;
}

class StartStopCommandSenderTest : public Test {
public:
    StartStopCommandSenderTest()
        : mStartStopCommandSender{mMockAecpSender, mMockAecpSequenceGenerator, mMockResultNotifier}
    {
    }

protected:
    ~StartStopCommandSenderTest();

    MockAecpSender mMockAecpSender;
    MockIAecpSequenceIdGenerator mMockAecpSequenceGenerator;
    MockResultNotifier mMockResultNotifier;
    StartStopCommandSender mStartStopCommandSender;
};

StartStopCommandSenderTest::~StartStopCommandSenderTest() {}

TEST_F(StartStopCommandSenderTest, sendStartCommandExpectStartHeader)
{
    constexpr AecpHeader AECP_START_HEADER = {
        .flagCommand = START_STREAM_FLAG_COMMAND,
        .descriptorType = AAF_TALKER_DESCRIPTOR_TYPE,
        .descriptorIndex = AAF_TALKER_DESCRIPTOR_INDEX,
    };

    ON_CALL(mMockAecpSender, send(_, _, _, _, _)).WillByDefault(Return(true));

    EXPECT_CALL(mMockAecpSender,
                send(StartStopCommandEqual(AECP_START_HEADER), std::vector<uint8_t>{},
                     DEFAULT_AVDECC_TIMEOUT, RESPONSE_AVDECC_TIMEOUT, true))
        .Times(1);
    EXPECT_CALL(mMockResultNotifier, onStopAudioStreamResult(_)).Times(0);

    mStartStopCommandSender.sendStart();
}

TEST_F(StartStopCommandSenderTest, sendStopCommandExpectStopHeader)
{
    constexpr AecpHeader AECP_STOP_HEADER = {
        .flagCommand = STOP_STREAM_FLAG_COMMAND,
        .descriptorType = AAF_TALKER_DESCRIPTOR_TYPE,
        .descriptorIndex = AAF_TALKER_DESCRIPTOR_INDEX,
    };

    ON_CALL(mMockAecpSender, send(_, _, _, _, _)).WillByDefault(Return(true));

    EXPECT_CALL(mMockAecpSender,
                send(StartStopCommandEqual(AECP_STOP_HEADER), std::vector<uint8_t>{},
                     DEFAULT_AVDECC_TIMEOUT, RESPONSE_AVDECC_TIMEOUT, true))
        .Times(1);
    EXPECT_CALL(mMockResultNotifier, onStopAudioStreamResult(_)).Times(0);

    mStartStopCommandSender.sendStop();
}

TEST_F(StartStopCommandSenderTest, sendStartCommandFailure)
{
    constexpr AecpHeader AECP_START_HEADER = {
        .flagCommand = START_STREAM_FLAG_COMMAND,
        .descriptorType = AAF_TALKER_DESCRIPTOR_TYPE,
        .descriptorIndex = AAF_TALKER_DESCRIPTOR_INDEX,
    };
    auto startStreamResult = EStartStopStreamResult::START_STOP_STREAMING_CMD_FAILED;

    ON_CALL(mMockAecpSender, send(_, _, _, _, _)).WillByDefault(Return(false));

    EXPECT_CALL(mMockAecpSender,
                send(StartStopCommandEqual(AECP_START_HEADER), std::vector<uint8_t>{},
                     DEFAULT_AVDECC_TIMEOUT, RESPONSE_AVDECC_TIMEOUT, true))
        .Times(1);
    EXPECT_CALL(mMockResultNotifier, onStartAudioStreamResult(startStreamResult)).Times(1);

    mStartStopCommandSender.sendStart();
}

TEST_F(StartStopCommandSenderTest, sendStopCommandFailure)
{
    constexpr AecpHeader AECP_STOP_HEADER = {
        .flagCommand = STOP_STREAM_FLAG_COMMAND,
        .descriptorType = AAF_TALKER_DESCRIPTOR_TYPE,
        .descriptorIndex = AAF_TALKER_DESCRIPTOR_INDEX,
    };
    auto stopStreamResult = EStartStopStreamResult::START_STOP_STREAMING_CMD_FAILED;

    ON_CALL(mMockAecpSender, send(_, _, _, _, _)).WillByDefault(Return(false));

    EXPECT_CALL(mMockAecpSender,
                send(StartStopCommandEqual(AECP_STOP_HEADER), std::vector<uint8_t>{},
                     DEFAULT_AVDECC_TIMEOUT, RESPONSE_AVDECC_TIMEOUT, true))
        .Times(1);
    EXPECT_CALL(mMockResultNotifier, onStopAudioStreamResult(stopStreamResult)).Times(1);

    mStartStopCommandSender.sendStop();
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
