// SPDX-License-Identifier: GPL-2.0
/*
 * misc/mitsubishi/vcpu-gpio.c - Mitsubishi VCPU GPIO communication module
 *
 * Copyright (c) 2021 Mitsubishi Electric Corp.
 */

#include <dt-bindings/misc/vcpu-gpio.h>
#include <linux/gpio/consumer.h>
#include <linux/delay.h>
#include <linux/interrupt.h>
#include <linux/kernel.h>
#include <linux/module.h>
#include <linux/of_gpio.h>
#include <linux/pinctrl/consumer.h>
#include <linux/platform_device.h>
#include <linux/suspend.h>
#include <linux/syscore_ops.h>
#include <linux/sysfs.h>
#include <misc/blk-kmsg-dump.h>

#define DUMP_REASON_WAKEUP "unexpected wakeup"
#define DUMP_REASON_SUSPENDING_TIMED_OUT "suspending timed out"

enum pm_state {
	PM_STATE_ACTIVE,
	PM_STATE_SLEEP,
	PM_STATE_SHUTDOWN,
	PM_STATE_COUNT
};

struct vcpu_gpio_data {
	struct device *dev;
	struct mutex lock; /* serialize gpio value set/get */

	struct device_attribute dev_attr;
	const char *name;
	const char *label;
	struct gpio_desc *gpiod;
	enum gpiod_flags gpiod_flags;
	int irq;

	int notify_event;
	bool is_wakeup_source;
	bool is_blk_kmsg_dump_trigger;
	const char *blk_kmsg_dump_reason;

	int pm_state[PM_STATE_COUNT];
};

struct vcpu_gpio_watchdog {
	bool nowayout;
	unsigned int timeout_sec;
	struct hrtimer hrtimer;
	struct notifier_block pm_nb;
};

struct vcpu_gpio_drvdata {
	struct device *dev;
	int ngpio;
	struct vcpu_gpio_data *vgdata;
	bool is_wakeup_source;
	unsigned int shutdown_state_post_delay_ms;

	struct work_struct kmsg_dump_work;
	struct wakeup_source *ws;
	const char *kmsg_dump_reason;

	bool use_watchdog;
	struct vcpu_gpio_watchdog watchdog;
};

static struct vcpu_gpio_drvdata *vcpu_gpio_drvdata;

static void vcpu_gpio_dump_kmsg(struct work_struct *work)
{
	struct vcpu_gpio_drvdata *drvdata =
		container_of(work, struct vcpu_gpio_drvdata, kmsg_dump_work);

	__pm_stay_awake(drvdata->ws);
	blk_kmsg_dump(drvdata->kmsg_dump_reason ?
				drvdata->kmsg_dump_reason : "unknown");
	drvdata->kmsg_dump_reason = NULL;
	__pm_relax(drvdata->ws);
}

static void vcpu_gpio_pm_state_set_value(enum pm_state state)
{
	struct vcpu_gpio_data *vgdata;
	int i;

	for (i = 0; i < vcpu_gpio_drvdata->ngpio; i++) {
		vgdata = &vcpu_gpio_drvdata->vgdata[i];
		if (vgdata->pm_state[state]) {
			if (vgdata->pm_state[state] == VCPU_GPIO_ASSERTED) {
				dev_info(vgdata->dev, "assert %s\n",
					 vgdata->name);
				gpiod_set_value(vgdata->gpiod, 1);
			} else {
				dev_info(vgdata->dev, "deassert %s\n",
					 vgdata->name);
				gpiod_set_value(vgdata->gpiod, 0);
			}
		}
	}
}

void vcpu_gpio_notify_shutdown(void)
{
	vcpu_gpio_pm_state_set_value(PM_STATE_SHUTDOWN);

	if (vcpu_gpio_drvdata->shutdown_state_post_delay_ms)
		mdelay(vcpu_gpio_drvdata->shutdown_state_post_delay_ms);
}
EXPORT_SYMBOL(vcpu_gpio_notify_shutdown);

