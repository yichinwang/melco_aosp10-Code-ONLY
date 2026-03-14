/* SPDX-License-Identifier: GPL-2.0 */
/*
 * Driver for Microchip USB491x Multi-Host Endpoint Reflector
 *
 * Copyright (C) 2019-2021 Mitsubishi Electric Corp.
 *
 * This driver is based on the 2.6.3 version of drivers/usb/usb-skeleton.c
 * but has been rewritten to be easier to read and use.
 *
 */

#include <linux/kernel.h>
#include <linux/errno.h>
#include <linux/slab.h>
#include <linux/module.h>
#include <linux/kref.h>
#include <linux/uaccess.h>
#include <linux/usb.h>
#include <linux/mutex.h>
#include <linux/cdev.h>
#include <linux/device.h>
#include <linux/miscdevice.h>
#include <linux/wait.h>
#include <linux/poll.h>

/* Define these values to match your devices */
#define USB_MCHIP_VENDOR_ID	0x0424
#define USB_MCHIP_PRODUCT_ID	0x4910
#define USB_USB491x_INTERFACE_CLASS 0xff
#define USB_USB491x_INTERFACE_SUBCLASS 0xf0
#define USB_USB491x_INTERFACE_PROTOCOL 0x0

/* table of devices that work with this driver */
static const struct usb_device_id id_table[] = {
	{ USB_DEVICE_AND_INTERFACE_INFO(USB_MCHIP_VENDOR_ID,
					USB_MCHIP_PRODUCT_ID,
					USB_USB491x_INTERFACE_CLASS,
					USB_USB491x_INTERFACE_SUBCLASS,
					USB_USB491x_INTERFACE_PROTOCOL) },
	{ }					/* Terminating entry */
};
MODULE_DEVICE_TABLE(usb, id_table);

/* our private defines. if this grows any larger, use your own .h file */
#define MAX_TRANSFER		4096
#define MAX_POOL		2048
/*
 * MAX_TRANSFER is chosen so that the VM is not stressed by
 * allocations > PAGE_SIZE and the number of packets in a page
 * is an integer 512 is the largest possible packet on EHCI
 */

/* arbitrarily chosen */
#define WRITES_IN_FLIGHT	8

/**
 * struct usb_usb491x to hold all of our device specific stuff
 * @udev: the usb device for this device
 * @interface: the interface for this device
 * @limit_sem: limiting the number of writes in progress
 * @submitted: in case we need to retract our submissions
 * @bulk_in_urb: the urb to read data with
 * @usb491x_dev: struct to hold misc device configuration info
 * @bulk_in_buffer: the buffer to receive data
 * @bulk_in_size: the size of the receive buffer
 * @bulk_in_filled: number of bytes in the buffer
 * @bulk_in_copied: already copied to user space
 * @bulk_in_endpointAddr: the address of the bulk in endpoint
 * @bulk_out_endpointAddr: the address of the bulk out endpoint
 * @errors: the last request tanked
 * @ongoing_read: a read is going on
 * @err_lock: lock for errors
 * @io_mutex: synchronize I/O with disconnect
 * @bulk_in_wait: to wait for an ongoing read
 */
struct usb_usb491x {
	struct usb_device	*udev;
	struct usb_interface	*interface;
	struct semaphore	limit_sem;
	struct usb_anchor	submitted;
	struct urb		*bulk_in_urb;
	struct miscdevice	usb491x_dev;
	unsigned char           *bulk_in_buffer;
	size_t			bulk_in_size;
	size_t			bulk_in_filled;
	size_t			bulk_in_copied;
	__u8			bulk_in_endpointAddr;
	__u8			bulk_out_endpointAddr;
	int			errors;
	bool			ongoing_read;
	spinlock_t		err_lock;
	struct kref		kref;
	struct mutex		io_mutex;
	bool			disconnected;
	wait_queue_head_t	bulk_in_wait;
};

#define to_usb491x_dev(d) container_of(d, struct usb_usb491x, kref)

static struct usb_driver usb491x_driver;
static void usb491x_draw_down(struct usb_usb491x *dev);
static int usb491x_do_read_io(struct usb_usb491x *dev, size_t count);

static void usb491x_delete(struct kref *kref)
{
	struct usb_usb491x *dev = to_usb491x_dev(kref);

	usb_free_urb(dev->bulk_in_urb);
	usb_put_dev(dev->udev);
	kfree(dev->bulk_in_buffer);
	kfree(dev);
}

