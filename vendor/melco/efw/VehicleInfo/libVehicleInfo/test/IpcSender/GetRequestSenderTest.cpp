/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "IRequestSenderMock.h"
#include "ParamType.h"
#include <GetRequest.h>
#include <GetRequestSender.h>
#include <Message.h>

using com::mitsubishielectric::ahu::common::Message;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace lib {

using namespace testing;
using namespace com::mitsubishielectric::ahu::vehicleinfo::common;

extern std::vector<MessageType> messageTypes;

class GetRequestSenderTest : public Test {
protected:
    void SetUp() override
    {
        mGetRequestSender.reset(new GetRequestSender(mRequestSenderMock));
        mGetRequestRaw.mRequestId = requestId;
        mGetRequestRaw.mKey = key;
        mGetRequestRaw.mType = ParamType::TYPE_RAW;
        mGetRequestInt.mRequestId = requestId;
        mGetRequestInt.mKey = key;
        mGetRequestInt.mType = ParamType::TYPE_INT;
        mGetRequestFlo.mRequestId = requestId;
        mGetRequestFlo.mKey = key;
        mGetRequestFlo.mType = ParamType::TYPE_FLOAT;
        rawRequest = serialize(mGetRequestRaw);
        intRequest = serialize(mGetRequestInt);
        floRequest = serialize(mGetRequestFlo);
    }

    int requestId = 123;
    std::string key = "Key";
    GetRequest mGetRequestRaw;
    GetRequest mGetRequestInt;
    GetRequest mGetRequestFlo;
    std::vector<uint8_t> rawRequest;
    std::vector<uint8_t> intRequest;
    std::vector<uint8_t> floRequest;
    IRequestSenderMock mRequestSenderMock;
    std::unique_ptr<GetRequestSender> mGetRequestSender;
};

TEST_F(GetRequestSenderTest, sendRaw)
{
    for (const auto& messageType : messageTypes) {
        Message<MessageType> message{messageType, rawRequest};
        if (messageType == MessageType::GET_REQUEST) {
            EXPECT_CALL(mRequestSenderMock, send(message.serialize())).Times(1);
        }
        else {
            EXPECT_CALL(mRequestSenderMock, send(message.serialize())).Times(0);
        }
    }
    mGetRequestSender->send(requestId, key, ParamType::TYPE_RAW);
}

TEST_F(GetRequestSenderTest, sendInt)
{
    for (const auto& messageType : messageTypes) {
        Message<MessageType> message{messageType, intRequest};
        if (messageType == MessageType::GET_REQUEST) {
            EXPECT_CALL(mRequestSenderMock, send(message.serialize())).Times(1);
        }
        else {
            EXPECT_CALL(mRequestSenderMock, send(message.serialize())).Times(0);
        }
    }
    mGetRequestSender->send(requestId, key, ParamType::TYPE_INT);
}

TEST_F(GetRequestSenderTest, sendflo)
{
    for (const auto& messageType : messageTypes) {
        Message<MessageType> message{messageType, floRequest};
        if (messageType == MessageType::GET_REQUEST) {
            EXPECT_CALL(mRequestSenderMock, send(message.serialize())).Times(1);
        }
        else {
            EXPECT_CALL(mRequestSenderMock, send(message.serialize())).Times(0);
        }
    }
    mGetRequestSender->send(requestId, key, ParamType::TYPE_FLOAT);
}

}  // namespace lib
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
