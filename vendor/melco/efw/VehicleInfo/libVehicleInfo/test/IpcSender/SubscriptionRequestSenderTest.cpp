/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "IRequestSenderMock.h"
#include <Message.h>
#include <SubscriptionRequest.h>
#include <SubscriptionRequestSender.h>

using com::mitsubishielectric::ahu::common::Message;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace lib {

using namespace testing;
using namespace com::mitsubishielectric::ahu::vehicleinfo::common;

std::vector<MessageType> messageTypes{
    MessageType::SET_REQUEST,         MessageType::SET_RESPONSE,
    MessageType::NOTIFY_CHANGES,      MessageType::GET_REQUEST,
    MessageType::GET_RESPONSE,        MessageType::SUBSCRIBE_REQUEST,
    MessageType::SUBSCRIBE_RESPONSE,  MessageType::UNSUBSCRIBE_REQUEST,
    MessageType::UNSUBSCRIBE_RESPONSE};

std::vector<ParamType> paramTypes{ParamType::TYPE_FLOAT, ParamType::TYPE_INT, ParamType::TYPE_RAW};

class SubscriptionRequestSenderTest : public Test {
protected:
    void SetUp() override
    {
        mSubscriptionRequestSender.reset(new SubscriptionRequestSender(mRequestSenderMock));
        for (auto type : paramTypes) {
            mSubscriptionRequest.mRequestId = requestId;
            mSubscriptionRequest.mKey = key;
            mSubscriptionRequest.mType = type;
            rawRequest = serialize(mSubscriptionRequest);
            mRawRequestPool.push_back(rawRequest);
        }
    }

    int requestId = 123;
    std::string key = "Key";
    SubscriptionRequest mSubscriptionRequest;
    std::vector<uint8_t> rawRequest;
    std::vector<std::vector<uint8_t>> mRawRequestPool;
    IRequestSenderMock mRequestSenderMock;
    std::unique_ptr<SubscriptionRequestSender> mSubscriptionRequestSender;
};

TEST_F(SubscriptionRequestSenderTest, sendSubscribe)
{
    for (auto request : mRawRequestPool) {
        for (const auto& messageType : messageTypes) {
            Message<MessageType> message{messageType, request};
            if (messageType == MessageType::SUBSCRIBE_REQUEST) {
                EXPECT_CALL(mRequestSenderMock, send(message.serialize())).Times(1);
            }
            else {
                EXPECT_CALL(mRequestSenderMock, send(message.serialize())).Times(0);
            }
        }
    }

    for (auto type : paramTypes) {
        mSubscriptionRequestSender->sendSubscribe(requestId, key, type);
    }
}

TEST_F(SubscriptionRequestSenderTest, sendUnubscribe)
{
    for (auto request : mRawRequestPool) {
        for (const auto& messageType : messageTypes) {
            Message<MessageType> message{messageType, request};
            if (messageType == MessageType::UNSUBSCRIBE_REQUEST) {
                EXPECT_CALL(mRequestSenderMock, send(message.serialize())).Times(1);
            }
            else {
                EXPECT_CALL(mRequestSenderMock, send(message.serialize())).Times(0);
            }
        }
    }
    for (auto type : paramTypes) {
        mSubscriptionRequestSender->sendUnsubscribe(requestId, key, type);
    }
}

}  // namespace lib
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
