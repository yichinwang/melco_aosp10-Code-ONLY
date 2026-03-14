/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GridlineSender.h"
#include "Log/VehicleCameraDaemonLog.h"
#include "Settings/SettingsConstants.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {

const std::vector<uint8_t> GRIDLINE_PAYLOAD{0x46, 0x3};
const std::vector<uint8_t> SVC_GRIDLINE_PAYLOAD{0x71};
const std::vector<uint8_t> FFC_GRIDLINE_PAYLOAD{0xa6};
const std::vector<uint8_t> CHMSL_GRIDLINE_PAYLOAD{0xaf};
const std::vector<uint8_t> DYNAMIC_CHMSL_CENTERLINE_PAYLOAD{0xc0};

const uint8_t DYNAMIC_GRIDLINE_OFF{0x0};
const uint8_t DYNAMIC_GRIDLINE_ON{0x1};
const uint8_t STATIC_GRIDLINE_OFF{0x10};
const uint8_t STATIC_GRIDLINE_ON{0x11};

const uint8_t CFG_DSBL{0x1};
const uint8_t CFG_ENBL{0x2};
}  // namespace

GridlineSender::GridlineSender(ICpuComClient& cpuComClient)
    : mCpuComClient{cpuComClient}
{
}

void GridlineSender::onSettingChanged(ESettingType setting, const SettingsVariant& value)
{
    std::vector<uint8_t> resultPayload = getSettingPayload(setting);

    uint8_t gridlineStatus{0};

    auto res = value.get<EVehicleSettingStatus>();
    if (res) {
        bool offOnValue{*res == EVehicleSettingStatus::ON};

        MLOGI(LogFuncId::NRVC, LogId::GridlineSender_onSettingChanged,
              static_cast<uint32_t>(setting), static_cast<uint32_t>(*res));

        switch (setting) {
        case ESettingType::DYNAMIC_GUIDELINE:
            gridlineStatus = offOnValue ? DYNAMIC_GRIDLINE_ON : DYNAMIC_GRIDLINE_OFF;
            break;
        case ESettingType::STATIC_GUIDELINE:
            gridlineStatus = offOnValue ? STATIC_GRIDLINE_ON : STATIC_GRIDLINE_OFF;
            break;
        case ESettingType::SVC_GUIDELINE:
        case ESettingType::FFC_GUIDELINE:
        case ESettingType::CHMSL_GUIDELINE:
        case ESettingType::DYNAMIC_CHMSL_CENTERLINE:
        case ESettingType::CHMSL_GUIDANCELINE:
            gridlineStatus = offOnValue ? CFG_ENBL : CFG_DSBL;
            break;
        default:
            MLOGW(LogFuncId::NRVC, LogId::GridlineSender_onSettingChanged_invalid_setting_type,
                  static_cast<uint8_t>(setting));
            break;
        }
    }

    resultPayload.push_back(gridlineStatus);
    mCpuComClient.sendCommand(SETTINGS_REQUEST, resultPayload);
}

std::vector<uint8_t> GridlineSender::getSettingPayload(ESettingType setting)
{
    std::vector<uint8_t> payload;
    switch (setting) {
    case ESettingType::STATIC_GUIDELINE:
    case ESettingType::DYNAMIC_GUIDELINE:
        payload = GRIDLINE_PAYLOAD;
        break;
    case ESettingType::SVC_GUIDELINE:
        payload = SVC_GRIDLINE_PAYLOAD;
        break;
    case ESettingType::FFC_GUIDELINE:
        payload = FFC_GRIDLINE_PAYLOAD;
        break;
    case ESettingType::CHMSL_GUIDELINE:
        payload = CHMSL_GRIDLINE_PAYLOAD;
        break;
    case ESettingType::DYNAMIC_CHMSL_CENTERLINE:
        payload = DYNAMIC_CHMSL_CENTERLINE_PAYLOAD;
        break;
    default:
        break;
    }
    return payload;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