static int usb491x_open(struct inode *inode, struct file *file)
{
	struct usb_usb491x *dev;
	struct usb_interface *interface;
	struct miscdevice *device = NULL;
	int retval = 0;

	device = file->private_data;
	if (!device) {
		retval = -ENODEV;
		goto exit;
	}

	interface = to_usb_interface(device->parent);

	if (!interface) {
		pr_err("%s - error, can't find device for minor %d\n",
			__func__, device->minor);
		retval = -ENODEV;
		goto exit;
	}

	dev = usb_get_intfdata(interface);
	if (!dev) {
		retval = -ENODEV;
		goto exit;
	}

	retval = usb_autopm_get_interface(interface);
	if (retval)
		goto exit;

	/* increment our usage count for the device */
	kref_get(&dev->kref);

	/* save our object in the file's private structure */
	file->private_data = dev;

	if (usb491x_do_read_io(dev, dev->bulk_in_size))
		pr_warn("%s: failed to submit read urb\n", __func__);

exit:
	return retval;
}

static int usb491x_release(struct inode *inode, struct file *file)
{
	struct usb_usb491x *dev;

	dev = file->private_data;
	if (dev == NULL)
		return -ENODEV;

	/* allow the device to be autosuspended */
	mutex_lock(&dev->io_mutex);
	if (dev->interface)
		usb_autopm_put_interface(dev->interface);
	mutex_unlock(&dev->io_mutex);

	/* decrement the count on our device */
	kref_put(&dev->kref, usb491x_delete);
	return 0;
}

static int usb491x_flush(struct file *file, fl_owner_t id)
{
	struct usb_usb491x *dev;
	int res;

	dev = file->private_data;
	if (dev == NULL)
		return -ENODEV;

	/* wait for io to stop */
	mutex_lock(&dev->io_mutex);
	usb491x_draw_down(dev);

	/* read out errors, leave subsequent opens a clean slate */
	spin_lock_irq(&dev->err_lock);
	res = dev->errors ? (dev->errors == -EPIPE ? -EPIPE : -EIO) : 0;
	dev->errors = 0;
	spin_unlock_irq(&dev->err_lock);

	mutex_unlock(&dev->io_mutex);

	return res;
}

static void usb491x_read_bulk_callback(struct urb *urb)
{
	struct usb_usb491x *dev;

	dev = urb->context;

	spin_lock(&dev->err_lock);
	/* sync/async unlink faults aren't errors */
	if (urb->status) {
		if (!(urb->status == -ENOENT ||
		    urb->status == -ECONNRESET ||
		    urb->status == -ESHUTDOWN))
			dev_err(&dev->interface->dev,
				"%s - nonzero read bulk status received: %d\n",
				__func__, urb->status);

		dev->errors = urb->status;
	} else {
		dev->bulk_in_filled = urb->actual_length;
	}
	dev->ongoing_read = 0;
	spin_unlock(&dev->err_lock);

	wake_up_interruptible(&dev->bulk_in_wait);
}

static int usb491x_do_read_io(struct usb_usb491x *dev, size_t count)
{
	int rv;

	/* prepare a read */
	usb_fill_bulk_urb(dev->bulk_in_urb,
			dev->udev,
			usb_rcvbulkpipe(dev->udev,
				dev->bulk_in_endpointAddr),
			dev->bulk_in_buffer,
			min(dev->bulk_in_size, count),
			usb491x_read_bulk_callback,
			dev);
	/* tell everybody to leave the URB alone */
	spin_lock_irq(&dev->err_lock);
	dev->ongoing_read = 1;
	spin_unlock_irq(&dev->err_lock);

	/* submit bulk in urb, which means no data to deliver */
	dev->bulk_in_filled = 0;
	dev->bulk_in_copied = 0;

	/* do it */
	rv = usb_submit_urb(dev->bulk_in_urb, GFP_KERNEL);
	if (rv < 0) {
		dev_err(&dev->interface->dev,
			"%s - failed submitting read urb, error %d\n",
			__func__, rv);
		rv = (rv == -ENOMEM) ? rv : -EIO;
		spin_lock_irq(&dev->err_lock);
		dev->ongoing_read = 0;
		spin_unlock_irq(&dev->err_lock);
	}

	return rv;
}

