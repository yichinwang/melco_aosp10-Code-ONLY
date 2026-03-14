/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SystemLogParser.h"

#include "SystemLogEntry.h"
#include "TbonParamType.h"
#include "TbonParameter.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

using ::testing::Test;

class SystemLogParserTest : public Test {
protected:
    SystemLogParser mSystemLogParser;
};

TEST_F(SystemLogParserTest, parseMessage)
{
    SystemLogEntry expectedEntry;
    expectedEntry.type = 0x02;
    expectedEntry.timestamp = 0x43413432542;
    expectedEntry.uniqueIdentifier = 0x030040;
    expectedEntry.data = {0x03, 0x02, 0x01, 0x00};

    std::vector<uint32_t> expectedMessage;
    expectedMessage.emplace_back(expectedEntry.timestamp >> 32);
    expectedMessage.emplace_back(expectedEntry.timestamp);
    expectedMessage.emplace_back(expectedEntry.uniqueIdentifier);

    expectedMessage.insert(std::cend(expectedMessage), std::cbegin(expectedEntry.data),
                           std::cend(expectedEntry.data));

    const std::vector<TbonParameter> systemLogEntryObject = {
        {TbonParamType::UINT8, tbon_fromUint8(expectedEntry.type)},
        {TbonParamType::UINT32_ARR, tbon_fromUint32Arr(expectedMessage)},
    };

    const auto systemLogEntry = mSystemLogParser.parseLogMessage(systemLogEntryObject);

    //    EXPECT_EQ(expectedEntry.type, systemLogEntry.type);
    //    EXPECT_EQ(expectedEntry.timestamp, systemLogEntry.timestamp);
    //    EXPECT_EQ(expectedEntry.uniqueIdentifier, systemLogEntry.uniqueIdentifier);
    //    EXPECT_EQ(expectedEntry.data, systemLogEntry.data);

    EXPECT_EQ(expectedEntry, systemLogEntry);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
