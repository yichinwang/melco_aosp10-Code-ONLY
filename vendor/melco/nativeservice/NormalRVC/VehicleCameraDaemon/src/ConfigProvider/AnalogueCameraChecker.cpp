/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AnalogueCameraChecker.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

AnalogueCameraChecker::AnalogueCameraChecker(ICameraTypeProvider& cameraTypeProvider)
    : mCameraType{cameraTypeProvider.getCameraType()}
{
}

bool AnalogueCameraChecker::check(ECameraTarget cameraTarget) const
{
    bool result{false};
    switch (cameraTarget) {
    case ECameraTarget::MainCam:
        if (mCameraType == CamType::CT_ARVC || mCameraType == CamType::CT_CHMSL) {
            result = true;
        }
        break;
    case ECameraTarget::OptionCam1:
        [[fallthrough]];
    case ECameraTarget::OptionCam2:
        result = true;
        break;
    default:
        MLOGW(LogFuncId::NRVC, LogId::AnalogueCameraChecker_ftor_wrong_target_camera,
              static_cast<int8_t>(cameraTarget));
        break;
    }

    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
