// SPDX-License-Identifier: GPL-2.0
/*
 * misc/mitsubishi/blk-kmsg-dump.c - Mitsubishi BLK KMSG dump driver
 *
 * Copyright (c) 2021 Mitsubishi Electric Corp.
 */

#define pr_fmt(fmt)	"blk-kmsg: " fmt

#include <linux/kernel.h>
#include <linux/module.h>
#include <linux/platform_device.h>
#include <linux/kmsg_dump.h>
#include <linux/delay.h>
#include <linux/blkdev.h>
#include <linux/of.h>
#include <linux/fs.h>
#include <linux/file.h>
#include <linux/sysfs.h>
#include <linux/printk.h>
#include <misc/blk-kmsg-dump.h>

#define SIGNATURE "BLK_KMSG"
#define SIGNATURE_LEN sizeof(SIGNATURE)
#define KMSG_CHUNK_SIZE 262144

struct blk_kmsg_dumper_data {
	/* Should be configured manually */
	const char *name;
	const char *blk_dev_path;
	unsigned int meta_size_limit;
	unsigned int msg_size_limit;

	/* Set dynamically during registration */
	unsigned int blk_dev_size;
	unsigned int blk_size;
	struct file *blk_dev_file;
	void *kmsg_chunk_buf;

	unsigned int valid_msg_len;

	bool registered;
	struct list_head list;
	struct mutex blk_dump_mutex;
};

struct metadata {
	char signature[SIGNATURE_LEN];
	u64 msg_len;
	void *data;
};

struct blk_kmsg_dev_data {
	struct device *dev;
	struct blk_kmsg_dumper_data *dumper;
	struct bin_attribute sysfs_log_attr;
	struct work_struct init_work;
	struct work_struct invalidation_work;
	struct completion invalidation_comp;
};

static DEFINE_SPINLOCK(dumper_list_lock);
static LIST_HEAD(dumper_list);

#define BLK_DEV_READ_OP 0x0
#define BLK_DEV_WRITE_OP 0x1

static int blk_kmsg_op(struct blk_kmsg_dumper_data *dumper,
		       u8 op, void *buf, unsigned long len, loff_t pos)
{
	int ret;
	unsigned long valid_len = len;
	unsigned long payload;

	if (!dumper->blk_dev_file) {
		pr_err("block device file is not specified!\n");
		return -EINVAL;
	}

	if (pos >= dumper->blk_dev_size) {
		pr_err("position %d overlaps block device size %d!\n",
			pos, dumper->blk_dev_size);
		return -EINVAL;
	}

	if ((pos + valid_len) > dumper->blk_dev_size) {
		valid_len = dumper->blk_dev_size - pos;
		pr_warn("tried to access %d bytes, but only %d are available\n",
			 len, valid_len);
	}

	if ((op != BLK_DEV_READ_OP) && (op != BLK_DEV_WRITE_OP)) {
		pr_warn("option: 0x%x is unknown!\n", op);
		return -EINVAL;
	}

	payload = 0;
	while (valid_len > 0) {
		if (op == BLK_DEV_READ_OP) {
			ret = kernel_read(dumper->blk_dev_file, buf,
					  valid_len, &pos);
		} else {
			ret = kernel_write(dumper->blk_dev_file, buf,
					   valid_len, &pos);
		}

		if (ret < 0)
			return ret;

		if (ret == 0)
			break;

		valid_len -= ret;
		payload += ret;
	}

	return payload;
}

static int blk_kmsg_get_blk(struct blk_kmsg_dumper_data *dumper)
{
	int retry = 10;
	int i, ret;
	struct file *blk_dev_file;

	for (i = 0; i < retry; i++) {
		blk_dev_file = filp_open(dumper->blk_dev_path,
					 O_RDWR | O_DSYNC | O_NOATIME | O_EXCL,
					 0);

		if (!IS_ERR(blk_dev_file)) {
			struct inode *inode;

			inode = file_inode(blk_dev_file);
			if (!S_ISBLK(inode->i_mode)) {
				pr_err("'%s' is not a block device!\n",
					dumper->blk_dev_path);
				fput(blk_dev_file);
				ret = -EINVAL;
				goto exit;
			}

			dumper->blk_dev_file = blk_dev_file;
			ret = 0;
			goto exit;
		}

		ret = PTR_ERR(blk_dev_file);
		if (ret == -ENOENT)
			msleep(1000);
		else
			goto exit;
	}

exit:
	return ret;
}

