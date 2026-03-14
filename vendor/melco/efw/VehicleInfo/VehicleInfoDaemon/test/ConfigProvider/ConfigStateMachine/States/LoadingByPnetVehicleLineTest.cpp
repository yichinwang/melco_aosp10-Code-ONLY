/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LoadingByPnetVehicleLine.h"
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

class LoadingByPnetVehicleLineTest : public ::testing::Test {
public:
    LoadingByPnetVehicleLineTest()
        : mLoadingByPnetVehicleLine{mMockConfigStateMachine, mMockConfigMsgLoggerWrapper,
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
    NiceMock<MockIConfigStatusProcessor> mMockIConfigStatusProcessor;
    NiceMock<MockIRawConfigProvider> mMockIRawConfigProvider;

    ConfigStateContext mConfigStateContext;

    LoadingByPnetVehicleLine mLoadingByPnetVehicleLine;
};

TEST_F(LoadingByPnetVehicleLineTest, trigger_all_destructors_for_different_memory_types)
{
    auto loadingByCyclicDataTest{std::make_unique<LoadingByPnetVehicleLine>(
        mMockConfigStateMachine, mMockConfigMsgLoggerWrapper, mMockConfigProvider,
        mMockConfigPathProviderFactory, mMockIConfigStatusProcessor)};
}

TEST_F(LoadingByPnetVehicleLineTest,
       must_clear_ProxyConfig_value_in_ConfigStateContext_if_loading_of_configs_succeeded)
{
    // set some arbitrary ProxyConfigId into ConfigStateContext
    mConfigStateContext.setProxyConfigId(ProxyConfigId{{0x02, 0x02, 0x02, 0x02}});

    EXPECT_CALL(mMockConfigProvider, load()).WillOnce(Return(true));

    mLoadingByPnetVehicleLine.enter();

    ASSERT_TRUE(mConfigStateContext.getProxyConfigId().getData().empty());
}

TEST_F(LoadingByPnetVehicleLineTest,
       must_set_ConfiguredByVehicleModelOrLine_state_if_loading_of_configs_succeeded)
{
    EXPECT_CALL(mMockConfigProvider, load()).WillOnce(Return(true));
    EXPECT_CALL(mMockConfigStateMachine, setState(ConfigStateId::ConfiguredByVehicleModelOrLine));

    mLoadingByPnetVehicleLine.enter();
}

TEST_F(LoadingByPnetVehicleLineTest,
       must_set_ConfiguredSelfReboot_state_if_loading_of_configs_failed)
{
    EXPECT_CALL(mMockConfigProvider, load()).WillOnce(Return(false));
    EXPECT_CALL(mMockConfigStateMachine, setState(ConfigStateId::ConfiguredSelfReboot));

    mLoadingByPnetVehicleLine.enter();
}

TEST_F(LoadingByPnetVehicleLineTest,
       must_set_logEnabled_value_to_true_if_config_loaded_successfully)
{
    EXPECT_CALL(mMockConfigProvider, load()).WillOnce(Return(true));
    EXPECT_CALL(mMockConfigMsgLoggerWrapper, setLogEnabled(true));

    mLoadingByPnetVehicleLine.enter();
}

TEST_F(LoadingByPnetVehicleLineTest, must_set_logEnabled_value_to_false_of_config_loading_failed)
{
    EXPECT_CALL(mMockConfigProvider, load()).WillOnce(Return(false));
    EXPECT_CALL(mMockIConfigStatusProcessor, onConfigUpdated());
    EXPECT_CALL(mMockConfigMsgLoggerWrapper, setLogEnabled(false));

    mLoadingByPnetVehicleLine.enter();
}

TEST_F(LoadingByPnetVehicleLineTest, must_call_onConfigUpdated_if_new_config_uploaded)
{
    EXPECT_CALL(mMockConfigProvider, load()).WillOnce(Return(true));
    EXPECT_CALL(mMockIConfigStatusProcessor, onConfigUpdated());

    mLoadingByPnetVehicleLine.enter();
}

TEST_F(
    LoadingByPnetVehicleLineTest,
    must_set_LoadingByPnetVehicleLine_state_if_loading_of_configs_success_and_selfreboot_required)
{
    mConfigStateContext.setSelfRebootRequired();
    EXPECT_CALL(mMockConfigProvider, load()).WillOnce(Return(true));
    EXPECT_CALL(mMockIConfigStatusProcessor, onConfigUpdated());
    EXPECT_CALL(mMockConfigStateMachine, getConfigStateContext())
        .WillOnce(ReturnRef(mConfigStateContext));
    EXPECT_CALL(mMockConfigStateMachine, setState(ConfigStateId::ConfiguredSelfReboot));

    mLoadingByPnetVehicleLine.enter();
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
