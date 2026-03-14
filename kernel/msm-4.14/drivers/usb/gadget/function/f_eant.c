/*
 * f_eant.c - USB peripheral eant configuration driver

 * This program is free software; you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; either version 2 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.
 */
/* #define DEBUG */
/* #define VERBOSE_DEBUG */

#include <linux/slab.h>
#include <linux/kernel.h>
#include <linux/device.h>

#include <linux/utsname.h>
#include <linux/module.h>
#include <linux/cdev.h>
#include <linux/mutex.h>
#include <linux/poll.h>
#include <linux/uaccess.h>
#include <linux/wait.h>
#include <linux/delay.h>
#include <linux/usb/composite.h>

#define DEVNAME				"ipodeant"
#define WRITE_BUFLEN			(4096)
#define READ_BUFLEN			(4096 * 2)
#define NUM_READ_BUFS			(5)
#define WAIT_TIMEOUT			(100)	/* 100ms */
#define STRING_INTERFACE_IDX		0
#define STRING_INTERFACE_MAX_LEN	255	/* limited by 1 byte bLength */
#define EANT_USB_CLASS_VENDOR_SPEC	0xFF
#define EANT_USB_SUBCLASS		0xF0

static int major;
static struct class *eantg_class;

static int eant_setup(struct usb_function *f,
			const struct usb_ctrlrequest *ctrl);
static int eantg_setup(void);
static void eantg_cleanup(void);

struct f_eant_opts {
	struct usb_function_instance func_inst;
	bool bound;
	int refcnt;

	/*
	 * Read/write access to configfs attributes is handled by configfs.
	 *
	 * This is to protect the data from concurrent access by read/write
	 * and create symlink/remove symlink.
	 */
	struct mutex lock;

	char intf_str[STRING_INTERFACE_MAX_LEN];
};

struct f_eant {
	struct cdev		cdev;
	spinlock_t		spinlock;
	wait_queue_head_t	read_queue;
	wait_queue_head_t	write_queue;
	struct mutex		lock_io;
	bool			write_pending;
	int			rx_pending_bytes;
	struct list_head	read_reqs_free;
	struct list_head	read_reqs_done;
	struct usb_request	*cur_rx_req;
	int			rx_ofset;
	struct usb_request	*req_in_ep;
	struct usb_function	func;
	struct usb_ep		*in_ep;
	struct usb_ep		*out_ep;
	size_t			rx_offset;
	int			online;
	bool			connected;
	int			opened;
	int			cur_alt;
};

static struct f_eant eant_gadget;

enum eant_alt_settings {
	EANT_ALT_SETTING_NOP = 0,
	EANT_ALT_SETTING_OUT,
	/* Please keep this last */
	EANT_ALT_SETTING_COUNT
};

/* function-specific strings: set through configfs
 * string IDs are assigned dynamically
 */
static struct usb_string strings_eant[] = {
	[STRING_INTERFACE_IDX].s = "",
	{} /* end of list */
};

static struct usb_gadget_strings stringtab_eant = {
	.language	= 0x0409,	/* en-us */
	.strings	= strings_eant,
};

static struct usb_gadget_strings *eant_strings[] = {
	&stringtab_eant,
	NULL,
};

static struct usb_interface_descriptor eant_nop_intf_desc = {
	.bLength		= USB_DT_INTERFACE_SIZE,
	.bDescriptorType	= USB_DT_INTERFACE,
	.bInterfaceNumber	= 1,
	.bAlternateSetting	= EANT_ALT_SETTING_NOP,
	.bNumEndpoints		= 0,
	.bInterfaceClass	= EANT_USB_CLASS_VENDOR_SPEC,
	.bInterfaceSubClass	= EANT_USB_SUBCLASS,
	.bInterfaceProtocol	= 0x01,
	.iInterface		= 0x00,
};


static struct usb_interface_descriptor eant_out_intf = {
	.bLength		= USB_DT_INTERFACE_SIZE,
	.bDescriptorType	= USB_DT_INTERFACE,
	.bInterfaceNumber	= 1,
	.bAlternateSetting	= EANT_ALT_SETTING_OUT,
	.bNumEndpoints		= 2,
	.bInterfaceClass	= EANT_USB_CLASS_VENDOR_SPEC,
	.bInterfaceSubClass	= EANT_USB_SUBCLASS,
	.bInterfaceProtocol	= 0x01,
	.iInterface		= 0x00,
};


/* full speed support: */

