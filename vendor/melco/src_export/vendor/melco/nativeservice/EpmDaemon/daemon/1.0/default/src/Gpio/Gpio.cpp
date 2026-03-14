/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Gpio.h"

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because it uses system calls
// and cannot be covered by unit tests

#include "EpmdLog.h"

#include <errno.h>
#include <fcntl.h>
#include <unistd.h>

static constexpr size_t BUFFER_SIZE = 2;

static constexpr const char* STR_HIGH = "1";
static constexpr const char* STR_LOW = "0";

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

Gpio::Gpio(const std::string& path)
    : mPath{path}
{
    mFd = open(mPath.c_str(), O_RDWR);

    if (!valid()) {
        MLOGW(LogId::Gpio_cannotOpen, errno, mPath.c_str());
    }
}

Gpio::~Gpio()
{
    if (valid()) {
        close(mFd);
        mFd = -1;
    }
}

int Gpio::get()
{
    int ret = -1;
    if (valid()) {
        char buffer[BUFFER_SIZE] = {0};

        lseek(mFd, 0, SEEK_SET);
        const auto bytesRead = read(mFd, buffer, BUFFER_SIZE - 1);

        if (bytesRead == 1) {
            if (strcmp(buffer, STR_HIGH) == 0) {
                ret = GPIO_HIGH;
            }
            else if (strcmp(buffer, STR_LOW) == 0) {
                ret = GPIO_LOW;
            }
            else {
                MLOGW(LogId::Gpio_get_invalidValue,
                      (std::string{buffer} + "' from '" + mPath).c_str());
            }
        }
        else {
            MLOGW(LogId::Gpio_get_cannotRead, errno, mPath.c_str());
        }
    }
    else {
        MLOGW(LogId::Gpio_get_invalidFd, mPath.c_str());
    }

    return ret;
}

bool Gpio::set(int value)
{
    bool ret = false;

    if (valid()) {
        if (value == GPIO_HIGH || value == GPIO_LOW) {
            const auto bytesWritten = write(mFd, value == GPIO_HIGH ? STR_HIGH : STR_LOW, 1);

            if (bytesWritten == 1) {
                ret = true;
            }
            else {
                MLOGW(LogId::Gpio_set_cannotWrite, errno, mPath.c_str());
            }
        }
        else {
            MLOGW(LogId::Gpio_set_invalidValue, value, mPath.c_str());
        }
    }
    else {
        MLOGW(LogId::Gpio_set_invalidFd, mPath.c_str());
    }

    return ret;
}

std::string Gpio::getPath() { return mPath; }

bool Gpio::valid() const { return mFd > 0; }

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
