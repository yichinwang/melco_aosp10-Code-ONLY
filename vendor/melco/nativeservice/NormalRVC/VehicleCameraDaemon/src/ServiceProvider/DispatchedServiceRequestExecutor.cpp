/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ServiceProvider/DispatchedServiceRequestExecutor.h"

#include "ServiceProvider/ServiceRequestExecutor.h"

using namespace android::binder;
using namespace com::mitsubishielectric::ahu::normalrvc;

DispatchedServiceRequestExecutor::DispatchedServiceRequestExecutor(
    ICameraServiceActivator& cameraServiceActivator,
    ICameraTypeProvider& cameraTypeProvider,
    std::weak_ptr<IManualView> manualView,
    std::weak_ptr<ICameraOptionsController> cameraOptionsController,
    std::weak_ptr<ITargetCameraProvider> targetCameraProvider,
    std::weak_ptr<IDispatcher> dispatcher)
    : ThreadSafeDecorator<ServiceRequestExecutor>(
          dispatcher,
          std::make_shared<ServiceRequestExecutor>(cameraServiceActivator,
                                                   cameraTypeProvider,
                                                   manualView,
                                                   cameraOptionsController,
                                                   targetCameraProvider))
{
}

android::binder::Status DispatchedServiceRequestExecutor::start(int cameraView)
{
    Status result = Status::ok();
    if (auto dispatcher = mDispatcher.lock()) {
        result = enqueueSyncCall(dispatcher, &ServiceRequestExecutor::start, cameraView);
    }
    return result;
}

android::binder::Status DispatchedServiceRequestExecutor::stop()
{
    Status result = Status::ok();
    if (auto dispatcher = mDispatcher.lock()) {
        result = enqueueSyncCall(dispatcher, &ServiceRequestExecutor::stop);
    }
    return result;
}

android::binder::Status DispatchedServiceRequestExecutor::isAllCamerasClosed(bool* _aidl_return)
{
    Status result = Status::ok();
    if (auto dispatcher = mDispatcher.lock()) {
        result =
            enqueueSyncCall(dispatcher, &ServiceRequestExecutor::isAllCamerasClosed, _aidl_return);
    }
    return result;
}
