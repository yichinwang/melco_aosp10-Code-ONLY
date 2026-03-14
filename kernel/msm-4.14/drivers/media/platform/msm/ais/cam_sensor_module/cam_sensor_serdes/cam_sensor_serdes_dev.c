/* Copyright (c) 2021, The Linux Foundation. All rights reserved.
 *
 * This program is free software; you can redistribute it and/or modify
 * it under the terms of the GNU General Public License version 2 and
 * only version 2 as published by the Free Software Foundation.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 */

#include "cam_sensor_dev.h"
#include "cam_req_mgr_dev.h"
#include "cam_sensor_core.h"
#include "cam_sensor_serdes_dev.h"
#include <linux/string.h>
#include "ti936_configs.h"
#include "adv728x_configs.h"

#define MAX_PROBE_DEFER_TRIES 30

#define MAX_INPUTS_COUNT 4
#define DIGITAL_CAMERA_INPUT 1
#define ANALOG_CAMERA_INPUT 2
#define MAX_DIG_INPUTS_COUNT 2
#define MAX_CMDLINE_PARAM_LEN 512

#define GET_SENSOR_INDEX(val) ((val) == ANALOG_CAMERA_INPUT ? 1 : 0)

static int cam_type;
static int is_serdes_init_succeed;

enum cam_input { CI_MAIN = 0, CI_OPT_1 = 1, CI_OPT_2 = 2, CI_COUNT = 3 };
enum data_type { DT_DVP = 0, DT_CSI = 1, DT_DVPA = 2 };
enum data_order { DO_NA = 0, DO_LSB = 1, DO_MSB = 2 };

enum camera_type {
	CT_NOCAM = 0,
	CT_ARVC = 1,
	CT_DRVC = 2,
	CT_SVC = 3,
	CT_FFC = 4,
	CT_TRSC_RVCM = 5,
	CT_TRSC_CVPM = 6,
	CT_T_SVC = 7,
	CT_AUX = 8,
	CT_CHMSL = 9,
	CT_SUB_CHMSL = 10,
	CT_MULTIPLE = 11
};

struct me_devinfo_camera_s {
	enum camera_type type;
	enum data_type   dtype;
	enum data_order  bitorder;
	int camera_width;
	int camera_height;
	int clip_top;
	int clip_bottom;
	int clip_left;
	int clip_right;
	int display_adjL_top;
	int display_adjL_bottom;
	int display_adjL_left;
	int display_adjL_right;
	int display_adjP_top;
	int display_adjP_bottom;
	int display_adjP_left;
	int display_adjP_right;
};

struct s_camera_me_devinfo_data {
	bool data_received;
	bool full_screen_mode;
	int phy_input_map[CI_COUNT];
	struct me_devinfo_camera_s me_devinfo_camera_data[MAX_INPUTS_COUNT];
};

static struct s_camera_me_devinfo_data cam_me_devinfo_data;
static char serdes_cmdline[MAX_CMDLINE_PARAM_LEN];

static int __init read_cmdline(char *val)
{
	memcpy(serdes_cmdline, val, MAX_CMDLINE_PARAM_LEN);
	return 1;
}
__setup("cam_sensor_serdes_dev.medevinfo=", read_cmdline);

