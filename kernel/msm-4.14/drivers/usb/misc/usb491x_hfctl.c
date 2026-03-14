/* SPDX-License-Identifier: GPL-2.0 */
/*
 * usb491x_hfctl.c
 *
 * USB Driver for Flex USB Hub Feature Controller.
 * Control Vendor Specific Message.
 *
 * Copyright (c) 2019-2021 Mitsubishi Electric Corp.
 */

#include <linux/module.h>
#include <linux/kernel.h>
#include <linux/delay.h>
#include <linux/ioport.h>
#include <linux/slab.h>
#include <linux/errno.h>
#include <linux/init.h>
#include <linux/timer.h>
#include <linux/list.h>
#include <linux/interrupt.h>
#include <linux/platform_device.h>
#include <linux/usb.h>
#include <linux/usb/gadget.h>
#include <linux/usb/hcd.h>
#include <linux/kthread.h>
#include <linux/version.h>      /* for KERNEL_VERSION MACRO     */

#include <asm/byteorder.h>
#include "usb491x_hfctl.h"

static const char hfcnt_driver_name[] = "usb491x_hfctl";


#define USB491XHUB(prod)               \
	USB_DEVICE(USB_MCHIP_VENDOR_ID, prod) \


/* For the time being, check only with 4916 */
static const struct usb_device_id hfcnt_usb_table[] = {
	{ USB491XHUB(USB_MCHIP_4940_PRODUCT_ID) },
	{ USB491XHUB(USB_MCHIP_4941_PRODUCT_ID) },
	{ USB491XHUB(USB_MCHIP_4942_PRODUCT_ID) },
	{ USB491XHUB(USB_MCHIP_4943_PRODUCT_ID) },
	{ USB491XHUB(USB_MCHIP_4944_PRODUCT_ID) },
	{ USB491XHUB(USB_MCHIP_4945_PRODUCT_ID) },
	{ USB491XHUB(USB_MCHIP_4946_PRODUCT_ID) },
	{ USB491XHUB(USB_MCHIP_4947_PRODUCT_ID) },
	{ USB491XHUB(USB_MCHIP_4948_PRODUCT_ID) },
	{ USB491XHUB(USB_MCHIP_4949_PRODUCT_ID) },
	{ USB491XHUB(USB_MCHIP_494A_PRODUCT_ID) },
	{ USB491XHUB(USB_MCHIP_494B_PRODUCT_ID) },
	{ USB491XHUB(USB_MCHIP_494C_PRODUCT_ID) },
	{ USB491XHUB(USB_MCHIP_494D_PRODUCT_ID) },
	{ USB491XHUB(USB_MCHIP_494E_PRODUCT_ID) },
	{ USB491XHUB(USB_MCHIP_494F_PRODUCT_ID) },
	{ }					/* Terminating entry */
};

MODULE_DEVICE_TABLE(usb, hfcnt_usb_table);
MODULE_VERSION(HFCNT_DRIVER_VERSION);

static DEFINE_MUTEX(hfcnt_lock);
static DEFINE_MUTEX(device_list_lock);
static LIST_HEAD(hfcnt_device_list);

static uint hfcnt_device_count;
static struct usb_driver hfcnt_driver;
static char active_roleport[64] = "";
static struct hfcnt_usb *active_roledev;
static int active_roleport_num;


static void hfcnt_device_delete(struct kref *kref)
{
	struct hfcnt_usb *dev = kref_to_hfcnt_usb(kref);

	if (active_roledev == dev)
		active_roledev = NULL;

	usb_put_dev(dev->usbdev);

	pr_info("%s deleted\n", dev->name);
	kfree(dev);
}

static int hfcnt_ctrl_transfer(struct hfcnt_usb *dev, bool isRead,
			       struct usb_ctrlrequest *cmd, void *data)
{
	int rv;
	unsigned int iopipe;

	if (isRead)
		iopipe = usb_rcvctrlpipe(dev->usbdev, 0);
	else
		iopipe = usb_sndctrlpipe(dev->usbdev, 0);

