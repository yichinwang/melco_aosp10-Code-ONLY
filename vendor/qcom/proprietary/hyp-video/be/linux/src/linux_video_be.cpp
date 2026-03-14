/*===========================================================================

*//** @file linux_video_be.c
This file implements linux video backend services that communicates with
frontend applications via habmm and video driver in backend.

Copyright (c) 2018 Qualcomm Technologies, Inc.
All Rights Reserved.
Confidential and Proprietary - Qualcomm Technologies, Inc.

*//*========================================================================*/


/*===========================================================================
                             Edit History

$Header:$

when(mm/dd/yy)     who         what, where, why
--------------   --------    -------------------------------------------------
10/22/18           sm          Fix buffer overflow
06/05/18           sm          Initial version of hypervisor linux video BE

=============================================================================*/
#include <unistd.h>
#include <dlfcn.h>
#include <linux/videodev2.h>
#include <sys/epoll.h>
#include <sys/ioctl.h>
#include <errno.h>
#include <sys/types.h>
#include <sys/stat.h>
#include <fcntl.h>
#include "habmm.h"
#include "MMThread.h"
#include "MMCriticalSection.h"
#include "MMDebugMsg.h"
#include "MMTimer.h"
#include "hyp_queue_utility.h"
#include "hyp_video_be_translation.h"
#include "hyp_buffer_manager.h"
#include "hyp_vidc_inf.h"
#include "hyp_vidc_types.h"
#include "hyp_video.h"
#include "hyp_debug.h"
#include "hyp_video_be.h"

#define BE_VDEC_DEVICE   "/dev/video32"
#define BE_VENC_DEVICE   "/dev/video33"
#define BE_VINPUT_DEVICE "/dev/video35"

#define MAX_EPOLL_EVENTS  100

int debug_level = 0;

/**===========================================================================
FUNCTION process_io_buffer_mapping

@brief  It handles the hypervisor share memory mapping

@param [in/out] buf
@param [in] pHab_if
@param [in] map_queue
@param [in] habmm_handle

@dependencies
  None

@return
  Returns hypv_status_type
===========================================================================*/
static hypv_status_type process_io_buffer_mapping
(
   struct v4l2_buffer  *buf,
   habIf*              pHab_if,
   hypv_lookup_table_t *map_queue,
   uint32              habmm_handle
)
{
    hypv_status_type rc = HYPV_STATUS_SUCCESS;

    if ((0 != buf->m.planes[0].m.userptr) &&
        (0 < buf->length)                 &&
        (0 != buf->m.planes[0].reserved[0]))
    {
        buf->m.planes[0].m.userptr = (unsigned long)hypv_map_add_from_remote(pHab_if, map_queue,
                                      habmm_handle, buf->m.planes[0].length,
                                     (uint32)((long)buf->m.planes[0].m.userptr), buf->type);
        /* get fd correspoinding to the above virtual addr */
        buf->m.planes[0].reserved[0] = 0xdeadbeef;

        if ((0 == buf->m.planes[0].m.userptr) ||
            (0 != buf->m.planes[0].reserved[0]))
        {
            HYP_VIDEO_MSG_ERROR("failed to create a map entry for buf id=%d, size=%d, type=%d",
                                (uint32)((long)buf->m.planes[0].m.userptr), buf->m.planes[0].length, buf->type);
            rc = HYPV_STATUS_FAIL;
        }
    }

    if ((0 != buf->m.planes[1].m.userptr) &&
        (0 != buf->m.planes[1].reserved[0]))
    {
        /* extradata */
        buf->m.planes[1].m.userptr = (unsigned long)hypv_map_add_from_remote(pHab_if, map_queue,
                                      habmm_handle, buf->m.planes[1].length,
                                     (uint32)((long)buf->m.planes[1].m.userptr), buf->type);
        /* get fd correspoinding to the above virtual addr */
        buf->m.planes[1].reserved[0] = 0xdeadbeef;

        if ((0 == buf->m.planes[1].m.userptr) ||
            (0 != buf->m.planes[1].reserved[0]))
        {
            HYP_VIDEO_MSG_ERROR("failed to create a map entry for extradata buf id=%d, size=%d, type=%d",
                                (uint32)((long)buf->m.planes[1].m.userptr), buf->m.planes[1].length, buf->type);
            rc = HYPV_STATUS_FAIL;
        }
    }
    else
    {
        HYP_VIDEO_MSG_ERROR("failed to create a map entry for data buf id=%d, size=%d, type=%d",
                            (uint32)((long)buf->m.planes[0].m.userptr), buf->m.planes[0].length, buf->type);
        rc = HYPV_STATUS_FAIL;
    }

    return rc;
}

