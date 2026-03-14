/*========================================================================

*//** @file linux_vdec_venc_common.cpp

@par DESCRIPTION:
Linux video encode and decode shared hypervisor front-end implementation

@par FILE SERVICES:

@par EXTERNALIZED FUNCTIONS:
See below.

Copyright (c) 2016-2020 Qualcomm Technologies, Inc.
All Rights Reserved.
Confidential and Proprietary - Qualcomm Technologies, Inc.

*//*========================================================================*/
/*========================================================================
                             Edit History

$Header: //deploy/qcom/qct/platform/qnp/qnx/auto/components/rel/vm_video.qxa_qa/1.0/fe/linux/src/linux_vdec_venc_common.c#7 $

when       who     what, where, why
--------   ---     -------------------------------------------------------
04/24/20    mm     Fix video can't play issue for LV
03/03/20    sh     Avoid flush call on the driver when buffers are not registered
01/09/20    sm     Support for secure playback
09/09/19    sm     Fix timestamp overflow
09/04/19    sm     Calculate the actual extradata buffer size
08/23/19    sm     Enable extradata flag only when an extradata is set
07/18/19    sm     Add input extradata info into EOS buffer
07/10/19    sm     Populate input extradata only for encode usecase
07/09/19    sm     Add additional supported color format
06/27/19    sm     Add support for input crop
06/17/19    sm     A few log cleanup
05/30/19    sm     Add support for hab export using ion fd
05/13/19    sh     Avoid calling FTB when flush in progress
04/24/19    sm     Multi stream buffer handling during reconfig and split buffer API support
04/11/19    sm     Add V4l2 dequeue event and buffer API handling
04/09/19    sm     Handle encoder buffer reference in dynamic mode
03/18/19    sm     Synchronize FW reference frames between FE and BE
03/14/19    sm     Generalize enc and dec command handling
03/06/19    rz     Handle decoder output dynamic map/unmap/export/unexport buffers
03/04/19    sm     Add dynamic buffer mode for encode usecase
03/04/19    sm     Make sure logging is properly enabled
02/15/19    rz     Use internal buffer to handle EOS
02/05/19    rz     Add decoder dynamic input buffer mode
11/01/18    sm     Add a common function to map color formats
10/30/18    sm     Clear cached buffers on stream off to handle multistream playback
10/15/18    la     fix null pointer dereferencing
09/14/18    sh     Extract buffer address when index is passed during EOS
08/21/18    aw     Fix Klockwork P1, compilation and MISRA warning
06/12/18    sm     Add sequence header retrieval in FE
05/08/18    sm     Add support for 10 bit playback
04/02/18    sm     Set session codec before querying frame size capability
01/18/18    sm     Add support for passthrough mode feature
10/12/17    sm     Simplify buffer management logics for dynamic alloc mode
07/25/17    sm     Fix issues with dynamic allocation mode
06/28/17    aw     Unify and update all logs in hyp-video
05/08/17    sm     Update for new hyp-video architecture
04/03/17    sm     Add support for Video input FE-BE
02/02/17    hl     Support video encode
09/29/16    hl     Fix to work with hypervisor LA target test
07/15/16    hl     Add code to support LA target
06/22/16    hl     Add dynamic buffer mode support
========================================================================== */

/* =======================================================================

INCLUDE FILES FOR MODULE

========================================================================== */
#include <sys/ioctl.h>
#include "hyp_videopriv_fe.h"
#include "hyp_videopriv.h"
#include "hyp_vidc_types.h"
#include "hyp_vidc_inf.h"
#include "linux_video_fe.h"
#include "linux_vdec_fe.h"
#include "linux_vdec_venc_common.h"
#include "hyp_buffer_manager.h"
#include "MMThread.h"
#include "MMCriticalSection.h"
#ifdef WIN32
#include "types.h"
#include "msm_vidc_dec.h"
#include "VideoPlatform.h"
#include "VideoComDef.h"
#include "msm_vidc_enc.h"
#include "msm_media_info.h"
#else
#include <omx_vdec.h>
#include <linux/videodev2.h>
#include <linux/msm_ion.h>
#include <media/msm_media_info.h>
#endif
#include "hyp_debug.h"

static hypv_status_type dec_enc_create_dyn_buf(fe_io_session_t *fe_ioss);
static void dec_enc_destroy_dyn_buf(fe_io_session_t *fe_ioss);
static hypv_status_type dec_enc_add_dyn_buf_ref(fe_io_session_t *fe_ioss, struct v4l2_buffer *buf,
                                                vidc_frame_data_type *frame_data, uint32 *index);

/**===========================================================================

FUNCTION dec_enc_submit_command

@brief  Submit an encoder/decoder command from video FE

@param [in] fe_ioss pointer
@param [in] cmd

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type dec_enc_submit_command(fe_io_session_t* fe_ioss, uint32 vidc_cmd)
{
    hypv_session_t* hypv_session = fe_ioss->io_handle;

    return hyp_device_ioctl(hypv_session, vidc_cmd, NULL, 0, NULL, 0);
}

/**===========================================================================

FUNCTION dec_enc_set_drv_property

@brief  Set encoder/decoder driver property

@param [in] fe_ioss pointer
@param [in] property Id
@param [in] packet size
@param [in] packet pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type dec_enc_set_drv_property (fe_io_session_t* fe_ioss, vidc_property_id_type   propId,
                                uint32 nPktSize, uint8* pPkt)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_drv_property_type* pProp = (vidc_drv_property_type* )fe_ioss->dev_cmd_buffer;
    int32 nMsgSize = sizeof(vidc_property_hdr_type) + nPktSize;
    hypv_session_t* hypv_session = fe_ioss->io_handle;

    HABMM_MEMCPY(pProp->payload, pPkt, nPktSize);
    pProp->prop_hdr.size    = nPktSize;
    pProp->prop_hdr.prop_id = propId;

    if (HYPV_STATUS_SUCCESS != (rc = hyp_device_ioctl(hypv_session,
        VIDC_IOCTL_SET_PROPERTY,
        fe_ioss->dev_cmd_buffer,
        nMsgSize,
        NULL,
        0)))
    {
        HYP_VIDEO_MSG_ERROR("failed to set property, prop_id %d rc %d", propId, rc);
        rc = HYPV_STATUS_FAIL;
    }

    return rc;
}

/**===========================================================================

FUNCTION dec_enc_get_drv_property

@brief  Get encoder/decoder driver property

@param [in] fe_ioss pointer
@param [in] property Id
@param [in] packet size
@param [in] packet pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type dec_enc_get_drv_property(fe_io_session_t* fe_ioss, vidc_property_id_type propId,
                               uint32 nPktSize, uint8* pPkt)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_drv_property_type* pProp = (vidc_drv_property_type* )fe_ioss->dev_cmd_buffer;
    int32 nMsgSize = sizeof( vidc_property_hdr_type ) + nPktSize;
    hypv_session_t* hypv_session = fe_ioss->io_handle;

    HABMM_MEMCPY(pProp->payload, pPkt, nPktSize);
    pProp->prop_hdr.size    = nPktSize;
    pProp->prop_hdr.prop_id = propId;

    if (HYPV_STATUS_SUCCESS != (rc = hyp_device_ioctl(hypv_session,
        VIDC_IOCTL_GET_PROPERTY,
        fe_ioss->dev_cmd_buffer,
        nMsgSize,
        pPkt,
        nPktSize)))
    {
        HYP_VIDEO_MSG_ERROR("failed to get property, prop_id %d rc %d", propId, rc);
        rc = HYPV_STATUS_FAIL;
    }

    return rc;
}

/**===========================================================================

FUNCTION get_available_store_entry

@brief  Get pointer to free entry in a store

@param [in] store
@param [in] store_size

@dependencies
  None

@return
  Returns vidc_buffer_info_type pointer

===========================================================================*/
static vidc_buffer_info_type *get_available_store_entry(vidc_buffer_info_type *store, uint32 store_size)
{
    uint32   i;

    // find the next available store_buffer_info
    for (i=0; i<store_size; i++)
    {
        if (store[i].buf_type == 0)
        {
            break;
        }
    }
    if (i >= store_size)
    {
        return NULL;
    }
    else
    {
        return &store[i];
    }
}

