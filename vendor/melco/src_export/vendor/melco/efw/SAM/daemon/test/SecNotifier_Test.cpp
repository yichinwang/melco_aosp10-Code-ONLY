/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SecNotifier.h"
#include "ClientMgr_mock.h"
#include <mock/mock_Socket.h>
#include "AuthData_mock.h"
#include "FileSystemOperations_mock.h"

using ::testing::Return;
using ::testing::_;
using ::testing::ReturnRef;
using ::testing::SetArgReferee;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dauth {

class SecNotifier_test: public ::testing::Test
{
public:
    std::shared_ptr<ClientMgrMock> clientMgr;
    std::shared_ptr<FileSystemOperationsMock> fso;
    std::unique_ptr<SecNotifier> secNotifier;
    std::unique_ptr<AuthDataMock> aData;

    SecNotifier_test()
    {
        clientMgr = std::make_shared<ClientMgrMock>();
        fso = std::make_shared<FileSystemOperationsMock>();
        secNotifier = std::make_unique<SecNotifier>(clientMgr, fso);
        aData = std::make_unique<AuthDataMock>();
    }
    ~SecNotifier_test() {}
    void SetUp() {}
    void TearDown() {}
};

TEST_F(SecNotifier_test, sendNotificationOn_NF)
{
    const std::string clientName("u:r:logdogd:s0");
    auto soc = std::make_shared<common::mock_Socket>();

    EXPECT_CALL(*clientMgr, getClient(clientName))
        .Times(1)
        .WillOnce(Return(soc));
    EXPECT_CALL(*aData, isRelevant(clientName))
        .Times(1)
        .WillOnce(Return(true));
    EXPECT_CALL(*soc, write(_))
        .Times(1);
    EXPECT_CALL(*soc, getFileDescriptor())
        .Times(1)
        .WillOnce(Return(1)); /* log */
    EXPECT_CALL(*fso, putFileContent(SEQ_ID_PATH, _))
        .Times(1);

    secNotifier->setAuthData(std::move(aData));
    secNotifier->sendNotificationOn(clientName);
}

TEST_F(SecNotifier_test, sendNotificationOn_authDataNotSet_EF)
{
    const std::string clientName("u:r:logdogd:s0");

    EXPECT_CALL(*clientMgr, getClient(_))
        .Times(0);
    EXPECT_CALL(*clientMgr, getAllClients())
        .Times(0);

    secNotifier->sendNotificationOn(clientName);
}

TEST_F(SecNotifier_test, sendNotificationOn_invalidSocket_EF)
{
    const std::string clientName("u:r:logdogd:s0");

    EXPECT_CALL(*aData, isRelevant(clientName))
        .Times(1)
        .WillOnce(Return(true));
    EXPECT_CALL(*clientMgr, getClient(clientName))
        .Times(1)
        .WillOnce(Return(nullptr));

    secNotifier->setAuthData(std::move(aData));
    secNotifier->sendNotificationOn(clientName);
}

TEST_F(SecNotifier_test, sendNotificationOn_notRelevant_EF)
{
    const std::string clientName("u:r:random_client:s0");

    EXPECT_CALL(*aData, isRelevant(clientName))
        .Times(1)
        .WillOnce(Return(false));
    EXPECT_CALL(*clientMgr, getClient(clientName))
        .Times(0);

    secNotifier->setAuthData(std::move(aData));
    secNotifier->sendNotificationOn(clientName);
}

TEST_F(SecNotifier_test, sendNotificationOn_notifyAll_NF)
{
    const std::string client1("u:r:logdogd:s0");
    const std::string client2("u:r:client2:s0");
    auto soc1 = std::make_shared<common::mock_Socket>();
    auto soc2 = std::make_shared<common::mock_Socket>();

    std::map<std::string, std::shared_ptr<common::Socket>> allClients;
    allClients.insert(std::make_pair(client1, soc1));
    allClients.insert(std::make_pair(client2, soc2));

    EXPECT_CALL(*aData, isRelevant(client1))
        .Times(1)
        .WillOnce(Return(true));
    EXPECT_CALL(*aData, isRelevant(client2))
        .Times(1)
        .WillOnce(Return(true));
    EXPECT_CALL(*clientMgr, getAllClients())
        .Times(1)
        .WillOnce(ReturnRef(allClients));
    EXPECT_CALL(*soc1, write(_))
        .Times(1);
    EXPECT_CALL(*soc1, getFileDescriptor())
        .Times(1)
        .WillOnce(Return(1)); /* log */
    EXPECT_CALL(*soc2, write(_))
        .Times(1);
    EXPECT_CALL(*soc2, getFileDescriptor())
        .Times(1)
        .WillOnce(Return(2)); /* log */
    EXPECT_CALL(*fso, putFileContent(SEQ_ID_PATH, _))
        .Times(1);

    secNotifier->setAuthData(std::move(aData));
    secNotifier->sendNotificationOn();
}

TEST_F(SecNotifier_test, sendNotificationOn_notifyAll_invalidSocket_EF)
{
    const std::string client1("u:r:logdogd:s0");
    const std::string client2("u:r:client2:s0");
    auto soc1 = std::make_shared<common::mock_Socket>();
    auto soc2 = nullptr;
    std::map<std::string, std::shared_ptr<common::Socket>> allClients;
    allClients.insert(std::make_pair(client1, soc1));
    allClients.insert(std::make_pair(client2, soc2));

    EXPECT_CALL(*aData, isRelevant(client1))
        .Times(1)
        .WillOnce(Return(true));
    EXPECT_CALL(*aData, isRelevant(client2))
        .Times(1)
        .WillOnce(Return(true));
    EXPECT_CALL(*clientMgr, getAllClients())
        .Times(1)
        .WillOnce(ReturnRef(allClients));
    EXPECT_CALL(*soc1, write(_))
        .Times(1);
    EXPECT_CALL(*soc1, getFileDescriptor())
        .Times(1)
        .WillOnce(Return(2)); /* log */
    EXPECT_CALL(*fso, putFileContent(SEQ_ID_PATH, _))
        .Times(1);

    secNotifier->setAuthData(std::move(aData));
    secNotifier->sendNotificationOn();
}

TEST_F(SecNotifier_test, sendNotificationOn_notifyAll_notRelevant_EF)
{
    const std::string client("u:r:random_client:s0");
    auto soc = std::make_shared<common::mock_Socket>();
    std::map<std::string, std::shared_ptr<common::Socket>> allClients;
    allClients.insert(std::make_pair(client, soc));

    EXPECT_CALL(*aData, isRelevant(client))
        .Times(1)
        .WillOnce(Return(false));
    EXPECT_CALL(*clientMgr, getAllClients())
        .Times(1)
        .WillOnce(ReturnRef(allClients));
    EXPECT_CALL(*soc, write(_))
        .Times(0);

    secNotifier->setAuthData(std::move(aData));
    secNotifier->sendNotificationOn();
}

TEST_F(SecNotifier_test, sendNotificationOff_NF)
{
    const std::string client1("u:r:logdogd:s0");
    const std::string client2("u:r:client2:s0");
    auto soc1 = std::make_shared<common::mock_Socket>();
    auto soc2 = std::make_shared<common::mock_Socket>();

    std::map<std::string, std::shared_ptr<common::Socket>> allClients;
    allClients.insert(std::make_pair(client1, soc1));
    allClients.insert(std::make_pair(client2, soc2));

    EXPECT_CALL(*aData, isRelevant(_))
        .Times(0);
    EXPECT_CALL(*clientMgr, getAllClients())
        .Times(1)
        .WillOnce(ReturnRef(allClients));
    EXPECT_CALL(*soc1, write(_))
        .Times(1);
    EXPECT_CALL(*soc1, getFileDescriptor())
        .Times(1)
        .WillOnce(Return(1)); /* log */
    EXPECT_CALL(*soc2, write(_))
        .Times(1);
    EXPECT_CALL(*soc2, getFileDescriptor())
        .Times(1)
        .WillOnce(Return(2)); /* log */
    EXPECT_CALL(*fso, putFileContent(SEQ_ID_PATH, _))
        .Times(1);

    secNotifier->setAuthData(std::move(aData));
    secNotifier->sendNotificationOff();
}

TEST_F(SecNotifier_test, sendNotificationOff_invalidSocket_EF)
{
    auto soc1 = std::make_shared<common::mock_Socket>();
    auto soc2 = nullptr;
    std::map<std::string, std::shared_ptr<common::Socket>> allClients;
    allClients.insert(std::make_pair("client1", soc1));
    allClients.insert(std::make_pair("client2", soc2));

    EXPECT_CALL(*aData, isRelevant(_))
        .Times(0);
    EXPECT_CALL(*clientMgr, getAllClients())
        .Times(1)
        .WillOnce(ReturnRef(allClients));
    EXPECT_CALL(*soc1, write(_))
        .Times(1);
    EXPECT_CALL(*soc1, getFileDescriptor())
        .Times(1)
        .WillOnce(Return(1)); /* log */
    EXPECT_CALL(*fso, putFileContent(SEQ_ID_PATH, _))
        .Times(1);

    secNotifier->setAuthData(std::move(aData));
    secNotifier->sendNotificationOff();
}

TEST_F(SecNotifier_test, removeAuthData_NF)
{
    const std::string clientName("u:r:logdogd:s0");

    EXPECT_CALL(*clientMgr, getClient(_))
        .Times(0);

    secNotifier->setAuthData(std::move(aData));
    secNotifier->removeAuthData();
    secNotifier->sendNotificationOn(clientName);
}

TEST_F(SecNotifier_test, loadSequenceId_NF)
{
    auto seqId = FileData({'7', '8'});
    auto incSeqId = FileData({'7', '9'});
    const std::string client("u:r:random_client:s0");
    auto soc = std::make_shared<common::mock_Socket>();
    std::map<std::string, std::shared_ptr<common::Socket>> allClients;
    allClients.insert(std::make_pair(client, soc));

    EXPECT_CALL(*fso, getFileContentFileData(SEQ_ID_PATH, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(seqId),
                        Return(IOErrorCode::OK)));

    secNotifier->loadSequenceId();

    EXPECT_CALL(*clientMgr, getAllClients())
        .Times(1)
        .WillOnce(ReturnRef(allClients));
    EXPECT_CALL(*soc, write(_))
        .Times(1);
    EXPECT_CALL(*soc, getFileDescriptor())
        .Times(1)
        .WillOnce(Return(1)); /* log */
    EXPECT_CALL(*fso, putFileContent(SEQ_ID_PATH, incSeqId))
        .Times(1);

    secNotifier->setAuthData(std::move(aData));
    secNotifier->sendNotificationOff();
}

TEST_F(SecNotifier_test, loadSequenceId_convertor_fail_EF)
{
    auto seqId = FileData({'a', 'b'});
    EXPECT_CALL(*fso, getFileContentFileData(SEQ_ID_PATH, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(seqId),
                        Return(IOErrorCode::OK)));
    secNotifier->loadSequenceId();
}

TEST_F(SecNotifier_test, loadSequenceId_IOErrorCode_EF)
{
    auto seqId = FileData({'1', '2'});
    EXPECT_CALL(*fso, getFileContentFileData(SEQ_ID_PATH, _))
        .Times(1)
        .WillOnce(Return(IOErrorCode::NOT_A_FILE));
    secNotifier->loadSequenceId();
}

TEST_F(SecNotifier_test, resetSequenceId_NF)
{
    auto seqId = FileData({'0'});

    EXPECT_CALL(*fso, putFileContent(SEQ_ID_PATH, seqId))
        .Times(1);

    secNotifier->resetSequenceId();
}

TEST_F(SecNotifier_test, sendNotificationOff_notifyAll_invalidSocket_EF)
{
    auto soc1 = nullptr;
    std::map<std::string, std::shared_ptr<common::Socket>> allClients;
    allClients.insert(std::make_pair("client1", soc1));

    EXPECT_CALL(*aData, isRelevant(_))
        .Times(0);
    EXPECT_CALL(*clientMgr, getAllClients())
        .Times(1)
        .WillOnce(ReturnRef(allClients));
    EXPECT_CALL(*fso, putFileContent(SEQ_ID_PATH, _))
        .Times(0);

    secNotifier->sendNotificationOff();
}

TEST_F(SecNotifier_test, incrementSequenceId_maxSeqId_NF)
{
    const std::string client1("u:r:logdogd:s0");
    auto soc1 = std::make_shared<common::mock_Socket>();
    std::string uint32_max_str=std::to_string(UINT32_MAX);
    auto seqId = FileData(uint32_max_str.begin(), uint32_max_str.end()) ;
    std::map<std::string, std::shared_ptr<common::Socket>> allClients;
    allClients.insert(std::make_pair(client1, soc1));
    EXPECT_CALL(*fso, getFileContentFileData(SEQ_ID_PATH, _))
         .Times(1)
         .WillOnce(DoAll(SetArgReferee<1>(seqId),
                         Return(IOErrorCode::OK)));
    secNotifier->loadSequenceId();
    EXPECT_CALL(*aData, isRelevant(_))
        .Times(0);
    EXPECT_CALL(*clientMgr, getAllClients())
        .Times(1)
        .WillOnce(ReturnRef(allClients));
    EXPECT_CALL(*soc1, write(_))
        .Times(1);
    EXPECT_CALL(*soc1, getFileDescriptor())
        .Times(1)
        .WillOnce(Return(1)); /* log */
    EXPECT_CALL(*fso, putFileContent(SEQ_ID_PATH, _))
        .Times(0);
    secNotifier->setAuthData(std::move(aData));
    secNotifier->sendNotificationOff();
}

TEST_F(SecNotifier_test, storeSequenceId_IOErrorCode_EF)
{
    EXPECT_CALL(*fso, putFileContent(SEQ_ID_PATH, _))
        .Times(1)
        .WillOnce(Return(IOErrorCode::NOT_A_FILE));

    secNotifier->resetSequenceId();
}

TEST_F(SecNotifier_test, sendRelevantNotification_On_NF)
{
    const std::string clientName("u:r:logdogd:s0");
    auto soc = std::make_shared<common::mock_Socket>();

    EXPECT_CALL(*clientMgr, getClient(clientName))
        .WillOnce(Return(soc));
    EXPECT_CALL(*aData, isRelevant(clientName))
        .WillOnce(Return(true));
    EXPECT_CALL(*soc, write(_))
        .Times(1);
    EXPECT_CALL(*soc, getFileDescriptor())
        .Times(1)
        .WillOnce(Return(1)); /* log */
    EXPECT_CALL(*fso, putFileContent(SEQ_ID_PATH, _))
        .Times(1);

    secNotifier->setAuthData(std::move(aData));
    secNotifier->sendRelevantNotification(clientName);
}

TEST_F(SecNotifier_test, sendRelevantNotification_Off_NF)
{
    const std::string clientName("u:r:logdogd:s0");
    auto soc = std::make_shared<common::mock_Socket>();

    EXPECT_CALL(*clientMgr, getClient(clientName))
        .WillOnce(Return(soc));
    EXPECT_CALL(*aData, isRelevant(clientName))
        .WillOnce(Return(false));
    EXPECT_CALL(*soc, write(_))
        .Times(1);
    EXPECT_CALL(*soc, getFileDescriptor())
        .Times(1)
        .WillOnce(Return(1)); /* log */
    EXPECT_CALL(*fso, putFileContent(SEQ_ID_PATH, _))
        .Times(1);

    secNotifier->setAuthData(std::move(aData));
    secNotifier->sendRelevantNotification(clientName);
}

TEST_F(SecNotifier_test, sendRelevantNotification_authDataNotSet_EF)
{
    const std::string clientName("u:r:logdogd:s0");
    auto soc = std::make_shared<common::mock_Socket>();

    EXPECT_CALL(*clientMgr, getClient(clientName))
        .WillOnce(Return(soc));
    EXPECT_CALL(*aData, isRelevant(_))
        .Times(0);
    EXPECT_CALL(*soc, write(_))
        .Times(1);
    EXPECT_CALL(*soc, getFileDescriptor())
        .Times(1)
        .WillOnce(Return(1)); /* log */
    EXPECT_CALL(*fso, putFileContent(SEQ_ID_PATH, _))
        .Times(1);

    secNotifier->sendRelevantNotification(clientName);
}

TEST_F(SecNotifier_test, sendRelevantNotification_invalidSocket_EF)
{
    const std::string clientName("u:r:logdogd:s0");
    auto soc = nullptr;

    EXPECT_CALL(*aData, isRelevant(_))
        .WillOnce(Return(true));
    EXPECT_CALL(*clientMgr, getClient(clientName))
        .WillOnce(Return(soc));
    EXPECT_CALL(*fso, putFileContent(SEQ_ID_PATH, _))
        .Times(0);

    secNotifier->setAuthData(std::move(aData));
    secNotifier->sendRelevantNotification(clientName);
}

TEST_F(SecNotifier_test, sendRelevantNotification_notifyAll_NF)
{
    const std::string client1("u:r:logdogd:s0");
    const std::string client2("u:r:client2:s0");
    auto soc1 = std::make_shared<common::mock_Socket>();
    auto soc2 = std::make_shared<common::mock_Socket>();

    std::map<std::string, std::shared_ptr<common::Socket>> allClients;
    allClients.insert(std::make_pair(client1, soc1));
    allClients.insert(std::make_pair(client2, soc2));

    EXPECT_CALL(*aData, isRelevant(client1))
        .WillOnce(Return(true));
    EXPECT_CALL(*aData, isRelevant(client2))
        .WillOnce(Return(false));
    EXPECT_CALL(*clientMgr, getAllClients())
        .WillOnce(ReturnRef(allClients));
    EXPECT_CALL(*soc1, write(_))
        .Times(1);
    EXPECT_CALL(*soc1, getFileDescriptor())
        .Times(1)
        .WillOnce(Return(1)); /* log */
    EXPECT_CALL(*soc2, write(_))
        .Times(1);
    EXPECT_CALL(*soc2, getFileDescriptor())
        .Times(1)
        .WillOnce(Return(1)); /* log */
    EXPECT_CALL(*fso, putFileContent(SEQ_ID_PATH, _))
        .Times(1);

    secNotifier->setAuthData(std::move(aData));
    secNotifier->sendRelevantNotification();
}

TEST_F(SecNotifier_test, sendRelevantNotification_notifyAll_authDataNotSet_EF)
{
    const std::string client1("u:r:logdogd:s0");
    const std::string client2("u:r:client2:s0");
    auto soc1 = std::make_shared<common::mock_Socket>();
    auto soc2 = std::make_shared<common::mock_Socket>();

    std::map<std::string, std::shared_ptr<common::Socket>> allClients;
    allClients.insert(std::make_pair(client1, soc1));
    allClients.insert(std::make_pair(client2, soc2));

    EXPECT_CALL(*clientMgr, getAllClients())
        .WillOnce(ReturnRef(allClients));
    EXPECT_CALL(*soc1, write(_))
        .Times(1);
    EXPECT_CALL(*soc1, getFileDescriptor())
        .Times(1)
        .WillOnce(Return(1)); /* log */
    EXPECT_CALL(*soc2, write(_))
        .Times(1);
    EXPECT_CALL(*soc2, getFileDescriptor())
        .Times(1)
        .WillOnce(Return(1)); /* log */
    EXPECT_CALL(*fso, putFileContent(SEQ_ID_PATH, _))
        .Times(1);

    secNotifier->sendRelevantNotification();
}

} /* namespace dauth */
} /* namespace ahu */
} /* namespace mitsubishielectric */
} /* namespace com */
