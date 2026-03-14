/*******************************************************************
 *  Copyright(c) 2017-2020 Thundersoft Company
 *  All rights reserved.
 *
 *  File name:VideoPlayer.cpp
 *
 *  Author:
 *
 *  Date:
 *      2017/03/15
 *
 ******************************************************************/

// #define LOG_NDEBUG 0
#define LOG_TAG "CarlifeVideoPlayer"
#define VIDEO_DATA_DEBUG 0

#include <unistd.h>
#include <utils/Log.h>
#include "VideoPlayer.h"
#include "CCarLifeLibWrapper.h"
#include "CarlifeLog.h"
#include <media/MediaCodecBuffer.h>

typedef int64_t int64;
static int64 lastVideoDataTimeStamp = -1;
#define VIDEO_DATA_TIMEOUT_INTERVAL 5000
#define VIDEO_CMD_INTERVAL 1000 * 1000

#if VIDEO_DATA_DEBUG
FILE *videoDumpFile = NULL;
#endif

#define FFMIN(a, b) ((a) > (b) ? (b) : (a))

#define AV_RB32(x)  (((u32)(x)[0] << 24) | ((x)[1] << 16) | ((x)[2] << 8) | (x)[3])

using namespace android;
using namespace CCarLifeLibH; //NOLINT

enum {
    DISPALY,
    VIDEO_DATA_RECEIVE_TIMEOUT,
    VIDEO_DATA_CACHED,
};

enum {
    H264_NAL_SLICE           = 1,
    H264_NAL_DPA             = 2,
    H264_NAL_DPB             = 3,
    H264_NAL_DPC             = 4,
    H264_NAL_IDR_SLICE       = 5,
    H264_NAL_SEI             = 6,
    H264_NAL_SPS             = 7,
    H264_NAL_PPS             = 8,
    H264_NAL_AUD             = 9,
    H264_NAL_END_SEQUENCE    = 10,
    H264_NAL_END_STREAM      = 11,
    H264_NAL_FILLER_DATA     = 12,
    H264_NAL_SPS_EXT         = 13,
    H264_NAL_AUXILIARY_SLICE = 19,
};

static S_VIDEO_ENCODER_INIT g_videoParam = {1280, 640, 30};

static int mOutputCount = 0;
#define VIDEO_DATA_CACHED_FRAME_COUNT    16

Mutex VideoPlayer::sLock;
sp<VideoPlayer> VideoPlayer::mInstance = NULL;
sem_t VideoPlayer::mEncoderInitDone;
sem_t VideoPlayer::mHeartBeat;
sem_t VideoPlayer::mVideoReceiveThreadExitEvent;
static bool isVideoReceiveThreadStarted = false;
bool VideoPlayer::mIsVideoHide = false;
static bool mIsVideoCmdRun = false;
static E_VIDEOCMD mVideoCmd = VIDEO_CMD_IDLE;
static E_VIDEOCMD mLastVideoCmd = VIDEO_CMD_IDLE;
static Mutex mVideoCmdMutex;

int64 getCurrentTimeStamp() {
    struct timespec ts;
    clock_gettime(CLOCK_MONOTONIC, &ts);
    int64 timeStamp = (static_cast<int64>(ts.tv_sec)) * 1000 + static_cast<int64>(ts.tv_nsec) / 1000000;
    return timeStamp;
}

VideoPlayer::VideoPlayer() {
    CarlifeLog::d("CarlifeVideoPlayer::VideoPlayer");
    memset(SPSPPS, 0, sizeof(SPSPPS));
    mSpsPpsLen              = 0;
    mIsVideoHide            = false;
    mConnectState           = DISCONNECTED;
    lastVideoDataTimeStamp  = -1;
    mVideoHeartBeatTick     = 0;
    mIsReleaseThreadPause   = PAUSE;
    mReceiveThread          = 0;
    mReleaseThread          = 0;
    mHeartBeatThread        = 0;
    mVideoCmdThread         = 0;
    mListener               = NULL;
    sem_init(&mHeartBeat, 0, 0);
    sem_init(&mVideoReceiveThreadExitEvent, 0, 0);
    sem_init(&VideoPlayer::mEncoderInitDone, 0, 0);
    startVideoCmdThread();
}

