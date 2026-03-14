/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigStatesFactoryConfig.h"
#include "ConfigStateMachine.h"
#include "ConfigStatesFactory.h"
#include "MockConfigMsgLoggerWrapper.h"
#include "MockConfigPathProviderFactory.h"
#include "MockConfigProvider.h"
#include "MockFnumStorage.h"
#include "MockIConfigStatusProcessor.h"
#include "MockIConfigValiditySetter.h"
#include "MockISelfRebootRequester.h"
#include "MockITimerCtrl.h"
#include "MockLdtCommunicationRestartHandler.h"
#include "mock/mock_IExecutor.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::NiceMock;
using ::testing::ReturnRef;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using com::mitsubishielectric::ahu::common::mock_IExecutor;

class ConfigStatesFactoryConfigTest : public ::testing::Test {
public:
    ConfigStatesFactoryConfigTest()
        : mConfigStateMachine{mConfigStatesFactory, mMockConfigMsgLoggerWrapper, mMockExecutor}
        , mConfigStateFactoryConfig{mConfigStatesFactory,
                                    mMockConfigProvider,
                                    mMockConfigPathProviderFactory,
                                    mMockFnumStorage,
                                    mMockLdtCommunicationRestartHandler,
                                    mMockIConfigStatusProcessor,
                                    mMockConfigMsgLoggerWrapper,
                                    mMockTimerCtrl,
                                    mMockSelfRebootRequester}
    {
        ON_CALL(mMockConfigProvider, getConfigValiditySetter())
            .WillByDefault(ReturnRef(mMockIConfigValiditySetter));
        mConfigStateFactoryConfig.doConfig();
    }

    NiceMock<MockConfigProvider> mMockConfigProvider;
    NiceMock<MockConfigPathProviderFactory> mMockConfigPathProviderFactory;
    NiceMock<MockFnumStorage> mMockFnumStorage;
    NiceMock<MockLdtCommunicationRestartHandler> mMockLdtCommunicationRestartHandler;
    NiceMock<MockIConfigStatusProcessor> mMockIConfigStatusProcessor;
    NiceMock<MockConfigMsgLoggerWrapper> mMockConfigMsgLoggerWrapper;
    NiceMock<mock_IExecutor> mMockExecutor;
    NiceMock<MockITimerCtrl> mMockTimerCtrl;
    NiceMock<MockISelfRebootRequester> mMockSelfRebootRequester;
    NiceMock<MockIConfigValiditySetter> mMockIConfigValiditySetter;

    ConfigStatesFactory mConfigStatesFactory;
    ConfigStateMachine mConfigStateMachine;
    ConfigStatesFactoryConfig mConfigStateFactoryConfig;
};

TEST_F(ConfigStatesFactoryConfigTest, makeConfigState_InitialConfigState_Test)
{
    auto newState{
        mConfigStatesFactory.makeConfigState(mConfigStateMachine, ConfigStateId::InitialState)};
    EXPECT_EQ(newState->getName(), std::string("InitialConfigState"));
}

TEST_F(ConfigStatesFactoryConfigTest, makeConfigState_LoadingDummy_Test)
{
    auto newState{
        mConfigStatesFactory.makeConfigState(mConfigStateMachine, ConfigStateId::LoadingDummy)};
    EXPECT_EQ(newState->getName(), std::string("LoadingDummy"));
}

TEST_F(ConfigStatesFactoryConfigTest, makeConfigState_ConfiguredDummy_Test)
{
    auto newState{
        mConfigStatesFactory.makeConfigState(mConfigStateMachine, ConfigStateId::ConfiguredDummy)};
    EXPECT_EQ(newState->getName(), std::string("ConfiguredDummy"));
}

TEST_F(ConfigStatesFactoryConfigTest, makeConfigState_LoadingBySavedFnum_Test)
{
    auto newState{mConfigStatesFactory.makeConfigState(mConfigStateMachine,
                                                       ConfigStateId::LoadingBySavedFnum)};
    EXPECT_EQ(newState->getName(), std::string("LoadingBySavedFnum"));
}

TEST_F(ConfigStatesFactoryConfigTest, makeConfigState_LoadingByVehicleModel_Test)
{
    auto newState{mConfigStatesFactory.makeConfigState(mConfigStateMachine,
                                                       ConfigStateId::LoadingByVehicleModel)};
    EXPECT_EQ(newState->getName(), std::string("LoadingByVehicleModel"));
}

TEST_F(ConfigStatesFactoryConfigTest, makeConfigState_LoadingByVehicleLine_Test)
{
    auto newState{mConfigStatesFactory.makeConfigState(mConfigStateMachine,
                                                       ConfigStateId::LoadingByVehicleLine)};
    EXPECT_EQ(newState->getName(), std::string("LoadingByVehicleLine"));
}

TEST_F(ConfigStatesFactoryConfigTest, makeConfigState_LoadingByPnetVehicleLine_Test)
{
    auto newState{mConfigStatesFactory.makeConfigState(mConfigStateMachine,
                                                       ConfigStateId::LoadingByPnetVehicleLine)};
    EXPECT_EQ(newState->getName(), std::string("LoadingByPnetVehicleLine"));
}

TEST_F(ConfigStatesFactoryConfigTest, makeConfigState_LoadingByCyclicData_Test)
{
    auto newState{mConfigStatesFactory.makeConfigState(mConfigStateMachine,
                                                       ConfigStateId::LoadingByCyclicData)};
    EXPECT_EQ(newState->getName(), std::string("LoadingByCyclicData"));
}

TEST_F(ConfigStatesFactoryConfigTest, makeConfigState_ConfiguredByFnum_Test)
{
    auto newState{
        mConfigStatesFactory.makeConfigState(mConfigStateMachine, ConfigStateId::ConfiguredByFnum)};
    EXPECT_EQ(newState->getName(), std::string("ConfiguredByFnum"));
}

TEST_F(ConfigStatesFactoryConfigTest, makeConfigState_ConfiguredByVehicleModelOrLine_Test)
{
    auto newState{mConfigStatesFactory.makeConfigState(
        mConfigStateMachine, ConfigStateId::ConfiguredByVehicleModelOrLine)};
    EXPECT_EQ(newState->getName(), std::string("ConfiguredByVehicleModelOrLine"));
}

TEST_F(ConfigStatesFactoryConfigTest, makeConfigState_InvalidConfigState_Test)
{
    auto newState{
        mConfigStatesFactory.makeConfigState(mConfigStateMachine, ConfigStateId::InvalidConfig)};
    EXPECT_EQ(newState->getName(), std::string("InvalidConfigState"));
}

TEST_F(ConfigStatesFactoryConfigTest, makeConfigState_ConfiguredSelfReboot_Test)
{
    auto newState{mConfigStatesFactory.makeConfigState(mConfigStateMachine,
                                                       ConfigStateId::ConfiguredSelfReboot)};
    EXPECT_EQ(newState->getName(), std::string("ConfiguredSelfReboot"));
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
