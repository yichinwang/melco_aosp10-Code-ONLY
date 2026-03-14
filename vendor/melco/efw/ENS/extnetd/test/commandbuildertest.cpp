/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <array>
#include <gtest/gtest.h>
#include <string>

#include "commandbuilder.h"
#include "constant.h"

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

TEST(CommandBuilder, commandIsEmpty)
{
    CommandBuilder builder{""};
    auto cmd = builder.prepareCommand();
    ASSERT_TRUE(cmd == nullptr);
}

TEST(CommandBuilder, commandNotValid)
{
    std::string raw{"Not valid command"};
    CommandBuilder builder{raw};
    auto cmd = builder.prepareCommand();
    ASSERT_TRUE(cmd == nullptr);
}

TEST(CommandBuilder, makeCommandShell)
{
    std::string rawIp{"0 0 route add 172.10.1.0/24 dev eth0 via 10.0.0.100"};
    CommandBuilder builderIp{rawIp};
    auto cmd = builderIp.prepareCommand();
    ASSERT_FALSE(cmd == nullptr);
}

TEST(CommandBuilder, makeDefaultIPv4RouteCommand)
{
    std::string rawIp{"0 0 route add default dev eth0 via 10.0.0.100"};
    CommandBuilder builderIp{rawIp};
    auto cmd = builderIp.prepareCommand();
    ASSERT_FALSE(cmd == nullptr);
}

TEST(CommandBuilder, makeIPv6RouteCommand)
{
    std::string rawIp{"0 0 -6 route add 2001:db8::1234:5678/64 dev eth0"};
    CommandBuilder builderIp{rawIp};
    auto cmd = builderIp.prepareCommand();
    ASSERT_FALSE(cmd == nullptr);
}

TEST(CommandBuilder, makeDefaultIPv6RouteCommand)
{
    std::string rawIp{"0 0 -6 route add default via 2001:db8::1234:1"};
    CommandBuilder builderIp{rawIp};
    auto cmd = builderIp.prepareCommand();
    ASSERT_FALSE(cmd == nullptr);
}

TEST(CommandBuilder, makeInvalidIPv6RouteCommand)
{
    std::string rawIp{"0 0 route add 2001:db8::1234:5678/64 dev eth0"};
    CommandBuilder builderIp{rawIp};
    auto cmd = builderIp.prepareCommand();
    ASSERT_TRUE(cmd == nullptr);
}

TEST(CommandBuilder, makeCommandPpp)
{
    std::string raw{
R"(0 2 /dev/ttyACM1 chapsecrets /data/vendor/ppp/chap-secrets-ttyACM0 name localhost file /vendor/hac/options.txt connect "/vendor/bin/chat -f /path/to/chat < /dev/ttyACM0 > /dev/ttyACM0" &)"
    };
    CommandBuilder builder{raw};
    auto cmd = builder.prepareCommand();
    ASSERT_FALSE(cmd == nullptr);
}

TEST(CommandBuilder, makeCommandIoctl)
{
    std::string raw{"0 4 /dev/ttyACM1 21525"};
    CommandBuilder builder{raw};
    auto cmd = builder.prepareCommand();
    ASSERT_FALSE(cmd == nullptr);
}

TEST(CommandBuilder, validateCommandExecIdOutOfRange)
{
    std::string raw{"0 100 xyz"};
    CommandBuilder builder{raw};
    auto cmd = builder.prepareCommand();
    ASSERT_TRUE(cmd == nullptr);
}

TEST(CommandBuilder, validateCommandWhitespaceAbsent)
{
    std::string raw{"100xyz"};
    CommandBuilder builder{raw};
    auto cmd = builder.prepareCommand();
    ASSERT_TRUE(cmd == nullptr);
}

TEST(CommandBuilder, makeCommandChapSecrets)
{
    std::string raw{"0 5 ttyACM1\n * * * *"};
    CommandBuilder builder{raw};
    auto cmd = builder.prepareCommand();
    ASSERT_FALSE(cmd == nullptr);
}

TEST(CommandBuilder, makeAddArpEntryCommand)
{
    std::string rawIp{"0 0 neigh replace 1.2.3.4 lladdr ec:fa:03:00:cb:11 dev usb0 nud permanent"};
    CommandBuilder builderIp{rawIp};
    auto cmd = builderIp.prepareCommand();
    ASSERT_FALSE(cmd == nullptr);
}

TEST(CommandBuilder, makeRemoveArpEntryCommand)
{
    std::string rawIp{"0 0 neigh del 1.2.3.4 lladdr ec:fa:03:00:cb:11 dev usb0 nud permanent"};
    CommandBuilder builderIp{rawIp};
    auto cmd = builderIp.prepareCommand();
    ASSERT_FALSE(cmd == nullptr);
}

}  // namespace test
}  // namespace extnetservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