void command_line_reader(void)
{
	int input_id = 0;
	int inputs_count = 0;
	int input_cam = CI_MAIN;
	char *token = NULL;
	char *slider;
	char cp_serdes_cmdline[MAX_CMDLINE_PARAM_LEN];
	struct me_devinfo_camera_s *cam_data =
		cam_me_devinfo_data.me_devinfo_camera_data;

	if (cam_me_devinfo_data.data_received)
		return;

	memcpy(cp_serdes_cmdline, serdes_cmdline, MAX_CMDLINE_PARAM_LEN);
	memset(&cam_me_devinfo_data, 0, sizeof(cam_data));

	if (cp_serdes_cmdline == NULL) {
		/* Defaults */
		cam_data[0].type = CT_DRVC;
		cam_data[1].type = CT_NOCAM;
		cam_data[2].type = CT_CHMSL;
		cam_data[3].type = CT_AUX;
		cam_data[0].bitorder = DO_LSB;
		cam_data[0].camera_width = 1024;
		cam_data[0].camera_height = 767;
		cam_data[1].camera_width = 0;
		cam_data[1].camera_height = 0;
		cam_data[2].camera_width = 720;
		cam_data[2].camera_height = 508;
		cam_data[3].camera_width = 720;
		cam_data[3].camera_height = 508;
		cam_me_devinfo_data.data_received = true;

		for (input_cam = CI_MAIN, input_id = 0; input_cam < CI_COUNT &&
				input_id < MAX_INPUTS_COUNT; input_id++) {
			if (cam_data[input_id].type == CT_NOCAM)
				continue;

			cam_me_devinfo_data.phy_input_map[input_cam] = input_id;
			input_cam++;
		}

		return;
	}

	CAM_INFO(CAM_SENSOR, "camera me-devinfo:|%s|\n", serdes_cmdline);
	slider = cp_serdes_cmdline;

	for (input_id = 0; input_id < MAX_INPUTS_COUNT; input_id++) {
		token = strsep(&slider, ",");
		if (!token)
			goto out;
		if (!strncmp(token, "none", strlen("none")))
			cam_data[input_id].type = CT_NOCAM;
		else if (!strncmp(token, "arvc", strlen("arvc")))
			cam_data[input_id].type = CT_ARVC;
		else if (!strncmp(token, "drvc", strlen("drvc")))
			cam_data[input_id].type = CT_DRVC;
		else if (!strncmp(token, "t-svc", strlen("t-svc")))
			cam_data[input_id].type = CT_T_SVC;
		else if (!strncmp(token, "svc", strlen("svc")))
			cam_data[input_id].type = CT_SVC;
		else if (!strncmp(token, "ffc", strlen("ffc")))
			cam_data[input_id].type = CT_FFC;
		else if (!strncmp(token, "aux", strlen("aux")))
			cam_data[input_id].type = CT_AUX;
		else if (!strncmp(token, "chmsl", strlen("chmsl")))
			cam_data[input_id].type = CT_CHMSL;
		else if (!strncmp(token, "_chmsl", strlen("_chmsl")))
			cam_data[input_id].type = CT_SUB_CHMSL;
		else
			break;
		inputs_count++;
	}
	cam_me_devinfo_data.data_received = true;

	for (input_cam = CI_MAIN, input_id = 0; input_cam < CI_COUNT &&
			input_id < MAX_INPUTS_COUNT; input_id++) {

		if (cam_data[input_id].type == CT_NOCAM)
			continue;

		if (!input_cam && cam_data[input_id].type == CT_SUB_CHMSL) {
			cam_me_devinfo_data.phy_input_map[CI_OPT_2] = input_id;
			continue;
		}

		cam_me_devinfo_data.phy_input_map[input_cam] = input_id;
		input_cam++;
	}

	/* Input Image size */
	for (input_id = 0; input_id < MAX_DIG_INPUTS_COUNT; input_id++) {
		token = strsep(&slider, ",");
		if (!token)
			goto out;
		kstrtoint(token, 0, &cam_data[input_id].camera_width);

		token = strsep(&slider, ",");
		if (!token)
			goto out;
		kstrtoint(token, 0, &cam_data[input_id].camera_height);
	}
	/* Ser type */
	token = strsep(&slider, ",");
	if (!token)
		goto out;

	for (input_id = 0; input_id < MAX_DIG_INPUTS_COUNT; input_id++)
		kstrtoint(token, 0, (int *)(&cam_data[input_id].dtype));

	/* Bit order */
	token = strsep(&slider, ",");
	if (!token)
		goto out;

	for (input_id = 0; input_id < MAX_DIG_INPUTS_COUNT; input_id++)
		kstrtoint(token, 0, (int *)(&cam_data[input_id].bitorder));

	/* Clipping */
	for (input_id = 0; input_id < inputs_count; input_id++) {
		token = strsep(&slider, ",");
		if (!token)
			goto out;

		kstrtoint(token, 0, &cam_data[input_id].clip_top);

		token = strsep(&slider, ",");
		if (!token)
			goto out;

		kstrtoint(token, 0, &cam_data[input_id].clip_bottom);

		token = strsep(&slider, ",");
		if (!token)
			goto out;

		kstrtoint(token, 0, &cam_data[input_id].clip_left);

		token = strsep(&slider, ",");
		if (!token)
			goto out;

		kstrtoint(token, 0, &cam_data[input_id].clip_right);
	}
	/* Display_L adjustment */
	for (input_id = 0; input_id < inputs_count; input_id++) {
		token = strsep(&slider, ",");
		if (!token)
			goto out;

		kstrtoint(token, 0, &cam_data[input_id].display_adjL_top);

		token = strsep(&slider, ",");
		if (!token)
			goto out;

		kstrtoint(token, 0, &cam_data[input_id].display_adjL_bottom);

		token = strsep(&slider, ",");
		if (!token)
			goto out;

		kstrtoint(token, 0, &cam_data[input_id].display_adjL_left);

		token = strsep(&slider, ",");
		if (!token)
			goto out;

		kstrtoint(token, 0, &cam_data[input_id].display_adjL_right);
	}
	/* Display_P adjustment */
	for (input_id = 0; input_id < inputs_count; input_id++) {
		token = strsep(&slider, ",");
		if (!token)
			goto out;

		kstrtoint(token, 0, &cam_data[input_id].display_adjP_top);

		token = strsep(&slider, ",");
		if (!token)
			goto out;

		kstrtoint(token, 0, &cam_data[input_id].display_adjP_bottom);

		token = strsep(&slider, ",");
		if (!token)
			goto out;

		kstrtoint(token, 0, &cam_data[input_id].display_adjP_left);

		token = strsep(&slider, ",");
		if (!token)
			goto out;

		kstrtoint(token, 0, &cam_data[input_id].display_adjP_right);
	}

	token = strsep(&slider, "");
	if (token) {
		int full_screen_mode_int = 0;
		kstrtoint(token, 0, &full_screen_mode_int);
		cam_me_devinfo_data.full_screen_mode =
				(full_screen_mode_int == 1);
	}
out:
	return;
}

