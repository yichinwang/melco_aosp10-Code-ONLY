/*
 * COPYRIGHT (C) 2019-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "JobInfo.h"
#include "Logger.h"
#include <cutils/properties.h>
#include <sys/system_properties.h>
#include <usbhost/usbhost.h>
#include <fstream>
#include <iostream>
#include <unistd.h>
#include <pthread.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace selectableudc {

const char* JobInfo::daBridgeValue = "dabr_udc.0";
const char* JobInfo::usb4912Value = "usb4912";
const char* JobInfo::usb4916Value = "usb4916";
const char* JobInfo::dwc3Value = "6a00000.dwc3";
const char* JobInfo::selectable_value_key = "vendor.usb.controller";

static const int dabrVendorId = 0x2996;
static const int dabrProductId0117 = 0x0117;
static const int dabrProductId014e = 0x014e;
static const int dabrProductId011b = 0x011b;

static const int flexVendorId = 0x0424;
static const int flexProdId4912 = 0x4912;
static const int flexProdId4916 = 0x4916;


JobInfo::JobInfo() {}

JobInfo::~JobInfo() {}

int JobInfo::NewDeviceAdded(const char *dev, __attribute__((unused)) void *client_data)
{

    struct usb_device *usb_dev = NULL;
    int vendor_id = 0;
    int product_id = 0;

    if (dev == NULL)
        return 0;

    usb_dev = usb_device_open(dev);
    if (usb_dev == NULL)
        return 0;

    vendor_id = usb_device_get_vendor_id(usb_dev);
    product_id = usb_device_get_product_id(usb_dev);

    usb_device_close(usb_dev);

    if (vendor_id == flexVendorId && product_id == flexProdId4916) {
        property_set(selectable_value_key, usb4916Value);
        return 0;
    }
    else if (vendor_id == flexVendorId && product_id == flexProdId4912) {
        property_set(selectable_value_key, usb4912Value);
        return 0;
    }
    else if (vendor_id == dabrVendorId && (product_id == dabrProductId0117 ||
                                           product_id == dabrProductId014e ||
                                           product_id == dabrProductId011b)) {
        property_set(selectable_value_key, daBridgeValue);
        return 0;
    }

    return 0;

}

int JobInfo::RemovedDevice(__attribute__((unused)) const char *dev_name,
                           __attribute__((unused)) void *client_data)
{
    return 0;
}

int JobInfo::DiscoveryDone(__attribute__((unused)) void *client_data)
{
    return 0;
}

void* JobInfo::StartSearch(__attribute__((unused)) void *ret)
{
    struct usb_host_context *ctx;

    ctx = usb_host_init();
    usb_host_run(ctx,
                 JobInfo::NewDeviceAdded,
                 JobInfo::RemovedDevice,
                 JobInfo::DiscoveryDone,
                 0);

    return 0;
}

void JobInfo::CheckUsbDevice(void)
{
    int ret;
    pthread_t thread = NULL;

    ret = pthread_create(&thread,
                         NULL,
                         &JobInfo::StartSearch,
                         0);

    if (ret != 0)
        exit(1);

    pthread_join(thread, NULL);
}

}  // namespace selectableudc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