static ssize_t vcpu_gpio_show(struct device *dev,
			      struct device_attribute *attr,
			      char *buf)
{
	struct vcpu_gpio_data *vgdata =
		container_of(attr, struct vcpu_gpio_data, dev_attr);
	int ret;

	ret = mutex_lock_interruptible(&vgdata->lock);
	if (ret)
		return ret;

	ret = gpiod_get_value(vgdata->gpiod);
	if (ret < 0) {
		dev_err(dev, "failed to get %s GPIO value, %d\n",
			vgdata->name, ret);
		mutex_unlock(&vgdata->lock);
		return ret;
	}

	mutex_unlock(&vgdata->lock);

	ret = snprintf(buf, PAGE_SIZE, "%d\n", ret);

	return ret;
}

static ssize_t vcpu_gpio_store(struct device *dev,
			       struct device_attribute *attr,
			       const char *buf, size_t count)
{
	struct vcpu_gpio_data *vgdata =
		container_of(attr, struct vcpu_gpio_data, dev_attr);
	bool val = false;
	int ret;

	if (!buf)
		return -EINVAL;

	ret = kstrtobool(buf, &val);
	if (ret < 0)
		return ret;

	ret = mutex_lock_interruptible(&vgdata->lock);
	if (ret)
		return ret;

	gpiod_set_value(vgdata->gpiod, val ? 1 : 0);

	mutex_unlock(&vgdata->lock);

	return count;
}

static struct attribute *vcpu_gpio_attrs[] = {
	NULL
};

ATTRIBUTE_GROUPS(vcpu_gpio);

static irqreturn_t vcpu_gpio_irq(int irq, void *data)
{
	struct vcpu_gpio_data *vgdata = data;

	if (vgdata->label)
		sysfs_notify(&vgdata->dev->kobj, NULL,
			     vgdata->dev_attr.attr.name);

	if (vgdata->is_blk_kmsg_dump_trigger) {
		struct vcpu_gpio_drvdata *drvdata;

		dev_warn(vgdata->dev, "blk kmsg dump triggered!\n");

		drvdata = dev_get_drvdata(vgdata->dev);
		if (vgdata->blk_kmsg_dump_reason) {
			dev_warn(vgdata->dev,"dump reason: %s\n",
				 vgdata->blk_kmsg_dump_reason);
			drvdata->kmsg_dump_reason = vgdata->blk_kmsg_dump_reason;
		}
		schedule_work(&drvdata->kmsg_dump_work);
	}

	return IRQ_HANDLED;
}

static enum hrtimer_restart vcpu_gpio_watchdog_bark(struct hrtimer *tmr)
{
	struct vcpu_gpio_watchdog *wdg =
			container_of(tmr, struct vcpu_gpio_watchdog, hrtimer);
	struct vcpu_gpio_drvdata *drvdata =
			container_of(wdg, struct vcpu_gpio_drvdata, watchdog);

	if (!drvdata->use_watchdog)
		return HRTIMER_NORESTART;

	dev_err(drvdata->dev,
		"suspending took too long (%dsec)\n", wdg->timeout_sec);
	drvdata->kmsg_dump_reason = DUMP_REASON_SUSPENDING_TIMED_OUT;
	schedule_work(&drvdata->kmsg_dump_work);

	return HRTIMER_NORESTART;
}

static inline bool vcpu_gpio_watchdog_active(struct vcpu_gpio_drvdata *drvdata)
{
	if (!drvdata)
		return false;
	if (!drvdata->use_watchdog)
		return false;

	return hrtimer_active(&drvdata->watchdog.hrtimer);
}

static int vcpu_gpio_watchdog_cancel(struct vcpu_gpio_drvdata *drvdata)
{
	if (!drvdata)
		return -EINVAL;
	if (!drvdata->use_watchdog)
		return 0;

	dev_dbg(drvdata->dev, "stopped watchdog\n");
	hrtimer_cancel(&drvdata->watchdog.hrtimer);

	return 0;
}