VideoPlayer::~VideoPlayer() {
    CarlifeLog::d("CarlifeVideoPlayer::~VideoPlayer");
    mConnectState = DISCONNECTED;

    if (mCodec != NULL) {
        mCodec->stop();
        mCodec->release();
        mCodec.clear();
        mCodec = NULL;
    }

    sem_destroy(&mEncoderInitDone);
    sem_destroy(&mHeartBeat);
    sem_destroy(&mVideoReceiveThreadExitEvent);
    stopVideoCmdThread();
}

sp<VideoPlayer> VideoPlayer::getInstance() {
    Mutex::Autolock lock(sLock);

    if (mInstance == NULL) {
        mInstance = new VideoPlayer();
    }

    return mInstance;
}

void VideoPlayer::clearInstance() {
    mInstance = NULL;
}

void VideoPlayer::setListener(const sp<CarlifeListener>& listener) {
    mListener = listener;
}

status_t VideoPlayer::videoShow(uint32_t width, uint32_t height, const sp<Surface> &surface) {
    CarlifeLog::d("CarlifeVideoPlayer::videoShow surface(%p), width(%d), height(%d)",
          surface.get(), width, height);
    g_videoParam.width = width;
    g_videoParam.height = height;
    mOutputCount = 0;
    // startCmd();
    int ret = 0;
    mCodecMutex.lock();
    if (mIsVideoHide) {
        mIsVideoHide = false;
        sem_post(&mHeartBeat);

        CarlifeLog::d("CarlifeVideoPlayer::videoShow, phread_join mHeartBeatThread");
        pthread_join(mHeartBeatThread, NULL);
        CarlifeLog::d("CarlifeVideoPlayer::videoShow, mHeartBeatThread exit");
    }

    initMediaCodec(width, height, surface);

    mConnectState = CONNECTED;
    mIsReleaseThreadPause = START;

    pthread_attr_t attr;
    pthread_attr_init(&attr);
    pthread_attr_setdetachstate(&attr, PTHREAD_CREATE_JOINABLE);
    lastVideoDataTimeStamp = -1;
    ret = pthread_create(&mReleaseThread, &attr, mediaCodecReleaseThreadWrapper, this);
    if (ret != 0) {
        CarlifeLog::d("CarlifeVideoPlayer::media codec release thread failed!");
    } else {
        CarlifeLog::d("CarlifeVideoPlayer::media codec release thread create!");
    }
    pthread_attr_destroy(&attr);
    mCodecMutex.unlock();

    if (mSpsPpsLen > 0) {
        CarlifeLog::d("CarlifeVideoPlayer::videoShow, write SPSPPS!!!");
        videoDataReceiveFunc(SPSPPS, mSpsPpsLen);
    }

    VideoPlayer::getInstance()->reqVideoEncoderStart();
    CarlifeLog::d("CarlifeVideoPlayer::videoShow end");
    return ret;
}

status_t VideoPlayer::startVideoEncoderInit() {
    CarlifeLog::d("CarlifeVideoPlayer::VideoPlayer::startVideoEncoderInit");
    status_t ret = -1;
    struct timespec ts;

    ret = CCarLifeLib::getInstance()->cmdVideoEncoderInit(&g_videoParam);
    if (ret != 0) {
        CarlifeLog::e("CarlifeVideoPlayer::Video encode init failed!");
    }

    clock_gettime(CLOCK_REALTIME, &ts);
    ts.tv_sec += 1;
    ret = sem_timedwait(&VideoPlayer::mEncoderInitDone, &ts);
    CarlifeLog::d("CarlifeVideoPlayer::startVideoEncoderInit ret:%d", ret);
    if (ret == -1) {
        ret = CCarLifeLib::getInstance()->cmdVideoEncoderInit(&g_videoParam);
        if (ret != 0) {
            CarlifeLog::e("CarlifeVideoPlayer::Video encode init failed!");
        }

        clock_gettime(CLOCK_REALTIME, &ts);
        ts.tv_sec += 1;
        ret = sem_timedwait(&VideoPlayer::mEncoderInitDone, &ts);
        CarlifeLog::d("CarlifeVideoPlayer::startVideoEncoderInit twice ret:%d", ret);
    }

    return ret;
}

