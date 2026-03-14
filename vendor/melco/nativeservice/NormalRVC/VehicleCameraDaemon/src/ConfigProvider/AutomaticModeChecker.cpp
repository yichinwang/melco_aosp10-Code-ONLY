/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AutomaticModeChecker.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com::mitsubishielectric::ahu::normalrvc {

AutomaticModeChecker::AutomaticModeChecker(CamType cameraType)
    : mCameraType{cameraType}
{
}

bool AutomaticModeChecker::check(CarlineType carlineType) const
{
    bool result{false};
    switch (carlineType) {
    case CarlineType::CL_DT:
        if (mCameraType == CamType::CT_DRVC || mCameraType == CamType::CT_TRSC_RVCM ||
            mCameraType == CamType::CT_TRSC_CVPM || mCameraType == CamType::CT_SVC)
            result = true;
        break;
    case CarlineType::CL_DT25:
        if (mCameraType == CamType::CT_DRVC || mCameraType == CamType::CT_TRSC_RVCM ||
            mCameraType == CamType::CT_CVADAS)
            result = true;
        break;
    case CarlineType::CL_D2:
    case CarlineType::CL_DF:
    case CarlineType::CL_DJ:
    case CarlineType::CL_DP:
    case CarlineType::CL_DD:
        if (mCameraType == CamType::CT_DRVC || mCameraType == CamType::CT_TRSC_RVCM ||
            mCameraType == CamType::CT_ARVC || mCameraType == CamType::CT_SVC ||
            mCameraType == CamType::CT_TRSC_CVPM)
            result = true;
        break;
    case CarlineType::CL_DS:
        if (mCameraType == CamType::CT_ARVC)
            result = true;
        break;
    case CarlineType::CL_RU:
        if (mCameraType == CamType::CT_ARVC)
            result = true;
        break;
    default:
        MLOGW(LogFuncId::NRVC, LogId::AutomaticModeChecker_wrong_carline,
              static_cast<uint8_t>(carlineType));
        break;
    }

    return result;
}

}  // namespace com::mitsubishielectric::ahu::normalrvc