static ssize_t usb491x_read(struct file *file, char *buffer, size_t count,
			 loff_t *ppos)
{
	struct usb_usb491x *dev;
	int rv;
	bool ongoing_io;

	dev = file->private_data;

	/* if we cannot read at all, return EOF */
	if (!dev->bulk_in_urb || !count)
		return 0;

	/* no concurrent readers */
	rv = mutex_lock_interruptible(&dev->io_mutex);
	if (rv < 0)
		return rv;

	if (!dev->interface) {		/* disconnect() was called */
		rv = -ENODEV;
		goto exit;
	}

	/* if IO is under way, we must not touch things */
retry:
	spin_lock_irq(&dev->err_lock);
	ongoing_io = dev->ongoing_read;
	spin_unlock_irq(&dev->err_lock);

	if (ongoing_io) {
		/* nonblocking IO shall not wait */
		if (file->f_flags & O_NONBLOCK) {
			rv = -EAGAIN;
			goto exit;
		}
		/*
		 * IO may take forever
		 * hence wait in an interruptible state
		 */
		rv = wait_event_interruptible(dev->bulk_in_wait,
					      (!dev->ongoing_read));
		if (rv < 0)
			goto exit;
	}

	/* errors must be reported */
	rv = dev->errors;
	if (rv < 0) {
		/* any error is reported once */
		dev->errors = 0;
		/* to preserve notifications about reset */
		rv = (rv == -EPIPE) ? rv : -EIO;
		/* report it */
		goto exit;
	}

	/*
	 * if the buffer is filled we may satisfy the read
	 * else we need to start IO
	 */

	if (dev->bulk_in_filled) {
		/* we had read data */
		size_t available = dev->bulk_in_filled - dev->bulk_in_copied;
		size_t chunk = min(available, count);

		if (!available) {
			/*
			 * all data has been used
			 * actual IO needs to be done
			 */
			rv = usb491x_do_read_io(dev, count);
			if (rv < 0)
				goto exit;
			else
				goto retry;
		}
		/*
		 * data is available
		 * chunk tells us how much shall be copied
		 */

		if (copy_to_user(buffer,
				 dev->bulk_in_buffer + dev->bulk_in_copied,
				 chunk))
			rv = -EFAULT;
		else
			rv = chunk;

		dev->bulk_in_copied += chunk;

		/*
		 * if we are asked for more than we have,
		 * we start IO but don't wait
		 */
		if (available < count)
			usb491x_do_read_io(dev, count - chunk);
	} else {
		/* no data in the buffer */
		rv = usb491x_do_read_io(dev, count);
		if (rv < 0)
			goto exit;
		else
			goto retry;
	}
exit:
	mutex_unlock(&dev->io_mutex);
	return rv;
}

static void usb491x_write_bulk_callback(struct urb *urb)
{
	struct usb_usb491x *dev;

	dev = urb->context;

	/* sync/async unlink faults aren't errors */
	if (urb->status) {
		if (!(urb->status == -ENOENT ||
		    urb->status == -ECONNRESET ||
		    urb->status == -ESHUTDOWN))
			dev_err(&dev->interface->dev,
				"%s - nonzero write bulk status received: %d\n",
				__func__, urb->status);

		spin_lock(&dev->err_lock);
		dev->errors = urb->status;
		spin_unlock(&dev->err_lock);
	}

	if (urb->transfer_buffer_length <= MAX_POOL)
		usb_free_coherent(urb->dev, urb->transfer_buffer_length,
				  urb->transfer_buffer, urb->transfer_dma);

	up(&dev->limit_sem);
}

