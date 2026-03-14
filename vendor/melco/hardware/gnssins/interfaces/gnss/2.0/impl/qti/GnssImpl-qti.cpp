// -*- C++ -*-
/*
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "vendor.mitsubishielectric.ahu.hardware.gnss@2.0-impl"

#include "GnssImpl-qti.h"

#include <log/log.h>

#include "GnssImplModule-qti.h"

namespace vendor {
namespace mitsubishielectric {
namespace ahu {
namespace hardware {
namespace gnss {
namespace V2_0 {
namespace implementation {
namespace qti {

Return<sp<::vendor::mitsubishielectric::ahu::hardware::gnss::V1_0::IGnssIns>>
GnssImpl::getExtensionGnssIns()
{
    using PfnGetGnssInsInterface = ::vendor::mitsubishielectric::ahu::hardware::gnss::V1_0::IGnssIns* (*)();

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
    using PfnHidlFetchIGnss = ::android::hardware::gnss::V2_0::IGnss* (*)(const char*);

    static PfnHidlFetchIGnss pfnHidlFetchIGnss =
        gModule.dsoGnssV2ImplQti.sym<PfnHidlFetchIGnss>("HIDL_FETCH_IGnss");
    if (pfnHidlFetchIGnss == nullptr) {
        ALOGE("%s] Cannot get HIDL_FETCH_IGnss", __func__);
        return nullptr;
    }

    sp<::android::hardware::gnss::V2_0::IGnss> gnssIface =
        (*pfnHidlFetchIGnss)(nullptr);
    if (gnssIface == nullptr) {
        ALOGE("%s] Cannot get android::hardware::gnss::V2_0::IGnss", __func__);
        return nullptr;
    }

    return new GnssImpl(std::move(gnssIface));
}


}  // namespace qti
}  // namespace implementation
}  // namespace V2_0
}  // namespace gnss
}  // namespace hardware
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace vendor
