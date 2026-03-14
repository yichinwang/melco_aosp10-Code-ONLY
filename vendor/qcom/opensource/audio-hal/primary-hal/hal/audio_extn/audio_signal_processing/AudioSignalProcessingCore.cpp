/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "audio_AudioSignalProcessingCore"
#define LOG_NDEBUG 0

#include <log/log.h>

//#define VERY_VERY_VERBOSE_LOGGING
#ifdef VERY_VERY_VERBOSE_LOGGING
#define ALOGVV ALOGV
#else
#define ALOGVV(a...) ((void)0)
#endif

#include "AudioSignalProcessingCore.h"

#include <sys/socket.h>
#include <netinet/in.h>

#include <list>
#include <fstream>

#include <sys/time.h>
#include <sys/resource.h>
#include <cutils/properties.h>

//#define DISABLE_AUDIO_SIGNAL_PROCESSING

// multiplies the ring buffer size for ECall Usb:
// {buffer size} = {multiplier} * mECallUsbReadWriteSize
const uint8_t AudioSignalProcessingCore::ECALL_USB_BUFFER_SIZE_MULTIPLIER = 8;

using namespace std::chrono_literals;

#ifndef TARGET_BUILD_VARIANT_USER

AudioSignalProcessingCore::AudioSignalProcessingCore()
        : mRun(false), mProcessThread(), mRxThread(), mTxThread() {
    ALOGVV("%s", __func__);
}

void AudioSignalProcessingCore::threadRx() {
    int error = 0;
    int bytes = 0;
    char buffer[RX_SOCKET_BUFFER_SIZE] = {0};
    sockaddr_in clientaddr{};
    socklen_t clintaddrlen = 0;


    while (!mShared.exitThreadRx) {
        if (!mShared.isConnected) {
            error = listen(mShared.serverSocket, 1);
            if (error != 0) {
                ALOGE("%s ERROR: listen for connection, error %d", __func__, error);
                mShared.exitThreadRx = true;
            }
            if (!mShared.exitThreadRx) {
                ALOGVV("%s: wait client connection", __func__);
                clintaddrlen = sizeof(clientaddr);
                mShared.socket = accept(
                        mShared.serverSocket, (struct sockaddr *) &clientaddr, &clintaddrlen);
                if (mShared.socket < 0) {
                    ALOGE_IF(!mShared.exitProcessThread, "%s: client connection error", __func__);
                }

                if (mShared.socket == ERROR) {
                    mShared.exitThreadRx = true;
                } else {
                    mShared.isConnected = true;
                }
            }
        }

        if (mShared.isConnected) {
            bytes = static_cast<int>(recv(mShared.socket, (char *) buffer, RX_SOCKET_BUFFER_SIZE,
                                          0));

            if (bytes <= 0) {
                mShared.isConnected = false;
            } else {
                mShared.bufferRx->insert(buffer, bytes);
            }
        }
    }
    ALOGVV("%s: exit", __func__);
}

void AudioSignalProcessingCore::threadTx() {
    int error = 0;
    ssize_t bytes = 0;
    char buffer[TX_SOCKET_BUFFER_SIZE] = {0};
    int bytesRingBufferExtracted = 0;

    while (!mShared.exitThreadTx) {
        error = sem_wait(&mShared.semaphore);
        if (error != 0) {
            mShared.exitThreadTx = true;
        } else {
            if (!mShared.exitThreadTx) {
                if (mShared.isConnected) {
                    bytesRingBufferExtracted =
                            mShared.bufferTx->extract(buffer, TX_SOCKET_BUFFER_SIZE);

                    if (bytesRingBufferExtracted > 0) {
                        bytes = send(mShared.socket, buffer, bytesRingBufferExtracted, 0);

                        if (bytes == ERROR) {
                            ALOGE("%s: send returned ERROR", __func__);
                            mShared.exitThreadTx = true;
                        }
                    }
                }
            }
        }
    }
    ALOGVV("%s: exit", __func__);
}

