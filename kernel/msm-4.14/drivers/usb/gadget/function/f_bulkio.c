/*
 * f_bulkio.c - USB peripheral bulk input/output configuration driver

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
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA  02111-1307  USA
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

#define WRITE_BUFLEN (4096)
#define READ_BUFLEN  (4096 * 2)
#define NUM_READ_BUFS (5)
#define WAIT_TIMEOUT (100)       /* 100ms */
#define STRING_INTERFACE_IDX 0
#define STRING_INTERFACE_LEN 14

static int major;

static int gbulkio_setup(void);
static void gbulkio_cleanup(void);

static struct class *bulkiog_class;
static int bulkio_setup(struct usb_function *f,
			const struct usb_ctrlrequest *ctrl);

struct f_bulkio_opts {
	struct usb_function_instance	func_inst;
	bool				bound;

	/*
	 * Read/write access to configfs attributes is handled by configfs.
	 *
	 * This is to protect the data from concurrent access by read/write
	 * and create symlink/remove symlink.
	 */
	struct mutex			lock;
	int				refcnt;
	char				intf_str[STRING_INTERFACE_LEN];
};

struct f_bulkio {
	struct cdev             cdev;
	spinlock_t              spinlock;
	wait_queue_head_t       read_queue;
	wait_queue_head_t       write_queue;
	struct mutex            lock_io;
	bool                    write_pending;
	int			rx_pending_bytes;
	struct list_head	read_reqs_free;
	struct list_head	read_reqs_done;
	struct usb_request	*cur_rx_req;
	int			rx_ofset;
	struct usb_request      *req_in_ep;
	struct usb_function     func;
	struct usb_ep           *in_ep;
	struct usb_ep           *out_ep;
	size_t                  rx_offset;
	int                     online;
	bool                    connected;
	int			opened;
};

static struct f_bulkio bulkio_gadget;

static inline struct f_bulkio *func_to_bulkg(struct usb_function *f)
{
	return container_of(f, struct f_bulkio, func);
}

/* function-specific strings: set through configfs
 * string IDs are assigned dynamically
 */
static struct usb_string strings_bulkio[] = {
	[STRING_INTERFACE_IDX].s	= "",
	{},			/* end of list */
};

static struct usb_gadget_strings stringtab_bulkio = {
	.language	= 0x0409,	/* en-us */
	.strings	= strings_bulkio,
};

static struct usb_gadget_strings *bulkio_strings[] = {
	&stringtab_bulkio,
	NULL,
};

static struct usb_interface_descriptor bulk_out_intf = {
	.bLength            = sizeof(bulk_out_intf),
	.bDescriptorType    = USB_DT_INTERFACE,
	.bNumEndpoints      = 2,
	.bInterfaceClass    = USB_CLASS_VENDOR_SPEC,
	.bInterfaceSubClass = 0xF0, /* USB_SUBCLASS_VENDOR_SPEC, */
	.bInterfaceProtocol = 0x00,
	.iInterface         = 0x00,
};

/* full speed support: */

static struct usb_endpoint_descriptor fs_source_desc = {
	.bLength	  = USB_DT_ENDPOINT_SIZE,
	.bDescriptorType  = USB_DT_ENDPOINT,
	.bEndpointAddress = USB_DIR_IN,
	.bmAttributes	  = USB_ENDPOINT_XFER_BULK,
};

static struct usb_endpoint_descriptor fs_sink_desc = {
	.bLength	  = USB_DT_ENDPOINT_SIZE,
	.bDescriptorType  = USB_DT_ENDPOINT,
	.bEndpointAddress = USB_DIR_OUT,
	.bmAttributes	  = USB_ENDPOINT_XFER_BULK,
};

