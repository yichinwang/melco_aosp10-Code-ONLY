/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfiguredDummy.h"

#include "ConfigStateContext.h"
#include "MockConfigStateMachine.h"
#include "MockITimerCtrl.h"
#include "MockLdtCommunicationRestartHandler.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using ::testing::_;
using ::testing::NiceMock;
using ::testing::ReturnRef;
using ::testing::Test;

class ConfiguredDummyTest : public Test {
protected:
    ConfiguredDummyTest()
        : mConfiguredDummy{mConfigStateMachineMock, mLdtCommunicationRestartHandler, mTimerCtrlMock}
    {
        ON_CALL(mConfigStateMachineMock, getConfigStateContext())
            .WillByDefault(ReturnRef(mConfigStateContext));
    }

    ConfigStateContext mConfigStateContext;
    NiceMock<MockConfigStateMachine> mConfigStateMachineMock;
    NiceMock<MockLdtCommunicationRestartHandler> mLdtCommunicationRestartHandler;
    NiceMock<MockITimerCtrl> mTimerCtrlMock;

    ConfiguredDummy mConfiguredDummy;
};

TEST_F(ConfiguredDummyTest, trigger_destructors_for_all_memory_types)
{
    auto configuredDummy{std::make_unique<ConfiguredDummy>(
        mConfigStateMachineMock, mLdtCommunicationRestartHandler, mTimerCtrlMock)};
}

TEST_F(ConfiguredDummyTest, must_return_correct_state_name)
{
    const auto expectedStateName{"ConfiguredDummy"};
    ASSERT_EQ(mConfiguredDummy.getName(), expectedStateName);
}

TEST_F(ConfiguredDummyTest, must_not_switch_state_in_enter_method)
{
    EXPECT_CALL(mConfigStateMachineMock, setState(_)).Times(0);
    mConfiguredDummy.enter();
}

TEST_F(ConfiguredDummyTest, must_call_restartCommunicationWithLdt_if_it_is_required)
{
    mConfigStateContext.setLdtCommunicationRestartRequired();
    EXPECT_CALL(mLdtCommunicationRestartHandler, restartCommunicationWithLdt()).Times(1);
    mConfiguredDummy.enter();
}

TEST_F(ConfiguredDummyTest, must_clear_LdtCommunication_value_in_context)
{
    mConfigStateContext.setLdtCommunicationRestartRequired();
    mConfiguredDummy.enter();
    ASSERT_FALSE(mConfigStateContext.isLdtCommunicationRestartRequired());
}

TEST_F(ConfiguredDummyTest, must_not_restart_ldtCommunication_if_it_is_not_required)
{
    EXPECT_CALL(mLdtCommunicationRestartHandler, restartCommunicationWithLdt()).Times(0);
    mConfiguredDummy.enter();
}

TEST_F(ConfiguredDummyTest, must_switch_to_LoadingByCyclicData_state_if_proxyConfigId_changed)
{
    mConfigStateContext.setProxyConfigId(ProxyConfigId{{0x02, 0x02, 0x02, 0x01}});

    // valid TYPE4 proxy config data, different from the data in ConfigStateContext
    mConfiguredDummy.stateChangeNotification({0x02, 0x02, 0x02, 0x02});
}

TEST_F(ConfiguredDummyTest, must_not_switch_state_if_newConfigId_invalid)
{
    EXPECT_CALL(mConfigStateMachineMock, setState(_)).Times(0);

    // proxy config data is empty
    mConfiguredDummy.stateChangeNotification({});
}

TEST_F(ConfiguredDummyTest, must_not_switch_state_if_ProxyConfigId_has_not_been_changed)
{
    const std::vector<uint8_t> testData{{0x02, 0x02, 0x02, 0x01}};
    const auto proxyConfigId = ProxyConfigId{testData};
    mConfigStateContext.setProxyConfigId(proxyConfigId);

    mConfiguredDummy.stateChangeNotification(testData);
}

TEST_F(ConfiguredDummyTest, onTimeout_success_test)
{
    EXPECT_CALL(mConfigStateMachineMock, setState(ConfigStateId::LoadingBySavedFnum)).Times(1);
    mConfiguredDummy.onTimeout(TimerId::WaitForValidDataFromLdt);
}

TEST_F(ConfiguredDummyTest, onTimeout_fail_test)
{
    EXPECT_CALL(mConfigStateMachineMock, setState(_)).Times(0);
    mConfiguredDummy.onTimeout(TimerId::InvalidId);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
