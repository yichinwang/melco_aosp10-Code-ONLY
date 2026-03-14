/*========================================================================

*//** @file linux_venc_fe.cpp

@par DESCRIPTION:
Linux video encoder hypervisor front-end implementation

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
05/27/20    sh     Add CS section to synchronize get_property call on driver
04/21/20    sj     Add support for HEIC/HEIF encoding
03/17/20    sm     Add multislice query controls
01/09/20    sm     Support for secure playback
11/18/19    sm     Extend rate control for encode usecase
11/04/19    sm     Enable secure video usecases
10/16/19    sm     Fix EOS buffer leakage
10/15/19    sm     Support flip and rotation simultaneously
08/23/19    sm     Enable extradata flag only when an extradata is set
08/23/19    sm     Add support for ROI QP
07/24/19    sm     Add conditional compilation for crop
07/18/19    sm     Alloc mode not invoked in execute state
07/09/19    sm     Add additional supported color format
06/27/19    sm     Add support for input crop
06/24/19    sm     Add support for flip, rotation and cleanups
06/17/19    sm     Enable intra refresh mode
04/11/19    sm     Align hypervisor event handling with native drivers
04/09/19    sm     Handle encoder buffer reference in dynamic mode
03/14/19    sm     Handle stop cmd for encoder
03/04/19    sm     Add dynamic buffer mode for encode usecase
03/04/19    sm     Add support for new v4l2 API
02/15/19    rz     Rename buffer req to buffer count
02/05/19    rz     Bringup changes for 8155
11/06/18    sh     Populate data_offset field in v4l2_plane
11/01/18    sm     Make use of a common function to map color formats
09/14/18    sh     Extract buffer address when index is passed during EOS
08/21/18    aw     Fix Klockwork P1, compilation and MISRA warning
06/29/18    sm     Initialize session codec type in context structure
06/12/18    sm     Add sequence header retrieval in FE
05/24/18    sm     Add support for more input color formats for encoder
05/17/18    sm     Bypass AU delimiter setting
04/12/18    aw     Fix color format issue for video encoder
04/11/18    sm     Fix timestamp calculation
04/02/18    sm     Make use of a common function to convert v4l2 to vidc codec
10/12/17    sm     Simplify buffer management logics for dynamic alloc mode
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
#include "linux_venc_fe.h"
#include "linux_vdec_venc_common.h"
#include "MMCriticalSection.h"
#ifdef WIN32
#include "types.h"
#include "msm_vidc_dec.h"
#include "VideoPlatform.h"
#include "VideoComDef.h"
#include "msm_vidc_enc.h"
#include "msm_media_info.h"
#else
#include <linux/videodev2.h>
#include <omx_video_base.h>
#include <media/msm_media_info.h>
#endif
#include "hyp_debug.h"

/**===========================================================================

FUNCTION device_callback_enc

@brief  Hypervisor encode FE callback function

@param [in] msg pointer
@param [in] lenght
@param [in] void pointer for private data

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type device_callback_enc(uint8 *msg, uint32 length, void *cd)
{
    vidc_drv_msg_info_type *pEvent = (vidc_drv_msg_info_type *)msg;
    fe_io_session_t *fe_ioss = (fe_io_session_t *)cd;
    fe_linux_plt_data_t *plt_data = (fe_linux_plt_data_t *)(fe_ioss->fe_plt_data);
    uint32 i = 0;
    vidc_frame_data_type* frame_data;
    long sec, usec;
    hypv_session_t* hypv_session = fe_ioss->io_handle;
    uint32 flags = 0;
    struct v4l2_event event;
    event_buf_type event_buf;

    UNUSED(length);

    HABMM_MEMSET(&event, 0, sizeof(struct v4l2_event));
    HABMM_MEMSET(&event_buf, 0, sizeof(event_buf_type));

    HYP_VIDEO_MSG_INFO("event type 0x%x event state %d",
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
    case VIDC_EVT_RESP_INPUT_DONE:
        {
            frame_data = &pEvent->payload.frame_data;
            if (VIDC_ERR_HW_FATAL == pEvent->status)
            {
                HYP_VIDEO_MSG_ERROR("h/w fatal error. pHeader 0x%llx pBuffer %p",
                                     pEvent->payload.frame_data.frm_clnt_data,
                                     pEvent->payload.frame_data.frame_addr );
            }
            else if (VIDC_ERR_SESSION_PICTURE_DROPPED == pEvent->status)
            {
                HYP_VIDEO_MSG_ERROR("picture dropped" );
            }
            else if (fe_ioss->eos_buffer.data_fd == (int32)(uintptr_t)frame_data->frame_addr)
            {
                /* This is EOS buffer allocated internally by FE
                 * Skip returning to client
                 */
                dec_enc_free_eos_buffer(fe_ioss);
                HYP_VIDEO_MSG_INFO("Free EOS buffer fd %ld",
                                    (unsigned long)frame_data->frame_addr);
            }
            else
            {
                event_buf.buf.type = V4L2_BUF_TYPE_VIDEO_OUTPUT_MPLANE;
                event_buf.buf.memory = V4L2_MEMORY_USERPTR;
                event_buf.buf_planes[0].m.userptr = (unsigned long)frame_data->frame_addr;
                event_buf.buf_planes[0].length = frame_data->alloc_len;
                event_buf.buf_planes[0].bytesused = frame_data->data_len;
                event_buf.buf_planes[0].reserved[1] = frame_data->offset;
                if (NULL != plt_data->v4l2fe_etb_flag_info)
                {
                    for (i = 0; i < fe_ioss->input_buffer_count; i++)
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
                event_buf.buf.length = NUM_OUTPUT_BUFFER_PLANE_ENC;
                HYP_VIDEO_MSG_HIGH("EBD: flag = 0x%x tv_sec = 0x%lx tv_usec = 0x%lx"
                                   " index = %x frame_addr = 0x%lx",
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

            MM_CriticalSection_Enter(fe_ioss->lock_buffer);

            frame_data = &pEvent->payload.frame_data;
            dec_enc_rm_dyn_buf_ref(fe_ioss, frame_data);

            hypv_session->fbd_count++;

            if ((1 == hypv_session->fbd_count) &&
                (VIDC_CODEC_VP8 != hypv_session->codec) &&
                (VIDC_CODEC_H263 != hypv_session->codec))
            {
                uint8 payload[MAX_SEQ_HEADER_LEN + sizeof(vidc_seq_hdr_64b_type)];
                vidc_seq_hdr_64b_type *pHeader = (vidc_seq_hdr_64b_type* )payload;
                pHeader->seq_hdr = ((unsigned long) payload + sizeof(vidc_seq_hdr_64b_type));
                pHeader->seq_hdr_len = MAX_SEQ_HEADER_LEN;
                hypv_status_type rc = HYPV_STATUS_SUCCESS;

                rc = dec_enc_get_drv_property(fe_ioss, VIDC_I_SEQUENCE_HEADER,
                                               sizeof(vidc_seq_hdr_64b_type) + MAX_SEQ_HEADER_LEN,
                                               payload);
                if (HYPV_STATUS_SUCCESS == rc)
                {
                    HYP_VIDEO_MSG_INFO("sequence header len = %d", pHeader->seq_hdr_len);
                    pHeader->seq_hdr = ((unsigned long)payload + sizeof(vidc_seq_hdr_64b_type));

                    uint8 *frame_addr = (uint8*)mmap(NULL, hypv_session->first_frame_info.alloc_len,
                                 PROT_READ|PROT_WRITE, MAP_SHARED,
                                 (int32)(uintptr_t) hypv_session->first_frame_info.frame_addr, 0);
                    if (MAP_FAILED == frame_data->frame_addr)
                    {
                        HYP_VIDEO_MSG_ERROR("mmap failed. errno: %d fd: %d size %d",
                                             errno, (int32)(uintptr_t) hypv_session->first_frame_info.frame_addr,
                                             hypv_session->first_frame_info.alloc_len);
                    }
                    else
                    {
                        /* copy sequence header to the first buffer */
                        HABMM_MEMCPY(frame_addr, (void *)pHeader->seq_hdr, pHeader->seq_hdr_len);
                        if (-1 == munmap(frame_addr, hypv_session->first_frame_info.alloc_len))
                        {
                            HYP_VIDEO_MSG_ERROR("munmap %p failed len %d",
                                                 frame_addr,
                                                 hypv_session->first_frame_info.alloc_len);
                        }
                    }
                    dec_enc_rm_dyn_buf_ref(fe_ioss, &hypv_session->first_frame_info);
                    event_buf.buf.flags = V4L2_QCOM_BUF_FLAG_CODECCONFIG;
                    event_buf.buf_planes[0].m.userptr = (unsigned long)hypv_session->first_frame_info.frame_addr;
                    event_buf.buf_planes[1].m.userptr = 0;
                    event_buf.buf_planes[0].length = frame_data->alloc_len;
                    event_buf.buf_planes[1].length = 0;
                    event_buf.buf_planes[0].bytesused = pHeader->seq_hdr_len;
                    event_buf.buf_planes[0].reserved[1] = 0;
                    event_buf.buf.timestamp.tv_sec = 0;
                    event_buf.buf.timestamp.tv_usec = 0;
                    event_buf.buf.length = NUM_CAPTURE_BUFFER_PLANE_ENC;
                    event_buf.buf.index = (unsigned int)hypv_session->first_frame_info.frm_clnt_data;
                    HYP_VIDEO_MSG_HIGH("FBD: First fbd. flag = 0x%x index = %d frame_addr = 0x%lx",
                                        event_buf.buf.flags, event_buf.buf.index,
                                        event_buf.buf_planes[0].m.userptr);

                    hyp_enqueue(&plt_data->evt_output_buf_queue, (void *)&event_buf);
                    HABMM_MEMSET(&event_buf, 0, sizeof(event_buf_type));
                    flags = POLLIN;
                    fe_ioss->fe_cb.handler(fe_ioss->fe_cb.context, &flags);
                }
                else
                {
                    HYP_VIDEO_MSG_ERROR("failed to get sequence header");
                    event.type = V4L2_EVENT_MSM_VIDC_SYS_ERROR;
                    hyp_enqueue(&plt_data->evt_queue, (void *)&event);
                    flags = POLLPRI;
                    fe_ioss->fe_cb.handler(fe_ioss->fe_cb.context, &flags);
                }
            }

            event_buf.buf.flags = 0;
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
            event_buf.buf_planes[0].m.userptr = (unsigned long)frame_data->frame_addr;
            event_buf.buf_planes[1].m.userptr = (unsigned long)frame_data->metadata_addr;
            event_buf.buf_planes[0].length = frame_data->alloc_len + fe_ioss->output_metabuf_length;
            event_buf.buf_planes[1].length = fe_ioss->output_metabuf_length;
            event_buf.buf_planes[0].bytesused = frame_data->data_len;
            event_buf.buf_planes[0].reserved[1] = frame_data->offset;
            event_buf.buf_planes[0].data_offset = frame_data->offset;
            sec = (long) V4L2FE_CONVERT_USEC_TO_SEC(frame_data->timestamp);
            usec = (long) (frame_data->timestamp - (int64) V4L2FE_CONVERT_SEC_TO_USEC(sec));
            event_buf.buf.timestamp.tv_sec = sec;
            event_buf.buf.timestamp.tv_usec = usec;
            event_buf.buf.length = NUM_CAPTURE_BUFFER_PLANE_ENC;
            event_buf.buf.index = (unsigned int)frame_data->frm_clnt_data;
            HYP_VIDEO_MSG_HIGH("FBD: flag = 0x%x tv_sec = %ld tv_usec = %ld"
                               " index = %d frame_addr = 0x%lx",
                                event_buf.buf.flags, event_buf.buf.timestamp.tv_sec,
                                event_buf.buf.timestamp.tv_usec, event_buf.buf.index,
                                event_buf.buf_planes[0].m.userptr);

            MM_CriticalSection_Leave(fe_ioss->lock_buffer);

            hyp_enqueue(&plt_data->evt_output_buf_queue, (void *)&event_buf);
            flags = POLLIN;
            fe_ioss->fe_cb.handler(fe_ioss->fe_cb.context, &flags);
            break;
        }
    case VIDC_EVT_RESP_FLUSH_OUTPUT_DONE:
        {
            event.type = V4L2_EVENT_MSM_VIDC_FLUSH_DONE;
            *(uint32_t *)event.u.data = V4L2_QCOM_CMD_FLUSH_CAPTURE;
            hyp_enqueue(&plt_data->evt_queue, (void *)&event);
            flags = POLLPRI;
            fe_ioss->fe_cb.handler(fe_ioss->fe_cb.context, &flags);
            break;
        }
    case VIDC_EVT_INFO_OUTPUT_RECONFIG:
        {
            // smooth streaming case - just info resolution change
            // the crop information should be reflected in the output buffer done
            HYP_VIDEO_MSG_ERROR("smooth streaming resolution change");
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
    default:
        {
            HYP_VIDEO_MSG_ERROR( "Unknown Event 0x%x", pEvent->event_type);
            break;
        }
    }
    return HYPV_STATUS_SUCCESS;
}

/**===========================================================================

FUNCTION enc_map_input_colorfmt

@brief  Convert color format type from v4l2 to hypervisor format type

@param [in] v4l2colorfmt

@dependencies
  None

@return
  Returns vidc_color_format_type

===========================================================================*/
static vidc_color_format_type enc_map_input_colorfmt(uint32 v4l2colorfmt)
{
    vidc_color_format_type vidc_colorfmt = VIDC_COLOR_FORMAT_UNUSED;

    switch(v4l2colorfmt)
    {
    case V4L2_PIX_FMT_NV12:
    case V4L2_PIX_FMT_NV12_512:
        vidc_colorfmt = VIDC_COLOR_FORMAT_NV12;
        break;
    case V4L2_PIX_FMT_NV12_UBWC:
        vidc_colorfmt = VIDC_COLOR_FORMAT_NV12_UBWC;
        break;
    case V4L2_PIX_FMT_NV21:
        vidc_colorfmt = VIDC_COLOR_FORMAT_NV21;
        break;
    case V4L2_PIX_FMT_RGB32:
        vidc_colorfmt = VIDC_COLOR_FORMAT_RGBA8888;
        break;
    case V4L2_PIX_FMT_RGBA8888_UBWC:
        vidc_colorfmt = VIDC_COLOR_FORMAT_RGBA8888_UBWC;
        break;
    case V4L2_PIX_FMT_SDE_Y_CBCR_H2V2_P010_VENUS:
        vidc_colorfmt = VIDC_COLOR_FORMAT_NV12_P010;
        break;
    case V4L2_PIX_FMT_NV12_TP10_UBWC:
        vidc_colorfmt = VIDC_COLOR_FORMAT_YUV420_TP10_UBWC;
        break;
    default:
        vidc_colorfmt = VIDC_COLOR_FORMAT_UNUSED;
    }

    return vidc_colorfmt;
}

/**===========================================================================

FUNCTION v4l2fe_enc_s_fmt

@brief  Encoder FE set format

@param [in] fe_ioss pointer
@param [in] v4l2_format pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type v4l2fe_enc_s_fmt(fe_io_session_t* fe_ioss, struct v4l2_format* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_frame_size_type frame_size;
    fe_linux_plt_data_t *linux_plt_data = (fe_linux_plt_data_t *)(fe_ioss->fe_plt_data);

    frame_size.height = data->fmt.pix_mp.height;
    frame_size.width = data->fmt.pix_mp.width;

    HYP_VIDEO_MSG_INFO("buf type %d", data->type);
    if (V4L2_BUF_TYPE_VIDEO_CAPTURE_MPLANE == data->type)
    {
        HYP_VIDEO_MSG_HIGH("width %d height %d color format 0x%x",
                            data->fmt.pix_mp.width, data->fmt.pix_mp.height,
                            data->fmt.pix_mp.pixelformat);
        frame_size.buf_type = VIDC_BUFFER_OUTPUT;
        if (0 == fe_ioss->output_fourCC)
        {
            vidc_session_codec_type session_codec;
            session_codec.session = fe_ioss->session_codec.session;
            session_codec.codec = codecV4l2ToVidc(data->fmt.pix_mp.pixelformat);
            if (VIDC_CODEC_UNUSED ==  session_codec.codec)
            {
                HYP_VIDEO_MSG_ERROR("unsupported codec 0x%x",
                                     data->fmt.pix_mp.pixelformat);
                rc = HYPV_STATUS_FAIL;
            }
            else
            {
                // set the session_codec
                rc = dec_enc_set_drv_property(fe_ioss,
                                              VIDC_I_SESSION_CODEC,
                                              sizeof(vidc_session_codec_type),
                                              ( uint8* )&session_codec );
                if (0 == rc)
                {
                    fe_ioss->output_fourCC = data->fmt.pix_mp.pixelformat;
                    fe_ioss->session_codec = session_codec;
                    fe_ioss->io_handle->codec = session_codec.codec;
                }
                else
                {
                    HYP_VIDEO_MSG_ERROR("failed to set drv session codec property."
                                        " session 0x%x codec 0x%x",
                                         session_codec.session, session_codec.codec);
                }
            }
        }
    }
    else if (V4L2_BUF_TYPE_VIDEO_OUTPUT_MPLANE == data->type)
    {
        HYP_VIDEO_MSG_INFO("pixel format 0x%x", data->fmt.pix_mp.pixelformat);
        frame_size.buf_type = VIDC_BUFFER_INPUT;

        if (0 != fe_ioss->session_codec.codec)
        {
            vidc_color_format_config_type color_format_config;
            color_format_config.buf_type = VIDC_BUFFER_INPUT;
            color_format_config.color_format = enc_map_input_colorfmt(data->fmt.pix_mp.pixelformat);
            if (VIDC_COLOR_FORMAT_UNUSED == color_format_config.color_format)
            {
                HYP_VIDEO_MSG_ERROR("unsupported color format 0x%x",
                                     data->fmt.pix_mp.pixelformat);
                rc = HYPV_STATUS_FAIL;
            }
            else
            {
                rc = dec_enc_set_drv_property(fe_ioss,
                                              VIDC_I_COLOR_FORMAT,
                                              sizeof(vidc_color_format_config_type),
                                              ( uint8* )&color_format_config);
                if (HYPV_STATUS_SUCCESS == rc)
                {
                    fe_ioss->color_format_config = color_format_config;
                    fe_ioss->input_fourCC = data->fmt.pix_mp.pixelformat;
                }
                else
                {
                    HYP_VIDEO_MSG_ERROR("failed to set drv color format property");
                }
            }
        }
    }
    else
    {
        HYP_VIDEO_MSG_ERROR("invalid mplane type %d", data->type);
        rc = HYPV_STATUS_FAIL;
    }

    if (HYPV_STATUS_SUCCESS == rc)
    {
        if (linux_plt_data->state == V4L2FE_STATE_EXECUTING)
        {
            HYP_VIDEO_MSG_ERROR("error calling set frame size in executing state");
        }
        else
        {
            if (!(V4L2_BUF_TYPE_VIDEO_CAPTURE_MPLANE == data->type) ||
                 !(VIDC_ROTATE_90 == fe_ioss->io_handle->rotate ||
                   VIDC_ROTATE_270 == fe_ioss->io_handle->rotate))
            {
                rc = dec_enc_set_drv_property(fe_ioss,
                                              VIDC_I_FRAME_SIZE,
                                              sizeof(vidc_frame_size_type),
                                              ( uint8* )&frame_size );
                if (HYPV_STATUS_SUCCESS != rc)
                {
                    HYP_VIDEO_MSG_ERROR("failed to set drv frame size property."
                                        " buf type %d width %d height %d rotate %d",
                                         frame_size.buf_type, frame_size.width,
                                         frame_size.height, fe_ioss->io_handle->rotate);
                }
                else
                {
                    HYP_VIDEO_MSG_HIGH("set drv frame size property."
                                       " buf type %d width %d height %d rotate %d",
                                        frame_size.buf_type, frame_size.width,
                                        frame_size.height, fe_ioss->io_handle->rotate);
                    fe_ioss->frame_size = frame_size;
                }
            }
            else
            {
               HYP_VIDEO_MSG_HIGH("skipping frame size set as rotation set to %d."
                                   " buf type %d width %d height %d",
                                   fe_ioss->io_handle->rotate, frame_size.buf_type,
                                   frame_size.width, frame_size.height);
            }
        }
    }

    return rc;
}

/**===========================================================================

FUNCTION get_frame_size_compressed

@brief  Get compressed frame size

@param [in] width
@param [in] height

@dependencies
  None

@return
  Returns size of frame(unsigned int)

===========================================================================*/
static unsigned int get_frame_size_compressed(unsigned int width, unsigned int height)
{
    int sz = V4L2FE_ALIGN(height, 32) * V4L2FE_ALIGN(width, 32) * 3 / 2;
    return V4L2FE_ALIGN(sz, 4096);
}

/**===========================================================================

FUNCTION v4l2fe_enc_g_fmt

@brief  Encoder FE get format

@param [in] fe_ioss pointer
@param [in] v4l2_format pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type v4l2fe_enc_g_fmt(fe_io_session_t* fe_ioss, struct v4l2_format* data)
{
    vidc_buffer_type buffer_type;
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    uint32 pixel_format = 0;
    uint32 num_planes = 0;
    uint32 binary_format = 0;

    HYP_VIDEO_MSG_INFO("buf type %d", data->type);
    if (V4L2_BUF_TYPE_VIDEO_CAPTURE_MPLANE == data->type)
    {
        buffer_type = VIDC_BUFFER_OUTPUT;
        pixel_format = fe_ioss->output_fourCC;
        num_planes = NUM_CAPTURE_BUFFER_PLANE_ENC;
        binary_format = 1;
    }
    else if (V4L2_BUF_TYPE_VIDEO_OUTPUT_MPLANE == data->type)
    {
        buffer_type = VIDC_BUFFER_INPUT;
        pixel_format = fe_ioss->input_fourCC;
        num_planes = NUM_OUTPUT_BUFFER_PLANE_ENC;
        binary_format = 0;
    }
    else
    {
        HYP_VIDEO_MSG_ERROR("unsupported buf type %d", data->type);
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
            HYP_VIDEO_MSG_ERROR("failed to get drv frame size property. buf type %d",
                                 frame_size.buf_type);
        }
        else
        {
            uint32 stride = frame_size.width;
            uint32 scanlines = frame_size.height;

            if ( 0 == binary_format)
            {
                vidc_plane_def_type plane_def;

                HABMM_MEMSET(&plane_def, 0, sizeof(vidc_plane_def_type));
                plane_def.buf_type = buffer_type;
                plane_def.plane_index = 1;    // Y plane
                rc = dec_enc_get_drv_property(fe_ioss,
                                              VIDC_I_PLANE_DEF,
                                              sizeof(vidc_plane_def_type),
                                              ( uint8* )&plane_def );
                if (HYPV_STATUS_SUCCESS == rc)
                {
                    stride = plane_def.actual_stride;
                    scanlines = plane_def.actual_plane_buf_height;
                }
                else
                {
                    HYP_VIDEO_MSG_ERROR("failed to get drv plane def property. buf type %d",
                                         plane_def.buf_type);
                }
            }

            vidc_buffer_reqmnts_type buffer_req_data;

            HABMM_MEMSET(&buffer_req_data, 0, sizeof(vidc_buffer_reqmnts_type));
            buffer_req_data.buf_type = buffer_type;

            rc = dec_enc_get_drv_property(fe_ioss,
                                          VIDC_I_BUFFER_REQUIREMENTS,
                                          sizeof( buffer_req_data ),
                                          (uint8*)&buffer_req_data );

            // update the fmt information
            if (HYPV_STATUS_SUCCESS != rc)
            {
                HYP_VIDEO_MSG_ERROR("failed to get drv buf requirement property. buf type %d",
                                     buffer_req_data.buf_type);
            }
            else
            {
                unsigned int linux_bufsize = 0;
                unsigned int vidc_bufsize = buffer_req_data.size;

                if (VIDC_BUFFER_OUTPUT == buffer_type)
                {
                    linux_bufsize = get_frame_size_compressed(frame_size.width, frame_size.height);
                }
                else
                {
                    enum color_fmts color_format = mapV4l2colorfmt(pixel_format);

                    linux_bufsize = VENUS_BUFFER_SIZE(color_format, frame_size.width, frame_size.height);
                }
                buffer_req_data.size = MAX(vidc_bufsize, linux_bufsize);
                HYP_VIDEO_MSG_INFO("buf type %d size %d linux buffsize = %d",
                                    buffer_type, vidc_bufsize, linux_bufsize);
                data->fmt.pix_mp.pixelformat = pixel_format;
                data->fmt.pix_mp.num_planes = (unsigned char)num_planes;
                data->fmt.pix_mp.height = frame_size.height;
                data->fmt.pix_mp.width = frame_size.width;
                data->fmt.pix_mp.plane_fmt[0].bytesperline = (unsigned short)stride;
                data->fmt.pix_mp.plane_fmt[0].reserved[0] = (unsigned short)scanlines;
                data->fmt.pix_mp.plane_fmt[0].sizeimage = V4L2FE_ALIGN((unsigned int)buffer_req_data.size, 4096);
                data->fmt.pix_mp.plane_fmt[1].bytesperline = (unsigned short)0;
                data->fmt.pix_mp.plane_fmt[1].reserved[0] = (unsigned short)0;
                data->fmt.pix_mp.plane_fmt[1].sizeimage = (unsigned int)0;

                /* get the extra data information */
                if (VIDC_BUFFER_INPUT == buffer_type)
                {
                    buffer_req_data.buf_type = VIDC_BUFFER_METADATA_INPUT;
                }
                else if (VIDC_BUFFER_OUTPUT == buffer_type)
                {
                    buffer_req_data.buf_type = VIDC_BUFFER_METADATA_OUTPUT;
                }

                HABMM_MEMSET(&buffer_req_data, 0, sizeof(vidc_buffer_reqmnts_type));
                buffer_req_data.buf_type = VIDC_BUFFER_METADATA_OUTPUT;
                rc = dec_enc_get_drv_property(fe_ioss,
                                              VIDC_I_BUFFER_REQUIREMENTS,
                                              sizeof( buffer_req_data ),
                                              ( uint8* )&buffer_req_data );

                if (HYPV_STATUS_SUCCESS == rc)
                {
                    data->fmt.pix_mp.plane_fmt[1].sizeimage = V4L2FE_ALIGN(buffer_req_data.size,
                                                                           buffer_req_data.align);
                    if (!data->fmt.pix_mp.plane_fmt[1].sizeimage)
                    {
                        data->fmt.pix_mp.plane_fmt[1].sizeimage = MAX_EXTRADATA_SIZE;
                    }
                    if (VIDC_BUFFER_OUTPUT == buffer_type)
                    {
                        fe_ioss->output_metabuf_length = data->fmt.pix_mp.plane_fmt[1].sizeimage;
                    }
                    HYP_VIDEO_MSG_INFO("buf type %d extradata bufsize %d", buffer_type,
                                         data->fmt.pix_mp.plane_fmt[1].sizeimage);
                }
                else
                {
                    HYP_VIDEO_MSG_ERROR("failed to get drv extradata buf requirement property. buf type %d",
                                         buffer_req_data.buf_type);
                    rc = HYPV_STATUS_SUCCESS;
                }
            }
        }
    }

    return rc;
}

