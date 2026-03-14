/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LoadingBySavedFnum.h"
#include "ConfigStateContext.h"
#include "MockConfigPathProviderFactory.h"
#include "MockConfigProvider.h"
#include "MockConfigStateMachine.h"
#include "MockIConfigStatusProcessor.h"
#include "MockFnumConfigPathProvider.h"
#include "MockFnumStorage.h"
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

class LoadingBySavedFnumTest : public ::testing::Test {
public:
    LoadingBySavedFnumTest()
        : mMockFnumConfigPathProvider{std::make_unique<NiceMock<MockFnumConfigPathProvider>>()}
        , mRawFnumValue{0x02, 0x02, 0x02, 0x02}
        , mLoadingBySavedFnum{mMockConfigStateMachine, mMockConfigProvider,
                              mMockConfigPathProviderFactory, mMockFnumStorage,
                              mMockIConfigStatusProcessor}
    {
        ON_CALL(mMockFnumStorage, read()).WillByDefault(Return(mRawFnumValue));

        ON_CALL(mMockConfigPathProviderFactory,
                makeConfigPathProvider(ConfigPathProviderId::ByFnum))
            .WillByDefault(Return(ByMove(std::move(mMockFnumConfigPathProvider))));

        ON_CALL(mMockConfigProvider, getRawConfigProvider())
            .WillByDefault(ReturnRef(mMockIRawConfigProvider));

        ON_CALL(mMockConfigStateMachine, getConfigStateContext())
            .WillByDefault(ReturnRef(mConfigStateContext));

        ON_CALL(mMockConfigProvider, load()).WillByDefault(Return(true));
    }

    NiceMock<MockConfigStateMachine> mMockConfigStateMachine;
    NiceMock<MockFnumStorage> mMockFnumStorage;
    NiceMock<MockConfigProvider> mMockConfigProvider;
    NiceMock<MockConfigPathProviderFactory> mMockConfigPathProviderFactory;
    NiceMock<MockIRawConfigProvider> mMockIRawConfigProvider;
    NiceMock<MockIConfigStatusProcessor> mMockIConfigStatusProcessor;
    std::unique_ptr<NiceMock<MockFnumConfigPathProvider>> mMockFnumConfigPathProvider;

    std::vector<uint8_t> mRawFnumValue;
    ConfigStateContext mConfigStateContext;

    LoadingBySavedFnum mLoadingBySavedFnum;
};

TEST_F(LoadingBySavedFnumTest, trigger_all_destructors_for_different_memory_types)
{
    auto loadingBySavedFnum{
        std::make_unique<LoadingBySavedFnum>(mMockConfigStateMachine, mMockConfigProvider,
                                             mMockConfigPathProviderFactory, mMockFnumStorage,
                                             mMockIConfigStatusProcessor)};
}

TEST_F(LoadingBySavedFnumTest, must_update_ConfigStateContext_if_configs_are_loaded_successfully)
{
    mLoadingBySavedFnum.enter();
    ASSERT_TRUE(mConfigStateContext.getProxyConfigId().getData() == mRawFnumValue);
}

TEST_F(LoadingBySavedFnumTest,
       must_set_ConfiguredSelfReboot_state_if_configs_are_loaded_successfully)
{
    EXPECT_CALL(mMockConfigStateMachine, setState(ConfigStateId::ConfiguredSelfReboot));
    mLoadingBySavedFnum.enter();
}

TEST_F(LoadingBySavedFnumTest, must_set_ConfiguredSelfReboot_state_if_configs_failed_to_load)
{
    EXPECT_CALL(mMockConfigProvider, load()).WillOnce(Return(false));
    EXPECT_CALL(mMockIConfigStatusProcessor, onConfigUpdated());
    EXPECT_CALL(mMockConfigStateMachine, setState(ConfigStateId::ConfiguredSelfReboot));

    mLoadingBySavedFnum.enter();
}

TEST_F(LoadingBySavedFnumTest,
       must_set_LoadingByVehicleModel_state_if_ProxyConfigId_read_from_storage_is_not_TYPE4)
{
    EXPECT_CALL(mMockFnumStorage, read())
        .WillOnce(Return(std::vector<uint8_t>{0x00, 0x45, 0x30, 0x30}));
    EXPECT_CALL(mMockConfigStateMachine, getConfigStateContext());
    EXPECT_CALL(mMockIConfigStatusProcessor, onConfigUpdated()).Times(0);
    EXPECT_CALL(mMockConfigStateMachine, setState(ConfigStateId::LoadingByVehicleModel));

    mLoadingBySavedFnum.enter();
}

TEST_F(LoadingBySavedFnumTest, getName_test)
{
    EXPECT_EQ(mLoadingBySavedFnum.getName(), std::string("LoadingBySavedFnum"));
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