status_t VideoPlayer::initVideoThreads() {
    CarlifeLog::d("CarlifeVideoPlayer::VideoPlayer::initThread");

    int ret = -1;
    pthread_attr_t attr;
    pthread_attr_init(&attr);
    pthread_attr_setdetachstate(&attr, PTHREAD_CREATE_JOINABLE);

    mConnectState = CONNECTED;

    ret = pthread_create(&mReceiveThread, &attr, videoReceiveThreadWrapper, this);
    if (ret != 0) {
        CarlifeLog::e("CarlifeVideoPlayer::videoReceivThread create failed!, ret:%d", ret);
        return -1;
    } else {
        CarlifeLog::d("CarlifeVideoPlayer::videoReceivThread created!");
    }

    pthread_attr_destroy(&attr);

    return ret;
}

/**
 *  * Instantiate a decoder supporting input data of the given mime type.
 *   *
 *    * The following is a partial list of defined mime types and their semantics:
 *     * <ul>
 *      * <li>"video/x-vnd.on2.vp8" - VPX video (i.e. video in .webm)
 *       * <li>"video/avc" - H.264/AVC video
 *        * <li>"video/mp4v-es" - MPEG4 video
 *         * <li>"video/3gpp" - H.263 video
 *          * <li>"audio/3gpp" - AMR narrowband audio
 *           * <li>"audio/amr-wb" - AMR wideband audio
 *            * <li>"audio/mpeg" - MPEG1/2 audio layer III
 *             * <li>"audio/mp4a-latm" - AAC audio
 *              * <li>"audio/vorbis" - vorbis audio
 *               * <li>"audio/g711-alaw" - G.711 alaw audio
 *                * <li>"audio/g711-mlaw" - G.711 ulaw audio
 *                 * </ul>
 *                  *
 *                   * @param type The mime type of the input data.
 *  * encode is true, decode is false
 *
 * */
void VideoPlayer::initMediaCodec(uint32_t width, uint32_t height, const sp<Surface> &surface) {
    CarlifeLog::d("CarlifeVideoPlayer::=== init media codec IN ===");
    mLooper = new ALooper;
    mLooper->setName("MediaCodec_looper");
    mLooper->start(false,  // runOnCallingThread
                  false,   // canCallJava
                  /*PRIORITY_DEFAULT*/0);

    CarlifeLog::d("CarlifeVideoPlayer::=== create by type ===");
    mCodec = MediaCodec::CreateByType(mLooper, "video/avc", false/*decode*/);
    if (mCodec == NULL) {
        CarlifeLog::e("CarlifeVideoPlayer::create MediaCodec failed");
        return;
    }
    mAMessage = new AMessage;
    mAMessage->setString("mime", "video/avc");
    mAMessage->setInt32("width", width);
    mAMessage->setInt32("height", height);
    mAMessage->setInt32("vendor.qti-ext-dec-picture-order.enable", 1);
    CarlifeLog::d("CarlifeVideoPlayer::=== configure ==");

    mSurfaceTextureClient = surface;
    mCodec->configure(mAMessage, mSurfaceTextureClient, NULL, 0/*CONFIGURE_FLAG_ENCODE*/);

    CarlifeLog::d("CarlifeVideoPlayer::inti start");
    mCodec->start();

    CarlifeLog::d("CarlifeVideoPlayer::===init media codec out===");
}

status_t VideoPlayer::videoHide() {
    mIsReleaseThreadPause = PAUSE;
    mVideoCmdMutex.lock();
    mVideoCmd = VIDEO_CMD_HIDE;
    mVideoCmdMutex.unlock();

    mCodecMutex.lock();
    if (!mIsVideoHide) {
        mIsVideoHide = true;
        lastVideoDataTimeStamp = getCurrentTimeStamp();
        CarlifeLog::d("CarlifeVideoPlayer::videoHide, phread_join mReleaseThread");
        pthread_join(mReleaseThread, NULL);
        CarlifeLog::d("CarlifeVideoPlayer::videoHide, mReleaseThread exit");
    }

    if (mCodec != NULL) {
        mCodec->stop();
        mCodec->release();
        mCodec.clear();
        mCodec = NULL;
    }

    if (mSurfaceTextureClient != NULL) {
        mSurfaceTextureClient.clear();
        mSurfaceTextureClient = NULL;
    }

    pthread_attr_t attr;
    pthread_attr_init(&attr);
    pthread_attr_setdetachstate(&attr, PTHREAD_CREATE_JOINABLE);
    mVideoHeartBeatTick = 0;
    int ret = pthread_create(&mHeartBeatThread, &attr, videoHeartBeatThreadWrapper, this);
    if (ret != 0) {
        CarlifeLog::d("CarlifeVideoPlayer::video heart beat thread failed!");
    } else {
        CarlifeLog::d("CarlifeVideoPlayer::video heart beat thread create!");
    }
    pthread_attr_destroy(&attr);

    mCodecMutex.unlock();

    CarlifeLog::w("CarlifeVideoPlayer::videoHide end");
    return 0;
}

