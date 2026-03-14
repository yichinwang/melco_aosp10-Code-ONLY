/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider/OptionCamTypeProvider.h"

#include "CarLineDetector.h"
#include "ConfigProvider/CanArchTypeProvider.h"
#include "ICameraTypeProvider.h"
#include "Log/VehicleCameraDaemonLog.h"
#include "ProxiValueGetter.h"
#include "VehicleProviderForIntValue.h"
#include <set>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

const uint8_t MAX_NUMBER_OPTION_CAMERAS = 2;

namespace {

const std::string PNET_PROXI_CHMSL_CAMERA{"PNET_PROXI_CHMSL_CAMERA"};
const std::string PNET_PROXI_AUXILIARY_TRAILER_CAMERA{"PNET_PROXI_AUXILIARY_TRAILER_CAMERA"};
const std::string PROXI_AUXILIARY_TRAILER_CAMERA{"PROXI_AUXILIARY_TRAILER_CAMERA"};
const std::string PNET_PROXI_TGWM{"PNET_PROXI_TGWM"};

const uint8_t OPTION_CAMERA_TYPE_PRESENT{1};

const std::map<CarlineType, std::map<CamType, std::set<EOptionCamType>>>
    CARLINE_CAMERA_TYPE_AND_OPTION_CONFIGURATION{
        {CarlineType::CL_D2,
         {
             {CamType::CT_ARVC, {EOptionCamType::OC_CHMSL, EOptionCamType::OC_AUX1}},
             {CamType::CT_DRVC,
              {EOptionCamType::OC_CHMSL, EOptionCamType::OC_AUX1, EOptionCamType::OC_AUX2}},
             {CamType::CT_TRSC_RVCM, {EOptionCamType::OC_AUX1, EOptionCamType::OC_AUX2}},
             {CamType::CT_TRSC_CVPM,
              {EOptionCamType::OC_AUX1, EOptionCamType::OC_AUX2, EOptionCamType::OC_TRAILER}},
             {CamType::CT_SVC,
              {EOptionCamType::OC_AUX1, EOptionCamType::OC_AUX2, EOptionCamType::OC_TRAILER}},
         }},
        {CarlineType::CL_DJ,
         {
             {CamType::CT_ARVC, {EOptionCamType::OC_CHMSL, EOptionCamType::OC_AUX1}},
             {CamType::CT_DRVC,
              {EOptionCamType::OC_CHMSL, EOptionCamType::OC_AUX1, EOptionCamType::OC_AUX2}},
             {CamType::CT_TRSC_RVCM, {EOptionCamType::OC_AUX1, EOptionCamType::OC_AUX2}},
             {CamType::CT_TRSC_CVPM,
              {EOptionCamType::OC_AUX1, EOptionCamType::OC_AUX2, EOptionCamType::OC_TRAILER}},
             {CamType::CT_SVC,
              {EOptionCamType::OC_AUX1, EOptionCamType::OC_AUX2, EOptionCamType::OC_TRAILER}},
         }},
        {CarlineType::CL_DD,
         {
             {CamType::CT_ARVC, {EOptionCamType::OC_CHMSL, EOptionCamType::OC_AUX1}},
             {CamType::CT_DRVC,
              {EOptionCamType::OC_CHMSL, EOptionCamType::OC_AUX1, EOptionCamType::OC_AUX2}},
             {CamType::CT_TRSC_RVCM, {EOptionCamType::OC_AUX1, EOptionCamType::OC_AUX2}},
             {CamType::CT_TRSC_CVPM,
              {EOptionCamType::OC_AUX1, EOptionCamType::OC_AUX2, EOptionCamType::OC_TRAILER}},
             {CamType::CT_SVC,
              {EOptionCamType::OC_AUX1, EOptionCamType::OC_AUX2, EOptionCamType::OC_TRAILER}},
         }},
        {CarlineType::CL_DF,
         {
             {CamType::CT_ARVC, {EOptionCamType::OC_CHMSL, EOptionCamType::OC_AUX1}},
             {CamType::CT_DRVC,
              {EOptionCamType::OC_CHMSL, EOptionCamType::OC_AUX1, EOptionCamType::OC_AUX2}},
             {CamType::CT_TRSC_RVCM, {EOptionCamType::OC_AUX1, EOptionCamType::OC_AUX2}},
             {CamType::CT_TRSC_CVPM,
              {EOptionCamType::OC_AUX1, EOptionCamType::OC_AUX2, EOptionCamType::OC_TRAILER}},
             {CamType::CT_SVC,
              {EOptionCamType::OC_AUX1, EOptionCamType::OC_AUX2, EOptionCamType::OC_TRAILER}},
         }},
        {CarlineType::CL_DP,
         {
             {CamType::CT_ARVC, {EOptionCamType::OC_CHMSL, EOptionCamType::OC_AUX1}},
             {CamType::CT_DRVC,
              {EOptionCamType::OC_CHMSL, EOptionCamType::OC_AUX1, EOptionCamType::OC_AUX2}},
             {CamType::CT_TRSC_RVCM, {EOptionCamType::OC_AUX1, EOptionCamType::OC_AUX2}},
             {CamType::CT_TRSC_CVPM,
              {EOptionCamType::OC_AUX1, EOptionCamType::OC_AUX2, EOptionCamType::OC_TRAILER}},
             {CamType::CT_SVC,
              {EOptionCamType::OC_AUX1, EOptionCamType::OC_AUX2, EOptionCamType::OC_TRAILER}},
         }},
        {CarlineType::CL_DT,
         {
             {CamType::CT_DRVC, {EOptionCamType::OC_AUX1, EOptionCamType::OC_AUX2}},
             {CamType::CT_TRSC_RVCM, {EOptionCamType::OC_AUX1, EOptionCamType::OC_AUX2}},
             {CamType::CT_SVC,
              {EOptionCamType::OC_AUX1, EOptionCamType::OC_AUX2, EOptionCamType::OC_TRAILER}},
             {CamType::CT_TRSC_CVPM,
              {EOptionCamType::OC_AUX1, EOptionCamType::OC_AUX2, EOptionCamType::OC_TRAILER}},
         }},
        {CarlineType::CL_DT25,
         {
             {CamType::CT_DRVC, {EOptionCamType::OC_AUX1, EOptionCamType::OC_AUX2}},
             {CamType::CT_TRSC_RVCM, {EOptionCamType::OC_AUX1, EOptionCamType::OC_AUX2}},
             {CamType::CT_CVADAS, {EOptionCamType::OC_AUX1, EOptionCamType::OC_AUX2}},
         }},
    };

bool isValidConfiguration(CarlineType carline, CamType cameraType, EOptionCamType EOptionCamType)
{
    bool result{false};
    if (CARLINE_CAMERA_TYPE_AND_OPTION_CONFIGURATION.count(carline)) {
        if (CARLINE_CAMERA_TYPE_AND_OPTION_CONFIGURATION.at(carline).count(cameraType)) {
            if (CARLINE_CAMERA_TYPE_AND_OPTION_CONFIGURATION.at(carline)
                    .at(cameraType)
                    .count(EOptionCamType)) {
                result = true;
            }
        }
    }
    return result;
}

}  // namespace

