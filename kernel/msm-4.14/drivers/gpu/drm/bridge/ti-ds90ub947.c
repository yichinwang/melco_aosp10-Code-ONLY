// SPDX-License-Identifier: GPL-2.0
/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

/* Uncomment the line below to enable debug mode */
/*#define DEBUG*/

#include <linux/bitfield.h>
#include <linux/delay.h>
#include <linux/gpio/consumer.h>
#include <linux/i2c.h>
#include <linux/interrupt.h>
#include <linux/module.h>
#include <linux/regmap.h>

#include <drm/drm_bridge.h>
#include <drm/drm_crtc_helper.h>

#include <dt-bindings/drm/bridge/ti-ds90ub947.h>
#include "ti-ds90ub947.h"

#define DS90UB947_REG_ATTR_RO(_reg, _show)				\
	struct device_attribute dev_attr_##_reg = {			\
		.attr = {						\
			.name = __stringify(_reg),			\
			.mode = S_IRUGO,				\
		},							\
		.show	= _show						\
	}

#define DS90UB947_NOT_CONFIGURED	(U32_MAX)

#define DS90UB947_PD_DELAY_MIN_US	3000
#define DS90UB947_PD_DELAY_MAX_US	4000

#define DS90UB947_SM_POLL_DELAY_MS	100
#define DS90UB947_CFG_POLL_DELAY_MS	1000

enum ds90ub947_mode_prop {
	DS90UB947_MODE_PROP_HDISPLAY,
	DS90UB947_MODE_PROP_VDISPLAY,
	DS90UB947_MODE_PROP_SIZE
};

struct ds90ub947_mode {
	const char *name;

	int hdisplay;
	int vdisplay;

	u32 fpd3_link_mode;
};

struct ds90ub947 {
	struct device *dev;
	struct regmap *regmap;
	struct gpio_desc *powerdown_gpio;

	struct mutex lock; /* Serialize device operations */

	struct drm_bridge bridge;
	struct drm_bridge *panel_bridge;

	struct drm_display_mode *display_mode;
	struct ds90ub947_mode *bridge_mode;

	u32 oldi_mapsel;
	u32 remote_i2c_slave_addr;

	struct ds90ub947_mode *mode_data;
	size_t mode_data_sz;

	u32 sm_poll_retries;
	struct delayed_work power_up_work;

	struct delayed_work cfg_poll_work;
};

static const struct regmap_range ds90ub947_bridge_ranges[] = {
	{ .range_min = 0x00, .range_max = 0x01, },
	{ .range_min = 0x03, .range_max = 0x08, },
	{ .range_min = 0x0a, .range_max = 0x20, },
	{ .range_min = 0x23, .range_max = 0x24, },
	{ .range_min = 0x26, .range_max = 0x26, },
	{ .range_min = 0x40, .range_max = 0x42, },
	{ .range_min = 0x48, .range_max = 0x49, },
	{ .range_min = 0x4b, .range_max = 0x4b, },
	{ .range_min = 0x4f, .range_max = 0x4f, },
	{ .range_min = 0x50, .range_max = 0x50, },
	{ .range_min = 0x54, .range_max = 0x55, },
	{ .range_min = 0x57, .range_max = 0x57, },
	{ .range_min = 0x5a, .range_max = 0x62, },
	{ .range_min = 0x64, .range_max = 0x67, },
	{ .range_min = 0x70, .range_max = 0x7d, },
	{ .range_min = 0xc2, .range_max = 0xc2, },
	{ .range_min = 0xc6, .range_max = 0xc8, },
	{ .range_min = 0xf0, .range_max = 0xf5, },
};

static const struct regmap_access_table ds90ub947_bridge_table = {
	.yes_ranges = ds90ub947_bridge_ranges,
	.n_yes_ranges = ARRAY_SIZE(ds90ub947_bridge_ranges),
};

static const struct regmap_config ds90ub947_bridge_regmap_config = {
	.reg_bits = 8,
	.val_bits = 8,
	.wr_table = &ds90ub947_bridge_table,
	.rd_table = &ds90ub947_bridge_table,
	.volatile_table = &ds90ub947_bridge_table,
	.cache_type = REGCACHE_NONE,
	.max_register = 0xf5,
};

static inline struct ds90ub947 *bridge_to_ds90ub947(struct drm_bridge *b)
{
	return container_of(b, struct ds90ub947, bridge);
}

static inline const char *ds90ub947_fpd3_link_mode_to_str(u32 fpd3_link_mode)
{
	if (fpd3_link_mode == DS90UB947_AUTODETECT)
		return "autodetect";
	else if (fpd3_link_mode == DS90UB947_FORCE_SINGLE)
		return "forced to single";
	else if (fpd3_link_mode == DS90UB947_FORCE_DUAL)
		return "forced to dual";

	return "invalid";
}

static inline const char *ds90ub947_oldi_mapsel_to_str(u32 oldi_mapsel)
{
	if (oldi_mapsel == DS90UB947_STRAP)
		return "strap";
	else if (oldi_mapsel == DS90UB947_SPWG)
		return "SPWG";
	else if (oldi_mapsel == DS90UB947_OPENLDI)
		return "OpenLDI";

	return "invalid";
}