void* VideoPlayer::videoHeartBeatThreadWrapper(void *arg) {
    CarlifeLog::d("CarlifeVideoPlayer::video heart beat thread");
    VideoPlayer *videoplayer = static_cast<VideoPlayer *>(arg);
    videoplayer->videoHeartBeatFunc();
    return NULL;
}

void VideoPlayer::videoHeartBeatFunc() {
    mVideoHeartBeatTick = 0;
    while ((mConnectState != DISCONNECTED) && (mIsVideoHide == true)) {
        CarlifeLog::d("CarlifeVideoPlayer::videoHeartBeatFunc, wait");
        struct timespec ts;

        clock_gettime(CLOCK_REALTIME, &ts);

        ts.tv_sec += 1;

        int result = sem_timedwait(&mHeartBeat, &ts);

        if (result == -1) {
            mVideoHeartBeatTick++;
            if (mVideoHeartBeatTick > 5) {
                notify(VIDEO_DATA_RECEIVE_TIMEOUT, 0, 0, 0, NULL);
                mVideoHeartBeatTick = 0;
                break;
            }
            CarlifeLog::w("CarlifeVideoPlayer::videoHeartBeatFunc sem_timedwait timeouttimes:%d", mVideoHeartBeatTick);
        } else {
            mVideoHeartBeatTick = 0;
        }
    }
    mVideoHeartBeatTick = 0;
}

status_t VideoPlayer::disconnect() {
    CarlifeLog::d("CarlifeVideoPlayer::VideoPlayer::disconnect start");
    mVideoCmdMutex.lock();
    mVideoCmd = VIDEO_CMD_IDLE;
    mVideoCmdMutex.unlock();
    if (mConnectState == DISCONNECTED) {
        CarlifeLog::d("CarlifeVideoPlayer::mConnectState == DISCONNECTED disconnect end");
        return NO_ERROR;
    }

    status_t ret = -1;

    mCodecMutex.lock();
    mConnectState = DISCONNECTED;
    if (mIsVideoHide) {
        sem_post(&mHeartBeat);

        CarlifeLog::d("CarlifeVideoPlayer::disconnect, phread_join mHeartBeatThread");
        ret = pthread_join(mHeartBeatThread, NULL);
        CarlifeLog::d("CarlifeVideoPlayer::disconnect, mHeartBeatThread exit");
    } else {
        lastVideoDataTimeStamp = getCurrentTimeStamp();
        CarlifeLog::d("CarlifeVideoPlayer::disconnect, phread_join mReleaseThread");
        ret = pthread_join(mReleaseThread, NULL);
        CarlifeLog::d("CarlifeVideoPlayer::disconnect, mReleaseThread exit");
    }
    mIsVideoHide = false;

    CarlifeLog::d("CarlifeVideoPlayer::disconnect, sem_timedwait mReceiveThread");
    // add for bug 15985
    if (isVideoReceiveThreadStarted) {
        CarlifeLog::d("CarlifeVideoPlayer::isVideoReceiveThreadStarted is true");
        isVideoReceiveThreadStarted = false;
        struct timespec ts;
        memset(&ts, 0, sizeof(ts));
        clock_gettime(CLOCK_REALTIME, &ts);
        ts.tv_sec += 5;

        int result = sem_timedwait(&mVideoReceiveThreadExitEvent, &ts);
        if (result == 0) {
            CarlifeLog::d("CarlifeVideoPlayer::mReceiveThread exit in 5s");
        } else {
            CarlifeLog::d("CarlifeVideoPlayer::mReceiveThread not exit in 5s restart carlifeserver");
            exit(0);  // then android system will start carlifeserver
        }
    }
    // add end
    CarlifeLog::d("CarlifeVideoPlayer::disconnect, mReceiveThread exit");

    CarlifeLog::d("CarlifeVideoPlayer::VideoPlayer::disconnect");
    if (mCodec != NULL) {
        mCodec->stop();
        mCodec->release();
        mCodec.clear();
        mCodec = NULL;
    }
    if (mSurfaceTextureClient != NULL) {
        mSurfaceTextureClient.clear();
        mSurfaceTextureClient = NULL;
    }

    if (mListener != NULL) {
        mListener.clear();
        mListener = NULL;
    }
    mCodecMutex.unlock();
    mInstance.clear();
    mInstance = NULL;
    mSpsPpsLen = 0;
    CarlifeLog::d("CarlifeVideoPlayer::VideoPlayer::disconnect end");
    return 0;
}

