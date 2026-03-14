/**
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <iostream>

#include "ECUCertNetworkProtocol.h"
#include "ECUCertConnector.h"

#include <gtest/gtest.h>
#include <gmock/gmock.h>

#include "mock/mock_Socket.h"

using namespace std;
using namespace com::mitsubishielectric::ahu::common;
using namespace com::mitsubishielectric::ahu::libecucertcommon;
using namespace com::mitsubishielectric::ahu::libecucertconnector;
using testing::Return;

const std::string SOCKET_NAME = "ecucert";

TEST(ECUCertConnectorTests, copyKey_normal_flow_test) {
    int32_t appUID = 25;
    int32_t managerUID = 35;
    std::string alias = "test-alias";
    bool replyOperationRes = true;
    ECUCertRequestMessage copyKeyReqMsg(ECUCertRequest::COPY_KEY_REQ, pack(appUID, managerUID,
                                                                            alias));
    std::vector<uint8_t> message = copyKeyReqMsg.serialize();
    ECUCertReplyMessage copyKeyReplyMsg(ECUCertReply::COPY_KEY_REP, pack(replyOperationRes));

    auto mockClientSocket = std::make_unique<mock_Socket>();

    EXPECT_CALL(*mockClientSocket, connect(SOCKET_NAME))
        .WillRepeatedly(Return(true));

    EXPECT_CALL(*mockClientSocket, valid())
        .WillRepeatedly(Return(true));

    EXPECT_CALL(*mockClientSocket, write(message))
        .WillRepeatedly(Return(message.size()));

    EXPECT_CALL(*mockClientSocket, read())
            .WillRepeatedly(Return(copyKeyReplyMsg.serialize()));

    EXPECT_CALL(*mockClientSocket, getFileDescriptor())
        .WillRepeatedly(Return(1));

    ECUCertConnector ecuKeyManagerConnector(std::move(mockClientSocket));
    EXPECT_EQ(true, ecuKeyManagerConnector.copyKey(appUID, managerUID, alias));
}

TEST(ECUCertConnectorTests, copyKey_wrong_reply_msg) {
    int32_t appUID = 25;
    int32_t managerUID = 35;
    std::string alias = "test-alias";
    bool replyOperationRes = true;
    ECUCertRequestMessage copyKeyReqMsg(ECUCertRequest::COPY_KEY_REQ, pack(appUID, managerUID,
                                                                            alias));
    std::vector<uint8_t> message = copyKeyReqMsg.serialize();
    ECUCertReplyMessage copyKeyReplyMsg(ECUCertReply::RESTORE_KEY_REP, pack(replyOperationRes));

    auto mockClientSocket = std::make_unique<mock_Socket>();

    EXPECT_CALL(*mockClientSocket, connect(SOCKET_NAME))
        .WillRepeatedly(Return(true));

    EXPECT_CALL(*mockClientSocket, valid())
        .WillRepeatedly(Return(true));

    EXPECT_CALL(*mockClientSocket, write(message))
        .WillRepeatedly(Return(message.size()));

    EXPECT_CALL(*mockClientSocket, read())
            .WillRepeatedly(Return(copyKeyReplyMsg.serialize()));

    EXPECT_CALL(*mockClientSocket, getFileDescriptor())
        .WillRepeatedly(Return(1));

    ECUCertConnector ecuKeyManagerConnector(std::move(mockClientSocket));
    EXPECT_EQ(false, ecuKeyManagerConnector.copyKey(appUID, managerUID, alias));
}

TEST(ECUCertConnectorTests, copyKey_send_msg_err) {
    int32_t appUID = 25;
    int32_t managerUID = 35;
    std::string alias = "test-alias";
    bool replyOperationRes = true;
    ECUCertRequestMessage copyKeyReqMsg(ECUCertRequest::COPY_KEY_REQ, pack(appUID, managerUID,
                                                                            alias));
    std::vector<uint8_t> message = copyKeyReqMsg.serialize();
    ECUCertReplyMessage copyKeyReplyMsg(ECUCertReply::COPY_KEY_REP, pack(replyOperationRes));

    auto mockClientSocket = std::make_unique<mock_Socket>();

    EXPECT_CALL(*mockClientSocket, connect(SOCKET_NAME))
        .WillRepeatedly(Return(true));

    EXPECT_CALL(*mockClientSocket, valid())
        .WillRepeatedly(Return(true));

    EXPECT_CALL(*mockClientSocket, write(message))
        .WillRepeatedly(Return(0));

    EXPECT_CALL(*mockClientSocket, read())
            .WillRepeatedly(Return(copyKeyReplyMsg.serialize()));

    EXPECT_CALL(*mockClientSocket, getFileDescriptor())
        .WillRepeatedly(Return(1));

    ECUCertConnector ecuKeyManagerConnector(std::move(mockClientSocket));
    EXPECT_EQ(false, ecuKeyManagerConnector.copyKey(appUID, managerUID, alias));
}

TEST(ECUCertConnectorTests, copyKey_invalid_socket) {
    int32_t appUID = 25;
    int32_t managerUID = 35;
    std::string alias = "test-alias";
    bool replyOperationRes = true;
    ECUCertRequestMessage copyKeyReqMsg(ECUCertRequest::COPY_KEY_REQ, pack(appUID, managerUID,
                                                                            alias));
    std::vector<uint8_t> message = copyKeyReqMsg.serialize();
    ECUCertReplyMessage copyKeyReplyMsg(ECUCertReply::COPY_KEY_REP, pack(replyOperationRes));

    auto mockClientSocket = std::make_unique<mock_Socket>();

    EXPECT_CALL(*mockClientSocket, connect(SOCKET_NAME))
        .WillRepeatedly(Return(false));

    EXPECT_CALL(*mockClientSocket, valid())
        .WillRepeatedly(Return(false));

    EXPECT_CALL(*mockClientSocket, write(message))
        .WillRepeatedly(Return(message.size()));

    EXPECT_CALL(*mockClientSocket, read())
            .WillRepeatedly(Return(copyKeyReplyMsg.serialize()));

    EXPECT_CALL(*mockClientSocket, getFileDescriptor())
        .WillRepeatedly(Return(1));

    ECUCertConnector ecuKeyManagerConnector(std::move(mockClientSocket));
    EXPECT_EQ(false, ecuKeyManagerConnector.copyKey(appUID, managerUID, alias));
}

TEST(ECUCertConnectorTests, restoreKey_normal_flow_test) {
    int32_t managerUID = 35;
    std::string alias = "test-alias";
    bool replyOperationRes = true;
    ECUCertRequestMessage copyKeyReqMsg(ECUCertRequest::RESTORE_KEY_REQ, pack(managerUID, alias));
    std::vector<uint8_t> message = copyKeyReqMsg.serialize();
    ECUCertReplyMessage copyKeyReplyMsg(ECUCertReply::RESTORE_KEY_REP, pack(replyOperationRes));

    auto mockClientSocket = std::make_unique<mock_Socket>();

    EXPECT_CALL(*mockClientSocket, connect(SOCKET_NAME))
        .WillRepeatedly(Return(true));

    EXPECT_CALL(*mockClientSocket, valid())
        .WillRepeatedly(Return(true));

    EXPECT_CALL(*mockClientSocket, write(message))
        .WillRepeatedly(Return(message.size()));

    EXPECT_CALL(*mockClientSocket, read())
            .WillRepeatedly(Return(copyKeyReplyMsg.serialize()));

    EXPECT_CALL(*mockClientSocket, getFileDescriptor())
        .WillRepeatedly(Return(1));

    ECUCertConnector ecuKeyManagerConnector(std::move(mockClientSocket));
    EXPECT_EQ(true, ecuKeyManagerConnector.restoreKey(managerUID, alias));
}

TEST(ECUCertConnectorTests, restoreKey_wrong_reply_msg) {
    int32_t managerUID = 35;
    std::string alias = "test-alias";
    bool replyOperationRes = true;
    ECUCertRequestMessage copyKeyReqMsg(ECUCertRequest::RESTORE_KEY_REQ, pack(managerUID, alias));
    std::vector<uint8_t> message = copyKeyReqMsg.serialize();
    ECUCertReplyMessage copyKeyReplyMsg(ECUCertReply::COPY_KEY_REP, pack(replyOperationRes));

    auto mockClientSocket = std::make_unique<mock_Socket>();

    EXPECT_CALL(*mockClientSocket, connect(SOCKET_NAME))
        .WillRepeatedly(Return(true));

    EXPECT_CALL(*mockClientSocket, valid())
        .WillRepeatedly(Return(true));

    EXPECT_CALL(*mockClientSocket, write(message))
        .WillRepeatedly(Return(message.size()));

    EXPECT_CALL(*mockClientSocket, read())
            .WillRepeatedly(Return(copyKeyReplyMsg.serialize()));

    EXPECT_CALL(*mockClientSocket, getFileDescriptor())
        .WillRepeatedly(Return(1));

    ECUCertConnector ecuKeyManagerConnector(std::move(mockClientSocket));
    EXPECT_EQ(false, ecuKeyManagerConnector.restoreKey(managerUID, alias));
}

TEST(ECUCertConnectorTests, restoreKey_send_msg_err) {
    int32_t managerUID = 35;
    std::string alias = "test-alias";
    bool replyOperationRes = true;
    ECUCertRequestMessage copyKeyReqMsg(ECUCertRequest::RESTORE_KEY_REQ, pack(managerUID, alias));
    std::vector<uint8_t> message = copyKeyReqMsg.serialize();
    ECUCertReplyMessage copyKeyReplyMsg(ECUCertReply::RESTORE_KEY_REP, pack(replyOperationRes));

    auto mockClientSocket = std::make_unique<mock_Socket>();

    EXPECT_CALL(*mockClientSocket, connect(SOCKET_NAME))
        .WillRepeatedly(Return(true));

    EXPECT_CALL(*mockClientSocket, valid())
        .WillRepeatedly(Return(true));

    EXPECT_CALL(*mockClientSocket, write(message))
        .WillRepeatedly(Return(0));

    EXPECT_CALL(*mockClientSocket, read())
            .WillRepeatedly(Return(copyKeyReplyMsg.serialize()));

    EXPECT_CALL(*mockClientSocket, getFileDescriptor())
        .WillRepeatedly(Return(1));

    ECUCertConnector ecuKeyManagerConnector(std::move(mockClientSocket));
    EXPECT_EQ(false, ecuKeyManagerConnector.restoreKey(managerUID, alias));
}

TEST(ECUCertConnectorTests, restoreKey_invalid_socket) {
    int32_t managerUID = 35;
    std::string alias = "test-alias";
    bool replyOperationRes = true;
    ECUCertRequestMessage copyKeyReqMsg(ECUCertRequest::RESTORE_KEY_REQ, pack(managerUID, alias));
    std::vector<uint8_t> message = copyKeyReqMsg.serialize();
    ECUCertReplyMessage copyKeyReplyMsg(ECUCertReply::RESTORE_KEY_REP, pack(replyOperationRes));

    auto mockClientSocket = std::make_unique<mock_Socket>();

    EXPECT_CALL(*mockClientSocket, connect(SOCKET_NAME))
        .WillRepeatedly(Return(false));

    EXPECT_CALL(*mockClientSocket, valid())
        .WillRepeatedly(Return(false));

    EXPECT_CALL(*mockClientSocket, write(message))
        .WillRepeatedly(Return(0));

    EXPECT_CALL(*mockClientSocket, read())
            .WillRepeatedly(Return(copyKeyReplyMsg.serialize()));

    EXPECT_CALL(*mockClientSocket, getFileDescriptor())
        .WillRepeatedly(Return(1));

    ECUCertConnector ecuKeyManagerConnector(std::move(mockClientSocket));
    EXPECT_EQ(false, ecuKeyManagerConnector.restoreKey(managerUID, alias));
}

TEST(ECUCertConnectorTests, storeKey_normal_flow_test) {
    int32_t managerUID = 35;
    std::string alias = "test-alias";
    bool replyOperationRes = true;
    ECUCertRequestMessage copyKeyReqMsg(ECUCertRequest::STORE_KEY_REQ, pack(managerUID, alias));
    std::vector<uint8_t> message = copyKeyReqMsg.serialize();
    ECUCertReplyMessage copyKeyReplyMsg(ECUCertReply::STORE_KEY_REP, pack(replyOperationRes));

    auto mockClientSocket = std::make_unique<mock_Socket>();

    EXPECT_CALL(*mockClientSocket, connect(SOCKET_NAME))
        .WillRepeatedly(Return(true));

    EXPECT_CALL(*mockClientSocket, valid())
        .WillRepeatedly(Return(true));

    EXPECT_CALL(*mockClientSocket, write(message))
        .WillRepeatedly(Return(message.size()));

    EXPECT_CALL(*mockClientSocket, read())
            .WillRepeatedly(Return(copyKeyReplyMsg.serialize()));

    EXPECT_CALL(*mockClientSocket, getFileDescriptor())
        .WillRepeatedly(Return(1));

    ECUCertConnector ecuKeyManagerConnector(std::move(mockClientSocket));
    EXPECT_EQ(true, ecuKeyManagerConnector.storeKey(managerUID, alias));
}

TEST(ECUCertConnectorTests, storeKey_wrong_reply_msg) {
    int32_t managerUID = 35;
    std::string alias = "test-alias";
    bool replyOperationRes = true;
    ECUCertRequestMessage copyKeyReqMsg(ECUCertRequest::STORE_KEY_REQ, pack(managerUID, alias));
    std::vector<uint8_t> message = copyKeyReqMsg.serialize();
    ECUCertReplyMessage copyKeyReplyMsg(ECUCertReply::RESTORE_KEY_REP, pack(replyOperationRes));

    auto mockClientSocket = std::make_unique<mock_Socket>();

    EXPECT_CALL(*mockClientSocket, connect(SOCKET_NAME))
        .WillRepeatedly(Return(true));

    EXPECT_CALL(*mockClientSocket, valid())
        .WillRepeatedly(Return(true));

    EXPECT_CALL(*mockClientSocket, write(message))
        .WillRepeatedly(Return(message.size()));

    EXPECT_CALL(*mockClientSocket, read())
            .WillRepeatedly(Return(copyKeyReplyMsg.serialize()));

    EXPECT_CALL(*mockClientSocket, getFileDescriptor())
        .WillRepeatedly(Return(1));

    ECUCertConnector ecuKeyManagerConnector(std::move(mockClientSocket));
    EXPECT_EQ(false, ecuKeyManagerConnector.storeKey(managerUID, alias));
}

TEST(ECUCertConnectorTests, storeKey_send_msg_err) {
    int32_t managerUID = 35;
    std::string alias = "test-alias";
    bool replyOperationRes = true;
    ECUCertRequestMessage copyKeyReqMsg(ECUCertRequest::STORE_KEY_REQ, pack(managerUID, alias));
    std::vector<uint8_t> message = copyKeyReqMsg.serialize();
    ECUCertReplyMessage copyKeyReplyMsg(ECUCertReply::RESTORE_KEY_REP, pack(replyOperationRes));

    auto mockClientSocket = std::make_unique<mock_Socket>();

    EXPECT_CALL(*mockClientSocket, connect(SOCKET_NAME))
        .WillRepeatedly(Return(true));

    EXPECT_CALL(*mockClientSocket, valid())
        .WillRepeatedly(Return(true));

    EXPECT_CALL(*mockClientSocket, write(message))
        .WillRepeatedly(Return(0));

    EXPECT_CALL(*mockClientSocket, read())
            .WillRepeatedly(Return(copyKeyReplyMsg.serialize()));

    EXPECT_CALL(*mockClientSocket, getFileDescriptor())
        .WillRepeatedly(Return(1));

    ECUCertConnector ecuKeyManagerConnector(std::move(mockClientSocket));
    EXPECT_EQ(false, ecuKeyManagerConnector.storeKey(managerUID, alias));
}

TEST(ECUCertConnectorTests, storeKey_invalid_socket) {
    int32_t managerUID = 35;
    std::string alias = "test-alias";
    bool replyOperationRes = true;
    ECUCertRequestMessage copyKeyReqMsg(ECUCertRequest::STORE_KEY_REQ, pack(managerUID, alias));
    std::vector<uint8_t> message = copyKeyReqMsg.serialize();
    ECUCertReplyMessage copyKeyReplyMsg(ECUCertReply::STORE_KEY_REP, pack(replyOperationRes));

    auto mockClientSocket = std::make_unique<mock_Socket>();

    EXPECT_CALL(*mockClientSocket, connect(SOCKET_NAME))
        .WillRepeatedly(Return(false));

    EXPECT_CALL(*mockClientSocket, valid())
        .WillRepeatedly(Return(false));

    EXPECT_CALL(*mockClientSocket, write(message))
        .WillRepeatedly(Return(message.size()));

    EXPECT_CALL(*mockClientSocket, read())
            .WillRepeatedly(Return(copyKeyReplyMsg.serialize()));

    EXPECT_CALL(*mockClientSocket, getFileDescriptor())
        .WillRepeatedly(Return(1));

    ECUCertConnector ecuKeyManagerConnector(std::move(mockClientSocket));
    EXPECT_EQ(false, ecuKeyManagerConnector.storeKey(managerUID, alias));
}

TEST(ECUCertConnectorTests, storeKey_unpack_error) {
    int32_t managerUID = 35;
    int wrong_data = 333;
    std::string alias = "test-alias";
    bool replyOperationRes = true;
    ECUCertRequestMessage copyKeyReqMsg(ECUCertRequest::STORE_KEY_REQ, pack(managerUID, alias));
    std::vector<uint8_t> message = copyKeyReqMsg.serialize();
    ECUCertReplyMessage copyKeyReplyMsg(ECUCertReply::STORE_KEY_REP, pack(replyOperationRes,
                                                                          wrong_data));

    auto mockClientSocket = std::make_unique<mock_Socket>();

    EXPECT_CALL(*mockClientSocket, connect(SOCKET_NAME))
        .WillRepeatedly(Return(true));

    EXPECT_CALL(*mockClientSocket, valid())
        .WillRepeatedly(Return(true));

    EXPECT_CALL(*mockClientSocket, write(message))
        .WillRepeatedly(Return(message.size()));

    EXPECT_CALL(*mockClientSocket, read())
            .WillRepeatedly(Return(copyKeyReplyMsg.serialize()));

    EXPECT_CALL(*mockClientSocket, getFileDescriptor())
        .WillRepeatedly(Return(1));

    ECUCertConnector ecuKeyManagerConnector(std::move(mockClientSocket));
    EXPECT_EQ(false, ecuKeyManagerConnector.storeKey(managerUID, alias));
}

TEST(ECUCertConnectorTests, storeKey_reply_wrong_size) {
    int32_t managerUID = 35;
    std::string alias = "test-alias";
    bool replyOperationRes = true;
    ECUCertRequestMessage copyKeyReqMsg(ECUCertRequest::STORE_KEY_REQ, pack(managerUID, alias));
    std::vector<uint8_t> message = copyKeyReqMsg.serialize();
    ECUCertReplyMessage copyKeyReplyMsg(ECUCertReply::STORE_KEY_REP, pack(replyOperationRes));
    std::vector<uint8_t> rep1 = copyKeyReplyMsg.serialize();
    std::vector<uint8_t> rep2 = copyKeyReplyMsg.serialize();

    std::move(rep1.begin(), rep1.end(), std::back_inserter(rep2));
    auto mockClientSocket = std::make_unique<mock_Socket>();

    EXPECT_CALL(*mockClientSocket, connect(SOCKET_NAME))
        .WillRepeatedly(Return(true));

    EXPECT_CALL(*mockClientSocket, valid())
        .WillRepeatedly(Return(true));

    EXPECT_CALL(*mockClientSocket, write(message))
        .WillRepeatedly(Return(message.size()));

    EXPECT_CALL(*mockClientSocket, read())
            .WillRepeatedly(Return(rep2));

    EXPECT_CALL(*mockClientSocket, getFileDescriptor())
        .WillRepeatedly(Return(1));

    ECUCertConnector ecuKeyManagerConnector(std::move(mockClientSocket));
    EXPECT_EQ(false, ecuKeyManagerConnector.storeKey(managerUID, alias));
}


int main(int argc, char **argv) {
    testing::InitGoogleTest(&argc, argv);
    return RUN_ALL_TESTS();
}
