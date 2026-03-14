/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BootdFsmContext.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::_;
using ::testing::Eq;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

class BootdFsmContextTest : public ::testing::Test {
public:
    ~BootdFsmContextTest() override;

    BootdFsmContext mBootdFsmContext;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
BootdFsmContextTest::~BootdFsmContextTest() {}

TEST_F(BootdFsmContextTest, trigger_all_destructors)
{
    auto bootdFsmContext{std::make_unique<BootdFsmContext>()};
}

TEST_F(BootdFsmContextTest, must_return_correct_status_from_isStartupAnimationDisplayed_method)
{
    const bool expectedStatus{true};
    mBootdFsmContext.setStartupAnimationDisplayed(expectedStatus);
    EXPECT_THAT(mBootdFsmContext.isStartupAnimationDisplayed(), Eq(expectedStatus));
}

TEST_F(BootdFsmContextTest, must_return_correct_status_from_isStartupAnimationRequested_method)
{
    const bool expectedStatus{true};
    mBootdFsmContext.setStartupAnimationRequested(expectedStatus);
    EXPECT_THAT(mBootdFsmContext.isStartupAnimationRequested(), Eq(expectedStatus));
}

TEST_F(BootdFsmContextTest, must_return_correct_status_from_isSplashDisplayed_method)
{
    const bool expectedStatus{true};
    mBootdFsmContext.setSplashDisplayed();
    EXPECT_THAT(mBootdFsmContext.isSplashDisplayed(), Eq(expectedStatus));
}

TEST_F(BootdFsmContextTest, must_return_correct_status_from_isDiDisplayed_method)
{
    const bool expectedStatus{true};
    mBootdFsmContext.setDiDisplayed();
    EXPECT_THAT(mBootdFsmContext.isDiDisplayed(), Eq(expectedStatus));
}

TEST_F(BootdFsmContextTest, must_return_correct_status_from_isEarlyCameraOn_method)
{
    const bool expectedStatus{true};
    mBootdFsmContext.setEarlyCameraOn(expectedStatus);
    EXPECT_THAT(mBootdFsmContext.isEarlyCameraOn(), Eq(expectedStatus));
}

TEST_F(BootdFsmContextTest, must_return_correct_status_from_isRvcOnAndroidPhase_method)
{
    const bool expectedStatus{true};
    mBootdFsmContext.setRvcOnAndroidPhaseDetected();
    EXPECT_THAT(mBootdFsmContext.isRvcOnAndroidPhase(), Eq(expectedStatus));
}

TEST_F(BootdFsmContextTest, must_return_correct_status_from_isUserOn_method)
{
    const bool expectedStatus{true};
    mBootdFsmContext.setUserStatusOn(expectedStatus);
    EXPECT_THAT(mBootdFsmContext.isUserOn(), Eq(expectedStatus));
}

TEST_F(BootdFsmContextTest, must_return_correct_status_from_isVpsReady_method)
{
    const bool expectedStatus{true};
    mBootdFsmContext.setVpsReady();
    EXPECT_THAT(mBootdFsmContext.isVpsReady(), Eq(expectedStatus));
}

TEST_F(BootdFsmContextTest, must_return_correct_status_from_isCameraReady_method)
{
    const bool expectedStatus{true};
    mBootdFsmContext.setCameraReady();
    EXPECT_THAT(mBootdFsmContext.isCameraReady(), Eq(expectedStatus));
}

TEST_F(BootdFsmContextTest, must_return_correct_status_from_isEarlyServicesFinished_method)
{
    const bool expectedStatus{true};
    mBootdFsmContext.setEarlyServicesFinished();
    EXPECT_THAT(mBootdFsmContext.isEarlyServicesFinished(), Eq(expectedStatus));
}

TEST_F(BootdFsmContextTest, must_return_correct_status_false_from_isSwitchOnStatus_method)
{
    const bool expectedStatus{false};
    mBootdFsmContext.setSwitchOnStatus(expectedStatus);
    EXPECT_THAT(mBootdFsmContext.isSwitchOnStatusTrue(), Eq(expectedStatus));
}

TEST_F(BootdFsmContextTest, must_return_correct_status_true_from_isSwitchOnStatus_method)
{
    const bool expectedStatus{true};
    mBootdFsmContext.setSwitchOnStatus(expectedStatus);
    EXPECT_THAT(mBootdFsmContext.isSwitchOnStatusTrue(), Eq(expectedStatus));
}

TEST_F(BootdFsmContextTest, must_return_correct_status_from_getFullHmiDisplaying_method)
{
    const bool expectedStatus{true};
    mBootdFsmContext.setFullHmiDisplaying();
    EXPECT_THAT(mBootdFsmContext.getFullHmiDisplaying(), Eq(expectedStatus));
}

TEST_F(BootdFsmContextTest, must_return_correct_status_from_isEarlyHmiEndRequested_method)
{
    const bool expectedStatus{true};
    mBootdFsmContext.setEarlyHmiEndRequested();
    EXPECT_THAT(mBootdFsmContext.isEarlyHmiEndRequested(), Eq(expectedStatus));
}

TEST_F(BootdFsmContextTest, must_return_correct_status_from_isHandOffResponsibilitySent_method)
{
    const bool expectedStatus{true};
    mBootdFsmContext.setHandOffResponsibilitySent();
    EXPECT_THAT(mBootdFsmContext.isHandOffResponsibilitySent(), Eq(expectedStatus));
}

TEST_F(BootdFsmContextTest, must_return_correct_status_from_isForcedCompletionRequested_method)
{
    const bool expectedStatus{true};
    mBootdFsmContext.setForcedCompletionRequested();
    EXPECT_THAT(mBootdFsmContext.isForcedCompletionRequested(), Eq(expectedStatus));
}

TEST_F(BootdFsmContextTest,
       must_return_correct_status_from_isEarlyMainWaitingTimeoutOccured_method_on_first_call)
{
    const auto expectedStatus{false};
    EXPECT_EQ(mBootdFsmContext.isEarlyMainWaitingTimeoutOccured(), expectedStatus);
}

TEST_F(BootdFsmContextTest,
       must_return_correct_status_from_isEarlyMainWaitingTimeoutOccured_method_after_setting_up)
{
    const auto expectedStatus{true};
    mBootdFsmContext.setEarlyMainTimeout();

    EXPECT_EQ(mBootdFsmContext.isEarlyMainWaitingTimeoutOccured(), expectedStatus);
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
