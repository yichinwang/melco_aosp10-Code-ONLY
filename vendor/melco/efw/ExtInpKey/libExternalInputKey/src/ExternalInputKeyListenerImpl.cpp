/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ExternalInputKeyListenerImpl.h"

#include <algorithm>
#include <chrono>
#include <cstring>
#include <mutex>

#include "Executors.h"
#include "KeyMessage.h"
#include "Policy.h"
#include "TExternalInputKeyListenerImpl.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {

std::unique_ptr<ExternalInputKeyListener> ExternalInputKeyListener::create()
{
    return std::unique_ptr<ExternalInputKeyListener>(new impl::ExternalInputKeyListenerImpl());
}

namespace impl {

ExternalInputKeyListenerImpl::ExternalInputKeyListenerImpl()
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

ExternalInputKeyListenerImpl::~ExternalInputKeyListenerImpl() {}

int ExternalInputKeyListenerImpl::subscribeKey(
    const KeyPriority& keyPrio,
    com::mitsubishielectric::ahu::extinpkey::IKeyListener* callback)
{
    return mImpl->subscribeKey(keyPrio, callback);
}

int ExternalInputKeyListenerImpl::suspendKeyEventsNotification(EKey key)
{
    return mImpl->suspendKeyEventsNotification(key);
}

int ExternalInputKeyListenerImpl::suspendKeyEventsNotification(std::vector<EKey>& keyList)
{
    return mImpl->suspendKeyEventsNotification(keyList);
}

int ExternalInputKeyListenerImpl::subscribeKeyLongPress(
    const EKey key,
    com::mitsubishielectric::ahu::extinpkey::IKeyLongPressListener* callback)
{
    return mImpl->subscribeKeyLongPress(key, callback);
}

auto ExternalInputKeyListenerImpl::subscribeKeyShortPress(const EKey key,
                                                          IKeyShortPressListener* callback) -> int
{
    return mImpl->subscribeKeyShortPress(key, callback);
}

int ExternalInputKeyListenerImpl::subscribeKeyList(const std::vector<KeyPriority>& keyPrioList,
                                                   IKeyListener* callback)
{
    return mImpl->subscribeKeyList(keyPrioList, callback);
}

int ExternalInputKeyListenerImpl::subscribeMonitorAllKeys(IKeyListener* callback)
{
    return mImpl->subscribeMonitorAllKeys(callback);
}

int ExternalInputKeyListenerImpl::subscribeMonitorKey(const EKey key, IKeyListener* callback)
{
    return mImpl->subscribeMonitorKey(key, callback);
}

int ExternalInputKeyListenerImpl::subscribeMonitorKeyList(const std::vector<EKey>& keyList,
                                                          IKeyListener* callback)
{
    return mImpl->subscribeMonitorKeyList(keyList, callback);
}

int ExternalInputKeyListenerImpl::resumeKeyEventsNotification(EKey key)
{
    return mImpl->resumeKeyEventsNotification(key);
}

int ExternalInputKeyListenerImpl::resumeKeyEventsNotification(std::vector<EKey>& keyList)
{
    return mImpl->resumeKeyEventsNotification(keyList);
}

int ExternalInputKeyListenerImpl::unsubscribeKey(const EKey key, IKeyListener* callback)
{
    return mImpl->unsubscribeKey(key, callback);
}

int ExternalInputKeyListenerImpl::unsubscribeKeyLongPress(const EKey key,
                                                          IKeyLongPressListener* callback)
{
    return mImpl->unsubscribeKeyLongPress(key, callback);
}

auto ExternalInputKeyListenerImpl::unsubscribeKeyShortPress(const EKey key,
                                                            IKeyShortPressListener* callback) -> int
{
    return mImpl->unsubscribeKeyShortPress(key, callback);
}

int ExternalInputKeyListenerImpl::unsubscribeAllKey() { return mImpl->unsubscribeAllKey(); }

int ExternalInputKeyListenerImpl::unsubscribeMonitorKey(const EKey key, IKeyListener* callback)
{
    return mImpl->unsubscribeMonitorKey(key, callback);
}

int ExternalInputKeyListenerImpl::unsubscribeMonitorKeyList(const std::vector<EKey>& keyList,
                                                            IKeyListener* callback)
{
    return mImpl->unsubscribeMonitorKeyList(keyList, callback);
}

int ExternalInputKeyListenerImpl::unsubscribeMonitorAllKeys(IKeyListener* callback)
{
    return mImpl->unsubscribeMonitorAllKeys(callback);
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
