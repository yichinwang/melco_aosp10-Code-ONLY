/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "IGetPeerCon.h"
#include "DAuthDaemonLog.h"
#include <selinux/selinux.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dauth {

std::string PeerCon::getName(int fd)
{
    char *con = nullptr;
    std::string res;

    if (getpeercon(fd, &con) != -1)
    {
        std::string peer_name(con);
        freecon(con);
        res.assign(peer_name);
    }
    else
    {
        MLOGW(LogFuncId::DAUTH, GetPeerConFailed);
    }

    return res;
}

} /* namespace dauth */
} /* namespace ahu */
} /* namespace mitsubishielectric */
} /* namespace com */