/**===========================================================================
FUNCTION vinput_handler

@brief  Platform specific hypervisor BE to handle video input events

@param [in] void pointer
@param [in] events
@param [in] void pointer

@dependencies
  None

@return
  Returns void

===========================================================================*/
static void vinput_handler(void *data, uint32 poll_events, void *cd)
{
    UNUSED(cd);
    habmm_msg_desc_t msg;
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    hypv_session_t* hypv_session = (hypv_session_t *)data;
    struct v4l2_event event;

    HABMM_MEMSET((void *)&event, 0, sizeof(event));
    if (poll_events & EPOLLERR)
    {
        HYP_VIDEO_MSG_ERROR("avinput ba port event error");
        rc = HYPV_STATUS_FAIL;
    }
    else if (poll_events & EPOLLPRI)
    {
        int sts = 0;

        sts = ioctl(hypv_session->handle_64b, VIDIOC_DQEVENT, &event);

        if (0 > sts)
        {
            HYP_VIDEO_MSG_ERROR("dq ba event error\n");
            rc = HYPV_STATUS_FAIL;
        }
    }
    if (TRUE == hypv_session->passthrough_mode)
    {
        HABMM_MEMCPY((void *)(msg.data.event_data.passthru.payload),
                     (void *)&event, sizeof(struct v4l2_event));
        msg.data.event_data.passthru.event_type = event.type;
        msg.data.event_data.passthru.status = rc;
    }
    else
    {
        msg.data.event_data.vidc.payload.event_data_1 = event.u.data[0];
        msg.data.event_data.vidc.event_type = event.type;
        msg.data.event_data.vidc.status = rc;
    }

    hvbe_callback_handler((uint8 *) &msg.data.event_data,
                          sizeof(hypvideo_event_data_type),
                          (void *)hypv_session);
}

