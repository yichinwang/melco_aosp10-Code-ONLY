/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "audio_USBStream"
#define LOG_NDEBUG 0

#include <log/log.h>
#include <condition_variable>

//#define VERY_VERY_VERBOSE_LOGGING
#ifdef VERY_VERY_VERBOSE_LOGGING
#define ALOGVV ALOGV
#else
#define ALOGVV(a...) ((void)0)
#endif

#include <cerrno>
#include <fstream>
#include <list>
#include <netinet/in.h>
#include <sys/resource.h>
#include <sys/socket.h>
#include <sys/time.h>
#include <sys/types.h>
#include <unistd.h>

#include "AudioUSBStream.h"

#define pcm_error(pcm) ((mStopping) ? "AudioPcmStream is closing" : pcm_get_error(pcm))

// need to do a new changes

AudioUSBStream::AudioUSBStream(unsigned int cardId, unsigned int deviceId, unsigned int channels, unsigned int periodSize,
                   unsigned int processingRate, unsigned int direction)
{
    ALOGVV("%s: Create cardId %d, deviceId %d, channels %d, periodSize %d, processingRate %d, direction %s",
         __func__, cardId, deviceId, channels, periodSize, processingRate, direction == OUT ? "OUT":"IN");

    memset(&mConfig, 0, sizeof(mConfig));

    mConfig.channels = DEFAULT_CHANNELS_COUNT;
    mConfig.rate = DEFAULT_SAMPLE_RATE;
    mConfig.period_size = DEFAULT_PERIOD_SIZE;
    mConfig.period_count = DEFAULT_PERIOD_COUNT;
    mConfig.format = PCM_FORMAT_S16_LE;
    mConfig.start_threshold = DEFAULT_START_THRESHOLD;
    mConfig.stop_threshold = DEFAULT_STOP_THRESHOLD;

    pRingBuff = new RingBuffer(FRAMES_TO_BYTES(FRAME_SIZE, 2) * N_BLOCKS);
    init(cardId, deviceId, channels, periodSize, processingRate, direction);
}

AudioUSBStream::~AudioUSBStream()
{
    stop();
    delete pRingBuff;
}

void AudioUSBStream::setPeriodSize(unsigned int periodSize)
{
    ALOGVV(__func__);

    if ( mPcm != nullptr ) {
        mConfig.period_size = periodSize;
    }
    else {
        ALOGE("%s unable change on opened pcmStream", __func__ );
    }

}

int AudioUSBStream::init(unsigned int cardId, unsigned int deviceId, unsigned int channels, unsigned int periodSize,
         unsigned int processingRate, unsigned int direction)
{
    ALOGVV("%s: card %u device %u direction %u", __func__, cardId, deviceId, direction);

    mCard = cardId;
    mDevice = deviceId;
    mConfig.channels = channels;
    mConfig.period_size = periodSize;
    mConfig.rate = processingRate;
    mDirection = direction == OUT ? PCM_OUT : PCM_IN;
    return 0;
}

//------------------------------------------------------------------------------
int AudioUSBStream::start()
{
    bool finished = false;

    ALOGVV(__func__);

    if ( mPcm != nullptr ) {
        ALOGE("%s: pcm device is already open", __func__);
        return -1;
    }

    if ( PCM_OUT == mDirection ) { //TODO redo with no double open
        mConfig.start_threshold = mConfig.period_size / (DEFAULT_PERIOD_COUNT * 2); // half of one period
    }

    // Check the defoult channel number
    pcm_params *params = pcm_params_get(mCard, mDevice, mDirection);
    if ( nullptr != params ) {
        unsigned int channels = pcm_params_get_min(params, PCM_PARAM_CHANNELS);
        pcm_params_free(params);
        if ( channels < mConfig.channels ) {
            mConfig.channels = channels;
        }
        ALOGE("Get pcm channels %u", mConfig.channels);

        unsigned int minRate = pcm_params_get_min(params, PCM_PARAM_RATE);
        if (minRate > mConfig.rate) {
            ALOGD("%s default rate is not supported, try to use 48000",__func__);
            mConfig.rate = 48000;
            mConfig.period_size *= 3; //period size for 48k is 768
        }
    }

    do { // Open PCM Device
        mPcm = pcm_open(mCard, mDevice, mDirection, &mConfig);
        ALOGVV("%s: Try to open pcm device - mPcm = %p", __func__, mPcm);
        if ( mPcm ) {
            if ( !pcm_is_ready(mPcm) ) {
                ALOGE("%s: pcm device is not ready - %s", __func__, pcm_get_error(mPcm));
                pcm_close(mPcm);
                mPcm = nullptr;
            }
        }
        finished = true; // The cycle of the pcm device open has been finished
    } while(!finished);

    if ( !mPcm ) {
        ALOGE("%s: unable to open pcm device ", __func__);
        return -1;
    }

    mcbPcm = pcm_bytes_to_frames(mPcm, pcm_get_buffer_size(mPcm));

    ALOGD("%s PCM buffer should be %zu frames",__func__, mcbPcm);
    mPcmbuf = (short *) calloc(mcbPcm * mConfig.channels, sizeof(short));
    if ( mPcmbuf == nullptr ) {
        ALOGE("%s: unable to allocate memory for audio buffer", __func__);
        pcm_close(mPcm);
        return ENOMEM;
    }

    exitProcessThread = false;
    mECallThread = (PCM_IN == mDirection)?
                    std::thread(std::bind(&AudioUSBStream::processThreadUsbIn, this)):
                    std::thread(std::bind(&AudioUSBStream::processThreadUsbOut,this));

    mStarted = true;
    return 0;
}