static int ds90ub947_bridge_read_id(struct ds90ub947 *pdata)
{
	u8 id[TX_ID_COUNT] = {TX_ID0, TX_ID1, TX_ID2, TX_ID3, TX_ID4, TX_ID5};
	u8 val[TX_ID_COUNT];
	int i, ret;

	ret = regmap_bulk_read(pdata->regmap, DS90UB947_TX_ID0, val,
			       TX_ID_COUNT);
	if (ret)
		return ret;

	dev_dbg(pdata->dev, "bridge chip ID registers (hex): %*ph\n",
		TX_ID_COUNT, val);

	for (i = 0; i < TX_ID_COUNT; i++)
		if (id[i] != val[i])
			break;

	if (i == TX_ID_COUNT) {
		DRM_DEV_INFO(pdata->dev, "ds90ub947 bridge detected\n");
	} else {
		DRM_DEV_ERROR(pdata->dev,
			      "unsupported bridge chip ID (hex): %*ph\n",
			      TX_ID_COUNT, val);
		return -EINVAL;
	}

	return 0;
}

static int ds90ub947_setup_bridge(struct ds90ub947 *pdata)
{
	int ret;
	int oldi_mapsel;

	if (pdata->oldi_mapsel != DS90UB947_STRAP) {

		if (pdata->oldi_mapsel == DS90UB947_SPWG) {
			oldi_mapsel = 0x00;
		} else if (pdata->oldi_mapsel == DS90UB947_OPENLDI) {
			oldi_mapsel = 0x01;
		} else {
			DRM_DEV_ERROR(pdata->dev,
				      "invalid oLDI bit map configuration %d\n",
				      pdata->oldi_mapsel);
			return -EINVAL;
		}

		ret = regmap_write_bits(pdata->regmap, DS90UB947_BRIDGE_CTL,
					OLDI_MAPSEL,
					FIELD_PREP(OLDI_MAPSEL, oldi_mapsel));
		if (ret)
			return ret;
	}

	return 0;
}

static int ds90ub947_setup_back_channel(struct ds90ub947 *pdata)
{
	int ret;

	ret = regmap_write_bits(pdata->regmap, DS90UB947_GEN_CFG,
				PCLK_AUTO | I2C_PASSTHROUGH | FILTER_ENABLE |
				I2C_REMOTE_WRITE_AUTO_ACK |
				BC_CRC_CHECKER_ENABLE,
				FIELD_PREP(PCLK_AUTO, 0x01) |
				FIELD_PREP(I2C_PASSTHROUGH, 0x01) |
				FIELD_PREP(FILTER_ENABLE, 0x01) |
				FIELD_PREP(I2C_REMOTE_WRITE_AUTO_ACK, 0x00) |
				FIELD_PREP(BC_CRC_CHECKER_ENABLE, 0x01));
	if (ret)
		return ret;

	ret = regmap_write(pdata->regmap, DS90UB947_SLAVE_ID0,
			   pdata->remote_i2c_slave_addr << 1);
	if (ret)
		return ret;

	ret = regmap_write(pdata->regmap, DS90UB947_SLAVE_ALIAS0,
			   pdata->remote_i2c_slave_addr << 1);
	if (ret)
		return ret;

	ret = regmap_write_bits(pdata->regmap, DS90UB947_TX_PORT_SEL,
				PORT0_SEL | PORT1_SEL | PORT1_I2C_EN,
				FIELD_PREP(PORT0_SEL, 0x01) |
				FIELD_PREP(PORT1_SEL, 0x00) |
				FIELD_PREP(PORT1_I2C_EN, 0x00));
	if (ret)
		return ret;

	ret = regmap_write_bits(pdata->regmap, DS90UB947_GPIO0_CFG,
				GPIO0_MODE | GPIO0_OUTPUT_VALUE,
				FIELD_PREP(GPIO0_MODE, GPIO_MODE_REMOTE_DEF) |
				FIELD_PREP(GPIO0_OUTPUT_VALUE, 0x01));
	if (ret)
		return ret;

	return 0;
}

