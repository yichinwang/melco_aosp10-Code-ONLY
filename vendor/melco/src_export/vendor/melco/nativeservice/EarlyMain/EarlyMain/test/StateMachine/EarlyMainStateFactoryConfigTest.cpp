/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyMainStateFactoryConfig.h"

#include "EarlyMainStateFactory.h"
#include "IClientIdProviderMock.h"
#include "IDisplayResourceReleaserMock.h"
#include "IEarlyMainStateMachineMock.h"
#include "IEventHandlerMock.h"
#include "IRawMessageSenderMock.h"
#include "IScreenHandlerMock.h"
#include "ITimerMock.h"
#include "IVcpuInfoControllerMock.h"
#include "IpcSender.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

using ::testing::NiceMock;
using ::testing::Test;

class EarlyMainStateFactoryConfigTest : public Test {
protected:
    EarlyMainStateFactoryConfigTest()
        : mIpcSender{mRawMessageSenderMock, mClientProviderMock}
        , mEarlyMainStateFactoryConfig{mEarlyMainStateFactory,
                                       mIEventHandlerMock,
                                       mIScreenHandlerMock,
                                       mIDisplayResourceReleaserMock,
                                       mIpcSender,
                                       mVcpuInfoControllerMock,
                                       mTimerMock}
    {
        mEarlyMainStateFactoryConfig.doConfig();
    }

    EarlyMainStateFactory mEarlyMainStateFactory;
    NiceMock<IEventHandlerMock> mIEventHandlerMock;
    NiceMock<IScreenHandlerMock> mIScreenHandlerMock;
    NiceMock<IDisplayResourceReleaserMock> mIDisplayResourceReleaserMock;

    NiceMock<IRawMessageSenderMock> mRawMessageSenderMock;
    NiceMock<IClientIdProviderMock> mClientProviderMock;
    IpcSender mIpcSender;

    NiceMock<IVcpuInfoControllerMock> mVcpuInfoControllerMock;
    NiceMock<IEarlyMainStateMachineMock> mEarlyMainStateMachineMock;
    NiceMock<ITimerMock> mTimerMock;

    EarlyMainStateFactoryConfig mEarlyMainStateFactoryConfig;
};

TEST_F(EarlyMainStateFactoryConfigTest, must_return_correct_InitialState_state)
{
    const std::string expectedStateName{"InitialState"};
    auto state{mEarlyMainStateFactory.getState(EarlyMainStateId::InitialState,
                                               mEarlyMainStateMachineMock)};
    EXPECT_NE(state, nullptr);
    EXPECT_EQ(state->getName(), expectedStateName);
}

TEST_F(EarlyMainStateFactoryConfigTest, must_return_correct_ShowStartupAnimation_state)
{
    const std::string expectedStateName{"ShowStartupAnimation"};
    auto state{mEarlyMainStateFactory.getState(EarlyMainStateId::ShowStartupAnimation,
                                               mEarlyMainStateMachineMock)};
    EXPECT_NE(state, nullptr);
    EXPECT_EQ(state->getName(), expectedStateName);
}

TEST_F(EarlyMainStateFactoryConfigTest, must_return_correct_ShowSplash_state)
{
    const std::string expectedStateName{"ShowSplash"};
    auto state{
        mEarlyMainStateFactory.getState(EarlyMainStateId::ShowSplash, mEarlyMainStateMachineMock)};
    EXPECT_NE(state, nullptr);
    EXPECT_EQ(state->getName(), expectedStateName);
}

TEST_F(EarlyMainStateFactoryConfigTest, must_return_correct_WaitSplashComplete_state)
{
    const std::string expectedStateName{"WaitSplashComplete"};
    auto state{mEarlyMainStateFactory.getState(EarlyMainStateId::WaitSplashComplete,
                                               mEarlyMainStateMachineMock)};
    EXPECT_NE(state, nullptr);
    EXPECT_EQ(state->getName(), expectedStateName);
}

TEST_F(EarlyMainStateFactoryConfigTest, must_return_correct_EarlyMainFinished_state)
{
    const std::string expectedStateName{"EarlyMainFinished"};
    auto state{mEarlyMainStateFactory.getState(EarlyMainStateId::EarlyMainFinished,
                                               mEarlyMainStateMachineMock)};
    EXPECT_NE(state, nullptr);
    EXPECT_EQ(state->getName(), expectedStateName);
}

TEST_F(EarlyMainStateFactoryConfigTest, must_return_correct_WaitSuspend_state)
{
    const std::string expectedStateName{"WaitSuspend"};
    auto state{
        mEarlyMainStateFactory.getState(EarlyMainStateId::WaitSuspend, mEarlyMainStateMachineMock)};
    EXPECT_NE(state, nullptr);
    EXPECT_EQ(state->getName(), expectedStateName);
}

TEST_F(EarlyMainStateFactoryConfigTest, must_return_correct_ShowBlackScreen_state)
{
    const std::string expectedStateName{"ShowBlackScreen"};
    auto state{mEarlyMainStateFactory.getState(EarlyMainStateId::ShowBlackScreen,
                                               mEarlyMainStateMachineMock)};
    EXPECT_NE(state, nullptr);
    EXPECT_EQ(state->getName(), expectedStateName);
}

TEST_F(EarlyMainStateFactoryConfigTest, must_return_correct_ShowFinalBlackScreen_state)
{
    const std::string expectedStateName{"ShowFinalBlackScreen"};
    auto state{mEarlyMainStateFactory.getState(EarlyMainStateId::ShowFinalBlackScreen,
                                               mEarlyMainStateMachineMock)};
    EXPECT_NE(state, nullptr);
    EXPECT_EQ(state->getName(), expectedStateName);
}

TEST_F(EarlyMainStateFactoryConfigTest, must_return_correct_DisplayRvc_state)
{
    const std::string expectedStateName{"DisplayRvc"};
    auto state{
        mEarlyMainStateFactory.getState(EarlyMainStateId::DisplayRvc, mEarlyMainStateMachineMock)};
    EXPECT_NE(state, nullptr);
    EXPECT_EQ(state->getName(), expectedStateName);
}

TEST_F(EarlyMainStateFactoryConfigTest, must_return_correct_TerminationRequest_state)
{
    const std::string expectedStateName{"TerminationRequest"};
    auto state{mEarlyMainStateFactory.getState(EarlyMainStateId::TerminationRequest,
                                               mEarlyMainStateMachineMock)};
    EXPECT_NE(state, nullptr);
    EXPECT_EQ(state->getName(), expectedStateName);
}

TEST_F(EarlyMainStateFactoryConfigTest, must_return_correct_WaitEarlyCameraFinished_state)
{
    const std::string expectedStateName{"WaitEarlyCameraFinished"};
    auto state{mEarlyMainStateFactory.getState(EarlyMainStateId::WaitEarlyCameraFinished,
                                               mEarlyMainStateMachineMock)};

    EXPECT_NE(state, nullptr);
    EXPECT_EQ(state->getName(), expectedStateName);
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