/**===========================================================================

FUNCTION v4l2fe_enc_reqbufs

@brief  Encoder FE request buffer

@param [in] fe_ioss pointer
@param [in] v4l2_requestbuffers pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type v4l2fe_enc_reqbufs(fe_io_session_t* fe_ioss, struct v4l2_requestbuffers* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    uint32 existing_actual_count = 0;
    vidc_buffer_reqmnts_type buffer_req_data;
    vidc_buffer_type buf_type = VIDC_BUFFER_INPUT;
    fe_linux_plt_data_t *linux_plt_data = (fe_linux_plt_data_t *)(fe_ioss->fe_plt_data);

    if (data->count == 0)
    {
        HYP_VIDEO_MSG_INFO("reqbufs, buffer type %d count is 0", data->type);
        return rc;
    }
    HABMM_MEMSET(&buffer_req_data, 0, sizeof(vidc_buffer_reqmnts_type));

    HYP_VIDEO_MSG_INFO("reqbufs for type %d", data->type);
    if (V4L2_BUF_TYPE_VIDEO_CAPTURE_MPLANE == data->type)
    {
        buf_type = VIDC_BUFFER_OUTPUT;
    }
    else
    {
        buf_type = VIDC_BUFFER_INPUT;
    }
    buffer_req_data.buf_type = buf_type;
    rc = dec_enc_get_drv_property(fe_ioss,
                                  VIDC_I_BUFFER_REQUIREMENTS,
                                  sizeof( buffer_req_data ),
                                  ( uint8* )&buffer_req_data );
    existing_actual_count = buffer_req_data.actual_count;
    if (0 != rc)
    {
        HYP_VIDEO_MSG_ERROR("failed to get drv buf requirement property. buf type %d",
                             buffer_req_data.buf_type);
        buffer_req_data.actual_count = data->count;
    }
    else
    {
        if (buffer_req_data.min_count <= data->count)
        {
            buffer_req_data.actual_count = data->count;
        }
        else
        {
            data->count = buffer_req_data.min_count;
            buffer_req_data.actual_count = data->count;
        }
    }
    if (MIN_BUFFER_COUNT_ENC > buffer_req_data.actual_count)
    {
        buffer_req_data.actual_count = MIN_BUFFER_COUNT_ENC;
        data->count = MIN_BUFFER_COUNT_ENC;
    }
    if (existing_actual_count != buffer_req_data.actual_count)
    {
        rc = dec_enc_set_drv_property(fe_ioss,
                                      VIDC_I_BUFFER_REQUIREMENTS,
                                      sizeof( buffer_req_data ),
                                      ( uint8* )&buffer_req_data );
    }
    if (HYPV_STATUS_SUCCESS == rc)
    {
        HYP_VIDEO_MSG_INFO("set reqbufs buf type %d count = %d",
                            buffer_req_data.buf_type, buffer_req_data.actual_count);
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
        HYP_VIDEO_MSG_ERROR("reqbufs buf type %d failed, req %d, actual %d",
                             buffer_req_data.buf_type, data->count,
                             buffer_req_data.actual_count);
    }

    if (linux_plt_data->state != V4L2FE_STATE_EXECUTING)
    {
        /* set dynamic buffer mode as default */
        rc = dec_enc_set_buf_alloc_mode(fe_ioss, VIDC_BUFFER_MODE_DYNAMIC, buf_type);
        if (HYPV_STATUS_SUCCESS != rc)
        {
            HYP_VIDEO_MSG_ERROR("set dynamic alloc mode failed for buf type %d", buf_type);
        }
    }

    return rc;
}

