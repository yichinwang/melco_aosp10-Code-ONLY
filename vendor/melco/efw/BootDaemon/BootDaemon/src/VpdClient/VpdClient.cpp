/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VpdClient.h"
#include "VpdHmiClient.h"

#include <BootDaemonLog.h>
#include <ClientCreator.h>
#include <EVpdState.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

VpdClient::VpdClient(vpdlib::IBootDaemonClient* client, IVpdHmiSubscription& vpdHmiSubscription)
    : mNativeClient{client}
    , mVpdHmiSubscription{vpdHmiSubscription}
{
    if (mNativeClient) {
        mVpdHmiSubscription.subscribeToVpd(mNativeClient);
    }
    else {
        MLOGW(LogFuncId::BOOTD, LogId::VpdClient_Cannot_create_Native_Client);
    }
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
