/*--------------------------------------------------------------------------
 * Copyright (c) 2019-2020 Qualcomm Technologies, Inc.
 * All Rights Reserved.
 * Confidential and Proprietary - Qualcomm Technologies, Inc.
 *
 * Copyright (c) 2010 - 2013, 2016 - 2017, The Linux Foundation. All rights reserved.
 * Copyright (c) 2011 Benjamin Franzke
 * Copyright (c) 2010 Intel Corporation
 * Copyright 2008 Tungsten Graphics
 *   Jakob Bornecrantz <jakob@tungstengraphics.com>
 * Copyright 2008 Intel Corporation
 *   Jesse Barnes <jesse.barnes@intel.com>
 *
 * Permission is hereby granted, free of charge, to any person obtaining a
 * copy of this software and associated documentation files (the "Software"),
 * to deal in the Software without restriction, including without limitation
 * the rights to use, copy, modify, merge, publish, distribute, sublicense,
 * and/or sell copies of the Software, and to permit persons to whom the
 * Software is furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice (including the next
 * paragraph) shall be included in all copies or substantial portions of the
 * Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT.  IN NO EVENT SHALL
 * THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING
 * FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER
 * DEALINGS IN THE SOFTWARE.
--------------------------------------------------------------------------*/
/* Copied from   https://github.com/AlphaPerfect/docs/blob/master/drm-howto/modeset-vsync.c */

#include <assert.h>
#include <ctype.h>
#include <stdbool.h>
#include <stdio.h>
#include <stdlib.h>
#include <stdint.h>
#include <inttypes.h>
#include <unistd.h>
#include <string.h>
#include <strings.h>
#include <errno.h>
#include <poll.h>
#include <sys/time.h>
#include <sys/mman.h>
#include <fcntl.h>
#include <string.h>
#include <vector>
#include <drm/msm_drm.h>

#include "xf86drm.h"
#include "xf86drmMode.h"
#include "drm_fourcc.h"
#include "libdrm_macros.h"
#include "drm-test.h"

struct fb_obj {
	uint32_t fb_id;
	size_t size;
	size_t pitch;
	unsigned handle;
	void *ptr;
};

struct connector_config {
	uint32_t connector_id;
	uint32_t crtc_id;
	uint32_t crtc_idx;
	uint32_t width;
	uint32_t height;

	uint32_t mode_id;
	drmModeModeInfo mode;

	uint32_t crtc_id_prop;
	uint32_t active_prop;
	uint32_t mode_id_prop;
};

struct plane_config {
	uint32_t plane_id;
	uint32_t crtc_id;
	uint32_t connector_id;

	fb_obj fb;

	int y_offset;
	int y_increment;
	bool first_run;
	bool handoff_init;
	uint32_t possible_crtcs;

	int x;
	int y;
	int w;
	int h;
	int zpos;

	/* optional */
	int handoff;
	bool handoff_set;
	bool handoff_on_exit;

	/* properties */
	uint32_t crtc_prop;
	uint32_t fb_prop;
	uint32_t zpos_prop;
	uint32_t crtc_x_prop;
	uint32_t crtc_y_prop;
	uint32_t crtc_w_prop;
	uint32_t crtc_h_prop;
	uint32_t src_x_prop;
	uint32_t src_y_prop;
	uint32_t src_w_prop;
	uint32_t src_h_prop;
	uint32_t handoff_prop;
};

static void usage(char *name)
{
	printf("usage: %s [-cspt]\n", name);
	printf("\n Query options:\n\n");
	printf("\t-c <card>\n\t\topen DRI card\n");
	printf("\t-s <connector_id>@<crtc_id>:<mode>\n\t\tsetup a connector\n");
	printf("\t-p <plane_id>@<crtc_id>:<x,y,w,h>#<z-order>[!<handoff>][~]\n\t\tsetup a plane\n");
	printf("\t-t <n-frame>\n\tnumber of frames before terminate\n");
	printf("\t-l \n\t\tlist connectors and planes\n");
	exit(0);
}

