// -*- C++ -*-
/*
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "LocSvcMe_ContextIns"

#include "ContextIns.h"

#include <sys/stat.h>
#include <fcntl.h>
#include <unistd.h>
#include <algorithm>

#include <android/hardware/gnss/1.0/types.h>
#include <vendor/mitsubishielectric/ahu/hardware/gnss/1.0/types.h>

#include <LocatorLibVersion.h>

#include "log/Macros.h"

namespace libgnssins {

using ::android::hardware::gnss::V1_0::GnssLocation;
using ::android::hardware::gnss::V1_0::GnssLocationFlags;
using ::vendor::mitsubishielectric::ahu::hardware::gnss::V1_0::GnssInsLocation;
using ::vendor::mitsubishielectric::ahu::hardware::gnss::V1_0::GnssInsLocationFlags;
using ::vendor::mitsubishielectric::ahu::hardware::gnss::V1_0::NmeaGgaFixQuality;
using ::vendor::mitsubishielectric::ahu::hardware::gnss::V1_0::NmeaRmcStatus;

static void
toN4WheelPulse(BufferVcl& bufferVcl, N4WheelPulseNoMark100ms& vsp);

static void
toNMultiAxis(BufferImAccel& bufferIm, NMultiAxisAccData100ms& accels);

static void
toNMultiAxis(BufferImGyro& bufferIm, NMultiAxisGyroData100ms& gyros);

const char*
Locator::backupFilename()
{
    return LIBGNSSINS_BACKUP_DIR "/" LIBGNSSINS_BACKUP_FILE;
}

Locator::Locator() :
    mIsTracking(false)
{
    memset(mLog, 0, sizeof(mLog));
    LOC_LOGD("%s]: sizeof(mLog): %zu", __func__, sizeof(mLog));

    LOC_LOGW(
        "%s]: LOCATORLIB_VERSION: %s (this is info, not warning)",
        __func__, LOCATORLIB_VERSION);
}

int
Locator::startTracking(const LOC_PositioningCallback positioningCallback)
{
    LOC_LOGD("%s]: ", __func__);

    if (mIsTracking) {
        return 0;
    }

    unsigned char* const backup = &mLog[log::LocatorLog::INDEX_BACKUP];
    uint32_t backupSize = log::LocatorLog::SIZE_BACKUP;
    memset(backup, 0, backupSize);

    int fd = open(backupFilename(), O_RDONLY);
    if (fd == -1) {
        LOC_LOGW("%s]: no backup: %s", __func__, backupFilename());
    } else {
        ssize_t sz = read(fd, reinterpret_cast<void*>(backup), backupSize);
        if (sz == -1) {
            LOC_LOGW("%s]: backup read: %zd: %s", __func__, sz, backupFilename());
        } else {
            backupSize = sz;
        }
        close(fd);
        fd = -1;
    }

    mLocatorLib.ResetSensorCalibration();

    struct timespec ts{};
    if (clock_gettime(CLOCK_REALTIME, &ts) == -1) {
        LOC_LOGE("%s]: clock_gettime: errno=%d",
                 __func__, errno);
        ts = {};
    }

    int32_t ret = mLocatorLib.Start(
        positioningCallback, nullptr,
        backup, backupSize);

    mIsTracking = (ret >= 0);

    struct tm tmBuf{};
    struct tm* ptm = localtime_r(&(ts.tv_sec), &tmBuf);
    if (ptm == nullptr) {
        LOC_LOGE("%s]: localtime_r: returns nullptr",
                 __func__);
    }

    unsigned char buf[log::AccOn::SIZE];
    log::sensorI<log::AccOn>(
        &buf[0], sizeof(buf), ptm);

    log::locIns<log::LocatorLibStart>(
        logdoglib::LOG_LEVEL_INFO, ptm, ret);

    logSensorLocatorLog(ptm);

    LOC_LOGW(
        "%s]: LOCATORLIB_VERSION: %s (this is info, not warning)",
        __func__, LOCATORLIB_VERSION);

    if (!mIsTracking) {
        LOC_LOGE("%s]: mLocatorLib.Start: %d", __func__, ret);
        return -1;
    }

    return 0;
}

int
Locator::stopTracking()
{
    LOC_LOGD("%s]: ", __func__);

    if (!mIsTracking) {
        return 0;
    }

    unsigned char* const backup = &mLog[log::LocatorLog::INDEX_BACKUP];
    constexpr uint32_t backupSize = log::LocatorLog::SIZE_BACKUP;

    struct timespec ts{};
    if (clock_gettime(CLOCK_REALTIME, &ts) == -1) {
        LOC_LOGE("%s]: clock_gettime: errno=%d",
                 __func__, errno);
        ts = {};
    }

    mLocatorLib.Stop(backup, backupSize);
    mIsTracking = false;

    mode_t oldMask = umask(0);

    int fd = open(
        backupFilename(), O_WRONLY | O_CREAT | O_TRUNC | O_SYNC,
        S_IRUSR | S_IWUSR | S_IRGRP | S_IWGRP);
    if (fd == -1) {
        LOC_LOGE("%s]: cannot create backup: %s", __func__, backupFilename());
    } else {
        ssize_t sz = write(fd, reinterpret_cast<const void*>(backup), backupSize);
        if (sz == -1) {
            LOC_LOGE("%s]: cannot write backup: %zd: %s", __func__, sz, backupFilename());
        }
        close(fd);
        fd = -1;
    }

    umask(oldMask);

    struct tm tmBuf{};
    struct tm* ptm = localtime_r(&(ts.tv_sec), &tmBuf);
    if (ptm == nullptr) {
        LOC_LOGE("%s]: localtime_r: returns nullptr",
                 __func__);
    }

    logSensorLocatorLog(ptm);

    LOC_LOGW(
        "%s]: LOCATORLIB_VERSION: %s (this is info, not warning)",
        __func__, LOCATORLIB_VERSION);
    LOC_LOGW(
        "%s]: backup[0]: %s, length: %zu (this is info, not warning)",
        __func__, backup, std::strlen(reinterpret_cast<const char*>(backup)));

    return 0;
}

ContextIns::ContextIns(
    const ::android::sp<Batch>& batch,
    const ::android::sp<ContextTiming>& contextTiming,
    const ::android::sp<ContextImu>& contextImu,
    const InsInput& insInput,
    const InsReport& insReport) :
    mBatch(batch),
    mContextTiming(contextTiming),
    mContextImu(contextImu),
    mInsInput(insInput),
    mInsReport(insReport),
    mIsEstimated(false),
    mLogSensorCount(-1)
{
    memset(&mLogSensor, 0, sizeof(mLogSensor));
    LOC_LOGD("%s]: sizeof(mLogSensor): %zu", __func__, sizeof(mLogSensor));
}

ContextIns::~ContextIns()
{
}

int
ContextIns::setup(bool /* exitPending */)
{
    LOC_LOGD("%s]: \n", __func__);

    // do nothing.
    return 0;
}