/**===========================================================================

FUNCTION dec_enc_prepare_buf

@brief  Encode/Decode prepare buffer

@param [in] fe_ioss pointer
@param [in] v4l2_buffer pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type dec_enc_prepare_buf(fe_io_session_t* fe_ioss, struct v4l2_buffer* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_buffer_info_type       buffer_info;
    vidc_buffer_reqmnts_type    buffer_req_data;
    vidc_buffer_info_type*      store_buffer_info = NULL;
    uint32                      size_store_info = 0;
    uint32                      total_store_size = 0;
    hypv_session_t*             hypv_session = fe_ioss->io_handle;

    HABMM_MEMSET(&buffer_req_data, 0, sizeof(vidc_buffer_reqmnts_type));
    HABMM_MEMSET(&buffer_info, 0, sizeof(vidc_buffer_info_type));

    HYP_VIDEO_MSG_INFO("buf type %d", data->type);
    if (V4L2_BUF_TYPE_VIDEO_OUTPUT_MPLANE == data->type)
    {
        HYP_VIDEO_MSG_INFO("address 0x%p fd %d",
                           (uint8 *)data->m.planes[0].m.userptr + data->m.planes[0].reserved[1],
                            data->m.planes[0].reserved[0]);
        buffer_info.buf_type = VIDC_BUFFER_INPUT;
        buffer_req_data.buf_type = VIDC_BUFFER_INPUT;
        size_store_info = fe_ioss->input_buffer_count;
        if (NULL == fe_ioss->vidc_input_buffer_info)
        {
            total_store_size = size_store_info*sizeof(vidc_buffer_info_type);
            fe_ioss->vidc_input_buffer_info =
                (vidc_buffer_info_type *)malloc(total_store_size);
            if (fe_ioss->vidc_input_buffer_info)
            {
                HABMM_MEMSET(fe_ioss->vidc_input_buffer_info, 0, total_store_size);
            }
        }

        if (fe_ioss->vidc_input_buffer_info)
        {
            store_buffer_info = get_available_store_entry(fe_ioss->vidc_input_buffer_info,
                                                          size_store_info);
        }
        else
        {
            HYP_VIDEO_MSG_ERROR("failed to allocate vidc_input_buffer_info");
            rc = HYPV_STATUS_FAIL;
        }

        if (NULL == store_buffer_info)
        {
            HYP_VIDEO_MSG_ERROR("failed to get available store entry for input buffer");
            rc = HYPV_STATUS_FAIL;
        }
    }
    else
    {
        HYP_VIDEO_MSG_INFO("address 0x%p fd %d",
                            (uint8 *)data->m.planes[0].m.userptr+ data->m.planes[0].reserved[1],
                             data->m.planes[0].reserved[0]);
        if (true == hypv_session->multi_stream_enable)
        {
            buffer_info.buf_type = VIDC_BUFFER_OUTPUT2;
            buffer_req_data.buf_type = VIDC_BUFFER_OUTPUT2;
        }
        else
        {
            buffer_info.buf_type = VIDC_BUFFER_OUTPUT;
            buffer_req_data.buf_type = VIDC_BUFFER_OUTPUT;
        }
        size_store_info = fe_ioss->output_buffer_count;
        if (NULL == fe_ioss->vidc_output_buffer_info)
        {
            total_store_size = size_store_info*sizeof(vidc_buffer_info_type);
            fe_ioss->vidc_output_buffer_info =
                (vidc_buffer_info_type *)malloc(total_store_size);
            if (fe_ioss->vidc_output_buffer_info)
            {
                HABMM_MEMSET(fe_ioss->vidc_output_buffer_info, 0, total_store_size);
            }
        }

        if (fe_ioss->vidc_output_buffer_info)
        {
            store_buffer_info = get_available_store_entry(fe_ioss->vidc_output_buffer_info,
                                                          size_store_info);
        }
        else
        {
            HYP_VIDEO_MSG_ERROR("failed to allocate vidc_output_buffer_info");
            rc = HYPV_STATUS_FAIL;
        }

        if (NULL == store_buffer_info)
        {
            HYP_VIDEO_MSG_ERROR("failed to get available store entry for output buffer");
            rc = HYPV_STATUS_FAIL;
        }
    }
    if (HYPV_STATUS_SUCCESS == rc)
    {
        buffer_info.buf_size = data->m.planes[0].length;
        buffer_info.buf_addr = (uint8 *)(uintptr_t)data->m.planes[0].reserved[0];
        if (data->length > 1)
        {
            buffer_info.extradata_buf_size = data->m.planes[1].length;
            buffer_info.extradata_buf_addr = (uint8 *)data->m.planes[1].m.userptr;
            buffer_info.contiguous = false;
        }
        else
        {
            // no extra data
            buffer_info.contiguous = true;
        }
        if (HYPV_STATUS_SUCCESS != hyp_device_ioctl(hypv_session,
            VIDC_IOCTL_SET_BUFFER,
            (uint8 *)&buffer_info,
            sizeof(vidc_buffer_info_64b_type),
            NULL,
            0))
        {
            rc = HYPV_STATUS_FAIL;
            HYP_VIDEO_MSG_ERROR("set buffer failed");
        }
        else
        {
            *store_buffer_info = buffer_info;
        }
    }

    return rc;
}

/**===========================================================================

FUNCTION dec_enc_streamon

@brief  Encode/Decode stream ON

@param [in] fe_ioss pointer
@param [in] v4l2_buf_type pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type dec_enc_streamon(fe_io_session_t* fe_ioss, enum v4l2_buf_type data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    int wait_executing_state = 0;
    fe_linux_plt_data_t *linux_plt_data = (fe_linux_plt_data_t *)(fe_ioss->fe_plt_data);

    HYP_VIDEO_MSG_INFO("stream on buf type %d state %d", data, linux_plt_data->state);
    // has to ensure the state has changed to V4L2FE_STATE_EXECUTING
    // only consider the state
    switch (linux_plt_data->state)
    {
    case V4L2FE_STATE_DEINIT:
    case V4L2FE_STATE_UNUSED:
        HYP_VIDEO_MSG_ERROR("failed in deinit/unused state");
        rc = HYPV_STATUS_FAIL;
        break;
    case V4L2FE_STATE_LOADED:
        HYP_VIDEO_MSG_INFO("VIDC_IOCTL_LOAD_RESOURCES@V4L2FE_STATE_LOADED");
        rc = dec_enc_submit_command(fe_ioss, VIDC_IOCTL_LOAD_RESOURCES);
        [[clang::fallthrough]];
        // let it flow through to the IDLE state flow no need to wait for the state change here
    case V4L2FE_STATE_IDLE:
        HYP_VIDEO_MSG_INFO("VIDC_IOCTL_START@V4L2FE_STATE_IDLE");
        rc = dec_enc_submit_command(fe_ioss, VIDC_IOCTL_START);
        wait_executing_state = 1;
        break;
    case V4L2FE_STATE_EXECUTING:
        // already there, no further processing
        HYP_VIDEO_MSG_INFO("V4L2FE_STATE_EXECUTING");
        break;
    case V4L2FE_STATE_PAUSE:
        HYP_VIDEO_MSG_INFO("VIDC_IOCTL_RESUME@V4L2FE_STATE_PAUSE");
        rc = dec_enc_submit_command(fe_ioss, VIDC_IOCTL_RESUME);
        wait_executing_state = 1;
        break;
    }
    if ((HYPV_STATUS_SUCCESS == rc) && (0 != wait_executing_state))
    {
        int32 time_out = 0;
        MM_SignalQ_TimedWait(fe_ioss->state_synch_obj_q, WAIT_STATE_TIMEOUT, NULL, &time_out);
        if (time_out)
        {
            HYP_VIDEO_MSG_ERROR("wait time out on MM SignalQ");
            rc = HYPV_STATUS_FAIL;
        }
        else
        {
            if (V4L2FE_STATE_EXECUTING != linux_plt_data->state)
            {
                HYP_VIDEO_MSG_ERROR("end@state=%d",linux_plt_data->state);
                rc = HYPV_STATUS_FAIL;
            }
        }
    }
    return rc;
}

/**===========================================================================

FUNCTION dec_enc_qbuf

@brief  Encode/Decode queue buffer

@param [in] fe_ioss pointer
@param [in] v4l2_buffer pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type dec_enc_qbuf(fe_io_session_t* fe_ioss, struct v4l2_buffer* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;

    vidc_frame_data_type frame_data;
    fe_linux_plt_data_t *linux_plt_data = (fe_linux_plt_data_t *)(fe_ioss->fe_plt_data);
    hypv_session_t* hypv_session = fe_ioss->io_handle;

    HABMM_MEMSET(&frame_data, 0, sizeof(vidc_frame_data_type));

    HYP_VIDEO_MSG_INFO("buf type %d", data->type);
    if (V4L2_BUF_TYPE_VIDEO_OUTPUT_MPLANE == data->type)
    {
        uint32 i;

        if (!fe_ioss->vidc_input_buffer_size)
        {
           fe_ioss->vidc_input_buffer_size = data->m.planes[0].length;
        }
        frame_data.frame_addr = (uint8 *)(uintptr_t)data->m.planes[0].reserved[0];
        if (VIDEO_SESSION_ENCODE == fe_ioss->video_session)
        {
            frame_data.metadata_addr = (uint8 *)data->m.planes[1].m.userptr;
            frame_data.alloc_metadata_len = data->m.planes[1].length / MAX_EXTRADATA_BUFS;
        }
        if (NULL != frame_data.metadata_addr)
        {
            frame_data.non_contiguous_metadata = true;
        }
        HYP_VIDEO_MSG_HIGH("ETB: session %d frame addr %p fd %d length %d flag 0x%x byteused %d"
                            " metadata addr %p metadata len %d meta contiguous %d",
                            fe_ioss->video_session,
                            (uint8 *)data->m.planes[0].m.userptr + data->m.planes[0].reserved[1],
                            data->m.planes[0].reserved[0], data->m.planes[0].length,
                            data->flags, data->m.planes[0].bytesused,
                            (void *)frame_data.metadata_addr, frame_data.alloc_metadata_len,
                            !frame_data.non_contiguous_metadata);

        if (HYPV_STATUS_SUCCESS == rc &&
            NULL == linux_plt_data->v4l2fe_etb_flag_info)
        {
            uint32 total_size = fe_ioss->input_buffer_count*sizeof(v4l2fe_etb_flag_info_type);
            linux_plt_data->v4l2fe_etb_flag_info =
                (v4l2fe_etb_flag_info_type *)malloc(total_size);
            if (linux_plt_data->v4l2fe_etb_flag_info)
            {
                HABMM_MEMSET(linux_plt_data->v4l2fe_etb_flag_info, 0, total_size);
            }
            else
            {
               HYP_VIDEO_MSG_ERROR("malloc failed, v4l2fe_etb_flag_info is NULL");
               rc = HYPV_STATUS_FAIL;
            }
        }

        if ( HYPV_STATUS_SUCCESS == rc )
        {
           for ( i = 0; i < fe_ioss->input_buffer_count; i++ )
           {
               if (linux_plt_data->v4l2fe_etb_flag_info &&
                   (0 == linux_plt_data->v4l2fe_etb_flag_info[i].is_etb))
               {
                   // found an empty spot
                   linux_plt_data->v4l2fe_etb_flag_info[i].is_etb = 1;
                   linux_plt_data->v4l2fe_etb_flag_info[i].address = frame_data.frame_addr;
                   linux_plt_data->v4l2fe_etb_flag_info[i].flags = data->flags;
                   break;
               }
           }
           frame_data.buf_type = VIDC_BUFFER_INPUT;

           frame_data.alloc_len = data->m.planes[0].length;
           frame_data.data_len = data->m.planes[0].bytesused;
           frame_data.offset = 0;
           if (data->flags & V4L2_QCOM_BUF_FLAG_EOS)
           {
               frame_data.flags |= VIDC_FRAME_FLAG_EOS;
           }
           if (data->flags & V4L2_QCOM_BUF_FLAG_CODECCONFIG)
           {
               frame_data.flags |= VIDC_FRAME_FLAG_CODECCONFIG;
           }
           if (frame_data.alloc_metadata_len && hypv_session->input_extradata_enable)
           {
               frame_data.flags |= VIDC_FRAME_FLAG_METADATA;
           }
        }

        hypv_session->etb_count++;
        if (HYPV_STATUS_SUCCESS == rc)
        {
            frame_data.timestamp = (uint64) V4L2FE_CONVERT_SEC_TO_USEC(data->timestamp.tv_sec) +
                                   (uint64) data->timestamp.tv_usec;
            frame_data.frm_clnt_data = data->index;
            if (HYPV_STATUS_SUCCESS != hyp_device_ioctl(hypv_session,
                VIDC_IOCTL_EMPTY_INPUT_BUFFER,
                (uint8 *)&frame_data,
                sizeof(vidc_frame_data_64b_type),
                NULL,
                0))
            {
                rc = HYPV_STATUS_FAIL;
                HYP_VIDEO_MSG_ERROR("failed to empty input buffer");
            }
        }
    }
    else
    {
        uint32 dyn_index = 0;

        frame_data.frame_addr = (uint8 *)(uintptr_t)data->m.planes[0].reserved[0];
        if (true == hypv_session->multi_stream_enable)
        {
            frame_data.buf_type = VIDC_BUFFER_OUTPUT2;
        }
        else
        {
            frame_data.buf_type = VIDC_BUFFER_OUTPUT;
        }

        if (NULL == fe_ioss->out_dynamic_info)
        {
            rc = dec_enc_create_dyn_buf(fe_ioss);
        }
        if (HYPV_STATUS_SUCCESS == rc)
        {
            rc = dec_enc_add_dyn_buf_ref(fe_ioss, data,
                                         &frame_data, &dyn_index);
        }

        if (HYPV_STATUS_SUCCESS == rc)
        {
           frame_data.metadata_addr = (uint8 *)data->m.planes[1].m.userptr;
           frame_data.alloc_len = data->m.planes[0].length;
           frame_data.data_len = data->m.planes[0].bytesused;
           frame_data.offset = 0;
           frame_data.alloc_metadata_len = data->m.planes[1].length;
           if (NULL != frame_data.metadata_addr)
           {
               frame_data.non_contiguous_metadata = true;
           }
           frame_data.frm_clnt_data = (uint64) data->index;
           hypv_session->ftb_count++;

           HYP_VIDEO_MSG_HIGH("FTB: session %d buf type %d frame fd %d length %d"
                              " metadata addr %p metadata len %d"
                              " meta contiguous %d",
                               fe_ioss->video_session, frame_data.buf_type,
                               data->m.planes[0].reserved[0],
                               data->m.planes[0].length,
                               (void *)data->m.planes[1].m.userptr,
                               data->m.planes[1].length,
                               !frame_data.non_contiguous_metadata);

           if ((VIDEO_SESSION_ENCODE == fe_ioss->video_session) &&
               (1 == hypv_session->ftb_count) &&
               (VIDC_CODEC_VP8 != hypv_session->codec) &&
               (VIDC_CODEC_H263 != hypv_session->codec))
           {
               /* reserve the first encoder output frame for header info */
               HABMM_MEMCPY(&hypv_session->first_frame_info, &frame_data,
                             sizeof(vidc_frame_data_type));
               HYP_VIDEO_MSG_INFO("FTB: First encode output buffer %p not pushed to BE",
                                   frame_data.frame_addr);
           }
           else
           {
               if (1 == fe_ioss->out_dynamic_info[dyn_index].ref_count)
               {
                   /* Queue buffer to BE only if it has been released by FW */
                   if (HYPV_STATUS_SUCCESS != hyp_device_ioctl(hypv_session,
                       VIDC_IOCTL_FILL_OUTPUT_BUFFER,
                       (uint8 *)&frame_data,
                       sizeof(vidc_frame_data_64b_type),
                       NULL, 0))
                   {
                       rc = HYPV_STATUS_FAIL;
                       HYP_VIDEO_MSG_ERROR("failed to fill output buffer");
                   }
               }
           }
        }
    }

    return rc;
}

