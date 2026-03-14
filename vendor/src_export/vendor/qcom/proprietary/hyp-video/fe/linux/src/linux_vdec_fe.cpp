/*========================================================================

*//** @file linux_vdec_fe.cpp

@par DESCRIPTION:
Linux video decoder hypervisor front-end implementation

@par FILE SERVICES:

@par EXTERNALIZED FUNCTIONS:
See below.

Copyright (c) 2016-2020 Qualcomm Technologies, Inc.
All Rights Reserved.
Confidential and Proprietary - Qualcomm Technologies, Inc.

*//*========================================================================*/
/*========================================================================
                             Edit History

$Header: $

when       who     what, where, why
--------   ---     -------------------------------------------------------
01/28/20    sh     Add query control to enumerate supported profiles
11/26/19    sh     Fix seek failure for multi resolution clips
11/04/19    sm     Enable secure video usecases
10/16/19    sm     Fix EOS buffer leakage
08/23/19    sm     Update P010 color format type
07/09/19    sm     Add P010 color format
06/27/19    sm     Differentiate input and output metadata buffer length
06/17/19    sm     Fix linear playbacks involved when multi-stream is enabled
06/03/19    sm     Handle decode frames with frame drop flag
05/30/19    sm     Add support for hab export using ion fd
05/13/19    sh     Avoid calling FTB when flush in progress
04/24/19    sm     Multi stream buffer handling during reconfig
04/11/19    sm     Align hypervisor event handling with native drivers
04/09/19    sm     Handle encoder buffer reference in dynamic mode
03/18/19    sm     Synchronize FW reference frames between FE and BE
03/18/19    rz     Return max of the min/actual count at g_ctrl buffer count
03/15/19    rz     Fix release_reference buffer check
03/14/19    sm     Generalize enc and dec command handling
03/06/19    rz     Handle decoder output dynamic map/unmap/export/unexport buffers
03/04/19    sm     Add functions to set/get buf alloc mode
03/04/19    sm     Make sure logging is properly enabled
02/15/19    rz     Use internal buffer to handle EOS
02/14/19    hl     Support full range V4L2_MPEG_VIDC_EXTRADATA_VUI_DISPLAY
02/05/19    rz     Add decoder dynamic input buffer mode
11/06/18    hl     Support interlace playback fall back to NV12 linear
11/01/18    sm     Make use of a common macro to retrive output size
08/21/18    aw     Fix Klockwork P1, compilation and MISRA warning
06/29/18    sm     Initialize session codec type in context structure
06/12/18    sm     Use a common macro for memset
05/08/18    sm     Add support for 10 bit playback
04/11/18    sm     Fix timestamp calculation
04/04/18    sm     Add support output crop metadata
03/23/18    sm     Update the actual resolution instead of crop resolution
03/14/18    sm     Propagate EOS buffer with decoder stop command
03/07/18    sm     Update width and height in the correct field
01/18/18    sm     Add support for passthrough mode feature
12/12/17    sm     Add support for drop frames flags from venus
11/14/17    sm     Add support for UBWC
10/12/17    sm     Simplify buffer management logics for dynamic alloc mode
08/23/17    sm     Add support for single flush request for input and output port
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
#include <poll.h>
#include "hyp_videopriv_fe.h"
#include "hyp_videopriv.h"
#include "hyp_vidc_types.h"
#include "hyp_vidc_inf.h"
#include "linux_video_fe.h"
#include "linux_vdec_fe.h"
#include "linux_vdec_venc_common.h"
#include "MMCriticalSection.h"
#ifdef WIN32
#include "types.h"
#include "msm_vidc_dec.h"
#include "VideoPlatform.h"
#include "VideoComDef.h"
#include "msm_media_info.h"
#else

#include <ion/ion.h>
#include <omx_vdec.h>
#include <linux/videodev2.h>
#include <media/msm_media_info.h>
#endif
#include "hyp_debug.h"

/**===========================================================================

FUNCTION device_callback_dec

@brief  Hypervisor decode FE callback function

@param [in] msg pointer
@param [in] lenght
@param [in] void pointer for private data

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type device_callback_dec(uint8 *msg, uint32 length, void *cd)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    uint32 i = 0;
    fe_io_session_t *fe_ioss = (fe_io_session_t *)cd;
    vidc_frame_data_type* frame_data;
    long sec, usec;
    vidc_drv_msg_info_type *pEvent = (vidc_drv_msg_info_type *)msg;
    fe_linux_plt_data_t *plt_data = (fe_linux_plt_data_t *)fe_ioss->fe_plt_data;
    uint32 flags = 0;
    struct v4l2_event event;
    event_buf_type event_buf;

    UNUSED(length);

    HABMM_MEMSET(&event, 0, sizeof(struct v4l2_event));
    HABMM_MEMSET(&event_buf, 0, sizeof(event_buf_type));

    if (TRUE == fe_ioss->io_handle->passthrough_mode)
    {
        flags = POLLIN | POLLOUT;
        fe_ioss->fe_cb.handler(fe_ioss->fe_cb.context, &flags);
        return HYPV_STATUS_SUCCESS;
    }

    HYP_VIDEO_MSG_INFO("event type 0x%x event status %d",
                        pEvent->event_type, pEvent->status);
    switch (pEvent->event_type)
    {
    case VIDC_EVT_RESP_FLUSH_INPUT_DONE:
        {
            event.type = V4L2_EVENT_MSM_VIDC_FLUSH_DONE;
            *(uint32_t *)event.u.data = V4L2_QCOM_CMD_FLUSH_OUTPUT;
            hyp_enqueue(&plt_data->evt_queue, (void *)&event);
            flags = POLLPRI;
            fe_ioss->fe_cb.handler(fe_ioss->fe_cb.context, &flags);
            break;
        }
    case VIDC_EVT_INPUT_RECONFIG:
        {
            if (VIDC_ERR_UNSUPPORTED_STREAM == pEvent->status)
            {
                event.type = V4L2_EVENT_MSM_VIDC_HW_UNSUPPORTED;
            }
            else
            {
                event.type = V4L2_EVENT_MSM_VIDC_SYS_ERROR;
            }
            hyp_enqueue(&plt_data->evt_queue, (void *)&event);
            flags = POLLPRI;
            fe_ioss->fe_cb.handler(fe_ioss->fe_cb.context, &flags);
            break;
        }
    case VIDC_EVT_RESP_INPUT_DONE:
        {
            frame_data = &pEvent->payload.frame_data;
            if (fe_ioss->eos_buffer.data_fd == (int32)(uintptr_t)frame_data->frame_addr)
            {
               /* This is EOS buffer allocated internally by hyp-video.
                  Skip returning to client */
               dec_enc_free_eos_buffer(fe_ioss);
               HYP_VIDEO_MSG_HIGH("Free EOS buffer fd %ld",
                                   (unsigned long)frame_data->frame_addr );
            }
            else if (VIDC_ERR_UNSUPPORTED_STREAM == pEvent->status)
            {
                HYP_VIDEO_MSG_ERROR("unspported stream");
                event.type = V4L2_EVENT_MSM_VIDC_HW_UNSUPPORTED;
                hyp_enqueue(&plt_data->evt_queue, (void *)&event);
                flags = POLLPRI;
                fe_ioss->fe_cb.handler(fe_ioss->fe_cb.context, &flags);
            }
            else if (VIDC_ERR_HW_FATAL == pEvent->status)
            {
                HYP_VIDEO_MSG_ERROR("failed h/w fatal error- pHeader 0x%llx pBuffer %p",
                                     pEvent->payload.frame_data.frm_clnt_data,
                                     pEvent->payload.frame_data.frame_addr );
                event.type = V4L2_EVENT_MSM_VIDC_SYS_ERROR;
                hyp_enqueue(&plt_data->evt_queue, (void *)&event);
                flags = POLLPRI;
                fe_ioss->fe_cb.handler(fe_ioss->fe_cb.context, &flags);
            }
            else
            {
                event_buf.buf.type = V4L2_BUF_TYPE_VIDEO_OUTPUT_MPLANE;
                event_buf.buf.memory = V4L2_MEMORY_USERPTR;
                event_buf.buf.length = NUM_OUTPUT_BUFFER_PLANE_DEC;
                event_buf.buf_planes[0].m.userptr = (unsigned long)frame_data->frame_addr;
                event_buf.buf_planes[0].length = frame_data->alloc_len;
                event_buf.buf_planes[0].bytesused = frame_data->data_len;
                event_buf.buf_planes[0].reserved[1] = frame_data->offset;

                MM_CriticalSection_Enter(fe_ioss->io_handle->hEvtHandlerCritSection);
                if (NULL != plt_data->v4l2fe_etb_flag_info)
                {
                    for (i = 0; i< fe_ioss->input_buffer_count; i++)
                    {
                        if (0 != plt_data->v4l2fe_etb_flag_info[i].is_etb)
                        {
                            if (plt_data->v4l2fe_etb_flag_info[i].address == frame_data->frame_addr)
                            {
                                // found the flag information
                                event_buf.buf.flags |= plt_data->v4l2fe_etb_flag_info[i].flags;
                                plt_data->v4l2fe_etb_flag_info[i].is_etb = 0;
                            }
                        }
                    }
                }
                MM_CriticalSection_Leave(fe_ioss->io_handle->hEvtHandlerCritSection);

                if (frame_data->flags & VIDC_FRAME_FLAG_EOS)
                {
                    event_buf.buf.flags |= V4L2_QCOM_BUF_FLAG_EOS;
                }
                if (frame_data->flags & VIDC_FRAME_FLAG_CODECCONFIG)
                {
                    event_buf.buf.flags |= V4L2_QCOM_BUF_FLAG_CODECCONFIG;
                }
                if (frame_data->flags & VIDC_FRAME_FLAG_SYNCFRAME)
                {
                    event_buf.buf.flags |= V4L2_BUF_FLAG_KEYFRAME;
                }
                sec = (long) V4L2FE_CONVERT_USEC_TO_SEC(frame_data->timestamp);
                usec =(long) (frame_data->timestamp - (int64) V4L2FE_CONVERT_SEC_TO_USEC(sec));
                event_buf.buf.timestamp.tv_sec = sec;
                event_buf.buf.timestamp.tv_usec = usec;
                event_buf.buf.index = (unsigned int)frame_data->frm_clnt_data;
                HYP_VIDEO_MSG_HIGH("EBD: flag = 0x%x tv_sec = %ld tv_usec = %ld"
                                   " index = %d userptr = 0x%lx",
                                    event_buf.buf.flags, event_buf.buf.timestamp.tv_sec,
                                    event_buf.buf.timestamp.tv_usec, event_buf.buf.index,
                                    event_buf.buf_planes[0].m.userptr);

                hyp_enqueue(&plt_data->evt_input_buf_queue, (void *)&event_buf);
                flags = POLLOUT;
                fe_ioss->fe_cb.handler(fe_ioss->fe_cb.context, &flags);
            }
            break;
        }
    case VIDC_EVT_RESP_OUTPUT_DONE:
        {
            event_buf.buf.type = V4L2_BUF_TYPE_VIDEO_CAPTURE_MPLANE;
            event_buf.buf.memory = V4L2_MEMORY_USERPTR;
            event_buf.buf.length = NUM_CAPTURE_BUFFER_PLANE_DEC;
            frame_data = &pEvent->payload.frame_data;
            if (frame_data->flags & VIDC_FRAME_FLAG_EOS)
            {
                event_buf.buf.flags |= V4L2_QCOM_BUF_FLAG_EOS;
            }
            if (frame_data->flags & VIDC_FRAME_FLAG_CODECCONFIG)
            {
                event_buf.buf.flags |= V4L2_QCOM_BUF_FLAG_CODECCONFIG;
            }
            if (frame_data->flags & VIDC_FRAME_FLAG_SYNCFRAME)
            {
                event_buf.buf.flags |= V4L2_BUF_FLAG_KEYFRAME;
            }
            if (frame_data->flags & VIDC_FRAME_FLAG_DATACORRUPT)
            {
                event_buf.buf.flags |= V4L2_BUF_FLAG_DATA_CORRUPT;
            }
            if (frame_data->flags & VIDC_FRAME_FLAG_READONLY)
            {
                event_buf.buf.flags |= V4L2_QCOM_BUF_FLAG_READONLY;
            }
            if (frame_data->flags & VIDC_FRAME_FLAG_DROP_FRAME)
            {
                frame_data->data_len = 0;
            }
            event_buf.buf_planes[0].m.userptr = (unsigned long)frame_data->frame_addr;
            event_buf.buf_planes[1].m.userptr = (unsigned long)frame_data->metadata_addr;
            event_buf.buf_planes[0].bytesused = frame_data->data_len;
            event_buf.buf_planes[0].reserved[1] = frame_data->offset;
            event_buf.buf_planes[0].reserved[2] = frame_data->frame_decsp.luma_plane.left;
            event_buf.buf_planes[0].reserved[3] = frame_data->frame_decsp.luma_plane.top;
            event_buf.buf_planes[0].reserved[4] = frame_data->frame_decsp.luma_plane.width;
            event_buf.buf_planes[0].reserved[5] = frame_data->frame_decsp.luma_plane.height;
            event_buf.buf_planes[0].reserved[6] = fe_ioss->frame_size.width;
            event_buf.buf_planes[0].reserved[7] = fe_ioss->frame_size.height;
            event_buf.buf.index = (unsigned int)frame_data->frm_clnt_data;
            sec = (long) V4L2FE_CONVERT_USEC_TO_SEC(frame_data->timestamp);
            usec = (long) (frame_data->timestamp - (int64) V4L2FE_CONVERT_SEC_TO_USEC(sec));
            event_buf.buf.timestamp.tv_sec = sec;
            event_buf.buf.timestamp.tv_usec = usec;
            HYP_VIDEO_MSG_HIGH("FBD: flag = 0x%x tv_sec = %ld tv_usec = %ld"
                               " index = %d frame_addr = 0x%lx",
                                event_buf.buf.flags, event_buf.buf.timestamp.tv_sec,
                                event_buf.buf.timestamp.tv_usec, event_buf.buf.index,
                                event_buf.buf_planes[0].m.userptr);

            MM_CriticalSection_Enter( fe_ioss->lock_buffer );
            if (!(frame_data->flags & VIDC_FRAME_FLAG_READONLY))
            {
                dec_enc_rm_dyn_buf_ref(fe_ioss, frame_data);
            }
            MM_CriticalSection_Leave( fe_ioss->lock_buffer );

            hyp_enqueue(&plt_data->evt_output_buf_queue, (void *)&event_buf);
            flags = POLLIN;
            fe_ioss->fe_cb.handler(fe_ioss->fe_cb.context, &flags);
            break;
        }
    case VIDC_EVT_RESP_FLUSH_OUTPUT_DONE:
        {
            event.type = V4L2_EVENT_MSM_VIDC_FLUSH_DONE;
            *(uint32_t *)event.u.data = V4L2_QCOM_CMD_FLUSH_CAPTURE;

            hypv_session_t* hypv_session = fe_ioss->io_handle;
            MM_CriticalSection_Enter(fe_ioss->lock_buffer);
            hypv_session->flushing_output = FALSE;
            MM_CriticalSection_Leave(fe_ioss->lock_buffer);

            hyp_enqueue(&plt_data->evt_queue, (void *)&event);
            flags = POLLPRI;
            fe_ioss->fe_cb.handler(fe_ioss->fe_cb.context, &flags);
            break;
        }
    case VIDC_EVT_OUTPUT_RECONFIG:
        {
            vidc_frame_size_type frame_size;
            vidc_bit_depth_type bit_depth;
            uint32 isProgressive = 1;
            vidc_buffer_type buf_type;

            event.type = V4L2_EVENT_MSM_VIDC_PORT_SETTINGS_CHANGED_INSUFFICIENT;
            unsigned int *ptr = (unsigned int *)(void *)event.u.data;

            HABMM_MEMSET(&bit_depth, 0, sizeof(vidc_bit_depth_type));
            buf_type = VIDC_BUFFER_OUTPUT;

            bit_depth.buffer_type = buf_type;
            MM_CriticalSection_Enter(fe_ioss->lock_buffer);

            rc = dec_enc_get_drv_property(fe_ioss,
                                          VIDC_I_BIT_DEPTH,
                                          sizeof(vidc_bit_depth_type),
                                          (uint8 *)&bit_depth );

            /* update output pixel color format based on the bit depth */
            if (HYPV_STATUS_SUCCESS != rc)
            {
                ptr[2] = MSM_VIDC_BIT_DEPTH_8;
                HYP_VIDEO_MSG_ERROR("Query bit depth failed. Default to 8 bit");
            }
            else
            {
                if (VIDC_BITDEPTTH_8BIT == bit_depth.bit_depth)
                {
                    ptr[2] = MSM_VIDC_BIT_DEPTH_8;
                }
                else
                {
                    ptr[2] = MSM_VIDC_BIT_DEPTH_10;
                }
                HYP_VIDEO_MSG_INFO("Query bit depth %d", bit_depth.bit_depth);
            }
            fe_ioss->io_handle->bit_depth = ptr[2];

            HABMM_MEMSET(&frame_size, 0, sizeof(vidc_frame_size_type));
            frame_size.buf_type = buf_type;

            rc = dec_enc_get_drv_property(fe_ioss,
                                          VIDC_I_FRAME_SIZE,
                                          sizeof(vidc_frame_size_type),
                                          (uint8 *)&frame_size);
            if (HYPV_STATUS_SUCCESS == rc)
            {
                HYP_VIDEO_MSG_INFO("frame size, height=%d width=%d",
                                    frame_size.height, frame_size.width);
                fe_ioss->frame_size.height = frame_size.height;
                fe_ioss->frame_size.width = frame_size.width;
            }
            else
            {
                HYP_VIDEO_MSG_INFO("Failed to get frame size");
            }
            ptr[0] = fe_ioss->frame_size.height;
            ptr[1] = fe_ioss->frame_size.width;

            rc = dec_enc_get_drv_property(fe_ioss,
                                          VIDC_I_DEC_PROGRESSIVE_ONLY,
                                          sizeof(uint32),
                                          (uint8 *)&isProgressive);
            if (HYPV_STATUS_SUCCESS != rc)
            {
                HYP_VIDEO_MSG_HIGH("failed to query progressive.default to progressive");
                isProgressive = 1;
            }
            ptr[3] = isProgressive;

            MM_CriticalSection_Leave(fe_ioss->lock_buffer);

            hyp_enqueue(&plt_data->evt_queue, (void *)&event);
            flags = POLLPRI;
            fe_ioss->fe_cb.handler(fe_ioss->fe_cb.context, &flags);
            break;
        }
    case VIDC_EVT_ERR_HWFATAL:
    case VIDC_EVT_ERR_CLIENTFATAL:
        {
            event.type = V4L2_EVENT_MSM_VIDC_SYS_ERROR;
            hyp_enqueue(&plt_data->evt_queue, (void *)&event);
            flags = POLLPRI;
            fe_ioss->fe_cb.handler(fe_ioss->fe_cb.context, &flags);
            break;
        }
    case VIDC_EVT_RESP_START:
        {
            plt_data->state = V4L2FE_STATE_EXECUTING;
            MM_Signal_Set(fe_ioss->state_synch_obj);
            break;
        }
    case VIDC_EVT_RESP_STOP:
        {
            plt_data->state = V4L2FE_STATE_IDLE;
            MM_Signal_Set(fe_ioss->state_synch_obj);
            break;
        }
    case VIDC_EVT_RESP_PAUSE:
        {
            plt_data->state = V4L2FE_STATE_PAUSE;
            break;
        }
    case VIDC_EVT_RESP_RESUME:
        {
            plt_data->state = V4L2FE_STATE_EXECUTING;
            MM_Signal_Set(fe_ioss->state_synch_obj);
            break;
        }
    case VIDC_EVT_RESP_LOAD_RESOURCES:
        {
            plt_data->state = V4L2FE_STATE_IDLE;
            break;
        }
    case VIDC_EVT_RESP_RELEASE_RESOURCES:
        {
            plt_data->state = V4L2FE_STATE_LOADED;
            break;
        }
    case VIDC_EVT_RELEASE_BUFFER_REFERENCE:
        {
            hypv_session_t* hypv_session = fe_ioss->io_handle;
            frame_data = &pEvent->payload.frame_data;

            MM_CriticalSection_Enter(fe_ioss->lock_buffer);
            for (i = 0; i < fe_ioss->dynmaic_buf_entry_count; i++)
            {
                if ((int32)(uintptr_t)frame_data->frame_addr == fe_ioss->out_dynamic_info[i].fd)
                {
                    uint32 *ptr = (uint32 *)(void *)event.u.data;

                    ptr[0] = fe_ioss->out_dynamic_info[i].fd;
                    break;
                }
            }

            dec_enc_rm_dyn_buf_ref(fe_ioss, frame_data);
            if (1 == fe_ioss->out_dynamic_info[i].ref_count)
            {
                if (FALSE == hypv_session->flushing_output)
                {
                    /* queue pending FTB */
                    HYP_VIDEO_MSG_HIGH("Queue pending fbd. buffer %p",
                                        frame_data->frame_addr);
                    if (HYPV_STATUS_SUCCESS != hyp_device_ioctl(
                                                    fe_ioss->io_handle,
                                                    VIDC_IOCTL_FILL_OUTPUT_BUFFER,
                                                    (uint8 *)frame_data,
                                                    sizeof(vidc_frame_data_64b_type),
                                                    NULL, 0))
                    {
                        HYP_VIDEO_MSG_ERROR("failed to push pending FTB");
                    }
                }
                else
                {
                    pEvent->event_type = VIDC_EVT_RESP_OUTPUT_DONE;
                    MM_CriticalSection_Leave(fe_ioss->lock_buffer);
                    device_callback_dec(msg, length, cd);
                    MM_CriticalSection_Enter(fe_ioss->lock_buffer);
                }
            }

            event.type = V4L2_EVENT_MSM_VIDC_RELEASE_BUFFER_REFERENCE;
            hyp_enqueue(&plt_data->evt_queue, (void *)&event);
            flags = POLLPRI;
            fe_ioss->fe_cb.handler(fe_ioss->fe_cb.context, &flags);

            MM_CriticalSection_Leave( fe_ioss->lock_buffer );
            break;
        }
    default:
        {
            HYP_VIDEO_MSG_ERROR( "Unknown Event 0x%x", pEvent->event_type);
            break;
        }
    }

    return HYPV_STATUS_SUCCESS;
}