static struct usb_endpoint_descriptor fs_source_desc = {
	.bLength		= USB_DT_ENDPOINT_SIZE,
	.bDescriptorType	= USB_DT_ENDPOINT,
	.bEndpointAddress	= USB_DIR_IN,
	.bmAttributes		= USB_ENDPOINT_XFER_BULK,
};

static struct usb_endpoint_descriptor fs_sink_desc = {
	.bLength		= USB_DT_ENDPOINT_SIZE,
	.bDescriptorType	= USB_DT_ENDPOINT,
	.bEndpointAddress	= USB_DIR_OUT,
	.bmAttributes		= USB_ENDPOINT_XFER_BULK,
};

static struct usb_descriptor_header *fs_eant_out_descs[] = {
	(struct usb_descriptor_header *) &eant_nop_intf_desc,
	(struct usb_descriptor_header *) &eant_out_intf,
	(struct usb_descriptor_header *) &fs_source_desc,
	(struct usb_descriptor_header *) &fs_sink_desc,
	NULL,
};

/* high speed support: */
static struct usb_endpoint_descriptor hs_source_desc = {
	.bLength	 = USB_DT_ENDPOINT_SIZE,
	.bDescriptorType = USB_DT_ENDPOINT,
	.bmAttributes	 = USB_ENDPOINT_XFER_BULK,
	.wMaxPacketSize	 = cpu_to_le16(512),
};

static struct usb_endpoint_descriptor hs_sink_desc = {
	.bLength	 = USB_DT_ENDPOINT_SIZE,
	.bDescriptorType = USB_DT_ENDPOINT,
	.bmAttributes	 = USB_ENDPOINT_XFER_BULK,
	.wMaxPacketSize	 = cpu_to_le16(512),
};

static struct usb_descriptor_header *hs_eant_out_descs[] = {
	(struct usb_descriptor_header *) &eant_nop_intf_desc,
	(struct usb_descriptor_header *) &eant_out_intf,
	(struct usb_descriptor_header *) &hs_source_desc,
	(struct usb_descriptor_header *) &hs_sink_desc,
	NULL,
};

static inline struct f_eant *func_to_eantg(struct usb_function *f)
{
	return container_of(f, struct f_eant, func);
}

static void f_eantg_req_complete_out(struct usb_ep *ep, struct usb_request *req)
{
	struct f_eant *eantg = ep->driver_data;
	unsigned long flags;

	pr_debug("%s: entered\n", __func__);
	if (!eantg)
		return;

	spin_lock_irqsave(&eantg->spinlock, flags);
	if (req->status)
		pr_err("%s: rx failed, code %d\n", __func__, req->status);

	if (!req->status && req->actual > 0)
		list_add_tail(&req->list, &eantg->read_reqs_done);
	else
		list_add_tail(&req->list, &eantg->read_reqs_free);

	spin_unlock_irqrestore(&eantg->spinlock, flags);

	wake_up_interruptible(&eantg->read_queue);
}

static int setup_rx_req(struct f_eant *eantg)
{
	int status = 0;
	unsigned long flags;

	pr_debug("%s: entered\n", __func__);
	spin_lock_irqsave(&eantg->spinlock, flags);

	if (!eantg->online) {
		spin_unlock_irqrestore(&eantg->spinlock, flags);
		pr_warn("%s: gadget is not connected\n", __func__);
		return -EIO;
	}

	if (!list_empty(&eantg->read_reqs_free)) {
		struct usb_request *req;

		req = list_entry(eantg->read_reqs_free.next,
				 struct usb_request, list);
		list_del_init(&req->list);
		/* queue a request */
		req->status   = 0;
		req->length   = READ_BUFLEN;
		req->complete = f_eantg_req_complete_out;
		req->context  = eantg;
		spin_unlock_irqrestore(&eantg->spinlock, flags);

		status = usb_ep_queue(eantg->out_ep, req, GFP_ATOMIC);
		if (status < 0) {
			spin_lock_irqsave(&eantg->spinlock, flags);
			list_add(&req->list, &eantg->read_reqs_free);
			spin_unlock_irqrestore(&eantg->spinlock, flags);
			pr_err_ratelimited("usb_ep_queue error on bulk out endpoint: %d\n",
					(int) status);
		}
	} else {
		pr_debug("%s: read_reqs_free empty (%d)\n",
			__func__, list_empty(&eantg->read_reqs_free));
		spin_unlock_irqrestore(&eantg->spinlock, flags);
	}

	return status;
}

