/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EIKServiceClientProvider.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {

EIKServiceClientProvider::EIKServiceClientProvider(
    AndroidFwKeyEventListenerImpl::KeyEventCB androidFwKeyEventCB,
    SecondPartyAppKeyEventListenerImpl::KeyEventCB secondPartyKeyEventCB)
    : mAndroidFwKeyEventListener{androidFwKeyEventCB}
    , mSecondPartyAppEventListener{secondPartyKeyEventCB}
    , mEIKClient{IExternalInputKeyServiceClient::create()}
{
}

void EIKServiceClientProvider::requestKeyEventProcessing(SecondPartyAppKey key, EKeyEvent value)
{
    mEIKClient->requestKeyEventProcessing(key, value);
}

int EIKServiceClientProvider::subscribeAndroidFwKeyEvents()
{
    return mEIKClient->subscribeAndroidFwKeyEvents(&mAndroidFwKeyEventListener);
}

int EIKServiceClientProvider::subscribeSecondPartyAppKeyEvents()
{
    return mEIKClient->subscribeSecondPartyAppKeyEvents(&mSecondPartyAppEventListener);
}

}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