/**===========================================================================

FUNCTION v4l2fe_dec_s_fmt

@brief  Decoder FE set format

@param [in] fe_ioss pointer
@param [in] v4l2_format pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type v4l2fe_dec_s_fmt(fe_io_session_t* fe_ioss, struct v4l2_format* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_frame_size_type frame_size;
    vidc_buffer_type buf_type = VIDC_BUFFER_UNUSED;

    HYP_VIDEO_MSG_INFO("buf type %d, pixel format 0x%x", data->type,
                        data->fmt.pix_mp.pixelformat);
    if (V4L2_BUF_TYPE_VIDEO_CAPTURE_MPLANE == data->type)
    {
        vidc_color_format_config_type   color_format_config;
        HYP_VIDEO_MSG_INFO("width %d height %d", data->fmt.pix_mp.width,
                            data->fmt.pix_mp.height);
        if (TRUE == fe_ioss->io_handle->multi_stream_enable)
        {
            buf_type = VIDC_BUFFER_OUTPUT2;
        }
        else
        {
            buf_type = VIDC_BUFFER_OUTPUT;
        }
        frame_size.buf_type = color_format_config.buf_type = buf_type;

        dec_enc_set_buf_alloc_mode(fe_ioss, VIDC_BUFFER_MODE_DYNAMIC, buf_type);

        // program the color format
        if (V4L2_PIX_FMT_NV12 == data->fmt.pix_mp.pixelformat)
        {
            color_format_config.color_format = VIDC_COLOR_FORMAT_NV12;
        }
        else if (V4L2_PIX_FMT_NV12_UBWC == data->fmt.pix_mp.pixelformat)
        {
            color_format_config.color_format = VIDC_COLOR_FORMAT_NV12_UBWC;
        }
        else if (V4L2_PIX_FMT_NV12_TP10_UBWC == data->fmt.pix_mp.pixelformat)
        {
            color_format_config.color_format = VIDC_COLOR_FORMAT_YUV420_TP10_UBWC;
        }
        else if (V4L2_PIX_FMT_SDE_Y_CBCR_H2V2_P010_VENUS == data->fmt.pix_mp.pixelformat)
        {
            color_format_config.color_format = VIDC_COLOR_FORMAT_NV12_P010;
        }
        else
        {
            HYP_VIDEO_MSG_ERROR("Color format 0x%x not supported!", data->fmt.pix_mp.pixelformat);
            rc = HYPV_STATUS_FAIL;
        }
        if (HYPV_STATUS_SUCCESS == rc)
        {
            rc = dec_enc_set_drv_property(fe_ioss,
                    VIDC_I_COLOR_FORMAT,
                    sizeof(vidc_color_format_config_type),
                    ( uint8* )&color_format_config);
            if (HYPV_STATUS_SUCCESS == rc)
            {
                fe_ioss->color_format_config = color_format_config;
                fe_ioss->output_fourCC = data->fmt.pix_mp.pixelformat;
            }
        }
    }
    else if (V4L2_BUF_TYPE_VIDEO_OUTPUT_MPLANE == data->type)
    {
        frame_size.buf_type = VIDC_BUFFER_INPUT;

        // program the codec
        if (0 == fe_ioss->session_codec.codec)
        {
            vidc_session_codec_type session_codec;

            session_codec.session = VIDC_SESSION_DECODE;
            session_codec.codec = codecV4l2ToVidc(data->fmt.pix_mp.pixelformat);
            if (VIDC_CODEC_UNUSED != session_codec.codec)
            {
                // set the session_codec
                rc = dec_enc_set_drv_property(fe_ioss,
                    VIDC_I_SESSION_CODEC,
                    sizeof(vidc_session_codec_type),
                    ( uint8* )&session_codec );
                if (HYPV_STATUS_SUCCESS == rc)
                {

                    fe_ioss->input_fourCC = data->fmt.pix_mp.pixelformat;
                    fe_ioss->session_codec = session_codec;
                    fe_ioss->io_handle->codec = session_codec.codec;
                }
                else
                {
                    HYP_VIDEO_MSG_ERROR("failed to set drv property session codec");
                }
            }
            else
            {
                HYP_VIDEO_MSG_ERROR("unsupported codec");
                rc = HYPV_STATUS_FAIL;
            }

            // set dynamic buffer mode as default
            if ( HYPV_STATUS_FAIL != rc )
            {
                rc = dec_enc_set_buf_alloc_mode(fe_ioss, VIDC_BUFFER_MODE_DYNAMIC, VIDC_BUFFER_INPUT);
            }

        }
    }
    else
    {
        HYP_VIDEO_MSG_ERROR("failed to set dec format. bad buf type %d", data->type);
        rc = HYPV_STATUS_FAIL;
    }

    if (HYPV_STATUS_SUCCESS == rc)
    {

        frame_size.height = data->fmt.pix_mp.height;
        frame_size.width = data->fmt.pix_mp.width;

        rc = dec_enc_set_drv_property(fe_ioss,
            VIDC_I_FRAME_SIZE,
            sizeof(vidc_frame_size_type),
            ( uint8* )&frame_size );

        if (HYPV_STATUS_SUCCESS == rc)
        {
            fe_ioss->frame_size.height = frame_size.height;
            fe_ioss->frame_size.width = frame_size.width;
        }
        else
        {
            HYP_VIDEO_MSG_ERROR("failed to set frame size property. buf type %d",
                                 frame_size.buf_type);
            rc = HYPV_STATUS_FAIL;
        }
    }

    return rc;
}

/**===========================================================================

FUNCTION v4l2fe_dec_g_fmt

@brief  Decoder FE get format

@param [in] fe_ioss pointer
@param [in] v4l2_format pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type v4l2fe_dec_g_fmt(fe_io_session_t* fe_ioss, struct v4l2_format* data)
{
    vidc_buffer_type buffer_type;
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    uint32 pixel_format = 0;
    uint32 num_planes = 0;

    HYP_VIDEO_MSG_INFO("buf type is %d", data->type);
    if (V4L2_BUF_TYPE_VIDEO_CAPTURE_MPLANE == data->type)
    {
        if (TRUE == fe_ioss->io_handle->multi_stream_enable)
        {
            buffer_type = VIDC_BUFFER_OUTPUT2;
        }
        else
        {
            buffer_type = VIDC_BUFFER_OUTPUT;
        }
        pixel_format = fe_ioss->output_fourCC;
        num_planes = NUM_CAPTURE_BUFFER_PLANE_DEC;
    }
    else if (V4L2_BUF_TYPE_VIDEO_OUTPUT_MPLANE == data->type)
    {
        buffer_type = VIDC_BUFFER_INPUT;
        pixel_format = fe_ioss->input_fourCC;
        num_planes = NUM_OUTPUT_BUFFER_PLANE_DEC;
    }
    else
    {
        HYP_VIDEO_MSG_ERROR("unsupported type");
        rc = HYPV_STATUS_FAIL;
    }
    if (HYPV_STATUS_SUCCESS == rc)
    {
        vidc_frame_size_type frame_size;

        HABMM_MEMSET(&frame_size, 0, sizeof(vidc_frame_size_type));
        frame_size.buf_type = buffer_type;
        rc = dec_enc_get_drv_property(fe_ioss,
            VIDC_I_FRAME_SIZE,
            sizeof(vidc_frame_size_type),
            ( uint8* )&frame_size );
        if (HYPV_STATUS_SUCCESS != rc)
        {
            HYP_VIDEO_MSG_ERROR("failed to get drv property - VIDC_I_FRAME_SIZE vidc buf type %d",frame_size.buf_type);
        }
        else
        {
            uint32 stride = frame_size.width;
            uint32 scanlines = frame_size.height;

            vidc_buffer_reqmnts_type buffer_req_data;


            HABMM_MEMSET(&buffer_req_data, 0, sizeof(vidc_buffer_reqmnts_type));
            buffer_req_data.buf_type = buffer_type;


            if (VIDC_BUFFER_OUTPUT == buffer_type || VIDC_BUFFER_OUTPUT2 == buffer_type)
            {
                vidc_plane_def_type     planeDef;

                HABMM_MEMSET(&planeDef, 0, sizeof(vidc_plane_def_type));
                planeDef.buf_type       = buffer_type;
                planeDef.plane_index    = 1;    // Y plane
                rc = dec_enc_get_drv_property( fe_ioss,
                    VIDC_I_PLANE_DEF,
                    sizeof(vidc_plane_def_type),
                    ( uint8* )&planeDef );
                if (0 == rc)
                {
                    stride = planeDef.actual_stride;
                    scanlines = planeDef.actual_plane_buf_height;
                }
                else
                {
                    HYP_VIDEO_MSG_ERROR("failed to get drv property - VIDC_I_PLANE_DEF buffer type %d", planeDef.buf_type);
                }
            }
            rc = dec_enc_get_drv_property(fe_ioss,
                VIDC_I_BUFFER_REQUIREMENTS,
                sizeof(buffer_req_data),
                (uint8*)&buffer_req_data);

            // update the fmt information
            if (HYPV_STATUS_SUCCESS != rc)
            {
                HYP_VIDEO_MSG_ERROR("failed to get drv property - VIDC_I_BUFFER_REQUIREMENTS");
            }
            else
            {
                data->fmt.pix_mp.pixelformat = pixel_format;
                data->fmt.pix_mp.num_planes = (unsigned char)num_planes;
                data->fmt.pix_mp.height = frame_size.height;
                data->fmt.pix_mp.width = frame_size.width;
                data->fmt.pix_mp.plane_fmt[0].bytesperline = (unsigned short)stride;
                data->fmt.pix_mp.plane_fmt[0].reserved[0] = (unsigned short)scanlines;
                if (VIDC_BUFFER_INPUT == buffer_type)
                {
                    data->fmt.pix_mp.plane_fmt[0].sizeimage = V4L2FE_ALIGN(MAX_INPUT_BUFFER_SIZE, 4096);
                }
                else
                {
                    enum color_fmts color_format = mapV4l2colorfmt(pixel_format);

                    data->fmt.pix_mp.plane_fmt[0].sizeimage = VENUS_BUFFER_SIZE(color_format, frame_size.width, frame_size.height);
                }
                data->fmt.pix_mp.plane_fmt[1].bytesperline = (unsigned short)0;
                data->fmt.pix_mp.plane_fmt[1].reserved[0] = (unsigned short)0;
                data->fmt.pix_mp.plane_fmt[1].sizeimage = (unsigned int)0;
                if (VIDC_BUFFER_OUTPUT == buffer_type || VIDC_BUFFER_OUTPUT2 == buffer_type)
                {
                    // get the extra data information
                    HABMM_MEMSET(&buffer_req_data, 0, sizeof(vidc_buffer_reqmnts_type));
                    if (TRUE == fe_ioss->io_handle->multi_stream_enable)
                    {
                        buffer_req_data.buf_type = VIDC_BUFFER_METADATA_OUTPUT2;
                    }
                    else
                    {
                        buffer_req_data.buf_type = VIDC_BUFFER_METADATA_OUTPUT;
                    }
                    rc = dec_enc_get_drv_property( fe_ioss,
                        VIDC_I_BUFFER_REQUIREMENTS,
                        sizeof( buffer_req_data ),
                        ( uint8* )&buffer_req_data );

                    if (HYPV_STATUS_SUCCESS == rc)
                    {
                        data->fmt.pix_mp.plane_fmt[1].sizeimage = V4L2FE_ALIGN(buffer_req_data.size,buffer_req_data.align);
                        fe_ioss->output_metabuf_length = buffer_req_data.size;
                    }
                    else
                    {
                        HYP_VIDEO_MSG_ERROR("failed to get drv property - VIDC_I_BUFFER_REQUIREMENTS buf_type=%d", buffer_req_data.buf_type);
                        rc = HYPV_STATUS_SUCCESS;
                    }
                }
            }
            if ((fe_ioss->frame_size.buf_type == 0) ||
                (frame_size.buf_type == VIDC_BUFFER_OUTPUT) ||
                (frame_size.buf_type == VIDC_BUFFER_OUTPUT2))
            {
                fe_ioss->frame_size = frame_size;
            }
        }
    }
    return rc;
}

/**===========================================================================

FUNCTION v4l2fe_dec_reqbufs

@brief  Decoder FE request buffer

@param [in] fe_ioss pointer
@param [in] v4l2_requestbuffers pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type v4l2fe_dec_reqbufs(fe_io_session_t* fe_ioss, struct v4l2_requestbuffers* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;

    vidc_buffer_reqmnts_type buffer_req_data;

    HYP_VIDEO_MSG_INFO("request dec buffer for buf type %d", data->type);
    if (data->count == 0)
    {
        HYP_VIDEO_MSG_HIGH("buffer type %d count is 0", data->type);
        return rc;
    }

    HABMM_MEMSET(&buffer_req_data, 0, sizeof(vidc_buffer_reqmnts_type));
    if (V4L2_BUF_TYPE_VIDEO_CAPTURE_MPLANE == data->type)
    {
        if (TRUE == fe_ioss->io_handle->multi_stream_enable)
        {
            buffer_req_data.buf_type = VIDC_BUFFER_OUTPUT2;
        }
        else
        {
            buffer_req_data.buf_type = VIDC_BUFFER_OUTPUT;
        }
    }
    else
    {
        buffer_req_data.buf_type = VIDC_BUFFER_INPUT;
    }
    rc = dec_enc_get_drv_property( fe_ioss,
        VIDC_I_BUFFER_REQUIREMENTS,
        sizeof( buffer_req_data ),
        ( uint8* )&buffer_req_data );
    if (HYPV_STATUS_SUCCESS != rc)
    {
        HYP_VIDEO_MSG_ERROR("failed to get buf req drv property");
        buffer_req_data.actual_count = data->count;
    }
    else
    {
        HYP_VIDEO_MSG_HIGH("get buf req. buf type %d req count %d min count %d actual count %d",
                            data->type, data->count, buffer_req_data.min_count,
                            buffer_req_data.actual_count);
        if (VIDC_BUFFER_INPUT ==  buffer_req_data.buf_type)
        {
            if (MIN_INPUT_BUFFER_COUNT_DEC > data->count)
            {
                data->count = MIN_INPUT_BUFFER_COUNT_DEC;
            }
            if (buffer_req_data.actual_count <= data->count)
            {
                buffer_req_data.actual_count = data->count;
            }
            else
            {
                data->count = buffer_req_data.actual_count;
            }
        }
        else
        {
            if (buffer_req_data.min_count <= data->count)
            {
                buffer_req_data.actual_count = data->count;
            }
            else
            {
                if (buffer_req_data.min_count < MIN_OUTPUT_BUFFER_COUNT_DEC)
                {
                    buffer_req_data.min_count = MIN_OUTPUT_BUFFER_COUNT_DEC;
                }
                data->count = buffer_req_data.min_count;
                buffer_req_data.actual_count = data->count;
            }
        }

    }
    rc = dec_enc_set_drv_property( fe_ioss,
        VIDC_I_BUFFER_REQUIREMENTS,
        sizeof( buffer_req_data ),
        ( uint8* )&buffer_req_data );

    if (HYPV_STATUS_SUCCESS == rc)
    {
        HYP_VIDEO_MSG_HIGH("set buffer count to %d for buf type %d",
                            buffer_req_data.actual_count, data->type);
        if (VIDC_BUFFER_INPUT ==  buffer_req_data.buf_type)
        {
            fe_ioss->input_buffer_count = buffer_req_data.actual_count;
        }
        else
        {
            fe_ioss->output_buffer_count = buffer_req_data.actual_count;
            /* double the buffer entry to store client free/allocate fd dynamically */
            fe_ioss->dynmaic_buf_entry_count = 2 * buffer_req_data.actual_count;
        }
    }
    else
    {
        HYP_VIDEO_MSG_ERROR("failed to set buf req drv property");
    }
    return rc;
}

