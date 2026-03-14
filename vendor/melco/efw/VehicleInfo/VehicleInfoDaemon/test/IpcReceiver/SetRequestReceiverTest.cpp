/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <MessageType.h>
#include <MockSetRequestHandler.h>
#include <SetRequest.h>
#include <SetRequestReceiver.h>

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using namespace ::testing;

using common::MessageType;

MATCHER_P(SetRequestEqual, sr, "")
{
    return arg.mRequestId == sr.mRequestId && arg.mKey == sr.mKey && arg.mValue == sr.mValue;
}

class SetRequestReceiverTest : public Test {
public:
    SetRequestReceiverTest()
        : getRequestReceiver{mockSetRequestHandler}
    {
    }

    MockSetRequestHandler mockSetRequestHandler;
    SetRequestReceiver getRequestReceiver;
};

TEST_F(SetRequestReceiverTest, trigger_all_destructors_for_different_memory_types)
{
    auto setRequestReceiver{std::make_unique<SetRequestReceiver>(mockSetRequestHandler)};
}

TEST_F(SetRequestReceiverTest, onReceiveTest)
{
    const int clientId = 42;
    const int requestId = 24324;
    const std::string key = "KEY_NAME";
    const std::vector<uint8_t> data = {0x01, 0x02, 0x03};

    const common::SetRequest gr{
        .mRequestId = requestId,
        .mKey = key,
        .mValue = data,
    };

    const auto rawRequest = serialize(gr);

    EXPECT_CALL(mockSetRequestHandler, handleSet(clientId, SetRequestEqual(gr))).Times(1);

    getRequestReceiver.onReceive(clientId, common::MessageType::SET_REQUEST, rawRequest);
}

TEST_F(SetRequestReceiverTest, wrongMessageType)
{
    const int clientId = 42;
    const int requestId = 24324;
    const std::string key = "KEY_NAME";
    const std::vector<uint8_t> data = {0x01, 0x02, 0x03};

    const common::SetRequest gr{
        .mRequestId = requestId,
        .mKey = key,
        .mValue = data,
    };

    const auto rawRequest = serialize(gr);

    EXPECT_CALL(mockSetRequestHandler, handleSet(_, _)).Times(0);

    getRequestReceiver.onReceive(clientId, common::MessageType::SUBSCRIBE_REQUEST, rawRequest);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