static struct usb_descriptor_header *fs_bulk_out_descs[] = {
	(struct usb_descriptor_header *) &bulk_out_intf,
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

static struct usb_descriptor_header *hs_bulkio_out_descs[] = {
	(struct usb_descriptor_header *) &bulk_out_intf,
	(struct usb_descriptor_header *) &hs_source_desc,
	(struct usb_descriptor_header *) &hs_sink_desc,
	NULL,
};

static void f_bulkg_req_complete_out(struct usb_ep *ep, struct usb_request *req)
{
	struct f_bulkio *bulkg = (struct f_bulkio *)ep->driver_data;
	unsigned long flags;

	pr_debug("%s: entered\n", __func__);
	if (!bulkg)
		return;

	spin_lock_irqsave(&bulkg->spinlock, flags);
	if (req->status)
		pr_err("%s: rx failed, code %d\n", __func__, req->status);

	if (!req->status && req->actual > 0)
		list_add_tail(&req->list, &bulkg->read_reqs_done);
	else
		list_add_tail(&req->list, &bulkg->read_reqs_free);

	spin_unlock_irqrestore(&bulkg->spinlock, flags);

	wake_up_interruptible(&bulkg->read_queue);
}

static int setup_rx_req(struct f_bulkio *bulkg)
{
	int status = 0;
	unsigned long flags;

	pr_debug("%s: entered\n", __func__);
	spin_lock_irqsave(&bulkg->spinlock, flags);

	if (!bulkg->online) {
		pr_warn("%s: gadget is not connected\n", __func__);
		spin_unlock_irqrestore(&bulkg->spinlock, flags);
		return -EIO;
	}

	if (!list_empty(&bulkg->read_reqs_free)) {
		struct usb_request *req;

		req = list_entry(bulkg->read_reqs_free.next,
				 struct usb_request, list);
		list_del_init(&req->list);
		/* queue a request */
		req->status   = 0;
		req->length   = READ_BUFLEN;
		req->complete = f_bulkg_req_complete_out;
		req->context  = bulkg;

		spin_unlock_irqrestore(&bulkg->spinlock, flags);

		status = usb_ep_queue(bulkg->out_ep, req, GFP_ATOMIC);

		spin_lock_irqsave(&bulkg->spinlock, flags);
		if (status < 0) {
			pr_err_ratelimited("usb_ep_queue error on bulk out endpoint: %d\n",
				  (int)status);
			list_add(&req->list, &bulkg->read_reqs_free);
		}
	} else {
		pr_debug("%s: read_reqs_free empty (%d)\n",
			__func__,
			list_empty(&bulkg->read_reqs_free));
	}
	spin_unlock_irqrestore(&bulkg->spinlock, flags);

	return status;
}

static ssize_t f_bulkg_read(struct file *file, char __user *buffer,
		size_t count, loff_t *ptr)
{
	struct f_bulkio *bulkg = file->private_data;
	struct usb_request *cur_req;
	ssize_t read_size, bytes_copied;
	ssize_t status = -ENOMEM;
	unsigned long flags;

	pr_debug("%s: entered\n", __func__);
	if (!count)
		return 0;

	if (!access_ok(VERIFY_WRITE, buffer, count))
		return -EFAULT;

	mutex_lock(&bulkg->lock_io);
	spin_lock_irqsave(&bulkg->spinlock, flags);

	if (!bulkg->online) {
		status = -EIO;
		spin_unlock_irqrestore(&bulkg->spinlock, flags);
		goto done;
	}

	if (file->f_flags & (O_NONBLOCK|O_NDELAY)) {
		if (list_empty(&bulkg->read_reqs_done) && !bulkg->cur_rx_req) {
			spin_unlock_irqrestore(&bulkg->spinlock, flags);
			status = -EAGAIN;
			goto done;
		}
	}
	while (list_empty(&bulkg->read_reqs_done) && !bulkg->cur_rx_req) {
		spin_unlock_irqrestore(&bulkg->spinlock, flags);
		/* queue a request */
		status = setup_rx_req(bulkg);
		if (!status)
			status = wait_event_interruptible(bulkg->read_queue,
				  list_empty(&bulkg->read_reqs_done) == false ||
				  !bulkg->online);

		spin_lock_irqsave(&bulkg->spinlock, flags);

		if (status != 0) {
			spin_unlock_irqrestore(&bulkg->spinlock, flags);
			DBG(bulkg->func.config->cdev, "wait_event_interruptible int: %d\n",
				(int)status);
			goto done;
		} else if (!bulkg->online) {
			status = -EIO;
			spin_unlock_irqrestore(&bulkg->spinlock, flags);
			DBG(bulkg->func.config->cdev, "Gadget went offline\n");
			goto done;
		}
	}

	if (bulkg->cur_rx_req) {
		cur_req = bulkg->cur_rx_req;
		bulkg->cur_rx_req = NULL;
	} else {
		bulkg->rx_offset = 0;
		cur_req = list_entry(bulkg->read_reqs_done.next,
				     struct usb_request, list);
		list_del_init(&cur_req->list);
	}

	if ((cur_req->actual - bulkg->rx_offset) > count)
		read_size = count;
	else
		read_size = cur_req->actual - bulkg->rx_offset;

	spin_unlock_irqrestore(&bulkg->spinlock, flags);

	status = copy_to_user(buffer, cur_req->buf + bulkg->rx_offset,
			      read_size);
	if (status < 0)
		goto done;

	spin_lock_irqsave(&bulkg->spinlock, flags);

	bytes_copied = read_size - status;
	if ((cur_req->actual > bulkg->rx_offset + bytes_copied) &&
	     bulkg->online) {
		bulkg->rx_offset += bytes_copied;
		bulkg->cur_rx_req = cur_req;
	} else {
		list_add(&cur_req->list, &bulkg->read_reqs_free);
	}
	status = bytes_copied;
	spin_unlock_irqrestore(&bulkg->spinlock, flags);

done:
	mutex_unlock(&bulkg->lock_io);
	return status;
}

static void f_bulkg_req_complete_in(struct usb_ep *ep, struct usb_request *req)
{
	struct f_bulkio *bulkg = (struct f_bulkio *)ep->driver_data;
	unsigned long flags;

	pr_debug("%s: entered\n", __func__);
	if (req->status != 0) {
		if (req->status == -ECONNRESET)     /* Request was cancelled */
			usb_ep_fifo_flush(ep);
	}

	spin_lock_irqsave(&bulkg->spinlock, flags);
	bulkg->write_pending = 0;
	spin_unlock_irqrestore(&bulkg->spinlock, flags);
	wake_up_interruptible(&bulkg->write_queue);
}

static ssize_t f_bulkg_write(struct file *file, const char __user *buffer,
		size_t count, loff_t *offp)
{
	struct f_bulkio *bulkg  = file->private_data;
	ssize_t status = -EIO;
	unsigned long flags;

	pr_debug("%s: entered\n", __func__);

	if (!access_ok(VERIFY_READ, buffer, count)) {
		pr_err("%s: access denied\n", __func__);
		return -EFAULT;
	}

	mutex_lock(&bulkg->lock_io);
	spin_lock_irqsave(&bulkg->spinlock, flags);

	if (!bulkg->online) {
		status = -EIO;
		spin_unlock_irqrestore(&bulkg->spinlock, flags);
		goto done;
	}

	spin_unlock_irqrestore(&bulkg->spinlock, flags);
	status = wait_event_interruptible(bulkg->write_queue,
					  bulkg->write_pending == 0);
	if (status != 0) {
		DBG(bulkg->func.config->cdev, "wait_event_interruptible int: %d\n",
			(int)status);
		goto done;
	}

	status = copy_from_user(bulkg->req_in_ep->buf, buffer,
				(WRITE_BUFLEN < count) ? WRITE_BUFLEN : count);
	if (status < 0) {
		ERROR(bulkg->func.config->cdev, "copy_from_user error, status %d\n",
		      (int)status);
		goto done;
	}
	spin_lock_irqsave(&bulkg->spinlock, flags);

	bulkg->req_in_ep->status   = 0;
	bulkg->req_in_ep->zero     = 0;
	bulkg->req_in_ep->length   = (WRITE_BUFLEN < count) ?
					WRITE_BUFLEN : count;
	bulkg->req_in_ep->complete = f_bulkg_req_complete_in;
	bulkg->req_in_ep->context  = bulkg;
	bulkg->write_pending = 1;
	spin_unlock_irqrestore(&bulkg->spinlock, flags);

	status = usb_ep_queue(bulkg->in_ep, bulkg->req_in_ep, GFP_ATOMIC);
	spin_lock_irqsave(&bulkg->spinlock, flags);
	if (status < 0) {
		bulkg->write_pending = 0;
		spin_unlock_irqrestore(&bulkg->spinlock, flags);
		ERROR(bulkg->func.config->cdev, "usb_ep_queue error on bulk in endpoint: %d\n",
			  (int)status);
		goto done;
	}

	while (bulkg->write_pending) {
		spin_unlock_irqrestore(&bulkg->spinlock, flags);

		status = wait_event_interruptible(bulkg->write_queue,
						  (bulkg->write_pending == 0));
		if (status < 0) {
			DBG(bulkg->func.config->cdev, "wait_event_interruptible bulk in: %d\n",
				(int)status);
			goto done;
		}
		spin_lock_irqsave(&bulkg->spinlock, flags);
	}

	if (!bulkg->online || bulkg->req_in_ep->status) {
		DBG(bulkg->func.config->cdev, "Gadget went offline\n");
		status = -EIO;
	} else {
		DBG(bulkg->func.config->cdev, "Sent %d bytes\n", bulkg->req_in_ep->length);
		status = bulkg->req_in_ep->length;
	}
	spin_unlock_irqrestore(&bulkg->spinlock, flags);
done:

	mutex_unlock(&bulkg->lock_io);
	return status;
}

static unsigned int f_bulkg_poll(struct file *file, poll_table *wait)
{
	int status = POLLERR;
	struct f_bulkio *bulkg;
	unsigned long flags;

	pr_debug_ratelimited("%s\n", __func__);

	bulkg = file->private_data;

	mutex_lock(&bulkg->lock_io);

	spin_lock_irqsave(&bulkg->spinlock, flags);

	if (bulkg->online) {
		if (!list_empty(&bulkg->read_reqs_done) || bulkg->cur_rx_req) {
			spin_unlock_irqrestore(&bulkg->spinlock, flags);
			status = POLLIN | POLLRDNORM;
			goto out;
		}
		spin_unlock_irqrestore(&bulkg->spinlock, flags);

		status = setup_rx_req(bulkg);
		if (status) {
			pr_err_ratelimited("%s: failed to setup OUT req\n",
					   __func__);
			goto out;
		}

		status = 0;
		poll_wait(file, &bulkg->read_queue, wait);
		spin_lock_irqsave(&bulkg->spinlock, flags);
		if (!list_empty(&bulkg->read_reqs_done) || bulkg->cur_rx_req)
			status = POLLIN | POLLRDNORM;
	}

	spin_unlock_irqrestore(&bulkg->spinlock, flags);

out:
	pr_debug_ratelimited("%s: ret %d\n", __func__, status);
	mutex_unlock(&bulkg->lock_io);
	return status;
}

static int f_bulkg_release(struct inode *inode, struct file *fd)
{
	unsigned long flags;
	struct f_bulkio *bulkg = container_of(inode->i_cdev,
					      struct f_bulkio, cdev);
	pr_debug("%s\n", __func__);

	spin_lock_irqsave(&bulkg->spinlock, flags);
	bulkg->opened = 0;
	spin_unlock_irqrestore(&bulkg->spinlock, flags);

	fd->private_data = NULL;

	return 0;
}

static int f_bulkg_open(struct inode *inode, struct file *fd)
{
	struct f_bulkio *bulkg =
			container_of(inode->i_cdev, struct f_bulkio, cdev);
	unsigned long flags;

	pr_debug("%s\n", __func__);

	spin_lock_irqsave(&bulkg->spinlock, flags);
	if (bulkg->opened) {
		spin_unlock_irqrestore(&bulkg->spinlock, flags);
		pr_err("%s: open failed", __func__);
		return -EBUSY;
	}
	bulkg->opened = 1;

	spin_unlock_irqrestore(&bulkg->spinlock, flags);

	fd->private_data = bulkg;
	return 0;
}

const struct file_operations f_bulkiog_fops = {
	.owner      = THIS_MODULE,
	.open       = f_bulkg_open,
	.release    = f_bulkg_release,
	.write      = f_bulkg_write,
	.read       = f_bulkg_read,
	.poll       = f_bulkg_poll,
};

static int bulkio_bind(struct usb_configuration *c, struct usb_function *f)
{
	struct f_bulkio    *ss = func_to_bulkg(f);
	int status, id, i;
	struct usb_ep       *in_ep, *out_ep;

	pr_debug("%s \n", __func__);
	/* allocate string ID(s) */
	id = usb_string_id(c->cdev);
	if (id < 0)
		return id;

	mutex_lock(&ss->lock_io);

	bulk_out_intf.iInterface =
	strings_bulkio[STRING_INTERFACE_IDX].id = id;

	/* allocate interface ID(s) */
	status = usb_interface_id(c, f);
	if (status < 0)
		goto fail;
	bulk_out_intf.bInterfaceNumber = status;

	pr_info("%s: Interface id is: %d\n", __func__, (int)status);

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

static void bulkio_unbind(struct usb_configuration *c, struct usb_function *f)
{

	struct f_bulkio    *ss = func_to_bulkg(f);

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

static int enable_bulkio_out(struct usb_composite_dev *cdev,
			   struct usb_function *f, struct f_bulkio *ss)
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

static void bulkio_reset_interface(struct usb_function *f)
{
	unsigned long flags;
	struct f_bulkio *ss = func_to_bulkg(f);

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

static int bulkio_set_alt(struct usb_function *f,
		unsigned intf, unsigned alt)
{
	struct f_bulkio    *ss = func_to_bulkg(f);
	struct usb_composite_dev *cdev = f->config->cdev;

	pr_debug("%s\n", __func__);

	bulkio_reset_interface(f);

	return enable_bulkio_out(cdev, f, ss);
}

static void bulkio_disable(struct usb_function *f)
{
	struct f_bulkio    *ss = func_to_bulkg(f);

	pr_debug("%s\n", __func__);

	bulkio_reset_interface(f);

	wake_up_interruptible(&ss->read_queue);
	wake_up_interruptible(&ss->write_queue);
}

static void bulkio_free(struct usb_function *f)
{
	struct f_bulkio_opts *opts;

	pr_debug("%s: entered\n", __func__);

	opts = container_of(f->fi, struct f_bulkio_opts, func_inst);
	mutex_lock(&opts->lock);
	opts->refcnt--;
	mutex_unlock(&opts->lock);
}

static struct usb_function *bulkio_alloc(struct usb_function_instance *fi)
{
	struct f_bulkio_opts  *opts;

	pr_debug("%s\n", __func__);

	opts = container_of(fi, struct f_bulkio_opts, func_inst);
	strings_bulkio[STRING_INTERFACE_IDX].s = opts->intf_str;

	mutex_lock(&opts->lock);
	if (opts->refcnt) {
		pr_err("%s: only one function instance supported\n", __func__);
		mutex_unlock(&opts->lock);
		return ERR_PTR(-EBUSY);
	}
	opts->refcnt++;
	mutex_unlock(&opts->lock);

	return &bulkio_gadget.func;
}

static inline struct f_bulkio_opts *to_f_bulkio_opts(struct config_item *item)
{
	return container_of(to_config_group(item), struct f_bulkio_opts,
					    func_inst.group);
}

static ssize_t f_bulkio_opts_interface_string_show(struct config_item *item,
						   char *page)
{
	struct f_bulkio_opts *opts = to_f_bulkio_opts(item);
	int ret = -ENODATA;

	mutex_lock(&opts->lock);

	if (strings_bulkio[STRING_INTERFACE_IDX].s)
		ret = strlcpy(page, strings_bulkio[STRING_INTERFACE_IDX].s,
			      strlen(strings_bulkio[STRING_INTERFACE_IDX].s));

	mutex_unlock(&opts->lock);

	return ret;
}

static ssize_t f_bulkio_opts_interface_string_store(struct config_item *item,
						    const char *buf, size_t len)
{
	int ret = 0;
	struct f_bulkio_opts *opts = to_f_bulkio_opts(item);

	mutex_lock(&opts->lock);

	ret = strlcpy(opts->intf_str, buf, sizeof(opts->intf_str));

	/* trim newline */
	opts->intf_str[strcspn(opts->intf_str, "\n")] = '\0';

	mutex_unlock(&opts->lock);
	return ret;
}

/* path to this attribute:
 * /config/usb_gadget/g1/functions/bulkio.0/interface_string
 */
CONFIGFS_ATTR(f_bulkio_opts_, interface_string);

static void bulkio_attr_release(struct config_item *item)
{
	struct f_bulkio_opts *opts = to_f_bulkio_opts(item);

	usb_put_function_instance(&opts->func_inst);
}

static struct configfs_item_operations bulkio_item_ops = {
	.release	= bulkio_attr_release,
};

static struct configfs_attribute *bulkio_attrs[] = {
	&f_bulkio_opts_attr_interface_string,
	NULL,
};

static struct config_item_type bulkio_func_type = {
	.ct_item_ops	= &bulkio_item_ops,
	.ct_attrs	= bulkio_attrs,
	.ct_owner	= THIS_MODULE,
};

static void bulkio_free_inst(struct usb_function_instance *f)
{
	struct f_bulkio_opts *opts;

	opts = container_of(f, struct f_bulkio_opts, func_inst);
	kfree(opts);
	gbulkio_cleanup();
}

static struct usb_function_instance *bulkio_alloc_inst(void)
{
	struct f_bulkio_opts *opts;
	int status;

	opts = kzalloc(sizeof(*opts), GFP_KERNEL);
	if (!opts)
		return ERR_PTR(-ENOMEM);

	status = gbulkio_setup();
	if (status < 0) {
		kfree(opts);
		return ERR_PTR(status);
	}

	mutex_init(&opts->lock);
	opts->func_inst.free_func_inst = bulkio_free_inst;

	config_group_init_type_name(&opts->func_inst.group,
				    "", &bulkio_func_type);
	return &opts->func_inst;
}


static int bulkio_setup(struct usb_function *f,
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

	pr_debug("%s: %d  %d \n", __func__, ctrl->bRequestType, ctrl->bRequest);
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



	case 0x5b:  /* control WRITE test -- fill the buffer */
		if (ctrl->bRequestType != (USB_DIR_OUT|USB_TYPE_VENDOR))
			goto unknown;
		if (w_value || w_index)
			break;
		/* just read that many bytes into the buffer */
		if (w_length > req->length)
			break;
		value = w_length;
		break;
	case 0x5c:  /* control READ test -- return the buffer */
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
		VDBG(cdev, "bulkio req%02x.%02x v%04x i%04x l%d\n",
				ctrl->bRequestType, ctrl->bRequest,
				w_value, w_index, w_length);
		req->zero = 0;
		req->length = value;
		value = usb_ep_queue(cdev->gadget->ep0, req, GFP_ATOMIC);
	}

	/* device either stalls (value < 0) or reports success */
	return value;
}

static void handle_node(struct f_bulkio *bulkg, int create)
{
	dev_t dev;

	pr_debug("%s: entered\n", __func__);

	if (create) {
		/* create char device */
		cdev_init(&bulkg->cdev, &f_bulkiog_fops);
		dev = MKDEV(major, 0);
		cdev_add(&bulkg->cdev, dev, 1);
		device_create(bulkiog_class, NULL, dev, NULL, "%s%d",
			      "bulkgout", 0);

		pr_info("%s: bulkgout device node created\n", __func__);
	} else {
		device_destroy(bulkiog_class, MKDEV(major, 0));
		cdev_del(&bulkg->cdev);
		pr_info("%s: bulkgout device node deleted\n", __func__);
	}
}

static int gbulkio_setup(void)
{
	int status;
	dev_t dev;
	struct class *bulkio_class = class_create(THIS_MODULE, "bulkgout");

	if (IS_ERR(bulkio_class)) {
		pr_err("%s: failed to create bulkg class, err = %ld\n",
			__func__, PTR_ERR(bulkio_class));
		return PTR_ERR(bulkio_class);
	}

	bulkiog_class = bulkio_class;
	status = alloc_chrdev_region(&dev, 0, 1, "bulkgout");
	if (status < 0) {
		pr_err("%s: failed to allocate chardev region, status = %d\n",
			__func__, status);
		return status;
	}

	major = MAJOR(dev);
	bulkio_gadget.func.name = "bulkio";
	bulkio_gadget.func.fs_descriptors = fs_bulk_out_descs;
	bulkio_gadget.func.hs_descriptors = hs_bulkio_out_descs;
	bulkio_gadget.func.strings = bulkio_strings;
	bulkio_gadget.func.bind = bulkio_bind;
	bulkio_gadget.func.unbind = bulkio_unbind;
	bulkio_gadget.func.set_alt = bulkio_set_alt;
	bulkio_gadget.func.disable = bulkio_disable;
	bulkio_gadget.func.suspend = bulkio_disable;
	bulkio_gadget.func.setup = bulkio_setup;
	bulkio_gadget.func.free_func = bulkio_free;

	mutex_init(&bulkio_gadget.lock_io);
	spin_lock_init(&bulkio_gadget.spinlock);
	init_waitqueue_head(&bulkio_gadget.write_queue);
	init_waitqueue_head(&bulkio_gadget.read_queue);
	handle_node(&bulkio_gadget, 1);

	return status;
}

static void gbulkio_cleanup(void)
{
	handle_node(&bulkio_gadget, 0);
	if (major) {
		unregister_chrdev_region(MKDEV(major, 0), 1);
		major = 0;
	}

	class_destroy(bulkiog_class);
	bulkiog_class = NULL;
}

DECLARE_USB_FUNCTION_INIT(bulkio, bulkio_alloc_inst, bulkio_alloc);
MODULE_LICENSE("GPL");
