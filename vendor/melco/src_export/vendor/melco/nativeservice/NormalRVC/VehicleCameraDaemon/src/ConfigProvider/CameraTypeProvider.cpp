/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraTypeProvider.h"

#include "CarLineDetector.h"
#include "Log/VehicleCameraDaemonLog.h"
#include "ProxiValueGetter.h"
#include "VehicleProviderForIntValue.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {

const std::string PROXI_CAN_NODE_81{"PROXI_CAN_NODE_81"};
const std::string PROXI_CAN_NODE_24{"PROXI_CAN_NODE_24"};
const std::string PROXI_CVPAM_PRESENCE{"PROXI_CVPAM_PRESENCE"};
const std::string PROXI_REAR_VIEW_CAMERA{"PROXI_REAR_VIEW_CAMERA"};
const std::string PROXI_SURROUND_VIEW_CAMERA{"PROXI_SURROUND_VIEW_CAMERA"};
const std::string PROXI_FORWARD_FACING_CAMERA{"PROXI_FORWARD_FACING_CAMERA"};

// SR22 carlines
const std::string PNET_PROXI_REAR_CAMERA_PRESENT{"PNET_PROXI_REAR_CAMERA_PRESENT"};
const std::string PNET_PROXI_REAR_VIEW_CAMERA{"PNET_PROXI_REAR_VIEW_CAMERA"};
const std::string PNET_PROXI_DGTL_RVC_PRSNT{
    "PNET_PROXI_DGTL_RVC_PRSNT_DIGITAL_REAR_VIEW_CAMERA_PRESENT"};
const std::string PNET_PROXI_FULL_CENTRAL_VISION{
    "PNET_PROXI_FULL_CENTRAL_VISION_PROCESSING_PRESENT"};
const std::string PNET_PROXI_CVPM{"PNET_PROXI_CVPM"};
const std::string PNET_PROXI_CHMSL_CAMERA{"PNET_PROXI_CHMSL_CAMERA"};

// SR23 carlines
const std::string PROXI_TRAILER_HITCH_ASSIST_PRESENCE{"PROXI_TRAILER_HITCH_ASSIST_PRESENCE"};

// SR24 carlines
const std::string PROXI_TRAILER_REVERSE_STEERING_PRESENCE{
    "PROXI_TRAILER_REVERSE_STEERING_PRESENCE"};

const uint8_t REAR_VIEW_CAMERA_PRESENT{1};
const uint8_t REAR_VIEW_CAMERA_ABSENT{0};
const uint8_t CVPAM_CAN_NODE_PRESENT{1};
const uint8_t FORWARD_FACING_CAMERA_PRESENT{1};
const uint8_t DGTL_RVC_DIGITAL{1};
const uint8_t DGTL_RVC_ANALOG{0};
const uint8_t FULL_CENTRAL_VISION_PROCESSING_PRESENT{1};
const uint8_t SVC_PRESENT{1};
const uint8_t CVPM_PRESENT{1};
const uint8_t RVCM_ABSENT{0};
const uint8_t CHMSL_PRESENT{1};
const uint8_t CAN_NODE_24_PRESENT{1};

const uint8_t TRAILER_HITCH_ASSIST_PRESENT{1};
const uint8_t TRAILER_HITCH_ASSIST_ABSENT{0};
const uint8_t TRAILER_REVERSE_STEERING_PRESENT{1};
const uint8_t TRAILER_REVERSE_STEERING_ABSENT{0};

constexpr uint16_t DRVC_CAMERA_SUPPORT = 1 << static_cast<uint16_t>(CamType::CT_DRVC);
constexpr uint16_t ARVC_CAMERA_SUPPORT = 1 << static_cast<uint16_t>(CamType::CT_ARVC);
constexpr uint16_t FFC_CAMERA_SUPPORT = 1 << static_cast<uint16_t>(CamType::CT_FFC);
constexpr uint16_t SVC_CAMERA_SUPPORT = 1 << static_cast<uint16_t>(CamType::CT_SVC);
constexpr uint16_t TRSC_RVCM_CAMERA_SUPPORT = 1 << static_cast<uint16_t>(CamType::CT_TRSC_RVCM);
constexpr uint16_t TRSC_CVPM_CAMERA_SUPPORT = 1 << static_cast<uint16_t>(CamType::CT_TRSC_CVPM);
constexpr uint16_t CHMSL_CAMERA_SUPPORT = 1 << static_cast<uint16_t>(CamType::CT_CHMSL);
constexpr uint16_t CVADAS_CAMERA_SUPPORT = 1 << static_cast<uint16_t>(CamType::CT_CVADAS);