/**===========================================================================
FUNCTION vdec_enc_handler

@brief  Platform specific hypervisor BE to handle video decode and encode events

@param [in] void pointer
@param [in] events
@param [in] void pointer

@dependencies
  None

@return
  Returns void
===========================================================================*/
static void vdec_enc_handler(void *data, uint32 poll_event, void *cd)
{
    UNUSED(cd);
    habmm_msg_desc_t msg;
    hypv_status_type rc = HYPV_STATUS_SUCCESS;
    hypv_session_t* hypv_session = (hypv_session_t *)data;
    struct v4l2_buffer v4l2_buf;
    struct v4l2_event event_msg;
    struct v4l2_plane plane[VIDEO_MAX_PLANES];
    hypv_map_entry_t* ret_buff = NULL;

    HABMM_MEMSET(&v4l2_buf, 0, sizeof(v4l2_buf));
    HABMM_MEMSET((void *)&event_msg, 0, sizeof(event_msg));

    if (poll_event & EPOLLERR)
    {
        HYP_VIDEO_MSG_ERROR("video decode event error");
        rc = HYPV_STATUS_FAIL;
    }
    else if (poll_event & EPOLLIN || poll_event & EPOLLRDNORM)
    {
        v4l2_buf.type = V4L2_BUF_TYPE_VIDEO_CAPTURE_MPLANE;
        v4l2_buf.memory = V4L2_MEMORY_USERPTR;
        v4l2_buf.length = hypv_session->num_output_planes;
        v4l2_buf.m.planes = plane;
        while (!ioctl(hypv_session->handle_64b, VIDIOC_DQBUF, &v4l2_buf))
        {
            msg.data.event_data.passthru.event_type = VIDC_EVT_RESP_OUTPUT_DONE;
            msg.data.event_data.passthru.status = HYPV_STATUS_SUCCESS;
            HABMM_MEMCPY((void *)(msg.data.event_data.passthru.payload),
                         (void *)&v4l2_buf, sizeof(struct v4l2_buffer));

            if (0 != plane[0].m.userptr)
            {
                ret_buff = hypv_map_to_lookup(&hypv_session->lookup_queue,
                                              hypv_session->habmm_handle,
                                              (void *)plane[0].m.userptr);
                if (NULL != ret_buff)
                {
                    plane[0].m.userptr = ret_buff->bufferid;
                }
            }

            hvbe_callback_handler((uint8 *) &msg.data.event_data,
                                  sizeof(hypvideo_event_data_type),
                                  (void *)hypv_session);
        }
    }
    else if ((poll_event & EPOLLOUT) || (poll_event & EPOLLWRNORM))
    {
        v4l2_buf.type = V4L2_BUF_TYPE_VIDEO_OUTPUT_MPLANE;
        v4l2_buf.memory = V4L2_MEMORY_USERPTR;
        v4l2_buf.length = hypv_session->num_input_planes;
        v4l2_buf.m.planes = plane;
        while (!ioctl(hypv_session->handle_64b, VIDIOC_DQBUF, &v4l2_buf))
        {
            msg.data.event_data.passthru.event_type = VIDC_EVT_RESP_INPUT_DONE;
            msg.data.event_data.passthru.status = HYPV_STATUS_SUCCESS;
            HABMM_MEMCPY((void *)(msg.data.event_data.passthru.payload),
                         (void *)&v4l2_buf, sizeof(struct v4l2_buffer));
            if (0 != plane[0].m.userptr)
            {
                ret_buff = hypv_map_to_lookup(&hypv_session->lookup_queue,
                                              hypv_session->habmm_handle,
                                              (void *)plane[0].m.userptr);
                if (NULL != ret_buff)
                {
                    plane[0].m.userptr = (uintptr_t)ret_buff->bufferid;
                }
            }

            hvbe_callback_handler((uint8 *) &msg.data.event_data,
                                  sizeof(hypvideo_event_data_type),
                                  (void *)hypv_session);
        }
    }
    else if (poll_event & EPOLLPRI)
    {
        rc = ioctl(hypv_session->handle_64b, VIDIOC_DQEVENT, &event_msg);
        msg.data.event_data.passthru.event_type = event_msg.type;
        msg.data.event_data.passthru.status = HYPV_STATUS_SUCCESS;
        HABMM_MEMCPY((void *)(msg.data.event_data.passthru.payload),
                         (void *)&event_msg, sizeof(struct v4l2_event));
        hvbe_callback_handler((uint8 *) &msg.data.event_data,
                              sizeof(hypvideo_event_data_type),
                              (void *)hypv_session);
    }
}

