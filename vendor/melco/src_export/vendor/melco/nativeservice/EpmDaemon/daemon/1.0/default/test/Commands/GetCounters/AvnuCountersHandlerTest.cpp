/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AvnuCountersHandler.h"
#include "AvnuCounters.h"
#include "MockAvnuCountersReceiver.h"
#include "MockGetAvnuCountersSender.h"
#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include <memory>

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
using ::testing::NiceMock;
using ::testing::SizeIs;
using ::testing::StaticAssertTypeEq;
using ::testing::Test;

class AvnuCountersHandlerTest : public Test {
public:
    AvnuCountersHandlerTest()
        : mAvnuCountersReceiver{std::make_shared<NiceMock<MockAvnuCountersReceiver>>()}
        , mAvnuCountersHandler{mGetAvnuCountersSender}
    {
    }

protected:
    ~AvnuCountersHandlerTest();

    NiceMock<MockGetAvnuCountersSender> mGetAvnuCountersSender;
    std::shared_ptr<NiceMock<MockAvnuCountersReceiver>> mAvnuCountersReceiver;
    AvnuCountersHandler mAvnuCountersHandler;
};

AvnuCountersHandlerTest::~AvnuCountersHandlerTest() {}

TEST_F(AvnuCountersHandlerTest, requestCounters)
{
    const AvnuCounters counters =
        AvnuCounters(std::vector<uint32_t>(AVNU_COUNTERS_INPUT_VECTOR_SIZE, 1));

    {
        ::testing::InSequence s;
        EXPECT_CALL(mGetAvnuCountersSender, sendGetCountersRequest(ECounterGroup::STREAM_INPUT))
            .Times(1);
        EXPECT_CALL(mGetAvnuCountersSender, sendGetCountersRequest(ECounterGroup::AVB_INTERFACE))
            .Times(1);
        EXPECT_CALL(mGetAvnuCountersSender, sendGetCountersRequest(ECounterGroup::CLOCK_DOMAIN))
            .Times(1);
    }

    mAvnuCountersHandler.requestCounters(mAvnuCountersReceiver);
    mAvnuCountersHandler.onReceive(ECounterGroup::STREAM_INPUT, counters);
    mAvnuCountersHandler.onReceive(ECounterGroup::AVB_INTERFACE, counters);
    mAvnuCountersHandler.onReceive(ECounterGroup::CLOCK_DOMAIN, counters);
}

TEST_F(AvnuCountersHandlerTest, requestCounters_multipleInvoke)
{
    mAvnuCountersHandler.requestCounters(mAvnuCountersReceiver);
    mAvnuCountersHandler.requestCounters(mAvnuCountersReceiver);
}

TEST_F(AvnuCountersHandlerTest, onError)
{
    const AvnuCounters counters =
        AvnuCounters(std::vector<uint32_t>(AVNU_COUNTERS_INPUT_VECTOR_SIZE, 1));
    mAvnuCountersHandler.requestCounters(mAvnuCountersReceiver);
    mAvnuCountersHandler.onReceive(ECounterGroup::STREAM_INPUT, counters);
    mAvnuCountersHandler.onError(ECounterGroup::AVB_INTERFACE);

    EXPECT_CALL(*mAvnuCountersReceiver, onReceive(_)).Times(1);

    mAvnuCountersHandler.onError(ECounterGroup::CLOCK_DOMAIN);
}

TEST_F(AvnuCountersHandlerTest, onError_empty_receiver)
{
    EXPECT_CALL(*mAvnuCountersReceiver, onReceive(_)).Times(0);

    mAvnuCountersHandler.onError(ECounterGroup::CLOCK_DOMAIN);
}

TEST_F(AvnuCountersHandlerTest, onTimeout)
{
    const AvnuCounters counters =
        AvnuCounters(std::vector<uint32_t>(AVNU_COUNTERS_INPUT_VECTOR_SIZE, 1));
    mAvnuCountersHandler.requestCounters(mAvnuCountersReceiver);
    mAvnuCountersHandler.onReceive(ECounterGroup::STREAM_INPUT, counters);
    mAvnuCountersHandler.onTimeout();

    EXPECT_CALL(*mAvnuCountersReceiver, onReceive(_)).Times(1);

    mAvnuCountersHandler.onTimeout();
}

