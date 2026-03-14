/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "InputEventDispatcher.h"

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

using testing::InSequence;
using testing::StrictMock;

static const std::vector<input_event> TEST_DATA = {
    {
        .type = EV_KEY,
        .code = ABS_MT_SLOT,
    },
    {
        .type = EV_ABS,
        .code = SYN_REPORT,
    },
};

class InputEventDispatcherTest : public testing::Test {
public:
    StrictMock<MockInputEventListener> mMockInputEventListener;
    InputEventDispatcher mInputEventDispatcher;
};

TEST_F(InputEventDispatcherTest, CallsSingleListener)
{
    EXPECT_CALL(mMockInputEventListener, onInputEvent(TEST_DATA)).Times(1);

    mInputEventDispatcher.addListener(mMockInputEventListener);
    mInputEventDispatcher.onInputEvent(TEST_DATA);
}

TEST_F(InputEventDispatcherTest, CallsMultipleListenersInTheSpecifiedOrder)
{
    StrictMock<MockInputEventListener> mMockInputEventListener1;
    StrictMock<MockInputEventListener> mMockInputEventListener2;

    {
        InSequence seq;

        EXPECT_CALL(mMockInputEventListener, onInputEvent(TEST_DATA)).Times(1);
        EXPECT_CALL(mMockInputEventListener1, onInputEvent(TEST_DATA)).Times(1);
        EXPECT_CALL(mMockInputEventListener2, onInputEvent(TEST_DATA)).Times(1);
    }

    mInputEventDispatcher.addListener(mMockInputEventListener);
    mInputEventDispatcher.addListener(mMockInputEventListener1);
    mInputEventDispatcher.addListener(mMockInputEventListener2);

    mInputEventDispatcher.onInputEvent(TEST_DATA);
}

}  // namespace touchmonitordaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
