/**
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FirewallDaemonImpl.h"

#include <gtest/gtest.h>
#include <string>

#include "mock/mock_ServerSocket.h"
#include "mock/mock_Socket.h"
#include "FirewallDaemonLogDog.h"

using namespace com::mitsubishielectric::ahu;
using namespace com::mitsubishielectric::ahu::common;
using namespace com::mitsubishielectric::ahu::firewall::impl;

using ::testing::Return;
using ::testing::_;
using ::testing::Invoke;

TEST(FirewallDaemonImplTest, NormalFlowTestExecCommand) {
    std::string cmd = "iptables-wrapper-1.0 -w -F oem_in_carpal";
    std::vector<uint8_t> cmdVect{cmd.begin(), cmd.end()};
    std::string retOk = "OK";
    std::vector<uint8_t> retOkVect{retOk.begin(), retOk.end()};
    char const * strArray[] = {"iptables-wrapper-1.0", "-w", "-F", "oem_in_carpal"};

    auto mockServerSocket = new common::MockServerSocket();
    std::shared_ptr<common::mock_Socket> mockSocket(new common::mock_Socket());
    EXPECT_CALL(*mockSocket, readAll()).Times(1).WillOnce(Return(cmdVect));
    EXPECT_CALL(*mockSocket, write(retOkVect)).Times(1);
    EXPECT_CALL(*mockServerSocket, start(_, _, _)).Times(1)
            .WillOnce(Invoke([&](IServerSocket::onNewConnection_t onNewConnection,
                             IServerSocket::onConnectionClosed_t onConnectionClosed,
                             IServerSocket::onReadyRead_t onReadyRead) -> bool {
                          (void)onNewConnection;
                          (void)onConnectionClosed;
                          onReadyRead(mockSocket);
                          return true;
                      }));

    FirewallDaemonImpl firewallDaemon(mockServerSocket,
                                      [&](int argc, char* argv[]) -> bool {
        EXPECT_EQ(4, argc);
        for (int i = 0; i < argc; i++) {
            EXPECT_STREQ(strArray[i], argv[i]);
        }
        return true;
    });
    firewallDaemon.start();
}

TEST(FirewallDaemonImplTest, NormalFlowTestStartStop) {
    auto mockServerSocket = new common::MockServerSocket();
    std::shared_ptr<common::mock_Socket> mockSocket(new common::mock_Socket());
    EXPECT_CALL(*mockSocket, getFileDescriptor()).Times(2);
    EXPECT_CALL(*mockServerSocket, start(_, _, _)).Times(1)
            .WillOnce(Invoke([&](IServerSocket::onNewConnection_t onNewConnection,
                             IServerSocket::onConnectionClosed_t onConnectionClosed,
                             IServerSocket::onReadyRead_t onReadyRead) -> bool {
                          onNewConnection(mockSocket);
                          onConnectionClosed(mockSocket);
                          (void)onReadyRead;
                          return true;
                      }));
    EXPECT_CALL(*mockServerSocket, stop()).Times(1);

    FirewallDaemonImpl firewallDaemon(mockServerSocket,
                                      [&](int argc, char* argv[]) -> bool {
        (void)argc;
        (void)argv;
        return true;
    });
    firewallDaemon.start();
    firewallDaemon.stop();
}

TEST(FirewallDaemonImplTest, TestExecCommandEmptyCommand) {
    std::string cmd = "";
    std::vector<uint8_t> cmdVect{cmd.begin(), cmd.end()};
    std::string retOk = "FAIL";
    std::vector<uint8_t> retOkVect{retOk.begin(), retOk.end()};

    auto mockServerSocket = new common::MockServerSocket();
    std::shared_ptr<common::mock_Socket> mockSocket(new common::mock_Socket());
    EXPECT_CALL(*mockSocket, readAll()).Times(1).WillOnce(Return(cmdVect));
    EXPECT_CALL(*mockSocket, write(retOkVect)).Times(1);
    EXPECT_CALL(*mockServerSocket, start(_, _, _)).Times(1)
            .WillOnce(Invoke([&](IServerSocket::onNewConnection_t onNewConnection,
                             IServerSocket::onConnectionClosed_t onConnectionClosed,
                             IServerSocket::onReadyRead_t onReadyRead) -> bool {
                          (void)onNewConnection;
                          (void)onConnectionClosed;
                          onReadyRead(mockSocket);
                          return true;
                      }));

    FirewallDaemonImpl firewallDaemon(mockServerSocket,
                                      [&](int argc, char* argv[]) -> bool {
        (void)argc;
        (void)argv;
        return true;
    });
    firewallDaemon.start();
}

TEST(FirewallDaemonImplTest, TestExecCommandIncorrectCommand) {
    std::string cmd = "ls -la";
    std::vector<uint8_t> cmdVect{cmd.begin(), cmd.end()};
    std::string retOk = "FAIL";
    std::vector<uint8_t> retOkVect{retOk.begin(), retOk.end()};

    auto mockServerSocket = new common::MockServerSocket();
    std::shared_ptr<common::mock_Socket> mockSocket(new common::mock_Socket());
    EXPECT_CALL(*mockSocket, readAll()).Times(1).WillOnce(Return(cmdVect));
    EXPECT_CALL(*mockSocket, write(retOkVect)).Times(1);
    EXPECT_CALL(*mockServerSocket, start(_, _, _)).Times(1)
            .WillOnce(Invoke([&](IServerSocket::onNewConnection_t onNewConnection,
                             IServerSocket::onConnectionClosed_t onConnectionClosed,
                             IServerSocket::onReadyRead_t onReadyRead) -> bool {
                          (void)onNewConnection;
                          (void)onConnectionClosed;
                          onReadyRead(mockSocket);
                          return true;
                      }));

    FirewallDaemonImpl firewallDaemon(mockServerSocket,
                                      [&](int argc, char* argv[]) -> bool {
        (void)argc;
        (void)argv;
        return true;
    });
    firewallDaemon.start();
}

TEST(FirewallDaemonImplTest, TestExecCommandIncorrectArgNum) {
    std::string cmd = "iptables-wrapper-1.0 -w -F oem_in_carpal"
                      "-1 -2 -3 -4 -5 -6 -7 -8 -9 -0 -1 -2 -3 -4 -5 -6 -7 -8 -9 -0"
                      "-1 -2 -3 -4 -5 -6 -7 -8 -9 -0 -1 -2 -3 -4 -5 -6 -7 -8 -9 -0"
                      "-1 -2 -3 -4 -5 -6 -7 -8 -9 -0 -1 -2 -3 -4 -5 -6 -7 -8 -9 -0";
    std::vector<uint8_t> cmdVect{cmd.begin(), cmd.end()};
    std::string retOk = "FAIL";
    std::vector<uint8_t> retOkVect{retOk.begin(), retOk.end()};

    auto mockServerSocket = new common::MockServerSocket();
    std::shared_ptr<common::mock_Socket> mockSocket(new common::mock_Socket());
    EXPECT_CALL(*mockSocket, readAll()).Times(1).WillOnce(Return(cmdVect));
    EXPECT_CALL(*mockSocket, write(retOkVect)).Times(1);
    EXPECT_CALL(*mockServerSocket, start(_, _, _)).Times(1)
            .WillOnce(Invoke([&](IServerSocket::onNewConnection_t onNewConnection,
                             IServerSocket::onConnectionClosed_t onConnectionClosed,
                             IServerSocket::onReadyRead_t onReadyRead) -> bool {
                          (void)onNewConnection;
                          (void)onConnectionClosed;
                          onReadyRead(mockSocket);
                          return true;
                      }));

    FirewallDaemonImpl firewallDaemon(mockServerSocket,
                                      [&](int argc, char* argv[]) -> bool {
        (void)argc;
        (void)argv;
        return true;
    });
    firewallDaemon.start();
}

int main(int argc, char **argv) {
    com::mitsubishielectric::ahu::firewall::GuardWrapper::getGuard().getLogger()
        ->setType(libkeyinstalllogwrapper::LoggerType::NONE);
    testing::InitGoogleTest(&argc, argv);
    return RUN_ALL_TESTS();
}
