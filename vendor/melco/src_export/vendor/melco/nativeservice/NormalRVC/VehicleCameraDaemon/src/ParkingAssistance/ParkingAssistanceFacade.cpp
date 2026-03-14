/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ParkingAssistanceFacade.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

ParkingAssistanceFacade::ParkingAssistanceFacade(
    std::shared_ptr<IDispatcher> dispatcher,
    IInternalCameraEventSubscription& cameraEventSubscription,
    ICpuComHandlersStorage& cpuComHandlersStorage)
    : mpParkingAssistanceManager{new ParkingAssistanceManager{dispatcher}}
    , mParkInfoHandler{*mpParkingAssistanceManager}
    , mStatusPamHandler{*mpParkingAssistanceManager}
{
    std::list<std::reference_wrapper<ICpuComHandler>> cpuComListeners{mParkInfoHandler,
                                                                      mStatusPamHandler};
    mListenersStack.registerVCpuListeners(cpuComHandlersStorage, std::move(cpuComListeners));
    mListenersStack.push(
        [&] { cameraEventSubscription.addCameraEventListener(*mpParkingAssistanceManager); },
        [&] { cameraEventSubscription.removeCameraEventListener(*mpParkingAssistanceManager); });
}

android::sp<IParkingAssistanceManager> ParkingAssistanceFacade::getIParkingAssistanceManager()
{
    return mpParkingAssistanceManager;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