/**===========================================================================

FUNCTION dec_enc_streamoff

@brief  Encode/Decode stream OFF function

@param [in] fe_ioss pointer
@param [in] v4l2_buf_type

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type dec_enc_streamoff(fe_io_session_t* fe_ioss, enum v4l2_buf_type data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_buffer_info_type **store_buffer_ptr, *store_buffer;
    uint32* store_size_ptr;
    uint32   i;
    fe_linux_plt_data_t *linux_plt_data = (fe_linux_plt_data_t *)(fe_ioss->fe_plt_data);
    hypv_session_t* hypv_session = fe_ioss->io_handle;

    HYP_VIDEO_MSG_INFO("v4l2 buf type %d and state %d", data, linux_plt_data->state);
    // Need to ensure the VIDC in idle state
    if (V4L2_BUF_TYPE_VIDEO_OUTPUT_MPLANE == data)
    {
        store_buffer_ptr = &fe_ioss->vidc_input_buffer_info;
        store_size_ptr = &fe_ioss->input_buffer_count;
        free(linux_plt_data->v4l2fe_etb_flag_info);
        linux_plt_data->v4l2fe_etb_flag_info = 0;
    }
    else if (V4L2_BUF_TYPE_VIDEO_CAPTURE_MPLANE == data)
    {
        store_buffer_ptr = &fe_ioss->vidc_output_buffer_info;
        store_size_ptr = &fe_ioss->output_buffer_count;

        MM_CriticalSection_Enter( fe_ioss->lock_buffer );
        dec_enc_destroy_dyn_buf(fe_ioss);
        MM_CriticalSection_Leave( fe_ioss->lock_buffer );
    }
    else
    {
        HYP_VIDEO_MSG_ERROR("unsupported v4l2 buf type %d", data);
        rc = HYPV_STATUS_FAIL;
    }
    if (HYPV_STATUS_SUCCESS == rc)
    {
        store_buffer = *store_buffer_ptr;
        if (NULL != store_buffer) /* static buffer mode */
        {
            HYP_VIDEO_MSG_INFO("state = %d", linux_plt_data->state);
            for (i = 0; i < *store_size_ptr; i++)
            {
               if (store_buffer[i].buf_type != 0)
               {
                  if (true == hypv_session->multi_stream_enable &&
                      V4L2_BUF_TYPE_VIDEO_CAPTURE_MPLANE == data)
                  {
                     store_buffer[i].buf_type = VIDC_BUFFER_OUTPUT2;
                  }
                  if (HYPV_STATUS_SUCCESS != hyp_device_ioctl(hypv_session,
                                                 VIDC_IOCTL_FREE_BUFFER,
                                                 (uint8 *)&store_buffer[i],
                                                 sizeof(vidc_buffer_info_64b_type),
                                                 NULL, 0))
                  {
                     rc = HYPV_STATUS_FAIL;
                     HYP_VIDEO_MSG_ERROR("failed to free buffer - buf type %d, frame addr 0x%p",
                                          store_buffer[i].buf_type,store_buffer[i].buf_addr);
                  }
                  else
                  {
                     HYP_VIDEO_MSG_INFO("free buf type %d, frame addr 0x%p",
                                         store_buffer[i].buf_type,store_buffer[i].buf_addr);
                  }
               }
            }
            free(store_buffer);
            *store_buffer_ptr = NULL;
            *store_size_ptr = 0;
        }
        else /* dynamic buffer mode */
        {
            if (V4L2_BUF_TYPE_VIDEO_CAPTURE_MPLANE == data)
            {
                vidc_buffer_info_64b_type output_buf;
                vidc_buffer_type buf_type;

                HABMM_MEMSET(&output_buf, 0, sizeof(vidc_buffer_info_64b_type));
                if (true == hypv_session->multi_stream_enable)
                {
                    buf_type = VIDC_BUFFER_OUTPUT2;
                }
                else
                {
                    buf_type = VIDC_BUFFER_OUTPUT;
                }
                output_buf.buf_type = buf_type;

                if (HYPV_STATUS_SUCCESS != hyp_device_ioctl(hypv_session,
                                               VIDC_IOCTL_FREE_BUFFER,
                                               (uint8 *)&output_buf,
                                               sizeof(vidc_buffer_info_64b_type),
                                               NULL, 0))
                {
                    rc = HYPV_STATUS_FAIL;
                    HYP_VIDEO_MSG_ERROR("failed to free output buffer");
                }

                /* free up any resource from BE */
                rc = dec_enc_submit_command(fe_ioss, VIDC_IOCTL_STOP);
                if (HYPV_STATUS_SUCCESS != rc)
                {
                    HYP_VIDEO_MSG_ERROR("vidc STOP failed");
                }
                hypv_map_cleanup_buf_type(&hypv_session->habmm_if,
                                          &hypv_session->lookup_queue,
                                          buf_type);
                fe_ioss->io_handle->multi_stream_enable = FALSE;
            }
        }
    }

    return rc;
}