status_t VideoPlayer::detectUsbDisconnect() {
#if 0
    CarlifeLog::d("CarlifeVideoPlayer::detectUsbDisconnect %d %d", mVideoTimeoutTick, mIsReleaseThreadPause);
    if (mVideoTimeoutTick > 0 || mIsReleaseThreadPause == PAUSE) {
        struct timespec ts;
        clock_gettime(CLOCK_REALTIME, &ts);
        ts.tv_sec += 2;
        int result = sem_timedwait(&mHeartBeat, &ts);
        CarlifeLog::d("CarlifeVideoPlayer::detectUsbDisconnect %d %d %d",
              result, mVideoTimeoutTick, mIsReleaseThreadPause);
        if (result == -1 && (mVideoTimeoutTick > 0 || mIsReleaseThreadPause == PAUSE)) {
            notify(VIDEO_DATA_RECEIVE_TIMEOUT, 0, 0, 0, NULL);
        }
    }
#endif
    return 0;
}

uint32_t VideoPlayer::getWidth() {
    return mWidth;
}

uint32_t VideoPlayer::getHeight() {
    return mHeight;
}

uint32_t VideoPlayer::getFrameRate() {
    return mFrameRate;
}

void VideoPlayer::setWidth(uint32_t width) {
    CarlifeLog::d("CarlifeVideoPlayer::VideoPlayer::setWidth(%d)", width);
    mWidth = width;
}

void VideoPlayer::setHeight(uint32_t height) {
    CarlifeLog::d("CarlifeVideoPlayer::VideoPlayer::setHeight(%d)", height);
    mHeight = height;
}

void VideoPlayer::setFrameRate(uint32_t framerate) {
    CarlifeLog::d("CarlifeVideoPlayer::VideoPlayer::setFrameRate(%d)", framerate);
    mFrameRate = framerate;
}

status_t VideoPlayer::reqVideoEncoderFrameRateChange(uint32_t frameRate) {
    CarlifeLog::d("CarlifeVideoPlayer::Try to change framerate %d.", frameRate);
    S_VIDEO_ENCODER_FRAME_RATE_CHANGE framerateChange;
    framerateChange.frameRate = frameRate;
    int ret = CCarLifeLib::getInstance()->cmdVideoEncoderFrameRateChange(&framerateChange);
    if (ret != 0) {
        CarlifeLog::d("CarlifeVideoPlayer::Failed to change video framerate %d", ret);
    }

    return ret;
}

void VideoPlayer::reqVideoEncoderStart() {
    Mutex::Autolock lock(mVideoCmdMutex);
    if (mVideoCmd == VIDEO_CMD_IDLE) {
        int ret = CCarLifeLib::getInstance()->cmdVideoEncoderStart();
        CarlifeLog::d("CarlifeVideoPlayer::reqVideoEncoderStart mVideoCmd == IDLE ret[%d]", ret);
        if (ret != 0) {
            CarlifeLog::e("CarlifeVideoPlayer::Failed to start video encoder![%d]", ret);
        } else {
            mLastVideoCmd = VIDEO_CMD_SHOW;
        }
    }
    mVideoCmd = VIDEO_CMD_SHOW;
}

void VideoPlayer::videoEncoderInitDoneCb(S_VIDEO_ENCODER_INIT_DONE *param) {
    CarlifeLog::d("CarlifeVideoPlayer::[CCarLifeLibCB]videoEncoderInitDoneCb start!, width %d height %d framerate %d",
          param->width, param->height, param->frameRate);
    sem_post(&VideoPlayer::mEncoderInitDone);
    VideoPlayer::getInstance()->setWidth(param->width);
    VideoPlayer::getInstance()->setHeight(param->height);
    VideoPlayer::getInstance()->notify(DISPALY, param->width,
                                       param->height, param->frameRate, NULL);
    CarlifeLog::d("CarlifeVideoPlayer::[CCarLifeLibCB]videoEncoderInitDoneCb end!");
}

