/*!
 * Copyright (c) 2016-2020 Qualcomm Technologies, Inc.
 * All Rights Reserved.
 * Confidential and Proprietary - Qualcomm Technologies, Inc.
 */

#include "ais_pproc_isp.h"


#include <stdio.h>
#include <cutils/native_handle.h>

#include "ais_log.h"
#include "ais_engine.h"
#include "ais_ife_configurer.h"

#include "CameraPlatform.h"

#include "camxcdktypes.h"
#include "chituningmodeparam.h"
#include "chipipeline.h"
#include "chimodule.h"
#include "chisession.h"
#include "chistatsproperty.h"

//////////////////////////////////////////////////////////////////////////////////
/// MACRO DEFINITIONS
//////////////////////////////////////////////////////////////////////////////////
#define EVENT_ISP_QUEUE_MAX_SIZE 32
#define MAX_CHISESSION_NUM       4

#define ISP_LOG(lvl, fmt...) AIS_LOG(PPROC_ISP, lvl, fmt)

//////////////////////////////////////////////////////////////////////////////////
/// TYPE DEFINITIONS
//////////////////////////////////////////////////////////////////////////////////

//////////////////////////////////////////////////////////////////////////////////
/// FORWARD DECLARE FUNCTIONS
//////////////////////////////////////////////////////////////////////////////////

//////////////////////////////////////////////////////////////////////////////////
/// GLOBAL VARIABLES
//////////////////////////////////////////////////////////////////////////////////
AisPProcIsp* AisPProcIsp::m_pIspSchedulerInstance = nullptr;

//////////////////////////////////////////////////////////////////////////////////
/// FUNCTIONS
//////////////////////////////////////////////////////////////////////////////////
AisPProcIsp* AisPProcIsp::GetInstance()
{
    return m_pIspSchedulerInstance;
}

void AisPProcIsp::DestroyInstance()
{
    if(m_pIspSchedulerInstance != nullptr)
    {
        delete m_pIspSchedulerInstance;
        m_pIspSchedulerInstance = nullptr;
    }
}

AisPProcIsp::AisPProcIsp() :
    m_state(AIS_PPROC_ISP_STATE_ERROR), m_ispEventHandlerSignal(NULL),
    m_ispEventHandlerTid(NULL), m_bIspEventHandlerExit(false), m_ispEventQ(NULL),
    m_ispMutex(NULL), m_pChiModule(NULL), m_pProcThreadSignal(NULL),
    m_pCaptureResQMutex(NULL), m_procThreadHandle(NULL), m_procThreadExit(false),
    m_pCaptureResultsQ(NULL)
{

}

/**
 * Create
 *
 * @brief Create ISP scheduler
 *
 * @return AisNodeIsp
 */
AisPProcIsp* AisPProcIsp::Create()
{
    CameraResult rc = CAMERA_SUCCESS;
    uint32 i = 0;

    AIS_LOG(PPROC_ISP, HIGH, "Create isp scheduler");

    AisPProcIsp* pPProcIsp = new AisPProcIsp;

    if (pPProcIsp)
    {
        CameraQueueCreateParamType sCreateParams;
        /*create buffer done Q*/
        STD_ZEROAT(&sCreateParams);
        sCreateParams.nCapacity = EVENT_ISP_QUEUE_MAX_SIZE;
        sCreateParams.nDataSizeInBytes = sizeof(AisIspEvent);
        sCreateParams.eLockType = CAMERAQUEUE_LOCK_THREAD;

        rc = CameraQueueCreate(&pPProcIsp->m_ispEventQ, &sCreateParams);
        AIS_LOG_ON_ERR(PPROC_ISP, rc, "Failed to create event queue for isp %d: %d",i, rc);

        if (CAMERA_SUCCESS == rc)
        {
            rc = CameraCreateSignal(&pPProcIsp->m_ispEventHandlerSignal);
            AIS_LOG_ON_ERR(PPROC_ISP, rc, "Failed to create isp handler signal: %d", rc);
        }

        if (CAMERA_SUCCESS == rc)
        {
            rc = CameraCreateMutex(&pPProcIsp->m_ispMutex);
            AIS_LOG_ON_ERR(PPROC_ISP, rc, "Failed to create isp mutex: %d", rc);
        }

        if (CAMERA_SUCCESS == rc)
        {
            char name[64];
            /*create the thread for the isp handler*/
            snprintf(name, sizeof(name), "engine_isp_hndlr_%d", i);

            pPProcIsp->m_bIspEventHandlerExit = false;

            rc = CameraCreateThread(CAMERA_THREAD_PRIO_HIGH_REALTIME,
                    0,
                    IspEventHandler,
                    pPProcIsp,
                    0,
                    name,
                    &pPProcIsp->m_ispEventHandlerTid);
            AIS_LOG_ON_ERR(PPROC_ISP, rc, "CameraCreateThread failed: %d", rc);
        }

        if (CAMERA_SUCCESS == rc)
        {
            pPProcIsp->m_state = AIS_PPROC_ISP_STATE_INIT;
            m_pIspSchedulerInstance = pPProcIsp;
        }
        else
        {
            pPProcIsp->Deinitialize();
            delete pPProcIsp;
            return NULL;
        }
    }

    return m_pIspSchedulerInstance;
}


