/*!
 * Copyright (c) 2019-2020 Qualcomm Technologies, Inc.
 * All Rights Reserved.
 * Confidential and Proprietary - Qualcomm Technologies, Inc.
 */

#include "ais_pproc_usrdone.h"

#include "ais_engine.h"

AisPProcUsrDone* AisPProcUsrDone::m_pNodeInstance = nullptr;

/**
 * AisBuflistEnqueueUser
 *
 * @brief Enqueue buffer done to user
 *
 * @return CameraResult
 */
CameraResult AisBuflistEnqueueUser(AisUsrCtxt* pUsrCtxt, AisBufferList* pBufferList, qcarcam_frame_info_t* pFrameDone)
{
    CameraResult result = CAMERA_SUCCESS;
    int rc = EOK;
    uint32 buffer_done_q_length;

    pthread_mutex_lock(&pUsrCtxt->m_bufferDoneQMutex);

    /*Check latency and reduce if needed*/
    CameraQueueGetLength(pUsrCtxt->m_bufferDoneQ, &buffer_done_q_length);
    if (buffer_done_q_length > pUsrCtxt->m_usrSettings.n_latency_max)
    {
        uint32 i;

        for (i = 0; i < pUsrCtxt->m_usrSettings.n_latency_reduce_rate; i++)
        {
            qcarcam_frame_info_t frame_info;
            result = CameraQueueDequeue(pUsrCtxt->m_bufferDoneQ, (CameraQueueDataType)&frame_info);
            if (CAMERA_SUCCESS == result)
            {
                AIS_LOG(ENGINE, HIGH, "Drop buffer %d from bufferDoneQ and requeue", frame_info.idx);
                pBufferList->SetBufferState(frame_info.idx, AIS_BUFFER_INITIALIZED);
                pBufferList->PutBuf(pUsrCtxt, pBufferList, frame_info.idx);
            }
            else
            {
                AIS_LOG(ENGINE, ERROR, "ctxt %p failed (%d) to dequeue frame to requeue", pUsrCtxt, result);
            }
        }
    }

    /*Queue new frame and signal condition*/
    result = CameraQueueEnqueue(pUsrCtxt->m_bufferDoneQ, (CameraQueueDataType)pFrameDone);
    pBufferList->SetBufferState(pFrameDone->idx, AIS_DELIVERY_QUEUE);

    if (EOK != (rc = pthread_cond_signal(&pUsrCtxt->m_bufferDoneQCond)))
    {
        AIS_LOG(ENGINE, ERROR, "pthread_cond_signal failed: %s", strerror(rc));
        result = ERRNO_TO_RESULT(rc);
    }

    pthread_mutex_unlock(&pUsrCtxt->m_bufferDoneQMutex);

    /*send callback if needed*/
    if (pUsrCtxt->m_eventCbFcn && (pUsrCtxt->m_eventMask & QCARCAM_EVENT_FRAME_READY))
    {
        pUsrCtxt->m_eventCbFcn(pUsrCtxt->m_qcarcamHndl, QCARCAM_EVENT_FRAME_READY, NULL);
    }

    return result;
}

/**
 * ProcessEvent
 *
 * @brief Process Event
 *
 * @param pUsrCtxt
 * @param pEvent
 *
 * @return CameraResult
 */
CameraResult AisPProcUsrDone::ProcessEvent(AisUsrCtxt* pUsrCtxt, AisEventMsgType* pEvent)
{
    CameraResult result = CAMERA_SUCCESS;
    AisEventPProcJobType* pp_job = &pEvent->payload.pprocJob;
    AisBufferList* pBufferList = pUsrCtxt->m_bufferList[pp_job->pProcChain->inBuflistId[0]];

    CameraLockMutex(pUsrCtxt->m_mutex);

    //context must be streaming
    if (pUsrCtxt->m_state != AIS_USR_STATE_STREAMING)
    {
        AIS_LOG(ENGINE, ERROR, "Context %p in bad state %d", pUsrCtxt, pUsrCtxt->m_state);
        CameraUnlockMutex(pUsrCtxt->m_mutex);
        return CAMERA_EBADSTATE;
    }

    if (pUsrCtxt->m_isPendingStart)
    {
        pUsrCtxt->m_isPendingStart = FALSE;
    }

    if (pp_job->frameInfo.timestamp < pUsrCtxt->m_startTime)
    {
        AIS_LOG(ENGINE, ERROR, "Drop buffer %d due to frame timestamp (%llu) <= starttime (%llu)",
                pp_job->bufInIdx, pp_job->frameInfo.timestamp, pUsrCtxt->m_startTime);

        pBufferList->SetBufferState(pp_job->bufInIdx, AIS_BUFFER_INITIALIZED);
        pBufferList->PutBuf(pUsrCtxt, pBufferList, pp_job->bufInIdx);

        CameraUnlockMutex(pUsrCtxt->m_mutex);
        return CAMERA_EFAILED;
    }

    pp_job->frameInfo.idx = pp_job->bufInIdx;
    AisBuflistEnqueueUser(pUsrCtxt, pBufferList, &pp_job->frameInfo);

    CameraUnlockMutex(pUsrCtxt->m_mutex);

    pEvent->eventId = AIS_EVENT_PPROC_JOB_DONE;
    AisEngine::GetInstance()->QueueEvent(pEvent);

    return result;
};
