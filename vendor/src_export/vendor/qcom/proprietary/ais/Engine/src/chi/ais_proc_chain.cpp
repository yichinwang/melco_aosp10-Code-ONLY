/*!
 * Copyright (c) 2016-2020 Qualcomm Technologies, Inc.
 * All Rights Reserved.
 * Confidential and Proprietary - Qualcomm Technologies, Inc.
 */

#include <stdlib.h>
#include <stdio.h>
#include <string.h>

#include "ais_i.h"
#include "ais_engine.h"
#include "ais_ife_configurer.h"
#include "ais_proc_chain_def.h"
#include "ais_pproc_framesync.h"

#include "CameraPlatform.h"


//////////////////////////////////////////////////////////////////////////////////
/// MACRO DEFINITIONS
//////////////////////////////////////////////////////////////////////////////////

//////////////////////////////////////////////////////////////////////////////////
/// TYPE DEFINITIONS
//////////////////////////////////////////////////////////////////////////////////


//////////////////////////////////////////////////////////////////////////////////
/// FORWARD DECLARE FUNCTIONS
//////////////////////////////////////////////////////////////////////////////////

//////////////////////////////////////////////////////////////////////////////////
/// GLOBAL VARIABLES
//////////////////////////////////////////////////////////////////////////////////


//////////////////////////////////////////////////////////////////////////////////
/// FUNCTIONS
//////////////////////////////////////////////////////////////////////////////////
class AisProcChainManagerPrivate : public AisProcChainManager
{
public:
    AisProcChainManagerPrivate() {
        memset(m_pPProc, 0x0, sizeof(m_pPProc));
    }

    virtual CameraResult Init(void);
    virtual CameraResult Deinit(void);

    virtual CameraResult GetProcChain(AisUsrCtxt* pUsrCtxt);

    virtual AisPProc* GetPProc(AisPProcIdType id)
    {
        return (id < AIS_PPROC_MAX) ? m_pPProc[id] : nullptr;
    }

private:
    AisPProc* m_pPProc[AIS_PPROC_MAX];
};


///@brief AisProcChainManager singleton
AisProcChainManager* AisProcChainManager::m_pProcChainManagerInstance = nullptr;

AisProcChainManager* AisProcChainManager::GetInstance()
{
    if(m_pProcChainManagerInstance == nullptr)
    {
        m_pProcChainManagerInstance = new AisProcChainManagerPrivate();
    }

    return m_pProcChainManagerInstance;
}

void AisProcChainManager::DestroyInstance()
{
    if(m_pProcChainManagerInstance != nullptr)
    {
        delete m_pProcChainManagerInstance;
        m_pProcChainManagerInstance = nullptr;
    }
}

CameraResult AisProcChainManagerPrivate::Init(void)
{
    CameraResult rc = CAMERA_SUCCESS;
    uint32 i;

    m_pPProc[AIS_PPROC_USR_DONE] = AisPProcUsrDone::Create();
    m_pPProc[AIS_PPROC_ISP] = AisPProcIsp::Create();
    m_pPProc[AIS_PPROC_GPU] = AisPProcGpu::Create();
    m_pPProc[AIS_PPROC_FRAMESYNC] = AisPprocFrameSync::Create();

    for (i = 0; i < AIS_PPROC_MAX; i++)
    {
        if (!m_pPProc[i])
        {
            AIS_LOG(PPROC_MGR, FATAL, "Failed to create PPROC %d", i);
            rc = CAMERA_EFAILED;
            break;
        }
    }

    return rc;
}

CameraResult AisProcChainManagerPrivate::Deinit(void)
{
    AisPProcUsrDone::Destroy();
    AisPProcIsp::Destroy();
    AisPProcGpu::Destroy();
    AisPprocFrameSync::Destroy();

    DestroyInstance();

    return CAMERA_SUCCESS;
}

CameraResult AisProcChainManagerPrivate::GetProcChain(AisUsrCtxt* pUsrCtxt)
{
    CameraResult rc = CAMERA_SUCCESS;
    uint32 i;

    if (pUsrCtxt->m_opMode >= QCARCAM_OPMODE_MAX)
    {
        AIS_LOG(PPROC_MGR, ERROR, "Invalid operation mode %d", pUsrCtxt->m_opMode);
        rc = CAMERA_EFAILED;
    }
    else
    {
        pUsrCtxt->m_pProcChainDef = g_ProcChainDefs[pUsrCtxt->m_opMode];
        if (pUsrCtxt->m_pProcChainDef == NULL)
        {
            AIS_LOG(PPROC_MGR, ERROR, "No proc chain assigned to opMode %d", pUsrCtxt->m_opMode);
            rc = CAMERA_EFAILED;
        }
        else
        {
            //fill pNode
            for (i = 0; i < pUsrCtxt->m_pProcChainDef->nProc; i++)
            {
                pUsrCtxt->m_pProcChainDef->pProcChain[i].pPProc = m_pPProc[pUsrCtxt->m_pProcChainDef->pProcChain[i].id];
            }
        }
    }

    return rc;
}