/**===========================================================================
FUNCTION video_events_thread

@brief  Platform specific hypervisor BE thread to listen to video events

@param [in] msg pointer

@dependencies
  None

@return
  Returns void
===========================================================================*/
static int video_events_thread(void* session)
{
    struct epoll_event ev[MAX_EPOLL_EVENTS];
    int32 rc = 0;
    hypv_session_t* hypv_session = (hypv_session_t *)session;
    HYP_VIDEO_MSG_HIGH("video_events_thread");

    HABMM_MEMSET((void *)&ev, 0, sizeof(ev));

    hypv_session->be_thread_stop = FALSE;
    if (VIDEO_SESSION_DECODE == hypv_session->video_session)
    {
        ev[0].events = EPOLLIN | EPOLLRDNORM | EPOLLOUT | EPOLLWRNORM | EPOLLRDBAND | EPOLLPRI;
    }
    else if (VIDEO_SESSION_ENCODE == hypv_session->video_session)
    {
        ev[0].events = EPOLLIN | EPOLLRDNORM | EPOLLOUT | EPOLLWRNORM | EPOLLRDBAND | EPOLLPRI;
    }
    else if (VIDEO_SESSION_VINPUT == hypv_session->video_session)
    {
        ev[0].events = EPOLLIN | EPOLLERR | EPOLLPRI;
    }

    hypv_session->epollfd = epoll_create(MAX_EPOLL_EVENTS);
    if (-1 == hypv_session->epollfd)
    {
        HYP_VIDEO_MSG_HIGH("epoll_create failed, errno = %d", errno);
        rc = -1;
    }

    while (TRUE != hypv_session->be_thread_stop && 0 == rc)
    {
        int nevents = 0, i = 0;

        nevents = epoll_wait(hypv_session->epollfd, ev, 1, -1);
        if (-1 == nevents)
        {
            HYP_VIDEO_MSG_ERROR("epoll wait failed, errno = %d\n", errno);
        }
        for (i = 0; i < nevents; ++i)
        {
            if (hypv_session->hvbe_session_cb.handler)
            {
                hypv_session->hvbe_session_cb.handler((void *)hypv_session, ev[i].events, NULL);
            }
        }
    }

    HYP_VIDEO_MSG_HIGH("video_events_thread exiting rc = %d", rc);

    return 0;
}

