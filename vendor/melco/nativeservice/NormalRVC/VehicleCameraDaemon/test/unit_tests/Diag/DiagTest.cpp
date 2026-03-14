/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include <array>
#include <utility>
#include <vector>

#include "Base/MockICmdProcessor.h"
#include "DiagService/Diag.h"

using std::array;
using std::pair;
using std::vector;

using ::testing::_;
using ::testing::Return;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const array<uint8_t, DIAG_COMMAND_SIZE> HANDLER_COMMAND{{0x01, 0x02, 0x03, 0x04}};
const vector<uint8_t> COMMAND_WITH_EMPTY_PAYLOAD{0x01, 0x02, 0x03, 0x04};

const vector<uint8_t> COMMAND_WITH_PAYLOAD{0x01, 0x02, 0x03, 0x04, 0x01, 0x02, 0x03};

const vector<uint8_t> PAYLOAD{0x01, 0x02, 0x03};
const vector<uint8_t> EMPTY_PAYLOAD;

const vector<uint8_t> WRONG_SIZE_COMMAND{0x00};

const vector<uint8_t> EMPTY_AIDL_RETURN;
const vector<uint8_t> NOT_EMPTY_AIDL;
const vector<uint8_t> FAKE_AIDL{0x01, 0x02};

const ::android::binder::Status STATUS_OK = ::android::binder::Status::ok();

const ::android::binder::Status STATUS_FAILED =
    ::android::binder::Status::fromExceptionCode(::android::binder::Status::EX_ILLEGAL_ARGUMENT);
}  // namespace

class DiagTest : public ::testing::Test {
protected:
    MockICmdProcessor<const std::array<uint8_t, DIAG_COMMAND_SIZE>,
                      const std::vector<uint8_t>,
                      std::vector<uint8_t>>
        mCmdProcessor;

    Diag mDiag{mCmdProcessor};
};

TEST_F(DiagTest, empty_command_test)
{
    EXPECT_CALL(mCmdProcessor, processCommand(_, _)).Times(0);

    const auto result = mDiag.sendDiagCommand({}, {});  // empty command

    EXPECT_EQ(STATUS_FAILED, result);
}

TEST_F(DiagTest, wrong_command_test)
{
    EXPECT_CALL(mCmdProcessor, processCommand(_, _)).Times(0);

    const auto result = mDiag.sendDiagCommand(WRONG_SIZE_COMMAND, {});  // wrong command size

    EXPECT_EQ(STATUS_FAILED, result);
}

TEST_F(DiagTest, nullptr_aidl_test)
{
    EXPECT_CALL(mCmdProcessor, processCommand(_, _)).Times(0);

    // null pointer aidl_out
    const auto result = mDiag.sendDiagCommand(COMMAND_WITH_EMPTY_PAYLOAD, nullptr);

    EXPECT_EQ(STATUS_FAILED, result);
}

TEST_F(DiagTest, command_with_empty_payload_test)
{
    EXPECT_CALL(mCmdProcessor, processCommand(HANDLER_COMMAND, EMPTY_PAYLOAD))
        .Times(1)
        .WillOnce(Return(pair<bool, vector<uint8_t>>(true, EMPTY_AIDL_RETURN)));

    vector<uint8_t> aidl_out;
    // correct command with empty payload
    const auto result = mDiag.sendDiagCommand(COMMAND_WITH_EMPTY_PAYLOAD, &aidl_out);

    EXPECT_EQ(STATUS_OK, result);
    EXPECT_EQ(EMPTY_AIDL_RETURN, aidl_out);
}

TEST_F(DiagTest, unknown_command_test)
{
    EXPECT_CALL(mCmdProcessor, processCommand(HANDLER_COMMAND, EMPTY_PAYLOAD))
        .Times(1)
        .WillOnce(Return(pair<bool, vector<uint8_t>>(false, EMPTY_AIDL_RETURN)));

    vector<uint8_t> aidl_out{FAKE_AIDL};
    // unknown command
    const auto result = mDiag.sendDiagCommand(COMMAND_WITH_EMPTY_PAYLOAD, &aidl_out);

    EXPECT_EQ(STATUS_OK, result);
    EXPECT_EQ(FAKE_AIDL, aidl_out);
}

TEST_F(DiagTest, command_with_payload_test)
{
    EXPECT_CALL(mCmdProcessor, processCommand(HANDLER_COMMAND, PAYLOAD))
        .Times(1)
        .WillOnce(Return(pair<bool, vector<uint8_t>>(true, EMPTY_AIDL_RETURN)));

    vector<uint8_t> aidl_out;
    // correct command with payload
    const auto result = mDiag.sendDiagCommand(COMMAND_WITH_PAYLOAD, &aidl_out);

    EXPECT_EQ(STATUS_OK, result);
    EXPECT_EQ(EMPTY_AIDL_RETURN, aidl_out);
}

TEST_F(DiagTest, command_with_payload_and_return_response_test)
{
    EXPECT_CALL(mCmdProcessor, processCommand(HANDLER_COMMAND, PAYLOAD))
        .Times(1)
        .WillOnce(Return(pair<bool, vector<uint8_t>>(true, NOT_EMPTY_AIDL)));

    vector<uint8_t> aidl_out;
    // correct command with payload
    const auto result = mDiag.sendDiagCommand(COMMAND_WITH_PAYLOAD, &aidl_out);

    EXPECT_EQ(STATUS_OK, result);
    EXPECT_EQ(NOT_EMPTY_AIDL, aidl_out);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
