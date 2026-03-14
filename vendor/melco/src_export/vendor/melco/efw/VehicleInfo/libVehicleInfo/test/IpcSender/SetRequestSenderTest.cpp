/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "IRequestSenderMock.h"
#include <Message.h>
#include <SetRequest.h>
#include <SetRequestSender.h>

using com::mitsubishielectric::ahu::common::Message;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace lib {

using namespace testing;
using namespace com::mitsubishielectric::ahu::vehicleinfo::common;

extern std::vector<MessageType> messageTypes;

class SetRequestSenderTest : public Test {
protected:
    void SetUp() override
    {
        mSetRequestSender.reset(new SetRequestSender(mRequestSenderMock));
        mSetRequest.mRequestId = requestId;
        mSetRequest.mKey = key;
        mSetRequest.mValue = value;
        rawRequest = serialize(mSetRequest);
    }

    int requestId = 123;
    std::string key = "Key";
    std::vector<uint8_t> value = {122, 15, 34};
    SetRequest mSetRequest;
    std::vector<uint8_t> rawRequest;
    IRequestSenderMock mRequestSenderMock;
    std::unique_ptr<SetRequestSender> mSetRequestSender;
};

TEST_F(SetRequestSenderTest, send)
{
    for (const auto& messageType : messageTypes) {
        Message<MessageType> message{messageType, rawRequest};
        if (messageType == MessageType::SET_REQUEST) {
            EXPECT_CALL(mRequestSenderMock, send(message.serialize())).Times(1);
        }
        else {
            EXPECT_CALL(mRequestSenderMock, send(message.serialize())).Times(0);
        }
    }
    mSetRequestSender->send(requestId, key, value, ParamType::TYPE_RAW);
}

}  // namespace lib
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