static ssize_t f_eantg_read(struct file *file, char __user *buffer,
		size_t count, loff_t *ptr)
{
	struct f_eant *eantg = file->private_data;
	struct usb_request *cur_req;
	ssize_t read_size, bytes_copied;
	ssize_t status = -ENOMEM;
	unsigned long flags;

	pr_debug("%s: entered\n", __func__);
	if (!count)
		return 0;

	if (!access_ok(VERIFY_WRITE, buffer, count))
		return -EFAULT;

	mutex_lock(&eantg->lock_io);
	spin_lock_irqsave(&eantg->spinlock, flags);
	if (!eantg->online) {
		spin_unlock_irqrestore(&eantg->spinlock, flags);
		status = -EIO;
		goto done;
	}

	if (file->f_flags & (O_NONBLOCK|O_NDELAY)) {
		if (list_empty(&eantg->read_reqs_done) && !eantg->cur_rx_req) {
			spin_unlock_irqrestore(&eantg->spinlock, flags);
			status = -EAGAIN;
			goto done;
		}
	}
	while (list_empty(&eantg->read_reqs_done) && !eantg->cur_rx_req) {
		spin_unlock_irqrestore(&eantg->spinlock, flags);

		/* queue a request */
		status = setup_rx_req(eantg);
		if (!status)
			status = wait_event_interruptible(eantg->read_queue,
					!list_empty(&eantg->read_reqs_done) ||
					!eantg->online);

		spin_lock_irqsave(&eantg->spinlock, flags);
		if (status != 0) {
			spin_unlock_irqrestore(&eantg->spinlock, flags);
			DBG(eantg->func.config->cdev,
				"wait_event_interruptible int: %d\n",
				(int) status);
			goto done;
		} else if (!eantg->online) {
			spin_unlock_irqrestore(&eantg->spinlock, flags);
			status = -EIO;
			DBG(eantg->func.config->cdev, "Gadget went offline\n");
			goto done;
		}
	}

	if (eantg->cur_rx_req) {
		cur_req = eantg->cur_rx_req;
		eantg->cur_rx_req = NULL;
	} else {
		eantg->rx_offset = 0;
		cur_req = list_entry(eantg->read_reqs_done.next,
					struct usb_request, list);
		list_del_init(&cur_req->list);
	}

	if ((cur_req->actual - eantg->rx_offset) > count)
		read_size = count;
	else
		read_size = cur_req->actual - eantg->rx_offset;
	spin_unlock_irqrestore(&eantg->spinlock, flags);

	status = copy_to_user(buffer, cur_req->buf + eantg->rx_offset,
				read_size);
	if (status < 0)
		goto done;

	spin_lock_irqsave(&eantg->spinlock, flags);
	bytes_copied = read_size - status;
	if ((cur_req->actual > eantg->rx_offset + bytes_copied) &&
		eantg->online) {
		eantg->rx_offset += bytes_copied;
		eantg->cur_rx_req = cur_req;
	} else {
		list_add(&cur_req->list, &eantg->read_reqs_free);
	}
	status = bytes_copied;
	spin_unlock_irqrestore(&eantg->spinlock, flags);

done:
	mutex_unlock(&eantg->lock_io);
	return status;
}

static void f_eantg_req_complete_in(struct usb_ep *ep, struct usb_request *req)
{
	struct f_eant *eantg = ep->driver_data;
	unsigned long flags;

	pr_debug("%s: entered\n", __func__);
	if (req->status != 0) {
		if (req->status == -ECONNRESET) /* Request was cancelled */
			usb_ep_fifo_flush(ep);
	}

	spin_lock_irqsave(&eantg->spinlock, flags);
	eantg->write_pending = 0;
	spin_unlock_irqrestore(&eantg->spinlock, flags);
	wake_up_interruptible(&eantg->write_queue);
}

