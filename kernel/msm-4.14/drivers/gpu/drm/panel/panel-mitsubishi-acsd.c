// SPDX-License-Identifier: GPL-2.0
/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

/*#define DEBUG*/

#include <linux/delay.h>
#include <linux/gpio/consumer.h>
#include <linux/interrupt.h>
#include <linux/irq.h>
#include <linux/module.h>
#include <linux/of_platform.h>
#include <linux/platform_device.h>
#include <linux/sysfs.h>

#include <drm/drm_panel.h>

#define MAX_PANEL_EN_DELAY_MS	500
#define MAX_PANEL_DIS_DELAY_MS	500

#define MIN_RECOVERY_DELAY_MS	1000
#define MAX_RECOVERY_DELAY_MS	20000

struct panel_acsd {
	struct device *dev;
	struct mutex lock; /* Serialize device operations */

	struct gpio_desc *backlight_gpio;
	u32 post_enable_delay_ms;
	u32 pre_disable_delay_ms;

	struct gpio_desc *standby_gpio;
	u32 enable_delay_ms;
	u32 disable_delay_ms;

	struct gpio_desc *error_gpio;
	int error_irq;
	bool error_detected;

	struct gpio_desc *det_disp_size_gpio;
	struct gpio_desc *det_disp_type_gpio;

	bool recovery_enabled;
	u32 recovery_delay_ms;
	struct delayed_work recovery_work;

	struct drm_panel panel;
};

static inline struct panel_acsd *to_panel_acsd(struct drm_panel *panel)
{
	return container_of(panel, struct panel_acsd, panel);
}

static void panel_acsd_handle_error(struct panel_acsd *pdata)
{
	if (gpiod_get_value(pdata->error_gpio))
		schedule_delayed_work(&pdata->recovery_work,
				msecs_to_jiffies(pdata->recovery_delay_ms));
	else
		cancel_delayed_work(&pdata->recovery_work);
}

static void panel_acsd_recovery_enable(struct panel_acsd *pdata)
{
	if (pdata->recovery_enabled || pdata->error_detected)
		return;

	panel_acsd_handle_error(pdata);
	enable_irq(pdata->error_irq);

	pdata->recovery_enabled = true;
}

static void panel_acsd_recovery_disable(struct panel_acsd *pdata)
{
	if (!pdata->recovery_enabled)
		return;

	disable_irq(pdata->error_irq);

	pdata->recovery_enabled = false;
}

static void panel_acsd_recovery_work(struct work_struct *work)
{
	struct panel_acsd *pdata =
		container_of(work, struct panel_acsd, recovery_work.work);

	char *envp[] = {"DISPLAY ERROR DETECTED", NULL};

	dev_info(pdata->dev,
		 "error recovery: disable panel and send notification\n");

	mutex_lock(&pdata->lock);

	gpiod_set_value(pdata->standby_gpio, 1);

	panel_acsd_recovery_disable(pdata);
	cancel_delayed_work(&pdata->recovery_work);

	pdata->error_detected = true;

	mutex_unlock(&pdata->lock);

	kobject_uevent_env(&pdata->dev->kobj, KOBJ_CHANGE, envp);
	sysfs_notify(&pdata->dev->kobj, NULL, "error");
}

static irqreturn_t panel_acsd_error_irq_thread(int irq, void *data)
{
	struct panel_acsd *pdata = data;

	mutex_lock(&pdata->lock);

	panel_acsd_handle_error(pdata);

	mutex_unlock(&pdata->lock);

	return IRQ_HANDLED;
}

static ssize_t error_show(struct device *dev, struct device_attribute *attr,
			  char *buf)
{
	struct panel_acsd *pdata = dev_get_drvdata(dev);
	ssize_t ret;

	ret = mutex_lock_interruptible(&pdata->lock);
	if (ret)
		return ret;

	ret = snprintf(buf, PAGE_SIZE, "%u\n", pdata->error_detected);

	mutex_unlock(&pdata->lock);

	return ret;
}
static DEVICE_ATTR_RO(error);