static int ds90ub947_setup_link_mode(struct ds90ub947 *pdata)
{
	u32 fpd3_link_mode;
	unsigned int force_link, force_dual, disable_dual;
	int ret;

	ret = regmap_write_bits(pdata->regmap, DS90UB947_TX_PORT_SEL,
				PORT0_SEL | PORT1_SEL | PORT1_I2C_EN,
				FIELD_PREP(PORT0_SEL, 0x00) |
				FIELD_PREP(PORT1_SEL, 0x01) |
				FIELD_PREP(PORT1_I2C_EN, 0x00));
	if (ret)
		return ret;

	ret = regmap_write_bits(pdata->regmap, DS90UB947_DES_CAP,
				DES_CAP_FC_GPIO | VID_24B_HD_AUD |
				DUAL_CHANNEL | DUAL_LINK_CAPABLE |
				SEND_EQ | SEND_FREQ | FREEZE_DES_CAP,
				FIELD_PREP(DES_CAP_FC_GPIO, 0x01) |
				FIELD_PREP(VID_24B_HD_AUD, 0x01) |
				FIELD_PREP(DUAL_CHANNEL, 0x01) |
				FIELD_PREP(DUAL_LINK_CAPABLE, 0x01) |
				FIELD_PREP(SEND_EQ, 0x00) |
				FIELD_PREP(SEND_FREQ, 0x00) |
				FIELD_PREP(FREEZE_DES_CAP, 0x01));
	if (ret)
		return ret;

	ret = regmap_write_bits(pdata->regmap, DS90UB947_TX_PORT_SEL,
				PORT0_SEL | PORT1_SEL | PORT1_I2C_EN,
				FIELD_PREP(PORT0_SEL, 0x01) |
				FIELD_PREP(PORT1_SEL, 0x00) |
				FIELD_PREP(PORT1_I2C_EN, 0x00));
	if (ret)
		return ret;

	fpd3_link_mode = pdata->bridge_mode->fpd3_link_mode;
	if (fpd3_link_mode == DS90UB947_AUTODETECT) {
		force_link = 0x00;
		force_dual = 0x00;
		disable_dual = 0x00;
	} else if (fpd3_link_mode == DS90UB947_FORCE_SINGLE) {
		force_link = 0x01;
		force_dual = 0x00;
		disable_dual = 0x01;
	} else if (fpd3_link_mode == DS90UB947_FORCE_DUAL) {
		force_link = 0x01;
		force_dual = 0x01;
		disable_dual = 0x00;
	} else {
		DRM_DEV_ERROR(pdata->dev, "invalid fpd3 link mode 0x%02x\n",
			      fpd3_link_mode);
		return -EINVAL;
	}

	ret = regmap_write_bits(pdata->regmap, DS90UB947_DUAL_CTL1,
				FORCE_LINK | FORCE_DUAL | DISABLE_DUAL,
				FIELD_PREP(FORCE_LINK, force_link) |
				FIELD_PREP(FORCE_DUAL, force_dual) |
				FIELD_PREP(DISABLE_DUAL, disable_dual));
	if (ret)
		return ret;

	DRM_DEV_INFO(pdata->dev, "link mode is %s\n",
		     ds90ub947_fpd3_link_mode_to_str(fpd3_link_mode));

	return 0;
}

static int ds90ub947_setup_misc(struct ds90ub947 *pdata)
{
	int ret;

	ret = regmap_write_bits(pdata->regmap, DS90UB947_DUAL_CTL1,
				RST_PLL_FREQ,
				FIELD_PREP(RST_PLL_FREQ, 0x00));
	if (ret)
		return ret;

	ret = regmap_write_bits(pdata->regmap, DS90UB947_BCC_WDOG_CTL,
				TIMER_CONTROL | TIMER_VALUE,
				FIELD_PREP(TIMER_CONTROL,
					   BCC_WDOG_TIMER_ENABLE) |
				FIELD_PREP(TIMER_VALUE, 0x01));
	if (ret)
		return ret;

	return 0;
}

static int ds90ub947_reset_oldi_pll(struct ds90ub947 *pdata)
{
	int ret;

	ret = regmap_write_bits(pdata->regmap, DS90UB947_ANA_IA_CNTL,
				ANA_IA_READ | ANA_AUTO_INC | ANA_IA_SEL,
				FIELD_PREP(ANA_IA_READ, 0x00) |
				FIELD_PREP(ANA_AUTO_INC, 0x00) |
				FIELD_PREP(ANA_IA_SEL, ANA_IA_SEL_OLDI));

	/* Force PLL controller in PPM reset state */
	ret = regmap_write(pdata->regmap, DS90UB947_ANA_IA_ADDR, 0x49);
	if (ret)
		return ret;

	ret = regmap_write(pdata->regmap, DS90UB947_ANA_IA_DATA, 0x16);
	if (ret)
		return ret;

	/* Force PLL LOCK Low */
	ret = regmap_write(pdata->regmap, DS90UB947_ANA_IA_ADDR, 0x47);
	if (ret)
		return ret;

	/* Reset PLL divider */
	ret = regmap_write(pdata->regmap, DS90UB947_ANA_IA_DATA, 0x20);
	if (ret)
		return ret;

	ret = regmap_write(pdata->regmap, DS90UB947_ANA_IA_DATA, 0xa0);
	if (ret)
		return ret;

	ret = regmap_write(pdata->regmap, DS90UB947_ANA_IA_DATA, 0x20);
	if (ret)
		return ret;

	/* Release PLL LOCK control */
	ret = regmap_write(pdata->regmap, DS90UB947_ANA_IA_DATA, 0x00);
	if (ret)
		return ret;

	/* Release PLL state control */
	ret = regmap_write(pdata->regmap, DS90UB947_ANA_IA_ADDR, 0x49);
	if (ret)
		return ret;

	ret = regmap_write(pdata->regmap, DS90UB947_ANA_IA_DATA, 0x00);
	if (ret)
		return ret;

	return ret;
}

static int ds90ub947_sm_enable_read(struct ds90ub947 *pdata)
{
	int ret;

	pdata->sm_poll_retries = 0;

	ret = regmap_write(pdata->regmap, 0x23, 0x80);
	if (ret)
		return ret;

	ret = regmap_write(pdata->regmap, 0x24, 0x80);
	if (ret)
		return ret;

	return ret;
}

static int ds90ub947_sm_disable_read(struct ds90ub947 *pdata)
{
	int ret;

	ret = regmap_write(pdata->regmap, 0x24, 0x00);
	if (ret)
		return ret;

	ret = regmap_write(pdata->regmap, 0x23, 0x00);
	if (ret)
		return ret;

	return ret;
}

static bool ds90ub947_sm_is_normal(struct ds90ub947 *pdata)
{
	unsigned int sm_state;
	int ret;

	ret = regmap_read(pdata->regmap, 0x24, &sm_state);
	if (ret)
		return false;

	return (sm_state & 0x1f) == 0x1b;
}