static void blk_kmsg_put_blk(struct blk_kmsg_dumper_data *dumper)
{
	if (dumper->blk_dev_file) {
		fput(dumper->blk_dev_file);
		dumper->blk_dev_file = NULL;
	}
}

static int blk_kmsg_validate_blk(struct blk_kmsg_dumper_data *dumper)
{
	struct metadata *meta;
	unsigned int meta_size;
	int ret;

	dumper->valid_msg_len = 0;

	meta_size = dumper->meta_size_limit;
	meta = kzalloc(meta_size, GFP_KERNEL);
	if (!meta)
		return -ENOMEM;

	ret = blk_kmsg_op(dumper, BLK_DEV_READ_OP,
			  meta, meta_size, 0);
	if (ret < 0) {
		pr_err("failed to read metadata, %d\n", ret);
		ret = -EIO;
		goto exit;
	}

	if (ret != meta_size) {
		pr_err("failed to retrieve full metadata\n");
		ret = -EIO;
		goto exit;
	}

	ret = strncmp(meta->signature, SIGNATURE, SIGNATURE_LEN);
	if (!ret)
		dumper->valid_msg_len = meta->msg_len;

	ret = 0;
exit:
	kfree(meta);
	return ret;
}

static int blk_kmsg_invalidate_blk(struct blk_kmsg_dumper_data *dumper)
{
	void *empty_meta;
	unsigned int meta_size;
	int ret;

	dumper->valid_msg_len = 0;

	meta_size = dumper->meta_size_limit;
	empty_meta = kzalloc(meta_size, GFP_KERNEL);
	if (!empty_meta)
		return -ENOMEM;

	ret = blk_kmsg_op(dumper, BLK_DEV_WRITE_OP,
			  empty_meta, meta_size, 0);
	if (ret < 0) {
		pr_err("failed to write empty metadata to block device, %d\n",
			ret);
		ret = -EIO;
		goto exit;
	}

	if (ret != meta_size) {
		pr_err("failed to overwrite full metadata\n");
		ret = -EIO;
		goto exit;
	}

	ret = 0;

exit:
	kfree(empty_meta);
	return ret;
}

static int blk_kmsg_write_metadata(struct blk_kmsg_dumper_data *dumper, unsigned int msg_len)
{
	struct metadata *meta;
	unsigned int meta_size;
	int ret;

	dumper->valid_msg_len = 0;

	meta_size = dumper->meta_size_limit;
	meta = kzalloc(meta_size, GFP_KERNEL);
	if (!meta)
		return -ENOMEM;

	memcpy(meta->signature, SIGNATURE, SIGNATURE_LEN);
	meta->msg_len = msg_len;

	ret = blk_kmsg_op(dumper, BLK_DEV_WRITE_OP,
			  meta, meta_size, 0);
	if (ret < 0) {
		pr_err("failed to write metadata to %s device, %d\n",
			dumper->name, ret);
		ret = -EIO;
		goto exit;
	}

	if (ret != meta_size) {
		pr_err("failed to overwrite full metadata for %s device\n",
		       dumper->name);
		ret = blk_kmsg_invalidate_blk(dumper);
		if (ret)
			pr_err("failed to invalidate %s device, %d\n",
			       dumper->name, ret);
		ret = -EIO;
		goto exit;
	}

	ret = 0;
exit:
	kfree(meta);
	return ret;
}

static void blk_kmsg_invalidate_blk_work(struct work_struct *work)
{
	struct blk_kmsg_dev_data *dev_data;
	struct blk_kmsg_dumper_data *dumper;
	int ret;

	dev_data = container_of(work, struct blk_kmsg_dev_data,
				invalidation_work);
	dumper = dev_data->dumper;

	ret = blk_kmsg_invalidate_blk(dumper);
	if (ret)
		dev_warn(dev_data->dev,
			 "failed to invalidate blk device, %d\n", ret);
	else
		dev_info(dev_data->dev,
			 "invalidation of blk device done\n");

	complete(&dev_data->invalidation_comp);
}

