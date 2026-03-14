/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "RebootRequestSender.h"
#include "Defs.h"

#include "MockSetControlCommandSender.h"

#include "Tbon.h"
#include "TbonParamType.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include <vector>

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
using ::testing::Matcher;
using ::testing::NiceMock;
using ::testing::Test;

static constexpr uint16_t SYSTEM_DESCRIPTOR_INDEX = 0x0000;

class RebootRequestSenderTest : public Test {
public:
    RebootRequestSenderTest()
        : mSetControlCommandSender{std::make_shared<NiceMock<MockSetControlCommandSender>>()}
        , mRebootRequestSender{mSetControlCommandSender}
    {
    }

protected:
    std::shared_ptr<NiceMock<MockSetControlCommandSender>> mSetControlCommandSender;
    RebootRequestSender mRebootRequestSender;
};

TEST_F(RebootRequestSenderTest, sendRebootRequest)
{
    const std::string testString{""};
    const std::vector<TbonParameter> REQUEST_OBJECT = {
        {TbonParamType::STRING, tbon_fromString(testString)},
    };

    const std::vector<TbonParameter> START_UPDATE_REQUEST = {
        {TbonParamType::UINT16, tbon_fromUint16(0x0000)},
        {TbonParamType::OBJECT, toByteArray(REQUEST_OBJECT)},
    };

    EXPECT_CALL(*mSetControlCommandSender,
                send(SYSTEM_DESCRIPTOR_INDEX, START_UPDATE_REQUEST, DEFAULT_AVDECC_TIMEOUT, true))
        .Times(1);

    mRebootRequestSender.sendRebootRequest(testString);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
