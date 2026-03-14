/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CommandListener.h"
#include "CpuCommand.h"
#include "EventHandlers/EventNames.h"
#include "Log.h"
#include "TestFlags.h"
#include "gtest/gtest.h"
#include <functional>
#include <map>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace diagdaemon {

using CpuCommand = ::com::mitsubishielectric::ahu::common::CpuCommand;

namespace flags = com::mitsubishielectric::ahu::testflags;

const CpuCommand randomComand = {0xFF, 0xFF};
const std::vector<uint8_t> data{10, 20, 30};
const std::vector<uint8_t> data_invalid{10};
const int randomErrorCode = 0;

bool commandListenerFlag = true;

void clean_flags()
{
    flags::set_command_listener_callback_flag(false);
    flags::set_command_listener_testflag(false);
}

TEST(CommandListenerTest, MRL_3570_UT_001)
{
    CommandListener listener;
    listener.onError(randomComand, randomErrorCode);
    EXPECT_TRUE(flags::get_command_listener_testflag());
}

void dataTest(const std::vector<uint8_t> input)
{
    flags::set_command_listener_callback_flag(true);
    flags::set_command_listener_testflag(input.size() == data.size());
    if (!flags::get_command_listener_testflag())
        return;
    for (int i = 0; i < input.size(); i++) {
        flags::set_command_listener_testflag(input[i] == data[i]);
        if (!flags::get_command_listener_testflag())
            return;
    }
}

TEST(CommandListenerTest, MRL_3570_UT_002)
{
    std::map<std::string, std::function<void(const std::vector<uint8_t>&)>> map;
    map.insert(std::pair<std::string, std::function<void(const std::vector<uint8_t>&)>>(
        VCpuClearStatusName, dataTest));
    map.insert(std::pair<std::string, std::function<void(const std::vector<uint8_t>&)>>(
        VCpuSetGeneralEnableName, dataTest));

    CommandListener listener(map);
    clean_flags();
    listener.onReceiveCommand(randomComand, data);
    EXPECT_FALSE(flags::get_command_listener_callback_flag());
    EXPECT_TRUE(flags::get_command_listener_testflag());

    clean_flags();
    listener.onReceiveCommand(CommandListener::COMMAND_DTC_CLEAR_NOTIFICATION, data);
    EXPECT_TRUE(flags::get_command_listener_callback_flag());
    EXPECT_TRUE(flags::get_command_listener_testflag());

    clean_flags();
    listener.onReceiveCommand(CommandListener::COMMAND_DTC_GENERAL_ENABLE, data);
    EXPECT_TRUE(flags::get_command_listener_callback_flag());
    EXPECT_TRUE(flags::get_command_listener_testflag());

    clean_flags();
    listener.onReceiveCommand(CommandListener::COMMAND_SHUTDOWN, data_invalid);
    EXPECT_TRUE(flags::get_command_listener_callback_flag());
    EXPECT_FALSE(flags::get_command_listener_testflag());

    clean_flags();
    listener.onReceiveCommand(randomComand, data_invalid);
    EXPECT_FALSE(flags::get_command_listener_callback_flag());
    EXPECT_TRUE(flags::get_command_listener_testflag());
}

TEST(CommandListenerTest, MRL_3570_UT_003)
{
    // just coverage
    CommandListener* pListener = new CommandListener();
    delete pListener;
}

}  // namespace diagdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