/**===========================================================================

FUNCTION dec_enc_enum_framesizes

@brief  Encode/Decode enum framesize

@param [in] fe_ioss pointer
@param [in] v4l2_frmsizeenum pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type dec_enc_enum_framesizes(fe_io_session_t* fe_ioss, struct v4l2_frmsizeenum* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_capability_frame_size_type  cap_frame_size;

    /* Make sure to set session codec before querying
       frame size capability */
    if (0 == fe_ioss->session_codec.codec)
    {
        vidc_session_codec_type session_codec;

        session_codec.session = VIDC_SESSION_DECODE;
        session_codec.codec = codecV4l2ToVidc(data->pixel_format);
        if (VIDC_CODEC_UNUSED == session_codec.codec)
        {
            HYP_VIDEO_MSG_ERROR("bad codec %d", data->pixel_format);
            rc = HYPV_STATUS_FAIL;
        }
        else
        {
            rc = dec_enc_set_drv_property(fe_ioss, VIDC_I_SESSION_CODEC,
                                          sizeof(vidc_session_codec_type),
                                          ( uint8* )&session_codec );
            if (HYPV_STATUS_SUCCESS == rc)
            {
                fe_ioss->input_fourCC = data->pixel_format;
                fe_ioss->session_codec = session_codec;
            }
            else
            {
                HYP_VIDEO_MSG_ERROR("failed to set session codec");
            }
        }
    }

    if (rc == HYPV_STATUS_SUCCESS)
    {
        rc = dec_enc_get_drv_property( fe_ioss, VIDC_I_CAPABILITY_FRAME_SIZE,
                                       sizeof( vidc_capability_frame_size_type ),
                                       ( uint8* )&cap_frame_size );
        if (rc == HYPV_STATUS_SUCCESS)
        {
            data->type = V4L2_FRMSIZE_TYPE_STEPWISE;
            data->stepwise.min_width = cap_frame_size.width.min;
            data->stepwise.max_width = cap_frame_size.width.max;
            data->stepwise.step_width = cap_frame_size.width.step_size;
            data->stepwise.min_height = cap_frame_size.height.min;
            data->stepwise.max_height = cap_frame_size.height.max;
            data->stepwise.step_height = cap_frame_size.height.step_size;
            HYP_VIDEO_MSG_INFO("get drv property capability frame size. width=%d-%d step=%d height=%d-%d step=%d",
                                data->stepwise.min_width, data->stepwise.max_width,
                                data->stepwise.step_width, data->stepwise.min_height,
                                data->stepwise.max_height,data->stepwise.step_height);
        }
        else
        {
            HYP_VIDEO_MSG_ERROR("failed to get drv capability frame size property for data type %d",
                                 data->type);
        }
    }

    return rc;
}

