/*!
 * Copyright (c) 2020 Qualcomm Technologies, Inc.
 * All Rights Reserved.
 * Confidential and Proprietary - Qualcomm Technologies, Inc.
 */

#include "ais_pproc_gpu.h"

#include <stdio.h>
#include <cutils/native_handle.h>
#include "c2d2.h"

#include "ais_log.h"
#include "ais_engine.h"
#include "ais_ife_configurer.h"

#include "CameraPlatform.h"

//////////////////////////////////////////////////////////////////////////////////
/// MACRO DEFINITIONS
//////////////////////////////////////////////////////////////////////////////////
#define PPROC_LOG(lvl, fmt...) AIS_LOG(PPROC_GPU, lvl, fmt)

#define KGSL_USER_MEM_TYPE_ION 3


/*from experiment most frames were within 50us of each other so 500 should be sufficiently large*/
#define EPSILON_QTIME 501

//////////////////////////////////////////////////////////////////////////////////
/// TYPE DEFINITIONS
//////////////////////////////////////////////////////////////////////////////////

//////////////////////////////////////////////////////////////////////////////////
/// FORWARD DECLARE FUNCTIONS
//////////////////////////////////////////////////////////////////////////////////

//////////////////////////////////////////////////////////////////////////////////
/// GLOBAL VARIABLES
//////////////////////////////////////////////////////////////////////////////////
AisPProcGpu* AisPProcGpu::m_pNodeInstance = nullptr;

//////////////////////////////////////////////////////////////////////////////////
/// FUNCTIONS
//////////////////////////////////////////////////////////////////////////////////
AisPProcGpu::AisPProcGpu()
{
    m_isC2dInitialized = FALSE;
    m_gpuMutex = NULL;
    m_gpuEventHandlerTid = NULL;
}

AisPProcGpu::~AisPProcGpu()
{
    if (m_isC2dInitialized)
    {
        c2dDriverDeInit();
    }
}

/**
 * Create
 *
 * @brief Creates an instance of AisPProcGpu
 *
 * @param None
 *
 * @return m_pNodeInstance
 */
AisPProcGpu* AisPProcGpu::Create()
{
    CameraResult rc = CAMERA_SUCCESS;
    char name[64];
    AisPProcGpu* pProcGpu = new AisPProcGpu();
    /*create the thread for the gpu handler*/
    snprintf(name, sizeof(name), "ais_gpu_procthread");

    if (CAMERA_SUCCESS == rc)
    {
        rc = CameraCreateMutex(&pProcGpu->m_gpuMutex);
        AIS_LOG_ON_ERR(PPROC_GPU, rc, "Failed to create gpu mutex: %d", rc);
    }

    if (CAMERA_SUCCESS == rc)
    {
        rc = CameraCreateThread(CAMERA_THREAD_PRIO_HIGH_REALTIME,
                0,
                GPUEventHandler,
                (void*)pProcGpu,
                0,
                name,
                &pProcGpu->m_gpuEventHandlerTid);
        AIS_LOG_ON_ERR(PPROC_GPU, rc, "CameraCreateThread failed: %d", rc);
    }

    if (CAMERA_SUCCESS == rc)
    {
        m_pNodeInstance = pProcGpu;
    }
    else
    {
        if (pProcGpu->m_gpuMutex)
        {
            CameraDestroyMutex(pProcGpu->m_gpuMutex);
            pProcGpu->m_gpuMutex = NULL;
        }
        delete pProcGpu;
        m_pNodeInstance = NULL;
    }

    return m_pNodeInstance;
}

/**
 * Destroy
 *
 * @brief Destroy Node
 *
 * @param None
 *
 * @return None
 */
void AisPProcGpu::Destroy(void)
{
    if (m_pNodeInstance)
    {
        if (m_pNodeInstance->m_gpuMutex)
        {
            CameraDestroyMutex(m_pNodeInstance->m_gpuMutex);
            m_pNodeInstance->m_gpuMutex = NULL;
        }
        delete m_pNodeInstance;
        m_pNodeInstance = nullptr;
    }
}

/**
 * AddSession
 *
 * @brief Add session to map
 *
 * @param pUsrCtxt
 * @param pSession
 *
 * @return CameraResult
 */