static int ds90ub947_enable(struct ds90ub947 *pdata)
{
	int ret;

	if (!pdata->display_mode) {
		DRM_DEV_ERROR(pdata->dev, "mode has not been set\n");
		return -EINVAL;
	}

	pinctrl_pm_select_default_state(pdata->dev);

	gpiod_set_value(pdata->powerdown_gpio, 0);
	usleep_range(DS90UB947_PD_DELAY_MIN_US, DS90UB947_PD_DELAY_MAX_US);

	ret = ds90ub947_bridge_read_id(pdata);
	if (ret) {
		DRM_DEV_ERROR(pdata->dev,
			      "failed to detect supported bridge device, %d\n",
			      ret);
		return ret;
	}

	ret = ds90ub947_setup_back_channel(pdata);
	if (ret) {
		DRM_DEV_ERROR(pdata->dev, "failed to setup back channel, %d\n",
			      ret);
		return ret;
	}

	ret = ds90ub947_setup_link_mode(pdata);
	if (ret) {
		DRM_DEV_ERROR(pdata->dev, "failed to setup link mode, %d\n",
			      ret);
		return ret;
	}

	ret = ds90ub947_setup_misc(pdata);
	if (ret) {
		DRM_DEV_ERROR(pdata->dev,
			      "failed to setup TI recommended registers, %d\n",
			      ret);
		return ret;
	}

	ret = ds90ub947_setup_bridge(pdata);
	if (ret) {
		DRM_DEV_ERROR(pdata->dev, "failed to setup bridge, %d\n", ret);
		return ret;
	}

	ret = ds90ub947_sm_enable_read(pdata);
	if (ret) {
		DRM_DEV_ERROR(pdata->dev,
			      "failed to enable internal SM read, %d\n", ret);
		return ret;
	}

	schedule_delayed_work(&pdata->power_up_work, 0);

	return 0;
}

static int ds90ub947_disable(struct ds90ub947 *pdata)
{
	gpiod_set_value(pdata->powerdown_gpio, 1);
	usleep_range(DS90UB947_PD_DELAY_MIN_US, DS90UB947_PD_DELAY_MAX_US);

	pinctrl_pm_select_sleep_state(pdata->dev);

	return 0;
}

static void ds90ub947_power_up_work(struct work_struct *work)
{
	struct ds90ub947 *pdata =
		container_of(work, struct ds90ub947, power_up_work.work);
	int ret;

	mutex_lock(&pdata->lock);

	if (ds90ub947_sm_is_normal(pdata)) {
		ret = ds90ub947_sm_disable_read(pdata);
		if (ret) {
			DRM_DEV_ERROR(pdata->dev,
				      "failed to disable internal SM read, %d\n",
				      ret);
			goto out_mutex_unlock;
		}

		DRM_DEV_INFO(pdata->dev,
			     "PU SM entered normal state (%d retries)\n",
			      pdata->sm_poll_retries);

		ret = ds90ub947_reset_oldi_pll(pdata);
		if (ret) {
			DRM_DEV_ERROR(pdata->dev,
				      "failed to reset HDMI PLL, %d\n", ret);
			goto out_mutex_unlock;
		}

		schedule_delayed_work(&pdata->cfg_poll_work,
				msecs_to_jiffies(DS90UB947_CFG_POLL_DELAY_MS));

	} else {
		if (!pdata->sm_poll_retries)
			DRM_DEV_INFO(pdata->dev,
				     "polling for PU SM normal state\n");

		pdata->sm_poll_retries++;

		schedule_delayed_work(&pdata->power_up_work,
				msecs_to_jiffies(DS90UB947_SM_POLL_DELAY_MS));
	}

out_mutex_unlock:
	mutex_unlock(&pdata->lock);
}

static void ds90ub947_cfg_poll_work(struct work_struct *work)
{
	struct ds90ub947 *pdata =
		container_of(work, struct ds90ub947, cfg_poll_work.work);
	int gen_cfg = 0;
	int ret;

	mutex_lock(&pdata->lock);

	ret = regmap_read(pdata->regmap, DS90UB947_GEN_CFG, &gen_cfg);
	if (ret) {
		DRM_DEV_ERROR(pdata->dev, "failed to read GEN_CFG, %d\n", ret);
		goto out_mutex_unlock;
	}

	if (gen_cfg & I2C_PASSTHROUGH)
		goto out_schedule_delayed_work;

	DRM_DEV_ERROR(pdata->dev,
		      "configuration error is detected - recovering\n");

	ret = ds90ub947_disable(pdata);
	if (ret) {
		DRM_DEV_ERROR(pdata->dev, "failed to disable bridge, %d\n",
			      ret);
		/* Do not fail recovery if disable attempt has been failed */
	}

	ret = ds90ub947_enable(pdata);
	if (ret) {
		DRM_DEV_ERROR(pdata->dev, "failed to enable bridge, %d\n",
			      ret);
		goto out_mutex_unlock;
	}

	DRM_DEV_INFO(pdata->dev,
		     "configuration error has been successfully recovered\n");

out_schedule_delayed_work:
	schedule_delayed_work(&pdata->cfg_poll_work,
			      msecs_to_jiffies(DS90UB947_CFG_POLL_DELAY_MS));

out_mutex_unlock:
	mutex_unlock(&pdata->lock);
}