/**===========================================================================

FUNCTION dec_enc_subscribe_event

@brief  Encode/Decode subscribe for an event

@param [in] fe_ioss pointer
@param [in] v4l2_event_subscription pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type dec_enc_subscribe_event(fe_io_session_t* fe_ioss, struct v4l2_event_subscription* data)
{

    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    UNUSED(fe_ioss);

    HYP_VIDEO_MSG_INFO("type=%d id=%d",data->type, data->id);
    return rc;
}

/**===========================================================================

FUNCTION dec_enc_unsubscribe_event

@brief  Encode/Decode unsubscribe an event

@param [in] fe_ioss pointer
@param [in] v4l2_event_subscription pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type dec_enc_unsubscribe_event(fe_io_session_t* fe_ioss, struct v4l2_event_subscription* data)
{

    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    UNUSED(fe_ioss);

    HYP_VIDEO_MSG_INFO("type=%d id=%d",data->type, data->id);
    return rc;
}

/**===========================================================================

FUNCTION dec_enc_querycap

@brief  Encode/Decode query cababilities

@param [in] fe_ioss pointer
@param [in] v4l2_capability pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type dec_enc_querycap(fe_io_session_t* fe_ioss, struct v4l2_capability* data)
{

    hypv_status_type rc = HYPV_STATUS_SUCCESS;

    UNUSED(fe_ioss);

    HYP_VIDEO_MSG_INFO("enter");
    HABMM_MEMSET(data, 0, sizeof(struct v4l2_capability));
    return rc;
}

/**===========================================================================

FUNCTION dec_enc_enum_fmt

@brief  Encode/Decode enumerate a format

@param [in] fe_ioss pointer
@param [in] v4l2_fmtdesc pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type dec_enc_enum_fmt(fe_io_session_t* fe_ioss, struct v4l2_fmtdesc* data)
{
    hypv_status_type rc = HYPV_STATUS_FAIL;
    UNUSED(fe_ioss);
    UNUSED(data);

    HYP_VIDEO_MSG_INFO("rc %d",rc);
    return rc;
}

/**===========================================================================

FUNCTION dec_enc_s_ext_ctrl

@brief  Encode/Decode set ext controls

@param [in] fe_ioss pointer
@param [in] ext v4l2_fmtdesc pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type dec_enc_s_ext_ctrl(fe_io_session_t* fe_ioss, struct v4l2_ext_controls* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;

    HYP_VIDEO_MSG_LOW("set ext control: id 0x%x value 0x%x",
	                   data->controls[0].id, data->controls[0].value);
    if (V4L2_CID_MPEG_VIDC_VIDEO_STREAM_OUTPUT_MODE == data->controls[0].id)
    {
        if (V4L2_CID_MPEG_VIDC_VIDEO_STREAM_OUTPUT_SECONDARY == data->controls[0].value)
        {
            rc = v4l2fe_decoder_multistream_config(fe_ioss);
        }
    }

    return rc;
}

/**===========================================================================

FUNCTION v4l2fe_vdec_venc_ioctl_passthrough

@brief  Video decode and encode ioctl passthrough

@param [in] fe_ioss
@param [in] cmd
@param [in] data point

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type v4l2fe_vdec_venc_ioctl_passthrough(fe_io_session_t *fe_ioss, uint32 cmd, void* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    uint32 size = 0;
    unsigned long userptr = 0, userptr_extradata = 0;
    hypv_session_t* hypv_session = fe_ioss->io_handle;

    switch (cmd)
    {
    case VIDIOC_S_FMT:
    case VIDIOC_G_FMT:
        {
            size = sizeof(struct v4l2_format);
            break;
        }
    case VIDIOC_S_EXT_CTRLS:
        {
            size = sizeof(struct v4l2_ext_controls);
            break;
        }
    case VIDIOC_REQBUFS:
        {
            size = sizeof(struct v4l2_requestbuffers);
            break;
        }
    case VIDIOC_G_CTRL:
    case VIDIOC_S_CTRL:
        {
            size = sizeof(struct v4l2_control);
            break;
        }
    case VIDIOC_PREPARE_BUF:
    case VIDIOC_QBUF:
        {
            struct v4l2_buffer *buf = (struct v4l2_buffer *)data;
            uint32 export_id = 0;
            size = sizeof(struct v4l2_buffer);

            /* export buffer */
            userptr = buf->m.planes[0].m.userptr;
            export_id = hypv_map_add_to_remote(&hypv_session->habmm_if,
                                               &hypv_session->lookup_queue,
                                               hypv_session->habmm_handle,
                                               (void *)buf->m.planes[0].m.userptr,
                                               buf->m.planes[0].length,
                                               ( vidc_buffer_type ) buf->type);
            if (0 == export_id)
            {
                rc = HYPV_STATUS_FAIL;
                HYP_VIDEO_MSG_ERROR("failed to create a export_id for frame buf addr 0x%p",
                                    (void *)buf->m.planes[0].m.userptr);
            }
            else
            {
                buf->m.planes[0].m.userptr = (uint64)export_id;
            }

            if (HYPV_STATUS_SUCCESS == rc &&
                V4L2_BUF_TYPE_VIDEO_OUTPUT_MPLANE == buf->type &&
                0 < buf->length) //extra data
            {
                userptr_extradata = buf->m.planes[1].m.userptr;
                export_id = hypv_map_add_to_remote(&hypv_session->habmm_if,
                                                   &hypv_session->lookup_queue,
                                                   hypv_session->habmm_handle,
                                                   (void *)buf->m.planes[1].m.userptr,
                                                   buf->m.planes[1].length,
                                                   (vidc_buffer_type) buf->type);
                if (0 == export_id)
                {
                    rc = HYPV_STATUS_FAIL;
                    HYP_VIDEO_MSG_ERROR("failed to create a export_id for extradata buf addr 0x%p",
                                        (void *)buf->m.planes[1].m.userptr);
                }
                else
                {
                    buf->m.planes[1].m.userptr = (uint64)export_id;
                }
            }
            break;
        }
    case VIDIOC_STREAMON:
        {
            size = sizeof(enum v4l2_buf_type);
            break;
        }
    case VIDIOC_SUBSCRIBE_EVENT:
    case VIDIOC_UNSUBSCRIBE_EVENT:
        {
            size = sizeof(struct v4l2_event_subscription);
            break;
        }
    case VIDIOC_QUERYCAP:
        {
            size = sizeof(struct v4l2_capability);
            break;
        }
    case VIDIOC_ENUM_FMT:
        {
            size = sizeof(struct v4l2_fmtdesc);
            break;
        }
    case VIDIOC_DECODER_CMD:
        {
            size = sizeof(struct v4l2_decoder_cmd);
            break;
        }
    case VIDIOC_ENCODER_CMD:
        {
            size = sizeof(struct v4l2_encoder_cmd);
            break;
        }

    case VIDIOC_STREAMOFF:
        {
            size = sizeof(enum v4l2_buf_type);
            break;
        }
    case VIDIOC_S_PARM:
        {
            size = sizeof(struct v4l2_streamparm);
            break;
        }
    case VIDIOC_ENUM_FRAMESIZES:
        {
            size = sizeof(struct v4l2_frmsizeenum);
            break;
        }
    case VIDIOC_DQEVENT:
        {
            size = sizeof(struct v4l2_event);
            break;
        }
     default:
            HYP_VIDEO_MSG_ERROR("vdec_venc cmd not found %d", cmd);
            break;
    }

    if (HYPV_STATUS_SUCCESS == rc && size)
    {
        rc = hyp_device_ioctl(hypv_session, cmd, (uint8*)data, size, (uint8*)data, size);
        if (VIDIOC_PREPARE_BUF == cmd || VIDIOC_QBUF == cmd)
        {
            struct v4l2_buffer *buf = (struct v4l2_buffer *)data;

            /* restore the va from export id */
            buf->m.planes[0].m.userptr = userptr;

            if (V4L2_BUF_TYPE_VIDEO_OUTPUT_MPLANE == buf->type &&
                0 < buf->length) //extra data
            {
                buf->m.planes[1].m.userptr = userptr_extradata;
            }
        }
     }

    return rc;
}

/**===========================================================================

FUNCTION codecV4l2ToVidc

@brief  Convert codec format type from v4l2 to hypervisor format type

@param [in] v4l2Codec

@dependencies
  None

@return
  Returns vidc_codec_type

===========================================================================*/
vidc_codec_type codecV4l2ToVidc(uint32 v4l2Codec)
{
    vidc_codec_type codec = VIDC_CODEC_UNUSED;

    switch (v4l2Codec)
    {
    case V4L2_PIX_FMT_H264:
        codec = VIDC_CODEC_H264;
        break;
    case V4L2_PIX_FMT_MPEG4:
        codec = VIDC_CODEC_MPEG4;
        break;
    case V4L2_PIX_FMT_MPEG2:
        codec = VIDC_CODEC_MPEG2;
        break;
    case V4L2_PIX_FMT_H263:
        codec = VIDC_CODEC_H263;
        break;
#ifdef V4L2_PIX_FMT_DIVX_311
    case V4L2_PIX_FMT_DIVX_311:
        codec = VIDC_CODEC_DIVX_311;
        break;
#endif
#ifdef V4L2_PIX_FMT_DIVX
    case V4L2_PIX_FMT_DIVX:
        codec = VIDC_CODEC_DIVX;
        break;
#endif
    case V4L2_PIX_FMT_HEVC:
        codec = VIDC_CODEC_HEVC;
        break;
    case V4L2_PIX_FMT_VC1_ANNEX_G:
    case V4L2_PIX_FMT_VC1_ANNEX_L:
        // to verify if VIDC_CODEC_VC1 can handle both ANNEX G AND L
        codec = VIDC_CODEC_VC1;
        break;
    case V4L2_PIX_FMT_VP8:
        codec = VIDC_CODEC_VP8;
        break;
    case V4L2_PIX_FMT_VP9:
        codec = VIDC_CODEC_VP9;
        break;
    default:
        codec = VIDC_CODEC_UNUSED;
    }

    return codec;
}

