/*
 * Copyright (c) 2020-2021 Qualcomm Technologies, Inc.
 * All Rights Reserved.
 * Confidential and Proprietary - Qualcomm Technologies, Inc.
 */

#include <stdbool.h>
#include <stdio.h>
#include <stdlib.h>
#include <stdint.h>
#include <inttypes.h>
#include <unistd.h>
#include <drm/msm_drm.h>
#include "test-app-recv.h"

#define ADEBUG

#ifdef ADEBUG
#define DEBUG_PRINT		ALOGV
#define DEBUG_PRINT_INFO 	ALOGI
#define DEBUG_PRINT_ERROR	ALOGE
#else
#define DEBUG_PRINT		printf
#define DEBUG_PRINT_INFO	printf
#define DEBUG_PRINT_ERROR	printf

#endif

static const int kMaxStringLength = 1024;

int main(int argc ,char *argv[])
{
	int i=0,ret=0,fd=-1;
	uint32_t event_type, crtc_id = 0;
	struct drm_msm_event_req req = {};
	bool exit_threads = false;
	drmModeRes *res = NULL;
	char event_data[kMaxStringLength] = {0};
	int32_t size;
	uint32_t event;
	struct drm_msm_event_resp *event_resp = NULL;
	DEBUG_PRINT("before drm open called \n");
	int card = 0;
	char card_path[256];
	snprintf(card_path, sizeof(card_path), "/dev/dri/card%d", card);

	if (argc < 2) {
		DEBUG_PRINT_ERROR("Event type missing!\n");
		DEBUG_PRINT_ERROR("Usage:\n");
		DEBUG_PRINT_ERROR("\t%s event_type [crtc_id]\n", argv[0]);
		DEBUG_PRINT_ERROR("\t    event_type   type for expecific event, or 0 for only the recovery success/failure events\n");
		DEBUG_PRINT_ERROR("\t    crtc_id      optinal CRTC id, or applicable for all CRTCs\n");
		return -EINVAL;
	}
	event_type = atoi(argv[1]);
	if (argc > 2)
		crtc_id = atoi(argv[2]);

	fd = open(card_path, O_RDWR, 0);
	DEBUG_PRINT("fd value is %d\n",fd);
	struct pollfd poll_fd[1];
	poll_fd[0].fd = fd;
	poll_fd[0].events =  POLLIN | POLLPRI | POLLERR;
	if (fd < 0) {
		DEBUG_PRINT_ERROR("drmOpen failed with error %d", fd);
		return -EINVAL;
	}
	res = drmModeGetResources(fd);

	if (event_type) {
		if (crtc_id) {
			req.object_id = crtc_id;
			req.object_type = DRM_MODE_OBJECT_CRTC;
			req.event = event_type; //parsing the drm event type
			DEBUG_PRINT("The value of req.event is 0x%x\n",req.event);
			DEBUG_PRINT("the value of req.object_type is 0x%x\n",req.object_type);
			DEBUG_PRINT("the value of req.object_id is %d\n",req.object_id);
			DEBUG_PRINT("Before drm ioctl call \n");
			ret = drmIoctl(poll_fd[0].fd, DRM_IOCTL_MSM_REGISTER_EVENT, &req);
			DEBUG_PRINT("After drm ioctl call \n");
		} else {
			for (i = 0; i < res->count_crtcs; i++) {
				drmModeCrtcPtr crtc = drmModeGetCrtc(fd, res->crtcs[i]);
				req.object_id = crtc->crtc_id;
				req.object_type = DRM_MODE_OBJECT_CRTC;
				req.event = event_type; //parsing the drm event type
				DEBUG_PRINT("The value of req.event is 0x%x\n",req.event);
				DEBUG_PRINT("the value of req.object_type is 0x%x\n",req.object_type);
				DEBUG_PRINT("the value of req.object_id is %d\n",req.object_id);
				DEBUG_PRINT("Before drm ioctl call \n");
				ret = drmIoctl(poll_fd[0].fd, DRM_IOCTL_MSM_REGISTER_EVENT, &req);
				DEBUG_PRINT("After drm ioctl call \n");
			}
		}
		if (ret) {
			DEBUG_PRINT_ERROR("Register event 0x%x failed\n", event_type);
			return -EINVAL;
		}
	}

	// Register recovery success/failure event
	for (i = 0; i < res->count_crtcs; i++) {
		drmModeCrtcPtr crtc = drmModeGetCrtc(fd, res->crtcs[i]);
		req.object_id = crtc->crtc_id;
		req.object_type = DRM_MODE_OBJECT_CRTC;
		req.event = DRM_EVENT_RECOVERY_SUCCESS;
		ret = drmIoctl(poll_fd[0].fd, DRM_IOCTL_MSM_REGISTER_EVENT, &req);
		req.event = DRM_EVENT_RECOVERY_FAILURE;
		ret = drmIoctl(poll_fd[0].fd, DRM_IOCTL_MSM_REGISTER_EVENT, &req);
	}

	while (!exit_threads) {

		int error = poll(poll_fd, 1, -1);
		DEBUG_PRINT("error in test is %d\n",error);
		if (error <= 0) {
			DEBUG_PRINT_ERROR("poll failed. error = %s", strerror(errno));
			continue;
		}
		DEBUG_PRINT("Inside Event Handle \n");
		size = (int32_t)pread(poll_fd[0].fd, event_data, kMaxStringLength, 0);
		DEBUG_PRINT("size is %d \n",size);
		if (size < 0) {
			DEBUG_PRINT_ERROR("Inside size less than 0 \n");
			return -EINVAL;
		}
		if (size > kMaxStringLength) {
			DEBUG_PRINT_ERROR("event size %d is greater than event buffer size %d\n", size, kMaxStringLength);
			return -EINVAL;
		}
		if (size < (int32_t)sizeof(*event_resp)) {
			DEBUG_PRINT_ERROR("size %d exp %zd\n", size, sizeof(*event_resp));
			return -EINVAL;
		}
		int32_t j = 0;

		while (j < size) {
			event_resp = (struct drm_msm_event_resp *)&event_data[j];
			if (crtc_id && crtc_id != event_resp->info.object_id)
				continue;
			DEBUG_PRINT("@@@ event type is 0x%x\n", event_resp->base.type);
			DEBUG_PRINT("@@@ object_id is %d\n", event_resp->info.object_id);
			switch (event_resp->base.type) {
				case DRM_EVENT_SDE_UNDERRUN:
					DEBUG_PRINT_INFO("CRTC %d received underrun event\n", event_resp->info.object_id);
					break;
				case DRM_EVENT_SDE_SMMUFAULT:
					DEBUG_PRINT_INFO("CRTC %d received smmu event\n", event_resp->info.object_id);
					break;
				case DRM_EVENT_SDE_VSYNC_MISS:
					DEBUG_PRINT_INFO("CRTC %d received vsync miss event\n", event_resp->info.object_id);
					break;
				case DRM_EVENT_BRIDGE_ERROR:
					DEBUG_PRINT_INFO("CRTC %d received bridge error event\n", event_resp->info.object_id);
					break;
				case DRM_EVENT_RECOVERY_SUCCESS: {
					event = *(uint32_t *)event_resp->data;
					switch (event) {
					case DRM_EVENT_SDE_UNDERRUN:
						DEBUG_PRINT_INFO("CRTC %d received UNDERRUN recovery success event\n", event_resp->info.object_id);
						break;
					case DRM_EVENT_SDE_SMMUFAULT:
						DEBUG_PRINT_INFO("CRTC %d received SMMUFAULT recovery success event\n", event_resp->info.object_id);
						break;
					case DRM_EVENT_SDE_VSYNC_MISS:
						DEBUG_PRINT_INFO("CRTC %d received VSYNC_MISS recovery success event\n", event_resp->info.object_id);
						break;
					case DRM_EVENT_BRIDGE_ERROR:
						DEBUG_PRINT_INFO("CRTC %d received BRIDGE_ERROR recovery success event\n", event_resp->info.object_id);
						break;
					default:
						DEBUG_PRINT_INFO("CRTC %d received %x recovery success event\n", event_resp->info.object_id, event);
						break;
					}
					break;
				}
				case DRM_EVENT_RECOVERY_FAILURE: {
					event = *(uint32_t *)event_resp->data;
					switch (event) {
					case DRM_EVENT_SDE_UNDERRUN:
						DEBUG_PRINT_INFO("CRTC %d received UNDERRUN recovery failure event\n", event_resp->info.object_id);
						break;
					case DRM_EVENT_SDE_SMMUFAULT:
						DEBUG_PRINT_INFO("CRTC %d received SMMUFAULT recovery failure event\n", event_resp->info.object_id);
						break;
					case DRM_EVENT_SDE_VSYNC_MISS:
						DEBUG_PRINT_INFO("CRTC %d received VSYNC_MISS recovery failure event\n", event_resp->info.object_id);
						break;
					case DRM_EVENT_BRIDGE_ERROR:
						DEBUG_PRINT_INFO("CRTC %d received BRIDGE_ERROR recovery failure event\n", event_resp->info.object_id);
						break;
					default:
						DEBUG_PRINT_INFO("CRTC %d received %x recovery failure event\n", event_resp->info.object_id, event);
						break;
					}
					break;
				}
				default: {
					DEBUG_PRINT_ERROR("invalid event is 0x%x\n", event_resp->base.type);
					break;
				}
			}
			j += event_resp->base.length;
			DEBUG_PRINT("The value of j is 0x%x\n",j);
		}
		//exit_threads = true;
	}

	close(poll_fd[0].fd);
	DEBUG_PRINT("After close \n");
	poll_fd[0].fd = -1;
	DEBUG_PRINT_INFO("exiting test-app \n");
	return 0;
}