static int ds90ub947_bridge_attach(struct drm_bridge *bridge)
{
	struct ds90ub947 *pdata = bridge_to_ds90ub947(bridge);
	int ret = 0;

	mutex_lock(&pdata->lock);

	if (!bridge->encoder) {
		DRM_DEV_ERROR(pdata->dev, "parent encoder object not found");
		ret = -ENODEV;
	}

	mutex_unlock(&pdata->lock);

	return ret;
}

static void ds90ub947_bridge_enable(struct drm_bridge *bridge)
{
	struct ds90ub947 *pdata = bridge_to_ds90ub947(bridge);
	int ret;

	mutex_lock(&pdata->lock);

	DRM_DEV_INFO(pdata->dev, "pre enable bridge %s\n",
		     pdata->display_mode->name);

	ret = ds90ub947_enable(pdata);
	if (ret) {
		DRM_DEV_ERROR(pdata->dev, "failed to enable bridge, %d\n",
			      ret);
		goto out_mutex_unlock;
	}

out_mutex_unlock:
	mutex_unlock(&pdata->lock);
}

static enum drm_mode_status
ds90ub947_bridge_mode_valid(struct drm_bridge *bridge,
			    const struct drm_display_mode *mode)
{
	return MODE_OK;
}

static void ds90ub947_bridge_disable(struct drm_bridge *bridge)
{
	struct ds90ub947 *pdata = bridge_to_ds90ub947(bridge);
	bool was_pending;
	int ret;

	DRM_DEV_INFO(pdata->dev, "disable bridge %s\n",
		     pdata->display_mode->name);

	cancel_delayed_work_sync(&pdata->cfg_poll_work);

	was_pending = cancel_delayed_work_sync(&pdata->power_up_work);

	mutex_lock(&pdata->lock);

	if (was_pending) {
		ret = ds90ub947_sm_disable_read(pdata);
		if (ret) {
			DRM_DEV_ERROR(pdata->dev,
				      "failed to disable internal SM read, %d\n",
			ret);
		}
	}

	ret = ds90ub947_disable(pdata);
	if (ret)
		DRM_DEV_ERROR(pdata->dev, "failed to disable bridge, %d\n",
			      ret);

	mutex_unlock(&pdata->lock);
}

static void ds90ub947_bridge_mode_set(struct drm_bridge *bridge,
				      struct drm_display_mode *mode,
				      struct drm_display_mode *adjusted_mode)
{
	struct ds90ub947 *pdata = bridge_to_ds90ub947(bridge);
	struct ds90ub947_mode *bridge_mode = pdata->mode_data;
	int i;

	mutex_lock(&pdata->lock);

	if (pdata->mode_data_sz > 1) {
		for (i = 1; i < pdata->mode_data_sz; i++) {
			if (pdata->mode_data[i].hdisplay == mode->hdisplay &&
			    pdata->mode_data[i].vdisplay == mode->vdisplay) {
				bridge_mode = &pdata->mode_data[i];
				break;
			}
		}
	}

	pdata->display_mode = mode;
	pdata->bridge_mode = bridge_mode;

	mutex_unlock(&pdata->lock);
}

static const struct drm_bridge_funcs ds90ub947_bridge_funcs = {
	.attach = ds90ub947_bridge_attach,
	.enable = ds90ub947_bridge_enable,
	.mode_valid = ds90ub947_bridge_mode_valid,
	.disable = ds90ub947_bridge_disable,
	.mode_set = ds90ub947_bridge_mode_set,
};

static ssize_t link_detect_show(struct device *dev,
				struct device_attribute *attr,
				char *buf)
{
	struct ds90ub947 *pdata = dev_get_drvdata(dev);
	unsigned int general_status = 0;
	ssize_t ret;

	ret = mutex_lock_interruptible(&pdata->lock);
	if (ret)
		return ret;

	if (gpiod_get_value(pdata->powerdown_gpio)) {
		ret = -EACCES;
		goto out_mutex_unlock;
	}

	ret = regmap_read(pdata->regmap, DS90UB947_GENERAL_STATUS,
			  &general_status);
	if (ret)
		goto out_mutex_unlock;

	ret = snprintf(buf, PAGE_SIZE, "%d\n",
		       general_status & LINK_DETECT ? 1 : 0);

out_mutex_unlock:
	mutex_unlock(&pdata->lock);

	return ret;
}
static DEVICE_ATTR_RO(link_detect);

static struct attribute *ds90ub947_dev_attrs[] = {
	&dev_attr_link_detect.attr,
	NULL
};

static const struct attribute_group ds90ub947_dev_group = {
	.attrs = ds90ub947_dev_attrs,
	.name = NULL,
};

static ssize_t ds90ub947_reg_show(struct device *dev,
				  struct device_attribute *attr,
				  char *buf)
{
	struct ds90ub947 *pdata = dev_get_drvdata(dev);
	unsigned int reg, val = 0;
	int ret;

	ret = kstrtoint(attr->attr.name, 16, &reg);
	if (ret) {
		DRM_DEV_ERROR(dev, "failed to convert %s to number, %d\n",
			      attr->attr.name, ret);
		return ret;
	}

	ret = mutex_lock_interruptible(&pdata->lock);
	if (ret)
		return ret;

	if (gpiod_get_value(pdata->powerdown_gpio)) {
		ret = -EACCES;
		goto out_mutex_unlock;
	}

	ret = regmap_read(pdata->regmap, reg, &val);
	if (ret)
		goto out_mutex_unlock;

	ret = snprintf(buf, PAGE_SIZE, "0x%02x\n", val);

out_mutex_unlock:
	mutex_unlock(&pdata->lock);

	return ret;
}

