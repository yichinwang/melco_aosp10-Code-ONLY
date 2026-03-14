/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <array>
#include <gtest/gtest.h>
#include <string>
#include <cstdio>

#include "commands/secretshandler.h"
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

class SecretsHandler : public extnetservice::SecretsHandler
{
public:
    using extnetservice::SecretsHandler::SecretsHandler;
    std::string getFileName(const std::string& connectionName) const override
    {
        return getFilePrefix() + connectionName;
    }

    std::string getFilePrefix() const
    {
        return "secretstest_";
    }

    void removeFile(const std::string& connectionName)
    {
        std::remove(getFileName(connectionName).data());
    }
};

struct SecretsHandlerTest : public ::testing::Test
{
    static void SetUpTestSuite() {
        auto apiWrapperMock = std::make_shared<utils::MockApiWrapper>();
        auto apiWrapper = std::static_pointer_cast<utils::ApiWrapper>(apiWrapperMock);
        Command::setApiWrapper(apiWrapper);
    }
};

TEST_F(SecretsHandlerTest, toString)
{
    SecretsHandler command{"arg"};
    ASSERT_EQ(command.toString(), "Add secrets for arg");
}

TEST_F(SecretsHandlerTest, getFileName)
{
    class SecretsHandler : public extnetservice::SecretsHandler
    {
    public:
        using extnetservice::SecretsHandler::SecretsHandler;
        using extnetservice::SecretsHandler::getFileName;
    };

    SecretsHandler command{""};
    ASSERT_EQ(command.getFileName("con"), "/data/vendor/ppp/chap-secrets-con");
}

TEST_F(SecretsHandlerTest, conditionalWrite)
{
    SecretsHandler command{" con\nuser\nserver\npassword\nipaddr"};
    ASSERT_EQ(command.execute(), 0);
    ASSERT_EQ(command.execute(), 0);
    std::ifstream file{command.getFileName("con")};
    std::stringstream buffer;
    buffer << file.rdbuf();
    ASSERT_EQ(buffer.str(), "\"user\" \"server\" \"password\" \"ipaddr\"\n");
}

TEST_F(SecretsHandlerTest, writeNewSecrets)
{
    SecretsHandler command{" con\nuser\nserver\nNew_pass\nipaddr"};
    ASSERT_EQ(command.execute(), 0);
    std::ifstream file{command.getFileName("con")};
    std::stringstream buffer;
    buffer << file.rdbuf();
    ASSERT_EQ(buffer.str(), "\"user\" \"server\" \"New_pass\" \"ipaddr\"\n");
}

}  // namespace test
}  // namespace extnetservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
