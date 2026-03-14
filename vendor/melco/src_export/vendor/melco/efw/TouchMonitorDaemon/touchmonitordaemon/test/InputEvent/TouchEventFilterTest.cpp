/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TouchEventFilter.h"

#include "MockInputEventListener.h"

#include <gtest/gtest.h>

static bool operator==(const input_event& lhs, const input_event& rhs)
{
    return lhs.type == rhs.type && lhs.code == rhs.code;
}

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace touchmonitordaemon {

using testing::ElementsAre;

class TouchEventFilterTest : public testing::Test {
public:
    testing::StrictMock<MockInputEventListener> mMockInputEventListener;
    TouchEventFilter mTouchEventFilter{mMockInputEventListener};
};

TEST_F(TouchEventFilterTest, DoesNotCallListenerIfNoEvents) { mTouchEventFilter.onInputEvent({}); }

TEST_F(TouchEventFilterTest, DoesNotCallListenerIfNoExpectedEvents)
{
    input_event inputEvent1 = {
        .type = EV_KEY,
        .code = ABS_MT_SLOT,
    };

    input_event inputEvent2 = {
        .type = EV_ABS,
        .code = SYN_REPORT,
    };

    mTouchEventFilter.onInputEvent({inputEvent1, inputEvent2});
}

TEST_F(TouchEventFilterTest, PassesOnlyExpectedEvents)
{
    input_event inputEvent1 = {
        .type = EV_ABS,
        .code = ABS_MT_SLOT,
    };

    input_event inputEvent2 = {
        .type = EV_ABS,
        .code = SYN_REPORT,
    };

    EXPECT_CALL(mMockInputEventListener, onInputEvent(ElementsAre(inputEvent1))).Times(1);

    mTouchEventFilter.onInputEvent({inputEvent1, inputEvent2});
}

TEST_F(TouchEventFilterTest, PassesAllExpectedEvents)
{
    input_event inputEvent1 = {
        .type = EV_ABS,
        .code = ABS_MT_SLOT,
    };

    input_event inputEvent2 = {
        .type = EV_ABS,
        .code = ABS_MT_POSITION_X,
    };

    input_event inputEvent3 = {
        .type = EV_ABS,
        .code = ABS_MT_POSITION_Y,
    };

    input_event inputEvent4 = {
        .type = EV_ABS,
        .code = ABS_MT_TRACKING_ID,
    };

    EXPECT_CALL(mMockInputEventListener,
                onInputEvent(ElementsAre(inputEvent1, inputEvent2, inputEvent3, inputEvent4)))
        .Times(1);

    mTouchEventFilter.onInputEvent({inputEvent1, inputEvent2, inputEvent3, inputEvent4});
}

}  // namespace touchmonitordaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
