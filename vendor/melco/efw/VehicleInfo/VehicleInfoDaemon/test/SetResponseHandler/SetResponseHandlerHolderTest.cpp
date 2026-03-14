/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SetResponseHandlerHolder.h"
#include "MockIChangeMessageSender.h"
#include "MockIChangeMessageSenderSubscription.h"
#include "MockISelfRebootRequester.h"
#include "MockISettingChangeResponseSubscription.h"
#include "MockSequenceNumberGenerator.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using ::testing::NiceMock;

class SetResponseHandlerHolderTest : public ::testing::Test {
protected:
    NiceMock<MockSequenceNumberGenerator> mMockSequenceNumberGenerator;
    NiceMock<MockIChangeMessageSenderSubscription> mMockIChangeMessageSenderSubscription;
    NiceMock<MockIChangeMessageSender> mMockIChangeMessageSender;
    NiceMock<MockISelfRebootRequester> mMockISelfRebootRequester;
    NiceMock<MockISettingChangeResponseSubscription> mMockISettingChangeResponseSubscription;
};

TEST_F(SetResponseHandlerHolderTest, trigger_constructor)
{
    SetResponseHandlerHolder setResponseHandlerHolder{
        mMockSequenceNumberGenerator, mMockIChangeMessageSenderSubscription,
        mMockIChangeMessageSender, mMockISelfRebootRequester,
        mMockISettingChangeResponseSubscription};
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
