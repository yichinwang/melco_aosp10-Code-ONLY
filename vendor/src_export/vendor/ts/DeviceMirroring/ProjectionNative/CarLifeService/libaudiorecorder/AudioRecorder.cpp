/*******************************************************************
 *  Copyright(c) 2017-2020 Thundersoft Company
 *  All rights reserved.
 *
 *  File name:AudioRecorder.cpp
 *
 *  Author:
 *      hanlang0802
 *  Date:
 *      2017/03/15
 *
 ******************************************************************/

#define LOG_NDEBUG 0
#define DUMP_MIC_DATA 0
#define LOG_TAG "CarlifeAudioRecorder"

#include <utils/Log.h>
#include <media/AudioRecord.h>
#include <system/audio.h>
#include <media/stagefright/foundation/ABuffer.h>

#include "AudioRecorder.h"
#include "CCarLifeLibWrapper.h"

#include "VRTrack.h"
#include "CarlifeLog.h"

#if DUMP_MIC_DATA
FILE *micDumpFile = NULL;
#endif

using namespace android;
using namespace CCarLifeLibH; //NOLINT

#define ENCODING_PCM_16BIT  2
#define ENCODING_PCM_8BIT   3
#define BUFFER_SIZE_NUMBER 4

#define CARLIFE_PACKAGE_NAME "com.mitsubishielectric.ahu.appservice.smartprojection"

// Microphone audio source
#define MIC 1

#define CARLIFE_VR_DATA_SIZE 1024
#define CARLIFE_SAMPLE_RATE_MIN 4000
#define CARLIFE_SAMPLE_RATE_MAX 48000

enum {
    CHANNEL_IN_LEFT = 0x4,
    CHANNEL_IN_RIGHT = 0x8,
    CHANNEL_IN_FRONT = 0x10,
    CHANNEL_IN_MONO = CHANNEL_IN_FRONT,
    CHANNEL_IN_STEREO = (CHANNEL_IN_LEFT | CHANNEL_IN_RIGHT),
};

enum {
    MSG_AUDIORECORDER_START,
    MSG_AUDIORECORDER_STOP,
};

Mutex AudioRecorder::sLock;
sp<AudioRecorder> AudioRecorder::sInstance = NULL;

// static
sp<AudioRecorder> AudioRecorder::getInstance() {
    Mutex::Autolock lock(sLock);

    if (sInstance == NULL) {
        sInstance = new AudioRecorder();
    }

       return sInstance;
}

void AudioRecorder::clearInstance() {
    sInstance = NULL;
}

void AudioRecorder::setListener(const sp<CarlifeListener>& listener) {
    mListener = listener;
}

// static
void AudioRecorder::cmdMicRecordWakeupStart() {
    CarlifeLog::d("CarlifeAudioRecorder::[CCarLifeLibCB]cmdMicRecordWakeupStart start!");
    // VRTrack::getSingleton()->interruptVrTts();
    getInstance()->notify(MSG_AUDIORECORDER_START, -1, -1, NULL);
    CarlifeLog::d("CarlifeAudioRecorder::[CCarLifeLibCB]cmdMicRecordWakeupStart end!");
}

// static
void AudioRecorder::cmdMicRecordEnd() {
    CarlifeLog::d("CarlifeAudioRecorder::[CCarLifeLibCB]cmdMicRecordEnd start!");
    getInstance()->notify(MSG_AUDIORECORDER_STOP, -1, -1, NULL);
    CarlifeLog::d("CarlifeAudioRecorder::[CCarLifeLibCB]cmdMicRecordEnd end!");
}

// static
void AudioRecorder::cmdMicRecordRecogStart() {
    CarlifeLog::d("CarlifeAudioRecorder::[CCarLifeLibCB]cmdMicRecordRecogStart start!");
    // VRTrack::getSingleton()->interruptVrTts();
    getInstance()->notify(MSG_AUDIORECORDER_START, -1, -1, NULL);
    CarlifeLog::d("CarlifeAudioRecorder::[CCarLifeLibCB]cmdMicRecordRecogStart end!");
}

AudioRecorder::AudioRecorder() {
    CarlifeLog::d("CarlifeAudioRecorder::AudioRecorder");
    mSampleRate         = 16000;
    mChannel            = CHANNEL_IN_MONO;
    mAudioFormat        = ENCODING_PCM_16BIT;
    mMicResourceGranted = 0;
    mAudioRecorderState = AUDIORECORDER_DEFAULT;
    isRecording         = false;
    mAudioRecoderThread = -1;
    mAudioRecord        = NULL;
    mListener           = NULL;
#if DUMP_MIC_DATA
    if (micDumpFile == NULL) {
        micDumpFile = fopen("/sdcard/Mic.pcm", "wb");
    }
#endif
}

