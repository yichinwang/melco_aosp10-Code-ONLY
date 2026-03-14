// -*- C++ -*-
/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "vendor.mitsubishielectric.ahu.hardware.gnss@1.0-impl"

#include "GnssUbx-ubx.h"

#include <cinttypes>
#include <functional>

#include <database.h>
#include <ubx_power.h>
#include <ubx_localDb.h>

#include <libgnssins/libgnssins.h>

#include "BufferGnss-ubx.h"
#include "GnssIns-ubx.h"

namespace vendor {
namespace mitsubishielectric {
namespace ahu {
namespace hardware {
namespace gnss {
namespace V1_0 {
namespace implementation {
namespace ubx {

using ::android::hardware::gnss::V1_0::GnssLocation;
using ::android::hardware::gnss::V1_0::GnssLocationFlags;

using ::android::sp;

sp<GnssUbx>
GnssUbx::newInstance()
{
    // ALOGD("%s]:", __func__);

    // This is a workaround for GPS time synchronization problems.
#ifdef GNSS_V1_0_IMPL_UBX_M8_RESET_RELEASE
    //
    // powerOnModule() executes sysfs write() "out" operation to GNSS_RST
    // GPIO direction prior to GNSS_RST _high_ output operation.  It causes
    // unexpected GNSS_RST _low_ output glitch, and results in reset of
    // u-blox M8 GNSS receiver.
    //
    // Resetting M8 GNSS receiver clears its real-time clock (RTC) and
    // battery backed RAM (BBR).
    //
    // See also:
    // https://www.kernel.org/doc/Documentation/gpio/sysfs.txt
    //
    // In addition to this powerOnModule() implementation issue, Writing
    // "high" to GPIO direction doesn't work due to HAC22M hardware bug.
    // So powerOnModule() call is disabled.
    //
    // u-blox M8 reset release
    if (::powerOnModule() != 0) {
        ALOGE("u-blox M8 reset release failed (Cannot access GPIO)");
        return nullptr;
    }
#endif

    sp<GnssUbx> gnssUbx = new GnssUbx();
    if (gnssUbx == nullptr) {
        ALOGE("%s]: Cannot instantiate GnssUbx", __func__);
        return nullptr;
    }

    libgnssins::InsInput insInput{
        std::bind(std::mem_fn(&GnssUbx::gnssToNgpsCb), gnssUbx,
                  std::placeholders::_1, std::placeholders::_2, std::placeholders::_3)
    };

    libgnssins::InsReport insReport{
        std::bind(std::mem_fn(&GnssUbx::reportInsPositionCb), gnssUbx,
                  std::placeholders::_1),
        std::bind(std::mem_fn(&GnssUbx::reportGnssPositionCb), gnssUbx,
                  std::placeholders::_1)
    };

    sp<libgnssins::Batch> batch{};
    if (GnssIns::init(insInput, insReport, batch) != 0) {
        ALOGE("Cannot initialize GnssIns");
    }

    gnssUbx->setBatch(batch);

    return gnssUbx;
}

GnssUbx::GnssUbx() :
    mCurrentBuffer{nullptr}
{}

GnssUbx::~GnssUbx()
{
    if (mBatch != nullptr) {
        mBatch->disposeBuffer(&mCurrentBuffer);
    }
}

Return<bool>
GnssUbx::start()
{
    // ALOGW("%s]:", __func__);

    if (mBatch != nullptr) {
        ALOGW("%s]: submitMsg({libgnssins::MSG_ID_START, {}})", __func__);
        mBatch->submitMsg({libgnssins::MSG_ID_START, {}});
    }

    return ::hidl::Gnss::start();
}

Return<bool>
GnssUbx::stop()
{
    // ALOGW("%s]:", __func__);

    Return<bool> ret = ::hidl::Gnss::stop();
    ret.isOk();

    if (mBatch != nullptr) {
        ALOGW("%s]: submitMsg({libgnssins::MSG_ID_STOP, {}})", __func__);
        mBatch->submitMsg({libgnssins::MSG_ID_STOP, {}});
    }

    return ret;
}

Return<bool>
GnssUbx::setPositionMode(
    IGnss::GnssPositionMode mode, IGnss::GnssPositionRecurrence /* recurrence */,
    uint32_t /* minIntervalMs */, uint32_t /* preferredAccuracyMeters */,
    uint32_t /* preferredTimeMs */)
{
    // ALOGD("%s]:"
    //       " mode=%" PRIu8 " recurrence=%" PRIu32
    //       " minIntervalMs=%" PRIu32 " preferredAccuracyMeters=%" PRIu32 " preferredTimeMs=%" PRIu32,
    //       __func__,
    //       mode, recurrence,
    //       minIntervalMs, preferredAccuracyMeters, preferredTimeMs);

    return ::hidl::Gnss::setPositionMode(
        mode, IGnss::GnssPositionRecurrence::RECURRENCE_PERIODIC,
        1000, 0, 0);
}

void
GnssUbx::reportYearOfHw(uint16_t yearOfHw)
{
    // ALOGD("%s]:", __func__);

    ::hidl::Gnss::reportYearOfHw(yearOfHw);
}

void
GnssUbx::reportStatus(::ublox::EStatus status)
{
    // ALOGD("%s]:", __func__);

    ::hidl::Gnss::reportStatus(status);
}

void
GnssUbx::reportLocation(const ::ublox::SLocation& /* location */)
{
    // do nothing.

    // ALOGD("%s]: %" PRId64 ": (%d)latitudeDegrees=%lf", __func__,
    //       location.timestamp,
    //       location.latitudeDegrees.isValid, location.latitudeDegrees.value);
    // ALOGD("%s]: %" PRId64 ": (%d)longitudeDegrees=%lf", __func__,
    //       location.timestamp,
    //       location.longitudeDegrees.isValid, location.longitudeDegrees.value);
    // ALOGD("%s]: %" PRId64 ": (%d)altitudeMeters=%lf", __func__,
    //       location.timestamp,
    //       location.altitudeMeters.isValid, location.altitudeMeters.value);
    // ALOGD("%s]: %" PRId64 ": (%d)speedMetersPerSec=%f", __func__,
    //       location.timestamp,
    //       location.speedMetersPerSec.isValid, location.speedMetersPerSec.value);
    // ALOGD("%s]: %" PRId64 ": (%d)bearingDegrees=%f", __func__,
    //       location.timestamp,
    //       location.bearingDegrees.isValid, location.bearingDegrees.value);
    // ALOGD("%s]: %" PRId64 ": (%d)horizontalAccuracyMeters=%f", __func__,
    //       location.timestamp,
    //       location.horizontalAccuracyMeters.isValid, location.horizontalAccuracyMeters.value);
    // ALOGD("%s]: %" PRId64 ": (%d)verticalAccuracyMeters=%f", __func__,
    //       location.timestamp,
    //       location.verticalAccuracyMeters.isValid, location.verticalAccuracyMeters.value);
    // ALOGD("%s]: %" PRId64 ": (%d)speedAccuracyMetersPerSecond=%f", __func__,
    //       location.timestamp,
    //       location.speedAccuracyMetersPerSecond.isValid, location.speedAccuracyMetersPerSecond.value);
    // ALOGD("%s]: %" PRId64 ": (%d)bearingAccuracyDegrees=%f", __func__,
    //       location.timestamp,
    //       location.bearingAccuracyDegrees.isValid, location.bearingAccuracyDegrees.value);
}

void
GnssUbx::reportNmea(::ublox::timestamp_t timestamp, const std::string& nmea)
{
    // ALOGD("%s]: %" PRId64 ": %s", __func__,
    //       timestamp, nmea.c_str());

    ::hidl::Gnss::reportNmea(timestamp, nmea);

    if (strncmp((char*)(&nmea.data()[3]), "ZDA", 3) == 0) {
        CAndroidDatabase* db = CAndroidDatabase::getInstance();

        uint32_t flags{};

        int64_t timestamp{};
        TIMESTAMP tsUtc{};
        if (db->GetOutput(CDatabase::DATA_UTC_TIMESTAMP, tsUtc)) {
            flags |= POS_TIMESTAMP_BIT;
            timestamp = db->GetGpsUtcTime();
        }

        // TIMESTAMP ts{};
        // GetOutput(DATA_LASTGOOD_TIMESTAMP, ts);

        double latitudeDegrees{};
        if (db->GetOutput(CDatabase::DATA_LASTGOOD_LATITUDE_DEGREES, latitudeDegrees)) {
            flags |= POS_LATITUDE_BIT;
        }
        double longitudeDegrees{};
        if (db->GetOutput(CDatabase::DATA_LASTGOOD_LONGITUDE_DEGREES, longitudeDegrees)) {
            flags |= POS_LONGITUDE_BIT;
        }
        double altitudeMeters{};
        if (db->GetOutput(CDatabase::DATA_LASTGOOD_ALTITUDE_ELLIPSOID_METERS, altitudeMeters)) {
            flags |= POS_ALTITUDE_BIT;
        }
        double altitudeSeaLevelMeters{};
        if (db->GetOutput(CDatabase::DATA_ALTITUDE_SEALEVEL_METERS, altitudeSeaLevelMeters)) {
            flags |= POS_ALTITUDE_SEA_LEVEL_BIT;
        }
        float speedMetersPerSec{};
        if (db->GetOutput(CDatabase::DATA_SPEED_KNOTS, speedMetersPerSec)) {
            flags |= POS_SPEED_BIT;
            speedMetersPerSec *= (1.852f / 3.6f);
        }
        float bearingDegrees{};
        if (db->GetOutput(CDatabase::DATA_TRUE_HEADING_DEGREES, bearingDegrees)) {
            flags |= POS_BEARING_BIT;
        }
        float horizontalAccuracyMeters{};
        if (db->GetOutput(CDatabase::DATA_LASTGOOD_ERROR_RADIUS_METERS, horizontalAccuracyMeters)) {
            flags |= POS_HORIZONTAL_ACCURACY_BIT;
        }
        float verticalAccuracyMeters{};
        if (db->GetOutput(CDatabase::DATA_UBX_ACCURACY_VERTICAL_M, verticalAccuracyMeters)) {
            flags |= POS_VERTICAL_ACCURACY_BIT;
        }
        float speedAccuracyMetersPerSecond{};
        if (db->GetOutput(CDatabase::DATA_UBX_ACCURACY_SPEED_MPS, speedAccuracyMetersPerSecond)) {
            flags |= POS_SPEED_ACCURACY_BIT;
        }
        float bearingAccuracyDegrees{};
        if (db->GetOutput(CDatabase::DATA_UBX_ACCURACY_HEADING_DEG, bearingAccuracyDegrees)) {
            flags |= POS_BEARING_ACCURACY_BIT;
        }
        double pdop{};
        if (db->GetOutput(CDatabase::DATA_POSITION_DILUTION_OF_PRECISION, pdop)) {
            flags |= POS_PDOP_BIT;
        }
        double hdop{};
        if (db->GetOutput(CDatabase::DATA_HORIZONAL_DILUTION_OF_PRECISION, hdop)) {
            flags |= POS_HDOP_BIT;
        }
        double vdop{};
        if (db->GetOutput(CDatabase::DATA_VERTICAL_DILUTION_OF_PRECISION, vdop)) {
            flags |= POS_VDOP_BIT;
        }

        int inView{};
        int usedInFix{};
        db->GetOutput(CDatabase::DATA_SATELLITES_IN_VIEW, inView);
        if (db->GetOutput(CDatabase::DATA_SATELLITES_USED_COUNT, usedInFix)) {
            flags |= POS_USED_IN_FIX_BIT;
        }

        // ALOGD("%s]: DATA_SATELLITES_USED_COUNT=%d DATA_SATELLITES_IN_VIEW=%d ", __func__,
        //       usedInFix, inView);

        if (mCurrentBuffer == nullptr) {
            return;
        }

        BufferGnss::PoolT& pool = mCurrentBuffer->pool;
        BufferGnss::QueueT& queue = mCurrentBuffer->queue;

        BufferGnss* nextBuffer = nullptr;

        ssize_t count = 0;
        EventGnss* gnss = nullptr;
        if (pool.allocate(&gnss, EventGnss{}) < 0) {
            ALOGE("%s]: pool.allocate(&gnss): -ENOMEM", __func__);
        } else {
            gnss->timeNs = libgnssins::clockBootTimeNs();
            gnss->type = libgnssins::EventGnssType::POSITIONING;
            gnss->u.pos.flags = flags;
            gnss->u.pos.timestamp = timestamp;
            gnss->u.pos.latitudeDegrees = latitudeDegrees;
            gnss->u.pos.longitudeDegrees = longitudeDegrees;
            gnss->u.pos.altitudeMeters = altitudeMeters;
            gnss->u.pos.altitudeSeaLevelMeters = altitudeSeaLevelMeters;
            gnss->u.pos.speedMetersPerSec = speedMetersPerSec;
            gnss->u.pos.bearingDegrees = bearingDegrees;
            gnss->u.pos.horizontalAccuracyMeters = horizontalAccuracyMeters;
            gnss->u.pos.verticalAccuracyMeters = verticalAccuracyMeters;
            gnss->u.pos.speedAccuracyMetersPerSecond = speedAccuracyMetersPerSecond;
            gnss->u.pos.bearingAccuracyDegrees = bearingAccuracyDegrees;
            gnss->u.pos.pdop = pdop;
            gnss->u.pos.hdop = hdop;
            gnss->u.pos.vdop = vdop;
            gnss->u.pos.usedInFix = usedInFix;
            gnss->u.pos.year = tsUtc.wYear;
            gnss->u.pos.month = tsUtc.wMonth;
            gnss->u.pos.day = tsUtc.wDay;
            gnss->u.pos.hour = tsUtc.wHour;
            gnss->u.pos.minute = tsUtc.wMinute;
            gnss->u.pos.microseconds = tsUtc.lMicroseconds;
            count = queue.sendBuffer(gnss);
        }

        if (count < 1) {
            ALOGE("%s]: queue.sendBuffer(&gnss): count=%zd",
                  __func__, count);
            pool.deallocate(&gnss);
        } else {
            count = mBatch->submitBuffer(mCurrentBuffer, &nextBuffer);
            if (count < 1) {
                ALOGE("%s]: mBatch->submitBuffer: count=%zd",
                      __func__, count);
                mCurrentBuffer->clear();
            } else {
                mCurrentBuffer = nextBuffer;
            }
        }
    }
}

void
GnssUbx::requestUtcTime()
{
    // ALOGD("%s]:", __func__);

    ::hidl::Gnss::requestUtcTime();
}

void
GnssUbx::reportSvStatus(const ::ublox::SGnssSvStatus& svInfo)
{
    // ALOGD("%s]:", __func__);

    // ::CAndroidDatabase* pDatabase = ::CAndroidDatabase::getInstance();
    ::hidl::Gnss::reportSvStatus(svInfo);
}

static void
toNGPS(const EventGnss& gnss, NGPSData& ngps, GnssInsLocation& noInsPosition)
{
    const GnssPositioning& pos = gnss.u.pos;

    noInsPosition = {};

    if (pos.flags & POS_TIMESTAMP_BIT) {
        ngps.bDataStatus = NSENSOR_GPS_DATA_STATUS_TIME_STAMP_VALID;
        ngps.time_stat = 2;
        ngps.year = static_cast<uint8_t>(pos.year % 100); // 2 digit year
        ngps.month = static_cast<uint8_t>(pos.month);
        ngps.date = static_cast<uint8_t>(pos.day);
        ngps.hour = static_cast<uint8_t>(pos.hour);
        ngps.minute = static_cast<uint8_t>(pos.minute);
        ngps.second = static_cast<uint8_t>(1e-6f * pos.microseconds);

        noInsPosition.base.timestamp = pos.timestamp;
    }

    ngps.dwTimeStamp = static_cast<DWORD>(gnss.timeNs / 1000000.0);

    ngps.type = MELCO_GPS;

    if ((pos.flags & (POS_LATITUDE_BIT | POS_LONGITUDE_BIT))
        == (POS_LATITUDE_BIT | POS_LONGITUDE_BIT)) {
        ngps.lon = static_cast<int32_t>(pos.longitudeDegrees * 3600.0 * 1000.0);
        ngps.lat = static_cast<int32_t>(pos.latitudeDegrees * 3600.0 * 1000.0);

        noInsPosition.base.gnssLocationFlags |= GnssLocationFlags::HAS_LAT_LONG;
        noInsPosition.base.latitudeDegrees = pos.latitudeDegrees;
        noInsPosition.base.longitudeDegrees = pos.longitudeDegrees;
    }

    if (pos.flags & POS_BEARING_BIT) {
        ngps.dir = static_cast<short>(pos.bearingDegrees * 10.0f);

        noInsPosition.base.gnssLocationFlags |= GnssLocationFlags::HAS_BEARING;
        noInsPosition.base.bearingDegrees = pos.bearingDegrees;
    }

    if (pos.flags & POS_ALTITUDE_SEA_LEVEL_BIT) {
        ngps.high = static_cast<short>(pos.altitudeSeaLevelMeters);
        ngps.lHeightCm = static_cast<int32_t>(pos.altitudeSeaLevelMeters * 100.0f);
    }

    if (pos.flags & POS_ALTITUDE_BIT) {
        ngps.sEllipsoidHeight = static_cast<short>(pos.altitudeMeters);
        ngps.lEllipsoidHeightCm = static_cast<int32_t>(pos.altitudeMeters * 100.0);

        noInsPosition.base.gnssLocationFlags |= GnssLocationFlags::HAS_ALTITUDE;
        noInsPosition.base.bearingDegrees = pos.altitudeMeters;
    }

    if (pos.flags & POS_SPEED_BIT) {
        ngps.vel = static_cast<short>(pos.speedMetersPerSec * 100.0f);

        noInsPosition.base.gnssLocationFlags |= GnssLocationFlags::HAS_SPEED;
        noInsPosition.base.bearingDegrees = pos.speedMetersPerSec;
    }

    if (pos.flags & POS_HORIZONTAL_ACCURACY_BIT) {
        noInsPosition.base.gnssLocationFlags |= GnssLocationFlags::HAS_HORIZONTAL_ACCURACY;
        noInsPosition.base.horizontalAccuracyMeters = pos.horizontalAccuracyMeters;
    }
    if (pos.flags & POS_VERTICAL_ACCURACY_BIT) {
        noInsPosition.base.gnssLocationFlags |= GnssLocationFlags::HAS_VERTICAL_ACCURACY;
        noInsPosition.base.verticalAccuracyMeters = pos.verticalAccuracyMeters;
    }
    if (pos.flags & POS_SPEED_ACCURACY_BIT) {
        noInsPosition.base.gnssLocationFlags |= GnssLocationFlags::HAS_SPEED_ACCURACY;
        noInsPosition.base.speedAccuracyMetersPerSecond = pos.speedAccuracyMetersPerSecond;
    }
    if (pos.flags & POS_BEARING_ACCURACY_BIT) {
        noInsPosition.base.gnssLocationFlags |= GnssLocationFlags::HAS_BEARING_ACCURACY;
        noInsPosition.base.bearingAccuracyDegrees = pos.bearingAccuracyDegrees;
    }
    noInsPosition.base.timestamp = pos.timestamp;

    ngps.sVerticalVel = NSENSOR_GPS_VERTICAL_VEL_INVALID;

    if (pos.flags & POS_PDOP_BIT) {
        ngps.pdop = static_cast<short>(pos.pdop * 10.0f);
    }
    if (pos.flags & POS_HDOP_BIT) {
        ngps.hdop = static_cast<short>(pos.hdop * 10.0f);
    }
    if (pos.flags & POS_VDOP_BIT) {
        ngps.vdop = static_cast<short>(pos.vdop * 10.0f);
    }

    if (pos.flags & POS_USED_IN_FIX_BIT) {
        if (pos.usedInFix < 3) {
            ngps.status = NSENSOR_POSDIM_NG;
        } else if (pos.usedInFix == 3) {
            ngps.status = NSENSOR_POSDIM_2D;
        } else {
            ngps.status = NSENSOR_POSDIM_3D;
        }
        ngps.used_num = pos.usedInFix;
    }

}

int
GnssUbx::gnssToNgpsCb(
    void* buffer, NGPSData& ngps, GnssInsLocation& noInsPosition)
{
    if (buffer == nullptr) {
        return -EINVAL;
    }

    BufferGnss::QueueT& queue = reinterpret_cast<BufferGnss*>(buffer)->queue;
    BufferGnss::PoolT& pool = reinterpret_cast<BufferGnss*>(buffer)->pool;

    EventGnss* gnss = nullptr;
    while (queue.receiveBuffer(&gnss) >= 0) {
        toNGPS(*gnss, ngps, noInsPosition);
        pool.deallocate(&gnss);
    }

    return 0;
}

void
GnssUbx::reportInsPositionCb(const GnssInsLocation& insPosition)
{
    // ALOGW("%s]:", __func__);

    CAndroidDatabase* db = CAndroidDatabase::getInstance();
    timestamp_t timestamp = db->GetGpsUtcTime();
    if (timestamp == 0) {
        timestamp = insPosition.base.timestamp;
    }
    double altitudeMeters{};
    bool altitudeMetersValid = db->GetOutput(
        CDatabase::DATA_LASTGOOD_ALTITUDE_ELLIPSOID_METERS,
        altitudeMeters);
    float horizontalAccuracyMeters{};
    bool horizontalAccuracyMetersValid = db->GetOutput(
        CDatabase::DATA_LASTGOOD_ERROR_RADIUS_METERS,
        horizontalAccuracyMeters);
    if (horizontalAccuracyMetersValid) {
        horizontalAccuracyMeters = std::min(
            horizontalAccuracyMeters,
            insPosition.base.horizontalAccuracyMeters);
    }
    horizontalAccuracyMetersValid = true;  // dead-reckoned value is available
    float verticalAccuracyMeters{};
    bool verticalAccuracyMetersValid = db->GetOutput(
        CDatabase::DATA_UBX_ACCURACY_VERTICAL_M,
        verticalAccuracyMeters);
    float speedAccuracyMetersPerSecond{};
    bool speedAccuracyMetersPerSecondValid = db->GetOutput(
        CDatabase::DATA_UBX_ACCURACY_SPEED_MPS,
        speedAccuracyMetersPerSecond);
    float bearingAccuracyDegrees{};
    bool bearingAccuracyDegreesValid = db->GetOutput(
        CDatabase::DATA_UBX_ACCURACY_HEADING_DEG,
        bearingAccuracyDegrees);
    if (bearingAccuracyDegreesValid) {
        bearingAccuracyDegrees = std::min(
            bearingAccuracyDegrees,
            insPosition.base.bearingDegrees);
    }
    bearingAccuracyDegreesValid = true;  // dead-reckoned value is available
    ::hidl::Gnss::reportLocation({
            {true, insPosition.base.latitudeDegrees},
            {true, insPosition.base.longitudeDegrees},
            {altitudeMetersValid, altitudeMeters},
            {true, insPosition.base.speedMetersPerSec},
            {true, insPosition.base.bearingDegrees},
            {horizontalAccuracyMetersValid, horizontalAccuracyMeters},
            {verticalAccuracyMetersValid, verticalAccuracyMeters},
            {speedAccuracyMetersPerSecondValid, speedAccuracyMetersPerSecond},
            {bearingAccuracyDegreesValid, bearingAccuracyDegrees},
            timestamp,
        });
}

void
GnssUbx::reportGnssPositionCb(const GnssInsLocation& noInsPosition)
{
    // ALOGW("%s]:", __func__);

    ::hidl::Gnss::reportLocation({
            {(noInsPosition.base.gnssLocationFlags & GnssLocationFlags::HAS_LAT_LONG) != 0,
             noInsPosition.base.latitudeDegrees},
            {(noInsPosition.base.gnssLocationFlags & GnssLocationFlags::HAS_LAT_LONG) != 0,
             noInsPosition.base.longitudeDegrees},
            {(noInsPosition.base.gnssLocationFlags & GnssLocationFlags::HAS_ALTITUDE) != 0,
             noInsPosition.base.altitudeMeters},
            {(noInsPosition.base.gnssLocationFlags & GnssLocationFlags::HAS_SPEED) != 0,
             noInsPosition.base.speedMetersPerSec},
            {(noInsPosition.base.gnssLocationFlags & GnssLocationFlags::HAS_BEARING) != 0,
             noInsPosition.base.bearingDegrees},
            {(noInsPosition.base.gnssLocationFlags & GnssLocationFlags::HAS_HORIZONTAL_ACCURACY) != 0,
             noInsPosition.base.horizontalAccuracyMeters},
            {(noInsPosition.base.gnssLocationFlags & GnssLocationFlags::HAS_VERTICAL_ACCURACY) != 0,
             noInsPosition.base.verticalAccuracyMeters},
            {(noInsPosition.base.gnssLocationFlags & GnssLocationFlags::HAS_SPEED_ACCURACY) != 0,
             noInsPosition.base.speedAccuracyMetersPerSecond},
            {(noInsPosition.base.gnssLocationFlags & GnssLocationFlags::HAS_BEARING_ACCURACY) != 0,
             noInsPosition.base.bearingAccuracyDegrees},
            noInsPosition.base.timestamp
        });
};

}  // namespace ubx
}  // namespace implementation
}  // namespace V1_0
}  // namespace gnss
}  // namespace hardware
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace vendor
