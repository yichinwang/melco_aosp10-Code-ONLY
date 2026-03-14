/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <array>
#include <gtest/gtest.h>
#include <fstream>
#include <string>

#include "commands/ppp.h"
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

using ::testing::Return;
using ::testing::Pointee;
using ::testing::SetArgPointee;
using ::testing::StrEq;
using ::testing::Eq;
using ::testing::DoAll;
using ::testing::_;

using namespace constant;

class PppCommand : public ::testing::Test {
private:
    std::shared_ptr<utils::MockApiWrapper> apiWrapperMock_;
public:
    void SetUp() override
    {
        apiWrapperMock_ = std::make_shared<utils::MockApiWrapper>();
        auto apiWrapper = std::static_pointer_cast<utils::ApiWrapper>(apiWrapperMock_);
        Command::setApiWrapper(apiWrapper);
    }

    void TearDown() override
    {
        apiWrapperMock_ = nullptr;
    }

    auto& getWrapperMock() {
        return *apiWrapperMock_;
    }
};

TEST_F(PppCommand, tokenizePppCmd)
{
    extnetservice::PppCommand command(" /dev/ttyACM1 file /data/vendor/ppp/options.txt"
                       " connect \"/vendor/odm/bin/chat -f /data/vendor/ppp/chat.txt"
                       " < /dev/ttyACM0 > /dev/ttyACM0\" &");
    std::string expected{"/vendor/odm/bin/pppd /dev/ttyACM1 file /data/vendor/ppp/options.txt "
                         "connect /vendor/odm/bin/chat -f /data/vendor/ppp/chat.txt"
                         " < /dev/ttyACM0 > /dev/ttyACM0"};
    command.execute();

    auto executedCommands = getWrapperMock().getCommands();

    ASSERT_EQ(1, executedCommands.size());
    ASSERT_EQ(expected, executedCommands.front());
}

TEST_F(PppCommand, chapUsername)
{
    extnetservice::PppCommand command(" /dev/ttyACM1 file /data/vendor/ppp/options.txt"
                       " chapsecrets chap-secrets-ttyACM0"
                       " connect \"/vendor/odm/bin/chat -f /data/vendor/ppp/chat.txt"
                       " < /dev/ttyACM0 > /dev/ttyACM0\" &");
    std::string expected{"/vendor/odm/bin/pppd /dev/ttyACM1 file /data/vendor/ppp/options.txt"
                         " name testname chapsecrets chap-secrets-ttyACM0"
                         " connect /vendor/odm/bin/chat -f /data/vendor/ppp/chat.txt"
                         " < /dev/ttyACM0 > /dev/ttyACM0"};


    std::ofstream file{"chap-secrets-ttyACM0"};
    std::string content = "testname server passwd \"*\"";
    file << content << std::endl;

    command.execute();
    auto executedCommands = getWrapperMock().getCommands();

    ASSERT_EQ(1, executedCommands.size());
    ASSERT_EQ(expected, executedCommands.front());
    file.close();
}

TEST_F(PppCommand, chapUsernameEmpty)
{
    extnetservice::PppCommand command(" /dev/ttyACM1 file /data/vendor/ppp/options.txt"
                       " chapsecrets chap-secrets-ttyACM0"
                       " connect \"/vendor/odm/bin/chat -f /data/vendor/ppp/chat.txt"
                       " < /dev/ttyACM0 > /dev/ttyACM0\" &");
    std::string expected{"/vendor/odm/bin/pppd /dev/ttyACM1 file /data/vendor/ppp/options.txt"
                         " chapsecrets chap-secrets-ttyACM0"
                         " connect /vendor/odm/bin/chat -f /data/vendor/ppp/chat.txt"
                         " < /dev/ttyACM0 > /dev/ttyACM0"};


    std::ofstream file{"chap-secrets-ttyACM0"};
    std::string content = "";
    file << content << std::endl;

    command.execute();
    auto executedCommands = getWrapperMock().getCommands();

    ASSERT_EQ(1, executedCommands.size());
    ASSERT_EQ(expected, executedCommands.front());
    file.close();
}


}  // namespace test
}  // namespace extnetservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