void AudioSignalProcessingCore::initDbgSocket() {
    int socketOption = 0;
    sockaddr_in addr{};
    ALOGVV("%s", __func__);

    mShared.exitThreadRx = false;
    mShared.exitThreadTx = false;

    mShared.bufferRx = new RingBuffer(RX_RING_BUFFER_SIZE);
    mShared.bufferTx = new RingBuffer(TX_RING_BUFFER_SIZE);

    addr.sin_family = AF_INET;
    addr.sin_addr.s_addr = INADDR_ANY;
    addr.sin_port = htons(PORT);

    mShared.serverSocket = socket(AF_INET, SOCK_STREAM, 0);

    if (mShared.serverSocket < 0) {
        ALOGE("%s: Error to create server socket", __func__);
    }

    socketOption = 1;
    setsockopt(mShared.serverSocket, SOL_SOCKET, SO_REUSEADDR, &socketOption,
               (socklen_t) sizeof(int));
    bind(mShared.serverSocket, (struct sockaddr *) &addr, sizeof(addr));
}

void AudioSignalProcessingCore::startDbgThread() {
    ALOGVV("%s", __func__);
    sem_init(&mShared.semaphore, 0, 0);

    mRxThread = std::thread(std::bind(&AudioSignalProcessingCore::threadRx, this));
    mTxThread = std::thread(std::bind(&AudioSignalProcessingCore::threadTx, this));

    ALOGVV("%s: DbgThread has successfully started", __func__);
}

void AudioSignalProcessingCore::cleanupDbgThread() {
    ALOGVV("%s", __func__);

    if (mShared.isConnected) {
        shutdown(mShared.socket, 2);
        close(mShared.socket);
    }

    shutdown(mShared.serverSocket, 2);
    close(mShared.serverSocket);

    mShared.exitThreadRx = true;
    mShared.exitThreadTx = true;

    sem_post(&mShared.semaphore);

    if (mRxThread.joinable()) {
        mRxThread.join();
    }

    if (mTxThread.joinable()) {
        mTxThread.join();
    }

    sem_destroy(&mShared.semaphore);

    delete mShared.bufferRx;
    delete mShared.bufferTx;

    ALOGV("%s: DbgThread has successfully stopped", __func__);
}

void AudioSignalProcessingCore::dbgSwitchOn() {
    ALOGVV("%s", __func__);
    if (!mRun) {
        ALOGW("%s: %s isn't running ", __func__, LOG_TAG);
        return;
    }
    if (mShared.dbgAllow) {
        return;
    }

    initDbgSocket();
    startDbgThread();
    mShared.dbgAllow = 1;
}

void AudioSignalProcessingCore::dbgSwitchOff() {
    ALOGVV("%s", __func__);
    if (!mRun || !mShared.dbgAllow) {
        ALOGW("%s->exit: %d, %d", __func__, mRun, mShared.dbgAllow);
        return;
    }
    cleanupDbgThread();
    mShared.dbgAllow = 0;
    ALOGVV("%s->exit: %d, %d", __func__, mRun, mShared.dbgAllow);
}

#else
AudioSignalProcessingCore::AudioSignalProcessingCore()
            : mRun(false), mProcessThread() {
        ALOGVV("%s", __func__);
    }
#endif