/**
 * GetBufferDefault
 *
 * @brief Default get_buf implementation. Find first available buffer index and return it
 *
 * @param pUsrCtxt
 * @param pBufferList
 * @param [out] idx - available buffer index
 *
 * @return CameraResult
 */
static CameraResult GetBufferDefault(AisUsrCtxt* pUsrCtxt, AisBufferList* pBufferList, uint32* idx)
{
    CameraResult rc = CAMERA_ENOMORE;
    uint32 i = 0;

    pBufferList->Lock();
    for (i = 0; i < pBufferList->m_nBuffers; i++)
    {
        if (pBufferList->m_pBuffers[i].state == AIS_BUFFER_INITIALIZED)
        {
            pBufferList->m_pBuffers[i].state = AIS_USER_ACQUIRED;
            *idx = i;
            rc = CAMERA_SUCCESS;
            break;
        }
    }
    pBufferList->Unlock();

    return rc;
}

/**
 * PutBufferDefault
 *
 * @brief Default put_buf implementation. Set buffer to available
 *
 * @param pUsrCtxt
 * @param pBufferList
 * @param idx - buffer index
 *
 * @return CameraResult
 */
static CameraResult PutBufferDefault(AisUsrCtxt* pUsrCtxt, AisBufferList* pBufferList, uint32 idx)
{
    return pBufferList->SetBufferState(idx, AIS_BUFFER_INITIALIZED);
}

/**
 * BuflistDeqIfe
 *
 * @return CameraResult
 */
static CameraResult BuflistDeqIfe(AisUsrCtxt* pUsrCtxt, AisBufferList* pBufferList, uint32* idx)
{
    return CAMERA_EUNSUPPORTED;
}

/**
 * BuflistEnqIfe
 *
 * @brief Enqueue buffer to VFE
 *
 * @return CameraResult
 */
static CameraResult BuflistEnqIfe(AisUsrCtxt* pUsrCtxt, AisBufferList* pBufferList, uint32 idx)
{
    CameraResult rc = CAMERA_EBADSTATE;

    AisBuffer* pBuffer = pBufferList->GetBuffer(idx);
    if (!pBuffer)
    {
        AIS_LOG(PPROC_MGR, ERROR, "No Buffer %d in buffer list %d", idx, pBufferList->m_id);
        return CAMERA_EBADPARM;
    }

    AisBufferStateType current_state = pBuffer->state;
    if (current_state == AIS_USER_ACQUIRED || current_state == AIS_BUFFER_INITIALIZED)
    {
        rc = AisIFEConfigurer::GetInstance()->QueueBuffer(pUsrCtxt, pBufferList->m_id, pBuffer);
        if( rc != CAMERA_SUCCESS)
        {
            AIS_LOG(PPROC_MGR, ERROR, "queue_buffer fail %u", idx);
        }
    }
    else
    {
        AIS_LOG(PPROC_MGR, ERROR, "buffer %d is not in good state %u", idx, current_state);
    }

    return rc;
}

#ifndef BYPASS_GPU
/**
 * BuflistEnqGpu
 *
 * @brief Enqueue buffer done to gpu queue
 *
 * @return CameraResult
 */
static CameraResult BuflistEnqGpu(AisUsrCtxt* pUsrCtxt, AisBufferList* pBufferList, uint32 idx)
{
    /*just return it to the pool*/
    AIS_LOG(PPROC_MGR, LOW, "buffer list %p %u", pBufferList, idx);
    return pBufferList->SetBufferState(idx, AIS_BUFFER_INITIALIZED);
}
#endif


/**
 * get_fmt_component_pp
 *
 * @brief Helper function that returns number of channels components per pixel
 * for a qcarcam color format.
 *
 * @param fmt - qcarcam_color_fmt_t
 *
 * @return number of color channels per pixel
 */
static uint32 get_fmt_component_pp(qcarcam_color_fmt_t fmt)
{
    qcarcam_color_pattern_t pattern = (qcarcam_color_pattern_t)QCARCAM_COLOR_GET_PATTERN(fmt);
    uint32 component_pp = 1;

    switch(pattern)
    {
        case QCARCAM_RAW:
        case QCARCAM_BAYER_GBRG:
        case QCARCAM_BAYER_GRBG:
        case QCARCAM_BAYER_RGGB:
        case QCARCAM_BAYER_BGGR:
        {
            component_pp = 1;
            break;
        }
        case QCARCAM_YUV_YUYV:
        case QCARCAM_YUV_YVYU:
        case QCARCAM_YUV_UYVY:
        case QCARCAM_YUV_VYUY:
        {
            component_pp = 2;
            break;
        }
        case QCARCAM_RGB:
        {
            component_pp = 3;
            break;
        }
        default:
            AIS_LOG(PPROC_MGR, ERROR, "unsupported color format %d use default 1 byte pp", fmt);
            break;
    }

    return component_pp;
}