/**===========================================================================

FUNCTION mapV4l2colorfmt

@brief  Map v4l2 color format to internal color format

@param [in] v4l2colorfmt

@dependencies
  None

@return
  Returns enum color_fmts

===========================================================================*/
enum color_fmts mapV4l2colorfmt(uint32 v4l2colorfmt)
{
    enum color_fmts color_format = COLOR_FMT_NV12;

    switch(v4l2colorfmt)
    {
    case V4L2_PIX_FMT_NV12:
        color_format = COLOR_FMT_NV12;
        break;
    case V4L2_PIX_FMT_NV12_512:
        color_format = COLOR_FMT_NV12_512;
        break;
    case V4L2_PIX_FMT_NV12_UBWC:
        color_format = COLOR_FMT_NV12_UBWC;
        break;
    case V4L2_PIX_FMT_NV21:
        color_format = COLOR_FMT_NV21;
        break;
    case V4L2_PIX_FMT_RGB32:
        color_format = COLOR_FMT_RGBA8888;
        break;
    case V4L2_PIX_FMT_RGBA8888_UBWC:
        color_format = COLOR_FMT_RGBA8888_UBWC;
        break;
    case V4L2_PIX_FMT_NV12_TP10_UBWC:
        color_format = COLOR_FMT_NV12_BPP10_UBWC;
        break;
    case V4L2_PIX_FMT_SDE_Y_CBCR_H2V2_P010_VENUS:
        color_format = COLOR_FMT_P010;
        break;
    default:
        color_format = COLOR_FMT_NV12;
    }

    return color_format;
}

