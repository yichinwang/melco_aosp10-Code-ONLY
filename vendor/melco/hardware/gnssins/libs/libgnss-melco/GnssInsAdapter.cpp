// -*- C++ -*-
/*
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "LocSvcMe_GnssInsAdapter"

#include "GnssInsAdapter.h"

#include <sys/types.h>
#include <sys/time.h>

#include <android/hardware/gnss/1.0/types.h>
#include <vendor/mitsubishielectric/ahu/hardware/gnss/1.0/types.h>

#include <log_util.h>

namespace libgnssmelco {

using ::android::hardware::gnss::V1_0::GnssLocation;
using ::android::hardware::gnss::V1_0::GnssLocationFlags;
using ::vendor::mitsubishielectric::ahu::hardware::gnss::V1_0::GnssInsLocation;
using ::vendor::mitsubishielectric::ahu::hardware::gnss::V1_0::GnssInsLocationFlags;
using ::vendor::mitsubishielectric::ahu::hardware::gnss::V1_0::NmeaGgaFixQuality;
using ::vendor::mitsubishielectric::ahu::hardware::gnss::V1_0::NmeaRmcStatus;

using ::android::hardware::Return;

GnssInsAdapter::GnssInsAdapter(const ::android::sp<libgnssins::Batch>& batch) :
    mBatch(batch),
    mCurrentBuffer(nullptr),
    mPositioningInvalidate(false)
{
    LOC_LOGD("%s]: Constructor %p", __func__, this);

    initMutex(&mMutex);

    if (mBatch != nullptr) {
        mBatch->submitBuffer(nullptr, &mCurrentBuffer,
                             libgnssins::SUBMIT_CLEAR_PENDING_BUFFERS_BIT);
    }
}

GnssInsAdapter::~GnssInsAdapter()
{
    LOC_LOGD("%s]: Destructor", __func__);

    int ret = 0;

    ret = pthread_mutex_lock(&mMutex);
    if (ret != 0) {
        LOC_LOGE("%s]: pthread_mutex_lock: error: %d", __func__, ret);
    }

    if (mBatch != nullptr) {
        mBatch->disposeBuffer(&mCurrentBuffer);
    }

    pthread_mutex_unlock(&mMutex);

    pthread_mutex_destroy(&mMutex);
}

::android::hardware::Return<bool>
GnssInsAdapter::setGnssInsCallback(
    const ::android::sp<IGnssInsCallback>& callback, uint64_t cookie)
{
    LOC_LOGD("%s]: client %p", __func__, callback.get());

    sendMsg(new MsgSetGnssInsCallback(*this, callback, cookie));

    return true;
}

uint32_t
GnssInsAdapter::startTrackingInsCommand(
    LocationAPI* client, TrackingOptions& options)
{
    LOC_LOGD("%s]: client %p:"
             " minInterval=%" PRIu32 " minDistance=%" PRIu32
             " mode=%" PRIu32 " powerMode=%" PRIu32 " tbm=%" PRIu32,
             __func__, client,
             options.minInterval, options.minDistance,
             options.mode, options.powerMode, options.tbm);

    auto opt = trackingOptions(options);
    return ::GnssAdapter::startTrackingCommand(client, opt);
}

void
GnssInsAdapter::updateTrackingOptionsInsCommand(
    LocationAPI* client, uint32_t id, TrackingOptions& options)
{
    LOC_LOGD("%s]: client %p: id=%" PRIu32
             " minInterval=%" PRIu32 " minDistance=%" PRIu32
             " mode=%" PRIu32 " powerMode=%" PRIu32 " tbm=%" PRIu32,
             __func__, client, id,
             options.minInterval, options.minDistance,
             options.mode, options.powerMode, options.tbm);

    auto opt = trackingOptions(options);
    ::GnssAdapter::updateTrackingOptionsCommand(client, id, opt);
}

void
GnssInsAdapter::startTimeBasedTracking(
    LocationAPI* client, uint32_t sessionId, const TrackingOptions& trackingOptions)
{
    LOC_LOGD("%s]: client %p: sessionId=%" PRIu32
             " minInterval=%" PRIu32 " minDistance=%" PRIu32
             " mode=%" PRIu32 " powerMode=%" PRIu32 " tbm=%" PRIu32,
             __func__, client, sessionId,
             trackingOptions.minInterval, trackingOptions.minDistance,
             trackingOptions.mode, trackingOptions.powerMode, trackingOptions.tbm);

    if (mBatch != nullptr) {
        mBatch->submitMsg({libgnssins::MSG_ID_START, {}});
    }

    return ::GnssAdapter::startTimeBasedTracking(client, sessionId, trackingOptions);
}

void
GnssInsAdapter::stopTracking(LocationAPI* client, uint32_t id)
{
    LOC_LOGD("%s]: client %p: id=%" PRIu32,
             __func__, client, id);

    ::GnssAdapter::stopTracking(client, id);

    if (mBatch != nullptr) {
        mBatch->submitMsg({libgnssins::MSG_ID_STOP, {}});
    }
}

#if 1

void
GnssInsAdapter::reportPositionEvent(
    const UlpLocation& ulpLocation,
    const GpsLocationExtended& locationExtended,
    enum loc_sess_status status,
    LocPosTechMask techMask,
    GnssDataNotification* pDataNotify,
    int msInWeek)
{
    // this position is from QMI LOC API, then send report to engine hub
    // also, send out SPE fix promptly to the clients that have registered
    // with SPE report
    LOC_LOGD("%s]: eng type: %d, unpro %d, sess status %d",
             __func__,
             locationExtended.locOutputEngType, ulpLocation.unpropagatedPosition,
             status);

    if (true == initEngHubProxy()){
        ::GnssAdapter::reportToEngHub(ulpLocation, locationExtended, status);
        return;
    }

    // unpropagated report: is only for engine hub to consume and no need
    // to send out to the clients
    if (true == ulpLocation.unpropagatedPosition) {
        return;
    }

    int ret = 0;

    ret = pthread_mutex_lock(&mMutex);
    if (ret != 0) {
        LOC_LOGE("%s]: pthread_mutex_lock: error: %d", __func__, ret);
    }

    if (mCurrentBuffer == nullptr) {
        LOC_LOGE("%s]: (mCurrentBuffer == nullptr)", __func__);
        pthread_mutex_unlock(&mMutex);
        ::GnssAdapter::reportPositionEvent(ulpLocation, locationExtended,
                                           status, techMask, pDataNotify, msInWeek);
        return;
    }

    BufferGnss::PoolT& pool = mCurrentBuffer->pool;
    BufferGnss::QueueT& queue = mCurrentBuffer->queue;

    BufferGnss* nextBuffer = nullptr;

    ssize_t count = 0;
    EventGnss* gnss = nullptr;
    if (pool.allocate(&gnss, EventGnss{}) < 0) {
        LOC_LOGE("%s]: pool.allocate(&gnss): -ENOMEM", __func__);
    } else {
        gnss->timeNs = libgnssins::clockBootTimeNs();
        gnss->type = libgnssins::EventGnssType::POSITIONING;
        gnss->u.pos.location = ulpLocation;
        gnss->u.pos.locationExtended = locationExtended;
        gnss->u.pos.status = status;
        gnss->u.pos.technologyMask = techMask;
        gnss->u.pos.pDataNotify = pDataNotify;
        gnss->u.pos.msInWeek = msInWeek;
        count = queue.sendBuffer(gnss);
    }

    if (count < 1) {
        LOC_LOGE("%s]: queue.sendBuffer(&gnss): count=%zd",
                 __func__, count);
        pool.deallocate(&gnss);
    } else {
        count = mBatch->submitBuffer(mCurrentBuffer, &nextBuffer);
        if (count < 1) {
            LOC_LOGE("%s]: mBatch->submitBuffer: count=%zd",
                     __func__, count);
            mCurrentBuffer->clear();
        } else {
            mCurrentBuffer = nextBuffer;
        }
    }

    pthread_mutex_unlock(&mMutex);
}

#else

void
GnssInsAdapter::reportPositionEvent(
    const UlpLocation& ulpLocation,
    const GpsLocationExtended& locationExtended,
    enum loc_sess_status status,
    LocPosTechMask techMask,
    GnssDataNotification* pDataNotify,
    int msInWeek)
{
    ::GnssAdapter::reportPositionEvent(ulpLocation, locationExtended,
                                       status, techMask, pDataNotify, msInWeek);
}

#endif

void
GnssInsAdapter::invalidatePositioning(
    const GnssPositioning& positioning)
{
    mPositioningLatest = positioning;
    mPositioningInvalidate = true;
}

void
GnssInsAdapter::emitReportPosition(
    const GnssInsLocation& insPosition,
    LocPosTechMask technologyMask)
{
    if (mPositioningInvalidate) {
        mPositioning = mPositioningLatest;
        mPositioningLatest = {};
        mPositioningInvalidate = false;
    }

    const UlpLocation& ulpLocation = mPositioning.location;
    const GpsLocationExtended& locationExtended = mPositioning.locationExtended;
    const loc_sess_status status = mPositioning.status;
    const LocPosTechMask techMask = mPositioning.technologyMask | technologyMask;
    GnssDataNotification* const pDataNotify = mPositioning.pDataNotify;
    const int msInWeek = mPositioning.msInWeek;

    LOC_LOGD("%s]: status %u", __func__, status);

    LOC_LOGI("%s]: "
             " LocatorLib: latitude=%lf longitude=%lf speed=%f heading=%f"
             " horizontalAcc=%f headingAcc=%f",
             __func__,
             insPosition.base.latitudeDegrees,
             insPosition.base.longitudeDegrees,
             insPosition.base.speedMetersPerSec,
             insPosition.headingDegrees,
             insPosition.base.horizontalAccuracyMeters,
             insPosition.base.bearingAccuracyDegrees);

    LOC_LOGI("%s]: "
             " GNSS:       latitude=%lf longitude=%lf speed=%f bearing=%f"
             " horizontalAcc=%f bearingAcc=%f",
             __func__,
             ulpLocation.gpsLocation.latitude,
             ulpLocation.gpsLocation.longitude,
             ulpLocation.gpsLocation.speed,
             ulpLocation.gpsLocation.bearing,
             ulpLocation.gpsLocation.accuracy,
             locationExtended.bearing_unc);

    struct MsgReportPosition : public LocMsg {
        GnssInsAdapter& mAdapter;
        const GnssInsLocation mInsPosition;
        const UlpLocation mUlpLocation;
        const GpsLocationExtended mLocationExtended;
        loc_sess_status mStatus;
        LocPosTechMask mTechMask;
        GnssDataNotification mDataNotify;
        int mMsInWeek;
        bool mbIsDataValid;
        inline MsgReportPosition(GnssInsAdapter& adapter,
                                 const GnssInsLocation& insPosition,
                                 const UlpLocation& ulpLocation,
                                 const GpsLocationExtended& locationExtended,
                                 loc_sess_status status,
                                 LocPosTechMask techMask,
                                 GnssDataNotification* pDataNotify,
                                 int msInWeek) :
            LocMsg(),
            mAdapter(adapter),
            mInsPosition(insPosition),
            mUlpLocation(ulpLocation),
            mLocationExtended(locationExtended),
            mStatus(status),
            mTechMask(techMask),
            mMsInWeek(msInWeek) {
                if (pDataNotify != nullptr) {
                    mDataNotify = *pDataNotify;
                    mbIsDataValid = true;
                } else {
                    mbIsDataValid = false;
                }
        }
        inline virtual void proc() const {
            // extract bug report info - this returns true if consumed by systemstatus
#ifdef LIBGNSSMELCO_FOR_AOSP
            SystemStatus* s = LocDualContext::getSystemStatus();
#else
            SystemStatus* s = mAdapter.getSystemStatus();
#endif
            if ((nullptr != s) && (LOC_SESS_SUCCESS == mStatus)){
                s->eventPosition(mUlpLocation, mLocationExtended);
            }
            mAdapter.reportPosition(
                mInsPosition, mUlpLocation, mLocationExtended, mStatus, mTechMask);
            if (true == mbIsDataValid) {
                if (-1 != mMsInWeek) {
                    mAdapter.getDataInformation((GnssDataNotification&)mDataNotify,
                                                mMsInWeek);
                }
                mAdapter.reportData((GnssDataNotification&)mDataNotify);
            }
        }
    };

    ::GnssAdapter::sendMsg(new MsgReportPosition(
                               *this, insPosition, ulpLocation, locationExtended,
                               status, techMask,
                               pDataNotify, msInWeek));
}

void
GnssInsAdapter::reportPosition(
    const GnssInsLocation& insPosition,
    const UlpLocation& ulpLocation,
    const GpsLocationExtended& locationExtended,
    loc_sess_status status,
    LocPosTechMask techMask)
{
    bool reportToGnssClient = needReportForGnssClient(ulpLocation, status, techMask);
    bool reportToFlpClient = needReportForFlpClient(status, techMask);

    auto ulpLocationIns = ulpLocation;
    auto locationExtendedIns = locationExtended;
    {
        //
        // See also:
        // frameworks/base/location/java/android/location/Location.java
        //   Location#isComplete()
        // frameworks/base/services/core/java/com/android/server/LocationManagerService.java
        //   LocationManagerService#reportLocation()
        //
        auto& gpsLocation = ulpLocationIns.gpsLocation;
        auto& position = insPosition.base;
        if (position.gnssLocationFlags & GnssLocationFlags::HAS_LAT_LONG) {
            gpsLocation.flags |= LOC_GPS_LOCATION_HAS_LAT_LONG;
            gpsLocation.latitude = position.latitudeDegrees;
            gpsLocation.longitude = position.longitudeDegrees;
        }
        if (position.gnssLocationFlags & GnssLocationFlags::HAS_SPEED) {
            gpsLocation.flags |= LOC_GPS_LOCATION_HAS_SPEED;
            gpsLocation.speed = position.speedMetersPerSec;
        }
        if (position.gnssLocationFlags & GnssLocationFlags::HAS_BEARING) {
            gpsLocation.flags |= LOC_GPS_LOCATION_HAS_BEARING;
            gpsLocation.bearing = position.bearingDegrees;
        }
        if (position.gnssLocationFlags & GnssLocationFlags::HAS_HORIZONTAL_ACCURACY) {
            float better = position.horizontalAccuracyMeters;
            if (gpsLocation.flags & LOC_GPS_LOCATION_HAS_ACCURACY) {
                better = std::min(better, gpsLocation.accuracy);
            }
            gpsLocation.flags |= LOC_GPS_LOCATION_HAS_ACCURACY;
            gpsLocation.accuracy = better;
        }
        if (position.gnssLocationFlags & GnssLocationFlags::HAS_BEARING_ACCURACY) {
            float better = position.bearingAccuracyDegrees;
            if (locationExtendedIns.flags & GPS_LOCATION_EXTENDED_HAS_BEARING_UNC) {
                better = std::min(better, locationExtendedIns.bearing_unc);
            }
            locationExtendedIns.flags |= GPS_LOCATION_EXTENDED_HAS_BEARING_UNC;
            locationExtendedIns.bearing_unc = better;
        }
        if (gpsLocation.timestamp == 0) {
            gpsLocation.timestamp = position.timestamp;
        }
    }

    if (reportToGnssClient || reportToFlpClient) {
        ::GnssAdapter::reportTrackingPosition(
            ulpLocationIns, locationExtendedIns, status, techMask,
            reportToGnssClient, reportToFlpClient);
    }

    if (reportToGnssClient) {

        //
        // See also:
        // hardware/qcom/gps/android/location_api/LocationUtil.cpp
        //   convertGnssLocation()
        // hardware/qcom/gps/gnss/GnssAdapter.cpp
        //   GnssAdapter::convertLocation()
        //
        auto gnssInsLocation = insPosition;
        auto& gnssLocation = gnssInsLocation.base;
        if (ulpLocationIns.gpsLocation.flags & LOC_GPS_LOCATION_HAS_LAT_LONG) {
            gnssLocation.gnssLocationFlags |= GnssLocationFlags::HAS_LAT_LONG;
            gnssLocation.latitudeDegrees = ulpLocationIns.gpsLocation.latitude;
            gnssLocation.longitudeDegrees = ulpLocationIns.gpsLocation.longitude;
        }
        if (ulpLocationIns.gpsLocation.flags & LOC_GPS_LOCATION_HAS_ALTITUDE) {
            gnssLocation.gnssLocationFlags |= GnssLocationFlags::HAS_ALTITUDE;
            gnssLocation.altitudeMeters = ulpLocationIns.gpsLocation.altitude;
        }
        if (ulpLocationIns.gpsLocation.flags & LOC_GPS_LOCATION_HAS_SPEED) {
            gnssLocation.gnssLocationFlags |= GnssLocationFlags::HAS_SPEED;
            gnssLocation.speedMetersPerSec = ulpLocationIns.gpsLocation.speed;
        }
        if (ulpLocationIns.gpsLocation.flags & LOC_GPS_LOCATION_HAS_BEARING) {
            gnssLocation.gnssLocationFlags |= GnssLocationFlags::HAS_BEARING;
            gnssLocation.bearingDegrees = ulpLocationIns.gpsLocation.bearing;
        }
        if (ulpLocationIns.gpsLocation.flags & LOC_GPS_LOCATION_HAS_ACCURACY) {
            gnssLocation.gnssLocationFlags |= GnssLocationFlags::HAS_HORIZONTAL_ACCURACY;
            gnssLocation.horizontalAccuracyMeters = ulpLocationIns.gpsLocation.accuracy;
        }
        if (locationExtendedIns.flags & GPS_LOCATION_EXTENDED_HAS_VERT_UNC) {
            gnssLocation.gnssLocationFlags |= GnssLocationFlags::HAS_VERTICAL_ACCURACY;
            gnssLocation.verticalAccuracyMeters = locationExtendedIns.vert_unc;
        }
        if (locationExtendedIns.flags & GPS_LOCATION_EXTENDED_HAS_SPEED_UNC) {
            gnssLocation.gnssLocationFlags |= GnssLocationFlags::HAS_SPEED_ACCURACY;
            gnssLocation.speedAccuracyMetersPerSecond = locationExtendedIns.speed_unc;
        }
        if (locationExtendedIns.flags & GPS_LOCATION_EXTENDED_HAS_BEARING_UNC) {
            gnssLocation.gnssLocationFlags |= GnssLocationFlags::HAS_BEARING_ACCURACY;
            gnssLocation.bearingAccuracyDegrees = locationExtendedIns.bearing_unc;
        }
        gnssLocation.timestamp = ulpLocationIns.gpsLocation.timestamp;

        auto i = mGnssInsCallbacks.begin();
        while (i != mGnssInsCallbacks.end()) {
            const auto& cookie = i->first;
            const auto& callback = i->second;
            if (callback == nullptr) {
                LOC_LOGW("%s: IGnssInsCallback is nullptr: unregistered",
                         __func__);
                i = mGnssInsCallbacks.erase(i);
                continue;
            }
            auto ret = callback->gnssInsLocationCb(cookie, gnssInsLocation);
            if (ret.isDeadObject()) {
                LOC_LOGW("%s: IGnssInsCallback::gnssInsLocationCb: %s: unregistered",
                         __func__, ret.description().c_str());
                i = mGnssInsCallbacks.erase(i);
                continue;
            } else if (!ret.isOk()) {
                LOC_LOGE("%s: IGnssInsCallback::gnssInsLocationCb: %s",
                         __func__, ret.description().c_str());
            }
            ++i;
        }
    } else {
        LOC_LOGI("%s: not reported. Status: %d, techMask: %d, flags %d, accuracy %f",
                 __func__, (int)status, (int)techMask, (int)ulpLocationIns.gpsLocation.flags,
                 (float)ulpLocationIns.gpsLocation.accuracy);
    }

    // NMEA report is based on raw GNSS positioning information.
    ::GnssAdapter::reportTrackingPositionNmea(
        ulpLocation, locationExtended, status, reportToGnssClient);
}

static void
toNGPS(const EventGnss& gnss, NGPSData& ngps, GnssInsLocation& noInsPosition)
{
    const UlpLocation& ul = gnss.u.pos.location;
    const LocGpsLocation& l = gnss.u.pos.location.gpsLocation;
    const GpsLocationExtended& le = gnss.u.pos.locationExtended;

    // see also:
    // - LocGpsLocation
    //   hardware/qcom/gps/utils/loc_gps.h
    // - UlpLocation & GpsLocationExtended
    //   hardware/qcom/gps/utils/gps_extended_c.h
    // - LocApiV02::reportPosition()
    //   vendor/qcom/opensource/location/loc_api/loc_api_v02/LocApiV02.cpp
    // - loc_nmea_generate_pos()
    //   hardware/qcom/gps/utils/loc_nmea.cpp

    if (l.timestamp != 0) {
        ngps.bDataStatus = NSENSOR_GPS_DATA_STATUS_TIME_STAMP_VALID;
    }

    ngps.dwTimeStamp = static_cast<DWORD>(gnss.timeNs / 1000000.0);

    ngps.type = MELCO_GPS;

    if (l.flags & LOC_GPS_LOCATION_HAS_LAT_LONG) {
        ngps.lon = static_cast<int32_t>(l.longitude * 3600.0 * 1000.0);
        ngps.lat = static_cast<int32_t>(l.latitude * 3600.0 * 1000.0);
    }

    if (l.flags & LOC_GPS_LOCATION_HAS_BEARING) {
        ngps.dir = static_cast<short>(l.bearing * 10.0f);
    }

    if (le.flags & GPS_LOCATION_EXTENDED_HAS_ALTITUDE_MEAN_SEA_LEVEL) {
        ngps.high = static_cast<short>(le.altitudeMeanSeaLevel);
        ngps.lHeightCm = static_cast<int32_t>(le.altitudeMeanSeaLevel * 100.0f);
    }

    if (l.flags & LOC_GPS_LOCATION_HAS_ALTITUDE) {
        ngps.sEllipsoidHeight = static_cast<short>(l.altitude);
        ngps.lEllipsoidHeightCm = static_cast<int32_t>(l.altitude * 100.0);
    }

    if (l.flags & LOC_GPS_LOCATION_HAS_SPEED) {
        ngps.vel = static_cast<short>(l.speed * 100.0f);
    }

    ngps.sVerticalVel = NSENSOR_GPS_VERTICAL_VEL_INVALID;

    if (le.flags & GPS_LOCATION_EXTENDED_HAS_DOP) {
        // ngps.dop = ...;
        ngps.pdop = static_cast<short>(le.pdop * 10.0f);
        ngps.hdop = static_cast<short>(le.hdop * 10.0f);
        ngps.vdop = static_cast<short>(le.vdop * 10.0f);
    }

    if (l.timestamp != 0) {
        ngps.time_stat = 2;
    }

#ifdef GPS_LOCATION_EXTENDED_HAS_GPS_TIME
    if (le.flags & GPS_LOCATION_EXTENDED_HAS_GPS_TIME) {
        ngps.wWeekNum = le.gpsTime.gpsWeek;
        ngps.dwTow = le.gpsTime.gpsTimeOfWeekMs;
    }
#endif

    if (l.timestamp != 0) {
        time_t utcTime(l.timestamp / 1000);
        struct tm tmBuf{};
        struct tm* ptm = gmtime_r(&utcTime, &tmBuf);
        if (ptm != nullptr) {
            ngps.year = ptm->tm_year % 100; // 2 digit year
            ngps.month = ptm->tm_mon + 1; // tm_mon starts at zero
            ngps.date = ptm->tm_mday;
            ngps.hour = ptm->tm_hour;
            ngps.minute = ptm->tm_min;
            ngps.second = ptm->tm_sec;
        }
    }

#ifdef GPS_LOCATION_EXTENDED_HAS_LEAP_SECONDS
    if (le.flags & GPS_LOCATION_EXTENDED_HAS_LEAP_SECONDS) {
        ngps.sLeapSecond = le.leapSeconds;
    } else {
        ngps.sLeapSecond = NSENSOR_GPS_LEAP_SECOND_INVALID;
    }
#else
    ngps.sLeapSecond = NSENSOR_GPS_LEAP_SECOND_INVALID;
#endif

    ngps.blMultiPathFlg = FALSE;

    if (le.flags & GPS_LOCATION_EXTENDED_HAS_GNSS_SV_USED_DATA) {
        uint64_t svUsedIdsMask[] = {
            le.gnss_sv_used_ids.gps_sv_used_ids_mask,
            le.gnss_sv_used_ids.glo_sv_used_ids_mask,
            le.gnss_sv_used_ids.gal_sv_used_ids_mask,
            le.gnss_sv_used_ids.bds_sv_used_ids_mask,
            le.gnss_sv_used_ids.qzss_sv_used_ids_mask
        };

        uint8_t numSvUsed = 0;
        uint64_t* m = svUsedIdsMask;
        while (m < (svUsedIdsMask + 5)) {
            while ((*m) != 0) {
                numSvUsed += (*m) & 1;
                (*m) >>= 1;
            }
            ++m;
        }

        LOC_LOGD("%s]: numSvUsed=%u", __func__, numSvUsed);

        if (numSvUsed < 3) {
            ngps.status = NSENSOR_POSDIM_NG;
        } else if (numSvUsed == 3) {
            ngps.status = NSENSOR_POSDIM_2D;
        } else {
            ngps.status = NSENSOR_POSDIM_3D;
        }

        ngps.used_num = numSvUsed;
    }

    // GnssInsLocation for emitting
    // the positioning reports w/o dead-reckoning.

    noInsPosition.base.gnssLocationFlags = 0;
    noInsPosition.flags =
        GnssInsLocationFlags::HAS_NMEA_GGA_FIX_QUALITY |
        GnssInsLocationFlags::HAS_NMEA_RMC_STATUS;

    // See also: loc_nmea_generate_pos()
    auto& nmeaGgaFixQuality = noInsPosition.nmeaGgaFixQuality;
    if (!(l.flags & LOC_GPS_LOCATION_HAS_LAT_LONG)) {
        nmeaGgaFixQuality = NmeaGgaFixQuality::INVALID;
    } else if (le.navSolutionMask & LOC_NAV_MASK_SBAS_CORRECTION_IONO) {
        nmeaGgaFixQuality = NmeaGgaFixQuality::DGPS;
    } else if (le.tech_mask == LOC_POS_TECH_MASK_SENSORS) {
        nmeaGgaFixQuality = NmeaGgaFixQuality::ESTIMATED;
    } else {
        nmeaGgaFixQuality = NmeaGgaFixQuality::GPS;
    }

    // See also: loc_nmea_generate_pos()
    noInsPosition.nmeaRmcStatus = NmeaRmcStatus::V;
}

int
GnssInsAdapter::gnssToNgpsCb(
    void* buffer,
    NGPSData& ngps, GnssInsLocation& noInsPosition)
{
    if (buffer == nullptr) {
        return -EINVAL;
    }

    BufferGnss::QueueT& queue = reinterpret_cast<BufferGnss*>(buffer)->queue;
    BufferGnss::PoolT& pool = reinterpret_cast<BufferGnss*>(buffer)->pool;

    EventGnss* gnss = nullptr;
    while (queue.receiveBuffer(&gnss) >= 0) {
        const UlpLocation& l = gnss->u.pos.location;
        LOC_LOGD("%s]: gnss.timeNs=%" PRId64 ": type=%u: {%lf %lf %lf}", __func__,
                 gnss->timeNs, gnss->type,
                 l.gpsLocation.latitude, l.gpsLocation.longitude, l.gpsLocation.altitude);
        toNGPS(*gnss, ngps, noInsPosition);
        invalidatePositioning(gnss->u.pos);
        pool.deallocate(&gnss);
    }

    return 0;
}

int
GnssInsAdapter::initMutex(pthread_mutex_t* mutex)
{
    int ret = 0;

    pthread_mutexattr_t mutexattr;
    pthread_mutexattr_init(&mutexattr);
#if defined(__linux__) && defined(LIBGNSSINS_PTHREAD_MUTEX_ERRORCHECK_NP)
    pthread_mutexattr_settype(&mutexattr, PTHREAD_MUTEX_ERRORCHECK_NP);
#endif

    ret = pthread_mutex_init(mutex, &mutexattr);
    if (ret != 0) {
        LOC_LOGE("%s]: pthread_mutex_init: error: %d", __func__, ret);
    }

    pthread_mutexattr_destroy(&mutexattr);

    return ret;
}

}  // namespace libgnssmelco
