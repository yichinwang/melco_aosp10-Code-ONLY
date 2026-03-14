// SPDX-License-Identifier: GPL-2.0
/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

/*#define DEBUG*/
/*#define ENABLE_CHA_TEST_PATTERN*/

#include <linux/bitfield.h>
#include <linux/delay.h>
#include <linux/gpio/consumer.h>
#include <linux/i2c.h>
#include <linux/interrupt.h>
#include <linux/irq.h>
#include <linux/module.h>
#include <linux/regmap.h>

#include <drm/drm_bridge.h>
#include <drm/drm_crtc_helper.h>
#include <drm/drm_of.h>

#include <dt-bindings/drm/bridge/ti-sn65dsi83.h>

#include "ti-sn65dsi83.h"

#define LO_8(val) (val & 0xff)
#define HI_4(val) ((val >> 8) & 0x0f)
#define HI_2(val) ((val >> 8) & 0x03)

#define SN65DSI83_NOT_CONFIGURED	(U32_MAX)

#define SN65DSI83_REFCLK_MIN		25000000
#define SN65DSI83_REFCLK_MAX		154000000

#define SN65DSI83_CHA_SYNC_DELAY_MIN	32
#define SN65DSI83_CHA_SYNC_DELAY_MAX	4095

#define SN65DSI83_CHA_DSI_LANES_NUM_MIN	1
#define SN65DSI83_CHA_DSI_LANES_NUM_MAX	4

#define SN65DSI83_DSI_CLK_RNG_STEP_KHZ	5000

#define SN65DSI83_EN_DELAY_MIN_US	10000
#define SN65DSI83_EN_DELAY_MAX_US	11000

#define SN65DSI83_DIS_DELAY_MIN_US	10000
#define SN65DSI83_DIS_DELAY_MAX_US	11000

#define SN65DSI83_PLL_EN_DELAY_MIN_US	10000
#define SN65DSI83_PLL_EN_DELAY_MAX_US	11000

#define SN65DSI83_SW_RESET_DELAY_MIN_US	10000
#define SN65DSI83_SW_RESET_DELAY_MAX_US	11000

#define SN65DSI83_CHK_CFG_DELAY_MIN_US	5000
#define SN65DSI83_CHK_CFG_DELAY_MAX_US	6000

#define SN65DSI83_CHK_STS_DELAY_MIN_US	1000
#define SN65DSI83_CHK_STS_DELAY_MAX_US	2000

#define SN65DSI83_CFG_POLL_DELAY_MS	1000

enum sn65dsi83_ports {
	SN65DSI83_DSI_IN,
	SN65DSI83_LVDS_OUT
};

enum sn65dsi83_mode_prop {
	SN65DSI83_MODE_PROP_HDISPLAY,
	SN65DSI83_MODE_PROP_VDISPLAY,
	SN65DSI83_MODE_PROP_SIZE
};

struct sn65dsi83_mode {
	const char *name;

	u32 hdisplay;
	u32 vdisplay;

	u32 hs_clk_src;

	u32 cha_sync_delay;
	u32 cha_dsi_lanes_num;

	u32 cha_bpp;
	u32 hs_polarity;
	u32 vs_polarity;
};

struct sn65dsi83 {
	struct device *dev;
	struct regmap *regmap;
	struct gpio_desc *enable_gpio;

	struct mutex lock; /* Serialize device operations */

	struct drm_bridge bridge;
	struct drm_bridge *panel_bridge;

	struct drm_display_mode *display_mode;
	struct sn65dsi83_mode *bridge_mode;

	u32 refclk_freq_hz;

	struct sn65dsi83_mode *mode_data;
	size_t mode_data_sz;

	struct delayed_work cfg_poll_work;
};

static const struct regmap_range sn65dsi83_bridge_ranges[] = {
	{ .range_min = 0x00, .range_max = 0x0b, },
	{ .range_min = 0x0d, .range_max = 0x0d, },
	{ .range_min = 0x10, .range_max = 0x12, },
	{ .range_min = 0x18, .range_max = 0x1b, },
	{ .range_min = 0x20, .range_max = 0x21, },
	{ .range_min = 0x24, .range_max = 0x25, },
	{ .range_min = 0x28, .range_max = 0x29, },
	{ .range_min = 0x2c, .range_max = 0x2d, },
	{ .range_min = 0x30, .range_max = 0x31, },
	{ .range_min = 0x34, .range_max = 0x34, },
	{ .range_min = 0x36, .range_max = 0x36, },
	{ .range_min = 0x38, .range_max = 0x38, },
	{ .range_min = 0x3a, .range_max = 0x3a, },
	{ .range_min = 0x3c, .range_max = 0x3c, },
	{ .range_min = 0xe0, .range_max = 0xe1, },
	{ .range_min = 0xe5, .range_max = 0xe5, },
};

static const struct regmap_access_table sn65dsi83_bridge_table = {
	.yes_ranges = sn65dsi83_bridge_ranges,
	.n_yes_ranges = ARRAY_SIZE(sn65dsi83_bridge_ranges),
};

static const struct regmap_config sn65dsi83_bridge_regmap_config = {
	.reg_bits = 8,
	.val_bits = 8,
	.wr_table = &sn65dsi83_bridge_table,
	.rd_table = &sn65dsi83_bridge_table,
	.volatile_table = &sn65dsi83_bridge_table,
	.cache_type = REGCACHE_NONE,
	.max_register = 0xe5,
};

static inline struct sn65dsi83 *bridge_to_sn65dsi83(struct drm_bridge *b)
{
	return container_of(b, struct sn65dsi83, bridge);
}