#if IS_ENABLED(CONFIG_MITSUBISHI_FIM)
static ssize_t det_disp_type_show(struct device *dev,
				  struct device_attribute *attr,
				  char *buf)
{
	struct panel_acsd *pdata = dev_get_drvdata(dev);
	ssize_t ret;

	ret = mutex_lock_interruptible(&pdata->lock);
	if (ret)
		return ret;

	if (pdata->det_disp_type_gpio)
		ret = snprintf(buf, PAGE_SIZE, "%u\n",
			       gpiod_get_value(pdata->det_disp_type_gpio));
	else
		ret = -EPERM;

	mutex_unlock(&pdata->lock);

	return ret;
}
static DEVICE_ATTR_RO(det_disp_type);
#endif

static struct attribute *panel_acsd_attrs[] = {
	&dev_attr_error.attr,
#if IS_ENABLED(CONFIG_MITSUBISHI_FIM)
	&dev_attr_det_disp_type.attr,
#endif
	NULL
};

ATTRIBUTE_GROUPS(panel_acsd);

static int panel_acsd_disable(struct drm_panel *panel)
{
	struct panel_acsd *pdata = to_panel_acsd(panel);

	dev_info(pdata->dev, "disable\n");

	mutex_lock(&pdata->lock);

	panel_acsd_recovery_disable(pdata);
	cancel_delayed_work_sync(&pdata->recovery_work);

	if (pdata->backlight_gpio)
		gpiod_set_value(pdata->backlight_gpio, 0);

	if (pdata->pre_disable_delay_ms != 0)
		msleep(pdata->pre_disable_delay_ms);

	gpiod_set_value(pdata->standby_gpio, 1);

	if (pdata->disable_delay_ms)
		msleep(pdata->disable_delay_ms);

	pinctrl_pm_select_sleep_state(pdata->dev);

	mutex_unlock(&pdata->lock);

	return 0;
}

static int panel_acsd_post_enable(struct drm_panel *panel)
{
	struct panel_acsd *pdata = to_panel_acsd(panel);

	dev_info(pdata->dev, "post enable\n");

	mutex_lock(&pdata->lock);

	pinctrl_pm_select_default_state(pdata->dev);

	if (pdata->enable_delay_ms)
		msleep(pdata->enable_delay_ms);

	gpiod_set_value(pdata->standby_gpio, 0);

	if (pdata->post_enable_delay_ms != 0)
		msleep(pdata->post_enable_delay_ms);

	if (pdata->backlight_gpio)
		gpiod_set_value(pdata->backlight_gpio, 1);

	pdata->error_detected = false;
	panel_acsd_recovery_enable(pdata);

	mutex_unlock(&pdata->lock);

	return 0;
}

static const struct drm_panel_funcs panel_acsd_funcs = {
	.disable = panel_acsd_disable,
	.post_enable = panel_acsd_post_enable,
};

static inline const char *panel_acsd_get_vendor(struct panel_acsd *pdata)
{
	struct gpio_desc *desc = pdata->det_disp_type_gpio;

	if (desc && !gpiod_get_value(desc))
		return "novatek";
	else
		return "himax";
}

static int panel_acsd_get_delay(struct panel_acsd *pdata, const char *prop,
				u32 *val)
{
	struct device_node *np;
	char *propname;
	const char *vendor;
	int ret;

	if (!pdata || !prop || prop[0] == '\0' || !val)
		return -EINVAL;

	np = pdata->dev->of_node;
	vendor = panel_acsd_get_vendor(pdata);

	propname = kasprintf(GFP_KERNEL, "%s,%s", vendor, prop);
	if (!propname)
		return -ENOMEM;

	if (of_find_property(np, propname, NULL))
		ret = of_property_read_u32(np, propname, val);
	else if (of_find_property(np, prop, NULL))
		ret = of_property_read_u32(np, prop, val);
	else
		ret = -ENODEV;

	kfree(propname);

	return ret;
}

