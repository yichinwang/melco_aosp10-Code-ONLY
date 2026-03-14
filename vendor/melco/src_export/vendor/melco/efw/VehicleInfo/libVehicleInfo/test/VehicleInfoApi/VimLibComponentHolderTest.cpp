/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include <string>
#include <vector>

#include "IRequestSenderMock.h"
#include "ISocketSubscriptionMock.h"
#include "VimLibComponentHolder.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace lib {

using ::testing::_;
using ::testing::NiceMock;

/**
 * Verifies that the function registerReceiverCall of the interface
 * ISocketSubscription can be called.
 */
TEST(VimLibComponentHolderTest, registerReceiverCall)
{
    // Arrangements
    NiceMock<IRequestSenderMock> mIRequestSenderMock;
    NiceMock<ISocketSubscriptionMock> mISocketSubscriptionMock;

    // Verification
    EXPECT_CALL(mISocketSubscriptionMock,
                registerReceiver(common::MessageType::SUBSCRIBE_RESPONSE, _))
        .Times(1);
    EXPECT_CALL(mISocketSubscriptionMock,
                registerReceiver(common::MessageType::UNSUBSCRIBE_RESPONSE, _))
        .Times(1);
    EXPECT_CALL(mISocketSubscriptionMock, registerReceiver(common::MessageType::GET_RESPONSE, _))
        .Times(1);
    EXPECT_CALL(mISocketSubscriptionMock, registerReceiver(common::MessageType::SET_RESPONSE, _))
        .Times(1);
    EXPECT_CALL(mISocketSubscriptionMock, registerReceiver(common::MessageType::NOTIFY_CHANGES, _))
        .Times(1);

    // Action
    VimLibComponentHolder mVimLibComponentHolder(mIRequestSenderMock, mISocketSubscriptionMock);
}

/**
 * Verifies that the function send() of RequestSender module can be called if
 * request handlers sends a request.
 */
TEST(VimLibComponentHolderTest, sendCall)
{
    // Arrangements
    std::vector<uint8_t> outData = {1, 2, 3, 4, 5};
    std::vector<uint8_t> inData;
    NiceMock<IRequestSenderMock> mIRequestSenderMock;
    NiceMock<ISocketSubscriptionMock> mISocketSubscriptionMock;
    VimLibComponentHolder mVimLibComponentHolder(mIRequestSenderMock, mISocketSubscriptionMock);
    ISubscriptionManager& mSubscriptionHolder = mVimLibComponentHolder.getSubscriptionManager();
    IGetRequestHandler& mGetRequestHandler = mVimLibComponentHolder.getRequestHandler();
    ISetRequestHandler& mSetRequestHandler = mVimLibComponentHolder.setRequestHandler();

    // Verification
    EXPECT_CALL(mIRequestSenderMock, send(_)).Times(4);

    // Action
    mSubscriptionHolder.subscribe(std::string("Param"));
    mSubscriptionHolder.unsubscribe(std::string("Param"));
    mGetRequestHandler.get(std::string("Param"), inData);
    mSetRequestHandler.set(std::string("Param"), outData);
}

TEST(VimLibComponentHolderTest, trigger_all_destructors_for_different_memory_types)
{
    NiceMock<IRequestSenderMock> mIRequestSenderMock;
    NiceMock<ISocketSubscriptionMock> mISocketSubscriptionMock;
    auto vimLibComponentHolder{
        std::make_unique<VimLibComponentHolder>(mIRequestSenderMock, mISocketSubscriptionMock)};
}

}  // namespace lib
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