TEST_F(AvnuCountersHandlerTest, onTimeout_empty_receiver)
{
    EXPECT_CALL(*mAvnuCountersReceiver, onReceive(_)).Times(0);

    mAvnuCountersHandler.onTimeout();
}

TEST_F(AvnuCountersHandlerTest, onReceive)
{
    const AvnuCounters counters =
        AvnuCounters(std::vector<uint32_t>(AVNU_COUNTERS_INPUT_VECTOR_SIZE, 1));
    mAvnuCountersHandler.requestCounters(mAvnuCountersReceiver);
    mAvnuCountersHandler.onReceive(ECounterGroup::STREAM_INPUT, counters);
    mAvnuCountersHandler.onReceive(ECounterGroup::AVB_INTERFACE, counters);

    EXPECT_CALL(*mAvnuCountersReceiver, onReceive(SizeIs(3)));

    mAvnuCountersHandler.onReceive(ECounterGroup::CLOCK_DOMAIN, counters);
}

TEST_F(AvnuCountersHandlerTest, onReceive_empty_receiver)
{
    const AvnuCounters counters =
        AvnuCounters(std::vector<uint32_t>(AVNU_COUNTERS_INPUT_VECTOR_SIZE, 1));

    EXPECT_CALL(*mAvnuCountersReceiver, onReceive(_)).Times(0);

    mAvnuCountersHandler.onReceive(ECounterGroup::CLOCK_DOMAIN, counters);
}

TEST_F(AvnuCountersHandlerTest, request_Counters_premature_request_onReceive)
{
    const AvnuCounters counters =
        AvnuCounters(std::vector<uint32_t>(AVNU_COUNTERS_INPUT_VECTOR_SIZE, 1));

    EXPECT_CALL(mGetAvnuCountersSender, sendGetCountersRequest(ECounterGroup::STREAM_INPUT))
        .Times(1);
    EXPECT_CALL(mGetAvnuCountersSender, sendGetCountersRequest(ECounterGroup::AVB_INTERFACE))
        .Times(1);

    mAvnuCountersHandler.requestCounters(mAvnuCountersReceiver);
    mAvnuCountersHandler.onReceive(ECounterGroup::STREAM_INPUT, counters);

    EXPECT_CALL(mGetAvnuCountersSender, sendGetCountersRequest(_)).Times(0);

    mAvnuCountersHandler.requestCounters(mAvnuCountersReceiver);
}

TEST_F(AvnuCountersHandlerTest, request_Counters_premature_request_onReceive_ERROR)
{
    const AvnuCounters counters =
        AvnuCounters(std::vector<uint32_t>(AVNU_COUNTERS_INPUT_VECTOR_SIZE, 1));

    EXPECT_CALL(mGetAvnuCountersSender, sendGetCountersRequest(ECounterGroup::STREAM_INPUT))
        .Times(1);
    EXPECT_CALL(mGetAvnuCountersSender, sendGetCountersRequest(ECounterGroup::AVB_INTERFACE))
        .Times(1);

    mAvnuCountersHandler.requestCounters(mAvnuCountersReceiver);
    mAvnuCountersHandler.onError(ECounterGroup::STREAM_INPUT);

    EXPECT_CALL(mGetAvnuCountersSender, sendGetCountersRequest(_)).Times(0);

    mAvnuCountersHandler.requestCounters(mAvnuCountersReceiver);
}

TEST_F(AvnuCountersHandlerTest, request_Counters_premature_request_receive_onTimeout)
{
    const AvnuCounters counters =
        AvnuCounters(std::vector<uint32_t>(AVNU_COUNTERS_INPUT_VECTOR_SIZE, 1));

    EXPECT_CALL(mGetAvnuCountersSender, sendGetCountersRequest(ECounterGroup::STREAM_INPUT))
        .Times(1);
    EXPECT_CALL(mGetAvnuCountersSender, sendGetCountersRequest(ECounterGroup::AVB_INTERFACE))
        .Times(1);

    mAvnuCountersHandler.requestCounters(mAvnuCountersReceiver);
    mAvnuCountersHandler.onTimeout();

    EXPECT_CALL(mGetAvnuCountersSender, sendGetCountersRequest(_)).Times(0);

    mAvnuCountersHandler.requestCounters(mAvnuCountersReceiver);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