//
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_OUTPUT_ORDER)
//          => VIDC_IOCTL_SET_PROPERTY (VIDC_I_DEC_OUTPUT_ORDER)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_ALLOC_MODE_OUTPUT,V4L2_MPEG_VIDC_VIDEO_DYNAMIC)
//          => VIDC_IOCTL_SET_PROPERTY (VIDC_I_BUFFER_ALLOC_MODE)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_STREAM_FORMAT)
//          => VIDC_IOCTL_SET_PROPERTY(VIDC_I_NAL_STREAM_FORMAT)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_EXTRADATA,V4L2_MPEG_VIDC_EXTRADATA_INTERLACE_VIDEO)
//          => VIDC_IOCTL_SET_PROPERTY(VIDC_I_METADATA_HEADER,VIDC_METADATA_SCAN_FORMAT)
//
// TODO: the following list
// ------------------------
// VIDIOC_S_CTRL(id = V4L2_CID_MPEG_VIDC_VIDEO_DIVX_FORMAT; value=...4/5/6)
// VIDIOC_S_CTRL (V4L2_CID_MPEG_VIDC_VIDEO_CONCEAL_COLOR)
// VIDIOC_S_CTRL(id = V4L2_CID_MPEG_VIDC_VIDEO_MVC_BUFFER_LAYOUT; value=…TOP_BOTTOM)
// VIDIOC_S_CTRL(id = V4L2_CID_MPEG_VIDC_VIDEO_CONTINUE_DATA_TRANSFER)
// VIDIOC_S_CTRL(id = V4L2_CID_MPEG_VIDC_SET_PERF_LEVEL, value = ..._TURBO)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_NON_SECURE_OUTPUT2)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_STREAM_OUTPUT_MODE,V4L2_CID_MPEG_VIDC_VIDEO_STREAM_OUTPUT_SECONDARY)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_KEEP_ASPECT_RATIO)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_BUFFER_SIZE_LIMIT, buffer_size)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_SET_PERF_LEVEL, OMX_QCOM_PerfLevelNominal/_TURBO)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_PRIORITY,V4L2_MPEG_VIDC_VIDEO_PRIORITY_REALTIME_ENABLE/_DISABLE)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_OPERATING_RATE, #)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_EXTRADATA,V4L2_MPEG_VIDC_EXTRADATA_FRAME_RATE)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_EXTRADATA,V4L2_MPEG_VIDC_EXTRADATA_RECOVERY_POINT_SEI)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_EXTRADATA,V4L2_MPEG_VIDC_EXTRADATA_PANSCAN_WINDOW)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_EXTRADATA,V4L2_MPEG_VIDC_EXTRADATA_ASPECT_RATIO)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_EXTRADATA,V4L2_MPEG_VIDC_EXTRADATA_MPEG2_SEQDISP)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_EXTRADATA,V4L2_MPEG_VIDC_EXTRADATA_TIMESTAMP)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_EXTRADATA,V4L2_MPEG_VIDC_EXTRADATA_S3D_FRAME_PACKING)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_EXTRADATA,V4L2_MPEG_VIDC_EXTRADATA_FRAME_QP)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_EXTRADATA,V4L2_MPEG_VIDC_EXTRADATA_FRAME_BITS_INFO)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_EXTRADATA,V4L2_MPEG_VIDC_EXTRADATA_STREAM_USERDATA)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_EXTRADATA,V4L2_MPEG_VIDC_EXTRADATA_VQZIP_SEI)
//
/**===========================================================================

FUNCTION v4l2fe_dec_s_ctrl

@brief  Decoder FE set control

@param [in] fe_ioss pointer
@param [in] v4l2_control pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type v4l2fe_dec_s_ctrl(fe_io_session_t *fe_ioss, struct v4l2_control* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;

    HYP_VIDEO_MSG_INFO("data id %d data value %d", data->id, data->value);
    switch (data->id)
    {
    case V4L2_CID_MPEG_VIDC_VIDEO_OUTPUT_ORDER:
        {
            vidc_output_order_type vidc_op_order;
            if (V4L2_MPEG_VIDC_VIDEO_OUTPUT_ORDER_DISPLAY == data->value)
            {
                vidc_op_order.output_order = VIDC_DEC_ORDER_DISPLAY;
            }
            else
            {
                vidc_op_order.output_order = VIDC_DEC_ORDER_DECODE;
            }
            rc = dec_enc_set_drv_property(fe_ioss,
                VIDC_I_DEC_OUTPUT_ORDER,
                sizeof(vidc_output_order_type),
                ( uint8* )&vidc_op_order);
            if (HYPV_STATUS_SUCCESS != rc)
            {
                HYP_VIDEO_MSG_ERROR("failed to set drv output order property. order %d",
                                     vidc_op_order.output_order);
            }
        }
        break;
    case V4L2_CID_MPEG_VIDC_VIDEO_STREAM_FORMAT:
        {
            vidc_stream_format_type vidc_stream_fmt;
            vidc_stream_format_type nal_cap;

            if (V4L2_MPEG_VIDC_VIDEO_NAL_FORMAT_STARTCODES == data->value)
            {
                vidc_stream_fmt.nal_format = (uint32) VIDC_NAL_FORMAT_STARTCODES;
            }
            else if (V4L2_MPEG_VIDC_VIDEO_NAL_FORMAT_FOUR_BYTE_LENGTH == data->value)
            {
                vidc_stream_fmt.nal_format = (uint32) VIDC_NAL_FORMAT_FOUR_BYTE_LENGTH;
            }
            else
            {
                // default
                vidc_stream_fmt.nal_format = (uint32) VIDC_NAL_FORMAT_STARTCODES;
            }

            // get the supported NAL_STREAM_FORMAT
            rc = dec_enc_get_drv_property(fe_ioss, VIDC_I_CAPABILITY_NAL_STREAM_FORMAT,
                                          sizeof(vidc_stream_format_type), ( uint8* )&nal_cap);
            if (HYPV_STATUS_SUCCESS != rc)
            {
                HYP_VIDEO_MSG_ERROR("failed to get nal stream property for data id %d", data->id);
            }
            else
            {
                HYP_VIDEO_MSG_INFO("supported nal stream format 0x%x", nal_cap.nal_format);
                if (nal_cap.nal_format & vidc_stream_fmt.nal_format)
                {
                    rc = dec_enc_set_drv_property(fe_ioss,
                        VIDC_I_NAL_STREAM_FORMAT,
                        sizeof(vidc_stream_format_type),
                        ( uint8* )&vidc_stream_fmt);
                    if (HYPV_STATUS_SUCCESS != rc)
                    {
                        HYP_VIDEO_MSG_ERROR("failed to set drv property. data id %d nal format %d",
                                             data->id, vidc_stream_fmt.nal_format);
                    }
                }
                else
                {
                    HYP_VIDEO_MSG_HIGH("vidc not supported, this assume pass");
                }
            }
        }
        break;
    case V4L2_CID_MPEG_VIDC_VIDEO_EXTRADATA:
        {
            vidc_metadata_header_type meta_header;

            if (V4L2_MPEG_VIDC_EXTRADATA_INTERLACE_VIDEO == data->value)
            {
                meta_header.enable = TRUE;
                meta_header.client_type = VIDC_METADATA_SCAN_FORMAT;
                meta_header.metadata_type = VIDC_METADATA_SCAN_FORMAT;
                meta_header.port_index = V4L2FE_METADATA_DEFAULT_PORTINDEX_OUTPUT;
                meta_header.version = V4L2FE_METADATA_DEFAULT_VERSION;
                rc = dec_enc_set_drv_property(fe_ioss,
                    VIDC_I_METADATA_HEADER,
                    sizeof(vidc_metadata_header_type),
                    ( uint8* )&meta_header);
                if (HYPV_STATUS_SUCCESS != rc)
                {
                    HYP_VIDEO_MSG_ERROR("failed to set drv property for data id %d metadata type %d",
                                         data->id, meta_header.metadata_type);
                }
            }
            else if (V4L2_MPEG_VIDC_EXTRADATA_NUM_CONCEALED_MB == data->value)
            {
                meta_header.enable = TRUE;
                meta_header.client_type = VIDC_METADATA_CONCEALMB;
                meta_header.metadata_type = VIDC_METADATA_CONCEALMB;
                meta_header.port_index = V4L2FE_METADATA_DEFAULT_PORTINDEX_OUTPUT;
                meta_header.version = V4L2FE_METADATA_DEFAULT_VERSION;
                rc = dec_enc_set_drv_property(fe_ioss,
                    VIDC_I_METADATA_HEADER,
                    sizeof(vidc_metadata_header_type),
                    ( uint8* )&meta_header);
                if (HYPV_STATUS_SUCCESS != rc)
                {
                    HYP_VIDEO_MSG_ERROR("failed to set drv property for data id %d metadata type %d",
                                         data->id, meta_header.metadata_type);
                }
            }
            else if (V4L2_MPEG_VIDC_EXTRADATA_OUTPUT_CROP == data->value)
            {
                meta_header.enable = TRUE;
                meta_header.client_type = VIDC_METADATA_PROPERTY_INDEX_OUTPUT_CROP;
                meta_header.metadata_type = VIDC_METADATA_PROPERTY_INDEX_OUTPUT_CROP;
                meta_header.port_index = V4L2FE_METADATA_DEFAULT_PORTINDEX_OUTPUT;
                meta_header.version = V4L2FE_METADATA_DEFAULT_VERSION;
                rc = dec_enc_set_drv_property(fe_ioss,
                    VIDC_I_METADATA_HEADER,
                    sizeof(vidc_metadata_header_type),
                    ( uint8* )&meta_header);
                if (HYPV_STATUS_SUCCESS != rc)
                {
                    HYP_VIDEO_MSG_ERROR("failed to set drv property for data id %d metadata type %d",
                                         data->id, meta_header.metadata_type);
                }
            }
            else if (V4L2_MPEG_VIDC_EXTRADATA_VUI_DISPLAY == data->value)
            {
                meta_header.enable = TRUE;
                meta_header.client_type = VIDC_METADATA_VUI_DISPLAY_INFO;
                meta_header.metadata_type = VIDC_METADATA_VUI_DISPLAY_INFO;
                meta_header.port_index = V4L2FE_METADATA_DEFAULT_PORTINDEX_OUTPUT;
                meta_header.version = V4L2FE_METADATA_DEFAULT_VERSION;
                rc = dec_enc_set_drv_property(fe_ioss,
                    VIDC_I_METADATA_HEADER,
                    sizeof(vidc_metadata_header_type),
                    ( uint8* )&meta_header);
                if (HYPV_STATUS_SUCCESS != rc)
                {
                    HYP_VIDEO_MSG_ERROR("failed to set drv property - VIDC_I_METADATA_HEADER metadata type %d", meta_header.metadata_type);
                }
            }
            else
            {
                HYP_VIDEO_MSG_ERROR("unsupported video extradata value %d", data->value);
                rc = HYPV_STATUS_FAIL;
            }
        }
        break;
     case V4L2_CID_MPEG_VIDC_VIDEO_SECURE:
        {
            rc = dec_enc_s_secure_video(fe_ioss, data);
        }
        break;
      case V4L2_CID_MPEG_VIDC_VIDEO_LOWLATENCY_MODE:
        {
            rc = dec_enc_s_low_latency_mode(fe_ioss, data);
        }
        break;
    default:
        {
            HYP_VIDEO_MSG_ERROR("unsupported id %d", data->id);
            rc = HYPV_STATUS_FAIL;
        }

    }
    return rc;
}

/**===========================================================================

FUNCTION v4l2fe_dec_s_parm

@brief  Decoder FE set parameter

@param [in] fe_ioss pointer
@param [in] v4l2_streamparm pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type v4l2fe_dec_s_parm(fe_io_session_t* fe_ioss, struct v4l2_streamparm* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_frame_rate_type frame_rate;

    HABMM_MEMSET(&frame_rate, 0, sizeof(vidc_frame_rate_type));

    if (V4L2_BUF_TYPE_VIDEO_OUTPUT_MPLANE == data->type)
    {
        frame_rate.buf_type = VIDC_BUFFER_INPUT;

        // from spf to fps
        frame_rate.fps_denominator = data->parm.output.timeperframe.numerator;
        frame_rate.fps_numerator = data->parm.output.timeperframe.denominator;
        rc = dec_enc_set_drv_property(fe_ioss,
            VIDC_I_FRAME_RATE,
            sizeof(vidc_frame_rate_type),
            ( uint8* )&frame_rate);
        if (rc == HYPV_STATUS_SUCCESS)
        {
            HYP_VIDEO_MSG_INFO("set frame rate successfully. numerator=%d denominator=%d",
                                frame_rate.fps_numerator, frame_rate.fps_denominator);
        }
        else
        {
            HYP_VIDEO_MSG_ERROR("failed to set frame rate. numerator=%d denominator=%d",
                                 frame_rate.fps_numerator, frame_rate.fps_denominator);
        }
    }
    else
    {
        HYP_VIDEO_MSG_INFO("unsupported v4l2 buf type %d", data->type);
    }
    return rc;
}

// TO do after demo: (not need for demo)
// VIDIOC_G_CTRL(profile_control.id = V4L2_CID_MPEG_VIDEO_H264_PROFILE)
//          => VIDC_I_PROFILE
// VIDIOC_G_CTRL(profile_control.id = V4L2_CID_MPEG_VIDEO_H264_LEVEL)
//          => VIDC_I_LEVEL
// VIDIOC_G_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_SECURE_SCALING_THRESHOLD)
//          => ?
// VIDIOC_G_CTRL(V4L2_CID_MPEG_VIDEO_H264_ENTROPY_MODE)
//          => ?
//
/**===========================================================================

FUNCTION v4l2fe_dec_g_ctrl

@brief  Decoder FE get control

@param [in] fe_ioss pointer
@param [in] v4l2_control pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type v4l2fe_dec_g_ctrl(fe_io_session_t *fe_ioss, struct v4l2_control* data)
{
   vidc_buffer_type buffer_type;
   hypv_status_type rc = HYPV_STATUS_SUCCESS;

   HYP_VIDEO_MSG_INFO("get ctrl buf id is %d", data->id);
   if (V4L2_CID_MIN_BUFFERS_FOR_CAPTURE == data->id)
   {
       if (TRUE == fe_ioss->io_handle->multi_stream_enable)
       {
           buffer_type = VIDC_BUFFER_OUTPUT2;
       }
       else
       {
           buffer_type = VIDC_BUFFER_OUTPUT;
       }
   }
   else if (V4L2_CID_MIN_BUFFERS_FOR_OUTPUT == data->id)
   {
       buffer_type = VIDC_BUFFER_INPUT;
   }
   else
   {
       HYP_VIDEO_MSG_ERROR("unsupported type");
       rc = HYPV_STATUS_FAIL;
   }

   if (HYPV_STATUS_SUCCESS == rc)
   {
      vidc_buffer_reqmnts_type buffer_req_data;

      HABMM_MEMSET(&buffer_req_data, 0, sizeof(vidc_buffer_reqmnts_type));
      buffer_req_data.buf_type = buffer_type;


      rc = dec_enc_get_drv_property(fe_ioss,
          VIDC_I_BUFFER_REQUIREMENTS,
          sizeof(buffer_req_data),
          (uint8*)&buffer_req_data);

      // update the fmt information
      if (HYPV_STATUS_SUCCESS != rc)
      {
          HYP_VIDEO_MSG_ERROR("failed to get buffer requirement for buf type %d", buffer_type);
      }
      else
      {
         if (VIDC_BUFFER_OUTPUT == buffer_type)
         {
            data->value = ( buffer_req_data.min_count > MIN_OUTPUT_BUFFER_COUNT_DEC )
                           ? buffer_req_data.min_count : MIN_OUTPUT_BUFFER_COUNT_DEC;
         }
         else
         {
            data->value = ( buffer_req_data.actual_count > buffer_req_data.min_count )
                           ? buffer_req_data.actual_count : buffer_req_data.min_count;
         }
         HYP_VIDEO_MSG_HIGH("get ctrl buffer_type %d count %d",
                            buffer_type, data->value);
      }
   }
   return rc;

}

/**===========================================================================

FUNCTION v4l2fe_decoder_multistream_config

@brief  Configure multistream decode

@param [in] fe_ioss pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type v4l2fe_decoder_multistream_config(fe_io_session_t *fe_ioss)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;

    if (FALSE == fe_ioss->io_handle->multi_stream_enable)
    {
        /* enable multi stream */
        vidc_multi_stream_type  vidc_multi_stream;
        vidc_color_format_config_type vidc_color_format;

        HYP_VIDEO_MSG_HIGH("Enable multi stream");
        vidc_multi_stream.buf_type = VIDC_BUFFER_OUTPUT2;
        vidc_multi_stream.enable = TRUE;
        rc = dec_enc_set_drv_property(fe_ioss, VIDC_I_DEC_MULTI_STREAM,
                                      sizeof(vidc_multi_stream_type),
                                      ( uint8* )&vidc_multi_stream);
        vidc_multi_stream.buf_type = VIDC_BUFFER_OUTPUT;
        vidc_multi_stream.enable = FALSE;
        rc = dec_enc_set_drv_property(fe_ioss, VIDC_I_DEC_MULTI_STREAM,
                                      sizeof(vidc_multi_stream_type),
                                      ( uint8* )&vidc_multi_stream);
        if (HYPV_STATUS_SUCCESS != rc)
        {
            HYP_VIDEO_MSG_ERROR("error enabling multi stream %d", rc);
        }
        else
        {
            /* set property VIDC_I_COLOR_FORMAT on output */
            fe_ioss->io_handle->multi_stream_enable = TRUE;

            vidc_color_format.buf_type = VIDC_BUFFER_OUTPUT;
            if (MSM_VIDC_BIT_DEPTH_8 == fe_ioss->io_handle->bit_depth)
            {
                vidc_color_format.color_format = VIDC_COLOR_FORMAT_NV12_UBWC;
            }
            else if (MSM_VIDC_BIT_DEPTH_10 == fe_ioss->io_handle->bit_depth)
            {
                vidc_color_format.color_format = VIDC_COLOR_FORMAT_YUV420_TP10_UBWC;
            }
            else
            {
                vidc_color_format.color_format = VIDC_COLOR_FORMAT_NV12_UBWC;
            }

            if (HYPV_STATUS_SUCCESS != rc)
            {
                HYP_VIDEO_MSG_HIGH("set dpb color format to %d",
                                    vidc_color_format.color_format);
                rc = dec_enc_set_drv_property(fe_ioss, VIDC_I_COLOR_FORMAT,
                                              sizeof(vidc_color_format_config_type),
                                              ( uint8* )&vidc_color_format);
                if (HYPV_STATUS_SUCCESS != rc)
                {
                    HYP_VIDEO_MSG_ERROR("error setting dpb color format to %d",
                                         vidc_color_format.color_format);
                }
                else
                {
                    vidc_frame_size_type frame_size;
                    frame_size.buf_type = VIDC_BUFFER_OUTPUT2;
                    frame_size.height = fe_ioss->frame_size.height;
                    frame_size.width =  fe_ioss->frame_size.width;
                    rc = dec_enc_set_drv_property(fe_ioss,
                                                  VIDC_I_FRAME_SIZE,
                                                  sizeof(vidc_frame_size_type),
                                                  ( uint8* )&frame_size );
                    if (HYPV_STATUS_SUCCESS != rc)
                    {
                        HYP_VIDEO_MSG_ERROR("error setting opb frame size");
                    }
                }
            }
        }
    }

    return rc;
}

