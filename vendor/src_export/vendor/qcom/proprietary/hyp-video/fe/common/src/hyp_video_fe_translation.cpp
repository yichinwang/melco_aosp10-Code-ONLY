/*===========================================================================

*//** @file hyp_video_fe_translation.c
This file implements message translation between video FE and habmm

Copyright (c) 2016-2019 Qualcomm Technologies, Inc.
All Rights Reserved.
Confidential and Proprietary - Qualcomm Technologies, Inc.

*//*========================================================================*/
/*===========================================================================
                             Edit History

$Header: $

when(mm/dd/yy)     who         what, where, why
-------------      --------    -------------------------------------------------------
07/18/19           sm          Update logging for more info on errors
06/17/19           sm          Check for output2 for multi-stream usecases and log cleanup
05/30/19           sm          Add support for hab export using ion fd
03/06/19           rz          Handle decoder output dynamic map/unmap/export/unexport buffers
01/30/19           rz          Add decoder dynamic input buffer mode
10/30/18           sm          Clear cached buffers on stream off to handle multistream playback
01/18/18           sm          Add support for passthrough mode feature
11/29/17           sm          Add support for video input interrupts handling
07/25/17           sm          Fix issues with dynamic allocation mode
06/28/17           aw          Unify and update all logs in hyp-video
06/23/17           sm          Streamline hypervisor context structure and definitions
05/08/17           sm          Update for new hyp-video architecture
04/03/17           sm          Add support for Video input FE-BE
02/02/17           hl          Support video encode
01/30/17           sm          Update BE-FE message passing
08/16/16           rz          Dynamically loading hab library
07/27/16           rz          Initialize buffer address in HYPVIDEO_MSGRESP_EVENT
07/26/16           rz          Handle contiguous memory mapping for QNX OMX
07/15/16           hl          Add code to support LA target
07/08/16           hl          Isolate video data from ioctl
06/22/16           henryl      Add dynamic buffer mode support
06/20/16           henryl      Clean up and add error messages
06/09/16           henryl      Add support linux hypervisor for non-contiguous metadata
06/01/16           hl          Add FE and BE to support Hypervisor interface

============================================================================*/
#include "hyp_vidc_inf.h"
#include "hyp_vidc_types.h"
#include "hyp_buffer_manager.h"
#include "hyp_videopriv.h"
#include "hyp_video.h"
#include "hyp_video_fe_translation.h"
#include "hyp_debug.h"

/**===========================================================================

FUNCTION get_meta_data_type

@brief  Get meta data type from buffer type

@param [in] buffer type

@dependencies
  None

@return
  Returns meta data buffer type

===========================================================================*/
static vidc_buffer_type get_meta_data_type(vidc_buffer_type buf_type)
{
    vidc_buffer_type meta_buf_type = VIDC_BUFFER_UNUSED;

    switch(buf_type)
    {
    case VIDC_BUFFER_INPUT:
        meta_buf_type = VIDC_BUFFER_METADATA_INPUT;
        break;
    case VIDC_BUFFER_OUTPUT:
        meta_buf_type = VIDC_BUFFER_METADATA_OUTPUT;
        break;
    case VIDC_BUFFER_OUTPUT2:
        meta_buf_type = VIDC_BUFFER_METADATA_OUTPUT2;
        break;
    default:
        meta_buf_type = VIDC_BUFFER_UNUSED;
    }

    return meta_buf_type;
}

