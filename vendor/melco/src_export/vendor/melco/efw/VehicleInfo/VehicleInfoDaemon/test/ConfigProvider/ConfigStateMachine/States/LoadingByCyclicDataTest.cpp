/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LoadingByCyclicData.h"
#include "ConfigStateContext.h"
#include "MockConfigMsgLoggerWrapper.h"
#include "MockConfigPathProviderFactory.h"
#include "MockConfigProvider.h"
#include "MockConfigStateMachine.h"
#include "MockFnumConfigPathProvider.h"
#include "MockFnumStorage.h"
#include "MockIConfigStatusProcessor.h"
#include "MockIRawConfigProvider.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include <memory>

using ::testing::_;
using ::testing::ByMove;
using ::testing::NiceMock;
using ::testing::Return;
using ::testing::ReturnRef;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

class LoadingByCyclicDataTest : public ::testing::Test {
public:
    LoadingByCyclicDataTest()
        : mMockFnumConfigPathProvider{std::make_unique<NiceMock<MockFnumConfigPathProvider>>()}
        , mLoadingByCyclicData{mMockConfigStateMachine, mMockConfigMsgLoggerWrapper,
                               mMockConfigProvider,     mMockConfigPathProviderFactory,
                               mMockFnumStorage,        mMockIConfigStatusProcessor}
    {
        ON_CALL(mMockConfigStateMachine, getConfigStateContext())
            .WillByDefault(ReturnRef(mConfigStateContext));

        ON_CALL(mMockConfigPathProviderFactory,
                makeConfigPathProvider(ConfigPathProviderId::ByFnum))
            .WillByDefault(Return(ByMove(std::move(mMockFnumConfigPathProvider))));

        ON_CALL(mMockConfigProvider, getRawConfigProvider())
            .WillByDefault(ReturnRef(mMockIRawConfigProvider));
    }

    NiceMock<MockConfigStateMachine> mMockConfigStateMachine;
    NiceMock<MockConfigMsgLoggerWrapper> mMockConfigMsgLoggerWrapper;
    NiceMock<MockConfigProvider> mMockConfigProvider;
    NiceMock<MockConfigPathProviderFactory> mMockConfigPathProviderFactory;
    NiceMock<MockFnumStorage> mMockFnumStorage;
    NiceMock<MockIConfigStatusProcessor> mMockIConfigStatusProcessor;
    NiceMock<MockIRawConfigProvider> mMockIRawConfigProvider;

    std::unique_ptr<NiceMock<MockFnumConfigPathProvider>> mMockFnumConfigPathProvider;

    ConfigStateContext mConfigStateContext;

    LoadingByCyclicData mLoadingByCyclicData;
};

TEST_F(LoadingByCyclicDataTest, trigger_all_destructors_for_different_memory_types)
{
    auto loadingByCyclicData{std::make_unique<LoadingByCyclicData>(
        mMockConfigStateMachine, mMockConfigMsgLoggerWrapper, mMockConfigProvider,
        mMockConfigPathProviderFactory, mMockFnumStorage, mMockIConfigStatusProcessor)};
}

TEST_F(LoadingByCyclicDataTest,
       must_save_new_TYPE4_ProxyConfig_value_in_FnumStorage_if_loading_of_configs_succeeded)
{
    std::vector<uint8_t> newProxyConfigId{0x02, 0x02, 0x02, 0x02};
    mConfigStateContext.setProxyConfigId(newProxyConfigId);

    EXPECT_CALL(mMockConfigProvider, load()).WillOnce(Return(true));
    EXPECT_CALL(mMockIConfigStatusProcessor, onConfigUpdated());
    EXPECT_CALL(mMockFnumStorage, write(newProxyConfigId));

    mLoadingByCyclicData.enter();
}

TEST_F(LoadingByCyclicDataTest,
       must_set_state_ConfiguredByFnum_if_loading_of_TYPE4_configs_succeeded)
{
    std::vector<uint8_t> newProxyConfigId{0x02, 0x02, 0x02, 0x02};
    mConfigStateContext.setProxyConfigId(newProxyConfigId);

    EXPECT_CALL(mMockConfigProvider, load()).WillOnce(Return(true));
    EXPECT_CALL(mMockIConfigStatusProcessor, onConfigUpdated());
    EXPECT_CALL(mMockConfigStateMachine, setState(ConfigStateId::ConfiguredByFnum));

    mLoadingByCyclicData.enter();
}