static int sn65dsi83_bridge_read_id(struct sn65dsi83 *pdata)
{
	u8 id[ID_COUNT] = {ID0, ID1, ID2, ID3, ID4, ID5, ID6, ID7, ID8};
	u8 val[ID_COUNT];
	int i, ret;

	ret = regmap_bulk_read(pdata->regmap, SN65DSI83_ID0, val, ID_COUNT);
	if (ret)
		return ret;

	dev_dbg(pdata->dev, "bridge chip ID registers (hex): %*ph\n",
		ID_COUNT, val);

	for (i = 0; i < ID_COUNT; i++)
		if (id[i] != val[i])
			break;

	if (i == ID_COUNT) {
		DRM_DEV_INFO(pdata->dev, "sn65dsi83 bridge detected\n");
	} else {
		DRM_DEV_ERROR(pdata->dev,
			      "Unsupported bridge chip ID (hex): %*ph\n",
			      ID_COUNT, val);
		return -EINVAL;
	}

	return 0;
}

static int sn65dsi83_cha_dsi_clk_rng(struct sn65dsi83 *pdata)
{
	int cha_dsi_clk =
		pdata->display_mode->clock *
		(pdata->bridge_mode->cha_bpp / BITS_PER_BYTE) *
		(SN65DSI83_CHA_DSI_LANES_NUM_MAX /
		 pdata->bridge_mode->cha_dsi_lanes_num);

	int cha_dsi_clk_rng =
		cha_dsi_clk / SN65DSI83_DSI_CLK_RNG_STEP_KHZ;

	dev_dbg(pdata->dev,
		"pixel clock %u kHz, cha_bpp %u, cha_dsi_lanes_num %u\n",
		pdata->display_mode->clock, pdata->bridge_mode->cha_bpp,
		pdata->bridge_mode->cha_dsi_lanes_num);

	dev_dbg(pdata->dev, "cha_dsi_clk %u kHz, cha_dsi_clk_rng 0x%02x\n",
		cha_dsi_clk, cha_dsi_clk_rng);

	if (cha_dsi_clk_rng < 0x08 || cha_dsi_clk_rng > 0x64) {
		DRM_DEV_ERROR(pdata->dev,
			      "invalid CH A DSI clock range 0x%02x\n",
			      cha_dsi_clk_rng);
		return -EINVAL;
	}

	return cha_dsi_clk_rng;
}

static int sn65dsi83_dsi_clk_div(struct sn65dsi83 *pdata)
{
	int dsi_clk_div = (pdata->bridge_mode->cha_bpp / BITS_PER_BYTE) *
			  (SN65DSI83_CHA_DSI_LANES_NUM_MAX /
			   pdata->bridge_mode->cha_dsi_lanes_num) - 1;

	if (dsi_clk_div < 0x00 || dsi_clk_div > 0x18) {
		DRM_DEV_ERROR(pdata->dev, "invalid DSI clock divider 0x%02x\n",
			      dsi_clk_div);
		return -EINVAL;
	}

	return dsi_clk_div;
}

static int sn65dsi83_ref_clk_mult(struct sn65dsi83 *pdata)
{
	int ref_clk_mult = ((pdata->display_mode->clock * 1000) /
			     pdata->refclk_freq_hz) - 1;

	if (ref_clk_mult < 0x00 || ref_clk_mult > 0x04) {
		DRM_DEV_ERROR(pdata->dev,
			      "invalid REF clock multiplier 0x%02x\n",
			      ref_clk_mult);
		return -EINVAL;
	}

	return ref_clk_mult;
}

static int sn65dsi83_setup_dsi(struct sn65dsi83 *pdata)
{
	int ret;
	int dsi_clk_div, ref_clk_mult, cha_dsi_lanes, cha_dsi_clk_rng;

	if (pdata->bridge_mode->hs_clk_src == SN65DSI83_CHACLK) {
		dsi_clk_div = sn65dsi83_dsi_clk_div(pdata);
		if (dsi_clk_div < 0)
			return dsi_clk_div;

		ref_clk_mult = 0x00;
	} else if (pdata->bridge_mode->hs_clk_src == SN65DSI83_REFCLK) {
		ref_clk_mult = sn65dsi83_ref_clk_mult(pdata);
		if (ref_clk_mult < 0)
			return ref_clk_mult;

		dsi_clk_div = 0x00;
	} else {
		DRM_DEV_ERROR(pdata->dev, "invalid HS clock source 0x%02x\n",
			      pdata->bridge_mode->hs_clk_src);
		return -EINVAL;
	}

	dev_dbg(pdata->dev, "dsi_clk_div 0x%02x, ref_clk_mult 0x%02x\n",
		dsi_clk_div, ref_clk_mult);

	ret = regmap_write_bits(pdata->regmap, SN65DSI83_PLL_DIV,
				REFCLK_MULTIPLIER | DSI_CLK_DIVIDER,
				FIELD_PREP(REFCLK_MULTIPLIER, ref_clk_mult) |
				FIELD_PREP(DSI_CLK_DIVIDER, dsi_clk_div));
	if (ret)
		return ret;

	cha_dsi_lanes = pdata->bridge_mode->cha_dsi_lanes_num -
			(pdata->bridge_mode->cha_dsi_lanes_num * 2 -
			SN65DSI83_CHA_DSI_LANES_NUM_MAX);

	dev_dbg(pdata->dev, "cha_dsi_lanes_num %u, cha_dsi_lanes 0x%02x\n",
		pdata->bridge_mode->cha_dsi_lanes_num, cha_dsi_lanes);

	ret = regmap_write_bits(pdata->regmap, SN65DSI83_DSI_CFG,
				SOT_ERR_TOL_DIS | CHA_DSI_LANES,
				FIELD_PREP(SOT_ERR_TOL_DIS, 0x00) |
				FIELD_PREP(CHA_DSI_LANES, cha_dsi_lanes));
	if (ret)
		return ret;

	cha_dsi_clk_rng = sn65dsi83_cha_dsi_clk_rng(pdata);
	if (cha_dsi_clk_rng < 0)
		return cha_dsi_clk_rng;

	ret = regmap_write(pdata->regmap, SN65DSI83_CHA_DSI_CLK_RNG,
			   cha_dsi_clk_rng);
	if (ret)
		return ret;

	return 0;
}

