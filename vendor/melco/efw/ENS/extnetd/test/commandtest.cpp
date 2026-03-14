/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <array>
#include <gtest/gtest.h>
#include <string>

#include "commands/command_base.h"
#include "constant.h"
#include "mockapiwrapper.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extnetservice {
namespace test {

using std::array;
using std::stoul;
using std::string;
using std::pair;
using namespace constant;

struct CommandImpl : public Command {
    using Command::Command;
    int execute() const noexcept override;
};

struct CommandTest : public ::testing::Test
{
    static void SetUpTestSuite() {
        auto apiWrapperMock = std::make_shared<utils::MockApiWrapper>();
        auto apiWrapper = std::static_pointer_cast<utils::ApiWrapper>(apiWrapperMock);
        Command::setApiWrapper(apiWrapper);
    }
};

TEST_F(CommandTest, toString)
{
    CommandImpl command{"args"};
    ASSERT_EQ(command.toString(), "args");
}

TEST_F(CommandTest, tokenizeNotEmpty)
{
    std::string command = "iptables -A OUTPUT -o eth0 -j DROP";
    char* next = const_cast<char*>(command.c_str());
    char* token = nullptr;
    size_t index{0};
    auto argv = Command::tokenize(command, " ");
    char* save = nullptr;
    ASSERT_FALSE(argv.empty());
    token = strtok_r(next, " ", &save);
    while (token != nullptr) {
        ASSERT_TRUE(argv[index++] == token);
        token = strtok_r(nullptr, " ", &save);
    }
    ASSERT_EQ(7, argv.size());
}

TEST_F(CommandTest, tokenizeEmpty)
{
    auto tokens = Command::tokenize("", " ");
    ASSERT_TRUE(tokens.empty());
}

TEST_F(CommandTest, tokenizeMaxCmdLenExceed)
{
    std::string cmd(MAX_CMD_LEN + 1, ' ');
    auto tokens = Command::tokenize(cmd, " ");
    ASSERT_TRUE(tokens.empty());
}

TEST_F(CommandTest, tokenizeMaxCmdArgsExceed)
{
    std::string cmd((MAX_CMD_ARGS * 2) + 2, ' ');
    for (size_t i{}; i < cmd.size(); i += 2) {
        cmd[i] = 'x';
    }
    auto tokens = Command::tokenize(cmd, " ");
    ASSERT_TRUE(tokens.empty());
}

TEST(Command, setGetApiWrapper) {
    auto apiWrapperMock = std::make_shared<utils::MockApiWrapper>();
    apiWrapperMock->setForkResult(42);
    auto apiWrapper = std::static_pointer_cast<utils::ApiWrapper>(apiWrapperMock);
    Command::setApiWrapper(apiWrapper);
    ASSERT_EQ(Command::getApiWrapper().forkWrap(), 42);
}

int CommandImpl::execute() const noexcept
{
    return 0;
}


}  // namespace test
}  // namespace extnetservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
