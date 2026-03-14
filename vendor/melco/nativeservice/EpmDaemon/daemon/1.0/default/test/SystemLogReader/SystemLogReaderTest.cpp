/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SystemLogReader.h"

#include "MockFileDataReader.h"
#include "MockSystemLogLogger.h"
#include "MockSystemLogParser.h"
#include "MockTbonResponseValidator.h"

#include "Tbon.h"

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
using ::testing::Eq;
using ::testing::NiceMock;
using ::testing::Return;
using ::testing::StrictMock;
using ::testing::Test;

class SystemLogReaderTest : public Test {
public:
    SystemLogReaderTest()
        : mSystemLogReader{std::make_shared<SystemLogReader>(mMockFileDataReader,
                                                             mMockTbonResponseValidator,
                                                             mMockSystemLogParser,
                                                             mMockSystemLogLogger)}
    {
    }

protected:
    MockFileDataReader mMockFileDataReader;
    MockTbonResponseValidator mMockTbonResponseValidator;
    MockSystemLogParser mMockSystemLogParser;
    MockSystemLogLogger mMockSystemLogLogger;

    std::shared_ptr<SystemLogReader> mSystemLogReader;
};

TEST_F(SystemLogReaderTest, readSystemLog)
{
    const std::string expectedSystemLogPath = "/log/system.log";
    constexpr uint32_t fileSize{0xFF};

    EXPECT_CALL(mMockFileDataReader, readData(expectedSystemLogPath, fileSize));

    mSystemLogReader->readSystemLog(fileSize);
}

TEST_F(SystemLogReaderTest, onFileData_emptyData)
{
    EXPECT_CALL(mMockSystemLogParser, parseLogMessage(_)).Times(0);
    EXPECT_CALL(mMockTbonResponseValidator, isValid(_)).Times(0);
    EXPECT_CALL(mMockSystemLogLogger, logEntries(std::vector<SystemLogEntry>{})).Times(1);

    mSystemLogReader->onFileData({});
}

TEST_F(SystemLogReaderTest, onFileData_invalidData)
{
    EXPECT_CALL(mMockSystemLogParser, parseLogMessage(_)).Times(0);
    EXPECT_CALL(mMockTbonResponseValidator, isValid(_)).Times(0);
    EXPECT_CALL(mMockSystemLogLogger, logEntries(std::vector<SystemLogEntry>{})).Times(1);

    mSystemLogReader->onFileData({0x01, 0x02, 0x03, 0x04, 0x05});
}

TEST_F(SystemLogReaderTest, onFileData_validObject)
{
    const std::vector<uint8_t> validRootObject = {
        0x01, 0x00, 0x1b, 0x00, 0x00, 0x02, 0x01, 0x00, 0x20, 0x00, 0x0a,
        0x10, 0x00, 0x00, 0x00, 0x00, 0x00, 0xb4, 0xe9, 0x02, 0x00, 0x00,
        0x03, 0x00, 0x80, 0xd0, 0x04, 0x00, 0x00, 0x8f, 0x40,
    };

    const std::vector<uint8_t> validObjectBytes = {
        0x00, 0x02, 0x01, 0x00, 0x20, 0x00, 0x0a, 0x10, 0x00, 0x00, 0x00, 0x00, 0x00,
        0xb4, 0xe9, 0x02, 0x00, 0x00, 0x03, 0x00, 0x80, 0xd0, 0x04, 0x00, 0x00,
    };

    const auto validObject = fromByteArray(validObjectBytes);

    const SystemLogEntry expectedEntry{};
    const std::vector<SystemLogEntry> expectedList = {expectedEntry};

    EXPECT_CALL(mMockSystemLogParser, parseLogMessage(validObject))
        .Times(1)
        .WillOnce(Return(expectedEntry));
    EXPECT_CALL(mMockTbonResponseValidator, isValid(validObject)).Times(1).WillOnce(Return(true));
    EXPECT_CALL(mMockSystemLogLogger, logEntries(expectedList)).Times(1);

    mSystemLogReader->onFileData(validRootObject);
}

