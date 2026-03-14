/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigStateMachine.h"
#include "MockConfigMsgLoggerWrapper.h"
#include "MockConfigState.h"
#include "MockConfigStatesFactory.h"
#include "mock/mock_IExecutor.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include <memory>

using ::testing::_;
using ::testing::ByMove;
using ::testing::NiceMock;
using ::testing::Return;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using com::mitsubishielectric::ahu::common::mock_IExecutor;
using testing::SaveArg;

class ConfigStateMachineTest : public ::testing::Test {
public:
    ConfigStateMachineTest()
        : mMockInitialState{std::make_unique<NiceMock<MockConfigState>>()}
        , mMockInitialStateRawPtr{mMockInitialState.get()}
        , mMockLoadingByVehicleModel{std::make_unique<NiceMock<MockConfigState>>()}
        , mMockLoadingByVehicleModelRawPtr{mMockLoadingByVehicleModel.get()}
    {
        ON_CALL(mMockConfigStatesFactory, makeConfigState(_, ConfigStateId::InitialState))
            .WillByDefault(Return(ByMove(std::move(mMockInitialState))));

        ON_CALL(mMockConfigStatesFactory, makeConfigState(_, ConfigStateId::LoadingByVehicleModel))
            .WillByDefault(Return(ByMove(std::move(mMockLoadingByVehicleModel))));
    }

    NiceMock<MockConfigStatesFactory> mMockConfigStatesFactory;

    std::unique_ptr<NiceMock<MockConfigState>> mMockInitialState;
    MockConfigState* mMockInitialStateRawPtr;

    std::unique_ptr<NiceMock<MockConfigState>> mMockLoadingByVehicleModel;
    MockConfigState* mMockLoadingByVehicleModelRawPtr;

    NiceMock<MockConfigMsgLoggerWrapper> mMockConfigMsgLoggerWrapper;

    NiceMock<mock_IExecutor> mMockExecutor;
};

TEST_F(ConfigStateMachineTest, trigger_all_destructors_for_different_memory_types)
{
    auto configStateMachine{std::make_unique<ConfigStateMachine>(
        mMockConfigStatesFactory, mMockConfigMsgLoggerWrapper, mMockExecutor)};
}

TEST_F(ConfigStateMachineTest, setState_must_exit_from_old_state_if_its_not_null)
{
    EXPECT_CALL(*mMockInitialStateRawPtr, exit());

    ConfigStateMachine configStateMachine{mMockConfigStatesFactory, mMockConfigMsgLoggerWrapper,
                                          mMockExecutor};
    configStateMachine.setState(
        ConfigStateId::InitialState);  // Config state machine starts work after manuale state set.
    configStateMachine.setState(ConfigStateId::LoadingByVehicleModel);
}

TEST_F(ConfigStateMachineTest, setState_must_call_getName_from_from_old_state_if_its_not_null)
{
    EXPECT_CALL(*mMockInitialStateRawPtr, getName()).Times(2);  // 1st time from ctor

    ConfigStateMachine configStateMachine{mMockConfigStatesFactory, mMockConfigMsgLoggerWrapper,
                                          mMockExecutor};
    configStateMachine.setState(
        ConfigStateId::InitialState);  // Config state machine starts work after manuale state set.
    configStateMachine.setState(ConfigStateId::LoadingByVehicleModel);
}

TEST_F(ConfigStateMachineTest, setState_must_enter_to_new_state_if_its_not_null)
{
    EXPECT_CALL(*mMockLoadingByVehicleModelRawPtr, enter());

    ConfigStateMachine configStateMachine{mMockConfigStatesFactory, mMockConfigMsgLoggerWrapper,
                                          mMockExecutor};
    configStateMachine.setState(ConfigStateId::LoadingByVehicleModel);
}

TEST_F(ConfigStateMachineTest, setState_must_call_getName_from_from_new_state_if_its_not_null)
{
    EXPECT_CALL(*mMockLoadingByVehicleModelRawPtr, getName());

    ConfigStateMachine configStateMachine{mMockConfigStatesFactory, mMockConfigMsgLoggerWrapper,
                                          mMockExecutor};
    configStateMachine.setState(ConfigStateId::LoadingByVehicleModel);
}

