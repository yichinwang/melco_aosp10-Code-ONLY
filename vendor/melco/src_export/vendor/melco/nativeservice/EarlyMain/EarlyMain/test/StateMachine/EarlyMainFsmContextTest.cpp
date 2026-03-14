/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyMainFsmContext.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

using ::testing::Test;

class EarlyMainFsmContextTest : public Test {
protected:
    EarlyMainFsmContext mContext;
};

TEST_F(EarlyMainFsmContextTest, trigger_all_desctructors)
{
    auto earlyMainFsmContext{std::make_unique<EarlyMainFsmContext>()};
}

TEST_F(EarlyMainFsmContextTest, must_set_startupAnimationDisplayed_true)
{
    mContext.setStartupAnimationDisplayed(true);

    EXPECT_TRUE(mContext.isStartupAnimationDisplayed());
}

TEST_F(EarlyMainFsmContextTest, must_set_startupAnimationDisplayed_false)
{
    mContext.setStartupAnimationDisplayed(true);
    mContext.setStartupAnimationDisplayed(false);

    EXPECT_FALSE(mContext.isStartupAnimationDisplayed());
}

TEST_F(EarlyMainFsmContextTest, must_set_SplashScreenDisplayed_true)
{
    mContext.setSplashScreenDisplayed(true);

    EXPECT_TRUE(mContext.isSplashDisplayed());
}

TEST_F(EarlyMainFsmContextTest, must_set_SplashScreenDisplayed_false)
{
    mContext.setSplashScreenDisplayed(true);
    mContext.setSplashScreenDisplayed(false);

    EXPECT_FALSE(mContext.isSplashDisplayed());
}

TEST_F(EarlyMainFsmContextTest, must_set_ReverseGearOn_true)
{
    mContext.setReverserGearOn(true);

    EXPECT_TRUE(mContext.isReverseGearOn());
}

TEST_F(EarlyMainFsmContextTest, must_set_ReverseGearOn_false)
{
    mContext.setReverserGearOn(true);
    mContext.setReverserGearOn(false);

    EXPECT_FALSE(mContext.isReverseGearOn());
}

TEST_F(EarlyMainFsmContextTest, must_set_UserStatusOn_true)
{
    mContext.setUserStatusOn(true);

    EXPECT_TRUE(mContext.isUserOn());
}

TEST_F(EarlyMainFsmContextTest, must_set_UserStatusOn_false)
{
    mContext.setUserStatusOn(true);
    mContext.setUserStatusOn(false);

    EXPECT_FALSE(mContext.isUserOn());
}

TEST_F(EarlyMainFsmContextTest, must_return_false_by_default_from_isEarlyCameraReady)
{
    EXPECT_FALSE(mContext.isEarlyCameraReady());
}

TEST_F(EarlyMainFsmContextTest, must_set_EarlyCameraReady_true)
{
    mContext.setEarlyCameraReady();

    EXPECT_TRUE(mContext.isEarlyCameraReady());
}

TEST_F(EarlyMainFsmContextTest, must_return_false_by_default_from_isBootDaemonReady)
{
    EXPECT_FALSE(mContext.isBootDaemonReady());
}

TEST_F(EarlyMainFsmContextTest, must_set_BootDaemonReady_true)
{
    mContext.setBootDaemonReady();

    EXPECT_TRUE(mContext.isBootDaemonReady());
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
