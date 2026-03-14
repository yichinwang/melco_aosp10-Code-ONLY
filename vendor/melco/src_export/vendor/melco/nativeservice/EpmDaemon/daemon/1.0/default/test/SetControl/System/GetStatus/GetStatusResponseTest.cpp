/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GetStatusResponse.h"

#include "EDeviceResetReason.h"
#include "ELogFileState.h"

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

using ::testing::Return;
using ::testing::Test;

static const GetStatusResponse INITIAL_STRUCT = {
    .activeExcecutable = "TEST",
    .chipRevision = "TEST",
    .identifiers = std::vector<std::string>{"TEST", "TEST"},
    .deviceResetReason = EDeviceResetReason::HARD_FAULT,
    .uptime = 0x0001,
    .maxSizeOfSystemLog = 0x0001,
    .curSizeOfSystemLog = 0x0001,
    .logFileState = ELogFileState::UNAVAILABLE,
};

class GetStatusResponseTest : public Test {
public:
    GetStatusResponseTest()
        : mGetStatusResponse{INITIAL_STRUCT}
    {
    }

protected:
    GetStatusResponse mGetStatusResponse;
};

TEST_F(GetStatusResponseTest, equal_structs)
{
    static const GetStatusResponse TEST_STRUCT = {
        .activeExcecutable = "TEST",
        .chipRevision = "TEST",
        .identifiers = std::vector<std::string>{"TEST", "TEST"},
        .deviceResetReason = EDeviceResetReason::HARD_FAULT,
        .uptime = 0x0001,
        .maxSizeOfSystemLog = 0x0001,
        .curSizeOfSystemLog = 0x0001,
        .logFileState = ELogFileState::UNAVAILABLE,
    };

    EXPECT_EQ(mGetStatusResponse, TEST_STRUCT);
}

TEST_F(GetStatusResponseTest, activeExcecutable_different)
{
    static const GetStatusResponse TEST_STRUCT = {
        .activeExcecutable = "",
        .chipRevision = "TEST",
        .identifiers = std::vector<std::string>{"TEST", "TEST"},
        .deviceResetReason = EDeviceResetReason::HARD_FAULT,
        .uptime = 0x0001,
        .maxSizeOfSystemLog = 0x0001,
        .curSizeOfSystemLog = 0x0001,
        .logFileState = ELogFileState::UNAVAILABLE,
    };

    EXPECT_NE(mGetStatusResponse, TEST_STRUCT);
}

TEST_F(GetStatusResponseTest, chipRevision_different)
{
    static const GetStatusResponse TEST_STRUCT = {
        .activeExcecutable = "TEST",
        .chipRevision = "",
        .identifiers = std::vector<std::string>{"TEST", "TEST"},
        .deviceResetReason = EDeviceResetReason::HARD_FAULT,
        .uptime = 0x0001,
        .maxSizeOfSystemLog = 0x0001,
        .curSizeOfSystemLog = 0x0001,
        .logFileState = ELogFileState::UNAVAILABLE,
    };

    EXPECT_NE(mGetStatusResponse, TEST_STRUCT);
}

TEST_F(GetStatusResponseTest, identifiers_different)
{
    static const GetStatusResponse TEST_STRUCT = {
        .activeExcecutable = "TEST",
        .chipRevision = "TEST",
        .identifiers = std::vector<std::string>{"", ""},
        .deviceResetReason = EDeviceResetReason::HARD_FAULT,
        .uptime = 0x0001,
        .maxSizeOfSystemLog = 0x0001,
        .curSizeOfSystemLog = 0x0001,
        .logFileState = ELogFileState::UNAVAILABLE,
    };

    EXPECT_NE(mGetStatusResponse, TEST_STRUCT);
}

TEST_F(GetStatusResponseTest, deviceResetReason_different)
{
    static const GetStatusResponse TEST_STRUCT = {
        .activeExcecutable = "TEST",
        .chipRevision = "TEST",
        .identifiers = std::vector<std::string>{"TEST", "TEST"},
        .deviceResetReason = EDeviceResetReason::POWER_UP,
        .uptime = 0x0001,
        .maxSizeOfSystemLog = 0x0001,
        .curSizeOfSystemLog = 0x0001,
        .logFileState = ELogFileState::UNAVAILABLE,
    };

    EXPECT_NE(mGetStatusResponse, TEST_STRUCT);
}

TEST_F(GetStatusResponseTest, uptime_different)
{
    static const GetStatusResponse TEST_STRUCT = {
        .activeExcecutable = "TEST",
        .chipRevision = "TEST",
        .identifiers = std::vector<std::string>{"TEST", "TEST"},
        .deviceResetReason = EDeviceResetReason::HARD_FAULT,
        .uptime = 0x0000,
        .maxSizeOfSystemLog = 0x0001,
        .curSizeOfSystemLog = 0x0001,
        .logFileState = ELogFileState::UNAVAILABLE,
    };

    EXPECT_NE(mGetStatusResponse, TEST_STRUCT);
}

TEST_F(GetStatusResponseTest, maxSizeOfSystemLog_different)
{
    static const GetStatusResponse TEST_STRUCT = {
        .activeExcecutable = "TEST",
        .chipRevision = "TEST",
        .identifiers = std::vector<std::string>{"TEST", "TEST"},
        .deviceResetReason = EDeviceResetReason::HARD_FAULT,
        .uptime = 0x0001,
        .maxSizeOfSystemLog = 0x0000,
        .curSizeOfSystemLog = 0x0001,
        .logFileState = ELogFileState::UNAVAILABLE,
    };

    EXPECT_NE(mGetStatusResponse, TEST_STRUCT);
}

TEST_F(GetStatusResponseTest, curSizeOfSystemLog_different)
{
    static const GetStatusResponse TEST_STRUCT = {
        .activeExcecutable = "TEST",
        .chipRevision = "TEST",
        .identifiers = std::vector<std::string>{"TEST", "TEST"},
        .deviceResetReason = EDeviceResetReason::HARD_FAULT,
        .uptime = 0x0001,
        .maxSizeOfSystemLog = 0x0001,
        .curSizeOfSystemLog = 0x0000,
        .logFileState = ELogFileState::UNAVAILABLE,
    };

    EXPECT_NE(mGetStatusResponse, TEST_STRUCT);
}

TEST_F(GetStatusResponseTest, logFileState_different)
{
    static const GetStatusResponse TEST_STRUCT = {
        .activeExcecutable = "TEST",
        .chipRevision = "TEST",
        .identifiers = std::vector<std::string>{"TEST", "TEST"},
        .deviceResetReason = EDeviceResetReason::HARD_FAULT,
        .uptime = 0x0001,
        .maxSizeOfSystemLog = 0x0001,
        .curSizeOfSystemLog = 0x0001,
        .logFileState = ELogFileState::READY,
    };

    EXPECT_NE(mGetStatusResponse, TEST_STRUCT);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