// static
void* VideoPlayer::videoReceiveThreadWrapper(void *arg) {
    CarlifeLog::d("CarlifeVideoPlayer::videoReceiveThreadWrapper, arg:%p", arg);
    VideoPlayer *videoplayer = static_cast<VideoPlayer *>(arg);
    videoplayer->videoReceiveThread();
    return NULL;
}

void VideoPlayer::videoReceiveThread() {
    CarlifeLog::d("CarlifeVideoPlayer::entered VideoPlayer::videoReceiveThread");
    isVideoReceiveThreadStarted = true;
    CCarLifeLib::getInstance()->videoRegisterDataReceive(videoDataReceive);
    CCarLifeLib::getInstance()->cmdRegisterVideoEncoderInitDone(videoEncoderInitDoneCb);
    CCarLifeLib::getInstance()->videoRegisterHeartBeat(videoHeartBeat);

    while (1) {  // socket disconnet exit
        // add for bug fix 14857
        if (mConnectState == DISCONNECTED) {
            CarlifeLog::d("CarlifeVideoPlayer::video channel receive thread exit! mConnectState == DISCONNECTED");
            sem_post(&mVideoReceiveThreadExitEvent);
            break;
        }
        // add end

        if (-1 == CCarLifeLib::getInstance()->videoReceiveOperation()) {
            CarlifeLog::d("CarlifeVideoPlayer::video channel receive thread exit!");
            sem_post(&mVideoReceiveThreadExitEvent);
            break;
        }
    }
    CarlifeLog::w("CarlifeVideoPlayer::videoDataReceiveThread exit!!!");
}

void VideoPlayer::videoDataReceive(u8 *data, u32 len) {
    getInstance()->videoDataReceiveFunc(data, len);
}

void VideoPlayer::videoDataReceiveFunc(u8 *data, u32 len) {
    // CarlifeLog::d("CarlifeVideoPlayer::videoDataReceiveFunc start, len:%d", len);
    if (5 == (data[4] & 31)) {
        CarlifeLog::d("CarlifeVideoPlayer::videoDataReceiveFunc, video frame is I frame");
    }

    checkAndSaveSPSPPS(data, len);

    mCodecMutex.lock();
    if (mCodec != NULL) {
        Vector< sp<MediaCodecBuffer> > buffers;
        mCodec->getInputBuffers(&buffers);

        size_t bufferIndex = 0;
        // CarlifeLog::d("CarlifeVideoPlayer::videoDataReceiveFunc dequeueInputBuffer");
        status_t err = mCodec->dequeueInputBuffer(&bufferIndex, CODEC_INPUT_TIMEOUT);

        if (err != OK) {
            CarlifeLog::e("CarlifeVideoPlayer::videoDataReceiveFunc, dequeueInputBuffer error:%d %s",
                  err, strerror(err));
            mCodecMutex.unlock();
            return;
        }

        memcpy(buffers.itemAt(bufferIndex)->data(),
                data,
                len);
        // CarlifeLog::d("CarlifeVideoPlayer::videoDataReceiveFunc queueInputBuffer");
        int64_t presentationTimeUs = getCurrentTimeStamp() * 1000;
        int ret = mCodec->queueInputBuffer(bufferIndex, 0, len, presentationTimeUs, 0);
        if (ret != OK) {
            CarlifeLog::e("CarlifeVideoPlayer::videoDataReceiveFunc, queueInputBuffer error:%d %s", ret, strerror(ret));
        }
    } else {
        CarlifeLog::d("CarlifeVideoPlayer::videoDataReceiveFunc mCodec NULL");
    }
    mCodecMutex.unlock();
    if (!mIsVideoHide) {
        lastVideoDataTimeStamp = getCurrentTimeStamp();
    } else {
        sem_post(&mHeartBeat);
    }
    // CarlifeLog::d("CarlifeVideoPlayer::videoDataReceiveFunc exit");
#if VIDEO_DATA_DEBUG
    if (videoDumpFile == NULL) {
         videoDumpFile = fopen("/sdcard/video_dump.h264", "wb");
    }

     if (videoDumpFile != NULL) {
        CarlifeLog::d("CarlifeVideoPlayer::videoDataReceiveFunc, write h264 stream to file");
         fwrite(data, 1, len, videoDumpFile);
    }
#endif
}