static ssize_t f_eantg_write(struct file *file, const char __user *buffer,
		size_t count, loff_t *offp)
{
	struct f_eant *eantg  = file->private_data;
	ssize_t status = -EIO;
	unsigned long flags;

	pr_debug("%s: entered\n", __func__);

	if (!access_ok(VERIFY_READ, buffer, count)) {
		pr_err("%s: access denied\n", __func__);
		return -EFAULT;
	}

	mutex_lock(&eantg->lock_io);
	spin_lock_irqsave(&eantg->spinlock, flags);
	if (!eantg->online) {
		spin_unlock_irqrestore(&eantg->spinlock, flags);
		status = -EIO;
		goto done;
	}
	spin_unlock_irqrestore(&eantg->spinlock, flags);

	status = wait_event_interruptible(eantg->write_queue,
					  eantg->write_pending == 0);
	if (status != 0) {
		DBG(eantg->func.config->cdev,
			"wait_event_interruptible int: %d\n",
			(int) status);
		goto done;
	}

	status = copy_from_user(eantg->req_in_ep->buf, buffer,
				(count > WRITE_BUFLEN) ? WRITE_BUFLEN : count);
	if (status < 0) {
		ERROR(eantg->func.config->cdev,
			"copy_from_user error, status %d\n",
			(int) status);
		goto done;
	}

	spin_lock_irqsave(&eantg->spinlock, flags);
	eantg->req_in_ep->status   = 0;
	eantg->req_in_ep->zero     = 0;
	eantg->req_in_ep->length   = (count > WRITE_BUFLEN) ?
					WRITE_BUFLEN : count;
	eantg->req_in_ep->complete = f_eantg_req_complete_in;
	eantg->req_in_ep->context  = eantg;
	eantg->write_pending = 1;
	spin_unlock_irqrestore(&eantg->spinlock, flags);

	status = usb_ep_queue(eantg->in_ep, eantg->req_in_ep, GFP_ATOMIC);

	spin_lock_irqsave(&eantg->spinlock, flags);
	if (status < 0) {
		eantg->write_pending = 0;
		spin_unlock_irqrestore(&eantg->spinlock, flags);
		ERROR(eantg->func.config->cdev,
			"usb_ep_queue error on bulk in endpoint: %d\n",
			(int) status);
		goto done;
	}

	while (eantg->write_pending) {
		spin_unlock_irqrestore(&eantg->spinlock, flags);

		status = wait_event_interruptible(eantg->write_queue,
						  (eantg->write_pending == 0));
		if (status < 0) {
			DBG(eantg->func.config->cdev,
				"wait_event_interruptible bulk in: %d\n",
				(int) status);
			goto done;
		}
		spin_lock_irqsave(&eantg->spinlock, flags);
	}

	if (!eantg->online || eantg->req_in_ep->status) {
		DBG(eantg->func.config->cdev, "Gadget went offline\n");
		status = -EIO;
	} else {
		DBG(eantg->func.config->cdev, "Sent %d bytes\n",
				eantg->req_in_ep->length);
		status = eantg->req_in_ep->length;
	}
	spin_unlock_irqrestore(&eantg->spinlock, flags);
done:

	mutex_unlock(&eantg->lock_io);
	return status;
}

static unsigned int f_eantg_poll(struct file *file, poll_table *wait)
{
	int status = POLLERR;
	struct f_eant *eantg;
	unsigned long flags;

	pr_debug_ratelimited("%s\n", __func__);

	eantg = file->private_data;

	mutex_lock(&eantg->lock_io);
	spin_lock_irqsave(&eantg->spinlock, flags);
	if (eantg->online) {
		if (!list_empty(&eantg->read_reqs_done) || eantg->cur_rx_req) {
			spin_unlock_irqrestore(&eantg->spinlock, flags);
			status = POLLIN | POLLRDNORM;
			goto out;
		}
		spin_unlock_irqrestore(&eantg->spinlock, flags);

		status = setup_rx_req(eantg);
		if (status) {
			pr_err_ratelimited("%s: failed to setup OUT req\n",
					   __func__);
			goto out;
		}

		status = 0;
		poll_wait(file, &eantg->read_queue, wait);
		spin_lock_irqsave(&eantg->spinlock, flags);
		if (!list_empty(&eantg->read_reqs_done) || eantg->cur_rx_req)
			status = POLLIN | POLLRDNORM;
	}
	spin_unlock_irqrestore(&eantg->spinlock, flags);

out:
	pr_debug_ratelimited("%s: ret %d\n", __func__, status);
	mutex_unlock(&eantg->lock_io);
	return status;
}

static int f_eantg_release(struct inode *inode, struct file *fd)
{
	unsigned long flags;
	struct f_eant *eantg = container_of(inode->i_cdev,
							struct f_eant, cdev);
	pr_debug("%s\n", __func__);

	spin_lock_irqsave(&eantg->spinlock, flags);
	eantg->opened = 0;
	spin_unlock_irqrestore(&eantg->spinlock, flags);

	fd->private_data = NULL;

	return 0;
}

static int f_eantg_open(struct inode *inode, struct file *fd)
{
	struct f_eant *eantg =
			container_of(inode->i_cdev, struct f_eant, cdev);
	unsigned long flags;

	pr_debug("%s\n", __func__);

	spin_lock_irqsave(&eantg->spinlock, flags);
	if (eantg->opened) {
		spin_unlock_irqrestore(&eantg->spinlock, flags);
		pr_err("%s: open failed", __func__);
		return -EBUSY;
	}
	eantg->opened = 1;
	spin_unlock_irqrestore(&eantg->spinlock, flags);

	fd->private_data = eantg;
	return 0;
}