/**===========================================================================

FUNCTION v4l2fe_enc_s_bitrate

@brief  Encoder FE set bitrate

@param [in] fe_ioss pointer
@param [in] v4l2_control pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
static hypv_status_type v4l2fe_enc_s_bitrate(fe_io_session_t *fe_ioss, struct v4l2_control* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_target_bitrate_type payload;

    HYP_VIDEO_MSG_INFO("bitrate %d", data->value);
    if (data->value > 0)
    {
        payload.target_bitrate = data->value;
        rc = dec_enc_set_drv_property(fe_ioss,
                                      VIDC_I_TARGET_BITRATE,
                                      sizeof(vidc_target_bitrate_type),
                                      ( uint8* )&payload);
        if (HYPV_STATUS_SUCCESS != rc)
        {
            HYP_VIDEO_MSG_ERROR("failed to set drv target bitrate property %d",
                                 payload.target_bitrate);
        }
    }
    return rc;
}

/**===========================================================================

FUNCTION v4l2fe_enc_s_rate_control

@brief  Encoder FE set rate control

@param [in] fe_ioss pointer
@param [in] v4l2_control pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
static hypv_status_type v4l2fe_enc_s_rate_control(fe_io_session_t *fe_ioss,
                                                  struct v4l2_control* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_rate_control_type payload;

    HYP_VIDEO_MSG_INFO("rate control %d", data->value);
    switch(data->value)
    {
        case V4L2_MPEG_VIDEO_BITRATE_MODE_RC_OFF:
            payload.rate_control = VIDC_RATE_CONTROL_OFF;
            break;
        case V4L2_MPEG_VIDEO_BITRATE_MODE_VBR:
            payload.rate_control = VIDC_RATE_CONTROL_VBR_CFR;
            break;
        case V4L2_MPEG_VIDEO_BITRATE_MODE_CBR_VFR:
            payload.rate_control = VIDC_RATE_CONTROL_CBR_VFR;
            break;
        case V4L2_MPEG_VIDEO_BITRATE_MODE_CBR:
            payload.rate_control = VIDC_RATE_CONTROL_CBR_CFR;
            break;
        case V4L2_MPEG_VIDEO_BITRATE_MODE_MBR:
            payload.rate_control = VIDC_RATE_CONTROL_MBR_CFR;
            break;
        case V4L2_MPEG_VIDEO_BITRATE_MODE_MBR_VFR:
            payload.rate_control = VIDC_RATE_CONTROL_MBR_VFR;
            break;
        case V4L2_MPEG_VIDEO_BITRATE_MODE_CQ:
            payload.rate_control = VIDC_RATE_CONTROL_CQ;
            break;
        default:
            rc = HYPV_STATUS_FAIL;
            HYP_VIDEO_MSG_ERROR("unsupported rate control %d", data->value);
    }

    if (HYPV_STATUS_SUCCESS == rc)
    {
        rc = dec_enc_set_drv_property(fe_ioss,
                                      VIDC_I_ENC_RATE_CONTROL,
                                      sizeof(vidc_rate_control_type),
                                      ( uint8* )&payload);
        if (HYPV_STATUS_SUCCESS != rc)
        {
            HYP_VIDEO_MSG_ERROR("failed to set drv rate control property %d",
                                 payload.rate_control);
        }
    }

    return rc;
}

/**===========================================================================

FUNCTION v4l2fe_enc_s_num_p_frames

@brief  Encoder FE set number of p frames

@param [in] fe_ioss pointer
@param [in] v4l2_control pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
static hypv_status_type v4l2fe_enc_s_num_p_frames(fe_io_session_t *fe_ioss, struct v4l2_control* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_iperiod_type payload;

    HYP_VIDEO_MSG_INFO("set %d p frames", data->value);
    payload.p_frames = data->value;
    payload.b_frames = fe_ioss->enc_iperiod.b_frames;

    rc = dec_enc_set_drv_property(fe_ioss,
                                  VIDC_I_ENC_INTRA_PERIOD,
                                  sizeof(vidc_iperiod_type),
                                 ( uint8* )&payload);
    if (HYPV_STATUS_SUCCESS != rc)
    {
        HYP_VIDEO_MSG_ERROR("failed to set drv intra period property p_frames %d b_frames %d",
                             payload.p_frames, payload.b_frames);
    }
    else
    {
        fe_ioss->enc_iperiod.p_frames = data->value;
    }

    return rc;
}

/**===========================================================================

FUNCTION v4l2fe_enc_s_num_b_frames

@brief  Encoder FE set number of b frames

@param [in] fe_ioss pointer
@param [in] v4l2_control pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
static hypv_status_type v4l2fe_enc_s_num_b_frames(fe_io_session_t *fe_ioss, struct v4l2_control* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_iperiod_type payload;

    HYP_VIDEO_MSG_INFO("set %d b frames", data->value);
    payload.b_frames = data->value;
    payload.p_frames = fe_ioss->enc_iperiod.p_frames;

    rc = dec_enc_set_drv_property(fe_ioss,
                                  VIDC_I_ENC_INTRA_PERIOD,
                                  sizeof(vidc_iperiod_type),
                                  ( uint8* )&payload);
    if (HYPV_STATUS_SUCCESS != rc)
    {
        HYP_VIDEO_MSG_ERROR("failed to set drv intra period property p_frames %d b_frames %d",
                             payload.p_frames, payload.b_frames);
    }
    else
    {
        fe_ioss->enc_iperiod.b_frames = data->value;
    }

    return rc;
}

/**===========================================================================

FUNCTION v4l2fe_enc_s_request_seq_header

@brief  Encoder FE set sequence header

@param [in] fe_ioss pointer
@param [in] v4l2_control pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
static hypv_status_type v4l2fe_enc_s_request_seq_header(fe_io_session_t *fe_ioss, struct v4l2_control* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_enable_type payload;
    boolean b_submit = TRUE;

    payload.enable = FALSE;

    if (V4L2_CID_MPEG_VIDEO_HEADER_MODE == data->id)
    {
        HYP_VIDEO_MSG_INFO("video header mode is %d", data->value);
        if ( V4L2_MPEG_VIDEO_HEADER_MODE_SEPARATE == data->value)
        {
            payload.enable = FALSE;
        }
        else if (V4L2_MPEG_VIDEO_HEADER_MODE_JOINED_WITH_1ST_FRAME == data->value)
        {
            payload.enable = TRUE;
        }
        else
        {
            HYP_VIDEO_MSG_ERROR("unsupported header mode of %d", data->value);
            b_submit = FALSE;
        }
    }

    if (b_submit)
    {
        rc = dec_enc_set_drv_property(fe_ioss,
                                      VIDC_I_ENC_SYNC_FRAME_SEQ_HDR,
                                      sizeof(vidc_enable_type),
                                      ( uint8* )&payload);
        if (HYPV_STATUS_SUCCESS != rc)
        {
            HYP_VIDEO_MSG_ERROR("failed to set drv sync frame seq hdr property enable %d",
                                 payload.enable);
        }
    }

    return rc;
}

/**===========================================================================

FUNCTION v4l2fe_enc_s_frame_qp

@brief  Encoder FE set frame QP

@param [in] fe_ioss pointer
@param [in] v4l2_control pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
static hypv_status_type v4l2fe_enc_s_frame_qp(fe_io_session_t *fe_ioss, struct v4l2_control* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_session_qp_type payload = fe_ioss->enc_qp;

    HYP_VIDEO_MSG_INFO("data id %d data value %d", data->id, data->value);
    if (V4L2_CID_MPEG_VIDC_VIDEO_I_FRAME_QP == data->id)
    {
        payload.i_frame_qp = data->value;
    }
    else if (V4L2_CID_MPEG_VIDC_VIDEO_P_FRAME_QP == data->id)
    {
        payload.p_frame_qp = data->value;
    }
    else if (V4L2_CID_MPEG_VIDC_VIDEO_B_FRAME_QP == data->id)
    {
        payload.b_frame_qp = data->value;
    }
    rc = dec_enc_set_drv_property(fe_ioss,
                                  VIDC_I_ENC_SESSION_QP,
                                  sizeof(vidc_session_qp_type),
                                  ( uint8* )&payload);
    if (HYPV_STATUS_SUCCESS != rc)
    {
        HYP_VIDEO_MSG_ERROR("failed to set drv qp property iframe_qp %d pframe_qp %d bframe_qp %d",
                             payload.i_frame_qp, payload.p_frame_qp, payload.b_frame_qp);
    }
    else
    {
        fe_ioss->enc_qp = payload;
    }

    return rc;
}

/**===========================================================================

FUNCTION v4l2fe_enc_s_max_qp

@brief  Encoder FE set max QP

@param [in] fe_ioss pointer
@param [in] v4l2_control pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
static hypv_status_type v4l2fe_enc_s_max_qp(fe_io_session_t *fe_ioss, struct v4l2_control* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_session_qp_range_type payload = fe_ioss->enc_qp_range;
    uint32 qp = data->value & 0xff;

    HYP_VIDEO_MSG_INFO("set max QP to %d", data->value);
    payload.layerID = 0;
    payload.qp_max_packed = (qp << 16) | (qp << 8) | qp;
    rc = dec_enc_set_drv_property(fe_ioss,
                                  VIDC_I_ENC_SESSION_QP_RANGE,
                                  sizeof(vidc_session_qp_range_type),
                                  ( uint8* )&payload);
    if (HYPV_STATUS_SUCCESS != rc)
    {
        HYP_VIDEO_MSG_ERROR("failed to set drv qp range property %x-%x",
                             payload.qp_min_packed, payload.qp_max_packed);
    }
    else
    {
        fe_ioss->enc_qp_range = payload;
    }

    return rc;
}

typedef struct
{
    uint32 v4l2_name;
    uint32 vidc_name;
}v4l2_vidc_table_t;

#define V4L2FE_H264_PROFILE_SIZE 5
v4l2_vidc_table_t h264_profile_v4l2_vidc[V4L2FE_H264_PROFILE_SIZE]={
    {V4L2_MPEG_VIDEO_H264_PROFILE_BASELINE, VIDC_PROFILE_H264_BASELINE},
    {V4L2_MPEG_VIDEO_H264_PROFILE_MAIN,VIDC_PROFILE_H264_MAIN},
    {V4L2_MPEG_VIDEO_H264_PROFILE_HIGH,VIDC_PROFILE_H264_HIGH},
    {V4L2_MPEG_VIDEO_H264_PROFILE_CONSTRAINED_BASELINE, VIDC_PROFILE_H264_CONSTRAINED_BASE},
    {V4L2_MPEG_VIDEO_H264_PROFILE_CONSTRAINED_HIGH,VIDC_PROFILE_H264_CONSTRAINED_HIGH}
};

#define V4L2FE_H265_PROFILE_SIZE 2
v4l2_vidc_table_t h265_profile_v4l2_vidc[V4L2FE_H265_PROFILE_SIZE]={
    {V4L2_MPEG_VIDC_VIDEO_HEVC_PROFILE_MAIN, VIDC_PROFILE_HEVC_MAIN},
    {V4L2_MPEG_VIDC_VIDEO_HEVC_PROFILE_MAIN10,VIDC_PROFILE_HEVC_MAIN10}
};

#define V4L2FE_H264_LEVEL_SIZE 16
v4l2_vidc_table_t h264_level_v4l2_vidc[V4L2FE_H264_LEVEL_SIZE]={
    {V4L2_MPEG_VIDEO_H264_LEVEL_1_0, VIDC_LEVEL_H264_1},
    {V4L2_MPEG_VIDEO_H264_LEVEL_1B,VIDC_LEVEL_H264_1b},
    {V4L2_MPEG_VIDEO_H264_LEVEL_1_1,VIDC_LEVEL_H264_1p1},
    {V4L2_MPEG_VIDEO_H264_LEVEL_1_2, VIDC_LEVEL_H264_1p2},
    {V4L2_MPEG_VIDEO_H264_LEVEL_1_3,VIDC_LEVEL_H264_1p3},
    {V4L2_MPEG_VIDEO_H264_LEVEL_2_0,VIDC_LEVEL_H264_2},
    {V4L2_MPEG_VIDEO_H264_LEVEL_2_1,VIDC_LEVEL_H264_2p1},
    {V4L2_MPEG_VIDEO_H264_LEVEL_2_2, VIDC_LEVEL_H264_2p2},
    {V4L2_MPEG_VIDEO_H264_LEVEL_3_0,VIDC_LEVEL_H264_3},
    {V4L2_MPEG_VIDEO_H264_LEVEL_3_1,VIDC_LEVEL_H264_3p1},
    {V4L2_MPEG_VIDEO_H264_LEVEL_3_2, VIDC_LEVEL_H264_3p2},
    {V4L2_MPEG_VIDEO_H264_LEVEL_4_0,VIDC_LEVEL_H264_4},
    {V4L2_MPEG_VIDEO_H264_LEVEL_4_1,VIDC_LEVEL_H264_4p1},
    {V4L2_MPEG_VIDEO_H264_LEVEL_4_2, VIDC_LEVEL_H264_4p2},
    {V4L2_MPEG_VIDEO_H264_LEVEL_5_0,VIDC_LEVEL_H264_5},
    {V4L2_MPEG_VIDEO_H264_LEVEL_5_1,VIDC_LEVEL_H264_5p1}
};

#define V4L2FE_H265_LEVEL_SIZE 13
v4l2_vidc_table_t h265_level_v4l2_vidc[V4L2FE_H265_LEVEL_SIZE]={
    {V4L2_MPEG_VIDC_VIDEO_HEVC_LEVEL_MAIN_TIER_LEVEL_1, VIDC_LEVEL_HEVC_1},
    {V4L2_MPEG_VIDC_VIDEO_HEVC_LEVEL_MAIN_TIER_LEVEL_2,VIDC_LEVEL_HEVC_2},
    {V4L2_MPEG_VIDC_VIDEO_HEVC_LEVEL_MAIN_TIER_LEVEL_2_1,VIDC_LEVEL_HEVC_21},
    {V4L2_MPEG_VIDC_VIDEO_HEVC_LEVEL_MAIN_TIER_LEVEL_3,VIDC_LEVEL_HEVC_3},
    {V4L2_MPEG_VIDC_VIDEO_HEVC_LEVEL_MAIN_TIER_LEVEL_3_1,VIDC_LEVEL_HEVC_31},
    {V4L2_MPEG_VIDC_VIDEO_HEVC_LEVEL_MAIN_TIER_LEVEL_4,VIDC_LEVEL_HEVC_4},
    {V4L2_MPEG_VIDC_VIDEO_HEVC_LEVEL_MAIN_TIER_LEVEL_4_1,VIDC_LEVEL_HEVC_41},
    {V4L2_MPEG_VIDC_VIDEO_HEVC_LEVEL_MAIN_TIER_LEVEL_5,VIDC_LEVEL_HEVC_5},
    {V4L2_MPEG_VIDC_VIDEO_HEVC_LEVEL_MAIN_TIER_LEVEL_5_1,VIDC_LEVEL_HEVC_51},
    {V4L2_MPEG_VIDC_VIDEO_HEVC_LEVEL_MAIN_TIER_LEVEL_5_2,VIDC_LEVEL_HEVC_52},
    {V4L2_MPEG_VIDC_VIDEO_HEVC_LEVEL_MAIN_TIER_LEVEL_6,VIDC_LEVEL_HEVC_6},
    {V4L2_MPEG_VIDC_VIDEO_HEVC_LEVEL_MAIN_TIER_LEVEL_6_1,VIDC_LEVEL_HEVC_61},
    {V4L2_MPEG_VIDC_VIDEO_HEVC_LEVEL_MAIN_TIER_LEVEL_6_2,VIDC_LEVEL_HEVC_62}
};

typedef enum
{
    V4L2_CONVERT_TO_VIDC = 0,
    V4L2_CONVERT_FROM_VIDC
} v4l2fe_conversion_mode;

/**===========================================================================

FUNCTION v4l2fe_convert

@brief  Convert v4l2 video profile to hypervisor profile

@param [in] v4l2_vidc_table_t
@param [in] tableSize
@param [in] name
@param [in] output_default
@param [in] v4l2fe_conversion_mode

@dependencies
  None

@return
  Returns profile

===========================================================================*/
static uint32 v4l2fe_convert(v4l2_vidc_table_t table[], uint32 tableSize, uint32 name,
                             uint32 output_default, v4l2fe_conversion_mode mode)
{
    uint32 i;
    uint32 output = output_default;

    for (i = 0; i < tableSize; i++)
    {
        if (V4L2_CONVERT_TO_VIDC == mode)
        {
            if (table[i].v4l2_name == name)
            {
                output = table[i].vidc_name;
                break;
            }
        }
        else
        {
            if (table[i].vidc_name == name)
            {
                output = table[i].v4l2_name;
                break;
            }
        }
    }

    return output;
}

