/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "i2c_handler.h"
#include "debug_logger.h"
#include <fcntl.h>
#include <linux/i2c-dev.h>
#include <linux/i2c.h>
#include <linux/limits.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

namespace {

const char* const I2C_NUM_PATH = "/dev/i2c-%d";
constexpr uint32_t I2C_BUS_NUM = 0x03;
constexpr uint16_t I2C_SLAVE_ADDR = 0x12;

}  // namespace

I2cHandler::I2cHandler(IIoDevice& ioDevice)
    : ioDevice_{ioDevice}
    , clientAddr_{I2C_SLAVE_ADDR}
    , exception_{"I2cHandler -> "}
{
    initI2cFileDescriptor();
}

I2cHandler::~I2cHandler() { ioDevice_.close(i2cFd_); }

std::string I2cHandler::getSlavePath()
{
    std::array<char, 64> buf;
    if (snprintf(buf.data(), buf.size(), "i2c-%u-%04x", I2C_BUS_NUM, I2C_SLAVE_ADDR) < 0) {
        throw exception_("Failed to create path for i2c slave device");
    }
    return {buf.data()};
}

int I2cHandler::readMessage(MessageType msgType, uint8_t* buf, uint16_t size)
{
    i2c_msg msgs[2];

    /* Write */
    msgs[0].addr = clientAddr_;
    msgs[0].flags = 0;
    msgs[0].len = 1;
    uint8_t intMsgType = static_cast<uint8_t>(msgType);
    msgs[0].buf = &intMsgType;

    /* Read */
    msgs[1].addr = clientAddr_;
    msgs[1].flags = I2C_M_RD;
    msgs[1].len = size;
    msgs[1].buf = buf;

    i2c_rdwr_ioctl_data msg_queue;
    msg_queue.msgs = msgs;
    msg_queue.nmsgs = 2;

    const auto ret = ioDevice_.ioctl(i2cFd_, I2C_RDWR, &msg_queue);

    if (ret < 0) {
        MLOGW(log::id, log::I2cHandlerReadError, ret, errno);
    }

    return ret;
}

void I2cHandler::initI2cFileDescriptor()
{
    std::array<char, PATH_MAX> path;
    if (snprintf(path.data(), path.size(), I2C_NUM_PATH, I2C_BUS_NUM) < 0) {
        throw exception_("Failed to create path for i2c device");
    }

    i2cFd_ = ioDevice_.open(path.data(), O_RDWR);
    if (i2cFd_ < 0) {
        throw exception_("Failed to open %s", path.data());
    }
}

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