DS90UB947_REG_ATTR_RO(0x00, ds90ub947_reg_show); /* I2C DeviceID */
DS90UB947_REG_ATTR_RO(0x03, ds90ub947_reg_show); /* General Configuration */
DS90UB947_REG_ATTR_RO(0x06, ds90ub947_reg_show); /* DES ID */
DS90UB947_REG_ATTR_RO(0x07, ds90ub947_reg_show); /* Slave ID[0] */
DS90UB947_REG_ATTR_RO(0x08, ds90ub947_reg_show); /* Slave Alias[0] */
DS90UB947_REG_ATTR_RO(0x0c, ds90ub947_reg_show); /* General Status */
DS90UB947_REG_ATTR_RO(0x0d, ds90ub947_reg_show); /* GPIO0 Configuration */
DS90UB947_REG_ATTR_RO(0x14, ds90ub947_reg_show); /* BIST Control */
DS90UB947_REG_ATTR_RO(0x16, ds90ub947_reg_show); /* BCC Watchdog Control */
DS90UB947_REG_ATTR_RO(0x1e, ds90ub947_reg_show); /* Port Select */
DS90UB947_REG_ATTR_RO(0x20, ds90ub947_reg_show); /* Deserializer Capabilities */
DS90UB947_REG_ATTR_RO(0x23, ds90ub947_reg_show); /* Reg 0x23 */
DS90UB947_REG_ATTR_RO(0x24, ds90ub947_reg_show); /* Reg 0x24 */
DS90UB947_REG_ATTR_RO(0x40, ds90ub947_reg_show); /* ANA_IA_CNTL */
DS90UB947_REG_ATTR_RO(0x41, ds90ub947_reg_show); /* ANA_IA_ADDR */
DS90UB947_REG_ATTR_RO(0x42, ds90ub947_reg_show); /* ANA_IA_DATA */
DS90UB947_REG_ATTR_RO(0x5a, ds90ub947_reg_show); /* DUAL_STS */
DS90UB947_REG_ATTR_RO(0x5b, ds90ub947_reg_show); /* DUAL_CTL1 */
DS90UB947_REG_ATTR_RO(0xf0, ds90ub947_reg_show); /* TX ID */
DS90UB947_REG_ATTR_RO(0xf1, ds90ub947_reg_show); /* TX ID */
DS90UB947_REG_ATTR_RO(0xf2, ds90ub947_reg_show); /* TX ID */
DS90UB947_REG_ATTR_RO(0xf3, ds90ub947_reg_show); /* TX ID */
DS90UB947_REG_ATTR_RO(0xf4, ds90ub947_reg_show); /* TX ID */
DS90UB947_REG_ATTR_RO(0xf5, ds90ub947_reg_show); /* TX ID */

static struct attribute *ds90ub947_reg_attrs[] = {
	&dev_attr_0x00.attr,
	&dev_attr_0x03.attr,
	&dev_attr_0x06.attr,
	&dev_attr_0x07.attr,
	&dev_attr_0x08.attr,
	&dev_attr_0x0c.attr,
	&dev_attr_0x0d.attr,
	&dev_attr_0x14.attr,
	&dev_attr_0x16.attr,
	&dev_attr_0x1e.attr,
	&dev_attr_0x20.attr,
	&dev_attr_0x23.attr,
	&dev_attr_0x24.attr,
	&dev_attr_0x40.attr,
	&dev_attr_0x41.attr,
	&dev_attr_0x42.attr,
	&dev_attr_0x5a.attr,
	&dev_attr_0x5b.attr,
	&dev_attr_0xf0.attr,
	&dev_attr_0xf1.attr,
	&dev_attr_0xf2.attr,
	&dev_attr_0xf3.attr,
	&dev_attr_0xf4.attr,
	&dev_attr_0xf5.attr,
	NULL
};

static const struct attribute_group ds90ub947_reg_group = {
	.attrs = ds90ub947_reg_attrs,
	.name = "regs",
};

static const struct attribute_group *ds90ub947_groups[] = {
	&ds90ub947_dev_group,
	&ds90ub947_reg_group,
	NULL,
};

static void ds90ub947_init_mode_data(struct ds90ub947_mode *mode_data,
				     const char *mode_name,
				     u32 hdisplay, u32 vdisplay)
{
	mode_data->name = mode_name;

	mode_data->hdisplay = hdisplay;
	mode_data->vdisplay = vdisplay;

	mode_data->fpd3_link_mode = DS90UB947_NOT_CONFIGURED;
}

static int ds90ub947_read_mode_data_prop(struct ds90ub947 *pdata,
					 const char *mode_data_name,
					 const struct device_node *np,
					 const char *prop_name,
					 u32 def_value, u32 *out_value)
{
	u32 value;
	int ret;

	ret = of_property_read_u32(np, prop_name, &value);
	if (ret) {
		if (ret == -EINVAL) {
			ret = 0;
			value = DS90UB947_NOT_CONFIGURED;
		} else {
			DRM_DEV_ERROR(pdata->dev,
				      "%s mode: failed to read %s property, %d\n",
				      mode_data_name, prop_name, ret);
			return ret;
		}
	}

	if (value == DS90UB947_NOT_CONFIGURED) {
		if (def_value == DS90UB947_NOT_CONFIGURED) {
			DRM_DEV_ERROR(pdata->dev,
				      "%s mode: failed to set default mode value for %s property - not configured\n",
				      mode_data_name, prop_name);
			return -EINVAL;
		}

		value = def_value;
	}

	*out_value = value;

	return ret;
}