/**===========================================================================

FUNCTION dec_enc_set_buf_alloc_mode

@brief  Set buffer allocation mode for enc/dec buffers

@param [in] fe_ioss
@param [in] buf_mode
@param [in] buf_type

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type dec_enc_set_buf_alloc_mode(fe_io_session_t* fe_ioss, vidc_buffer_mode_type buf_mode,
                                            vidc_buffer_type buf_type)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_buffer_alloc_mode_type vidc_buffer_mode;

    vidc_buffer_mode.buf_type = buf_type;

    // The BE driver and firmware only support dynamic mode in all cases
    // do not call the static mode to the firmware and driver
    // but return ok so as not to disrupt the client logic to handle static mode buffer
    vidc_buffer_mode.buf_mode = buf_mode;
    rc = dec_enc_set_drv_property(fe_ioss,
                                  VIDC_I_BUFFER_ALLOC_MODE,
                                  sizeof(vidc_buffer_alloc_mode_type),
                                  ( uint8* )&vidc_buffer_mode);
    if (HYPV_STATUS_SUCCESS != rc)
    {
        HYP_VIDEO_MSG_ERROR("failed to set buf alloc mode property. buf mode %d buf_type %d",
                             buf_mode, buf_type);
    }

    return rc;
}


/**===========================================================================

FUNCTION dec_enc_allocate_eos_buffer

@brief  Allocate EOS buffers for decoder and encode

@param [in] fe_ioss pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
static hypv_status_type dec_enc_allocate_eos_buffer( fe_io_session_t *fe_ioss )
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    hyp_internal_buffer* eos_ion_buf = &fe_ioss->eos_buffer;

    if ( !fe_ioss->vidc_input_buffer_size )
    {
        HYP_VIDEO_MSG_ERROR("input buffer size of 0, unexpected.");
        rc = HYPV_STATUS_FAIL;
    }
    else
    {
       eos_ion_buf->dev_fd = ion_open();

       if ( 0 > eos_ion_buf->dev_fd )
       {
           HYP_VIDEO_MSG_ERROR("opening ion device failed with ion_fd = %d",
                                eos_ion_buf->dev_fd );
           rc = HYPV_STATUS_FAIL;
       }
    }

    if ( HYPV_STATUS_SUCCESS == rc )
    {
       int ret = 0;
       struct ion_allocation_data alloc_data;

       HABMM_MEMSET( &alloc_data, 0, sizeof(ion_allocation_data) );

       alloc_data.len = fe_ioss->vidc_input_buffer_size;
       if (fe_ioss->io_handle->secure)
       {
           if (VIDC_SESSION_DECODE == fe_ioss->session_codec.session)
           {
               alloc_data.flags = ION_FLAG_SECURE | ION_FLAG_CP_BITSTREAM;
           }
           else if (VIDC_SESSION_ENCODE == fe_ioss->session_codec.session)
           {
               alloc_data.flags = ION_FLAG_SECURE | ION_FLAG_CP_PIXEL;
           }
           alloc_data.heap_id_mask = ION_HEAP(ION_SECURE_DISPLAY_HEAP_ID);
       }
       else
       {
           alloc_data.flags = 0;
           alloc_data.heap_id_mask = ION_HEAP(ION_SYSTEM_HEAP_ID);
       }

       ret = ion_alloc_fd(eos_ion_buf->dev_fd, alloc_data.len, 0,
                         alloc_data.heap_id_mask, alloc_data.flags,
                         &eos_ion_buf->data_fd);

       if ( ret || 0 > eos_ion_buf->data_fd )
       {
           HYP_VIDEO_MSG_ERROR("ION ALLOC memory failed");
           ion_close(eos_ion_buf->dev_fd);
           eos_ion_buf->data_fd = -1;
           eos_ion_buf->dev_fd = -1;
           rc = HYPV_STATUS_FAIL;
       }
       else
       {
          HYP_VIDEO_MSG_INFO("Alloc ion memory: fd (dev:%d data:%d) len %d flags %#x mask %#x",
                              eos_ion_buf->dev_fd, eos_ion_buf->data_fd, (unsigned int)alloc_data.len,
                              (unsigned int)alloc_data.flags, (unsigned int)alloc_data.heap_id_mask);
       }
    }

    return rc;
}

/**===========================================================================

FUNCTION dec_enc_free_eos_buffer

@brief  Free decoder and encode EOS buffers

@param [in] fe_ioss pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type dec_enc_free_eos_buffer( fe_io_session_t *fe_ioss )
{
    hyp_internal_buffer* eos_ion_buf = &fe_ioss->eos_buffer ;

    if ( 0 <= eos_ion_buf->data_fd )
    {
       close(eos_ion_buf->data_fd);
       eos_ion_buf->data_fd = -1;
    }

    if ( 0 <= eos_ion_buf->dev_fd )
    {
       ion_close(eos_ion_buf->dev_fd);
       eos_ion_buf->dev_fd = -1;
    }

    return HYPV_STATUS_SUCCESS;
}

static int submit_flush_event(void *pIoSession)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    fe_io_session_t* fe_ioss = (fe_io_session_t*)pIoSession;
    fe_linux_plt_data_t *plt_data = (fe_linux_plt_data_t *)fe_ioss->fe_plt_data;
    struct v4l2_event input_event, output_event;
    hypv_session_t* hypv_session = fe_ioss->io_handle;
    uint32 flags = 0;

    HABMM_MEMSET(&input_event, 0, sizeof(struct v4l2_event));
    HABMM_MEMSET(&output_event, 0, sizeof(struct v4l2_event));

    //Adding sleep of 20ms to handle any race conditions
    usleep(1000 * 20);

    HYP_VIDEO_MSG_HIGH("Sending VIDC_EVT_RESP_FLUSH_INPUT_DONE from flush_event thread");
    input_event.type = V4L2_EVENT_MSM_VIDC_FLUSH_DONE;
    *(uint32_t *)input_event.u.data = V4L2_QCOM_CMD_FLUSH_OUTPUT;
    hyp_enqueue(&plt_data->evt_queue, (void *)&input_event);
    flags = POLLPRI;
    fe_ioss->fe_cb.handler(fe_ioss->fe_cb.context, &flags);

    HYP_VIDEO_MSG_HIGH("Sending VIDC_EVT_RESP_FLUSH_OUTPUT_DONE from flush_event thread");
    output_event.type = V4L2_EVENT_MSM_VIDC_FLUSH_DONE;
    *(uint32_t *)output_event.u.data = V4L2_QCOM_CMD_FLUSH_CAPTURE;
    MM_CriticalSection_Enter(fe_ioss->lock_buffer);
    hypv_session->flushing_output = FALSE;
    MM_CriticalSection_Leave(fe_ioss->lock_buffer);
    hyp_enqueue(&plt_data->evt_queue, (void *)&output_event);
    flags = POLLPRI;
    fe_ioss->fe_cb.handler(fe_ioss->fe_cb.context, &flags);

    return rc;
}

/**===========================================================================

FUNCTION dec_enc_cmd

@brief  Decoder and encode FE set commands

@param [in] fe_ioss pointer
@param [in] v4l2_encoder_cmd pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type dec_enc_cmd(fe_io_session_t* fe_ioss, struct v4l2_decoder_cmd* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;

    HYP_VIDEO_MSG_INFO("cmd 0x%x flags 0x%x", data->cmd, data->flags);

    switch (data->cmd)
    {
    case V4L2_DEC_CMD_STOP: /* same for V4L2_ENC_CMD_STOP */
        {
            struct v4l2_buffer buf;
            struct v4l2_plane plane[NUM_OUTPUT_BUFFER_PLANE_ENC];

            HABMM_MEMSET(&buf, 0, sizeof(v4l2_buffer));
            HABMM_MEMSET(&plane, 0, NUM_OUTPUT_BUFFER_PLANE_ENC * sizeof(v4l2_plane));

            rc = dec_enc_allocate_eos_buffer(fe_ioss);
            if (HYPV_STATUS_SUCCESS != rc)
            {
                HYP_VIDEO_MSG_ERROR("EOS buffer allocation failed" );
            }
            else
            {
                HYP_VIDEO_MSG_INFO("EOS buffer allocation fd 0x%x",
                                    fe_ioss->eos_buffer.data_fd);
                /* extradata(plane[1]) is not required in eos buffer and hence
                   explicitly set to 0 in the above memset to avoid garbage
                   addr getting mapped */
                plane[0].reserved[0] = fe_ioss->eos_buffer.data_fd;
                plane[0].length = fe_ioss->vidc_input_buffer_size;
                buf.type = V4L2_BUF_TYPE_VIDEO_OUTPUT_MPLANE;
                buf.memory = V4L2_MEMORY_USERPTR;
                buf.m.planes = plane;
                buf.length = 1;
                buf.flags = V4L2_QCOM_BUF_FLAG_EOS;
                rc = dec_enc_qbuf(fe_ioss, &buf);
            }
            break;
        }
    case V4L2_QCOM_CMD_FLUSH:
        {
            hypv_session_t* hypv_session = fe_ioss->io_handle;
            vidc_flush_mode_type flush_mode = VIDC_FLUSH_UNUSED;

            if (data->flags & V4L2_QCOM_CMD_FLUSH_CAPTURE)
            {
                MM_CriticalSection_Enter(fe_ioss->lock_buffer);
                hypv_session->flushing_output = TRUE;
                MM_CriticalSection_Leave(fe_ioss->lock_buffer);
            }

            if (data->flags & V4L2_QCOM_CMD_FLUSH_OUTPUT &&
                data->flags & V4L2_QCOM_CMD_FLUSH_CAPTURE)
            {
                flush_mode = VIDC_FLUSH_ALL;
            }
            else if (data->flags & V4L2_QCOM_CMD_FLUSH_OUTPUT)
            {
                if (fe_ioss->input_buffer_count == 0)
                {
                    HYP_VIDEO_MSG_INFO("vidc input buffer size is 0");
                }
                else
                {
                    flush_mode = VIDC_FLUSH_INPUT;
                }
            }
            else if (data->flags & V4L2_QCOM_CMD_FLUSH_CAPTURE)
            {
                flush_mode = VIDC_FLUSH_OUTPUT;
            }

            HYP_VIDEO_MSG_INFO("ftb_count %d etb_count %d", hypv_session->ftb_count, hypv_session->etb_count);
            if (VIDC_FLUSH_UNUSED != flush_mode)
            {
                if ((0 < hypv_session->etb_count) || (0 < hypv_session->ftb_count))
                {
                    rc = hyp_device_ioctl(fe_ioss->io_handle, VIDC_IOCTL_FLUSH,
                                          (uint8 *)&flush_mode, sizeof(vidc_flush_mode_type),
                                           NULL, 0);
                    if (HYPV_STATUS_SUCCESS != rc)
                    {
                        HYP_VIDEO_MSG_ERROR("vidc cmd flush failed. flag = 0x%x rc = %d",
                                             data->flags, rc);
                    }
                }
                else
                {
                    HYP_VIDEO_MSG_HIGH("etb_count %d ftb_count %d", hypv_session->etb_count, hypv_session->ftb_count);
                    int32 ret = 0;
                    MM_HANDLE thread_handle = NULL;

                    ret = MM_Thread_Create(MM_Thread_DefaultPriority, 0, submit_flush_event, (void *)fe_ioss, 0, &thread_handle);
                    if (0 != ret)
                    {
                        HYP_VIDEO_MSG_ERROR("Failed to create flush_event thread");
                    }
                    else
                    {
                        HYP_VIDEO_MSG_HIGH("Created flush_event thread");
                        MM_Thread_Detach(thread_handle);
                    }
                }
            }
            else
            {
                HYP_VIDEO_MSG_ERROR("bad flush flag 0x%x", data->flags);
            }
        break;
        }
    default:
        HYP_VIDEO_MSG_ERROR("cmd 0x%x not supported", data->cmd);
        rc = HYPV_STATUS_FAIL;
    }

    return rc;
}

/**===========================================================================

FUNCTION dec_enc_create_dyn_buf

@brief  Create dynamic buffer entry for encoder/decoder

@param [in] fe_ioss pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
static hypv_status_type dec_enc_create_dyn_buf(fe_io_session_t *fe_ioss)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;

    HYP_VIDEO_MSG_INFO("allocate dynmaic buf entry. count = %d",
                        fe_ioss->dynmaic_buf_entry_count);

    fe_ioss->out_dynamic_info = (dynamic_buf_info *) HABMM_MALLOC(sizeof(dynamic_buf_info) *
                                                     fe_ioss->dynmaic_buf_entry_count);
    if (fe_ioss->out_dynamic_info)
    {
        for (uint32 i = 0; i < fe_ioss->dynmaic_buf_entry_count; i++)
        {
            fe_ioss->out_dynamic_info[i].fd = -1;
            fe_ioss->out_dynamic_info[i].dup_fd = -1;
            fe_ioss->out_dynamic_info[i].ref_count = 0;
        }
    }
    else
    {
        HYP_VIDEO_MSG_ERROR("malloc dynamic buf entry failed %d",
                             fe_ioss->dynmaic_buf_entry_count );
        rc = HYPV_STATUS_FAIL;
    }

    return rc;
}

/**===========================================================================

FUNCTION dec_enc_destroy_dyn_buf

@brief  Destroy dynamic buffer entry for encoder/decoder

@param [in] fe_ioss pointer

@dependencies
  None

@return
  Returns void

===========================================================================*/
static void dec_enc_destroy_dyn_buf(fe_io_session_t *fe_ioss)
{
    if (fe_ioss->out_dynamic_info)
    {
        for (uint32 i = 0; i < fe_ioss->dynmaic_buf_entry_count; i++)
        {
            if (-1 != fe_ioss->out_dynamic_info[i].dup_fd)
            {
                close(fe_ioss->out_dynamic_info[i].dup_fd);
            }
        }
        HYP_VIDEO_MSG_INFO("Free out dynamic info");
        HABMM_FREE( fe_ioss->out_dynamic_info );
        fe_ioss->out_dynamic_info = NULL;
    }

    return;
}

