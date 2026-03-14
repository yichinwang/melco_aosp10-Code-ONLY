/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include <condition_variable>
#include <future>
#include <gtest/gtest.h>
#include <thread>

#include "GetResponseReceiver.h"
#include <GetResponse.h>
#include <MessageType.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace lib {

using namespace common;
using namespace testing;

class GetResponseReceiverTest : public Test {
protected:
    ParamType mType = ParamType::TYPE_RAW;
    const int REQUEST_ID = 1234;
    std::vector<uint8_t> mData;
    std::vector<uint8_t> responseData = {1, 2, 3};
    const GetResponseStatus status = GetResponseStatus::KEY_NOT_FOUND;
    GetResponse getResponse{REQUEST_ID, status, responseData, mType};
    GetResponseReceiver responseReceiver;
};

TEST_F(GetResponseReceiverTest, receive_response)
{
    std::thread thread{[this]() {
        responseReceiver.initResult(REQUEST_ID);
        ASSERT_EQ(responseReceiver.getResult(REQUEST_ID, mData), status);
        ASSERT_EQ(mData, responseData);
    }};

    const std::chrono::milliseconds shortTimeout{100};
    std::this_thread::sleep_for(shortTimeout);

    std::vector<uint8_t> data = serialize(getResponse);
    responseReceiver.onReceive(MessageType::GET_RESPONSE, data);

    thread.join();
}

TEST_F(GetResponseReceiverTest, receive_response_timeout)
{
    std::thread thread{[this]() {
        responseReceiver.initResult(REQUEST_ID);
        ASSERT_EQ(responseReceiver.getResult(REQUEST_ID, mData),
                  GetResponseStatus::GET_RESPONSE_TIMEOUT);
        ASSERT_TRUE(mData.empty());
    }};

    const std::chrono::milliseconds longTimeout{1000 + 100};
    std::this_thread::sleep_for(longTimeout);

    std::vector<uint8_t> data = serialize(getResponse);
    responseReceiver.onReceive(MessageType::GET_RESPONSE, data);

    thread.join();
}

TEST_F(GetResponseReceiverTest, receiveWrongMessageType)
{
    std::vector<uint8_t> data = serialize(getResponse);
    responseReceiver.onReceive(MessageType::SUBSCRIBE_RESPONSE, data);
}

TEST_F(GetResponseReceiverTest, receiveResponseRequestIdNotExist)
{
    std::vector<uint8_t> data = serialize(getResponse);
    responseReceiver.onReceive(MessageType::GET_RESPONSE, data);
    ASSERT_TRUE(mData.empty());
}

TEST_F(GetResponseReceiverTest, receiveResponseTimeout)
{
    ASSERT_EQ(responseReceiver.getResult(REQUEST_ID, mData),
              GetResponseStatus::GET_RESPONSE_TIMEOUT);
    std::this_thread::sleep_for(std::chrono::milliseconds(100));
    ASSERT_TRUE(mData.empty());
}

}  // namespace lib
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
