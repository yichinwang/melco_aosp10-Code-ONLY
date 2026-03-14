/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "i2c_register_imitator.h"
#include "common.h"
#include <stdio.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

I2CRegisterImitator::I2CRegisterImitator(std::string fileName, int file_descriptor)
    : ISubstituteFile(fileName, file_descriptor)
    , time_delta_(DELTAS_MAX)
    , delta_indx_(0)
{
}

I2CRegisterImitator::I2CRegisterImitator(const uint8_t& registerValue)
    : I2CRegisterImitator(makeFileName(registerValue), makeFileDescriptor(registerValue))
{
}

void I2CRegisterImitator::setReadData(const uint8_t& registerValue)
{
    getQueue(SubstituteQueue::read)->push({registerValue});
}

const std::string I2CRegisterImitator::makeFileName(uint8_t registerValue)
{
    std::array<char, PATH_MAX> path;
    sprintf(path.data(), SYSFS_SER_LINK_RERISTERS_PATH, registerValue);
    return {path.data()};
}

int I2CRegisterImitator::makeFileDescriptor(uint8_t registerValue)
{
    return registerValue + REGISTER_DEVICE_FD_BASE;
}

ssize_t I2CRegisterImitator::read(int, void* buf, size_t n)
{
    if (buf != nullptr || n >= 4) {
        auto p = reinterpret_cast<char*>(buf);
        if (!getQueue(SubstituteQueue::read)->empty()) {
            auto rd = getQueue(SubstituteQueue::read)->front();
            sprintf(p, "0x%2.2x", rd[0]);
            getQueue(SubstituteQueue::read)->pop();
        }
        else {
            sprintf(p, "%s", "0x00");
        }
    }
    else {
        fprintf(stderr, "I2CRegisterImitator::read() buf is invalid\n");
    }
    return static_cast<ssize_t>(n);
}

ssize_t I2CRegisterImitator::write(int, const void*, size_t n) { return static_cast<ssize_t>(n); }

int I2CRegisterImitator::ioctl(int, unsigned long, va_list) { return 1; }

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