	rv = usb_control_msg(dev->usbdev,
			     iopipe,
			     cmd->bRequest,
			     cmd->bRequestType,
			     cmd->wValue,
			     cmd->wIndex,
			     data,
			     cmd->wLength,
			     CTRL_MSG_TIMEOUT);

	return rv;
}

static int hfcnt_set_suspend_timeout(struct hfcnt_usb *dev)
{
	int ret = 0;
	struct usb_ctrlrequest request;
	u8 *status;

	status = kmalloc(1, GFP_KERNEL);
	if (!status)
		return -ENOMEM;

	*status = USB491x_SUSPEND_MIN_VALUE;

	request.bRequestType = VEND_WR_BMREQTYPE;
	request.bRequest = VEND_WR_MEM_REQ;
	request.wValue =
		cpu_to_le16(USB491x_SUSPEND_TIMEOUT_REG & 0x0000ffff);
	request.wIndex =
		cpu_to_le16(USB491x_SUSPEND_TIMEOUT_REG >> 16);
	request.wLength = cpu_to_le16(sizeof(u8));

	ret = hfcnt_ctrl_transfer(dev, CTRL_WRITE, &request, status);
	if (ret < 0)
		ERR_USB(dev, "Unable to set suspend timeout status\n");

	kfree(status);
	return ret;
}

static int hfcnt_print_version(struct hfcnt_usb *dev)
{
	int rv;
	u8 *buf = kmalloc(4, GFP_KERNEL);
	struct usb_ctrlrequest request;

	request.bRequestType = VEND_RD_BMREQTYPE;
	request.bRequest = VEND_RD_MEM_REQ;
	request.wValue = cpu_to_le16(DEVICE_REVISION);
	request.wIndex = cpu_to_le16(CONFIG_REG_BASE_ADDR);
	request.wLength = cpu_to_le16(4);

	rv = hfcnt_ctrl_transfer(dev, CTRL_READ, &request, buf);
	if (rv < 0) {
		ERR_USB(dev, "Unable to read Device Revision\n");
		kfree(buf);
		return rv;
	}

	INFO_USB(dev,
		 "D(%02x%02x) R(%02x%02x)\n",
		 buf[3],
		 buf[2],
		 buf[1],
		 buf[0]);

	kfree(buf);
	return 0;
}

static int hfcnt_udc1_connect(struct hfcnt_usb *dev)
{
	u8 *buf = NULL;
	struct usb_ctrlrequest request;
	int rv;

	request.bRequestType = VEND_CLASS_INTF;
	request.bRequest = SET_ROLE_SWITCH;
	request.wIndex = 0;
	request.wLength = 0;
	request.wValue = cpu_to_le16(0x0010);

	rv = hfcnt_ctrl_transfer(dev, CTRL_WRITE, &request, buf);
	if (rv < 0)
		ERR_USB(dev, "UDC1 connect failed, err = %d\n", rv);

	return rv;
}

static int hfcnt_probe(struct usb_interface *interface,
		       const struct usb_device_id *id)
{
	struct hfcnt_usb *the_cnt;
	int retval = -ENOMEM;

	the_cnt = kzalloc(sizeof(*the_cnt), GFP_KERNEL);
	if (!the_cnt)
		return -ENOMEM;

	kref_init(&the_cnt->kref);
	mutex_init(&the_cnt->io_mutex);

	the_cnt->usbdev = usb_get_dev(interface_to_usbdev(interface));
	the_cnt->interface = interface;

	usb_set_intfdata(interface, the_cnt);

	INFO_USB(the_cnt, "name:%s\n", hfcnt_driver_name);
	INFO_USB(the_cnt, "busnum:%d, devpath:%s\n",
		 the_cnt->usbdev->bus->busnum,
		 the_cnt->usbdev->devpath);

	snprintf(the_cnt->name, sizeof(the_cnt->name),
		 "%s %d-%s", hfcnt_driver_name,
		 the_cnt->usbdev->bus->busnum,
		 the_cnt->usbdev->devpath);

	retval = hfcnt_print_version(the_cnt);
	if (retval < 0)
		goto error;

	mutex_lock(&device_list_lock);
	list_add(&the_cnt->device_list, &hfcnt_device_list);
	hfcnt_device_count++;
	mutex_unlock(&device_list_lock);

	retval = hfcnt_udc1_connect(the_cnt);
	if (retval < 0)
		ERR_USB(the_cnt, "failed connect UDC1 to host, err = %d\n",
			retval);

	retval = hfcnt_set_suspend_timeout(the_cnt);
	if (!retval)
		ERR_USB(the_cnt,
			"Failed to set the suspend timeout, err = %d\n",
			retval);
	return 0;

error:
	if (the_cnt)
		kref_put(&the_cnt->kref, hfcnt_device_delete);

	return retval;
}