static int parse_plane(struct plane_config *plane, const char *p)
{
	const char *endp;

	if (sscanf(p, "%d@%d:%d,%d,%d,%d#%d", &plane->plane_id, &plane->crtc_id,
		&plane->x, &plane->y, &plane->w, &plane->h, &plane->zpos) != 7) {
		DEBUGT_PRINT_ERROR("failed to parse %s\n", p);
		return -1;
	}

	endp = strchr(p, '!');
	if (endp) {
		if (sscanf(endp, "!%d", &plane->handoff) != 1) {
			DEBUGT_PRINT_ERROR("failed to parse %s\n", endp);
			return -1;
		}
		plane->handoff_set = true;
	}

	endp = strchr(p, '~');
	if (endp) {
		plane->handoff_on_exit = true;
	}

	return 0;
}

static int parse_connector(struct connector_config *connector, const char *p)
{
	int ret;

	ret = sscanf(p, "%d@%d:%[^@]@%d", &connector->connector_id,
		&connector->crtc_id, connector->mode.name, &connector->mode.vrefresh);

	if (ret != 3 && ret != 4) {
		DEBUGT_PRINT_ERROR("failed to parse %s\n", p);
		return -1;
	}

	return 0;
}

static bool check_possible_crtc(int fd, uint32_t crtc_idx, drmModeConnectorPtr conn)
{
	int j;

	for (j = 0; j < conn->count_encoders; j++) {
		drmModeEncoderPtr encoder = drmModeGetEncoder(fd, conn->encoders[j]);

		if (encoder->possible_crtcs & (1 << crtc_idx))
			return true;

		drmModeFreeEncoder(encoder);
	}

	return false;
}

static void build_default_connector(int fd, drmModeResPtr res,
		std::vector<connector_config> &connector_cfg)
{
	std::vector<uint32_t> crtc_ids;
	int i, k;

	for (i = 0; i < res->count_crtcs; i++)
		crtc_ids.push_back(res->crtcs[i]);

	for (i = 0; i < res->count_connectors; i++) {
		drmModeConnectorPtr conn = drmModeGetConnector(fd, res->connectors[i]);
		connector_config cfg = {};

		if (conn->connection != DRM_MODE_CONNECTED || !conn->count_modes ||
			conn->connector_type == DRM_MODE_CONNECTOR_VIRTUAL) {
			drmModeFreeConnector(conn);
			continue;
		}

		cfg.mode = conn->modes[0];

		for (k = 0; k < res->count_crtcs; k++) {
			if (crtc_ids[k]) {
				if (!check_possible_crtc(fd, k, conn))
					continue;
				cfg.connector_id = res->connectors[i];
				cfg.crtc_id = crtc_ids[k];
				cfg.crtc_idx = k;
				connector_cfg.push_back(cfg);
				crtc_ids[k] = 0;
				break;
			}
		}

		DEBUGT_PRINT_INFO("build connector %d crtc %d\n", cfg.connector_id, cfg.crtc_id);

		drmModeFreeConnector(conn);
	}
}

static void build_default_plane(int fd, drmModePlaneResPtr res,
		std::vector<connector_config> &connector_cfg,
		std::vector<plane_config> &plane_cfg)
{
	std::vector<uint32_t> plane_ids;
	int i, j;

	for (i = 0; i < (int)res->count_planes; i++)
		plane_ids.push_back(res->planes[i]);

	for (i = 0; i < (int)connector_cfg.size(); i++) {
		for (j = 0; j < (int)plane_ids.size(); j++) {
			plane_config cfg = {};

			if (!plane_ids[j])
				continue;

			drmModePlanePtr plane = drmModeGetPlane(fd, plane_ids[j]);
			cfg.possible_crtcs = plane->possible_crtcs;
			drmModeFreePlane(plane);

			if (cfg.possible_crtcs & (1 << connector_cfg[i].crtc_idx)) {
				cfg.plane_id = plane_ids[j];
				cfg.crtc_id = connector_cfg[i].crtc_id;
				cfg.x = 0;
				cfg.y = 0;
				cfg.w = connector_cfg[i].mode.hdisplay;
				cfg.h = connector_cfg[i].mode.vdisplay;
				cfg.zpos = 0;
				cfg.handoff_on_exit = true;
				plane_cfg.push_back(cfg);
				plane_ids[j] = 0;

				DEBUGT_PRINT_INFO("build plane %d crtc %d (%d,%d,%dx%d)\n",
					cfg.plane_id, cfg.crtc_id,
					cfg.x, cfg.y, cfg.w, cfg.h);
				break;
			}
		}
	}
}

