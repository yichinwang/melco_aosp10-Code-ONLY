/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LoadingByVehicleModel.h"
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

class LoadingByVehicleModelTest : public ::testing::Test {
public:
    LoadingByVehicleModelTest()
        : mLoadingByVehicleModel{mMockConfigStateMachine, mMockConfigMsgLoggerWrapper,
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

    LoadingByVehicleModel mLoadingByVehicleModel;
};

TEST_F(LoadingByVehicleModelTest, trigger_all_destructors_for_different_memory_types)
{
    auto loadingByVehicleModel{std::make_unique<LoadingByVehicleModel>(
        mMockConfigStateMachine, mMockConfigMsgLoggerWrapper, mMockConfigProvider,
        mMockConfigPathProviderFactory, mMockIConfigStatusProcessor)};
}

TEST_F(LoadingByVehicleModelTest, must_return_correct_state_name)
{
    const auto expectedStateName{"LoadingByVehicleModel"};
    ASSERT_EQ(mLoadingByVehicleModel.getName(), expectedStateName);
}

TEST_F(LoadingByVehicleModelTest,
       must_clear_ProxyConfig_value_in_ConfigStateContext_if_loading_of_configs_succeeded)
{
    // set some arbitrary ProxyConfigId into ConfigStateContext
    mConfigStateContext.setProxyConfigId(ProxyConfigId{{0x02, 0x02, 0x02, 0x02}});

    EXPECT_CALL(mMockConfigProvider, load()).WillOnce(Return(true));

    mLoadingByVehicleModel.enter();

    ASSERT_TRUE(mConfigStateContext.getProxyConfigId().getData().empty());
}

TEST_F(LoadingByVehicleModelTest,
       must_set_ConfiguredByVehicleModelOrLine_state_if_loading_of_configs_succeeded)
{
    EXPECT_CALL(mMockConfigProvider, load()).WillOnce(Return(true));
    EXPECT_CALL(mMockConfigStateMachine, setState(ConfigStateId::ConfiguredByVehicleModelOrLine));

    mLoadingByVehicleModel.enter();
}

TEST_F(LoadingByVehicleModelTest, must_set_LoadingByVehicleLine_state_if_loading_of_configs_failed)
{
    EXPECT_CALL(mMockConfigProvider, load()).WillOnce(Return(false));
    EXPECT_CALL(mMockIConfigStatusProcessor, onConfigUpdated());
    EXPECT_CALL(mMockConfigStateMachine, setState(ConfigStateId::LoadingByVehicleLine));

    mLoadingByVehicleModel.enter();
}

TEST_F(LoadingByVehicleModelTest, must_set_logEnabled_to_true_if_config_loaded_successfully)
{
    EXPECT_CALL(mMockConfigProvider, load()).WillOnce(Return(true));
    EXPECT_CALL(mMockConfigMsgLoggerWrapper, setLogEnabled(true));

    mLoadingByVehicleModel.enter();
}

TEST_F(LoadingByVehicleModelTest, must_call_onConfigUpdated_when_new_config_uploaded)
{
    EXPECT_CALL(mMockConfigProvider, load()).WillOnce(Return(true));
    EXPECT_CALL(mMockIConfigStatusProcessor, onConfigUpdated());

    mLoadingByVehicleModel.enter();
}

TEST_F(
    LoadingByVehicleModelTest,
    must_set_LoadingByPnetVehicleLine_state_if_loading_of_configs_success_and_selfreboot_required)
{
    mConfigStateContext.setSelfRebootRequired();
    EXPECT_CALL(mMockConfigProvider, load()).WillOnce(Return(true));
    EXPECT_CALL(mMockConfigStateMachine, getConfigStateContext())
        .WillOnce(ReturnRef(mConfigStateContext));
    EXPECT_CALL(mMockConfigStateMachine, setState(ConfigStateId::ConfiguredSelfReboot));

    mLoadingByVehicleModel.enter();
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
