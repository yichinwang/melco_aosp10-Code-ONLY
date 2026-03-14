// SPDX-License-Identifier: GPL-2.0
/*
 * Copyright (c) 2021 Mitsubishi Electric Corp.
 */

#include <linux/kernel.h>
#include <linux/module.h>
#include <linux/platform_device.h>
#include <linux/blkdev.h>
#include <linux/suspend.h>
#include <linux/reboot.h>
#include <linux/of.h>
#include <linux/root_dev.h>
#include <linux/delay.h>
#include <linux/nmi.h>


#define BY_NAME_PATH		"/dev/block/bootdevice/by-name/"

struct cyclic_reboot_control_data {
	struct device *dev;
	struct block_device *bdev;
	const char *partition;
	const char *partition_signature;
	u32 partition_signature_size;
	u32 counter_offset;
	u32 offset;
	bool counter_was_erased;
	struct delayed_work probe_delayed_work;
	struct notifier_block cyclic_reboot_counter_pm_notifier;
	struct notifier_block cyclic_reboot_counter_reboot_notifier;
};

static int read_block_from_dev(struct page *payload, struct device *dev,
		struct bio *bio, u32 read_size, sector_t offset)
{
	if (read_size > PAGE_SIZE)
		dev_err(dev, "%s: not enough space for block read\n", __func__);

	if (!bio_add_page(bio, payload, read_size, offset)) {
		dev_err(dev, "%s: bio_add_page error\n", __func__);
		return -EIO;
	}
	bio->bi_opf = REQ_OP_READ;
	if (!submit_bio_wait(bio)) {
		bio_reset(bio);
		return 0;
	}
	dev_err(dev, "%s: bio read failed\n", __func__);
	return -EIO;
}

static int write_block_to_dev(struct page *payload, struct device *dev,
		struct bio *bio, u32 write_size, sector_t offset)
{
	if (write_size > PAGE_SIZE)
		dev_err(dev, "%s: not enough data for block write\n", __func__);

	if (!bio_add_page(bio, payload, write_size, offset)) {
		dev_err(dev, "%s: bio_add_page error\n", __func__);
		return -EIO;
	}

	bio->bi_opf = REQ_OP_WRITE;
	if (!submit_bio_wait(bio)) {
		bio_reset(bio);
		return 0;
	}
	dev_err(dev, "%s: bio write failed\n", __func__);
	return -EIO;
}

void erase_counter(struct cyclic_reboot_control_data *control_data)
{
	if (!control_data || control_data->counter_was_erased)
		return;

	if (control_data->bdev) {
		unsigned long page_address = get_zeroed_page(GFP_KERNEL);
		struct page *payload;
		struct bio *bio;
		u32 blocksize = bdev_physical_block_size(control_data->bdev);
		u32 page_offset = control_data->offset/blocksize;
		u32 counter_offset = control_data->partition_signature_size +
						control_data->counter_offset;
		u32 *counter_value;

		if (page_address == 0) {
			dev_err(control_data->dev,
				"%s: can not allocate page\n", __func__);
			return;
		}

		payload = virt_to_page(page_address);
		if (!payload) {
			dev_err(control_data->dev,
				"%s: no page to write!\n", __func__);
			goto out;
		}

		bio = bio_alloc(GFP_KERNEL, 1);
		if (!bio) {
			dev_err(control_data->dev,
				"%s: error while allocating bio\n", __func__);
			goto out;
		}
		blkdev_get(control_data->bdev, FMODE_WRITE|FMODE_READ, NULL);
		bio_set_dev(bio, control_data->bdev);

		if (read_block_from_dev(payload, control_data->dev, bio,
					blocksize, page_offset)) {
			dev_err(control_data->dev,
					"%s: Cannot read fom %s\n", __func__,
					control_data->partition);
			goto out_bio;
		}

		counter_value = (void *)(page_address + counter_offset);
		*counter_value = 0;

		bio_set_dev(bio, control_data->bdev);

		if (write_block_to_dev(payload, control_data->dev, bio,
					blocksize, page_offset))
			dev_err(control_data->dev,
					"%s: Cannot write to %s!\n", __func__,
					control_data->partition);
		else
			control_data->counter_was_erased = true;

out_bio:
		bio_put(bio);
out:
		free_page(page_address);
	} else {
		dev_err(control_data->dev, "%s: bdev for %s lost\n", __func__,
						control_data->partition);
	}
}