static void build_pattern(void *buffer, int width, int height, int pitch)
{
	uint8_t *row_start = (uint8_t*)buffer;
	int x, y;

	for (y = 0; y < height; ++y) {
		uint32_t *ptr = (uint32_t*)row_start;
		for (x = 0; x < width; ++x) {
			div_t d = div(x+y, width);
			uint32_t rgb32 = 0x00130502 * (d.quot >> 6)
				       + 0x000a1120 * (d.rem >> 6);
			uint32_t alpha = ((y < height/2) &&
				       (x < width/2)) ? 127 : 255;
			*(ptr++) = (alpha << 24) | (rgb32 & 0xFFFFFF);
		}
		row_start += pitch;
	}
}

static void dump(int fd, drmModeResPtr res, drmModePlaneResPtr plane_res)
{
	int i, j;

	drmVersionPtr version = drmGetVersion(fd);
	printf("DRI %d-%d: %s - %s -%s\n", version->version_major, version->version_minor,
		version->name, version->date, version->desc);
	drmFreeVersion(version);

	for (i = 0; i < res->count_connectors; i++) {
		drmModeConnectorPtr conn = drmModeGetConnector(fd, res->connectors[i]);
		uint32_t crtc_mask = 0;

		printf("connector%d: %d connection:%d possible_crtcs:", i, conn->connector_id,
			conn->connection);
		for (j = 0; j < conn->count_encoders; j++) {
			drmModeEncoderPtr enc = drmModeGetEncoder(fd, conn->encoders[j]);
			crtc_mask |= enc->possible_crtcs;
			drmModeFreeEncoder(enc);
		}
		for (j = 0; j < res->count_crtcs; j++) {
			if (crtc_mask & (1 << j)) {
				printf(" %d", res->crtcs[j]);
			}
		}
		printf("\tmode:");
		for (j = 0; j < conn->count_modes; j++) {
			printf(" %s@%d", conn->modes[j].name, conn->modes[j].vrefresh);
		}
		printf("\n");

		drmModeFreeConnector(conn);
	}

	for (i = 0; i < (int)plane_res->count_planes; i++) {
		drmModePlanePtr plane = drmModeGetPlane(fd, plane_res->planes[i]);

		printf("plane%d: %d - possible_crtcs:", i, plane->plane_id);
		for (j = 0; j < res->count_crtcs; j++) {
			if (plane->possible_crtcs & (1 << j)) {
				printf(" %d", res->crtcs[j]);
			}
		}

		drmModeObjectPropertiesPtr props =
			drmModeObjectGetProperties(fd, plane->plane_id, DRM_MODE_OBJECT_PLANE);
		for (j = 0; j < (int)props->count_props; j++) {
			drmModePropertyPtr prop = drmModeGetProperty(fd, props->props[j]);
			if (!strcmp(prop->name, "handoff")) {
				printf(" handoff=%d", (int)props->prop_values[j]);
			}
			drmModeFreeProperty(prop);
		}
		drmModeFreeObjectProperties(props);

		printf("\n");

		drmModeFreePlane(plane);
	}
}