void AudioSignalProcessingCore::processThread() {
    int error = 0;
    int inAvailable = 0;
    int outAvailable = 0;
    char inBuffer[RX_SOCKET_BUFFER_SIZE] = {0};
    char outBuffer[TX_SOCKET_BUFFER_SIZE] = {0};
    tsseTuneIO *ptrTsseTuneIO = nullptr;
    char zerosBuff[1][MAX_FRAME_COUNT] = {0};


#ifndef TARGET_BUILD_VARIANT_USER
    tsseTuneIO tuneIoBuffer{};
    ptrTsseTuneIO = &tuneIoBuffer;
#endif
    ALOGVV("%s", __func__);

    setPriority(ANDROID_PRIORITY_URGENT_AUDIO);

    pthread_setname_np(pthread_self(), "signal-proc");

    bool isRecvActive = ((USECASE_MIC_ONLY != mUsecaseMode) &&
                            (USECASE_ALEXA_VR != mUsecaseMode));
    int ret = 0;

    while (!mShared.exitProcessThread) {
#ifndef TARGET_BUILD_VARIANT_USER
        if (mShared.isConnected) {
            ALOGVV("%s: Tune IO connected", __func__);
            inAvailable =
                    mShared.bufferRx->extract(inBuffer, RX_SOCKET_BUFFER_SIZE);
            if (inAvailable < 0) {
                mShared.exitProcessThread = true;
            } else if (0 <= inAvailable) {
                tuneIoBuffer.InBuffer = inBuffer;
                tuneIoBuffer.InBufferSize = RX_SOCKET_BUFFER_SIZE;
                tuneIoBuffer.InBufferUsedSize = (unsigned int) inAvailable;

                tuneIoBuffer.OutBuffer = outBuffer;
                tuneIoBuffer.OutBufferSize = TX_SOCKET_BUFFER_SIZE;
                tuneIoBuffer.OutBufferUsedSize = 0;
            }
        }
#endif

        if (mEnable) {
            ALOGVV("%s: Read from Mic In stream", __func__);
            if (USECASE_ALEXA_VR != mUsecaseMode) {
                ret = mStream[MIC_IN]->read(mAudioIO.MicInBuffers, mAudioIO.RefInBuffers, mFrameSize);
            } else {
                ret = mStream[MIC_IN]->readAllRefChannels(mAudioIO.MicInBuffers, mAudioIO.RefInBuffers, mFrameSize);
            }
            if (isRecvActive) {
                if (!ret) {
                    ALOGVV("%s: Read from Rvc In stream", __func__);
                    ret = mStream[RCV_IN]->read(mAudioIO.RcvInBuffers, mFrameSize);
                }
            }

            ALOGVV("%s: Proccess audio with SSE lib", __func__);
            if (!ret && !mShared.exitProcessThread && mSse.audioSSEProcess(mAudioIO, ptrTsseTuneIO) ==
                                              SSE_ERR_OK) {//for case when stopped during wait for data

                ALOGVV("%s: Write to Mic Out stream", __func__);
                mStream[MIC_OUT]->write(mAudioIO.MicProcBuffers, mFrameSize);

                if (isRecvActive) {
                    ALOGVV("%s: Write to Rvc Out stream", __func__);
                    mStream[RCV_OUT]->write(mAudioIO.RcvProcBuffers, mFrameSize);
                }

                ALOGVV("%s: Processsing successfully", __func__);

#ifndef TARGET_BUILD_VARIANT_USER
                outAvailable = tuneIoBuffer.OutBufferUsedSize;
#endif
            } else {
                ALOGE("%s: Processing error", __func__);
                if (!mShared.exitProcessThread) {
                    ALOGVV("%s: Write zeros to Mic Out stream", __func__);
                    mStream[MIC_OUT]->write(zerosBuff, mFrameSize);
                    if (isRecvActive) {
                        ALOGVV("%s Write zeros to Rcv Out stream", __func__);
                        mStream[RCV_OUT]->write(zerosBuff, mFrameSize);
                    }
                } else {
                    ALOGE("%s: Error: ASP is stopped", __func__);
                }
            }

        } else {
            ALOGVV("%s: Read from Mic In stream", __func__);
            mStream[MIC_IN]->read(mAudioIO.MicInBuffers, mFrameSize);
            if (isRecvActive) {
                ALOGVV("%s: Read from Rvc In stream", __func__);
                mStream[RCV_IN]->read(mAudioIO.RcvInBuffers, mFrameSize);
            }

            copyMicInToMicOut(mFrameSize);

            ALOGVV("%s: Write to Mic Out stream", __func__);
            mStream[MIC_OUT]->write(mAudioIO.MicProcBuffers, mFrameSize);
            if (isRecvActive) {
                ALOGVV("%s: Write to Rvc Out stream", __func__);
                mStream[RCV_OUT]->write(mAudioIO.RcvInBuffers, mFrameSize);
            }
        }

#ifndef TARGET_BUILD_VARIANT_USER
        if (mShared.isConnected) {
            if (outAvailable > 0) {
                mShared.bufferTx->insert(outBuffer, outAvailable);

                error = sem_post(&mShared.semaphore);

                if (error != 0) {
                    mShared.exitProcessThread = true;
                }
            }
        }
#endif
    }
}


