/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfiguredByFnum.h"
#include "ConfigStateContext.h"
#include "MockConfigStateMachine.h"
#include "MockLdtCommunicationRestartHandler.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::_;
using ::testing::NiceMock;
using ::testing::ReturnRef;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

class ConfiguredByFnumTest : public ::testing::Test {
public:
    ConfiguredByFnumTest()
        : mConfiguredByFnum{mMockConfigStateMachine, mMockLdtCommunicationRestartHandler}
    {
        ON_CALL(mMockConfigStateMachine, getConfigStateContext())
            .WillByDefault(ReturnRef(mConfigStateContext));
    }

    NiceMock<MockConfigStateMachine> mMockConfigStateMachine;
    NiceMock<MockLdtCommunicationRestartHandler> mMockLdtCommunicationRestartHandler;
    ConfigStateContext mConfigStateContext;

    ConfiguredByFnum mConfiguredByFnum;
};

TEST_F(ConfiguredByFnumTest, trigger_all_destructors_for_different_memory_types)
{
    auto configuredByFnum{std::make_unique<ConfiguredByFnum>(mMockConfigStateMachine,
                                                             mMockLdtCommunicationRestartHandler)};
}

TEST_F(ConfiguredByFnumTest, getName_returns_valid_state_name)
{
    ASSERT_TRUE(mConfiguredByFnum.getName() == "ConfiguredByFnum");
}

TEST_F(ConfiguredByFnumTest, enter_must_produce_log_message)
{
    EXPECT_CALL(mMockConfigStateMachine, setState(_)).Times(0);
    mConfiguredByFnum.enter();
}

TEST_F(ConfiguredByFnumTest,
       must_set_LoadingByCyclicData_state_if_incoming_proxy_config_data_is_TYPE13_identifier)
{
    EXPECT_CALL(mMockConfigStateMachine, setState(ConfigStateId::LoadingByCyclicData)).Times(2);

    // proxy config data TYPE1-TYPE3
    mConfiguredByFnum.stateChangeNotification({0x00});

    // other proxy config data TYPE1-TYPE3
    mConfiguredByFnum.stateChangeNotification({0x01, 0x01, 0x01, 0x01});
}

TEST_F(ConfiguredByFnumTest,
       must_set_LoadingByCyclicData_state_if_incoming_proxy_config_data_if_new_TYPE4_identifier)
{
    EXPECT_CALL(mMockConfigStateMachine, setState(ConfigStateId::LoadingByCyclicData)).Times(1);

    mConfigStateContext.setProxyConfigId(ProxyConfigId{{0x02, 0x02, 0x02, 0x01}});

    // valid TYPE4 proxy config data, different from the data in ConfigStateContext
    mConfiguredByFnum.stateChangeNotification({0x02, 0x02, 0x02, 0x02});
}

TEST_F(ConfiguredByFnumTest,
       must_update_ConfigStateContext_if_incoming_proxy_config_data_if_new_TYPE4_identifier)
{
    mConfigStateContext.setProxyConfigId(ProxyConfigId{{0x02, 0x02, 0x02, 0x01}});
    const std::vector<uint8_t> newProxyConfigData{0x02, 0x02, 0x02, 0x02};

    mConfiguredByFnum.stateChangeNotification(newProxyConfigData);

    ASSERT_TRUE(newProxyConfigData == mConfigStateContext.getProxyConfigId().getData());
}

TEST_F(
    ConfiguredByFnumTest,
    must_not_change_ConfigStateMachine_state_if_incoming_proxy_config_data_is_same_TYPE4_identifier)
{
    EXPECT_CALL(mMockConfigStateMachine, setState(_)).Times(0);

    const std::vector<uint8_t> proxyConfigData{0x02, 0x02, 0x02, 0x02};
    mConfigStateContext.setProxyConfigId(ProxyConfigId{proxyConfigData});

    mConfiguredByFnum.stateChangeNotification(proxyConfigData);
}

TEST_F(ConfiguredByFnumTest,
       must_not_change_ConfigStateMachine_state_if_incoming_proxy_config_data_is_invalid)
{
    EXPECT_CALL(mMockConfigStateMachine, setState(_)).Times(0);

    // proxy config data is empty
    mConfiguredByFnum.stateChangeNotification({});

    // incsufficient length as for TYPE4
    mConfiguredByFnum.stateChangeNotification({0x02});
    mConfiguredByFnum.stateChangeNotification({0x02, 0x02});
    mConfiguredByFnum.stateChangeNotification({0x02, 0x02, 0x02});
}

TEST_F(ConfiguredByFnumTest,
       must_restart_ldt_communication_if_corresponding_request_is_stored_in_ConfigStateContext)
{
    EXPECT_CALL(mMockLdtCommunicationRestartHandler, restartCommunicationWithLdt());
    mConfigStateContext.setLdtCommunicationRestartRequired();
    mConfiguredByFnum.enter();
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
