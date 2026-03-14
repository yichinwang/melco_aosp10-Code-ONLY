/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "audio_SignalProcessing"
#define LOG_NDEBUG 0

#include <log/log.h>

//#define VERY_VERY_VERBOSE_LOGGING
#ifdef VERY_VERY_VERBOSE_LOGGING
#define ALOGVV ALOGV
#else
#define ALOGVV(a...) ((void)0)
#endif

#include "AudioSignalProcessingCore.h"
#include "AudioSignalProcessing.h"
#include <errno.h>
#include <math.h>
#include <cutils/log.h>
#include <cutils/str_parms.h>
#include <mutex>

const char *AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_START =
        "AUDIO_SIGNAL_PROCESSING_START";
const char *AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_ENABLE =
        "AUDIO_SIGNAL_PROCESSING_ENABLE";
const char *AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_CONF =
        "AUDIO_SIGNAL_PROCESSING_CONF";
const char *AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_MIC_GAIN =
        "AUDIO_SIGNAL_PROCESSING_MIC_GAIN";
const char *AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_MIC_MUTE =
        "AUDIO_SIGNAL_PROCESSING_MIC_MUTE";
const char *AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_RATE =
        "AUDIO_SIGNAL_PROCESSING_RATE";
const char *AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_USE_CASE =
        "AUDIO_SIGNAL_PROCESSING_USE_CASE";
const char *AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_MIC_OPEN =
        "AUDIO_SIGNAL_PROCESSING_MIC_OPEN";
const char *AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_CREATE_SCD_CACHE =
        "AUDIO_SIGNAL_PROCESSING_CREATE_SCD_CACHE";
const char *AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_SWAP_MIC_IN_CHANNELS =
        "AUDIO_SIGNAL_PROCESSING_SWAP_MIC_IN_CHANNELS";
const char *AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_TOGGLE_MUTE_STATE =
        "AUDIO_SIGNAL_PROCESSING_TOGGLE_MUTE_STATE";
const char *AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_STARTED_MODE =
        "AUDIO_SIGNAL_PROCESSING_STARTED_MODE";

const char *MUTE_STATE_ON = "ON";
const char *MUTE_STATE_OFF = "OFF";
const char *MUTE_STATE_NONE = "NONE";
const char *MUTE_STATE_TOGGLE = "TOGGLE";

AudioSignalProcessingCore core;

struct asp_module {
    bool is_asp_running;
    bool is_hfp_mixer_enabled;
    bool is_asp_supported;
    bool is_asp_with_recv;
    eUsecaseMode usecase;
    eSamplingRate rate;
    unsigned int frame_size;
    bool mic_is_open;
    unsigned int card;
    bool recv_active;
    std::mutex asp_mutex;

};

static struct asp_module asp_mod{
        .is_asp_running = 0,
        .is_hfp_mixer_enabled = false,
        .is_asp_supported = false,
        .is_asp_with_recv = false,
        .usecase = USECASE_BLUETOOTH,
        .frame_size = 0,
        .mic_is_open = false,
        .card = 0,
        .recv_active = false,
};

void asp_recv_active(bool state) {
    ALOGVV(__func__);
    asp_mod.recv_active = state;
}

void asp_mic_open(bool state) {
    ALOGVV(__func__);
    asp_mod.mic_is_open = state;
}

static int enable() {
    ALOGVV(__func__);
    core.enable();
    return 0;
}

static int disable() {
    ALOGVV(__func__);
    core.disable();
    return 0;
}

static int mic_mute_on() {
    ALOGVV(__func__);
    core.setMicMuteOn();
    return 0;
}

static int mic_mute_off() {
    ALOGVV("%s", __func__);
    core.setMicMuteOff();
    return 0;
}

static int mic_mute_is_on() {
    ALOGVV("%s", __func__);
    return core.getMicMute();
}

