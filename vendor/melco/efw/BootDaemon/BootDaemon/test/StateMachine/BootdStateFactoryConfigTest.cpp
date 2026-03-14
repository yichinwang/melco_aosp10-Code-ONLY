/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BootdStateFactoryConfig.h"

#include "BootdFsmContext.h"
#include "BootdStateFactory.h"
#include "CpuComClient.h"
#include "IpcSender.h"
#include "MockCpuComClient.h"
#include "MockIAnimationController.h"
#include "MockIBootdStateMachine.h"
#include "MockIClientIdProvider.h"
#include "MockIEarlyServicesController.h"
#include "MockIEarlyServicesNotificationSender.h"
#include "MockIEventReceiver.h"
#include "MockIHwComposerSwitcher.h"
#include "MockIRawMessageSender.h"
#include "MockISurfaceflingerDetector.h"
#include "MockITimer.h"
#include "MockIVpdNotificationSender.h"

#include "mock/mock_CpuCom.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::_;
using ::testing::Eq;
using ::testing::NiceMock;
using ::testing::Not;

using com::mitsubishielectric::ahu::cpucom::v2::mock_ICpuCom;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

class BootdStateFactoryConfigTest : public ::testing::Test {
public:
    BootdStateFactoryConfigTest()
        : mCpuComClient{std::make_shared<mock_ICpuCom>(), mIEventReceiver}
        , mIpcSender{mMockIRawMessageSender, mMockIClientIdProvider, mMockIVpdNotificationSender}
        , mBootdStateFactoryConfig{mBootdStateFactory,
                                   mCpuComClient,
                                   mIpcSender,
                                   mMockISurfaceflingerDetector,
                                   mMockIHwComposerSwitcher,
                                   mMockIEarlyServicesController,
                                   mMockIEarlyServicesNotificationSender,
                                   mMockIEarlyMainWaitingTimer,
                                   mMockAnimationController}
    {
        mBootdStateFactoryConfig.doConfig();
    }
    ~BootdStateFactoryConfigTest() override;

    NiceMock<MockIEventReceiver> mIEventReceiver;
    NiceMock<MockIRawMessageSender> mMockIRawMessageSender;
    NiceMock<MockIClientIdProvider> mMockIClientIdProvider;
    NiceMock<MockIVpdNotificationSender> mMockIVpdNotificationSender;
    NiceMock<MockITimer> mMockIEarlyMainWaitingTimer;
    NiceMock<MockIAnimationController> mMockAnimationController;

    BootdFsmContext mBootdFsmContext;
    BootdStateFactory mBootdStateFactory;
    CpuComClient mCpuComClient;
    IpcSender mIpcSender;
    NiceMock<MockISurfaceflingerDetector> mMockISurfaceflingerDetector;
    NiceMock<MockIHwComposerSwitcher> mMockIHwComposerSwitcher;
    NiceMock<MockIEarlyServicesController> mMockIEarlyServicesController;
    NiceMock<MockIEarlyServicesNotificationSender> mMockIEarlyServicesNotificationSender;
    NiceMock<MockIBootdStateMachine> mMockIBootdStateMachine;

