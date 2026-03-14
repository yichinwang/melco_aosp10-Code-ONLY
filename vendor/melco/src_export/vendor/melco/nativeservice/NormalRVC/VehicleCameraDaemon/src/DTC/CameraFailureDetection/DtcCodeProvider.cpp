/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <set>

#include "DtcCodeProvider.h"
#include "Log.h"
#include "Log/VehicleCameraDaemonLog.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

namespace {
struct FailureCodes {
    std::set<CamType> camTypes;
    std::set<CarlineType> carlines;
    DtcCode code;
};

const std::map<FailureDetectionType, std::vector<FailureCodes>> kDtcCodes = {

    {FailureDetectionType::VideoInputMissing,
     std::vector<FailureCodes>{
         {{
              CamType::CT_ARVC,
          },
          {
              CarlineType::CL_DS,
              CarlineType::CL_RU,
          },
          DtcCode{0xA8, 0x0B, 0x00}},

         // Detect video input missing
         {{
              CamType::CT_DRVC,
          },
          {// AtlHi
           CarlineType::CL_WL, CarlineType::CL_DT25,
           // Pnet - DT
           CarlineType::CL_DT,
           // Pnet - HDCC
           CarlineType::CL_DJ, CarlineType::CL_D2, CarlineType::CL_DD, CarlineType::CL_DF,
           CarlineType::CL_DP},
          DtcCode{0xC2, 0x64, 0x00}},

         {{
              CamType::CT_SVC,
              CamType::CT_FFC,
              CamType::CT_CVADAS,
          },
          {// AtlHi
           CarlineType::CL_WL, CarlineType::CL_DT25,
           // Pnet - DT
           CarlineType::CL_DT,
           // Pnet - HDCC
           CarlineType::CL_DJ, CarlineType::CL_D2, CarlineType::CL_DD, CarlineType::CL_DF,
           CarlineType::CL_DP},
          DtcCode{0x94, 0x96, 0x00}},

         {{
              CamType::CT_TRSC_RVCM,
          },
          {// AtlHi
           CarlineType::CL_DT25},
          DtcCode{0xC2, 0x64, 0x00}},

         {{
              CamType::CT_TRSC_RVCM,
              CamType::CT_TRSC_CVPM,
          },
          {// Pnet - DT
           CarlineType::CL_DT,
           // Pnet - HDCC
           CarlineType::CL_DJ, CarlineType::CL_D2, CarlineType::CL_DD, CarlineType::CL_DF,
           CarlineType::CL_DP},
          DtcCode{0x94, 0xCA, 0x00}},
     }},

    // LVDS signal failure - Internal error
    {FailureDetectionType::InternalError,
     std::vector<FailureCodes>{
         {{
              CamType::CT_DRVC,
              CamType::CT_TRSC_RVCM,
          },
          {// AtlHi
           CarlineType::CL_WL, CarlineType::CL_DT25,
           // Pnet - DT
           CarlineType::CL_DT,
           // Pnet - HDCC
           CarlineType::CL_DJ, CarlineType::CL_D2, CarlineType::CL_DD, CarlineType::CL_DF,
           CarlineType::CL_DP},
          DtcCode{0xA2, 0x99, 0x00}},
     }},

    // LVDS signal failure - External error
    {FailureDetectionType::ExternalError,
     std::vector<FailureCodes>{
         {{
              CamType::CT_DRVC,
              CamType::CT_TRSC_RVCM,
          },
          {// AtlHi
           CarlineType::CL_WL, CarlineType::CL_DT25,
           // Pnet - DT
           CarlineType::CL_DT,
           // Pnet - HDCC
           CarlineType::CL_DJ, CarlineType::CL_D2, CarlineType::CL_DD, CarlineType::CL_DF,
           CarlineType::CL_DP},
          DtcCode{0xA1, 0x7A, 0x9A}},
     }},

    // LVDS signal failure - Missing Message (Timeout)
    {FailureDetectionType::Timeout,
     std::vector<FailureCodes>{
         {{
              CamType::CT_DRVC,
              CamType::CT_TRSC_RVCM,
          },
          {// AtlHi
           CarlineType::CL_WL, CarlineType::CL_DT25,
           // Pnet - DT
           CarlineType::CL_DT,
           // Pnet - HDCC
           CarlineType::CL_DJ, CarlineType::CL_D2, CarlineType::CL_DD, CarlineType::CL_DF,
           CarlineType::CL_DP},
          DtcCode{0xA1, 0x7A, 0x87}},
     }},

    // Vehicle Configuration Mismatch
    {FailureDetectionType::Misconfiguration,
     std::vector<FailureCodes>{
         {{
              CamType::CT_SVC,
              CamType::CT_FFC,
              CamType::CT_TRSC_CVPM,
          },
          {CarlineType::CL_WL},
          DtcCode{0xA2, 0x3B, 0x00}},
     }},
};

}  // namespace

DtcCodeProvider::DtcCodeProvider(const CarlineType carline, ICameraTypeProvider& cameraTypeProvider)
    : mCodes{DtcCodeProvider::createFailureMap(carline, cameraTypeProvider.getCameraType())}
{
}

DtcCode DtcCodeProvider::getDtcCode(FailureDetectionType type) const
{
    DtcCode code{};
    const auto it = mCodes.find(type);
    if (it != mCodes.end())
        code = it->second;
    return code;
}

std::vector<DtcCode> DtcCodeProvider::getDtcCodes() const
{
    auto get_value = [](std::pair<FailureDetectionType, DtcCode> const& p) { return p.second; };
    std::vector<DtcCode> codes{mCodes.size()};
    std::transform(mCodes.cbegin(), mCodes.cend(), codes.begin(), get_value);
    return codes;
}

DtcCodeMap DtcCodeProvider::DtcCodeProvider::createFailureMap(const CarlineType carline,
                                                              const CamType camType)
{
    DtcCodeMap failureMap;
    DtcCodeMap::size_type addedCount{0};

    for (auto& failure : kDtcCodes) {
        for (auto& item : failure.second) {
            if (item.carlines.find(carline) != item.carlines.end() &&
                item.camTypes.find(camType) != item.camTypes.end()) {
                // insert() is more efficient, but documentation can be with duplicates.
                failureMap[failure.first] = item.code;

                ++addedCount;
            }
        }
    }

    if (failureMap.size() != addedCount) {
        MLOGE(LogFuncId::NRVC, LogId::DtcCodeProvider_createFailureMap);
    }

    return failureMap;
}