/**===========================================================================

FUNCTION dec_enc_add_dyn_buf_ref

@brief  Add ref to encoder/decoder buffer

@param [in] fe_ioss pointer
@param [in] buf pointer
@param [out] frame_data pointer
@param [out] index pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
static hypv_status_type dec_enc_add_dyn_buf_ref(fe_io_session_t *fe_ioss, struct v4l2_buffer *buf,
                                                vidc_frame_data_type *frame_data, uint32 *index)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    uint32 i = 0;
    bool found = false;

    for (i = 0; i < fe_ioss->dynmaic_buf_entry_count; i++)
    {
        if (fe_ioss->out_dynamic_info[i].fd == (int32)buf->m.planes[0].reserved[0])
        {
            found = true;
            fe_ioss->out_dynamic_info[i].ref_count++;
            HYP_VIDEO_MSG_INFO("buffer idx %d addr %p ref_count = %d",
                               i, frame_data->frame_addr,
                               fe_ioss->out_dynamic_info[i].ref_count);
            *index = i;
            break;
        }
    }

    if (false == found)
    {
        bool check_entry = false;

        for (i = 0; i < fe_ioss->dynmaic_buf_entry_count; i++)
        {
            if (-1 == fe_ioss->out_dynamic_info[i].fd)
            {
                check_entry = true;
                fe_ioss->out_dynamic_info[i].dup_fd = dup(buf->m.planes[0].reserved[0]);
                fe_ioss->out_dynamic_info[i].fd = buf->m.planes[0].reserved[0];
                fe_ioss->out_dynamic_info[i].ref_count = 1;
                fe_ioss->out_dynamic_info[i].alloc_len = buf->m.planes[0].length;
                HYP_VIDEO_MSG_INFO("buffer idx %d fd %d ref_count %d",
                                    i, buf->m.planes[0].reserved[0],
                                    fe_ioss->out_dynamic_info[i].ref_count);
                *index = i;
                break;
            }
        }
        if (false == check_entry)
        {
            HYP_VIDEO_MSG_ERROR("dynamic buffer entry full. buffer count = %d",
                                 fe_ioss->dynmaic_buf_entry_count );
            rc = HYPV_STATUS_FAIL;
        }
    }

    return rc;
}

/**===========================================================================

FUNCTION dec_enc_rm_dyn_buf_ref

@brief  Remove ref to encoder/decoder buffer

@param [in] fe_ioss pointer
@param [in] frame_data pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type dec_enc_rm_dyn_buf_ref(fe_io_session_t *fe_ioss,
                                        vidc_frame_data_type* frame_data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    uint32 i = 0;

    for (i = 0; i < fe_ioss->dynmaic_buf_entry_count; i++)
    {
        if ((int32)(uintptr_t)frame_data->frame_addr == fe_ioss->out_dynamic_info[i].fd)
        {
            fe_ioss->out_dynamic_info[i].ref_count--;

            HYP_VIDEO_MSG_INFO("flag idx %d fd %p ref_count = %d",
                                i, frame_data->frame_addr,
                                fe_ioss->out_dynamic_info[i].ref_count);

            if (0 == fe_ioss->out_dynamic_info[i].ref_count)
            {
                close(fe_ioss->out_dynamic_info[i].dup_fd);
                fe_ioss->out_dynamic_info[i].fd = -1;
                fe_ioss->out_dynamic_info[i].dup_fd = -1;
                HYP_VIDEO_MSG_INFO("ref count reached 0 for fd %d. close dup fd %d",
                                    fe_ioss->out_dynamic_info[i].fd,
                                    fe_ioss->out_dynamic_info[i].dup_fd);
            }
            break;
        }
    }

    if (fe_ioss->dynmaic_buf_entry_count == i)
    {
        HYP_VIDEO_MSG_ERROR("buffer %p not found", frame_data->frame_addr );
        rc = HYPV_STATUS_FAIL;
    }

    return rc;
}

/**===========================================================================

FUNCTION dec_enc_dqevent

@brief  Decode encode dequeue events

@param [in] fe_ioss pointer
@param [in] v4l2_event pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type dec_enc_dqevent(fe_io_session_t* fe_ioss, struct v4l2_event* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    fe_linux_plt_data_t *plt_data = (fe_linux_plt_data_t *)fe_ioss->fe_plt_data;

    rc = hyp_dequeue(&plt_data->evt_queue, (void *)data);
    HYP_VIDEO_MSG_INFO("Dequeue event type = 0x%x", data->type);

    return rc;
}

/**===========================================================================

FUNCTION dec_enc_dqbuf

@brief  Decode encode dequeue buffer

@param [in] fe_ioss pointer
@param [in] v4l2_buffer pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type dec_enc_dqbuf(fe_io_session_t* fe_ioss, struct v4l2_buffer* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    fe_linux_plt_data_t *plt_data = (fe_linux_plt_data_t *)fe_ioss->fe_plt_data;
    uint32 num_planes = data->length;
    event_buf_type event_buf;

    HYP_VIDEO_MSG_INFO("Dequeue buffer type %d", data->type);

    if (V4L2_BUF_TYPE_VIDEO_CAPTURE_MPLANE == data->type)
    {
        rc = hyp_dequeue(&plt_data->evt_output_buf_queue, (void *)&event_buf);
    }
    else if(V4L2_BUF_TYPE_VIDEO_OUTPUT_MPLANE == data->type)
    {
        rc = hyp_dequeue(&plt_data->evt_input_buf_queue, (void *)&event_buf);
    }
    else
    {
        HYP_VIDEO_MSG_ERROR("Bad buffer type = %d", data->type);
        rc = HYPV_STATUS_FAIL;
    }

    if (HYPV_STATUS_SUCCESS == rc)
    {
        struct v4l2_plane *planes = data->m.planes;

        memcpy((void *)data, (void *)&event_buf.buf, sizeof(struct v4l2_buffer));
        memcpy((void *)planes, (void *)&event_buf.buf_planes[0],
               num_planes * sizeof(struct v4l2_plane));
        data->m.planes = planes;
        HYP_VIDEO_MSG_INFO("Dequeue: buf_type = %d flag = 0x%x tv_sec = %ld"
                           " tv_usec = %ld index = %d frame_addr = 0x%lx",
                            data->type, data->flags, data->timestamp.tv_sec,
                            data->timestamp.tv_usec, data->index,
                            data->m.planes[0].m.userptr);
    }

    return rc;
}

/**===========================================================================

FUNCTION dec_enc_s_secure_video

@brief  Decoder/Encoder FE set secure video

@param [in] fe_ioss pointer
@param [in] v4l2_control pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type dec_enc_s_secure_video(fe_io_session_t *fe_ioss, struct v4l2_control* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_enable_type secure;

    if (data->value)
    {
        secure.enable = TRUE;
    }
    else
    {
        secure.enable = FALSE;
    }
    rc = dec_enc_set_drv_property(fe_ioss,
                                  VIDC_I_CONTENT_PROTECTION,
                                  sizeof(vidc_enable_type),
                                  ( uint8* )&secure);
    if (HYPV_STATUS_SUCCESS != rc)
    {
        HYP_VIDEO_MSG_ERROR("failed to set drv secure video. enable %d",
                             secure.enable);
    }
    else
    {
       fe_ioss->io_handle->secure = secure.enable;
       HYP_VIDEO_MSG_HIGH("set drv secure video. enable %d", secure.enable);
    }

    return rc;
}

/**===========================================================================

FUNCTION dec_enc_s_low_latency_mode

@brief  Decoder/Encoder FE set low latency mode

@param [in] fe_ioss pointer
@param [in] v4l2_control pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type dec_enc_s_low_latency_mode(fe_io_session_t *fe_ioss, struct v4l2_control* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_enable_type low_latency;

    if (data->value)
    {
        low_latency.enable = TRUE;
    }
    else
    {
        low_latency.enable = FALSE;
    }
    rc = dec_enc_set_drv_property(fe_ioss,
                                  VIDC_I_LOW_LATENCY_MODE,
                                  sizeof(vidc_enable_type),
                                  ( uint8* )&low_latency);
    if (HYPV_STATUS_SUCCESS != rc)
    {
        HYP_VIDEO_MSG_ERROR("failed to set drv low latency. enable %d",
                             low_latency.enable);
    }

    return rc;
}