int
ContextIns::tearDown()
{
    LOC_LOGD("%s]: \n", __func__);

    // do nothing.
    return 0;
}

int
ContextIns::execute(bool exitPending)
{
    if (mBatch == nullptr) {
        return -EINVAL;
    }

    int ret = 0;

    GnssInsLocation insPosition{};
    GnssInsLocation noInsPosition{};
    NGPSData ngps;
    NMultiAxisAccData100ms naccels;
    NMultiAxisGyroData100ms ngyros;
    N4WheelPulseNoMark100ms nvsp;
    Msg msg{};

    uint32_t flags = BATCH_NONE_BITS;

    ret = mBatch->transact({
            [&](void* buffer) {
                if (mInsInput.gnssCb(buffer, ngps, noInsPosition) < 0) {
                    return;
                }
                flags |= BATCH_GNSS_BIT;
            },
            [&](void* buffer) {
                if (buffer == nullptr) {
                    return;
                }
                toNMultiAxis(*reinterpret_cast<BufferImAccel*>(buffer), naccels);
                flags |= BATCH_IM_ACCEL_BIT;
            },
            [&](void* buffer) {
                if (buffer == nullptr) {
                    return;
                }
                toNMultiAxis(*reinterpret_cast<BufferImGyro*>(buffer), ngyros);
                flags |= BATCH_IM_GYRO_BIT;
            },
            [&](void* buffer) {
                if (buffer == nullptr) {
                    return;
                }
                toN4WheelPulse(*reinterpret_cast<BufferVcl*>(buffer), nvsp);
                flags |= BATCH_VCL_BIT;
            },
            [&](Msg&& m) {
                switch (m.id) {
                case MSG_ID_START:
                    if (!mLocator.isTracking()) {
                        msg = std::move(m);
                        flags |= msgBit(msg);
                    }
                    break;
                case MSG_ID_STOP:
                    if (mLocator.isTracking()) {
                        msg = std::move(m);
                        flags |= msgBit(msg);
                    }
                    break;
                default:
                    break;
                }
            }
        });
    if (ret < 0) {
        LOC_LOGE("%s]: mBatch->transact: ret=%d",
                 __func__, ret);
        mIsEstimated = false;
    }

    struct timespec tsBatch{};
    if (clock_gettime(CLOCK_REALTIME, &tsBatch) == -1) {
        LOC_LOGE("%s]: clock_gettime: errno=%d",
                 __func__, errno);
        tsBatch = {};
    }

    // Start

    if (flags & BATCH_MSG_START_BIT) {
        if (msg.cbs.beforeCb != nullptr) {
            msg.cbs.beforeCb();
        }
        mIsEstimated = false;
        ret = mLocator.startTracking(
            [&](const LOC_CurrentVehiclePosition& vp) {
                struct timespec ts{};
                if (clock_gettime(CLOCK_REALTIME, &ts) == -1) {
                    LOC_LOGE("%s]: PositioningCallback:"
                             " clock_gettime: errno=%d",
                             __func__, errno);
                    ts = {};
                }

                mIsEstimated = (vp.ReliabilityPos != 0);
                if (!mIsEstimated) {
                    LOC_LOGI("%s]: PositioningCallback:"
                             " (!mIsEstimated) ReliabilityPos=%u",
                             __func__, vp.ReliabilityPos);
                    return;
                }

                //
                // See also:
                // frameworks/base/location/java/android/location/Location.java
                //   Location#isComplete()
                // frameworks/base/services/core/java/com/android/server/LocationManagerService.java
                //   LocationManagerService#reportLocation()
                //

                insPosition = {};
                auto& position = insPosition.base;

                position.gnssLocationFlags =
                    GnssLocationFlags::HAS_LAT_LONG |
                    GnssLocationFlags::HAS_SPEED |
                    GnssLocationFlags::HAS_BEARING |
                    GnssLocationFlags::HAS_HORIZONTAL_ACCURACY |
                    GnssLocationFlags::HAS_BEARING_ACCURACY;

                position.latitudeDegrees = vp.Latitude / 3600.0 / 1000.0;
                position.longitudeDegrees = vp.Longitude / 3600.0 / 1000.0;
                position.speedMetersPerSec = vp.Speed * 0.01f;
                position.bearingDegrees = vp.Bearing * 0.1f;
                position.horizontalAccuracyMeters = vp.AccuracyPos * 0.1f;
                position.bearingAccuracyDegrees = vp.AccuracyHdg * 0.1f;
                position.timestamp = (ts.tv_sec * INT64_C(1000))
                    + static_cast<int64_t>(1.0e-6 * ts.tv_nsec);

                insPosition.flags =
                    GnssInsLocationFlags::HAS_HEADING |
                    GnssInsLocationFlags::HAS_NMEA_GGA_FIX_QUALITY |
                    GnssInsLocationFlags::HAS_NMEA_RMC_STATUS |
                    GnssInsLocationFlags::HAS_INS_CALIBRATION_LEVEL |
                    GnssInsLocationFlags::HAS_INS_CALIBRATION_STATUS;

                insPosition.headingDegrees = vp.Direction * 0.1f;
                insPosition.nmeaGgaFixQuality = NmeaGgaFixQuality::ESTIMATED;
                insPosition.nmeaRmcStatus = NmeaRmcStatus::A;
                insPosition.insCalibrationLevel = {
                    vp.PulseLevel,
                    vp.GyroLevelSL,
                    vp.GyroLevelSR
                };
                insPosition.insCalibrationStatus = {
                    (vp.PulseSF * 1e-6f),
                    (vp.GyroCoefficientSL * 1e-4f),
                    (vp.GyroCoefficientSR * 1e-4f)
                };

                if (mInsReport.reportInsPositionCb != nullptr) {
                    mInsReport.reportInsPositionCb(insPosition);
                }

                log::locIns<log::PositioningCallback>(
                    logdoglib::LOG_LEVEL_INFO, vp);

                LOC_LOGI("%s]: PositioningCallback:"
                         " Longitude=%lf Latitude=%lf"
                         " Direction=%u Bearing=%u"
                         " Reliability=%u Speed=%u",
                         __func__,
                         (vp.Longitude / 3600.0 / 1000.0), (vp.Latitude / 3600.0 / 1000.0),
                         vp.Direction, vp.Bearing,
                         vp.Reliability, vp.Speed);
                LOC_LOGI("%s]: PositioningCallback:"
                         " PulseSF=%d PulseLevel=%u"
                         " GyroCoefficientSL=%d GyroCoefficientSR=%d"
                         " GyroLevelSL=%u GyroLevelSR=%u",
                         __func__, vp.PulseSF, vp.PulseLevel,
                         vp.GyroCoefficientSL, vp.GyroCoefficientSR,
                         vp.GyroLevelSL, vp.GyroLevelSR);
                LOC_LOGI("%s]: PositioningCallback:"
                         " ReliabilityPos=%u"
                         " AccuracyPos=%d AccuracyHdg=%d",
                         __func__, vp.ReliabilityPos,
                         vp.AccuracyPos, vp.AccuracyHdg);
            });
        if (ret < 0) {
            LOC_LOGE("%s]: mLocator.startTracking: %d", __func__, ret);
        }
        if (msg.cbs.afterCb != nullptr) {
            msg.cbs.afterCb(ret);
        }
    }

    // Estimate position

    const bool isTracking = mLocator.isTracking();

    if (isTracking) {
        if (flags & BATCH_GNSS_BIT) {
            mLocator.estimate(&ngps);
        }
        if (flags & BATCH_IM_ACCEL_BIT) {
            mLocator.estimate(&naccels);
        }
        if (flags & BATCH_IM_GYRO_BIT) {
            mLocator.estimate(&ngyros);
        }
        if (flags & BATCH_VCL_BIT) {
            mLocator.estimate(&nvsp);
        }
    }

    if (flags & BATCH_GNSS_BIT) {
        if (!mIsEstimated &&
            (mInsReport.reportGnssPositionCb != nullptr)) {
            // Fallback to not-dead-reckoned position report.
            mInsReport.reportGnssPositionCb(noInsPosition);
        }
        mIsEstimated = false;
    }

    // Stop

    if ((flags & BATCH_MSG_STOP_BIT) || exitPending) {
        if (msg.cbs.beforeCb != nullptr) {
            msg.cbs.beforeCb();
        }
        ret = mLocator.stopTracking();
        if (ret < 0) {
            LOC_LOGE("%s]: mLocator.stopTracking: %d", __func__, ret);
        }
        mIsEstimated = false;
        if (msg.cbs.afterCb != nullptr) {
            msg.cbs.afterCb(ret);
        }
    }

    // Log

    struct tm tmBuf{};
    struct tm* ptm = localtime_r(&(tsBatch.tv_sec), &tmBuf);
    if (ptm == nullptr) {
        LOC_LOGE("%s]: localtime_r: returns nullptr",
                 __func__);
    }

    if (flags & BATCH_MSG_START_BIT) {
        mLogSensorCount = -1;
    }

    if (isTracking && (flags & BATCH_GNSS_BIT)) {
        log::sensorI<log::GnssInformation>(
            &mLogSensor[0], sizeof(mLogSensor), &ngps);
    }

    if (isTracking && (flags & BATCH_INS_DATA_BITS)) {
        if (mLogSensorCount < 0) {
            log::sensorI<log::InitialSensorData>(
                &mLogSensor[0], sizeof(mLogSensor), ptm);
            mLogSensorCount = 0;
        }
        if (flags & BATCH_IM_ACCEL_BIT) {
            log::sensorI<log::NMultiAxisAccData100ms>(
                &mLogSensor[0], sizeof(mLogSensor), &naccels);
        }
        if (flags & BATCH_IM_GYRO_BIT) {
            log::sensorI<log::NMultiAxisGyroData100ms>(
                &mLogSensor[0], sizeof(mLogSensor), &ngyros);
        }
        if (flags & BATCH_VCL_BIT) {
            log::sensorI<log::N4WheelPulseNoMark100ms>(
                &mLogSensor[0], sizeof(mLogSensor), &nvsp);
        }
        mLogSensorCount += 1;
    }

    if (mLogSensorCount == 600) {
        mLocator.logSensorLocatorLog(ptm);
        mLogSensorCount = 0;
        LOC_LOGW("\n"
                 "  GNSS/INS Estimated? (ReliabilityPos?) = %d\n"
                 "  GNSS/INS CalibrationLevel="
                 "{.speed = %d, .gyroSensitivityL = %d, .gyroSensitivityR = %d}\n"
                 "  GNSS/INS CalibrationStatus="
                 "{.speedScaleFactor = %f, .gyroSensitivityCoeffL = %f, .gyroSensitivityCoeffR = %f}\n"
                 "\n",
                 mIsEstimated,
                 insPosition.insCalibrationLevel.speed,
                 insPosition.insCalibrationLevel.gyroSensitivityL,
                 insPosition.insCalibrationLevel.gyroSensitivityR,
                 insPosition.insCalibrationStatus.speedScaleFactor,
                 insPosition.insCalibrationStatus.gyroSensitivityCoeffL,
                 insPosition.insCalibrationStatus.gyroSensitivityCoeffR);
    }

    if ((flags & BATCH_MSG_STOP_BIT) || exitPending) {
        mLogSensorCount = -1;
    }

    return 0;
}

