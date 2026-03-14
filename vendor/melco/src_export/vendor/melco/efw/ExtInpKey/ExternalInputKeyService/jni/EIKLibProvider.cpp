/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <vector>

#include "EIKLibProvider.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {

EIKLibProvider::EIKLibProvider(int pid,
                               KeyListenerImpl::KeyPressCB onKeyPress,
                               KeyLongPressListenerImpl::LongKeyPressCB onLongKeyPress,
                               KeyShortPressListenerImpl::ShortKeyPressCB onShortKeyPress,
                               MonitorKeyListenerImpl::MonitorKeyCB onMonitorKey)
    : mExternalInputKeyListener(ExternalInputKeyListener::create())
    , mPid(pid)
    , mKeyPressCB(onKeyPress)
    , mLongKeyPressCB(onLongKeyPress)
    , mShortKeyPressCB(onShortKeyPress)
    , mMonitorKeyCB(onMonitorKey)
{
}

EIKLibProvider::~EIKLibProvider()
{
    for (auto it = mKeyListeners.begin(); it != mKeyListeners.end();) {
        delete (it->second);
        mKeyListeners.erase(it++);
    }

    for (auto it = mKeyLongPressListeners.begin(); it != mKeyLongPressListeners.end();) {
        delete (it->second);
        mKeyLongPressListeners.erase(it++);
    }

    for (auto it = mKeyShortPressListeners.begin(); it != mKeyShortPressListeners.end();) {
        delete (it->second);
        mKeyShortPressListeners.erase(it++);
    }

    for (auto it = mMonitorKeyListeners.begin(); it != mMonitorKeyListeners.end();) {
        delete (it->second);
        mMonitorKeyListeners.erase(it++);
    }
}

int EIKLibProvider::suspendKeyEventsNotification(int key)
{
    return mExternalInputKeyListener->suspendKeyEventsNotification(
        static_cast<extinpkey::EKey>(key));
}

int EIKLibProvider::suspendKeyEventsNotification(std::vector<int>& keyList)
{
    std::vector<extinpkey::EKey> keys;

    for (auto& key : keyList) {
        keys.push_back(static_cast<extinpkey::EKey>(key));
    }

    return mExternalInputKeyListener->suspendKeyEventsNotification(keys);
}

int EIKLibProvider::subscribeMonitorAllKeys(int listenerId)
{
    if (mMonitorKeyListeners.find(listenerId) == mMonitorKeyListeners.end()) {
        mMonitorKeyListeners[listenerId] =
            new MonitorKeyListenerImpl(mPid, listenerId, mMonitorKeyCB);
    }
    return mExternalInputKeyListener->subscribeMonitorAllKeys(mMonitorKeyListeners[listenerId]);
}

int EIKLibProvider::subscribeKey(int keyCode, int keyPrio, int listenerId)
{
    if (mKeyListeners.find(listenerId) == mKeyListeners.end()) {
        mKeyListeners[listenerId] = new KeyListenerImpl(mPid, mKeyPressCB);
    }
    return mExternalInputKeyListener->subscribeKey(
        std::make_pair(static_cast<extinpkey::EKey>(keyCode),
                       static_cast<extinpkey::EKeyPriority>(keyPrio)),
        mKeyListeners[listenerId]);
}

int EIKLibProvider::subscribeKeyLongPress(int key, int listenerId)
{
    if (mKeyLongPressListeners.find(listenerId) == mKeyLongPressListeners.end()) {
        mKeyLongPressListeners[listenerId] = new KeyLongPressListenerImpl(mPid, mLongKeyPressCB);
    }
    return mExternalInputKeyListener->subscribeKeyLongPress(static_cast<extinpkey::EKey>(key),
                                                            mKeyLongPressListeners[listenerId]);
}

