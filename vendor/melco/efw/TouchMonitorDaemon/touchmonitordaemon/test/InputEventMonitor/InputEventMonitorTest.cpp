/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "InputEventMonitor.h"

#include "MockDirectoryScanner.h"
#include "MockFileControl.h"
#include "MockPollController.h"

#include <gtest/gtest.h>

static const std::string INPUT_DIR = "/dev/input";

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace touchmonitordaemon {

using testing::Return;

static std::string joinPath(const std::string& arg1, const std::string& arg2)
{
    return arg1 + "/" + arg2;
}

class InputEventMonitorTest : public testing::Test {
public:
    testing::StrictMock<MockDirectoryScanner> mMockDirectoryScanner;
    testing::StrictMock<MockFileControl> mMockFileControl;
    testing::StrictMock<MockPollController> mMockPollController;

    InputEventMonitor mInputEventMonitor{mMockDirectoryScanner, mMockFileControl,
                                         mMockPollController};
};

TEST_F(InputEventMonitorTest, start_emptyDir)
{
    const std::vector<std::string> emptyDir;

    EXPECT_CALL(mMockDirectoryScanner, scanDirectory(INPUT_DIR)).WillOnce(Return(emptyDir));
    EXPECT_CALL(mMockPollController, start()).Times(1);

    mInputEventMonitor.start();
}

TEST_F(InputEventMonitorTest, start_multipleDevicesSuccess)
{
    constexpr int readonlyFlag = 0x0000;

    constexpr int testFd1 = 1;
    const std::string testDev1 = "event1";

    constexpr int testFd2 = 2;
    const std::string testDev2 = "event2";

    const std::vector<std::string> dirContent{testDev1, testDev2};

    EXPECT_CALL(mMockDirectoryScanner, scanDirectory(INPUT_DIR)).WillOnce(Return(dirContent));

    EXPECT_CALL(mMockFileControl, open(joinPath(INPUT_DIR, testDev1), readonlyFlag))
        .WillOnce(Return(testFd1));
    EXPECT_CALL(mMockPollController, addFd(testFd1)).Times(1);

    EXPECT_CALL(mMockFileControl, open(joinPath(INPUT_DIR, testDev2), readonlyFlag))
        .WillOnce(Return(testFd2));
    EXPECT_CALL(mMockPollController, addFd(testFd2)).Times(1);

    EXPECT_CALL(mMockPollController, start()).Times(1);

    mInputEventMonitor.start();
}

TEST_F(InputEventMonitorTest, start_multipleDevicesOneFailed)
{
    constexpr int readonlyFlag = 0x0000;

    constexpr int testFd1 = 1;
    const std::string testDev1 = "event1";

    constexpr int testFd2 = -1;
    const std::string testDev2 = "event2";

    const std::vector<std::string> dirContent{testDev1, testDev2};

    EXPECT_CALL(mMockDirectoryScanner, scanDirectory(INPUT_DIR)).WillOnce(Return(dirContent));

    EXPECT_CALL(mMockFileControl, open(joinPath(INPUT_DIR, testDev1), readonlyFlag))
        .WillOnce(Return(testFd1));
    EXPECT_CALL(mMockPollController, addFd(testFd1)).Times(1);

    EXPECT_CALL(mMockFileControl, open(joinPath(INPUT_DIR, testDev2), readonlyFlag))
        .WillOnce(Return(testFd2));

    EXPECT_CALL(mMockPollController, start()).Times(1);

    mInputEventMonitor.start();
}

TEST_F(InputEventMonitorTest, stop_noDevices)
{
    EXPECT_CALL(mMockPollController, stop()).Times(1);

    mInputEventMonitor.stop();
}

TEST_F(InputEventMonitorTest, stop_multipleDevices)
{
    constexpr int readonlyFlag = 0x0000;

    constexpr int testFd1 = 1;
    const std::string testDev1 = "event1";

    constexpr int testFd2 = 2;
    const std::string testDev2 = "event2";

    const std::vector<std::string> dirContent{testDev1, testDev2};

    EXPECT_CALL(mMockDirectoryScanner, scanDirectory(INPUT_DIR)).WillOnce(Return(dirContent));

    EXPECT_CALL(mMockFileControl, open(joinPath(INPUT_DIR, testDev1), readonlyFlag))
        .WillOnce(Return(testFd1));
    EXPECT_CALL(mMockPollController, addFd(testFd1)).Times(1);

    EXPECT_CALL(mMockFileControl, open(joinPath(INPUT_DIR, testDev2), readonlyFlag))
        .WillOnce(Return(testFd2));
    EXPECT_CALL(mMockPollController, addFd(testFd2)).Times(1);

    EXPECT_CALL(mMockPollController, start()).Times(1);

    mInputEventMonitor.start();

    EXPECT_CALL(mMockFileControl, close(testFd1)).Times(1);
    EXPECT_CALL(mMockFileControl, close(testFd2)).Times(1);

    EXPECT_CALL(mMockPollController, stop()).Times(1);

    mInputEventMonitor.stop();
}

TEST_F(InputEventMonitorTest, onFileCreate_success)
{
    constexpr int readonlyFlag = 0x0000;

    constexpr int testFd1 = 1;
    const std::string testDev1 = "event1";

    EXPECT_CALL(mMockFileControl, open(joinPath(INPUT_DIR, testDev1), readonlyFlag))
        .WillOnce(Return(testFd1));
    EXPECT_CALL(mMockPollController, addFd(testFd1)).Times(1);

    mInputEventMonitor.onFileCreate(testDev1);
}

TEST_F(InputEventMonitorTest, onFileCreate_failed)
{
    constexpr int readonlyFlag = 0x0000;

    constexpr int testFd1 = -1;
    const std::string testDev1 = "event1";

    EXPECT_CALL(mMockFileControl, open(joinPath(INPUT_DIR, testDev1), readonlyFlag))
        .WillOnce(Return(testFd1));

    mInputEventMonitor.onFileCreate(testDev1);
}

TEST_F(InputEventMonitorTest, onFileDelete_noDevice)
{
    const std::string testDev1 = "event1";

    mInputEventMonitor.onFileDelete(testDev1);
}

TEST_F(InputEventMonitorTest, onFileDelete_success)
{
    constexpr int readonlyFlag = 0x0000;

    constexpr int testFd1 = 1;
    const std::string testDev1 = "event1";

    EXPECT_CALL(mMockFileControl, open(joinPath(INPUT_DIR, testDev1), readonlyFlag))
        .WillOnce(Return(testFd1));
    EXPECT_CALL(mMockPollController, addFd(testFd1)).Times(1);

    mInputEventMonitor.onFileCreate(testDev1);

    EXPECT_CALL(mMockPollController, removeFd(testFd1)).Times(1);
    EXPECT_CALL(mMockFileControl, close(testFd1)).Times(1);

    mInputEventMonitor.onFileDelete(testDev1);
}

}  // namespace touchmonitordaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