/**===========================================================================

FUNCTION v4l2fe_enc_s_profile

@brief  Encoder FE set profile

@param [in] fe_ioss pointer
@param [in] v4l2_control pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
static hypv_status_type v4l2fe_enc_s_profile(fe_io_session_t *fe_ioss, struct v4l2_control* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_profile_type payload;

    HYP_VIDEO_MSG_INFO("set profile to %d", data->value);
    payload.profile = VIDC_PROFILE_H264_UNUSED;
    if (V4L2_CID_MPEG_VIDEO_H264_PROFILE == data->id)
    {
        payload.profile = v4l2fe_convert(h264_profile_v4l2_vidc,
                                         V4L2FE_H264_PROFILE_SIZE,
                                         data->value,
                                         VIDC_PROFILE_H264_UNUSED,
                                         V4L2_CONVERT_TO_VIDC);
    }
    else if (V4L2_CID_MPEG_VIDC_VIDEO_HEVC_PROFILE == data->id)
    {
        payload.profile = v4l2fe_convert(h265_profile_v4l2_vidc,
                                         V4L2FE_H265_PROFILE_SIZE,
                                         data->value,
                                         VIDC_PROFILE_HEVC_UNUSED,
                                         V4L2_CONVERT_TO_VIDC);
    }

    if (VIDC_PROFILE_H264_UNUSED != payload.profile)
    {
        rc = dec_enc_set_drv_property(fe_ioss,
                                      VIDC_I_PROFILE,
                                      sizeof(vidc_profile_type),
                                      ( uint8* )&payload);
        if (HYPV_STATUS_SUCCESS != rc)
        {
            HYP_VIDEO_MSG_ERROR("failed to set drv profile property 0x%x",
                                 payload.profile);
        }
    }
    else
    {
        rc = HYPV_STATUS_FAIL;
        HYP_VIDEO_MSG_ERROR("unsupported id %d profile 0x%x",
                             data->id, data->value);
    }

    return rc;
}

/**===========================================================================

FUNCTION v4l2fe_enc_s_level

@brief  Encoder FE set level

@param [in] fe_ioss pointer
@param [in] v4l2_control pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
static hypv_status_type v4l2fe_enc_s_level(fe_io_session_t *fe_ioss, struct v4l2_control* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_level_type payload;

    HYP_VIDEO_MSG_INFO("set level to %d", data->value);
    payload.level = VIDC_LEVEL_H264_UNUSED;
    if (V4L2_CID_MPEG_VIDEO_H264_LEVEL == data->id)
    {
        payload.level = v4l2fe_convert(h264_level_v4l2_vidc,
                                       V4L2FE_H264_LEVEL_SIZE,
                                       data->value,
                                       VIDC_LEVEL_H264_5p1,
                                       V4L2_CONVERT_TO_VIDC);
     }
    else if (V4L2_CID_MPEG_VIDC_VIDEO_HEVC_TIER_LEVEL == data->id)
    {
        payload.level = v4l2fe_convert(h265_level_v4l2_vidc,
                                       V4L2FE_H265_LEVEL_SIZE,
                                       data->value,
                                       VIDC_LEVEL_HEVC_62,
                                       V4L2_CONVERT_TO_VIDC);
    }
    if (VIDC_LEVEL_H264_UNUSED != payload.level)
    {
        rc = dec_enc_set_drv_property(fe_ioss,
                                      VIDC_I_LEVEL,
                                      sizeof(vidc_level_type),
                                      ( uint8* )&payload);
        if (HYPV_STATUS_SUCCESS != rc)
        {
            HYP_VIDEO_MSG_ERROR("failed to set drv level  property. level 0x%x",
                                 payload.level);
        }
    }
    else
    {
        rc = HYPV_STATUS_FAIL;
        HYP_VIDEO_MSG_ERROR("unsupported id %d level 0x%x",
                             data->id, data->value);
    }

    return rc;
}

/**===========================================================================

FUNCTION v4l2fe_enc_s_idr_period

@brief  Encoder FE set IDR period

@param [in] fe_ioss pointer
@param [in] v4l2_control pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
static hypv_status_type v4l2fe_enc_s_idr_period(fe_io_session_t *fe_ioss, struct v4l2_control* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_idr_period_type payload;

    HYP_VIDEO_MSG_INFO("set IDR period to %d", data->value);
    payload.idr_period = data->value;
    rc = dec_enc_set_drv_property(fe_ioss,
                                  VIDC_I_ENC_IDR_PERIOD,
                                  sizeof(vidc_idr_period_type),
                                  ( uint8* )&payload);
    if (HYPV_STATUS_SUCCESS != rc)
    {
        HYP_VIDEO_MSG_ERROR("failed to set drv IDR period property %d",
                             payload.idr_period);
    }

    return rc;
}

/**===========================================================================

FUNCTION v4l2fe_enc_s_h264_entropy_mode

@brief  Encoder FE set H264 entropy mode

@param [in] fe_ioss pointer
@param [in] v4l2_control pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
static hypv_status_type v4l2fe_enc_s_h264_entropy_mode(fe_io_session_t *fe_ioss, struct v4l2_control* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_entropy_control_type payload;

    payload.entropy_mode=VIDC_ENTROPY_UNUSED;

    HYP_VIDEO_MSG_INFO("entropy mode %d",data->value);
    if (V4L2_MPEG_VIDEO_H264_ENTROPY_MODE_CAVLC == data->value)
    {
        payload.entropy_mode=VIDC_ENTROPY_MODE_CAVLC;
        payload.cabac_model = VIDC_CABAC_MODEL_UNUSED;
    }
    else if (V4L2_MPEG_VIDEO_H264_ENTROPY_MODE_CABAC == data->value)
    {
        // will not submit this
        payload.entropy_mode=VIDC_ENTROPY_MODE_CABAC;
        if (VIDC_ENTROPY_MODE_CABAC == fe_ioss->enc_entropy.entropy_mode)
            payload.cabac_model = fe_ioss->enc_entropy.cabac_model;
        else
            payload.cabac_model = VIDC_CABAC_MODEL_NUMBER_0;
    }
    if (VIDC_ENTROPY_UNUSED != payload.entropy_mode)
    {
        rc = dec_enc_set_drv_property(fe_ioss,
                                      VIDC_I_ENC_H264_ENTROPY_CTRL,
                                      sizeof(vidc_entropy_control_type),
                                      ( uint8* )&payload);
        if (HYPV_STATUS_SUCCESS != rc)
        {
            HYP_VIDEO_MSG_ERROR("failed to set drv entropy mode property."
                                "  entropy_mode 0x%x cabac_model 0x%x",
                                 payload.entropy_mode,payload.cabac_model);
        }
        else
        {
            fe_ioss->enc_entropy = payload;
        }
    }
    else
    {
        rc = HYPV_STATUS_FAIL;
        HYP_VIDEO_MSG_ERROR("unsupported entropy mode %d", data->value);
    }

    return rc;
}

/**===========================================================================

FUNCTION v4l2fe_enc_s_multi_slice

@brief  Encoder FE set multi slice

@param [in] fe_ioss pointer
@param [in] v4l2_control pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
static hypv_status_type v4l2fe_enc_s_multi_slice(fe_io_session_t *fe_ioss, struct v4l2_control* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_multi_slice_type payload;

    payload.slice_mode = VIDC_MULTI_SLICE_UNUSED;
    payload.slice_size = 0;

    HYP_VIDEO_MSG_INFO("data id %d data value 0x%x", data->id, data->value);
    if (V4L2_CID_MPEG_VIDEO_MULTI_SLICE_MODE == data->id)
    {
        if (V4L2_MPEG_VIDEO_MULTI_SLICE_MODE_SINGLE == data->value)
            payload.slice_mode = VIDC_MULTI_SLICE_OFF;
        else if (V4L2_MPEG_VIDEO_MULTI_SICE_MODE_MAX_MB == data->value)
            payload.slice_mode = VIDC_MULTI_SLICE_BY_MB_COUNT;
        else if (V4L2_MPEG_VIDEO_MULTI_SICE_MODE_MAX_BYTES == data->value)
            payload.slice_mode = VIDC_MULTI_SLICE_BY_BYTE_COUNT;
    }
    else if (V4L2_CID_MPEG_VIDEO_MULTI_SLICE_MAX_MB == data->id)
    {
        payload.slice_mode = VIDC_MULTI_SLICE_BY_MB_COUNT;
        payload.slice_size = data->value;
    }
    else if (V4L2_CID_MPEG_VIDEO_MULTI_SLICE_MAX_BYTES == data->id)
    {
        payload.slice_mode = VIDC_MULTI_SLICE_BY_BYTE_COUNT;
        payload.slice_size = data->value;
    }
    if (VIDC_MULTI_SLICE_UNUSED != payload.slice_mode)
    {
        if ((VIDC_MULTI_SLICE_OFF == payload.slice_mode) || (0 != payload.slice_size))
        {
            rc = dec_enc_set_drv_property(fe_ioss,
                                          VIDC_I_ENC_MULTI_SLICE,
                                          sizeof(vidc_multi_slice_type),
                                          ( uint8* )&payload);
            if (HYPV_STATUS_SUCCESS != rc)
            {
                HYP_VIDEO_MSG_ERROR("failed to set drv multi slice property."
                                    " mode = 0x%x size = %d",
                                      payload.slice_mode,payload.slice_size);
            }
        }
    }
    else
    {
        rc = HYPV_STATUS_FAIL;
        HYP_VIDEO_MSG_ERROR("unsupported slice mode %d", data->value);
    }

    return rc;
}

/**===========================================================================

FUNCTION v4l2fe_enc_s_intra_refresh

@brief  Encoder FE set intra refresh

@param [in] fe_ioss pointer
@param [in] v4l2_control pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
static hypv_status_type v4l2fe_enc_s_intra_refresh(fe_io_session_t *fe_ioss, struct v4l2_control* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_intra_refresh_type payload;

    HABMM_MEMSET(&payload, 0, sizeof(vidc_intra_refresh_type));

    if (V4L2_CID_MPEG_VIDC_VIDEO_INTRA_REFRESH_MODE_CYCLIC == data->id)
    {
        payload.ir_mode = VIDC_INTRA_REFRESH_CYCLIC;
        payload.cir_mb_count = data->value;
    }
    else if (V4L2_CID_MPEG_VIDC_VIDEO_INTRA_REFRESH_RANDOM == data->id)
    {
        payload.ir_mode = VIDC_INTRA_REFRESH_RANDOM;
        payload.air_mb_count = data->value;
    }
    else
    {
        HYP_VIDEO_MSG_INFO("unknown intra refresh mode %d", data->id);
        rc = HYPV_STATUS_FAIL;
    }

    rc = dec_enc_set_drv_property(fe_ioss,
                                 VIDC_I_ENC_INTRA_REFRESH,
                                 sizeof(vidc_intra_refresh_type),
                                 ( uint8* )&payload);
    if (HYPV_STATUS_SUCCESS != rc)
    {
        HYP_VIDEO_MSG_ERROR("failed to set intra refresh property. id 0x%x valie %d",
                             data->id, data->value);
        rc = HYPV_STATUS_FAIL;
    }
    else
    {
        fe_ioss->enc_intra_refresh = payload;
    }

    return rc;
}

/**===========================================================================

FUNCTION v4l2fe_enc_s_loop_filter

@brief  Encoder FE set loop filter

@param [in] fe_ioss pointer
@param [in] v4l2_control pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
static hypv_status_type v4l2fe_enc_s_loop_filter(fe_io_session_t *fe_ioss, struct v4l2_control* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_db_control_type payload;
    boolean b_submit = FALSE;

    payload = fe_ioss->enc_db_control;
    if (0 == payload.db_mode)
    {
        payload.db_mode = VIDC_DB_UNUSED;
    }

    HYP_VIDEO_MSG_INFO("data id %d data value 0x%x", data->id, data->value);
    if (V4L2_CID_MPEG_VIDEO_H264_LOOP_FILTER_MODE == data->id)
    {
        if (V4L2_MPEG_VIDEO_H264_LOOP_FILTER_MODE_DISABLED == data->value)
        {
            payload.db_mode = VIDC_DB_DISABLE;
            b_submit = TRUE;
        }
        else if (V4L2_MPEG_VIDEO_H264_LOOP_FILTER_MODE_DISABLED_AT_SLICE_BOUNDARY == data->value)
        {
            payload.db_mode = VIDC_DB_SKIP_SLICE_BOUNDARY;
            b_submit = TRUE;
        }
        else if (V4L2_MPEG_VIDEO_H264_LOOP_FILTER_MODE_ENABLED  == data->value)
        {
            payload.db_mode = VIDC_DB_ALL_BLOCKING_BOUNDARY;
            b_submit = TRUE;
        }
    }
    else if (V4L2_CID_MPEG_VIDEO_H264_LOOP_FILTER_ALPHA == data->id)
    {
        payload.slice_alpha_offset = data->value;
        b_submit = TRUE;
    }
    else if (V4L2_CID_MPEG_VIDEO_H264_LOOP_FILTER_BETA == data->id)
    {
        payload.slice_beta_offset = data->value;
        b_submit = TRUE;
    }
    if (VIDC_DB_UNUSED != payload.db_mode)
    {
        if (b_submit)
        {
            rc = dec_enc_set_drv_property(fe_ioss,
                                          VIDC_I_ENC_H264_DEBLOCKING,
                                          sizeof(vidc_db_control_type),
                                          ( uint8* )&payload);
            if (HYPV_STATUS_SUCCESS != rc)
            {
                HYP_VIDEO_MSG_ERROR("failed to set drv deblocking  property."
                                    " mode 0x%x alpha %d beta %d",
                                    payload.db_mode, payload.slice_alpha_offset,
                                    payload.slice_beta_offset);
            }
        }
        if (HYPV_STATUS_SUCCESS == rc)
        {
            fe_ioss->enc_db_control = payload;
        }
    }
    else
    {
        rc = HYPV_STATUS_FAIL;
        HYP_VIDEO_MSG_ERROR("id 0x%x, value %d unsupported", data->id, data->value);
    }

    return rc;
}

/**===========================================================================

FUNCTION v4l2fe_enc_s_request_iframe

@brief  Encoder FE request iframe

@param [in] fe_ioss pointer
@param [in] v4l2_control pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
static hypv_status_type v4l2fe_enc_s_request_iframe(fe_io_session_t *fe_ioss, struct v4l2_control* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_enable_type payload;

    HYP_VIDEO_MSG_INFO("request iframe %d", data->value);
    if (0 == data->value)
        payload.enable = FALSE;
    else
        payload.enable = TRUE;
    rc = dec_enc_set_drv_property(fe_ioss,
                                  VIDC_I_ENC_REQUEST_SYNC_FRAME,
                                  sizeof(vidc_enable_type),
                                  ( uint8* )&payload);
    if (HYPV_STATUS_SUCCESS != rc)
    {
        rc = HYPV_STATUS_FAIL;
        HYP_VIDEO_MSG_ERROR("failed to set drv sync frame property. enable %d",
                             payload.enable);
    }
    return rc;
}

/**===========================================================================

FUNCTION v4l2fe_enc_s_flip

@brief  Encoder FE set flip

@param [in] fe_ioss pointer
@param [in] v4l2_control pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
static hypv_status_type v4l2fe_enc_s_flip(fe_io_session_t *fe_ioss,
                                          struct v4l2_control* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_spatial_transform_type payload;

    HYP_VIDEO_MSG_INFO("set flip %d", data->value);
    HABMM_MEMSET(&payload, 0, sizeof(vidc_spatial_transform_type));
    payload.rotate = fe_ioss->io_handle->rotate ?
                     fe_ioss->io_handle->rotate : VIDC_ROTATE_NONE;

    switch(data->value)
    {
        case V4L2_CID_MPEG_VIDC_VIDEO_FLIP_NONE:
            payload.flip = VIDC_FLIP_NONE;
            break;
        case V4L2_CID_MPEG_VIDC_VIDEO_FLIP_HORI:
            payload.flip = VIDC_FLIP_HORIZ;
            break;
        case V4L2_CID_MPEG_VIDC_VIDEO_FLIP_VERT:
            payload.flip = VIDC_FLIP_VERT;
            break;
        case V4L2_CID_MPEG_VIDC_VIDEO_FLIP_BOTH:
            payload.flip = VIDC_FLIP_BOTH;
            break;
        default:
            HYP_VIDEO_MSG_ERROR("unsupported flip value %d", data->value);
            rc = HYPV_STATUS_FAIL;
    }

    if (HYPV_STATUS_SUCCESS == rc)
    {
        rc = dec_enc_set_drv_property(fe_ioss,
                                      VIDC_I_VPE_SPATIAL_TRANSFORM,
                                      sizeof(vidc_spatial_transform_type),
                                      ( uint8* )&payload);
        if (HYPV_STATUS_SUCCESS != rc)
        {
            rc = HYPV_STATUS_FAIL;
            HYP_VIDEO_MSG_ERROR("failed to set drv flip property 0x%x",
                                 payload.flip);
        }
        else
        {
            fe_ioss->io_handle->flip = payload.flip;
        }
    }

    return rc;
}

/**===========================================================================

FUNCTION v4l2fe_enc_s_rotation

@brief  Encoder FE set rotation

@param [in] fe_ioss pointer
@param [in] v4l2_control pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
static hypv_status_type v4l2fe_enc_s_rotation(fe_io_session_t *fe_ioss,
                                              struct v4l2_control* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_spatial_transform_type payload;

    HYP_VIDEO_MSG_ERROR("set rotation %d", data->value);
    HABMM_MEMSET(&payload, 0, sizeof(vidc_spatial_transform_type));
    payload.flip = fe_ioss->io_handle->flip ?
                   fe_ioss->io_handle->flip : VIDC_FLIP_NONE;

    switch(data->value)
    {
        case 0:
            payload.rotate = VIDC_ROTATE_NONE;
            break;
        case 90:
            payload.rotate = VIDC_ROTATE_90;
            break;
        case 180:
            payload.rotate = VIDC_ROTATE_180;
            break;
        case 270:
            payload.rotate = VIDC_ROTATE_270;
            break;
        default:
            HYP_VIDEO_MSG_ERROR("unsupported rotation value %d", data->value);
            rc = HYPV_STATUS_FAIL;
    }

    if (HYPV_STATUS_SUCCESS == rc)
    {
        rc = dec_enc_set_drv_property(fe_ioss,
                                      VIDC_I_VPE_SPATIAL_TRANSFORM,
                                      sizeof(vidc_spatial_transform_type),
                                      ( uint8* )&payload);
        if (HYPV_STATUS_SUCCESS != rc)
        {
            rc = HYPV_STATUS_FAIL;
            HYP_VIDEO_MSG_ERROR("failed to set drv rotation property 0x%x",
                                 payload.rotate);
        }
        else
        {
            fe_ioss->io_handle->rotate = payload.rotate;

            /* flip resolution incase of 90/270 rotation */
            if (VIDC_ROTATE_90 ==  payload.rotate ||
                VIDC_ROTATE_270 == payload.rotate)
            {
                vidc_frame_size_type frame_size;

                frame_size.buf_type = VIDC_BUFFER_OUTPUT;
                frame_size.width = fe_ioss->frame_size.height;
                frame_size.height = fe_ioss->frame_size.width;

                rc = dec_enc_set_drv_property(fe_ioss,
                                              VIDC_I_FRAME_SIZE,
                                              sizeof(vidc_frame_size_type),
                                              ( uint8* )&frame_size );
                if (HYPV_STATUS_SUCCESS != rc)
                {
                    HYP_VIDEO_MSG_ERROR("failed to flip resolution buf type %d width %d height %d",
                                         frame_size.buf_type, frame_size.width, frame_size.height);
                }
                else
                {
                    HYP_VIDEO_MSG_INFO("set drv frame size property buf type %d width %d height %d",
                                        frame_size.buf_type, frame_size.width, frame_size.height);
                    fe_ioss->frame_size = frame_size;
                }
            }
        }
    }

    return rc;
}