static ssize_t blk_kmsg_dev_read_log(struct file *filp, struct kobject *kobj,
					struct bin_attribute *attr, char *buf,
					loff_t off, size_t count)
{
	struct blk_kmsg_dev_data *dev_data;
	struct blk_kmsg_dumper_data *dumper;
	int ret = 0;
	loff_t data_offset;
	unsigned int data_left;
	size_t chunk_size;

	dev_data = container_of(attr, struct blk_kmsg_dev_data,
				sysfs_log_attr);
	dumper = dev_data->dumper;

	mutex_lock(&dumper->blk_dump_mutex);

	if (!dumper->valid_msg_len) {
		dev_warn(dev_data->dev, "no valid data present");
		ret = -ENODATA;

		goto exit;
	}

	if (off > dumper->valid_msg_len)
		goto exit;

	data_left = dumper->valid_msg_len - off;

	if (!data_left) {
		dev_info(dev_data->dev, "reading log of size %d done\n",
			 dumper->valid_msg_len);

		/* Execute blk invalidation in Kernel process context in order
		 * to omit blk device access restrictions from user-space side,
		 * in particular SELinux. Otherwise, read from log node would
		 * require additional write permission.
		 */
		schedule_work(&dev_data->invalidation_work);
		wait_for_completion(&dev_data->invalidation_comp);

		goto exit;
	}

	chunk_size = (data_left < count) ? data_left : count;
	data_offset = dumper->meta_size_limit + dumper->msg_size_limit -
		      dumper->valid_msg_len + off;

	ret = blk_kmsg_op(dumper, BLK_DEV_READ_OP, buf, chunk_size, data_offset);
	if (ret < 0)
		pr_err("%s failed to retrieve log from blk device, %d\n",
		       dumper->name, ret);
exit:
	mutex_unlock(&dumper->blk_dump_mutex);
	return ret;
}

int blk_kmsg_dump(const char *reason)
{
	struct blk_kmsg_dumper_data *dumper;

	if (reason)
		pr_info("dump triggered, reason %s!\n", reason);
	else
		pr_info("dump triggered!\n");

	/*
	 * kmsg_dump_get_buffer retrieves the latest messages present
	 * in log buffer, but log sequense in the chunk is from oldest
	 * to the newest messages.
	 * Example of obtained log chunks would be the following:
	 *
	 * [First chunk - freshest messages in log buffer]
	 * ```
	 * <6>[   95.297262] PM: Syncing filesystems ...
	 * ...
	 * <6>[   97.163402] Enabling non-boot CPUs ...
	 *
	 * [Last chunk - beginning of log buffer]
	 * ```
	 * <6>[    0.000000] Boot CPU: AArch64 Processor [51df804e]
	 * ...
	 * <6>[    0.296559] CPU: All CPU(s) started at EL1
	 *
	 * Note time stamps which correspond to log lines.
	 * That means that log chunks recived from kmsg_dump_get_buffer
	 * should be placed in direction from the end to the beggining
	 * of blk memory in order to keep log messages in sequential order.
	 */
	list_for_each_entry(dumper, &dumper_list, list) {
		struct kmsg_dumper kmsg_dumper;
		unsigned int msg_bound;
		unsigned long dump_len;
		unsigned int stored_msg_len;
		int ret;

		mutex_lock(&dumper->blk_dump_mutex);

		ret = blk_kmsg_invalidate_blk(dumper);
		if (ret) {
			pr_err("%s: failed to invalidate blk device, %d\n",
				dumper->name, ret);
			mutex_unlock(&dumper->blk_dump_mutex);
			continue;
		}

		kmsg_dump_rewind(&kmsg_dumper);
		stored_msg_len = 0;

		for (msg_bound = dumper->msg_size_limit;
		     msg_bound > 0;
		     msg_bound -= dump_len) {
			loff_t offset;
			unsigned int chunk_size;
			bool kmsg_dump;

			chunk_size = (msg_bound > KMSG_CHUNK_SIZE) ?
				     KMSG_CHUNK_SIZE : msg_bound;

			kmsg_dumper.active = true;
			kmsg_dump = kmsg_dump_get_buffer(&kmsg_dumper, true,
							 dumper->kmsg_chunk_buf,
							 chunk_size,
							 &dump_len);
			kmsg_dumper.active = false;

			if (!kmsg_dump || !dump_len)
				break;

			offset = dumper->meta_size_limit + msg_bound -
				 dump_len;
			ret = blk_kmsg_op(dumper, BLK_DEV_WRITE_OP,
					  dumper->kmsg_chunk_buf, dump_len, offset);

			if (ret < 0) {
				pr_err("failed to write log to %s device, %d\n",
					dumper->name, ret);
				break;
			}

			stored_msg_len += ret;
		}

		memset(dumper->kmsg_chunk_buf, 0, KMSG_CHUNK_SIZE);

		if (!stored_msg_len) {
			mutex_unlock(&dumper->blk_dump_mutex);
			continue;
		}

		ret = blk_kmsg_write_metadata(dumper, stored_msg_len);
		if (ret)
			pr_err("failed to write metadata to %s device, %d\n",
				dumper->name, ret);

		stored_msg_len = 0;
		mutex_unlock(&dumper->blk_dump_mutex);
	}

	return 0;
}
EXPORT_SYMBOL(blk_kmsg_dump);

