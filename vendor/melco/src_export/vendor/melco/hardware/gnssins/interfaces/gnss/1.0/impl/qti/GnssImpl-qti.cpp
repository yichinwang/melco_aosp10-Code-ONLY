// -*- C++ -*-
/*
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "vendor.mitsubishielectric.ahu.hardware.gnss@1.0-impl"

#include "GnssImpl-qti.h"

#include <log/log.h>

#include "GnssImplModule-qti.h"

namespace vendor {
namespace mitsubishielectric {
namespace ahu {
namespace hardware {
namespace gnss {
namespace V1_0 {
namespace implementation {
namespace qti {

Return<sp<IGnssIns>>
GnssImpl::getExtensionGnssIns()
{
    using PfnGetGnssInsInterface = IGnssIns* (*)();

    static PfnGetGnssInsInterface pfnGetGnssInsInterface =
        gModule.dsoLibgnss.sym<PfnGetGnssInsInterface>("getGnssInsInterface");
    if (pfnGetGnssInsInterface == nullptr) {
        ALOGW("%s] Cannot get getGnssInsInterface", __func__);
        return nullptr;
    }

    return (*pfnGetGnssInsInterface)();
}

IGnss*
HIDL_FETCH_IGnss(const char* /* name */)
{
    using PfnHidlFetchIGnss = ::android::hardware::gnss::V1_0::IGnss* (*)(const char*);

    static PfnHidlFetchIGnss pfnHidlFetchIGnss =
        gModule.dsoGnssV1ImplQti.sym<PfnHidlFetchIGnss>("HIDL_FETCH_IGnss");
    if (pfnHidlFetchIGnss == nullptr) {
        ALOGE("%s] Cannot get HIDL_FETCH_IGnss", __func__);
        return nullptr;
    }

    sp<::android::hardware::gnss::V1_0::IGnss> gnssIface =
        (*pfnHidlFetchIGnss)(nullptr);
    if (gnssIface == nullptr) {
        ALOGE("%s] Cannot get android::hardware::gnss::V1_0::IGnss", __func__);
        return nullptr;
    }

    return new GnssImpl(std::move(gnssIface));
}

}  // namespace qti
}  // namespace implementation
}  // namespace V1_0
}  // namespace gnss
}  // namespace hardware
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace vendor
