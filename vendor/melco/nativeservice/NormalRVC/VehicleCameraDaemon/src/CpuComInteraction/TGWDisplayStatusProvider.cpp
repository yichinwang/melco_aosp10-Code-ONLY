/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TGWDisplayStatusProvider.h"

#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

const size_t FirstCameraOptionIndex = 0;
const size_t SecondCameraOptionIndex = 1;

TGWDisplayStatusProvider::TGWDisplayStatusProvider(
    CamType cameraType,
    const std::vector<EOptionCamType>& supportedOptions)
    : mCameraType{cameraType}
    , mCamOptions{supportedOptions}
{
}

ETgwCameraDispStat TGWDisplayStatusProvider::countTGWDisplayStatus(size_t index)
{
    ETgwCameraDispStat tgwDispStat{ETgwCameraDispStat::SNA};
    if (mCamOptions.size() > index) {
        switch (mCamOptions[index]) {
        case EOptionCamType::OC_CHMSL:
            tgwDispStat = ETgwCameraDispStat::DISP_ANALOG_CHMSL_CAMERA;
            break;
        case EOptionCamType::OC_AUX1:
        case EOptionCamType::OC_AUX2:
            tgwDispStat = ETgwCameraDispStat::DISP_TRAILER_CAMERA;
            break;
        case EOptionCamType::OC_TRAILER:
            tgwDispStat = ETgwCameraDispStat::DISP_TRAILER_SURROUND_CAMERA;
            break;
        default:
            tgwDispStat = ETgwCameraDispStat::SNA;
            break;
        }
    }
    return tgwDispStat;
}

ETgwCameraDispStat TGWDisplayStatusProvider::getTGWDisplayStatus(ECameraTarget cameraTarget)
{
    ETgwCameraDispStat tgwDispStat{ETgwCameraDispStat::SNA};
    switch (cameraTarget) {
    case ECameraTarget::MainCam:
        switch (mCameraType) {
        case CamType::CT_ARVC:
            tgwDispStat = ETgwCameraDispStat::DISP_ANALOG_RVC_CAMERA;
            break;
        case CamType::CT_CHMSL:
            tgwDispStat = ETgwCameraDispStat::DISP_ANALOG_CHMSL_CAMERA;
            break;
        case CamType::CT_DRVC:
        case CamType::CT_TRSC_RVCM:
            tgwDispStat = ETgwCameraDispStat::DISP_DIGITAL_RVC_CAMERA;
            break;
        case CamType::CT_SVC:
        case CamType::CT_FFC:
        case CamType::CT_TRSC_CVPM:
        case CamType::CT_CVADAS:
            tgwDispStat = ETgwCameraDispStat::DISP_SURROUND_VIEW_CAMERA;
            break;
        default:
            break;
        }
        break;
    case ECameraTarget::OptionCam1:
        tgwDispStat = countTGWDisplayStatus(FirstCameraOptionIndex);
        break;
    case ECameraTarget::OptionCam2:
        tgwDispStat = countTGWDisplayStatus(SecondCameraOptionIndex);
        break;
    default:
        break;
    }
    MLOGI(LogFuncId::NRVC, LogId::TGWDisplayStatusProvider_getTGWDisplayStatus_tgwCameraDispStat,
          static_cast<uint8_t>(tgwDispStat));
    return tgwDispStat;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