int EIKLibProvider::subscribeKeyShortPress(int key, int listenerId)
{
    if (mKeyShortPressListeners.find(listenerId) == mKeyShortPressListeners.end()) {
        mKeyShortPressListeners[listenerId] = new KeyShortPressListenerImpl(mPid, mShortKeyPressCB);
    }
    return mExternalInputKeyListener->subscribeKeyShortPress(static_cast<extinpkey::EKey>(key),
                                                             mKeyShortPressListeners[listenerId]);
}

int EIKLibProvider::subscribeMonitorKey(int key, int listenerId)
{
    if (mMonitorKeyListeners.find(listenerId) == mMonitorKeyListeners.end()) {
        mMonitorKeyListeners[listenerId] =
            new MonitorKeyListenerImpl(mPid, listenerId, mMonitorKeyCB);
    }
    return mExternalInputKeyListener->subscribeMonitorKey(static_cast<extinpkey::EKey>(key),
                                                          mMonitorKeyListeners[listenerId]);
}

int EIKLibProvider::subscribeKeyList(const std::vector<KeyPriority>& keyPrioList, int listenerId)
{
    if (mKeyListeners.find(listenerId) == mKeyListeners.end()) {
        mKeyListeners[listenerId] = new KeyListenerImpl(mPid, mKeyPressCB);
    }
    return mExternalInputKeyListener->subscribeKeyList(keyPrioList, mKeyListeners[listenerId]);
}

int EIKLibProvider::subscribeMonitorKeyList(const std::vector<EKey>& keyList, int listenerId)
{
    if (mMonitorKeyListeners.find(listenerId) == mMonitorKeyListeners.end()) {
        mMonitorKeyListeners[listenerId] =
            new MonitorKeyListenerImpl(mPid, listenerId, mMonitorKeyCB);
    }
    return mExternalInputKeyListener->subscribeMonitorKeyList(keyList,
                                                              mMonitorKeyListeners[listenerId]);
}

int EIKLibProvider::resumeKeyEventsNotification(int key)
{
    return mExternalInputKeyListener->resumeKeyEventsNotification(
        static_cast<extinpkey::EKey>(key));
}

int EIKLibProvider::resumeKeyEventsNotification(std::vector<int>& keyList)
{
    std::vector<extinpkey::EKey> keys;

    for (auto& key : keyList) {
        keys.push_back(static_cast<extinpkey::EKey>(key));
    }

    return mExternalInputKeyListener->resumeKeyEventsNotification(keys);
}

int EIKLibProvider::unsubscribeMonitorAllKeys(int listenerId)
{
    return mExternalInputKeyListener->unsubscribeMonitorAllKeys(mMonitorKeyListeners[listenerId]);
}

int EIKLibProvider::unsubscribeKey(int key, int listenerId)
{
    return mExternalInputKeyListener->unsubscribeKey(static_cast<extinpkey::EKey>(key),
                                                     mKeyListeners[listenerId]);
}

int EIKLibProvider::unsubscribeKeyLongPress(int key, int listenerId)
{
    return mExternalInputKeyListener->unsubscribeKeyLongPress(static_cast<extinpkey::EKey>(key),
                                                              mKeyLongPressListeners[listenerId]);
}

int EIKLibProvider::unsubscribeKeyShortPress(int key, int listenerId)
{
    return mExternalInputKeyListener->unsubscribeKeyShortPress(static_cast<extinpkey::EKey>(key),
                                                               mKeyShortPressListeners[listenerId]);
}

int EIKLibProvider::unsubscribeMonitorKey(int key, int listenerId)
{
    return mExternalInputKeyListener->unsubscribeMonitorKey(static_cast<extinpkey::EKey>(key),
                                                            mMonitorKeyListeners[listenerId]);
}

int EIKLibProvider::unsubscribeAllKey() { return mExternalInputKeyListener->unsubscribeAllKey(); }

int EIKLibProvider::unsubscribeMonitorKeyList(const std::vector<EKey>& keyList, int listenerId)
{
    return mExternalInputKeyListener->unsubscribeMonitorKeyList(keyList,
                                                                mMonitorKeyListeners[listenerId]);
}

}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
