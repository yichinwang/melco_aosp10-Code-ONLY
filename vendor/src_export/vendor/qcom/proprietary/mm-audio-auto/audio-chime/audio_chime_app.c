/**
@file audio_chime_app.c
@brief Early audio chime application
*/
/*
** Copyright (c) 2019 Qualcomm Technologies, Inc.
** All Rights Reserved.
** Confidential and Proprietary - Qualcomm Technologies, Inc.
**
** Copyright 2011, The Android Open Source Project
**
** Redistribution and use in source and binary forms, with or without
** modification, are permitted provided that the following conditions are met:
**     * Redistributions of source code must retain the above copyright
**       notice, this list of conditions and the following disclaimer.
**     * Redistributions in binary form must reproduce the above copyright
**       notice, this list of conditions and the following disclaimer in the
**       documentation and/or other materials provided with the distribution.
**     * Neither the name of The Android Open Source Project nor the names of
**       its contributors may be used to endorse or promote products derived
**       from this software without specific prior written permission.
**
** THIS SOFTWARE IS PROVIDED BY The Android Open Source Project ``AS IS'' AND
** ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
** IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
** ARE DISCLAIMED. IN NO EVENT SHALL The Android Open Source Project BE LIABLE
** FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
** DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
** SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
** CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT
** LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY
** OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH
** DAMAGE.
**/

#include <tinyalsa/asoundlib.h>
#include <errno.h>
#include <stdio.h>
#include <stdlib.h>
#include <ctype.h>
#include <string.h>
#include <getopt.h>
#include <stdlib.h>
#include <sys/types.h>
#include <sys/stat.h>
#include <unistd.h>
#include <fcntl.h>
#include <dlfcn.h>
#include <log/log.h>
#include <cutils/list.h>

#define LIB_ACDB_LOADER_CLIENT "libacdbloaderclient.so"
#define LIB_PLUGIN_CLIENT "libaudiohalpluginclient.so"

#define ACDB_DEV_TYPE_OUT 1
#define DEFAULT_APP_TYPE_RX_PATH  69936
#define DEFAULT_OUTPUT_SAMPLING_RATE 48000
#define DEFAULT_ACDB_ID 60

#define AUDIO_CHIME_SLEEP(ms) usleep(( uint32_t )ms)
#define AUDIO_CHIME_WAIT_TIME 10   /* in ms */
#define MAX_SLEEP_RETRY 1000

enum {
    ACDB_LOADER_INIT_V1 = 1,
    ACDB_LOADER_INIT_V2,
    ACDB_LOADER_INIT_V3,
    ACDB_LOADER_INIT_V4,
};

struct acdb_init_data_v4 {
    char                   *cvd_version;
    char                   *snd_card_name;
    struct listnode        *meta_key_list;
    bool                   *is_instance_id_supported;
};

typedef int  (*acdb_init_v4_t)(void *, int);
typedef void (*acdb_send_audio_cal_v4_t)(int, int, int, int, int, int);

struct platform_data {
    void                       *acdb_handle;
    acdb_init_v4_t             acdb_init_v4;
    acdb_send_audio_cal_v4_t   acdb_send_audio_cal_v4;
    struct acdb_init_data_v4   acdb_init_data;
    struct listnode            acdb_meta_key_list;
};

typedef int32_t (*audio_hal_plugin_init_t) (void);

struct hal_plugin_data {
    void                   *plugin_handle;
    audio_hal_plugin_init_t  plugin_init;
};

#define ID_RIFF 0x46464952
#define ID_WAVE 0x45564157
#define ID_FMT  0x20746d66
#define ID_DATA 0x61746164

struct riff_wave_header {
    uint32_t riff_id;
    uint32_t riff_sz;
    uint32_t wave_id;
};

struct chunk_header {
    uint32_t id;
    uint32_t sz;
};

struct chunk_fmt {
    uint16_t audio_format;
    uint16_t num_channels;
    uint32_t sample_rate;
    uint32_t byte_rate;
    uint16_t block_align;
    uint16_t bits_per_sample;
};

static int play_close = 0;

void play_sample(FILE *file, unsigned int card, unsigned int device, unsigned int channels,
                 unsigned int rate, unsigned int bits, unsigned int period_size,
                 unsigned int period_count);

void stream_close(int sig)
{
    /* allow the stream to be closed gracefully */
    signal(sig, SIG_IGN);
    play_close = 1;
}