static int sn65dsi83_lvds_clk_rng(struct sn65dsi83 *pdata)
{
	u32 lvds_clk_range;
	u32 lvds_clk = pdata->display_mode->clock;

	if (lvds_clk >= 25000 && lvds_clk < 37500) {
		lvds_clk_range = 0x00;
	} else if (lvds_clk >= 37500 && lvds_clk < 62500) {
		lvds_clk_range = 0x01;
	} else if (lvds_clk >= 62500 && lvds_clk < 87500) {
		lvds_clk_range = 0x02;
	} else if (lvds_clk >= 87500 && lvds_clk < 112500) {
		lvds_clk_range = 0x03;
	} else if (lvds_clk >= 112500 && lvds_clk < 137500) {
		lvds_clk_range = 0x04;
	} else if (lvds_clk >= 137500 && lvds_clk <= 154000) {
		lvds_clk_range = 0x05;
	} else {
		DRM_DEV_ERROR(pdata->dev, "invalid LVDS clock %u\n", lvds_clk);
		return -EINVAL;
	}

	dev_dbg(pdata->dev, "lvds_clk %u kHz, lvds_clk_range 0x%02x\n",
		lvds_clk, lvds_clk_range);

	return lvds_clk_range;
}

static int sn65dsi83_setup_lvds(struct sn65dsi83 *pdata)
{
	int ret;
	int lvds_clk_range;
	u8 hs_clk_src;
	u8 cha_24bpp_mode, vs_neg_polarity, hs_neg_polarity;

	hs_clk_src = pdata->bridge_mode->hs_clk_src;
	DRM_DEV_INFO(pdata->dev, "HS clock source is %s\n",
		     hs_clk_src == SN65DSI83_REFCLK ? "REFCLK" : "CHACLK");

	lvds_clk_range = sn65dsi83_lvds_clk_rng(pdata);
	if (lvds_clk_range < 0)
		return lvds_clk_range;

	ret = regmap_write_bits(pdata->regmap, SN65DSI83_CORE_PLL,
				HS_CLK_SRC | LVDS_CLK_RANGE | PLL_EN_STAT,
				FIELD_PREP(HS_CLK_SRC, hs_clk_src) |
				FIELD_PREP(LVDS_CLK_RANGE, lvds_clk_range) |
				FIELD_PREP(PLL_EN_STAT, 0x00));
	if (ret)
		return ret;

	cha_24bpp_mode = (pdata->bridge_mode->cha_bpp == 24) ? 1 : 0;
	vs_neg_polarity = pdata->bridge_mode->vs_polarity;
	hs_neg_polarity = pdata->bridge_mode->hs_polarity;

	ret = regmap_write_bits(pdata->regmap, SN65DSI83_LVDS_MODE,
				CHA_24BPP_FORMAT1 | CHA_24BPP_MODE |
				VS_NEG_POLARITY | HS_NEG_POLARITY |
				DE_NEG_POLARITY,
				FIELD_PREP(CHA_24BPP_FORMAT1, 0x00) |
				FIELD_PREP(CHA_24BPP_MODE, cha_24bpp_mode) |
				FIELD_PREP(VS_NEG_POLARITY, vs_neg_polarity) |
				FIELD_PREP(HS_NEG_POLARITY, hs_neg_polarity) |
				FIELD_PREP(DE_NEG_POLARITY, 0x00));
	if (ret)
		return ret;

	ret = regmap_write_bits(pdata->regmap, SN65DSI83_LVDS_SIGN,
				CHA_LVDS_VOCM | CHA_LVDS_VOD_SWING,
				FIELD_PREP(CHA_LVDS_VOCM, 0x00) |
				FIELD_PREP(CHA_LVDS_VOD_SWING, 0x01));
	if (ret)
		return ret;

	ret = regmap_write_bits(pdata->regmap, SN65DSI83_LVDS_TERM,
				CHA_REVERSE_LVDS | CHA_LVDS_TERM,
				FIELD_PREP(CHA_REVERSE_LVDS, 0x00) |
				FIELD_PREP(CHA_LVDS_TERM, 0x01));
	if (ret)
		return ret;

	return 0;
}

static int sn65dsi83_enable_video(struct sn65dsi83 *pdata)
{
	int ret;

	ret = regmap_write_bits(pdata->regmap, SN65DSI83_PLL_EN,
				PLL_EN, FIELD_PREP(PLL_EN, 0x01));
	if (ret)
		return ret;

	usleep_range(SN65DSI83_PLL_EN_DELAY_MIN_US,
		     SN65DSI83_PLL_EN_DELAY_MAX_US);

	ret = regmap_write_bits(pdata->regmap, SN65DSI83_SOFT_RESET,
				SOFT_RESET, FIELD_PREP(SOFT_RESET, 0x01));
	if (ret)
		return ret;

	usleep_range(SN65DSI83_SW_RESET_DELAY_MIN_US,
		     SN65DSI83_SW_RESET_DELAY_MAX_US);

	return 0;
}

static int sn65dsi83_disable_video(struct sn65dsi83 *pdata)
{
	int ret;

	ret = regmap_write_bits(pdata->regmap, SN65DSI83_PLL_EN,
				PLL_EN, FIELD_PREP(PLL_EN, 0x00));
	if (ret)
		return ret;

	usleep_range(SN65DSI83_PLL_EN_DELAY_MIN_US,
		     SN65DSI83_PLL_EN_DELAY_MAX_US);

	ret = regmap_write_bits(pdata->regmap, SN65DSI83_SOFT_RESET,
				SOFT_RESET, FIELD_PREP(SOFT_RESET, 0x01));
	if (ret)
		return ret;

	usleep_range(SN65DSI83_SW_RESET_DELAY_MIN_US,
		     SN65DSI83_SW_RESET_DELAY_MAX_US);

	return 0;
}

