/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <sstream>

#include "SecNotifier.h"
#include "IClientMgr.h"
#include "IAuthData.h"
#include "DAuthDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dauth {

SecNotifier::SecNotifier(std::shared_ptr<IClientMgr> aMgr,
                         std::shared_ptr<IFileSystemOperations> aFso)
    : m_clientMgr(aMgr)
    , mFso(aFso)
{
}

void SecNotifier::setAuthData(std::unique_ptr<IAuthData> anAuthData)
{
    removeAuthData();
    m_authData = std::move(anAuthData);
}

void SecNotifier::removeAuthData()
{
    MLOGD(LogFuncId::DAUTH, AuthDataRemovedFromMemory);
    m_authData.reset();
}

void SecNotifier::sendNotificationOn(const std::string& aClient)
{
    DAuthMessageType msgType = SECURITYFUNCTIONON;

    if (m_authData != nullptr)
    {
        bool msgSent = false;

        if (aClient.empty())
        {
            auto allClients = m_clientMgr->getAllClients();
            MLOGD(LogFuncId::DAUTH, ClientsAmount, allClients.size());

            for (const auto& [name, socket]: allClients)
            {
                if (m_authData->isRelevant(name))
                {
                    msgSent |= sendNotification(socket, name, msgType);
                }
            }
        }
        else
        {
            if (m_authData->isRelevant(aClient))
            {
                auto client = m_clientMgr->getClient(aClient);
                msgSent |= sendNotification(client, aClient, msgType);
            }
        }

        if (msgSent)
        {
            incrementSequenceId();
        }
    }
}

void SecNotifier::sendNotificationOff()
{
    bool msgSent = false;
    DAuthMessageType msgType = SECURITYFUNCTIONOFF;

    auto allClients = m_clientMgr->getAllClients();
    MLOGD(LogFuncId::DAUTH, ClientsAmount, allClients.size());
    for (const auto& i: allClients)
    {
        msgSent |= sendNotification(i.second, i.first, msgType);
    }

    if (msgSent)
    {
        incrementSequenceId();
    }
}

void SecNotifier::sendRelevantNotification(const std::string& aClient)
{
    bool msgSent = false;

    if (aClient.empty())
    {
        auto allClients = m_clientMgr->getAllClients();

        for (const auto& [name, socket]: allClients)
        {
            DAuthMessageType msgType = SECURITYFUNCTIONOFF;
            if (m_authData != nullptr && m_authData->isRelevant(name))
            {
                msgType = SECURITYFUNCTIONON;
            }
            msgSent |= sendNotification(socket, name, msgType);
        }
    }
    else
    {
        DAuthMessageType msgType = SECURITYFUNCTIONOFF;
        if (m_authData != nullptr && m_authData->isRelevant(aClient))
        {
            msgType = SECURITYFUNCTIONON;
        }
        auto socket = m_clientMgr->getClient(aClient);
        msgSent |= sendNotification(socket, aClient, msgType);
    }

    if (msgSent)
    {
        incrementSequenceId();
    }
}


bool SecNotifier::sendNotification(const std::shared_ptr<common::Socket>& socket,
                                   const std::string& name, const DAuthMessageType msgType) const
{
    bool msgSent = false;
    DAuthMessageContent cnt;
    cnt.seqId = mSeqId;
    if (socket.get() != nullptr)
    {
        DAuthMessage msg(msgType, common::pack(cnt));
        socket->write(msg.serialize());
        msgSent = true;
        if (msgType == DAuthMessageType::SECURITYFUNCTIONON)
        {
            MLOGD(LogFuncId::DAUTH, MessageSent,
                  padLogParameter(name.c_str(), CLIENT_NAME_LEN),
                  socket->getFileDescriptor(), "ON ", mSeqId);
        }
        else
        {
            MLOGD(LogFuncId::DAUTH, MessageSent,
                  padLogParameter(name.c_str(), CLIENT_NAME_LEN),
                  socket->getFileDescriptor(), "OFF", mSeqId);
        }
    }
    return msgSent;
}

void SecNotifier::incrementSequenceId()
{
    if (mSeqId < UINT32_MAX)
    {
        mSeqId++;
        storeSequenceId();
        MLOGD(LogFuncId::DAUTH, SeqIdIncrement, mSeqId);
    }
    else
    {
        MLOGD(LogFuncId::DAUTH, MaxSeqId, mSeqId);
    }
}

void SecNotifier::loadSequenceId()
{
    FileData data;
    IOErrorCode res = mFso->getFileContent(SEQ_ID_PATH, data);
    if (res == IOErrorCode::OK)
    {
        std::istringstream convertor(std::string(data.begin(), data.end()));
        convertor >> mSeqId;

        if (convertor.fail())
        {
            mSeqId = 0;
            MLOGW(LogFuncId::DAUTH, SeqIdConvertionFail);
        }
    }
    else
    {
        mSeqId = 0;
        MLOGW(LogFuncId::DAUTH, SeqIdLoadFail, static_cast<int>(res));
    }

    MLOGD(LogFuncId::DAUTH, SeqIdLoadSuccess, mSeqId);
}

void SecNotifier::resetSequenceId()
{
    mSeqId = 0;
    storeSequenceId();
}

void SecNotifier::storeSequenceId() const
{
    std::stringstream ss;
    std::string data;

    ss << mSeqId;
    ss >> data;
    IOErrorCode res = mFso->putFileContent(SEQ_ID_PATH,
                                           std::vector<uint8_t>(data.begin(), data.end()));
    if (res != IOErrorCode::OK)
    {
        MLOGW(LogFuncId::DAUTH, SeqIdStoreFail, static_cast<int>(res));
    }
}

} /* namespace dauth */
} /* namespace ahu */
} /* namespace mitsubishielectric */
} /* namespace com */
