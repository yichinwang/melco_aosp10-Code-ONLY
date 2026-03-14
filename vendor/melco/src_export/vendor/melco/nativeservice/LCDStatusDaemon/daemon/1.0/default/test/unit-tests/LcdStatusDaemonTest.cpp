/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LcdStatusDaemon.h"
#include "MockFilePoller.h"
#include "MockLcdStatusNotificator.h"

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
using ::testing::An;
using ::testing::NiceMock;
using ::testing::Test;

class LcdStatusDaemonTest : public Test {
public:
    LcdStatusDaemonTest()
        : mDaemon{mNotificator, mFilePoller}
        , mListener{new NiceMock<MockILcdStatusListener>{}}
    {
    }

    virtual ~LcdStatusDaemonTest() override {}

protected:
    NiceMock<MockFilePoller> mFilePoller;
    NiceMock<MockLcdStatusNotificator> mNotificator;

    LcdStatusDaemon mDaemon;

    android::sp<NiceMock<MockILcdStatusListener>> mListener;
};

TEST_F(LcdStatusDaemonTest, daemon_instantiated_test)
{
    EXPECT_CALL(mFilePoller, start()).Times(1);

    auto daemon = LcdStatusDaemon{mNotificator, mFilePoller};
}

TEST_F(LcdStatusDaemonTest, subscribe_listener_is_null_test)
{
    EXPECT_CALL(mNotificator, addListener(An<const android::sp<ILcdStatusListener>&>())).Times(0);

    mDaemon.subscribeLcdStatusListener(nullptr);
}

TEST_F(LcdStatusDaemonTest, subscribe_listener_test)
{
    EXPECT_CALL(mNotificator, addListener(An<const android::sp<ILcdStatusListener>&>())).Times(1);

    mDaemon.subscribeLcdStatusListener(mListener);
}

TEST_F(LcdStatusDaemonTest, unsubscribe_listener_is_null_test)
{
    EXPECT_CALL(mNotificator, removeListener(An<const android::sp<ILcdStatusListener>&>()))
        .Times(0);

    mDaemon.unsubscribeLcdStatusListener(nullptr);
}

TEST_F(LcdStatusDaemonTest, unsubscribe_listener_test)
{
    EXPECT_CALL(mNotificator, removeListener(An<const android::sp<ILcdStatusListener>&>()))
        .Times(1);

    mDaemon.unsubscribeLcdStatusListener(mListener);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace lcdstatus
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
