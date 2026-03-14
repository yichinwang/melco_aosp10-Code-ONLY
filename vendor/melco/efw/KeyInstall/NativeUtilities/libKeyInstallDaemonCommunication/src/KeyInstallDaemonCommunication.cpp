/* COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "KeyInstallDaemonCommunication.h"

#include <selinux/selinux.h>
#include <unistd.h>

#include "KeyInstallConnector.h"
#ifndef KI_DISABLE_LOGDOG
#include "KeyInstallDaemonCommunicationLogDog.h"
#endif
#include "Socket.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace libkeyinstalldaemoncommunication {


namespace {
bool getSEcontext(std::string& secContStr)
{
    bool res = true;
    char *secCont = nullptr;
    if (getcon(&secCont) < 0) {
        res = false;
        LOGW(GuardWrapperCon::getGuard().getLogger(),
            "Could not get SELinux context for PID: %d", static_cast<int>(getpid()));
    }
    if (secCont != nullptr){
        secContStr = secCont;
        freecon(secCont);
    }
    return res;
}
}

bool getKeyBlob(std::vector<uint8_t>& keyBlob)
{
    Socket socket;
    KeyInstallConnector connector(socket, getSEcontext);
    return connector.getKeyBlob(keyBlob);
}

bool getKeyBlob(const char *packageName, std::vector<uint8_t>& keyBlob)
{
    Socket socket;
    KeyInstallConnector connector(socket, getSEcontext);
    return connector.getKeyBlob(packageName, keyBlob);
}

int64_t getInstalledKeysStatus()
{
    Socket socket;
    KeyInstallConnector connector(socket, getSEcontext);
    return connector.getInstalledKeysStatus();
}

} // namespace libkeyinstalldaemoncommunication
} // namespace ahu
} // namespace mitsubishielectric
} // namespace com