const std::map<CarlineType, uint16_t> CARLINE_CAMERA_CONFIGURATION{
    {CarlineType::CL_WL, DRVC_CAMERA_SUPPORT | FFC_CAMERA_SUPPORT | SVC_CAMERA_SUPPORT},
    {CarlineType::CL_DS, ARVC_CAMERA_SUPPORT},
    {CarlineType::CL_D2, ARVC_CAMERA_SUPPORT | DRVC_CAMERA_SUPPORT | SVC_CAMERA_SUPPORT |
                             TRSC_RVCM_CAMERA_SUPPORT | TRSC_CVPM_CAMERA_SUPPORT |
                             CHMSL_CAMERA_SUPPORT},
    {CarlineType::CL_DD, ARVC_CAMERA_SUPPORT | DRVC_CAMERA_SUPPORT | SVC_CAMERA_SUPPORT |
                             TRSC_RVCM_CAMERA_SUPPORT | TRSC_CVPM_CAMERA_SUPPORT |
                             CHMSL_CAMERA_SUPPORT},
    {CarlineType::CL_DP, ARVC_CAMERA_SUPPORT | DRVC_CAMERA_SUPPORT | SVC_CAMERA_SUPPORT |
                             TRSC_RVCM_CAMERA_SUPPORT | TRSC_CVPM_CAMERA_SUPPORT |
                             CHMSL_CAMERA_SUPPORT},
    {CarlineType::CL_DF, ARVC_CAMERA_SUPPORT | DRVC_CAMERA_SUPPORT | SVC_CAMERA_SUPPORT |
                             TRSC_RVCM_CAMERA_SUPPORT | TRSC_CVPM_CAMERA_SUPPORT |
                             CHMSL_CAMERA_SUPPORT},
    {CarlineType::CL_DJ, ARVC_CAMERA_SUPPORT | DRVC_CAMERA_SUPPORT | SVC_CAMERA_SUPPORT |
                             TRSC_RVCM_CAMERA_SUPPORT | TRSC_CVPM_CAMERA_SUPPORT |
                             CHMSL_CAMERA_SUPPORT},
    {CarlineType::CL_DT, DRVC_CAMERA_SUPPORT | SVC_CAMERA_SUPPORT | TRSC_RVCM_CAMERA_SUPPORT |
                             TRSC_CVPM_CAMERA_SUPPORT},
    {CarlineType::CL_RU, ARVC_CAMERA_SUPPORT},
    {CarlineType::CL_DT25, DRVC_CAMERA_SUPPORT | TRSC_RVCM_CAMERA_SUPPORT | CVADAS_CAMERA_SUPPORT},
};

bool supportCameraType(CarlineType carline, CamType cameraType)
{
    bool result{false};
    auto configurationIter = CARLINE_CAMERA_CONFIGURATION.find(carline);
    if (configurationIter != std::end(CARLINE_CAMERA_CONFIGURATION)) {
        result = (configurationIter->second & (1 << static_cast<uint16_t>(cameraType)));
    }
    return result;
}

bool isHDCC(CarlineType carlineType)
{
    return carlineType == CarlineType::CL_DJ || carlineType == CarlineType::CL_D2 ||
           carlineType == CarlineType::CL_DD || carlineType == CarlineType::CL_DF ||
           carlineType == CarlineType::CL_DP;
}

}  // namespace

using vehicleconfig::IVehicleConfigReader;