/**===========================================================================

FUNCTION translate_hvfe_to_habmm

@brief  Translate message from hypervisor FE to HAB

@param [in] hypv session pointer
@param [in] msg id
@param [in] input buffer pointer
@param [in] input buffer size
@param [out] output buffer pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type translate_hvfe_to_habmm(hypv_session_t* hypv_session, int msg_id,
                                         void* aInBuf, int nInSize, void* aOutBuf)
{
    vidc_buffer_info_64b_type* pCmdBuffer64b;
    vidc_buffer_info_type* pCmdBuffer;
    hypv_status_type rc = HYPV_STATUS_SUCCESS;

    if ((VIDEO_SESSION_DECODE == hypv_session->video_session) ||
        (VIDEO_SESSION_ENCODE == hypv_session->video_session))
    {
        switch (msg_id)
        {
        case VIDC_PING_GET_CALLBACK:
            {
                vidc_drv_msg_info_type *pMsgInfo;
                vidc_drv_msg_info_64b_type *pMsgInfo64;
                hypv_map_entry_t *find_entry;
                pMsgInfo = (vidc_drv_msg_info_type *)aInBuf;
                pMsgInfo64 = (vidc_drv_msg_info_64b_type *)aOutBuf;
                HABMM_MEMSET(pMsgInfo64, 0, sizeof(vidc_drv_msg_info_64b_type));
                find_entry = hypv_map_to_lookup(&hypv_session->lookup_queue, pMsgInfo->payload.frame_data.frame_addr);
                if (NULL == find_entry)
                {
                    rc = HYPV_STATUS_FAIL;
                    HYP_VIDEO_MSG_ERROR("failed to find an entry node. msg id %d frame addr %p",
                                         msg_id, pMsgInfo->payload.frame_data.frame_addr);
                }
                else
                {
                    pMsgInfo64->payload.frame_data.frame_addr = (uint64)find_entry->bufferid;
                }
                if (rc == HYPV_STATUS_SUCCESS)
                {
                    if (pMsgInfo->payload.frame_data.non_contiguous_metadata && 0 != pMsgInfo->payload.frame_data.metadata_addr)
                    {
                        find_entry = hypv_map_to_lookup(&hypv_session->lookup_queue, pMsgInfo->payload.frame_data.metadata_addr);
                        if (NULL == find_entry)
                        {
                            rc = HYPV_STATUS_FAIL;
                            HYP_VIDEO_MSG_ERROR("failed to find an entry node. msg id %d metadata addr %p",
                                                 msg_id, pMsgInfo->payload.frame_data.metadata_addr);
                        }
                        else
                        {
                            pMsgInfo64->payload.frame_data.metadata_addr = (uint64)find_entry->bufferid;
                        }
                    }
                }
                if (rc == HYPV_STATUS_SUCCESS)
                {
                    pMsgInfo64->status = ( pMsgInfo->status == VIDC_ERR_NONE ) ? HYPV_STATUS_SUCCESS : HYPV_STATUS_FAIL ;
                    pMsgInfo64->event_type = pMsgInfo->event_type;
                    pMsgInfo64->payload.frame_data.data_len = pMsgInfo->payload.frame_data.data_len;
                    pMsgInfo64->payload.frame_data.frm_clnt_data = pMsgInfo->payload.frame_data.frm_clnt_data;
                    pMsgInfo64->payload.frame_data.data_len = pMsgInfo->payload.frame_data.data_len;
                    pMsgInfo64->payload.frame_data.flags = pMsgInfo->payload.frame_data.flags;
                }
                break;
            }
        case VIDC_IOCTL_ALLOCATE_BUFFER:
            {
                pCmdBuffer = (vidc_buffer_info_type*)aInBuf;
                pCmdBuffer64b = (vidc_buffer_info_64b_type*)aOutBuf;
                HABMM_MEMSET(pCmdBuffer64b, 0, sizeof(vidc_buffer_info_64b_type));
                pCmdBuffer64b->buf_size = pCmdBuffer->buf_size;
                pCmdBuffer64b->buf_type = pCmdBuffer->buf_type;
                pCmdBuffer64b->contiguous = pCmdBuffer->contiguous;
                pCmdBuffer64b->extradata_buf_size = pCmdBuffer->extradata_buf_size;
                break;
            }
        case VIDC_IOCTL_SET_BUFFER:
            {
                uint32 export_id = 0;

                pCmdBuffer = (vidc_buffer_info_type*)aInBuf;
                pCmdBuffer64b = (vidc_buffer_info_64b_type*)aOutBuf;
                HABMM_MEMSET(pCmdBuffer64b, 0, sizeof(vidc_buffer_info_64b_type));
                if (pCmdBuffer->contiguous)
                {
                   /** Obtain export id for the data buffer */
                   export_id = hypv_map_add_to_remote(&hypv_session->habmm_if,
                                        &hypv_session->lookup_queue,
                                        hypv_session->habmm_handle/*habmm handle*/,
                                        pCmdBuffer->buf_addr,
                                        pCmdBuffer->buf_size + pCmdBuffer->extradata_buf_size,
                                        pCmdBuffer->buf_type);

                   if (0 == export_id)
                   {
                       rc = HYPV_STATUS_FAIL;
                       HYP_VIDEO_MSG_ERROR("failed to obtain export id. msg id %d buf addr %p",
                                            msg_id, pCmdBuffer->buf_addr);
                   }
                   else
                   {
                       pCmdBuffer64b->buf_addr = (uint64)export_id;
                   }

                }
                else
                {
                   /** Obtain export id for the data buffer */
                   export_id = hypv_map_add_to_remote(&hypv_session->habmm_if,
                                             &hypv_session->lookup_queue,
                                             hypv_session->habmm_handle/*habmm handle*/,
                                             pCmdBuffer->buf_addr,
                                             pCmdBuffer->buf_size,
                                             pCmdBuffer->buf_type);

                   if (0 == export_id)
                   {
                       rc = HYPV_STATUS_FAIL;
                       HYP_VIDEO_MSG_ERROR("failed to export.msg id 0x%x addr %p size %d buf type 0x%x",
                                            msg_id, pCmdBuffer->buf_addr,
                                            pCmdBuffer->buf_size, pCmdBuffer->buf_type);
                   }
                   else
                   {
                       pCmdBuffer64b->buf_addr = (uint64)export_id;
                   }

                   /** Obtain export id for the extradata */
                   vidc_buffer_type meta_buf_type = get_meta_data_type(pCmdBuffer->buf_type);

                   if (0 != pCmdBuffer->extradata_buf_addr)
                   {
                       export_id = hypv_map_add_to_remote(&hypv_session->habmm_if,
                                               &hypv_session->lookup_queue,
                                               hypv_session->habmm_handle/*habmm handle*/,
                                               pCmdBuffer->extradata_buf_addr/*user extradata buffer va*/,
                                               pCmdBuffer->extradata_buf_size,
                                               meta_buf_type);
                       if (0 == export_id)
                       {
                           rc = HYPV_STATUS_FAIL;
                           HYP_VIDEO_MSG_ERROR("failed to export meta.msg id x%x addr %p size %d buf type 0x%x",
                                                msg_id, pCmdBuffer->extradata_buf_addr,
                                                pCmdBuffer->extradata_buf_size, meta_buf_type);
                       }
                       else
                       {
                           pCmdBuffer64b->extradata_buf_addr = (uint64)export_id;
                       }
                   }
                }

                pCmdBuffer64b->buf_size = pCmdBuffer->buf_size;
                pCmdBuffer64b->buf_type = pCmdBuffer->buf_type;
                pCmdBuffer64b->contiguous = pCmdBuffer->contiguous;
                pCmdBuffer64b->extradata_buf_size = pCmdBuffer->extradata_buf_size;

                break;
            }

        case VIDC_IOCTL_FREE_BUFFER:
            {
                hypv_map_entry_t *find_entry = NULL;

                pCmdBuffer = (vidc_buffer_info_type*)aInBuf;
                pCmdBuffer64b = (vidc_buffer_info_64b_type*)aOutBuf;
                HABMM_MEMSET(pCmdBuffer64b, 0, sizeof(vidc_buffer_info_64b_type));

                /** Obtain virtual address for the data buffer */
                find_entry = hypv_map_to_lookup(&hypv_session->lookup_queue, pCmdBuffer->buf_addr);
                if (NULL == find_entry)
                {
                    if ( VIDC_BUFFER_OUTPUT == pCmdBuffer->buf_type ||
                         VIDC_BUFFER_OUTPUT2 == pCmdBuffer->buf_type ||
                         VIDC_BUFFER_INPUT == pCmdBuffer->buf_type )
                    {
                        pCmdBuffer64b->buf_type = pCmdBuffer->buf_type;
                    }
                    else
                    {
                        rc = HYPV_STATUS_FAIL;
                        HYP_VIDEO_MSG_ERROR("failed to find mapped entry node. msg id %d buf addr %p",
                                             msg_id, pCmdBuffer->buf_addr);
                    }
                }
                else
                {
                    pCmdBuffer64b->buf_addr = (uint64)find_entry->bufferid;
                    if (!pCmdBuffer64b->contiguous && 0 != pCmdBuffer->extradata_buf_addr)
                    {
                        /** Obtain virtual address for the extradata buffer */
                        find_entry = hypv_map_to_lookup(&hypv_session->lookup_queue, pCmdBuffer->extradata_buf_addr);
                        if (NULL == find_entry)
                        {
                            rc = HYPV_STATUS_FAIL;
                            HYP_VIDEO_MSG_ERROR("failed to find mapped entry node. msg id %d extradata %p",
                                                 msg_id, pCmdBuffer->extradata_buf_addr);
                        }
                        else
                        {
                            pCmdBuffer64b->extradata_buf_addr = (uint64)find_entry->bufferid;
                        }
                    }
                    pCmdBuffer64b->buf_size = pCmdBuffer->buf_size;
                    pCmdBuffer64b->buf_type = pCmdBuffer->buf_type;
                    pCmdBuffer64b->contiguous = pCmdBuffer->contiguous;
                    pCmdBuffer64b->extradata_buf_size = pCmdBuffer->extradata_buf_size;
                }
                break;
            }
        case VIDC_IOCTL_EMPTY_INPUT_BUFFER:
        case VIDC_IOCTL_FILL_OUTPUT_BUFFER:
            {
                vidc_frame_data_64b_type* pCmdBuffer64b;
                vidc_frame_data_type* pCmdBuffer;
                uint32 export_id = 0;

                pCmdBuffer = (vidc_frame_data_type*)aInBuf;
                pCmdBuffer64b = (vidc_frame_data_64b_type*)aOutBuf;
                HABMM_MEMSET(pCmdBuffer64b, 0, sizeof(vidc_frame_data_64b_type));

                /* Frame buffer */
                // handle the dynamic buffer mode such that the buffer has not been mapped before
                export_id = hypv_map_add_to_remote(&hypv_session->habmm_if,
                                                &hypv_session->lookup_queue,
                                                hypv_session->habmm_handle,
                                                pCmdBuffer->frame_addr,
                                                pCmdBuffer->alloc_len,
                                                pCmdBuffer->buf_type);
                if (0 == export_id)
                {
                   rc = HYPV_STATUS_FAIL;
                   HYP_VIDEO_MSG_ERROR("failed to export.msg id 0x%x addr %p size %d buf type 0x%x",
                                        msg_id, pCmdBuffer->frame_addr,
                                        pCmdBuffer->alloc_len, pCmdBuffer->buf_type);
                }
                else
                {
                   pCmdBuffer64b->frame_addr = (uint64)export_id;
                }

                if (rc == HYPV_STATUS_SUCCESS)
                {
                    /* Metadata buffer */
                    if (pCmdBuffer->non_contiguous_metadata && 0 != pCmdBuffer->metadata_addr)
                    {
                       vidc_buffer_type meta_buf_type = get_meta_data_type(pCmdBuffer->buf_type);

                       // handle the dynamic buffer mode such that the buffer has not been mapped before
                       export_id = hypv_map_add_to_remote(&hypv_session->habmm_if,
                                                       &hypv_session->lookup_queue,
                                                       hypv_session->habmm_handle,
                                                       pCmdBuffer->metadata_addr,
                                                       pCmdBuffer->alloc_metadata_len,
                                                       meta_buf_type);
                       if (0 == export_id)
                       {
                           rc = HYPV_STATUS_FAIL;
                           HYP_VIDEO_MSG_ERROR("failed to export meta.msg id 0x%x addr %p size %d buf type 0x%x",
                                                msg_id, pCmdBuffer->metadata_addr,
                                                pCmdBuffer->alloc_metadata_len, meta_buf_type);
                       }
                       else
                       {
                          pCmdBuffer64b->metadata_addr = (uint64)export_id;
                       }
                    }
                    pCmdBuffer64b->alloc_len = pCmdBuffer->alloc_len;
                    pCmdBuffer64b->data_len = pCmdBuffer->data_len;
                    pCmdBuffer64b->offset = pCmdBuffer->offset;
                    pCmdBuffer64b->timestamp = pCmdBuffer->timestamp;
                    pCmdBuffer64b->flags = pCmdBuffer->flags;
                    pCmdBuffer64b->frm_clnt_data = pCmdBuffer->frm_clnt_data;
                    pCmdBuffer64b->frame_decsp = pCmdBuffer->frame_decsp;
                    pCmdBuffer64b->frame_type = pCmdBuffer->frame_type;
                    pCmdBuffer64b->buf_type = pCmdBuffer->buf_type;
                    pCmdBuffer64b->mark_target = pCmdBuffer->mark_target;
                    pCmdBuffer64b->mark_data = pCmdBuffer->mark_data;
                    pCmdBuffer64b->alloc_metadata_len = pCmdBuffer->alloc_metadata_len;
                    pCmdBuffer64b->non_contiguous_metadata = pCmdBuffer->non_contiguous_metadata;
                }
                break;
            }
        default:
            {
                /** Get & Set property - type conversion is not required */
                HABMM_MEMCPY(aOutBuf, aInBuf, nInSize);
                break;
            }
        }
    }
    else
    {
        HABMM_MEMCPY(aOutBuf, aInBuf, nInSize);
    }

    return rc;
}