static int vcpu_gpio_watchdog_start(struct vcpu_gpio_drvdata *drvdata,
							unsigned int timeout)
{
	if (!drvdata)
		return -EINVAL;
	if (!drvdata->use_watchdog)
		return 0;

	dev_dbg(drvdata->dev, "starting watchdog\n");
	hrtimer_cancel(&drvdata->watchdog.hrtimer);
	hrtimer_start(&drvdata->watchdog.hrtimer,
			ktime_set(timeout, 0), HRTIMER_MODE_REL);

	return 0;
}

#if CONFIG_PM_SLEEP
static int vcpu_gpio_pm_notify(struct notifier_block *nb,
				unsigned long mode, void *_unused)
{
	struct vcpu_gpio_watchdog *wdg =
			container_of(nb, struct vcpu_gpio_watchdog, pm_nb);
	struct vcpu_gpio_drvdata *drvdata =
			container_of(wdg, struct vcpu_gpio_drvdata, watchdog);

	if (!drvdata->use_watchdog)
		return 0;

	switch (mode) {
	case PM_SUSPEND_PREPARE:
		if (!vcpu_gpio_watchdog_active(drvdata))
			vcpu_gpio_watchdog_start(drvdata,
					drvdata->watchdog.timeout_sec);
		break;
	case PM_POST_SUSPEND:
		if (!drvdata->watchdog.nowayout)
			vcpu_gpio_watchdog_cancel(drvdata);
		break;
	}

	return 0;
}

static void vcpu_gpio_core_resume(void)
{
	pinctrl_pm_select_default_state(vcpu_gpio_drvdata->dev);
	vcpu_gpio_pm_state_set_value(PM_STATE_ACTIVE);
}

static int vcpu_gpio_core_suspend(void)
{
	if (pm_wakeup_pending())
		return 0;

	vcpu_gpio_pm_state_set_value(PM_STATE_SLEEP);
	pinctrl_pm_select_sleep_state(vcpu_gpio_drvdata->dev);

	vcpu_gpio_watchdog_cancel(vcpu_gpio_drvdata);

	return 0;
}

static struct syscore_ops vcpu_gpio_syscore_ops = {
	.suspend = vcpu_gpio_core_suspend,
	.resume = vcpu_gpio_core_resume,
};

static bool vcpu_gpio_is_vcpu_awake(struct vcpu_gpio_drvdata *drvdata)
{
	struct vcpu_gpio_data *vgdata;
	bool active_low;
	bool asserted;
	int i, ret, wakeup_irq;

	wakeup_irq = pm_get_wakeup_irq();

	for (i = 0; i < drvdata->ngpio; i++) {
		vgdata = &drvdata->vgdata[i];
		if (vgdata->gpiod_flags == GPIOD_IN && vgdata->notify_event &&
		    vgdata->is_wakeup_source) {
			ret = gpiod_get_value(vgdata->gpiod);
			if (ret < 0) {
				dev_err(drvdata->dev,
					"failed to get %s GPIO value, %d\n",
					vgdata->name, ret);
				continue;
			}

			active_low = gpiod_is_active_low(vgdata->gpiod);
			asserted = active_low ? !ret : ret;

			if (((vgdata->notify_event & VCPU_GPIO_ASSERTED) &&
			     asserted) ||
			    ((vgdata->notify_event & VCPU_GPIO_DEASSERTED) &&
			     !asserted)) {
				dev_dbg(drvdata->dev,
					"%s GPIO is %s (value %d), VCPU is in the active state\n",
					vgdata->name,
					asserted ? "asserted" : "deasserted",
					ret);
				return true;
			}

			/* Even if line is currently not active, it might be a wake up trigger. */
			if (wakeup_irq == vgdata->irq) {
				dev_dbg(drvdata->dev,
					"%s GPIO is wakeup trigger, VCPU is in the active state\n",
					vgdata->name);
				return true;
			}
		}
	}

	dev_dbg(drvdata->dev, "VCPU is in the sleep state\n");

	return false;
}

static int vcpu_gpio_resume(struct device *dev)
{
	struct vcpu_gpio_drvdata *drvdata = dev_get_drvdata(dev);

	if (!vcpu_gpio_is_vcpu_awake(drvdata)) {
		dev_warn(drvdata->dev,
			 "unexpected wakeup detected, dump kmsg log\n");
		drvdata->kmsg_dump_reason = DUMP_REASON_WAKEUP;
		schedule_work(&drvdata->kmsg_dump_work);
	}

	return 0;
}