static const char *toggle_mic_mute() {
    ALOGI(__func__);
    switch (core.getMicMute()) {
        case MicMuteState::MUTE_ON:
            core.setMicMuteOff();
            return MUTE_STATE_OFF;
        case MicMuteState::MUTE_OFF:
            core.setMicMuteOn();
            return MUTE_STATE_ON;
        default:
            ALOGE("Unknown mute state!");
    }
    return MUTE_STATE_NONE;
}

static int set_mic_gain(int mic_gain) {
    ALOGVV("%s", __func__);
    core.setMicGain(mic_gain);
    return 0;
}

static int get_mic_gain() {
    ALOGVV("%s", __func__);
    int gain;
    core.getMicGain(&gain);
    return gain;
}


static int create_scd_cache() {
    ALOGVV("%s", __func__);
    core.createScdCache();

    // Dummy run of audio signal processing setup
//    core.setConfigData("SSE_CP_Tel_WB.scd");
//    core.setMode(USECASE_CARPLAY, SAMPLING_16000);//HAL crashes, but it should not!!!
//    core.start(asp_mod.card);
//    core.stop();
    return 0;
}

static const char *true_or_false(int b) {
    return b ? "true" : "false";
}

static int start() {
    std::lock_guard<std::mutex> guard(asp_mod.asp_mutex);
    ALOGVV(__func__);
    if (asp_mod.is_asp_running) {
        ALOGE("%s: audio signal processing is started", __func__);
        return -1;
    }
    core.start(asp_mod.card);
    asp_mod.is_asp_running = true;

    asp_mod.is_asp_supported = ((asp_mod.usecase != USECASE_BLUETOOTH) &&
        ((asp_mod.usecase <= USECASE_MIC_ONLY) || (asp_mod.usecase == USECASE_ALEXA_VR)));

    asp_mod.is_asp_with_recv = (asp_mod.usecase == USECASE_CARPLAY ||
        asp_mod.usecase == USECASE_ALEXA_CALL);

    return 0;
}

static int stop(eUsecaseMode mode) {
    std::lock_guard<std::mutex> guard(asp_mod.asp_mutex);
    ALOGVV(__func__);
    if (mode == asp_mod.usecase) {
        asp_mod.is_asp_running = false;
        core.stop();
        // here we reset framesize, because it changes when audio_signal_processing is off, so
        // the next time someone will ask for it, it will be loaded from lib, not from buffer
        asp_mod.frame_size = 0;
        asp_mod.is_asp_supported = false;
        asp_mod.is_asp_with_recv = false;
    } else {
        ALOGE("%s: Cannot stop processing, current and stopping mode do not match", __func__);
    }

    return 0;
}

static int set_mode(int mode, int rate) {
    ALOGVV("%s: mode %d rate %d", __func__, mode, rate);
    if (asp_mod.is_asp_running) {
        ALOGE("%s: audio signal processing is started", __func__);
        return -1;
    }
    asp_mod.usecase = static_cast<eUsecaseMode>(mode);
    asp_mod.rate = static_cast<eSamplingRate>(rate);
    core.setMode(asp_mod.usecase, asp_mod.rate);
    return 0;
}

static int set_config(const char *config) {
    ALOGVV("%s: %s", __func__, config);
    if (asp_mod.is_asp_running) {
        ALOGE("%s: audio signal processing is started", __func__);
        return -1;
    }
    core.setConfigData(config);
    return 0;
}

void asp_init(uint16_t card) {//this is needed because processing can be started without
    //calling set_parameters, where we can get card number
    ALOGVV("%s", __func__);
    asp_mod.card = card;
}

int16_t asp_start(asp_usecase usecase) {
    ALOGVV("%s", __func__);
    switch (usecase) {
        case ASP_USECASE_BLUETOOTH:
            set_mode(USECASE_BLUETOOTH, SAMPLING_16000);
            set_config("SSE_BT_HF_WB.scd");
            break;
        case ASP_USECASE_ECALL_USB:
            set_mode(USECASE_ECALL_USB, SAMPLING_16000);
            set_config("SSE_ECALL_16K.scd");
            break;
        case ASP_USECASE_ECALL_EAVB:
            set_mode(USECASE_ECALL_EAVB, SAMPLING_16000);
            set_config("SSE_ECALL_16K.scd");
            break;
        case ASP_USECASE_ALEXA_VR:
            set_mode(ASP_USECASE_ALEXA_VR, SAMPLING_16000);
            set_config("SSE_Alexa_VR.scd");
            break;
        default:
            ALOGE("%s: Invalid mode", __func__);
            return -1;
    }
    return start();
}

