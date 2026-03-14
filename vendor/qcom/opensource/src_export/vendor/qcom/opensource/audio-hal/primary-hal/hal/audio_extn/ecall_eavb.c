/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "audio_hw_ecall_eavb"
#define LOG_NDEBUG 1
//#define LOG_NDDEBUG 0

#include <errno.h>
#include <cutils/log.h>

#include "audio_hw.h"
#include "platform.h"
#include "platform_api.h"
#include <stdlib.h>
#include <cutils/str_parms.h>
#include <audio_extn/audio_signal_processing/AudioSignalProcessing.h>
#include "audio_extn.h"

static const char *AUDIO_PARAMETER_HFP = "hfp_enable";
static const char *AUDIO_PARAMETER_HFP_START = "hfp_start";

struct ecall_eavb_module {
    bool is_ecall_eavb_running;
    bool is_hfp_is_running;
    bool is_ecall_is_delayed;
    char delayed_config[512];
    int delayed_rate;
    audio_usecase_t ucid;
};

static struct ecall_eavb_module eavb_module = {
        .is_ecall_eavb_running = false,
        .ucid = USECASE_AUDIO_ECALL_EAVB_UPLINK,
};

static int32_t start_ecall_eavb(struct audio_device *adev) {
    int32_t ret = 0;
    struct audio_usecase *uc_uplink_info = NULL;
    struct audio_usecase uc_downlink_info;

    ALOGD("%s: enter, adev - %p", __func__, adev);

    if (eavb_module.is_ecall_eavb_running) {
        ALOGE("%s: E-CALL EAVB is already started", __func__);
        return -EINVAL;
    }

    uc_uplink_info = (struct audio_usecase *) calloc(1, sizeof(struct audio_usecase));

    if (!uc_uplink_info) {
        ALOGE("%s: failed to allocate usecase struct", __func__);
        return -ENOMEM;
    }

    eavb_module.ucid = USECASE_AUDIO_ECALL_EAVB_UPLINK;
    uc_uplink_info->id = eavb_module.ucid;
    uc_uplink_info->type = PCM_HFP_CALL;
    uc_uplink_info->stream.out = adev->primary_output;
    uc_uplink_info->devices = adev->primary_output->devices;
    uc_uplink_info->in_snd_device = SND_DEVICE_NONE;
    uc_uplink_info->out_snd_device = SND_DEVICE_NONE;

    list_add_tail(&adev->usecase_list, &uc_uplink_info->list);
    select_devices(adev, eavb_module.ucid);
    memcpy(&uc_downlink_info, uc_uplink_info, sizeof(struct audio_usecase));

    uc_downlink_info.id = USECASE_AUDIO_ECALL_EAVB_DOWNLINK;

    if ((uc_uplink_info->out_snd_device != SND_DEVICE_NONE) ||
        (uc_uplink_info->in_snd_device != SND_DEVICE_NONE)) {
        if (audio_extn_ext_hw_plugin_usecase_start(adev->ext_hw_plugin, uc_uplink_info))
            ALOGE("%s: failed to start ext hw plugin", __func__);

        /* Set cached mic mute upon eavb start */
        ALOGD("%s: Step 6", __func__);
        bool mute = false;
        audio_extn_ext_hw_plugin_get_mic_mute(adev->ext_hw_plugin, &mute);
        if (audio_extn_ext_hw_plugin_set_mic_mute(adev->ext_hw_plugin, mute))
            ALOGE("%s: failed to set mic mute", __func__);
    }

    //Calibrate the downlink
    audio_extn_utils_update_stream_app_type_cfg_for_usecase(adev, &uc_downlink_info);
    audio_extn_utils_send_audio_calibration(adev, &uc_downlink_info);
    audio_extn_utils_send_app_type_cfg(adev, &uc_downlink_info);

    eavb_module.is_ecall_eavb_running = true;

    ALOGD("%s: exit: status(%d)", __func__, ret);
    return 0;
}

