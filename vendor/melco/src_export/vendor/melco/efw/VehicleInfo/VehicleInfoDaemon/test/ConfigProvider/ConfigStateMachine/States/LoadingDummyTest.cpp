/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LoadingDummy.h"

#include "ConfigStateContext.h"
#include "MockConfigProvider.h"
#include "MockConfigStateMachine.h"
#include "MockIConfigStatusProcessor.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using ::testing::NiceMock;
using ::testing::ReturnRef;
using ::testing::Test;

class LoadingDummyTest : public Test {
protected:
    LoadingDummyTest()
        : mLoadingDummy{mConfigStateMachineMock, mConfigProviderMock, mMockIConfigStatusProcessor}
    {
        ON_CALL(mConfigStateMachineMock, getConfigStateContext())
            .WillByDefault(ReturnRef(mConfigStateContext));
    }

    ConfigStateContext mConfigStateContext;
    NiceMock<MockConfigProvider> mConfigProviderMock;
    NiceMock<MockConfigStateMachine> mConfigStateMachineMock;
    NiceMock<MockIConfigStatusProcessor> mMockIConfigStatusProcessor;
    LoadingDummy mLoadingDummy;
};

TEST_F(LoadingDummyTest, trigger_destructors_for_all_memory_types)
{
    auto loadingDummy{std::make_unique<LoadingDummy>(mConfigStateMachineMock, mConfigProviderMock,
                                                     mMockIConfigStatusProcessor)};
}

TEST_F(LoadingDummyTest, must_return_correct_state_name)
{
    const auto expectedStateName{"LoadingDummy"};
    ASSERT_EQ(mLoadingDummy.getName(), expectedStateName);
}

TEST_F(LoadingDummyTest, must_call_loadDummy_in_enter_method)
{
    EXPECT_CALL(mConfigProviderMock, loadDummy()).Times(1);
    EXPECT_CALL(mMockIConfigStatusProcessor, onConfigUpdated());
    mLoadingDummy.enter();
}

TEST_F(LoadingDummyTest, must_set_ldtRestartRequired_value_in_enter_method)
{
    EXPECT_CALL(mMockIConfigStatusProcessor, onConfigUpdated());
    mConfigStateContext.clearLdtCommunicationRestartRequest();
    mLoadingDummy.enter();
    ASSERT_TRUE(mConfigStateContext.isLdtCommunicationRestartRequired());
}

TEST_F(LoadingDummyTest, must_set_ConfiguredDummy_state_in_enter_method)
{
    EXPECT_CALL(mConfigStateMachineMock, setState(ConfigStateId::ConfiguredDummy)).Times(1);
    EXPECT_CALL(mMockIConfigStatusProcessor, onConfigUpdated());
    mLoadingDummy.enter();
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