const struct file_operations f_eantg_fops = {
	.owner		= THIS_MODULE,
	.open		= f_eantg_open,
	.release	= f_eantg_release,
	.write		= f_eantg_write,
	.read		= f_eantg_read,
	.poll		= f_eantg_poll,
};

static int eant_bind(struct usb_configuration *c, struct usb_function *f)
{
	struct f_eant *ss = func_to_eantg(f);
	int status, id, i;
	struct usb_ep *in_ep, *out_ep;

	pr_debug("%s\n", __func__);

	/* allocate string ID(s) */
	id = usb_string_id(c->cdev);
	if (id < 0)
		return id;

	mutex_lock(&ss->lock_io);

	strings_eant[STRING_INTERFACE_IDX].id = id;
	eant_out_intf.iInterface = id;
	eant_nop_intf_desc.iInterface = id;

	/* allocate interface ID(s) */
	status = usb_interface_id(c, f);
	if (status < 0)
		goto fail;
	eant_out_intf.bInterfaceNumber = status;
	eant_nop_intf_desc.bInterfaceNumber = status;

	pr_info("%s: Interface id is: %d\n", __func__, (int) status);

	/* allocate instance-specific endpoints */
	status = -ENODEV;
	in_ep = usb_ep_autoconfig(c->cdev->gadget, &fs_source_desc);
	if (!in_ep)
		goto fail;
	ss->in_ep = in_ep;

	/* preallocate request and buffer */
	status = -ENOMEM;
	ss->req_in_ep = usb_ep_alloc_request(ss->in_ep, GFP_KERNEL);
	if (!ss->req_in_ep)
		goto fail;

	ss->req_in_ep->length = WRITE_BUFLEN;
	ss->req_in_ep->buf = kmalloc(ss->req_in_ep->length, GFP_KERNEL);
	if (!ss->req_in_ep->buf)
		goto fail;

	status = -ENODEV;
	out_ep = usb_ep_autoconfig(c->cdev->gadget, &fs_sink_desc);
	if (!out_ep)
		goto fail;
	ss->out_ep = out_ep;

	status = -ENOMEM;
	INIT_LIST_HEAD(&ss->read_reqs_free);
	INIT_LIST_HEAD(&ss->read_reqs_done);

	/* preallocate read requests and buffers */
	for (i = 0; i < NUM_READ_BUFS; i++) {
		struct usb_request *req_out;

		req_out = usb_ep_alloc_request(ss->out_ep, GFP_KERNEL);
		if (!req_out)
			goto fail;

		req_out->length = READ_BUFLEN;
		req_out->buf = kmalloc(req_out->length, GFP_KERNEL);
		if (!req_out->buf) {
			usb_ep_free_request(ss->out_ep, req_out);
			goto fail;
		}
		list_add_tail(&req_out->list, &ss->read_reqs_free);
	}

	/* support high speed hardware */
	if (gadget_is_dualspeed(c->cdev->gadget)) {
		hs_source_desc.bEndpointAddress =
				fs_source_desc.bEndpointAddress;
		hs_sink_desc.bEndpointAddress =
				fs_sink_desc.bEndpointAddress;
	}

	pr_info("%s speed %s: IN/%s, OUT/%s\n",
		gadget_is_dualspeed(c->cdev->gadget) ? "dual" : "full",
		f->name, ss->in_ep->name, ss->out_ep->name);

	ss->connected = 1;

	mutex_unlock(&ss->lock_io);

	return 0;

fail:
	if (ss->in_ep != NULL) {
		if (ss->req_in_ep != NULL) {
			kfree(ss->req_in_ep->buf);
			usb_ep_free_request(ss->in_ep, ss->req_in_ep);
			ss->req_in_ep = NULL;
		}
		ss->in_ep = NULL;
	}
	if (ss->out_ep != NULL) {
		while (!list_empty(&ss->read_reqs_free)) {
			struct list_head *head = &ss->read_reqs_free;
			struct usb_request *req = list_entry(head->next,
							struct usb_request,
							list);
			list_del_init(&req->list);
			kfree(req->buf);
			usb_ep_free_request(ss->out_ep, req);
		}
		ss->out_ep = NULL;
	}

	mutex_unlock(&ss->lock_io);
	return status;
}