int get_active_camera_types(void) {
	int ret = 0;

	command_line_reader();
	if (cam_me_devinfo_data.me_devinfo_camera_data[0].type ||
			cam_me_devinfo_data.me_devinfo_camera_data[1].type)
		ret  = DIGITAL_CAMERA_INPUT;
	if (cam_me_devinfo_data.me_devinfo_camera_data[2].type ||
			cam_me_devinfo_data.me_devinfo_camera_data[3].type)
		ret |= ANALOG_CAMERA_INPUT;
	return ret;
}

int remap_ci_to_phy(enum cam_input input)
{
	if (input < CI_COUNT)
		return cam_me_devinfo_data.phy_input_map[input];
	return cam_me_devinfo_data.phy_input_map[CI_MAIN];
}

enum data_type get_camera_data_type(enum cam_input input)
{
	int phy_input = remap_ci_to_phy(input);
	return cam_me_devinfo_data.me_devinfo_camera_data[phy_input].dtype;
}

enum data_order get_camera_bit_order(enum cam_input input)
{
	int phy_input = remap_ci_to_phy(input);
	return cam_me_devinfo_data.me_devinfo_camera_data[phy_input].bitorder;
}

void cam_serdes_shutdown(struct cam_bchip_ctrl_t *b_ctrl)
{
	(void *)b_ctrl;
}

static long cam_sensor_serdes_subdev_ioctl(struct v4l2_subdev *sd,
	unsigned int cmd, void *arg)
{
	int rc = 0;
	struct cam_bchip_ctrl_t *b_ctrl =
		v4l2_get_subdevdata(sd);

	switch (cmd) {
	case VIDIOC_CAM_CONTROL:
		CAM_ERR(CAM_SENSOR, "serdes cam control ioctl cmd");
		rc = cam_sensor_serdes_driver_cmd(b_ctrl, arg);
		break;
	default:
		CAM_ERR(CAM_SENSOR, "Invalid ioctl cmd");
		rc = -EINVAL;
		break;
	}
	return rc;
}