bool get_required_partition(struct cyclic_reboot_control_data *data)
{
	struct block_device *bdev;
	char *full_path = kasprintf(GFP_KERNEL, "%s%s",
			BY_NAME_PATH, data->partition);

	if (!full_path)
		return false;

	bdev = blkdev_get_by_path(full_path, FMODE_READ, NULL);
	kfree(full_path);

	if (!IS_ERR(bdev)) {
		unsigned long page_address = get_zeroed_page(GFP_KERNEL);
		struct page *payload;
		struct bio *bio;
		char *partition_signature;
		u32 blocksize = bdev_physical_block_size(bdev);
		u32 pages_num = 0;

		if (page_address == 0) {
			dev_err(data->dev,
				"%s: can not allocate page\n", __func__);
			return false;
		}

		payload = virt_to_page(page_address);
		if (!payload) {
			dev_err(data->dev,
				"%s: no page to write!\n", __func__);
			goto out;
		}

		bio = bio_alloc(GFP_KERNEL, 1);
		if (!bio) {
			dev_err(data->dev,
				"%s: error while allocating bio\n", __func__);
			goto out;
		}

		// At this moment reference might be lost. We need to reload it.
		blkdev_get(bdev, FMODE_READ, NULL);
		while (pages_num < bdev->bd_part->nr_sects) {
			bio_set_dev(bio, bdev);
			if (read_block_from_dev(payload, data->dev, bio,
						blocksize,
						pages_num * blocksize)) {
				dev_err(data->dev,
					"%s: Cannot read fom %s\n", __func__,
					data->partition);
				goto out_bio;
			}
			partition_signature = (void *)(page_address);
			if (!strncmp(partition_signature,
					data->partition_signature,
					data->partition_signature_size)) {
				data->bdev = bdev;
				data->offset = pages_num * blocksize;
				goto out_bio;
			}
			pages_num++;
		}
out_bio:
		bio_put(bio);
out:
		free_page(page_address);

		blkdev_put(bdev, FMODE_READ);
	}
	return !!(data->bdev);
}

static void cyclic_reboot_control_delayed_work(struct work_struct *work)
{
	struct cyclic_reboot_control_data *control_data = container_of(work,
			struct cyclic_reboot_control_data,
			probe_delayed_work.work);
	while (1) {
		if (get_required_partition(control_data))
			return;
		msleep(1000);
	}
}

static int cyclic_reboot_counter_pm_notifier_call(
		struct notifier_block *this, unsigned long event, void *ptr)
{
	struct cyclic_reboot_control_data *control_data = container_of(this,
			struct cyclic_reboot_control_data,
			cyclic_reboot_counter_pm_notifier);

	if (event == PM_HIBERNATION_PREPARE || event == PM_SUSPEND_PREPARE)
		erase_counter(control_data);
	return NOTIFY_DONE;
}

static int cyclic_reboot_counter_reboot_notifier_call(
		struct notifier_block *this, unsigned long event, void *ptr)
{
	struct cyclic_reboot_control_data *control_data = container_of(this,
			struct cyclic_reboot_control_data,
			cyclic_reboot_counter_reboot_notifier);

	if (event == SYS_DOWN || event == SYS_POWER_OFF)
		erase_counter(control_data);
	return NOTIFY_DONE;
}

static int cyclic_reboot_control_probe(struct platform_device *pdev)
{
	struct device *dev = &pdev->dev;
	struct cyclic_reboot_control_data *control_data;
	struct device_node *node = pdev->dev.of_node;

	dev_info(dev, "Cyclic reboot counter control module\n");

	control_data = (struct cyclic_reboot_control_data *) devm_kzalloc(dev,
			sizeof(struct cyclic_reboot_control_data), GFP_KERNEL);
	if (!control_data)
		return -ENOMEM;

	of_property_read_string(node, "partition", &control_data->partition);

	if (!control_data->partition)
		return 0;

	of_property_read_string(node, "signature",
				&control_data->partition_signature);

	if (!control_data->partition_signature)
		return 0;

	of_property_read_u32(node, "signature_size",
				&control_data->partition_signature_size);

	if (!control_data->partition_signature_size)
		return 0;

	control_data->dev = dev;
	of_property_read_u32(node, "counter_offset",
				&control_data->counter_offset);

	INIT_DELAYED_WORK(&control_data->probe_delayed_work,
			cyclic_reboot_control_delayed_work);
	schedule_delayed_work(&control_data->probe_delayed_work,
			msecs_to_jiffies(0));

	control_data->cyclic_reboot_counter_pm_notifier.notifier_call =
		&cyclic_reboot_counter_pm_notifier_call;

	control_data->cyclic_reboot_counter_reboot_notifier.notifier_call =
		&cyclic_reboot_counter_reboot_notifier_call;

	register_pm_notifier(
			&control_data->cyclic_reboot_counter_pm_notifier);
	register_reboot_notifier(
			&control_data->cyclic_reboot_counter_reboot_notifier);

	platform_set_drvdata(pdev, control_data);
	dev_set_drvdata(dev, control_data);
	return 0;
}

static int cyclic_reboot_control_remove(struct platform_device *pdev)
{
	struct cyclic_reboot_control_data *control_data =
						platform_get_drvdata(pdev);

	if (control_data) {
		register_pm_notifier(
			&control_data->cyclic_reboot_counter_pm_notifier);
		register_reboot_notifier(
			&control_data->cyclic_reboot_counter_reboot_notifier);

		kfree(control_data);
	}
	return 0;
}

static const struct of_device_id of_cyclic_reboot_control_ids[] = {
	{ .compatible = "cyclic-reboot-counter"},
	{},
};

static struct platform_driver cyclic_reboot_control_driver = {
	.driver = {
		.owner		= THIS_MODULE,
		.name		= "cyclic-reboot-control",
		.of_match_table	= of_cyclic_reboot_control_ids,
	},
	.probe	= cyclic_reboot_control_probe,
	.remove	= cyclic_reboot_control_remove,
};
module_platform_driver(cyclic_reboot_control_driver);

MODULE_AUTHOR("Mitsubishi Electric Corp.");
MODULE_DESCRIPTION("Cyclic reboot control module");
MODULE_LICENSE("GPL v2");