static void eant_unbind(struct usb_configuration *c, struct usb_function *f)
{

	struct f_eant *ss = func_to_eantg(f);

	pr_debug("%s\n", __func__);

	mutex_lock(&ss->lock_io);
	ss->connected = 0;
	ss->write_pending = 0;
	if (ss->in_ep != NULL) {
		if (ss->req_in_ep != NULL) {
			kfree(ss->req_in_ep->buf);
			usb_ep_free_request(ss->in_ep, ss->req_in_ep);
			ss->req_in_ep = NULL;
		}
		ss->in_ep = NULL;
	}
	if (ss->out_ep != NULL) {
		while (!list_empty(&ss->read_reqs_free)) {
			struct list_head *head = &ss->read_reqs_free;
			struct usb_request *req = list_entry(head->next,
							struct usb_request,
							list);
			list_del_init(&req->list);
			kfree(req->buf);
			usb_ep_free_request(ss->out_ep, req);
		}
		while (!list_empty(&ss->read_reqs_done)) {
			struct list_head *head = &ss->read_reqs_done;
			struct usb_request *req = list_entry(head->next,
							     struct usb_request,
							     list);
			list_del_init(&req->list);
			kfree(req->buf);
			usb_ep_free_request(ss->out_ep, req);
		}

		ss->out_ep = NULL;
	}
	mutex_unlock(&ss->lock_io);
}

static void eant_reset_interface(struct usb_function *f)
{
	unsigned long flags;
	struct f_eant *ss = func_to_eantg(f);

	pr_debug("%s\n", __func__);

	spin_lock_irqsave(&ss->spinlock, flags);
	/* reset interface if it was enabled */
	if (ss->online) {
		ss->online = 0;
		ss->rx_offset = 0;
		ss->write_pending = 0;
		if (ss->cur_rx_req) {
			list_add_tail(&ss->cur_rx_req->list,
					&ss->read_reqs_free);
			ss->cur_rx_req = NULL;
		}
	}
	spin_unlock_irqrestore(&ss->spinlock, flags);

	usb_ep_disable(ss->in_ep);
	usb_ep_disable(ss->out_ep);
}

static int enable_eant_inout(struct usb_composite_dev *cdev,
				struct usb_function *f, struct f_eant *ss)
{
	int result = 0;
	unsigned long flags;

	pr_debug("%s\n", __func__);

	if (config_ep_by_speed(cdev->gadget, f, ss->in_ep) ||
	    config_ep_by_speed(cdev->gadget, f, ss->out_ep)) {
		goto fail;
	}

	/* Enable bulk-in endpoint */
	result = usb_ep_enable(ss->in_ep);
	if (result < 0)
		goto fail;

	/* Enable bulk-out endpoint */
	result = usb_ep_enable(ss->out_ep);
	if (result < 0) {
		usb_ep_disable(ss->in_ep);
		goto fail;
	}

	spin_lock_irqsave(&ss->spinlock, flags);
	ss->in_ep->driver_data = ss;
	ss->out_ep->driver_data = ss;
	ss->online = 1;
	spin_unlock_irqrestore(&ss->spinlock, flags);

	DBG(cdev, "%s enabled\n", ss->func.name);
fail:
	return result;
}

static int eant_get_alt(struct usb_function *f, unsigned intf)
{
	struct f_eant *ss = func_to_eantg(f);

	pr_debug("%s return %i\n", __func__, ss->cur_alt);
	return ss->cur_alt;
}

static int eant_set_alt(struct usb_function *f, unsigned intf, unsigned alt)
{
	struct f_eant *ss = func_to_eantg(f);
	struct usb_composite_dev *cdev = f->config->cdev;
	unsigned long flags;
	int res = 0;

	pr_info("%s: (intf=%u, alt=%u)\n", __func__, intf, alt);

	if (alt >= EANT_ALT_SETTING_COUNT)
		return -EINVAL;

	eant_reset_interface(f);
	if (alt == EANT_ALT_SETTING_OUT)
		res = enable_eant_inout(cdev, f, ss);

	if (res < 0) {
		pr_err("%s failed: err = %d", __func__, res);
		return res;
	}

	spin_lock_irqsave(&ss->spinlock, flags);
	ss->cur_alt = (int) alt;
	spin_unlock_irqrestore(&ss->spinlock, flags);

	pr_debug("%s finished: set alt #%i\n", __func__, alt);
	return res;
}

static void eant_disable(struct usb_function *f)
{
	struct f_eant *ss = func_to_eantg(f);

	pr_debug("%s\n", __func__);

	eant_reset_interface(f);

	wake_up_interruptible(&ss->read_queue);
	wake_up_interruptible(&ss->write_queue);
}

static void eant_free(struct usb_function *f)
{
	struct f_eant_opts *opts;

	pr_debug("%s: entered\n", __func__);

	opts = container_of(f->fi, struct f_eant_opts, func_inst);
	mutex_lock(&opts->lock);
	opts->refcnt--;
	mutex_unlock(&opts->lock);
}

