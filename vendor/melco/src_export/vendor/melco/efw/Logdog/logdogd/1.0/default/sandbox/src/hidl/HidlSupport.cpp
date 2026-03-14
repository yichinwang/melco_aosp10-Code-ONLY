/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <hidl/HidlSupport.h>
#include <unistd.h>

namespace sandbox {

}

namespace android {
namespace hardware {

void configureRpcThreadpool(size_t /*maxThreads*/, bool /*callerWillJoin*/) {}

void joinRpcThreadpool()
{
    for (;;)
        pause();
}

}  // namespace hardware
}  // namespace android
