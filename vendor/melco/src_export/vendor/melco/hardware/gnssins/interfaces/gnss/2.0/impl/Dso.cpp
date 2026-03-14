// -*- C++ -*-
/*
 * COPYRIGHT (C) 2018-2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "vendor.mitsubishielectric.ahu.hardware.gnss@2.0-impl"

#include "Dso.h"

#include <log/log.h>

namespace vendor {
namespace mitsubishielectric {
namespace ahu {
namespace hardware {
namespace gnss {
namespace V2_0 {
namespace implementation {
namespace detail_Dso {

void*
dsoOpen(const char* filename, int flags)
{
    dlerror();  // Clear any existing error

    void* handle = dlopen(filename, flags);
    const char* error = dlerror();
    if (handle == nullptr) {
        ALOGE("%s] dlopen: error = %s",
              __func__, ((error == nullptr) ? "(null)" : error));
        return nullptr;
    }

    return handle;
}

void
dsoClose(void*& handle)
{
    if (handle != nullptr) {
        dlclose(handle);
        handle = nullptr;
    }
}

void*
dsoSym(void* handle, const char* symbol)
{
    dlerror();  // Clear any existing error

    void* sym = dlsym(handle, symbol);
    const char* error = dlerror();
    if (sym == nullptr) {
        ALOGE("%s] dlsym: error = %s",
              __func__, ((error == nullptr) ? "(null)" : error));
        return nullptr;
    }

    return sym;
}

}  // namespace detail_Dso
}  // namespace implementation
}  // namespace V2_0
}  // namespace gnss
}  // namespace hardware
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace vendor