TEST_F(ConfigStateMachineTest, must_not_exit_current_state_if_new_state_is_null)
{
    EXPECT_CALL(mMockConfigStatesFactory, makeConfigState(_, ConfigStateId::InitialState))
        .WillOnce(Return(ByMove(std::move(mMockInitialState))));
    EXPECT_CALL(mMockConfigStatesFactory, makeConfigState(_, ConfigStateId::LoadingByVehicleModel))
        .WillOnce(Return(ByMove(std::unique_ptr<MockConfigState>(nullptr))));
    EXPECT_CALL(*mMockInitialStateRawPtr, exit()).Times(0);

    ConfigStateMachine configStateMachine{mMockConfigStatesFactory, mMockConfigMsgLoggerWrapper,
                                          mMockExecutor};
    configStateMachine.setState(
        ConfigStateId::InitialState);  // Config state machine starts work after manuale state set.
    configStateMachine.setState(ConfigStateId::LoadingByVehicleModel);
}

TEST_F(ConfigStateMachineTest,
       must_deligate_stateChangeNotification_to_current_state_through_executor)
{
    const std::vector<uint8_t> cyclicData{0x01};
    std::function<void(void)> lambda;
    std::promise<void> pr;
    EXPECT_CALL(*mMockInitialStateRawPtr, stateChangeNotification(cyclicData));
    EXPECT_CALL(mMockExecutor, execute(_))
        .WillOnce(DoAll(SaveArg<0>(&lambda), Return(ByMove(pr.get_future()))));

    ConfigStateMachine configStateMachine{mMockConfigStatesFactory, mMockConfigMsgLoggerWrapper,
                                          mMockExecutor};
    configStateMachine.setState(
        ConfigStateId::InitialState);  // Config state machine starts work after manuale state set.
    configStateMachine.stateChangeNotification(cyclicData);
    lambda();
}

TEST_F(ConfigStateMachineTest, getConfigStateContext_must_return_valid_context)
{
    ConfigStateContext configStateContext;
    configStateContext.setProxyConfigId(ProxyConfigId{{0x01}});

    ConfigStateMachine configStateMachine{mMockConfigStatesFactory, mMockConfigMsgLoggerWrapper,
                                          mMockExecutor};
    configStateMachine.getConfigStateContext() = configStateContext;

    ASSERT_TRUE(configStateMachine.getConfigStateContext().getProxyConfigId().getData() ==
                configStateContext.getProxyConfigId().getData());
}

TEST_F(ConfigStateMachineTest,
       must_not_crash_if_stateChangeNotification_is_called_with_current_state_null)
{
    EXPECT_CALL(mMockConfigStatesFactory, makeConfigState(_, ConfigStateId::InitialState))
        .WillOnce(Return(ByMove(std::unique_ptr<MockConfigState>{nullptr})));

    const std::vector<uint8_t> cyclicData{0x01};
    ConfigStateMachine configStateMachine{mMockConfigStatesFactory, mMockConfigMsgLoggerWrapper,
                                          mMockExecutor};
    configStateMachine.setState(
        ConfigStateId::InitialState);  // Config state machine starts work after manuale state set.
    configStateMachine.stateChangeNotification(cyclicData);
}

TEST_F(ConfigStateMachineTest, must_deligate_onTimeout_to_current_state_through_executor)
{
    const TimerId testTimerId = TimerId::WaitForValidDataFromLdt;
    std::function<void(void)> lambda;
    std::promise<void> pr;
    EXPECT_CALL(*mMockInitialStateRawPtr, onTimeout(testTimerId));
    EXPECT_CALL(mMockExecutor, execute(_))
        .WillOnce(DoAll(SaveArg<0>(&lambda), Return(ByMove(pr.get_future()))));

    ConfigStateMachine configStateMachine{mMockConfigStatesFactory, mMockConfigMsgLoggerWrapper,
                                          mMockExecutor};
    configStateMachine.setState(
        ConfigStateId::InitialState);  // Config state machine starts work after manuale state set.
    configStateMachine.onTimeout(testTimerId);
    lambda();
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
