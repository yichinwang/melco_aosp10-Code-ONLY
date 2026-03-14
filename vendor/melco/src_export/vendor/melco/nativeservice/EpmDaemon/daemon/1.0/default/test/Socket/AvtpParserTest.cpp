/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AvtpParser.h"

#include "AvtpHeader.h"

#include "MockIAvtpListener.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

using ::testing::_;
using ::testing::StrictMock;
using ::testing::Test;

/**
 * AvtpParserTest - class to test AvtpParser.
 */
class AvtpParserTest : public Test {
protected:
    virtual ~AvtpParserTest() override;

    StrictMock<MockIAvtpListener> avtpListenerMock;

    AvtpParser avtpParser{avtpListenerMock};
};

AvtpParserTest::~AvtpParserTest() {}

TEST_F(AvtpParserTest, emptyPacket)
{
    const std::vector<uint8_t> emptyPacket;
    avtpParser.onReceive(emptyPacket);
}

TEST_F(AvtpParserTest, packetSizeIsLessThanAvtpHeader)
{
    const std::vector<uint8_t> smallPacket(sizeof(AvtpHeader) - 1);
    avtpParser.onReceive(smallPacket);
}

TEST_F(AvtpParserTest, packetSizeIsEqualToAvtpHeader)
{
    const std::vector<uint8_t> smallPacket(sizeof(AvtpHeader));
    avtpParser.onReceive(smallPacket);
}

TEST_F(AvtpParserTest, correctlyPassesPacketData)
{
    AvtpHeader avtpHeader;
    const auto avtpHeaderPtr = reinterpret_cast<const uint8_t*>(&avtpHeader);

    const std::vector<uint8_t> data{1, 2, 3};

    std::vector<uint8_t> avtpHeaderPacket(avtpHeaderPtr, avtpHeaderPtr + sizeof(AvtpHeader));
    avtpHeaderPacket.insert(std::cend(avtpHeaderPacket), std::cbegin(data), std::cend(data));

    EXPECT_CALL(avtpListenerMock, onReceive(_, data)).Times(1);

    avtpParser.onReceive(avtpHeaderPacket);
}

TEST_F(AvtpParserTest, correctlyPassesZeroStatus)
{
    const uint16_t statusLength = 0;
    AvtpHeader avtpHeader{
        .statusLength = statusLength,
    };
    const auto avtpHeaderPtr = reinterpret_cast<const uint8_t*>(&avtpHeader);
    std::vector<uint8_t> avtpHeaderPacket(avtpHeaderPtr, avtpHeaderPtr + sizeof(AvtpHeader));
    // just add some data, so the packet will be considered as valid
    avtpHeaderPacket.emplace_back(0);

    EXPECT_CALL(avtpListenerMock, onReceive(statusLength, _)).Times(1);

    avtpParser.onReceive(avtpHeaderPacket);
}

TEST_F(AvtpParserTest, correctlyPassesNonZeroStatus)
{
    const uint16_t statusLength = 246;
    // Status is stored in the first five bits of statusLength field.
    const uint8_t expectedStatus = statusLength >> 11;
    AvtpHeader avtpHeader{
        .statusLength = bswap_16(statusLength),
    };
    const auto avtpHeaderPtr = reinterpret_cast<const uint8_t*>(&avtpHeader);
    std::vector<uint8_t> avtpHeaderPacket(avtpHeaderPtr, avtpHeaderPtr + sizeof(AvtpHeader));
    // just add some data, so the packet will be considered as valid
    avtpHeaderPacket.emplace_back(0);

    EXPECT_CALL(avtpListenerMock, onReceive(expectedStatus, _)).Times(1);

    avtpParser.onReceive(avtpHeaderPacket);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
