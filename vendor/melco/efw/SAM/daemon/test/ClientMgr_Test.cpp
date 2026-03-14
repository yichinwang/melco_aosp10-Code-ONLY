/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ClientMgr.h"
#include <mock/mock_Socket.h>

using ::testing::Return;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dauth {

class ClientMgr_test: public ::testing::Test
{
public:
    std::unique_ptr<ClientMgr> clientMgr;

    ClientMgr_test()
    {
        clientMgr = std::make_unique<ClientMgr>();
    }
    ~ClientMgr_test() {}
    void SetUp() {}
    void TearDown() {}
};

TEST_F(ClientMgr_test, addClient_NF)
{
    auto soc = std::make_shared<common::mock_Socket>();
    auto soc2 = std::make_shared<common::mock_Socket>();
    auto soc3 = std::make_shared<common::mock_Socket>();
    const std::string client("u:r:logdogd:s0");
    const std::string client2("u:r:client2:s0");
    const std::string client3("u:r:client3:s0");

    EXPECT_TRUE(clientMgr->addClient(soc, client));
    EXPECT_TRUE(clientMgr->addClient(soc2, client2));
    EXPECT_TRUE(clientMgr->addClient(soc3, client3));
    EXPECT_EQ(clientMgr->getClient(client), soc);
    EXPECT_EQ(clientMgr->getClient(client2), soc2);
    EXPECT_EQ(clientMgr->getClient(client3), soc3);
    auto allClients = clientMgr->getAllClients();
    EXPECT_EQ(allClients.size(), 3u);
    EXPECT_EQ(allClients.find(client)->second, soc);
    EXPECT_EQ(allClients.find(client2)->second, soc2);
    EXPECT_EQ(allClients.find(client3)->second, soc3);
}

TEST_F(ClientMgr_test, removeClient_NF)
{
    auto soc = std::make_shared<common::mock_Socket>();
    auto soc2 = std::make_shared<common::mock_Socket>();
    auto soc3 = std::make_shared<common::mock_Socket>();
    const std::string client("u:r:logdogd:s0");
    const std::string client2("u:r:client2:s0");
    const std::string client3("u:r:client3:s0");

    EXPECT_TRUE(clientMgr->addClient(soc, client));
    EXPECT_TRUE(clientMgr->addClient(soc2, client2));
    EXPECT_TRUE(clientMgr->addClient(soc3, client3));

    clientMgr->removeClient(soc2);
    EXPECT_EQ(clientMgr->getAllClients().size(), 2u);
    EXPECT_EQ(clientMgr->getClient(client), soc);
    EXPECT_EQ(clientMgr->getClient(client2), nullptr);
    EXPECT_EQ(clientMgr->getClient(client3), soc3);
}

TEST_F(ClientMgr_test, addClient_twoSimilarNames_EF)
{
    auto soc = std::make_shared<common::mock_Socket>();
    auto soc2 = std::make_shared<common::mock_Socket>();
    const std::string clientName("u:r:logdogd:s0");

    EXPECT_TRUE(clientMgr->addClient(soc, clientName));
    EXPECT_CALL(*soc, getFileDescriptor())
        .Times(1)
        .WillOnce(Return(1));
    EXPECT_CALL(*soc2, getFileDescriptor())
        .Times(1)
        .WillOnce(Return(2));
    EXPECT_TRUE(clientMgr->addClient(soc2, clientName));
    EXPECT_EQ(clientMgr->getClient(clientName), soc2);
    auto allClients = clientMgr->getAllClients();
    EXPECT_EQ(allClients.size(), 1u);
    EXPECT_EQ(allClients.find(clientName)->second, soc2);
}

TEST_F(ClientMgr_test, getClient_unexistClient_EF)
{
    auto soc = std::make_shared<common::mock_Socket>();
    const std::string clientName("u:r:logdogd:s0");

    EXPECT_TRUE(clientMgr->addClient(soc, clientName));
    EXPECT_EQ(clientMgr->getClient("unexist"), nullptr);
    EXPECT_EQ(clientMgr->getAllClients().size(), 1u);
}

TEST_F(ClientMgr_test, removeClient_unexistClient_EF)
{
    auto soc = std::make_shared<common::mock_Socket>();
    const std::string clientName("u:r:logdogd:s0");
    auto socUnexist = std::make_shared<common::mock_Socket>();

    EXPECT_TRUE(clientMgr->addClient(soc, clientName));
    clientMgr->removeClient(socUnexist);
    EXPECT_EQ(clientMgr->getAllClients().size(), 1u);
}

} /* namespace dauth */
} /* namespace ahu */
} /* namespace mitsubishielectric */
} /* namespace com */
