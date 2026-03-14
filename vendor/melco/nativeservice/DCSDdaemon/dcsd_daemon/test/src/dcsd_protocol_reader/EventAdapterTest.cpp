/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MockDcsdEventReader.h"
#include "dcsd_event_reader.h"
#include "event_adapter.h"
#include "helpers/knob_control_builder.h"
#include "version_builder.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

using ::testing::_;

class EventAdapterTest : public ::testing::Test {
public:
    EventAdapterTest()
        : mMockDcsdEventReader(std::make_shared<MockDcsdEventReader>())
        , mEventAdapter(mMockDcsdEventReader)
    {
    }

protected:
    std::shared_ptr<MockDcsdEventReader> mMockDcsdEventReader;
    EventAdapter mEventAdapter;
};

TEST_F(EventAdapterTest, MakeEvent)
{
    auto event1 = RawVersion(1, 2, 3, 5, DcsdType::DCSD84_NOMT).getRawPacket();

    EXPECT_CALL(*(MockDcsdEventReader*)mMockDcsdEventReader.get(), readEvent(_, _)).Times(1);
    mEventAdapter.operator()(event1);

    auto event2 =
        RawKnobControl({3, KnobDirection::KNOB_INC_POS}, {0, KnobDirection::KNOB_NO_CHANGE})
            .getRawPacket();

    EXPECT_CALL(*(MockDcsdEventReader*)mMockDcsdEventReader.get(), readEvent(_, _)).Times(1);
    mEventAdapter.operator()(event2);

    DynByteBuf event3 = std::vector<uint8_t>();

    EXPECT_CALL(*(MockDcsdEventReader*)mMockDcsdEventReader.get(), readEvent(_, _)).Times(1);
    mEventAdapter.operator()(event3);
}

TEST_F(EventAdapterTest, EmptyParamCase)
{
    EXPECT_CALL(*(MockDcsdEventReader*)mMockDcsdEventReader.get(), readEvent(_, _)).Times(1);
    mEventAdapter.operator()({});
}

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com