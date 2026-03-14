/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AnimationController.h"

#include "BootdFsmContext.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

using ::testing::Test;

class AnimationControllerTest : public Test {
protected:
    BootdFsmContext mContext;

    AnimationController mAnimationController;
};

TEST_F(AnimationControllerTest, trigger_all_destructors)
{
    auto animationController{std::make_unique<AnimationController>()};
}

TEST_F(AnimationControllerTest,
       must_return_RequestDisplayStartupAnimation_inFullState_if_animNot_displayed)
{
    mContext.setSwitchOnStatus(true);
    mContext.setStartupAnimationDisplayed(false);
    mContext.setStartupAnimationRequested(false);

    EXPECT_EQ(mAnimationController.getNextDisplayState(mContext),
              BootdStateId::RequestDisplayStartupAnimationViaSurfaceflinger);
}

TEST_F(
    AnimationControllerTest,
    must_return_RequestDisplayStartupAnimation_in_FullState_if_animNot_displayed_and_not_requested_afterBs)
{
    mContext.setSwitchOnStatus(true);
    mContext.setStartupAnimationDisplayed(false);
    mContext.setStartupAnimationRequested(false);
    mContext.setBlackScreenOrShutdownAnim(true);

    EXPECT_EQ(mAnimationController.getNextDisplayState(mContext),
              BootdStateId::RequestDisplayStartupAnimationViaSurfaceflinger);
}

TEST_F(
    AnimationControllerTest,
    must_return_RequestDisplayStartupAnimation_in_IdleState_if_animNot_displayed_and_not_requested_afterBs)
{
    mContext.setSwitchOnStatus(false);
    mContext.setStartupAnimationDisplayed(false);
    mContext.setStartupAnimationRequested(false);
    mContext.setBlackScreenOrShutdownAnim(true);

    EXPECT_EQ(mAnimationController.getNextDisplayState(mContext),
              BootdStateId::RequestDisplayStartupAnimationViaSurfaceflinger);
}

TEST_F(AnimationControllerTest, must_return_request_splashScreen_in_Full_state_if_anim_requested)
{
    mContext.setStartupAnimationDisplayed(false);
    mContext.setStartupAnimationRequested(true);
    mContext.setSwitchOnStatus(true);

    EXPECT_EQ(mAnimationController.getNextDisplayState(mContext),
              BootdStateId::RequestSplashScreen);
}

TEST_F(AnimationControllerTest,
       must_return_request_splashScreen_in_Full_state_if_anim_requested_afterBs)
{
    mContext.setSwitchOnStatus(true);
    mContext.setStartupAnimationDisplayed(false);
    mContext.setStartupAnimationRequested(true);
    mContext.setBlackScreenOrShutdownAnim(true);

    EXPECT_EQ(mAnimationController.getNextDisplayState(mContext),
              BootdStateId::RequestSplashScreen);
}

TEST_F(
    AnimationControllerTest,
    must_return_request_splashScreen_in_Full_state_if_anim_displayed_and_splash_not_displayed_afterBs)
{
    mContext.setSwitchOnStatus(true);
    mContext.setStartupAnimationDisplayed(true);
    mContext.setBlackScreenOrShutdownAnim(true);

    EXPECT_EQ(mAnimationController.getNextDisplayState(mContext),
              BootdStateId::RequestSplashScreen);
}

TEST_F(AnimationControllerTest,
       must_return_request_splashScreen_in_Idle_state_if_anim_requested_afterBs)
{
    mContext.setSwitchOnStatus(false);
    mContext.setStartupAnimationDisplayed(false);
    mContext.setStartupAnimationRequested(true);
    mContext.setBlackScreenOrShutdownAnim(true);

    EXPECT_EQ(mAnimationController.getNextDisplayState(mContext),
              BootdStateId::RequestSplashScreen);
}

TEST_F(AnimationControllerTest,
       must_return_request_splashScreen_in_Idle_state_if_anim_diplayed_afterBs)
{
    mContext.setSwitchOnStatus(false);
    mContext.setStartupAnimationDisplayed(true);
    mContext.setBlackScreenOrShutdownAnim(true);

    EXPECT_EQ(mAnimationController.getNextDisplayState(mContext),
              BootdStateId::RequestSplashScreen);
}

TEST_F(AnimationControllerTest,
       must_return_request_splashScreen_in_Idle_state_if_splash_already_displayed_afterBs)
{
    mContext.setSwitchOnStatus(false);
    mContext.setStartupAnimationDisplayed(true);
    mContext.setSplashDisplayed();
    mContext.setBlackScreenOrShutdownAnim(true);

    EXPECT_EQ(mAnimationController.getNextDisplayState(mContext),
              BootdStateId::RequestSplashScreen);
}

TEST_F(AnimationControllerTest,
       must_return_ShowDiViaSurfaceflinger_if_Full_state_and_anim_with_splash_displayed)
{
    mContext.setStartupAnimationDisplayed(true);
    mContext.setSplashDisplayed();
    mContext.setSwitchOnStatus(true);

    EXPECT_EQ(mAnimationController.getNextDisplayState(mContext),
              BootdStateId::ShowDiViaSurfaceflinger);
}

TEST_F(AnimationControllerTest,
       must_return_ShowDiViaSurfaceflinger_if_Full_state_and_anim_with_splash_displayed_after_bs)
{
    mContext.setSwitchOnStatus(true);
    mContext.setStartupAnimationDisplayed(true);
    mContext.setSplashDisplayed();
    mContext.setBlackScreenOrShutdownAnim(true);

    EXPECT_EQ(mAnimationController.getNextDisplayState(mContext),
              BootdStateId::ShowDiViaSurfaceflinger);
}

TEST_F(AnimationControllerTest, must_return_FinishEarlyHmi_if_there_are_no_animation_expected)
{
    mContext.setSwitchOnStatus(true);
    mContext.setStartupAnimationDisplayed(true);
    mContext.setSplashDisplayed();
    mContext.setRvcOnAndroidPhaseDetected();
    mContext.setVpsReady();

    EXPECT_EQ(mAnimationController.getNextDisplayState(mContext), BootdStateId::FinishEarlyHmi);
}

TEST_F(AnimationControllerTest,
       must_return_FinishEarlyHmi_if_there_are_no_animation_expected_after_bs)
{
    mContext.setSwitchOnStatus(true);
    mContext.setStartupAnimationDisplayed(true);
    mContext.setSplashDisplayed();
    mContext.setRvcOnAndroidPhaseDetected();
    mContext.setVpsReady();
    mContext.setBlackScreenOrShutdownAnim(true);

    EXPECT_EQ(mAnimationController.getNextDisplayState(mContext), BootdStateId::FinishEarlyHmi);
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
