/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "audio_PcmStream"
#define LOG_NDEBUG 0

#include <log/log.h>

//#define VERY_VERY_VERBOSE_LOGGING
#ifdef VERY_VERY_VERBOSE_LOGGING
#define ALOGVV ALOGV
#else
#define ALOGVV(a...) ((void)0)
#endif

#include <cerrno>
#include "AudioPcmStream.h"

#define pcm_error(pcm) ((mStopping) ? "AudioPcmStream is closing" : pcm_get_error(pcm))

AudioPcmStream::AudioPcmStream(unsigned int cardId, unsigned int deviceId, unsigned int channels,
                               unsigned int periodSize,
                               unsigned int processingRate, unsigned int direction) {
    ALOGVV(__func__);
    memset(&mConfig, 0, sizeof(mConfig));
    mConfig.channels = DEFAULT_CHANNELS_COUNT;
    mConfig.rate = DEFAULT_SAMPLE_RATE;
    mConfig.period_size = DEFAULT_PERIOD_SIZE;
    mConfig.period_count = DEFAULT_PERIOD_COUNT;
    mConfig.format = PCM_FORMAT_S16_LE;
    mConfig.start_threshold = DEFAULT_START_THRESHOLD;
    mConfig.stop_threshold = DEFAULT_STOP_THRESHOLD;

    mCard = cardId;
    mDevice = deviceId;
    mConfig.channels = channels;
    mConfig.period_size = periodSize;
    mConfig.rate = processingRate;
    mDirection = direction;
}

void AudioPcmStream::setPeriodSize(unsigned int periodSize) {
    ALOGVV(__func__);

    if (mPcm != nullptr) {
        mConfig.period_size = periodSize;
    } else {
        ALOGE("%s unable change on started pcmStream", __func__);
    }
}

int AudioPcmStream::init(unsigned int cardId, unsigned int deviceId, unsigned int channels, unsigned int periodSize,
                         unsigned int processingRate, unsigned int direction) {
    ALOGVV(__func__);

    mCard = cardId;
    mDevice = deviceId;
    mConfig.channels = channels;
    mConfig.period_size = periodSize;
    mConfig.rate = processingRate;
    mDirection = direction;
    return 0;
}

int AudioPcmStream::start() {
    int ret = 0;
    unsigned int size_in_bytes = 0;
    ALOGVV("%s: ", __func__);

    if (mPcm != nullptr) {
        ALOGE("%s: pcm device is already open", __func__);
        return -1;
    }

    if (OUT == mDirection) {//TODO check why
        // half of one period
        mConfig.start_threshold = mConfig.period_size / (DEFAULT_PERIOD_COUNT * 2);
    }

    if (OUT == mDirection) {
        ALOGVV("%s: open OUT", __func__);
        mPcm = pcm_open(mCard, mDevice, PCM_OUT, &mConfig);
    } else {
        ALOGVV("%s: open IN", __func__);
        mPcm = pcm_open(mCard, mDevice, PCM_IN, &mConfig);
    }

    if (!mPcm || !pcm_is_ready(mPcm)) {
        ALOGE("%s: unable to open pcm device - %s", __func__, pcm_get_error(mPcm));
        mPcm = nullptr;
        return -1;
    }

    mStarted = true;

    size_in_bytes = pcm_frames_to_bytes(mPcm, pcm_get_buffer_size(mPcm));

    mPcmbuf = (short *) calloc(size_in_bytes / 2, sizeof(short));
    if (mPcmbuf == NULL) {
        ALOGE("%s: unable to allocate memory for audio buffer", __func__);
        pcm_close(mPcm);
        return ENOMEM;
    }

    return ret;
}

int AudioPcmStream::stop() {
    ALOGVV(__func__);

    int ret = 0;
    if (mPcm != nullptr) {
        mStopping = true;
        pcm_close(mPcm);
        mPcm = nullptr;
    } else {
        ret = -1;
    }
    if (mPcmbuf != nullptr) {
        free(mPcmbuf);
        mPcmbuf = nullptr;
    } else {
        ret = -1;
    }
    mStarted = false;
    return ret;
}

int AudioPcmStream::write(void *buff, size_t size) {
    ALOGVV("%s void *buff, size_t size = %zu", __func__, size);

    if (nullptr == mPcm) {
        ALOGE("%s: pcm device is not open", __func__);
        return -1;
    }

    if (mDirection == OUT) {
        if (pcm_write(mPcm, buff, FRAMES_TO_BYTES(size,mConfig.channels))) {
            ALOGE("%s: error to write to pcm %u: %s", __func__, mDevice, pcm_error(mPcm));
            return -1;
        }
    } else {
        ALOGE("%s: unable write to IN", __func__);
    }
    return 0;
}

