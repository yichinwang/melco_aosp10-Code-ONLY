/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "extnetdimpl.h"
#include "apiwrapper.h"
#include "commands/generic_shell.h"
#include "commands/ioctl.h"
#include "commands/ppp.h"
#include "mockapiwrapper.h"
#include "mockextnetdimpl.h"

#include "memallocrestriction.h"
#include <gmock/gmock.h>
#include <gtest/gtest.h>
#include <mock/mock_Socket.h>

#include <memory>
#include <string>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace common {

class StubSocket : public common::Socket {
public:
    StubSocket(size_t size) { buf.resize(size, 'e'); }
    std::vector<uint8_t> readAll() const override { return buf; }

    int write(const std::vector<uint8_t>&) override { return 0; }
    std::vector<uint8_t> buf;
};

}  // namespace common
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extnetservice {
namespace test {

using ::testing::_;
using ::testing::DoAll;
using ::testing::Eq;
using ::testing::Pointee;
using ::testing::Return;
using ::testing::SetArgPointee;
using ::testing::StrEq;
using namespace constant;

TEST(ExtNetDImpl, ExecCorrectGenericShellCommand)
{
    auto apiWrapper{std::make_shared<utils::MockApiWrapper>()};
    impl::MockExtNetDImpl impl(apiWrapper);

    GenericShellCommand command("/system/bin/iptables", "-A OUTPUT -o eth0 -j DROP");
    impl.execCmd(command);

    auto executedCommands = apiWrapper->getCommands();

    ASSERT_EQ(1, int(executedCommands.size()));
    ASSERT_EQ(command.toString(), executedCommands.front());
}

TEST(ExtNetDImpl, ExecEmptyCommand)
{
    auto apiWrapper{std::make_shared<utils::MockApiWrapper>()};
    impl::MockExtNetDImpl impl(apiWrapper);

    GenericShellCommand command("", "");
    ASSERT_EQ(-1, impl.execCmd(command));

    auto executedCommands = apiWrapper->getCommands();

    ASSERT_EQ(0, executedCommands.size());
}

TEST(ExtNetDImpl, ExecTwoCommands)
{
    auto apiWrapper{std::make_shared<utils::MockApiWrapper>()};
    impl::MockExtNetDImpl impl(apiWrapper);

    GenericShellCommand command1("/system/bin/iptables", "-A OUTPUT -o eth0 -j DROP");
    GenericShellCommand command2("system/bin/ip6tables", "-A OUTPUT -o eth0 -j DROP");
    impl.execCmd(command1);
    impl.execCmd(command2);

    auto executedCommands = apiWrapper->getCommands();

    ASSERT_EQ(2, executedCommands.size());
    ASSERT_EQ(command1.toString(), executedCommands.front());
    ASSERT_EQ(command2.toString(), executedCommands.back());
}

TEST(ExtNetDImpl, dummyStart)
{
    impl::MockExtNetDImpl impl(std::make_shared<utils::MockApiWrapper>());
    impl.start();
}

TEST(ExtNetDImpl, dummyStop)
{
    impl::MockExtNetDImpl impl(std::make_shared<utils::MockApiWrapper>());
    impl.stop();
}

TEST(ExtNetDImpl, onReadyRead)
{
    auto apiWrapper{std::make_shared<utils::MockApiWrapper>()};
    impl::MockExtNetDImpl impl(apiWrapper);
    auto socket{std::make_shared<common::mock_Socket>()};
    std::string command{"0 0 link set dev eth0 up"};
    std::string response{constant::EXEC_OK};
    EXPECT_CALL(*socket, readAll())
        .Times(1)
        .WillOnce(Return(std::vector<uint8_t>(command.cbegin(), command.cend())));
    EXPECT_CALL(*socket, write(std::vector<uint8_t>(response.cbegin(), response.cend()))).Times(1);
    impl.onReadyRead(socket);
}

TEST(ExtNetDImpl, onReadyReadFail)
{
    auto apiWrapper{std::make_shared<utils::MockApiWrapper>()};
    apiWrapper->setForkResult(-1);
    impl::MockExtNetDImpl impl(apiWrapper);
    auto socket{std::make_shared<common::mock_Socket>()};
    std::string command{"0 echo Hello World!"};
    std::string response{constant::EXEC_FAIL};
    EXPECT_CALL(*socket, readAll())
        .Times(1)
        .WillOnce(Return(std::vector<uint8_t>(command.cbegin(), command.cend())));
    EXPECT_CALL(*socket, write(std::vector<uint8_t>(response.cbegin(), response.cend()))).Times(1);
    impl.onReadyRead(socket);
}

class ExtNetDImplFixture
    : public impl::ExtNetDImpl
    , public testing::Test {
    impl::ExtNetDImpl::ApiWrapperPtr setup()
    {
        auto apiWrapper = std::make_shared<utils::MockApiWrapper>();
        apiWrapper->setForkResult(-1);
        return apiWrapper;
    }

public:
    ExtNetDImplFixture(impl::ExtNetDImpl::ApiWrapperPtr apiWrapper)
        : impl::ExtNetDImpl(apiWrapper)
    {
    }
    ExtNetDImplFixture()
        : ExtNetDImplFixture(setup())
    {
    }
};

TEST_F(ExtNetDImplFixture, MemoryShortageOnReadyRead)
{
    EXPECT_NO_DEATH([this]() {
        auto socket{std::make_shared<common::StubSocket>(2_MB)};
        MemAllocRestriction shortage(1_MB);
        onReadyRead(socket);
    });
}

TEST_F(ExtNetDImplFixture, MemoryShortageSendExecStatus)
{
    EXPECT_NO_DEATH([this]() {
        auto socket{std::make_shared<common::StubSocket>(2_MB)};
        std::string status(2_MB, 'e');
        MemAllocRestriction shortage(1_MB);
        sendExecStatus(socket, status);
    });
}

}  // namespace test
}  // namespace extnetservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