constexpr BYTE
N4WheelPulseValueMax()
{
    // (0xff - 1) == NSENSOR_PULSE_NO_MARK_INVALID - 1
    return (0xff - 1);
}

static void
toN4WheelPulse(BufferVcl& bufferVcl, N4WheelPulseNoMark100ms& nvsp)
{
    BufferVcl::QueueT& queue = bufferVcl.queue;
    BufferVcl::PoolT& pool = bufferVcl.pool;

    static const BYTE bDirectionValueReverseGear[] = {
        NSENSOR_PULSE_DERECTION_FORWARD,   // 0: Not_Inserted
        NSENSOR_PULSE_DERECTION_BACKWARD,  // 1: Inserted
        NSENSOR_PULSE_DERECTION_INVALID,   // 2: Not_Used
        NSENSOR_PULSE_DERECTION_INVALID    // 3: SNA (Signal not available)
    };

    static const BYTE bDirectionValueDir[] = {
        NSENSOR_PULSE_DERECTION_STOP,      // 0: VOID
        NSENSOR_PULSE_DERECTION_FORWARD,   // 1: FORWARD
        NSENSOR_PULSE_DERECTION_BACKWARD,  // 2: BACKWARD
        NSENSOR_PULSE_DERECTION_INVALID    // 3: invalid value (SNA (Signal not available))
    };

    int64_t timeNsVsp = 0;

    EventVcl* vcl = nullptr;
    while (queue.receiveBuffer(&vcl) >= 0) {
        timeNsVsp = vcl->timeNs;
        if (vcl->type == EventVclType::VSP) {
            const VclSpeedPulse& vsp = vcl->u.vsp;

            BYTE bStatus = NSENSOR_DATA_STATUS_NONE;
            DWORD dwTimeStamp = 0;
            if (vsp.flags & VSP_T_BIT) {
                bStatus |= NSENSOR_DATA_STATUS_TIME_STAMP_VALID;
                dwTimeStamp = static_cast<DWORD>(1.0e-6 * vcl->timeNs);
            }

            BYTE bDirection = NSENSOR_PULSE_DERECTION_INVALID;
            if ((vsp.flags & VSP_REVERSE_GEAR_BIT) && (vsp.reverseGear < 2)) {
                bDirection = bDirectionValueReverseGear[vsp.reverseGear];
                LOC_LOGD("%s]: vcl.timeNs=%" PRId64 " bDirection=0x%02x vsp.reverseGear=0x%02x",
                         __func__, vcl->timeNs, bDirection, vsp.reverseGear);
            } else if (vsp.flags & VSP_DIR_BIT) {
                bDirection = bDirectionValueDir[std::min(vsp.dir, uint8_t(3))];
                LOC_LOGD("%s]: vcl.timeNs=%" PRId64 " bDirection=0x%02x vsp.dir=0x%02x (vsp.reverseGear=0x%02x)",
                         __func__, vcl->timeNs, bDirection, vsp.dir, vsp.reverseGear);
            }

            int32_t fr = INT32_MIN;
            if ((vsp.flags & VSP_FR_BIT) &&
                (vsp.fr <= (NSENSOR_4WHEEL_PULSE_NUM_100MS * N4WheelPulseValueMax()))) {
                fr = vsp.fr;
            }

            for (size_t i = 0; i < NSENSOR_4WHEEL_PULSE_NUM_100MS; ++i) {
                N4WheelPulseNoMark& v = nvsp.anPulse[i];
                v.bStatus = bStatus;
                v.dwTimeStamp = dwTimeStamp;
                v.bDirection = bDirection;
                if (fr >= N4WheelPulseValueMax()) {
                    v.bPulseFR = N4WheelPulseValueMax();
                    fr -= N4WheelPulseValueMax();
                } else if (fr >= 0) {
                    v.bPulseFR = fr;
                    fr = 0;
                }
                // bPulseFL == bPulseRR == bPulseRL == NSENSOR_PULSE_NO_MARK_INVALID
                // by default ctor.
            }

            if (vsp.flags & VSP_NUM_SIGNALS_BIT) {
                nvsp.wdValidPulsesNum = vsp.numSignals;
            }

            IF_LOC_LOGD {
                for (size_t i = 0; i < NSENSOR_4WHEEL_PULSE_NUM_100MS; ++i) {
                    N4WheelPulseNoMark& v = nvsp.anPulse[i];
                    ALOGD("%s]: "
                          " vsp bStatus=0x%02x dwTimeStamp=%u bDirection=0x%02x"
                          " bPulseFR=0x%02x bPulseFL=0x%02x bPulseRR=0x%02x bPulseRL=0x%02x",
                          __func__,
                          v.bStatus, v.dwTimeStamp, v.bDirection,
                          v.bPulseFR, v.bPulseFL, v.bPulseRR, v.bPulseRL);
                }
            }
#if 0
            LOC_LOGD("%s]: "
                     " vcl.timeNs=%" PRId64 " vsp t=%" PRId64 " dir=0x%02x"
                     " fr=0x%04x fl=0x%04x rr=0x%04x rl=0x%04x",
                     __func__,
                     vcl->timeNs, vcl->u.vsp.t, vcl->u.vsp.dir,
                     vcl->u.vsp.fr, vcl->u.vsp.fl, vcl->u.vsp.rr, vcl->u.vsp.rl);
#endif
        }
        pool.deallocate(&vcl);
    }

    LOC_LOGD("%s]: VSP: vcl->timeNs=%" PRId64 " latency=%lf [ms]",
             __func__, timeNsVsp, (1.0e-6 * (clockBootTimeNs() - timeNsVsp)));
}