/**
 * get_qwords_per_line
 *
 * @brief Number of qwords per line for a qcarcam color format and width.
 *
 * @param width
 * @param fmt - qcarcam_color_fmt_t
 *
 * @return number of qwords per line
 */
uint32 get_qwords_per_line(uint32 width, qcarcam_color_fmt_t fmt)
{
    qcarcam_color_bitdepth_t bitdepth = (qcarcam_color_bitdepth_t)QCARCAM_COLOR_GET_BITDEPTH(fmt);
    uint32 M, N;

    switch(bitdepth)
    {
        case QCARCAM_BITDEPTH_8:
        {
            M = 1;
            N = 32;
            break;
        }
        case QCARCAM_BITDEPTH_10:
        {
            M = 5;
            N = 128;
            break;
        }
        case QCARCAM_BITDEPTH_12:
        {
            M = 3;
            N = 64;
            break;
        }
        default:
            AIS_LOG(PPROC_MGR, ERROR, "unsupported color format %d use default MIPI8", fmt);
            M = 1;
            N = 32;
            break;
    }

    return (width * get_fmt_component_pp(fmt) * M + (N-1)) / N;
}

/**
 * get_bytes_per_line
 *
 * @brief Number of bytes per line for a qcarcam color format and width.
 *
 * @param width
 * @param fmt - qcarcam_color_fmt_t
 *
 * @return number of bytes per line
 */
static uint32 get_bytes_per_line(uint32 width, qcarcam_color_fmt_t fmt)
{
    qcarcam_color_bitdepth_t bitdepth = (qcarcam_color_bitdepth_t)QCARCAM_COLOR_GET_BITDEPTH(fmt);
    qcarcam_color_pack_t pack = QCARCAM_COLOR_GET_PACK(fmt);
    uint32 M, N;

    if (QCARCAM_PACK_MIPI == pack)
    {
    switch(bitdepth)
    {
        case QCARCAM_BITDEPTH_8:
        {
            M = 1;
            N = 1;
            break;
        }
        case QCARCAM_BITDEPTH_10:
        {
            M = 5;
            N = 4;
            break;
        }
        case QCARCAM_BITDEPTH_12:
        {
            M = 3;
            N = 2;
            break;
        }
        case QCARCAM_BITDEPTH_14:
        {
            M = 7;
            N = 4;
            break;
        }
        case QCARCAM_BITDEPTH_16:
        {
            M = 2;
            N = 1;
            break;
        }
        case QCARCAM_BITDEPTH_20:
        {
            M = 5;
            N = 2;
            break;
        }
        default:
            AIS_LOG(PPROC_MGR, ERROR, "unsupported color format 0x%x use default MIPI8", fmt);
            M = 1;
            N = 1;
            break;
    }

        return (width * get_fmt_component_pp(fmt) * M + (N-1)) / N;
    }
    else if (QCARCAM_PACK_PLAIN8 == pack)
    {
        return width * get_fmt_component_pp(fmt);
    }
    else if (QCARCAM_PACK_PLAIN16 == pack)
    {
        //2Bytes per pixel
        return width * get_fmt_component_pp(fmt) * 2;
    }
    else if (QCARCAM_PACK_PLAIN32 == pack)
    {
        //4Bytes per pixel
        return width * get_fmt_component_pp(fmt) * 4;
    }
    else if (QCARCAM_PACK_FOURCC == pack)
    {
        return width * get_fmt_component_pp(fmt);
    }

    AIS_LOG(PPROC_MGR, ERROR, "Unsupported color format 0x%x", fmt);
    return width * get_fmt_component_pp(fmt);
}


