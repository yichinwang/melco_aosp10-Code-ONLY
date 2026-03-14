/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyMainStateMachineDecorator.h"

#include "EarlyMainFsmContext.h"
#include "IEarlyCameraNotificationSenderMock.h"
#include "IEarlyMainEventListenerMock.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

using ::testing::NiceMock;
using ::testing::Test;

class EarlyMainStateMachineDecoratorTest : public Test {
protected:
    EarlyMainStateMachineDecoratorTest()
        : mEarlyMainStateMachineDecorator{mEarlyMainEventListenerMock,
                                          mEarlyCameraNotificationSenderMock, mContext}
    {
    }

    EarlyMainFsmContext mContext;

    NiceMock<IEarlyMainEventListenerMock> mEarlyMainEventListenerMock;
    NiceMock<IEarlyCameraNotificationSenderMock> mEarlyCameraNotificationSenderMock;

    EarlyMainStateMachineDecorator mEarlyMainStateMachineDecorator;
};

TEST_F(EarlyMainStateMachineDecoratorTest, trigger_all_destructors)
{
    auto earlyMainStateMachineDecorator{std::make_unique<EarlyMainStateMachineDecorator>(
        mEarlyMainEventListenerMock, mEarlyCameraNotificationSenderMock, mContext)};
}

TEST_F(EarlyMainStateMachineDecoratorTest, must_call_bootDaemonSubscribed)
{
    EXPECT_CALL(mEarlyMainEventListenerMock, bootDaemonSubscribed()).Times(1);

    mEarlyMainStateMachineDecorator.bootDaemonSubscribed();
}

TEST_F(EarlyMainStateMachineDecoratorTest, must_call_bootDaemonReady)
{
    EXPECT_CALL(mEarlyMainEventListenerMock, bootDaemonReady()).Times(1);

    mEarlyMainStateMachineDecorator.bootDaemonReady();
}

TEST_F(EarlyMainStateMachineDecoratorTest, must_call_terminationRequest)
{
    EXPECT_CALL(mEarlyMainEventListenerMock, terminationRequest()).Times(1);

    mEarlyMainStateMachineDecorator.terminationRequest();
}

TEST_F(EarlyMainStateMachineDecoratorTest, must_call_earlyCameraSubscribed)
{
    EXPECT_CALL(mEarlyMainEventListenerMock, earlyCameraSubscribed()).Times(1);

    mEarlyMainStateMachineDecorator.earlyCameraSubscribed();
}

TEST_F(EarlyMainStateMachineDecoratorTest, must_call_earlyCameraReady)
{
    EXPECT_CALL(mEarlyMainEventListenerMock, earlyCameraReady()).Times(1);

    mEarlyMainStateMachineDecorator.earlyCameraReady();
}

TEST_F(EarlyMainStateMachineDecoratorTest,
       must_send_rvcOn_if_reverseGearOn_in_earlyCameraReady_method)
{
    mContext.setReverserGearOn(true);

    EXPECT_CALL(mEarlyCameraNotificationSenderMock, rvcOn()).Times(1);

    mEarlyMainStateMachineDecorator.earlyCameraReady();
}

TEST_F(EarlyMainStateMachineDecoratorTest,
       must_send_rvcOff_if_reverseGearOff_in_earlyCameraReady_method)
{
    mContext.setReverserGearOn(false);

    EXPECT_CALL(mEarlyCameraNotificationSenderMock, rvcOff()).Times(1);

    mEarlyMainStateMachineDecorator.earlyCameraReady();
}

TEST_F(EarlyMainStateMachineDecoratorTest, must_call_userStatusOn)
{
    EXPECT_CALL(mEarlyMainEventListenerMock, userStatusOn()).Times(1);

    mEarlyMainStateMachineDecorator.userStatusOn();
}

TEST_F(EarlyMainStateMachineDecoratorTest, must_call_userStatusOff)
{
    EXPECT_CALL(mEarlyMainEventListenerMock, userStatusOff()).Times(1);

    mEarlyMainStateMachineDecorator.userStatusOff();
}

TEST_F(EarlyMainStateMachineDecoratorTest, must_call_reverseGearOn)
{
    EXPECT_CALL(mEarlyMainEventListenerMock, reverseGearOn()).Times(1);

    mEarlyMainStateMachineDecorator.reverseGearOn();
}

TEST_F(EarlyMainStateMachineDecoratorTest, must_call_reverseGearOff)
{
    EXPECT_CALL(mEarlyMainEventListenerMock, reverseGearOff()).Times(1);

    mEarlyMainStateMachineDecorator.reverseGearOff();
}

TEST_F(EarlyMainStateMachineDecoratorTest, must_call_blackScreenDisplayed)
{
    EXPECT_CALL(mEarlyMainEventListenerMock, blackScreenDisplayed()).Times(1);

    mEarlyMainStateMachineDecorator.blackScreenDisplayed();
}

TEST_F(EarlyMainStateMachineDecoratorTest, must_call_splashTimeout)
{
    EXPECT_CALL(mEarlyMainEventListenerMock, splashTimeout()).Times(1);

    mEarlyMainStateMachineDecorator.splashTimeout();
}

TEST_F(EarlyMainStateMachineDecoratorTest, must_call_startupAnimationDisplayed)
{
    EXPECT_CALL(mEarlyMainEventListenerMock, startupAnimationDisplayed()).Times(1);

    mEarlyMainStateMachineDecorator.startupAnimationDisplayed();
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
