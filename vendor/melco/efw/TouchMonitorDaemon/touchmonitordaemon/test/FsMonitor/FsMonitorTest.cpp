/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FsMonitor.h"

#include "MockInotifyControl.h"
#include "MockPollController.h"

#include <gtest/gtest.h>

#include <string>

static const std::string TEST_PATH = "/dev/input";

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace touchmonitordaemon {

using testing::InSequence;
using testing::Return;

class FsMonitorTest : public testing::Test {
public:
    testing::StrictMock<MockInotifyControl> mMockInotifyControl;
    testing::StrictMock<MockPollController> mMockPollController;

    FsMonitor mFsMonitor{TEST_PATH, mMockInotifyControl, mMockPollController};
};

TEST_F(FsMonitorTest, start_validFd)
{
    constexpr int validFd = 1;

    {
        InSequence seq;

        EXPECT_CALL(mMockInotifyControl, init(TEST_PATH)).WillOnce(Return(validFd));
        EXPECT_CALL(mMockPollController, addFd(validFd)).Times(1);
        EXPECT_CALL(mMockPollController, start()).Times(1);
    }

    mFsMonitor.start();
}

TEST_F(FsMonitorTest, start_invalidFd)
{
    constexpr int validFd = -1;

    EXPECT_CALL(mMockInotifyControl, init(TEST_PATH)).WillOnce(Return(validFd));

    mFsMonitor.start();
}

TEST_F(FsMonitorTest, stop)
{
    constexpr int validFd = 1;

    // call start fist so we have FD set in the FsMonitor
    EXPECT_CALL(mMockInotifyControl, init(TEST_PATH)).WillOnce(Return(validFd));
    EXPECT_CALL(mMockPollController, addFd(validFd)).Times(1);
    EXPECT_CALL(mMockPollController, start()).Times(1);
    mFsMonitor.start();

    {
        InSequence seq;

        EXPECT_CALL(mMockPollController, stop()).Times(1);
        EXPECT_CALL(mMockInotifyControl, terminate(validFd)).Times(1);
    }

    mFsMonitor.stop();
}

}  // namespace touchmonitordaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