static void update_possible_crtcs(int fd, std::vector<plane_config> &plane_cfg)
{
	uint32_t j;

	/* update possible_crtcs on errors */
	for (j = 0; j < plane_cfg.size(); j++) {
		drmModePlanePtr plane = drmModeGetPlane(fd, plane_cfg[j].plane_id);

		if (plane_cfg[j].possible_crtcs != plane->possible_crtcs) {
			DEBUGT_PRINT_INFO("plane%d possible_crtcs 0x%x => 0x%x\n",
				plane_cfg[j].plane_id,
				plane_cfg[j].possible_crtcs,
				plane->possible_crtcs);
			plane_cfg[j].possible_crtcs = plane->possible_crtcs;
		}

		plane_cfg[j].first_run = true;

		drmModeFreePlane(plane);
	}
}

static int terminate = 1;

static void sigint_handler(int arg)
{
	arg = 0;
	terminate = 0;
	DEBUGT_PRINT_INFO("terminate\n");
}

int main(int argc, char **argv)
{
	int c;
	int card = 0;
	drmModeRes *res;
	drmModePlaneRes *plane_res;
	std::vector<plane_config> plane_cfg;
	std::vector<connector_config> connector_cfg;
	int fd;
	int i, j;
	int ret;
	bool list = false;
	bool pause = true;

	signal(SIGINT, sigint_handler);

	while ((c = getopt(argc, argv, "c:s:p:t:l")) != -1) {
		switch (c) {
		case 'c':
			card = optarg[0] - '0';
			break;
		case 's': {
			connector_config cfg = {};
			if (parse_connector(&cfg, optarg) < 0)
				usage(argv[0]);
			connector_cfg.push_back(cfg);
			break;
		}
		case 'p': {
			plane_config cfg = {};
			if (parse_plane(&cfg, optarg) < 0)
				usage(argv[0]);
			plane_cfg.push_back(cfg);
			break;
		}
		case 't':
			terminate = atoi(optarg);
			pause = false;
			break;
		case 'l':
			list = true;
			break;
		default:
			usage(argv[0]);
			break;
		}
	}

	char card_path[256];
	snprintf(card_path, sizeof(card_path), "/dev/dri/card%d", card);
	fd = open(card_path, O_RDWR, 0);
	if (fd < 0) {
		DEBUGT_PRINT_ERROR("failed to open %s\n", card_path);
		return 0;
	}

	drmSetClientCap(fd, DRM_CLIENT_CAP_UNIVERSAL_PLANES, 1);
	drmSetClientCap(fd, DRM_CLIENT_CAP_ATOMIC, 1);

	res = drmModeGetResources(fd);
	if (!res) {
		DEBUGT_PRINT_ERROR("failed to get resources\n");
		return 0;
	}

	plane_res = drmModeGetPlaneResources(fd);
	if (!plane_res) {
		DEBUGT_PRINT_ERROR("failed to get plane resources\n");
		return 0;
	}

	if (list) {
		dump(fd, res, plane_res);
		return 0;
	}

	if (!connector_cfg.size())
		build_default_connector(fd, res, connector_cfg);

	for (i = 0; i < res->count_connectors; i++) {
		drmModeConnectorPtr conn = drmModeGetConnector(fd, res->connectors[i]);
		int connector_idx = -1;

		/* match with input */
		for (j = 0; j < (int)connector_cfg.size(); j++) {
			if (conn->connector_id == connector_cfg[j].connector_id) {
				connector_idx = j;
				break;
			}
		}
		if (connector_idx < 0) {
			drmModeFreeConnector(conn);
			continue;
		}

		/* store property id */
		drmModeObjectPropertiesPtr props =
			drmModeObjectGetProperties(fd, conn->connector_id,
				DRM_MODE_OBJECT_CONNECTOR);
		for (j = 0; j < (int)props->count_props; j++) {
			drmModePropertyPtr prop = drmModeGetProperty(fd, props->props[j]);
			if (!strcmp(prop->name, "CRTC_ID"))
				connector_cfg[connector_idx].crtc_id_prop = prop->prop_id;
		}

		/* copy mode */
		for (j = 0; j < conn->count_modes; j++) {
			if (!strcmp(connector_cfg[connector_idx].mode.name, conn->modes[j].name)) {
				if (connector_cfg[connector_idx].mode.vrefresh)
					if (connector_cfg[connector_idx].mode.vrefresh !=
						conn->modes[j].vrefresh)
						continue;
				memcpy(&connector_cfg[connector_idx].mode,
					&conn->modes[j], sizeof(drmModeModeInfo));
				break;
			}
		}
		if (j == conn->count_modes) {
			DEBUGT_PRINT_ERROR("failed to find mode %s\n", connector_cfg[i].mode.name);
			exit(0);
		}

		drmModeFreeConnector(conn);
	}

	for (i = 0; i < res->count_crtcs; i++) {
		drmModeCrtcPtr crtc = drmModeGetCrtc(fd, res->crtcs[i]);
		int connector_idx = -1;

		/* match with input */
		for (j = 0; j < (int)connector_cfg.size(); j++) {
			if (crtc->crtc_id == connector_cfg[j].crtc_id) {
				connector_idx = j;
				break;
			}
		}
		if (connector_idx < 0) {
			drmModeFreeCrtc(crtc);
			continue;
		}

		/* store property id */
		drmModeObjectPropertiesPtr props =
			drmModeObjectGetProperties(fd, crtc->crtc_id, DRM_MODE_OBJECT_CRTC);
		for (j = 0; j < (int)props->count_props; j++) {
			drmModePropertyPtr prop = drmModeGetProperty(fd, props->props[j]);
			if (!strcmp(prop->name, "ACTIVE"))
				connector_cfg[connector_idx].active_prop = prop->prop_id;
			else if (!strcmp(prop->name, "MODE_ID"))
				connector_cfg[connector_idx].mode_id_prop = prop->prop_id;
		}

		/* store crtc index */
		connector_cfg[connector_idx].crtc_idx = i;

		drmModeFreeCrtc(crtc);
	}

	if (!plane_cfg.size())
		build_default_plane(fd, plane_res, connector_cfg, plane_cfg);

	for (i = 0; i < (int)plane_res->count_planes; i++) {
		drmModePlanePtr plane = drmModeGetPlane(fd, plane_res->planes[i]);
		int plane_idx = -1;
		int handoff;

		/* match with input */
		for (j = 0; j < (int)plane_cfg.size(); j++) {
			if (plane->plane_id == plane_cfg[j].plane_id) {
				plane_idx = j;
				break;
			}
		}
		if (plane_idx < 0) {
			drmModeFreePlane(plane);
			continue;
		}

		/* store property id */
		drmModeObjectPropertiesPtr props =
			drmModeObjectGetProperties(fd, plane->plane_id, DRM_MODE_OBJECT_PLANE);
		for (j = 0; j < (int)props->count_props; j++) {
			drmModePropertyPtr prop = drmModeGetProperty(fd, props->props[j]);
			if (!strcmp(prop->name, "FB_ID"))
				plane_cfg[plane_idx].fb_prop = prop->prop_id;
			else if (!strcmp(prop->name, "CRTC_ID"))
				plane_cfg[plane_idx].crtc_prop = prop->prop_id;
			else if (!strcmp(prop->name, "zpos"))
				plane_cfg[plane_idx].zpos_prop = prop->prop_id;
			else if (!strcmp(prop->name, "CRTC_X"))
				plane_cfg[plane_idx].crtc_x_prop = prop->prop_id;
			else if (!strcmp(prop->name, "CRTC_Y"))
				plane_cfg[plane_idx].crtc_y_prop = prop->prop_id;
			else if (!strcmp(prop->name, "CRTC_W"))
				plane_cfg[plane_idx].crtc_w_prop = prop->prop_id;
			else if (!strcmp(prop->name, "CRTC_H"))
				plane_cfg[plane_idx].crtc_h_prop = prop->prop_id;
			else if (!strcmp(prop->name, "SRC_X"))
				plane_cfg[plane_idx].src_x_prop = prop->prop_id;
			else if (!strcmp(prop->name, "SRC_Y"))
				plane_cfg[plane_idx].src_y_prop = prop->prop_id;
			else if (!strcmp(prop->name, "SRC_W"))
				plane_cfg[plane_idx].src_w_prop = prop->prop_id;
			else if (!strcmp(prop->name, "SRC_H"))
				plane_cfg[plane_idx].src_h_prop = prop->prop_id;
			else if (!strcmp(prop->name, "handoff")) {
				plane_cfg[plane_idx].handoff_prop = prop->prop_id;
				handoff = props->prop_values[j];
			}
		}

		/* update possible_crtcs */
		plane_cfg[plane_idx].possible_crtcs = plane->possible_crtcs;

		drmModeFreePlane(plane);
	}

	drmModeFreePlaneResources(plane_res);

	drmModeFreeResources(res);

	/* create framebuffer */
	for (i = 0; i < (int)plane_cfg.size(); i++) {
		struct drm_mode_create_dumb create_arg;

		memset(&create_arg, 0, sizeof(create_arg));
		create_arg.bpp = 32;
		create_arg.width = plane_cfg[i].w;

		/* create a 1.5x height buffer to show animation */
		create_arg.height = plane_cfg[i].h * 3 / 2;

		ret = drmIoctl(fd, DRM_IOCTL_MODE_CREATE_DUMB, &create_arg);
		if (ret) {
			DEBUGT_PRINT_ERROR("failed to create dumb buffer: %s\n",
				strerror(errno));
			return ret;
		}

		struct drm_mode_map_dumb map_arg;
		memset(&map_arg, 0, sizeof(map_arg));
		map_arg.handle = create_arg.handle;

		ret = drmIoctl(fd, DRM_IOCTL_MODE_MAP_DUMB, &map_arg);
		if (ret) {
			DEBUGT_PRINT_ERROR("failed to map dumb buffer: %s\n",
				strerror(errno));
			return ret;
		}

		plane_cfg[i].fb.handle = create_arg.handle;
		plane_cfg[i].fb.size = create_arg.size;
		plane_cfg[i].fb.pitch = create_arg.pitch;
		plane_cfg[i].fb.ptr = drm_mmap(0, create_arg.size,
			PROT_READ | PROT_WRITE, MAP_SHARED, fd, map_arg.offset);
		if (plane_cfg[i].fb.ptr == MAP_FAILED) {
			DEBUGT_PRINT_ERROR("failed to map buffer: %s\n",
				strerror(errno));
			return ret;
		}

		/* fill with tile pattern */
		build_pattern(plane_cfg[i].fb.ptr,
			create_arg.width, create_arg.height, create_arg.pitch);

		/* flush cache */
		drmUnmap(plane_cfg[i].fb.ptr, plane_cfg[i].fb.size);

		/* create fbid */
		struct drm_mode_fb_cmd2 cmd2 {};
		cmd2.width = create_arg.width;
		cmd2.height = create_arg.height;
		cmd2.pixel_format = DRM_FORMAT_ARGB8888;
		cmd2.flags = DRM_MODE_FB_MODIFIERS;
		cmd2.handles[0] = create_arg.handle;
		cmd2.pitches[0] = create_arg.pitch;
		cmd2.offsets[0] = 0;
		cmd2.modifier[0] = 0;
		ret = drmIoctl(fd, DRM_IOCTL_MODE_ADDFB2, &cmd2);
		if (ret) {
			DEBUGT_PRINT_ERROR("failed to addfb2: %s\n",
				strerror(errno));
			return ret;
		}
		plane_cfg[i].fb.fb_id = cmd2.fb_id;

		/* first run flag */
		plane_cfg[i].first_run = true;
	}

	/* init atomic commit */
	drmModeAtomicReqPtr req = drmModeAtomicAlloc();

	/* setup crtc / connector */
	for (i = 0; i < (int)connector_cfg.size(); i++) {
		/* set mode */
		if (drmModeCreatePropertyBlob(fd, (const void *)&connector_cfg[i].mode,
			sizeof(drmModeModeInfo), &connector_cfg[i].mode_id)) {
			printf("failed to create mode blob\n");
			return 0;
		}
		drmModeAtomicAddProperty(req, connector_cfg[i].crtc_id,
			connector_cfg[i].mode_id_prop, connector_cfg[i].mode_id);

		/* set active */
		drmModeAtomicAddProperty(req, connector_cfg[i].crtc_id,
			connector_cfg[i].active_prop, 1);

		/* set crtc */
		drmModeAtomicAddProperty(req, connector_cfg[i].connector_id,
			connector_cfg[i].crtc_id_prop, connector_cfg[i].crtc_id);

		/* init commit */
		ret = drmModeAtomicCommit(fd, req, DRM_MODE_ATOMIC_ALLOW_MODESET, 0);
		if (ret) {
			DEBUGT_PRINT_ERROR("init commit failed: %s\n",
				strerror(errno));
			return ret;
		}

		/* clear previous commit */
		drmModeAtomicSetCursor(req, 0);
	}

	/* loop */
	while (terminate > 0) {
		/* update per crtc */
		for (i = 0; i < (int)connector_cfg.size(); i++) {
			/* update fb */
			for (j = 0; j < (int)plane_cfg.size(); j++) {
				if (plane_cfg[j].crtc_id == connector_cfg[i].crtc_id) {
					/* check possible_crtcs */
					if (!(plane_cfg[j].possible_crtcs &
							(1 << connector_cfg[i].crtc_idx)))
						continue;

					/* first run */
					if (plane_cfg[j].first_run) {
						drmModeAtomicAddProperty(req,
							plane_cfg[j].plane_id,
							plane_cfg[j].crtc_prop,
							plane_cfg[j].crtc_id);
						drmModeAtomicAddProperty(req,
							plane_cfg[j].plane_id,
							plane_cfg[j].zpos_prop,
							plane_cfg[j].zpos);
						drmModeAtomicAddProperty(req,
							plane_cfg[j].plane_id,
							plane_cfg[j].crtc_x_prop,
							plane_cfg[j].x);
						drmModeAtomicAddProperty(req,
							plane_cfg[j].plane_id,
							plane_cfg[j].crtc_y_prop,
							plane_cfg[j].y);
						drmModeAtomicAddProperty(req,
							plane_cfg[j].plane_id,
							plane_cfg[j].crtc_w_prop,
							plane_cfg[j].w);
						drmModeAtomicAddProperty(req,
							plane_cfg[j].plane_id,
							plane_cfg[j].crtc_h_prop,
							plane_cfg[j].h);
						drmModeAtomicAddProperty(req,
							plane_cfg[j].plane_id,
							plane_cfg[j].src_x_prop,
							0 << 16);
						drmModeAtomicAddProperty(req,
							plane_cfg[j].plane_id,
							plane_cfg[j].src_w_prop,
							plane_cfg[j].w << 16);
						drmModeAtomicAddProperty(req,
							plane_cfg[j].plane_id,
							plane_cfg[j].src_h_prop,
							plane_cfg[j].h << 16);

						plane_cfg[j].first_run = false;

						/* only set handoff once */
						if (plane_cfg[j].handoff_set &&
							plane_cfg[j].handoff_prop) {
							drmModeAtomicAddProperty(req,
								plane_cfg[j].plane_id,
								plane_cfg[j].handoff_prop,
								plane_cfg[j].handoff);
							plane_cfg[j].handoff_set = false;
						}
					}

					/* update y_offset */
					drmModeAtomicAddProperty(req,
						plane_cfg[j].plane_id,
						plane_cfg[j].src_y_prop,
						plane_cfg[j].y_offset << 16);
					drmModeAtomicAddProperty(req,
						plane_cfg[j].plane_id,
						plane_cfg[j].fb_prop,
						plane_cfg[j].fb.fb_id);

					/* update y offset for animation */
					if (plane_cfg[j].y_offset == 0)
						plane_cfg[j].y_increment = 1;
					else if (plane_cfg[j].y_offset == (plane_cfg[j].h >> 1))
						plane_cfg[j].y_increment = -1;
					plane_cfg[j].y_offset += plane_cfg[j].y_increment;
				}
			}

			/* asynced commit */
			ret = drmModeAtomicCommit(fd, req,
				DRM_MODE_ATOMIC_ALLOW_MODESET | DRM_MODE_ATOMIC_NONBLOCK, 0);
			if (ret) {
				DEBUGT_PRINT_ERROR("commit failed: %s\n", strerror(errno));
				update_possible_crtcs(fd, plane_cfg);
			}

			/* clear previous commit */
			drmModeAtomicSetCursor(req, 0);
		}

		/* sleep for 15ms */
		usleep(15 * 1000);

		--terminate;
	}

	if (pause) {
		printf("press any key to exit\n");
		getchar();
	}

	/* close crtc / connector */
	for (i = 0; i < (int)connector_cfg.size(); i++) {
		drmModeAtomicAddProperty(req, connector_cfg[i].crtc_id,
			connector_cfg[i].active_prop, 0);

		drmModeAtomicAddProperty(req, connector_cfg[i].crtc_id,
			connector_cfg[i].mode_id_prop, 0);

		drmModeAtomicAddProperty(req, connector_cfg[i].connector_id,
			connector_cfg[i].crtc_id_prop, 0);

		for (j = 0; j < (int)plane_cfg.size(); j++) {
			if (plane_cfg[j].crtc_id == connector_cfg[i].crtc_id) {
				/* check possible_crtcs */
				if (!(plane_cfg[j].possible_crtcs &
						(1 << connector_cfg[i].crtc_idx)))
					continue;

				if (plane_cfg[j].handoff_prop && plane_cfg[j].handoff_on_exit) {
					drmModeAtomicAddProperty(req,
							plane_cfg[j].plane_id,
							plane_cfg[j].handoff_prop,
							1);
				}

				drmModeAtomicAddProperty(req,
						plane_cfg[j].plane_id,
						plane_cfg[j].crtc_prop,
						0);

				drmModeAtomicAddProperty(req,
						plane_cfg[j].plane_id,
						plane_cfg[j].fb_prop,
						0);
			}
		}

		ret = drmModeAtomicCommit(fd, req, DRM_MODE_ATOMIC_ALLOW_MODESET, 0);
		if (ret) {
			DEBUGT_PRINT_ERROR("final commit failed: %s\n",
				strerror(errno));
			return ret;
		}

		drmModeDestroyPropertyBlob(fd, connector_cfg[i].mode_id),

		/* clear previous commit */
		drmModeAtomicSetCursor(req, 0);
	}

	/* clear commit */
	drmModeAtomicFree(req);

	/* destroy buffer */
	for (i = 0; i < (int)plane_cfg.size(); i++) {
		struct drm_mode_destroy_dumb destroy_arg;

		ret = drmIoctl(fd, DRM_IOCTL_MSM_RMFB2, &plane_cfg[i].fb.fb_id);
		if (ret) {
			DEBUGT_PRINT_ERROR("failed to rmfb: %s\n",
				strerror(errno));
			return ret;
		}

		memset(&destroy_arg, 0, sizeof(destroy_arg));
		destroy_arg.handle = plane_cfg[i].fb.handle;
		ret = drmIoctl(fd, DRM_IOCTL_MODE_DESTROY_DUMB, &destroy_arg);
		if (ret) {
			DEBUGT_PRINT_ERROR("failed to destroy dumb buffer: %s\n",
				strerror(errno));
			return ret;
		}
	}

	/* close fd */
	close(fd);

	return 0;
}