static int ds90ub947_parse_mode_data(struct ds90ub947 *pdata,
				     struct ds90ub947_mode *mode_data,
				     const struct device_node *np)
{
	struct ds90ub947_mode *def_mode_data = pdata->mode_data;
	const char *prop_name;
	int ret;

	prop_name = "fpd3-link-mode";
	ret = ds90ub947_read_mode_data_prop(pdata, mode_data->name,
					    np, prop_name,
					    def_mode_data->fpd3_link_mode,
					    &mode_data->fpd3_link_mode);
	if (ret)
		return ret;

	if (mode_data->fpd3_link_mode != DS90UB947_NOT_CONFIGURED) {
		if (mode_data->fpd3_link_mode != DS90UB947_AUTODETECT &&
		    mode_data->fpd3_link_mode != DS90UB947_FORCE_SINGLE &&
		    mode_data->fpd3_link_mode != DS90UB947_FORCE_DUAL) {
			DRM_DEV_ERROR(pdata->dev,
				      "%s mode: invalid %s property value 0x%02x\n",
				      mode_data->name, prop_name,
				      mode_data->fpd3_link_mode);
			return -EINVAL;
		}

		dev_dbg(pdata->dev, "%s mode: %s = 0x%02x (%s)\n",
			mode_data->name, prop_name, mode_data->fpd3_link_mode,
			ds90ub947_fpd3_link_mode_to_str(
				mode_data->fpd3_link_mode));
	} else {
		dev_dbg(pdata->dev, "%s mode: %s is not configured\n",
			mode_data->name, prop_name);
	}

	return ret;
}

static int ds90ub947_parse_dt(struct ds90ub947 *pdata)
{
	const char *node_name, *prop_name;
	struct device_node *root_np, *np;
	struct ds90ub947_mode *mode_data;
	u32 mode[DS90UB947_MODE_PROP_SIZE];
	int ret = 0;

	prop_name = "remote-i2c-slave-addr";
	ret = of_property_read_u32(pdata->dev->of_node, prop_name,
				   &pdata->remote_i2c_slave_addr);
	if (ret) {
		if (ret == -EINVAL) {
			ret = 0;
			pdata->remote_i2c_slave_addr = 0x00;
		} else {
			DRM_DEV_ERROR(pdata->dev,
				      "failed to read %s property, %d\n",
				      prop_name, ret);
			return ret;
		}
	}

	if (pdata->remote_i2c_slave_addr == 0x00) {
		DRM_DEV_INFO(pdata->dev,
			     "%s is not set, disable access to the remote slave 0\n",
			     prop_name);
	}
	dev_dbg(pdata->dev, "%s = 0x%02x\n", prop_name,
		pdata->remote_i2c_slave_addr);

	prop_name = "oldi-mapsel";
	ret = of_property_read_u32(pdata->dev->of_node, prop_name,
				   &pdata->oldi_mapsel);
	if (ret) {
		if (ret == -EINVAL) {
			ret = 0;
			pdata->oldi_mapsel = DS90UB947_STRAP;
		} else {
			DRM_DEV_ERROR(pdata->dev,
				      "failed to read %s property, %d\n",
				      prop_name, ret);
			return ret;
		}
	}

	if (pdata->oldi_mapsel != DS90UB947_STRAP &&
	    pdata->oldi_mapsel != DS90UB947_SPWG &&
	    pdata->oldi_mapsel != DS90UB947_OPENLDI) {
		DRM_DEV_ERROR(pdata->dev,
			      "invalid %s property value %u Hz\n",
			      prop_name, pdata->oldi_mapsel);
		return -EINVAL;
	}
	dev_dbg(pdata->dev, "%s = 0x%02x (%s)\n", prop_name, pdata->oldi_mapsel,
		ds90ub947_oldi_mapsel_to_str(pdata->oldi_mapsel));

	/* The first element of bridge mode data is always exist and contain
	 * the configuration for default mode
	 */
	pdata->mode_data_sz = 1;

	node_name = "modes";
	root_np = of_get_child_by_name(pdata->dev->of_node, node_name);
	if (root_np) {
		pdata->mode_data_sz += of_get_child_count(root_np);

		dev_dbg(pdata->dev, "%d optional \"%s\" sub-nodes are configured\n",
			pdata->mode_data_sz - 1, node_name);
	} else {
		dev_dbg(pdata->dev, "optional \"%s\" node is not configured\n",
			node_name);
	}

	pdata->mode_data = devm_kzalloc(pdata->dev,
					sizeof(struct ds90ub947_mode) *
					pdata->mode_data_sz,
					GFP_KERNEL);
	if (!pdata->mode_data) {
		ret = -ENOMEM;
		goto out_node_put;
	}

	dev_dbg(pdata->dev, "parse %s\n", pdata->dev->of_node->full_name);

	mode_data = pdata->mode_data;
	ds90ub947_init_mode_data(mode_data, "default",
				 DS90UB947_NOT_CONFIGURED,
				 DS90UB947_NOT_CONFIGURED);

	ret = ds90ub947_parse_mode_data(pdata, pdata->mode_data,
					pdata->dev->of_node);
	if (ret)
		goto out_node_put;

	for_each_child_of_node(root_np, np) {
		dev_dbg(pdata->dev, "parse %s\n", np->full_name);

		prop_name = "mode";
		ret = of_property_read_u32_array(np, prop_name, mode,
						 DS90UB947_MODE_PROP_SIZE);
		if (ret) {
			DRM_DEV_ERROR(pdata->dev,
				      "%s: failed to read %s property, %d\n",
				      np->name, prop_name, ret);
			goto out_node_put;
		}

		mode_data++;
		ds90ub947_init_mode_data(mode_data, np->name,
					 mode[DS90UB947_MODE_PROP_HDISPLAY],
					 mode[DS90UB947_MODE_PROP_VDISPLAY]);

		ret = ds90ub947_parse_mode_data(pdata, mode_data, np);
		if (ret)
			goto out_node_put;
	}

out_node_put:
	of_node_put(root_np);

	return ret;
}