static struct usb_function *eant_alloc(struct usb_function_instance *fi)
{
	struct f_eant_opts  *opts;

	pr_debug("%s\n", __func__);

	opts = container_of(fi, struct f_eant_opts, func_inst);
	strings_eant[STRING_INTERFACE_IDX].s = opts->intf_str;

	mutex_lock(&opts->lock);
	if (opts->refcnt) {
		mutex_unlock(&opts->lock);
		pr_err("%s: only one function instance supported\n", __func__);
		return ERR_PTR(-EBUSY);
	}
	opts->refcnt++;
	mutex_unlock(&opts->lock);

	return &eant_gadget.func;
}

static inline struct f_eant_opts *to_f_eant_opts(struct config_item *item)
{
	return container_of(to_config_group(item), struct f_eant_opts,
				func_inst.group);
}

static ssize_t f_eant_opts_interface_string_show(struct config_item *item,
						   char *page)
{
	struct f_eant_opts *opts = to_f_eant_opts(item);
	int ret = -ENODATA;

	mutex_lock(&opts->lock);
	if (strings_eant[STRING_INTERFACE_IDX].s)
		ret = strlcpy(page, strings_eant[STRING_INTERFACE_IDX].s,
				strlen(strings_eant[STRING_INTERFACE_IDX].s));
	mutex_unlock(&opts->lock);

	return ret;
}

static ssize_t f_eant_opts_interface_string_store(struct config_item *item,
						    const char *buf, size_t len)
{
	int ret = 0;
	struct f_eant_opts *opts = to_f_eant_opts(item);

	mutex_lock(&opts->lock);
	ret = strlcpy(opts->intf_str, buf, sizeof(opts->intf_str));
	/* trim newline */
	opts->intf_str[strcspn(opts->intf_str, "\n")] = '\0';
	mutex_unlock(&opts->lock);

	return ret;
}

/* path to this attribute:
 * /config/usb_gadget/g1/functions/eant.0/interface_string
 */
CONFIGFS_ATTR(f_eant_opts_, interface_string);

static void eant_attr_release(struct config_item *item)
{
	struct f_eant_opts *opts = to_f_eant_opts(item);

	usb_put_function_instance(&opts->func_inst);
}

static struct configfs_item_operations eant_item_ops = {
	.release	= eant_attr_release,
};

static struct configfs_attribute *eant_attrs[] = {
	&f_eant_opts_attr_interface_string,
	NULL,
};

static struct config_item_type eant_func_type = {
	.ct_item_ops	= &eant_item_ops,
	.ct_attrs	= eant_attrs,
	.ct_owner	= THIS_MODULE,
};

static void eant_free_inst(struct usb_function_instance *f)
{
	struct f_eant_opts *opts;

	opts = container_of(f, struct f_eant_opts, func_inst);
	kfree(opts);
	eantg_cleanup();
}

static struct usb_function_instance *eant_alloc_inst(void)
{
	struct f_eant_opts *opts;
	int status;

	opts = kzalloc(sizeof(*opts), GFP_KERNEL);
	if (!opts)
		return ERR_PTR(-ENOMEM);

	status = eantg_setup();
	if (status < 0) {
		kfree(opts);
		return ERR_PTR(status);
	}

	mutex_init(&opts->lock);
	opts->func_inst.free_func_inst = eant_free_inst;

	config_group_init_type_name(&opts->func_inst.group,
				    "", &eant_func_type);
	return &opts->func_inst;
}


