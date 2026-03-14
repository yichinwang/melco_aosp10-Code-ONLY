/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GetAvnuCountersResponseReceiver.h"
#include "AecpHeader.h"
#include "AvnuCounters.h"
#include "MockAvnuCountersResponseListener.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include <vector>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

using ::testing::_;
using ::testing::Matcher;
using ::testing::Test;

class GetAvnuCountersResponseReceiverTest : public Test {
public:
    GetAvnuCountersResponseReceiverTest()
        : mGetAvnuCountersResponseReceiver{mAvnuCountersResponseListener}
    {
    }

protected:
    ~GetAvnuCountersResponseReceiverTest();

    MockAvnuCountersResponseListener mAvnuCountersResponseListener;
    GetAvnuCountersResponseReceiver mGetAvnuCountersResponseReceiver;
};

GetAvnuCountersResponseReceiverTest::~GetAvnuCountersResponseReceiverTest() {}

TEST_F(GetAvnuCountersResponseReceiverTest, onTimeout)
{
    EXPECT_CALL(mAvnuCountersResponseListener, onTimeout());
    mGetAvnuCountersResponseReceiver.onTimeout(AecpHeader{});
}

TEST_F(GetAvnuCountersResponseReceiverTest, onReceive)
{
    constexpr ECounterGroup type = ECounterGroup::AVB_INTERFACE;
    constexpr AecpHeader aecpHeader = {
        .descriptorType = static_cast<uint16_t>(type),
    };

    EXPECT_CALL(mAvnuCountersResponseListener, onError(type)).Times(1);

    mGetAvnuCountersResponseReceiver.onReceive(0, aecpHeader, std::vector<uint8_t>{});
}

TEST_F(GetAvnuCountersResponseReceiverTest, onReceive_no_success_status)
{
    constexpr ECounterGroup type = ECounterGroup::STREAM_INPUT;
    EXPECT_CALL(mAvnuCountersResponseListener, onError(type)).Times(1);

    mGetAvnuCountersResponseReceiver.onReceive(
        0x01, AecpHeader{.descriptorType = static_cast<uint16_t>(type)},
        std::vector<uint8_t>(AVNU_COUNTERS_INPUT_VECTOR_SIZE * 4, 1));
}

TEST_F(GetAvnuCountersResponseReceiverTest, onReceive_aecp_notEmpty_STREAM_INPUT)
{
    ECounterGroup group = ECounterGroup::STREAM_INPUT;

    EXPECT_CALL(mAvnuCountersResponseListener, onReceive(group, testing::_)).Times(1);

    mGetAvnuCountersResponseReceiver.onReceive(
        0, AecpHeader{.descriptorType = static_cast<uint16_t>(group)},
        std::vector<uint8_t>(AVNU_COUNTERS_INPUT_VECTOR_SIZE * 4, 1));
}

TEST_F(GetAvnuCountersResponseReceiverTest, onReceive_aecp_notEmpty_else)
{
    constexpr ECounterGroup type = ECounterGroup::STREAM_INPUT;

    EXPECT_CALL(mAvnuCountersResponseListener, onError(type)).Times(1);

    mGetAvnuCountersResponseReceiver.onReceive(
        0, AecpHeader{.descriptorType = static_cast<uint16_t>(type)},
        std::vector<uint8_t>(AVNU_COUNTERS_INPUT_VECTOR_SIZE, 1));
}

TEST_F(GetAvnuCountersResponseReceiverTest, onReceive_dataEmptyDescriptorValid_checkOnErrorCalled)
{
    constexpr ECounterGroup type = ECounterGroup::STREAM_INPUT;

    EXPECT_CALL(mAvnuCountersResponseListener, onError(type)).Times(1);

    std::vector<uint8_t> data;
    mGetAvnuCountersResponseReceiver.onReceive(
        0x01, AecpHeader{.descriptorType = static_cast<uint16_t>(type)}, data);
}

TEST_F(GetAvnuCountersResponseReceiverTest,
       onReceive_dataValidDescriptorTypeValid_checkOnErrorCalled)
{
    constexpr ECounterGroup type = ECounterGroup::STREAM_INPUT;

    EXPECT_CALL(mAvnuCountersResponseListener, onError(type)).Times(1);

    std::vector<uint8_t> data(AVNU_COUNTERS_INPUT_VECTOR_SIZE * 4, 1);
    mGetAvnuCountersResponseReceiver.onReceive(
        0x01, AecpHeader{.descriptorType = static_cast<uint16_t>(type)}, data);
}

TEST_F(GetAvnuCountersResponseReceiverTest,
       onReceive_descriptorTypeUnknownDataValid_checkOnErrorCalled3)
{
    constexpr ECounterGroup type = ECounterGroup::STREAM_INPUT;

    EXPECT_CALL(mAvnuCountersResponseListener, onError(type)).Times(1);

    std::vector<uint8_t> data(AVNU_COUNTERS_INPUT_VECTOR_SIZE * 4, 1);
    mGetAvnuCountersResponseReceiver.onReceive(
        0x01, AecpHeader{.descriptorType = static_cast<uint16_t>(type)}, data);
}

TEST_F(GetAvnuCountersResponseReceiverTest,
       onReceive_dataEmptyDescriptorTypeUnknown_checkOnErrorCalled4)
{
    constexpr ECounterGroup type = ECounterGroup::STREAM_INPUT;

    EXPECT_CALL(mAvnuCountersResponseListener, onError(type)).Times(1);

    std::vector<uint8_t> data;
    mGetAvnuCountersResponseReceiver.onReceive(
        0x01, AecpHeader{.descriptorType = static_cast<uint16_t>(type)}, data);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