/* static
 */
void VideoPlayer::videoHeartBeat() {
    CarlifeLog::d("CarlifeVideoPlayer::Video heart beat");
    if (mIsVideoHide) {
        sem_post(&mHeartBeat);
    } else {
        lastVideoDataTimeStamp = getCurrentTimeStamp();
    }
}

void* VideoPlayer::mediaCodecReleaseThreadWrapper(void *arg) {
    CarlifeLog::d("CarlifeVideoPlayer::media codec release thread");
    VideoPlayer *videoplayer = static_cast<VideoPlayer *>(arg);
    videoplayer->mediaCodecReleaseFunc();

    return NULL;
}

void* VideoPlayer::videoCmdSendThread(void *arg) {
    pthread_detach(pthread_self());
    CarlifeLog::d("CarlifeVideoPlayer::videoCmdSendThread");
    while (mIsVideoCmdRun) {
        {
            Mutex::Autolock lock(mVideoCmdMutex);
            if (mLastVideoCmd != mVideoCmd) {
                // send cmd.
                VideoPlayer *videoplayer = static_cast<VideoPlayer *>(arg);
                if (videoplayer != NULL) {
                    videoplayer->sendVideoCmd(mVideoCmd);
                }
            } else {
                // ignore cmd.
            }
            mLastVideoCmd = mVideoCmd;
        }
        usleep(VIDEO_CMD_INTERVAL);
    }
    return NULL;
}

void VideoPlayer::startVideoCmdThread() {
    CarlifeLog::d("CarlifeVideoPlayer::startVideoCmdThread");
    mIsVideoCmdRun = true;
    pthread_create(&mVideoCmdThread, NULL, videoCmdSendThread, this);
}

void VideoPlayer::stopVideoCmdThread() {
    CarlifeLog::d("CarlifeVideoPlayer::stopVideoCmdThread");
    mIsVideoCmdRun = false;
}

void VideoPlayer::sendVideoCmd(E_VIDEOCMD cmd) {
    CarlifeLog::d("CarlifeVideoPlayer::sendVideoCmd cmd [%d]", cmd);
    if (cmd == VIDEO_CMD_SHOW) {
        int ret = CCarLifeLib::getInstance()->cmdVideoEncoderStart();
        if (ret != 0) {
            CarlifeLog::e("CarlifeVideoPlayer::sendVideoCmd Failed to start video encoder![%d]", ret);
        }
    } else if (cmd == VIDEO_CMD_HIDE) {
        int ret = CCarLifeLib::getInstance()->cmdVideoEncoderPause();
        if (ret != 0) {
            CarlifeLog::d("CarlifeVideoPlayer::sendVideoCmd Failed to pause video encoder %d", ret);
        }
    } else {
        // error cmd.
    }
}

void VideoPlayer::mediaCodecReleaseFunc() {
    lastVideoDataTimeStamp = getCurrentTimeStamp();
    while ((mConnectState != DISCONNECTED) && (mIsReleaseThreadPause != PAUSE)) {
        // CarlifeLog::d("CarlifeVideoPlayer::mediaCodecReleaseFunc, wait");
        int result = 0;
        int64 currentTimeStamp = getCurrentTimeStamp();

        if ((currentTimeStamp - lastVideoDataTimeStamp) > VIDEO_DATA_TIMEOUT_INTERVAL) {
            notify(VIDEO_DATA_RECEIVE_TIMEOUT, 0, 0, 0, NULL);
            CarlifeLog::d("CarlifeVideoPlayer::mediaCodecReleaseFunc VIDEO_DATA_RECEIVE_TIMEOUT:%lld,%lld",
                  currentTimeStamp,
                  lastVideoDataTimeStamp);
            break;
        }

        if (mCodec != NULL) {
            size_t bufferIndex = 0;
            size_t offset;
            size_t size;
            int64_t timeUs;
            uint32_t flags;
            Vector< sp<MediaCodecBuffer> > buffers;
            int ret = mCodec->getOutputBuffers(&buffers);
            if (ret != OK) {
                CarlifeLog::d("CarlifeVideoPlayer::mediaCodecReleaseFunc, getOutputBuffers error:%d %s",
                      ret, strerror(ret));
            }

            ret = mCodec->dequeueOutputBuffer(&bufferIndex, &offset,
                                              &size, &timeUs, &flags, CODEC_OUTPUT_TIMEOUT);
            if (ret != OK) {
                if (ret == -11) {
                    // already known error do not output log
                } else {
                    CarlifeLog::e("CarlifeVideoPlayer::mediaCodecReleaseFunc, dequeueOutputBuffer error:%d "
                            "%s",
                            ret, strerror(ret));
                }

                continue;
            }

            ret = mCodec->renderOutputBufferAndRelease(bufferIndex);
            if (ret != OK) {
                CarlifeLog::e("CarlifeVideoPlayer::mediaCodecReleaseFunc, renderOutputBufferAndRelease error:%d %s",
                      ret, strerror(ret));
            }

            if (++mOutputCount == VIDEO_DATA_CACHED_FRAME_COUNT) {
                notify(VIDEO_DATA_CACHED, 0, 0, 0, NULL);
            }
        }
    }

    CarlifeLog::w("CarlifeVideoPlayer::media codec release func exit, thread exit !!!");
}