static void blk_kmsg_unregister_dumper(struct blk_kmsg_dumper_data *dumper)
{
	unsigned long flags;

	if (!dumper->registered)
		return;

	kvfree(dumper->kmsg_chunk_buf);

	blk_kmsg_put_blk(dumper);

	spin_lock_irqsave(&dumper_list_lock, flags);
	list_del(&dumper->list);
	spin_unlock_irqrestore(&dumper_list_lock, flags);

	dumper->registered = false;
}

static int blk_kmsg_register_dumper(struct blk_kmsg_dumper_data *dumper)
{
	struct inode *inode;
	struct file *blk_dev_file;
	const char *blk_dev_path;
	unsigned long flags;
	int ret;

	if (dumper->registered)
		return 0;

	if (!dumper->blk_dev_path || !dumper->name)
		return -EINVAL;

	blk_dev_path = dumper->blk_dev_path;

	ret = blk_kmsg_get_blk(dumper);
	if (ret) {
		pr_err("failed to get blk file by path '%s', %d!\n",
			blk_dev_path, ret);
		return ret;
	}
	blk_dev_file = dumper->blk_dev_file;

	dumper->kmsg_chunk_buf = kvmalloc(KMSG_CHUNK_SIZE, GFP_KERNEL);
	if (!dumper->kmsg_chunk_buf)
		return -ENOMEM;

	memset(dumper->kmsg_chunk_buf, 0, KMSG_CHUNK_SIZE);

	inode = I_BDEV(blk_dev_file->f_mapping->host)->bd_inode;
	dumper->blk_dev_size = i_size_read(inode);
	dumper->blk_size = bdev_physical_block_size(I_BDEV(inode));

	spin_lock_irqsave(&dumper_list_lock, flags);
	list_add_tail(&dumper->list, &dumper_list);
	spin_unlock_irqrestore(&dumper_list_lock, flags);

	mutex_init(&dumper->blk_dump_mutex);
	dumper->registered = true;

	pr_info("%s block device size=%d, block size=%d\n",
		 dumper->name, dumper->blk_dev_size, dumper->blk_size);
	return 0;
}