void AudioSignalProcessingCore::setPriority(int32_t priority) const {
    struct sched_param rt_params{};
    rt_params.sched_priority = 1;
    if (sched_setscheduler(gettid(), SCHED_FIFO, &rt_params)) {
        ALOGE("%s unable to set SCHED_FIFO for pid %d, tid %d, error %s",
              __func__, getpid(), gettid(), strerror(errno));
    } else {
        ALOGVV("%s granted RT priority for tid %d", __func__, gettid());
    }

    setpriority(PRIO_PROCESS, 0, priority);//TODO uncomment
}

void AudioSignalProcessingCore::setMicMute(int muteActive) {
    int error = 0;
    unsigned int uSize = 0;
    ALOGVV("%s: %d", __func__, muteActive);

    if (!mRun) {
        ALOGW("%s: %s isn't running ", __func__, LOG_TAG);
        return;
    }

    uSize = sizeof(muteActive);
    error = mSse.audioSSESetData(sse_SndMuteActive, 0, &uSize, &muteActive);
    if (error != SSE_ERR_OK) {
        ALOGE("%s: error %d", __func__, error);
    }
}

void AudioSignalProcessingCore::setMicMuteOn() {
    ALOGI(__func__);
    setMicMute(MUTE_ON);
}

void AudioSignalProcessingCore::setMicMuteOff() {
    ALOGI(__func__);
    setMicMute(MUTE_OFF);
}

int AudioSignalProcessingCore::getMicMute() {
    int muteState = 0;
    int error = 0;
    unsigned int uSize = 0;

    if (!mRun) {
        ALOGW("%s: %s isn't running ", __func__, LOG_TAG);
        return -1;
    }

    uSize = sizeof(muteState);
    error = mSse.audioSSEGetData(sse_SndMuteActive, 0, &uSize, &muteState);
    if (error != SSE_ERR_OK) {
        ALOGE("%s: error %d", __func__, error);
    }

    ALOGI("%s return muteState %d", __func__, muteState);
    return muteState;
}

int AudioSignalProcessingCore::getMicGain(int *gain) {
    int micGain = 0;
    int error = 0;
    unsigned int uSize = 0;
    int retGain = 0;

    if (!mRun) {
        ALOGW("%s: %s isn't running ", __func__, LOG_TAG);
        return -1;
    }
    if (gain == nullptr) {
        ALOGW("%s: gain shouldn`t == nullptr", __func__);
        return -1;
    }

    uSize = sizeof(micGain);
    error = mSse.audioSSEGetData(sse_SndAgcFixedPostGainDelta, 0, &uSize, &micGain);
    if (error != SSE_ERR_OK) {
        ALOGE("%s: error %d", __func__, error);
    }
    *gain = micGain / 100;

    ALOGI("%s return retGain %d", __func__, retGain);
    return 0;
}

int AudioSignalProcessingCore::setMicGain(int micGain) {
    int error = 0;
    unsigned int uSize = 0;
    int rGain = 0;
    ALOGI("%s: micGain %d", __func__, micGain);

    if (!mRun) {
        ALOGW("%s: %s isn't running ", __func__, LOG_TAG);
        return -1;
    }

    rGain = micGain * 100;

    uSize = sizeof(rGain);
    error = mSse.audioSSESetData(sse_SndAgcFixedPostGainDelta, 0, &uSize, &rGain);
    if (error != SSE_ERR_OK) {
        ALOGE("%s: error %d", __func__, error);
    }
    return 0;
}

void AudioSignalProcessingCore::readScdFolderFromProperty() {
    if (!mIsScdFolderSet) {
        char folderBuf[SCD_FOLDER_PROPERTY_VALUE_MAX];
        property_get(SCD_FOLDER_PROPERTY_KEY, folderBuf, mFolder.c_str());
        ALOGD("%s: Get scd parameter folder '%s' from property", __func__, folderBuf);
        mFolder = std::string(folderBuf);
        mIsScdFolderSet = true;
    }
}

