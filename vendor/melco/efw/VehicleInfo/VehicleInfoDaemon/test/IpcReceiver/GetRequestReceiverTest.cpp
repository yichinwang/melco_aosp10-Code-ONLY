/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <GetRequest.h>
#include <GetRequestReceiver.h>
#include <MessageType.h>
#include <MockIGetRequestHandler.h>

#include <GetRequest.h>
#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using namespace ::testing;

using common::MessageType;

MATCHER_P(GetRequestEqual, gr, "")
{
    return arg.mRequestId == gr.mRequestId && arg.mKey == gr.mKey;
}

class GetRequestReceiverTest : public Test {
public:
    GetRequestReceiverTest()
        : getRequestReceiver{mMockIGetRequestHandler}
    {
    }

    MockIGetRequestHandler mMockIGetRequestHandler;
    GetRequestReceiver getRequestReceiver;
};

TEST_F(GetRequestReceiverTest, trigger_all_destructors_for_different_memory_types)
{
    auto getRequestReceiver{std::make_unique<GetRequestReceiver>(mMockIGetRequestHandler)};
}

TEST_F(GetRequestReceiverTest, onReceiveTest)
{
    const int clientId = 42;
    const int requestId = 24324;
    const std::string key = "KEY_NAME";

    const common::GetRequest gr{
        .mRequestId = requestId,
        .mKey = key,
    };

    const auto rawRequest = serialize(gr);

    EXPECT_CALL(mMockIGetRequestHandler, handleGet(clientId, GetRequestEqual(gr))).Times(1);

    getRequestReceiver.onReceive(clientId, common::MessageType::GET_REQUEST, rawRequest);
}

TEST_F(GetRequestReceiverTest, wrongMessageType)
{
    const int clientId = 42;
    const int requestId = 24324;
    const std::string key = "KEY_NAME";

    const common::GetRequest gr{
        .mRequestId = requestId,
        .mKey = key,
    };

    const auto rawRequest = serialize(gr);

    EXPECT_CALL(mMockIGetRequestHandler, handleGet(_, _)).Times(0);

    getRequestReceiver.onReceive(clientId, common::MessageType::SUBSCRIBE_REQUEST, rawRequest);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