/**===========================================================================
FUNCTION video_passthrough

@brief  Platform specific hypervisor BE to support passthrough mode

@param [in] hypv_session pointer
@param [in] hypvideo_ioctl_data_type pointer

@dependencies
  None

@return
  Returns hypv_status_type
===========================================================================*/
static hypv_status_type video_passthrough(hypv_session_t* hypv_session, hypvideo_ioctl_data_type *ioctl_data)
{
    int ret = 0;

    switch (ioctl_data->vidc_ioctl)
    {
    case VIDIOC_S_FMT:
        {
            ret = ioctl(ioctl_data->io_handle, ioctl_data->vidc_ioctl,
                       (struct v4l2_format *) ioctl_data->payload);
            break;
        }
    case VIDIOC_G_FMT:
        {
            struct v4l2_format *format = (struct v4l2_format *) ioctl_data->payload;
            ret = ioctl(ioctl_data->io_handle, ioctl_data->vidc_ioctl,
                       (struct v4l2_format *) format);
            if ((0 == ret) &&
                (VIDEO_SESSION_DECODE == hypv_session->video_session ||
                 VIDEO_SESSION_ENCODE == hypv_session->video_session))
            {
                if (V4L2_BUF_TYPE_VIDEO_CAPTURE_MPLANE == format->type)
                {
                    hypv_session->num_output_planes = format->fmt.pix_mp.num_planes;
                }
                else
                {
                    hypv_session->num_input_planes = format->fmt.pix_mp.num_planes;
                }
            }
            break;
        }
    case VIDIOC_S_EXT_CTRLS:
        {
            ret = ioctl(ioctl_data->io_handle, ioctl_data->vidc_ioctl,
                       (struct v4l2_ext_controls *) ioctl_data->payload);
            break;
        }
    case VIDIOC_REQBUFS:
        {
            ret = ioctl(ioctl_data->io_handle, ioctl_data->vidc_ioctl,
                       (struct v4l2_requestbuffers *) ioctl_data->payload);
            break;
        }
    case VIDIOC_S_CTRL:
        {
            ret = ioctl(ioctl_data->io_handle, ioctl_data->vidc_ioctl,
                       (struct v4l2_control *) ioctl_data->payload);
            break;
        }
    case VIDIOC_G_CTRL:
        {
            ret = ioctl(ioctl_data->io_handle, ioctl_data->vidc_ioctl,
                       (struct v4l2_control *) ioctl_data->payload);
            break;
        }
    case VIDIOC_PREPARE_BUF:
        {
            struct v4l2_buffer *buf = (struct v4l2_buffer *) ioctl_data->payload;

            if (HYPV_STATUS_SUCCESS == process_io_buffer_mapping(buf, &hypv_session->habmm_if,
                                      &hypv_session->lookup_queue, hypv_session->habmm_handle))
            {
                ret = ioctl(ioctl_data->io_handle, ioctl_data->vidc_ioctl,
                           (struct v4l2_buffer *) ioctl_data->payload);
            }
            else
            {
                ret = -1;
            }
            break;
        }
    case VIDIOC_STREAMON:
        {
            ret = ioctl(ioctl_data->io_handle, ioctl_data->vidc_ioctl,
                       (enum v4l2_buf_type *) (ioctl_data->payload));
            break;
        }
    case VIDIOC_QBUF:
        {
            struct v4l2_buffer *buf = (struct v4l2_buffer *) ioctl_data->payload;

            if (HYPV_STATUS_SUCCESS == process_io_buffer_mapping(buf, &hypv_session->habmm_if,
                                       &hypv_session->lookup_queue, hypv_session->habmm_handle))
            {
                ret = ioctl(ioctl_data->io_handle, ioctl_data->vidc_ioctl,
                           (struct v4l2_buffer *) ioctl_data->payload);
            }
            else
            {
                ret = -1;
            }

            break;
        }
    case VIDIOC_SUBSCRIBE_EVENT:
        {
            ret = ioctl(ioctl_data->io_handle, ioctl_data->vidc_ioctl,
                       (struct v4l2_event_subscription *) ioctl_data->payload);
            break;
        }
    case VIDIOC_UNSUBSCRIBE_EVENT:
        {
            ret = ioctl(ioctl_data->io_handle, ioctl_data->vidc_ioctl,
                       (struct v4l2_control *) ioctl_data->payload);
            break;
        }
    case VIDIOC_QUERYCAP:
        {
            ret = ioctl(ioctl_data->io_handle, ioctl_data->vidc_ioctl,
                       (struct v4l2_capability *) ioctl_data->payload);
            break;
        }
    case VIDIOC_ENUM_FMT:
        {
            ret = ioctl(ioctl_data->io_handle, ioctl_data->vidc_ioctl,
                       (struct v4l2_fmtdesc *) ioctl_data->payload);
            break;
        }
    case VIDIOC_DECODER_CMD:
        {
            ret = ioctl(ioctl_data->io_handle, ioctl_data->vidc_ioctl,
                       (struct v4l2_decoder_cmd *) ioctl_data->payload);
            break;
        }
    case VIDIOC_ENCODER_CMD:
        {
            ret = ioctl(ioctl_data->io_handle, ioctl_data->vidc_ioctl,
                       (struct v4l2_encoder_cmd *) ioctl_data->payload);
            break;
        }
    case VIDIOC_STREAMOFF:
        {
            ret = ioctl(ioctl_data->io_handle, ioctl_data->vidc_ioctl,
                       (enum v4l2_buf_type *) (ioctl_data->payload));
            break;
        }
    case VIDIOC_S_PARM:
        {
            ret = ioctl(ioctl_data->io_handle, ioctl_data->vidc_ioctl,
                       (struct v4l2_streamparm *) ioctl_data->payload);
            break;
        }
    case VIDIOC_ENUM_FRAMESIZES:
        {
            ret = ioctl(ioctl_data->io_handle, ioctl_data->vidc_ioctl,
                       (struct v4l2_frmsizeenum *) ioctl_data->payload);
            break;
        }
    case VIDIOC_S_INPUT:
        {
            ret = ioctl(ioctl_data->io_handle, ioctl_data->vidc_ioctl,
                       (int *) ioctl_data->payload);
            break;
        }
    case VIDIOC_G_INPUT:
        {
            ret = ioctl(ioctl_data->io_handle, ioctl_data->vidc_ioctl,
                       (struct v4l2_control *) ioctl_data->payload);
            break;
        }
    case VIDIOC_ENUMINPUT:
        {
            ret = ioctl(ioctl_data->io_handle, ioctl_data->vidc_ioctl,
                       (struct v4l2_input *) ioctl_data->payload);
            break;
        }
    default:
        {
            HYP_VIDEO_MSG_ERROR("unsupported cmd 0x%x", ioctl_data->vidc_ioctl);
            ret = -1;
            break;
        }
    }

    return (ret == 0) ? HYPV_STATUS_SUCCESS:HYPV_STATUS_FAIL;
}

