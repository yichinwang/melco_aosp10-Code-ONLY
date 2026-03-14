/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SetControlCommandSender.h"

#include "AecpHeader.h"
#include "MockAecpSender.h"
#include "MockIAecpSequenceIdGenerator.h"

#include "Defs.h"
#include "Tbon.h"
#include "TbonParamType.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include <vector>

constexpr uint16_t CONTROL_FLAG_COMMAND = 0x0018;
constexpr uint16_t CONTROL_DESCRIPTOR = 0x001a;
constexpr uint16_t DESCRIPTOR_INDEX = 0x0001;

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

MATCHER_P(AecpHeaderMatcher, comm, "")
{
    return arg.flagCommand == comm.flagCommand && arg.descriptorType == comm.descriptorType &&
           arg.descriptorIndex == comm.descriptorIndex;
}

class SetControlCommandSenderTest : public Test {
public:
    SetControlCommandSenderTest()
        : mSetControlCommandSender{mAecpSender, mMockAecpSequenceGenerator}
    {
    }

protected:
    ~SetControlCommandSenderTest();

    MockAecpSender mAecpSender;
    MockIAecpSequenceIdGenerator mMockAecpSequenceGenerator;
    SetControlCommandSender mSetControlCommandSender;
};

SetControlCommandSenderTest::~SetControlCommandSenderTest() {}

TEST_F(SetControlCommandSenderTest, Send_With_Tbon_Params)
{
    static const AecpHeader AECP_HEADER = {
        .flagCommand = CONTROL_FLAG_COMMAND,
        .descriptorType = CONTROL_DESCRIPTOR,
        .descriptorIndex = DESCRIPTOR_INDEX,
    };
    static constexpr uint16_t TEST_SEQUENCE_ID{0};
    static const std::vector<TbonParameter> TEST_TBON_DATA{
        {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQUENCE_ID)},
    };
    static const auto TEST_ROOT_OBJECT = toRootObject(toByteArray(TEST_TBON_DATA));
    ON_CALL(mMockAecpSequenceGenerator, nextId()).WillByDefault(Return(TEST_SEQUENCE_ID));

    EXPECT_CALL(mAecpSender, send(AecpHeaderMatcher(AECP_HEADER), TEST_ROOT_OBJECT,
                                  DEFAULT_AVDECC_TIMEOUT, false));

    mSetControlCommandSender.send(DESCRIPTOR_INDEX, std::vector<TbonParameter>{});
}

TEST_F(SetControlCommandSenderTest, Send_Without_Tbon_Params)
{
    static constexpr uint16_t TEST_SEQUENCE_ID{0};
    EXPECT_CALL(mAecpSender, send(_, _, _, _)).Times(0);
    EXPECT_FALSE(mSetControlCommandSender.send(TEST_SEQUENCE_ID, DEFAULT_AVDECC_TIMEOUT));
}

TEST_F(SetControlCommandSenderTest, Prepare_Tbon_Params_And_Send)
{
    static const AecpHeader AECP_HEADER = {
        .flagCommand = CONTROL_FLAG_COMMAND,
        .descriptorType = CONTROL_DESCRIPTOR,
        .descriptorIndex = DESCRIPTOR_INDEX,
    };
    static constexpr uint16_t TEST_SEQUENCE_ID{0};
    static const std::vector<TbonParameter> TEST_TBON_DATA{
        {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQUENCE_ID)},
    };
    static const auto TEST_ROOT_OBJECT = toRootObject(toByteArray(TEST_TBON_DATA));
    ON_CALL(mMockAecpSequenceGenerator, nextId()).WillByDefault(Return(TEST_SEQUENCE_ID));

    mSetControlCommandSender.prepare(DESCRIPTOR_INDEX, std::vector<TbonParameter>{});

    EXPECT_CALL(mAecpSender, send(AecpHeaderMatcher(AECP_HEADER), TEST_ROOT_OBJECT,
                                  DEFAULT_AVDECC_TIMEOUT, false));
    ON_CALL(mAecpSender, send(_, _, _, _)).WillByDefault(Return(true));
    EXPECT_TRUE(mSetControlCommandSender.send(TEST_SEQUENCE_ID, DEFAULT_AVDECC_TIMEOUT));
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
