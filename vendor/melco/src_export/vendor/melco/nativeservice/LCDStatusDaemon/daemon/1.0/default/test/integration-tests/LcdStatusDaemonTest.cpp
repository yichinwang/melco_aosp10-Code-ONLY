/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LcdStatusDaemon.h"
#include "MockFilePoller.h"
#include "MockLcdStatusNotificator.h"

#include "MockICpuComAdapter.h"
#include "MockIIsmAdapter.h"
#include "MockIVpdAdapter.h"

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
using ::testing::AnyNumber;
using ::testing::NiceMock;
using ::testing::Test;

class LcdStatusDaemonTest : public testing::Test {
public:
    LcdStatusDaemonTest()
        : mIsm{mCpuCom, mVpd}
        , mDaemon{mNotificator, mFilePoller}
        , mListener{new NiceMock<MockILcdStatusListener>{}}
    {
        // Allow any unexpected calls to CpuCom to prevent
        // new functionality from breaking the tests
        EXPECT_CALL(mCpuCom, send(_, _)).Times(AnyNumber());
        EXPECT_CALL(mCpuCom, subscribe(An<CpuCommand>(), _)).Times(AnyNumber());
        EXPECT_CALL(mCpuCom, unsubscribe(An<CpuCommand>())).Times(AnyNumber());
    }

    virtual ~LcdStatusDaemonTest() override {}

protected:
    NiceMock<FakeICpuComAdapter> mCpuCom;
    NiceMock<FakeIVpdAdapter> mVpd;
    NiceMock<FakeIIsmAdapter> mIsm;

    NiceMock<MockFilePoller> mFilePoller;
    NiceMock<MockLcdStatusNotificator> mNotificator;

    LcdStatusDaemon mDaemon;

    android::sp<NiceMock<MockILcdStatusListener>> mListener;
};

TEST_F(LcdStatusDaemonTest, notify_normal_lcd_status_test)
{
    mVpd.fakeVpdStateChange(EVpdState::APP_START_NA);

    const ELcdStatus status = ELcdStatus::OK;

    EXPECT_CALL(*mListener, onLcdStatusChanged(status));
    EXPECT_CALL(mCpuCom, send(LCD_ERROR_BACK_LIGHT_REQUEST, _)).Times(0);
    EXPECT_CALL(mCpuCom, send(SHUTDOWN_REQUEST, toBytes(ShutdownState::ON))).Times(0);

    mDaemon.subscribeLcdStatusListener(mListener);
    mIsm.connectToLcdStatusDaemon();
    mIsm.subscribeToLcdStatusUpdate(mListener);
    mIsm.fakeLcdStatusChanged(status);
}

TEST_F(LcdStatusDaemonTest, notify_error_lcd_status_test)
{
    mVpd.fakeVpdStateChange(EVpdState::APP_START_NA);

    const ELcdStatus status = ELcdStatus::ERROR;

    EXPECT_CALL(*mListener, onLcdStatusChanged(_)).Times(2);
    EXPECT_CALL(mCpuCom, send(LCD_ERROR_BACK_LIGHT_REQUEST, _)).Times(1);
    EXPECT_CALL(mCpuCom, send(SHUTDOWN_REQUEST, toBytes(ShutdownState::ON))).Times(1);

    mDaemon.subscribeLcdStatusListener(mListener);
    mIsm.connectToLcdStatusDaemon();
    mIsm.subscribeToLcdStatusUpdate(mListener);
    mIsm.fakeLcdStatusChanged(status);

    mVpd.fakeVpdStateChange(EVpdState::APP_STOP);
}

TEST_F(LcdStatusDaemonTest, notify_two_times_error_lcd_status_test)
{
    mVpd.fakeVpdStateChange(EVpdState::APP_START_NA);

    const ELcdStatus status = ELcdStatus::ERROR;

    EXPECT_CALL(*mListener, onLcdStatusChanged(_)).Times(3);
    EXPECT_CALL(mCpuCom, send(LCD_ERROR_BACK_LIGHT_REQUEST, _)).Times(2);
    EXPECT_CALL(mCpuCom, send(SHUTDOWN_REQUEST, toBytes(ShutdownState::ON))).Times(1);

    mDaemon.subscribeLcdStatusListener(mListener);
    mIsm.connectToLcdStatusDaemon();
    mIsm.subscribeToLcdStatusUpdate(mListener);
    mIsm.fakeLcdStatusChanged(status);
    mIsm.fakeLcdStatusChanged(status);

    mVpd.fakeVpdStateChange(EVpdState::APP_STOP);
}

