#include "usbhost.h"
#include "mocked_usbhost.h"

struct usb_host_context *usb_host_init() {        
    return MockedUsbHost::usb_host_init();
}

int usb_device_control_transfer(struct usb_device *device, int requestType, int request, int value, int index, void *buffer,
                            int length, unsigned int timeout) {
    return MockedUsbHost::usb_device_control_transfer();
}

struct usb_device *usb_device_open(const char *dev_name) {
    return MockedUsbHost::usb_device_open();
}

void usb_device_close(struct usb_device *device) {
}

void usb_host_cleanup(struct usb_host_context *context) {    
}