int AudioUSBStream::stop()
{
    ALOGVV(__func__);
    int ret = 0;
    exitProcessThread = true;

    ALOGVV("%s check stream", __func__);
    if (mECallThread.joinable()) {
        mECallThread.join();
    }

    if ( mPcm != nullptr ) {
        mStopping = true;
        pcm_close(mPcm);
        mPcm = nullptr;
    }
    else {
        ret = -1;
    }

    if ( mPcmbuf != nullptr ) {
        free(mPcmbuf);
        mPcmbuf = nullptr;
    }
    else {
        ret = -1;
    }
    mStarted = false;
    return ret;
}

bool AudioUSBStream::isStarted() {
    ALOGVV(__func__);
    return mStarted;
}

//------------------------------------------------------------------------------
int AudioUSBStream::write(void *buff, size_t size)
{
    ALOGVV("%s void *buff, size_t size = %zu", __func__, size);

    if ( nullptr == mPcm ) {
        ALOGE("%s: pcm device is not open", __func__);
        return -1;
    }

    if ( PCM_OUT != mDirection ) {
        ALOGE("%s: unable write to IN", __func__);
        return 0;
    }

    int res = pRingBuff->insertLocked(reinterpret_cast<char *>(buff), FRAMES_TO_BYTES(size, 2), mMutex); /*bytes*/
    if ( res < (int)(FRAMES_TO_BYTES(size, 2)) ) {
        ALOGE("%s Ring bufer is full", __func__);
    }
    return 0;
}

int AudioUSBStream::write(short **buff, size_t size)
{
    ALOGVV("%s short **buff, size_t size = %zu", __func__, size);

    if ( nullptr == mPcm ) {
        ALOGE("%s: pcm device is not open", __func__);
        return -1;
    }

    if ( PCM_OUT != mDirection ) {
        ALOGE("%s: unable write to IN", __func__);
        return 0;
    }

    for (uint i = 0, j = 0; i < size; ++i) { //transform from two buffers to one with 1 or 2 channels
        mPcmbuf[j++] = buff[0][i];
        if (mConfig.channels == 2)
            mPcmbuf[j++] = (buff[1]) ? buff[1][i] : buff[0][i];
    }

    int res = pRingBuff->insertLocked(reinterpret_cast<char *>(mPcmbuf),
                                      FRAMES_TO_BYTES(size, mConfig.channels)/*bytes*/, mMutex);
    if ( res < (int)(FRAMES_TO_BYTES(size, mConfig.channels)) ) {
        ALOGE("%s Ring bufer is full", __func__);
    }
    return 0;
}

//------------------------------------------------------------------------------
int AudioUSBStream::read(void *buff, size_t size)
{
    ALOGVV("%s void *buff, size_t size = %zu", __func__, size);

    if ( nullptr == mPcm ) {
        ALOGE("%s: pcm device is not open", __func__);
        return -1;
    }

    if ( PCM_IN != mDirection ) {
        ALOGE("%s: unable read from OUT", __func__);
        return 0;
    }

    if ( pRingBuff->getAvailableBytes() >= (int)(FRAMES_TO_BYTES(size, 2)) ) {
        pRingBuff->extractLocked(reinterpret_cast<char *>(buff), FRAMES_TO_BYTES(size, 2), mMutex);
    }
    else {
        ALOGVV("%s: Ring bufer is empty", __func__);
    }
    return 0;
}

