/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DisplayAPIProxy.h"
#include "Log/VehicleCameraDaemonLog.h"

#define API_HANDLE_DEFAULT UINT64_MAX
#define DISP_ID_DEFAULT UINT32_MAX

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
constexpr int32_t SUCCESS = 0;
const uint32_t ActiveDisplayStatus = 1;
const uint32_t DisplayEnableMode = 1;

}  // namespace

DisplayAPIProxy::DisplayAPIProxy()
    : mHandle{API_HANDLE_DEFAULT}
    , mDispID{DISP_ID_DEFAULT}
{
}

void DisplayAPIProxy::deinitialize()
{
    int ret = disp_api_deinit(mHandle, 0);
    MLOGD(LogFuncId::NRVC, LogId::DisplayAPIProxy_deinit, ret);
    mHandle = API_HANDLE_DEFAULT;
    mDispID = DISP_ID_DEFAULT;
}

disp_pa_range DisplayAPIProxy::initDefaultRanges() const
{
    disp_pa_range ranges;
    ranges.hue.min_val = -180;
    ranges.hue.max_val = 180;
    ranges.hue.step_val = 0;

    ranges.saturation.min_val = -1.0f;
    ranges.saturation.max_val = 1.0f;
    ranges.saturation.step_val = 0.01f;

    ranges.contrast.min_val = -1.0f;
    ranges.contrast.max_val = 1.0f;
    ranges.contrast.step_val = 0.f;
    ranges.flags = 0;
    ranges.value.max_val = 0.f;
    ranges.value.min_val = 0.f;
    ranges.value.step_val = 0.f;

    ranges.sat_threshold.max_val = 0.f;
    ranges.sat_threshold.min_val = 0.f;
    ranges.sat_threshold.step_val = 0.f;

    logRanges(ranges);

    return ranges;
}

void DisplayAPIProxy::logRanges(const disp_pa_range& ranges) const
{
    MLOGI(LogFuncId::NRVC, LogId::DisplayAPIProxy_hue_range,
          static_cast<int32_t>(ranges.hue.min_val), static_cast<int32_t>(ranges.hue.max_val),
          static_cast<uint32_t>(ranges.hue.step_val));

    MLOGI(LogFuncId::NRVC, LogId::DisplayAPIProxy_saturation_range,
          static_cast<float>(ranges.saturation.min_val),
          static_cast<float>(ranges.saturation.max_val),
          static_cast<float>(ranges.saturation.step_val));

    MLOGI(LogFuncId::NRVC, LogId::DisplayAPIProxy_contrast_range,
          static_cast<float>(ranges.contrast.min_val), static_cast<float>(ranges.contrast.max_val),
          static_cast<float>(ranges.contrast.step_val));
}

bool DisplayAPIProxy::initialize(disp_pa_range& ranges)
{
    int ret = false;
    do {
        // According to CACDF-61339 disp_api_get_global_pa_range doen't work correctly
        // The default ranges are used
        ranges = initDefaultRanges();

        if (disp_api_init(&mHandle, 0) < 0) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayAPIProxy_failed_to_init_display_api);
            break;
        }
        MLOGD(LogFuncId::NRVC, LogId::DisplayAPIProxy_received_handle, mHandle);

        uint32_t countDisplays = 0;
        uint32_t flagsCountDisplays = 0;
        display_info dispInfo;
        bool dispFound = false;
        if (SUCCESS == disp_api_get_num_displays(mHandle, &countDisplays, &flagsCountDisplays)) {
            for (uint32_t i = 0; i < countDisplays; ++i) {
                if (SUCCESS == disp_api_get_display_info(mHandle, i, &dispInfo)) {
                    MLOGI(LogFuncId::NRVC, LogId::DisplayAPIProxy_found_display, i,
                          dispInfo.disp_id, dispInfo.active_status, dispInfo.panel_name,
                          dispInfo.intf);

                    if (dispInfo.active_status == ActiveDisplayStatus) {
                        dispFound = true;
                        mDispID = dispInfo.disp_id;
                        break;
                    }
                }
            }
        }
        MLOGI(LogFuncId::NRVC, LogId::DisplayAPIProxy_number_of_displays, countDisplays);
        if (!dispFound) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayAPIProxy_failed_to_get_info_about_display);
            deinitialize();
            break;
        }

        ret = true;
    } while (false);

    return ret;
}

bool DisplayAPIProxy::getCurrDisplaySettings(disp_pa_config& config)
{
    bool ret = false;
    uint32_t enable = 1;

    if (SUCCESS == disp_api_get_global_pa_config(mHandle, mDispID, &enable, &config)) {
        ret = true;
    }
    else {
        MLOGW(LogFuncId::NRVC,
              LogId::DisplayAPIProxy_getCurrDisplaySettings_cannot_get_PAconfig_api_error);
    }

    return ret;
}

bool DisplayAPIProxy::setAllDisplaySettings(disp_pa_config& config)
{
    bool ret = true;
    int32_t disp_result = 0;

    MLOGI(LogFuncId::NRVC,
          LogId::DisplayAPIProxy_setAllDisplaySetting_values_contrast_hue_saturation,
          static_cast<float>(config.data.contrast), static_cast<int32_t>(config.data.hue),
          static_cast<float>(config.data.saturation));

    disp_result = disp_api_set_global_pa_config(mHandle, mDispID, DisplayEnableMode, &config);
    if (SUCCESS != disp_result) {
        ret = false;
        MLOGW(LogFuncId::NRVC,
              LogId::DisplayAPIProxy_setAllDisplaySetting_failed_to_set_PAconfig_error,
              static_cast<int32_t>(disp_result));
    }

    return ret;
}

bool DisplayAPIProxy::setDisplaySetting(DisplaySetting setting, float value)
{
    bool ret = false;
    uint32_t dummy_enable = 1;
    disp_pa_config config = {};

    if (SUCCESS == disp_api_get_global_pa_config(mHandle, mDispID, &dummy_enable, &config)) {
        switch (setting) {
        case DisplaySetting::HUE:
            config.data.hue = (int)value;
            break;
        case DisplaySetting::SATURATION:
            config.data.saturation = value;
            break;
        case DisplaySetting::CONTRAST:
            config.data.contrast = value;
            break;

        default:
            MLOGW(LogFuncId::NRVC,
                  LogId::DisplayAPIProxy_setDisplaySetting_unhandled_display_setting,
                  static_cast<uint8_t>(setting));
            break;
        }

        ret = setAllDisplaySettings(config);
    }
    else {
        MLOGW(LogFuncId::NRVC,
              LogId::DisplayAPIProxy_setDisplaySetting_cannot_get_PAconfig_api_error);
    }

    return ret;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
