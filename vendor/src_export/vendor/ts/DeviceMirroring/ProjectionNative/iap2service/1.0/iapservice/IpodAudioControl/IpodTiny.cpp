/////////////////////////////////////////////////////////////////
/// Copyright (C) 2018-2018 ThunderSoft Co., Ltd.
/// All rights reserved.
/////////////////////////////////////////////////////////////////
/// @file     IpodTiny.cpp
/// @brief    ipod audio tiny control
/// @details  ipod audio tiny control
/// @version 1.0
/// @author  wangbaoli
/// @date    2018-8-10
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-8-10              wangbaoli         Create.
/////////////////////////////////////////////////////////////////
#include "IpodTiny.h"
#include "../util/Iap2Log.h"

IpodTiny::IpodTiny() {
    mCard = 1;
    mDevice = 0;
    mPcm = NULL;
    mPcmbuffsize = 0;
    memset(&mConfig, 0, sizeof(mConfig));
    mConfig.channels = DEF_CHANNELS;
    mConfig.rate = DEF_RATE;
    mConfig.period_count = DEF_PREIOD_COUNT;
    mConfig.period_size = DEF_PERIOD_SIZE;
    mConfig.format = PCM_FORMAT_S16_LE;
    mConfig.silence_threshold = 0;
    mConfig.start_threshold = 0;
    mConfig.stop_threshold = 0;
}

IpodTiny::~IpodTiny() {}

int IpodTiny::ipodTinyInit(PCMPARAM param) {
    Iap2Log::i("IpodTiny::ipodTinyInit");
    mCard = param.card;
    mDevice = param.device;
    mConfig.channels = param.channels;
    mConfig.rate = param.rate;
    mConfig.period_size = param.period_size;
    mConfig.period_count = param.period_count;

    switch (param.bits) {
        case BITS_32:
            mConfig.format = PCM_FORMAT_S32_LE;
            break;

        case BITS_24:
            mConfig.format = PCM_FORMAT_S24_LE;
            break;

        case BITS_16:
            mConfig.format = PCM_FORMAT_S16_LE;
            break;

        default:
            Iap2Log::e("IpodTiny::ipodTinyInit bits unknow ,used defaule 32");
            mConfig.format = PCM_FORMAT_S32_LE;
            break;
    }

    mConfig.start_threshold = 0; /*period_count * period_size*/
    mConfig.stop_threshold = 0;
    mConfig.silence_threshold = 0;
    return 0;
}

int IpodTiny::ipodTinyOpen() {
    Iap2Log::i("IpodTiny::ipodTinyOpen");
    mPcm = pcm_open(mCard, mDevice, PCM_IN, &mConfig);

    if (!mPcm || !pcm_is_ready(mPcm)) {
        Iap2Log::e("IpodTiny::ipodTinyOpen Unable to open PCM device (%s)\n", pcm_get_error(mPcm));
        return -1;
    }

    int size = pcm_frames_to_bytes(mPcm, pcm_get_buffer_size(mPcm));
    Iap2Log::d("IpodTiny::ipodTinyOpen pcm buffer size = %d\n", size);
    return size;
}

int IpodTiny::ipodTinyOpen(int card) {
    mCard = card;
    return ipodTinyOpen();
}

int IpodTiny::ipodTinyOpen(int card, int device) {
    Iap2Log::i("IpodTiny::ipodTinyOpen");
    mCard = card;
    mDevice = device;
    return ipodTinyOpen();
}

int IpodTiny::ipodTinyCapture(char *buffer, int len) {
    // Iap2Log::i("IpodTiny::ipodTinyCapture");
    if (mPcm == NULL) {
        Iap2Log::e("IpodTiny::ipodTinyCapture mPcm = null!");
        return -1;
    }

    if (buffer == NULL) {
        Iap2Log::e("IpodTiny::ipodTinyCapture buffer is null!");
        return -2;
    }

    int size = pcm_read(mPcm, buffer, len);

    // Iap2Log::i("IpodTiny::ipodTinyCapture Capturing sample: %u ch, %u hz, %u bit,size=%d\n",
    //            mConfig.channels, mConfig.rate, pcm_format_to_bits(mConfig.format),size);
    if (size != 0) {
        Iap2Log::e("IpodTiny::ipodTinyCapture pcm_read failed:err code = %d", size);
        return -1;
    }

    return len;
}

int IpodTiny::bytesConvertFrames(int bytes_read) { return pcm_bytes_to_frames(mPcm, bytes_read); }

int IpodTiny::ipodTinyClose() {
    Iap2Log::i("IpodTiny::ipodTinyClose");

    if (mPcm != NULL) {
        pcm_close(mPcm);
        mPcm = NULL;
    }

    return 0;
}

int IpodTiny::ipodTinySetSamplerate(int rate) {
    Iap2Log::i("IpodTiny::ipodTinySetSamplerate");
    mConfig.rate = rate;
    // pcm_set_config(mPcm,&mConfig);
    return 0;
}
