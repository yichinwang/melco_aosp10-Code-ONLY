/* COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED */

#include "IStatesManager.h"
#include "Camera/CameraControl/FFC4LOCameraStateDecorator.h"
#include "Camera/CameraControl/GeneralCameraStateProvider.h"
#include "Camera/CameraControl/IAutoModeEventNotifier.h"
#include "Log/VehicleCameraDaemonLog.h"
#include "StatesManager.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

std::unique_ptr<IStatesManager> createStatesManager(
    const ECameraTarget targetCamera,
    CamType cameraType,
    CarlineType carline,
    std::weak_ptr<ICameraControl> cameraControl,
    IStateSelector& stateSelector,
    std::weak_ptr<IEventQueuePusher<ECameraEvent>> cameraEventQueue,
    std::weak_ptr<IAutoModeEventNotifier> autoModeNotifier,
    std::weak_ptr<IChatteringEventNotifier> chatteringNotifier)
{
    std::unique_ptr<ICameraStateProvider> resultProvider =
        std::make_unique<GeneralCameraStateProvider>(targetCamera, cameraType, cameraControl,
                                                     stateSelector, cameraEventQueue,
                                                     autoModeNotifier, chatteringNotifier);

    if ((carline == CarlineType::CL_WL || carline == CarlineType::CL_DT ||
         carline == CarlineType::CL_DJ || carline == CarlineType::CL_D2 ||
         carline == CarlineType::CL_DD || carline == CarlineType::CL_DF ||
         carline == CarlineType::CL_DP) &&
        (cameraType == CamType::CT_FFC || cameraType == CamType::CT_SVC ||
         cameraType == CamType::CT_TRSC_CVPM)) {
        auto FFC4LOProvider = std::make_unique<FFC4LOCameraStateDecorator>(
            targetCamera, cameraType, std::move(resultProvider), cameraControl, stateSelector,
            cameraEventQueue, autoModeNotifier, chatteringNotifier);
        resultProvider = std::move(FFC4LOProvider);
    }

    return std::make_unique<StatesManager>(targetCamera, std::move(resultProvider));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