int check_param(struct pcm_params *params, unsigned int param, unsigned int value,
                 char *param_name, char *param_unit)
{
    unsigned int min;
    unsigned int max;
    int is_within_bounds = 1;

    min = pcm_params_get_min(params, param);
    if (value < min) {
        ALOGE("%s is %u%s, device only supports >= %u%s\n", param_name, value,
                param_unit, min, param_unit);
        is_within_bounds = 0;
    }

    max = pcm_params_get_max(params, param);
    if (value > max) {
        ALOGE("%s is %u%s, device only supports <= %u%s\n", param_name, value,
                param_unit, max, param_unit);
        is_within_bounds = 0;
    }

    return is_within_bounds;
}

int sample_is_playable(unsigned int card, unsigned int device, unsigned int channels,
                        unsigned int rate, unsigned int bits, unsigned int period_size,
                        unsigned int period_count)
{
    struct pcm_params *params;
    int can_play;

    params = pcm_params_get(card, device, PCM_OUT);
    if (params == NULL) {
        ALOGE("Unable to open PCM device %u.\n", device);
        return 0;
    }

    can_play = check_param(params, PCM_PARAM_RATE, rate, "Sample rate", "Hz");
    can_play &= check_param(params, PCM_PARAM_CHANNELS, channels, "Sample", " channels");
    can_play &= check_param(params, PCM_PARAM_SAMPLE_BITS, bits, "Bitrate", " bits");
    can_play &= check_param(params, PCM_PARAM_PERIOD_SIZE, period_size, "Period size", " frames");
    can_play &= check_param(params, PCM_PARAM_PERIODS, period_count, "Period count", " periods");

    pcm_params_free(params);

    return can_play;
}

void place_marker(char const *name)
{
   int fd=open("/sys/kernel/debug/bootkpi/kpi_values", O_WRONLY);
   if (fd > 0)
   {
       char earlyapp[128] = {0};
       strlcpy(earlyapp, name, sizeof(earlyapp));
       write(fd, earlyapp, strlen(earlyapp));
       close(fd);
   }
}

void play_sample(FILE *file, unsigned int card, unsigned int device, unsigned int channels,
                 unsigned int rate, unsigned int bits, unsigned int period_size,
                 unsigned int period_count)
{
    place_marker("M - Audio_Chime - Starting to write audio samples...");
    struct pcm_config config;
    struct pcm *pcm;
    char *buffer;
    int size;
    int num_read;

    memset(&config, 0, sizeof(config));
    config.channels = channels;
    config.rate = rate;
    config.period_size = period_size;
    config.period_count = period_count;
    if (bits == 32)
        config.format = PCM_FORMAT_S32_LE;
    else if (bits == 24)
        config.format = PCM_FORMAT_S24_3LE;
    else if (bits == 16)
        config.format = PCM_FORMAT_S16_LE;
    config.start_threshold = 0;
    config.stop_threshold = 0;
    config.silence_threshold = 0;

    if (!sample_is_playable(card, device, channels, rate, bits, period_size, period_count)) {
        return;
    }

    pcm = pcm_open(card, device, PCM_OUT, &config);
    if (!pcm || !pcm_is_ready(pcm)) {
        ALOGE("Unable to open PCM device %u (%s)\n",
                device, pcm_get_error(pcm));
        return;
    }

    size = pcm_frames_to_bytes(pcm, pcm_get_buffer_size(pcm));
    buffer = malloc(size);
    if (!buffer) {
        ALOGE("Unable to allocate %d bytes\n", size);
        free(buffer);
        pcm_close(pcm);
        return;
    }

    ALOGD("Playing sample: %u ch, %u hz, %u bit\n", channels, rate, bits);

    /* catch ctrl-c to shutdown cleanly */
    signal(SIGINT, stream_close);

    do {
        num_read = fread(buffer, 1, size, file);
        if (num_read > 0) {
            if (pcm_write(pcm, buffer, num_read)) {
                fprintf(stderr, "Error playing sample\n");
                break;
            }
        }
    } while (!play_close && num_read > 0);

    free(buffer);
    pcm_close(pcm);
}

/****************** audio_chime ***********************/