/**===========================================================================
FUNCTION v4l2fe_enc_s_img_grid_enable

@brief  Encoder FE set image grid enable

@param [in] fe_ioss pointer
@param [in] v4l2_control pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
static hypv_status_type v4l2fe_enc_s_img_grid_enable(fe_io_session_t *fe_ioss, struct v4l2_control* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_enable_type payload;

    HYP_VIDEO_MSG_INFO("enable grid %d", data->value);
    if (0 == data->value)
    {
        payload.enable = FALSE;
    }
    else
    {
        payload.enable = TRUE;
    }
    rc = dec_enc_set_drv_property(fe_ioss,
                                  VIDC_I_ENC_ENABLE_GRID,
                                  sizeof(vidc_enable_type),
                                  ( uint8* )&payload);
    if (HYPV_STATUS_SUCCESS != rc)
    {
        rc = HYPV_STATUS_FAIL;
        HYP_VIDEO_MSG_ERROR("failed to enable grid %d",
                            payload.enable);
    }

    return rc;
}

/**===========================================================================

FUNCTION v4l2fe_enc_s_frame_quality

@brief  Encoder FE set frame quality

@param [in] fe_ioss pointer
@param [in] v4l2_control pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
static hypv_status_type v4l2fe_enc_s_frame_quality(fe_io_session_t *fe_ioss, struct v4l2_control* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_frame_quality_type payload;

    HYP_VIDEO_MSG_INFO("set frame quality %d", data->value);
    if (0 < data->value)
    {
        payload.frame_quality = data->value;
        rc = dec_enc_set_drv_property(fe_ioss,
                                  VIDC_I_ENC_FRAME_QUALITY,
                                  sizeof(vidc_frame_quality_type),
                                  ( uint8* )&payload);
        if (HYPV_STATUS_SUCCESS != rc)
        {
            rc = HYPV_STATUS_FAIL;
            HYP_VIDEO_MSG_ERROR("failed to set frame quality %d",
                                payload.frame_quality);
        }
    }

    return rc;
}

/**===========================================================================
FUNCTION v4l2fe_enc_s_bitrate_peak

@brief  Encoder FE set bitrate peak

@param [in] fe_ioss pointer
@param [in] v4l2_control pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
static hypv_status_type v4l2fe_enc_s_bitrate_peak(fe_io_session_t *fe_ioss, struct v4l2_control* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_bitrate_type payload;

    HYP_VIDEO_MSG_INFO("set bitrate peak to %d", data->value);
    payload.layer_id = 0;
    payload.bitrate = data->value;
    rc = dec_enc_set_drv_property(fe_ioss,
                                  VIDC_I_ENC_MAX_BITRATE,
                                  sizeof(vidc_bitrate_type),
                                  ( uint8* )&payload);
    if (HYPV_STATUS_SUCCESS != rc)
    {
        rc = HYPV_STATUS_FAIL;
        HYP_VIDEO_MSG_ERROR("failed to set drv max bitrate property. layer_id %d bitrate %d",
                             payload.layer_id, payload.bitrate);
    }

    return rc;
}

/**===========================================================================

FUNCTION v4l2fe_enc_s_extradata

@brief  Encoder FE set extradata

@param [in] fe_ioss pointer
@param [in] v4l2_control pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
static hypv_status_type v4l2fe_enc_s_extradata(fe_io_session_t *fe_ioss,
                                               struct v4l2_control* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_metadata_header_type meta_header;

    HYP_VIDEO_MSG_INFO("set extradata %d", data->value);

    switch (data->value)
    {
#ifdef V4L2_MPEG_VIDC_EXTRADATA_INPUT_CROP
    case V4L2_MPEG_VIDC_EXTRADATA_INPUT_CROP:
        meta_header.client_type = VIDC_METADATA_PROPERTY_INDEX_INPUT_CROP;
        meta_header.metadata_type = VIDC_METADATA_PROPERTY_INDEX_INPUT_CROP;
        meta_header.port_index = V4L2FE_METADATA_DEFAULT_PORTINDEX_INPUT;
        fe_ioss->io_handle->input_extradata_enable = TRUE;
        break;
#endif
    case V4L2_MPEG_VIDC_EXTRADATA_ROI_QP:
        meta_header.client_type = VIDC_METADATA_ROI_QP;
        meta_header.metadata_type = VIDC_METADATA_ROI_QP;
        meta_header.port_index = V4L2FE_METADATA_DEFAULT_PORTINDEX_INPUT;
        meta_header.version = V4L2FE_METADATA_DEFAULT_VERSION;
        fe_ioss->io_handle->input_extradata_enable = TRUE;
        break;
    default:
        rc = HYPV_STATUS_FAIL;
        HYP_VIDEO_MSG_ERROR("unsupported metadata property type %d", data->value);
    }

    if (HYPV_STATUS_SUCCESS == rc)
    {
        meta_header.enable = TRUE;
        meta_header.version = V4L2FE_METADATA_DEFAULT_VERSION;
        rc = dec_enc_set_drv_property(fe_ioss,
                                      VIDC_I_METADATA_HEADER,
                                      sizeof(vidc_metadata_header_type),
                                      ( uint8* )&meta_header);
        if (HYPV_STATUS_SUCCESS != rc)
        {
            HYP_VIDEO_MSG_ERROR("failed to set metadata header property type %d",
                                 meta_header.metadata_type);
        }
    }

    return rc;
}

/**===========================================================================

FUNCTION v4l2fe_enc_s_operating_rate

@brief  Encoder FE set operating rate

@param [in] fe_ioss pointer
@param [in] v4l2_control pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
static hypv_status_type v4l2fe_enc_s_operating_rate(fe_io_session_t *fe_ioss, struct v4l2_control* data)
{

    UNUSED(fe_ioss);
    UNUSED(data);

    HYP_VIDEO_MSG_INFO("unsupported");

    return HYPV_STATUS_FAIL;
}

//
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDEO_BITRATE)=>VIDC_IOCTL_SET_PROPERTY(VIDC_I_TARGET_BITRATE)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_RATE_CONTROL)=>VIDC_IOCTL_SET_PROPERTY(VIDC_I_ENC_RATE_CONTROL)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_NUM_P_FRAMES)=>VIDC_IOCTL_SET_PROPERTY(VIDC_I_ENC_INTRA_PERIOD)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_NUM_B_FRAMES)=>VIDC_IOCTL_SET_PROPERTY(VIDC_I_ENC_INTRA_PERIOD)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_REQUEST_SEQ_HEADER)=>VIDC_IOCTL_SET_PROPERTY(VIDC_I_ENC_SYNC_FRAME_SEQ_HDR)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDEO_H264_I_FRAME_QP)=>VIDC_IOCTL_SET_PROPERTY(VIDC_I_ENC_SESSION_QP)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDEO_H264_P_FRAME_QP)=>VIDC_IOCTL_SET_PROPERTY(VIDC_I_ENC_SESSION_QP)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDEO_H264_B_FRAME_QP)=>VIDC_IOCTL_SET_PROPERTY(VIDC_I_ENC_SESSION_QP)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDEO_H264_MIN_QP)=>VIDC_IOCTL_SET_PROPERTY(VIDC_I_ENC_SESSION_QP_RANGE)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDEO_H264_MAX_QP)=>VIDC_IOCTL_SET_PROPERTY(VIDC_I_ENC_SESSION_QP_RANGE)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_VP8_MIN_QP)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_VP8_MAX_QP)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDEO_H264_PROFILE)=>VIDC_IOCTL_SET_PROPERTY(VIDC_I_PROFILE)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_HEVC_PROFILE)=>VIDC_IOCTL_SET_PROPERTY(VIDC_I_PROFILE)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDEO_H264_LEVEL)=>VIDC_IOCTL_SET_PROPERTY(VIDC_I_LEVEL)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_HEVC_TIER_LEVEL)=>VIDC_IOCTL_SET_PROPERTY(VIDC_I_LEVEL)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_IDR_PERIOD)=>VIDC_IOCTL_SET_PROPERTY(VIDC_I_ENC_IDR_PERIOD)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDEO_H264_ENTROPY_MODE)=>VIDC_IOCTL_SET_PROPERTY(VIDC_I_ENC_H264_ENTROPY_CTRL)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_H264_CABAC_MODEL)=>VIDC_IOCTL_SET_PROPERTY(VIDC_I_ENC_H264_ENTROPY_CTRL)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDEO_MULTI_SLICE_MODE)=>VIDC_IOCTL_SET_PROPERTY(VIDC_I_ENC_MULTI_SLICE)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDEO_MULTI_SLICE_MAX_MB)=>VIDC_IOCTL_SET_PROPERTY(VIDC_I_ENC_MULTI_SLICE)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDEO_MULTI_SLICE_MAX_BYTES)=>VIDC_IOCTL_SET_PROPERTY(VIDC_I_ENC_MULTI_SLICE)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDEO_MULTI_SLICE_GOB)=>VIDC_IOCTL_SET_PROPERTY(VIDC_I_ENC_MULTI_SLICE)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_INTRA_REFRESH_MODE)=>VIDC_IOCTL_SET_PROPERTY(VIDC_I_ENC_INTRA_REFRESH)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_CIR_MBS)=>VIDC_IOCTL_SET_PROPERTY(VIDC_I_ENC_INTRA_REFRESH)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_AIR_MBS)=>VIDC_IOCTL_SET_PROPERTY(VIDC_I_ENC_INTRA_REFRESH)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_AIR_REF)=>VIDC_IOCTL_SET_PROPERTY(VIDC_I_ENC_INTRA_REFRESH)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDEO_H264_LOOP_FILTER_MODE)=>VIDC_IOCTL_SET_PROPERTY(VIDC_I_ENC_H264_DEBLOCKING)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDEO_H264_LOOP_FILTER_ALPHA)=>VIDC_IOCTL_SET_PROPERTY(VIDC_I_ENC_H264_DEBLOCKING)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDEO_H264_LOOP_FILTER_BETA)=>VIDC_IOCTL_SET_PROPERTY(VIDC_I_ENC_H264_DEBLOCKING)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_REQUEST_IFRAME)=>VIDC_IOCTL_SET_PROPERTY(VIDC_I_ENC_REQUEST_SYNC_FRAME)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_ROTATION)=>VIDC_IOCTL_SET_PROPERTY(VIDC_I_VPE_SPATIAL_TRANSFORM)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDEO_BITRATE_PEAK)=>VIDC_IOCTL_SET_PROPERTY(VIDC_I_ENC_MAX_BITRATE)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_OPERATING_RATE)=>VIDC_IOCTL_SET_PROPERTY(VIDC_I_FRAME_RATE)
// To do:
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_EXTRADATA.V4L2_MPEG_VIDC_EXTRADATA_MULTISLICE_INFO)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_EXTRADATA.V4L2_MPEG_VIDC_EXTRADATA_METADATA_MBI)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_EXTRADATA.V4L2_MPEG_VIDC_EXTRADATA_INPUT_CROP)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_EXTRADATA.V4L2_MPEG_VIDC_EXTRADATA_PQ_INFO)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_VP8_PROFILE_LEVEL)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_USELTRFRAME)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_MARKLTRFRAME)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_H264_PIC_ORDER_CNT)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_H264_VUI_TIMING_INFO)
// To do: QNX_NOT_SUPPORTED_YET
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_H264_AU_DELIMITER)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_MBI_STATISTICS_MODE)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_VQZIP_SEI)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_EXTRADATA:V4L2_MPEG_VIDC_EXTRADATA_YUV_STATS)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_MAX_HIERP_LAYERS)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_HIER_P_NUM_LAYERS)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_H264_NAL_SVC)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_HIER_B_NUM_LAYERS)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDEO_MULTI_SLICE_DELIVERY_MODE)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_DEINTERLACE)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_PERF_MODE)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_CONFIG_QP)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_BASELAYER_ID)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_VPX_ERROR_RESILIENCE)
// VIDIOC_S_CTRL(V4L2_CID_MPEG_VIDC_VIDEO_PRIORITY)
// VIDIOC_S_CTRL(V4L2_CID_VIDC_QBUF_MODE)
/**===========================================================================

FUNCTION v4l2fe_enc_s_ctrl

@brief  Encoder FE set control

@param [in] fe_ioss pointer
@param [in] v4l2_control pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type v4l2fe_enc_s_ctrl(fe_io_session_t *fe_ioss, struct v4l2_control* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;

    HYP_VIDEO_MSG_INFO("encode set control id %d value %d",
                        data->id, data->value);
    switch (data->id)
    {
    case V4L2_CID_MPEG_VIDEO_BITRATE_MODE:
        rc = v4l2fe_enc_s_rate_control(fe_ioss, data);
        break;
    case V4L2_CID_MPEG_VIDEO_BITRATE:
        rc = v4l2fe_enc_s_bitrate(fe_ioss, data);
        break;
    case V4L2_CID_MPEG_VIDEO_HEADER_MODE:
        rc = v4l2fe_enc_s_request_seq_header(fe_ioss, data);
        break;
    case V4L2_CID_MPEG_VIDEO_H264_PROFILE:
    case V4L2_CID_MPEG_VIDC_VIDEO_HEVC_PROFILE:
        rc = v4l2fe_enc_s_profile(fe_ioss, data);
        break;
    case V4L2_CID_MPEG_VIDEO_H264_LEVEL:
    case V4L2_CID_MPEG_VIDC_VIDEO_HEVC_TIER_LEVEL:
        rc = v4l2fe_enc_s_level(fe_ioss, data);
        break;
    case V4L2_CID_MPEG_VIDC_VIDEO_NUM_P_FRAMES:
        rc = v4l2fe_enc_s_num_p_frames(fe_ioss, data);
        break;
    case V4L2_CID_MPEG_VIDC_VIDEO_NUM_B_FRAMES:
        rc = v4l2fe_enc_s_num_b_frames(fe_ioss, data);
        break;
    case V4L2_CID_MPEG_VIDC_VIDEO_IDR_PERIOD:
        rc = v4l2fe_enc_s_idr_period(fe_ioss, data);
        break;
    case V4L2_CID_MPEG_VIDEO_H264_MIN_QP:
    case V4L2_CID_MPEG_VIDEO_VPX_MIN_QP:
        {
            // assume min is called first before max
            uint32 qp = data->value & 0xff;
            fe_ioss->enc_qp_range.qp_min_packed = (qp << 16) | (qp << 8) | qp;
            rc = HYPV_STATUS_SUCCESS;
        }
        break;
    case V4L2_CID_MPEG_VIDEO_H264_MAX_QP:
    case V4L2_CID_MPEG_VIDEO_VPX_MAX_QP:
        rc = v4l2fe_enc_s_max_qp(fe_ioss, data);
        break;
    case V4L2_CID_MPEG_VIDC_VIDEO_I_FRAME_QP:
    case V4L2_CID_MPEG_VIDC_VIDEO_P_FRAME_QP:
    case V4L2_CID_MPEG_VIDC_VIDEO_B_FRAME_QP:
        rc = v4l2fe_enc_s_frame_qp(fe_ioss, data);
        break;
    case V4L2_CID_MPEG_VIDEO_H264_ENTROPY_MODE:
        rc = v4l2fe_enc_s_h264_entropy_mode(fe_ioss, data);
        break;
    case V4L2_CID_MPEG_VIDEO_MULTI_SLICE_MODE:
    case V4L2_CID_MPEG_VIDEO_MULTI_SLICE_MAX_MB:
    case V4L2_CID_MPEG_VIDEO_MULTI_SLICE_MAX_BYTES:
        rc = v4l2fe_enc_s_multi_slice(fe_ioss, data);
        break;
    case V4L2_CID_MPEG_VIDC_VIDEO_INTRA_REFRESH_MODE_CYCLIC:
        rc = v4l2fe_enc_s_intra_refresh(fe_ioss, data);
        break;
    case V4L2_CID_MPEG_VIDEO_H264_LOOP_FILTER_MODE:
    case V4L2_CID_MPEG_VIDEO_H264_LOOP_FILTER_ALPHA:
    case V4L2_CID_MPEG_VIDEO_H264_LOOP_FILTER_BETA:
        rc = v4l2fe_enc_s_loop_filter(fe_ioss, data);
        break;
    case V4L2_CID_MPEG_VIDC_VIDEO_REQUEST_IFRAME:
        rc = v4l2fe_enc_s_request_iframe(fe_ioss, data);
        break;
    case V4L2_CID_ROTATE:
        rc = v4l2fe_enc_s_rotation(fe_ioss, data);
        break;
    case V4L2_CID_MPEG_VIDC_VIDEO_FLIP:
        rc = v4l2fe_enc_s_flip(fe_ioss, data);
        break;
    case V4L2_CID_MPEG_VIDEO_BITRATE_PEAK:
        rc = v4l2fe_enc_s_bitrate_peak(fe_ioss, data);
        break;
    case V4L2_CID_MPEG_VIDC_VIDEO_OPERATING_RATE:
        rc = v4l2fe_enc_s_operating_rate(fe_ioss, data);
        break;
    case V4L2_CID_MPEG_VIDC_VIDEO_EXTRADATA:
        rc = v4l2fe_enc_s_extradata(fe_ioss, data);
        break;
    case V4L2_CID_MPEG_VIDC_VIDEO_SECURE:
        rc = dec_enc_s_secure_video(fe_ioss, data);
        break;
    case V4L2_CID_MPEG_VIDC_IMG_GRID_ENABLE:
        rc = v4l2fe_enc_s_img_grid_enable(fe_ioss, data);
        break;
    case V4L2_CID_MPEG_VIDC_VIDEO_FRAME_QUALITY:
        rc = v4l2fe_enc_s_frame_quality(fe_ioss, data);
        break;
    case V4L2_CID_MPEG_VIDC_VIDEO_LOWLATENCY_MODE:
        rc = dec_enc_s_low_latency_mode(fe_ioss, data);
        break;
    case V4L2_CID_MPEG_VIDC_VIDEO_VP8_PROFILE_LEVEL:
    case V4L2_CID_MPEG_VIDC_VIDEO_USELTRFRAME:
    case V4L2_CID_MPEG_VIDC_VIDEO_MARKLTRFRAME:
    case V4L2_CID_MPEG_VIDC_VIDEO_VUI_TIMING_INFO:
        HYP_VIDEO_MSG_ERROR("ToDo id %d value %d", data->id, data->value);
        rc = HYPV_STATUS_SUCCESS;
        break;
    case V4L2_CID_MPEG_VIDC_VIDEO_MAX_HIERP_LAYERS:
    case V4L2_CID_MPEG_VIDC_VIDEO_HIER_P_NUM_LAYERS:
    case V4L2_CID_MPEG_VIDC_VIDEO_HIER_B_NUM_LAYERS:
    case V4L2_CID_MPEG_VIDEO_MULTI_SLICE_DELIVERY_MODE:
    case V4L2_CID_MPEG_VIDC_VIDEO_BASELAYER_ID:
    case V4L2_CID_MPEG_VIDC_VIDEO_VPX_ERROR_RESILIENCE:
    case V4L2_CID_MPEG_VIDC_VIDEO_PRIORITY:
    case V4L2_CID_MPEG_VIDC_VIDEO_HYBRID_HIERP_MODE:
        HYP_VIDEO_MSG_ERROR("not supported yet id %d value %d",
                             data->id, data->value);
        rc = HYPV_STATUS_SUCCESS;
        break;
    case V4L2_CID_MPEG_VIDC_VIDEO_AU_DELIMITER:
        HYP_VIDEO_MSG_ERROR("ToDo id %d value %d", data->id, data->value);
        rc = HYPV_STATUS_SUCCESS;
        break;
    case V4L2_CID_MPEG_VIDC_VIDEO_STREAM_FORMAT:
        HYP_VIDEO_MSG_ERROR("ToDo id %d value %d", data->id, data->value);
        rc = HYPV_STATUS_SUCCESS;
        break;
    case V4L2_CID_MPEG_VIDC_VIDEO_QP_MASK:
        HYP_VIDEO_MSG_ERROR("ToDo id %d value %d", data->id, data->value);
        rc = HYPV_STATUS_SUCCESS;
        break;
    default:
        HYP_VIDEO_MSG_ERROR("unknown and not supported id %d value %d",
                             data->id, data->value);
        rc = HYPV_STATUS_FAIL;
        break;
    }

    return rc;
}


/**===========================================================================

FUNCTION v4l2fe_enc_g_profile

@brief  Encoder FE get profile

@param [in] fe_ioss pointer
@param [in] v4l2_control pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
static hypv_status_type v4l2fe_enc_g_profile(fe_io_session_t *fe_ioss, struct v4l2_control* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_profile_type payload;

    HYP_VIDEO_MSG_INFO("get profile for id %d", data->id);
    rc = dec_enc_get_drv_property(fe_ioss,
        VIDC_I_PROFILE,
        sizeof(vidc_profile_type),
        ( uint8* )&payload);
    if (0 != rc)
    {
        HYP_VIDEO_MSG_ERROR("failed to get drv property - VIDC_I_PROFILE");
    }
    else
    {
        if (V4L2_CID_MPEG_VIDEO_H264_PROFILE == data->id)
        {
            data->value = v4l2fe_convert(h264_profile_v4l2_vidc,
                V4L2FE_H264_PROFILE_SIZE,
                payload.profile,
                V4L2_MPEG_VIDEO_H264_PROFILE_BASELINE,
                V4L2_CONVERT_FROM_VIDC);
        }
        else if (V4L2_CID_MPEG_VIDC_VIDEO_HEVC_PROFILE == data->id)
        {
            data->value = v4l2fe_convert(h265_profile_v4l2_vidc,
                V4L2FE_H265_PROFILE_SIZE,
                payload.profile,
                V4L2_MPEG_VIDC_VIDEO_HEVC_PROFILE_MAIN,
                V4L2_CONVERT_FROM_VIDC);
        }
        else
        {
            rc = HYPV_STATUS_FAIL;
            HYP_VIDEO_MSG_ERROR("profile %d unsupported",data->id);
        }
    }
    return rc;
}

/**===========================================================================

FUNCTION v4l2fe_enc_g_level

@brief  Encoder FE get level

@param [in] fe_ioss pointer
@param [in] v4l2_control pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
static hypv_status_type v4l2fe_enc_g_level(fe_io_session_t *fe_ioss, struct v4l2_control* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_level_type payload;

    HYP_VIDEO_MSG_INFO("get level for id %d", data->id);
    rc = dec_enc_get_drv_property(fe_ioss,
                                  VIDC_I_LEVEL,
                                  sizeof(vidc_level_type),
                                  ( uint8* )&payload);
    if (HYPV_STATUS_SUCCESS != rc)
    {
        HYP_VIDEO_MSG_ERROR("failed to get drv level property");
    }
    else
    {
        if (V4L2_CID_MPEG_VIDEO_H264_LEVEL == data->id)
        {
            data->value = v4l2fe_convert(h264_level_v4l2_vidc,
                                         V4L2FE_H264_LEVEL_SIZE,
                                         payload.level,
                                         V4L2_MPEG_VIDEO_H264_LEVEL_1_0,
                                         V4L2_CONVERT_FROM_VIDC);
        }
        else if (V4L2_CID_MPEG_VIDC_VIDEO_HEVC_TIER_LEVEL == data->id)
        {
            data->value = v4l2fe_convert(h265_level_v4l2_vidc,
                                         V4L2FE_H265_LEVEL_SIZE,
                                         payload.level,
                                         V4L2_MPEG_VIDC_VIDEO_HEVC_LEVEL_MAIN_TIER_LEVEL_1,
                                         V4L2_CONVERT_FROM_VIDC);
        }
        else
        {
            rc = HYPV_STATUS_FAIL;
            HYP_VIDEO_MSG_ERROR("unsupported level %d", data->id);
        }
    }

    return rc;
}

/**===========================================================================

FUNCTION v4l2fe_enc_g_frame_qp

@brief  Encoder FE get frame QP

@param [in] fe_ioss pointer
@param [in] v4l2_control pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
static hypv_status_type v4l2fe_enc_g_frame_qp(fe_io_session_t *fe_ioss, struct v4l2_control* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_session_qp_type payload;

    HYP_VIDEO_MSG_INFO("data id %d data value %d", data->id, data->value);
    rc = dec_enc_get_drv_property(fe_ioss,
        VIDC_I_ENC_SESSION_QP,
        sizeof(vidc_session_qp_type),
        ( uint8* )&payload);

    if (HYPV_STATUS_SUCCESS != rc)
    {
        HYP_VIDEO_MSG_ERROR("failed to get drv qp property");
    }
    else
    {
        if (V4L2_CID_MPEG_VIDEO_H264_I_FRAME_QP == data->id)
        {
            data->value = payload.i_frame_qp;
        }
        else if (V4L2_CID_MPEG_VIDEO_H264_P_FRAME_QP == data->id)
        {
            data->value = payload.p_frame_qp;
        }
        else if (V4L2_CID_MPEG_VIDEO_H264_B_FRAME_QP == data->id)
        {
            data->value = payload.b_frame_qp;
        }
    }

    return rc;
}

/**===========================================================================

FUNCTION v4l2fe_enc_g_rate_control

@brief  Encoder FE get rate control

@param [in] fe_ioss pointer
@param [in] v4l2_control pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
static hypv_status_type v4l2fe_enc_g_rate_control(fe_io_session_t *fe_ioss, struct v4l2_control* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_rate_control_type payload;

    rc = dec_enc_get_drv_property(fe_ioss,
                                  VIDC_I_ENC_RATE_CONTROL,
                                  sizeof(vidc_rate_control_type),
                                  ( uint8* )&payload);
    if (HYPV_STATUS_SUCCESS != rc)
    {
        HYP_VIDEO_MSG_ERROR("failed to get drv rate control property");
    }
    else
    {
        switch (payload.rate_control)
        {
            case VIDC_RATE_CONTROL_OFF:
                data->value = V4L2_MPEG_VIDEO_BITRATE_MODE_RC_OFF;
                break;
            case VIDC_RATE_CONTROL_VBR_VFR:
            case VIDC_RATE_CONTROL_VBR_CFR:
                data->value = V4L2_MPEG_VIDEO_BITRATE_MODE_VBR;
                break;
            case VIDC_RATE_CONTROL_CBR_VFR:
                data->value = V4L2_MPEG_VIDEO_BITRATE_MODE_CBR_VFR;
                break;
            case VIDC_RATE_CONTROL_CBR_CFR:
                data->value = V4L2_MPEG_VIDEO_BITRATE_MODE_CBR;
                break;
            case VIDC_RATE_CONTROL_MBR_CFR:
                data->value = V4L2_MPEG_VIDEO_BITRATE_MODE_MBR;
                break;
            case VIDC_RATE_CONTROL_MBR_VFR:
                data->value = V4L2_MPEG_VIDEO_BITRATE_MODE_MBR_VFR;
                break;
            case VIDC_RATE_CONTROL_CQ:
                data->value = V4L2_MPEG_VIDEO_BITRATE_MODE_CQ;
                break;
            default:
                HYP_VIDEO_MSG_ERROR("vidc rate control 0x%x not supported",
                                     payload.rate_control);
                rc = HYPV_STATUS_FAIL;
        }
    }

    return rc;
}

/**===========================================================================

FUNCTION v4l2fe_enc_g_bitrate

@brief  Encoder FE get bitrate

@param [in] fe_ioss pointer
@param [in] v4l2_control pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
static hypv_status_type v4l2fe_enc_g_bitrate(fe_io_session_t *fe_ioss, struct v4l2_control* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_target_bitrate_type payload;

    rc = dec_enc_get_drv_property(fe_ioss,
                                  VIDC_I_TARGET_BITRATE,
                                  sizeof(vidc_target_bitrate_type),
                                  ( uint8* )&payload);

    if (HYPV_STATUS_SUCCESS != rc)
    {
        HYP_VIDEO_MSG_ERROR("failed to get drv target bitrate property");
    }
    else
    {
        data->value = payload.target_bitrate;
        HYP_VIDEO_MSG_INFO("target bitrate %d", data->value);
    }

    return rc;
}

/**===========================================================================

FUNCTION v4l2fe_enc_g_bitrate_peak

@brief  Encoder FE get peak bitrate

@param [in] fe_ioss pointer
@param [in] v4l2_control pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
static hypv_status_type v4l2fe_enc_g_bitrate_peak(fe_io_session_t *fe_ioss, struct v4l2_control* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_bitrate_type payload;

    rc = dec_enc_get_drv_property(fe_ioss,
                                  VIDC_I_ENC_MAX_BITRATE,
                                  sizeof(vidc_bitrate_type),
                                  ( uint8* )&payload);

    if (HYPV_STATUS_SUCCESS != rc)
    {
        HYP_VIDEO_MSG_ERROR("failed to get drv max bitrate property");
    }
    else
    {
        data->value = payload.bitrate;
        HYP_VIDEO_MSG_INFO("bitrate peak is %d", data->value);
    }

    return rc;
}

/**===========================================================================

FUNCTION v4l2fe_enc_g_num_p_frames

@brief  Encoder FE get number of P frames

@param [in] fe_ioss pointer
@param [in] v4l2_control pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
static hypv_status_type v4l2fe_enc_g_num_p_frames(fe_io_session_t *fe_ioss, struct v4l2_control* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_iperiod_type payload;

    rc = dec_enc_get_drv_property(fe_ioss,
                                  VIDC_I_ENC_INTRA_PERIOD,
                                  sizeof(vidc_iperiod_type),
                                  ( uint8* )&payload);

    if (HYPV_STATUS_SUCCESS != rc)
    {
        HYP_VIDEO_MSG_ERROR("failed to get drv intra period property");
    }
    else
    {
        data->value = payload.p_frames;
        HYP_VIDEO_MSG_INFO("num of p frames is %d", data->value);
    }

    return rc;
}

/**===========================================================================

FUNCTION v4l2fe_enc_g_num_b_frames

@brief  Encoder FE get number of B frames

@param [in] fe_ioss pointer
@param [in] v4l2_control pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
static hypv_status_type v4l2fe_enc_g_num_b_frames(fe_io_session_t *fe_ioss, struct v4l2_control* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_iperiod_type payload;

    rc = dec_enc_get_drv_property(fe_ioss,
                                  VIDC_I_ENC_INTRA_PERIOD,
                                  sizeof(vidc_iperiod_type),
                                  ( uint8* )&payload);

    if (HYPV_STATUS_SUCCESS != rc)
    {
        HYP_VIDEO_MSG_ERROR("failed to get drv intra period property");
    }
    else
    {
        data->value = payload.b_frames;
        HYP_VIDEO_MSG_INFO("num of b frames is %d", data->value);
    }

    return rc;
}

/**===========================================================================

FUNCTION v4l2fe_enc_g_idr_period

@brief  Encoder FE get IDR period

@param [in] fe_ioss pointer
@param [in] v4l2_control pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
static hypv_status_type v4l2fe_enc_g_idr_period(fe_io_session_t *fe_ioss, struct v4l2_control* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_idr_period_type payload;

    rc = dec_enc_get_drv_property(fe_ioss,
                                  VIDC_I_ENC_IDR_PERIOD,
                                  sizeof(vidc_idr_period_type),
                                  ( uint8* )&payload);

    if (HYPV_STATUS_SUCCESS != rc)
    {
        HYP_VIDEO_MSG_ERROR("failed to get drv IDR period property");
    }
    else
    {
        data->value = payload.idr_period;
        HYP_VIDEO_MSG_INFO("IDR period %d", data->value);
    }

    return rc;
}

/**===========================================================================

FUNCTION v4l2fe_enc_g_h264_entropy_mode

@brief  Encoder FE get H264 entropy mode

@param [in] fe_ioss pointer
@param [in] v4l2_control pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
static hypv_status_type v4l2fe_enc_g_h264_entropy_mode(fe_io_session_t *fe_ioss, struct v4l2_control* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_entropy_control_type payload;

    rc = dec_enc_get_drv_property(fe_ioss,
                                  VIDC_I_ENC_H264_ENTROPY_CTRL,
                                  sizeof(vidc_entropy_control_type),
                                  ( uint8* )&payload);

    if (HYPV_STATUS_SUCCESS != rc)
    {
        HYP_VIDEO_MSG_ERROR("failed to get drv h264 entropy ctrl  property");
    }
    else
    {
        HYP_VIDEO_MSG_INFO("entropy mode is %d", payload.entropy_mode);
        if (VIDC_ENTROPY_MODE_CAVLC == payload.entropy_mode)
        {
            data->value = V4L2_MPEG_VIDEO_H264_ENTROPY_MODE_CAVLC;
        }
        else if (VIDC_ENTROPY_MODE_CABAC == payload.entropy_mode)
        {
            data->value = V4L2_MPEG_VIDEO_H264_ENTROPY_MODE_CABAC;
        }
        else
        {
            HYP_VIDEO_MSG_ERROR("vidc mode 0x%x not supported", payload.entropy_mode);
        }
    }

    return rc;
}

/**===========================================================================

FUNCTION v4l2fe_enc_g_roi_type

@brief  Encoder FE get ROI type

@param [in] fe_ioss pointer
@param [in] v4l2_control pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
static hypv_status_type v4l2fe_enc_g_roi_type(fe_io_session_t *fe_ioss, struct v4l2_control* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_roi_mode_type payload;

    rc = dec_enc_get_drv_property(fe_ioss,
                                  VIDC_I_ENC_ROI_MODE_TYPE,
                                  sizeof(vidc_roi_mode_type),
                                  ( uint8* )&payload);

    if (HYPV_STATUS_SUCCESS != rc)
    {
        HYP_VIDEO_MSG_ERROR("failed to get drv ROI type property");
    }
    else
    {
        switch (payload.roi_mode)
        {
        case VIDC_ROI_MODE_2BIT:
            data->value = V4L2_CID_MPEG_VIDC_VIDEO_ROI_TYPE_2BIT;
            break;
        case VIDC_ROI_MODE_2BYTE:
            data->value = V4L2_CID_MPEG_VIDC_VIDEO_ROI_TYPE_2BYTE;
            break;
        default:
            data->value = V4L2_CID_MPEG_VIDC_VIDEO_ROI_TYPE_NONE;
        }

        HYP_VIDEO_MSG_INFO("ROI type %d", data->value);
    }

    return rc;
}

/**===========================================================================

FUNCTION v4l2fe_enc_g_ctrl

@brief  Encoder FE get control

@param [in] fe_ioss pointer
@param [in] v4l2_control pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type v4l2fe_enc_g_ctrl(fe_io_session_t *fe_ioss, struct v4l2_control* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    switch (data->id)
    {
    case V4L2_CID_MPEG_VIDEO_H264_PROFILE:
    case V4L2_CID_MPEG_VIDC_VIDEO_HEVC_PROFILE:
        rc = v4l2fe_enc_g_profile(fe_ioss, data);
        break;
    case V4L2_CID_MPEG_VIDEO_H264_LEVEL:
    case V4L2_CID_MPEG_VIDC_VIDEO_HEVC_TIER_LEVEL:
        rc = v4l2fe_enc_g_level(fe_ioss, data);
        break;
    case V4L2_CID_MPEG_VIDEO_H264_I_FRAME_QP:
    case V4L2_CID_MPEG_VIDEO_H264_P_FRAME_QP:
    case V4L2_CID_MPEG_VIDEO_H264_B_FRAME_QP:
        rc = v4l2fe_enc_g_frame_qp(fe_ioss, data);
        break;
    case V4L2_CID_MPEG_VIDEO_BITRATE_MODE:
        rc = v4l2fe_enc_g_rate_control(fe_ioss, data);
        break;
    case V4L2_CID_MPEG_VIDEO_BITRATE:
        rc = v4l2fe_enc_g_bitrate(fe_ioss, data);
        break;
    case V4L2_CID_MPEG_VIDEO_BITRATE_PEAK:
        rc = v4l2fe_enc_g_bitrate_peak(fe_ioss, data);
        break;
    case V4L2_CID_MPEG_VIDC_VIDEO_NUM_P_FRAMES:
        rc = v4l2fe_enc_g_num_p_frames(fe_ioss, data);
        break;
    case V4L2_CID_MPEG_VIDC_VIDEO_NUM_B_FRAMES:
        rc = v4l2fe_enc_g_num_b_frames(fe_ioss, data);
        break;
    case V4L2_CID_MPEG_VIDC_VIDEO_IDR_PERIOD:
        rc = v4l2fe_enc_g_idr_period(fe_ioss, data);
        break;
    case V4L2_CID_MPEG_VIDEO_H264_ENTROPY_MODE:
        rc = v4l2fe_enc_g_h264_entropy_mode(fe_ioss, data);
        break;
    case V4L2_CID_MIN_BUFFERS_FOR_CAPTURE:
        {
            vidc_buffer_type buffer_type;
            vidc_buffer_reqmnts_type buffer_req_data;

            buffer_type = VIDC_BUFFER_OUTPUT;
            HABMM_MEMSET(&buffer_req_data, 0, sizeof(vidc_buffer_reqmnts_type));
            buffer_req_data.buf_type = buffer_type;
            rc = dec_enc_get_drv_property(fe_ioss,
                                          VIDC_I_BUFFER_REQUIREMENTS,
                                          sizeof(buffer_req_data),
                                          (uint8*)&buffer_req_data);

            if (HYPV_STATUS_SUCCESS != rc)
            {
                HYP_VIDEO_MSG_ERROR("failed to get drv buf requirement property");
            }
            else
            {
                data->value = buffer_req_data.min_count;
                HYP_VIDEO_MSG_INFO("min output buf count %d", data->value);
            }
            break;
        }
    case V4L2_CID_MIN_BUFFERS_FOR_OUTPUT:
        {
            vidc_buffer_type buffer_type;
            vidc_buffer_reqmnts_type buffer_req_data;

            buffer_type = VIDC_BUFFER_INPUT;
            HABMM_MEMSET(&buffer_req_data, 0, sizeof(vidc_buffer_reqmnts_type));
            buffer_req_data.buf_type = buffer_type;
            rc = dec_enc_get_drv_property(fe_ioss,
                                          VIDC_I_BUFFER_REQUIREMENTS,
                                          sizeof(buffer_req_data),
                                          (uint8*)&buffer_req_data);

            if (HYPV_STATUS_SUCCESS != rc)
            {
                HYP_VIDEO_MSG_ERROR("failed to get drv buf requirement  property");
            }
            else
            {
                data->value = buffer_req_data.min_count;
                HYP_VIDEO_MSG_INFO("min input count %d", data->value);
            }
            break;
        }
    case V4L2_CID_MPEG_VIDC_VIDEO_STREAM_FORMAT:
        data->value = 1 << V4L2_MPEG_VIDC_VIDEO_NAL_FORMAT_STARTCODES;
        HYP_VIDEO_MSG_ERROR("ToDo id %d value %d", data->id, data->value);
        rc = HYPV_STATUS_SUCCESS;
        break;
    case V4L2_CID_MPEG_VIDC_VIDEO_HYBRID_HIERP_MODE:
        data->value = 0;
        HYP_VIDEO_MSG_ERROR("ToDo id %d value %d", data->id, data->value);
        rc = HYPV_STATUS_SUCCESS;
        break;
    case V4L2_CID_MPEG_VIDC_VIDEO_ROI_TYPE:
        rc = v4l2fe_enc_g_roi_type(fe_ioss, data);
        break;
    case V4L2_CID_MPEG_VIDC_IMG_GRID_ENABLE:
        {
            hypv_status_type rc = HYPV_STATUS_SUCCESS;
            vidc_enable_type payload;
            rc = dec_enc_get_drv_property(fe_ioss,
                                        VIDC_I_ENC_ENABLE_GRID,
                                        sizeof(vidc_enable_type),
                                        ( uint8* )&payload);
            if (HYPV_STATUS_SUCCESS != rc)
            {
                HYP_VIDEO_MSG_ERROR("Failed to get grid enable property");
            }
            else
            {
                data->value = payload.enable;
                if (!data->value)
                {
                    HYP_VIDEO_MSG_INFO("Grid not enabled");
                }
                else
                {
                    HYP_VIDEO_MSG_INFO("Grid enabled");
                }
            }
            break;
        }
    default:
        HYP_VIDEO_MSG_ERROR("unsupported id %d value %d", data->id, data->value);
        rc = HYPV_STATUS_FAIL;
        break;
    }
    return rc;
}

/**===========================================================================

FUNCTION v4l2fe_enc_g_ctrl

@brief  Encoder FE get control

@param [in] fe_ioss pointer
@param [in] v4l2_control pointer

@dependencies
@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type v4l2fe_enc_queryctrl(fe_io_session_t *fe_ioss, struct v4l2_queryctrl* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;

    switch (data->id)
    {
    case V4L2_CID_MPEG_VIDC_VIDEO_NUM_B_FRAMES:
        {
            struct v4l2_control data1;

            rc = v4l2fe_enc_g_num_b_frames(fe_ioss, &data1);
            if (HYPV_STATUS_SUCCESS == rc)
            {
                data->minimum = 0;
                data->maximum = data1.value;
            }
            break;
        }
    case V4L2_CID_MPEG_VIDEO_MULTI_SLICE_MAX_MB:
        {
            data->minimum = MIN_ENC_SLICE_MB_SIZE;
            data->maximum = MAX_ENC_SLICE_MB_SIZE;
            break;
        }
    case V4L2_CID_MPEG_VIDEO_MULTI_SLICE_MAX_BYTES:
        {
            data->minimum = MIN_ENC_SLICE_BYTE_SIZE;
            data->maximum = MAX_ENC_SLICE_BYTE_SIZE;
            break;
        }

    default:
        HYP_VIDEO_MSG_ERROR("unsupported query ctrl id %d", data->id);
        rc = HYPV_STATUS_FAIL;
        break;
    }

    return rc;
}

/**===========================================================================

FUNCTION v4l2fe_enc_s_parm

@brief  Encoder FE set parameter

@param [in] fe_ioss pointer
@param [in] v4l2_streamparm pointer

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type v4l2fe_enc_s_parm(fe_io_session_t* fe_ioss, struct v4l2_streamparm* data)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    vidc_frame_rate_type frame_rate;

    HABMM_MEMSET(&frame_rate, 0, sizeof(vidc_frame_rate_type));

    frame_rate.buf_type = VIDC_BUFFER_OUTPUT;

    // from spf to fps
    frame_rate.fps_denominator = data->parm.output.timeperframe.numerator;
    frame_rate.fps_numerator = data->parm.output.timeperframe.denominator;
    rc = dec_enc_set_drv_property(fe_ioss,
                                  VIDC_I_FRAME_RATE,
                                  sizeof(vidc_frame_rate_type),
                                  ( uint8* )&frame_rate);
    if (rc == HYPV_STATUS_SUCCESS)
    {
        HYP_VIDEO_MSG_INFO("set frame rate property numerator %d denominator %d",
                            frame_rate.fps_numerator, frame_rate.fps_denominator);
    }
    else
    {
        HYP_VIDEO_MSG_ERROR("failed to set frame rate property. numerator %d denominator %d",
                             frame_rate.fps_numerator, frame_rate.fps_denominator);
    }

    return rc;
}