/**===========================================================================

FUNCTION v4l2fe_dec_query_profile

@brief  Decoder FE enumerate supported profiles for codec

@param [in] fe_ioss pointer
@param [in] v4l2_control pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type v4l2_dec_query_profile(fe_io_session_t *fe_ioss, struct v4l2_queryctrl* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_capability_profile_level_type payload;
    int profile_mask = 0;
    int index = 0;

    HYP_VIDEO_MSG_INFO("query profile for id %d", data->id);
    for (index = 0; HYPV_STATUS_SUCCESS == rc; index++)
    {
        payload.index = index;
        rc = dec_enc_get_drv_property(fe_ioss,
                VIDC_I_CAPABILITY_PROFILE_LEVEL,
                sizeof(vidc_capability_profile_level_type),
                (uint8*)&payload);
        profile_mask |= payload.profile;
    }

    data->flags = profile_mask;

    if (HYPV_STATUS_SUCCESS != rc && 1 == index)
    {
        HYP_VIDEO_MSG_ERROR("failed to drv property - VIDC_I_CAPABILITY_PROFILE_LEVEL");
    }
    else
    {
        rc = HYPV_STATUS_SUCCESS;
    }

    return rc;
}

/**===========================================================================

FUNCTION v4l2fe_dec_queryctrl

@brief  Decoder FE query control

@param [in] fe_ioss pointer
@param [in] v4l2_control pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type v4l2fe_dec_queryctrl(fe_io_session_t *fe_ioss, struct v4l2_queryctrl* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;

    switch (data->id)
    {
        case V4L2_CID_MPEG_VIDEO_H264_PROFILE:
        case V4L2_CID_MPEG_VIDC_VIDEO_HEVC_PROFILE:
        case V4L2_CID_MPEG_VIDC_VIDEO_MPEG2_PROFILE:
        case V4L2_CID_MPEG_VIDC_VIDEO_VP9_PROFILE:
        {
            rc = v4l2_dec_query_profile(fe_ioss, data);
            break;
        }
        case V4L2_CID_MPEG_VIDEO_MPEG4_LEVEL:
        case V4L2_CID_MPEG_VIDEO_H264_LEVEL:
        case V4L2_CID_MPEG_VIDC_VIDEO_HEVC_TIER_LEVEL:
        case V4L2_CID_MPEG_VIDC_VIDEO_MPEG2_LEVEL:
            HYP_VIDEO_MSG_ERROR("ToDo id %d", data->id);
            rc = HYPV_STATUS_SUCCESS;
            break;
        default:
            HYP_VIDEO_MSG_ERROR("unsupported id %d", data->id);
            rc = HYPV_STATUS_FAIL;
            break;
    }

    return rc;
}