/**
 * Initialize
 *
 * @brief Initialize ISP scheduler
 *
 * @return None
 */
CameraResult AisPProcIsp::InitializeChi()
{
    CameraResult rc = CAMERA_SUCCESS;

    m_pChiModule = ChiModule::CreateInstance();
    if (NULL == m_pChiModule)
    {
        ISP_LOG(ERROR, "Failed to create ChiModule.");
        return CAMERA_EFAILED;
    }
    ISP_LOG(DBG,
        "Successfully created ChiModule=%p.", m_pChiModule);

    rc = CameraCreateSignal(&m_pProcThreadSignal);
    if (NULL == m_pProcThreadSignal)
    {
        ISP_LOG(ERROR,
            "Failed to create processing thread signal.");
        return CAMERA_EFAILED;
    }
    ISP_LOG(DBG,
        "Successfully created processing thread signal, m_pProcThreadSignal=%p.",
        m_pProcThreadSignal);

    rc = CameraCreateMutex(&m_pCaptureResQMutex);
    if (NULL == m_pCaptureResQMutex)
    {
        ISP_LOG(ERROR,
            "Failed to create capture result queue mutex.");
        return CAMERA_EFAILED;
    }
    ISP_LOG(DBG,
        "Successfully created capture result mutex, m_pCaptureResQMutex=%p.",
        m_pCaptureResQMutex);

    m_pCaptureResultsQ = new std::queue<AisIspCaptureResult>();
    if (NULL == m_pCaptureResultsQ)
    {
        ISP_LOG(ERROR,
            "Failed to create capture results queue.");
        return CAMERA_EFAILED;
    }
    ISP_LOG(DBG,
        "Successfully created capture results queue, m_pCaptureResultsQ=%p.",
        m_pCaptureResultsQ);

    char name[64];
    /*create the thread for the isp handler*/
    snprintf(name, sizeof(name), "ais_isp_procthread");
    m_procThreadExit = false;
    rc = CameraCreateThread(CAMERA_THREAD_PRIO_HIGH_REALTIME,
            0,
            ProcThreadEntry,
            this,
            0,
            name,
            &m_procThreadHandle);
    if (rc != CAMERA_SUCCESS)
    {
        ISP_LOG(ERROR,
            "Failed create capture processing thread.");
        return rc;
    }
    ISP_LOG(DBG,
        "Successfully created capture processing thread, m_procThreadHandle=%p.",
        m_procThreadHandle);

    return rc;
}

/**
 * Deinitialize
 *
 * @brief Initialize ISP scheduler
 *
 * @return None
 */