static int panel_acsd_parse_dt(struct panel_acsd *pdata)
{
	char *prop_name;
	int ret;
	u32 val;
	u32 *dest;

	prop_name = "post-enable-delay-ms";
	dest = &pdata->post_enable_delay_ms;

	*dest = 0;
	ret = panel_acsd_get_delay(pdata, prop_name, &val);
	if (ret)
		dev_info(pdata->dev,
			 "%s is not found, using 0 ms as default\n",
			 prop_name);
	else
		*dest = min_t(u32, val, MAX_PANEL_EN_DELAY_MS);

	dev_dbg(pdata->dev, "%s %u\n", prop_name, *dest);

	prop_name = "pre-disable-delay-ms";
	dest = &pdata->pre_disable_delay_ms;

	*dest = 0;
	ret = panel_acsd_get_delay(pdata, prop_name, &val);
	if (ret)
		dev_info(pdata->dev,
			 "%s is not found, using 0 ms as default\n",
			 prop_name);
	else
		*dest = min_t(u32, val, MAX_PANEL_EN_DELAY_MS);

	dev_dbg(pdata->dev, "%s %u\n", prop_name, *dest);

	prop_name = "enable-delay-ms";
	dest = &pdata->enable_delay_ms;

	*dest = 0;
	ret = panel_acsd_get_delay(pdata, prop_name, &val);
	if (ret)
		dev_info(pdata->dev,
			 "%s is not found, using 0 ms as default\n",
			 prop_name);
	else
		*dest = min_t(u32, val, MAX_PANEL_EN_DELAY_MS);

	dev_dbg(pdata->dev, "%s %u\n", prop_name, *dest);

	prop_name = "disable-delay-ms";
	dest = &pdata->disable_delay_ms;

	*dest = 0;
	ret = panel_acsd_get_delay(pdata, prop_name, &val);
	if (ret)
		dev_info(pdata->dev,
			 "%s is not found, using 0 ms as default\n",
			 prop_name);
	else
		*dest = min_t(u32, val, MAX_PANEL_EN_DELAY_MS);

	dev_dbg(pdata->dev, "%s %u\n", prop_name, *dest);

	prop_name = "recovery-delay-ms";
	dest = &pdata->recovery_delay_ms;

	*dest = MIN_RECOVERY_DELAY_MS;
	ret = panel_acsd_get_delay(pdata, prop_name, &val);
	if (ret) {
		dev_info(pdata->dev,
			 "%s is not found, using %u ms as default\n",
			 prop_name, *dest);
	} else {
		u32 clamped = clamp_t(u32, val, MIN_RECOVERY_DELAY_MS,
				      MAX_RECOVERY_DELAY_MS);

		if (val != clamped)
			dev_warn(pdata->dev,
				 "%s value %d is not in %d - %d range, using %u ms as default\n",
				 prop_name, MIN_RECOVERY_DELAY_MS,
				 MAX_RECOVERY_DELAY_MS, *dest);
		else
			*dest = val;
	}

	dev_dbg(pdata->dev, "%s %u\n", prop_name, *dest);

	return 0;
}

static void panel_acsd_print_disp_size_type(struct panel_acsd *pdata)
{
	char *disp_size = "", *disp_type = "";

	if (pdata->det_disp_size_gpio) {
		if (gpiod_get_value(pdata->det_disp_size_gpio)) {
			disp_size = "7";
		} else {
			disp_size = "8.4";

			if (pdata->det_disp_type_gpio) {
				if (gpiod_get_value(pdata->det_disp_type_gpio))
					disp_type = "(Himax driver IC) ";
				else
					disp_type = "(Novatek driver IC) ";
			} else {
				dev_info(pdata->dev,
					 "display type detection is not supported\n");
			}
		}
		dev_info(pdata->dev,
			 "%s\" display %sis detected\n", disp_size, disp_type);
	} else {
		dev_info(pdata->dev,
			 "display size detection is not supported\n");
	}
}

