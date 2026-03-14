// -*- C++ -*-
/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "vendor.mitsubishielectric.ahu.hardware.gnss@1.0-impl"

#include "GnssImpl-ubx.h"

#include <log/log.h>

#include "GnssUbx-ubx.h"

namespace vendor {
namespace mitsubishielectric {
namespace ahu {
namespace hardware {
namespace gnss {
namespace V1_0 {
namespace implementation {
namespace ubx {

Return<sp<IGnssIns>>
GnssImpl::getExtensionGnssIns()
{
    return nullptr;
}

IGnss*
HIDL_FETCH_IGnss(const char* /* name */)
{
    // ALOGD("%s]:", __func__);
    return new GnssImpl(GnssUbx::newInstance());
}

}  // namespace ubx
}  // namespace implementation
}  // namespace V1_0
}  // namespace gnss
}  // namespace hardware
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace vendor
