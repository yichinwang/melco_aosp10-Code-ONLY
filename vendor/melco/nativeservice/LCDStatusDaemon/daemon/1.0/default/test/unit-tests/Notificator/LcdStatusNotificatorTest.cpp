/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LcdStatusNotificator.h"

#include <com/mitsubishielectric/ahu/appservice/lcdstatus/daemon/1.0/ILcdStatusListener.h>

#include <gmock/gmock.h>
#include <gtest/gtest.h>
#include <utils/StrongPointer.h>

#include <list>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace lcdstatus {
namespace daemon {
namespace V1_0 {
namespace implementation {

using ::testing::_;
using ::testing::NiceMock;
using ::testing::Return;
using ::testing::Test;

class LcdStatusNotificatorTest : public Test {
protected:
    LcdStatusNotificatorTest()
        : mListener1{new NiceMock<MockILcdStatusListener>{}}
        , mListener2{new NiceMock<MockILcdStatusListener>{}}
    {
    }
    virtual ~LcdStatusNotificatorTest() override;

    android::sp<NiceMock<MockILcdStatusListener>> mListener1;
    android::sp<NiceMock<MockILcdStatusListener>> mListener2;

    LcdStatusNotificator mNotificator;
};

LcdStatusNotificatorTest::~LcdStatusNotificatorTest() {}

TEST_F(LcdStatusNotificatorTest, add_listener_is_null_test)
{
    const ELcdStatus status = ELcdStatus::OK;

    EXPECT_CALL(*mListener1, onLcdStatusChanged(status)).Times(0);

    mNotificator.addListener(nullptr);
}

TEST_F(LcdStatusNotificatorTest, add_listener_test)
{
    const ELcdStatus status = ELcdStatus::OK;

    EXPECT_CALL(*mListener1, onLcdStatusChanged(status)).Times(1);

    mNotificator.addListener(mListener1);
}

TEST_F(LcdStatusNotificatorTest, notify_status_changed_test)
{
    const ELcdStatus status = ELcdStatus::OK;

    EXPECT_CALL(*mListener1, onLcdStatusChanged(status)).Times(2);

    mNotificator.addListener(mListener1);
    mNotificator.notifyStatusChanged(status);
}

TEST_F(LcdStatusNotificatorTest, remove_listener_is_null_test)
{
    const ELcdStatus status = ELcdStatus::OK;

    EXPECT_CALL(*mListener1, onLcdStatusChanged(status)).Times(0);

    mNotificator.removeListener(nullptr);
}

TEST_F(LcdStatusNotificatorTest, remove_listener_test)
{
    const ELcdStatus status = ELcdStatus::OK;

    EXPECT_CALL(*mListener1, onLcdStatusChanged(status)).Times(0);

    mNotificator.removeListener(mListener1);
}

TEST_F(LcdStatusNotificatorTest, remove_exist_listener_test)
{
    const ELcdStatus status = ELcdStatus::OK;

    EXPECT_CALL(*mListener1, onLcdStatusChanged(status)).Times(1);

    mNotificator.addListener(mListener1);
    mNotificator.removeListener(mListener1);
}

TEST_F(LcdStatusNotificatorTest, remove_is_not_exist_listener_test)
{
    const ELcdStatus status = ELcdStatus::OK;

    EXPECT_CALL(*mListener1, onLcdStatusChanged(status)).Times(1);

    mNotificator.addListener(mListener1);
    mNotificator.removeListener(mListener2);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace lcdstatus
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