CameraResult AisPProcGpu::AddSession(AisUsrCtxt* pUsrCtxt, AisPProcGpuSession* pSession)
{
    CameraResult rc = CAMERA_SUCCESS;

    std::pair<AisPProcGpuSessionMap::iterator, bool> ret;
    ret = m_sessionMap.insert(std::pair<AisUsrCtxt*, AisPProcGpuSession*>(pUsrCtxt, pSession));

    if (ret.second == false)
    {
        PPROC_LOG(ERROR, "Failed to AddSession (%p %p)", pUsrCtxt, pSession);
        rc =  CAMERA_EFAILED;
    }

    return rc;
}

/**
 * RemoveSession
 *
 * @brief Remove session from map
 *
 * @param pUsrCtxt
 *
 * @return none
 */
void AisPProcGpu::RemoveSession(AisUsrCtxt* pUsrCtxt)
{
    m_sessionMap.erase(pUsrCtxt);
}

/**
 * GetSession
 *
 * @brief Get session from map
 *
 * @param pUsrCtxt
 *
 * @return AisPProcCombineSession pointer
 */
AisPProcGpuSession* AisPProcGpu::GetSession(AisUsrCtxt* pUsrCtxt)
{
    std::map<AisUsrCtxt*, AisPProcGpuSession*>::iterator it;
    it = m_sessionMap.find(pUsrCtxt);
    if (it == m_sessionMap.end())
    {
        PPROC_LOG(ERROR, "can't find the session for %p", pUsrCtxt);
        return NULL;
    }

    return (*it).second;
}

/**
 * CreateSession
 *
 * @brief Register buffers with Combine PPROC
 *
 * @param pUsrCtxt
 * @param pProcChain
 *
 * @return CameraResult
 */
CameraResult AisPProcGpu::CreateSession(AisUsrCtxt* pUsrCtxt, AisProcChainType* pProcChain)
{
    CameraResult rc = CAMERA_SUCCESS;
    AisPProcGpuSession* pSession = NULL;

    CameraLockMutex(m_gpuMutex);
    if (m_isC2dInitialized)
    {
        switch ((AisPProcGpuFunction)pProcChain->pprocFunction)
        {
        case AIS_PPROC_GPU_FUNCTION_PAIRED_INPUT:
            pSession = new AisPProcGpuPairedInputSession(pUsrCtxt, pProcChain);
            break;

        case AIS_PPROC_GPU_FUNCTION_DEINTERLACE:
            pSession = new AisPProcGpuDeinterlaceSession(pUsrCtxt, pProcChain);
            break;

        default:
            PPROC_LOG(ERROR, "Unsupported PProc GPU function %d", pProcChain->pprocFunction);
            break;
        }
    }
    CameraUnlockMutex(m_gpuMutex);

    if (pSession)
    {
        m_sessionMap.insert(std::pair<AisUsrCtxt*, AisPProcGpuSession*>(pUsrCtxt, pSession));
    }
    else
    {
        rc = CAMERA_EFAILED;
    }

    return rc;
}

/**
 * DestroySession
 *
 * @brief DeRegister buffers with Combine PPROC
 *
 * @param pUsrCtxt
 * @param pProcChain
 *
 * @return CameraResult
 */
CameraResult AisPProcGpu::DestroySession(AisUsrCtxt* pUsrCtxt, AisProcChainType* pProcChain)
{
    AisPProcGpuSession* pSession = GetSession(pUsrCtxt);
    if (pSession)
    {
        RemoveSession(pUsrCtxt);
        delete pSession;
    }

    return CAMERA_SUCCESS;
}

/**
 * GPUEventHandler
 *
 * @brief Performs c2dDriverInit
 *
 * @param NULL
 *
 * returns 0
 */
