/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because this class has no logic inside and is
// used as a holder for other objects.

#include "ExternalInputKeyServiceClient.h"

#include <algorithm>
#include <chrono>
#include <cstring>
#include <mutex>
#include <unistd.h>

#include "KeyMessage.h"
#include "Policy.h"
#include "TExternalInputKeyListenerImpl.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

ExternalInputKeyServiceClient::ExternalInputKeyServiceClient()
{
    std::unique_ptr<common::Socket> socket(new common::Socket());
    auto disconnectExecutor = std::make_unique<common::SingleThreadExecutor>();

    mImpl.reset(
        new TExternalInputKeyListenerImpl<
            CallbackWorkerThreadPolicy, WriteWorkerThreadPolicy, NotifySubscribeResultPolicy,
            NotifySubscribeLongPressResultPolicy, SubscribeShortPressResultPolicy,
            UnsubscribeResultPolicy, UnsubscribeLongPressResultPolicy,
            UnsubscribeShortPressResultPolicy, SubscribeAndroidFwKeyEventsResultPolicy,
            SubscribeSecondPartyAppKeyEventsResultPolicy, SuspendKeyEventsNotificationResultPolicy,
            ResumeKeyEventsNotificationResultPolicy, SubscribeMonitorKeyResultPolicy,
            UnsubscribeMonitorResultPolicy>(std::move(socket), std::move(disconnectExecutor)));
}

int ExternalInputKeyServiceClient::suspendKeyEventsNotification(EKey key)
{
    return mImpl->suspendKeyEventsNotification(key);
}

int ExternalInputKeyServiceClient::suspendKeyEventsNotification(std::vector<EKey>& keyList)
{
    return mImpl->suspendKeyEventsNotification(keyList);
}

int ExternalInputKeyServiceClient::subscribeKey(
    const KeyPriority& keyPrio,
    com::mitsubishielectric::ahu::extinpkey::IKeyListener* callback)
{
    return mImpl->subscribeKey(keyPrio, callback);
}

int ExternalInputKeyServiceClient::subscribeKeyLongPress(
    const EKey key,
    com::mitsubishielectric::ahu::extinpkey::IKeyLongPressListener* callback)
{
    return mImpl->subscribeKeyLongPress(key, callback);
}

auto ExternalInputKeyServiceClient::subscribeKeyShortPress(const EKey key,
                                                           IKeyShortPressListener* callback) -> int
{
    return mImpl->subscribeKeyShortPress(key, callback);
}

int ExternalInputKeyServiceClient::subscribeKeyList(const std::vector<KeyPriority>& keyPrioList,
                                                    IKeyListener* callback)
{
    return mImpl->subscribeKeyList(keyPrioList, callback);
}

int ExternalInputKeyServiceClient::subscribeMonitorAllKeys(IKeyListener* callback)
{
    return mImpl->subscribeMonitorAllKeys(callback);
}

int ExternalInputKeyServiceClient::subscribeMonitorKey(const EKey key, IKeyListener* callback)
{
    return mImpl->subscribeMonitorKey(key, callback);
}

int ExternalInputKeyServiceClient::subscribeMonitorKeyList(const std::vector<EKey>& keys,
                                                           IKeyListener* callback)
{
    return mImpl->subscribeMonitorKeyList(keys, callback);
}

int ExternalInputKeyServiceClient::resumeKeyEventsNotification(EKey key)
{
    return mImpl->resumeKeyEventsNotification(key);
}

int ExternalInputKeyServiceClient::resumeKeyEventsNotification(std::vector<EKey>& keyList)
{
    return mImpl->resumeKeyEventsNotification(keyList);
}

int ExternalInputKeyServiceClient::unsubscribeKey(const EKey key, IKeyListener* callback)
{
    return mImpl->unsubscribeKey(key, callback);
}

int ExternalInputKeyServiceClient::unsubscribeKeyLongPress(const EKey key,
                                                           IKeyLongPressListener* callback)
{
    return mImpl->unsubscribeKeyLongPress(key, callback);
}

auto ExternalInputKeyServiceClient::unsubscribeKeyShortPress(const EKey key,
                                                             IKeyShortPressListener* callback)
    -> int
{
    return mImpl->unsubscribeKeyShortPress(key, callback);
}

int ExternalInputKeyServiceClient::unsubscribeAllKey() { return mImpl->unsubscribeAllKey(); }

int ExternalInputKeyServiceClient::unsubscribeMonitorKey(const EKey key, IKeyListener* callback)
{
    return mImpl->unsubscribeMonitorKey(key, callback);
}

int ExternalInputKeyServiceClient::unsubcsribeMonitorKeyList(const std::vector<EKey> keys,
                                                             IKeyListener* callback)
{
    return mImpl->unsubscribeMonitorKeyList(keys, callback);
}

int ExternalInputKeyServiceClient::unsubscribeMonitorAllKeys(IKeyListener* callback)
{
    return mImpl->unsubscribeMonitorAllKeys(callback);
}

auto ExternalInputKeyServiceClient::requestKeyEventProcessing(SecondPartyAppKey key,
                                                              EKeyEvent value) -> void
{
    mImpl->requestKeyEventProcessing(key, value);
}

auto ExternalInputKeyServiceClient::subscribeAndroidFwKeyEvents(
    IAndroidFwKeyEventListener* const listener) -> int
{
    return mImpl->subscribeAndroidFwKeyEvents(listener);
}

auto ExternalInputKeyServiceClient::subscribeSecondPartyAppKeyEvents(
    ISecondPartyAppKeyEventListener* const listener) -> int
{
    return mImpl->subscribeSecondPartyAppKeyEvents(listener);
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