    BootdStateFactoryConfig mBootdStateFactoryConfig;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
BootdStateFactoryConfigTest::~BootdStateFactoryConfigTest() {}

// Main branch
TEST_F(BootdStateFactoryConfigTest,
       getState_method_must_return_WaitEarlyHmiReady_state_when_requested)
{
    const std::string expectedStateName{"WaitEarlyHmiReady"};
    auto state{
        mBootdStateFactory.getState(BootdStateId::WaitEarlyHmiReady, mMockIBootdStateMachine)};
    ASSERT_THAT(state, Not(Eq(nullptr)));
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

TEST_F(BootdStateFactoryConfigTest,
       getState_method_must_return_WaitSurfaceFlinger_state_when_requested)
{
    const std::string expectedStateName{"WaitSurfaceFlinger"};
    auto state{
        mBootdStateFactory.getState(BootdStateId::WaitSurfaceFlinger, mMockIBootdStateMachine)};
    ASSERT_THAT(state, Not(Eq(nullptr)));
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

TEST_F(BootdStateFactoryConfigTest,
       getState_method_must_return_WaitCameraReady_state_when_requested)
{
    const std::string expectedStateName{"WaitCameraReady"};
    auto state{mBootdStateFactory.getState(BootdStateId::WaitCameraReady, mMockIBootdStateMachine)};
    ASSERT_THAT(state, Not(Eq(nullptr)));
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

TEST_F(BootdStateFactoryConfigTest,
       getState_method_must_return_WaitEarlyServicesTerminated_state_when_requested)
{
    const std::string expectedStateName{"WaitEarlyServicesTerminated"};
    auto state{mBootdStateFactory.getState(BootdStateId::WaitEarlyServicesTerminated,
                                           mMockIBootdStateMachine)};
    ASSERT_THAT(state, Not(Eq(nullptr)));
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

TEST_F(BootdStateFactoryConfigTest,
       getState_method_must_return_RequestSplashScreen_state_when_requested)
{
    const std::string expectedStateName{"RequestSplashScreen"};
    auto state{
        mBootdStateFactory.getState(BootdStateId::RequestSplashScreen, mMockIBootdStateMachine)};
    ASSERT_THAT(state, Not(Eq(nullptr)));
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

TEST_F(BootdStateFactoryConfigTest,
       getState_method_must_return_ShowDiViaSurfaceflinger_state_when_requested)
{
    const std::string expectedStateName{"ShowDiViaSurfaceflinger"};
    auto state{mBootdStateFactory.getState(BootdStateId::ShowDiViaSurfaceflinger,
                                           mMockIBootdStateMachine)};
    ASSERT_THAT(state, Not(Eq(nullptr)));
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

TEST_F(BootdStateFactoryConfigTest, getState_method_must_return_WaitVpsReady_state_when_requested)
{
    const std::string expectedStateName{"WaitVpsReady"};
    auto state{mBootdStateFactory.getState(BootdStateId::WaitVpsReady, mMockIBootdStateMachine)};
    ASSERT_THAT(state, Not(Eq(nullptr)));
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

TEST_F(BootdStateFactoryConfigTest,
       getState_method_must_return_WaitAcceptButton_state_when_requested)
{
    const std::string expectedStateName{"WaitAcceptButton"};
    auto state{
        mBootdStateFactory.getState(BootdStateId::WaitAcceptButton, mMockIBootdStateMachine)};
    ASSERT_THAT(state, Not(Eq(nullptr)));
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

TEST_F(BootdStateFactoryConfigTest, getState_method_must_return_FinishEarlyHmi_state_when_requested)
{
    const std::string expectedStateName{"FinishEarlyHmi"};
    auto state{mBootdStateFactory.getState(BootdStateId::FinishEarlyHmi, mMockIBootdStateMachine)};
    ASSERT_THAT(state, Not(Eq(nullptr)));
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

TEST_F(BootdStateFactoryConfigTest,
       getState_method_must_return_RequestEndScreen_state_when_requested)
{
    const std::string expectedStateName{"RequestEndScreen"};
    auto state{
        mBootdStateFactory.getState(BootdStateId::RequestEndScreen, mMockIBootdStateMachine)};
    ASSERT_THAT(state, Not(Eq(nullptr)));
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

TEST_F(BootdStateFactoryConfigTest, getState_method_must_return_WaitSuspend_state_when_requested)
{
    const std::string expectedStateName{"WaitSuspend"};
    auto state{mBootdStateFactory.getState(BootdStateId::WaitSuspend, mMockIBootdStateMachine)};
    ASSERT_THAT(state, Not(Eq(nullptr)));
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

// Subsidiary states for system state checking
TEST_F(BootdStateFactoryConfigTest,
       getState_method_must_return_SystemStateDetectionOnCameraReady_state_when_requested)
{
    const std::string expectedStateName{"SystemStateDetectionOnCameraReady"};
    auto state{mBootdStateFactory.getState(BootdStateId::SystemStateDetectionOnCameraReady,
                                           mMockIBootdStateMachine)};
    ASSERT_THAT(state, Not(Eq(nullptr)));
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

// Reverse gear branch
TEST_F(BootdStateFactoryConfigTest,
       getState_method_must_return_WaitShiftPositionNormal_state_when_requested)
{
    const std::string expectedStateName{"WaitShiftPositionNormal"};
    auto state{mBootdStateFactory.getState(BootdStateId::WaitShiftPositionNormal,
                                           mMockIBootdStateMachine)};
    ASSERT_THAT(state, Not(Eq(nullptr)));
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

TEST_F(BootdStateFactoryConfigTest,
       getState_method_must_return_WaitEarlyShiftPositionNormal_state_when_requested)
{
    const std::string expectedStateName{"WaitEarlyShiftPositionNormal"};
    auto state{mBootdStateFactory.getState(BootdStateId::WaitEarlyShiftPositionNormal,
                                           mMockIBootdStateMachine)};
    ASSERT_THAT(state, Not(Eq(nullptr)));
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

TEST_F(BootdStateFactoryConfigTest,
       getState_method_must_return_WaitCameraReadyOnEarlyRvc_state_when_requested)
{
    const std::string expectedStateName{"WaitCameraReadyOnEarlyRvc"};
    auto state{mBootdStateFactory.getState(BootdStateId::WaitCameraReadyOnEarlyRvc,
                                           mMockIBootdStateMachine)};
    ASSERT_THAT(state, Not(Eq(nullptr)));
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

TEST_F(BootdStateFactoryConfigTest,
       getState_method_must_return_WaitEarlyServicesTerminationOnEarlyRvc_state_when_requested)
{
    const std::string expectedStateName{"WaitEarlyServicesTerminationOnEarlyRvc"};
    auto state{mBootdStateFactory.getState(BootdStateId::WaitEarlyServicesTerminationOnEarlyRvc,
                                           mMockIBootdStateMachine)};
    ASSERT_THAT(state, Not(Eq(nullptr)));
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

TEST_F(BootdStateFactoryConfigTest,
       getState_method_must_return_WaitShiftPositionNormalOnCameraReady_state_when_requested)
{
    const std::string expectedStateName{"WaitShiftPositionNormalOnCameraReady"};
    auto state{mBootdStateFactory.getState(BootdStateId::WaitShiftPositionNormalOnCameraReady,
                                           mMockIBootdStateMachine)};
    ASSERT_THAT(state, Not(Eq(nullptr)));
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

TEST_F(BootdStateFactoryConfigTest,
       getState_method_must_return_SystemStateDetectionOnEarlyRvc_state_when_requested)
{
    const std::string expectedStateName{"SystemStateDetectionOnEarlyRvc"};
    auto state{mBootdStateFactory.getState(BootdStateId::SystemStateDetectionOnEarlyRvc,
                                           mMockIBootdStateMachine)};
    ASSERT_THAT(state, Not(Eq(nullptr)));
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

TEST_F(BootdStateFactoryConfigTest,
       getState_method_must_return_ShowTransparentScreenOnStart_state_when_requested)
{
    const std::string expectedStateName{"ShowTransparentScreenOnStart"};
    auto state{mBootdStateFactory.getState(BootdStateId::ShowTransparentScreenOnStart,
                                           mMockIBootdStateMachine)};
    ASSERT_THAT(state, Not(Eq(nullptr)));
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

TEST_F(BootdStateFactoryConfigTest,
       getState_method_must_return_ShowTransparentScreenOnEarlyPhase_state_when_requested)
{
    const std::string expectedStateName{"ShowTransparentScreenOnEarlyPhase"};
    auto state{mBootdStateFactory.getState(BootdStateId::ShowTransparentScreenOnEarlyPhase,
                                           mMockIBootdStateMachine)};
    ASSERT_THAT(state, Not(Eq(nullptr)));
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

TEST_F(BootdStateFactoryConfigTest,
       getState_method_must_return_ShowTransparentScreenViaSurfaceflinger_state_when_requested)
{
    const std::string expectedStateName{"ShowTransparentScreenViaSurfaceflinger"};
    auto state{mBootdStateFactory.getState(BootdStateId::ShowTransparentScreenViaSurfaceflinger,
                                           mMockIBootdStateMachine)};
    ASSERT_THAT(state, Not(Eq(nullptr)));
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

TEST_F(BootdStateFactoryConfigTest,
       getState_method_must_return_ShowTransparentScreenAfterBlackScreen_state_when_requested)
{
    const std::string expectedStateName{"ShowTransparentScreenAfterBlackScreen"};
    auto state{mBootdStateFactory.getState(BootdStateId::ShowTransparentScreenAfterBlackScreen,
                                           mMockIBootdStateMachine)};
    ASSERT_THAT(state, Not(Eq(nullptr)));
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

TEST_F(
    BootdStateFactoryConfigTest,
    getState_method_must_return_ShowTransparentScreenOnSystemStateDetectionBs_state_when_requested)
{
    const std::string expectedStateName{"ShowTransparentScreenOnSystemStateDetectionBs"};
    auto state{mBootdStateFactory.getState(
        BootdStateId::ShowTransparentScreenOnSystemStateDetectionBs, mMockIBootdStateMachine)};
    ASSERT_THAT(state, Not(Eq(nullptr)));
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

// User off branch
TEST_F(BootdStateFactoryConfigTest,
       getState_method_must_return_ShowBlackScreenViaSurfaceflinger_state_when_requested)
{
    const std::string expectedStateName{"ShowBlackScreenViaSurfaceflinger"};
    auto state{mBootdStateFactory.getState(BootdStateId::ShowBlackScreenViaSurfaceflinger,
                                           mMockIBootdStateMachine)};
    ASSERT_THAT(state, Not(Eq(nullptr)));
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

TEST_F(BootdStateFactoryConfigTest,
       getState_method_must_return_SystemStateDetectionOnBlackScreen_state_when_requested)
{
    const std::string expectedStateName{"SystemStateDetectionOnBlackScreen"};
    auto state{mBootdStateFactory.getState(BootdStateId::SystemStateDetectionOnBlackScreen,
                                           mMockIBootdStateMachine)};
    ASSERT_THAT(state, Not(Eq(nullptr)));
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

TEST_F(
    BootdStateFactoryConfigTest,
    getState_method_must_return_RequestDisplayStartupAnimationViaSurfaceflinger_state_when_requested)
{
    const std::string expectedStateName{"RequestDisplayStartupAnimationViaSurfaceflinger"};
    auto state{mBootdStateFactory.getState(
        BootdStateId::RequestDisplayStartupAnimationViaSurfaceflinger, mMockIBootdStateMachine)};
    ASSERT_THAT(state, Not(Eq(nullptr)));
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

TEST_F(BootdStateFactoryConfigTest,
       getState_method_must_return_WaitStartupAnimationComplete_state_when_requested)
{
    const std::string expectedStateName{"WaitStartupAnimationComplete"};
    auto state{mBootdStateFactory.getState(BootdStateId::WaitStartupAnimationComplete,
                                           mMockIBootdStateMachine)};
    ASSERT_THAT(state, Not(Eq(nullptr)));
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

// Shutdown animation request branсh
TEST_F(BootdStateFactoryConfigTest,
       getState_method_must_return_ShutdownAnimationRequested_state_when_requested)
{
    const std::string expectedStateName{"ShutdownAnimationRequested"};
    auto state{mBootdStateFactory.getState(BootdStateId::ShutdownAnimationRequested,
                                           mMockIBootdStateMachine)};
    ASSERT_THAT(state, Not(Eq(nullptr)));
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

TEST_F(BootdStateFactoryConfigTest,
       getState_method_must_return_CancelShutdownAnimation_state_when_requested)
{
    const std::string expectedStateName{"CancelShutdownAnimation"};
    auto state{mBootdStateFactory.getState(BootdStateId::CancelShutdownAnimation,
                                           mMockIBootdStateMachine)};
    ASSERT_THAT(state, Not(Eq(nullptr)));
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

// Idle-specifyc branch
TEST_F(BootdStateFactoryConfigTest,
       getState_method_must_return_WaitVpsReadyOnStart_state_when_requested)
{
    const std::string expectedStateName{"WaitVpsReadyOnStart"};
    auto state{
        mBootdStateFactory.getState(BootdStateId::WaitVpsReadyOnStart, mMockIBootdStateMachine)};
    ASSERT_THAT(state, Not(Eq(nullptr)));
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

TEST_F(BootdStateFactoryConfigTest,
       getState_method_must_return_WaitVpsReadyOnIdle_state_when_requested)
{
    const std::string expectedStateName{"WaitVpsReadyOnIdle"};
    auto state{
        mBootdStateFactory.getState(BootdStateId::WaitVpsReadyOnIdle, mMockIBootdStateMachine)};
    ASSERT_THAT(state, Not(Eq(nullptr)));
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

TEST_F(BootdStateFactoryConfigTest,
       getState_method_must_return_ShowTransparentScreenOnIdle_state_when_requested)
{
    const std::string expectedStateName{"ShowTransparentScreenOnIdle"};
    auto state{mBootdStateFactory.getState(BootdStateId::ShowTransparentScreenOnIdle,
                                           mMockIBootdStateMachine)};
    ASSERT_THAT(state, Not(Eq(nullptr)));
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

// special state for isForcedCompletionRequested
TEST_F(BootdStateFactoryConfigTest,
       getState_method_must_return_ForcedCompletionRequested_state_when_requested)
{
    const std::string expectedStateName{"ForcedCompletionEarlyServices"};
    auto state{mBootdStateFactory.getState(BootdStateId::ForcedCompletionEarlyServices,
                                           mMockIBootdStateMachine)};
    ASSERT_THAT(state, Not(Eq(nullptr)));
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
