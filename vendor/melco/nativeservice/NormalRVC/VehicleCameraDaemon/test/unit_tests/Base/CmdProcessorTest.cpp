/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "Base/MockIDiagHandler.h"
#include "DiagService/DiagCmdProcessor.h"

using std::array;
using std::vector;

using ::testing::Return;
using ::testing::ReturnRef;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const array<uint8_t, DIAG_COMMAND_SIZE> SHOW_RVC_SCREEN_COMMAND{{0x2F, 0x51, 0x00, 0x03}};
const array<uint8_t, DIAG_COMMAND_SIZE> HIDE_RVC_SCREEN_COMMAND{{0x2F, 0x51, 0x00, 0x00}};

const vector<uint8_t> INPUT_VIDEO_SETTINGS_POSITIVE_RESPONSE_SHOW{0x6F, 0x51, 0x00, 0x03, 0x01};

const vector<uint8_t> PAYLOAD{0x01, 0x02};
}  // namespace

class CmdProcessorTest : public ::testing::Test {
protected:
    MockIDiagHandler mDiagHandlerOrigin;

    DiagCmdProcessor mCmdProcessor;
};

TEST_F(CmdProcessorTest, call_wrong_listener_test)
{
    EXPECT_CALL(mDiagHandlerOrigin, getCommand())
        .WillRepeatedly(ReturnRef(SHOW_RVC_SCREEN_COMMAND));

    EXPECT_CALL(mDiagHandlerOrigin, process(vector<uint8_t>())).Times(0);

    mCmdProcessor.addListeners({mDiagHandlerOrigin});

    const auto processCommandResponse = mCmdProcessor.processCommand(HIDE_RVC_SCREEN_COMMAND, {});

    EXPECT_FALSE(processCommandResponse.first);
    EXPECT_TRUE(processCommandResponse.second.empty());  // empty vector
}

TEST_F(CmdProcessorTest, call_valid_listener_test)
{
    EXPECT_CALL(mDiagHandlerOrigin, getCommand())
        .WillRepeatedly(ReturnRef(SHOW_RVC_SCREEN_COMMAND));

    EXPECT_CALL(mDiagHandlerOrigin, process(vector<uint8_t>()))
        .Times(1)
        .WillOnce(Return(INPUT_VIDEO_SETTINGS_POSITIVE_RESPONSE_SHOW));

    mCmdProcessor.addListeners({mDiagHandlerOrigin});

    const auto processCommandResponse = mCmdProcessor.processCommand(SHOW_RVC_SCREEN_COMMAND, {});

    EXPECT_TRUE(processCommandResponse.first);
    EXPECT_EQ(processCommandResponse.second, INPUT_VIDEO_SETTINGS_POSITIVE_RESPONSE_SHOW);
}

TEST_F(CmdProcessorTest, payload_test)
{
    EXPECT_CALL(mDiagHandlerOrigin, getCommand())
        .WillRepeatedly(ReturnRef(SHOW_RVC_SCREEN_COMMAND));

    EXPECT_CALL(mDiagHandlerOrigin, process(PAYLOAD))
        .Times(1)
        .WillOnce(Return(INPUT_VIDEO_SETTINGS_POSITIVE_RESPONSE_SHOW));

    mCmdProcessor.addListeners({mDiagHandlerOrigin});

    const auto processCommandResponse =
        mCmdProcessor.processCommand(SHOW_RVC_SCREEN_COMMAND, PAYLOAD);

    EXPECT_TRUE(processCommandResponse.first);
    EXPECT_EQ(processCommandResponse.second, INPUT_VIDEO_SETTINGS_POSITIVE_RESPONSE_SHOW);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
