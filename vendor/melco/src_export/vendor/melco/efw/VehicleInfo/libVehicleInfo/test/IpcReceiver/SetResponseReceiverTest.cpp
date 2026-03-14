/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include <condition_variable>
#include <future>
#include <gtest/gtest.h>
#include <thread>

#include "SetResponseReceiver.h"
#include <MessageType.h>
#include <SetResponse.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace lib {

using namespace common;
using namespace testing;

class SetResponseReceiverTest : public Test {
protected:
    ParamType mType = ParamType::TYPE_RAW;
    const int REQUEST_ID = 1234;
    const SetResponseStatus status = SetResponseStatus::KEY_NOT_FOUND;
    SetResponse setResponse{REQUEST_ID, status, mType};
    SetResponseReceiver responseReceiver;
};

TEST_F(SetResponseReceiverTest, receive_response)
{
    std::thread thread{[this]() {
        responseReceiver.initResult(REQUEST_ID);
        ASSERT_EQ(responseReceiver.getResult(REQUEST_ID), status);
    }};

    const std::chrono::milliseconds shortTimeout{100};
    std::this_thread::sleep_for(shortTimeout);

    std::vector<uint8_t> data = serialize(setResponse);
    responseReceiver.onReceive(MessageType::SET_RESPONSE, data);

    thread.join();
}

TEST_F(SetResponseReceiverTest, receive_response_timeout)
{
    std::thread thread{[this]() {
        responseReceiver.initResult(REQUEST_ID);
        ASSERT_EQ(responseReceiver.getResult(REQUEST_ID), SetResponseStatus::SET_RESPONSE_TIMEOUT);
    }};

    const std::chrono::milliseconds longTimeout{1000 + 100};
    std::this_thread::sleep_for(longTimeout);

    std::vector<uint8_t> data = serialize(setResponse);
    responseReceiver.onReceive(MessageType::SET_RESPONSE, data);

    thread.join();
}

TEST_F(SetResponseReceiverTest, receiveWrongMessageType)
{
    std::vector<uint8_t> data = serialize(setResponse);
    responseReceiver.onReceive(MessageType::SUBSCRIBE_RESPONSE, data);
}

TEST_F(SetResponseReceiverTest, receiveResponseRequestIdNotExist)
{
    std::vector<uint8_t> data = serialize(setResponse);
    responseReceiver.onReceive(MessageType::SET_RESPONSE, data);
}

TEST_F(SetResponseReceiverTest, receiveResponseTimeout)
{
    ASSERT_EQ(responseReceiver.getResult(REQUEST_ID), SetResponseStatus::SET_RESPONSE_TIMEOUT);
    std::this_thread::sleep_for(std::chrono::milliseconds(100));
}

}  // namespace lib
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