static void
toNMultiAxis(BufferImAccel& bufferIm, NMultiAxisAccData100ms& naccels)
{
    BufferImAccel::QueueT& queue = bufferIm.queue;
    BufferImAccel::PoolT& pool = bufferIm.pool;
    const AdditionalInfoIm& additional = bufferIm.additional;

    if (additional.flags & AINFO_IM_INTERNAL_TEMPERATURE_BIT) {
        // 0.01 Celsius temperature
        naccels.lTemp = static_cast<int32_t>(100 * additional.internalTemperature);
    }

    size_t iA = 0;
    size_t iSumA = 0;
    EventIm::Vec3 sumA{};
    int64_t timeNsIm = 0;

    EventIm* im = nullptr;
    while (queue.receiveBuffer(&im) >= 0) {
        timeNsIm = im->timeNs;
        const EventIm::Vec3& vec3 = im->u.vec3;
        if (vec3.flags & (IM_T_BIT | IM_XYZ_BIT)) {
            if (iA < NSENSOR_MULTI_AXIS_DATA_NUM_100MS) {
                sumA.x += vec3.x;
                sumA.y += vec3.y;
                sumA.z += vec3.z;
                ++iSumA;
                if (iSumA == 4) {
                    const double t = 1.0e-6 * vec3.t;
                    // [X, Y, Z] = [Yas, Xas, -Zas]   (*as: android sensor axis)
                    // scaled by 1 / 0.000061
                    const float xs  = LIBGNSSINS_G( sumA.y) / 0.000061f;
                    const float x   = LIBGNSSINS_G( vec3.y) / 0.000061f;
                    const float ys  = LIBGNSSINS_G( sumA.x) / 0.000061f;
                    const float y   = LIBGNSSINS_G( vec3.x) / 0.000061f;
                    const float zs  = LIBGNSSINS_G(-sumA.z) / 0.000061f;
                    const float z   = LIBGNSSINS_G(-vec3.z) / 0.000061f;
                    NMultiAxisAccData& a = naccels.anAccData[iA];
                    a.dwStatus = NSENSOR_MULTI_AXIS_STATUS_VALID;
                    a.dwTimeStamp = static_cast<DWORD>(t);
                    // store signed integer to DWORD/WORD
                    *reinterpret_cast<int32_t*>(&(a.anAxisData[0].dwInteg))  = static_cast<int32_t>(xs);
                    *reinterpret_cast<int16_t*>(&(a.anAxisData[0].wInstant)) = static_cast<int16_t>(x);
                    *reinterpret_cast<int32_t*>(&(a.anAxisData[1].dwInteg))  = static_cast<int32_t>(ys);
                    *reinterpret_cast<int16_t*>(&(a.anAxisData[1].wInstant)) = static_cast<int16_t>(y);
                    *reinterpret_cast<int32_t*>(&(a.anAxisData[2].dwInteg))  = static_cast<int32_t>(zs);
                    *reinterpret_cast<int16_t*>(&(a.anAxisData[2].wInstant)) = static_cast<int16_t>(z);
                    sumA = {};
                    iSumA = 0;
                    ++iA;
                }
            }
            LOC_LOGD("%s]: accel.timeNs=%" PRId64 " temp: %3.2f" " {%" PRId64 " %f %f %f}", __func__,
                     im->timeNs, additional.internalTemperature,
                     im->u.vec3.t, im->u.vec3.x, im->u.vec3.y, im->u.vec3.z);
        }
        pool.deallocate(&im);
    }

    LOC_LOGD("%s]: ACCEL: im->timeNs=%" PRId64 " latency=%lf [ms]",
             __func__, timeNsIm, (1.0e-6 * (clockBootTimeNs() - timeNsIm)));
}