AudioRecorder::~AudioRecorder() {
    CarlifeLog::d("CarlifeAudioRecorder::~AudioRecorder");
    mMicResourceGranted = 0;
    mAudioRecorderState = AUDIORECORDER_DEFAULT;
    isRecording = false;
    mAudioRecoderThread = -1;
#if DUMP_MIC_DATA
    if (micDumpFile != NULL) {
        fclose(micDumpFile);
        micDumpFile = NULL;
    }
#endif
}

status_t AudioRecorder::setMicState(int isGranted, int setRecorderState) {
    CarlifeLog::d("CarlifeAudioRecorder::setMicState, isGranted:%d, setRecorderState:%d", isGranted, setRecorderState);
    mMicResourceGranted = isGranted;

    if (mMicResourceGranted && (setRecorderState == AUDIORECORDER_START)) {
        start();
    } else if (setRecorderState == AUDIORECORDER_STOP) {
        stop();
    }

    return 0;
}


status_t AudioRecorder::initAudioRecorder() {
    CarlifeLog::d("CarlifeAudioRecorder::initAudioRecorder");
    CCarLifeLib::getInstance()->cmdRegisterMicRecordWakeupStart(
                AudioRecorder::cmdMicRecordWakeupStart);
    CCarLifeLib::getInstance()->cmdRegisterMicRecordEnd(
                AudioRecorder::cmdMicRecordEnd);
    CCarLifeLib::getInstance()->cmdRegisterMicRecordRecogStart(
                AudioRecorder::cmdMicRecordRecogStart);
    return OK;
}

status_t AudioRecorder::start() {
    CarlifeLog::d("CarlifeAudioRecorder::start()");
    status_t ret = -1;

    Mutex::Autolock lock(sLock);
    if (mAudioRecorderState == AUDIORECORDER_START) {
        CarlifeLog::w("CarlifeAudioRecorder::AudioRecorder is already started");
        return OK;
    }
    mAudioRecord = NULL;
    if (mListener != 0) {
        ret = mListener->onRequestMicResource();
    }
    CarlifeLog::d("CarlifeAudioRecorder::onRequestMicResource, ret:%d", ret);
    if (ret) {
        CarlifeLog::e("CarlifeAudioRecorder::request Mic Resource failed, we should do nothing");
        return -1;
    }
    mMicResourceGranted = 1;

    int bufSize = BUFFER_SIZE_NUMBER * getMinBufferSize(mSampleRate, mChannel, mAudioFormat);

    if ((bufSize < 0) || (mSampleRate < CARLIFE_SAMPLE_RATE_MIN) || (mSampleRate > CARLIFE_SAMPLE_RATE_MAX)) {
        CarlifeLog::e("[%d]Hz is not a supported sample rate", mSampleRate);
        return -1;
    }

    // audio Buffer Size Check
    int channelCount = (mChannel == CHANNEL_IN_MONO ? 1 : 2);
    int frameSizeInBytes = channelCount * (mAudioFormat == ENCODING_PCM_8BIT ? 1 : 2);
    if ((bufSize % frameSizeInBytes != 0) || (bufSize < 1)) {
        CarlifeLog::e("CarlifeAudioRecorder::Invalid audio buffer size.");
        return -1;
    }

    if (!audio_is_input_channel(mChannel)) {
        CarlifeLog::e("CarlifeAudioRecorder::Error creating AudioRecord: channel mask %#x is not valid.", mChannel);
        return -1;
    }
    uint32_t nbChannels = popcount(mChannel);

    if ((mAudioFormat != ENCODING_PCM_16BIT) && (mAudioFormat != ENCODING_PCM_8BIT)) {
        CarlifeLog::e("CarlifeAudioRecorder::Error creating AudioRecord: unsupported audio format.");
        return -1;
    }

    int bytesPerSample = mAudioFormat == ENCODING_PCM_16BIT ? 2 : 1;
    audio_format_t format = mAudioFormat == ENCODING_PCM_16BIT ?
            AUDIO_FORMAT_PCM_16_BIT : AUDIO_FORMAT_PCM_8_BIT;

    int frameSize = nbChannels * bytesPerSample;
    size_t frameCount = bufSize / frameSize;
    CarlifeLog::d("CarlifeAudioRecorder::AudioRecord frameCount is === %d", frameCount);

    sp<AudioRecord> audiorecord = new AudioRecord(String16(CARLIFE_PACKAGE_NAME));

    if (audiorecord == NULL) {
        CarlifeLog::e("CarlifeAudioRecorder::failed to create AudioRecord");
        return -1;
    }

    CarlifeLog::d("CarlifeAudioRecorder::AudioRecord parameters, mSampleRate:%d, format:%d,"
          "mChannel:%d,frameCount:%d, bufSize:%d",
          mSampleRate, format, mChannel, frameCount, bufSize);

    int  setRet = audiorecord->set((audio_source_t)MIC,
                                    mSampleRate,
                                    format,
                                    mChannel,
                                    frameCount,
                                    NULL,
                                    NULL,
                                    0,
                                    false,
                                    AUDIO_SESSION_ALLOCATE
                                    ); //NOLINT

    CarlifeLog::d("CarlifeAudioRecorder::setRet[%d]", setRet);

    int initRet = audiorecord->initCheck();
    if (initRet != NO_ERROR) {
        CarlifeLog::e("CarlifeAudioRecorder::AudioRecord init check failed[%d]", initRet);
        return -1;
    }
    if (audiorecord->start((AudioSystem::sync_event_t)0, AUDIO_SESSION_ALLOCATE) != NO_ERROR) {
        CarlifeLog::e("CarlifeAudioRecorder::AudioRecord start failed");
        return -1;
    }

    initRet = mListener->onInputStreamCheck();
    if (initRet != 0) {
        CarlifeLog::e("CarlifeAudioRecorder::AudioRecord onInputStreamCheck check failed[%d]", initRet);
        return -1;
    }

    sp<ABuffer> buffer = new ABuffer(bufSize + CARLIFE_VR_DATA_SIZE);
    if (buffer == NULL) {
        CarlifeLog::e("CarlifeAudioRecorder::malloc buffer failed, maybe no memory");
        audiorecord->stop();
        audiorecord.clear();
        return -1;
    }

    isRecording = true;
    mAudioRecord = audiorecord;
    mRecorderBuffer = buffer;

    pthread_attr_t attr;
    pthread_attr_init(&attr);
    pthread_attr_setdetachstate(&attr, PTHREAD_CREATE_JOINABLE);

    ret = pthread_create(&mAudioRecoderThread, &attr, AudioRecorderThreadWrapper, this);
    if (ret != 0) {
        CarlifeLog::e("CarlifeAudioRecorder::AudioRecord failed to start reading thread, %d", errno);
        isRecording = false;
        audiorecord->stop();
        mAudioRecord = NULL;
        mRecorderBuffer = NULL;
        audiorecord.clear();
        buffer.clear();
        return -1;
    }
    pthread_attr_destroy(&attr);

    mAudioRecorderState = AUDIORECORDER_START;
    usleep(1000);  // Sleep 1 ms to let reading thread run

    CarlifeLog::d("CarlifeAudioRecorder::start() end");
    return OK;
}