/**===========================================================================

FUNCTION translate_habmm_to_hvfe

@brief  Translate message from HAB to hypervisor FE

@param [in] hypv session pointer
@param [in] msg id
@param [in] input buffer pointer
@param [in] input buffer size
@param [out] output buffer pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type translate_habmm_to_hvfe(hypv_session_t* hypv_session, int msg_id,
                                         void* aInBuf, int nInSize, void* aOutBuf)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    hypvideo_msg_data_type* hypvideo_msg = (hypvideo_msg_data_type*)aInBuf;

    if (HYPVIDEO_MSGRESP_OPEN_RET == (hypvideo_msg_id_type)msg_id)
    {
        hypvideo_open_data_type* value = (hypvideo_open_data_type*)aOutBuf;
        /** device handle */
        value->return_io_handle = hypvideo_msg->open_data.return_io_handle;
        value->return_status= hypvideo_msg->open_data.return_status;
        value->passthrough_mode= hypvideo_msg->open_data.passthrough_mode;
    }
    else if (HYPVIDEO_MSGRESP_CLOSE_RET == (hypvideo_msg_id_type)msg_id)
    {
        hypvideo_close_data_type* value = (hypvideo_close_data_type*)aOutBuf;
        value->return_status= hypvideo_msg->open_data.return_status;
    }
    else if(HYPVIDEO_MSGRESP_IOCTL_RET == (hypvideo_msg_id_type)msg_id)
    {
       if (NULL == aOutBuf)
       {
          HYP_VIDEO_MSG_ERROR("aOutBuf is NULL");
          rc = HYPV_STATUS_FAIL;
       }
       else
       {
          uint32 vidc_ioctl = hypvideo_msg->ioctl_data.vidc_ioctl;

          switch (vidc_ioctl)
          {
             case VIDC_IOCTL_ALLOCATE_BUFFER:
             case VIDC_IOCTL_SET_BUFFER:
             case VIDC_IOCTL_FREE_BUFFER:
             {
                vidc_buffer_info_64b_type* pCmdBuffer64b;
                vidc_buffer_info_type* pCmdBuffer;
                void* va = NULL;

                pCmdBuffer64b = (vidc_buffer_info_64b_type*)hypvideo_msg->ioctl_data.payload;
                pCmdBuffer = (vidc_buffer_info_type*)aOutBuf;

                if(VIDC_IOCTL_ALLOCATE_BUFFER == hypvideo_msg->ioctl_data.vidc_ioctl)
                {
                   if (pCmdBuffer64b->contiguous)
                   {
                      va = hypv_map_add_from_remote(&hypv_session->habmm_if,
                                                     &hypv_session->lookup_queue,
                                                     hypv_session->habmm_handle,
                                                     pCmdBuffer64b->buf_size + pCmdBuffer64b->extradata_buf_size,
                                                     (uint32)pCmdBuffer64b->buf_addr/* import id for frame buffer */,
                                                     pCmdBuffer64b->buf_type);

                      if (0 == va)
                      {
                          rc = HYPV_STATUS_FAIL;
                          HYP_VIDEO_MSG_ERROR("failed to create a map entry. vidc ioctl %d for buf addr 0x%lx",
                                               vidc_ioctl, (unsigned long)pCmdBuffer64b->buf_addr);
                      }
                      else
                      {
                         pCmdBuffer64b->buf_addr = (uint64)(unsigned long)va;

                         if (pCmdBuffer64b->extradata_buf_size)
                         {
                            pCmdBuffer64b->extradata_buf_addr = pCmdBuffer64b->buf_addr + pCmdBuffer64b->buf_size;
                         }
                      }

                   }
                   else
                   {
                      va = hypv_map_add_from_remote(&hypv_session->habmm_if,
                                                     &hypv_session->lookup_queue,
                                                     hypv_session->habmm_handle,
                                                     pCmdBuffer64b->buf_size,
                                                     (uint32)pCmdBuffer64b->buf_addr/* import id for frame buffer */,
                                                     pCmdBuffer64b->buf_type);

                      if (0 == va)
                      {
                          rc = HYPV_STATUS_FAIL;
                          HYP_VIDEO_MSG_ERROR("failed to create a map entry. vidc ioctl %d buf addr 0x%lx",
                                               vidc_ioctl, (unsigned long)pCmdBuffer64b->buf_addr);
                      }
                      else
                      {
                         pCmdBuffer64b->buf_addr = (uint64)(unsigned long)va;

                         if (0 != pCmdBuffer64b->extradata_buf_addr)/** for extra data */
                         {
                             va = hypv_map_add_from_remote(&hypv_session->habmm_if,
                                                            &hypv_session->lookup_queue,
                                                            hypv_session->habmm_handle,
                                                            pCmdBuffer64b->extradata_buf_size,
                                                            (uint32)pCmdBuffer64b->extradata_buf_addr/* import id for extra data */,
                                                            pCmdBuffer64b->buf_type);

                             pCmdBuffer64b->extradata_buf_addr = (uint64)(unsigned long)va;
                             if (0 == va)
                             {
                                 rc = HYPV_STATUS_FAIL;
                                 HYP_VIDEO_MSG_ERROR("failed to create a map entry. vidc ioctl %d extradata buf addr 0x%lx",
                                                      vidc_ioctl, (unsigned long)pCmdBuffer64b->extradata_buf_addr);
                             }
                         }
                      }
                   }

                }

                pCmdBuffer->buf_addr = (uint8*)(unsigned long)pCmdBuffer64b->buf_addr;
                pCmdBuffer->buf_size = pCmdBuffer64b->buf_size;
                pCmdBuffer->buf_type = pCmdBuffer64b->buf_type;
                pCmdBuffer->contiguous = pCmdBuffer64b->contiguous;
                pCmdBuffer->extradata_buf_size = pCmdBuffer64b->extradata_buf_size;
                pCmdBuffer->extradata_buf_addr = (uint8*)(unsigned long)pCmdBuffer64b->extradata_buf_addr;
                break;
             }

             default:
             {
                /** Get property*/
                HABMM_MEMCPY(aOutBuf, hypvideo_msg->ioctl_data.payload, nInSize);
                break;
             }
          }
       }
    }
    else if(HYPVIDEO_MSGRESP_EVENT == (hypvideo_msg_id_type)msg_id)
    {
        vidc_drv_msg_info_type* msgBuff32b = (vidc_drv_msg_info_type*)aOutBuf;
        hypv_map_entry_t *find_entry;
        uint32 bufferid = 0;

        msgBuff32b->status = ( hypvideo_msg->event_data.vidc.status == HYPV_STATUS_SUCCESS ) ? VIDC_ERR_NONE : VIDC_ERR_FAIL ;
        msgBuff32b->event_type = (vidc_event_type) hypvideo_msg->event_data.vidc.event_type;
        if (VIDEO_SESSION_VINPUT == hypv_session->video_session)
        {
            msgBuff32b->payload.event_data_1 = hypvideo_msg->event_data.vidc.payload.event_data_1;
        }
        else
        {
            msgBuff32b->payload.frame_data.alloc_len = hypvideo_msg->event_data.vidc.payload.frame_data.alloc_len;
            msgBuff32b->payload.frame_data.buf_type = hypvideo_msg->event_data.vidc.payload.frame_data.buf_type;
            msgBuff32b->payload.frame_data.data_len = hypvideo_msg->event_data.vidc.payload.frame_data.data_len;
            msgBuff32b->payload.frame_data.flags = hypvideo_msg->event_data.vidc.payload.frame_data.flags;
            msgBuff32b->payload.frame_data.frame_addr = (uint8*)NULL;

            if (hypvideo_msg->event_data.vidc.payload.frame_data.frame_addr)
            {
                bufferid = (uint32)(long)hypvideo_msg->event_data.vidc.payload.frame_data.frame_addr;
                find_entry = hypv_map_from_lookup(&hypv_session->lookup_queue, bufferid);
                if (NULL == find_entry)
                {
                    HYP_VIDEO_MSG_ERROR("failed to find an entry node for buf addr 0x%p",
                                    (void *)(unsigned long)hypvideo_msg->event_data.vidc.payload.frame_data.frame_addr);
                }
                else
                {
                    msgBuff32b->payload.frame_data.frame_addr = (uint8*)find_entry->va;
                    if ( ( VIDC_EVT_RESP_OUTPUT_DONE == msgBuff32b->event_type &&
                          !(msgBuff32b->payload.frame_data.flags & VIDC_FRAME_FLAG_READONLY) )  ||
                         ( VIDC_EVT_RELEASE_BUFFER_REFERENCE == msgBuff32b->event_type ) ||
                         ( VIDC_EVT_RESP_INPUT_DONE == msgBuff32b->event_type ) )
                    {
                        hypv_map_free(&hypv_session->habmm_if, &hypv_session->lookup_queue, find_entry->va);
                    }
                }
            }

            msgBuff32b->payload.frame_data.frame_decsp = hypvideo_msg->event_data.vidc.payload.frame_data.frame_decsp;
            msgBuff32b->payload.frame_data.frame_type = hypvideo_msg->event_data.vidc.payload.frame_data.frame_type;
            msgBuff32b->payload.frame_data.frm_clnt_data = hypvideo_msg->event_data.vidc.payload.frame_data.frm_clnt_data;
            msgBuff32b->payload.frame_data.mark_data = (unsigned long)hypvideo_msg->event_data.vidc.payload.frame_data.mark_data;
            msgBuff32b->payload.frame_data.mark_target = (unsigned long)hypvideo_msg->event_data.vidc.payload.frame_data.mark_target;
            msgBuff32b->payload.frame_data.alloc_metadata_len = hypvideo_msg->event_data.vidc.payload.frame_data.alloc_metadata_len;
            msgBuff32b->payload.frame_data.non_contiguous_metadata = hypvideo_msg->event_data.vidc.payload.frame_data.non_contiguous_metadata;
            msgBuff32b->payload.frame_data.metadata_addr = NULL;

            if (hypvideo_msg->event_data.vidc.payload.frame_data.non_contiguous_metadata)
            {
                bufferid = (uint32)(long)hypvideo_msg->event_data.vidc.payload.frame_data.metadata_addr;
                find_entry = hypv_map_from_lookup(&hypv_session->lookup_queue,bufferid);
                if (NULL == find_entry)
                {
                    HYP_VIDEO_MSG_ERROR("failed to find an entry node for buf addr 0x%p",
                              (void *)(unsigned long)hypvideo_msg->event_data.vidc.payload.frame_data.metadata_addr);
                }
                else
                {
                    msgBuff32b->payload.frame_data.metadata_addr = (uint8*)find_entry->va;
                    if ( ( VIDC_EVT_RESP_OUTPUT_DONE == msgBuff32b->event_type &&
                           !(msgBuff32b->payload.frame_data.flags & VIDC_FRAME_FLAG_READONLY )) ||
                         ( VIDC_EVT_RELEASE_BUFFER_REFERENCE == msgBuff32b->event_type ) )
                    {
                        hypv_map_free(&hypv_session->habmm_if, &hypv_session->lookup_queue, find_entry->va);
                    }
                }
            }

            msgBuff32b->payload.frame_data.offset = hypvideo_msg->event_data.vidc.payload.frame_data.offset;
            msgBuff32b->payload.frame_data.timestamp = hypvideo_msg->event_data.vidc.payload.frame_data.timestamp;
        }
    }

    return rc;
}


