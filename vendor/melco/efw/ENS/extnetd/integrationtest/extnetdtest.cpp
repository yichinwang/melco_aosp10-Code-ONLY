/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "extnetd.h"
#include "commandbuilder.h"
#include "mockapiwrapper.h"
#include "mockextnetd.h"
#include "mockextnetdimpl.h"
#include <gmock/gmock.h>
#include <gtest/gtest.h>
#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extnetservice {
namespace test {

using ::testing::_;
using ::testing::Return;
using ::testing::StrEq;

class ExtnetdIntegrationTest : public ::testing::Test {
protected:
  std::shared_ptr<utils::MockApiWrapper> api_wrapper;
  std::unique_ptr<impl::MockExtNetDImpl> impl;
  impl::MockExtNetDImpl *impl_raw;
  impl::MockExtNetD netd;

  ExtnetdIntegrationTest()
      : api_wrapper{std::make_shared<utils::MockApiWrapper>()},
        impl{std::make_unique<impl::MockExtNetDImpl>(api_wrapper)},
        impl_raw{impl.get()}, netd(std::move(impl)) {}

  std::vector<std::string> &run(const std::string &data) {
    CommandBuilder builder(std::string(data.cbegin(), data.cend()));
    Command::Ptr command = builder.prepareCommand();
    impl_raw->execCmd(*command);
    return api_wrapper->getCommands();
  }
};

TEST_F(ExtnetdIntegrationTest, addIpRule) {
  std::string data = "0 0 rule add oif wlan0 to 192.168.3.3 table main";

  auto &commands = run(data);

  ASSERT_EQ(1, commands.size());
  EXPECT_STREQ(
      "/vendor/odm/bin/ip rule add oif wlan0 to 192.168.3.3 table main",
      commands[0].c_str());
}

TEST_F(ExtnetdIntegrationTest, removeIpRule) {
  std::string data = "0 0 rule delete oif wlan0 to 192.168.100.100 table main";

  auto &commands = run(data);

  ASSERT_EQ(1, commands.size());
  EXPECT_STREQ(
      "/vendor/odm/bin/ip rule delete oif wlan0 to 192.168.100.100 table main",
      commands[0].c_str());
}

TEST_F(ExtnetdIntegrationTest, addIpRoute) {
  std::string data = "0 0 route add table main 192.168.100.100 dev eth0";

  auto &commands = run(data);

  ASSERT_EQ(1, commands.size());
  EXPECT_STREQ(
      "/vendor/odm/bin/ip route add table main 192.168.100.100 dev eth0",
      commands[0].c_str());
}

TEST_F(ExtnetdIntegrationTest, removeIpRoute) {
  std::string data = "0 0 route delete table main 192.168.100.100 dev eth0";

  auto &commands = run(data);

  ASSERT_EQ(1, commands.size());
  EXPECT_STREQ(
      "/vendor/odm/bin/ip route delete table main 192.168.100.100 dev eth0",
      commands[0].c_str());
}

TEST_F(ExtnetdIntegrationTest, addLink) {
  std::string data = "0 0 link add link eth0 name eth0.5 type vlan id 5";

  auto &commands = run(data);

  ASSERT_EQ(1, commands.size());
  EXPECT_STREQ(
      "/vendor/odm/bin/ip link add link eth0 name eth0.5 type vlan id 5",
      commands[0].c_str());
}

TEST_F(ExtnetdIntegrationTest, removeLink) {
  std::string data = "0 0 link add link eth0 name eth0.5 type vlan id 5";

  auto &commands = run(data);

  ASSERT_EQ(1, commands.size());
  EXPECT_STREQ(
      "/vendor/odm/bin/ip link add link eth0 name eth0.5 type vlan id 5",
      commands[0].c_str());
}

TEST_F(ExtnetdIntegrationTest, enableLink) {
  std::string data = "0 0 link set dev eth0.5 up";

  auto &commands = run(data);

  ASSERT_EQ(1, commands.size());
  EXPECT_STREQ("/vendor/odm/bin/ip link set dev eth0.5 up",
               commands[0].c_str());
}

TEST_F(ExtnetdIntegrationTest, disableLink) {
  std::string data = "0 0 link delete eth0.5";

  auto &commands = run(data);

  ASSERT_EQ(1, commands.size());
  EXPECT_STREQ("/vendor/odm/bin/ip link delete eth0.5", commands[0].c_str());
}

TEST_F(ExtnetdIntegrationTest, changeMacAddress) {
  std::string data = "0 0 link set dev eth1 address 80:e8:52:a3:57:3";

  auto &commands = run(data);

  ASSERT_EQ(1, commands.size());
  EXPECT_STREQ("/vendor/odm/bin/ip link set dev eth1 address 80:e8:52:a3:57:3",
               commands[0].c_str());
}

TEST_F(ExtnetdIntegrationTest, changeMtu) {
  std::string data = "0 0 link set dev eth1 mtu 1380";

  auto &commands = run(data);

  ASSERT_EQ(1, commands.size());
  EXPECT_STREQ("/vendor/odm/bin/ip link set dev eth1 mtu 1380",
               commands[0].c_str());
}

TEST_F(ExtnetdIntegrationTest, addFilter) {
  std::string data = "0 1 -t filter -A OUTPUT -o eth0 -j ACCEPT";

  auto &commands = run(data);

  ASSERT_EQ(1, commands.size());
  EXPECT_STREQ("/system/bin/iptables-wrapper-1.0 -w -t filter -A OUTPUT -o "
               "eth0 -j ACCEPT",
               commands[0].c_str());
}

TEST_F(ExtnetdIntegrationTest, removeFilter) {
  std::string data = "0 1 -t filter -D OUTPUT -o eth0 -j ACCEPT";

  auto &commands = run(data);

  ASSERT_EQ(1, commands.size());
  EXPECT_STREQ("/system/bin/iptables-wrapper-1.0 -w -t filter -D OUTPUT -o "
               "eth0 -j ACCEPT",
               commands[0].c_str());
}

TEST_F(ExtnetdIntegrationTest, pppCommand) {
  std::string data =
      R"(0 2 /dev/ttyACM1 chapsecrets /data/vendor/ppp/chap-secrets-ttyACM0 name localhost file /vendor/hac/options.txt connect "/vendor/bin/chat -f /path/to/chat < /dev/ttyACM0 > /dev/ttyACM0" &)";

  auto &commands = run(data);

  ASSERT_EQ(1, commands.size());
  EXPECT_STREQ("/vendor/odm/bin/pppd /dev/ttyACM1 chapsecrets "
               "/data/vendor/ppp/chap-secrets-ttyACM0 name localhost file "
               "/vendor/hac/options.txt connect /vendor/bin/chat -f "
               "/path/to/chat < /dev/ttyACM0 > /dev/ttyACM0",
               commands[0].c_str());
}

TEST_F(ExtnetdIntegrationTest, setModemControlFlags) {
  std::string data = "0 4 /dev/ttyACM0 21526 256";
  int fdVal = 1;

  EXPECT_CALL(*api_wrapper, openWrapImpl(StrEq("/dev/ttyACM0")))
      .WillOnce(Return(fdVal));

  EXPECT_CALL(*api_wrapper, ioctlWrapImpl(fdVal, 21526, _)).WillOnce(Return(0));

  EXPECT_CALL(*api_wrapper, closeWrapImpl(fdVal)).WillOnce(Return(0));

  run(data);
}

TEST_F(ExtnetdIntegrationTest, getModemControlFlags) {
  std::string data = "0 4 /dev/ttyACM0 21525";
  int fdVal = 1;

  EXPECT_CALL(*api_wrapper, openWrapImpl(StrEq("/dev/ttyACM0")))
      .WillOnce(Return(fdVal));

  EXPECT_CALL(*api_wrapper, ioctlWrapImpl(fdVal, 21525, _)).WillOnce(Return(0));

  EXPECT_CALL(*api_wrapper, closeWrapImpl(fdVal)).WillOnce(Return(0));

  run(data);
}

} // namespace test
} // namespace extnetservice
} // namespace ahu
} // namespace mitsubishielectric
} // namespace com
