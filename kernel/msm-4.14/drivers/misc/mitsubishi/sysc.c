// SPDX-License-Identifier: GPL-2.0
/*
 * misc/mitsubishi/sysc.c - Mitsubishi system control module
 *
 * Copyright (c) 2019-2020 Mitsubishi Electric Corp.
 */

#include <linux/gpio/consumer.h>
#include <linux/kernel.h>
#include <linux/module.h>
#include <linux/of.h>
#include <linux/pinctrl/consumer.h>
#include <linux/platform_device.h>
#include <linux/regulator/consumer.h>

#define HWID_DT_VARIANT		0
#define HWID_DT_VERSION		1
#define HWID_DT_COUNT		2

#define HWID_VARIANT_MASK	0x3f
#define HWID_VARIANT_SHIFT	0

#define HWID_VERSION_MASK	0x0f
#define HWID_VERSION_SHIFT	6

#define HWID_VARIANT(hwid) \
	(((hwid) >> HWID_VARIANT_SHIFT) & HWID_VARIANT_MASK)

#define HWID_VERSION(hwid) \
	(((hwid) >> HWID_VERSION_SHIFT) &  HWID_VERSION_MASK)

#define HWID(variant, version) \
	(((variant) & HWID_VARIANT_MASK) << HWID_VARIANT_SHIFT | \
	 ((version) & HWID_VERSION_MASK) << HWID_VERSION_SHIFT)

static char *me_devinfo_disp = NULL;
module_param_named(me_devinfo_disp, me_devinfo_disp, charp, 0444);
MODULE_PARM_DESC(me_devinfo_disp,
		 "Display configuration read from me-devinfo by bootloader");

struct mitsubishi_sysc_supply {
	const char *name;
	struct regulator *regulator;
	struct list_head list;
};

struct mitsubishi_sysc_data {
	struct device *dev;
	u32 raw_hwid;
	u32 hwid;
	struct gpio_desc *wlan_bt_ant_switch_gpio;

	struct list_head supplies;
};

#if CONFIG_PM_SLEEP
static int mitsubishi_sysc_suspend(struct device *dev)
{
	struct mitsubishi_sysc_data *mbi = dev_get_drvdata(dev);
	struct mitsubishi_sysc_supply *supply, *next;
	int res;

	gpiod_set_value(mbi->wlan_bt_ant_switch_gpio, 0);

	list_for_each_entry_safe(supply, next, &mbi->supplies, list) {
		res = regulator_disable(supply->regulator);
		if (res)
			dev_warn(dev, "unable to disable '%s'\n",
							supply->name);
	}

	pinctrl_pm_select_sleep_state(dev);

	return 0;
}

static int mitsubishi_sysc_resume(struct device *dev)
{
	struct mitsubishi_sysc_data *mbi = dev_get_drvdata(dev);
	struct mitsubishi_sysc_supply *supply, *next;
	int res;

	pinctrl_pm_select_default_state(dev);
	gpiod_set_value(mbi->wlan_bt_ant_switch_gpio, 1);

	list_for_each_entry_safe(supply, next, &mbi->supplies, list) {
		res = regulator_enable(supply->regulator);
		if (res)
			dev_warn(dev, "unable to enable '%s'\n",
							supply->name);
	}

	return 0;
}

static SIMPLE_DEV_PM_OPS(mitsubishi_sysc_pm_ops, mitsubishi_sysc_suspend,
			 mitsubishi_sysc_resume);

#define MITSUBISHI_SYSC_PM_OPS (&mitsubishi_sysc_pm_ops)
#else
#define MITSUBISHI_SYSC_PM_OPS NULL
#endif /* CONFIG_PM_SLEEP */

static ssize_t raw_hwid_show(struct device *dev, struct device_attribute *attr,
			     char *buf)
{
	struct mitsubishi_sysc_data *mbi = dev_get_drvdata(dev);

	return snprintf(buf, PAGE_SIZE, "0x%03x\n", mbi->raw_hwid);
}
static DEVICE_ATTR_RO(raw_hwid);

static ssize_t hwid_show(struct device *dev, struct device_attribute *attr,
			 char *buf)
{
	struct mitsubishi_sysc_data *mbi = dev_get_drvdata(dev);

	return snprintf(buf, PAGE_SIZE, "0x%03x\n", mbi->hwid);
}
static DEVICE_ATTR_RO(hwid);

static struct attribute *mitsubishi_sysc_attrs[] = {
	&dev_attr_raw_hwid.attr,
	&dev_attr_hwid.attr,
	NULL,
};

ATTRIBUTE_GROUPS(mitsubishi_sysc);