int32_t cam_sensor_serdes_driver_cmd(struct cam_bchip_ctrl_t *b_ctrl,
        void *arg)
{
	int rc = 0;
	struct cam_control *cmd = (struct cam_control *)arg;

	if (!b_ctrl || !cmd) {
		CAM_ERR(CAM_SENSOR, "Invalid Args");
		return -EINVAL;
	}

	switch (cmd->op_code) {
	case AIS_SERDES_INIT_STATUS: {
		struct ais_serdes_cfg_status serdes_cfg_status;

		serdes_cfg_status.serdes_init_status = is_serdes_init_succeed;
		rc = copy_to_user((void __user *) cmd->handle,
				&serdes_cfg_status, sizeof(serdes_cfg_status));
		if (rc < 0) {
			CAM_ERR(CAM_SENSOR, "Failed Copying to user");
			rc = -EFAULT;
		}
		CAM_INFO(CAM_SENSOR, "RRR AIS_SERDES_INIT_STATUS %d",
				serdes_cfg_status.serdes_init_status);
		break;
	}
	case AIS_SERDES_CAMERA_TYPE: {
		rc = copy_to_user((void __user *) cmd->handle,
				&cam_me_devinfo_data,
				sizeof(cam_me_devinfo_data));
		if (rc < 0) {
			CAM_ERR(CAM_SENSOR, "Failed Copying to user");
			rc = -EFAULT;
		}
		CAM_INFO(CAM_SENSOR, "RRR AIS_SERDES_CAMERA_TYPE DONE");
		break;
	}
	}

	return rc;
}

static int cam_sensor_serdes_subdev_close(struct v4l2_subdev *sd,
	struct v4l2_subdev_fh *fh)
{

	struct cam_bchip_ctrl_t *b_ctrl =
		v4l2_get_subdevdata(sd);

	if (!b_ctrl) {
		CAM_ERR(CAM_SENSOR, "b_ctrl ptr is NULL");
		return -EINVAL;
	}

	mutex_lock(&(b_ctrl->cam_bchip_mutex));
	cam_serdes_shutdown(b_ctrl);
	mutex_unlock(&(b_ctrl->cam_bchip_mutex));

	return 0;
}

static struct v4l2_subdev_core_ops cam_sensor_serdes_subdev_core_ops = {
	.ioctl = cam_sensor_serdes_subdev_ioctl,
};

static struct v4l2_subdev_ops cam_sensor_serdes_subdev_ops = {
	.core = &cam_sensor_serdes_subdev_core_ops,
};

static const struct v4l2_subdev_internal_ops cam_sensor_serdes_internal_ops = {
	.close = cam_sensor_serdes_subdev_close,
};

static int cam_sensor_serdes_init_subdev(struct cam_bchip_ctrl_t *b_ctrl)
{
	int rc = 0;

	b_ctrl->v4l2_dev_str.internal_ops =
		&cam_sensor_serdes_internal_ops;
	b_ctrl->v4l2_dev_str.ops =
		&cam_sensor_serdes_subdev_ops;
	strlcpy(b_ctrl->device_name, CAMX_SENSOR_SERDES_DEV_NAME,
		sizeof(b_ctrl->device_name));
	b_ctrl->v4l2_dev_str.name =
		b_ctrl->device_name;
	b_ctrl->v4l2_dev_str.sd_flags =
		(V4L2_SUBDEV_FL_HAS_DEVNODE | V4L2_SUBDEV_FL_HAS_EVENTS);
	b_ctrl->v4l2_dev_str.ent_function =
		CAM_SERDES_DEVICE_TYPE;
	b_ctrl->v4l2_dev_str.token = b_ctrl;

	rc = cam_register_subdev(&(b_ctrl->v4l2_dev_str));
	if (rc)
		CAM_ERR(CAM_SENSOR, "Fail with cam_register_subdev rc: %d", rc);

	return rc;
}

static int sensor_probe(struct cam_sensor_ctrl_t *s_ctrl)
{
	int32_t rc = 0;
	struct ais_sensor_probe_cmd *probe_cmd = &ti936_sensor_probe_cmd;

	if (cam_type == ANALOG_CAMERA_INPUT)
		probe_cmd = &adv728x_sensor_probe_cmd;

	rc = cam_sensor_update_i2c_info(&probe_cmd->i2c_config, s_ctrl);
	if (rc < 0) {
		CAM_ERR(CAM_SENSOR, "Failed in Updating the i2c Info");
	}

	rc = ais_sensor_update_power_settings(probe_cmd,
			&s_ctrl->sensordata->power_info);
	if (rc < 0) {
		CAM_ERR(CAM_SENSOR, "Failed copy power settings");
	}

	/* Parse and fill vreg params for powerup settings */
	rc = msm_camera_fill_vreg_params(
			&s_ctrl->soc_info,
			s_ctrl->sensordata->power_info.power_setting,
			s_ctrl->sensordata->power_info.power_setting_size);
	if (rc < 0) {
		CAM_ERR(CAM_SENSOR,
				"Fail in filling vreg params for PUP rc %d",
				rc);
	}

	/* Parse and fill vreg params for powerdown settings*/
	rc = msm_camera_fill_vreg_params(
			&s_ctrl->soc_info,
			s_ctrl->sensordata->power_info.power_down_setting,
			s_ctrl->sensordata->power_info.power_down_setting_size);
	if (rc < 0) {
		CAM_ERR(CAM_SENSOR,
				"Fail in filling vreg params for PDOWN rc %d",
				rc);
	}

	CAM_WARN(CAM_SENSOR,
			"Probe Success,slot:%d,slave_addr:0x%x",
			s_ctrl->soc_info.index,
			s_ctrl->sensordata->slave_info.sensor_slave_addr);

	/*
	 * Set probe succeeded flag to 1 so that no other camera shall
	 * probed on this slot
	 */
	s_ctrl->is_probe_succeed = 1;
	s_ctrl->sensor_state = CAM_SENSOR_INIT;

	return rc;
}