int main(int argc, char **argv)
{
    place_marker("M - Starting Audio_Chime App");
    struct mixer *mixer;
    struct platform_data *my_data = NULL;
    struct hal_plugin_data *my_plugin = NULL;
    int card = 0;
    FILE *file;
    struct riff_wave_header riff_wave_header;
    struct chunk_header chunk_header;
    struct chunk_fmt chunk_fmt = {0};
    unsigned int device = 55;
    unsigned int period_size = 1024;
    unsigned int period_count = 4;
    unsigned int acdb_id = DEFAULT_ACDB_ID;
    char *filename;
    int more_chunks = 1;
    struct mixer_ctl *ctl;
    char *mixer_str = "TERT_TDM_RX_0 Audio Mixer MultiMedia23";
    static bool acdb_instance_id_support = false;
    const char* error;
    int32_t rc = 0;
    unsigned int sleepRetry = 0;
    bool mixerOpenDone = false;

    ALOGD("mixer_open\n");
    while((mixerOpenDone == false) && (sleepRetry < MAX_SLEEP_RETRY))
    {
        mixer = mixer_open(card);
        if (!mixer) {
           /*Failed to open mixer, wait 10ms, retry*/
            ALOGE("Failed to open mixer, sleeping for 10ms\n");
            AUDIO_CHIME_SLEEP(AUDIO_CHIME_WAIT_TIME * 1000);
            sleepRetry++;
        }
        else
            mixerOpenDone = true;
    }

    if(mixerOpenDone == false)
    {
        ALOGE("Mixer open failed\n");
        return -ENODEV;
    }

    ALOGD("mixer_get_ctl_by_name\n");
    ctl = mixer_get_ctl_by_name(mixer, mixer_str);

    ALOGD("mixer_ctl_set_value\n");
    mixer_ctl_set_value(ctl, 0, 1);

    ALOGD("mixer_close\n");
    mixer_close(mixer);

    filename = argv[1];
    ALOGD("file_open start\n");
    file = fopen(filename, "rb");
    if (!file) {
        ALOGE("Unable to open file '%s'\n", filename);
        return 1;
    } else {
        ALOGD("file_open success\n");
    }
    ALOGD("fread start\n");
    fread(&riff_wave_header, sizeof(riff_wave_header), 1, file);
    if ((riff_wave_header.riff_id != ID_RIFF) ||
        (riff_wave_header.wave_id != ID_WAVE)) {
        ALOGE("Error: '%s' is not a riff/wave file\n", filename);
        fclose(file);
        return 1;
    }

    do {
        fread(&chunk_header, sizeof(chunk_header), 1, file);

        switch (chunk_header.id) {
        case ID_FMT:
            fread(&chunk_fmt, sizeof(chunk_fmt), 1, file);
            /* If the format header is larger, skip the rest */
            if (chunk_header.sz > sizeof(chunk_fmt))
                fseek(file, chunk_header.sz - sizeof(chunk_fmt), SEEK_CUR);
            break;
        case ID_DATA:
            /* Stop looking for chunks */
            more_chunks = 0;
            break;
        default:
            /* Unknown chunk, skip bytes */
            fseek(file, chunk_header.sz, SEEK_CUR);
        }
    } while (more_chunks);

    /* parse command line arguments */
    ALOGD("parse args start\n");
    argv += 2;
    while (*argv) {
        if (strcmp(*argv, "-d") == 0) {
            argv++;
            if (*argv)
                device = atoi(*argv);
        }
        if (*argv) {
            if (strcmp(*argv, "-p") == 0) {
                argv++;
                if (*argv)
                    period_size = atoi(*argv);
            }
        }
        if (*argv) {
            if (strcmp(*argv, "-n") == 0) {
                argv++;
                if (*argv)
                    period_count = atoi(*argv);
            }
        }
        if (*argv) {
            if (strcmp(*argv, "-D") == 0) {
                argv++;
                if (*argv)
                    card = atoi(*argv);
            }
        }
        if (*argv) {
            if (strcmp(*argv, "-a") == 0) {
                argv++;
                if (*argv)
                    acdb_id = atoi(*argv);
            }
        }
        if (*argv)
            argv++;
    }
    ALOGD("parse args end\n");

/****************** ACDB_LOADER ****************************/

    ALOGD("acdb_loader start\n");
    my_data = calloc(1, sizeof(struct platform_data));
    if (!my_data) {
        ALOGE("my_data calloc failed\n");
        rc = -ENOMEM;
        goto close_file;
    }
    list_init(&my_data->acdb_meta_key_list);
    error = dlerror();
    my_data->acdb_handle = dlopen(LIB_ACDB_LOADER_CLIENT, RTLD_LAZY);
    error = dlerror();
    if (error != NULL || my_data->acdb_handle == NULL) {
        ALOGE("%s: DLOPEN failed for %s with error %s\n", __func__, LIB_ACDB_LOADER_CLIENT, error);
        rc = 1;
        goto free_mydata;
    }

    ALOGD("DLOPEN success for %s\n", LIB_ACDB_LOADER_CLIENT);
    error = dlerror();
    my_data->acdb_init_v4 = (acdb_init_v4_t)dlsym(my_data->acdb_handle,
                                                 "acdb_loader_init_v4");
    error = dlerror();
    if (error != NULL || my_data->acdb_init_v4 == NULL) {
        ALOGE("%s: DLSYM failed for acdb_loader_init_v4 with error %s\n", __func__, error);
        rc = 1;
        goto close_acdbhandle;
    }

    my_data->acdb_send_audio_cal_v4 = (acdb_send_audio_cal_v4_t)dlsym(my_data->acdb_handle,
                                                 "acdb_loader_send_audio_cal_v4");
    error = dlerror();
    if (error != NULL || my_data->acdb_send_audio_cal_v4 == NULL) {
        ALOGE("%s: DLSYM failed for acdb_loader_send_audio_cal_v4 with error %s\n", __func__, error);
        rc = 1;
        goto close_acdbhandle;
    }

    if (my_data->acdb_init_v4) {
        ALOGD("acdb_loader_init\n");
        my_data->acdb_init_data.cvd_version = "2.4";
        my_data->acdb_init_data.snd_card_name = "sa6155-adp-star-snd-card";
        my_data->acdb_init_data.meta_key_list = &my_data->acdb_meta_key_list;
        my_data->acdb_init_data.is_instance_id_supported = &acdb_instance_id_support;
        rc = my_data->acdb_init_v4(&my_data->acdb_init_data, ACDB_LOADER_INIT_V4);
        if (rc) {
            ALOGE("acdb_init_v4 failed\n");
            goto close_acdbhandle;
        }
    }

    if (my_data->acdb_send_audio_cal_v4) {
        ALOGD("acdb_loader_send_audio_cal \n");
        my_data->acdb_send_audio_cal_v4(acdb_id, ACDB_DEV_TYPE_OUT, DEFAULT_APP_TYPE_RX_PATH,
                                        DEFAULT_OUTPUT_SAMPLING_RATE, 0, DEFAULT_OUTPUT_SAMPLING_RATE);
    }

/*******************AUDIO_HAL_PLUGIN***********/

    ALOGD("audio_hal_plugin start\n");
    my_plugin = calloc(1, sizeof(struct hal_plugin_data));
    if (!my_plugin) {
        ALOGE("my_plugin calloc failed\n");
        rc = -ENOMEM;
        goto close_acdbhandle;
    }

    error = dlerror();
    my_plugin->plugin_handle = dlopen(LIB_PLUGIN_CLIENT, RTLD_LAZY);
    error = dlerror();
    if (error != NULL || my_plugin->plugin_handle == NULL) {
        ALOGE("%s: DLOPEN failed for %s with error %s\n", __func__, LIB_PLUGIN_CLIENT, error);
        rc = 1;
        goto free_myplugin;
    }

    ALOGE("DLOPEN success for %s\n", LIB_PLUGIN_CLIENT);
    error = dlerror();
    my_plugin->plugin_init = (audio_hal_plugin_init_t)dlsym(my_plugin->plugin_handle,
                                             "audio_hal_plugin_init");
    error = dlerror();
    if (error != NULL || my_plugin->plugin_init == NULL) {
        ALOGE("%s: DLSYM failed for audio_hal_plugin_init with error %s\n", __func__, error);
        rc = 1;
        goto close_pluginhandle;
    }

    if(my_plugin->plugin_init) {
        ALOGD("audio_hal_plugin_init \n");
        rc = my_plugin->plugin_init();
        if (rc) {
            ALOGE("plugin_init failed\n");
            goto close_pluginhandle;
        }
    }

/****************** Play sample ****************************/

    play_sample(file, card, device, chunk_fmt.num_channels, chunk_fmt.sample_rate,
                chunk_fmt.bits_per_sample, period_size, period_count);

close_pluginhandle:
    dlclose(my_plugin->plugin_handle);
free_myplugin:
    free(my_plugin);
close_acdbhandle:
    dlclose(my_data->acdb_handle);
free_mydata:
    free(my_data);
close_file:
    fclose(file);

    return rc;
}