int AudioUSBStream::read(short **buff, size_t size)
{
    ALOGVV("%s short **buff %p, size_t size = %zu", __func__, buff, size);

    if ( nullptr == mPcm ) {
        ALOGE("%s: pcm device is not open", __func__);
        return -1;
    }

    if ( PCM_IN != mDirection ) {
        ALOGE("%s: unable read from OUT", __func__);
        return 0;
    }

    if ( pRingBuff->getAvailableBytes() >= (int)(FRAMES_TO_BYTES(size, 2)) ) {
        pRingBuff->extractLocked(reinterpret_cast<char *>(mPcmbuf), FRAMES_TO_BYTES(size, 2), mMutex);

        for (uint i = 0, j = 0; i < size; ++i) {
            // Copy 2 samples for each channels (left and right)
            buff[0][i] = mPcmbuf[j++];
            (buff[1]) ? buff[1][i] = mPcmbuf[j++] : j++;
        }
    }
    else {
        ALOGVV("%s: Ring bufer is empty", __func__);
    }

    return 0;
}

int AudioUSBStream::read(short **micIn, short **refIn, size_t size)
{
    ALOGVV("%s short **micIn, short **refIn, size_t size = %zu", __func__, size);

    if ( nullptr == mPcm ) {
        ALOGE("%s: pcm device is not open", __func__);
        return -1;
    }

    if ( PCM_IN != mDirection ) {
        ALOGE("%s: unable read from OUT", __func__);
        return 0;
    }

    if ( pRingBuff->getAvailableBytes() >= (int)(FRAMES_TO_BYTES(size, 2)) ) {
        pRingBuff->extractLocked(reinterpret_cast<char *>(mPcmbuf), FRAMES_TO_BYTES(size, 2), mMutex);
        ALOGVV("%s Read data from buffer", __func__);
        for (uint i = 0, j = 0; i < size; ++i) {
            // Copy 2 samples for each channels (left and right)
            micIn[0][i] = mPcmbuf[j++];
            micIn[1][i] = mPcmbuf[j++];

            refIn[0][i] = mPcmbuf[j++];// Copy REF sample from first channel
            j++;// Skip REF sample from second channel
        }
    }
    else {
        ALOGVV("%s: Ring bufer is empty", __func__);
    }
    return 0;
}

int AudioUSBStream::readAllRefChannels(short **micIn, short **refIn, size_t size)
{
    ALOGVV("%s short **micIn, short **refIn, size_t size = %zu", __func__, size);

    if ( nullptr == mPcm ) {
        ALOGE("%s: pcm device is not open", __func__);
        return -1;
    }

    if ( PCM_IN != mDirection ) {
        ALOGE("%s: unable read from OUT", __func__);
        return 0;
    }

    if ( pRingBuff->getAvailableBytes() >= (int)(FRAMES_TO_BYTES(size, 2)) ) {
        pRingBuff->extractLocked(reinterpret_cast<char *>(mPcmbuf), FRAMES_TO_BYTES(size, 2), mMutex);
        ALOGVV("%s Read data from buffer", __func__);
        for (uint i = 0, j = 0; i < size; ++i) {
            // Copy 2 samples for each channels (left and right)
            micIn[0][i] = mPcmbuf[j++];
            micIn[1][i] = mPcmbuf[j++];
            // Copy REF sample from each channel
            refIn[0][i] = mPcmbuf[j++];
            refIn[1][i] = mPcmbuf[j++];
        }
    }
    else {
        ALOGVV("%s: Ring bufer is empty", __func__);
    }
    return 0;
}