CameraTypeProvider::CameraTypeProvider(IVehicleLineIDProvider& provider,
                                       IMeVehicleLineProvider& meProvider,
                                       IConfigProvider<bool>& trscmProvider,
                                       const IVehicleConfigReader& reader)
    : mVehicleLineIDProvider{provider}
    , mMeVehicleLineProvider{meProvider}
    , mReader{reader}
    , mCameraType{CamType::CT_NOCAM}
    , mIsRead{false}
{
    if (mVehicleLineIDProvider.isTruck()) {
        mTrscmValue = trscmProvider.receiveParameter();
    }
}

/*

HDCC (Gen4) Camera matrix
+----------------+---------+---------+---------+-----------+-----------+---------+
| PROXI/Camera   | ARVC    | DRVC    | SVC     | TRSC-CVPM | TRSC-RVCM | CHMSL   |
+----------------+---------+---------+---------+-----------+-----------+---------+
| VC_RVCM_Prsnt  | Present | Present |         |           | Present   | Absent  |
+----------------+---------+---------+---------+-----------+-----------+---------+
| Dgtl_RVC_PRSNT | Analog  | Digital | Digital | Digital   | Digital   |         |
+----------------+---------+---------+---------+-----------+-----------+---------+
| VC_SVC_Prsnt   | -       | -       | Present | Present   |           |         |
+----------------+---------+---------+---------+-----------+-----------+---------+
| NetCfg_CVPM    | -       | -       | Present | Present   |           |         |
+----------------+---------+---------+---------+-----------+-----------+---------+
| NetCfg_TRSCM   | -       | -       |         | Present   | Present   |         |
+----------------+---------+---------+---------+-----------+-----------+---------+
| VC_CHMSL_Prsnt |         |         |         |           |           | Present |
+----------------+---------+---------+---------+-----------+-----------+---------+

*/

void CameraTypeProvider::detectCameraTypeHDCC(CarlineType carlineType)
{
    do {
        if (ProxiValueGetter::isProxiValueEqual(PNET_PROXI_REAR_VIEW_CAMERA, mReader,
                                                REAR_VIEW_CAMERA_PRESENT) &&
            ProxiValueGetter::isProxiValueEqual(PNET_PROXI_DGTL_RVC_PRSNT, mReader,
                                                DGTL_RVC_ANALOG)) {
            if (supportCameraType(carlineType, CamType::CT_ARVC)) {
                mCameraType = CamType::CT_ARVC;
            }

            break;
        }

        if (ProxiValueGetter::isProxiValueEqual(PNET_PROXI_REAR_VIEW_CAMERA, mReader,
                                                REAR_VIEW_CAMERA_PRESENT) &&
            ProxiValueGetter::isProxiValueEqual(PNET_PROXI_DGTL_RVC_PRSNT, mReader,
                                                DGTL_RVC_DIGITAL)) {
            if (mTrscmValue) {
                if (supportCameraType(carlineType, CamType::CT_TRSC_RVCM)) {
                    mCameraType = CamType::CT_TRSC_RVCM;
                }
            }
            else {
                if (supportCameraType(carlineType, CamType::CT_DRVC)) {
                    mCameraType = CamType::CT_DRVC;
                }
            }

            break;
        }

        if (ProxiValueGetter::isProxiValueEqual(PNET_PROXI_DGTL_RVC_PRSNT, mReader,
                                                DGTL_RVC_DIGITAL) &&
            ProxiValueGetter::isProxiValueEqual(PNET_PROXI_FULL_CENTRAL_VISION, mReader,
                                                FULL_CENTRAL_VISION_PROCESSING_PRESENT) &&
            ProxiValueGetter::isProxiValueEqual(PNET_PROXI_CVPM, mReader, CVPM_PRESENT)) {
            if (mTrscmValue) {
                if (supportCameraType(carlineType, CamType::CT_TRSC_CVPM)) {
                    mCameraType = CamType::CT_TRSC_CVPM;
                }
            }
            else {
                if (supportCameraType(carlineType, CamType::CT_SVC)) {
                    mCameraType = CamType::CT_SVC;
                }
            }

            break;
        }

        if (ProxiValueGetter::isProxiValueEqual(PNET_PROXI_REAR_CAMERA_PRESENT, mReader,
                                                RVCM_ABSENT) &&
            ProxiValueGetter::isProxiValueEqual(PNET_PROXI_CHMSL_CAMERA, mReader, CHMSL_PRESENT)) {
            if (supportCameraType(carlineType, CamType::CT_CHMSL)) {
                mCameraType = CamType::CT_CHMSL;
            }

            break;
        }
    } while (false);  // LCOV_EXCL_LINE
}

