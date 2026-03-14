/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShowDiViaSurfaceflinger.h"

#include "MockIBootdStateMachine.h"
#include "MockIDispStatusSender.h"
#include "MockIEarlyHmiNotificationSender.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::NiceMock;
using ::testing::ReturnRef;
using ::testing::Test;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

class ShowDiViaSurfaceflingerTest : public Test {
public:
    ShowDiViaSurfaceflingerTest()
        : mShowDiViaSurfaceflinger{mMockIBootdStateMachine, mMockIEarlyHmiNotificationSender,
                                   mMockIDisplayStatusSender}
    {
        ON_CALL(mMockIBootdStateMachine, context()).WillByDefault(ReturnRef(mBootdFsmContext));
    }

    ~ShowDiViaSurfaceflingerTest() override;

    BootdFsmContext mBootdFsmContext;

    NiceMock<MockIBootdStateMachine> mMockIBootdStateMachine;
    NiceMock<MockIEarlyHmiNotificationSender> mMockIEarlyHmiNotificationSender;
    NiceMock<MockIDispStatusSender> mMockIDisplayStatusSender;

    ShowDiViaSurfaceflinger mShowDiViaSurfaceflinger;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
ShowDiViaSurfaceflingerTest::~ShowDiViaSurfaceflingerTest() {}

TEST_F(ShowDiViaSurfaceflingerTest, the_state_must_return_its_state_name)
{
    const std::string expectedStateName{"ShowDiViaSurfaceflinger"};
    EXPECT_EQ(mShowDiViaSurfaceflinger.getName(), expectedStateName);
}

TEST_F(ShowDiViaSurfaceflingerTest,
       must_switch_to_FinishEarlyHmi_in_onEnter_method_if_vpsReady_and_rvcOnAndroidPhase_detected)
{
    mBootdFsmContext.setVpsReady();
    mBootdFsmContext.setRvcOnAndroidPhaseDetected();

    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::FinishEarlyHmi));

    mShowDiViaSurfaceflinger.onEnter();
}

TEST_F(
    ShowDiViaSurfaceflingerTest,
    must_call_displayDisclaimerWithAcceptButtonViaSurfaceflinger_in_onEnter_if_vpsReady_and_rvcOnAndroid_not_detected)
{
    mBootdFsmContext.setVpsReady();

    EXPECT_CALL(mMockIEarlyHmiNotificationSender,
                displayDisclaimerWithAcceptButtonViaSurfaceflinger())
        .Times(1);

    mShowDiViaSurfaceflinger.onEnter();
    EXPECT_TRUE(mBootdFsmContext.isDiDisplayed());
}

TEST_F(ShowDiViaSurfaceflingerTest,
       must_switch_to_WaitAcceptButton_in_onEnter_if_vpsReady_and_rvcOnAndroid_not_detected)
{
    mBootdFsmContext.setVpsReady();

    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::WaitAcceptButton));

    mShowDiViaSurfaceflinger.onEnter();
}

TEST_F(ShowDiViaSurfaceflingerTest,
       must_call_displayDisclaimerViaSurfaceflinger_in_onEnter_if_vps_not_ready)
{
    EXPECT_CALL(mMockIEarlyHmiNotificationSender, displayDisclaimerViaSurfaceflinger()).Times(1);
    mShowDiViaSurfaceflinger.onEnter();
    EXPECT_TRUE(mBootdFsmContext.isDiDisplayed());
}

TEST_F(ShowDiViaSurfaceflingerTest, must_switch_to_WaitVpsReady_in_onEnter_if_vpsNotReady)
{
    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::WaitVpsReady));
    mShowDiViaSurfaceflinger.onEnter();
}

TEST_F(ShowDiViaSurfaceflingerTest, must_call_sendSplashscreenDisplay_in_onExit_method)
{
    EXPECT_CALL(mMockIDisplayStatusSender, sendSplashscreenDisplay()).Times(1);
    mShowDiViaSurfaceflinger.onExit();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