static int sn65dsi83_setup_video_timings(struct sn65dsi83 *pdata)
{
	struct drm_display_mode *display_mode = pdata->display_mode;
	int hsync = display_mode->hsync_end - display_mode->hsync_start;
	int vsync = display_mode->vsync_end - display_mode->vsync_start;
	int hback_porch = display_mode->htotal - display_mode->hsync_end;
	int vback_porch = display_mode->vtotal - display_mode->vsync_end;
	int hfront_porch = display_mode->hsync_start - display_mode->hdisplay;
	int vfront_porch = display_mode->vsync_start - display_mode->vdisplay;
	int ret;

	ret = regmap_write(pdata->regmap, SN65DSI83_CHA_LINE_LEN_LO,
			   LO_8(display_mode->hdisplay));
	if (ret)
		return ret;

	ret = regmap_write(pdata->regmap, SN65DSI83_CHA_LINE_LEN_HI,
			   HI_4(display_mode->hdisplay));
	if (ret)
		return ret;

#if defined(DEBUG) && defined(ENABLE_CHA_TEST_PATTERN)
	ret = regmap_write(pdata->regmap, SN65DSI83_CHA_VERT_LINES_LO,
			   LO_8(display_mode->vdisplay));
	if (ret)
		return ret;

	ret = regmap_write(pdata->regmap, SN65DSI83_CHA_VERT_LINES_HI,
			   HI_4(display_mode->vdisplay));
	if (ret)
		return ret;
#endif

	ret = regmap_write(pdata->regmap, SN65DSI83_CHA_SYNC_DELAY_LO,
			   LO_8(pdata->bridge_mode->cha_sync_delay));
	if (ret)
		return ret;

	ret = regmap_write(pdata->regmap, SN65DSI83_CHA_SYNC_DELAY_HI,
			   HI_4(pdata->bridge_mode->cha_sync_delay));
	if (ret)
		return ret;

	ret = regmap_write(pdata->regmap, SN65DSI83_CHA_HSYNC_WIDTH_LO,
			   LO_8(hsync));
	if (ret)
		return ret;

	ret = regmap_write(pdata->regmap, SN65DSI83_CHA_HSYNC_WIDTH_HI,
			   HI_2(hsync));
	if (ret)
		return ret;

	ret = regmap_write(pdata->regmap, SN65DSI83_CHA_VSYNC_WIDTH_LO,
			   LO_8(vsync));
	if (ret)
		return ret;

	ret = regmap_write(pdata->regmap, SN65DSI83_CHA_VSYNC_WIDTH_HI,
			   HI_2(vsync));
	if (ret)
		return ret;

	ret = regmap_write(pdata->regmap, SN65DSI83_CHA_HORZ_BACKPORCH,
			   LO_8(hback_porch));
	if (ret)
		return ret;

#if defined(DEBUG) && defined(ENABLE_CHA_TEST_PATTERN)
	ret = regmap_write(pdata->regmap, SN65DSI83_CHA_VERT_BACKPORCH,
			   LO_8(vback_porch));
	if (ret)
		return ret;

	ret = regmap_write(pdata->regmap, SN65DSI83_CHA_HORZ_FRONTPORCH,
			   LO_8(hfront_porch));
	if (ret)
		return ret;

	ret = regmap_write(pdata->regmap, SN65DSI83_CHA_VERT_FRONTPORCH,
			   LO_8(vfront_porch));
	if (ret)
		return ret;

	ret = regmap_write_bits(pdata->regmap, SN65DSI83_CHA_TEST_PATTERN,
				EN_CHA_TEST_PATTERN,
				FIELD_PREP(EN_CHA_TEST_PATTERN, 0x01));
	if (ret)
		return ret;
#endif

	dev_dbg(pdata->dev, "modeline: " DRM_MODE_FMT "\n",
		DRM_MODE_ARG(display_mode));

	dev_dbg(pdata->dev, "hdisplay %u, hfp %u, hpw %u, hbp %u\n",
		display_mode->hdisplay, hfront_porch, hsync, hback_porch);

	dev_dbg(pdata->dev, "vdisplay %u, vfp %u, vpw %u, vbp %u\n",
		display_mode->vdisplay, vfront_porch, vsync, vback_porch);

	return 0;
}

static int sn65dsi83_check_status(struct sn65dsi83 *pdata)
{
	int ret;
	int status = 0;

	usleep_range(SN65DSI83_CHK_CFG_DELAY_MIN_US,
		     SN65DSI83_CHK_CFG_DELAY_MAX_US);

	ret = regmap_write(pdata->regmap, SN65DSI83_IRQ_STATUS, 0xff);
	if (ret)
		return ret;

	usleep_range(SN65DSI83_CHK_STS_DELAY_MIN_US,
		     SN65DSI83_CHK_STS_DELAY_MAX_US);

	ret = regmap_read(pdata->regmap, SN65DSI83_IRQ_STATUS, &status);
	if (ret)
		return ret;

	if (status)
		return status;

	return 0;
}

static int sn65dsi83_enable(struct sn65dsi83 *pdata)
{
	int ret;

	if (!pdata->display_mode) {
		DRM_DEV_ERROR(pdata->dev, "display mode has not been set\n");
		return -EINVAL;
	}

	pinctrl_pm_select_default_state(pdata->dev);

	gpiod_set_value(pdata->enable_gpio, 0);
	usleep_range(SN65DSI83_DIS_DELAY_MIN_US, SN65DSI83_DIS_DELAY_MAX_US);

	gpiod_set_value(pdata->enable_gpio, 1);
	usleep_range(SN65DSI83_EN_DELAY_MIN_US, SN65DSI83_EN_DELAY_MAX_US);

	ret = sn65dsi83_bridge_read_id(pdata);
	if (ret) {
		DRM_DEV_ERROR(pdata->dev,
			      "failed to detect supported bridge device, %d\n",
			      ret);
		return ret;
	}

	ret = sn65dsi83_setup_dsi(pdata);
	if (ret) {
		DRM_DEV_ERROR(pdata->dev, "failed to setup DSI, %d\n", ret);
		return ret;
	}

	ret = sn65dsi83_setup_lvds(pdata);
	if (ret) {
		DRM_DEV_ERROR(pdata->dev, "failed to setup LVDS, %d\n", ret);
		return ret;
	}

	ret = sn65dsi83_setup_video_timings(pdata);
	if (ret) {
		DRM_DEV_ERROR(pdata->dev, "failed to setup video timings, %d\n",
			      ret);
		return ret;
	}

	ret = sn65dsi83_enable_video(pdata);
	if (ret) {
		DRM_DEV_ERROR(pdata->dev, "failed to enable video, %d\n", ret);
		return ret;
	}

	return 0;
}

