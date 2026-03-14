/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FsPollEventHandler.h"

#include "MockFsEventHandler.h"
#include "MockInotifyEventReader.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace touchmonitordaemon {

using testing::InSequence;
using testing::Return;

class FsPollEventHandlerTest : public testing::Test {
public:
    testing::StrictMock<MockInotifyEventReader> mMockInotifyEventReader;
    testing::StrictMock<MockFsEventHandler> mMockFsEventHandler;

    FsPollEventHandler mFsPollEventHandler{mMockInotifyEventReader, mMockFsEventHandler};
};

TEST_F(FsPollEventHandlerTest, onPollEvent_noFds)
{
    const std::vector<int> emptyFds;

    mFsPollEventHandler.onPollEvent(emptyFds);
}

TEST_F(FsPollEventHandlerTest, onPollEvent_noEvents)
{
    constexpr int testFd = 1;
    const std::vector<int> fds{testFd};

    const std::vector<InotifyEvent> emptyEvents;

    EXPECT_CALL(mMockInotifyEventReader, readEvents(testFd)).WillOnce(Return(emptyEvents));

    mFsPollEventHandler.onPollEvent(fds);
}

TEST_F(FsPollEventHandlerTest, onPollEvent_createEvent)
{
    constexpr int testFd = 1;
    const std::vector<int> fds{testFd};

    const std::string testName = "/dev/input/event1";
    const InotifyEvent testEvent{
        .type = EInotifyEventType::Create,
        .name = testName,
    };
    const std::vector<InotifyEvent> events{testEvent};

    EXPECT_CALL(mMockInotifyEventReader, readEvents(testFd)).WillOnce(Return(events));
    EXPECT_CALL(mMockFsEventHandler, onFileCreate(testName)).Times(1);

    mFsPollEventHandler.onPollEvent(fds);
}

TEST_F(FsPollEventHandlerTest, onPollEvent_deleteEvent)
{
    constexpr int testFd = 1;
    const std::vector<int> fds{testFd};

    const std::string testName = "/dev/input/event1";
    const InotifyEvent testEvent{
        .type = EInotifyEventType::Delete,
        .name = testName,
    };
    const std::vector<InotifyEvent> events{testEvent};

    EXPECT_CALL(mMockInotifyEventReader, readEvents(testFd)).WillOnce(Return(events));
    EXPECT_CALL(mMockFsEventHandler, onFileDelete(testName)).Times(1);

    mFsPollEventHandler.onPollEvent(fds);
}

TEST_F(FsPollEventHandlerTest, onPollEvent_unknownEvent)
{
    constexpr int testFd = 1;
    const std::vector<int> fds{testFd};

    const std::string testName = "/dev/input/event1";
    const InotifyEvent testEvent{
        .type = EInotifyEventType::Unknown,
        .name = testName,
    };
    const std::vector<InotifyEvent> events{testEvent};

    EXPECT_CALL(mMockInotifyEventReader, readEvents(testFd)).WillOnce(Return(events));

    mFsPollEventHandler.onPollEvent(fds);
}

}  // namespace touchmonitordaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
