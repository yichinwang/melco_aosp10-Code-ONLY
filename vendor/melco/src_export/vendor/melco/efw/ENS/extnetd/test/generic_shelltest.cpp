/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <array>
#include <gtest/gtest.h>
#include <string>

#include "commands/generic_shell.h"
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

TEST(GenericShellCommandTest, executeEmpty)
{
    GenericShellCommand command{"", ""};
    ASSERT_EQ(command.execute(), -1);
}

// Disabled for a time being since design was changed.
TEST(GenericShellCommandTest, DISABLED_executeCorrect)
{
    auto apiWrapperMock = std::make_shared<utils::MockApiWrapper>();
    auto apiWrapper = std::static_pointer_cast<utils::ApiWrapper>(apiWrapperMock);
    Command::setApiWrapper(apiWrapper);

    GenericShellCommand command{"tool", "args"};
    ASSERT_EQ(command.execute(), 0);

    apiWrapperMock->setForkResult(1000);
    ASSERT_EQ(command.execute(), 0);
}

TEST(GenericShellCommandTest, executeError)
{
    auto apiWrapperMock = std::make_shared<utils::MockApiWrapper>();
    auto apiWrapper = std::static_pointer_cast<utils::ApiWrapper>(apiWrapperMock);
    Command::setApiWrapper(apiWrapper);

    apiWrapperMock->setExecResult(-1);

    GenericShellCommand command{"tool", "args"};
    ASSERT_EQ(command.execute(), -1);
}

TEST(GenericShellCommandTest, forkError)
{
    auto apiWrapperMock = std::make_shared<utils::MockApiWrapper>();
    auto apiWrapper = std::static_pointer_cast<utils::ApiWrapper>(apiWrapperMock);
    Command::setApiWrapper(apiWrapper);

    apiWrapperMock->setForkResult(-1);

    GenericShellCommand command{"tool", "args"};
    ASSERT_EQ(command.execute(), -1);
}

}  // namespace test
}  // namespace extnetservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