// static
void *AudioRecorder::AudioRecorderThreadWrapper(void* me) {
    CarlifeLog::d("CarlifeAudioRecorder::AudioRecorderThreadWrapper:%p", me);

    AudioRecorder *audiorecorder = static_cast<AudioRecorder *>(me);

    audiorecorder->AudioRecorderThread();

    return NULL;
}

void AudioRecorder::AudioRecorderThread() {
    ssize_t recorderBuffSize = mAudioRecord->frameCount() * mAudioRecord->frameSize();

    sp<ABuffer> mBuffer = new ABuffer(recorderBuffSize);
    CarlifeLog::d("CarlifeAudioRecorder::AudioRecorderThread, recorderBuffSize:%d ", recorderBuffSize);
    while (isRecording) {
        ssize_t readSize = mAudioRecord->read(mBuffer->data(), mBuffer->size());
        if (readSize >= 0) {
            sendDataToMd(mBuffer);
        }
    }
    CarlifeLog::d("CarlifeAudioRecorder::AudioRecorderThread exit");
}

void AudioRecorder::sendDataToMd(sp<ABuffer> buffer) {
/*
    int i;
    int mLen  = buffer->size();
    int len = buffer->size();
    uint8_t *data = buffer->data();
    uint8_t *p = mRecorderBuffer->data();

    for(i = 0; i < len/4; i ++) {
        p[i * 2] = data[i * 4];
        p[i * 2 + 1] = data[i * 4 + 1];
    }

    mLen = len/4 * 2;

    if(len % 4 >= 2) {
        p[i * 2] = data[i * 4];
        p[i * 2 + 1] = data[i * 4 + 1];
        mLen += 2;
    }
*/
    int i = 0;
    int mLen = buffer->size();
    memcpy(mRecorderBuffer->data(), buffer->data(), mLen);
    mLen += mRecorderBuffer->offset();
    mRecorderBuffer->setRange(0, mLen);
    for (i = 0; i < mRecorderBuffer->size()/CARLIFE_VR_DATA_SIZE; i++) {
        CCarLifeLib::getInstance()->sendVRRecordData(mRecorderBuffer->data() +
                i*CARLIFE_VR_DATA_SIZE, CARLIFE_VR_DATA_SIZE, 0);
#if DUMP_MIC_DATA
        fwrite(mRecorderBuffer->data() + i * CARLIFE_VR_DATA_SIZE, CARLIFE_VR_DATA_SIZE,
            1, micDumpFile);
#endif
    }

    mLen = mRecorderBuffer->size() % CARLIFE_VR_DATA_SIZE;
    memcpy(mRecorderBuffer->data(), mRecorderBuffer->data() + i * CARLIFE_VR_DATA_SIZE, mLen);
    mRecorderBuffer->setRange(0, mLen);

    // CCarLifeLib::getInstance()->sendVRRecordData(buffer->data(), buffer->size(), 0);
}