int AisPProcGpu::GPUEventHandler(void* pArg)
{
    AisPProcGpu* pGpuCtxt = (AisPProcGpu*)pArg;

    if (pGpuCtxt)
    {
        PPROC_LOG(HIGH, "Starting GPUEventHandler");

        CameraLockMutex(pGpuCtxt->m_gpuMutex);
        C2D_STATUS c2d_status = c2dDriverInit(NULL);
        if (c2d_status != C2D_STATUS_OK)
        {
            PPROC_LOG(ERROR, "C2DDriverInit failed %d", c2d_status);
        }
        else
        {
            PPROC_LOG(HIGH, "C2DDriverInit success!");
            pGpuCtxt->m_isC2dInitialized = TRUE;
        }
        CameraUnlockMutex(pGpuCtxt->m_gpuMutex);
    }
    return 0;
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
CameraResult AisPProcGpu::ProcessEvent(AisUsrCtxt* pUsrCtxt, AisEventMsgType* pEvent)
{
    CameraResult rc = CAMERA_SUCCESS;
    AisEventPProcJobType* pJob = &pEvent->payload.pprocJob;
    AisPProcGpuSession* pSession = GetSession(pUsrCtxt);

    if (pSession)
    {
        rc = pSession->ProcessEvent(pJob);

        //only move to next hop if success
        if (CAMERA_SUCCESS == rc)
        {
            pJob->status = rc;
            pEvent->eventId = AIS_EVENT_PPROC_JOB_DONE;
            AisEngine::GetInstance()->QueueEvent(pEvent);
        }
    }

    return rc;
}

static uint32 GetC2DColorFormat(qcarcam_color_pattern_t pattern)
{
    uint32 c2dFormat = C2D_COLOR_FORMAT_422_UYVY;

    switch(pattern)
    {
    case QCARCAM_YUV_YUYV:
        c2dFormat = C2D_COLOR_FORMAT_422_YUYV;
        break;
    case QCARCAM_YUV_YVYU:
        c2dFormat = C2D_COLOR_FORMAT_422_YVYU;
        break;
    case QCARCAM_YUV_UYVY:
        c2dFormat = C2D_COLOR_FORMAT_422_UYVY;
        break;
    case QCARCAM_YUV_VYUY:
        c2dFormat = C2D_COLOR_FORMAT_422_VYUY;
        break;
    default:
        break;
    }

    return c2dFormat;
}

/**
 * MapBuffers
 *
 * @brief Map buffers to C2D surfaces
 *
 * @return CameraResult
 */
CameraResult AisPProcGpuSession::MapBuffers(AisPProcGpuBufferType type, AisPProcGpuFunction function)
{
    CameraResult rc = CAMERA_SUCCESS;

    if (m_pBuffers[type])
    {
        PPROC_LOG(ERROR, "Already mapped buffers for %d", type);
        rc = CAMERA_EALREADY;
    }
    else
    {
        uint32 i = 0;
        C2D_STATUS c2d_status;
        C2D_SURFACE_TYPE surface_type;
        AisBufferList* pBufferList = m_pUsrCtxt->m_bufferList[m_bufferlistIdx[type]];
        AisPProcGpuBuffer* pBuffers = (AisPProcGpuBuffer*)CameraAllocate(CAMERA_ALLOCATE_ID_UNASSIGNED, sizeof(AisPProcGpuBuffer)*pBufferList->m_nBuffers);
        if (pBuffers == NULL)
        {
            PPROC_LOG(ERROR, "Falied to allocate memory to pBuffers");
            rc = CAMERA_ENOMEMORY;
            return rc;
        }

        qcarcam_color_pattern_t pattern = QCARCAM_COLOR_GET_PATTERN(pBufferList->m_colorFmt);

        if (QCARCAM_RGB == pattern)
        {
            C2D_RGB_SURFACE_DEF c2d_rgb_surface_def = {};
            surface_type = (C2D_SURFACE_TYPE)(C2D_SURFACE_RGB_HOST | C2D_SURFACE_WITH_PHYS);
            c2d_rgb_surface_def.format = C2D_COLOR_FORMAT_888_RGB;
            c2d_rgb_surface_def.width = pBufferList->m_width;
            c2d_rgb_surface_def.height = pBufferList->m_height;
            c2d_rgb_surface_def.stride = pBufferList->m_pBuffers[0].bufferInfo.planes[0].stride;

            // adjust output dimensions for deinterlace weaving
            if (function == AIS_PPROC_GPU_FUNCTION_DEINTERLACE &&
                type == PPROC_GPU_BUFFER_OUT)
            {
                c2d_rgb_surface_def.width *= 2;
                c2d_rgb_surface_def.height /= 2;
                c2d_rgb_surface_def.stride *= 2;
            }

            for (i = 0; i < pBufferList->m_nBuffers; i++)
            {
                c2d_status = c2dMapAddr((int)(intptr_t)pBufferList->m_pBuffers[i].pMemHndl,
                        pBufferList->m_pBuffers[i].pVa,
                        pBufferList->m_pBuffers[i].size,
                        0,
                        KGSL_USER_MEM_TYPE_ION,
                        &pBuffers[i].c2dPhysAddr[0]);

                if (c2d_status == C2D_STATUS_OK)
                {
                    c2d_rgb_surface_def.buffer = pBufferList->m_pBuffers[i].pVa;
                    c2d_rgb_surface_def.phys = pBuffers[i].c2dPhysAddr[0];
                    c2d_status = c2dCreateSurface(&pBuffers[i].c2dSurfaceId,
                            C2D_SOURCE | C2D_TARGET,
                            surface_type,
                            &c2d_rgb_surface_def);
                }

                if (c2d_status != C2D_STATUS_OK)
                {
                    PPROC_LOG(ERROR, "c2dMapAddr | c2dCreateSurface buf %d failed %d", i, c2d_status);
                    rc = CAMERA_EFAILED;
                }
            }
        }
        else if (pattern >= QCARCAM_YUV_YUYV && pattern <= QCARCAM_YUV_NV21)
        {
            C2D_YUV_SURFACE_DEF c2d_yuv_surface_def = {};
            surface_type = (C2D_SURFACE_TYPE) (C2D_SURFACE_YUV_HOST | C2D_SURFACE_WITH_PHYS);
            c2d_yuv_surface_def.format = GetC2DColorFormat(pattern);
            c2d_yuv_surface_def.width = pBufferList->m_width;
            c2d_yuv_surface_def.height = pBufferList->m_height;
            c2d_yuv_surface_def.stride0 = pBufferList->m_pBuffers[0].bufferInfo.planes[0].stride;
            c2d_yuv_surface_def.stride1 = pBufferList->m_pBuffers[0].bufferInfo.planes[1].stride;

            // adjust output dimensions for deinterlace weaving
            if (function == AIS_PPROC_GPU_FUNCTION_DEINTERLACE &&
                type == PPROC_GPU_BUFFER_OUT)
            {
                c2d_yuv_surface_def.width *= 2;
                c2d_yuv_surface_def.height /= 2;
                c2d_yuv_surface_def.stride0 *= 2;
            }

            for (i = 0; i < pBufferList->m_nBuffers; i++)
            {
                c2d_status = c2dMapAddr((int)(intptr_t)pBufferList->m_pBuffers[i].pMemHndl,
                        pBufferList->m_pBuffers[i].pVa,
                        pBufferList->m_pBuffers[i].size,
                        0,
                        KGSL_USER_MEM_TYPE_ION,
                        &pBuffers[i].c2dPhysAddr[0]);

                if (c2d_status == C2D_STATUS_OK)
                {
                    c2d_yuv_surface_def.plane0 = pBufferList->m_pBuffers[i].pVa;
                    c2d_yuv_surface_def.phys0 = pBuffers[i].c2dPhysAddr[0];
                    c2d_status = c2dCreateSurface(&pBuffers[i].c2dSurfaceId,
                            C2D_SOURCE | C2D_TARGET,
                            surface_type,
                            &c2d_yuv_surface_def);
                }

                if (c2d_status != C2D_STATUS_OK)
                {
                    PPROC_LOG(ERROR, "c2dMapAddr | c2dCreateSurface buf %d failed %d", i, c2d_status);
                    rc = CAMERA_EFAILED;
                }
            }
        }
        else
        {
            PPROC_LOG(ERROR, "Unsupported color format %d", pBufferList->m_colorFmt);
            rc = CAMERA_EINVALIDFORMAT;
        }

        m_pBuffers[type] = pBuffers;
    }

    return rc;
}

/**
 * ReturnBuffer
 *
 * @brief Put back buffer to its bufferlist
 */
void AisPProcGpuSession::ReturnBuffer(AisPProcGpuBufferType type, uint32 idx)
{
    AisBufferList* pBufferList = m_pUsrCtxt->m_bufferList[m_bufferlistIdx[type]];
    pBufferList->SetBufferState(idx, AIS_BUFFER_INITIALIZED);
    pBufferList->PutBuf(m_pUsrCtxt, pBufferList, idx);
}

AisPProcGpuPairedInputSession::AisPProcGpuPairedInputSession(AisUsrCtxt* pUsrCtxt, AisProcChainType* pProcChain)
{
    m_pUsrCtxt = pUsrCtxt;
    memset(m_pBuffers, 0x0, sizeof(m_pBuffers));

    m_bufferlistIdx[PPROC_GPU_BUFFER_OUT] = pProcChain->inBuflistId[0];
    m_bufferlistIdx[PPROC_GPU_BUFFER_RIGHT] = pProcChain->inBuflistId[1];
    MapBuffers(PPROC_GPU_BUFFER_OUT, (AisPProcGpuFunction)pProcChain->pprocFunction);
    MapBuffers(PPROC_GPU_BUFFER_RIGHT, (AisPProcGpuFunction)pProcChain->pprocFunction);
}

AisPProcGpuPairedInputSession::~AisPProcGpuPairedInputSession()
{
    uint32 bufType;

    for (bufType = 0; bufType < PPROC_GPU_BUFFER_MAX; bufType++)
    {
        if (m_pBuffers[bufType])
        {
            uint32 numBuffers = m_pUsrCtxt->m_bufferList[m_bufferlistIdx[bufType]]->m_nBuffers;
            uint32 bufIdx;

            for (bufIdx = 0; bufIdx < numBuffers; bufIdx++)
            {
                c2dUnMapAddr(m_pBuffers[bufType][bufIdx].c2dPhysAddr[0]);
                c2dDestroySurface(m_pBuffers[bufType][bufIdx].c2dSurfaceId);
            }

            CameraFree(CAMERA_ALLOCATE_ID_UNASSIGNED, m_pBuffers[bufType]);
        }
    }
}

/**
 * Paired Input ProcessEvent
 *
 * @brief Process new buffer
 */
CameraResult AisPProcGpuPairedInputSession::ProcessEvent(AisEventPProcJobType* pJob)
{
    CameraResult rc = CAMERA_SUCCESS;

    CameraLockMutex(m_pUsrCtxt->m_mutex);

    AisPProcGpuBufferType bufType = (AisPProcGpuBufferType)pJob->streamIdx;

    //Check if valid qtimer timestamp
    if (pJob->frameInfo.sof_qtimestamp && pJob->streamIdx < AIS_PPROC_MAX_BUFLISTS)
    {
        AisBufferList *pInBufferList = m_pUsrCtxt->m_bufferList[pJob->pProcChain->inBuflistId[pJob->streamIdx]];
        AisBuffer* inAisBuf = pInBufferList->GetBuffer(pJob->bufInIdx);

        //add to queue
        m_bufsInFlight[bufType].push_back(inAisBuf);
        m_pBuffers[bufType][pJob->bufInIdx].frameInfo = pJob->frameInfo;

        //Attempt to stitch buffers
        if(!m_bufsInFlight[PPROC_GPU_BUFFER_OUT].empty() &&
           !m_bufsInFlight[PPROC_GPU_BUFFER_RIGHT].empty())
        {
            rc = CombineBuffers(pJob);
        }
        else
        {
            //if not combining set as need more to abort job
            rc = CAMERA_ENEEDMORE;
        }
    }
    else
    {
        //Bail out if bad timestamp
        PPROC_LOG(ERROR, "Bad timestamp stream %d - bail out", bufType);
        ReturnBuffer(bufType, pJob->bufInIdx);
        rc = CAMERA_EBADPARM;
    }

    CameraUnlockMutex(m_pUsrCtxt->m_mutex);

    return rc;
}

/**
 * CombineBuffers
 *
 * @brief Find matching timestamp for left/right buffers and blit using C2D onto output buffer
 *
 * @return CameraResult
 */
CameraResult AisPProcGpuPairedInputSession::CombineBuffers(AisEventPProcJobType* pJob)
{
    CameraResult rc = CAMERA_SUCCESS;
    boolean bFound = FALSE;
    boolean bExit = FALSE;
    AisBuffer* pBufferOut = m_bufsInFlight[PPROC_GPU_BUFFER_OUT].front();
    AisBuffer* pBufferRight = m_bufsInFlight[PPROC_GPU_BUFFER_RIGHT].front();
    uint64 out_qtime = m_pBuffers[PPROC_GPU_BUFFER_OUT][pBufferOut->idx].frameInfo.sof_qtimestamp;
    uint64 right_qtime = m_pBuffers[PPROC_GPU_BUFFER_RIGHT][pBufferRight->idx].frameInfo.sof_qtimestamp;

    //Loop through available buffers to find matching pair
    while (!bExit)
    {
        PPROC_LOG(MED, "%llu | %llu (%llu)", out_qtime, right_qtime, ABS_DIFF(out_qtime, right_qtime));

        //If absolute time difference is within epsilon, we have converged
        if (ABS_DIFF(out_qtime, right_qtime) <  EPSILON_QTIME)
        {
            bFound = TRUE;
            break;
        }
        else if (out_qtime < right_qtime)
        {
            PPROC_LOG(HIGH, "Drop Left buffer");

            //if left out of date, pop left
            ReturnBuffer(PPROC_GPU_BUFFER_OUT, pBufferOut->idx);
            m_bufsInFlight[PPROC_GPU_BUFFER_OUT].pop_front();
            if (!m_bufsInFlight[PPROC_GPU_BUFFER_OUT].empty())
            {
                pBufferOut = m_bufsInFlight[PPROC_GPU_BUFFER_OUT].front();
                out_qtime = m_pBuffers[PPROC_GPU_BUFFER_OUT][pBufferOut->idx].frameInfo.sof_qtimestamp;
            }
            else
            {
                //couldn't find match if q empty
                bExit = TRUE;
            }
        }
        else // (out_qtime > right_qtime)
        {
            PPROC_LOG(HIGH, "Drop Right buffer");

            //if right out of date, pop left
            ReturnBuffer(PPROC_GPU_BUFFER_RIGHT, pBufferRight->idx);
            m_bufsInFlight[PPROC_GPU_BUFFER_RIGHT].pop_front();
            if (!m_bufsInFlight[PPROC_GPU_BUFFER_RIGHT].empty())
            {
                pBufferRight = m_bufsInFlight[PPROC_GPU_BUFFER_RIGHT].front();
                right_qtime = m_pBuffers[PPROC_GPU_BUFFER_RIGHT][pBufferRight->idx].frameInfo.sof_qtimestamp;
            }
            else
            {
                //couldn't find match if q empty
                bExit = TRUE;
            }
        }
    }

    //If found, stitch left|right using c2d operations
    if (bFound)
    {
        C2D_STATUS c2d_status;
        C2D_OBJECT c2dObject[1];
        memset(c2dObject, 0x0, sizeof(c2dObject));
        unsigned int target_id = m_pBuffers[PPROC_GPU_BUFFER_OUT][pBufferOut->idx].c2dSurfaceId;

        PPROC_LOG(HIGH, "Combine %d | %d",
                pBufferOut->idx, pBufferRight->idx);

        c2dObject[0].surface_id = m_pBuffers[PPROC_GPU_BUFFER_RIGHT][pBufferRight->idx].c2dSurfaceId;
        c2dObject[0].config_mask = C2D_TARGET_RECT_BIT;
        //right rectangle offset by width
        c2dObject[0].target_rect.x = pBufferRight->bufferInfo.planes[0].width << 16;
        c2dObject[0].target_rect.y = 0;
        c2dObject[0].target_rect.width = pBufferRight->bufferInfo.planes[0].width << 16;
        c2dObject[0].target_rect.height = pBufferRight->bufferInfo.planes[0].height << 16;

        c2d_status = c2dDraw(target_id, C2D_TARGET_ROTATE_0, 0x0, 0, 0, c2dObject, 1);

        if (c2d_status != C2D_STATUS_OK)
        {
            c2d_status = c2dFinish(target_id);
        }

        //set output buf idx for pproc job
        pJob->bufOutIdx = pBufferOut->idx;

        //return right buffer
        ReturnBuffer(PPROC_GPU_BUFFER_RIGHT, pBufferRight->idx);

        //remove both buffers from Q
        m_bufsInFlight[PPROC_GPU_BUFFER_OUT].pop_front();
        m_bufsInFlight[PPROC_GPU_BUFFER_RIGHT].pop_front();

        //if failed, also return out buffer
        if (c2d_status != C2D_STATUS_OK)
        {
            PPROC_LOG(ERROR, "c2d merge failed with error %d", c2d_status);

            ReturnBuffer(PPROC_GPU_BUFFER_OUT, pBufferOut->idx);

            rc = CAMERA_EFAILED;
        }
    }
    else
    {
        //no match yet
        rc = CAMERA_ENEEDMORE;
    }

    return rc;
}

AisPProcGpuDeinterlaceSession::AisPProcGpuDeinterlaceSession(AisUsrCtxt* pUsrCtxt, AisProcChainType* pProcChain)
{
    m_pUsrCtxt = pUsrCtxt;
    memset(m_pBuffers, 0x0, sizeof(m_pBuffers));

    m_bufferlistIdx[PPROC_GPU_BUFFER_IN] = pProcChain->inBuflistId[0];
    m_bufferlistIdx[PPROC_GPU_BUFFER_OUT] = pProcChain->outBuflistId[0];
    MapBuffers(PPROC_GPU_BUFFER_IN, (AisPProcGpuFunction)pProcChain->pprocFunction);
    MapBuffers(PPROC_GPU_BUFFER_OUT, (AisPProcGpuFunction)pProcChain->pprocFunction);
}

AisPProcGpuDeinterlaceSession::~AisPProcGpuDeinterlaceSession()
{
    uint32 bufType;

    for (bufType = 0; bufType < PPROC_GPU_BUFFER_MAX; bufType++)
    {
        if (m_pBuffers[bufType])
        {
            uint32 numBuffers = m_pUsrCtxt->m_bufferList[m_bufferlistIdx[bufType]]->m_nBuffers;
            uint32 bufIdx;

            for (bufIdx = 0; bufIdx < numBuffers; bufIdx++)
            {
                c2dUnMapAddr(m_pBuffers[bufType][bufIdx].c2dPhysAddr[0]);
                c2dDestroySurface(m_pBuffers[bufType][bufIdx].c2dSurfaceId);
            }

            CameraFree(CAMERA_ALLOCATE_ID_UNASSIGNED, m_pBuffers[bufType]);
        }
    }
}

/**
 * Deinterlace ProcessEvent
 *
 * @brief Process new buffer
 */
CameraResult AisPProcGpuDeinterlaceSession::ProcessEvent(AisEventPProcJobType* pJob)
{
    CameraResult rc = CAMERA_SUCCESS;

    CameraLockMutex(m_pUsrCtxt->m_mutex);

    AisBufferList *pInBufferList = m_pUsrCtxt->m_bufferList[m_bufferlistIdx[PPROC_GPU_BUFFER_IN]];
    AisBuffer* inAisBuf = pInBufferList->GetBuffer(pJob->bufInIdx);
    if (inAisBuf == NULL)
    {
        PPROC_LOG(ERROR, "inAisBuf is null");
        CameraUnlockMutex(m_pUsrCtxt->m_mutex);
        rc = CAMERA_EFAILED;
        return rc;
    }
    qcarcam_field_t curField = GetFieldType(inAisBuf, pJob);

    // add frame to appropriate queue
    if (curField == QCARCAM_FIELD_EVEN)
    {
        m_bufsInFlight[PPROC_GPU_BUFFER_LEFT].push_back(inAisBuf);
    }
    else
    {
        m_bufsInFlight[PPROC_GPU_BUFFER_RIGHT].push_back(inAisBuf);
    }

    // attempt to deinterlace two frames with weaving
    if(!m_bufsInFlight[PPROC_GPU_BUFFER_LEFT].empty() &&
        !m_bufsInFlight[PPROC_GPU_BUFFER_RIGHT].empty())
    {
        rc = WeaveBuffers(pJob, curField);
    }
    else
    {
        // waiting for both odd and even frames
        rc = CAMERA_ENEEDMORE;
    }

    CameraUnlockMutex(m_pUsrCtxt->m_mutex);

    return rc;
}

CameraResult AisPProcGpuDeinterlaceSession::WeaveBuffers(AisEventPProcJobType* pJob, qcarcam_field_t curField)
{
    CameraResult rc = CAMERA_SUCCESS;

    // reserve output buffer
    AisBufferList *pOutBufferList = m_pUsrCtxt->m_bufferList[m_bufferlistIdx[PPROC_GPU_BUFFER_OUT]];
    rc = pOutBufferList->GetBuf(m_pUsrCtxt, pOutBufferList, &pJob->bufOutIdx);
    if (rc == CAMERA_SUCCESS)
    {
        AisBuffer* outAisBuf = pOutBufferList->GetBuffer(pJob->bufOutIdx);
        AisBuffer* evenAisBuf = m_bufsInFlight[PPROC_GPU_BUFFER_LEFT].front();
        AisBuffer* oddAisBuf = m_bufsInFlight[PPROC_GPU_BUFFER_RIGHT].front();
        if (outAisBuf == NULL)
        {
            PPROC_LOG(ERROR, "outAisBuf is null");
            rc = CAMERA_EFAILED;
            return rc;
        }

        C2D_STATUS c2d_status;
        C2D_OBJECT c2dObject[2];
        memset(c2dObject, 0x0, sizeof(c2dObject));
        unsigned int target_id = m_pBuffers[PPROC_GPU_BUFFER_OUT][outAisBuf->idx].c2dSurfaceId;

        // even frame
        c2dObject[0].surface_id = m_pBuffers[PPROC_GPU_BUFFER_IN][evenAisBuf->idx].c2dSurfaceId;
        c2dObject[0].config_mask = C2D_SOURCE_RECT_BIT | C2D_TARGET_RECT_BIT;
        c2dObject[0].source_rect.x = 0;
        c2dObject[0].source_rect.y = 0;
        c2dObject[0].source_rect.width = evenAisBuf->bufferInfo.planes[0].width << 16;
        c2dObject[0].source_rect.height = evenAisBuf->bufferInfo.planes[0].height << 16;
        c2dObject[0].target_rect.x = 0;
        c2dObject[0].target_rect.y = 0;
        c2dObject[0].target_rect.width = outAisBuf->bufferInfo.planes[0].width << 16;
        c2dObject[0].target_rect.height = (outAisBuf->bufferInfo.planes[0].height / 2) << 16;
        c2dObject[0].next = &c2dObject[1];

        // odd frame
        c2dObject[1].surface_id = m_pBuffers[PPROC_GPU_BUFFER_IN][oddAisBuf->idx].c2dSurfaceId;
        c2dObject[1].config_mask = C2D_SOURCE_RECT_BIT | C2D_TARGET_RECT_BIT;
        c2dObject[1].source_rect.x = 0;
        c2dObject[1].source_rect.y = 0;
        c2dObject[1].source_rect.width = oddAisBuf->bufferInfo.planes[0].width << 16;
        c2dObject[1].source_rect.height = oddAisBuf->bufferInfo.planes[0].height << 16;
        c2dObject[1].target_rect.x = outAisBuf->bufferInfo.planes[0].width << 16;
        c2dObject[1].target_rect.y = 0;
        c2dObject[1].target_rect.width = outAisBuf->bufferInfo.planes[0].width << 16;
        c2dObject[1].target_rect.height = (outAisBuf->bufferInfo.planes[0].height / 2) << 16;

        c2d_status = c2dDraw(target_id, C2D_TARGET_ROTATE_0, 0x0, 0, 0, c2dObject, 2);

        if (c2d_status == C2D_STATUS_OK)
        {
            c2d_status = c2dFinish(target_id);
        }

        if (c2d_status != C2D_STATUS_OK)
        {
            PPROC_LOG(ERROR, "c2dDraw | c2dFinish failed %d", c2d_status);
            rc = CAMERA_EFAILED;

            // return out buffer if failed
            ReturnBuffer(PPROC_GPU_BUFFER_OUT, outAisBuf->idx);
            PPROC_LOG(ERROR, "c2d deinterlace failed");
        }
        else
        {
            // set output buf idx for pproc job
            pJob->bufOutIdx = outAisBuf->idx;
            rc = CAMERA_SUCCESS;
        }

        // for 60fps weave, return older and opposite buffer, keep current buffer
        if (curField == QCARCAM_FIELD_EVEN)
        {
            ReturnBuffer(PPROC_GPU_BUFFER_IN, oddAisBuf->idx);
            m_bufsInFlight[PPROC_GPU_BUFFER_RIGHT].pop_front();
        }
        else
        {
            ReturnBuffer(PPROC_GPU_BUFFER_IN, evenAisBuf->idx);
            m_bufsInFlight[PPROC_GPU_BUFFER_LEFT].pop_front();
        }
    }
    else
    {
        PPROC_LOG(ERROR, "No free buffers (error %d), dropped frame!", rc);
        rc = CAMERA_EFAILED;
    }

    return rc;
}

qcarcam_field_t AisPProcGpuDeinterlaceSession::GetFieldType(AisBuffer* aisBuf, AisEventPProcJobType* pJob)
{
    qcarcam_field_t fieldType = QCARCAM_FIELD_ODD;

    if (m_pUsrCtxt->m_streams[pJob->streamIdx].inputCfg.inputModeInfo.interlaced)
    {
        // last row will be all 0x80 for odd frames
        volatile uint8* bufPtr = (uint8*)aisBuf->pVa + ((aisBuf->bufferInfo.planes[0].height - 1) * aisBuf->bufferInfo.planes[0].stride);
        for (uint32 px = 0; px < aisBuf->bufferInfo.planes[0].stride; px++)
        {
            if (bufPtr[px] != 0x80)
            {
                fieldType = QCARCAM_FIELD_EVEN;
                break;
            }
        }
    }
    else
    {
        if (pJob->frameInfo.seq_no % 2 == 0)
        {
            fieldType = QCARCAM_FIELD_EVEN;
        }
    }

    return fieldType;
}