static void blk_kmsg_dev_init_blk(struct work_struct *work)
{
	struct blk_kmsg_dev_data *dev_data;
	struct blk_kmsg_dumper_data *dumper;
	struct device *dev;
	struct bin_attribute *log_attr;
	int ret;

	dev_data = container_of(work, struct blk_kmsg_dev_data,
				init_work);
	dev = dev_data->dev;
	dumper = dev_data->dumper;

	ret = blk_kmsg_register_dumper(dumper);
	if (ret) {
		dev_warn(dev, "failed to register blk kmsg dumper, %d\n", ret);
		return;
	}

	ret = blk_kmsg_validate_blk(dumper);
	if (ret) {
		dev_info(dev, "block device validation failed, %d\n", ret);
		return;
	}

	if (dumper->valid_msg_len)
		dev_info(dev, "block device contains %d bytes of data\n", dumper->valid_msg_len);
	else {
		dev_info(dev, "block device does not contain valid data\n");
		return;
	}

	init_completion(&dev_data->invalidation_comp);
	INIT_WORK(&dev_data->invalidation_work, blk_kmsg_invalidate_blk_work);

	log_attr = &dev_data->sysfs_log_attr;
	sysfs_bin_attr_init(log_attr);
	log_attr->attr.name = "log";
	log_attr->attr.mode = 0444;
	log_attr->read = blk_kmsg_dev_read_log;
	log_attr->write = NULL;
	ret = sysfs_create_bin_file(&dev->kobj, log_attr);
	if (ret)
		dev_err(dev, "failed to create sysfs node for kmsg log\n");
}

static int blk_kmsg_dev_probe(struct platform_device *pdev)
{
	struct device *dev = &pdev->dev;
	struct blk_kmsg_dev_data *dev_data;
	struct blk_kmsg_dumper_data *dumper;
	int ret;

	dev_info(dev, "Mitsubishi BLK KMSG driver\n");

	dev_data = devm_kzalloc(dev, sizeof(struct blk_kmsg_dev_data),
				GFP_KERNEL);
	if (!dev_data)
		return -ENOMEM;

	dumper = devm_kzalloc(dev, sizeof(struct blk_kmsg_dumper_data),
			      GFP_KERNEL);
	if (!dumper)
		return -ENOMEM;

	ret = of_property_read_string(dev->of_node, "blk-dev-path",
				      &dumper->blk_dev_path);
	if (ret) {
		dev_err(dev, "block device path is not specified, %d\n", ret);
		return ret;
	}

	ret = of_property_read_u32(dev->of_node, "meta-size-limit",
				   &dumper->meta_size_limit);
	if (ret) {
		dev_err(dev, "meta data size limit is not specified, %d\n", ret);
		return ret;
	}

	ret = of_property_read_u32(dev->of_node, "msg-size-limit",
				   &dumper->msg_size_limit);
	if (ret) {
		dev_err(dev, "msg size limit is not specified, %d\n", ret);
		return ret;
	}

	dumper->name = dev_name(dev);

	dev_data->dumper = dumper;
	dev_data->dev = dev;
	dev_set_drvdata(dev, dev_data);
	platform_set_drvdata(pdev, dev_data);

	/*
	 * BLK KMSG dumper registration may sleep while waiting for blk device,
	 * so move that process to work in order to omit probe blocking.
	 */
	INIT_WORK(&dev_data->init_work, blk_kmsg_dev_init_blk);
	schedule_work(&dev_data->init_work);

	return 0;
}

static int blk_kmsg_dev_remove(struct platform_device *pdev)
{

	struct blk_kmsg_dev_data *dev_data;
	struct device *dev = &pdev->dev;

	dev_data = dev_get_drvdata(dev);

	sysfs_remove_bin_file(&dev->kobj, &dev_data->sysfs_log_attr);

	cancel_work(&dev_data->init_work);
	cancel_work(&dev_data->invalidation_work);

	if (dev_data->dumper->registered)
		blk_kmsg_unregister_dumper(dev_data->dumper);

	return 0;
}

static const struct of_device_id of_blk_kmsg_id[] = {
	{ .compatible = "mitsubishi,blk-kmsg", },
	{},
};

static struct platform_driver blk_kmsg_driver = {
	.driver = {
		.name = "mitsubishi-blk-kmsg",
		.of_match_table = of_blk_kmsg_id,
	},
	.probe = blk_kmsg_dev_probe,
	.remove = blk_kmsg_dev_remove,
};

module_platform_driver(blk_kmsg_driver);

MODULE_AUTHOR("Mitsubishi Electric Corp.");
MODULE_DESCRIPTION("BLK KMSG driver");
MODULE_LICENSE("GPL v2");
