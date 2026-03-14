/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FilePoller.h"

#include "MockLcdStatusNotificator.h"
#include "MockSysfsNode.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace lcdstatus {
namespace daemon {
namespace V1_0 {
namespace implementation {

using ::testing::_;
using ::testing::InvokeWithoutArgs;
using ::testing::NiceMock;
using ::testing::Return;
using ::testing::Test;

/**
 * This override provides opportunity to stop FilePoller's mainloop
 */
class MockStopLcdStatusNotificator : public MockLcdStatusNotificator {
public:
    void notifyStatusChanged(ELcdStatus status) override
    {
        MockLcdStatusNotificator::notifyStatusChanged(status);
        mStopFunction();
    }

    void setStopFunction(std::function<void()> stopFunction)
    {
        mStopFunction = std::move(stopFunction);
    }

private:
    std::function<void()> mStopFunction;
};

class FilePollerTest : public Test {
protected:
    FilePollerTest()
        : mPoller1{mNotificator1, mSysfsNode}
        , mPoller2{mNotificator2, mSysfsNode}
    {
        // without this it couldn't stop FilePoller's mainloop
        mNotificator1.setStopFunction([this]() { mPoller1.stop(); });
    }
    virtual ~FilePollerTest(){};

    const std::string errorValue = "1";
    const std::string successValue = "0";

    NiceMock<MockSysfsNode> mSysfsNode;
    NiceMock<MockStopLcdStatusNotificator> mNotificator1;
    NiceMock<MockLcdStatusNotificator> mNotificator2;

    FilePoller mPoller1;
    FilePoller mPoller2;
};

TEST_F(FilePollerTest, trigger_all_destructors)
{
    auto filePoller1{std::make_unique<FilePoller>(mNotificator1, mSysfsNode)};
    auto filePoller2{std::make_unique<FilePoller>(mNotificator2, mSysfsNode)};
}

TEST_F(FilePollerTest, on_status_changed_test)
{
    const ELcdStatus status = ELcdStatus::OK;

    EXPECT_CALL(mNotificator1, notifyStatusChanged(status)).Times(1);

    mPoller1.onStatusChanged(status);
}

TEST_F(FilePollerTest, process_status_receive_error_test)
{
    const ELcdStatus status = ELcdStatus::ERROR;

    EXPECT_CALL(mSysfsNode, epollCreate()).Times(1);
    EXPECT_CALL(mSysfsNode, epollAdd()).Times(1);
    EXPECT_CALL(mSysfsNode, epollWait()).WillOnce(Return(true));

    EXPECT_CALL(mSysfsNode, read()).WillOnce(Return(errorValue));
    EXPECT_CALL(mNotificator1, notifyStatusChanged(status)).Times(1);

    mPoller1.start();
}

TEST_F(FilePollerTest, process_status_receive_success_test)
{
    const ELcdStatus status = ELcdStatus::OK;

    EXPECT_CALL(mSysfsNode, epollCreate()).Times(1);
    EXPECT_CALL(mSysfsNode, epollAdd()).Times(1);
    EXPECT_CALL(mSysfsNode, epollWait()).WillOnce(Return(true));

    EXPECT_CALL(mSysfsNode, read()).WillOnce(Return(successValue));
    EXPECT_CALL(mNotificator1, notifyStatusChanged(status)).Times(1);

    mPoller1.start();
}

TEST_F(FilePollerTest, process_status_receive_duplicate_success_test)
{
    const ELcdStatus status = ELcdStatus::OK;

    EXPECT_CALL(mSysfsNode, epollCreate()).Times(1);
    EXPECT_CALL(mSysfsNode, epollAdd()).Times(1);
    EXPECT_CALL(mSysfsNode, epollWait())
        .Times(3)
        .WillOnce(Return(true))
        .WillOnce(Return(true))
        .WillOnce(InvokeWithoutArgs([this]() {
            mPoller2.stop();
            return false;
        }));

    EXPECT_CALL(mSysfsNode, read())
        .Times(2)
        .WillOnce(Return(successValue))
        .WillOnce(Return(successValue));
    EXPECT_CALL(mNotificator2, notifyStatusChanged(status)).Times(2);

    mPoller2.start();
}

TEST_F(FilePollerTest, process_status_receive_duplicate_error_test)
{
    const ELcdStatus status = ELcdStatus::ERROR;

    EXPECT_CALL(mSysfsNode, epollCreate()).Times(1);
    EXPECT_CALL(mSysfsNode, epollAdd()).Times(1);
    EXPECT_CALL(mSysfsNode, epollWait())
        .Times(3)
        .WillOnce(Return(true))
        .WillOnce(Return(true))
        .WillOnce(InvokeWithoutArgs([this]() {
            mPoller2.stop();
            return false;
        }));

    EXPECT_CALL(mSysfsNode, read())
        .Times(2)
        .WillOnce(Return(errorValue))
        .WillOnce(Return(errorValue));
    EXPECT_CALL(mNotificator2, notifyStatusChanged(status)).Times(2);

    mPoller2.start();
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace lcdstatus
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
