/**
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ECUCertConnector.h"
#include "ECUCertConnectorLog.h"

#include <sys/time.h>
#include <sys/types.h>
#include <sys/socket.h>

#include <vector>
#include <thread>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace libecucertconnector {

using com::mitsubishielectric::ahu::libecucertcommon::ECUCertRequest;
using com::mitsubishielectric::ahu::libecucertcommon::ECUCertRequestMessage;
using com::mitsubishielectric::ahu::libecucertcommon::ECUCertReply;
using com::mitsubishielectric::ahu::libecucertcommon::ECUCertReplyMessageParser;
using com::mitsubishielectric::ahu::libecucertcommon::ECUCertReplyMessage;

namespace {
//TODO: please replace socket name to actual name
const std::string SOCKET_NAME = "ecucert";
const int TIMEOUT_IN_SECONDS = 5;

using namespace std::chrono_literals;

#ifndef UNIT_TEST
const auto SOCKET_WAIT_SLEEP = 100ms;
#endif
}

ECUCertConnector::ECUCertConnector(std::unique_ptr<common::Socket> clientSocket)
{
    InitializeECUCertLibLogMessages();
    mSocket = std::move(clientSocket);
    int timeleft = 20000;
    while (timeleft > 0)
    {
        if (mSocket->connect(SOCKET_NAME))
        {
            setSocketTimeout();
            MLOGD(LogFuncId::ECUCERT_LIB, ConnectionEstablished);
            break;
        }
        else
        {
            timeleft -= 100;
            if (timeleft <= 0)
            {
                MLOGW(LogFuncId::ECUCERT_LIB, ConnectionNotEstablished);
            }
#ifndef UNIT_TEST
            std::this_thread::sleep_for(SOCKET_WAIT_SLEEP);
#endif
        }
    }
}

ECUCertConnector::~ECUCertConnector()
{
    TerminateECUCertLibLogMessages();
}

bool ECUCertConnector::copyKey(const int32_t appUID, const int32_t managerUID,
                                     const std::string& alias) const
{
    bool result = true;

    if (!mSocket->valid())
    {
        result = false;
        MLOGW(LogFuncId::ECUCERT_LIB, InvalidSocket);
    }

    if (result)
    {
        if (!sendReq(ECUCertRequest::COPY_KEY_REQ, appUID, managerUID, alias, false))
        {
            MLOGD(LogFuncId::ECUCERT_LIB, ReqNotSent, "COPY_KEY_REQ");
            result = false;
        }
    }

    if (result)
    {
        bool replyOperationRes;
        std::string replyCsr = "";
        if (receiveReply(ECUCertReply::COPY_KEY_REP, replyOperationRes))
        {
            result = replyOperationRes;
        }
        else
        {
            MLOGD(LogFuncId::ECUCERT_LIB, ReplyNotReceived, "COPY_KEY_REP");
            result = false;
        }
    }
    return result;
}

bool ECUCertConnector::restoreKey(const int32_t managerUID, const std::string& alias) const
{
    bool result = true;

    if (!mSocket->valid())
    {
        result = false;
        MLOGW(LogFuncId::ECUCERT_LIB, InvalidSocket);
    }

    if (result)
    {
        if (!sendReq(ECUCertRequest::RESTORE_KEY_REQ, 0, managerUID, alias, false))
        {
            MLOGD(LogFuncId::ECUCERT_LIB, ReqNotSent, "RESTORE_KEY_REQ");
            result = false;
        }
    }

    if (result)
    {
        bool replyOperationRes;
        std::string replyCsr = "";
        if (receiveReply(ECUCertReply::RESTORE_KEY_REP, replyOperationRes))
        {
            result = replyOperationRes;
        }
        else
        {
            MLOGD(LogFuncId::ECUCERT_LIB, ReplyNotReceived, "RESTORE_KEY_REP");
            result = false;
        }
    }
    return result;
}

bool ECUCertConnector::storeKey(const int32_t managerUID, const std::string& alias) const
{
    bool result = true;

    if (!mSocket->valid())
    {
        result = false;
        MLOGW(LogFuncId::ECUCERT_LIB, InvalidSocket);
    }

    if (result)
    {
        if (!sendReq(ECUCertRequest::STORE_KEY_REQ, 0, managerUID, alias, false))
        {
            MLOGD(LogFuncId::ECUCERT_LIB, ReqNotSent, "STORE_KEY_REQ");
            result = false;
        }
    }

    if (result)
    {
        bool replyOperationRes;
        std::string replyCsr = "";
        if (receiveReply(ECUCertReply::STORE_KEY_REP, replyOperationRes))
        {
            result = replyOperationRes;
        }
        else
        {
            MLOGD(LogFuncId::ECUCERT_LIB, ReplyNotReceived, "STORE_KEY_REP");
            result = false;
        }
    }
    return result;
}

bool ECUCertConnector::removeKey(const int32_t managerUID, const std::string& alias,
            const bool removeBackupRequired) const
{
    bool result = true;

    if (!mSocket->valid())
    {
        result = false;
        MLOGW(LogFuncId::ECUCERT_LIB, InvalidSocket);
    }

    if (result)
    {
        if (!sendReq(ECUCertRequest::REMOVE_KEY_REQ, 0, managerUID, alias, removeBackupRequired))
        {
            MLOGD(LogFuncId::ECUCERT_LIB, ReqNotSent, "REMOVE_KEY_REQ");
            result = false;
        }
    }

    if (result)
    {
        bool replyOperationRes;
        if (receiveReply(ECUCertReply::REMOVE_KEY_REP, replyOperationRes))
        {
            result = replyOperationRes;
        }
        else
        {
            MLOGD(LogFuncId::ECUCERT_LIB, ReplyNotReceived, "REMOVE_KEY_REP");
            result = false;
        }
    }
    return result;
}

bool ECUCertConnector::sendReq(ECUCertRequest reqType,
                                     const int32_t appUID,
                                     const int32_t managerUID,
                                     const std::string& alias,
                                     const bool removeBackupRequired) const
{
    bool result = true;
    std::vector<uint8_t> msgData;

    switch (reqType)
    {
        case ECUCertRequest::COPY_KEY_REQ:
            msgData = common::pack(appUID, managerUID, alias);
            break;
        case ECUCertRequest::RESTORE_KEY_REQ:
        case ECUCertRequest::STORE_KEY_REQ:
            msgData = common::pack(managerUID, alias);
            break;
        case ECUCertRequest::REMOVE_KEY_REQ:
            msgData = common::pack(managerUID, alias, removeBackupRequired);
            break;
        default:
            break;
    }

    ECUCertRequestMessage ecuKeymanagerReqMsg(reqType, msgData);
    std::vector<uint8_t> message = ecuKeymanagerReqMsg.serialize();
    const size_t len = mSocket->write(message);
    if (message.size() != len)
    {
        MLOGW(LogFuncId::ECUCERT_LIB, RequestToDaemonNotSent);
        result = false;
    }

    return result;
}

bool ECUCertConnector::receiveReply(const ECUCertReply replyType, bool& operationRes) const
{
    bool result = false;
    ECUCertReplyMessageParser ecuKeymanagerReplyParser;
    std::vector<uint8_t> data = mSocket->read();
    std::vector<ECUCertReplyMessage> messages = ecuKeymanagerReplyParser.parse(data);
    if (messages.size() == 1U)
    {
        if(messages[0U].type() == replyType)
        {
            switch (messages[0U].type())
            {
                case ECUCertReply::COPY_KEY_REP:
                case ECUCertReply::RESTORE_KEY_REP:
                case ECUCertReply::STORE_KEY_REP:
                case ECUCertReply::REMOVE_KEY_REP:
                    if (unpackOperationRes(messages[0U].data(), operationRes))
                    {
                        result = true;
                    }
                    else
                    {
                        MLOGW(LogFuncId::ECUCERT_LIB, OperationResultNotReceived);
                    }
                    break;
                default:
                    MLOGW(LogFuncId::ECUCERT_LIB, UnknownReply);
                    break;
            }
        }
        else
        {
            MLOGW(LogFuncId::ECUCERT_LIB, WrongReply);
        }
    }
    else
    {
        MLOGW(LogFuncId::ECUCERT_LIB, WrongPackageSize);
    }
    return result;
}

bool ECUCertConnector::unpackOperationRes(const std::vector<uint8_t>& data,
                                                bool& operationRes) const
{
    bool result = false;
    if (common::unpack(data, operationRes) == data.cend())
    {
        result = true;
    }
    return result;
}

bool ECUCertConnector::unpackCsr(const std::vector<uint8_t>& data, std::string& csr) const
{
    bool result = false;
    if (common::unpack(data, csr) == data.cend())
    {
        result = true;
    }
    return result;
}

void ECUCertConnector::setSocketTimeout() const
{
    struct timeval tv;
    tv.tv_sec = TIMEOUT_IN_SECONDS;
    tv.tv_usec = 0;
    setsockopt(mSocket->getFileDescriptor(), SOL_SOCKET, SO_RCVTIMEO,
               reinterpret_cast<const void *>(&tv), sizeof(tv));
}

} // namespace libecucertconnector
} // namespace ahu
} // namespace mitsubishielectric
} // namespace com