bool AudioSignalProcessingCore::init(unsigned int card) {
    ALOGV("%s", __func__);

#ifndef TARGET_BUILD_VARIANT_USER
    mShared.exitThreadRx = false;
    mShared.exitThreadTx = false;

    mShared.isConnected = false;
    mShared.dbgAllow = 0;

    mShared.bufferRx = nullptr;
    mShared.bufferTx = nullptr;
#endif
    mShared.exitProcessThread = false;
    mMicInBuffer = nullptr;
    mMicOutBuffer = nullptr;
    mRecvInBuffer = nullptr;
    mRecvOutBuffer = nullptr;
    mECallInputBuffer = nullptr;

    mReceivedRecvIn = false;
    mReceivedRecvInInvalid = false;
    mIsRecvProcessed = false;

    if (0 == cachedScd[mID].size()) {
        ALOGW("%s: no such %s id in scd cache, read from file system", __func__, mID.c_str());
        readScdFolderFromProperty();
        if (!readScdDataFromFileId(mID, cachedScd[mID])) {
            return false;
        }
    }
    mSse.audioSSEInit(&mAudioIO, cachedScd[mID]);

    mID.clear();

    mFrameSize = getFrameSize();
    uint samplingRateHz = getRateById(mSamplingRate);
    mPeriodTimeMs = mFrameSize * 1000 / samplingRateHz;
    ALOGI("%s mPeriodTimeMs is %u", __func__, mPeriodTimeMs);
    ALOGI("%s mFrameSize %d", __func__, mFrameSize);
    switch (mUsecaseMode) {
        case USECASE_BLUETOOTH:
            mStream[MIC_OUT] = new AudioPcmStream(card,1,1,mFrameSize,samplingRateHz,AudioPcmStream::OUT);
            mStream[RCV_IN]  = new AudioPcmStream(card,9,1,mFrameSize,samplingRateHz,AudioPcmStream::IN);
            mStream[RCV_OUT] = new AudioPcmStream(card,9,1,mFrameSize,samplingRateHz,AudioPcmStream::OUT);
            mStream[MIC_IN]  = new AudioPcmStream(card,1,4,mFrameSize,samplingRateHz,AudioPcmStream::IN);

            for (int i = 0; i < FINAL_SOURCE_NUM; i++) {
                if (mStream[i]->start() != 0) {
                    goto init_fail;
                }
            }
            break;

        case USECASE_ECALL_USB: // need to do a new changes
            ALOGI("%s USECASE_ECALL_USB mode start", __func__);//
            mStream[MIC_IN]  = new AudioPcmStream(card,54,4,mFrameSize,samplingRateHz,AudioPcmStream::IN);
            mStream[RCV_OUT] = new AudioPcmStream(card,54,1,mFrameSize,samplingRateHz,AudioPcmStream::OUT);

            mStream[RCV_IN]  = new AudioUSBStream(USB_DEFAULT_CARD_ID,USB_PCM_DEVICE,2,mFrameSize,
                                                    samplingRateHz,AudioUSBStream::IN); // USB Mic
            mStream[MIC_OUT] = new AudioUSBStream(USB_DEFAULT_CARD_ID,USB_PCM_DEVICE,2,mFrameSize,
                                                    samplingRateHz,AudioUSBStream::OUT);// USB Headset

            for (int i = 0; i < FINAL_SOURCE_NUM; i++) {
                if (mStream[i]->start() != 0) {
                    goto init_fail;
                }
            }
            break;

        case USECASE_CARPLAY:
        case USECASE_ALEXA_CALL:
            mStream[MIC_IN] = new AudioHalStream(4);
            mStream[MIC_OUT] = new AudioHalStream(1);
            mStream[RCV_IN] = new AudioHalStream(2);
            mStream[RCV_OUT] = new AudioHalStream(2);

            for (int i = 0; i < FINAL_SOURCE_NUM; i++) {
                if (mStream[i]->start() != 0) {
                    goto init_fail;
                }
            }
            break;

        case USECASE_MIC_ONLY:
        case USECASE_ALEXA_VR:
            mStream[MIC_IN] = new AudioHalStream(4);
            mStream[MIC_OUT] = new AudioHalStream(1);

            if (mStream[MIC_IN]->start() != 0) {
                goto init_fail;
            }
            if (mStream[MIC_OUT]->start() != 0) {
                goto init_fail;
            }
            break;

        case USECASE_ECALL_EAVB:
            mStream[MIC_OUT] = new AudioPcmStream(card,9,1,mFrameSize,samplingRateHz,AudioPcmStream::OUT);
            mStream[RCV_IN]  = new AudioPcmStream(card,54,1,mFrameSize,samplingRateHz,AudioPcmStream::IN);
            mStream[RCV_OUT] = new AudioPcmStream(card,54,1,mFrameSize,samplingRateHz,AudioPcmStream::OUT);
            mStream[MIC_IN]  = new AudioPcmStream(card,9,4,mFrameSize,samplingRateHz,AudioPcmStream::IN);

            for (int i = 0; i < FINAL_SOURCE_NUM; i++) {
                if (mStream[i]->start() != 0) {
                    goto init_fail;
                }
            }
            break;

        default:
            ALOGE("%s undefined usecase!", __func__);
            break;

    }

    mProcessThread = std::thread(&AudioSignalProcessingCore::processThread, this);
    ALOGVV("%s exit", __func__);
    return true;

init_fail:
    destroy();
    ALOGE("%s init failed", __func__);
    return false;
}

