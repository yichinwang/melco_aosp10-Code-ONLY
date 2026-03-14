/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "inputdevice.h"
#include "DcsdLog.h"
#include "debug_logger.h"

#include <fcntl.h>
#include <sys/ioctl.h>
#include <unistd.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

using namespace log;

namespace {

struct InitEntry {
    unsigned long int request;
    int param;
    const char* const errMsg;
};

const std::array<InitEntry, 9> INIT_SEQUENCE = {
    {{UI_SET_EVBIT, EV_SYN, "EVBIT bit EV_SYN"},
     {UI_SET_EVBIT, EV_ABS, "EVBIT bit EV_ABS"},
     {UI_SET_EVBIT, EV_KEY, "EVBIT bit EV_KEY"},
     {UI_SET_KEYBIT, BTN_TOUCH, "UI_SET_KEYBIT bit BTN_TOUCH"},
     {UI_SET_ABSBIT, ABS_MT_SLOT, "ABSBIT bit ABS_MT_SLOT"},
     {UI_SET_ABSBIT, ABS_MT_POSITION_X, "UI_SET_ABSBIT bit ABS_MT_POSITION_X"},
     {UI_SET_ABSBIT, ABS_MT_POSITION_Y, "UI_SET_ABSBIT bit ABS_MT_POSITION_Y"},
     {UI_SET_ABSBIT, ABS_MT_TRACKING_ID, "UI_SET_ABSBIT bit ABS_MT_TRACKING_ID"},
     {UI_SET_PROPBIT, INPUT_PROP_DIRECT, "UI_SET_PROPBIT bit INPUT_PROP_DIRECT"}}};

}  // namespace

InputTouchDevice::InputTouchDevice(IIoDevice& ioDevice,
                                   const DcsdVersion& ver,
                                   const DcsdDescriptor& desc,
                                   const std::string& devicePath,
                                   ITouchesWatchDog& touchesWatchDog)
    : ioDevice_{ioDevice}
    , version_{ver}
    , desc_{desc}
    , devicePath_{devicePath}
    , exception_{"InputDevice -> "}
    , inputFd_{}
    , touchesWatchDog_{touchesWatchDog}
{
    if (desc_.getProtocol() == DCSD_PROTOCOL_UNDEFINED) {
        throw exception_("Undefined protocol version in descriptor");
    }
    devicePath_ += "/input0";
    const char* const DEV_UINPUT_PATH = "/dev/uinput";
    inputFd_ = ioDevice_.open(DEV_UINPUT_PATH, O_WRONLY | O_NONBLOCK);
    if (inputFd_ < 0) {
        throw exception_("Failed to open uinput device %s, error code %d", DEV_UINPUT_PATH,
                         inputFd_);
    }

    uinput_user_dev uud{};
    const auto result = snprintf(uud.name, UINPUT_MAX_NAME_SIZE, "DCSD Touchscreen");
    if (result < 0) {
        throw exception_("Failed to set uinput device name");
    }

    uud.id.bustype = BUS_I2C;

    uud.absmin[ABS_MT_SLOT] = 0;
    uud.absmax[ABS_MT_SLOT] = version_.getTouchPoints();

    updateUInputWithDisplayResolutionAndOrientation(uud);

    ssize_t ret = ioctl(inputFd_, UI_SET_PHYS, devicePath.data());
    if (ret < 0) {
        throw exception_("Failed to set UI_SET_PHYS %s", devicePath_.data());
    }

    for (const InitEntry& entry : INIT_SEQUENCE) {
        ret = ioctl(inputFd_, entry.request, entry.param);
        if (ret < 0) {
            throw exception_("%s %s", "Failed to set", entry.errMsg);
        }
    }

    ret = ioDevice_.write(inputFd_, &uud, sizeof(uud));
    if (ret != static_cast<ssize_t>(sizeof(uud))) {
        throw exception_("Failed to setup uinput device, %d", ret);
    }

    ret = ioDevice_.ioctl(inputFd_, UI_DEV_CREATE);
    if (ret < 0) {
        throw exception_("Failed to create uinput device");
    }
}

