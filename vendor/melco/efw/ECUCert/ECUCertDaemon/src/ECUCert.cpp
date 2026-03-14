/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ECUCert.h"
#include "ECUCertLog.h"
#include "IFileOperations.h"
#include "FileOperations.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace ecucert {

using com::mitsubishielectric::ahu::libecucertcommon::ECUCertRequest;
using com::mitsubishielectric::ahu::libecucertcommon::ECUCertRequestMessage;
using com::mitsubishielectric::ahu::libecucertcommon::ECUCertRequestMessageParser;
using com::mitsubishielectric::ahu::libecucertcommon::ECUCertReply;
using com::mitsubishielectric::ahu::libecucertcommon::ECUCertReplyMessage;

const std::string socketName = "ecucert";

ECUCert::ECUCert()
{
    mServerSocket = std::make_unique<common::ServerSocket>(
        socketName,
        std::unordered_set<std::string>{"u:r:ecucertservice_app:s0"});
    std::unique_ptr<IFileOperations> fileOperations = std::make_unique<FileOperations>();
    mKeyOperations = std::make_unique<KeyOperations>(std::move(fileOperations));
}

ECUCert::~ECUCert()
{
    stop();
}

void ECUCert::start()
{
    mServerSocket->start(std::bind(&ECUCert::onClientConnected , this, std::placeholders::_1),
                         std::bind(&ECUCert::onClientDisconnected, this, std::placeholders::_1),
                         std::bind(&ECUCert::onDataReceived , this, std::placeholders::_1));
    MLOGD(ecucert_daemon, Start);
}

void ECUCert::stop()
{
    if (mServerSocket)
    {
        mServerSocket->stop();
    }
    MLOGD(ecucert_daemon, Stop);
}

void ECUCert::onClientConnected(std::shared_ptr<common::Socket> socket)
{
    (void)socket;
    MLOGD(ecucert_daemon, OnClientConnected);
}

void ECUCert::onClientDisconnected(std::shared_ptr<common::Socket> socket)
{
    (void)socket;
     MLOGD(ecucert_daemon, OnClientDisconnected);
}

void ECUCert::onDataReceived(std::shared_ptr<common::Socket> socket)
{
    auto data     = socket->readAll();
    ECUCertRequestMessageParser parser;
    auto messages = parser.parse(data);
    for (auto i = messages.begin(); i != messages.end(); ++i)
    {
        switch (i->type())
        {
            case ECUCertRequest::COPY_KEY_REQ:
            {
                MLOGD(ecucert_daemon, Received, "copyKeyReq");
                handleCopyKeyReq(i->data(), socket);
                break;
            }
            case ECUCertRequest::RESTORE_KEY_REQ:
            {
                MLOGD(ecucert_daemon, Received, "restoreKeyReq");
                handleRestoreKeyReq(i->data(), socket);
                break;
            }
            case ECUCertRequest::STORE_KEY_REQ:
            {
                MLOGD(ecucert_daemon, Received, "storeKeyReq");
                handleStoreKeyReq(i->data(), socket);
                break;
            }
            case ECUCertRequest::REMOVE_KEY_REQ:
            {
                MLOGD(ecucert_daemon, Received, "removeKeyReq");
                handleRemoveKeyReq(i->data(), socket);
                break;
            }
            default:
            {
                MLOGD(ecucert_daemon, DefaultCase);
                break;
            }
        }
    }
}

void ECUCert::handleCopyKeyReq(const std::vector<uint8_t>& data,
                               std::shared_ptr<common::Socket> socket) const
{
    int appUID = 0, keyUID = 0;
    std::string alias;
    bool operationRes = false;
    if (common::unpack(data, appUID, keyUID, alias) == data.cend())
    {
        operationRes = mKeyOperations->copyKey(appUID, keyUID, alias);
    }
    ECUCertReplyMessage copyKeyReplyMsg(ECUCertReply::COPY_KEY_REP, common::pack(operationRes));
    std::vector<uint8_t> message = copyKeyReplyMsg.serialize();
    sendRes(message, socket);
}

void ECUCert::handleRestoreKeyReq(const std::vector<uint8_t>& data,
                                  std::shared_ptr<common::Socket> socket) const
{
    int keyUID = 0;
    std::string alias;
    bool operationRes = false;
    if (common::unpack(data, keyUID, alias) == data.cend())
    {
        operationRes = mKeyOperations->restoreKey(keyUID, alias);
    }
    ECUCertReplyMessage restoreKeyReplyMsg(ECUCertReply::RESTORE_KEY_REP,
                                           common::pack(operationRes));
    std::vector<uint8_t> message = restoreKeyReplyMsg.serialize();
    sendRes(message, socket);
}

void ECUCert::handleStoreKeyReq(const std::vector<uint8_t>& data,
                                std::shared_ptr<common::Socket> socket) const
{
    int keyUID = 0;
    std::string alias;
    bool operationRes = false;
    if (common::unpack(data, keyUID, alias) == data.cend())
    {
        operationRes = mKeyOperations->storeKey(keyUID, alias);
    }
    ECUCertReplyMessage storeKeyReplyMsg(ECUCertReply::STORE_KEY_REP,
                                         common::pack(operationRes));
    std::vector<uint8_t> message = storeKeyReplyMsg.serialize();
    sendRes(message, socket);
}

void ECUCert::handleRemoveKeyReq(const std::vector<uint8_t>& data,
                                std::shared_ptr<common::Socket> socket) const
{
    int keyUID = 0;
    std::string alias;
    bool removeBackupRequired;
    if (common::unpack(data, keyUID, alias, removeBackupRequired) == data.cend())
    {
         mKeyOperations->removeKey(keyUID, alias, removeBackupRequired);
    }
    ECUCertReplyMessage removeKeyReplyMsg(ECUCertReply::REMOVE_KEY_REP,
                                          common::pack(true));
    std::vector<uint8_t> message = removeKeyReplyMsg.serialize();
    sendRes(message, socket);
}

void ECUCert::sendRes(const std::vector<uint8_t>& message,
                      std::shared_ptr<common::Socket> socket) const
{
    int len = socket->write(message);
    if ((int)message.size() != len)
    {
        MLOGD(ecucert_daemon, SocketWriteError);
    }
}

} // ecucert
} // ahu
} // mitsubishielectric
} // com

