/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include <future>
#include <gtest/gtest.h>
#include <thread>

#include "ChangeNotificationReceiver.h"
#include <CyclicNotification.h>
#include <INotificationHandlerMock.h>
#include <MessageType.h>
#include <SubscriptionResponse.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace lib {

using namespace common;
using namespace testing;

extern std::vector<MessageType> messageTypes;

MATCHER_P(CyclicNotificationEqual, cn, "")
{
    return arg.mName == cn.mName && arg.mData == cn.mData && arg.mType == cn.mType;
}
class ChangeNotificationReceiverTest : public Test {
protected:
    void SetUp() override
    {
        responseReceiver.reset(new ChangeNotificationReceiver(mNotificationHandlerMock));
    }
    INotificationHandlerMock mNotificationHandlerMock;
    std::unique_ptr<ChangeNotificationReceiver> responseReceiver;
    CyclicNotification notification{"123", {1, 2, 3}, ParamType::TYPE_RAW};
};

TEST_F(ChangeNotificationReceiverTest, receiveResponse)
{
    for (const auto& messageType : messageTypes) {
        if (messageType == MessageType::NOTIFY_CHANGES) {
            EXPECT_CALL(mNotificationHandlerMock, handle(CyclicNotificationEqual(notification)))
                .Times(1);
        }
        else {
            EXPECT_CALL(mNotificationHandlerMock, handle(CyclicNotificationEqual(notification)))
                .Times(0);
        }
        responseReceiver->onReceive(messageType, serialize(notification));
    }
}

}  // namespace lib
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