/**===========================================================================
FUNCTION plt_hvbe_open

@brief  Platform specific hypervisor BE open

@param [in] habmm_msg_desc_t pointer

@dependencies
  None

@return
  Returns void
===========================================================================*/
void plt_hvbe_open(hypv_session_t* hypv_session, habmm_msg_desc_t* pMsgBufferNode)
{
    int handle;
    int32 rc = 0;
    habmm_msg_desc_t msg2;
    char device_name[MAX_DEVICE_NAME_LEN];

    hypv_session->video_session = pMsgBufferNode->data.open_data.video_session;

    if (VIDEO_SESSION_DECODE == hypv_session->video_session)
    {
        hypv_session->hvbe_session_cb.handler = (void *)vdec_enc_handler;
        snprintf(device_name, MAX_DEVICE_NAME_LEN, "%s", BE_VDEC_DEVICE);
    }
    else if (VIDEO_SESSION_ENCODE == hypv_session->video_session)
    {
        hypv_session->hvbe_session_cb.handler = (void *)vdec_enc_handler;
        snprintf(device_name, MAX_DEVICE_NAME_LEN, "%s", BE_VENC_DEVICE);
    }
    else if (VIDEO_SESSION_VINPUT == hypv_session->video_session)
    {
        hypv_session->hvbe_session_cb.handler = (void *)vinput_handler;
        snprintf(device_name, MAX_DEVICE_NAME_LEN, "%s", BE_VINPUT_DEVICE);
    }

    handle = open( device_name, O_RDWR );
    hypv_session->handle_64b = (int64)(handle);
    msg2.msg_id = HYPVIDEO_MSGRESP_OPEN_RET;

    /**return_io_handle should be device handle */
    if (NULL == hypv_session->hvbe_callback_thread)
    {
        msg2.data.open_data.return_io_handle = (int64)(handle);
        msg2.data.open_data.return_status = HYPV_STATUS_SUCCESS;
        HYP_VIDEO_MSG_HIGH("Opened device handle %lld", msg2.data.open_data.return_io_handle);
        rc = MM_Thread_CreateEx(MM_Thread_DefaultPriority, 0, video_events_thread,
                               (void *)hypv_session, HYPV_THREAD_STACK_SIZE,
                               "hvbe_kernel_event_cb_mgr", &hypv_session->hvbe_callback_thread);
        if (0 != rc)
        {
             HYP_VIDEO_MSG_ERROR("failed to create hvbe kernel event callback thread");
        }
    }
    else
    {
        rc = -1;
    }

    if (0 != rc)
    {
        if (-1 < handle)
        {
            close(handle);
        }
        msg2.data.open_data.return_status = HYPV_STATUS_FAIL;
    }

    msg2.data_size = pMsgBufferNode->data_size;
    msg2.pid = (uint32) getpid();
    MM_CriticalSection_Enter(hypv_session->sendCritSection);
    rc = hypv_session->habmm_if.pfSend(hypv_session->habmm_handle, &msg2, sizeof(habmm_msg_desc_t), 0);
    MM_CriticalSection_Leave(hypv_session->sendCritSection);
    if (0 != rc)
    {
        HYP_VIDEO_MSG_ERROR("habmm socket send fail rc=%d", rc);
    }
}