void AudioSignalProcessingCore::destroy() {
    ALOGVV("%s", __func__);

    mShared.exitProcessThread = true;
#ifndef TARGET_BUILD_VARIANT_USER
    if (mShared.dbgAllow) {
        dbgSwitchOff();
    }
#endif
    for (int i = 0; i < FINAL_SOURCE_NUM; i++) {
        if (mStream[i] != nullptr) {
            mStream[i]->stop();
            ALOGVV("%s stopped", __func__);
        }
    }

    ALOGVV("%s check stream", __func__);
    if (mProcessThread.joinable()) {
        mProcessThread.join();
    }
    ALOGVV("%s joined", __func__);
    for (int i = 0; i < FINAL_SOURCE_NUM; i++) {
        if ( mStream[i] != nullptr ) {
            delete mStream[i];
            mStream[i] = nullptr;
        }
    }

    cleanup();
}

bool AudioSignalProcessingCore::readScdDataFromFileId(const std::string &id,
                                                      std::vector <uint8_t> &configData) {
    bool isConfigLoad = false;
    ALOGVV("%s: %s", __func__, id.c_str());
    if (id.empty()) {
        ALOGE("%s: invalid ID file", __func__);
        return isConfigLoad;
    }

    if (readScdData(mFolder, id, configData)) {
        ALOGD("%s: scd data successfully downloaded from the requested folder %s",
              __func__, mFolder.c_str());
        isConfigLoad = true;
    } else if (readScdData(mDefaultFolder, id, configData)) {
        // if the requested scd file is not present AudioSignalProcessing should use default folder
        ALOGD("%s: Failed to download scd data from the requested folder, \
              downloaded from the default one", __func__);
        isConfigLoad = true;
    } else {
        ALOGE("%s: could not read scd data neither from the requested folder \
                nor from the default one", __func__);
    }
    return isConfigLoad;
}

bool AudioSignalProcessingCore::readScdData(const std::string &folder,
                                            const std::string &id,
                                            std::vector <uint8_t> &configData) {
    bool isConfigLoad = false;
    std::string fullFilePath(pathToScdFiles + folder + '/' + id);
    std::ifstream scdFile(fullFilePath, std::ios::binary | std::ios::ate);
    if (scdFile.is_open()) {
        std::ifstream::pos_type pos = scdFile.tellg();
        configData.resize(pos);
        scdFile.seekg(0, std::ios::beg);
        configData.assign(std::istreambuf_iterator<char>(scdFile),
                          std::istreambuf_iterator<char>());
        scdFile.close();
        isConfigLoad = true;
        ALOGVV("%s: configData bytes loaded", __func__);
    } else {
        ALOGW("%s: could not read file %s", __func__, fullFilePath.c_str());
    }
    return isConfigLoad;
}

bool AudioSignalProcessingCore::start(unsigned int card) {
    ALOGI("%s", __func__);
    if (mRun) {
        ALOGW("%s: %s is already started", __func__, LOG_TAG);
        return false;
    }

    setPriority(ANDROID_PRIORITY_URGENT_AUDIO);
    mRun = true;
    if (init(card)) {
#ifndef TARGET_BUILD_VARIANT_USER
        dbgSwitchOn();
#endif
    } else {
        mRun = false;
        ALOGE("%s: Failed to init hardware for AudioSignalProcessing", __func__);
    }
    setPriority(ANDROID_PRIORITY_NORMAL);
    return mRun;
}