OptionCamTypeProvider::OptionCamTypeProvider(const CarlineType carlineType,
                                             const CamType camType,
                                             const vehicleconfig::IVehicleConfigReader& reader)
    : mReader{reader}
    , mOrderedOptionCameras{MAX_NUMBER_OPTION_CAMERAS, EOptionCamType::OC_NONE}
    , mCamType{camType}
    , mCarlineType{carlineType}
{
    detectOptionCamTypes();
    constructOrderOptionCam();
}

void OptionCamTypeProvider::detectOptionCamTypes()
{
    CanArchTypeProvider canArchTypeProvider(mReader);
    auto canArchType = canArchTypeProvider.getCanArchType();

    if (canArchType == ECanArchType::PNET) {
        if (isValidConfiguration(mCarlineType, mCamType, EOptionCamType::OC_CHMSL)) {
            if (ProxiValueGetter::isProxiValueEqual(PNET_PROXI_CHMSL_CAMERA, mReader,
                                                    OPTION_CAMERA_TYPE_PRESENT)) {
                mSupportedOptionCamType.insert(EOptionCamType::OC_CHMSL);
            }
        }
        if (isValidConfiguration(mCarlineType, mCamType, EOptionCamType::OC_TRAILER)) {
            if (ProxiValueGetter::isProxiValueEqual(PNET_PROXI_TGWM, mReader,
                                                    OPTION_CAMERA_TYPE_PRESENT)) {
                mSupportedOptionCamType.insert(EOptionCamType::OC_TRAILER);
            }
        }
        if (isValidConfiguration(mCarlineType, mCamType, EOptionCamType::OC_AUX1) ||
            isValidConfiguration(mCarlineType, mCamType, EOptionCamType::OC_AUX2)) {
            if (ProxiValueGetter::isProxiValueEqual(PNET_PROXI_AUXILIARY_TRAILER_CAMERA, mReader,
                                                    OPTION_CAMERA_TYPE_PRESENT)) {
                if (mSupportedOptionCamType.count(EOptionCamType::OC_TRAILER)) {
                    if (isValidConfiguration(mCarlineType, mCamType, EOptionCamType::OC_AUX2)) {
                        mSupportedOptionCamType.insert(EOptionCamType::OC_AUX2);
                    }
                }
                else if (mSupportedOptionCamType.count(EOptionCamType::OC_CHMSL)) {
                    if (isValidConfiguration(mCarlineType, mCamType, EOptionCamType::OC_AUX1)) {
                        mSupportedOptionCamType.insert(EOptionCamType::OC_AUX1);
                    }
                }
                else {
                    if (isValidConfiguration(mCarlineType, mCamType, EOptionCamType::OC_AUX1)) {
                        mSupportedOptionCamType.insert(EOptionCamType::OC_AUX1);
                    }
                    if (isValidConfiguration(mCarlineType, mCamType, EOptionCamType::OC_AUX2)) {
                        mSupportedOptionCamType.insert(EOptionCamType::OC_AUX2);
                    }
                }
            }
        }
    }
    else if (canArchType == ECanArchType::AtlHi) {
        if (ProxiValueGetter::isProxiValueEqual(PROXI_AUXILIARY_TRAILER_CAMERA, mReader,
                                                OPTION_CAMERA_TYPE_PRESENT)) {
            if (isValidConfiguration(mCarlineType, mCamType, EOptionCamType::OC_AUX1)) {
                mSupportedOptionCamType.insert(EOptionCamType::OC_AUX1);
            }
            if (isValidConfiguration(mCarlineType, mCamType, EOptionCamType::OC_AUX2)) {
                mSupportedOptionCamType.insert(EOptionCamType::OC_AUX2);
            }
        }
    }

    MLOGW(LogFuncId::NRVC, OptionCamTypeProvider_detectOptionCamTypes,
          static_cast<uint8_t>(mCarlineType), static_cast<uint8_t>(mCamType),
          static_cast<bool>(mSupportedOptionCamType.count(EOptionCamType::OC_CHMSL)),
          static_cast<bool>(mSupportedOptionCamType.count(EOptionCamType::OC_AUX1)),
          static_cast<bool>(mSupportedOptionCamType.count(EOptionCamType::OC_AUX2)),
          static_cast<bool>(mSupportedOptionCamType.count(EOptionCamType::OC_TRAILER)));
}  // namespace normalrvc