static const struct dev_pm_ops vcpu_gpio_pm_ops = {
	SET_SYSTEM_SLEEP_PM_OPS(NULL, vcpu_gpio_resume)
};

#define VCPU_GPIO_PM_OPS (&vcpu_gpio_pm_ops)
#else
#define VCPU_GPIO_PM_OPS NULL
#endif /* CONFIG_PM_SLEEP */

static int vcpu_gpio_parse_dt(struct device *dev)
{
	struct vcpu_gpio_drvdata *drvdata = dev_get_drvdata(dev);
	int ret;

	ret = of_property_read_u32(dev->of_node, "shutdown-state-post-delay-ms",
				   &drvdata->shutdown_state_post_delay_ms);

	dev_dbg(dev, "shutdown state post delay %u ms\n",
		drvdata->shutdown_state_post_delay_ms);

	if (of_property_read_bool(dev->of_node, "use-watchdog")) {
		struct vcpu_gpio_watchdog *watchdog = &drvdata->watchdog;

		drvdata->use_watchdog = true;
		ret = of_property_read_u32(dev->of_node,
					"watchdog-timeout-sec",
					&watchdog->timeout_sec);
		if (ret)
			drvdata->use_watchdog = false;

		watchdog->nowayout = of_property_read_bool(dev->of_node,
							"watchdog-nowayout");
	}

	return 0;
}

static int vcpu_gpio_parse_child_node(struct device *dev,
				      struct fwnode_handle *fwnode,
				      struct vcpu_gpio_data *vgdata)
{
	char *notify_event_prop;
	char *wakeup_enable_prop;
	char *blk_kmsg_dump_trigger_prop;
	char *pm_state_prop[PM_STATE_COUNT];
	int i, ret;

	vgdata->name = kbasename(to_of_node(fwnode)->full_name);
	if (!vgdata->name) {
		dev_err(dev, "failed to read child node name\n");
		return ret;
	}

	dev_dbg(dev, "parse child node %s\n", vgdata->name);

	ret = fwnode_property_read_string(fwnode, "label", &vgdata->label);
	if (ret) {
		dev_dbg(dev, "%s: label is not specified (no sysfs attribute)\n",
			vgdata->name);
	}

	if (fwnode_property_read_bool(fwnode, "output-low"))
		vgdata->gpiod_flags = GPIOD_OUT_LOW;
	else if (fwnode_property_read_bool(fwnode, "output-high"))
		vgdata->gpiod_flags = GPIOD_OUT_HIGH;
	else if (fwnode_property_read_bool(fwnode, "input"))
		vgdata->gpiod_flags = GPIOD_IN;

	if (!vgdata->gpiod_flags) {
		dev_err(dev, "%s: failed to read direction, %d\n", vgdata->name,
			ret);
		return ret;
	}

	vgdata->gpiod = devm_fwnode_get_gpiod_from_child(dev, NULL, fwnode,
							 vgdata->gpiod_flags,
							 vgdata->name);
	if (IS_ERR(vgdata->gpiod)) {
		ret = PTR_ERR(vgdata->gpiod);
		if (ret != -EPROBE_DEFER)
			dev_err(dev, "%s: failed to get gpiod, %d\n",
				vgdata->name, ret);
		return ret;
	}

	notify_event_prop = "notify-event";
	vgdata->notify_event = 0x00;
	if (fwnode_property_read_bool(fwnode, notify_event_prop)) {
		if (vgdata->gpiod_flags != GPIOD_IN) {
			dev_err(dev, "%s: %s is not valid for output gpio\n",
				notify_event_prop, vgdata->name);
			return -EINVAL;
		}

		ret = fwnode_property_read_u32(fwnode, notify_event_prop,
					       &vgdata->notify_event);
		if (!ret) {
			if (!(vgdata->notify_event & VCPU_GPIO_MASK)) {
				dev_err(dev,
					"%s: %s value %#02x is not valid\n",
					notify_event_prop,
					vgdata->notify_event);
				return -EINVAL;
			}
		}
	}