void AisPProcIsp::Deinitialize(void)
{
    m_bIspEventHandlerExit = true;
    CameraSetSignal(m_ispEventHandlerSignal);

    if (m_ispEventHandlerTid)
    {
        CameraJoinThread(m_ispEventHandlerTid, NULL);
        CameraReleaseThread(m_ispEventHandlerTid);
    }

    if (m_ispMutex)
    {
        CameraDestroyMutex(m_ispMutex);
        m_ispMutex = NULL;
    }

    CameraDestroySignal(m_ispEventHandlerSignal);

    if (m_ispEventQ)
    {
        CameraQueueDestroy(m_ispEventQ);
    }

    /*Deinit chi cdk*/
    if (m_pProcThreadSignal)
    {
        m_procThreadExit = true;
        CameraSetSignal(m_pProcThreadSignal);
    }
    CameraJoinThread(m_procThreadHandle, NULL);

    if (m_pCaptureResultsQ != NULL)
    {
        CameraLockMutex(m_pCaptureResQMutex);
        while (!m_pCaptureResultsQ->empty())
        {
            AisIspCaptureResult& rCaptureRes = m_pCaptureResultsQ->front();
            if (rCaptureRes.pChiCaptureResult)
            {
                delete rCaptureRes.pChiCaptureResult;
            }
            m_pCaptureResultsQ->pop();
        }
        delete m_pCaptureResultsQ;
        m_pCaptureResultsQ = NULL;
        CameraUnlockMutex(m_pCaptureResQMutex);
    }

    if (m_pCaptureResQMutex)
    {
        CameraDestroyMutex(m_pCaptureResQMutex);
        m_pCaptureResQMutex = NULL;
    }

    if (m_pProcThreadSignal)
    {
        CameraDestroySignal(m_pProcThreadSignal);
        m_pProcThreadSignal = NULL;
    }

    if (m_pChiModule)
    {
        delete m_pChiModule;
        m_pChiModule = NULL;
    }
}

/**
 * Destroy
 *
 * @brief Destroy ISP scheduler
 *
 * @return None
 */
void AisPProcIsp::Destroy(void)
{
    AIS_LOG(PPROC_ISP, HIGH, "Destroy isp scheduler");

    AisPProcIsp* pIspCtxt = m_pIspSchedulerInstance;

    if (pIspCtxt)
    {
        pIspCtxt->Deinitialize();

        DestroyInstance();
    }
}

/**
 * ProcessIspEvent
 *
 * @brief Dequeues event from event Q and processes it
 *
 * @param pMsg
 *
 * @return int
 */
int AisPProcIsp::ProcessIspEvent(AisIspEvent* pIspEvent)
{
    CameraResult rc;

    rc = CameraQueueDequeue(m_ispEventQ, pIspEvent);
    if (CAMERA_SUCCESS != rc)
    {
        if (CAMERA_ENOMORE != rc)
        {
            AIS_LOG(PPROC_ISP, ERROR, "Failed to dequeue event (%d)", rc);
        }
        return 0;
    }

    switch (pIspEvent->id)
    {
    case ISP_EVENT_PROCESS_FRAME:
    {
        AisEventPProcJobType* pIspJob = pIspEvent->payload.pIspJob;

        AisPProcIspChiSession* pSession = GetSession(pIspJob->pUsrCtxt);

        AIS_LOG(PPROC_ISP, LOW, "ISP process job id 0x%x (%d, %d)",
            pIspJob->jobId, pIspJob->bufInIdx, pIspJob->bufOutIdx);

        if (pSession)
        {
            //Process Buffer here
            rc = pSession->ProcessFrame(pIspJob);
            if (CAMERA_SUCCESS != rc)
            {
                AIS_LOG(PPROC_ISP, ERROR, "ISP job id fail to process Isp Frame (rc = %d)", rc);
            }
        }
        else
        {
            rc = CAMERA_EFAILED;
            AIS_LOG(PPROC_ISP, ERROR, "can't find IspChiSession by UsrCtxt %p", pIspJob->pUsrCtxt);
        }

        if (CAMERA_SUCCESS != rc)
        {
            AisBufferList* pInBufferList = pIspJob->pUsrCtxt->m_bufferList[pIspJob->pProcChain->inBuflistId[0]];
            AisBufferList* pOutBufferList = pIspJob->pUsrCtxt->m_bufferList[pIspJob->pProcChain->outBuflistId[0]];
            pInBufferList->SetBufferState(pIspJob->bufInIdx, AIS_BUFFER_INITIALIZED);
            pInBufferList->PutBuf(pIspJob->pUsrCtxt, pInBufferList, pIspJob->bufInIdx);
            pOutBufferList->SetBufferState(pIspJob->bufOutIdx, AIS_BUFFER_INITIALIZED);
            pOutBufferList->PutBuf(pIspJob->pUsrCtxt, pOutBufferList, pIspJob->bufOutIdx);

            AisEventMsgType msg;
            pIspJob->status = rc;
            STD_ZEROAT(&msg);
            msg.eventId = AIS_EVENT_PPROC_JOB_DONE;
            memcpy(&msg.payload.pprocJob, pIspJob, sizeof(AisEventPProcJobType));
            AisEngine::GetInstance()->QueueEvent(&msg);
            CameraFree(CAMERA_ALLOCATE_ID_ENGINE_EVENT, pIspJob);
        }
        else
        {
            AIS_LOG(PPROC_ISP, DBG, "InputID %d ISP job id submitted 0x%x(rc = %d), seq_no %d bufInIdx %d, bufOutIdx %d",
               pIspJob->pUsrCtxt->m_inputId, pIspJob->jobId, rc, pIspJob->frameInfo.seq_no, pIspJob->bufInIdx, pIspJob->bufOutIdx);
        }

        break;
    }
    default:
        AIS_LOG(PPROC_ISP, ERROR, "Unsupported event (%p %d)", pIspEvent, pIspEvent->id);
        break;
    }

    return 1;
}

