/* COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <sys/time.h>
#include <sys/types.h>
#include <sys/socket.h>

#include "KeyInstallConnector.h"
#include "libMelcoCommon.h"
#include "KeyInstallDaemonCommunicationLogDog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace libkeyinstalldaemoncommunication {

using com::mitsubishielectric::ahu::libkeyinstalldaemoncommunication::OemKeyManagerRequest;
using com::mitsubishielectric::ahu::libkeyinstalldaemoncommunication::OemKeyManagerReply;
using com::mitsubishielectric::ahu::libkeyinstalldaemoncommunication::CANStatus;
using com::mitsubishielectric::ahu::libkeyinstalldaemoncommunication::OemKeyManagerRequestMessage;
using com::mitsubishielectric::ahu::libkeyinstalldaemoncommunication::OemKeyManagerReplyMessage;
using com::mitsubishielectric::ahu::libkeyinstalldaemoncommunication::OemKeyManagerReplyMessageParser;
using com::mitsubishielectric::ahu::libkeyinstalldaemoncommunication::OemKeyManagerReplyMessage;
using com::mitsubishielectric::ahu::libkeyinstalldaemoncommunication::OperationStatus;
using com::mitsubishielectric::ahu::common::Socket;

using libkeyinstalllogwrapper::Logger;


namespace {
constexpr int timeoutInSeconds = 5;
constexpr int reservedByte0 = 0;
constexpr int reservedByte1 = 1;
constexpr int reservedByte2 = 2;
constexpr int reservedByte3 = 3;
constexpr int reservedByte4 = 4;
constexpr int reservedByte5 = 5;
constexpr int reservedByte6 = 6;
constexpr int errorcodeByte = 7;

int64_t canStatusToLong(CANStatus& status)
{
    DiagCanStatus res;
    res.reserved[errorcodeByte] = (uint8_t)status.errcode;
    res.reserved[reservedByte6] = status.reserved[reservedByte6];
    res.reserved[reservedByte5] = status.reserved[reservedByte5];
    res.reserved[reservedByte4] = status.reserved[reservedByte4];
    res.reserved[reservedByte3] = status.reserved[reservedByte3];
    res.reserved[reservedByte2] = status.reserved[reservedByte2];
    res.reserved[reservedByte1] = status.reserved[reservedByte1];
    res.reserved[reservedByte0] = status.reserved[reservedByte0];
    return res.canStatus;
}

}

KeyInstallConnector::KeyInstallConnector(Socket& socket, SeLinuxContextGetter seLinuxContextGetter)
    : mSocket(socket), mSeLinuxContextGetter(seLinuxContextGetter)
{
    LOGD(GuardWrapperCon::getGuard().getLogger(), "KeyInstallConnector started");
    if (mSocket.connect(kOemManagerSocketName))
    {
        LOGD(GuardWrapperCon::getGuard().getLogger(), "Connection established");
    }
    else
    {
        LOGW(GuardWrapperCon::getGuard().getLogger(), "Connection not established");
    }
}

KeyInstallConnector::~KeyInstallConnector()
{
    LOGD(GuardWrapperCon::getGuard().getLogger(), "KeyInstallConnector stopped");
}

template <>
bool KeyInstallConnector::sendReq(OemKeyManagerRequest reqType) const
{
    bool result = false;
    OemKeyManagerRequestMessage theReqMsg(reqType);
    std::vector<uint8_t> message = theReqMsg.serialize();
    int len = mSocket.write(message);
    if ((int)message.size() == len)
    {
        result = true;
    }
    return result;
}

template <typename... Ts>
bool KeyInstallConnector::sendReq(OemKeyManagerRequest reqType, Ts&&... ts) const
{
    bool result = false;
    OemKeyManagerRequestMessage requestMessage(reqType, common::pack(std::forward<Ts>(ts)...));
    std::vector<uint8_t> message = requestMessage.serialize();
    int len = mSocket.write(message);
    if ((int)message.size() == len)
    {
        result = true;
    }
    return result;
}

template <typename... Ts>
bool KeyInstallConnector::receiveReply(OemKeyManagerReply repType, Ts&... ts) const
{
    bool result = false;
    OemKeyManagerReplyMessageParser messageParser;
    setSocketTimeout();
    std::vector<uint8_t> data = mSocket.read();
    std::vector<OemKeyManagerReplyMessage> messages = messageParser.parse(data);
    if (1 == messages.size())
    {
        if (common::unpack(messages[0].data(), ts...) == std::cend(messages[0].data()))
        {
            LOGD(GuardWrapperCon::getGuard().getLogger(), "Unpack success");
            if (messages[0].type() == repType)
            {
                LOGD(GuardWrapperCon::getGuard().getLogger(),
                    "Receive successful for reply type: %d", static_cast<int>(repType));
                result = true;
            }
            else
            {
                LOGW(GuardWrapperCon::getGuard().getLogger(), "Unknown reply type");
            }
        }
        else
        {
            LOGW(GuardWrapperCon::getGuard().getLogger(), "Unpack failed");
        }
    }
    else
    {
        LOGW(GuardWrapperCon::getGuard().getLogger(), "Incorrect reply");
    }
    return result;

}

bool KeyInstallConnector::getKeyBlob(std::vector<uint8_t>& keyBlob)
{
    std::string seLinuxCon;
    bool res = mSeLinuxContextGetter(seLinuxCon);

    if (res)
    {
        res = getKeyBlobFromSocket(seLinuxCon, keyBlob);
    }

    return res;
}

bool KeyInstallConnector::getKeyBlob(const char *packageName, std::vector<uint8_t>& keyBlob)
{
    std::string keyName(packageName);
    return getKeyBlobFromSocket(keyName, keyBlob);
}

bool KeyInstallConnector::getKeyBlobFromSocket(const std::string &keyName, std::vector<uint8_t>& keyBlob)
{
    int result = true;

    if (!mSocket.valid())
    {
        LOGW(GuardWrapperCon::getGuard().getLogger(),
            "Could not connect via socket: %s", __FUNCTION__);
        result = false;
    }

    if (result)
    {
        if (sendReq(OemKeyManagerRequest::getKeyBlob, keyName))
        {
            LOGD(GuardWrapperCon::getGuard().getLogger(),
                "Send request success: %s", __FUNCTION__);
        }
        else
        {
            LOGW(GuardWrapperCon::getGuard().getLogger(),
                "Could send request: %s", __FUNCTION__);
            result = false;
        }
    }

    if (result)
    {
        if (receiveReply(OemKeyManagerReply::getKeyBlob, keyBlob))
        {
            LOGD(GuardWrapperCon::getGuard().getLogger(),
                "Receive reply success: %s", __FUNCTION__);
        }
        else
        {
            LOGW(GuardWrapperCon::getGuard().getLogger(),
                "Could receive reply: %s", __FUNCTION__);
            result = false;
        }
    }

    return result;
}

int64_t KeyInstallConnector::getInstalledKeysStatus()
{
    bool result = true;
    int64_t keyStatus = 0;

    if (!mSocket.valid())
    {
        LOGW(GuardWrapperCon::getGuard().getLogger(),
            "Could not connect via socket: %s", __FUNCTION__);
        result = false;
    }

    if (result)
    {
        if (sendReq(OemKeyManagerRequest::getInstalledKeysStatus))
        {
            LOGD(GuardWrapperCon::getGuard().getLogger(),
                "Send request success: %s", __FUNCTION__);
        }
        else
        {
            LOGW(GuardWrapperCon::getGuard().getLogger(),
                "Could send request: %s", __FUNCTION__);
            result = false;
        }
    }

    if (result)
    {
        CANStatus importCertStatus;
        memset(&importCertStatus, 0, sizeof(CANStatus));
        if (receiveReply(OemKeyManagerReply::getInstalledKeysStatus, importCertStatus))
        {
            LOGD(GuardWrapperCon::getGuard().getLogger(),
                "Receive reply success: %s", __FUNCTION__);
            keyStatus = canStatusToLong(importCertStatus);
        }
        else
        {
            LOGW(GuardWrapperCon::getGuard().getLogger(),
                "Could receive reply: %s", __FUNCTION__);
            result = false;
        }

    }

    if (false == result)
    {
        keyStatus = ((int64_t)OperationStatus::DAEMON_COMMUNICATION_ERROR) << communicationErrorOffset;
    }

    return keyStatus;
}

void KeyInstallConnector::setSocketTimeout() const
{
    struct timeval tv;
    tv.tv_sec = timeoutInSeconds;
    tv.tv_usec = 0;
    setsockopt(mSocket.getFileDescriptor(), SOL_SOCKET, SO_RCVTIMEO, (const char*)&tv, sizeof tv);
}

} // namespace libkeyinstalldaemoncommunication
} // namespace ahu
} // namespace mitsubishielectric
} // namespace com