static void
toNMultiAxis(BufferImGyro& bufferIm, NMultiAxisGyroData100ms& ngyros)
{
    BufferImGyro::QueueT& queue = bufferIm.queue;
    BufferImGyro::PoolT& pool = bufferIm.pool;
    const AdditionalInfoIm& additional = bufferIm.additional;

    ngyros.bStatus |= NSENSOR_DATA_STATUS_GYRO_DEV_ACTIVE;

    if (additional.flags & AINFO_IM_INTERNAL_TEMPERATURE_BIT) {
        // 0.01 Celsius temperature
        ngyros.lTemp = static_cast<int32_t>(100 * additional.internalTemperature);
    }

    size_t iG = 0;
    size_t iSumG = 0;
    EventIm::Vec3 sumG{};
    int64_t timeNsIm = 0;

    EventIm* im = nullptr;
    while (queue.receiveBuffer(&im) >= 0) {
        timeNsIm = im->timeNs;
        const EventIm::Vec3& vec3 = im->u.vec3;
        if (vec3.flags & (IM_T_BIT | IM_XYZ_BIT)) {
            if (iG < NSENSOR_MULTI_AXIS_DATA_NUM_100MS) {
                sumG.x += vec3.x;
                sumG.y += vec3.y;
                sumG.z += vec3.z;
                ++iSumG;
                if (iSumG == 4) {
                    const double t = 1.0e-6 * vec3.t;
                    // CW (clockwise) rad/sec to CW deg/sec
                    // scaled by 1 / 0.003811
                    const float xs  = LIBGNSSINS_DEG( sumG.y) / 0.003811f;
                    const float x   = LIBGNSSINS_DEG( vec3.y) / 0.003811f;
                    const float ys  = LIBGNSSINS_DEG( sumG.x) / 0.003811f;
                    const float y   = LIBGNSSINS_DEG( vec3.x) / 0.003811f;
                    const float zs  = LIBGNSSINS_DEG(-sumG.z) / 0.003811f;
                    const float z   = LIBGNSSINS_DEG(-vec3.z) / 0.003811f;
                    NMultiAxisGyroData& g = ngyros.anGyroData[iG];
                    g.dwStatus = NSENSOR_MULTI_AXIS_STATUS_VALID;
                    g.dwTimeStamp = static_cast<DWORD>(t);
                    // store signed integer to DWORD/WORD
                    *reinterpret_cast<int32_t*>(&(g.anAxisData[0].dwInteg))  = static_cast<int32_t>(xs);
                    *reinterpret_cast<int16_t*>(&(g.anAxisData[0].wInstant)) = static_cast<int16_t>(x);
                    *reinterpret_cast<int32_t*>(&(g.anAxisData[1].dwInteg))  = static_cast<int32_t>(ys);
                    *reinterpret_cast<int16_t*>(&(g.anAxisData[1].wInstant)) = static_cast<int16_t>(y);
                    *reinterpret_cast<int32_t*>(&(g.anAxisData[2].dwInteg))  = static_cast<int32_t>(zs);
                    *reinterpret_cast<int16_t*>(&(g.anAxisData[2].wInstant)) = static_cast<int16_t>(z);
                    sumG = {};
                    iSumG = 0;
                    ++iG;
                }
            }
            LOC_LOGD("%s]: gyro.timeNs=%" PRId64 " temp: %3.2f" " {%" PRId64 " %f %f %f}", __func__,
                     im->timeNs, additional.internalTemperature,
                     im->u.vec3.t, im->u.vec3.x, im->u.vec3.y, im->u.vec3.z);
        }
        pool.deallocate(&im);
    }

    LOC_LOGD("%s]: GYRO: im->timeNs=%" PRId64 " latency=%lf [ms]",
             __func__, timeNsIm, (1.0e-6 * (clockBootTimeNs() - timeNsIm)));
}

}  // namespace libgnssins