static int sensor_powerup(struct cam_sensor_ctrl_t *s_ctrl)
{
	int32_t rc = 0;
	CAM_ERR(CAM_SENSOR, "sensor power up start");
	if ((s_ctrl->is_probe_succeed == 0) ||
			(s_ctrl->sensor_state != CAM_SENSOR_INIT)) {
		if (s_ctrl->sensor_state == CAM_SENSOR_ACQUIRE) {
			CAM_WARN(CAM_SENSOR,
				"State = acquire, skip powerup for %d",
				s_ctrl->soc_info.index);
			return rc;
		}

		CAM_WARN(CAM_SENSOR,
				"Not in right state to powerup %d (%d)",
				s_ctrl->soc_info.index,
				s_ctrl->sensor_state);
		rc = -EINVAL;
	}

	CAM_WARN(CAM_SENSOR, "powering up %d", s_ctrl->soc_info.index);
	rc = cam_sensor_power_up(s_ctrl);
	if (rc < 0) {
		CAM_ERR(CAM_SENSOR, "power up failed");
	}

	s_ctrl->sensor_state = CAM_SENSOR_ACQUIRE;
	CAM_INFO(CAM_SENSOR,
			"SENSOR_POWER_UP Success %d",
			s_ctrl->soc_info.index);
	return rc;
}

static int sensor_powerdown(struct cam_sensor_ctrl_t *s_ctrl)
{
	int32_t rc = 0;
	CAM_ERR(CAM_SENSOR, "sensor power down start");
	if (s_ctrl->sensor_state == CAM_SENSOR_START) {
		rc = -EINVAL;
		CAM_WARN(CAM_SENSOR,
				"Not in right state to release %d (%d)",
				s_ctrl->soc_info.index,
				s_ctrl->sensor_state);
	}

	CAM_WARN(CAM_SENSOR, "powering down %d",
			s_ctrl->soc_info.index);
	rc = cam_sensor_power_down(s_ctrl);
	if (rc < 0) {
		CAM_ERR(CAM_SENSOR, "power down failed");
	}

	s_ctrl->sensor_state = CAM_SENSOR_INIT;
	CAM_INFO(CAM_SENSOR,
			"SENSOR_POWER_DOWN Success %d",
			s_ctrl->soc_info.index);
	return rc;
}