static int sn65dsi83_disable(struct sn65dsi83 *pdata)
{
	int ret;

	ret = sn65dsi83_disable_video(pdata);
	if (ret)
		DRM_DEV_ERROR(pdata->dev, "failed to disable video, %d\n", ret);

	gpiod_set_value(pdata->enable_gpio, 0);
	usleep_range(SN65DSI83_DIS_DELAY_MIN_US, SN65DSI83_DIS_DELAY_MAX_US);

	pinctrl_pm_select_sleep_state(pdata->dev);

	return ret;
}

static void sn65dsi83_cfg_poll_work(struct work_struct *work)
{
	struct sn65dsi83 *pdata =
		container_of(work, struct sn65dsi83, cfg_poll_work.work);
	int pll_en = 0;
	int ret;

	mutex_lock(&pdata->lock);

	ret = regmap_read(pdata->regmap, SN65DSI83_PLL_EN, &pll_en);
	if (ret) {
		DRM_DEV_ERROR(pdata->dev, "failed to read PLL_EN, %d\n", ret);
		goto out_mutex_unlock;
	}

	if (pll_en & PLL_EN)
		goto out_schedule_delayed_work;

	DRM_DEV_ERROR(pdata->dev,
		      "configuration error is detected - recovering\n");

	ret = sn65dsi83_disable(pdata);
	if (ret) {
		DRM_DEV_ERROR(pdata->dev, "failed to disable bridge, %d\n",
			      ret);
		/* Do not fail recovery if disable attempt has been failed */
	}

	ret = sn65dsi83_enable(pdata);
	if (ret) {
		DRM_DEV_ERROR(pdata->dev, "failed to enable bridge, %d\n",
			      ret);
		goto out_mutex_unlock;
	}

	DRM_DEV_INFO(pdata->dev,
		     "configuration error has been successfully recovered\n");

out_schedule_delayed_work:
	schedule_delayed_work(&pdata->cfg_poll_work,
			      msecs_to_jiffies(SN65DSI83_CFG_POLL_DELAY_MS));

out_mutex_unlock:
	mutex_unlock(&pdata->lock);
}

static int sn65dsi83_bridge_attach(struct drm_bridge *bridge)
{
	struct sn65dsi83 *pdata = bridge_to_sn65dsi83(bridge);
	int ret = 0;

	mutex_lock(&pdata->lock);

	if (!bridge->encoder) {
		DRM_DEV_ERROR(pdata->dev, "parent encoder object not found\n");
		ret = -ENODEV;
		goto out_mutex_unlock;
	}

	/* Set the encoder type as caller does not know it */
	bridge->encoder->encoder_type = DRM_MODE_ENCODER_LVDS;

	if (pdata->panel_bridge) {
		ret = drm_bridge_attach(bridge->encoder, pdata->panel_bridge,
					bridge);
		if (ret) {
			DRM_DEV_ERROR(pdata->dev,
				      "failed to attach next panel/bridge, %d\n",
				      ret);
			goto out_mutex_unlock;
		}
	}

out_mutex_unlock:
	mutex_unlock(&pdata->lock);

	return ret;
}

static void sn65dsi83_bridge_enable(struct drm_bridge *bridge)
{
	struct sn65dsi83 *pdata = bridge_to_sn65dsi83(bridge);
	int ret;

	DRM_DEV_INFO(pdata->dev, "enable bridge %s\n",
		     pdata->display_mode->name);

	mutex_lock(&pdata->lock);

	ret = sn65dsi83_enable(pdata);
	if (ret)
		DRM_DEV_ERROR(pdata->dev, "failed to enable bridge, %d\n", ret);

	mutex_unlock(&pdata->lock);
}

static void sn65dsi83_bridge_post_enable(struct drm_bridge *bridge)
{
	struct sn65dsi83 *pdata = bridge_to_sn65dsi83(bridge);
	int ret;

	DRM_DEV_INFO(pdata->dev, "post enable bridge %s\n",
		     pdata->display_mode->name);

	mutex_lock(&pdata->lock);

	ret = sn65dsi83_check_status(pdata);
	if (ret < 0)
		DRM_DEV_ERROR(pdata->dev,
			      "failed to check status, %d\n", ret);
	else if (ret > 0)
		DRM_DEV_ERROR(pdata->dev,
			      "status check: error(s) are detected, 0x%02x\n",
			      ret);
	else
		DRM_DEV_INFO(pdata->dev,
			     "status check: success - error(s) are not detected\n");

	schedule_delayed_work(&pdata->cfg_poll_work,
			      msecs_to_jiffies(SN65DSI83_CFG_POLL_DELAY_MS));

	mutex_unlock(&pdata->lock);
}

static enum drm_mode_status
sn65dsi83_bridge_mode_valid(struct drm_bridge *bridge,
			    const struct drm_display_mode *mode)
{
	return MODE_OK;
}