/**===========================================================================
FUNCTION plt_hvbe_ioctl

@brief  Platform specific hypervisor BE ioctl

@param [in] habmm_msg_desc_t pointer

@dependencies
  None

@return
  Returns void
===========================================================================*/
void plt_hvbe_ioctl(hypv_session_t* hypv_session, habmm_msg_desc_t* pMsgBufferNode)
{

    int32 rc = 0;
    hypv_status_type hypv_status = HYPV_STATUS_SUCCESS;
    habmm_msg_desc_t msg2;

    msg2.pid = (uint32) getpid();

    /* initialize return ioctl payload */
    HABMM_MEMCPY(msg2.data.ioctl_data.payload, pMsgBufferNode->data.ioctl_data.payload,
                 GET_IOCTL_PAYLOAD_SIZE_FROM_MSG_DATASIZE(pMsgBufferNode->data_size));

    if (TRUE == hypv_session->passthrough_mode)
    {
        hypv_status = video_passthrough(hypv_session, &pMsgBufferNode->data.ioctl_data);
    }
    else
    {
        /* only passthrogh supported */
        HYP_VIDEO_MSG_ERROR("Only passthrough mode supported");
        hypv_status = HYPV_STATUS_FAIL;
    }

    msg2.data.ioctl_data.return_value = hypv_status;
    msg2.data.ioctl_data.vidc_ioctl = pMsgBufferNode->data.ioctl_data.vidc_ioctl;
    msg2.msg_id = HYPVIDEO_MSGRESP_IOCTL_RET;
    msg2.data_size = pMsgBufferNode->data_size;

    MM_CriticalSection_Enter(hypv_session->sendCritSection);
    /** Wake up IO message handling thread */
    rc = hypv_session->habmm_if.pfSend(hypv_session->habmm_handle, &msg2, sizeof(habmm_msg_desc_t), 0);
    MM_CriticalSection_Leave(hypv_session->sendCritSection);
    if (0 != rc)
    {
        HYP_VIDEO_MSG_ERROR("habmm socket send failed rc=%d", rc);
    }
}

/**===========================================================================
FUNCTION plt_hvbe_close

@brief  Platform specific hypervisor BE close

@param [in] habmm_msg_desc_t pointer

@dependencies
  None

@return
  Returns void
===========================================================================*/
void plt_hvbe_close(hypv_session_t* hypv_session, habmm_msg_desc_t* pMsgBufferNode)
{

    int32 rc = 0;
    vidc_status_type status = VIDC_ERR_NONE;
    habmm_msg_desc_t msg2;

    msg2.msg_id = HYPVIDEO_MSGRESP_CLOSE_RET;
    msg2.data.close_data.return_status = HYPV_STATUS_SUCCESS;
    msg2.data_size = pMsgBufferNode->data_size;

    hypv_map_cleanup(&hypv_session->habmm_if, &hypv_session->lookup_queue);
    status = close((int)pMsgBufferNode->data.close_data.io_handle );
    if (0 != status)
    {
        HYP_VIDEO_MSG_ERROR("failed to close device fd %d", (int)pMsgBufferNode->data.close_data.io_handle);
        msg2.data.close_data.return_status = VIDC_ERR_FAIL;
    }
    else
    {
       HYP_VIDEO_MSG_HIGH("device close done");
    }

    hypv_session->be_thread_stop = TRUE;
    MM_Thread_Join((MM_HANDLE)hypv_session->hvbe_callback_thread, &rc);

    MM_CriticalSection_Enter(hypv_session->sendCritSection);
    rc = hypv_session->habmm_if.pfSend(hypv_session->habmm_handle, &msg2, sizeof(habmm_msg_desc_t), 0);
    MM_CriticalSection_Leave(hypv_session->sendCritSection);
    if (0 != rc)
    {
        HYP_VIDEO_MSG_ERROR("habmm socket send failed rc=%d", rc);
    }
}

