/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MockServiceManager.h"
#include "binder/IServiceManager.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

static std::weak_ptr<MockServiceManager> spMockServiceManager;

std::shared_ptr<MockServiceManager> getMockServiceManagerPtr()
{
    auto mockPtr{spMockServiceManager.lock()};
    if (mockPtr == nullptr) {
        mockPtr = std::make_shared<MockServiceManager>();
        spMockServiceManager = mockPtr;
    }
    return mockPtr;
}

static INormalRVCService* mService = nullptr;

INormalRVCService* getCameraService() { return mService; }

void freeCameraService() { mService = nullptr; }

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

namespace android {

status_t IServiceManager::addService(
    String16 name,
    com::mitsubishielectric::ahu::normalrvc::CameraService* service,
    bool allowIsolated)
{
    com::mitsubishielectric::ahu::normalrvc::mService = service;
    auto mockPtr{com::mitsubishielectric::ahu::normalrvc::getMockServiceManagerPtr()};
    return mockPtr->addService(name, service, allowIsolated);
}

android::sp<IBinder> IServiceManager::getService(const String16& name) const
{
    auto mockPtr{com::mitsubishielectric::ahu::normalrvc::getMockServiceManagerPtr()};
    return mockPtr->getService(name);
}

sp<IServiceManager> defaultServiceManager() { return sp<IServiceManager>(new IServiceManager); }

}  // namespace android