	wakeup_enable_prop = "wakeup-source";
	vgdata->is_wakeup_source = false;
	if (fwnode_property_read_bool(fwnode, wakeup_enable_prop)) {
		if (vgdata->gpiod_flags != GPIOD_IN) {
			dev_err(dev, "%s: %s is not valid for output gpio\n",
				wakeup_enable_prop, vgdata->name);
			return -EINVAL;
		}

		if (!vgdata->notify_event) {
			dev_err(dev,
				"%s: %s is not valid - notify event is not configured\n",
				wakeup_enable_prop, vgdata->name);
			return -EINVAL;
		}

		vgdata->is_wakeup_source = true;
	}

	blk_kmsg_dump_trigger_prop = "blk-kmsg-dump-trigger";
	vgdata->is_blk_kmsg_dump_trigger = false;
	if (fwnode_property_read_bool(fwnode, blk_kmsg_dump_trigger_prop)) {
		if (vgdata->gpiod_flags != GPIOD_IN) {
			dev_err(dev, "%s: %s is not valid for output gpio\n",
				blk_kmsg_dump_trigger_prop, vgdata->name);
			return -EINVAL;
		}

		vgdata->is_blk_kmsg_dump_trigger = true;
		fwnode_property_read_string(fwnode, "blk-kmsg-dump-reason",
					    &vgdata->blk_kmsg_dump_reason);
	}

	pm_state_prop[PM_STATE_ACTIVE] = "active-state";
	pm_state_prop[PM_STATE_SLEEP] = "sleep-state";
	pm_state_prop[PM_STATE_SHUTDOWN] = "shutdown-state";

	for (i = 0; i < PM_STATE_COUNT; i++) {
		fwnode_property_read_u32(fwnode, pm_state_prop[i],
					 &vgdata->pm_state[i]);

		if (vgdata->pm_state[i]) {
			if (vgdata->gpiod_flags == GPIOD_IN) {
				dev_err(dev, "%s: %s is not valid for input gpio\n",
					vgdata->name, pm_state_prop[i]);
				return -EINVAL;
			}

			if (vgdata->pm_state[i] != VCPU_GPIO_ASSERTED &&
			    vgdata->pm_state[i] != VCPU_GPIO_DEASSERTED) {
				dev_err(dev,
					"%s: %s value %#02x is not valid\n",
					vgdata->name, pm_state_prop[i],
					vgdata->pm_state[i]);
				return -EINVAL;
			}
		}
	}

	return 0;
}

static int vcpu_gpio_setup(struct device *dev, struct vcpu_gpio_data *vgdata)
{
	int ret;
	bool active_low;
	unsigned long irqflags;

	dev_dbg(dev, "setup %s\n", vgdata->name);

	vgdata->dev = dev;

	mutex_init(&vgdata->lock);

	if (vgdata->gpiod_flags == GPIOD_IN && vgdata->notify_event) {
		vgdata->irq = gpiod_to_irq(vgdata->gpiod);
		if (vgdata->irq < 0) {
			dev_err(dev, "%s: failed to get irq, %d\n",
				vgdata->name, vgdata->irq);
			ret = vgdata->irq;
			goto err_mutex_destroy;
		}

		active_low = gpiod_is_active_low(vgdata->gpiod);
		irqflags = IRQF_TRIGGER_NONE;

		if (vgdata->notify_event & VCPU_GPIO_ASSERTED)
			irqflags |= active_low ?
				IRQF_TRIGGER_FALLING : IRQF_TRIGGER_RISING;

		if (vgdata->notify_event & VCPU_GPIO_DEASSERTED)
			irqflags |= active_low ?
				IRQF_TRIGGER_RISING : IRQF_TRIGGER_FALLING;

		irq_set_status_flags(vgdata->irq, IRQ_NOAUTOEN);
		ret = devm_request_threaded_irq(dev, vgdata->irq, NULL,
						vcpu_gpio_irq,
						irqflags | IRQF_ONESHOT,
						vgdata->name,
						vgdata);
		if (ret) {
			dev_err(dev, "%s: failed to request irq, %d\n",
				vgdata->name, ret);
			goto err_mutex_destroy;
		}

		dev_dbg(dev, "%s: irqflags 0x%08x\n", vgdata->name, irqflags);
	}

	if (vgdata->label) {
		sysfs_attr_init(&vgdata->dev_attr.attr);
		vgdata->dev_attr.attr.name = vgdata->label;
		vgdata->dev_attr.attr.mode = S_IRUGO;
		vgdata->dev_attr.show = vcpu_gpio_show;
		vgdata->dev_attr.store = NULL;
		if (vgdata->gpiod_flags != GPIOD_IN) {
			vgdata->dev_attr.attr.mode |= S_IWUSR;
			vgdata->dev_attr.store = vcpu_gpio_store;
		}

		ret = sysfs_add_file_to_group(&dev->kobj,
					      &vgdata->dev_attr.attr,
					      vcpu_gpio_group.name);
		if (ret) {
			dev_err(dev,
				"%s: failed to add sysfs attribute %s, %d\n",
				vgdata->name, vgdata->label, ret);
			goto err_mutex_destroy;
		}
	}

	return 0;

err_mutex_destroy:
	mutex_destroy(&vgdata->lock);

	return ret;
}

