/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VpdNotificationSenderWrapper.h"
#include "BootdFsmContext.h"
#include "MockIVpdNotificationSender.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

using ::testing::Eq;
using ::testing::StrictMock;

class VpdNotificationSenderWrapperTest : public ::testing::Test {
protected:
    VpdNotificationSenderWrapperTest()
        : mVpdNotificationSenderWrapper{mMockIVpdNotificationSender}
    {
    }

protected:
    ~VpdNotificationSenderWrapperTest() override;

    BootdFsmContext mContext;
    StrictMock<MockIVpdNotificationSender> mMockIVpdNotificationSender;

    VpdNotificationSenderWrapper mVpdNotificationSenderWrapper;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
VpdNotificationSenderWrapperTest::~VpdNotificationSenderWrapperTest() {}

TEST_F(VpdNotificationSenderWrapperTest, trigger_all_destructors)
{
    auto vpdNotificationSenderWrapper{
        std::make_unique<VpdNotificationSenderWrapper>(mMockIVpdNotificationSender)};
}

TEST_F(
    VpdNotificationSenderWrapperTest,
    must_call_handOffResponsibilityStartupAnimationDisplayed_if_userStatusOn_and_animationDisplayed_and_animationRequested)
{
    mContext.setUserStatusOn(true);
    mContext.setStartupAnimationDisplayed(true);
    mContext.setStartupAnimationRequested(true);

    EXPECT_CALL(mMockIVpdNotificationSender, handOffResponsibilityStartupAnimationDisplayed())
        .Times(1);

    mVpdNotificationSenderWrapper.sendHandOffResponsibility(mContext);
}

TEST_F(
    VpdNotificationSenderWrapperTest,
    must_call_handOffResponsibilityStartupAnimationDisplayed_if_userStatusOff_and_animationDisplayed_and_animationNotRequested)
{
    mContext.setStartupAnimationDisplayed(true);
    mContext.setUserStatusOn(false);
    mContext.setStartupAnimationRequested(false);

    EXPECT_CALL(mMockIVpdNotificationSender, handOffResponsibilityStartupAnimationDisplayed())
        .Times(1);

    mVpdNotificationSenderWrapper.sendHandOffResponsibility(mContext);
}

TEST_F(
    VpdNotificationSenderWrapperTest,
    must_call_handOffResponsibilityStartupAnimationDisplayed_if_userStatusOff_and_animationNotDisplayed_and_animationRequested)
{
    mContext.setStartupAnimationRequested(true);
    mContext.setUserStatusOn(false);
    mContext.setStartupAnimationDisplayed(false);

    EXPECT_CALL(mMockIVpdNotificationSender, handOffResponsibilityStartupAnimationDisplayed())
        .Times(1);

    mVpdNotificationSenderWrapper.sendHandOffResponsibility(mContext);
}

TEST_F(
    VpdNotificationSenderWrapperTest,
    must_call_handOffResponsibilityStartupAnimationDisplayed_if_userStatusOff_and_animationDisplayed_and_animationRequested)
{
    mContext.setStartupAnimationDisplayed(true);
    mContext.setStartupAnimationRequested(true);
    mContext.setUserStatusOn(false);

    EXPECT_CALL(mMockIVpdNotificationSender, handOffResponsibilityStartupAnimationDisplayed())
        .Times(1);

    mVpdNotificationSenderWrapper.sendHandOffResponsibility(mContext);
}

TEST_F(
    VpdNotificationSenderWrapperTest,
    must_call_handOffResponsibility_if_userStatusOn_and_animationNotDisplayed_and_animationRequested)
{
    mContext.setUserStatusOn(true);
    mContext.setStartupAnimationRequested(true);
    mContext.setStartupAnimationDisplayed(false);

    EXPECT_CALL(mMockIVpdNotificationSender, handOffResponsibility()).Times(1);

    mVpdNotificationSenderWrapper.sendHandOffResponsibility(mContext);
}

TEST_F(
    VpdNotificationSenderWrapperTest,
    must_call_handOffResponsibility_if_userStatusOff_and_animationNotDisplayed_and_animationNotRequested_and_earlyHmiEndNotRequested)
{
    mContext.setUserStatusOn(false);
    mContext.setStartupAnimationDisplayed(false);
    mContext.setStartupAnimationRequested(false);

    EXPECT_CALL(mMockIVpdNotificationSender, handOffResponsibility()).Times(1);

    mVpdNotificationSenderWrapper.sendHandOffResponsibility(mContext);
}

TEST_F(
    VpdNotificationSenderWrapperTest,
    must_call_handOffResponsibilityStartupAnimationDisplayed_if_earlyHmiEndRequested_and_startupAnimationDisplayed)
{
    mContext.setEarlyHmiEndRequested();
    mContext.setStartupAnimationDisplayed(true);

    EXPECT_CALL(mMockIVpdNotificationSender, handOffResponsibilityStartupAnimationDisplayed())
        .Times(1);

    mVpdNotificationSenderWrapper.sendHandOffResponsibility(mContext);
}

TEST_F(
    VpdNotificationSenderWrapperTest,
    must_call_handOffResponsibilityStartupAnimationDisplayed_if_earlyHmiEndRequested_and_startupAnimationRequested)
{
    mContext.setEarlyHmiEndRequested();
    mContext.setStartupAnimationRequested(true);

    EXPECT_CALL(mMockIVpdNotificationSender, handOffResponsibilityStartupAnimationDisplayed())
        .Times(1);

    mVpdNotificationSenderWrapper.sendHandOffResponsibility(mContext);
}

TEST_F(
    VpdNotificationSenderWrapperTest,
    must_call_handOffResponsibilityStartupAnimationAndDiDisplayed_if_earlyHmiEndRequested_and_diDisplayed)
{
    mContext.setEarlyHmiEndRequested();
    mContext.setDiDisplayed();

    EXPECT_CALL(mMockIVpdNotificationSender, handOffResponsibilityStartupAnimationAndDiDisplayed())
        .Times(1);

    mVpdNotificationSenderWrapper.sendHandOffResponsibility(mContext);
}

TEST_F(
    VpdNotificationSenderWrapperTest,
    must_call_handOffResponsibilityStartupAnimationAndDiDisplayed_if_startupAnimationDisplayed_and_diDisplayed)
{
    mContext.setStartupAnimationDisplayed(true);
    mContext.setDiDisplayed();

    EXPECT_CALL(mMockIVpdNotificationSender, handOffResponsibilityStartupAnimationAndDiDisplayed())
        .Times(1);

    mVpdNotificationSenderWrapper.sendHandOffResponsibility(mContext);
}

TEST_F(
    VpdNotificationSenderWrapperTest,
    must_call_handOffResponsibilityStartupAnimationDisplayed_if_earlyHmiEndRequested_and_diNotDisplayed)
{
    mContext.setEarlyHmiEndRequested();

    EXPECT_CALL(mMockIVpdNotificationSender, handOffResponsibilityStartupAnimationDisplayed())
        .Times(1);

    mVpdNotificationSenderWrapper.sendHandOffResponsibility(mContext);
}

TEST_F(VpdNotificationSenderWrapperTest,
       must_call_handOffResponsibility_if_earlyHmiEndNotRequested_and_diDisplayed)
{
    mContext.setDiDisplayed();

    EXPECT_CALL(mMockIVpdNotificationSender, handOffResponsibility()).Times(1);

    mVpdNotificationSenderWrapper.sendHandOffResponsibility(mContext);
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