static void hfcnt_disconnect(struct usb_interface *interface)
{
	struct hfcnt_usb *cntdev;

	cntdev = usb_get_intfdata(interface);

	usb_set_intfdata(interface, NULL);

	mutex_lock(&cntdev->io_mutex);
	cntdev->interface = NULL;
	mutex_unlock(&cntdev->io_mutex);

	mutex_lock(&device_list_lock);
	list_del(&cntdev->device_list);
	hfcnt_device_count--;
	mutex_unlock(&device_list_lock);

	kref_put(&cntdev->kref, hfcnt_device_delete);
}

static int hfcnt_suspend(struct usb_interface *intf, pm_message_t message)
{
	struct hfcnt_usb *dev = usb_get_intfdata(intf);

	if (dev)
		INFO_USB(dev, "Suspend %s\n", dev->name);

	return 0;
}

static int hfcnt_resume(struct usb_interface *intf)
{
	struct hfcnt_usb *dev = usb_get_intfdata(intf);

	if (dev)
		INFO_USB(dev, "Resume %s\n", dev->name);

	return 0;
}


static int hfcnt_port_select(struct hfcnt_usb *dev, int portId)
{
	struct usb_ctrlrequest request;
	int rv;
	int retval;

	request.bRequestType = VEND_CLASS_INTF;
	request.bRequest = SET_ROLE_SWITCH;
	request.wIndex = 0;
	request.wLength = 0;

	if (portId == 0)
		request.wValue = cpu_to_le16(ROLE_TIMEOUT);
	else
		request.wValue = cpu_to_le16(portId | ROLE_TIMEOUT | 0x0010);

	rv = hfcnt_ctrl_transfer(dev, CTRL_WRITE, &request, NULL);
	if (rv < 0) {
		ERR_USB(dev,
			"Setting port %d into bridge mode failed\n", portId);
		goto w_error;
	}

	if (portId) {
		INFO_USB(dev, "Downstream port %d in bridge mode\n",
			 (portId));
	} else {
		retval = hfcnt_udc1_connect(dev);
		if (retval < 0)
			ERR_USB(dev, "failed connect UDC1 to host, err = %d\n",
				retval);
		INFO_USB(dev, "All Downstream ports in host mode\n");
	}

	rv = portId;

w_error:
	dev->connectedport = rv;
	return rv;
}

static int hfcnt_port_role(struct hfcnt_usb *brdev, int portnum)
{
	int ret = 0;
	u8 vbusport = 0;

	if ((brdev->connectedport > 0) && (brdev->connectedport != portnum)) {
		vbusport = (u8)brdev->connectedport;
		DBG_USB(brdev, "Port %d VBUS OFF\n", vbusport);

		if (ret < 0)
			return ret;
	}

	ret = hfcnt_port_select(brdev, portnum);
	if (ret < 0)
		return ret;

	return 0;
}

