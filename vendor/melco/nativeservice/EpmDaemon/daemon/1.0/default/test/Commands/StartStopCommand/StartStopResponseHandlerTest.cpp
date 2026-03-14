/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "StartStopResponseHandler.h"
#include "MockResultNotifier.h"
#include "StartStopCommon.h"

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
using ::testing::Test;

class StartStopResponseHandlerTest : public Test {
public:
    StartStopResponseHandlerTest()
        : mStartStopResponseHandler{mMockResultNotifier}
    {
    }

protected:
    ~StartStopResponseHandlerTest();

    MockResultNotifier mMockResultNotifier;
    StartStopResponseHandler mStartStopResponseHandler;
};

StartStopResponseHandlerTest::~StartStopResponseHandlerTest() {}

TEST_F(StartStopResponseHandlerTest, ResponseHandlerCallOnStartNoError)
{
    EXPECT_CALL(mMockResultNotifier, onStartAudioStreamResult(EStartStopStreamResult::NO_ERROR));
    mStartStopResponseHandler.onReceive(0, AecpHeader{.flagCommand = START_STREAM_FLAG_COMMAND},
                                        std::vector<uint8_t>{});
}

TEST_F(StartStopResponseHandlerTest, ResponseHandlerCallOnStopNoError)
{
    EXPECT_CALL(mMockResultNotifier, onStopAudioStreamResult(EStartStopStreamResult::NO_ERROR));
    mStartStopResponseHandler.onReceive(0, AecpHeader{.flagCommand = STOP_STREAM_FLAG_COMMAND},
                                        std::vector<uint8_t>{});
}

TEST_F(StartStopResponseHandlerTest, ResponseHandlerCallOnStartError)
{
    EXPECT_CALL(mMockResultNotifier,
                onStartAudioStreamResult(EStartStopStreamResult::LAN9360_RESPONSES_ERROR));
    mStartStopResponseHandler.onReceive(1, AecpHeader{.flagCommand = START_STREAM_FLAG_COMMAND},
                                        std::vector<uint8_t>{});
}

TEST_F(StartStopResponseHandlerTest, ResponseHandlerCallOnStopError)
{
    EXPECT_CALL(mMockResultNotifier,
                onStopAudioStreamResult(EStartStopStreamResult::LAN9360_RESPONSES_ERROR));
    mStartStopResponseHandler.onReceive(1, AecpHeader{.flagCommand = STOP_STREAM_FLAG_COMMAND},
                                        std::vector<uint8_t>{});
}

TEST_F(StartStopResponseHandlerTest, ResponseHandlerCallNothing)
{
    EXPECT_CALL(mMockResultNotifier, onStopAudioStreamResult(_)).Times(0);
    EXPECT_CALL(mMockResultNotifier, onStartAudioStreamResult(_)).Times(0);
    mStartStopResponseHandler.onReceive(0, AecpHeader{.flagCommand = 0}, std::vector<uint8_t>{});
}

TEST_F(StartStopResponseHandlerTest, ResponseHandlerReceivesMaskedStartStreamCommand)
{
    uint16_t flagCommandWithHighBite = 0x8022;
    EXPECT_CALL(mMockResultNotifier, onStartAudioStreamResult(EStartStopStreamResult::NO_ERROR));
    mStartStopResponseHandler.onReceive(0, AecpHeader{.flagCommand = flagCommandWithHighBite},
                                        std::vector<uint8_t>{});
}

TEST_F(StartStopResponseHandlerTest, ResponseHandlerReceivesMaskedStopStreamCommand)
{
    uint16_t flagCommandWithHighBite = 0x8023;
    EXPECT_CALL(mMockResultNotifier, onStopAudioStreamResult(EStartStopStreamResult::NO_ERROR));
    mStartStopResponseHandler.onReceive(0, AecpHeader{.flagCommand = flagCommandWithHighBite},
                                        std::vector<uint8_t>{});
}

TEST_F(StartStopResponseHandlerTest, ResponseHandlerWithTimeoutCallOnStartStreamingCommandFailed)
{
    EXPECT_CALL(mMockResultNotifier,
                onStartAudioStreamResult(EStartStopStreamResult::LAN9360_RESPONSES_ERROR));
    mStartStopResponseHandler.onTimeout(AecpHeader{.flagCommand = START_STREAM_FLAG_COMMAND});
}

TEST_F(StartStopResponseHandlerTest, ResponseHandlerWithTimeoutCallOnStopStreamingCommandFailed)
{
    EXPECT_CALL(mMockResultNotifier,
                onStopAudioStreamResult(EStartStopStreamResult::LAN9360_RESPONSES_ERROR));
    mStartStopResponseHandler.onTimeout(AecpHeader{.flagCommand = STOP_STREAM_FLAG_COMMAND});
}

TEST_F(StartStopResponseHandlerTest, ResponseHandlerWithTimeoutCallNothing)
{
    EXPECT_CALL(mMockResultNotifier, onStopAudioStreamResult(_)).Times(0);
    EXPECT_CALL(mMockResultNotifier, onStartAudioStreamResult(_)).Times(0);
    mStartStopResponseHandler.onTimeout(AecpHeader{.flagCommand = 0});
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
