/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "Defs.h"

#include "ReadMetaInfoSender.h"

#include "MockIReadMetaInfoResponseListener.h"
#include "MockIReadMetaInfoResponseSubscription.h"
#include "MockSetControlCommandSender.h"

#include <memory>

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
using ::testing::NiceMock;
using ::testing::Return;
using ::testing::Test;

class ReadMetaInfoSenderTest : public Test {
public:
    ReadMetaInfoSenderTest()
        : mSetControlCommandSender{std::make_shared<NiceMock<MockSetControlCommandSender>>()}
        , mReadMetaInfoResponseSubscription{std::make_shared<
              NiceMock<IReadMetaInfoResponseSubscriptionMock>>()}
        , mReadMetaInfoSender{mSetControlCommandSender, mReadMetaInfoResponseSubscription}
    {
    }

protected:
    std::shared_ptr<NiceMock<MockSetControlCommandSender>> mSetControlCommandSender;
    std::shared_ptr<NiceMock<IReadMetaInfoResponseSubscriptionMock>>
        mReadMetaInfoResponseSubscription;
    ReadMetaInfoSender mReadMetaInfoSender;
};

TEST_F(ReadMetaInfoSenderTest, requestMetaInfo)
{
    constexpr uint16_t SYSTEM_DESCRIPTOR_INDEX = 0x0000;
    const std::vector<TbonParameter> METAINFO_REQUEST = {
        {TbonParamType::UINT16, tbon_fromUint16(0x0001)},
        {TbonParamType::OBJECT, {}},
    };
    auto testListener =
        std::shared_ptr<IReadMetaInfoResponseListener>(new IReadMetaInfoResponseListenerMock);
    constexpr uint16_t testSequenceId = 1;
    ON_CALL(*mSetControlCommandSender, prepare(SYSTEM_DESCRIPTOR_INDEX, METAINFO_REQUEST))
        .WillByDefault(Return(testSequenceId));

    EXPECT_CALL(*mSetControlCommandSender, prepare(SYSTEM_DESCRIPTOR_INDEX, METAINFO_REQUEST))
        .WillOnce(Return(testSequenceId));
    EXPECT_CALL(*mReadMetaInfoResponseSubscription, registerListener(testSequenceId, testListener))
        .Times(1);
    EXPECT_CALL(*mSetControlCommandSender, send(testSequenceId, DEFAULT_AVDECC_TIMEOUT, false))
        .Times(1);

    mReadMetaInfoSender.requestMetaInfo(testListener);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