void VideoPlayer::notify(int what, int ext1, int ext2, int ext3, void *msg) {
    switch (what) {
        case DISPALY:
            CarlifeLog::d("CarlifeVideoPlayer::mClient call onMdDisplay");
            if (mListener != NULL) {
                mListener->onMdDisplay(ext1, ext2, ext3);
            }
            break;
        case VIDEO_DATA_RECEIVE_TIMEOUT:
            CarlifeLog::d("CarlifeVideoPlayer::mClient call onVideoDataReceiveTimeout");
            if (mListener != NULL) {
                mListener->onVideoDataReceiveTimeout();
            }
            break;
        case VIDEO_DATA_CACHED:
            CarlifeLog::d("CarlifeVideoPlayer::mClient call onVideoDataCached");
            if (mListener != NULL) {
                mListener->onVideoDataCached();
            }
            break;
        default:
            CarlifeLog::w("CarlifeVideoPlayer::Unkown Message");
            break;
    }
}

int VideoPlayer::h264Split(const u8 *buf, int buf_size) {
    u32 state = -1;
    int has_sps    = 0;
    int has_pps    = 0;
    const u8 *ptr = buf, *end = buf + buf_size;
    int nalu_type;

    while (ptr < end) {
        ptr = findStartCode(ptr, end, &state);
        if ((state & 0xFFFFFF00) != 0x100)
            break;
        nalu_type = state & 0x1F;
        if (nalu_type == H264_NAL_SPS) {
            has_sps = 1;
        } else if (nalu_type == H264_NAL_PPS) {
            has_pps = 1;
        /* else if (nalu_type == 0x01 ||
         *     nalu_type == 0x02 ||
         *     nalu_type == 0x05) {
         */
        } else if ((nalu_type != H264_NAL_SEI || has_pps) &&
                   nalu_type != H264_NAL_AUD &&
                   nalu_type != H264_NAL_SPS_EXT &&
                   nalu_type != 0x0f) {
            if (has_sps) {
                while (ptr - 4 > buf && ptr[-5] == 0)
                    ptr--;
                return ptr - 4 - buf;
            }
        }
    }
    return 0;
}

const u8* VideoPlayer::findStartCode(const u8* p, const u8* end, u32* state)    {
    int i;

     if (p >= end)
         return end;

     for (i = 0; i < 3; i++) {
         u32 tmp = *state << 8;
         *state = tmp + *(p++);
         if (tmp == 0x100 || p == end)
             return p;
     }

     while (p < end) {
         if (p[-1] > 1) {
             p += 3;
         } else if (p[-2]) {
             p += 2;
         } else if (p[-3]|(p[-1]-1)) {
             p++;
         } else {
             p++;
             break;
         }
     }

     p = FFMIN(p, end) - 4;
     *state = AV_RB32(p);

     return p + 4;
}

void VideoPlayer::checkAndSaveSPSPPS(const u8 *data, u32 size) {
    int len = 0;

    len = h264Split(data, size);

    if (len > 0) {
        memcpy(SPSPPS, data, len);
        mSpsPpsLen = len;
        CarlifeLog::d("CarlifeVideoPlayer::checkAndSaveSPSPPS, video frame is first frame");
    }

    // CarlifeLog::d("CarlifeVideoPlayer::checkAndSaveSPSPPS end, mSpsPpsLen:%d", mSpsPpsLen);
}
