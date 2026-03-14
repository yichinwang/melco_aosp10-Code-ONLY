#include "AutomaticModeControllerUnit/AutomaticModeConfig.h"
#include "AutomaticMode/AutoGearBoxDelayAccordanceChecker.h"
#include "AutomaticMode/ManualGearBoxDelayAccordanceChecker.h"
#include "Base/GreaterOrEqualLimit.h"
#include "Log/VehicleCameraDaemonLog.h"

#include "Base/CameraDaemonConstants.h"

using namespace std::chrono_literals;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace AutomaticModeConfig {

const std::chrono::microseconds sStartDelayLong{750ms};
const std::chrono::microseconds sStartDelayShort{400ms};
const std::chrono::microseconds sNoStartDelay{0us};
const std::chrono::microseconds sStopDelay{10s};

const unsigned sStopCameraSpeed{130};                    // 13 km/h * 10
const unsigned sStopCameraSpeedConvertedFromMiles{128};  // 12.8 km/h * 10

unsigned getMaxSpeed(CarlineType carline)
{
    unsigned speed{sStopCameraSpeed};

    switch (carline) {
    case CarlineType::CL_DS:
    case CarlineType::CL_D2:
    case CarlineType::CL_DD:
    case CarlineType::CL_DP:
    case CarlineType::CL_DF:
    case CarlineType::CL_DJ:
    case CarlineType::CL_DT:
    case CarlineType::CL_WL:
    case CarlineType::CL_RU:
    case CarlineType::CL_DT25:
        speed = sStopCameraSpeedConvertedFromMiles;
        break;
    default:
        MLOGW(LogFuncId::NRVC,
              LogId::AutomaticModeConfig_getMaxSpeed_carline_not_supported_default_speed,
              static_cast<uint8_t>(carline), static_cast<uint32_t>(speed));
        break;
    }

    return speed;
}

std::shared_ptr<IChecker<SpeedData>> getSpeedChecker(CarlineType carline)
{
    unsigned limit = getMaxSpeed(carline);

    std::shared_ptr<IChecker<SpeedData>> checker;

    switch (carline) {
    case CarlineType::CL_DS:
    case CarlineType::CL_D2:
    case CarlineType::CL_DD:
    case CarlineType::CL_DP:
    case CarlineType::CL_DF:
    case CarlineType::CL_DT:
    case CarlineType::CL_DJ:
    case CarlineType::CL_RU:
        checker = std::make_shared<GreaterOrEqualLimit>(limit, VEHICLE_SPEED_VSO_SNA_GEN3_VALUE);
        break;
    case CarlineType::CL_WL:
    case CarlineType::CL_DT25:
        checker = std::make_shared<GreaterOrEqualLimit>(limit, VEHICLE_SPEED_VSO_SNA_VALUE);
        break;
    default:
        MLOGW(LogFuncId::NRVC,
              LogId::AutomaticModeConfig_getSpeedChecker_not_supported_configuration,
              static_cast<uint8_t>(carline));
        break;
    }

    return checker;
}

std::unique_ptr<IChecker<EShiftLeverPosition>> getDelayAccordanceChecker(
    CarlineType carline,
    ITransmissionTypeChecker& transmissionTypeChecker)
{
    std::unique_ptr<IChecker<EShiftLeverPosition>> checker;

    bool transmissionType = transmissionTypeChecker.isManualTransmission();

    MLOGD(LogFuncId::NRVC,
          LogId::AutomaticModeConfig_getDelayAccordanceChecker_get_checker_for_carline_and_gearbox,
          static_cast<uint8_t>(carline), static_cast<bool>(transmissionType));

    switch (carline) {
    case CarlineType::CL_DS:
    case CarlineType::CL_D2:
    case CarlineType::CL_DJ:
    case CarlineType::CL_DT:
    case CarlineType::CL_DD:
    case CarlineType::CL_DP:
    case CarlineType::CL_DF:
    case CarlineType::CL_RU:
        if (transmissionType) {
            checker = std::make_unique<ManualGearBoxDelayAccordanceChecker>();
        }
        else {
            checker = std::make_unique<AutoGearBoxDelayAccordanceChecker>();
        }
        break;
    case CarlineType::CL_WL:
    case CarlineType::CL_DT25:
        if (!transmissionType) {
            checker = std::make_unique<AutoGearBoxDelayAccordanceChecker>();
        }
        break;
    default:

        break;
    }

    if (!checker) {
        MLOGW(LogFuncId::NRVC,
              LogId::AutomaticModeConfig_getDelayAccordanceChecker_not_supported_configuration,
              static_cast<uint8_t>(carline), static_cast<bool>(transmissionType));
    }

    return checker;
}

std::chrono::microseconds getStartDelay(CarlineType carline,
                                        CamType camera,
                                        ITransmissionTypeChecker& transmissionTypeChecker)
{
    auto delay = sStartDelayShort;
    switch (carline) {
    case CarlineType::CL_DS:
    case CarlineType::CL_D2:
    case CarlineType::CL_DD:
    case CarlineType::CL_DF:
    case CarlineType::CL_DP:
    case CarlineType::CL_DJ:
    case CarlineType::CL_DT:
    case CarlineType::CL_WL:
    case CarlineType::CL_RU:
    case CarlineType::CL_DT25:
        delay = sStartDelayLong;
        break;
    default:
        MLOGW(LogFuncId::NRVC,
              LogId::AutomaticModeConfig_getStartDelay_carline_not_supported_default_start_delay_us,
              static_cast<uint8_t>(carline), static_cast<uint32_t>(sStartDelayShort.count()));

        break;
    }

    return delay;
}

std::chrono::microseconds getStopDelay() { return sStopDelay; }

ESettingType getDelayType(CamType camType)
{
    ESettingType res{ESettingType::DELAY};
    if (camType == CamType::CT_SVC || camType == CamType::CT_TRSC_CVPM) {
        res = ESettingType::SVC_DELAY;
    }
    return res;
}

}  // namespace AutomaticModeConfig

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
