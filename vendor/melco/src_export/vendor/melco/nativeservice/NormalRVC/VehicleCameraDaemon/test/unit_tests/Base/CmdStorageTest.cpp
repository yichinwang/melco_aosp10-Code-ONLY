/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "Base/MockIDiagHandler.h"
#include "DiagService/DiagCmdProcessor.h"

using std::array;
using std::vector;

using ::testing::InSequence;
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

class CmdStorageTest : public ::testing::Test {
protected:
    MockIDiagHandler mDiagHandlerOrigin;
    MockIDiagHandler mDiagHandlerCopy;

    DiagCmdProcessor mCmdProcessor;
};

TEST_F(CmdStorageTest, add_valid_listeners_test)
{
    EXPECT_CALL(mDiagHandlerOrigin, getCommand())
        .WillRepeatedly(ReturnRef(SHOW_RVC_SCREEN_COMMAND));
    EXPECT_CALL(mDiagHandlerCopy, getCommand()).WillRepeatedly(ReturnRef(HIDE_RVC_SCREEN_COMMAND));
    {
        InSequence seq;
        EXPECT_CALL(mDiagHandlerOrigin, process(vector<uint8_t>())).Times(1);
        EXPECT_CALL(mDiagHandlerCopy, process(vector<uint8_t>())).Times(1);
    }
    mCmdProcessor.addListeners({mDiagHandlerOrigin, mDiagHandlerCopy});

    mCmdProcessor.processCommand(SHOW_RVC_SCREEN_COMMAND, {});
    mCmdProcessor.processCommand(HIDE_RVC_SCREEN_COMMAND, {});
}

TEST_F(CmdStorageTest, add_duplicate_listener_test)
{
    EXPECT_CALL(mDiagHandlerOrigin, getCommand())
        .WillRepeatedly(ReturnRef(SHOW_RVC_SCREEN_COMMAND));
    EXPECT_CALL(mDiagHandlerCopy, getCommand()).WillRepeatedly(ReturnRef(SHOW_RVC_SCREEN_COMMAND));
    EXPECT_CALL(mDiagHandlerOrigin, process(vector<uint8_t>())).Times(1);
    EXPECT_CALL(mDiagHandlerCopy, process(vector<uint8_t>())).Times(0);

    mCmdProcessor.addListeners({mDiagHandlerOrigin, mDiagHandlerCopy});

    mCmdProcessor.processCommand(SHOW_RVC_SCREEN_COMMAND, {});
}

TEST_F(CmdStorageTest, remove_listener_test)
{
    EXPECT_CALL(mDiagHandlerOrigin, getCommand())
        .WillRepeatedly(ReturnRef(SHOW_RVC_SCREEN_COMMAND));
    EXPECT_CALL(mDiagHandlerCopy, getCommand()).WillRepeatedly(ReturnRef(SHOW_RVC_SCREEN_COMMAND));
    {
        InSequence seq;
        EXPECT_CALL(mDiagHandlerOrigin, process(vector<uint8_t>())).Times(1);
        EXPECT_CALL(mDiagHandlerCopy, process(vector<uint8_t>())).Times(1);
    }
    mCmdProcessor.addListeners({mDiagHandlerOrigin});
    auto processCommandResponse = mCmdProcessor.processCommand(SHOW_RVC_SCREEN_COMMAND, {});

    mCmdProcessor.removeListeners({mDiagHandlerOrigin});
    mCmdProcessor.addListeners({mDiagHandlerCopy});

    mCmdProcessor.processCommand(SHOW_RVC_SCREEN_COMMAND, {});
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