void AudioSignalProcessingCore::stop() {
    ALOGI("%s", __func__);
    if (!mRun) {
        ALOGW("%s: %s is already stopped", __func__, LOG_TAG);
        return;
    }

    destroy();

    mRun = false;
}

void AudioSignalProcessingCore::enable() {
    ALOGI("%s", __func__);
    mEnable = true;
}

void AudioSignalProcessingCore::disable() {
    ALOGI("%s", __func__);
    mEnable = false;
}

void AudioSignalProcessingCore::setConfigData(const std::string &id) {
    ALOGI("%s: id %s", __func__, id.c_str());
    if (mRun) {
        ALOGW("%s: SP is ON. Cannot set config data", __func__);
        return;
    }
    this->mID = id;
}

uint AudioSignalProcessingCore::getRateById(uint32_t rate) {
    switch (rate) {
        case SAMPLING_8000:
            return 8000u;
        case SAMPLING_48000:
            return 48000u;
        case SAMPLING_32000:
            return 32000u;
        case SAMPLING_24000:
            return 24000u;
        case SAMPLING_16000:
        default:
            return 16000u;
    }
}

void AudioSignalProcessingCore::setMode(eUsecaseMode mode, eSamplingRate rate) {
    mUsecaseMode = mode;
    mSamplingRate = rate;

    ALOGV("%s usecase %d ", __func__, mode);
    switch (mUsecaseMode) {
        case USECASE_BLUETOOTH:
            ALOGV("%s: USECASE_BLUETOOTH", __func__);
            break;
        case USECASE_CARPLAY:
            ALOGV("%s: USECASE_CARPLAY", __func__);
            break;
        case USECASE_MIC_ONLY:
            ALOGV("%s: USECASE_MIC_ONLY", __func__);
            break;
        case USECASE_ECALL_USB:
            ALOGV("%s: USECASE_ECALL_USB", __func__);
            break;
        case USECASE_ECALL_EAVB:
            ALOGV("%s: USECASE_ECALL_EAVB", __func__);
            break;
        case USECASE_ALEXA_VR:
            ALOGV("%s: USECASE_ALEXA_VR", __func__);
            break;
        case USECASE_ALEXA_CALL:
            ALOGV("%s: USECASE_ALEXA_CALL", __func__);
            break;
        default:
            ALOGE("%s: Unknown USECASE", __func__);
            break;
    };

    switch (mSamplingRate) {
        case SAMPLING_8000:
            ALOGV("%s: SAMPLING_8000", __func__);
            break;
        case SAMPLING_16000:
            ALOGV("%s: SAMPLING_16000", __func__);
            break;
        case SAMPLING_24000:
            ALOGV("%s: SAMPLING_24000", __func__);
            break;
        case SAMPLING_32000:
            ALOGV("%s: SAMPLING_32000", __func__);
            break;
        case SAMPLING_48000:
            ALOGV("%s: SAMPLING_48000", __func__);
            break;
        default:
            ALOGE("%s: Unknown SAMPLING", __func__);
            break;
    }
}

AudioSignalProcessingCore::~AudioSignalProcessingCore() {
    ALOGVV("%s", __func__);
    stop();
}

uint AudioSignalProcessingCore::getFrameSize() {
    uint frameSize = 0;
    int error;
    unsigned int uSize;

    uSize = sizeof(frameSize);

    if (!mRun) {
        ALOGW("%s: %s isn't running ", __func__, LOG_TAG);
        return 0;
    }

    error = mSse.audioSSEGetData(sse_FrameShift, 0, &uSize, &frameSize);
    if (error != SSE_ERR_OK) {
        ALOGE("%s: error %d", __func__, error);
    } else {
        ALOGVV("%s: call audioSEEGetProp sse_FrameShift return %d ", __func__, frameSize);
    }

    return frameSize;
}

uint AudioSignalProcessingCore::getSampleRate() {
    uint sampleRate = 0;
    int error;
    unsigned int uSize;

    uSize = sizeof(sampleRate);

    if (!mRun) {
        ALOGW("%s: %s isn't running ", __func__, LOG_TAG);
        return 0;
    }

    error = mSse.audioSSEGetData(sse_SampleRate, 0, &uSize, &sampleRate);
    if (error != SSE_ERR_OK) {
        ALOGE("%s: error %d", __func__, error);
    } else {
        ALOGVV("%s: call audioSEEGetProp sse_SampleRate return %d ", __func__, sampleRate);
    }
    return sampleRate;
}