static void sn65dsi83_bridge_disable(struct drm_bridge *bridge)
{
	struct sn65dsi83 *pdata = bridge_to_sn65dsi83(bridge);
	int ret;

	DRM_DEV_INFO(pdata->dev, "disable bridge %s\n",
		     pdata->display_mode->name);

	cancel_delayed_work_sync(&pdata->cfg_poll_work);

	mutex_lock(&pdata->lock);

	pdata->display_mode = NULL;
	pdata->bridge_mode = NULL;

	ret = sn65dsi83_disable(pdata);
	if (ret)
		DRM_DEV_ERROR(pdata->dev, "failed to disable bridge, %d\n",
			      ret);

	mutex_unlock(&pdata->lock);
}

static void sn65dsi83_bridge_mode_set(struct drm_bridge *bridge,
				      struct drm_display_mode *mode,
				      struct drm_display_mode *adjusted_mode)
{
	struct sn65dsi83 *pdata = bridge_to_sn65dsi83(bridge);
	struct sn65dsi83_mode *bridge_mode = pdata->mode_data;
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

static const struct drm_bridge_funcs sn65dsi83_bridge_funcs = {
	.attach = sn65dsi83_bridge_attach,
	.enable = sn65dsi83_bridge_enable,
	.post_enable = sn65dsi83_bridge_post_enable,
	.mode_valid = sn65dsi83_bridge_mode_valid,
	.disable = sn65dsi83_bridge_disable,
	.mode_set = sn65dsi83_bridge_mode_set,
};

static void sn65dsi83_init_mode_data(struct sn65dsi83_mode *mode_data,
				     const char *mode_name,
				     u32 hdisplay, u32 vdisplay)
{
	mode_data->name = mode_name;

	mode_data->hdisplay = hdisplay;
	mode_data->vdisplay = vdisplay;

	mode_data->hs_clk_src = SN65DSI83_NOT_CONFIGURED;
	mode_data->cha_sync_delay = SN65DSI83_NOT_CONFIGURED;
	mode_data->cha_dsi_lanes_num = SN65DSI83_NOT_CONFIGURED;
	mode_data->cha_bpp = SN65DSI83_NOT_CONFIGURED;
	mode_data->hs_polarity = SN65DSI83_NOT_CONFIGURED;
	mode_data->vs_polarity = SN65DSI83_NOT_CONFIGURED;
}

static int sn65dsi83_read_mode_data_prop(struct sn65dsi83 *pdata,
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
			value = SN65DSI83_NOT_CONFIGURED;
		} else {
			DRM_DEV_ERROR(pdata->dev,
				      "%s mode: failed to read %s property, %d\n",
				      mode_data_name, prop_name, ret);
			return ret;
		}
	}

	if (value == SN65DSI83_NOT_CONFIGURED) {
		if (def_value == SN65DSI83_NOT_CONFIGURED) {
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

static int sn65dsi83_parse_mode_data(struct sn65dsi83 *pdata,
				     struct sn65dsi83_mode *mode_data,
				     const struct device_node *np)
{
	struct sn65dsi83_mode *def_mode_data = pdata->mode_data;
	const char *prop_name;
	int ret;

	prop_name = "hs-clk-src";
	ret = sn65dsi83_read_mode_data_prop(pdata, mode_data->name,
					    np, prop_name,
					    def_mode_data->hs_clk_src,
					    &mode_data->hs_clk_src);
	if (ret)
		return ret;

	if (mode_data->hs_clk_src != SN65DSI83_NOT_CONFIGURED) {
		if (mode_data->hs_clk_src != SN65DSI83_REFCLK &&
		    mode_data->hs_clk_src != SN65DSI83_CHACLK) {
			DRM_DEV_ERROR(pdata->dev,
				      "%s mode: invalid %s property value 0x%02x\n",
				      mode_data->name, prop_name,
				      mode_data->hs_clk_src);
			return -EINVAL;
		}

		dev_dbg(pdata->dev, "%s mode: %s = 0x%02x (%s)\n",
			mode_data->name, prop_name, mode_data->hs_clk_src,
			mode_data->hs_clk_src == SN65DSI83_REFCLK ?
			"REFCLK" : "CHACLK");
	} else {
		dev_dbg(pdata->dev, "%s mode: %s is not configured\n",
			mode_data->name, prop_name);
	}

	if (mode_data->hs_clk_src == SN65DSI83_REFCLK &&
	    pdata->refclk_freq_hz == SN65DSI83_NOT_CONFIGURED) {
		DRM_DEV_ERROR(pdata->dev,
			      "%s mode: invalid configuration - REFCLK frequency is not configured\n",
			      mode_data->name);
		return -EINVAL;
	}

	prop_name = "cha-sync-delay";
	ret = sn65dsi83_read_mode_data_prop(pdata, mode_data->name,
					    np, prop_name,
					    def_mode_data->cha_sync_delay,
					    &mode_data->cha_sync_delay);
	if (ret)
		return ret;

	if (mode_data->cha_sync_delay != SN65DSI83_NOT_CONFIGURED) {
		if (mode_data->cha_sync_delay < SN65DSI83_CHA_SYNC_DELAY_MIN ||
		    mode_data->cha_sync_delay > SN65DSI83_CHA_SYNC_DELAY_MAX) {
			DRM_DEV_ERROR(pdata->dev,
				      "%s mode: invalid %s property value %u\n",
				      mode_data->name, prop_name,
				      mode_data->cha_sync_delay);
			return -EINVAL;
		}

		dev_dbg(pdata->dev, "%s mode: %s = 0x%03x (%u)\n",
			mode_data->name, prop_name, mode_data->cha_sync_delay,
			mode_data->cha_sync_delay);
	} else {
		dev_dbg(pdata->dev, "%s mode: %s is not configured\n",
			mode_data->name, prop_name);
	}

	prop_name = "cha-dsi-lanes-num";
	ret = sn65dsi83_read_mode_data_prop(pdata, mode_data->name,
					    np, prop_name,
					    def_mode_data->cha_dsi_lanes_num,
					    &mode_data->cha_dsi_lanes_num);
	if (ret)
		return ret;

	if (mode_data->cha_dsi_lanes_num != SN65DSI83_NOT_CONFIGURED) {
		if (mode_data->cha_dsi_lanes_num <
		    SN65DSI83_CHA_DSI_LANES_NUM_MIN ||
		    mode_data->cha_dsi_lanes_num >
		    SN65DSI83_CHA_DSI_LANES_NUM_MAX) {
			DRM_DEV_ERROR(pdata->dev,
				      "%s mode: invalid %s property value %u\n",
				      mode_data->name, prop_name,
				      mode_data->cha_dsi_lanes_num);
			return -EINVAL;
		}

		dev_dbg(pdata->dev, "%s mode: %s = %u\n",
			mode_data->name, prop_name,
			mode_data->cha_dsi_lanes_num);
	} else {
		dev_dbg(pdata->dev, "%s mode: %s is not configured\n",
			mode_data->name, prop_name);
	}

	prop_name = "cha-bpp";
	ret = sn65dsi83_read_mode_data_prop(pdata, mode_data->name,
					    np, prop_name,
					    def_mode_data->cha_bpp,
					    &mode_data->cha_bpp);
	if (ret)
		return ret;

	if (mode_data->cha_bpp != SN65DSI83_NOT_CONFIGURED) {
		if (mode_data->cha_bpp != 18 && mode_data->cha_bpp != 24) {
			DRM_DEV_ERROR(pdata->dev,
				      "%s mode: invalid %s property value %u\n",
				      mode_data->name, prop_name,
				      mode_data->cha_bpp);
			return -EINVAL;
		}

		dev_dbg(pdata->dev, "%s mode: %s = %u\n",
			mode_data->name, prop_name, mode_data->cha_bpp);
	} else {
		dev_dbg(pdata->dev, "%s mode: %s is not configured\n",
			mode_data->name, prop_name);
	}

	prop_name = "hs-polarity";
	ret = sn65dsi83_read_mode_data_prop(pdata, mode_data->name,
					    np, prop_name,
					    def_mode_data->hs_polarity,
					    &mode_data->hs_polarity);
	if (ret)
		return ret;

	if (mode_data->hs_polarity != SN65DSI83_NOT_CONFIGURED) {
		if (mode_data->hs_polarity != SN65DSI83_POS_POL &&
		    mode_data->hs_polarity != SN65DSI83_NEG_POL) {
			DRM_DEV_ERROR(pdata->dev,
				      "%s mode: invalid %s property value 0x%02x\n",
				      mode_data->name, prop_name,
				      mode_data->hs_polarity);
			return -EINVAL;
		}

		dev_dbg(pdata->dev, "%s mode: %s = 0x%02x (%s)\n",
			mode_data->name, prop_name, mode_data->hs_polarity,
			mode_data->hs_polarity == SN65DSI83_POS_POL ?
			"positive" : "negative");
	} else {
		dev_dbg(pdata->dev, "%s mode: %s is not configured\n",
			mode_data->name, prop_name);
	}

	prop_name = "vs-polarity";
	ret = sn65dsi83_read_mode_data_prop(pdata, mode_data->name,
					    np, prop_name,
					    def_mode_data->vs_polarity,
					    &mode_data->vs_polarity);
	if (ret)
		return ret;

	if (mode_data->vs_polarity != SN65DSI83_NOT_CONFIGURED) {
		if (mode_data->vs_polarity != SN65DSI83_POS_POL &&
		    mode_data->vs_polarity != SN65DSI83_NEG_POL) {
			DRM_DEV_ERROR(pdata->dev,
				      "%s mode: invalid %s property value 0x%02x\n",
				      mode_data->name, prop_name,
				      mode_data->vs_polarity);
			return -EINVAL;
		}

		dev_dbg(pdata->dev, "%s mode: %s = 0x%02x (%s)\n",
			mode_data->name, prop_name, mode_data->vs_polarity,
			mode_data->vs_polarity == SN65DSI83_POS_POL ?
			"positive" : "negative");
	} else {
		dev_dbg(pdata->dev, "%s mode: %s is not configured\n",
			mode_data->name, prop_name);
	}

	return ret;
}

static int sn65dsi83_parse_dt(struct sn65dsi83 *pdata)
{
	const char *node_name, *prop_name;
	struct device_node *root_np, *np;
	struct sn65dsi83_mode *mode_data;
	u32 mode[SN65DSI83_MODE_PROP_SIZE];
	int ret = 0;

	prop_name = "refclk-freq-hz";
	ret = of_property_read_u32(pdata->dev->of_node, prop_name,
				   &pdata->refclk_freq_hz);
	if (ret) {
		if (ret == -EINVAL) {
			ret = 0;
			pdata->refclk_freq_hz = SN65DSI83_NOT_CONFIGURED;
		} else {
			DRM_DEV_ERROR(pdata->dev,
				      "failed to read %s property, %d\n",
				      prop_name, ret);
			return ret;
		}
	}

	if (pdata->refclk_freq_hz == 0)
		pdata->refclk_freq_hz = SN65DSI83_NOT_CONFIGURED;

	if (pdata->refclk_freq_hz != SN65DSI83_NOT_CONFIGURED) {
		if (pdata->refclk_freq_hz < SN65DSI83_REFCLK_MIN ||
		    pdata->refclk_freq_hz > SN65DSI83_REFCLK_MAX) {
			DRM_DEV_ERROR(pdata->dev,
				      "invalid %s property value %u Hz\n",
				      prop_name, pdata->refclk_freq_hz);
			return -EINVAL;
		}
		dev_dbg(pdata->dev, "%s = %u Hz\n", prop_name,
			pdata->refclk_freq_hz);
	} else {
		dev_dbg(pdata->dev, "%s is not configured\n",  prop_name);
	}

	/* The first element of bridge mode data is always exist and contains
	 * the default mode configuration.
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
					sizeof(struct sn65dsi83_mode) *
					pdata->mode_data_sz,
					GFP_KERNEL);
	if (!pdata->mode_data) {
		ret = -ENOMEM;
		goto out_node_put;
	}

	dev_dbg(pdata->dev, "parse %s\n", pdata->dev->of_node->full_name);

	mode_data = pdata->mode_data;
	sn65dsi83_init_mode_data(mode_data, "default",
				 SN65DSI83_NOT_CONFIGURED,
				 SN65DSI83_NOT_CONFIGURED);

	ret = sn65dsi83_parse_mode_data(pdata, pdata->mode_data,
					pdata->dev->of_node);
	if (ret)
		goto out_node_put;

	for_each_child_of_node(root_np, np) {
		dev_dbg(pdata->dev, "parse %s\n", np->full_name);

		prop_name = "mode";
		ret = of_property_read_u32_array(np, prop_name, mode,
						 SN65DSI83_MODE_PROP_SIZE);
		if (ret) {
			DRM_DEV_ERROR(pdata->dev,
				      "%s: failed to read %s property, %d\n",
				      np->name, prop_name, ret);
			goto out_node_put;
		}

		mode_data++;
		sn65dsi83_init_mode_data(mode_data, np->name,
					 mode[SN65DSI83_MODE_PROP_HDISPLAY],
					 mode[SN65DSI83_MODE_PROP_VDISPLAY]);

		ret = sn65dsi83_parse_mode_data(pdata, mode_data, np);
		if (ret)
			goto out_node_put;
	}

out_node_put:
	of_node_put(root_np);

	return ret;
}

static int sn65dsi83_probe(struct i2c_client *client,
			   const struct i2c_device_id *id)
{
	struct sn65dsi83 *pdata;
	struct drm_bridge *panel_bridge;
	struct drm_panel *panel;
	int ret;

	dev_dbg(&client->dev, "probe\n");

	if (!i2c_check_functionality(client->adapter, I2C_FUNC_I2C)) {
		DRM_DEV_ERROR(&client->dev, "device does not support I2C\n");
		return -ENODEV;
	}

	pdata = devm_kzalloc(&client->dev, sizeof(struct sn65dsi83),
			     GFP_KERNEL);
	if (!pdata)
		return -ENOMEM;

	pdata->dev = &client->dev;
	i2c_set_clientdata(client, pdata);

	ret = drm_of_find_panel_or_bridge(pdata->dev->of_node,
					  SN65DSI83_LVDS_OUT, 0,
					  &panel, &panel_bridge);
	if (ret) {
		if (ret == -ENODEV)
			DRM_DEV_INFO(pdata->dev,
				     "connected panel or bridge device is not specified\n");
		else
			return ret;
	} else {
		if (panel) {
			panel_bridge =
				drm_panel_bridge_add(panel,
						     DRM_MODE_CONNECTOR_LVDS);
			if (IS_ERR(panel_bridge)) {
				ret = PTR_ERR(panel_bridge);
				DRM_DEV_ERROR(pdata->dev,
					      "failed to add panel bridge, %d\n",
					      ret);
				return ret;
			}
		}

		pdata->panel_bridge = panel_bridge;

		if (!pdata->panel_bridge)
			return -EPROBE_DEFER;
	}

	pdata->regmap =
		devm_regmap_init_i2c(client, &sn65dsi83_bridge_regmap_config);
	if (IS_ERR(pdata->regmap)) {
		ret = PTR_ERR(pdata->regmap);
		DRM_DEV_ERROR(pdata->dev, "failed to init regmap, %d\n", ret);
		return ret;
	}

	ret = sn65dsi83_parse_dt(pdata);
	if (ret) {
		DRM_DEV_ERROR(pdata->dev, "failed parse DT, %d\n", ret);
		return ret;
	}

	pdata->enable_gpio = devm_gpiod_get(pdata->dev, "enable",
					    GPIOD_OUT_LOW);
	if (IS_ERR(pdata->enable_gpio)) {
		ret = PTR_ERR(pdata->enable_gpio);
		DRM_DEV_ERROR(pdata->dev,
			      "failed to get enable gpio from DT, %d\n", ret);
		return ret;
	}

	mutex_init(&pdata->lock);

	INIT_DELAYED_WORK(&pdata->cfg_poll_work, sn65dsi83_cfg_poll_work);

	pdata->bridge.funcs = &sn65dsi83_bridge_funcs;
	pdata->bridge.of_node = pdata->dev->of_node;

	ret = drm_bridge_add(&pdata->bridge);
	if (ret) {
		DRM_DEV_ERROR(pdata->dev, "failed to add bridge, %d\n", ret);
		goto out_mutex_destroy;
	}

	return 0;

out_mutex_destroy:
	mutex_destroy(&pdata->lock);

	return ret;
}

static int sn65dsi83_remove(struct i2c_client *client)
{
	struct sn65dsi83 *pdata = i2c_get_clientdata(client);
	int ret;

	if (!pdata)
		return -EINVAL;

	ret = sn65dsi83_disable(pdata);

	drm_bridge_remove(&pdata->bridge);

	mutex_destroy(&pdata->lock);

	return ret;
}

static const struct i2c_device_id sn65dsi83_i2c_ids[] = {
	{"sn65dsi83", 0},
	{}
};
MODULE_DEVICE_TABLE(i2c, sn65dsi83_i2c_ids);

static const struct of_device_id sn65dsi83_of_ids[] = {
	{.compatible = "ti,sn65dsi83",},
	{}
};
MODULE_DEVICE_TABLE(of, sn65dsi83_of_ids);

static struct i2c_driver sn65dsi83_driver = {
	.driver = {
		.name = "sn65dsi83",
		.of_match_table = sn65dsi83_of_ids,
	},
	.id_table = sn65dsi83_i2c_ids,
	.probe = sn65dsi83_probe,
	.remove	= sn65dsi83_remove,
};
module_i2c_driver(sn65dsi83_driver);

MODULE_AUTHOR("Mitsubishi Electric Corp.");
MODULE_DESCRIPTION("TI sn65dsi83 DSI to oLDI bridge driver");
MODULE_LICENSE("GPL v2");