static ssize_t roleport_show(struct device_driver *driver, char *buf)
{
	struct hfcnt_usb *tmpdev;

	buf[0] = 0;
	mutex_lock(&device_list_lock);
	list_for_each_entry(tmpdev, &hfcnt_device_list, device_list) {
		scnprintf(buf, PAGE_SIZE,
			  "%sAvaliable[BUSNUM-DEVPATH/PORT]: %d-%s/x\n",
			  buf, tmpdev->usbdev->bus->busnum,
			  tmpdev->usbdev->devpath);
	}
	mutex_unlock(&device_list_lock);

	return scnprintf(buf, PAGE_SIZE, "%sActive: %s\n", buf,
			 strlen(active_roleport) ?
			 active_roleport : "No ports in Role mode");
}

/*
 * Recognized Format
 * BUSNUM-DEVPATH.PORT=VALUE
 * DEVPATH.PORT=VALUE
 * BUSNUM-DEVPATH.PORT
 * DEVPATH.PORT
 *
 * returns the pointer to the device on success or NULL on error
 * populates the decoded port number and/or port power state
 */

static struct hfcnt_usb *hfcnt_parse_portstring(const char *buf,
						int *portn, u8 *ppower)
{
	int busnum = 0;
	int token_count = 0;
	char tmpbuf[64];
	char *tmpptr;
	char *token = NULL;
	int portnum;
	struct hfcnt_usb *tmpdev;
	bool devfound = false;
	char devpath[DEVPATH_MAX_LENGTH] = {0};

	if (list_empty(&hfcnt_device_list))
		goto err_no_device;

	/* Get the amount of tokens to read */
	strlcpy(tmpbuf, buf, sizeof(tmpbuf));
	tmpptr = tmpbuf;
	while ((token = strsep(&tmpptr, " ")) != NULL)
		token_count++;

	if (ppower) {
		/* Use BUSNUM-DEVPATH.PORT=VALUE format if token amount is 4 */
		if (token_count == 4) {
			if (sscanf(buf, "%d %s %d %hhu",
				   &busnum, devpath, &portnum, ppower) != 4)
				goto err_invalid;
		/* Use DEVPATH.PORT=VALUE format is token amount is 3 */
		} else if (token_count == 3) {
			if (sscanf(buf, "%s %d %hhu",
				   devpath, &portnum, ppower) != 3)
				goto err_invalid;
		} else {
			goto err_invalid;
		}

	} else {
		/* Use BUSNUM-DEVPATH.PORT format when token amount is 3 */
		if (token_count == 3) {
			if (sscanf(buf, "%d %s %d",
				   &busnum, devpath, &portnum) != 3)
				goto err_invalid;
		/* Use DEVPATH.PORT format when token amount is 2 */
		} else if (token_count == 2) {
			if (sscanf(buf, "%s %d",
				   devpath, &portnum) != 2)
				goto err_invalid;
		} else {
			goto err_invalid;
		}
	}

	if (portnum > 4 || portnum < 0) {
		pr_err("%s: Out of range Port %i, must be between 0-%d\n",
		       hfcnt_driver_name,
		       portnum,
		       4);
		*portn = -ERANGE;
		return NULL;
	}

	mutex_lock(&device_list_lock);
	list_for_each_entry(tmpdev, &hfcnt_device_list, device_list) {
		/*  Search for a suitable bus only if it wasn't specified */
		if (busnum == 0) {
			if (!strcmp(tmpdev->usbdev->devpath, devpath))
				busnum = tmpdev->usbdev->bus->busnum;
			else
				continue;
		}

		devfound = true;
		break;
	}
	mutex_unlock(&device_list_lock);

err_no_device:
	if (!devfound) {
		pr_err("%s: No bridge device for '%s'\n",
		       hfcnt_driver_name,
		       buf);
		*portn = -ENODEV;
		return NULL;
	}
	*portn = portnum;
	return tmpdev;

err_invalid:
	pr_err("%s: Invalid roleport format '%s'\n",
	       hfcnt_driver_name,
	       buf);
	*portn = -EINVAL;
	return NULL;
}