static int i2c_write_array(struct cam_sensor_ctrl_t *s_ctrl, struct ais_sensor_cmd_i2c_wr_array *i2c_write)
{
	int32_t rc = 0;
	int i = 0;
	struct cam_sensor_i2c_reg_setting write_setting;
	struct cam_sensor_i2c_reg_array *reg_setting;
	struct cam_sensor_i2c_slave_info slave_info;

	if (s_ctrl->sensor_state != CAM_SENSOR_ACQUIRE) {
		CAM_WARN(CAM_SENSOR,
				"%d Not in right state to aquire %d",
				s_ctrl->soc_info.index,
				s_ctrl->sensor_state);
		rc = -EINVAL;
		goto exit;
	}

	if (!i2c_write->count ||
			i2c_write->count > CCI_I2C_MAX_WRITE) {
		CAM_ERR(CAM_SENSOR, "invalid i2c array size");
		rc = -EINVAL;
		goto exit;
	}

	reg_setting = kcalloc(i2c_write->count,
			(sizeof(struct cam_sensor_i2c_reg_array)),
			GFP_KERNEL);
	if (!reg_setting) {
		rc = -ENOMEM;
		goto exit;
	}

	write_setting.reg_setting = reg_setting;
	write_setting.size = i2c_write->count;
	write_setting.delay = 0;
	write_setting.addr_type = i2c_write->addr_type;
	write_setting.data_type = i2c_write->data_type;

	for (i = 0; i < i2c_write->count; i++) {
		reg_setting[i].reg_addr = i2c_write->wr_array[i].reg_addr;
		reg_setting[i].reg_data = i2c_write->wr_array[i].reg_data;
		reg_setting[i].delay = i2c_write->wr_array[i].delay;
	}

	slave_info.slave_addr = i2c_write->i2c_config.slave_addr;
	slave_info.i2c_freq_mode = i2c_write->i2c_config.i2c_freq_mode;
	rc = cam_sensor_update_i2c_slave_info(&(s_ctrl->io_master_info),
			&slave_info);
	if (rc < 0) {
		CAM_ERR(CAM_SENSOR, "Failed to update slave info");
		goto exit_to_free;
	}

	CAM_DBG(CAM_SENSOR,
			"Write 0x%x, %d regs [%d, %d]",
			i2c_write->i2c_config.slave_addr,
			i2c_write->count,
			i2c_write->addr_type, i2c_write->data_type);

	rc = camera_io_dev_write(&(s_ctrl->io_master_info),
			&write_setting);
	if (rc < 0)
		CAM_ERR(CAM_SENSOR, "Failed to write array to 0x%x %d",
				slave_info.slave_addr,
				write_setting.size);

exit_to_free:
	(void)cam_sensor_restore_slave_info(s_ctrl);

	kfree(reg_setting);
exit:
	return rc;
}

static int errata_settings(struct cam_sensor_ctrl_t *s_ctrl)
{
	int rc;
	int data;
	struct ais_sensor_cmd_i2c_wr_array i2c_write[1];
	struct ais_sensor_i2c_wr_payload dummy_reg[3];
	struct cam_sensor_i2c_slave_info slave_info;

	i2c_write[0].i2c_config.slave_addr = TI936_0_SLAVEADDR;
	i2c_write[0].i2c_config.i2c_freq_mode = I2C_CUSTOM_MODE;
	i2c_write[0].i2c_config.cmd_type = 0;
	i2c_write[0].addr_type = CAMERA_SENSOR_I2C_TYPE_BYTE;
	i2c_write[0].data_type = CAMERA_SENSOR_I2C_TYPE_BYTE;
	i2c_write[0].reserved = 0;

	dummy_reg[0].reg_addr = 0x0C;
	dummy_reg[0].reg_data = TI936_RX_PORT_CTL;
	dummy_reg[0].delay = 0;

	i2c_write[0].wr_array = dummy_reg;
	i2c_write[0].count = 1;

	rc = i2c_write_array(s_ctrl, &i2c_write[0]);
	if (rc < 0)
		CAM_ERR(CAM_SENSOR, "SERDES: Failed to set RX_PORT_CTL");

	slave_info.i2c_freq_mode = I2C_CUSTOM_MODE;
	slave_info.slave_addr = TI936_0_SLAVEADDR;
	rc = cam_sensor_update_i2c_slave_info(&(s_ctrl->io_master_info),
			&slave_info);

	data = 0;
	rc = camera_io_dev_read(&(s_ctrl->io_master_info), 0x04, &data,
						CAMERA_SENSOR_I2C_TYPE_BYTE,
						CAMERA_SENSOR_I2C_TYPE_BYTE);
	if (rc < 0) {
		CAM_ERR(CAM_SENSOR, "SERDES: Failed to read device sts");
	} else if (!(data & 0x04)) {
		CAM_INFO(CAM_SENSOR,
			"SERDES: skip errata due to detect unlock status");
		goto skip;
	}

	dummy_reg[0].reg_addr = 0x4C;
	dummy_reg[0].reg_data = TI936_PORT_SEL;
	dummy_reg[0].delay = 0;

	dummy_reg[1].reg_addr = 0x5C;
	dummy_reg[1].reg_data = TI936_0_SERIALIZER_ALIAS_RX0;
	dummy_reg[1].delay = 0;

	dummy_reg[2].reg_addr = 0x58;
	dummy_reg[2].reg_data = 0x58;
	dummy_reg[2].delay = 0;

	i2c_write[0].wr_array = dummy_reg;
	i2c_write[0].count = 3;

	rc = i2c_write_array(s_ctrl, &i2c_write[0]);
	if (rc < 0)
		CAM_ERR(CAM_SENSOR, "SERDES: Failed to set rxport 1");

	slave_info.slave_addr = TI936_0_SERIALIZER_ALIAS_RX0;
	rc = cam_sensor_update_i2c_slave_info(&(s_ctrl->io_master_info),
			&slave_info);

	i2c_write[0].i2c_config.slave_addr = TI936_0_SERIALIZER_ALIAS_RX0;
	i2c_write[0].wr_array = ti936_gpio_errata_regs;
	i2c_write[0].count = 1;

	rc = i2c_write_array(s_ctrl, &i2c_write[0]);
	if (rc < 0)
		CAM_ERR(CAM_SENSOR, "SERDES: Failed to set gpio_errata");
	else
		CAM_INFO(CAM_SENSOR, "SERDES: gpio errata done");

skip:
	return rc;
}

