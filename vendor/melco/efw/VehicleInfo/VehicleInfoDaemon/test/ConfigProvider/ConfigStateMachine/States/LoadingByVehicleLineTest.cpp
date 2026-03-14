/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LoadingByVehicleLine.h"
#include "ConfigStateContext.h"
#include "MockConfigMsgLoggerWrapper.h"
#include "MockConfigPathProviderFactory.h"
#include "MockConfigProvider.h"
#include "MockConfigStateMachine.h"
#include "MockIConfigStatusProcessor.h"
#include "MockIRawConfigProvider.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::ByMove;
using ::testing::NiceMock;
using ::testing::Return;
using ::testing::ReturnRef;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

class LoadingByVehicleLineTest : public ::testing::Test {
public:
    LoadingByVehicleLineTest()
        : mLoadingByVehicleLine{mMockConfigStateMachine, mMockConfigMsgLoggerWrapper,
                                mMockConfigProvider, mMockConfigPathProviderFactory,
                                mMockIConfigStatusProcessor}
    {
        ON_CALL(mMockConfigStateMachine, getConfigStateContext())
            .WillByDefault(ReturnRef(mConfigStateContext));

        ON_CALL(mMockConfigProvider, getRawConfigProvider())
            .WillByDefault(ReturnRef(mMockIRawConfigProvider));
    }

    NiceMock<MockConfigStateMachine> mMockConfigStateMachine;
    NiceMock<MockConfigMsgLoggerWrapper> mMockConfigMsgLoggerWrapper;
    NiceMock<MockConfigProvider> mMockConfigProvider;
    NiceMock<MockConfigPathProviderFactory> mMockConfigPathProviderFactory;
    NiceMock<MockIRawConfigProvider> mMockIRawConfigProvider;
    NiceMock<MockIConfigStatusProcessor> mMockIConfigStatusProcessor;

    ConfigStateContext mConfigStateContext;

    LoadingByVehicleLine mLoadingByVehicleLine;
};

TEST_F(LoadingByVehicleLineTest, trigger_all_destructors_for_different_memory_types)
{
    auto loadingByVehicleLine{std::make_unique<LoadingByVehicleLine>(
        mMockConfigStateMachine, mMockConfigMsgLoggerWrapper, mMockConfigProvider,
        mMockConfigPathProviderFactory, mMockIConfigStatusProcessor)};
}

TEST_F(LoadingByVehicleLineTest, must_return_correct_state_name)
{
    const auto expectedStateName{"LoadingByVehicleLine"};
    ASSERT_EQ(mLoadingByVehicleLine.getName(), expectedStateName);
}

TEST_F(LoadingByVehicleLineTest,
       must_clear_ProxyConfig_value_in_ConfigStateContext_if_loading_of_configs_succeeded)
{
    // set some arbitrary ProxyConfigId into ConfigStateContext
    mConfigStateContext.setProxyConfigId(ProxyConfigId{{0x02, 0x02, 0x02, 0x02}});

    EXPECT_CALL(mMockConfigProvider, load()).WillOnce(Return(true));

    mLoadingByVehicleLine.enter();

    ASSERT_TRUE(mConfigStateContext.getProxyConfigId().getData().empty());
}

TEST_F(LoadingByVehicleLineTest,
       must_set_ConfiguredByVehicleModelOrLine_state_if_loading_of_configs_succeeded)
{
    EXPECT_CALL(mMockConfigProvider, load()).WillOnce(Return(true));
    EXPECT_CALL(mMockConfigStateMachine, setState(ConfigStateId::ConfiguredByVehicleModelOrLine));

    mLoadingByVehicleLine.enter();
}

TEST_F(LoadingByVehicleLineTest,
       must_set_LoadingByPnetVehicleLine_state_if_loading_of_configs_failed)
{
    EXPECT_CALL(mMockConfigProvider, load()).WillOnce(Return(false));
    EXPECT_CALL(mMockIConfigStatusProcessor, onConfigUpdated());
    EXPECT_CALL(mMockConfigStateMachine, setState(ConfigStateId::LoadingByPnetVehicleLine));

    mLoadingByVehicleLine.enter();
}

TEST_F(LoadingByVehicleLineTest, must_set_logEnabled_true_if_config_loaded_successfully)
{
    EXPECT_CALL(mMockConfigProvider, load()).WillOnce(Return(true));
    EXPECT_CALL(mMockConfigMsgLoggerWrapper, setLogEnabled(true));

    mLoadingByVehicleLine.enter();
}

TEST_F(LoadingByVehicleLineTest, must_call_onConfigUpdated_when_new_config_uploaded)
{
    EXPECT_CALL(mMockConfigProvider, load()).WillOnce(Return(true));
    EXPECT_CALL(mMockIConfigStatusProcessor, onConfigUpdated());

    mLoadingByVehicleLine.enter();
}

TEST_F(
    LoadingByVehicleLineTest,
    must_set_LoadingByPnetVehicleLine_state_if_loading_of_configs_success_and_selfreboot_required)
{
    mConfigStateContext.setSelfRebootRequired();
    EXPECT_CALL(mMockConfigProvider, load()).WillOnce(Return(true));
    EXPECT_CALL(mMockConfigStateMachine, getConfigStateContext())
        .WillOnce(ReturnRef(mConfigStateContext));
    EXPECT_CALL(mMockConfigStateMachine, setState(ConfigStateId::ConfiguredSelfReboot));

    mLoadingByVehicleLine.enter();
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
