/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include <condition_variable>
#include <future>
#include <gtest/gtest.h>
#include <thread>

#include "SubscribeResponseReceiver.h"
#include <MessageType.h>
#include <SubscriptionResponse.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace lib {

using namespace common;
using namespace testing;

class SubscribeResponseReceiverTest : public Test {
protected:
    ParamType mType = ParamType::TYPE_RAW;
    const int REQUEST_ID = 1234;
    const SubscriptionResponseStatus status = SubscriptionResponseStatus::KEY_NOT_FOUND;
    SubscriptionResponse sr{REQUEST_ID, status, mType};
    SubscribeResponseReceiver responseReceiver;
};

TEST_F(SubscribeResponseReceiverTest, receive_response)
{
    std::thread thread{[this]() {
        responseReceiver.initResult(REQUEST_ID);
        ASSERT_EQ(responseReceiver.getResult(REQUEST_ID), status);
    }};

    const std::chrono::milliseconds shortTimeout{100};
    std::this_thread::sleep_for(shortTimeout);

    std::vector<uint8_t> data = serialize(sr);
    responseReceiver.onReceive(MessageType::SUBSCRIBE_REQUEST, data);

    thread.join();
}

TEST_F(SubscribeResponseReceiverTest, receive_response_timeout)
{
    std::thread thread{[this]() {
        responseReceiver.initResult(REQUEST_ID);
        ASSERT_EQ(responseReceiver.getResult(REQUEST_ID),
                  SubscriptionResponseStatus::SUBSCRIBE_TIMEOUT);
    }};

    const std::chrono::milliseconds longTimeout{1000 + 100};
    std::this_thread::sleep_for(longTimeout);

    std::vector<uint8_t> data = serialize(sr);
    responseReceiver.onReceive(MessageType::SUBSCRIBE_REQUEST, data);

    thread.join();
}

TEST_F(SubscribeResponseReceiverTest, receiveResponseRequestIdNotExist)
{
    std::vector<uint8_t> data = serialize(sr);
    responseReceiver.onReceive(MessageType::SUBSCRIBE_REQUEST, data);
}

TEST_F(SubscribeResponseReceiverTest, receiveResponseTimeout)
{
    ASSERT_EQ(responseReceiver.getResult(REQUEST_ID),
              SubscriptionResponseStatus::SUBSCRIBE_TIMEOUT);
    std::this_thread::sleep_for(std::chrono::milliseconds(100));
}

}  // namespace lib
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