//------------------------------------------------------------------------------
void AudioUSBStream::processThreadUsbIn()
{
    ALOGVV(__func__);

    size_t cPCMFrames = pcm_bytes_to_frames(mPcm, pcm_get_buffer_size(mPcm));
    short *pcmbuf = (short *)calloc(cPCMFrames * 2, sizeof(short));

    ALOGVV("%s PCM needs %zu frames", __func__, cPCMFrames);

    size_t cOUTFrames = cPCMFrames;/*frames*/
    if ( mConfig.channels == 1 && mConfig.rate != mProcessingRate ) {
        cPCMFrames = AudioResampler::BUFFER_SZ_FLOAT_MONO_48;/*frames*/
        cOUTFrames = AudioResampler::BUFFER_SZ_FLOAT_MONO_16;/*frames*/
        ALOGVV("%s Stream should be resampled", __func__);
    }
    short *poutput = (short *)calloc(cOUTFrames * 2, sizeof(short));
    setPriority(ANDROID_PRIORITY_URGENT_AUDIO);

    while ( !exitProcessThread && pcmbuf != nullptr ) {
        size_t cbOut = cOUTFrames * sizeof(short); /*bytes*/

        if ( pcm_read(mPcm, pcmbuf, cPCMFrames * sizeof(short)/*bytes*/) >= 0 ) {
            if ( mConfig.channels == 1 ) {
                if ( mConfig.rate != mProcessingRate ) {
                    AudioResampler::mono48k16bitToMono16k16bit(poutput, pcmbuf);
                }
                else {
                    memcpy(poutput, pcmbuf, cPCMFrames * sizeof(short));
                }
                ALOGVV(__func__);
                for (uint i = 0, j = 0; i < cOUTFrames; ++i) {
                    // Copy 1 sample for each channels (left and right)
                    pcmbuf[j++] = poutput[i];
                    pcmbuf[j++] = poutput[i];
                }
                cbOut *= 2; // 16 bits stereo
            }

            int res = pRingBuff->insertLocked(reinterpret_cast<char *>(pcmbuf), cbOut/*bytes*/, mMutex);
            if ( res < (int)cbOut ) {
                ALOGE("%s Ring bufer is full", __func__);
            }
        }
        else {
            ALOGE("%s: error to read from pcm %u: %s", __func__, mDevice, pcm_error(mPcm));
        }
    }

    if ( pcmbuf != nullptr ) {
        free(pcmbuf);
    }

    if ( poutput != nullptr ) {
        free(poutput);
    }

    ALOGVV("%s Stopped", __func__);
}

void AudioUSBStream::processThreadUsbOut()
{
    ALOGVV(__func__);

    short *presample = nullptr;
    size_t cbInput = AudioResampler::BUFFER_SZ_FLOAT_MONO_16 * sizeof(short) * mConfig.channels; // bytes

    if ( mConfig.rate != mProcessingRate ) {
        presample = (short *)calloc(AudioResampler::BUFFER_SZ_FLOAT_STEREO_48, sizeof(short));
        ALOGVV("%s Stream should be resampled", __func__);
    }

    short *pcmbuf = (short *)calloc(AudioResampler::BUFFER_SZ_FLOAT_MONO_16 * mConfig.channels, sizeof(short));
    setPriority(ANDROID_PRIORITY_URGENT_AUDIO);

    while ( !exitProcessThread && pcmbuf != nullptr ) {
        size_t cbtmp = AudioResampler::BUFFER_SZ_FLOAT_MONO_16 * sizeof(short) * mConfig.channels; // bytes
        short *ptmp = pcmbuf;

        if ( pRingBuff->getAvailableBytes() >= (int)cbInput ) {
            // Take a stereo stream from the ring buffer
            pRingBuff->extractLocked(reinterpret_cast<char *>(pcmbuf), cbInput, mMutex);
            ALOGVV("%s Read data from buffer", __func__);
        }
        else {
            memset(pcmbuf, 0, cbInput);
            ALOGW("%s Not enough data in buffer, sending %lu zero bytes", __func__, cbInput);
        }

        if ( mConfig.rate != mProcessingRate ) {
            // The fix for test the functionality with Audio USB Device, 48000
            if ( mConfig.channels == 2 ) {
                // Take only one channel for conversing Mono16k to Stereo48k
                for (int i = 1, j = 2; i < AudioResampler::BUFFER_SZ_FLOAT_MONO_16; i++, j += 2) {
                    pcmbuf[i] = pcmbuf[j];
                }
            }

            AudioResampler::mono16k16bitToStereo48k16bit(presample, pcmbuf);
            ptmp = presample;
            cbtmp = AudioResampler::BUFFER_SZ_FLOAT_STEREO_48 * sizeof(short);
        }

        if ( pcm_write(mPcm, ptmp, cbtmp) ) {
            ALOGE("%s: error to write to pcm %u: %s", __func__, mDevice, pcm_error(mPcm));
        }
    }

    if ( pcmbuf != nullptr ) {
        free(pcmbuf);
    }

    if ( presample != nullptr ) {
        free(presample);
    }

    ALOGVV("%s Stopped", __func__);
}

void AudioUSBStream::setPriority(int32_t priority) const
{
    ALOGVV(__func__);

    struct sched_param rt_params{};
    rt_params.sched_priority = 1;

    if (sched_setscheduler(gettid(), SCHED_FIFO, &rt_params)) {
        ALOGE("%s unable to set SCHED_FIFO for pid %d, tid %d, error %s",
              __func__, getpid(), gettid(), strerror(errno));
    } else {
        ALOGVV("%s granted RT priority for tid %d", __func__, gettid());
    }

    setpriority(PRIO_PROCESS, 0, priority);
}

