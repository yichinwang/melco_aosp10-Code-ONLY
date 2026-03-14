/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ServerSocketImpl.h"
#include "DAuthDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dauth {

ServerSocketImpl::ServerSocketImpl(
    std::shared_ptr<IClientMgr> aClient,
    std::shared_ptr<ISecNotifier> secNotifier,
    std::unique_ptr<IPeerCon> peerCon)
    : m_clientMgr(aClient),
      m_secNotifier(secNotifier),
      m_peer_con(std::move(peerCon)),
      m_socket(std::make_unique<common::ServerSocket>(DAUTH_SOCK_NAME,
                                        std::unordered_set<std::string>{
#ifdef DAUTH_TEST
                                            SE_CTX_DAUTH_TEST,
                                            SE_CTX_DAUTH_TEST_JAVA,
#endif
                                            SE_CTX_TPAPPLOGGERD,
                                            SE_CTX_LOGDOGD,
                                            SE_CTX_LOGGERSERVICE,
                                            SE_CTX_SYSTEMSETTINGSERVICE,
                                            SE_CTX_UCONNECTSERVICE,
                                            SE_CTX_ALEXAADAPTERSERVICE,
                                            SE_CTX_DEALERMODEHMI
                                        }, nullptr, nullptr))
{
}

void ServerSocketImpl::start()
{
    m_thread = std::make_unique<std::thread>([&](){
        m_socket->start(
            std::bind(&ServerSocketImpl::onConnect,    this, std::placeholders::_1),
            std::bind(&ServerSocketImpl::onDisconnect, this, std::placeholders::_1),
            nullptr);
    });
    MLOGD(LogFuncId::DAUTH, SocketOpened);
}

void ServerSocketImpl::stop()
{
    MLOGD(LogFuncId::DAUTH, SocketClosed);
    m_socket->stop();
    m_thread->join();
}

bool ServerSocketImpl::onConnect(std::shared_ptr<common::Socket> s)
{
    bool res = false;
    int fd = s->getFileDescriptor();
    const std::string name = m_peer_con->getName(fd);
    MLOGD(LogFuncId::DAUTH, ClientConnected, padLogParameter(name.c_str(), CLIENT_NAME_LEN), fd);
    if (name.empty() == false)
    {
        res = m_clientMgr->addClient(s, name);
        m_secNotifier->sendRelevantNotification(name);
    }
    return res;
}

void ServerSocketImpl::onDisconnect(std::shared_ptr<common::Socket> s)
{
    int fd = s->getFileDescriptor();
    const std::string name = m_peer_con->getName(fd);
    MLOGD(LogFuncId::DAUTH, ClientDisconnected, padLogParameter(name.c_str(), CLIENT_NAME_LEN), fd);
    if (name.empty() == false)
    {
        m_clientMgr->removeClient(s);
    }
}

} /* namespace dauth */
} /* namespace ahu */
} /* namespace mitsubishielectric */
} /* namespace com */
