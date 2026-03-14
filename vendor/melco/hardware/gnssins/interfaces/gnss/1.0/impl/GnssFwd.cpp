// -*- C++ -*-
/*
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "vendor.mitsubishielectric.ahu.hardware.gnss@1.0-impl"

#include "GnssFwd.h"

#include <log/log.h>

namespace vendor {
namespace mitsubishielectric {
namespace ahu {
namespace hardware {
namespace gnss {
namespace V1_0 {
namespace implementation {

using ::android::hardware::Void;

Return<bool>
GnssFwd::setCallback(
    const sp<::android::hardware::gnss::V1_0::IGnssCallback>& callback)
{
    if (mConcreteGnss == nullptr) {
        return false;
    }
    return mConcreteGnss->setCallback(callback);
}

Return<bool>
GnssFwd::start()
{
    if (mConcreteGnss == nullptr) {
        return false;
    }
    return mConcreteGnss->start();
}

Return<bool>
GnssFwd::stop()
{
    if (mConcreteGnss == nullptr) {
        return false;
    }
    return mConcreteGnss->stop();
}

Return<void>
GnssFwd::cleanup()
{
    if (mConcreteGnss == nullptr) {
        return Void();
    }
    return mConcreteGnss->cleanup();
}

Return<bool>
GnssFwd::injectTime(int64_t timeMs, int64_t timeReferenceMs, int32_t uncertaintyMs)
{
    if (mConcreteGnss == nullptr) {
        return false;
    }
    return mConcreteGnss->injectTime(timeMs, timeReferenceMs, uncertaintyMs);
}

Return<bool>
GnssFwd::injectLocation(double latitudeDegrees, double longitudeDegrees, float accuracyMeters)
{
    if (mConcreteGnss == nullptr) {
        return false;
    }
    return mConcreteGnss->injectLocation(latitudeDegrees, longitudeDegrees, accuracyMeters);
}

Return<void>
GnssFwd::deleteAidingData(IGnss::GnssAidingData aidingDataFlags)
{
    if (mConcreteGnss == nullptr) {
        return Void();
    }
    return mConcreteGnss->deleteAidingData(aidingDataFlags);
}

Return<bool>
GnssFwd::setPositionMode(
    IGnss::GnssPositionMode mode,
    IGnss::GnssPositionRecurrence recurrence,
    uint32_t minIntervalMs, uint32_t preferredAccuracyMeters, uint32_t preferredTimeMs)
{
    if (mConcreteGnss == nullptr) {
        return false;
    }
    return mConcreteGnss->setPositionMode(
        mode, recurrence, minIntervalMs, preferredAccuracyMeters, preferredTimeMs);
}

Return<sp<::android::hardware::gnss::V1_0::IAGnssRil>>
GnssFwd::getExtensionAGnssRil()
{
    if (mConcreteGnss == nullptr) {
        return nullptr;
    }
    return mConcreteGnss->getExtensionAGnssRil();
}

Return<sp<::android::hardware::gnss::V1_0::IGnssGeofencing>>
GnssFwd::getExtensionGnssGeofencing()
{
    if (mConcreteGnss == nullptr) {
        return nullptr;
    }
    return mConcreteGnss->getExtensionGnssGeofencing();
}

Return<sp<::android::hardware::gnss::V1_0::IAGnss>>
GnssFwd::getExtensionAGnss()
{
    if (mConcreteGnss == nullptr) {
        return nullptr;
    }
    return mConcreteGnss->getExtensionAGnss();
}

Return<sp<::android::hardware::gnss::V1_0::IGnssNi>>
GnssFwd::getExtensionGnssNi()
{
    if (mConcreteGnss == nullptr) {
        return nullptr;
    }
    return mConcreteGnss->getExtensionGnssNi();
}

Return<sp<::android::hardware::gnss::V1_0::IGnssMeasurement>>
GnssFwd::getExtensionGnssMeasurement()
{
    if (mConcreteGnss == nullptr) {
        return nullptr;
    }
    return mConcreteGnss->getExtensionGnssMeasurement();
}

Return<sp<::android::hardware::gnss::V1_0::IGnssNavigationMessage>>
GnssFwd::getExtensionGnssNavigationMessage()
{
    if (mConcreteGnss == nullptr) {
        return nullptr;
    }
    return mConcreteGnss->getExtensionGnssNavigationMessage();
}

Return<sp<::android::hardware::gnss::V1_0::IGnssXtra>>
GnssFwd::getExtensionXtra()
{
    if (mConcreteGnss == nullptr) {
        return nullptr;
    }
    return mConcreteGnss->getExtensionXtra();
}

Return<sp<::android::hardware::gnss::V1_0::IGnssConfiguration>>
GnssFwd::getExtensionGnssConfiguration()
{
    if (mConcreteGnss == nullptr) {
        return nullptr;
    }
    return mConcreteGnss->getExtensionGnssConfiguration();
}

Return<sp<::android::hardware::gnss::V1_0::IGnssDebug>>
GnssFwd::getExtensionGnssDebug()
{
    if (mConcreteGnss == nullptr) {
        return nullptr;
    }
    return mConcreteGnss->getExtensionGnssDebug();
}

Return<sp<::android::hardware::gnss::V1_0::IGnssBatching>>
GnssFwd::getExtensionGnssBatching()
{
    if (mConcreteGnss == nullptr) {
        return nullptr;
    }
    return mConcreteGnss->getExtensionGnssBatching();
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace gnss
}  // namespace hardware
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace vendor
