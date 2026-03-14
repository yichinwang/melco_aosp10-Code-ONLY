#include <vector>
#include "mocked_usbhost.h"

static std::vector<int> usbDeviceControlRransferResult;
static std::vector<usb_host_context*> usbHostInitResult;
static std::vector<usb_device*> usbDeviceOpenResult;

usb_host_context* MockedUsbHost::usb_host_init() {
    usb_host_context* result = nullptr;
    if (!usbHostInitResult.empty()) {
        result = usbHostInitResult.back();
        usbHostInitResult.pop_back();
    }
    return result;
}

int MockedUsbHost::usb_device_control_transfer() {
    int result = 0;
    if (!usbDeviceControlRransferResult.empty()) {
        result = usbDeviceControlRransferResult.back();
        usbDeviceControlRransferResult.pop_back();
    }
    return result;
}

usb_device* MockedUsbHost::usb_device_open() {
    usb_device* result = nullptr;
    if (!usbDeviceOpenResult.empty()) {
        result = usbDeviceOpenResult.back();
        usbDeviceOpenResult.pop_back();
    }
    return result;
}

void MockedUsbHost::usb_host_init_setup(usb_host_context* param) {
    usbHostInitResult.push_back(param);
}

void MockedUsbHost::usb_device_control_transfer_setup(int param) {
    usbDeviceControlRransferResult.push_back(param);
}

void MockedUsbHost::usb_device_open_setup(usb_device* param) {
    usbDeviceOpenResult.push_back(param);
}