void CameraTypeProvider::detectCameraTypeSR22(CarlineType carlineType)
{
    if (carlineType == CarlineType::CL_DT) {
        detectCameraTypeDT();
    }
    else if (isHDCC(carlineType)) {
        detectCameraTypeHDCC(carlineType);
    }
    else if (carlineType == CarlineType::CL_DS || carlineType == CarlineType::CL_RU) {
        uint8_t proxiValue;
        if (ProxiValueGetter::getProxiValue(PNET_PROXI_REAR_VIEW_CAMERA, mReader, proxiValue)) {
            if (proxiValue == REAR_VIEW_CAMERA_PRESENT) {
                if (carlineType == CarlineType::CL_RU) {
                    mCameraType = CamType::CT_ARVC;
                }
                else if (ProxiValueGetter::getProxiValue(PNET_PROXI_DGTL_RVC_PRSNT, mReader,
                                                         proxiValue)) {
                    if (proxiValue == DGTL_RVC_ANALOG &&
                        supportCameraType(carlineType, CamType::CT_ARVC)) {
                        mCameraType = CamType::CT_ARVC;
                    }
                }
            }
        }
    }
}

void CameraTypeProvider::detectCameraTypeDT()
{
    uint8_t proxiValue;

    if (ProxiValueGetter::getProxiValue(PNET_PROXI_REAR_VIEW_CAMERA, mReader, proxiValue)) {
        if (proxiValue == REAR_VIEW_CAMERA_PRESENT) {
            if (mTrscmValue) {
                if (supportCameraType(CarlineType::CL_DT, CamType::CT_TRSC_RVCM)) {
                    mCameraType = CamType::CT_TRSC_RVCM;
                }
            }
            else {
                if (supportCameraType(CarlineType::CL_DT, CamType::CT_DRVC)) {
                    mCameraType = CamType::CT_DRVC;
                }
            }
        }
        else if (proxiValue == REAR_VIEW_CAMERA_ABSENT) {
            if (ProxiValueGetter::isProxiValueEqual(PNET_PROXI_FULL_CENTRAL_VISION, mReader,
                                                    FULL_CENTRAL_VISION_PROCESSING_PRESENT)) {
                if (ProxiValueGetter::isProxiValueEqual(PNET_PROXI_CVPM, mReader, CVPM_PRESENT)) {
                    if (mTrscmValue) {
                        if (supportCameraType(CarlineType::CL_DT, CamType::CT_TRSC_CVPM)) {
                            mCameraType = CamType::CT_TRSC_CVPM;
                        }
                    }
                    else {
                        if (supportCameraType(CarlineType::CL_DT, CamType::CT_SVC)) {
                            mCameraType = CamType::CT_SVC;
                        }
                    }
                }
            }
        }
    }
}

