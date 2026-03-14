/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "Message.h"
#include "UUID.h"

#include <cstdint>
#include <utility>

//#define PRINT_DBG

#ifdef PRINT_DBG
#include <iomanip>
#include <iostream>
#include <sstream>
#endif

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace common {

enum class TestId : uint8_t { Send, Subscribe };

using TestMessage = Message<TestId>;

#ifdef PRINT_DBG
std::string rawDataToString(const std::vector<uint8_t>& data);
#endif

TEST(MessageParserTest, serializeVector)
{
    std::vector<uint8_t> rawData = {1, 2, 3, 4, 5};
    std::vector<uint8_t> rawMessageRef = {0x07, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,
                                          0x01, 0x0f, 0x01, 0x02, 0x03, 0x04, 0x05};

    TestMessage message(TestId::Subscribe, rawData);
    std::vector<uint8_t> rawMessage = message.serialize();
#ifdef PRINT_DBG
    std::cout << "Serialized message: " << rawDataToString(rawMessage) << std::endl;
    std::cout << "Reference  message: " << rawDataToString(rawMessageRef) << std::endl;
#endif
    EXPECT_EQ(std::equal(rawMessage.begin(), rawMessage.end(), rawMessageRef.begin()), true);
}

TEST(MessageParserTest, serializePairAndVector)
{
    std::pair<uint8_t, uint8_t> rawData0 = {0xaa, 0xbb};
    std::vector<uint8_t> rawData1 = {1, 2, 3, 4, 5};
    std::vector<uint8_t> rawMessageRef = {0x11, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x01,
                                          0x79, 0xaa, 0xbb, 0x05, 0x00, 0x00, 0x00, 0x00, 0x00,
                                          0x00, 0x00, 0x01, 0x02, 0x03, 0x04, 0x05};

    TestMessage message(TestId::Subscribe, pack(rawData0, rawData1));
    std::vector<uint8_t> rawMessage = message.serialize();
#ifdef PRINT_DBG
    std::cout << "Serialized message: " << rawDataToString(rawMessage) << std::endl;
    std::cout << "Reference  message: " << rawDataToString(rawMessageRef) << std::endl;
#endif
    EXPECT_EQ(std::equal(rawMessage.begin(), rawMessage.end(), rawMessageRef.begin()), true);
}

TEST(MessageParserTest, serializeUUIDAndBool)
{
    UUID uuid("1ba69c9b-47a7-45bb-868b-d5bcb167c00b");
    std::vector<uint8_t> rawMessageRef = {
        0x2f, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x01, 0xf5, 0x24, 0x00, 0x00, 0x00,
        0x00, 0x00, 0x00, 0x00, 0x31, 0x62, 0x61, 0x36, 0x39, 0x63, 0x39, 0x62, 0x2d, 0x34,
        0x37, 0x61, 0x37, 0x2d, 0x34, 0x35, 0x62, 0x62, 0x2d, 0x38, 0x36, 0x38, 0x62, 0x2d,
        0x64, 0x35, 0x62, 0x63, 0x62, 0x31, 0x36, 0x37, 0x63, 0x30, 0x30, 0x62, 0x01};

    TestMessage message(TestId::Subscribe, pack(uuid, true));
    std::vector<uint8_t> rawMessage = message.serialize();
#ifdef PRINT_DBG
    std::cout << "Serialized message: " << rawDataToString(rawMessage) << std::endl;
    std::cout << "Reference  message: " << rawDataToString(rawMessageRef) << std::endl;
#endif
    EXPECT_EQ(std::equal(rawMessage.begin(), rawMessage.end(), rawMessageRef.begin()), true);
}

TEST(MessageParserTest, parseSingleCompleteMessage)
{
    std::vector<uint8_t> rawData = {1, 2, 3, 4, 5};
    TestMessage message(TestId::Subscribe, rawData);
    std::vector<uint8_t> rawMessage = message.serialize();

    TestMessage::Parser parser;
    std::vector<TestMessage> parsedMessages = parser.parse(rawMessage);
    EXPECT_EQ(parsedMessages.size(), 1u);

    TestMessage parsedMessage = parsedMessages.front();
    EXPECT_EQ(message.type(), parsedMessage.type());
    EXPECT_EQ(std::equal(rawData.begin(), rawData.end(), parsedMessage.data().begin()), true);
}

TEST(MessageParserTest, parseMultipleCompleteMessages)
{
    const uint32_t kNumberOfMessages = 5;
    std::vector<uint8_t> rawMessages;
    std::vector<uint8_t> rawData = {1, 2, 3, 4, 5};
    for (uint32_t i = 0; i < kNumberOfMessages; ++i) {
        TestMessage message(TestId::Subscribe, rawData);
        std::vector<uint8_t> rawMessage = message.serialize();
        std::copy(rawMessage.begin(), rawMessage.end(), std::back_inserter(rawMessages));
    }

    TestMessage::Parser parser;
    std::vector<TestMessage> parsedMessages = parser.parse(rawMessages);
    EXPECT_EQ(parsedMessages.size(), kNumberOfMessages);

    for (uint32_t i = 0; i < kNumberOfMessages; ++i) {
        TestMessage parsedMessage = parsedMessages[i];
        EXPECT_EQ(std::equal(rawData.begin(), rawData.end(), parsedMessage.data().begin()), true);
    }
}

TEST(MessageParserTest, parseSinglePartialMessage)
{
    std::vector<uint8_t> rawData = {1, 2, 3, 4, 5};
    TestMessage message(TestId::Subscribe, rawData);
    std::vector<uint8_t> rawMessage = message.serialize();

    TestMessage::Parser parser;
    std::vector<TestMessage> parsedMessages;
    for (auto i = rawMessage.begin(); i != std::prev(rawMessage.end()); ++i) {
        std::vector<uint8_t> byte;
        byte.push_back(*i);
        parsedMessages = parser.parse(byte);
        EXPECT_EQ(parsedMessages.empty(), true);
    }

    std::vector<uint8_t> byte;
    byte.push_back(rawMessage.back());
    parsedMessages = parser.parse(byte);

    EXPECT_EQ(parsedMessages.size(), 1u);

    TestMessage parsedMessage = parsedMessages.front();
    EXPECT_EQ(message.type(), parsedMessage.type());
    EXPECT_EQ(std::equal(rawData.begin(), rawData.end(), parsedMessage.data().begin()), true);
}

TEST(MessageParserTest, parseMultiplePartialMessages)
{
    const uint32_t kNumberOfMessages = 5;
    std::vector<uint8_t> rawMessages;
    std::vector<uint8_t> rawData = {1, 2, 3, 4, 5};
    for (uint32_t i = 0; i < kNumberOfMessages; ++i) {
        TestMessage message(TestId::Subscribe, rawData);
        std::vector<uint8_t> rawMessage = message.serialize();
        std::copy(rawMessage.begin(), rawMessage.end(), std::back_inserter(rawMessages));
    }

    TestMessage::Parser parser;
    std::vector<TestMessage> parsedMessages;
    for (auto i = rawMessages.begin(); i != rawMessages.end(); ++i) {
        std::vector<uint8_t> byte;
        byte.push_back(*i);
        std::vector<TestMessage> vm = parser.parse(byte);
        if (!vm.empty()) {
            std::copy(vm.begin(), vm.end(), std::back_inserter(parsedMessages));
        }
    }

    EXPECT_EQ(parsedMessages.size(), kNumberOfMessages);

    for (uint32_t i = 0; i < kNumberOfMessages; ++i) {
        TestMessage parsedMessage = parsedMessages[i];
        EXPECT_EQ(std::equal(rawData.begin(), rawData.end(), parsedMessage.data().begin()), true);
    }
}

std::string rawDataToString(const std::vector<uint8_t>& data)
{
    std::stringstream ss;
    ss << std::hex;
    ss << std::setfill('0');
    for (auto it = data.begin(); it < data.end(); ++it) {
        ss << std::setw(2) << static_cast<int>(*it);
        if (it < std::prev(data.end()))
            ss << " ";
    }

    return ss.str();
}

}  // namespace common
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
