/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "IpcSender.h"

#include <EarlyLog.h>
#include <LogConstants.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace lib {

IpcSender::IpcSender(Socket& socket)
    : mSocket{socket}
{
}

void IpcSender::send(common::InEarlyMainEvent event)
{
    if (mSocket.valid()) {
        const InEarlyMainMessage message{event};
        common::EarlyLogI(EARLYMAIN_TAG, "IpcSender: sending event '%s'",
                          common::inEarlyMainEventToStr(event));

        const auto bytesWritten = mSocket.write(message.serialize());
        if (bytesWritten <= 0) {
            common::EarlyLogW(EARLYMAIN_TAG,
                              "IpcSender: write failed, bytesWritten = %d, errno: %s.",
                              bytesWritten, strerror(errno));
        }
    }
    else {
        common::EarlyLogW(EARLYMAIN_TAG, "IpcSender: invalid socket");
    }
}

}  // namespace lib
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