static int vcpu_gpio_probe(struct platform_device *pdev)
{
	struct device *dev = &pdev->dev;
	struct vcpu_gpio_drvdata *drvdata;
	struct vcpu_gpio_data *vgdata;
	struct fwnode_handle *child;
	int ngpio;
	int i, ret;

	dev_info(dev, "Mitsubishi VCPU GPIO communication module\n");

	drvdata = devm_kzalloc(dev,
			       sizeof(struct vcpu_gpio_drvdata),
			       GFP_KERNEL);
	if (!drvdata) {
		dev_err(dev, "failed to allocate driver data memory\n");
		return -ENOMEM;
	}

	ngpio = device_get_child_node_count(dev);
	if (!ngpio) {
		dev_err(dev, "invalid configuration - gpio are not specified\n");
		return -ENODEV;
	}

	dev_dbg(dev, "%d gpio sub-nodes are configured\n", ngpio);

	drvdata->vgdata = devm_kzalloc(dev,
				       sizeof(struct vcpu_gpio_data) * ngpio,
				       GFP_KERNEL);
	if (!drvdata->vgdata) {
		dev_err(dev, "failed to allocate gpio data memory\n");
		return -ENOMEM;
	}

	drvdata->dev = dev;
	vcpu_gpio_drvdata = drvdata;
	platform_set_drvdata(pdev, drvdata);

	ret = sysfs_create_groups(&dev->kobj, vcpu_gpio_groups);
	if (ret) {
		dev_err(dev, "failed to create sysfs group %s, %d\n",
			vcpu_gpio_group.name, ret);
		return ret;
	}

	ret = vcpu_gpio_parse_dt(dev);
	if (ret)
		return ret;

	vgdata = drvdata->vgdata;
	device_for_each_child_node(dev, child) {
		ret = vcpu_gpio_parse_child_node(dev, child, vgdata);
		if (ret)
			goto err_sysfs_remove;

		ret = vcpu_gpio_setup(dev, vgdata);
		if (ret)
			goto err_sysfs_remove;

		if (vgdata->gpiod_flags == GPIOD_IN && vgdata->notify_event &&
		    vgdata->is_wakeup_source)
			drvdata->is_wakeup_source = true;

		vgdata++;
		drvdata->ngpio++;
	}

	ret = device_init_wakeup(dev, drvdata->is_wakeup_source);
	if (ret) {
		dev_err(dev, "failed to %s wakeup for device, %d\n",
			drvdata->is_wakeup_source ? "enable" : "disable", ret);
		goto err_sysfs_remove;
	}

	dev_dbg(dev, "wakeup is %s for device\n",
		drvdata->is_wakeup_source ? "enabled" : "disabled");

	for (i = 0; i < drvdata->ngpio; i++) {
		vgdata = &drvdata->vgdata[i];
		if (vgdata->gpiod_flags == GPIOD_IN && vgdata->notify_event) {
			if (vgdata->is_wakeup_source) {
				ret = enable_irq_wake(vgdata->irq);
				if (ret) {
					dev_err(vgdata->dev,
						"failed to enable irq wake for %s, %d\n",
						vgdata->name, ret);
					goto err_disable_irq;
				}
				dev_dbg(vgdata->dev, "enable irq wake for %s\n",
					vgdata->name);
			}

			enable_irq(vgdata->irq);
			dev_dbg(vgdata->dev,
				"enable irq for %s, notify event %#02x\n",
				vgdata->name, vgdata->notify_event);
		}
	}

	if (drvdata->use_watchdog) {
		hrtimer_init(&drvdata->watchdog.hrtimer,
					CLOCK_MONOTONIC, HRTIMER_MODE_REL);
		drvdata->watchdog.hrtimer.function = vcpu_gpio_watchdog_bark;

		drvdata->watchdog.pm_nb.notifier_call = vcpu_gpio_pm_notify;
		register_pm_notifier(&drvdata->watchdog.pm_nb);
	}
#if CONFIG_PM_SLEEP
	register_syscore_ops(&vcpu_gpio_syscore_ops);
#endif

	INIT_WORK(&drvdata->kmsg_dump_work, vcpu_gpio_dump_kmsg);
	drvdata->ws = wakeup_source_register(dev, "vcpu-gpio");

	return 0;

err_disable_irq:
	for (i = 0; i < drvdata->ngpio; i++) {
		vgdata = &drvdata->vgdata[i];

		if (vgdata->gpiod_flags == GPIOD_IN && vgdata->notify_event) {
			if (vgdata->is_wakeup_source)
				disable_irq_wake(vgdata->irq);
			disable_irq(vgdata->irq);
		}
	}

err_sysfs_remove:
	for (i = 0; i < drvdata->ngpio; i++) {
		vgdata = &drvdata->vgdata[i];
		if (vgdata->label)
			sysfs_remove_file_from_group(&vgdata->dev->kobj,
						     &vgdata->dev_attr.attr,
						     vcpu_gpio_group.name);
		mutex_destroy(&vgdata->lock);
	}

	sysfs_remove_groups(&dev->kobj, vcpu_gpio_groups);

	return ret;
}

