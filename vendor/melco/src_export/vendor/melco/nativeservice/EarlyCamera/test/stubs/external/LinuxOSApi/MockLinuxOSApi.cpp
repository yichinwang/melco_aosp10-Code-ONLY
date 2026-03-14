/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MockLinuxOSApiProxi.h"

#include <fcntl.h>
#include <stddef.h>
#include <sys/ioctl.h>
#include <sys/mman.h>
#include <unistd.h>

using ::testing::NaggyMock;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

std::weak_ptr<MockLinuxOSApiProxi> wpMockLinuxOSApiProxiObject;

std::shared_ptr<MockLinuxOSApiProxi> getMockLinuxOSApiProxy()
{
    auto mockPtr = wpMockLinuxOSApiProxiObject.lock();
    if (nullptr == mockPtr) {
        mockPtr = std::make_shared<MockLinuxOSApiProxi>();
        wpMockLinuxOSApiProxiObject = mockPtr;
    }
    return mockPtr;
}

std::shared_ptr<MockLinuxOSApiProxi> getMockLinuxOSApiPtr()
{
    return wpMockLinuxOSApiProxiObject.lock() ? wpMockLinuxOSApiProxiObject.lock()
                                              : std::make_shared<NaggyMock<MockLinuxOSApiProxi>>();
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

using com::mitsubishielectric::ahu::earlycamera::getMockLinuxOSApiPtr;

int hidden_open(const char* __file, int __oflag, ...)
{
    return getMockLinuxOSApiPtr()->open(__file, __oflag);
}
int hidden_close(int __fd) { return getMockLinuxOSApiPtr()->close(__fd); }
int hidden_access(const char* __name, int __type)
{
    return getMockLinuxOSApiPtr()->access(__name, __type);
}
int hidden_ioctl(int __fd, unsigned long int __request, ...)
{
    va_list args;
    va_start(args, __request);
    int ret = getMockLinuxOSApiPtr()->ioctl(__fd, __request, va_arg(args, struct ion_allocation_data*));
    va_end(args);
    return ret;
}

void* hidden_mmap(void* addr, size_t length, int prot, int flags, int fd, off_t offset)
{
    return getMockLinuxOSApiPtr()->mmap(addr, length, prot, flags, fd, offset);
}
int hidden_munmap(void* addr, size_t length) { return getMockLinuxOSApiPtr()->munmap(addr, length); }
