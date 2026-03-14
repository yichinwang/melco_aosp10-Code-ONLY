/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GetAvnuCountersSender.h"

#include "MockAecpSender.h"
#include "MockIAecpSequenceIdGenerator.h"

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

constexpr uint16_t GET_COUNTERS_COMMAND = 0x0029;
constexpr uint16_t COUNTERS_DESCRIPTOR_INDEX = 0x0000;

using ::testing::_;
using ::testing::Matcher;
using ::testing::Return;
using ::testing::Test;

MATCHER_P(GetAvnuCountersSenderEqual, comm, "")
{
    return arg.flagCommand == comm.flagCommand && arg.descriptorType == comm.descriptorType &&
           arg.descriptorIndex == comm.descriptorIndex && arg.sequenceId == comm.sequenceId;
}

class GetAvnuCountersSenderTest : public Test {
public:
    GetAvnuCountersSenderTest()
        : mGetAvnuCountersSender{mMockAecpSender, mMockIAecpSequenceIdGenerator}
    {
    }

protected:
    ~GetAvnuCountersSenderTest();

    MockAecpSender mMockAecpSender;
    MockIAecpSequenceIdGenerator mMockIAecpSequenceIdGenerator;
    GetAvnuCountersSender mGetAvnuCountersSender;
};

GetAvnuCountersSenderTest::~GetAvnuCountersSenderTest() {}

TEST_F(GetAvnuCountersSenderTest, sendGetCountersRequest)
{
    constexpr ECounterGroup counterGroup = ECounterGroup::CLOCK_DOMAIN;
    constexpr uint16_t sequenceId = 1;
    constexpr AecpHeader AECP_START_HEADER = {
        .flagCommand = GET_COUNTERS_COMMAND,
        .descriptorType = static_cast<uint16_t>(counterGroup),
        .descriptorIndex = COUNTERS_DESCRIPTOR_INDEX,
        .sequenceId = sequenceId,
    };
    ON_CALL(mMockIAecpSequenceIdGenerator, nextId()).WillByDefault(Return(sequenceId));

    EXPECT_CALL(mMockAecpSender, send(GetAvnuCountersSenderEqual(AECP_START_HEADER),
                                      std::vector<uint8_t>{}, _, false))
        .Times(1);

    mGetAvnuCountersSender.sendGetCountersRequest(counterGroup);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