static int init_sequence(struct cam_sensor_ctrl_t *s_ctrl)
{
	int32_t rc = 0;
	int32_t i = 0;
	struct ais_sensor_cmd_i2c_wr_array *i2c_write =
				ti936_i2c_write_sequence;
	int arr_size = ARRAY_SIZE(ti936_i2c_write_sequence);

	rc = get_camera_data_type(CI_MAIN);
	SENSOR_SET_BCC_SPEED(rc);

	rc = get_camera_bit_order(CI_MAIN);
	SENSOR_SET_DATA_ORDER(rc);

	if (ANALOG_CAMERA_INPUT == cam_type) {
		i2c_write = adv728x_i2c_write_sequence;
		arr_size = ARRAY_SIZE(adv728x_i2c_write_sequence);
	}

	for (i = 0; i < arr_size; i++) {
		rc = i2c_write_array(s_ctrl, &i2c_write[i]);
		if (rc < 0) {
			CAM_ERR(CAM_SENSOR, "init sequence %d", i);
			goto error;
		}
	}

error:
	return rc;
}

static int cam_sensor_serdes_init(void *data)
{
	int32_t rc = 0;
	char boot_marker[40];
	struct cam_bchip_ctrl_t *b_ctrl = (struct cam_bchip_ctrl_t *)data;

	snprintf(boot_marker, sizeof(boot_marker), "M - DRIVER BC%d init",
		b_ctrl->s_ctrl->soc_info.index);
	place_marker(boot_marker);
	rc = sensor_probe(b_ctrl->s_ctrl);
	if (rc) {
		CAM_ERR(CAM_SENSOR, "Bridgechip%d Probe Failed",
			b_ctrl->s_ctrl->soc_info.index);
		goto error;
	}

	rc = sensor_powerup(b_ctrl->s_ctrl);
	if (rc) {
		CAM_ERR(CAM_SENSOR, "Bridgechip%d Powerup Failed",
			b_ctrl->s_ctrl->soc_info.index);
		goto error;
	}

	rc = camera_io_init(&(b_ctrl->s_ctrl->io_master_info));
	if (rc) {
		CAM_ERR(CAM_SENSOR, "SerDes: io_init failed: rc: %d", rc);
		goto error;
	}

	rc = get_camera_data_type(CI_MAIN);
	if (rc == DT_DVPA)
		errata_settings(b_ctrl->s_ctrl);

	rc = init_sequence(b_ctrl->s_ctrl);
	if (rc < 0) {
		CAM_ERR(CAM_SENSOR, "SerDes: init_sequence failed: rc: %d", rc);
		goto power_off;
	}

	snprintf(boot_marker, sizeof(boot_marker), "M - DRIVER BC%d init Ready",
		b_ctrl->s_ctrl->soc_info.index);
	place_marker(boot_marker);

	is_serdes_init_succeed = 1;
error:
	return rc;

power_off:
	b_ctrl->is_probe_succeed = 0;

	rc = camera_io_release(&(b_ctrl->s_ctrl->io_master_info));
	if (rc) {
		CAM_ERR(CAM_SENSOR, "SerDes: io_release failed: rc: %d", rc);
		return rc;
	}

	rc = sensor_powerdown(b_ctrl->s_ctrl);
	if (rc) {
		CAM_ERR(CAM_SENSOR, "Bridgechip%d Powerdown Failed",
			b_ctrl->s_ctrl->soc_info.index);
	}

	return rc;
}