void AudioSignalProcessingCore::copyInBuffers() const {
    for (uint i = 0, j = 0; i < mFrameSize; ++i) {
        // Copy 2 samples for each channels (left and right)
        mAudioIO.MicInBuffers[0][i] = mMicInBuffer[j++];
        mAudioIO.MicInBuffers[1][i] = mMicInBuffer[j++];
        // Copy REF sample from first channel
        mAudioIO.RefInBuffers[0][i] = mMicInBuffer[j++];
        // Skip REF sample from second channel
        j++;

        // Copy each even sample
        // Nuance lib requires mono sound, but we got stereo
        mAudioIO.RcvInBuffers[0][i] = mRecvInBuffer[i << 1];
    }
}

void AudioSignalProcessingCore::createScdCache() {
    if (property_set(SCD_FOLDER_PROPERTY_KEY, mFolder.c_str()) < 0) {
        ALOGW("%s Can't set scd folder property", __func__);
    }

    for (auto &i : cachedScd) {
        readScdDataFromFileId(i.first, i.second);
    }
}

void AudioSignalProcessingCore::processMicBufferWithRecv(void *inData, void *outData,
                                                         size_t bytes) {
    ALOGVV(__func__);
    if (mShared.exitProcessThread) {
        ALOGVV("%s processing stopped, exit", __func__);
        return;
    }

    if (!mStream[MIC_IN]->isStarted()) {
        mStream[MIC_IN]->start();
    }
    size_t sizeInFrames = BYTES_TO_FRAMES(bytes, 4);
    mStream[MIC_IN]->write(inData, sizeInFrames);
    ALOGVV("%s MIC_IN written %zu", __func__, sizeInFrames);
    // this read with timeout
    mStream[MIC_OUT]->read(outData, sizeInFrames);
    ALOGVV("%s MIC_OUT read", __func__);
}

void AudioSignalProcessingCore::processRecvBuffer(void *inData, void *outData, size_t bytes) {
    ALOGVV(__func__);
    if (mShared.exitProcessThread) {
        ALOGVV("%s processing stopped, exit", __func__);
        return;
    }

    if (!mStream[RCV_OUT]->isStarted()) {
        mStream[RCV_OUT]->start();
    }
    size_t sizeInFrames = BYTES_TO_FRAMES(bytes, 2);
    mStream[RCV_IN]->write(inData, sizeInFrames);
    ALOGVV("%s RCV_IN write %zu", __func__, sizeInFrames);
    // this read with timeout
    mStream[RCV_OUT]->read(outData, sizeInFrames);
    ALOGVV("%s RCV_OUT read", __func__);
}

void AudioSignalProcessingCore::copyMicInToMicOut(size_t frames) {
    // Copy Mic In (only left) to Mic Output
    ALOGVV(__func__);
    if (nullptr != mAudioIO.MicInBuffers && nullptr != mAudioIO.MicProcBuffers) {
        memcpy(mAudioIO.MicProcBuffers[0],mAudioIO.MicInBuffers[0],FRAMES_TO_BYTES(frames,1));
    } else {
        ALOGE("%s try to copy nullptr buffer", __func__);
    }
}

void AudioSignalProcessingCore::setParameterFolder(const std::string &folder) {
    mFolder = folder;
    mIsScdFolderSet = true;
}

void AudioSignalProcessingCore::setMicReadStatus(bool micReadStatus) {
    mMicReadIsActive = micReadStatus;

    if (!mMicReadIsActive) {
        mProcessedRecvCond.notify_one();
        mProcessingCond.notify_one();
    }
}

bool AudioSignalProcessingCore::getMicReadStatus() {
    return mMicReadIsActive;
}

inline void AudioSignalProcessingCore::cleanup() {
    ALOGVV(__func__);
    // processing is not used in eCall prompt cases, do not cleanup SSE lib resources
    mSse.audioSSECleanup(&mAudioIO);

    // trying to release ECall related data
    if (mECallInputBuffer) {
        free(mECallInputBuffer);
        mECallInputBuffer = nullptr;
    }
}