/**
 * IspEventHandler
 *
 * @brief ISP event handler thread to process events
 *
 * @param AisNodeIsp*
 *
 * @return int
 */
int AisPProcIsp::IspEventHandler(void *pArg)
{
    AisPProcIsp* pIspCtxt = (AisPProcIsp*)pArg;

    if (pIspCtxt)
    {
        CameraResult rc = CAMERA_SUCCESS;

        AIS_LOG(PPROC_ISP, HIGH, "Starting IspEventHandler");

        CameraLockMutex(pIspCtxt->m_ispMutex);
        rc = pIspCtxt->InitializeChi();
        if (CAMERA_SUCCESS != rc)
        {
            pIspCtxt->m_state = AIS_PPROC_ISP_STATE_ERROR;
            CameraUnlockMutex(pIspCtxt->m_ispMutex);
            return -1;
        }

        pIspCtxt->m_state = AIS_PPROC_ISP_STATE_READY;
        CameraUnlockMutex(pIspCtxt->m_ispMutex);

        AisIspEvent* pIspEvent = (AisIspEvent*)CameraAllocate(CAMERA_ALLOCATE_ID_ISP_EVENT, sizeof(AisIspEvent));

        if (pIspEvent)
        {
            while (!pIspCtxt->m_bIspEventHandlerExit)
            {
                AIS_LOG(PPROC_ISP, LOW, "Awake; ready to work.");

                (void)pIspCtxt->ProcessIspEvent(pIspEvent);

                AIS_LOG(PPROC_ISP, LOW, "Nothing to do, going to sleep");

                CameraWaitOnSignal(pIspCtxt->m_ispEventHandlerSignal,
                    CAM_SIGNAL_WAIT_NO_TIMEOUT);
            }

            CameraFree(CAMERA_ALLOCATE_ID_ISP_EVENT, pIspEvent);
        }
        else
        {
            rc = CAMERA_ENOMEMORY;
        }

        AIS_LOG(PPROC_ISP, HIGH, "Terminating ...");
    }

    // Don't use MM_Thread_Exit.
    // - Depending on scheduler's thread execution,
    //   MM_Thread_Exit may just do "return 1",
    //   which is not what we want.

    return 0;
}


static uint32 AisCreateJobId(uint32 seq_no, uint32 input_id)
{
    uint32 jobId = 0;

    jobId = (seq_no % ISP_JOB_SEQ_MAX) | (input_id << 24);

    return jobId;
}

/**
 * ProcessEvent
 *
 * @brief Process ISP Frame
 *
 * @param pUsrCtxt
 * @param pEvent
 *
 * @return CameraResult
 */