int AudioRecorder::getMinBufferSize(int sampleRate, int channelConfig, int audioFormat) {
    CarlifeLog::d("CarlifeAudioRecorder::getMinBufferSize, sampleRate:%d, channelConfig:%d, audioFormat:%d",
          sampleRate, channelConfig, audioFormat);
    int channelcount = 0;
    switch (channelConfig) {
        case CHANNEL_IN_MONO:
            channelcount = 1;
            break;
        case CHANNEL_IN_STEREO:
            channelcount = 2;
            break;
        default:
            CarlifeLog::e("CarlifeAudioRecorder::getMinBufferSize(): Invalid channel configuration.");
            return -2;
    }

    // PCM_8BIT is not supported at the moment
    if (audioFormat != ENCODING_PCM_16BIT) {
        CarlifeLog::e("CarlifeAudioRecorder::getMinBufferSize(): Invalid audio format");
        return -2;
    }
    size_t frameCount = 0;
    status_t result = AudioRecord::getMinFrameCount(&frameCount,
                        sampleRate,
                        (audioFormat == ENCODING_PCM_16BIT ?
                         AUDIO_FORMAT_PCM_16_BIT : AUDIO_FORMAT_PCM_8_BIT),
                        audio_channel_in_mask_from_count(channelcount));

    if (result == BAD_VALUE) {
        return -2;
    }

    if (result != NO_ERROR) {
        return -1;
    }

    return frameCount * channelcount * (audioFormat == ENCODING_PCM_16BIT ? 2 : 1);
}

status_t AudioRecorder::stop() {
    CarlifeLog::d("CarlifeAudioRecorder::stop()");
    status_t ret = -1;

    Mutex::Autolock lock(sLock);
    if (mAudioRecorderState != AUDIORECORDER_START) {
        CarlifeLog::w("CarlifeAudioRecorder::AudioRecorder is not started");
        return -1;
    }
    isRecording = false;
    if (mAudioRecoderThread != -1) {
        CarlifeLog::d("CarlifeAudioRecorder::Wait reading thread exit");
        pthread_join(mAudioRecoderThread, NULL);
        mAudioRecoderThread = -1;
    }
    if (mAudioRecord != NULL) {
        mAudioRecord->stop();
        mAudioRecord.clear();
        mAudioRecord = NULL;
    }

    if (mMicResourceGranted) {
        ret = mListener->onAbandonMicResource();
        CarlifeLog::d("CarlifeAudioRecorder::mListener->onAbandonMicResource(), ret:%d", ret);
        mMicResourceGranted = 0;
    }
    mAudioRecorderState = AUDIORECORDER_STOP;
    return OK;
}

void AudioRecorder::notify(int what, int ext1, int ext2, void *msg)     {
    status_t ret = -1;
    switch (what) {
    case MSG_AUDIORECORDER_START:
        CarlifeLog::d("CarlifeAudioRecorder::start audiorecoder begin!");
        ret = start();
        if (ret != 0) {
            // just sleep 200ms
            usleep(200000);
            ret = start();
            if (ret != 0) {
                CarlifeLog::d("CarlifeAudioRecorder::ret:%d,still start failed!", ret);
            }
        }
        break;
    case MSG_AUDIORECORDER_STOP:
        stop();
        break;
    default:
        CarlifeLog::w("CarlifeAudioRecorder::Invalid message");
        break;
    }
}

void AudioRecorder::disconnect() {
    CarlifeLog::w("CarlifeAudioRecorder::disconnect start");
    stop();
    if (mListener != NULL) {
        mListener.clear();
        mListener = NULL;
    }
    sInstance.clear();
    sInstance = NULL;
    CarlifeLog::w("CarlifeAudioRecorder::disconnect end");
}