static ssize_t roleport_store(struct device_driver *driver,
			      const char *buf, size_t count)
{
	int ret, portnum;
	char sbuf[64], *end;
	struct hfcnt_usb *roledev = NULL;

	if (strlen(buf) >= (sizeof(sbuf) - 1)) {
		pr_err("%s: configuration string is too long\n",
		       hfcnt_driver_name);
		goto out;
	}

	strlcpy(sbuf, buf, sizeof(sbuf));
	end = strnchr(sbuf, strlen(sbuf), '\n');
	if (end != NULL)
		*end = '\0';

	end = strnchr(sbuf, strlen(sbuf), '-');
	if (end != NULL)
		*end = ' ';

	end = strnchr(sbuf, strlen(sbuf), '/');
	if (end != NULL)
		*end = ' ';

	end = strnchr(sbuf, strlen(sbuf), '=');
	if (end != NULL)
		*end = ' ';

	mutex_lock(&hfcnt_lock);

	roledev = hfcnt_parse_portstring(sbuf, &portnum, NULL);
	if (roledev == NULL) {
		ret = portnum;
		goto out;
	}

	pr_info("%s: parse success!!\n", __func__);

	if (strlen(active_roleport) && !sysfs_streq(sbuf, active_roleport)) {
		pr_info("%s: prev roleport '%s'\n",
			hfcnt_driver_name,
			active_roleport);
		if (active_roledev && active_roledev != roledev) {
			ret = hfcnt_port_role(active_roledev,
					      ALL_PORTS_AS_HOST);

			active_roleport[0] = '\0';
			active_roledev = NULL;
			if (ret < 0)
				goto out;
		}
	}

	pr_info("%s: new roleport '%s'\n", hfcnt_driver_name, sbuf);
	pr_info("portnum: %d\n", portnum);

	ret = hfcnt_port_role(roledev, portnum);
	if (ret < 0)
		goto out;

	strlcpy(active_roleport, sbuf, sizeof(active_roleport));
	active_roledev = roledev;
	active_roleport_num = portnum;
	ret = count;

out:
	mutex_unlock(&hfcnt_lock);
	return ret;
}

static DRIVER_ATTR_RW(roleport);

static inline int get_port_offset(int port_num)
{
	int ret;

	ret = (port_num - 1) * 0x04;

	return ret;
}

struct usb_hub;
extern int usb_hub_set_port_power(struct usb_device *hdev, struct usb_hub *hub,
				  int port1, bool set);
extern struct usb_hub *usb_hub_to_struct_hub(struct usb_device *hdev);

static int hfcnt_port_power(struct hfcnt_usb *dev, u8 port, u8 power)
{
	int rv = -EINVAL;
	int maxPorts = 0;
	struct usb_device *hubdev = dev->usbdev->parent;
	struct usb_hub *hub = usb_hub_to_struct_hub(hubdev);

	if (!hub) {
		ERR_USB(dev, "Failed to find hub device\n");
		goto exit;
	}

	switch (hubdev->descriptor.idProduct) {
	case USB_MCHIP_HUB4912_PRODUCT_ID:
		maxPorts = USB_MCHIP_HUB4912_MAX_PORTS;
		break;
	case USB_MCHIP_HUB4914_PRODUCT_ID:
		maxPorts = USB_MCHIP_HUB4914_MAX_PORTS;
		break;
	case USB_MCHIP_HUB4916_PRODUCT_ID:
		maxPorts = USB_MCHIP_HUB4916_MAX_PORTS;
		break;
	default:
		ERR_USB(dev, "Hub type(%04x:%04x) not recognized\n",
			hubdev->descriptor.idVendor,
			hubdev->descriptor.idProduct);
		goto exit;
	}

	if (port > maxPorts) {
		ERR_USB(dev, "Port(%d) is out of range for current Hub(%04x:%04x)\n",
			port,
			hubdev->descriptor.idVendor,
			hubdev->descriptor.idProduct);
		goto exit;
	}

	rv = usb_hub_set_port_power(hubdev, hub, port, power);
	if (rv < 0) {
		ERR_USB(dev,
			"Failed setting port %hhu to %s\n",
			port,
			power ? "On" : "Off");
	}

exit:
	return rv;
}