CameraResult AisPProcIsp::ProcessEvent(AisUsrCtxt* pUsrCtxt, AisEventMsgType* pEvent)
{
    CameraResult rc = CAMERA_SUCCESS;

    AisEventPProcJobType* pIspJob = (AisEventPProcJobType*)CameraAllocate(CAMERA_ALLOCATE_ID_ENGINE_EVENT, sizeof(AisEventPProcJobType));

    if (pIspJob == NULL)
    {
        AIS_LOG(PPROC_ISP, ERROR, "allocation failed");
        rc = CAMERA_EFAILED;
        return rc;
    }
    else
    {
        memcpy(pIspJob, &pEvent->payload.pprocJob, sizeof(AisEventPProcJobType));
    }

    AisBufferList* pInBufferList = pUsrCtxt->m_bufferList[pIspJob->pProcChain->inBuflistId[0]];
    AisBufferList* pOutBufferList = pUsrCtxt->m_bufferList[pIspJob->pProcChain->outBuflistId[0]];

    /*get available output buffer*/
    rc = pOutBufferList->GetBuf(pIspJob->pUsrCtxt, pOutBufferList, &pIspJob->bufOutIdx);
    if (CAMERA_SUCCESS != rc)
    {
        AIS_LOG(PPROC_ISP, ERROR, "no free buffers (error %d), dropped frame!", rc);
        pInBufferList->SetBufferState(pIspJob->bufInIdx, AIS_BUFFER_INITIALIZED);
        pInBufferList->PutBuf(pIspJob->pUsrCtxt, pInBufferList, pIspJob->bufInIdx);
        CameraFree(CAMERA_ALLOCATE_ID_ENGINE_EVENT, pIspJob);
        rc = CAMERA_EFAILED;
    }
    else
    {
        AisIspEvent sIspEvent;

        sIspEvent.id = ISP_EVENT_PROCESS_FRAME;
        sIspEvent.payload.pIspJob = pIspJob;

        pInBufferList->SetBufferState(pIspJob->bufInIdx, AIS_ISP_SCHEDULER_INPUT_AVAIL);
        pIspJob->jobId = AisCreateJobId(pIspJob->frameInfo.seq_no, pUsrCtxt->m_inputId);
        pIspJob->pUsrCtxt = pUsrCtxt;

        AIS_LOG(PPROC_ISP, LOW, "ISP enqueue job id 0x%x (%d, %d)",
            pIspJob->jobId, pIspJob->bufInIdx, pIspJob->bufOutIdx);

        rc = EnqueueEvent(&sIspEvent);
        if (CAMERA_SUCCESS != rc)
        {
            pInBufferList->SetBufferState(pIspJob->bufInIdx, AIS_BUFFER_INITIALIZED);
            pInBufferList->PutBuf(pIspJob->pUsrCtxt, pInBufferList, pIspJob->bufInIdx);
            pOutBufferList->SetBufferState(pIspJob->bufOutIdx, AIS_BUFFER_INITIALIZED);
            pOutBufferList->PutBuf(pIspJob->pUsrCtxt, pOutBufferList, pIspJob->bufOutIdx);
            CameraFree(CAMERA_ALLOCATE_ID_ENGINE_EVENT, pIspJob);
        }
    }

    return rc;
}

void AisPProcIsp::GetMetadataOp(CHIMETADATAOPS* pMetaDataOps)
{
    if (pMetaDataOps)
    {
        m_pChiModule->GetChiOps()->pMetadataOps(pMetaDataOps);
    }
}

void AisPProcIsp::GetTagOp(CHITAGSOPS* pTagOps)
{
    if (pTagOps)
    {
        m_pChiModule->GetChiOps()->pTagOps(pTagOps);
    }
}

CameraResult AisPProcIsp::SubmitPipelineRequest(CHIPIPELINEREQUEST* pRequest)
{
    CameraResult rc = CAMERA_SUCCESS;
    if (pRequest)
    {
        if (m_pChiModule->GetChiOps()->pSubmitPipelineRequest(
            m_pChiModule->GetContext(),
            pRequest) != CDKResultSuccess)
        {
            rc = CAMERA_EFAILED;
        }
    }

    return rc;
}