static int32_t stop_ecall_eavb(struct audio_device *adev) {
    int32_t ret = 0;
    struct audio_usecase *uc_info = NULL;

    ALOGD("%s: enter", __func__);
    if (eavb_module.is_ecall_eavb_running) {
        eavb_module.is_ecall_eavb_running = false;

        uc_info = get_usecase_from_list(adev, eavb_module.ucid);
        if (uc_info == NULL) {
            ALOGE("%s: Could not find the usecase (%d) in the list", __func__, eavb_module.ucid);
            return -EINVAL;
        }

        if ((uc_info->out_snd_device != SND_DEVICE_NONE) ||
            (uc_info->in_snd_device != SND_DEVICE_NONE)) {
            if (audio_extn_ext_hw_plugin_usecase_stop(adev->ext_hw_plugin, uc_info))
                ALOGE("%s: failed to stop ext hw plugin", __func__);
        }

        /* 2. Disable echo reference while stopping eavb */
        platform_set_echo_reference(adev, false, uc_info->devices);

        /* 3. Get and set stream specific mixer controls */
        disable_audio_route(adev, uc_info);

        /* 4. Disable the rx and tx devices */
        disable_snd_device(adev, uc_info->out_snd_device);
        disable_snd_device(adev, uc_info->in_snd_device);

        list_remove(&uc_info->list);
        free(uc_info);
    } else {
        ALOGE("%s: E-CALL EAVB is not running", __func__);
        return -EINVAL;
    }

    ALOGD("%s: exit: status(%d)", __func__, ret);
    return ret;
}

int ecall_eavb_delay_processing(struct audio_device *adev) {
    int result = 0;
    if (eavb_module.is_ecall_is_delayed && !eavb_module.is_ecall_eavb_running) {
        ALOGD("%s: start delayed eavb", __func__);
        result = start_ecall_eavb(adev);
        if (!result) {
            asp_start(ASP_USECASE_ECALL_EAVB);
        } else {
            ALOGE("%s: start_ecall_eavb failed", __func__);
        }
        eavb_module.delayed_rate = 0;
        memset(eavb_module.delayed_config, 0, sizeof(eavb_module.delayed_config));
        eavb_module.is_ecall_is_delayed = false;
    }
    return result;
}

int audio_extn_ecall_eavb_set_parameters(struct audio_device *adev, struct str_parms *parms) {
    ALOGV("%s: called ...", __func__);

    int32_t result = 0, usecase = -1, rate = -1, get_param_result=0;
    char value[512] = {0};

    char *str = str_parms_to_str(parms);
    ALOGD("%s: Params: %s", __func__, !str ? "no":str);

    get_param_result = str_parms_get_str(parms, AUDIO_PARAMETER_HFP, value, sizeof(value));
    if (get_param_result >= 0) {
        ALOGD("%s: get_param_result >= 0", __func__);
        if (!strncmp(value, "true", sizeof(value))) {
            ALOGD("%s: value is true", __func__);
            eavb_module.is_hfp_is_running = true;
        } else {
            result = ecall_eavb_delay_processing(adev);
            eavb_module.is_hfp_is_running = false;
        }
    }
    memset(value, 0, sizeof(value));

    get_param_result = str_parms_get_str(parms, AUDIO_PARAMETER_HFP_START, value, sizeof(value));
    if (get_param_result >= 0) {
        if (!strncmp(value, "false", sizeof(value))) {
            result = ecall_eavb_delay_processing(adev);
            eavb_module.is_hfp_is_running = false;
        }
    }
    memset(value, 0, sizeof(value));

    str_parms_get_int(parms, AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_USE_CASE, &usecase);
    ALOGD("%s: usecase is %d", __func__, usecase);

    if (ASP_USECASE_ECALL_EAVB == usecase) {
        ALOGD("%s: USECASE_ECALL_EAVB", __func__);
        str_parms_get_int(parms, AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_RATE, &rate);
        get_param_result = str_parms_get_str(parms, AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_START, value,
                                   sizeof(value));
        if (get_param_result >= 0) {
            ALOGD("%s: get_param_result >= 0", __func__);
            if (!strncmp(value, "true", sizeof(value))) {
                ALOGD("%s: value is true", __func__);
                // start block
                if (eavb_module.is_hfp_is_running) {
                    eavb_module.is_ecall_is_delayed = true;
                    ALOGD("%s: ecall_is_delayed", __func__);
                } else {
                    result = start_ecall_eavb(adev);
                }
                memset(value, 0, sizeof(value));

                str_parms_get_str(parms, AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_CONF, value,
                                  sizeof(value));
                if (!eavb_module.is_ecall_is_delayed) {
                    if (!result) {
                        asp_start(ASP_USECASE_ECALL_EAVB);
                    }
                } else {
                    eavb_module.delayed_rate = rate;
                    strcpy(eavb_module.delayed_config, value);
                }
            } else {
                // stop block
                eavb_module.delayed_rate = 0;
                memset(eavb_module.delayed_config, 0, sizeof(eavb_module.delayed_config));
                eavb_module.is_ecall_is_delayed = false;

                asp_stop(ASP_USECASE_ECALL_EAVB);
                result = stop_ecall_eavb(adev);
            }
        }
    }

    return result;
}
