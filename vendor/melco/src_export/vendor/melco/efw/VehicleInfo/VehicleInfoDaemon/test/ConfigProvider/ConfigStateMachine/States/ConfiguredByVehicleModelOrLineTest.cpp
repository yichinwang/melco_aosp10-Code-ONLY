/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfiguredByVehicleModelOrLine.h"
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

class ConfiguredByVehicleModelOrLineTest : public ::testing::Test {
public:
    ConfiguredByVehicleModelOrLineTest()
        : mConfiguredByVehicleModelOrLine{mMockConfigStateMachine,
                                          mMockLdtCommunicationRestartHandler}
    {
        ON_CALL(mMockConfigStateMachine, getConfigStateContext())
            .WillByDefault(ReturnRef(mConfigStateContext));
    }

    NiceMock<MockConfigStateMachine> mMockConfigStateMachine;
    NiceMock<MockLdtCommunicationRestartHandler> mMockLdtCommunicationRestartHandler;

    ConfigStateContext mConfigStateContext;
    ConfiguredByVehicleModelOrLine mConfiguredByVehicleModelOrLine;
};

TEST_F(ConfiguredByVehicleModelOrLineTest, trigger_all_destructors_for_different_memory_types)
{
    auto mConfiguredByVehicleModelOrLine{std::make_unique<ConfiguredByVehicleModelOrLine>(
        mMockConfigStateMachine, mMockLdtCommunicationRestartHandler)};
}

TEST_F(ConfiguredByVehicleModelOrLineTest, getName_returns_valid_state_name)
{
    ASSERT_TRUE(mConfiguredByVehicleModelOrLine.getName() == "ConfiguredByVehicleModelOrLine");
}

TEST_F(ConfiguredByVehicleModelOrLineTest, enter_must_produce_log_message)
{
    EXPECT_CALL(mMockConfigStateMachine, setState(_)).Times(0);
    mConfiguredByVehicleModelOrLine.enter();
}

TEST_F(ConfiguredByVehicleModelOrLineTest,
       must_not_change_ConfigStateMachine_state_if_incoming_proxy_config_data_is_TYPE13_identifier)
{
    EXPECT_CALL(mMockConfigStateMachine, setState(_)).Times(0);

    mConfiguredByVehicleModelOrLine.stateChangeNotification({0x00});
    mConfiguredByVehicleModelOrLine.stateChangeNotification({0x01, 0x01, 0x01, 0x01});
}

TEST_F(ConfiguredByVehicleModelOrLineTest,
       must_not_change_ConfigStateMachine_state_if_incoming_proxy_config_data_is_invalid)
{
    EXPECT_CALL(mMockConfigStateMachine, setState(_)).Times(0);

    // proxy config data is empty
    mConfiguredByVehicleModelOrLine.stateChangeNotification({});

    // incsufficient length as for TYPE4
    mConfiguredByVehicleModelOrLine.stateChangeNotification({0x02});
    mConfiguredByVehicleModelOrLine.stateChangeNotification({0x02, 0x02});
    mConfiguredByVehicleModelOrLine.stateChangeNotification({0x02, 0x02, 0x02});
}

TEST_F(ConfiguredByVehicleModelOrLineTest,
       must_set_LoadingByCyclicData_state_if_incoming_proxy_config_data_is_TYPE4_identifier)
{
    EXPECT_CALL(mMockConfigStateMachine, setState(ConfigStateId::LoadingByCyclicData)).Times(2);

    // valid TYPE4 proxy config data
    mConfiguredByVehicleModelOrLine.stateChangeNotification({0x02, 0x02, 0x02, 0x02});

    // valid TYPE4 proxy config data with some other data following by
    mConfiguredByVehicleModelOrLine.stateChangeNotification({0x02, 0x02, 0x02, 0x02, 0x02});
}

TEST_F(ConfiguredByVehicleModelOrLineTest,
       must_update_ConfigStateContext_if_incoming_proxy_config_data_if_TYPE4_identifier)
{
    const std::vector<uint8_t> proxyConfigData{0x02, 0x02, 0x02, 0x02};

    mConfiguredByVehicleModelOrLine.stateChangeNotification(proxyConfigData);

    ASSERT_TRUE(proxyConfigData == mConfigStateContext.getProxyConfigId().getData());
}

TEST_F(ConfiguredByVehicleModelOrLineTest,
       must_restart_ldt_communication_if_corresponding_request_is_stored_in_ConfigStateContext)
{
    EXPECT_CALL(mMockLdtCommunicationRestartHandler, restartCommunicationWithLdt());
    mConfigStateContext.setLdtCommunicationRestartRequired();
    mConfiguredByVehicleModelOrLine.enter();
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