TEST_F(SystemLogReaderTest, onFileData_multipleValidObjects)
{
    constexpr int validObjectsCount = 3;

    const std::vector<uint8_t> validRootObject = {
        0x01, 0x00, 0x1b, 0x00, 0x00, 0x02, 0x01, 0x00, 0x20, 0x00, 0x0a, 0x10, 0x00, 0x00,
        0x00, 0x00, 0x00, 0xb4, 0xe9, 0x02, 0x00, 0x00, 0x03, 0x00, 0x80, 0xd0, 0x04, 0x00,
        0x00, 0x8f, 0x40, 0x01, 0x00, 0x1b, 0x00, 0x00, 0x02, 0x01, 0x00, 0x20, 0x00, 0x0a,
        0x10, 0x00, 0x00, 0x00, 0x00, 0x00, 0xb4, 0xe9, 0x02, 0x00, 0x00, 0x03, 0x00, 0x80,
        0xd0, 0x04, 0x00, 0x00, 0x8f, 0x40, 0x01, 0x00, 0x1b, 0x00, 0x00, 0x02, 0x01, 0x00,
        0x20, 0x00, 0x0a, 0x10, 0x00, 0x00, 0x00, 0x00, 0x00, 0xb4, 0xe9, 0x02, 0x00, 0x00,
        0x03, 0x00, 0x80, 0xd0, 0x04, 0x00, 0x00, 0x8f, 0x40,
    };

    const std::vector<uint8_t> validObjectBytes = {
        0x00, 0x02, 0x01, 0x00, 0x20, 0x00, 0x0a, 0x10, 0x00, 0x00, 0x00, 0x00, 0x00,
        0xb4, 0xe9, 0x02, 0x00, 0x00, 0x03, 0x00, 0x80, 0xd0, 0x04, 0x00, 0x00,
    };

    const auto validObject = fromByteArray(validObjectBytes);

    const SystemLogEntry expectedEntry{};
    const std::vector<SystemLogEntry> expectedList = {expectedEntry, expectedEntry, expectedEntry};

    EXPECT_CALL(mMockSystemLogParser, parseLogMessage(validObject))
        .Times(validObjectsCount)
        .WillRepeatedly(Return(expectedEntry));
    EXPECT_CALL(mMockTbonResponseValidator, isValid(validObject))
        .Times(validObjectsCount)
        .WillRepeatedly(Return(true));
    EXPECT_CALL(mMockSystemLogLogger, logEntries(expectedList)).Times(1);

    mSystemLogReader->onFileData(validRootObject);
}

TEST_F(SystemLogReaderTest, onFileData_invalidObject)
{
    const std::vector<uint8_t> validRootObject = {
        0x01, 0x00, 0x1b, 0x00, 0x00, 0x02, 0x01, 0x00, 0x20, 0x00, 0x0a,
        0x10, 0x00, 0x00, 0x00, 0x00, 0x00, 0xb4, 0xe9, 0x02, 0x00, 0x00,
        0x03, 0x00, 0x80, 0xd0, 0x04, 0x00, 0x00, 0x8f, 0x40,
    };

    const std::vector<SystemLogEntry> expectedList = {};

    const std::vector<uint8_t> validObjectBytes = {
        0x00, 0x02, 0x01, 0x00, 0x20, 0x00, 0x0a, 0x10, 0x00, 0x00, 0x00, 0x00, 0x00,
        0xb4, 0xe9, 0x02, 0x00, 0x00, 0x03, 0x00, 0x80, 0xd0, 0x04, 0x00, 0x00,
    };

    const auto invalidObject = fromByteArray(validObjectBytes);

    EXPECT_CALL(mMockSystemLogParser, parseLogMessage(_)).Times(0);
    EXPECT_CALL(mMockTbonResponseValidator, isValid(invalidObject))
        .Times(1)
        .WillOnce(Return(false));
    EXPECT_CALL(mMockSystemLogLogger, logEntries(expectedList)).Times(1);

    mSystemLogReader->onFileData(validRootObject);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
