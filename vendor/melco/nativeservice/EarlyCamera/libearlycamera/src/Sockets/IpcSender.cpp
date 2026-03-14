/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "IpcSender.h"
#include "LogConstants.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {
namespace lib {

IpcSender::IpcSender(Socket& socket)
    : mSocket{socket}
{
}

void IpcSender::send(EInternalEvent event)
{
    if (mSocket.valid()) {
        InEarlyCameraMessage message{event};
        EarlyLogI("IpcSender: sending event [%d]", static_cast<int8_t>(event));
        mSocket.write(message.serialize());
    }
    else {
        EarlyLogW("IpcSender: invalid socket");
    }
}

}  // namespace lib
}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