CameraResult AisPProcIsp::EnqueueEvent(AisIspEvent* pEvent)
{
    CameraResult rc;

    AIS_LOG(PPROC_ISP, LOW, "Enqueue (%p %d)", pEvent, pEvent->id);

    rc = CameraQueueEnqueue(m_ispEventQ, pEvent);
    if (CAMERA_SUCCESS == rc)
    {
        rc = CameraSetSignal(m_ispEventHandlerSignal);
    }

    if (CAMERA_SUCCESS != rc)
    {
        AIS_LOG(PPROC_ISP, ERROR, "Event %p %d Failed - %d", pEvent, pEvent->id, rc);
    }

    return rc;
}

/**
 * CreateSession
 *
 * @brief Create ISP session for UsrCtxt
 *
 * @param pUsrCtxt
 * @param pProcChain
 *
 * @return CameraResult
 */
CameraResult AisPProcIsp::CreateSession(AisUsrCtxt* pUsrCtxt, AisProcChainType* pProcChain)
{
    CameraResult rc = CAMERA_SUCCESS;

    CameraLockMutex(m_ispMutex);
    if (m_state != AIS_PPROC_ISP_STATE_READY)
    {
        rc = CAMERA_EUNSUPPORTED;
    }

    if (m_pChiSessionMap.size() >= MAX_CHISESSION_NUM)
    {
        AIS_LOG(PPROC_ISP, ERROR, "beyond the max supported chisession num %u ", MAX_CHISESSION_NUM);
        rc = CAMERA_EFAILED;
    }

    CameraUnlockMutex(m_ispMutex);

    if (rc == CAMERA_SUCCESS)
    {
        AisPProcIspChiSession* pSession = new AisPProcIspChiSession();
        rc = pSession->Initialize(pUsrCtxt, pProcChain);

        if (rc == CAMERA_SUCCESS)
        {
            rc = AddSession(pUsrCtxt, pSession);
        }

        if (rc != CAMERA_SUCCESS)
        {
            delete pSession;
            rc = CAMERA_EFAILED;
        }
    }

    return rc;
}

/**
 * DestroySession
 *
 * @brief Destroy ISP session for UsrCtxt
 *
 * @param pUsrCtxt
 * @param pProcChain
 *
 * @return CameraResult
 */
CameraResult AisPProcIsp::DestroySession(AisUsrCtxt* pUsrCtxt, AisProcChainType* pProcChain)
{
    CameraResult rc = CAMERA_SUCCESS;
    AisPProcIspChiSession* pSession = GetSession(pUsrCtxt);
    if (pSession)
    {
        RemoveSession(pUsrCtxt);
        pSession->Deinitialize(pProcChain);

        delete pSession;
    }

    return rc;
}

int AisPProcIsp::ProcThreadEntry(void *pArg)
{
    if (NULL == pArg)
    {
        ISP_LOG(ERROR,
            "No AisNodeIsp instance provided.");
        return 0;
    }

    AisPProcIsp* pNode = reinterpret_cast<AisPProcIsp*>(pArg);

    while (!pNode->m_procThreadExit)
    {
        CameraWaitOnSignal(pNode->m_pProcThreadSignal, CAM_SIGNAL_WAIT_NO_TIMEOUT);

        ISP_LOG(DBG,
            "Processing capture results.");
        pNode->ProcCaptureResults();
    }

    return 0;
}

CameraResult AisPProcIsp::ProcCaptureResults()
{
    CameraResult rc = CAMERA_SUCCESS;

    CameraLockMutex(m_pCaptureResQMutex);
    if (!m_pCaptureResultsQ->empty())
    {
        AisIspCaptureResult rResult = m_pCaptureResultsQ->front();
        m_pCaptureResultsQ->pop();
        CameraUnlockMutex(m_pCaptureResQMutex);

        AisPProcIspChiSession* pSession = rResult.pSession;
        CHICAPTURERESULT* pCaptureResult = rResult.pChiCaptureResult;

        if (pSession && pCaptureResult)
        {
            rc = pSession->ProcCaptureResult(pCaptureResult);
        }
        else
        {
            AIS_LOG(PPROC_ISP, ERROR, "capture result dequeued is invalid pSession = %p, pCaptureResult = %p",
                pSession, pCaptureResult);
            rc = CAMERA_EBADPARM;
            return rc;
        }

    }
    else
    {
        CameraUnlockMutex(m_pCaptureResQMutex);
        AIS_LOG(PPROC_ISP, ERROR, "Capture results queue is empty!");
    }

    return rc;
}

