/**
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <algorithm>
#include <iostream>
#include <iterator>
#include <gtest/gtest.h>
#include <gmock/gmock.h>
#include <stdio.h>
#include <string.h>
#include <vector>

#include "KeyInstallConnector.h"
#include "KeyInstallDaemonCommunicationLogDog.h"
#include "mock/mock_Socket.h"

using namespace std;
using namespace com::mitsubishielectric::ahu::common;
using com::mitsubishielectric::ahu::libkeyinstalllogwrapper::LoggerType;
using com::mitsubishielectric::ahu::libkeyinstalldaemoncommunication::GuardWrapperCon;

using com::mitsubishielectric::ahu::libkeyinstalldaemoncommunication::KeyInstallConnector;
using com::mitsubishielectric::ahu::libkeyinstalldaemoncommunication::OemKeyManagerRequestMessage;
using com::mitsubishielectric::ahu::libkeyinstalldaemoncommunication::OemKeyManagerRequest;
using com::mitsubishielectric::ahu::libkeyinstalldaemoncommunication::OperationStatus;
using com::mitsubishielectric::ahu::libkeyinstalldaemoncommunication::OemKeyManagerReplyMessage;
using com::mitsubishielectric::ahu::libkeyinstalldaemoncommunication::OemKeyManagerReply;
using com::mitsubishielectric::ahu::libkeyinstalldaemoncommunication::CANStatus;
using com::mitsubishielectric::ahu::libkeyinstalldaemoncommunication::DiagCanStatus;
using com::mitsubishielectric::ahu::libkeyinstalldaemoncommunication::communicationErrorOffset;
using com::mitsubishielectric::ahu::libkeyinstalldaemoncommunication::kOemManagerSocketName;
using testing::Return;

bool getSeContextMock(std::string& secContStr)
{
    secContStr = "test_sec_context";
    return true;
}


TEST(KeyInstallConnectorTests, getKeyBlob_normal_flow_test) {
    std::string name = "test_sec_context";
    OemKeyManagerRequestMessage theOemKeyManagerRequestMessage(OemKeyManagerRequest::getKeyBlob, pack(name));
    std::vector<uint8_t> message = theOemKeyManagerRequestMessage.serialize();

    std::vector<uint8_t> keyBlob;
    keyBlob.push_back(10);
    keyBlob.push_back(20);
    keyBlob.push_back(30);

    std::vector<uint8_t> keyBlobRes;

    OemKeyManagerReplyMessage replyMsg(OemKeyManagerReply::getKeyBlob, pack(keyBlob));

    mock_Socket mockSocket;
    EXPECT_CALL(mockSocket, connect(kOemManagerSocketName))
        .WillRepeatedly(Return(true));

    EXPECT_CALL(mockSocket, valid())
        .WillRepeatedly(Return(true));

    EXPECT_CALL(mockSocket, write(message))
        .WillRepeatedly(Return(message.size()));

    EXPECT_CALL(mockSocket, read())
        .WillRepeatedly(Return(replyMsg.serialize()));

    EXPECT_CALL(mockSocket, getFileDescriptor())
        .WillRepeatedly(Return(1));

    KeyInstallConnector clientConnector(mockSocket, getSeContextMock);
    ASSERT_TRUE(clientConnector.getKeyBlob(keyBlobRes));

    EXPECT_EQ(10, keyBlobRes[0]);
    EXPECT_EQ(20, keyBlobRes[1]);
    EXPECT_EQ(30, keyBlobRes[2]);
}

TEST(KeyInstallConnectorTests, getKeyBlob_seLinuxFailed) {
    std::string name = "test_sec_context";
    OemKeyManagerRequestMessage theOemKeyManagerRequestMessage(OemKeyManagerRequest::getKeyBlob, pack(name));
    std::vector<uint8_t> message = theOemKeyManagerRequestMessage.serialize();

    std::vector<uint8_t> keyBlob;
    keyBlob.push_back(10);
    keyBlob.push_back(20);
    keyBlob.push_back(30);

    std::vector<uint8_t> keyBlobRes;

    OemKeyManagerReplyMessage replyMsg(OemKeyManagerReply::getKeyBlob, pack(keyBlob));

    mock_Socket mockSocket;
    EXPECT_CALL(mockSocket, connect(kOemManagerSocketName))
        .WillRepeatedly(Return(true));

    EXPECT_CALL(mockSocket, valid())
        .WillRepeatedly(Return(true));

    EXPECT_CALL(mockSocket, write(message))
        .WillRepeatedly(Return(message.size()));

    EXPECT_CALL(mockSocket, read())
        .WillRepeatedly(Return(replyMsg.serialize()));

    EXPECT_CALL(mockSocket, getFileDescriptor())
        .WillRepeatedly(Return(1));

    KeyInstallConnector clientConnector(mockSocket, [](std::string&) -> bool {return false;});
    EXPECT_FALSE(clientConnector.getKeyBlob(keyBlobRes));
}

TEST(KeyInstallConnectorTests, getKeyBlob_negative_test_1) {
    std::string name = "test_sec_context";
    OemKeyManagerRequestMessage theOemKeyManagerRequestMessage(OemKeyManagerRequest::getKeyBlob, pack(name));
    std::vector<uint8_t> message = theOemKeyManagerRequestMessage.serialize();

    std::vector<uint8_t> keyBlob;
    keyBlob.push_back(10);
    keyBlob.push_back(20);
    keyBlob.push_back(30);

    std::vector<uint8_t> keyBlobRes;

    OemKeyManagerReplyMessage replyMsg(OemKeyManagerReply::getKeyBlob, pack(keyBlob));

    mock_Socket mockSocket;
    EXPECT_CALL(mockSocket, connect(kOemManagerSocketName))
        .WillRepeatedly(Return(false));

    EXPECT_CALL(mockSocket, valid())
        .WillRepeatedly(Return(false));

    EXPECT_CALL(mockSocket, write(message))
        .WillRepeatedly(Return(message.size()));

    EXPECT_CALL(mockSocket, read())
        .WillRepeatedly(Return(replyMsg.serialize()));

    EXPECT_CALL(mockSocket, getFileDescriptor())
        .WillRepeatedly(Return(1));

    KeyInstallConnector clientConnector(mockSocket, getSeContextMock);
    EXPECT_EQ(false, clientConnector.getKeyBlob(keyBlobRes));
}

TEST(KeyInstallConnectorTests, getKeyBlob_negative_test_2) {
    std::string name = "test_sec_context";
    OemKeyManagerRequestMessage theOemKeyManagerRequestMessage(OemKeyManagerRequest::getKeyBlob, pack(name));
    std::vector<uint8_t> message = theOemKeyManagerRequestMessage.serialize();

    std::vector<uint8_t> keyBlob;
    keyBlob.push_back(10);
    keyBlob.push_back(20);
    keyBlob.push_back(30);

    std::vector<uint8_t> keyBlobRes;

    OemKeyManagerReplyMessage replyMsg(OemKeyManagerReply::getKeyBlob, pack(keyBlob));

    mock_Socket mockSocket;
    EXPECT_CALL(mockSocket, connect(kOemManagerSocketName))
        .WillRepeatedly(Return(true));

    EXPECT_CALL(mockSocket, valid())
        .WillRepeatedly(Return(true));

    EXPECT_CALL(mockSocket, write(message))
        .WillRepeatedly(Return(0));

    EXPECT_CALL(mockSocket, read())
        .WillRepeatedly(Return(replyMsg.serialize()));

    EXPECT_CALL(mockSocket, getFileDescriptor())
        .WillRepeatedly(Return(1));

    KeyInstallConnector clientConnector(mockSocket, getSeContextMock);
    EXPECT_EQ(false, clientConnector.getKeyBlob(keyBlobRes));
}

TEST(KeyInstallConnectorTests, getKeyBlob_negative_test_3) {
    std::string name = "test_sec_context";
    OemKeyManagerRequestMessage theOemKeyManagerRequestMessage(OemKeyManagerRequest::getKeyBlob, pack(name));
    std::vector<uint8_t> message = theOemKeyManagerRequestMessage.serialize();

    std::vector<uint8_t> keyBlob;
    keyBlob.push_back(10);
    keyBlob.push_back(20);
    keyBlob.push_back(30);

    std::vector<uint8_t> keyBlobRes;

    OemKeyManagerReplyMessage replyMsg(OemKeyManagerReply::Count, pack(keyBlob));

    mock_Socket mockSocket;
    EXPECT_CALL(mockSocket, connect(kOemManagerSocketName))
        .WillRepeatedly(Return(true));

    EXPECT_CALL(mockSocket, valid())
        .WillRepeatedly(Return(true));

    EXPECT_CALL(mockSocket, write(message))
        .WillRepeatedly(Return(message.size()));

    EXPECT_CALL(mockSocket, read())
        .WillRepeatedly(Return(replyMsg.serialize()));

    EXPECT_CALL(mockSocket, getFileDescriptor())
        .WillRepeatedly(Return(1));

    KeyInstallConnector clientConnector(mockSocket, getSeContextMock);
    EXPECT_EQ(false, clientConnector.getKeyBlob(keyBlobRes));
}

TEST(KeyInstallConnectorTests, getKeyBlob_errorTwoReplies) {
    std::string name = "test_sec_context";
    OemKeyManagerRequestMessage theOemKeyManagerRequestMessage(OemKeyManagerRequest::getKeyBlob, pack(name));
    std::vector<uint8_t> message = theOemKeyManagerRequestMessage.serialize();

    std::vector<uint8_t> keyBlob;
    keyBlob.push_back(10);
    keyBlob.push_back(20);
    keyBlob.push_back(30);

    std::vector<uint8_t> keyBlobRes;

    OemKeyManagerReplyMessage replyMsg1(OemKeyManagerReply::getKeyBlob, pack(keyBlob));
    OemKeyManagerReplyMessage replyMsg2(OemKeyManagerReply::getKeyBlob, pack(keyBlob));
    std::vector<uint8_t> replyMsg1_serialize = replyMsg1.serialize();
    std::vector<uint8_t> replyMsg2_serialize = replyMsg2.serialize();
    std::vector<uint8_t> replyMsg_serialize(replyMsg1_serialize);
    std::copy(replyMsg2_serialize.begin(), replyMsg2_serialize.end(), std::back_inserter(replyMsg_serialize));

    mock_Socket mockSocket;
    EXPECT_CALL(mockSocket, connect(kOemManagerSocketName))
        .WillRepeatedly(Return(true));

    EXPECT_CALL(mockSocket, valid())
        .WillRepeatedly(Return(true));

    EXPECT_CALL(mockSocket, write(message))
        .WillRepeatedly(Return(message.size()));

    EXPECT_CALL(mockSocket, read())
        .WillRepeatedly(Return(replyMsg_serialize));

    EXPECT_CALL(mockSocket, getFileDescriptor())
        .WillRepeatedly(Return(1));

    KeyInstallConnector clientConnector(mockSocket, getSeContextMock);
    EXPECT_FALSE(clientConnector.getKeyBlob(keyBlobRes));
}

TEST(KeyInstallConnectorTests, getKeyBlob_unpackError) {
    std::string name = "test_sec_context";
    OemKeyManagerRequestMessage theOemKeyManagerRequestMessage(OemKeyManagerRequest::getKeyBlob, pack(name));
    std::vector<uint8_t> message = theOemKeyManagerRequestMessage.serialize();

    std::vector<uint8_t> keyBlob;
    keyBlob.push_back(10);
    keyBlob.push_back(20);
    keyBlob.push_back(30);

    std::vector<uint8_t> keyBlobRes;

    OemKeyManagerReplyMessage replyMsg(OemKeyManagerReply::getKeyBlob, pack(keyBlob, keyBlob));

    mock_Socket mockSocket;
    EXPECT_CALL(mockSocket, connect(kOemManagerSocketName))
        .WillRepeatedly(Return(true));

    EXPECT_CALL(mockSocket, valid())
        .WillRepeatedly(Return(true));

    EXPECT_CALL(mockSocket, write(message))
        .WillRepeatedly(Return(message.size()));

    EXPECT_CALL(mockSocket, read())
        .WillRepeatedly(Return(replyMsg.serialize()));

    EXPECT_CALL(mockSocket, getFileDescriptor())
        .WillRepeatedly(Return(1));

    KeyInstallConnector clientConnector(mockSocket, getSeContextMock);
    ASSERT_FALSE(clientConnector.getKeyBlob(keyBlobRes));
}

TEST(KeyInstallConnectorTests, getKeyBlob_str_normal_flow_test) {
    std::string name = "test.client.name";
    OemKeyManagerRequestMessage theOemKeyManagerRequestMessage(OemKeyManagerRequest::getKeyBlob, pack(name));
    std::vector<uint8_t> message = theOemKeyManagerRequestMessage.serialize();

    std::vector<uint8_t> keyBlob;
    keyBlob.push_back(10);
    keyBlob.push_back(20);
    keyBlob.push_back(30);

    std::vector<uint8_t> keyBlobRes;

    OemKeyManagerReplyMessage replyMsg(OemKeyManagerReply::getKeyBlob, pack(keyBlob));

    mock_Socket mockSocket;
    EXPECT_CALL(mockSocket, connect(kOemManagerSocketName))
        .WillRepeatedly(Return(true));

    EXPECT_CALL(mockSocket, valid())
        .WillRepeatedly(Return(true));

    EXPECT_CALL(mockSocket, write(message))
        .WillRepeatedly(Return(message.size()));

    EXPECT_CALL(mockSocket, read())
        .WillRepeatedly(Return(replyMsg.serialize()));

    EXPECT_CALL(mockSocket, getFileDescriptor())
        .WillRepeatedly(Return(1));

    KeyInstallConnector clientConnector(mockSocket, getSeContextMock);
    EXPECT_EQ(true, clientConnector.getKeyBlob(name.c_str(), keyBlobRes));

    EXPECT_EQ(10, keyBlobRes[0]);
    EXPECT_EQ(20, keyBlobRes[1]);
    EXPECT_EQ(30, keyBlobRes[2]);
}

TEST(KeyInstallConnectorTests, getKeyBlob_str_negative_test_1) {
    std::string name = "test.client.name";
    OemKeyManagerRequestMessage theOemKeyManagerRequestMessage(OemKeyManagerRequest::getKeyBlob, pack(name));
    std::vector<uint8_t> message = theOemKeyManagerRequestMessage.serialize();

    std::vector<uint8_t> keyBlob;
    keyBlob.push_back(10);
    keyBlob.push_back(20);
    keyBlob.push_back(30);

    std::vector<uint8_t> keyBlobRes;

    OemKeyManagerReplyMessage replyMsg(OemKeyManagerReply::getKeyBlob, pack(keyBlob));

    mock_Socket mockSocket;
    EXPECT_CALL(mockSocket, connect(kOemManagerSocketName))
        .WillRepeatedly(Return(false));

    EXPECT_CALL(mockSocket, valid())
        .WillRepeatedly(Return(false));

    EXPECT_CALL(mockSocket, write(message))
        .WillRepeatedly(Return(message.size()));

    EXPECT_CALL(mockSocket, read())
        .WillRepeatedly(Return(replyMsg.serialize()));

    EXPECT_CALL(mockSocket, getFileDescriptor())
        .WillRepeatedly(Return(1));

    KeyInstallConnector clientConnector(mockSocket, getSeContextMock);
    EXPECT_EQ(false, clientConnector.getKeyBlob(name.c_str(), keyBlobRes));
}

TEST(KeyInstallConnectorTests, getKeyBlob_str_negative_test_2) {
    std::string name = "test.client.name";
    OemKeyManagerRequestMessage theOemKeyManagerRequestMessage(OemKeyManagerRequest::getKeyBlob, pack(name));
    std::vector<uint8_t> message = theOemKeyManagerRequestMessage.serialize();

    std::vector<uint8_t> keyBlob;
    keyBlob.push_back(10);
    keyBlob.push_back(20);
    keyBlob.push_back(30);

    std::vector<uint8_t> keyBlobRes;

    OemKeyManagerReplyMessage replyMsg(OemKeyManagerReply::getKeyBlob, pack(keyBlob));

    mock_Socket mockSocket;
    EXPECT_CALL(mockSocket, connect(kOemManagerSocketName))
        .WillRepeatedly(Return(true));

    EXPECT_CALL(mockSocket, valid())
        .WillRepeatedly(Return(true));

    EXPECT_CALL(mockSocket, write(message))
        .WillRepeatedly(Return(0));

    EXPECT_CALL(mockSocket, read())
        .WillRepeatedly(Return(replyMsg.serialize()));

    EXPECT_CALL(mockSocket, getFileDescriptor())
        .WillRepeatedly(Return(1));

    KeyInstallConnector clientConnector(mockSocket, getSeContextMock);
    EXPECT_EQ(false, clientConnector.getKeyBlob(name.c_str(), keyBlobRes));
}

TEST(KeyInstallConnectorTests, getKeyBlob_str_negative_test_3) {
    std::string name = "test.client.name";
    OemKeyManagerRequestMessage theOemKeyManagerRequestMessage(OemKeyManagerRequest::getKeyBlob, pack(name));
    std::vector<uint8_t> message = theOemKeyManagerRequestMessage.serialize();

    std::vector<uint8_t> keyBlob;
    keyBlob.push_back(10);
    keyBlob.push_back(20);
    keyBlob.push_back(30);

    std::vector<uint8_t> keyBlobRes;

    OemKeyManagerReplyMessage replyMsg(OemKeyManagerReply::Count, pack(keyBlob));

    mock_Socket mockSocket;
    EXPECT_CALL(mockSocket, connect(kOemManagerSocketName))
        .WillRepeatedly(Return(true));

    EXPECT_CALL(mockSocket, valid())
        .WillRepeatedly(Return(true));

    EXPECT_CALL(mockSocket, write(message))
        .WillRepeatedly(Return(message.size()));

    EXPECT_CALL(mockSocket, read())
        .WillRepeatedly(Return(replyMsg.serialize()));

    EXPECT_CALL(mockSocket, getFileDescriptor())
        .WillRepeatedly(Return(1));

    KeyInstallConnector clientConnector(mockSocket, getSeContextMock);
    EXPECT_EQ(false, clientConnector.getKeyBlob(name.c_str(), keyBlobRes));
}

TEST(KeyInstallConnectorTests, getInstalledKeysStatus_normal_flow_test) {
    OemKeyManagerRequestMessage getImportCertStatusReqMsg(OemKeyManagerRequest::getInstalledKeysStatus);
    std::vector<uint8_t> message = getImportCertStatusReqMsg.serialize();

    DiagCanStatus status;

    CANStatus rstatus;
    memset(&rstatus, 0, sizeof(CANStatus));
    rstatus.reserved[0] = 0x01;
    rstatus.reserved[1] = 0x02;
    rstatus.reserved[2] = 0xff;
    rstatus.reserved[3] = 0x25;
    rstatus.reserved[4] = 0xff;
    rstatus.reserved[5] = 0x55;
    rstatus.reserved[6] = 0xC3;
    rstatus.errcode = OperationStatus::OK;

    OemKeyManagerReplyMessage replyMsg(OemKeyManagerReply::getInstalledKeysStatus, pack(rstatus));

    mock_Socket mockSocket;
    EXPECT_CALL(mockSocket, connect(kOemManagerSocketName))
        .WillRepeatedly(Return(true));

    EXPECT_CALL(mockSocket, valid())
        .WillRepeatedly(Return(true));

    EXPECT_CALL(mockSocket, write(message))
        .WillRepeatedly(Return(message.size()));

    EXPECT_CALL(mockSocket, read())
        .WillRepeatedly(Return(replyMsg.serialize()));

    EXPECT_CALL(mockSocket, getFileDescriptor())
        .WillRepeatedly(Return(1));

    KeyInstallConnector clientConnector(mockSocket, getSeContextMock);
    status.canStatus = clientConnector.getInstalledKeysStatus();

    EXPECT_EQ(0x01, status.reserved[0]);
    EXPECT_EQ(0x02, status.reserved[1]);
    EXPECT_EQ(0xff, status.reserved[2]);
    EXPECT_EQ(0x25, status.reserved[3]);
    EXPECT_EQ(0xff, status.reserved[4]);
    EXPECT_EQ(0x55, status.reserved[5]);
    EXPECT_EQ(0xC3, status.reserved[6]);
    EXPECT_EQ((uint8_t)OperationStatus::OK, (uint8_t)status.reserved[7]);
}

TEST(KeyInstallConnectorTests, getInstalledKeysStatus_connection_with_oem_key_manager_not_established) {
    mock_Socket mockSocket;
    EXPECT_CALL(mockSocket, connect(kOemManagerSocketName))
        .WillRepeatedly(Return(false));

    EXPECT_CALL(mockSocket, valid())
        .WillRepeatedly(Return(false));

    KeyInstallConnector clientConnector(mockSocket, getSeContextMock);

    EXPECT_EQ(((int64_t)OperationStatus::DAEMON_COMMUNICATION_ERROR) << communicationErrorOffset, clientConnector.getInstalledKeysStatus());
}

TEST(KeyInstallConnectorTests, getInstalledKeysStatus_write_return_wrong_len) {
    OemKeyManagerRequestMessage getImportCertStatusReqMsg(OemKeyManagerRequest::getInstalledKeysStatus);
    std::vector<uint8_t> message = getImportCertStatusReqMsg.serialize();

    mock_Socket mockSocket;
    EXPECT_CALL(mockSocket, connect(kOemManagerSocketName))
        .WillRepeatedly(Return(true));

    EXPECT_CALL(mockSocket, valid())
        .WillRepeatedly(Return(true));

    EXPECT_CALL(mockSocket, write(message))
        .WillRepeatedly(Return(0));

    EXPECT_CALL(mockSocket, getFileDescriptor())
        .WillRepeatedly(Return(1));

    KeyInstallConnector clientConnector(mockSocket, getSeContextMock);
    EXPECT_EQ(((int64_t)OperationStatus::DAEMON_COMMUNICATION_ERROR) << communicationErrorOffset, clientConnector.getInstalledKeysStatus());
}

TEST(KeyInstallConnectorTests, getInstalledKeysStatus_receive_wrong_reply_from_daemon) {
    OemKeyManagerRequestMessage getImportCertStatusReqMsg(OemKeyManagerRequest::getInstalledKeysStatus);
    std::vector<uint8_t> message = getImportCertStatusReqMsg.serialize();

    CANStatus rstatus;
    memset(&rstatus, 0, sizeof(CANStatus));
    rstatus.reserved[0] = 0x01;
    rstatus.reserved[1] = 0x02;
    rstatus.reserved[2] = 0xff;
    rstatus.reserved[3] = 0x25;
    rstatus.reserved[4] = 0xff;
    rstatus.reserved[5] = 0x55;
    rstatus.reserved[6] = 0xC3;
    rstatus.errcode = OperationStatus::OK;

    OemKeyManagerReplyMessage replyMsg(OemKeyManagerReply::Count, pack(rstatus));

    mock_Socket mockSocket;
    EXPECT_CALL(mockSocket, connect(kOemManagerSocketName))
        .WillRepeatedly(Return(true));

    EXPECT_CALL(mockSocket, valid())
        .WillRepeatedly(Return(true));

    EXPECT_CALL(mockSocket, write(message))
        .WillRepeatedly(Return(message.size()));

    EXPECT_CALL(mockSocket, read())
        .WillRepeatedly(Return(replyMsg.serialize()));

    EXPECT_CALL(mockSocket, getFileDescriptor())
        .WillRepeatedly(Return(1));

    KeyInstallConnector clientConnector(mockSocket, getSeContextMock);
    EXPECT_EQ(((int64_t)OperationStatus::DAEMON_COMMUNICATION_ERROR) << communicationErrorOffset, clientConnector.getInstalledKeysStatus());
}

TEST(KeyInstallConnectorTests, getInstalledKeysStatus_unpack_error) {
    OemKeyManagerRequestMessage getImportCertStatusReqMsg(OemKeyManagerRequest::getInstalledKeysStatus);
    std::vector<uint8_t> message = getImportCertStatusReqMsg.serialize();

    CANStatus rstatus;
    memset(&rstatus, 0, sizeof(CANStatus));
    rstatus.reserved[0] = 0x01;
    rstatus.reserved[1] = 0x02;
    rstatus.reserved[2] = 0xff;
    rstatus.reserved[3] = 0x25;
    rstatus.reserved[4] = 0xff;
    rstatus.reserved[5] = 0x55;
    rstatus.reserved[6] = 0xC3;
    rstatus.errcode = OperationStatus::OK;

    OemKeyManagerReplyMessage replyMsg(OemKeyManagerReply::getInstalledKeysStatus, pack(rstatus, rstatus));

    mock_Socket mockSocket;
    EXPECT_CALL(mockSocket, connect(kOemManagerSocketName))
        .WillRepeatedly(Return(true));

    EXPECT_CALL(mockSocket, valid())
        .WillRepeatedly(Return(true));

    EXPECT_CALL(mockSocket, write(message))
        .WillRepeatedly(Return(message.size()));

    auto serialized = replyMsg.serialize();
    EXPECT_CALL(mockSocket, read())
            .WillRepeatedly(Return(serialized));

    EXPECT_CALL(mockSocket, getFileDescriptor())
        .WillRepeatedly(Return(1));

    KeyInstallConnector clientConnector(mockSocket, getSeContextMock);
    EXPECT_EQ(((int64_t)OperationStatus::DAEMON_COMMUNICATION_ERROR) << communicationErrorOffset, clientConnector.getInstalledKeysStatus());
}

TEST(KeyInstallConnectorTests, getInstalledKeysStatus_read_return_null) {
    OemKeyManagerRequestMessage getImportCertStatusReqMsg(OemKeyManagerRequest::getInstalledKeysStatus);
    std::vector<uint8_t> message = getImportCertStatusReqMsg.serialize();

    std::vector<uint8_t> data;

    mock_Socket mockSocket;
    EXPECT_CALL(mockSocket, connect(kOemManagerSocketName))
        .WillRepeatedly(Return(true));

    EXPECT_CALL(mockSocket, valid())
        .WillRepeatedly(Return(true));

    EXPECT_CALL(mockSocket, write(message))
        .WillRepeatedly(Return(message.size()));

    EXPECT_CALL(mockSocket, read())
        .WillRepeatedly(Return(data));

    EXPECT_CALL(mockSocket, getFileDescriptor())
        .WillRepeatedly(Return(1));

    KeyInstallConnector clientConnector(mockSocket, getSeContextMock);
    EXPECT_EQ(((int64_t)OperationStatus::DAEMON_COMMUNICATION_ERROR) << communicationErrorOffset, clientConnector.getInstalledKeysStatus());
}

TEST(KeyInstallConnectorTests, getInstalledKeysStatus_receive_two_reply) {
    OemKeyManagerRequestMessage getImportCertStatusReqMsg(OemKeyManagerRequest::getInstalledKeysStatus);
    std::vector<uint8_t> message = getImportCertStatusReqMsg.serialize();

    CANStatus rstatus;
    memset(&rstatus, 0, sizeof(CANStatus));
    rstatus.reserved[0] = 0x01;
    rstatus.reserved[1] = 0x02;
    rstatus.reserved[2] = 0xff;
    rstatus.reserved[3] = 0x25;
    rstatus.reserved[4] = 0xff;
    rstatus.reserved[5] = 0x55;
    rstatus.reserved[6] = 0xC3;
    rstatus.errcode = OperationStatus::OK;

    OemKeyManagerReplyMessage replyMsg1(OemKeyManagerReply::getInstalledKeysStatus, pack(rstatus));
    OemKeyManagerReplyMessage replyMsg2(OemKeyManagerReply::getInstalledKeysStatus, pack(rstatus));

    mock_Socket mockSocket;
    EXPECT_CALL(mockSocket, connect(kOemManagerSocketName))
        .WillRepeatedly(Return(true));

    EXPECT_CALL(mockSocket, valid())
        .WillRepeatedly(Return(true));

    EXPECT_CALL(mockSocket, write(message))
        .WillRepeatedly(Return(message.size()));

    EXPECT_CALL(mockSocket, getFileDescriptor())
        .WillRepeatedly(Return(1));

    std::vector<uint8_t> replyMsg1_serialize = replyMsg1.serialize();
    std::vector<uint8_t> replyMsg2_serialize = replyMsg2.serialize();
    std::vector<uint8_t> replyMsg_serialize(replyMsg1_serialize);

    std::copy(replyMsg2_serialize.begin(), replyMsg2_serialize.end(), std::back_inserter(replyMsg_serialize));

    EXPECT_CALL(mockSocket, read())
        .WillRepeatedly(Return(replyMsg_serialize));

    KeyInstallConnector clientConnector(mockSocket, getSeContextMock);
    EXPECT_EQ(((int64_t)OperationStatus::DAEMON_COMMUNICATION_ERROR) << communicationErrorOffset, clientConnector.getInstalledKeysStatus());
}

int main(int argc, char **argv) {
    GuardWrapperCon::getGuard().getLogger()->setType(LoggerType::NONE);
    testing::InitGoogleTest(&argc, argv);
    return RUN_ALL_TESTS();
}