int AudioPcmStream::write(short **buff, size_t size) {
    ALOGVV("%s short **buff, size_t size = %zu", __func__, size);

    if (nullptr == mPcm) {
        ALOGE("%s: pcm device is not open", __func__);
        return -1;
    }

    if (OUT == mDirection) {
        if (mConfig.channels == 2) {
            for (uint i = 0, j = 0; i < size; ++i) {//transform from two buffers to one with two channels
                mPcmbuf[j++] = buff[0][i];
                mPcmbuf[j++] = buff[0][i];//copy the same data because SSE have 1 channel
            }
        } else {
            memcpy(mPcmbuf,buff[0],FRAMES_TO_BYTES(size, mConfig.channels));
        }
        if (pcm_write(mPcm, mPcmbuf, FRAMES_TO_BYTES(size, mConfig.channels))) {
            ALOGE("%s: error to write to pcm %u: %s", __func__, mDevice, pcm_error(mPcm));
            return -1;
        }
    } else {
        ALOGE("%s: unable write to IN", __func__);
    }
    return 0;
}

int AudioPcmStream::read(void *buff, size_t size) {
    ALOGVV("%s void *buff, size_t size = %zu", __func__, size);

    if (nullptr == mPcm) {
        ALOGE("%s: pcm device is not open", __func__);
        return -1;
    }

    if (mDirection == IN) {
        if (pcm_read(mPcm, buff, FRAMES_TO_BYTES(size, mConfig.channels))) {
            ALOGE("%s: error to read from pcm %u: %s", __func__, mDevice, pcm_error(mPcm));
            return -1;
        }
    } else {
        ALOGE("%s: unable read from OUT", __func__);
    }
    return 0;
}

int AudioPcmStream::read(short **buff, size_t size) {//TODO there may be 2 sizes in bytes and in frames! choose one
    ALOGVV("%s short **buff, size_t size = %zu", __func__, size);
    short *rMicChannel = buff[0];

    if (nullptr == mPcm) {
        ALOGE("%s: pcm device is not open", __func__);
        return -1;
    }

    if (mDirection == IN) {
        if (pcm_read(mPcm, mPcmbuf, FRAMES_TO_BYTES(size, mConfig.channels))) {
            ALOGE("%s: error to read from pcm %u: %s", __func__, mDevice, pcm_error(mPcm));
            return -1;
        } else {
            if (mStarted) {
                if (mConfig.channels == 1) {
                    memcpy(rMicChannel, mPcmbuf, FRAMES_TO_BYTES(size, mConfig.channels));
                } else {
                    for (uint i = 0, j = 0; i < size * 2; i = i + 2) {
                        // Copy 2 samples for each channels (left and right)
                        rMicChannel[j] = mPcmbuf[i];
                        j++;//we need only one rcv channel
                    }
                }
            }
        }
    } else {
        ALOGE("%s: unable read from OUT", __func__);
    }
    return 0;
}

int AudioPcmStream::read(short **micIn, short **refIn, size_t size) {
    ALOGVV("%s short **micIn, short **refIn, size_t size = %zu", __func__, size);

    if (nullptr == mPcm) {
        ALOGE("%s: pcm device is not open", __func__);
        return -1;
    }

    if (mDirection == IN) {
        if (pcm_read(mPcm, mPcmbuf, FRAMES_TO_BYTES(size, mConfig.channels))) {
            ALOGE("%s: error to read from pcm %u: %s", __func__, mDevice, pcm_error(mPcm));
            return -1;
        } else {
            if (mStarted) {
                for (uint i = 0, j = 0; i < size; ++i) {
                    // Copy 2 samples for each channels (left and right)
                    micIn[0][i] = mPcmbuf[j++];
                    micIn[1][i] = mPcmbuf[j++];
                    // Copy REF sample from first channel
                    refIn[0][i] = mPcmbuf[j++];
                    // Skip REF sample from second channel
                    j++;
                }
            }
        }
    } else {
        ALOGE("%s: unable read from OUT", __func__);
    }
    return 0;
}

int AudioPcmStream::readAllRefChannels(short **micIn, short **refIn, size_t size) {
    ALOGVV("%s short **micIn, short **refIn, size_t size = %zu", __func__, size);

    if (nullptr == mPcm) {
        ALOGE("%s: pcm device is not open", __func__);
        return -1;
    }

    if (mDirection == IN) {
        if (pcm_read(mPcm, mPcmbuf, FRAMES_TO_BYTES(size, mConfig.channels))) {
            ALOGE("%s: error to read from pcm %u: %s", __func__, mDevice, pcm_error(mPcm));
            return -1;
        } else {
            if (mStarted) {
                for (uint i = 0, j = 0; i < size; ++i) {
                    // Copy 2 samples for each channels (left and right)
                    micIn[0][i] = mPcmbuf[j++];
                    micIn[1][i] = mPcmbuf[j++];
                    // Copy REF sample from each channel
                    refIn[0][i] = mPcmbuf[j++];
                    refIn[1][i] = mPcmbuf[j++];
                }
            }
        }
    } else {
        ALOGE("%s: unable read from OUT", __func__);
    }
    return 0;
}

bool AudioPcmStream::isStarted() {
    ALOGVV(__func__);
    return mStarted;
}

AudioPcmStream::~AudioPcmStream() {

}