bool InputTouchDevice::handleXMT10Bit(const DcsdEvent& ev, MultiTouchData& mtd)
{
    bool retval = false;
    uint8_t status = ev.data[MSG_ERROR_STATUS];
    if (status == STATUS_NO_ERROR) {
        mtd.msgCounter = ev.data[MSG_MSG_COUNTER];
        mtd.gestureId = ev.data[MSG_GESTURE_ID];
        for (size_t i{}; i < version_.getTouchPoints(); ++i) {
            mtd.x[i] = static_cast<decltype(mtd.x)::value_type>(
                ((ev.data[i * 7 + MSG_X_HI_OFF] & 0xf0) << 2) |
                (ev.data[i * 7 + MSG_X_LO_OFF] & 0x3f));
            mtd.y[i] = static_cast<decltype(mtd.y)::value_type>(
                ((ev.data[i * 7 + MSG_Y_HI_OFF] & 0xc0) << 2) |
                (ev.data[i * 7 + MSG_Y_LO_OFF] & 0xff));
            mtd.tp[i] = (ev.data[i * 7 + MSG_TP_OFF] & 0x01);
        }
        retval = true;
    }
    return retval;
}

bool InputTouchDevice::handleXMT11Bit(const DcsdEvent& ev, MultiTouchData& mtd)
{
    bool retval = false;
    uint8_t status = ev.data[MSG_ERROR_STATUS];
    if (status == STATUS_NO_ERROR) {
        mtd.msgCounter = ev.data[MSG_MSG_COUNTER];
        mtd.gestureId = ev.data[MSG_GESTURE_ID];
        for (size_t i{}; i < version_.getTouchPoints(); ++i) {
            mtd.x[i] = static_cast<decltype(mtd.x)::value_type>(
                ((ev.data[i * 7 + MSG_X_HI_OFF] & 0xfc) << 3) |
                (ev.data[i * 7 + MSG_X_LO_OFF] & 0x1f));
            mtd.y[i] = static_cast<decltype(mtd.y)::value_type>(
                ((ev.data[i * 7 + MSG_Y_HI_OFF] & 0xe0) << 3) |
                (ev.data[i * 7 + MSG_Y_LO_OFF] & 0xff));
            mtd.tp[i] = (ev.data[i * 7 + MSG_TP_OFF] & 0x01);
        }
        retval = true;
    }
    return retval;
}

bool InputTouchDevice::handle5MT11BitV29(const DcsdEvent& ev, MultiTouchData& mtd)
{
    bool retval = false;
    uint8_t status = ev.data[MSG_ERROR_STATUS];
    if (status == STATUS_NO_ERROR) {
        mtd.msgCounter = ev.data[MSG_MSG_COUNTER];
        mtd.gestureId = ev.data[MSG_GESTURE_ID];
        for (size_t i{}; i < version_.getTouchPoints(); ++i) {
            mtd.x[i] = static_cast<decltype(mtd.x)::value_type>(
                ((ev.data[i * 4 + MSG_MT5_11_X_HI_TP_OFF_V2P9] & 0x07) << 8) |
                ev.data[i * 4 + MSG_MT5_11_X_LO_OFF_V2P9]);
            mtd.y[i] = static_cast<decltype(mtd.y)::value_type>(
                ((ev.data[i * 4 + MSG_MT5_11_Y_HI_OFF_V2P9] & 0x07) << 8) |
                ev.data[i * 4 + MSG_MT5_11_Y_LO_OFF_V2P9]);
            mtd.tp[i] = (ev.data[i * 4 + MSG_MT5_11_X_HI_TP_OFF_V2P9] & 0x80) >> 7;
        }
        retval = true;
    }
    return retval;
}

void InputTouchDevice::updateUInputWithDisplayResolutionAndOrientation(uinput_user_dev& message)
{
    message.absmin[ABS_MT_POSITION_X] = 0;
    message.absmin[ABS_MT_POSITION_Y] = 0;

    if (version_.isPortraitType()) {
        message.absmax[ABS_MT_POSITION_X] = static_cast<int>(desc_.getMaxY());
        message.absmax[ABS_MT_POSITION_Y] = static_cast<int>(desc_.getMaxX());
    }
    else {
        message.absmax[ABS_MT_POSITION_X] = static_cast<int>(desc_.getMaxX());
        message.absmax[ABS_MT_POSITION_Y] = static_cast<int>(desc_.getMaxY());
    }
}

void InputTouchDevice::preprocessTouches(MultiTouchData& mtd) const
{
    if (version_.isPortraitType()) {
        uint16_t maxHeight = static_cast<uint16_t>(desc_.getMaxY());
        for (size_t i{}; i < version_.getTouchPoints(); ++i) {
            uint16_t x = maxHeight - mtd.y[i];
            uint16_t y = mtd.x[i];
            mtd.y[i] = y;
            mtd.x[i] = x;
        }
    }
}