TEST_F(LcdStatusDaemonTest, notify_error_lcd_status_with_resumed_system_state_test)
{
    mVpd.fakeVpdStateChange(EVpdState::APP_RESUME);

    const ELcdStatus status = ELcdStatus::ERROR;

    EXPECT_CALL(*mListener, onLcdStatusChanged(_)).Times(2);
    EXPECT_CALL(mCpuCom, send(LCD_ERROR_BACK_LIGHT_REQUEST, _)).Times(1);
    EXPECT_CALL(mCpuCom, send(SHUTDOWN_REQUEST, toBytes(ShutdownState::ON))).Times(1);

    mDaemon.subscribeLcdStatusListener(mListener);
    mIsm.connectToLcdStatusDaemon();
    mIsm.subscribeToLcdStatusUpdate(mListener);
    mIsm.fakeLcdStatusChanged(status);

    mVpd.fakeVpdStateChange(EVpdState::APP_STOP);
}

TEST_F(LcdStatusDaemonTest, notify_two_times_error_lcd_status_with_resumed_system_state_test)
{
    mVpd.fakeVpdStateChange(EVpdState::APP_RESUME);

    const ELcdStatus status = ELcdStatus::ERROR;

    EXPECT_CALL(*mListener, onLcdStatusChanged(_)).Times(3);
    EXPECT_CALL(mCpuCom, send(LCD_ERROR_BACK_LIGHT_REQUEST, _)).Times(2);
    EXPECT_CALL(mCpuCom, send(SHUTDOWN_REQUEST, toBytes(ShutdownState::ON))).Times(1);

    mDaemon.subscribeLcdStatusListener(mListener);
    mIsm.connectToLcdStatusDaemon();
    mIsm.subscribeToLcdStatusUpdate(mListener);
    mIsm.fakeLcdStatusChanged(status);
    mIsm.fakeLcdStatusChanged(status);

    mVpd.fakeVpdStateChange(EVpdState::APP_STOP);
}

TEST_F(LcdStatusDaemonTest, notify_error_lcd_status_with_stopped_system_state_test)
{
    mVpd.fakeVpdStateChange(EVpdState::APP_STOP);

    const ELcdStatus status = ELcdStatus::ERROR;

    EXPECT_CALL(*mListener, onLcdStatusChanged(_)).Times(2);
    EXPECT_CALL(mCpuCom, send(LCD_ERROR_BACK_LIGHT_REQUEST, _)).Times(1);
    EXPECT_CALL(mCpuCom, send(SHUTDOWN_REQUEST, toBytes(ShutdownState::ON))).Times(1);

    mDaemon.subscribeLcdStatusListener(mListener);
    mIsm.connectToLcdStatusDaemon();
    mIsm.subscribeToLcdStatusUpdate(mListener);
    mIsm.fakeLcdStatusChanged(status);
}

TEST_F(LcdStatusDaemonTest, notify_two_times_error_lcd_status_with_stopped_system_state_test)
{
    mVpd.fakeVpdStateChange(EVpdState::APP_STOP);

    const ELcdStatus status = ELcdStatus::ERROR;

    EXPECT_CALL(*mListener, onLcdStatusChanged(_)).Times(3);
    EXPECT_CALL(mCpuCom, send(LCD_ERROR_BACK_LIGHT_REQUEST, _)).Times(2);
    EXPECT_CALL(mCpuCom, send(SHUTDOWN_REQUEST, toBytes(ShutdownState::ON))).Times(1);

    mDaemon.subscribeLcdStatusListener(mListener);
    mIsm.connectToLcdStatusDaemon();
    mIsm.subscribeToLcdStatusUpdate(mListener);
    mIsm.fakeLcdStatusChanged(status);
    mIsm.fakeLcdStatusChanged(status);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace lcdstatus
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
