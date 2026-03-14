/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "apiwrapper.h"
#include "mockextnetdimpl.h"
#include "commands/generic_shell.h"

#include <gtest/gtest.h>
#include <memory>
#include <mockapiwrapper.h>
#include <string>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extnetservice {
namespace test {

TEST(ApiWrapper, ExecIncorrect)
{
    auto api_wrapper = std::make_shared<utils::MockApiWrapper>();
    api_wrapper->setForkResult(-1);
    impl::MockExtNetDImpl impl{api_wrapper};
    GenericShellCommand cmd("", "");
    ASSERT_EQ(-1, impl.execCmd(cmd));
}

}  // namespace test
}  // namespace extnetservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
