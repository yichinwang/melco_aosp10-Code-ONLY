/*!
 * Copyright (c) 2016-2019 Qualcomm Technologies, Inc.
 * All Rights Reserved.
 * Confidential and Proprietary - Qualcomm Technologies, Inc.
 */

#include "ais_buffer_manager.h"
#include "CameraPlatform.h"

/**
 * MapBuffers
 *
 * @brief Map buffers to a buffer_list
 *
 * @param pBufferList - buffer list to hold mapping
 * @param pQcarcamBuffers - buffers to map
 *
 * @return CameraResult
 */
CameraResult AisBufferManager::MapBuffers(AisBufferList* pBufferList,
        qcarcam_buffers_t* pQcarcamBuffers)
{
    CameraHwBlockType hwBlock = CAMERA_HWBLOCK_IFE;
    CameraResult rc = CAMERA_SUCCESS;
    int i = 0;

    pBufferList->m_colorFmt = pQcarcamBuffers->color_fmt;
    pBufferList->m_width = pQcarcamBuffers->buffers[0].planes[0].width;
    pBufferList->m_height = pQcarcamBuffers->buffers[0].planes[0].height;

    for (i = 0; i < (int)pQcarcamBuffers->n_buffers; i++)
    {
        AisBuffer* pBuffer = &pBufferList->m_pBuffers[i];

        pBuffer->idx = i;
        pBuffer->pMemHndl = pQcarcamBuffers->buffers[i].planes[0].p_buf;
        pBuffer->colorFmt = pQcarcamBuffers->color_fmt;

        pBuffer->flags = pQcarcamBuffers->flags ? CAMERA_BUFFER_FLAG_HNDL : 0;

        pBuffer->size = pQcarcamBuffers->buffers[i].planes[0].size;
        if (pQcarcamBuffers->buffers[i].n_planes <= QCARCAM_MAX_NUM_PLANES)
        {
            for (uint32 j = 1; j < pQcarcamBuffers->buffers[i].n_planes; ++j)
            {
                pBuffer->size += pQcarcamBuffers->buffers[i].planes[j].size;
            }
        }

        AIS_LOG(ENGINE, MED, "Mapping %d (%p %d)", i, pBuffer->pMemHndl, pBuffer->size);

        rc = CameraBufferMap(pBuffer, pBuffer->flags, 0x0, &hwBlock, 1);

        if (CAMERA_SUCCESS != rc)
        {
            AIS_LOG(ENGINE, ERROR, "Failed to smmu map buffer idx %d (%p %d)", i, pBuffer->pMemHndl, pBuffer->size);
            /*cleanup by unmapping previously mapped buffers*/

            while (i > 0)
            {
                i--;
                CameraBufferUnmap(&pBufferList->m_pBuffers[i]);
            }
            std_memset(pBufferList->m_pBuffers, 0x0, sizeof(pBufferList->m_pBuffers));
            rc = CAMERA_EFAILED;
            break;
        }

        pBuffer->bufferInfo = pQcarcamBuffers->buffers[i];
        pBuffer->pDa = CameraBufferGetDeviceAddress(pBuffer, hwBlock);
        pBuffer->isInternal = FALSE;
        pBuffer->state = AIS_BUFFER_INITIALIZED;
    }

    if (CAMERA_SUCCESS == rc)
    {
        pBufferList->m_nBuffers = pQcarcamBuffers->n_buffers;
        AIS_LOG(ENGINE, HIGH, "Successfully mapped %d buffers", pBufferList->m_nBuffers);
    }

    return rc;
}

/**
 * UnmapBuffers
 *
 * @brief UnMap buffers from  buffer list
 *
 * @param pBufferList
 *
 * @return CameraResult
 */
CameraResult AisBufferManager::UnmapBuffers(AisBufferList* pBufferList)
{
    uint32 i = 0;

    for (i = 0; i < pBufferList->m_nBuffers; i++)
    {
        CameraBufferUnmap(&pBufferList->m_pBuffers[i]);
    }
    std_memset(pBufferList->m_pBuffers, 0x0, sizeof(pBufferList->m_pBuffers));
    pBufferList->m_nBuffers = 0;

    return CAMERA_SUCCESS;
}