static CameraResult BuflistAllocDefault(AisUsrCtxt* pUsrCtxt, AisBuflistDefType* pBuflistDef)
{
    CameraResult rc = CAMERA_SUCCESS;
    CameraHwBlockType hwBlock = CAMERA_HWBLOCK_IFE;
    AisBufferList* pBufferList = pUsrCtxt->m_bufferList[pBuflistDef->id];
    AisBuflistAllocParams*  pAllocParam = &pBuflistDef->allocParams;
    uint32 i = 0;
    int size = 0;

    switch (pAllocParam->allocType)
    {
    case AIS_BUFLIST_ALLOC_MATCH_INPUT:
    case AIS_BUFLIST_ALLOC_MATCH_INPUT_SIZE:
    {
        AisInputModeInfoType* pInputModeInfo = NULL;

        for (uint32 stream = 0; stream < pUsrCtxt->m_numStreams; stream++)
        {
            if (pUsrCtxt->m_streams[stream].resources.ife_stream.buffer_list_idx == pBuflistDef->id)
            {
                pInputModeInfo = &pUsrCtxt->m_streams[stream].inputCfg.inputModeInfo;
            }
        }

        if (!pInputModeInfo)
        {
            AIS_LOG(PPROC_MGR, HIGH, "Could not find ife stream for bufferlist %d, will match stream 0", pBuflistDef->id);
            pInputModeInfo = &pUsrCtxt->m_streams[0].inputCfg.inputModeInfo;
        }

        if (AIS_BUFLIST_ALLOC_MATCH_INPUT == pAllocParam->allocType)
        {
            pAllocParam->fmt = pInputModeInfo->fmt;
        }

        pAllocParam->width = pInputModeInfo->width;
        pAllocParam->height = pInputModeInfo->height;
        pAllocParam->stride = get_bytes_per_line(pAllocParam->width, pAllocParam->fmt);
        break;
    }
    case AIS_BUFLIST_ALLOC_MATCH_BUFLIST:
    {
        if (pAllocParam->matchBuflistId < AIS_BUFLIST_MAX)
        {
            AisBufferList* pMatchBufferList = pUsrCtxt->m_bufferList[pAllocParam->matchBuflistId];
            if (pMatchBufferList)
            {
                pAllocParam->fmt = pMatchBufferList->m_colorFmt;
                pAllocParam->width = pMatchBufferList->m_width;
                pAllocParam->height = pMatchBufferList->m_height;
                pAllocParam->stride = CAM_ALIGN_SIZE(get_bytes_per_line(pAllocParam->width, pAllocParam->fmt), 64);
            }
            else
            {
                rc = CAMERA_EBADPARM;
            }
        }
        else
        {
            rc = CAMERA_EBADPARM;
        }
        break;
    }
    case AIS_BUFLIST_ALLOC_FIXED:
    {
        /*Do nothing*/
        break;
    }
    case AIS_BUFLIST_ALLOC_QUERY:
    default:
        rc = CAMERA_EBADPARM;
        break;
    }

    if (rc != CAMERA_SUCCESS)
    {
        AIS_LOG(PPROC_MGR, ERROR, "op_mode(%d) bufferlist(%d) failed(%d) to parse internal params",
            pUsrCtxt->m_opMode, pBuflistDef->id, rc);
        return rc;
    }

    size = pAllocParam->height * pAllocParam->stride;

    pBufferList->m_colorFmt = pAllocParam->fmt;
    pBufferList->m_width = pAllocParam->width;
    pBufferList->m_height = pAllocParam->height;

    AIS_LOG(PPROC_MGR, HIGH, "fmt 0x%08x stride %d width %d height %d",
        pAllocParam->fmt, pAllocParam->stride, pAllocParam->width, pAllocParam->height);

    pBufferList->m_nBuffers = pBufferList->m_maxBuffers;
    for (i = 0; i < pBufferList->m_nBuffers; i++)
    {
        AisBuffer* pBuffer = &pBufferList->m_pBuffers[i];

        pBuffer->bufferInfo.planes[0].width = pAllocParam->width;
        pBuffer->bufferInfo.planes[0].height = pAllocParam->height;
        pBuffer->bufferInfo.planes[0].stride = pAllocParam->stride;
        pBuffer->bufferInfo.planes[0].size = size;
        pBuffer->bufferInfo.n_planes = 1;

        pBuffer->idx = i;
        pBuffer->size = size;

        rc = CameraBufferAlloc(pBuffer,
            CAMERA_BUFFER_FLAG_CONTIGOUS,
            CAMERA_BUFFER_ALIGN_4K,
            &hwBlock, 1);

        if (CAMERA_SUCCESS == rc)
        {
            pBuffer->state = AIS_BUFFER_INITIALIZED;
        }
        else
        {
            while (i > 0)
            {
                i--;
                CameraBufferFree(&pBufferList->m_pBuffers[i]);
                memset(&pBufferList->m_pBuffers[i], 0x0, sizeof(pBufferList->m_pBuffers[i]));
            }
            pBufferList->m_nBuffers = 0;
            break;
        }
    }

    AIS_LOG(PPROC_MGR, LOW, "op_mode %d allocated %d internal buffers rc = %d",
        pUsrCtxt->m_opMode, pBufferList->m_nBuffers, rc);

    return rc;
}