static ssize_t usb491x_write(struct file *file, const char *user_buffer,
			  size_t count, loff_t *ppos)
{
	struct usb_usb491x *dev;
	int retval = 0;
	struct urb *urb = NULL;
	char *buf = NULL;
	size_t writesize = min_t(size_t, count, (size_t)MAX_TRANSFER);

	dev = file->private_data;

	mutex_lock(&dev->io_mutex);
	if (!dev->interface) {
		retval = -ENODEV;
		goto exit;
	}

	/* verify that we actually have some data to write */
	if (count == 0)
		goto exit;

	/*
	 * limit the number of URBs in flight to stop a user from using up all
	 * RAM
	 */
	if (!(file->f_flags & O_NONBLOCK)) {
		if (down_interruptible(&dev->limit_sem)) {
			retval = -ERESTARTSYS;
			goto exit;
		}
	} else {
		if (down_trylock(&dev->limit_sem)) {
			retval = -EAGAIN;
			goto exit;
		}
	}

	spin_lock_irq(&dev->err_lock);
	retval = dev->errors;
	if (retval < 0) {
		/* any error is reported once */
		dev->errors = 0;
		/* to preserve notifications about reset */
		retval = (retval == -EPIPE) ? retval : -EIO;
	}
	spin_unlock_irq(&dev->err_lock);
	if (retval < 0)
		goto error;

	/* create a urb, and a buffer for it, and copy the data to the urb */
	urb = usb_alloc_urb(0, GFP_KERNEL);
	if (!urb) {
		retval = -ENOMEM;
		goto error;
	}


	if (writesize <= MAX_POOL)
		buf = usb_alloc_coherent(dev->udev, writesize, GFP_KERNEL,
					&urb->transfer_dma);
	else
		buf = kmalloc(writesize, GFP_ATOMIC);

	if (!buf) {
		retval = -ENOMEM;
		goto error;
	}

	if (copy_from_user(buf, user_buffer, writesize)) {
		retval = -EFAULT;
		goto error;
	}

	/* initialize the urb properly */
	usb_fill_bulk_urb(urb, dev->udev,
		usb_sndbulkpipe(dev->udev, dev->bulk_out_endpointAddr), buf,
		writesize, usb491x_write_bulk_callback, dev);
	if (writesize <= MAX_POOL)
		urb->transfer_flags |= URB_NO_TRANSFER_DMA_MAP;
	else
		urb->transfer_flags |= URB_FREE_BUFFER;
	usb_anchor_urb(urb, &dev->submitted);

	/* send the data out the bulk port */
	retval = usb_submit_urb(urb, GFP_KERNEL);
	if (retval) {
		dev_err(&dev->interface->dev,
			"%s - failed submitting write urb, error %d\n",
			__func__, retval);
		goto error_unanchor;
	}

	/*
	 * release our reference to this urb, the USB core will eventually free
	 * it entirely
	 */
	usb_free_urb(urb);
	mutex_unlock(&dev->io_mutex);

	return writesize;

error_unanchor:
	usb_unanchor_urb(urb);
error:
	if (urb) {
		if (writesize <= MAX_POOL)
			usb_free_coherent(dev->udev, writesize,
					  buf,
					  urb->transfer_dma);
		usb_free_urb(urb);
	}
	up(&dev->limit_sem);

exit:
	mutex_unlock(&dev->io_mutex);
	return retval;
}

static unsigned int usb491x_poll(struct file *file, poll_table *wait)
{
	int status = 0;
	struct usb_usb491x *usb_input;

	usb_input = file->private_data;

	mutex_lock(&usb_input->io_mutex);

	if (usb_input->disconnected) {
		status = POLLERR | POLLHUP;
		goto out;
	}

	poll_wait(file, &usb_input->bulk_in_wait, wait);

	if (usb_input->disconnected) {
		status = POLLERR | POLLHUP;
		goto out;
	}

	spin_lock_irq(&usb_input->err_lock);
	if (!usb_input->ongoing_read &&
		(usb_input->bulk_in_filled - usb_input->bulk_in_copied)) {
		status = POLLIN | POLLRDNORM;
	} else if (!usb_input->ongoing_read) {
		/* WA: Temporary unlock err_lock to submit read urb */
		spin_unlock_irq(&usb_input->err_lock);
		usb491x_do_read_io(usb_input, usb_input->bulk_in_size);
		spin_lock_irq(&usb_input->err_lock);
	}

	spin_unlock_irq(&usb_input->err_lock);

out:
	mutex_unlock(&usb_input->io_mutex);
	return status;
}

static const struct file_operations usb491x_fops = {
	.owner =	THIS_MODULE,
	.read =		usb491x_read,
	.write =	usb491x_write,
	.open =		usb491x_open,
	.release =	usb491x_release,
	.flush =	usb491x_flush,
	.llseek =	noop_llseek,
	.poll	=	usb491x_poll,
};