static int ds90ub947_probe(struct i2c_client *client,
			   const struct i2c_device_id *id)
{
	static struct ds90ub947 *pdata;
	int ret;

	dev_dbg(&client->dev, "probe\n");

	if (!i2c_check_functionality(client->adapter, I2C_FUNC_I2C)) {
		DRM_DEV_ERROR(&client->dev, "device does not support I2C\n");
		return -ENODEV;
	}

	pdata = devm_kzalloc(&client->dev, sizeof(struct ds90ub947),
			     GFP_KERNEL);
	if (!pdata)
		return -ENOMEM;

	pdata->dev = &client->dev;
	i2c_set_clientdata(client, pdata);

	pdata->regmap =
		devm_regmap_init_i2c(client, &ds90ub947_bridge_regmap_config);
	if (IS_ERR(pdata->regmap)) {
		ret = PTR_ERR(pdata->regmap);
		DRM_DEV_ERROR(pdata->dev, "failed to init regmap, %d\n", ret);
		return ret;
	}

	ret = ds90ub947_parse_dt(pdata);
	if (ret) {
		DRM_DEV_ERROR(pdata->dev, "failed parse DT, %d\n", ret);
		return ret;
	}

	pdata->powerdown_gpio =
		devm_gpiod_get(pdata->dev, "powerdown", GPIOD_OUT_HIGH);
	if (IS_ERR(pdata->powerdown_gpio)) {
		ret = PTR_ERR(pdata->powerdown_gpio);
		DRM_DEV_ERROR(pdata->dev,
			      "failed to get power down gpio from DT, %d\n",
			      ret);
		return ret;
	}

	mutex_init(&pdata->lock);

	INIT_DELAYED_WORK(&pdata->power_up_work, ds90ub947_power_up_work);

	INIT_DELAYED_WORK(&pdata->cfg_poll_work, ds90ub947_cfg_poll_work);

	ret = sysfs_create_groups(&pdata->dev->kobj, ds90ub947_groups);
	if (ret) {
		DRM_DEV_ERROR(pdata->dev, "failed to create sysfs groups, %d\n",
			      ret);
		goto err_mutex_destroy;
	}

	pdata->bridge.funcs = &ds90ub947_bridge_funcs;
	pdata->bridge.of_node = pdata->dev->of_node;

	ret = drm_bridge_add(&pdata->bridge);
	if (ret) {
		DRM_DEV_ERROR(pdata->dev, "failed to add bridge, %d\n", ret);
		goto err_sysfs_remove_groups;
	}

	return 0;

err_sysfs_remove_groups:
	sysfs_remove_groups(&pdata->dev->kobj, ds90ub947_groups);

err_mutex_destroy:
	mutex_destroy(&pdata->lock);

	return ret;
}

static int ds90ub947_remove(struct i2c_client *client)
{
	struct ds90ub947 *pdata = i2c_get_clientdata(client);
	int ret;

	if (!pdata)
		return -EINVAL;

	cancel_delayed_work_sync(&pdata->power_up_work);
	cancel_delayed_work_sync(&pdata->cfg_poll_work);

	ret = ds90ub947_disable(pdata);

	sysfs_remove_groups(&pdata->dev->kobj, ds90ub947_groups);

	drm_bridge_remove(&pdata->bridge);

	mutex_destroy(&pdata->lock);

	return ret;
}

static const struct i2c_device_id ds90ub947_i2c_ids[] = {
	{"ds90ub947", 0},
	{}
};
MODULE_DEVICE_TABLE(i2c, ds90ub947_i2c_ids);

static const struct of_device_id ds90ub947_of_ids[] = {
	{.compatible = "ti,ds90ub947",},
	{}
};
MODULE_DEVICE_TABLE(of, ds90ub947_of_ids);

static struct i2c_driver ds90ub947_driver = {
	.driver = {
		.name = "ds90ub947",
		.of_match_table = ds90ub947_of_ids,
	},
	.id_table = ds90ub947_i2c_ids,
	.probe = ds90ub947_probe,
	.remove	= ds90ub947_remove,
};
module_i2c_driver(ds90ub947_driver);

MODULE_AUTHOR("Mitsubishi Electric Corp.");
MODULE_DESCRIPTION("TI ds90ub947 oLDI to FPD-LinkIII serializer bridge driver");
MODULE_LICENSE("GPL v2");