CameraResult AisPProcIsp::EnqCaptureResult(AisPProcIspChiSession* pSession, CHICAPTURERESULT* pCaptureResult)
{
    CameraResult rc = CAMERA_SUCCESS;

    CameraLockMutex(m_pCaptureResQMutex);
    AisIspCaptureResult result = {pSession, pCaptureResult};
    m_pCaptureResultsQ->push(result);
    CameraUnlockMutex(m_pCaptureResQMutex);

    rc = CameraSetSignal(m_pProcThreadSignal);
    return rc;
}

AisPProcIspChiSession* AisPProcIsp::GetSession(AisUsrCtxt* pUsrCtxt)
{
    std::map<AisUsrCtxt*, AisPProcIspChiSession*>::iterator it;
    it = m_pChiSessionMap.find(pUsrCtxt);
    if (it == m_pChiSessionMap.end())
    {
        AIS_LOG(PPROC_ISP, ERROR, "can't find the session %p", pUsrCtxt);
        return NULL;
    }

    return (*it).second;
}

void AisPProcIsp::RemoveSession(AisUsrCtxt* pUsrCtxt)
{
    m_pChiSessionMap.erase(pUsrCtxt);
}

CameraResult AisPProcIsp::AddSession(AisUsrCtxt* pUsrCtxt, AisPProcIspChiSession* pSession)
{
    CameraResult rc = CAMERA_SUCCESS;

    std::pair<AisPProcIspChiSessionMap::iterator,bool> ret;
    ret = m_pChiSessionMap.insert(std::pair<AisUsrCtxt*, AisPProcIspChiSession*>(pUsrCtxt, pSession));

    if (ret.second == false)
    {
        AIS_LOG(PPROC_ISP, ERROR, "Failed to AddSession.");
        rc =  CAMERA_EFAILED;
    }

    return rc;
}

/**
 * SetParams
 *
 * @brief Apply ISP Params for UsrCtxt
 *
 * @param pUsrCtxt
 *
 * @return CameraResult
 */
CameraResult AisPProcIsp::SetParams(AisUsrCtxt* pUsrCtxt)
{
    CameraResult rc = CAMERA_SUCCESS;
    AisPProcIspChiSession* pSession = GetSession(pUsrCtxt);
    if (pSession)
    {
        rc = pSession->UpdateFrameParams(&pUsrCtxt->m_usrSettings.isp_ctrls);
    }
    else
    {
        AIS_LOG(PPROC_ISP, ERROR, "Unabled to find ISP session for User context %p", pUsrCtxt);
        rc =  CAMERA_EFAILED;
    }

    return rc;
}

/**
 * GetParams
 *
 * @brief Get ISP Params for UsrCtxt
 *
 * @param pUsrCtxt
 * @param pParamOut
 *
 * @return CameraResult
 */
CameraResult AisPProcIsp::GetParams(AisUsrCtxt* pUsrCtxt, void *pParamOut)
{
    CameraResult rc = CAMERA_SUCCESS;
    qcarcam_param_isp_ctrls_t *pBayerCtrls = (qcarcam_param_isp_ctrls_t *)pParamOut;
    AisPProcIspChiSession* pSession = GetSession(pUsrCtxt);
    if (pSession)
    {
        rc = pSession->GetFrameParams(pBayerCtrls);
    }
    else
    {
        AIS_LOG(PPROC_ISP, ERROR, "Unabled to find ISP session for User context %p", pUsrCtxt);
        rc =  CAMERA_EFAILED;
    }

    return rc;
}