static const struct of_device_id cam_sensor_serdes_dt_match[] = {
	{.compatible = "qcom,cam-serdes"},
	{}
};

static int32_t cam_sensor_serdes_platform_probe(struct platform_device *pdev)
{
	static int count = 0;
	int index = 0;
	int rc = 0;
	struct cam_bchip_ctrl_t *b_ctrl;

	if (count > MAX_PROBE_DEFER_TRIES) {
		CAM_ERR(CAM_SENSOR,
			"SERDES probe failed can't get subdevdata %d", count);
		return -ENODEV;
	}

	cam_type = get_active_camera_types();
	index = GET_SENSOR_INDEX(cam_type);

	b_ctrl = devm_kzalloc(&pdev->dev, sizeof(struct cam_bchip_ctrl_t),
			GFP_KERNEL);
	if (!b_ctrl)
		return -ENOMEM;

	b_ctrl->s_ctrl = cam_sensor_get_subdevdata(index);
	if (!b_ctrl->s_ctrl) {
		count++;
		devm_kfree(&pdev->dev, b_ctrl);
		return -EPROBE_DEFER;
	}

	is_serdes_init_succeed = 0;
	b_ctrl->of_node = pdev->dev.of_node;
	b_ctrl->is_probe_succeed = 0;
	b_ctrl->pdev = pdev;

	rc = cam_sensor_serdes_init_subdev(b_ctrl);
	if (rc)
		goto err;

	b_ctrl->bchip_init_task = kthread_create(cam_sensor_serdes_init,
			b_ctrl, "bridgechip%d_init", index);
	if (!IS_ERR(b_ctrl->bchip_init_task)) {
		wake_up_process(b_ctrl->bchip_init_task);
		CAM_ERR(CAM_SENSOR, "starting Bridgechip%d thread", index);
	} else {
		CAM_ERR(CAM_SENSOR, "Couldn't start bridgechip%d thread",
				index);
	}

	platform_set_drvdata(pdev, b_ctrl);

err:
	return rc;
}

static int cam_sensor_serdes_platform_remove(struct platform_device *pdev)
{
	struct cam_bchip_ctrl_t *b_ctrl = platform_get_drvdata(pdev);
	if (!b_ctrl) {
		CAM_ERR(CAM_SENSOR, "sensor device is NULL");
		return 0;
	}

	kthread_stop(b_ctrl->bchip_init_task);

        CAM_INFO(CAM_SENSOR, "platform remove invoked");
        mutex_lock(&(b_ctrl->cam_bchip_mutex));
        cam_serdes_shutdown(b_ctrl);
        mutex_unlock(&(b_ctrl->cam_bchip_mutex));
        cam_unregister_subdev(&(b_ctrl->v4l2_dev_str));

	v4l2_set_subdevdata(&b_ctrl->v4l2_dev_str.sd, NULL);
	platform_set_drvdata(pdev, NULL);
	devm_kfree(&pdev->dev, b_ctrl);

	return 0;
}

MODULE_DEVICE_TABLE(of, cam_sensor_serdes_dt_match);

static struct platform_driver cam_sensor_serdes_platform_driver = {
	.probe = cam_sensor_serdes_platform_probe,
	.driver = {
		.name = "cam-serdes",
		.of_match_table = cam_sensor_serdes_dt_match,
		.suppress_bind_attrs = true,
	},
	.remove = cam_sensor_serdes_platform_remove,
};

static int __init cam_sensor_serdes_driver_init(void)
{
	int32_t rc = 0;

	rc = platform_driver_register(&cam_sensor_serdes_platform_driver);
	if (rc < 0) {
		CAM_ERR(CAM_SENSOR, "platform_driver_register Failed: rc = %d",
			rc);
		return rc;
	}

	return rc;
}

static void __exit cam_sensor_serdes_driver_exit(void)
{
	platform_driver_unregister(&cam_sensor_serdes_platform_driver);
}

early_module_init(cam_sensor_serdes_driver_init, EARLY_SUBSYS_3, EARLY_INIT_LEVEL2);
module_exit(cam_sensor_serdes_driver_exit);
MODULE_DESCRIPTION("Camera Sensor SerDes Driver");
MODULE_LICENSE("GPL v2");