TEST_F(LoadingByCyclicDataTest, must_set_ConfiguredSelfReboot_state_if_loading_of_configs_failed)
{
    std::vector<uint8_t> newProxyConfigId{0x02, 0x02, 0x02, 0x02};
    mConfigStateContext.setProxyConfigId(newProxyConfigId);

    EXPECT_CALL(mMockConfigProvider, load()).WillOnce(Return(false));
    EXPECT_CALL(mMockIConfigStatusProcessor, onConfigUpdated());
    EXPECT_CALL(mMockConfigStateMachine, setState(ConfigStateId::ConfiguredSelfReboot));

    mLoadingByCyclicData.enter();
}

TEST_F(LoadingByCyclicDataTest,
       must_set_LoadingByVehicleModel_state_if_incoming_proxy_config_data_is_TYPE13_identifier)
{
    std::vector<uint8_t> newProxyConfigId{0x01};
    mConfigStateContext.setProxyConfigId(newProxyConfigId);

    EXPECT_CALL(mMockConfigStateMachine, setState(ConfigStateId::LoadingByVehicleModel));

    mLoadingByCyclicData.enter();
}

TEST_F(LoadingByCyclicDataTest,
       must_set_ConfiguredSelfReboot_state_if_IFnumConfigPathProvider_is_null)
{
    std::vector<uint8_t> newProxyConfigId{0x02, 0x02, 0x02, 0x02};
    mConfigStateContext.setProxyConfigId(newProxyConfigId);

    EXPECT_CALL(mMockConfigPathProviderFactory,
                makeConfigPathProvider(ConfigPathProviderId::ByFnum))
        .WillOnce(Return(ByMove(std::unique_ptr<MockFnumConfigPathProvider>(nullptr))));
    EXPECT_CALL(mMockConfigStateMachine, setState(ConfigStateId::ConfiguredSelfReboot));

    mLoadingByCyclicData.enter();
}

TEST_F(LoadingByCyclicDataTest, must_clear_proxyId_in_context_if_IFnumConfigPathProvider_is_null)
{
    std::vector<uint8_t> newProxyConfigId{0x02, 0x02, 0x02, 0x02};
    mConfigStateContext.setProxyConfigId(newProxyConfigId);

    mLoadingByCyclicData.enter();

    ASSERT_TRUE(mConfigStateContext.getProxyConfigId().getData().empty());
}

TEST_F(LoadingByCyclicDataTest, must_set_LogEnabled_value_to_true_if_newProxyConfig_is_type4)
{
    std::vector<uint8_t> newProxyConfigId{0x02, 0x02, 0x02, 0x02};
    mConfigStateContext.setProxyConfigId(newProxyConfigId);

    EXPECT_CALL(mMockConfigProvider, load()).WillOnce(Return(true));
    EXPECT_CALL(mMockIConfigStatusProcessor, onConfigUpdated());
    EXPECT_CALL(mMockConfigMsgLoggerWrapper, setLogEnabled(true));

    mLoadingByCyclicData.enter();
}

TEST_F(LoadingByCyclicDataTest, must_set_LogEnabled_value_to_false_if_config_loading_failed)
{
    std::vector<uint8_t> newProxyConfigId{0x02, 0x02, 0x02, 0x02};
    mConfigStateContext.setProxyConfigId(newProxyConfigId);

    EXPECT_CALL(mMockConfigPathProviderFactory,
                makeConfigPathProvider(ConfigPathProviderId::ByFnum))
        .WillOnce(Return(ByMove(std::unique_ptr<MockFnumConfigPathProvider>(nullptr))));

    EXPECT_CALL(mMockConfigMsgLoggerWrapper, setLogEnabled(false));

    mLoadingByCyclicData.enter();
}

TEST_F(LoadingByCyclicDataTest, must_call_onConfigUpdated_if_new_config_uploaded)
{
    std::vector<uint8_t> newProxyConfigId{0x02, 0x02, 0x02, 0x02};
    mConfigStateContext.setProxyConfigId(newProxyConfigId);

    EXPECT_CALL(mMockConfigProvider, load()).WillOnce(Return(true));
    EXPECT_CALL(mMockIConfigStatusProcessor, onConfigUpdated());

    mLoadingByCyclicData.enter();
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