static int panel_acsd_probe(struct platform_device *pdev)
{
	struct panel_acsd *pdata;
	int ret;

	dev_dbg(&pdev->dev, "probe\n");

	pdata = devm_kzalloc(&pdev->dev, sizeof(struct panel_acsd), GFP_KERNEL);
	if (!pdata)
		return -ENOMEM;

	pdata->dev = &pdev->dev;
	dev_set_drvdata(pdata->dev, pdata);

	pdata->standby_gpio = devm_gpiod_get(pdata->dev, "standby",
					     GPIOD_OUT_HIGH);
	if (IS_ERR(pdata->standby_gpio)) {
		dev_err(pdata->dev, "failed to get standby gpio from DT\n");
		ret = PTR_ERR(pdata->standby_gpio);
		return ret;
	}

	pdata->backlight_gpio = devm_gpiod_get(pdata->dev, "backlight",
					       GPIOD_OUT_LOW);
	if (IS_ERR(pdata->backlight_gpio)) {
		dev_info(pdata->dev,
			 "backlight control via gpio is not supported\n");
		pdata->backlight_gpio = NULL;
	}

	pdata->error_gpio = devm_gpiod_get(pdata->dev, "error", GPIOD_IN);
	if (IS_ERR(pdata->error_gpio)) {
		dev_err(pdata->dev, "failed to get error gpio from DT\n");
		ret = PTR_ERR(pdata->error_gpio);
		return ret;
	}

	pdata->det_disp_size_gpio =
		devm_gpiod_get_optional(pdata->dev, "det-disp-size", GPIOD_IN);
	if (IS_ERR(pdata->det_disp_size_gpio)) {
		ret = PTR_ERR(pdata->det_disp_size_gpio);
		dev_err(pdata->dev,
			"failed to get det-disp-size gpio from DT\n");
		return ret;
	}

	pdata->det_disp_type_gpio =
		devm_gpiod_get_optional(pdata->dev, "det-disp-type", GPIOD_IN);
	if (IS_ERR(pdata->det_disp_type_gpio)) {
		ret = PTR_ERR(pdata->det_disp_type_gpio);
		dev_err(pdata->dev,
			"failed to get det-disp-type gpio from DT\n");
		return ret;
	}

	panel_acsd_print_disp_size_type(pdata);

	ret = panel_acsd_parse_dt(pdata);
	if (ret) {
		dev_err(pdata->dev, "failed to parse DT\n");
		return ret;
	}

	mutex_init(&pdata->lock);

	pdata->error_irq = gpiod_to_irq(pdata->error_gpio);
	if (pdata->error_irq < 0) {
		ret = pdata->error_irq;
		dev_err(pdata->dev, "failed to get error irq, %d\n",
			pdata->error_irq);
		goto out_mutex_destroy;
	}

	/* Request IRQ and keep it disabled */
	irq_set_status_flags(pdata->error_irq, IRQ_NOAUTOEN);
	ret = devm_request_threaded_irq(pdata->dev, pdata->error_irq,
					NULL, panel_acsd_error_irq_thread,
					IRQF_TRIGGER_FALLING |
					IRQF_TRIGGER_RISING |
					IRQF_ONESHOT,
					pdev->name, pdata);
	if (ret) {
		dev_err(pdata->dev, "failed request irq\n");
		goto out_mutex_destroy;
	}

	INIT_DELAYED_WORK(&pdata->recovery_work, panel_acsd_recovery_work);

	ret = sysfs_create_groups(&pdata->dev->kobj, panel_acsd_groups);
	if (ret) {
		dev_err(pdata->dev, "failed to create sysfs group %s, %d\n",
			panel_acsd_group.name, ret);
		goto out_mutex_destroy;
	}

	drm_panel_init(&pdata->panel);

	pdata->panel.dev = pdata->dev;
	pdata->panel.funcs = &panel_acsd_funcs;

	ret = drm_panel_add(&pdata->panel);
	if (ret < 0)
		goto out_sysfs_remove_groups;

	return 0;

out_sysfs_remove_groups:
	sysfs_remove_groups(&pdata->dev->kobj, panel_acsd_groups);

out_mutex_destroy:
	mutex_destroy(&pdata->lock);

	return ret;
}

static int panel_acsd_remove(struct platform_device *pdev)
{
	struct panel_acsd *pdata = dev_get_drvdata(&pdev->dev);

	panel_acsd_disable(&pdata->panel);

	drm_panel_detach(&pdata->panel);
	drm_panel_remove(&pdata->panel);

	sysfs_remove_groups(&pdata->dev->kobj, panel_acsd_groups);

	mutex_destroy(&pdata->lock);

	return 0;
}

static const struct of_device_id panel_acsd_of_table[] = {
	{ .compatible = "mitsubishi,acsd-panel", },
	{  },
};

MODULE_DEVICE_TABLE(of, panel_acsd_of_table);

static struct platform_driver panel_acsd_driver = {
	.driver = {
		.name = "mitsubishi-acsd-panel",
		.of_match_table = panel_acsd_of_table,
	},

	.probe = panel_acsd_probe,
	.remove = panel_acsd_remove,
};

module_platform_driver(panel_acsd_driver);

MODULE_AUTHOR("Mitsubishi Electric Corp.");
MODULE_DESCRIPTION("Mitsubishi ACSD panel module");
MODULE_LICENSE("GPL v2");