static int mitsubishi_sysc_supplies_init(struct mitsubishi_sysc_data *mbi)
{
	struct device *dev;
	struct mitsubishi_sysc_supply *supply, *next;
	long num_supplies;
	int idx;
	int res;
	if (!mbi || !mbi->dev)
		return -EINVAL;
	INIT_LIST_HEAD(&mbi->supplies);
	dev = mbi->dev;
	if (!of_find_property(dev->of_node, "on-demand-supply-names", NULL))
		return 0;
	num_supplies = of_property_count_strings(dev->of_node,
						"on-demand-supply-names");
	if (IS_ERR_VALUE(num_supplies))
		return 0;
	/* Populate supplies to manage */
	for (idx = 0; idx < num_supplies; idx++) {
		supply = devm_kzalloc(dev,
				sizeof(struct mitsubishi_sysc_supply),
				GFP_KERNEL);
		if (!supply) {
			res = -ENOMEM;
			goto abort;
		}

		res = of_property_read_string_index(dev->of_node,
				"on-demand-supply-names", idx, &supply->name);
		if (res) {
			dev_err(dev, "unable to read from '%s'\n",
						"on-demand-supply-names");
			devm_kfree(dev, supply);
			goto abort;
		}
		supply->regulator = devm_regulator_get(dev, supply->name);
		if (IS_ERR(supply->regulator)) {
			dev_err(dev, "unable to get '%s'\n", supply->name);
			devm_kfree(dev, supply);
			continue;
		}
		list_add_tail(&supply->list, &mbi->supplies);
		dev_dbg(dev, "%s-supply added\n", supply->name);
	}
	/* Turn on all supplies */
	list_for_each_entry_safe(supply, next, &mbi->supplies, list) {
		res = regulator_enable(supply->regulator);
		if (res) {
			dev_err(dev, "%s-supply is not available\n",
							supply->name);
			list_del(&supply->list);
			devm_kfree(dev, supply);
		}
	}
	return 0;
abort:
	list_for_each_entry_safe(supply, next, &mbi->supplies, list) {
		list_del(&supply->list);
		devm_kfree(dev, supply);
	}
	return res;
}

static int mitsubishi_sysc_probe(struct platform_device *pdev)
{
	struct device *dev = &pdev->dev;
	struct device_node *root;
	struct gpio_descs *hwid_gpios;
	struct mitsubishi_sysc_data *mbi;
	u32 hwid_dt[HWID_DT_COUNT];
	char *prop_name;
	int bit, val;
	int ret;

	dev_info(dev, "Mitsubishi SYSC Module\n");

	mbi = devm_kzalloc(dev, sizeof(struct mitsubishi_sysc_data),
			   GFP_KERNEL);
	if (!mbi)
		return -ENOMEM;

	platform_set_drvdata(pdev, mbi);
	dev_set_drvdata(dev, mbi);
	mbi->dev = dev;

	ret = mitsubishi_sysc_supplies_init(mbi);
	if (ret < 0)
		goto free_data;

	hwid_gpios = devm_gpiod_get_array(dev, "hwid", GPIOD_IN);
	if (IS_ERR(hwid_gpios)) {
		ret = PTR_ERR(hwid_gpios);
		dev_err(dev, "failed to get hwid gpios, %d\n", ret);
		goto select_sleep_state;
	}

	if (hwid_gpios->ndescs > 16) {
		dev_err(dev, "hwid is too large\n");
		ret = -EINVAL;
		goto select_sleep_state;
	}

	for (bit = 0; bit < hwid_gpios->ndescs; bit++) {
		val = !!gpiod_get_value_cansleep(hwid_gpios->desc[bit]);
		mbi->raw_hwid |= (val << bit);
	}

	dev_info(dev, "raw hwid: 0x%03x (variant: 0x%03x, sample version: 0x%03x)\n",
		 mbi->raw_hwid, HWID_VARIANT(mbi->raw_hwid),
		 HWID_VERSION(mbi->raw_hwid));

	root = of_find_node_by_path("/");
	if (root) {
		prop_name = "mitsubishi,hwid";
		ret = of_property_read_u32_array(root, prop_name, hwid_dt,
						 HWID_DT_COUNT);
		if (ret) {
			dev_err(dev, "failed to read %s\n", prop_name);
			goto select_sleep_state;
		}

		mbi->hwid = HWID(hwid_dt[HWID_DT_VARIANT],
				 hwid_dt[HWID_DT_VERSION]);

		dev_info(dev, "hwid: 0x%03x (variant: 0x%03x, sample version: 0x%03x)\n",
			 mbi->hwid, hwid_dt[HWID_DT_VARIANT],
			 hwid_dt[HWID_DT_VERSION]);
	}

	if (me_devinfo_disp)
		dev_info(dev, "me-devinfo: display configuration: %s\n",
			 me_devinfo_disp);
	else
		dev_info(dev, "me-devinfo: display configuration is unknown\n");

	mbi->wlan_bt_ant_switch_gpio =
		devm_gpiod_get(&pdev->dev, "wlan-bt-ant-switch", GPIOD_OUT_LOW);
	if (IS_ERR(mbi->wlan_bt_ant_switch_gpio)) {
		ret = PTR_ERR(mbi->wlan_bt_ant_switch_gpio);
		dev_err(dev, "failed to get wlan/bt antenna switch gpio, %d\n",
			ret);
		goto select_sleep_state;
	}

	ret = sysfs_create_groups(&dev->kobj, mitsubishi_sysc_groups);
	if (ret < 0) {
		dev_err(dev, "failed to create sysfs group\n");
		goto select_sleep_state;
	}

	gpiod_set_value(mbi->wlan_bt_ant_switch_gpio, 1);

	return 0;

free_data:
	devm_kfree(dev, mbi);
select_sleep_state:
	pinctrl_pm_select_sleep_state(dev);

	return ret;
}

static const struct of_device_id of_mitsubishi_sysc_ids[] = {
	{ .compatible = "mitsubishi,sysc" },
	{},
};

static struct platform_driver mitsubishi_sysc_driver = {
	.driver = {
		.name		= "mitsubishi-sysc",
		.of_match_table	= of_mitsubishi_sysc_ids,
		.pm		= MITSUBISHI_SYSC_PM_OPS,
	},
	.probe	= mitsubishi_sysc_probe,
	.remove	= NULL,
};
module_platform_driver(mitsubishi_sysc_driver);

MODULE_AUTHOR("Mitsubishi Electric Corp.");
MODULE_DESCRIPTION("Mitsubishi system control module");
MODULE_LICENSE("GPL v2");