static int vcpu_gpio_remove(struct platform_device *pdev)
{
	struct device *dev = &pdev->dev;
	struct vcpu_gpio_drvdata *drvdata = dev_get_drvdata(dev);
	struct vcpu_gpio_data *vgdata;
	int i;

	wakeup_source_unregister(drvdata->ws);

	for (i = 0; i < drvdata->ngpio; i++) {
		vgdata = &drvdata->vgdata[i];
		if (vgdata->gpiod_flags == GPIOD_IN && vgdata->notify_event) {
			if (vgdata->is_wakeup_source)
				disable_irq_wake(vgdata->irq);

			disable_irq(vgdata->irq);
		}

	if (drvdata->is_wakeup_source)
		device_init_wakeup(dev, false);

		if (vgdata->label)
			sysfs_remove_file_from_group(&vgdata->dev->kobj,
						     &vgdata->dev_attr.attr,
						     vcpu_gpio_group.name);
		mutex_destroy(&vgdata->lock);
	}

	sysfs_remove_groups(&dev->kobj, vcpu_gpio_groups);

	return 0;
}

static const struct of_device_id of_vcpu_gpio_id[] = {
	{ .compatible = "mitsubishi,vcpu-gpio", },
	{},
};

static struct platform_driver vcpu_gpio_driver = {
	.driver = {
		.name = "mitsubishi-vcpu-gpio",
		.of_match_table = of_vcpu_gpio_id,
		.pm = VCPU_GPIO_PM_OPS,
	},
	.probe = vcpu_gpio_probe,
	.remove = vcpu_gpio_remove,
};

module_platform_driver(vcpu_gpio_driver);

MODULE_AUTHOR("Mitsubishi Electric Corp.");
MODULE_DESCRIPTION("VCPU GPIO communication driver");
MODULE_LICENSE("GPL v2");