void asp_stop(asp_usecase mode) {
    ALOGVV("%s", __func__);
    stop(static_cast<eUsecaseMode>(mode));
}

void asp_process_mic_in(void *inData, void *outData, size_t bytes) {
    ALOGVV("%s bytes %zu", __func__, bytes);
    if (!asp_mod.is_asp_running || asp_mod.recv_active) {
        ALOGVV("%s memcpy bytes %zu", __func__, bytes);
        // Copy only the channel 0 (of 4)
        for (int i = 0; i < BYTES_TO_FRAMES(bytes, 4); i++) {
            ((short *)outData)[i] = ((short *)inData)[i*4];
        }
    } else {
        core.processMicBufferWithRecv(inData, outData, bytes);
    }
}

void asp_process_recv_in(void *inData, void *outData, size_t bytes) {
    ALOGVV("%s bytes %zu", __func__, bytes);
    if (!asp_mod.is_asp_running || !asp_mod.mic_is_open) {
        ALOGVV("%s memcpy %zu", __func__, bytes);
        std::memcpy(outData, inData, bytes);
    } else {
        core.processRecvBuffer(inData, outData, bytes);
    }
}

uint16_t asp_get_frame_size() {
    ALOGVV(__func__);
    if (asp_mod.frame_size == 0) {
        asp_mod.frame_size = core.getFrameSize();
    }

    return asp_mod.frame_size;
}

uint32_t asp_get_sample_rate() {
    ALOGVV(__func__);
    return core.getSampleRate();
}

bool asp_is_active() {
    ALOGVV(__func__);
    if (asp_mod.usecase != USECASE_BLUETOOTH) {
        return asp_mod.is_asp_running;
    }
    return false;
}

bool asp_is_active_and_supported() {
    ALOGVV(__func__);
    return asp_mod.is_asp_supported;
}

bool asp_is_recv_active() {
    ALOGVV(__func__);
    return asp_mod.is_asp_with_recv;
}

asp_usecase asp_get_usecase() {
    return static_cast<asp_usecase>(asp_mod.usecase);
}

void asp_set_parameters(struct audio_device *adev, struct str_parms *parms) {
    (void) adev;
    int ret = 0;
    int rate = 0;
    int usecase = 0;
    int mic_gain = 0;
    char value[512] = {0};
    ALOGVV(__func__);
    ret = str_parms_get_str(parms, AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_CREATE_SCD_CACHE, value, sizeof(value));
    if (ret >= 0) {
        ALOGVV("%s: %s %s", __func__, AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_CREATE_SCD_CACHE, value);
        core.setParameterFolder(value);
        create_scd_cache();
    }

    memset(value, 0, sizeof(value));
    ret = str_parms_get_str(parms, AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_CONF, value, sizeof(value));
    if (ret >= 0) {
        ALOGVV("%s: %s %s", __func__, AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_CONF, value);
        set_config(value);
    }

    if (str_parms_get_int(parms, AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_RATE, &rate) >= 0 &&
        str_parms_get_int(parms, AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_USE_CASE, &usecase) >= 0) {
        ALOGVV("%s: %s %d %s %d", __func__, AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_RATE, rate,
               AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_USE_CASE, usecase);
        set_mode(usecase, rate);
    }

    memset(value, 0, sizeof(value));
    ret = str_parms_get_str(parms, AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_ENABLE, value, sizeof(value));
    if (ret >= 0) {
        if (!strncmp(value, "true", sizeof(value))) {
            ALOGVV("%s: %s true", __func__, AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_ENABLE);
            ret = enable();
        } else {
            ALOGVV("%s: %s false", __func__, AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_ENABLE);
            disable();
        }
    }

    memset(value, 0, sizeof(value));
    ret = str_parms_get_str(parms, AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_START, value,
                            sizeof(value));
    if (ret >= 0) {
        if (!strncmp(value, "true", sizeof(value))) {
            ALOGVV("%s: %s start", __func__, AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_START);
            if (asp_mod.usecase != ASP_USECASE_BLUETOOTH &&
                asp_mod.usecase != ASP_USECASE_ECALL_EAVB &&
                asp_mod.usecase != ASP_USECASE_ECALL_USB) {
                ret = start();
            }
        } else {
            ALOGVV("%s: %s false", __func__, AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_START);
            if (asp_mod.usecase != ASP_USECASE_BLUETOOTH &&
                asp_mod.usecase != ASP_USECASE_ECALL_EAVB &&
                asp_mod.usecase != ASP_USECASE_ECALL_USB) {
                stop(asp_mod.usecase);
            }
        }
    }

    if (asp_mod.is_asp_running) {
        ret = str_parms_get_int(parms, AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_MIC_GAIN, &mic_gain);
        if (ret >= 0) {
            ALOGVV("%s: %s %d", __func__, AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_MIC_GAIN, mic_gain);
            set_mic_gain(mic_gain);
        }
    }
}

