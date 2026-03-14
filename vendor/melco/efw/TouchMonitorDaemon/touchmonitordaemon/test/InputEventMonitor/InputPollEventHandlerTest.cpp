/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "InputPollEventHandler.h"

#include "MockInputEventListener.h"
#include "MockInputEventReader.h"

#include <gtest/gtest.h>

static bool operator==(const input_event& lhs, const input_event& rhs)
{
    return lhs.type == rhs.type;
}

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace touchmonitordaemon {

using testing::Return;

class InputPollEventHandlerTest : public testing::Test {
public:
    testing::StrictMock<MockInputEventReader> mMockInputEventReader;
    testing::StrictMock<MockInputEventListener> mMockInputEventListener;

    InputPollEventHandler mInputPollEventHandler{mMockInputEventReader, mMockInputEventListener};
};

TEST_F(InputPollEventHandlerTest, onPollEvents_noFds) { mInputPollEventHandler.onPollEvent({}); }

TEST_F(InputPollEventHandlerTest, onPollEvents_noEvents)
{
    constexpr int testFd = 1;
    const std::vector<int> fds{testFd};
    const std::vector<input_event> emptyEvents;

    EXPECT_CALL(mMockInputEventReader, readEvents(testFd)).WillOnce(Return(emptyEvents));

    mInputPollEventHandler.onPollEvent(fds);
}

TEST_F(InputPollEventHandlerTest, onPollEvents_multipleEvents)
{
    constexpr int testFd = 1;
    const std::vector<int> fds{testFd};
    const std::vector<input_event> events{
        {.code = 1},
        {.code = 2},
    };

    EXPECT_CALL(mMockInputEventReader, readEvents(testFd)).WillOnce(Return(events));
    EXPECT_CALL(mMockInputEventListener, onInputEvent(events)).Times(1);

    mInputPollEventHandler.onPollEvent(fds);
}

}  // namespace touchmonitordaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