void CameraTypeProvider::detectCameraTypeDT25()
{
    do {
        uint8_t proxiValue;

        if (ProxiValueGetter::getProxiValue(PROXI_SURROUND_VIEW_CAMERA, mReader, proxiValue)) {
            if (proxiValue == SVC_PRESENT) {
                break;
            }
        }

        if (ProxiValueGetter::getProxiValue(PROXI_REAR_VIEW_CAMERA, mReader, proxiValue)) {
            if (proxiValue == REAR_VIEW_CAMERA_PRESENT) {
                if (ProxiValueGetter::getProxiValue(PROXI_TRAILER_REVERSE_STEERING_PRESENCE,
                                                    mReader, proxiValue)) {
                    if (proxiValue == TRAILER_REVERSE_STEERING_ABSENT) {
                        if (ProxiValueGetter::getProxiValue(PROXI_TRAILER_HITCH_ASSIST_PRESENCE,
                                                            mReader, proxiValue)) {
                            if (proxiValue == TRAILER_HITCH_ASSIST_PRESENT) {
                                if (supportCameraType(CarlineType::CL_DT25,
                                                      CamType::CT_TRSC_RVCM)) {
                                    mCameraType = CamType::CT_TRSC_RVCM;
                                }

                                break;
                            }
                            else if (proxiValue == TRAILER_HITCH_ASSIST_ABSENT) {
                                if (supportCameraType(CarlineType::CL_DT25, CamType::CT_DRVC)) {
                                    mCameraType = CamType::CT_DRVC;
                                    break;
                                }
                            }
                        }
                    }
                    else if (proxiValue == TRAILER_REVERSE_STEERING_PRESENT) {
                        if (ProxiValueGetter::getProxiValue(PROXI_CAN_NODE_24, mReader,
                                                            proxiValue)) {
                            if (proxiValue == CAN_NODE_24_PRESENT) {
                                if (supportCameraType(CarlineType::CL_DT25, CamType::CT_CVADAS)) {
                                    mCameraType = CamType::CT_CVADAS;
                                    break;
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    while (false);
}

void CameraTypeProvider::detectCameraType()
{
    uint8_t id = mVehicleLineIDProvider.getVehicleLineID();

    if (mVehicleLineIDProvider.isTruck()) {
        uint8_t meID = mMeVehicleLineProvider.getMeVehicleLineID();

        CarlineType carlineType = CarLineDetector::vehicleLineIDTruckToCarLineType(id, meID);
        detectCameraTypeSR22(carlineType);
    }
    else {
        CarlineType carlineType = CarLineDetector::vehicleLineIDToCarLineType(id);

        const std::string cvPamCanNodePresence{
            carlineType == CarlineType::CL_WL ? PROXI_CVPAM_PRESENCE : PROXI_CAN_NODE_81};

        do {
            if (carlineType == CarlineType::CL_DT25) {
                detectCameraTypeDT25();
                break;
            }

            uint8_t proxiValue;

            if (!ProxiValueGetter::getProxiValue(PROXI_REAR_VIEW_CAMERA, mReader, proxiValue)) {
                break;
            }

            if (proxiValue == REAR_VIEW_CAMERA_PRESENT) {
                if (supportCameraType(carlineType, CamType::CT_ARVC)) {
                    mCameraType = CamType::CT_ARVC;
                }
                else if (supportCameraType(carlineType, CamType::CT_DRVC)) {
                    mCameraType = CamType::CT_DRVC;
                }
                break;
            }

            if (!ProxiValueGetter::getProxiValue(cvPamCanNodePresence, mReader, proxiValue)) {
                break;
            }

            if (proxiValue == CVPAM_CAN_NODE_PRESENT) {
                if (!ProxiValueGetter::getProxiValue(PROXI_SURROUND_VIEW_CAMERA, mReader,
                                                     proxiValue)) {
                    break;
                }

                if (proxiValue == SVC_PRESENT && supportCameraType(carlineType, CamType::CT_SVC)) {
                    mCameraType = CamType::CT_SVC;
                    break;
                }

                if (!ProxiValueGetter::getProxiValue(PROXI_FORWARD_FACING_CAMERA, mReader,
                                                     proxiValue)) {
                    break;
                }

                if (proxiValue == FORWARD_FACING_CAMERA_PRESENT &&
                    supportCameraType(carlineType, CamType::CT_FFC)) {
                    mCameraType = CamType::CT_FFC;
                }
            }

        } while (false);
    }

    mIsRead = true;

    MLOGD(LogFuncId::NRVC, CameraTypeProvider_detectCameraType_cameraType,
          static_cast<uint8_t>(mCameraType));
}

CamType CameraTypeProvider::getCameraType()
{
    if (!mIsRead) {
        detectCameraType();
    }
    return mCameraType;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