int asp_get_started_usecase() {
    int usecase = -1;
    if (asp_mod.is_asp_running) {
        usecase = asp_mod.usecase;
    }
    return usecase;
}

void asp_get_parameters(struct str_parms *query, struct str_parms *reply) {
    ALOGVV(__func__);
    int ret = 0;
    char value[512] = {0};

    ret = str_parms_get_str(query, AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_STARTED_MODE,
        value, sizeof(value));
    if (ret >= 0) {
        str_parms_add_int(reply, AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_STARTED_MODE,
                asp_get_started_usecase());
    }

    ret = str_parms_get_str(query, AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_START, value, sizeof(value));
    if (ret >= 0) {
        str_parms_add_str(reply, AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_START,
                          true_or_false(asp_mod.is_asp_running));
    }

    ret = str_parms_get_str(query, AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_MIC_OPEN, value, sizeof(value));
    if (ret >= 0) {
        str_parms_add_str(reply, AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_MIC_OPEN,
                          true_or_false(asp_mod.mic_is_open));
    }

    ret = str_parms_get_str(query, AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_TOGGLE_MUTE_STATE, value, sizeof(value));
    if (ret >= 0) {
        if (asp_mod.is_asp_running) {
            if (asp_mod.usecase == USECASE_BLUETOOTH) {
                str_parms_add_str(reply, AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_TOGGLE_MUTE_STATE,
                                  toggle_mic_mute());
            } else {
                str_parms_add_str(reply, AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_TOGGLE_MUTE_STATE,
                                  MUTE_STATE_TOGGLE);
            }
        } else {
            str_parms_add_str(reply, AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_TOGGLE_MUTE_STATE,
                              MUTE_STATE_NONE);
        }
    }

    if (asp_mod.is_asp_running) {
        memset(value, 0, sizeof(value));
        ret = str_parms_get_str(query, AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_MIC_MUTE, value, sizeof(value));
        if (ret >= 0) {
            // if value is not empty - need to set new mute state and return it
            if (ret > 0) {
                if (!strncmp(value, "true", sizeof(value))) {
                    ALOGVV("%s: %s true", __func__, AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_MIC_MUTE);
                    mic_mute_on();
                } else {
                    ALOGVV("%s: %s false", __func__, AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_MIC_MUTE);
                    mic_mute_off();
                }
            }
            str_parms_add_str(reply, AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_MIC_MUTE, true_or_false(mic_mute_is_on()));
        }

        memset(value, 0, sizeof(value));
        ret = str_parms_get_str(query, AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_MIC_GAIN, value, sizeof(value));
        if (ret >= 0) {
            str_parms_add_int(reply, AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_MIC_GAIN,
                              get_mic_gain());
        }
    }
}
