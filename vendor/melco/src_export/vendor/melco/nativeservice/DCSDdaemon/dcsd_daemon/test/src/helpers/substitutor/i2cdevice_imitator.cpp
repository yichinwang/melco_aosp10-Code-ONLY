/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "i2cdevice_imitator.h"
#include "common.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

using imit = com::mitsubishielectric::ahu::dcsd_daemon::I2CDeviceImitator;

imit::I2CDeviceImitator(const RawVersion& ver)
    : I2CDeviceImitator()
{
    ver_ = ver;
}

imit::~I2CDeviceImitator() {}

void imit::setRawVersion(const RawVersion& ver) { ver_ = ver; }

void imit::queueRawVersion(const RawVersion& ver) { versionQueue_.push(ver); }

imit::I2CDeviceImitator()
    : ISubstituteFile(I2C_DEVICE_NAME, I2C_DEVICE_FD)
    , ver_(RawVersion(0, 2, 3, 5, DCSD_8_4L_MT))
{
}

ssize_t imit::read(int, void*, size_t __n) { return static_cast<ssize_t>(__n); }

ssize_t imit::write(int, const void*, size_t __n) { return static_cast<ssize_t>(__n); }

int imit::ioctl(int, unsigned long __request, va_list ar)
{
    int retval = 1;
    switch (__request) {
    case I2C_RDWR: {
        retval = i2cReadWriteCommand(va_arg(ar, i2c_rdwr_ioctl_data*));
    } break;
    default:
        fprintf(stderr, "i2c_imit ioctl unknown __request %lu\n", __request);
    }

    return retval;
}

int imit::i2cReadWriteCommand(i2c_rdwr_ioctl_data* queue)
{
    int retval = 1;
    if (queue->nmsgs == 2) {
        if (queue->msgs[RD_MSG].len != 1) {
            fprintf(stderr, "i2c_imit ERR wrong RD_MSG size %d\n", queue->msgs[RD_MSG].len);
        }
        else {
            switch (queue->msgs[0].buf[0]) {
            case MSG_TYPE_VERSION_DATA: {
                std::vector<uint8_t> generated_;
                if (versionQueue_.empty()) {
                    generated_ = ver_.getRawPacket();
                }
                else {
                    generated_ = versionQueue_.front().getRawPacket();
                    if (generated_[MSG_VD_DCSD_TYPE] == DCSD_TYPE_MAXVAL)
                        retval = -EIO;
                    versionQueue_.pop();
                }
                queue->msgs[WR_MSG].len = generated_.size() & 0xFFFF;
                std::copy(generated_.begin(), generated_.end(), queue->msgs[WR_MSG].buf);
            } break;
            case MSG_TYPE_TOUCH_LITE:
            case MSG_TYPE_MT2_10BIT:
            case MSG_TYPE_MT5_10BIT:
            case MSG_TYPE_MT2_11BIT:
            case MSG_TYPE_MT5_11BIT:
            case MSG_TYPE_INT_TYPE:
            case MSG_TYPE_BUTTON_CTRL:
            case MSG_TYPE_KNOB_CTRL: {
                std::vector<uint8_t> generated_;
                popQueueItem(SubstituteQueue::ioctl, generated_);
                if (queue->msgs[0].buf[0] == MSG_TYPE_INT_TYPE) {
                    if (generated_[MSG_IT_INT_TYPE] == INT_TYPE_INVALID) {
                        retval = -EIO;
                    }
                }
                queue->msgs[WR_MSG].len = generated_.size() & 0xFFFF;
                std::copy(generated_.begin(), generated_.end(), queue->msgs[WR_MSG].buf);
            } break;
            default:
                fprintf(stderr, "i2c_imit Unknown data:\n");
                for (size_t i{}; i < queue->msgs->len; ++i) {
                    fprintf(stderr, " 0x%x", queue->msgs->buf[i]);
                }
                fprintf(stderr, "\n");
            }
        }
    }
    else {
        fprintf(stderr, "i2c_imit ERR wrong readMessage queue size %d\n", queue->nmsgs);
    }
    return retval;
}

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