void OptionCamTypeProvider::constructOrderOptionCam()
{
    // See ACam0, ACam1 in Table 5-48 Mapping for parameters and camera types
    if (mCamType == CamType::CT_ARVC) {
        if (isOptionCamTypeSupported(EOptionCamType::OC_AUX1)) {
            // No.2 ARVC, AUX1 (ARVC is mainCam)
            mOrderedOptionCameras[1] = EOptionCamType::OC_AUX1;
        }
        else if (isOptionCamTypeSupported(EOptionCamType::OC_CHMSL)) {
            // No.3 ARVC, CHMSL (ARVC is mainCam)
            mOrderedOptionCameras[1] = EOptionCamType::OC_CHMSL;
        }
    }
    else if (mCamType == CamType::CT_DRVC) {
        if (isOptionCamTypeSupported(EOptionCamType::OC_AUX1)) {
            if (isOptionCamTypeSupported(EOptionCamType::OC_AUX2)) {
                // No.5 AUX1, AUX2
                mOrderedOptionCameras[0] = EOptionCamType::OC_AUX1;
                mOrderedOptionCameras[1] = EOptionCamType::OC_AUX2;
            }
            else if (isOptionCamTypeSupported(EOptionCamType::OC_CHMSL)) {
                // No.7 AUX1, CHMSL
                mOrderedOptionCameras[0] = EOptionCamType::OC_AUX1;
                mOrderedOptionCameras[1] = EOptionCamType::OC_CHMSL;
            }
        }
        else if (isOptionCamTypeSupported(EOptionCamType::OC_CHMSL)) {
            // No.6 None, CHMSL
            mOrderedOptionCameras[0] = EOptionCamType::OC_NONE;
            mOrderedOptionCameras[1] = EOptionCamType::OC_CHMSL;
        }
    }
    else if (mCamType == CamType::CT_SVC) {
        if (isOptionCamTypeSupported(EOptionCamType::OC_AUX2)) {
            if (isOptionCamTypeSupported(EOptionCamType::OC_AUX1)) {
                // No.9 AUX1, AUX2
                mOrderedOptionCameras[0] = EOptionCamType::OC_AUX1;
                mOrderedOptionCameras[1] = EOptionCamType::OC_AUX2;
            }
            else if (isOptionCamTypeSupported(EOptionCamType::OC_TRAILER)) {
                // No.11 Trailer, AUX2
                mOrderedOptionCameras[0] = EOptionCamType::OC_TRAILER;
                mOrderedOptionCameras[1] = EOptionCamType::OC_AUX2;
            }
        }
        else if (isOptionCamTypeSupported(EOptionCamType::OC_TRAILER)) {
            // No.10 Trailer, None
            mOrderedOptionCameras[0] = EOptionCamType::OC_TRAILER;
            mOrderedOptionCameras[1] = EOptionCamType::OC_NONE;
        }
    }
    else if (mCamType == CamType::CT_TRSC_RVCM) {
        if (isOptionCamTypeSupported(EOptionCamType::OC_AUX2)) {
            if (isOptionCamTypeSupported(EOptionCamType::OC_AUX1)) {
                // No.13 AUX2, AUX1
                mOrderedOptionCameras[0] = EOptionCamType::OC_AUX1;
                mOrderedOptionCameras[1] = EOptionCamType::OC_AUX2;
            }
        }
    }
    else if (mCamType == CamType::CT_CVADAS) {
        if (isOptionCamTypeSupported(EOptionCamType::OC_AUX2)) {
            if (isOptionCamTypeSupported(EOptionCamType::OC_AUX1)) {
                // No.13 AUX2, AUX1
                mOrderedOptionCameras[0] = EOptionCamType::OC_AUX1;
                mOrderedOptionCameras[1] = EOptionCamType::OC_AUX2;
            }
        }
    }
    else if (mCamType == CamType::CT_TRSC_CVPM) {
        if (isOptionCamTypeSupported(EOptionCamType::OC_AUX2)) {
            if (isOptionCamTypeSupported(EOptionCamType::OC_AUX1)) {
                // No.15 AUX1, AUX2
                mOrderedOptionCameras[0] = EOptionCamType::OC_AUX1;
                mOrderedOptionCameras[1] = EOptionCamType::OC_AUX2;
            }
            else if (isOptionCamTypeSupported(EOptionCamType::OC_TRAILER)) {
                // No.17 Trailer, AUX2
                mOrderedOptionCameras[0] = EOptionCamType::OC_TRAILER;
                mOrderedOptionCameras[1] = EOptionCamType::OC_AUX2;
            }
        }
        else if (isOptionCamTypeSupported(EOptionCamType::OC_TRAILER)) {
            // No.16 Trailer, None
            mOrderedOptionCameras[0] = EOptionCamType::OC_TRAILER;
            mOrderedOptionCameras[1] = EOptionCamType::OC_NONE;
        }
    }
    MLOGW(LogFuncId::NRVC, OptionCamTypeProvider_constructOrderOptionCam,
          static_cast<uint8_t>(mOrderedOptionCameras[0]),
          static_cast<uint8_t>(mOrderedOptionCameras[1]));
}

std::vector<EOptionCamType> OptionCamTypeProvider::getOrderedOptionCameras() const
{
    return mOrderedOptionCameras;
}

bool OptionCamTypeProvider::isOptionCamTypeSupported(EOptionCamType optionCamType) const
{
    return mSupportedOptionCamType.count(optionCamType);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