static int eant_setup(struct usb_function *f,
		const struct usb_ctrlrequest *ctrl)
{
	struct usb_composite_dev *cdev = f->config->cdev;
	struct usb_request *req = cdev->req;
	int value = -EOPNOTSUPP;
	u16 w_index = le16_to_cpu(ctrl->wIndex);
	u16 w_value = le16_to_cpu(ctrl->wValue);
	u16 w_length = le16_to_cpu(ctrl->wLength);

	/* composite driver infrastructure handles everything except
	 * the two control test requests.
	 */

	pr_debug("%s: %d  %d\n", __func__, ctrl->bRequestType, ctrl->bRequest);
	switch ((ctrl->bRequestType << 8) | ctrl->bRequest) {
	/*
	 * These are the same vendor-specific requests supported by
	 * Intel's USB 2.0 compliance test devices.  We exceed that
	 * device spec by allowing multiple-packet requests.
	 *
	 * NOTE:  the Control-OUT data stays in req->buf ... better
	 * would be copying it into a scratch buffer, so that other
	 * requests may safely intervene.
	 */
	case ((USB_DIR_OUT | USB_TYPE_CLASS | USB_RECIP_INTERFACE) << 8):
		pr_debug("%s: IN brequest11\n", __func__);
		break;

	case ((USB_DIR_IN | USB_TYPE_CLASS | USB_RECIP_INTERFACE) << 8):
		pr_debug("%s: IN brequest22\n", __func__);
		break;

	case 0x5b: /* control WRITE test -- fill the buffer */
		if (ctrl->bRequestType != (USB_DIR_OUT|USB_TYPE_VENDOR))
			goto unknown;
		if (w_value || w_index)
			break;
		/* just read that many bytes into the buffer */
		if (w_length > req->length)
			break;
		value = w_length;
		break;
	case 0x5c: /* control READ test -- return the buffer */
		if (ctrl->bRequestType != (USB_DIR_IN|USB_TYPE_VENDOR))
			goto unknown;
		if (w_value || w_index)
			break;
		/* expect those bytes are still in the buffer; send back */
		if (w_length > req->length)
			break;
		value = w_length;
		break;

	default:
unknown:
		VDBG(cdev, "unknown control req%02x.%02x v%04x i%04x l%d\n",
				ctrl->bRequestType, ctrl->bRequest,
				w_value, w_index, w_length);
	}

	/* respond with data transfer or status phase? */
	if (value >= 0) {
		VDBG(cdev, "eant req%02x.%02x v%04x i%04x l%d\n",
				ctrl->bRequestType, ctrl->bRequest,
				w_value, w_index, w_length);
		req->zero = 0;
		req->length = value;
		value = usb_ep_queue(cdev->gadget->ep0, req, GFP_ATOMIC);
	}

	/* device either stalls (value < 0) or reports success */
	return value;
}

static void eant_node_create(struct f_eant *eantg)
{
	dev_t dev;

	/* create char device */
	cdev_init(&eantg->cdev, &f_eantg_fops);
	dev = MKDEV(major, 0);
	cdev_add(&eantg->cdev, dev, 1);
	device_create(eantg_class, NULL, dev, NULL, "%s%d",
			DEVNAME, 0);

	pr_info("%s: eant device node %s created\n", __func__, DEVNAME);
}

static void eant_node_delete(struct f_eant *eantg)
{
	device_destroy(eantg_class, MKDEV(major, 0));
	cdev_del(&eantg->cdev);

	pr_info("%s: eant device node %s deleted\n", __func__, DEVNAME);
}

static int eantg_setup(void)
{
	int status;
	dev_t dev;

	eantg_class = class_create(THIS_MODULE, DEVNAME);

	if (IS_ERR(eantg_class)) {
		pr_err("%s: failed to create eantg class, err = %ld\n",
			__func__, PTR_ERR(eantg_class));
		return PTR_ERR(eantg_class);
	}

	status = alloc_chrdev_region(&dev, 0, 1, DEVNAME);
	if (status < 0) {
		pr_err("%s: failed to allocate chardev region, status = %d\n",
			__func__, status);
		return status;
	}

	major = MAJOR(dev);
	eant_gadget.func.name = "eant";
	eant_gadget.func.fs_descriptors = fs_eant_out_descs;
	eant_gadget.func.hs_descriptors = hs_eant_out_descs;
	eant_gadget.func.strings = eant_strings;
	eant_gadget.func.bind = eant_bind;
	eant_gadget.func.unbind = eant_unbind;
	eant_gadget.cur_alt = 0;
	eant_gadget.func.set_alt = eant_set_alt;
	eant_gadget.func.get_alt = eant_get_alt;
	eant_gadget.func.disable = eant_disable;
	eant_gadget.func.suspend = eant_disable;
	eant_gadget.func.setup = eant_setup;
	eant_gadget.func.free_func = eant_free;

	mutex_init(&eant_gadget.lock_io);
	spin_lock_init(&eant_gadget.spinlock);
	init_waitqueue_head(&eant_gadget.write_queue);
	init_waitqueue_head(&eant_gadget.read_queue);
	eant_node_create(&eant_gadget);

	return status;
}

static void eantg_cleanup(void)
{
	eant_node_delete(&eant_gadget);
	if (major) {
		unregister_chrdev_region(MKDEV(major, 0), 1);
		major = 0;
	}

	class_destroy(eantg_class);
	eantg_class = NULL;
}

DECLARE_USB_FUNCTION_INIT(eant, eant_alloc_inst, eant_alloc);
MODULE_LICENSE("GPL");