bool InputTouchDevice::handle5MT11Bit(const DcsdEvent& ev, MultiTouchData& mtd)
{
    bool retval = false;
    if (desc_.getProtocol() == DCSD_PROTOCOL_V2P8) {
        retval = handleXMT11Bit(ev, mtd);
    }
    else if (desc_.getProtocol() == DCSD_PROTOCOL_V2P9) {
        retval = handle5MT11BitV29(ev, mtd);
    }
    if (!retval) {
        MLOGW(id, TouchEventsWriterInputTouchDeviceFailedRead5MT11Bit, ev.data[MSG_ERROR_STATUS]);
        LOGE("InputDevice -> Failed to read  MT5 11bit XY coordinates, error status %u",
             ev.data[MSG_ERROR_STATUS]);
    }
    return retval;
}

void InputTouchDevice::notify(const DcsdEvent& ev)
{
    MultiTouchData mtd{};
    bool status = false;
    switch (ev.id) {
    case MSG_TYPE_TOUCH_LITE:
    case MSG_TYPE_MT2_10BIT:
    case MSG_TYPE_MT5_10BIT:
        status = handleXMT10Bit(ev, mtd);
        break;
    case MSG_TYPE_MT2_11BIT:
        status = handleXMT11Bit(ev, mtd);
        break;
    case MSG_TYPE_MT5_11BIT:
        status = handle5MT11Bit(ev, mtd);
        break;
    default:
        MLOGW(id, TouchEventsWriterInputTouchDeviceUnsupportedEventType);
        LOGE("Unsupported touch event type");
    }
    if (status) {
        preprocessTouches(mtd);
        sendMtReport(mtd);
        sendSync();
        touchesWatchDog_.processTouch(mtd);
    }
    else {
        MLOGW(id, TouchEventsWriterInputTouchDeviceFailedToWriteTouchMsg, ev.id,
              ev.data[MSG_ERROR_STATUS]);
        LOGE("Touch message not sent! Something is wrong >_<. ev.id = %d, status %d", ev.id,
             ev.data[MSG_ERROR_STATUS]);
    }
}

void InputTouchDevice::registerWatchDogListener(std::weak_ptr<IWatchDogListener> listener)
{
    touchesWatchDog_.registerWatchDogListener(listener);
}

InputTouchDevice::~InputTouchDevice()
{
    try {
        if (inputFd_ > 0) {
            if (ioDevice_.ioctl(inputFd_, UI_DEV_DESTROY) < 0) {
                MLOGW(id, TouchEventsWriterInputTouchDeviceFailedToDestroyTouchDevice);
                LOGE("Failed to destroy uinput device");
            }
            ioDevice_.close(inputFd_);
        }
    }
    catch (const std::bad_alloc& ex) {
        ioDevice_.close(inputFd_);
        return;
    }
}

void InputTouchDevice::sendInputEvent(uint16_t type, uint16_t code, int32_t value)
{
    input_event e{};

    gettimeofday(&e.time, nullptr);
    e.type = type;
    e.code = code;
    e.value = value;

    const ssize_t ret = ioDevice_.write(inputFd_, &e, sizeof(e));
    if (ret != sizeof(e)) {
        MLOGW(id, TouchEventsWriterInputTouchDeviceFailedToSendInputEvent, type, code, value, ret);
        LOGE("Failed to send input event, type = %d, code = %d, value = %d, ret = %ld", type, code,
             value, ret);
    }
}

void InputTouchDevice::sendMtSlot(int32_t slot) { sendEventAbs(ABS_MT_SLOT, slot); }

void InputTouchDevice::sendEventAbs(uint16_t code, int32_t value)
{
    sendInputEvent(EV_ABS, code, value);
}

void InputTouchDevice::sendSync() { sendInputEvent(EV_SYN, SYN_REPORT, 0); }

void InputTouchDevice::sendMtReport(const MultiTouchData& mtd)
{
    bool isTouched = false;

    for (size_t i{}; i < version_.getTouchPoints(); ++i) {
        sendMtSlot(static_cast<int>(i));
        if (mtd.tp[i]) {
            sendInputEvent(EV_ABS, ABS_MT_TRACKING_ID, static_cast<int>(i));
            sendEventAbs(ABS_MT_POSITION_X, mtd.x[i]);
            sendEventAbs(ABS_MT_POSITION_Y, mtd.y[i]);
            sendInputEvent(EV_KEY, BTN_TOUCH, 1);
            isTouched = true;
        }
        else {
            sendInputEvent(EV_ABS, ABS_MT_TRACKING_ID, -1);
        }
    }
    if (!isTouched) {
        sendInputEvent(EV_KEY, BTN_TOUCH, 0);
    }
}

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
