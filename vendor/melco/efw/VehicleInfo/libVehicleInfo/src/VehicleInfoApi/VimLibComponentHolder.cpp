/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VimLibComponentHolder.h"

#include <ChangeNotificationReceiver.h>
#include <GetResponseReceiver.h>
#include <IRequestSender.h>
#include <ISocketSubscription.h>
#include <SetResponseReceiver.h>
#include <SubscribeResponseReceiver.h>

using namespace com::mitsubishielectric::ahu::vehicleinfo::lib;
using namespace com::mitsubishielectric::ahu::vehicleinfo::common;

VimLibComponentHolder::VimLibComponentHolder(IRequestSender& requestSender,
                                             ISocketSubscription& socketSubscription)
    : mListenerHolder{mChangeNotificationHandler.getListenerHolder()}
    , mSocketSubscription{socketSubscription}

    , mSubscribeResponseReceiver{new (std::nothrow) SubscribeResponseReceiver()}
    , mGetResponseReceiver{new (std::nothrow) GetResponseReceiver()}
    , mSetResponseReceiver{new (std::nothrow) SetResponseReceiver()}
    , mChangeNotificationReceiver{new (std::nothrow) ChangeNotificationReceiver(
          mChangeNotificationHandler.getNotificationHandler())}

    , mSubscriptionRequestSender{requestSender}
    , mGetRequestSender{requestSender}
    , mSetRequestSender{requestSender}

    , mSubscriptionHandler{mIdGenerator, *mSubscribeResponseReceiver.get(),
                           mSubscriptionRequestSender}
    , mGetRequestHandler{mGetRequestSender, *mGetResponseReceiver.get(), mIdGenerator, mDataPacker}
    , mSetRequestHandler{mSetRequestSender, *mSetResponseReceiver.get(), mIdGenerator, mDataPacker}

{
    mSocketSubscription.registerReceiver(MessageType::SUBSCRIBE_RESPONSE,
                                         mSubscribeResponseReceiver);

    mSocketSubscription.registerReceiver(MessageType::UNSUBSCRIBE_RESPONSE,
                                         mSubscribeResponseReceiver);

    mSocketSubscription.registerReceiver(MessageType::GET_RESPONSE, mGetResponseReceiver);

    mSocketSubscription.registerReceiver(MessageType::SET_RESPONSE, mSetResponseReceiver);

    mSocketSubscription.registerReceiver(MessageType::NOTIFY_CHANGES, mChangeNotificationReceiver);
}

VimLibComponentHolder::~VimLibComponentHolder() {}

IListenerHolder& VimLibComponentHolder::getListenerHandler() { return mListenerHolder; }

ISubscriptionManager& VimLibComponentHolder::getSubscriptionManager()
{
    return mSubscriptionHandler;
}

IGetRequestHandler& VimLibComponentHolder::getRequestHandler() { return mGetRequestHandler; }

ISetRequestHandler& VimLibComponentHolder::setRequestHandler() { return mSetRequestHandler; }
