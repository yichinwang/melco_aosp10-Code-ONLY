/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "AudioSSECommon"
#define LOG_NDEBUG 0

#include <log/log.h>

//#define VERY_VERY_VERBOSE_LOGGING
#ifdef VERY_VERY_VERBOSE_LOGGING
#define ALOGVV ALOGV
#else
#define ALOGVV(a...) ((void)0)
#endif

#include <sse.h>
#include <stdlib.h>
#include <sse_param.h>
#include <string.h>
#include "AudioSSECommon.h"


/**
* Allocate the memory for an SSE audio buffer array.
*
* An array of uChannelCnt audio buffers, each of length uFrameSize, is
* allocated.
*
* @param piError Pointer to the error status
* @param pppi16Buffer Pointer to audio buffer array (the buffer requires a
*                     pointer, an array of buffers a double pointer,
*                     call by reference a triple pointer )
* @param uFrameSize Number of audio samples in one buffer
* @param uChannelCnt Number of audio buffers
*/
/*============================================================================*/

void AudioSSECommon::setupAudioBuffer(int *piError, short int ***pppi16Buffer,
                                      const unsigned int uFrameSize,
                                      const unsigned int uChannelCnt) {
    unsigned int i = 0;
    int iError = *piError;
    short int **ppi16Buffer = nullptr;
    ALOGVV("%s: %u, %u, ", __func__, uFrameSize, uChannelCnt);
    /*--- We do nothing if there has been an error before, or if channel count
     * is 0 */
    if ((0 == iError) && (0 < uChannelCnt)) {
        ppi16Buffer = (short int **) calloc(uChannelCnt, sizeof(short int *));
        if (ppi16Buffer == nullptr) {
            iError = -1;
        } else {
            for (i = 0; i < uChannelCnt; i++) {
                ppi16Buffer[i] = (short int *) calloc(uFrameSize, sizeof(short int));
                if (ppi16Buffer[i] == nullptr) {
                    iError = -1;
                }
            }
        }

        *piError = iError;
        *pppi16Buffer = ppi16Buffer;
    }
}

/*============================================================================*
*  FUNCTION DESCRIPTION:                                                     *
*============================================================================*/
/**
*  Free audio buffer array
*
*  @param    ppBufferArray        Pointer to the audio input/output data struct
*  @param    uBufferCnt           Size of audio buffers
*/
/*============================================================================*/
static void freeAudioBufferArray(short int **ppBufferArray, unsigned int uBufferCnt) {
    unsigned int i = 0;
    ALOGVV("%s: %u", __func__, uBufferCnt);
    if (nullptr != ppBufferArray) {
        for (i = 0; i < uBufferCnt; i++) {
            if (nullptr != ppBufferArray[i]) {
                free(ppBufferArray[i]);
            }
        }
    }
}

/**
* Set up the data structure with SSE input/output audio buffers. As many audio
* buffers are allocated as defined in the corresponding parameters.
*
* @param pAudioIO Pointer to the SSE audio input/output data structure
*/
int AudioSSECommon::sseAlloc(tsseAudioIO *pAudioIO, unsigned int uFrameSize) {
    int ret = 0;
    ALOGVV("%s", __func__);
    pAudioIO->AudioBufferSampleCnt = uFrameSize;
    pAudioIO->MicInBufferCnt = MIC_IN_CHANNEL_CNT;
    pAudioIO->RefInBufferCnt = REF_IN_CHANNEL_CNT;
    pAudioIO->RcvInBufferCnt = RCV_IN_CHANNEL_CNT;
    pAudioIO->MicProcBufferCnt = MIC_PROC_CHANNEL_CNT;
    pAudioIO->RcvProcBufferCnt = RCV_PROC_CHANNEL_CNT;

    setupAudioBuffer(&ret, &pAudioIO->MicInBuffers, pAudioIO->AudioBufferSampleCnt,
                     pAudioIO->MicInBufferCnt);
    if (ret != 0) {
        ALOGE("%s: error to setup audio buffer for MicInBuffers", __func__);
    }
    setupAudioBuffer(&ret, &pAudioIO->RefInBuffers, pAudioIO->AudioBufferSampleCnt,
                     pAudioIO->RefInBufferCnt);
    if (ret != 0) {
        ALOGE("%s: error to setup audio buffer for RefInBuffers", __func__);
    }
    setupAudioBuffer(&ret, &pAudioIO->RcvInBuffers, pAudioIO->AudioBufferSampleCnt,
                     pAudioIO->RcvInBufferCnt);
    if (ret != 0) {
        ALOGE("%s: error to setup audio buffer for RcvInBuffers", __func__);
    }
    setupAudioBuffer(&ret, &pAudioIO->MicProcBuffers, pAudioIO->AudioBufferSampleCnt,
                     pAudioIO->MicProcBufferCnt);
    if (ret != 0) {
        ALOGE("%s: error to setup audio buffer for MicProcBuffers", __func__);
    }
    setupAudioBuffer(&ret, &pAudioIO->RcvProcBuffers, pAudioIO->AudioBufferSampleCnt,
                     pAudioIO->RcvProcBufferCnt);
    if (ret != 0) {
        ALOGE("%s: error to setup audio buffer for RcvProcBuffers", __func__);
    }
    return ret;
}

void AudioSSECommon::sseFreeAudioIO(tsseAudioIO *pAudioIO) {
    ALOGVV("%s", __func__);
    freeAudioBufferArray(pAudioIO->MicInBuffers, pAudioIO->MicInBufferCnt);
    freeAudioBufferArray(pAudioIO->MicProcBuffers, pAudioIO->MicProcBufferCnt);
    freeAudioBufferArray(pAudioIO->RefInBuffers, pAudioIO->RefInBufferCnt);
    freeAudioBufferArray(pAudioIO->RcvInBuffers, pAudioIO->RcvInBufferCnt);
    freeAudioBufferArray(pAudioIO->RcvProcBuffers, pAudioIO->RcvProcBufferCnt);
}

