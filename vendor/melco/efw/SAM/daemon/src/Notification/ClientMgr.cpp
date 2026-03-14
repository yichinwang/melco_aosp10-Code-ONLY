/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ClientMgr.h"
#include "DAuthDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dauth {

bool ClientMgr::addClient(std::shared_ptr<common::Socket> s, const std::string& name)
{
    bool result;
    auto oldConnection = m_clients.find(name);
    std::pair<std::string, std::shared_ptr<common::Socket>> client = std::make_pair(name, s);

    if (oldConnection != m_clients.end())
    {
        m_clients.erase(oldConnection);
        MLOGD(LogFuncId::DAUTH, ClientOverwrite,
              padLogParameter(oldConnection->first.c_str(), CLIENT_NAME_LEN),
              oldConnection->second->getFileDescriptor(), s->getFileDescriptor());
    }
    result = m_clients.insert(client).second;

    return result;
}

void ClientMgr::removeClient(std::shared_ptr<common::Socket> s)
{
    for(auto i = m_clients.begin(); i != m_clients.end(); ++i)
    {
        if (i->second == s)
        {
            m_clients.erase(i);
            break ;
        }
    }
}

std::shared_ptr<common::Socket> ClientMgr::getClient(const std::string& name) const
{
    std::shared_ptr<common::Socket> s(nullptr);
    auto client = m_clients.find(name);
    if (client != m_clients.end())
    {
        s = client->second;
    }
    return s;
}

const std::map<std::string, std::shared_ptr<common::Socket>>&
ClientMgr::getAllClients() const
{
    return m_clients;
}

} /* namespace dauth */
} /* namespace ahu */
} /* namespace mitsubishielectric */
} /* namespace com */
