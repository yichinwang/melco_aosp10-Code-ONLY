/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SetResponseHandler.h"
#include "IChangeMessageSenderSubscription.h"
#include "ISettingChangeResponseSubscription.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

SetResponseHandler::SetResponseHandler(
    IChangeMessageSenderSubscription& changeMessageSenderSubscription,
    IChangeMessageSenderListener& changeMessageSenderListener,
    ISettingChangeResponseSubscription& settingChangeResponseSubscription,
    ISignalChangeResponseListener& signalChangeResponseListener)
    : mChangeMessageSenderSubscription{changeMessageSenderSubscription}
    , mChangeMessageSenderListener{changeMessageSenderListener}
    , mSettingChangeResponseSubscription{settingChangeResponseSubscription}
    , mSignalChangeResponseListener{signalChangeResponseListener}
{
    mChangeMessageSenderSubscription.subscribe(mChangeMessageSenderListener);
    mSettingChangeResponseSubscription.subscribe(&mSignalChangeResponseListener);
}

SetResponseHandler::~SetResponseHandler()
{
    mSettingChangeResponseSubscription.unsubscribe(&mSignalChangeResponseListener);
    mChangeMessageSenderSubscription.unsubscribe(mChangeMessageSenderListener);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
