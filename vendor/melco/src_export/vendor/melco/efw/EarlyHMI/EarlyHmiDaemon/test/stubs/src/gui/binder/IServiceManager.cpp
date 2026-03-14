/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <binder/IServiceManager.h>

namespace android {

sp<IBinder> IServiceManager::m_DummyBinder = nullptr;
uint16_t IServiceManager::nullReturnCounter = 0;
sp<IServiceManager> IServiceManager::defaultManager = nullptr;

IServiceManager::IServiceManager() {}

sp<IServiceManager> defaultServiceManager() { return IServiceManager::defaultManager; }

sp<IBinder> IServiceManager::checkService(const String16& name) const
{
    (void)name;
    if (nullReturnCounter > 0) {
        nullReturnCounter--;
        return nullptr;
    }
    return m_DummyBinder;
}

void IServiceManager::checkServiceSetNullResultCounter(uint16_t counter)
{
    nullReturnCounter = counter;
}

void IServiceManager::resetMockData()
{
    m_DummyBinder = nullptr;
    nullReturnCounter = 0;
}

sp<IBinder> IServiceManager::getService(const String16& name) const
{
    (void)name;
    return m_DummyBinder;
}

};  // namespace android