int AudioSSECommon::audioSSESetData(const unsigned int DataID, const int iChannel,
                                    unsigned int *puSize, const void *pData) {
    int err = 0;
    char ErrorMsg[255] = {0};
    ALOGVV("%s", __func__);

    err = sseSetData(pMain, DataID, iChannel, puSize, pData);
    if (err != SSE_ERR_OK) {
        sseGetErrorMessage(pMain, ErrorMsg, sizeof(ErrorMsg));
        ALOGE("%s: Failed to set data with error code: %d and error message\n '%s': \n", __func__, err,
              ErrorMsg);
    }

    return err;
}

int AudioSSECommon::audioSSEGetData(const unsigned int DataID, const int iChannel,
                                    unsigned int *puSize, void *pData) {
    int err = 0;
    char ErrorMsg[255] = {0};
    ALOGVV("%s", __func__);

    err = sseGetData(pMain, DataID, iChannel, puSize, pData);
    if (err != SSE_ERR_OK) {
        sseGetErrorMessage(pMain, ErrorMsg, sizeof(ErrorMsg));
        ALOGE("%s: Failed to get data with error code: %d and error message\n '%s': \n", __func__, err,
              ErrorMsg);
    }

    return err;
}

int AudioSSECommon::audioSSEInit(tsseAudioIO *audioIO, const std::vector<uint8_t> &data) {
    int err = 0;
    uint uFrameSize = 0;
    unsigned int uSize = 0;
    char ErrorMsg[255] = {0};
    ALOGVV("%s", __func__);

    err = sseSetConfigData(pMain, &data[0], data.size());
    if (err != SSE_ERR_OK) {
        memset(ErrorMsg,0,sizeof(ErrorMsg));
        sseGetErrorMessage(pMain, ErrorMsg, sizeof(ErrorMsg));
        ALOGE("%s: Failed to set config data with error code: %d and error message\n '%s': \n", __func__, err,
              ErrorMsg);
        return err;
    } else {
        ALOGVV("%s: sseSetConfigData done", __func__);
    }

    err = sseInitialize(pMain);
    if (err != SSE_ERR_OK) {
        memset(ErrorMsg,0,sizeof(ErrorMsg));
        sseGetErrorMessage(pMain, ErrorMsg, sizeof(ErrorMsg));
        ALOGE("%s: Failed to initialize sse main struct with error code %d and error message\n '%s': \n", __func__, err,
              ErrorMsg);
        return err;
    } else {
        ALOGVV("%s: sseInitialize done", __func__);
    }

    ALOGV("%s: init done", __func__);

    uSize = (unsigned int) sizeof(uFrameSize);
    err = sseGetData(pMain, sse_FrameShift, 0, &uSize, &uFrameSize);
    if (err != SSE_ERR_OK) {
        memset(ErrorMsg,0,sizeof(ErrorMsg));
        sseGetErrorMessage(pMain, ErrorMsg, sizeof(ErrorMsg));
        ALOGE("%s: Failed to sseGetData() with error code %d and error message\n '%s': \n", __func__, err,
              ErrorMsg);
    }

    ALOGD("dbg frameSize %u", uFrameSize);

    if (sseAlloc(audioIO, uFrameSize) < 0) {
        return err;
    }

    return err;
}

int AudioSSECommon::audioSSECleanup(tsseAudioIO *pAudioIO) {
    ALOGVV("%s", __func__);
    int err = 0;
    std::unique_lock<std::mutex> lk(mSseMutex);
    err = sseDestroy(&pMain);
    if (err != SSE_ERR_OK) {
        char ErrorMsg[255] = {0};
        sseGetErrorMessage(pMain, ErrorMsg, sizeof(ErrorMsg));
        ALOGE("%s: Failed to destroy sse main struct with error code: %d and error message\n '%s': \n", __func__, err,
              ErrorMsg);
        return err;
    }

    err = sseCreate(&pMain, nullptr);
    if (err != SSE_ERR_OK) {
        char message[255] = {0};
        sseGetErrorMessage(pMain, message, sizeof(message));
        ALOGE("%s: Failed to create sse main struct with error code: %d and error message: '%s'",
              __func__, err, message);
        return err;
    } else {
        ALOGVV("%s: sseCreate done", __func__);
    }

    sseFreeAudioIO(pAudioIO);
    return err;
}

int AudioSSECommon::audioSSEProcess(tsseAudioIO audioIO, tsseTuneIO *pTuneIO) {
    ALOGVV("%s", __func__);
    std::unique_lock<std::mutex> lk(mSseMutex);
    int err = sseProcess(pMain, audioIO, pTuneIO);
    if (err != SSE_ERR_OK) {
        char message[255] = {0};
        sseGetErrorMessage(pMain, message, sizeof(message));
        ALOGE("%s ssrProcess done with error code: %d and error message\n '%s'", __func__, err, message);
    }
    return err;
}

AudioSSECommon::AudioSSECommon() {
    auto err = sseCreate(&pMain, nullptr);
    if (err != SSE_ERR_OK) {
        char message[255] = {0};
        sseGetErrorMessage(pMain, message, sizeof(message));
        ALOGE("%s: Failed to create sse main struct with error code: %d and error message: '%s'",
              __func__, err, message);
    } else {
        ALOGVV("%s: sseCreate done", __func__);
    }
    ALOGVV("%s", __func__);
}

AudioSSECommon::~AudioSSECommon() {
    ALOGVV("%s destructor", __func__);
}
