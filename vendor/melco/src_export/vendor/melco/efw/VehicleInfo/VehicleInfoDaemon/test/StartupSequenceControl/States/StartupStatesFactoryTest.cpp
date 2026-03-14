/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "StartupStatesFactory.h"
#include "IStartupState.h"
#include "MockConfigValidityChecker.h"
#include "MockICounter.h"
#include "MockISelfRebootRequester.h"
#include "MockITimerCtrl.h"
#include "MockLdtControl.h"
#include "MockStartupStateMachine.h"
#include "MockVehicleInfoRequest.h"
#include "MockVehicleInfoResponseListener.h"
#include "MockVehicleInfoStateSubscription.h"
#include "MockVpdClient.h"
#include "StartupStateId.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::_;
using ::testing::Eq;
using ::testing::NiceMock;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

class StartupStatesFactoryTest : public ::testing::Test {
protected:
    StartupStatesFactoryTest()
        : mStartupStatesFactory{mMockStartupStateMachine,
                                mMockStartupTimerCtrl,
                                mMockConfigValidityChecker,
                                mLdtRecoveryCounter,
                                mMockVehicleInfoRecoveryCounter,
                                mMockVehicleInfoStateSubscription,
                                mMockVehicleInfoResponseListener,
                                mMockVehicleInfoRequest,
                                mMockLdtControl,
                                mVpdClient,
                                mMockISelfRebootRequester}
    {
    }
    ~StartupStatesFactoryTest() override;

    NiceMock<MockStartupStateMachine> mMockStartupStateMachine;
    NiceMock<MockITimerCtrl> mMockStartupTimerCtrl;
    NiceMock<MockConfigValidityChecker> mMockConfigValidityChecker;
    NiceMock<MockICounter> mLdtRecoveryCounter;
    NiceMock<MockICounter> mMockVehicleInfoRecoveryCounter;
    NiceMock<MockVehicleInfoStateSubscription> mMockVehicleInfoStateSubscription;
    NiceMock<MockVehicleInfoResponseListener> mMockVehicleInfoResponseListener;
    NiceMock<MockVehicleInfoRequest> mMockVehicleInfoRequest;
    NiceMock<MockLdtControl> mMockLdtControl;
    NiceMock<MockVpdClient> mVpdClient;
    NiceMock<MockISelfRebootRequester> mMockISelfRebootRequester;

    StartupStatesFactory mStartupStatesFactory;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
StartupStatesFactoryTest::~StartupStatesFactoryTest() {}

TEST_F(StartupStatesFactoryTest, trigger_all_destructors_for_different_memory_types)
{
    auto startupStatesFactory{std::make_unique<StartupStatesFactory>(
        mMockStartupStateMachine, mMockStartupTimerCtrl, mMockConfigValidityChecker,
        mLdtRecoveryCounter, mMockVehicleInfoRecoveryCounter, mMockVehicleInfoStateSubscription,
        mMockVehicleInfoResponseListener, mMockVehicleInfoRequest, mMockLdtControl, mVpdClient,
        mMockISelfRebootRequester)};
}

TEST_F(StartupStatesFactoryTest, factory_must_return_nullptr_if_requested_state_cant_be_created)
{
    auto invalidId = std::numeric_limits<std::underlying_type<StartupStateId>::type>::max();
    auto state = mStartupStatesFactory.makeStartupState(static_cast<StartupStateId>(invalidId));
    ASSERT_EQ(state, nullptr);
}

TEST_F(StartupStatesFactoryTest, factory_must_be_able_to_create_InitialState)
{
    auto state = mStartupStatesFactory.makeStartupState(StartupStateId::InitialState);
    ASSERT_NE(state, nullptr);

    const std::string expectedStateName{"InitialState"};
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

TEST_F(StartupStatesFactoryTest, factory_must_be_able_to_create_SubscribingToCpuCom)
{
    auto state = mStartupStatesFactory.makeStartupState(StartupStateId::SubscribingToCpuCom);
    ASSERT_NE(state, nullptr);

    const std::string expectedStateName{"SubscribingToCpuCom"};
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

TEST_F(StartupStatesFactoryTest, factory_must_be_able_to_create_ConfigCheck)
{
    auto state = mStartupStatesFactory.makeStartupState(StartupStateId::ConfigCheck);
    ASSERT_NE(state, nullptr);

    const std::string expectedStateName{"ConfigCheck"};
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

TEST_F(StartupStatesFactoryTest, factory_must_be_able_to_create_InvalidConfig)
{
    auto state = mStartupStatesFactory.makeStartupState(StartupStateId::InvalidConfig);
    ASSERT_NE(state, nullptr);

    const std::string expectedStateName{"InvalidConfig"};
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

TEST_F(StartupStatesFactoryTest, factory_must_be_able_to_create_InitiatingInfoDataReceive)
{
    auto state = mStartupStatesFactory.makeStartupState(StartupStateId::InitiatingInfoDataReceive);
    ASSERT_NE(state, nullptr);

    const std::string expectedStateName{"InitiatingInfoDataReceive"};
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

TEST_F(StartupStatesFactoryTest, factory_must_be_able_to_create_RequestingInfoData)
{
    auto state = mStartupStatesFactory.makeStartupState(StartupStateId::RequestingInfoData);
    ASSERT_NE(state, nullptr);

    const std::string expectedStateName{"RequestingInfoData"};
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

TEST_F(StartupStatesFactoryTest, factory_must_be_able_to_create_InfoDataRequestDenied)
{
    auto state = mStartupStatesFactory.makeStartupState(StartupStateId::InfoDataRequestDenied);
    ASSERT_NE(state, nullptr);

    const std::string expectedStateName{"InfoDataRequestDenied"};
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

TEST_F(StartupStatesFactoryTest, factory_must_be_able_to_create_Started)
{
    auto state = mStartupStatesFactory.makeStartupState(StartupStateId::Started);
    ASSERT_NE(state, nullptr);

    const std::string expectedStateName{"Started"};
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

TEST_F(StartupStatesFactoryTest, factory_must_be_able_to_create_Stopping)
{
    auto state = mStartupStatesFactory.makeStartupState(StartupStateId::Stopping);
    ASSERT_NE(state, nullptr);

    const std::string expectedStateName{"Stopping"};
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

TEST_F(StartupStatesFactoryTest, factory_must_be_able_to_create_Stopped)
{
    auto state = mStartupStatesFactory.makeStartupState(StartupStateId::Stopped);
    ASSERT_NE(state, nullptr);

    const std::string expectedStateName{"Stopped"};
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

TEST_F(StartupStatesFactoryTest, factory_must_be_able_to_create_PrepareToRestoreLdtCommunication)
{
    auto state =
        mStartupStatesFactory.makeStartupState(StartupStateId::PrepareToRestoreLdtCommunication);
    ASSERT_NE(state, nullptr);

    const std::string expectedStateName{"PrepareToRestoreLdtCommunication"};
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

TEST_F(StartupStatesFactoryTest, factory_must_be_able_to_create_WaitLdtRecovery)
{
    auto state = mStartupStatesFactory.makeStartupState(StartupStateId::WaitLdtRecovery);
    ASSERT_NE(state, nullptr);

    const std::string expectedStateName{"WaitLdtRecovery"};
    EXPECT_THAT(state->getName(), Eq(expectedStateName));
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
