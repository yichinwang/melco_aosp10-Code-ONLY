// -*- C++ -*-
/*
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "vendor.mitsubishielectric.ahu.hardware.gnss@2.0-impl"

#include "GnssFwd.h"

#include <log/log.h>

namespace vendor {
namespace mitsubishielectric {
namespace ahu {
namespace hardware {
namespace gnss {
namespace V2_0 {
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

Return<bool>
GnssFwd::setCallback_1_1(
    const sp<::android::hardware::gnss::V1_1::IGnssCallback>& callback)
{
    if (mConcreteGnss == nullptr) {
        return false;
    }
    return mConcreteGnss->setCallback_1_1(callback);
}

Return<bool>
GnssFwd::setPositionMode_1_1(
    ::android::hardware::gnss::V1_0::IGnss::GnssPositionMode mode,
    ::android::hardware::gnss::V1_0::IGnss::GnssPositionRecurrence recurrence,
    uint32_t minIntervalMs, uint32_t preferredAccuracyMeters,
    uint32_t preferredTimeMs, bool lowPowerMode)
{
    if (mConcreteGnss == nullptr) {
        return false;
    }
    return mConcreteGnss->setPositionMode_1_1(
        mode, recurrence, minIntervalMs, preferredAccuracyMeters, preferredTimeMs, lowPowerMode);
}

Return<sp<::android::hardware::gnss::V1_1::IGnssConfiguration>>
GnssFwd::getExtensionGnssConfiguration_1_1()
{
    if (mConcreteGnss == nullptr) {
        return nullptr;
    }
    return mConcreteGnss->getExtensionGnssConfiguration_1_1();
}

Return<sp<::android::hardware::gnss::V1_1::IGnssMeasurement>>
GnssFwd::getExtensionGnssMeasurement_1_1()
{
    if (mConcreteGnss == nullptr) {
        return nullptr;
    }
    return mConcreteGnss->getExtensionGnssMeasurement_1_1();
}

Return<bool>
GnssFwd::injectBestLocation(const ::android::hardware::gnss::V1_0::GnssLocation& location)
{
    if (mConcreteGnss == nullptr) {
        return false;
    }
    return mConcreteGnss->injectBestLocation(location);
}

Return<bool>
GnssFwd::setCallback_2_0(
    const sp<::android::hardware::gnss::V2_0::IGnssCallback>& callback)
{
    if (mConcreteGnss == nullptr) {
        return false;
    }
    return mConcreteGnss->setCallback_2_0(callback);
}

Return<sp<::android::hardware::gnss::V2_0::IGnssConfiguration>>
GnssFwd::getExtensionGnssConfiguration_2_0()
{
    if (mConcreteGnss == nullptr) {
        return nullptr;
    }
    return mConcreteGnss->getExtensionGnssConfiguration_2_0();
}

Return<sp<::android::hardware::gnss::V2_0::IGnssDebug>>
GnssFwd::getExtensionGnssDebug_2_0()
{
    if (mConcreteGnss == nullptr) {
        return nullptr;
    }
    return mConcreteGnss->getExtensionGnssDebug_2_0();
}

Return<sp<::android::hardware::gnss::V2_0::IAGnss>>
GnssFwd::getExtensionAGnss_2_0()
{
    if (mConcreteGnss == nullptr) {
        return nullptr;
    }
    return mConcreteGnss->getExtensionAGnss_2_0();
}

Return<sp<::android::hardware::gnss::V2_0::IAGnssRil>>
GnssFwd::getExtensionAGnssRil_2_0()
{
    if (mConcreteGnss == nullptr) {
        return nullptr;
    }
    return mConcreteGnss->getExtensionAGnssRil_2_0();
}

Return<sp<::android::hardware::gnss::V2_0::IGnssMeasurement>>
GnssFwd::getExtensionGnssMeasurement_2_0()
{
    if (mConcreteGnss == nullptr) {
        return nullptr;
    }
    return mConcreteGnss->getExtensionGnssMeasurement_2_0();
}

Return<sp<::android::hardware::gnss::measurement_corrections::V1_0::IMeasurementCorrections>>
GnssFwd::getExtensionMeasurementCorrections()
{
    if (mConcreteGnss == nullptr) {
        return nullptr;
    }
    return mConcreteGnss->getExtensionMeasurementCorrections();
}

Return<sp<::android::hardware::gnss::visibility_control::V1_0::IGnssVisibilityControl>>
GnssFwd::getExtensionVisibilityControl()
{
    if (mConcreteGnss == nullptr) {
        return nullptr;
    }
    return mConcreteGnss->getExtensionVisibilityControl();
}

Return<sp<::android::hardware::gnss::V2_0::IGnssBatching>>
GnssFwd::getExtensionGnssBatching_2_0()
{
    if (mConcreteGnss == nullptr) {
        return nullptr;
    }
    return mConcreteGnss->getExtensionGnssBatching_2_0();
}

Return<bool>
GnssFwd::injectBestLocation_2_0(const ::android::hardware::gnss::V2_0::GnssLocation& location)
{
    if (mConcreteGnss == nullptr) {
        return false;
    }
    return mConcreteGnss->injectBestLocation_2_0(location);
}

}  // namespace implementation
}  // namespace V2_0
}  // namespace gnss
}  // namespace hardware
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace vendor
