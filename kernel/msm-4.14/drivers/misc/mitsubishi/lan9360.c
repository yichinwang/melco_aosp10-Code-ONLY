// SPDX-License-Identifier: GPL-2.0
/*
 * misc/mitsubishi/lan9360.c - LAN9360 Ethernet Endpoint GPIO
 *                             control module.
 *
 * Copyright (c) 2021 Mitsubishi Electric Corp.
 */

#include <linux/gpio/consumer.h>
#include <linux/kernel.h>
#include <linux/module.h>
#include <linux/pinctrl/consumer.h>
#include <linux/platform_device.h>

struct lan9360_data {
	struct device *dev;
	struct mutex lock; /* serialize gpio value set/get */

	struct gpio_desc *cfg_gpiod;
	struct gpio_desc *vbus_gpiod;
	struct gpio_desc *rst_n_gpiod;
};

#if CONFIG_PM_SLEEP
static int lan9360_suspend(struct device *dev)
{
	pinctrl_pm_select_sleep_state(dev);

	return 0;
}

static int lan9360_resume(struct device *dev)
{
	pinctrl_pm_select_default_state(dev);

	return 0;
}

static SIMPLE_DEV_PM_OPS(lan9360_pm_ops, lan9360_suspend, lan9360_resume);

#define LAN9360_PM_OPS (&lan9360_pm_ops)
#else
#define LAN9360_PM_OPS NULL
#endif /* CONFIG_PM_SLEEP */

static struct gpio_desc *lan9360_attr_to_gpiod(struct lan9360_data *pdata,
					       struct device_attribute *attr)
{
	if (!strcmp(attr->attr.name, "cfg"))
		return pdata->cfg_gpiod;
	else if (!strcmp(attr->attr.name, "vbus"))
		return pdata->vbus_gpiod;
	else if (!strcmp(attr->attr.name, "rst_n"))
		return pdata->rst_n_gpiod;

	return NULL;
}

static ssize_t lan9360_show(struct device *dev, struct device_attribute *attr,
			    char *buf)
{
	struct lan9360_data *pdata = dev_get_drvdata(dev);
	struct gpio_desc *gpiod;
	int ret;

	gpiod = lan9360_attr_to_gpiod(pdata, attr);
	if (!buf || !gpiod)
		return -EINVAL;

	ret = mutex_lock_interruptible(&pdata->lock);
	if (ret)
		return ret;

	ret = gpiod_get_value(gpiod);
	if (ret < 0) {
		dev_err(dev, "failed to get GPIO %d value, %d\n",
			desc_to_gpio(gpiod), ret);
		mutex_unlock(&pdata->lock);
		return ret;
	}

	mutex_unlock(&pdata->lock);

	ret = snprintf(buf, PAGE_SIZE, "%d\n", ret);

	return ret;
}

static ssize_t lan9360_store(struct device *dev, struct device_attribute *attr,
			     const char *buf, size_t count)
{
	struct lan9360_data *pdata = dev_get_drvdata(dev);
	struct gpio_desc *gpiod;
	bool val = false;
	int ret;

	gpiod = lan9360_attr_to_gpiod(pdata, attr);
	if (!buf || !gpiod)
		return -EINVAL;

	ret = kstrtobool(buf, &val);
	if (ret < 0)
		return ret;

	ret = mutex_lock_interruptible(&pdata->lock);
	if (ret)
		return ret;

	gpiod_set_value(gpiod, val ? 1 : 0);

	mutex_unlock(&pdata->lock);

	return count;
}

static DEVICE_ATTR(cfg, S_IWUSR | S_IRUGO, lan9360_show, lan9360_store);
static DEVICE_ATTR(vbus, S_IWUSR | S_IRUGO, lan9360_show, lan9360_store);
static DEVICE_ATTR(rst_n, S_IWUSR | S_IRUGO, lan9360_show, lan9360_store);

static struct attribute *lan9360_attrs[] = {
	&dev_attr_cfg.attr,
	&dev_attr_vbus.attr,
	&dev_attr_rst_n.attr,
	NULL,
};

ATTRIBUTE_GROUPS(lan9360);

static int lan9360_probe(struct platform_device *pdev)
{
	struct device *dev = &pdev->dev;
	struct lan9360_data *pdata;
	int ret;

	dev_info(dev, "LAN9360 Ethernet Endpoint GPIO control module\n");

	pdata = devm_kzalloc(dev, sizeof(struct lan9360_data), GFP_KERNEL);
	if (!pdata)
		return -ENOMEM;

	platform_set_drvdata(pdev, pdata);
	dev_set_drvdata(dev, pdata);
	pdata->dev = dev;

	mutex_init(&pdata->lock);

	pdata->cfg_gpiod = devm_gpiod_get(dev, "cfg", GPIOD_OUT_HIGH);
	if (IS_ERR(pdata->cfg_gpiod)) {
		ret = PTR_ERR(pdata->cfg_gpiod);
		dev_err(dev, "failed to get cfg gpio, %d\n", ret);
		goto select_sleep_state;
	}

	pdata->vbus_gpiod = devm_gpiod_get(dev, "vbus", GPIOD_OUT_HIGH);
	if (IS_ERR(pdata->vbus_gpiod)) {
		ret = PTR_ERR(pdata->vbus_gpiod);
		dev_err(dev, "failed to get cfg gpio, %d\n", ret);
		goto select_sleep_state;
	}

	pdata->rst_n_gpiod = devm_gpiod_get(dev, "rst-n", GPIOD_OUT_HIGH);
	if (IS_ERR(pdata->rst_n_gpiod)) {
		ret = PTR_ERR(pdata->rst_n_gpiod);
		dev_err(dev, "failed to get cfg gpio, %d\n", ret);
		goto select_sleep_state;
	}

	ret = sysfs_create_groups(&dev->kobj, lan9360_groups);
	if (ret < 0) {
		dev_err(dev, "failed to create sysfs group\n");
		goto select_sleep_state;
	}

	return 0;

select_sleep_state:
	pinctrl_pm_select_sleep_state(dev);

	mutex_destroy(&pdata->lock);

	return ret;
}

static const struct of_device_id of_lan9360_ids[] = {
	{ .compatible = "microchip,lan9360" },
	{},
};

static struct platform_driver lan9360_driver = {
	.driver = {
		.name		= "microchip-lan9360",
		.of_match_table	= of_lan9360_ids,
		.pm		= LAN9360_PM_OPS,
	},
	.probe	= lan9360_probe,
	.remove	= NULL,
};
module_platform_driver(lan9360_driver);

MODULE_AUTHOR("Mitsubishi Electric Corp.");
MODULE_DESCRIPTION("LAN9360 Ethernet Endpoint GPIO control module");
MODULE_LICENSE("GPL v2");
