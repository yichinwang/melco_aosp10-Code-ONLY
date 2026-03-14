/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ServerSocketImpl.h"

#include "ClientMgr_mock.h"
#include "SecNotifier_mock.h"
#include "PeerCon_mock.h"
#include <mock/mock_Socket.h>

using ::testing::Return;
using ::testing::_;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dauth {

class ServerSocketImpl_test: public ::testing::Test
{
public:
    std::shared_ptr<ClientMgrMock> clientMgr;
    std::shared_ptr<SecNotifierMock> secNotifier;
    std::unique_ptr<PeerConMock> peerCon;

    ServerSocketImpl_test()
    {
        clientMgr = std::make_shared<ClientMgrMock>();
        secNotifier = std::make_shared<SecNotifierMock>();
        peerCon = std::make_unique<PeerConMock>();
    }
    ~ServerSocketImpl_test() {}
    void SetUp() {}
    void TearDown() {}
};


TEST_F(ServerSocketImpl_test, onConnect_NF)
{
    std::string clientName = "u:r:logdogd:s0";
    int socNum = 777;
    auto s = new common::mock_Socket();
    std::shared_ptr<common::Socket> soc(s);

    EXPECT_CALL(*s, getFileDescriptor())
        .Times(1)
        .WillOnce(Return(socNum));
    EXPECT_CALL(*peerCon, getName(socNum))
        .Times(1)
        .WillOnce(Return(clientName));
    EXPECT_CALL(*clientMgr, addClient(soc, clientName))
        .Times(1)
        .WillOnce(Return(true));
   EXPECT_CALL(*secNotifier, sendRelevantNotification(clientName))
       .Times(1);

    auto socketImpl = std::make_unique<ServerSocketImpl>(clientMgr, secNotifier, std::move(peerCon));
    EXPECT_TRUE(socketImpl->onConnect(soc));
}

TEST_F(ServerSocketImpl_test, onConnect_nameEmpty_EF)
{
    int socNum = 777;
    auto s = new common::mock_Socket();
    std::shared_ptr<common::Socket> soc(s);
    EXPECT_CALL(*s, getFileDescriptor())
        .Times(1)
        .WillOnce(Return(socNum));
    EXPECT_CALL(*peerCon, getName(socNum))
        .Times(1)
        .WillOnce(Return(""));
    EXPECT_CALL(*clientMgr, addClient(soc, _))
        .Times(0);
    EXPECT_CALL(*secNotifier, sendNotificationOn(_))
        .Times(0);
    auto socketImpl = std::make_unique<ServerSocketImpl>(clientMgr, secNotifier, std::move(peerCon));
    EXPECT_FALSE(socketImpl->onConnect(soc));
}

TEST_F(ServerSocketImpl_test, onDisconnect_NF)
{
    std::string clientName = "u:r:logdogd:s0";
    int socNum = 777;
    auto s = new common::mock_Socket();
    std::shared_ptr<common::Socket> soc(s);
    EXPECT_CALL(*s, getFileDescriptor())
        .Times(1)
        .WillOnce(Return(socNum));
    EXPECT_CALL(*peerCon, getName(socNum))
        .Times(1)
        .WillOnce(Return(clientName));
    EXPECT_CALL(*clientMgr, removeClient(soc))
        .Times(1);

    auto socketImpl = std::make_unique<ServerSocketImpl>(clientMgr, secNotifier, std::move(peerCon));
    socketImpl->onDisconnect(soc);
}

TEST_F(ServerSocketImpl_test, onDisconnect_nameEmpty_EF)
{
    int socNum = 777;
    auto s = new common::mock_Socket();
    std::shared_ptr<common::Socket> soc(s);
    EXPECT_CALL(*s, getFileDescriptor())
        .Times(1)
        .WillOnce(Return(socNum));
    EXPECT_CALL(*peerCon, getName(socNum))
        .Times(1)
        .WillOnce(Return(""));
    EXPECT_CALL(*clientMgr, removeClient(soc))
        .Times(0);
    auto socketImpl = std::make_unique<ServerSocketImpl>(clientMgr, secNotifier, std::move(peerCon));
    socketImpl->onDisconnect(soc);
}

TEST_F(ServerSocketImpl_test, startStop_NF)
{
    auto socketImpl = std::make_unique<ServerSocketImpl>(clientMgr, secNotifier, std::move(peerCon));
    socketImpl->start();
    socketImpl->stop();
}

} /* namespace dauth */
} /* namespace ahu */
} /* namespace mitsubishielectric */
} /* namespace com */