static int usb491x_probe(struct usb_interface *interface,
		      const struct usb_device_id *id)
{
	struct usb_usb491x *dev;
	struct usb_host_interface *iface_desc;
	struct usb_endpoint_descriptor *endpoint;
	size_t buffer_size;
	int i;
	int retval = -ENOMEM;

	/* allocate memory for our device state and initialize it */
	dev = kzalloc(sizeof(*dev), GFP_KERNEL);
	if (!dev)
		return -ENOMEM;

	kref_init(&dev->kref);
	sema_init(&dev->limit_sem, WRITES_IN_FLIGHT);
	mutex_init(&dev->io_mutex);
	spin_lock_init(&dev->err_lock);
	init_usb_anchor(&dev->submitted);
	init_waitqueue_head(&dev->bulk_in_wait);

	dev->udev = usb_get_dev(interface_to_usbdev(interface));
	dev->interface = interface;

	/* set up the endpoint information */
	/* use only the first bulk-in and bulk-out endpoints */
	iface_desc = interface->cur_altsetting;
	for (i = 0; i < iface_desc->desc.bNumEndpoints; ++i) {
		endpoint = &iface_desc->endpoint[i].desc;

		if (!dev->bulk_in_endpointAddr &&
		    usb_endpoint_is_bulk_in(endpoint)) {
			/* we found a bulk in endpoint */
			buffer_size = usb_endpoint_maxp(endpoint);
			dev->bulk_in_size = buffer_size;
			dev->bulk_in_endpointAddr = endpoint->bEndpointAddress;
			dev->bulk_in_buffer = kmalloc(buffer_size, GFP_KERNEL);
			if (!dev->bulk_in_buffer) {
				dev_err(&interface->dev,
					"Could not allocate bulk_in_buffer\n");
				goto error;
			}
			dev->bulk_in_urb = usb_alloc_urb(0, GFP_KERNEL);
			if (!dev->bulk_in_urb) {
				dev_err(&interface->dev,
					"Could not allocate bulk_in_urb\n");
				goto error;
			}
		}

		if (!dev->bulk_out_endpointAddr &&
		    usb_endpoint_is_bulk_out(endpoint)) {
			/* we found a bulk out endpoint */
			dev->bulk_out_endpointAddr = endpoint->bEndpointAddress;
		}
	}
	if (!(dev->bulk_in_endpointAddr && dev->bulk_out_endpointAddr)) {
		dev_err(&interface->dev,
			"Could not find both bulk-in and bulk-out endpoints\n");
		goto error;
	}

	/* save our data pointer in this interface device */
	usb_set_intfdata(interface, dev);

	dev->usb491x_dev.minor = MISC_DYNAMIC_MINOR;
	dev->usb491x_dev.name = "usb491x";
	dev->usb491x_dev.fops = &usb491x_fops;
	dev->usb491x_dev.parent = &interface->dev;

	retval = misc_register(&dev->usb491x_dev);
	if (retval != 0) {
		pr_err("%s: misc_register() failed", __func__);
		goto misc_dereg;
	}

	dev_info(&interface->dev,
		 "USB USB491x host device now attached to USBIAP-%d",
		 dev->usb491x_dev.minor);

	return 0;

misc_dereg:
	usb_set_intfdata(interface, NULL);

error:
	if (dev)
		/* this frees allocated memory */
		kref_put(&dev->kref, usb491x_delete);
	return retval;
}

static void usb491x_disconnect(struct usb_interface *interface)
{
	struct usb_usb491x *dev;
	int minor;

	dev = usb_get_intfdata(interface);
	usb_set_intfdata(interface, NULL);
	minor = dev->usb491x_dev.minor;

	/* prevent more I/O from starting */
	mutex_lock(&dev->io_mutex);
	dev->disconnected = true;
	dev->interface = NULL;
	mutex_unlock(&dev->io_mutex);

	usb_kill_urb(dev->bulk_in_urb);
	usb_kill_anchored_urbs(&dev->submitted);

	misc_deregister(&dev->usb491x_dev);
	pr_info("%s: device unregistered\n", __func__);

	dev_info(&interface->dev, "USB USB491x Host #%d now disconnected",
		 minor);

	/* decrement our usage count */
	kref_put(&dev->kref, usb491x_delete);

}

static void usb491x_draw_down(struct usb_usb491x *dev)
{
	int time;

	time = usb_wait_anchor_empty_timeout(&dev->submitted, 1000);
	if (!time)
		usb_kill_anchored_urbs(&dev->submitted);
	usb_kill_urb(dev->bulk_in_urb);
}

static int usb491x_suspend(struct usb_interface *intf, pm_message_t message)
{
	struct usb_usb491x *dev = usb_get_intfdata(intf);

	if (!dev)
		return 0;
	usb491x_draw_down(dev);
	return 0;
}

static int usb491x_resume(struct usb_interface *intf)
{
	return 0;
}

static int usb491x_pre_reset(struct usb_interface *intf)
{
	struct usb_usb491x *dev = usb_get_intfdata(intf);

	mutex_lock(&dev->io_mutex);
	usb491x_draw_down(dev);

	return 0;
}

static int usb491x_post_reset(struct usb_interface *intf)
{
	struct usb_usb491x *dev = usb_get_intfdata(intf);

	/* we are sure no URBs are active - no locking needed */
	dev->errors = -EPIPE;
	mutex_unlock(&dev->io_mutex);

	return 0;
}

static struct usb_driver usb491x_driver = {
	.name =		"usb491x",
	.probe =	usb491x_probe,
	.disconnect =	usb491x_disconnect,
	.suspend =	usb491x_suspend,
	.resume =	usb491x_resume,
	.pre_reset =	usb491x_pre_reset,
	.post_reset =	usb491x_post_reset,
	.id_table =	id_table,
	.supports_autosuspend = 1,
};

module_usb_driver(usb491x_driver);

MODULE_LICENSE("GPL v2");