/* AN2374: page 6, table 1: Session Termination */
static int hfcnt_stop_session(struct hfcnt_usb *dev)
{
	int rv;
	int data = 0;
	struct usb_ctrlrequest request;

	request.bRequestType = VEND_CLASS_INTF;
	request.bRequest = SET_ROLE_SWITCH;
	request.wLength = 0;

	request.wIndex = 0;
	/* wValue details see page 11, table 3 */
	request.wValue = 0x0;
	rv = hfcnt_ctrl_transfer(dev, CTRL_WRITE, &request, &data);
	if (rv < 0)
		ERR_USB(dev, "Failed to stop session\n");

	return rv;
}

static ssize_t portpower_show(struct device_driver *driver, char *buf)
{
	return scnprintf(buf,
			PAGE_SIZE,
			"To control port power\n BUSNUM-DEVPATH/PORT=<1|0>\n");
}

static ssize_t portpower_store(struct device_driver *driver,
			       const char *buf, size_t count)
{
	int ret, portnum;
	u8 power;
	char sbuf[64], *end;
	struct hfcnt_usb *dev = NULL;

	if (strlen(buf) >= (sizeof(sbuf) - 1)) {
		pr_err("%s: configuration string is too long\n",
		       hfcnt_driver_name);
		goto out;
	}

	/* Strip newline */
	strlcpy(sbuf, buf, sizeof(sbuf));
	end = strnchr(sbuf, strlen(sbuf), '\n');
	if (end != NULL)
		*end = '\0';

	end = strnchr(sbuf, strlen(sbuf), '-');
	if (end != NULL)
		*end = ' ';

	end = strnchr(sbuf, strlen(sbuf), '/');
	if (end != NULL)
		*end = ' ';

	end = strnchr(sbuf, strlen(sbuf), '=');
	if (end != NULL)
		*end = ' ';

	mutex_lock(&hfcnt_lock);

	dev = hfcnt_parse_portstring(sbuf, &portnum, &power);
	if (!dev) {
		ret = portnum;
		goto out;
	}

	if (active_roleport_num == portnum) {
		ret = hfcnt_stop_session(dev);
		if (ret < 0)
			goto out;
	}

	ret = hfcnt_port_power(dev, portnum, power);
	if (ret < 0)
		goto out;

	ret = count;
out:
	mutex_unlock(&hfcnt_lock);
	return ret;
}

static DRIVER_ATTR_RW(portpower);

static struct attribute *hfcnt_drv_attrs[] = {
	&driver_attr_roleport.attr,
	&driver_attr_portpower.attr,
	NULL
};

static struct attribute_group hfcnt_drv_attr_grp = {
	.attrs = hfcnt_drv_attrs,
};

const struct attribute_group *hfcnt_drv_attr_grps[] = {
	&hfcnt_drv_attr_grp,
	NULL
};

static struct usb_driver hfcnt_driver = {
	.name		= hfcnt_driver_name,
	.probe		= hfcnt_probe,
	.disconnect	= hfcnt_disconnect,
	.suspend	= hfcnt_suspend,
	.resume		= hfcnt_resume,
	.id_table	= hfcnt_usb_table,
	.drvwrap	= {
		.driver = {
			.groups = hfcnt_drv_attr_grps,
		},
	},
};

static int __init hfcnt_init(void)
{
	int retval = -ENOMEM;

	if (usb_disabled())
		return -ENODEV;

	retval = usb_register(&hfcnt_driver);
	if (retval) {
		pr_err("usb register failed, Error number %d", retval);
		return retval;
	}

	return 0;
}
module_init(hfcnt_init);

static void __exit hfcnt_exit(void)
{
	usb_deregister(&hfcnt_driver);
}
module_exit(hfcnt_exit);

MODULE_LICENSE("GPL");

