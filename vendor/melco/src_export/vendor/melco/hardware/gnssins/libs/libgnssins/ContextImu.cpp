// -*- C++ -*-
/*
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "LocSvcMe_ContextImu"

#include "ContextImu.h"

#include <cutils/properties.h>

#include "log/Macros.h"

namespace libgnssins {

using ::android::frameworks::sensorservice::V1_0::ISensorManager;
using ::android::frameworks::sensorservice::V1_0::IEventQueue;
using ::android::frameworks::sensorservice::V1_0::IEventQueueCallback;
using ::android::frameworks::sensorservice::V1_0::Result;
using ::android::frameworks::sensorservice::V1_0::toString;

using ::android::hardware::sensors::V1_0::SensorInfo;
using ::android::hardware::sensors::V1_0::Event;
using ::android::hardware::sensors::V1_0::SensorType;
using ::android::hardware::sensors::V1_0::AdditionalInfoType;
using ::android::hardware::sensors::V1_0::AdditionalInfo;

using ::android::hardware::Return;
using ::android::hardware::Void;
using ::android::hardware::hidl_vec;
using ::android::hardware::hidl_string;

ContextImu::ContextImu(
    const ::android::sp<Batch>& batch,
    const ::android::sp<ContextTiming>& contextTiming,
    const VclSensors& vclSensors) :
    mBatch(batch),
    mContextTiming(contextTiming),
    mPropPollTimingCount(propPollTimingCount()),
    mIsDegrade(false),
    mAccelerometer(0),
    mGyroscope(0),
    mVclSensors(vclSensors)
{
}

ContextImu::~ContextImu()
{
}

int
ContextImu::setup(
    bool exitPending,
    const ::android::sp<::android::hardware::hidl_death_recipient>& deathRecipient)
{
    LOC_LOGD("%s]: ", __func__);

    if (exitPending) {
        return -1;
    }

    mImuSync.syncInt.store(ImuSyncInt::STOP, std::memory_order_relaxed);

    mISensorManager = ISensorManager::tryGetService();
    if (mISensorManager == nullptr) {
        LOC_LOGW("%s]: ISensorManager::tryGetService: retry after sleep(1)", __func__);
        sleep(1);
        return 1;  // return value > 0 to retry setup()
    }

    {
        auto ret = mISensorManager->linkToDeath(
            deathRecipient, reinterpret_cast<uint64_t>(this));
        if (!ret.isOk()) {
            LOC_LOGE("%s]: ISensorManager::linkToDeath: %s",
                     __func__, ret.description().c_str());
            return -1;
        } else if (!ret) {
            LOC_LOGE("%s]: ISensorManager::linkToDeath: false",
                     __func__);
            return -1;
        }
    }

    ::android::sp<IEventQueue> eventQueue;
    int32_t accelerometer = 0;
    int32_t gyroscope = 0;
    {
        Return<void> ret;
        Result result;

        ret = mISensorManager->getDefaultSensor(
            SensorType::ACCELEROMETER_UNCALIBRATED,
            [&accelerometer, &result](const auto& info, auto r) {
                accelerometer = info.sensorHandle;
                result = r;
                LOC_LOGW("%s]: ISensorManager::getDefaultSensor "
                         "ACCELEROMETER_UNCALIBRATED: %s 0x%08x: "
                         "%s",
                         __func__,
                         info.name.c_str(), info.sensorHandle,
                         toString(r).c_str());
            });
        if (!ret.isOk()) {
            LOC_LOGE("%s]: ISensorManager::getDefaultSensor "
                     "ACCELEROMETER_UNCALIBRATED: %s",
                     __func__, ret.description().c_str());
            return -1;
        } else if (result != Result::OK) {
            //
            // Try ACCELEROMETER
            //
            // Sensors HAL may not support ACCELEROMETER_UNCALIBRATED
            // that was added in API level 26 (Android 8.0 Oreo).
            // e.g. InvenSense MA Lite provides ACCELEROMETER
            // as uncalibrated accelerometer.
            //
            ret = mISensorManager->getDefaultSensor(
                SensorType::ACCELEROMETER,
                [&accelerometer, &result](const auto& info, auto r) {
                    accelerometer = info.sensorHandle;
                    result = r;
                    LOC_LOGW("%s]: ISensorManager::getDefaultSensor "
                             "ACCELEROMETER: %s 0x%08x: "
                             "%s",
                             __func__,
                             info.name.c_str(), info.sensorHandle,
                             toString(r).c_str());
                });
            if (!ret.isOk()) {
                LOC_LOGE("%s]: ISensorManager::getDefaultSensor "
                         "ACCELEROMETER: %s",
                         __func__, ret.description().c_str());
                return -1;
            } else if (result != Result::OK) {
                LOC_LOGE("%s]: ISensorManager::getDefaultSensor "
                         "ACCELEROMETER: %s",
                         __func__, toString(result).c_str());
                return -1;
            }
        }

        ret = mISensorManager->getDefaultSensor(
            SensorType::GYROSCOPE_UNCALIBRATED,
            [&gyroscope, &result](const auto& info, auto r) {
                gyroscope = info.sensorHandle;
                result = r;
                LOC_LOGW("%s]: ISensorManager::getDefaultSensor "
                         "GYROSCOPE_UNCALIBRATED: %s 0x%08x: "
                         "%s",
                         __func__,
                         info.name.c_str(), info.sensorHandle,
                         toString(r).c_str());
            });
        if (!ret.isOk()) {
            LOC_LOGE("%s]: ISensorManager::getDefaultSensor "
                     "GYROSCOPE_UNCALIBRATED: %s",
                     __func__, ret.description().c_str());
            return -1;
        } else if (result != Result::OK) {
            LOC_LOGE("%s]: ISensorManager::getDefaultSensor "
                     "GYROSCOPE_UNCALIBRATED: %s",
                     __func__, toString(result).c_str());
            return -1;
        }

        ::android::sp<SensorsEventQueueCallback> eventQueueCallback =
            new SensorsEventQueueCallback(mBatch, &mImuSync);
        if (eventQueueCallback == nullptr) {
            LOC_LOGE("%s]: new SensorsEventQueueCallback: nullptr", __func__);
            return -1;
        }

        ret = mISensorManager->createEventQueue(
            eventQueueCallback,
            [&eventQueue, &result](const auto& q, auto r) {
                eventQueue = q;
                result = r;
            });
        if (!ret.isOk()) {
            LOC_LOGE("%s]: ISensorManager::createEventQueue: %s",
                     __func__, ret.description().c_str());
            return -1;
        } else if ((result != Result::OK) || (eventQueue == nullptr)) {
            LOC_LOGE("%s]: ISensorManager::createEventQueue: %s: eventQueue=%p",
                     __func__, toString(result).c_str(), eventQueue.get());
            return -1;
        }

        {
            auto ret = eventQueue->linkToDeath(
                deathRecipient, reinterpret_cast<uint64_t>(this));
            if (!ret.isOk()) {
                LOC_LOGE("%s]: IEventQueue::linkToDeath: %s",
                         __func__, ret.description().c_str());
                return -1;
            } else if (!ret) {
                LOC_LOGE("%s]: IEventQueue::linkToDeath: false",
                         __func__);
                return -1;
            }
        }
    }

    //
    // NOTE:
    // libmelcocommon ServerSocket is used for cpucomdaemon Unix domain
    // socket IPC.  This ServerSocket connection has a limitation that
    // no more than one socket for one SELinux security context is allowed.
    // Existing socket connection by libcpucom has to be closed prior to
    // ICpuCom::create(), which attempts to connect to cpucomdaemon.
    //
    mICpuCom = nullptr;  // make sure an existing connection is closed beforehand.
    mICpuCom = com::mitsubishielectric::ahu::cpucom::ICpuCom::create();
    if (mICpuCom == nullptr) {
        LOC_LOGE("%s]: ICpuCom::create: nullptr",
                 __func__);
        return -1;
    }

    ::android::sp<VclListener> vclListener = new VclListener(
        mBatch, &mImuSync, mVclSensors.listenerCb);
    if (vclListener == nullptr) {
        LOC_LOGE("%s]: new VclListener: nullptr", __func__);
        return -1;
    }

    // Start

    // [READY]: enable event notification of IM sensors and VSP
    mImuSync.syncInt.store(ImuSyncInt::READY, std::memory_order_relaxed);

    {
        Return<Result> ret{Result::UNKNOWN_ERROR};

        ret = eventQueue->disableSensor(accelerometer);
        if (!ret.isOk()) {
            LOC_LOGW("%s]: IEventQueue::disableSensor accel: %s",
                     __func__, ret.description().c_str());
        }

        ret = eventQueue->disableSensor(gyroscope);
        if (!ret.isOk()) {
            LOC_LOGW("%s]: IEventQueue::disableSensor gyro: %s",
                     __func__, ret.description().c_str());
        }

        if ((mVclSensors.subscriptionsCb != nullptr) &&
            (mVclSensors.requestsCb != nullptr)) {
            mICpuCom->subscribe(mVclSensors.subscriptionsCb(), vclListener.get());
            for (auto& req : mVclSensors.requestsCb()) {
                mICpuCom->send(req.first, req.second);
            }
        }

        ret = eventQueue->enableSensor(
            accelerometer,
            SensorsEventQueueCallback::samplingPeriodUs(),
            SensorsEventQueueCallback::maxBatchReportLatencyUs());
        if (!ret.isOk()) {
            LOC_LOGW("%s]: IEventQueue::enableSensor accel: %s",
                     __func__, ret.description().c_str());
        } else if (ret != Result::OK) {
            LOC_LOGW("%s]: IEventQueue::enableSensor accel: %s",
                     __func__, toString(ret).c_str());
        }

        ret = eventQueue->enableSensor(
            gyroscope,
            SensorsEventQueueCallback::samplingPeriodUs(),
            SensorsEventQueueCallback::maxBatchReportLatencyUs());
        if (!ret.isOk()) {
            LOC_LOGW("%s]: IEventQueue::enableSensor gyro: %s",
                     __func__, ret.description().c_str());
        } else if (ret != Result::OK) {
            LOC_LOGW("%s]: IEventQueue::enableSensor gyro: %s",
                     __func__, toString(ret).c_str());
        }
    }

    mIEventQueue = eventQueue;
    mAccelerometer = accelerometer;
    mGyroscope = gyroscope;

    mVclListener = vclListener;

    return 0;
}

int
ContextImu::tearDown(
    const ::android::sp<::android::hardware::hidl_death_recipient>& deathRecipient)
{
    LOC_LOGD("%s]: ", __func__);

    if ((mICpuCom != nullptr) && (mVclListener != nullptr) &&
        (mVclSensors.subscriptionsCb != nullptr)) {
        mICpuCom->unsubscribe(mVclSensors.subscriptionsCb(), mVclListener.get());
    }
    mVclListener = nullptr;
    mICpuCom = nullptr;  // make sure an existing connection is closed.

    if (mIEventQueue != nullptr) {
        auto ret = mIEventQueue->unlinkToDeath(deathRecipient);
        if (!ret.isOk()) {
            LOC_LOGW("%s]: IEventQueue::unlinkToDeath: %s",
                     __func__, ret.description().c_str());
        } else if (!ret) {
            LOC_LOGW("%s]: IEventQueue::unlinkToDeath: false",
                     __func__);
        }
    }
    mIEventQueue = nullptr;

    mAccelerometer = 0;
    mGyroscope = 0;

    if (mISensorManager != nullptr) {
        auto ret = mISensorManager->unlinkToDeath(deathRecipient);
        if (!ret.isOk()) {
            LOC_LOGW("%s]: ISensorManager::unlinkToDeath: %s",
                     __func__, ret.description().c_str());
        } else if (!ret) {
            LOC_LOGW("%s]: ISensorManager::unlinkToDeath: false",
                     __func__);
        }
    }
    mISensorManager = nullptr;

    mImuSync.syncInt.store(ImuSyncInt::STOP, std::memory_order_relaxed);

    return 0;
}

int
ContextImu::execute(bool /* exitPending */)
{
    if (mContextTiming != nullptr) {
        int ret = mContextTiming->wait(1 << 0);
        if (ret != 0) {
            LOC_LOGE("%s]: wait: ret=%d", __func__, ret);
        }
    }

    int64_t sync = mImuSync.syncInt.load(std::memory_order_relaxed);
    if (sync == ImuSyncInt::RESTART) {
        LOC_LOGW("%s]: disableSensor => enableSensor  [RESTART]", __func__);

        if (mIEventQueue != nullptr) {
            Return<Result> ret{ Result::UNKNOWN_ERROR };
            ret = mIEventQueue->disableSensor(mAccelerometer);
            if (!ret.isOk()) {
                LOC_LOGW("%s]: IEventQueue::disableSensor accel: %s",
                         __func__, ret.description().c_str());
            }
            ret = mIEventQueue->disableSensor(mGyroscope);
            if (!ret.isOk()) {
                LOC_LOGW("%s]: IEventQueue::disableSensor gyro: %s",
                         __func__, ret.description().c_str());
            }
        }

        mImuSync.syncInt.store(ImuSyncInt::READY, std::memory_order_relaxed);

        if ((mICpuCom != nullptr) && (mVclListener != nullptr) &&
            (mVclSensors.requestsCb != nullptr)) {
            for (auto& req : mVclSensors.requestsCb()) {
                mICpuCom->send(req.first, req.second);
            }
        }

        if (mIEventQueue != nullptr) {
            Return<Result> ret{ Result::UNKNOWN_ERROR };
            ret = mIEventQueue->enableSensor(
                mAccelerometer,
                SensorsEventQueueCallback::samplingPeriodUs(),
                SensorsEventQueueCallback::maxBatchReportLatencyUs());
            if (!ret.isOk()) {
                LOC_LOGW("%s]: IEventQueue::enableSensor accel: %s",
                         __func__, ret.description().c_str());
            } else if (ret != Result::OK) {
                LOC_LOGW("%s]: IEventQueue::enableSensor accel: %s",
                         __func__, toString(ret).c_str());
            }
            ret = mIEventQueue->enableSensor(
                mGyroscope,
                SensorsEventQueueCallback::samplingPeriodUs(),
                SensorsEventQueueCallback::maxBatchReportLatencyUs());
            if (!ret.isOk()) {
                LOC_LOGW("%s]: IEventQueue::enableSensor gyro: %s",
                         __func__, ret.description().c_str());
            } else if (ret != Result::OK) {
                LOC_LOGW("%s]: IEventQueue::enableSensor gyro: %s",
                         __func__, toString(ret).c_str());
            }
        }
    }

    if (--mPropPollTimingCount > 0) {
        return 0;
    }

    mPropPollTimingCount = propPollTimingCount();

    if (property_get_bool(LIBGNSSINS_PROP_DEGRADE, 0) == 1) {
        if (!mIsDegrade) {
            if (mIEventQueue != nullptr) {
                Return<Result> ret{Result::UNKNOWN_ERROR};
                ret = mIEventQueue->disableSensor(mAccelerometer);
                if (!ret.isOk()) {
                    LOC_LOGW("%s]: IEventQueue::disableSensor accel: %s",
                             __func__, ret.description().c_str());
                }
                ret = mIEventQueue->disableSensor(mGyroscope);
                if (!ret.isOk()) {
                    LOC_LOGW("%s]: IEventQueue::disableSensor gyro: %s",
                             __func__, ret.description().c_str());
                }
            }

            if ((mICpuCom != nullptr) && (mVclListener != nullptr) &&
                (mVclSensors.subscriptionsCb != nullptr)) {
                mICpuCom->unsubscribe(mVclSensors.subscriptionsCb(), mVclListener.get());
            }

            mIsDegrade = true;

            LOC_LOGW("%s]: DEGRADE: Stop inertial sensor measurements", __func__);
        }
    } else {
        if (mIsDegrade) {
            if ((mICpuCom != nullptr) && (mVclListener != nullptr) &&
                (mVclSensors.subscriptionsCb != nullptr) &&
                (mVclSensors.requestsCb != nullptr)) {
                mICpuCom->subscribe(mVclSensors.subscriptionsCb(), mVclListener.get());
                for (auto& req : mVclSensors.requestsCb()) {
                    mICpuCom->send(req.first, req.second);
                }
            }

            mIsDegrade = false;

            LOC_LOGW("%s]: DEGRADE: Start inertial sensor measurements", __func__);
        }
    }

    return 0;
}


//
// Overview of sampling synchronization between IM (inertial measurements)
// and VCL (vehicle signals, e.g. VSP, reverse gear):
//
//
//            IM            VCL          BATCH          INS
//       (gyro/accel)      (vsp)      (swapchain)
//             .             .             .             .
//             .             .             .             .
//    0 READY =================            .             .
//             .             .             .             .
//  1 GET SET =+=----------->.             .             .
//             +             .             .             .
//             +             .             .             .
//             +             .             .             .
//             +<-----------=x= 2 GET SET  .             .
//       3 GO |+------------>.             .             .
//            |+             .             = MSG START   .
//            |+             .             |<-----------=== batch
//            |+             .             .             |  start tracking
//            |+             .             .             |  estimate
//     20*5ms =+            =x= 3 GO ----->x             .
//             +|            .     pending |             .
//  interleave +|            .             .             .
//            =+|------------------------->+             .
//             +|            .     pending |<-----------=*= batch
//             +|            .             .             |  estimate
//             += 20*5ms    =x=----------->x             |--------> REPORT
//            |+             .     pending |             .
//            |+ interleave  .             .             .
//            |+=------------------------->+             .
//            |+             .     pending |<-----------=*= batch
//            |+             .             .             |  estimate
//     20*5ms =+            =x=----------->x             |--------> REPORT
//             +|            .     pending O GNSS        .
//  interleave +|            .             |<-----------=O= batch
//            =+|------------------------->+             |  estimate
//             +|            .     pending |<-----------=*= batch
//             +|            .             .             |  estimate
//             += 20*5ms    =x=----------->x             |--------> REPORT
//            |+             .     pending = MSG STOP    .
//            |+ interleave  .             |<-----------=== batch
//            |+=------------------------->+             |  estimate
//            |+             .     pending |             |  stop tracking
//            |+             .             .             .
//
//
// Submit timing of IM sample buffers is interleaved with VCL to absorb
// the jitter of unstable vehicle signal notification frequency via CpuCom.
//


/*
 * SensorService IEventQueueCallback.
 */

SensorsEventQueueCallback::SensorsEventQueueCallback(
    const ::android::sp<Batch>& batch,
    ImuSync* imuSync) :
    mBatch(batch),
    mImuSync(imuSync),
    mVspStartNs(INT64_MIN),
    mCurrentBufferAccel(nullptr),
    mSubmitBufferAccel(nullptr),
    mTimingAccel{INT64_C(-1), INT64_C(0)},
    mCurrentBufferGyro(nullptr),
    mSubmitBufferGyro(nullptr),
    mTimingGyro{INT64_C(-1), INT64_C(0)}
{
    if (mBatch != nullptr) {
        mBatch->submitBuffer(nullptr, &mCurrentBufferAccel,
                             SUBMIT_CLEAR_PENDING_BUFFERS_BIT);
        mBatch->submitBuffer(nullptr, &mCurrentBufferGyro,
                             SUBMIT_CLEAR_PENDING_BUFFERS_BIT);
    }
}

SensorsEventQueueCallback::~SensorsEventQueueCallback()
{
    if (mBatch != nullptr) {
        mBatch->disposeBuffer(&mSubmitBufferAccel);
        mBatch->disposeBuffer(&mCurrentBufferAccel);

        mBatch->disposeBuffer(&mSubmitBufferGyro);
        mBatch->disposeBuffer(&mCurrentBufferGyro);
    }
}

Return<void>
SensorsEventQueueCallback::onEvent(const Event& e)
{
    int64_t timeNs = clockBootTimeNs();

    if (mBatch == nullptr) {
        return Void();
    }

    switch (e.sensorType) {
    case SensorType::ADDITIONAL_INFO:
        if (e.u.additional.type == AdditionalInfoType::AINFO_INTERNAL_TEMPERATURE) {
            mAdditional.flags |= AINFO_IM_INTERNAL_TEMPERATURE_BIT;
            mAdditional.internalTemperature = e.u.additional.u.data_float[0];
        }
        LOC_LOGV("%s]: "
                 " SensorType::ADDITIONAL_INFO timestamp=%lf"
                 " additional.type=%u serial=%d data_float[0]=%f",
                 __func__, (1.0e-6 * e.timestamp),
                 e.u.additional.type, e.u.additional.serial,
                 e.u.additional.u.data_float[0]);
        return Void();
    case SensorType::GYROSCOPE_UNCALIBRATED:
    case SensorType::ACCELEROMETER_UNCALIBRATED:
    case SensorType::ACCELEROMETER:
        break;
    default:
        return Void();
    }

    double vspIntervalNs = -DBL_MAX;

    if (mImuSync != nullptr) {
        std::atomic<int64_t>& syncInt = mImuSync->syncInt;
        std::atomic<int64_t>& imTimeNs = mImuSync->imTimestampNs;
        std::atomic<double>& vspIntvlNs = mImuSync->vspIntervalNs;

        // [READY]=>[GET SET]: try to sync with VSP
        int64_t sync = ImuSyncInt::READY;

        syncInt.compare_exchange_strong(sync, ImuSyncInt::GET_SET_IM,
                                        std::memory_order_relaxed);

        if (sync < ImuSyncInt::READY) {
            imTimeNs.store(INT64_MAX, std::memory_order_relaxed);
            mVspStartNs = INT64_MIN;
            LOC_LOGV("%s]: IM:"
                     "  onEvent=%lf tim=%lf"
                     "  [sync < READY]",
                     __func__,
                     (1.0e-6 * timeNs), (1.0e-6 * e.timestamp));
            return Void();
        } else if (sync == ImuSyncInt::READY) {
            imTimeNs.store(e.timestamp, std::memory_order_relaxed);
            mVspStartNs = INT64_MIN;
            // flush accel buffers
            mBatch->disposeBuffer(&mSubmitBufferAccel);
            mBatch->disposeBuffer(&mCurrentBufferAccel);
            mBatch->submitBuffer(nullptr, &mCurrentBufferAccel,
                                 SUBMIT_CLEAR_PENDING_BUFFERS_BIT);
            mTimingAccel = {INT64_C(-1), INT64_C(0)};
            mAccelPending = {};
            // flush gyro buffers
            mBatch->disposeBuffer(&mSubmitBufferGyro);
            mBatch->disposeBuffer(&mCurrentBufferGyro);
            mBatch->submitBuffer(nullptr, &mCurrentBufferGyro,
                                 SUBMIT_CLEAR_PENDING_BUFFERS_BIT);
            mTimingGyro = {INT64_C(-1), INT64_C(0)};
            mGyroPending = {};
            // clear ainfo
            mAdditional.flags = AINFO_IM_NONE_BITS;
            // wait VSP
            LOC_LOGV("%s]: IM:"
                     "  onEvent=%lf tim=%lf"
                     "  [GET_SET_IM]",
                     __func__,
                     (1.0e-6 * timeNs), (1.0e-6 * e.timestamp));
            return Void();
        } else if (sync < ImuSyncInt::GET_SET_VCL_NS) {
            imTimeNs.store(e.timestamp, std::memory_order_relaxed);
            mVspStartNs = INT64_MIN;
            // wait VSP
            LOC_LOGV("%s]: IM:"
                     "  onEvent=%lf tim=%lf"
                     "  [sync < GET_SET_VCL_NS]",
                     __func__,
                     (1.0e-6 * timeNs), (1.0e-6 * e.timestamp));
            return Void();
        } else if (sync != ImuSyncInt::GO) {
            // [READY]=>[GET SET]=>[GO]: if VSP is received
            if (!syncInt.compare_exchange_strong(sync, ImuSyncInt::GO,
                                                 std::memory_order_relaxed)) {
                // retry
                imTimeNs.store(e.timestamp, std::memory_order_relaxed);
                mVspStartNs = INT64_MIN;
                return Void();
            }
            mVspStartNs = sync;
            LOC_LOGV("%s]: IM:"
                     "  onEvent=%lf tim=%lf vsp=%lf tim-vsp=%lf"
                     "  [GO]",
                     __func__,
                     (1.0e-6 * timeNs), (1.0e-6 * e.timestamp),
                     (1.0e-6 * mVspStartNs),
                     (1.0e-6 * (e.timestamp - mVspStartNs)));
        }

        if (mVspStartNs > e.timestamp) {
            // discard old sensor events
            LOC_LOGV("%s]: IM:"
                     "  onEvent=%lf tim=%lf vsp=%lf tim-vsp=%lf"
                     "  (mVspStartNs > e.timestamp)  DISCARD",
                     __func__,
                     (1.0e-6 * timeNs), (1.0e-6 * e.timestamp),
                     (1.0e-6 * mVspStartNs),
                     (1.0e-6 * (e.timestamp - mVspStartNs)));
            return Void();
        }

        vspIntervalNs = vspIntvlNs.load(std::memory_order_relaxed);
    }

    if (e.sensorType == SensorType::GYROSCOPE_UNCALIBRATED) {
        return onEvent(ImGyro{}, timeNs, e, vspIntervalNs);
    } else {
        return onEvent(ImAccel{}, timeNs, e, vspIntervalNs);
    }

    return Void();
}

Return<void>
SensorsEventQueueCallback::onEvent(
    ImAccel /* tag */,
    int64_t timeNs,
    const Event& e,
    double vspIntervalNs)
{
    if (mCurrentBufferAccel == nullptr) {
        LOC_LOGE("%s]: (mCurrentBuffer == nullptr)", __func__);
        return Void();
    }

    // lead/lag compensation wrt the accumulated error of event intervals
    bool compensateLag = false;
    if (mTimingAccel.referenceTimeNs < INT64_C(0)) {
        mTimingAccel = {e.timestamp, INT64_C(0)};
    } else {
        mTimingAccel.count++;
        double elapsed = e.timestamp - mTimingAccel.referenceTimeNs;
        static constexpr double samplesPerVsp =
            (1.0e-3 * VclListener::intervalNs()) / samplingPeriodUs();
        double expectedPeriodNs = vspIntervalNs / samplesPerVsp;
        double d = elapsed - (mTimingAccel.count * expectedPeriodNs);
        IF_LOC_LOGV {
            if (mTimingAccel.count % INT64_C(200) == INT64_C(0)) {
                ALOGV("%s]: ACCEL: vsp ave=%lf [ms], 20accel ave=%lf [ms]",
                      __func__,
                      1.0e-6 * vspIntervalNs,
                      1.0e-6 * 20 * (elapsed / mTimingAccel.count));
            }
        }
        if (expectedPeriodNs > 0.0) {
            if (d < -expectedPeriodNs) {
                if (mAccelPending.timestamp == INT64_C(0)) {
                    LOC_LOGV("%s]: ACCEL: (d < -expectedPeriodNs) accumulated lag: e=%lf"
                             " elapsed=%lf count=%" PRId64
                             " lag=%lf expected=%lf [ms]",
                             __func__, (1.0e-6 * e.timestamp),
                             (1.0e-6 * elapsed), mTimingAccel.count,
                             (1.0e-6 * d), (1.0e-6 * expectedPeriodNs));
                    mTimingAccel.count--;
                    mAccelPending = e;
                    return Void();
                }
            } else if (d > expectedPeriodNs) {
                LOC_LOGV("%s]: ACCEL: (d > expectedPeriodNs) accumulated lag: e=%lf"
                         " elapsed=%lf count=%" PRId64
                         " lag=%lf expected=%lf [ms]",
                         __func__, (1.0e-6 * e.timestamp),
                         (1.0e-6 * elapsed), mTimingAccel.count,
                         (1.0e-6 * d), (1.0e-6 * expectedPeriodNs));
                mTimingAccel.count++;
                compensateLag = true;
            }
        }
    }

    // push a sample
    {
        BufferImAccel::PoolT& pool = mCurrentBufferAccel->pool;
        BufferImAccel::QueueT& queue = mCurrentBufferAccel->queue;

        ssize_t count = 0;
        EventIm* im = nullptr;

        int64_t t = e.timestamp;
        float x = e.u.data[0];
        float y = e.u.data[1];
        float z = e.u.data[2];
        if (mAccelPending.timestamp > INT64_C(0)) {
            t = static_cast<int64_t>((0.5 * t) + (0.5 * mAccelPending.timestamp));
            x = 0.5f * (x + mAccelPending.u.data[0]);
            y = 0.5f * (y + mAccelPending.u.data[1]);
            z = 0.5f * (z + mAccelPending.u.data[2]);
        }

        int ret = pool.allocate(
            &im, EventIm{
                timeNs,
                EventImType::VEC3, {
                    .vec3 = {
                        (IM_T_BIT | IM_XYZ_BIT),
                        t, x, y, z
                    }}});
        if (ret < 0) {
            LOC_LOGE("%s]: ACCEL: pool.allocate(&im): -ENOMEM", __func__);
        } else {
            count = queue.sendBuffer(im);
            if (count < 1) {
                LOC_LOGE("%s]: ACCEL: queue.sendBuffer(im): count=%zd",
                         __func__, count);
                pool.deallocate(&im);
            }
        }

        mAccelPending = {};
        mAccelPending.timestamp = INT64_C(-1);

        static constexpr ssize_t interleaveCount =
            submitInterleaveCount(BufferImAccel::PoolT::numChunks());

        if ((mSubmitBufferAccel != nullptr) &&
            (queue.receiveBuffer(nullptr) >= interleaveCount)) {
            // submit the buffer
            count = mBatch->submitBuffer(mSubmitBufferAccel, nullptr);
            // LOC_LOGD("%s]: mBatch->submitBuffer: ACCEL: fifo=%zd buffer=%p",
            //          __func__, count, mSubmitBufferAccel);
            if (count < 1) {
                LOC_LOGE("%s]: mBatch->submitBuffer: %zd: send ACCEL fails",
                         __func__, count);
            } else {
                mSubmitBufferAccel = nullptr;
            }
        }

        if (pool.isEmpty()) {
            if (mSubmitBufferAccel != nullptr) {
                LOC_LOGE("%s]: ACCEL: DROP: %zd: buffer=%p: (mSubmitBufferAccel != nullptr)",
                         __func__, queue.receiveBuffer(nullptr), mSubmitBufferAccel);
                // abandon
                mBatch->disposeBuffer(&mSubmitBufferAccel);
            }
            // obtain the next buffer
            mSubmitBufferAccel = mCurrentBufferAccel;
            mSubmitBufferAccel->additional = mAdditional;
            mBatch->submitBuffer(nullptr, &mCurrentBufferAccel);
            mAccelPending.timestamp = INT64_C(0);
        }
    }

    // push one duplicated sample to reduce the subsequent lag
    if (compensateLag && (mCurrentBufferAccel != nullptr)) {
        BufferImAccel::PoolT& pool = mCurrentBufferAccel->pool;
        BufferImAccel::QueueT& queue = mCurrentBufferAccel->queue;
        ssize_t count = 0;
        EventIm* im = nullptr;
        int ret = pool.allocate(
            &im, EventIm{
                timeNs,
                EventImType::VEC3, {
                    .vec3 = {
                        (IM_T_BIT | IM_XYZ_BIT),
                        e.timestamp,
                        e.u.data[0], e.u.data[1], e.u.data[2]
                    }}});
        if (ret < 0) {
            LOC_LOGE("%s]: ACCEL: compensateLag: p.allocate(&im): -ENOMEM", __func__);
        } else {
            count = queue.sendBuffer(im);
            if (count < 1) {
                pool.deallocate(&im);
            }
        }

        if (pool.isEmpty()) {
            if (mSubmitBufferAccel != nullptr) {
                LOC_LOGE("%s]: ACCEL: compensateLag: DROP: %zd: buffer=%p: (mSubmitBufferAccel != nullptr)",
                         __func__, queue.receiveBuffer(nullptr), mSubmitBufferAccel);
                // abandon
                mBatch->disposeBuffer(&mSubmitBufferAccel);
            }
            // obtain the next buffer
            mSubmitBufferAccel = mCurrentBufferAccel;
            mSubmitBufferAccel->additional = mAdditional;
            mBatch->submitBuffer(nullptr, &mCurrentBufferAccel);
        }
    }

    return Void();
}

Return<void>
SensorsEventQueueCallback::onEvent(
    ImGyro /* tag */,
    int64_t timeNs,
    const Event& e,
    double vspIntervalNs)
{
    if (mCurrentBufferGyro == nullptr) {
        LOC_LOGE("%s]: (mCurrentBuffer == nullptr)", __func__);
        return Void();
    }

    // lead/lag compensation wrt the accumulated error of event intervals
    bool compensateLag = false;
    if (mTimingGyro.referenceTimeNs < INT64_C(0)) {
        mTimingGyro = {e.timestamp, INT64_C(0)};
    } else {
        mTimingGyro.count++;
        double elapsed = e.timestamp - mTimingGyro.referenceTimeNs;
        static constexpr double samplesPerVsp =
            (1.0e-3 * VclListener::intervalNs()) / samplingPeriodUs();
        double expectedPeriodNs = vspIntervalNs / samplesPerVsp;
        double d = elapsed - (mTimingGyro.count * expectedPeriodNs);
        IF_LOC_LOGV {
            if (mTimingGyro.count % INT64_C(200) == INT64_C(0)) {
                ALOGV("%s]: GYRO: vsp ave=%lf [ms], 20gyro ave=%lf [ms]",
                      __func__,
                      1.0e-6 * vspIntervalNs,
                      1.0e-6 * 20 * (elapsed / mTimingGyro.count));
            }
        }
        if (expectedPeriodNs > 0.0) {
            if (d < -expectedPeriodNs) {
                if (mGyroPending.timestamp == INT64_C(0)) {
                    LOC_LOGV("%s]: GYRO: (d < -expectedPeriodNs) accumulated lag: e=%lf"
                             " elapsed=%lf count=%" PRId64
                             " lag=%lf expected=%lf [ms]",
                             __func__, (1.0e-6 * e.timestamp),
                             (1.0e-6 * elapsed), mTimingGyro.count,
                             (1.0e-6 * d), (1.0e-6 * expectedPeriodNs));
                    mTimingGyro.count--;
                    mGyroPending = e;
                    return Void();
                }
            } else if (d > expectedPeriodNs) {
                LOC_LOGV("%s]: GYRO: (d > expectedPeriodNs) accumulated lag: e=%lf"
                         " elapsed=%lf count=%" PRId64
                         " lag=%lf expected=%lf [ms]",
                         __func__, (1.0e-6 * e.timestamp),
                         (1.0e-6 * elapsed), mTimingGyro.count,
                         (1.0e-6 * d), (1.0e-6 * expectedPeriodNs));
                mTimingGyro.count++;
                compensateLag = true;
            }
        }
    }

    // push a sample
    {
        BufferImGyro::PoolT& pool = mCurrentBufferGyro->pool;
        BufferImGyro::QueueT& queue = mCurrentBufferGyro->queue;

        ssize_t count = 0;
        EventIm* im = nullptr;

        int64_t t = e.timestamp;
        float x = e.u.data[0];
        float y = e.u.data[1];
        float z = e.u.data[2];
        if (mGyroPending.timestamp > INT64_C(0)) {
            t = static_cast<int64_t>((0.5 * t) + (0.5 * mGyroPending.timestamp));
            x = 0.5f * (x + mGyroPending.u.data[0]);
            y = 0.5f * (y + mGyroPending.u.data[1]);
            z = 0.5f * (z + mGyroPending.u.data[2]);
        }

        int ret = pool.allocate(
            &im, EventIm{
                timeNs,
                EventImType::VEC3, {
                    .vec3 = {
                        (IM_T_BIT | IM_XYZ_BIT),
                        t, x, y, z
                    }}});
        if (ret < 0) {
            LOC_LOGE("%s]: GYRO: pool.allocate(&im): -ENOMEM", __func__);
        } else {
            count = queue.sendBuffer(im);
            if (count < 1) {
                LOC_LOGE("%s]: GYRO: queue.sendBuffer(im): count=%zd",
                         __func__, count);
                pool.deallocate(&im);
            }
        }

        mGyroPending = {};
        mGyroPending.timestamp = INT64_C(-1);

        static constexpr ssize_t interleaveCount =
            submitInterleaveCount(BufferImGyro::PoolT::numChunks());

        if ((mSubmitBufferGyro != nullptr) &&
            (queue.receiveBuffer(nullptr) >= interleaveCount)){
            // submit the buffer
            count = mBatch->submitBuffer(mSubmitBufferGyro, nullptr);
            // LOC_LOGD("%s]: mBatch->submitBuffer: GYRO: fifo=%zd buffer=%p",
            //          __func__, count, mSubmitBufferGyro);
            if (count < 1) {
                LOC_LOGE("%s]: mBatch->submitBuffer: %zd: send GYRO fails",
                         __func__, count);
            } else {
                mSubmitBufferGyro = nullptr;
            }
        }

        if (pool.isEmpty()) {
            if (mSubmitBufferGyro != nullptr) {
                LOC_LOGE("%s]: GYRO: DROP: %zd: buffer=%p: (mSubmitBufferGyro != nullptr)",
                         __func__, queue.receiveBuffer(nullptr), mSubmitBufferGyro);
                // abandon
                mBatch->disposeBuffer(&mSubmitBufferGyro);
            }
            // obtain the next buffer
            mSubmitBufferGyro = mCurrentBufferGyro;
            mSubmitBufferGyro->additional = mAdditional;
            mBatch->submitBuffer(nullptr, &mCurrentBufferGyro);
            mGyroPending.timestamp = INT64_C(0);
        }
    }

    // push one duplicated sample to reduce the subsequent lag
    if (compensateLag && (mCurrentBufferGyro != nullptr)) {
        BufferImGyro::PoolT& pool = mCurrentBufferGyro->pool;
        BufferImGyro::QueueT& queue = mCurrentBufferGyro->queue;
        ssize_t count = 0;
        EventIm* im = nullptr;
        int ret = pool.allocate(
            &im, EventIm{
                timeNs,
                EventImType::VEC3, {
                    .vec3 = {
                        (IM_T_BIT | IM_XYZ_BIT),
                        e.timestamp,
                        e.u.data[0], e.u.data[1], e.u.data[2]
                    }}});
        if (ret < 0) {
            LOC_LOGE("%s]: GYRO: compensateLag: p.allocate(&im): -ENOMEM", __func__);
        } else {
            count = queue.sendBuffer(im);
            if (count < 1) {
                pool.deallocate(&im);
            }
        }

        if (pool.isEmpty()) {
            if (mSubmitBufferGyro != nullptr) {
                LOC_LOGE("%s]: GYRO: compensateLag: DROP: %zd: buffer=%p: (mSubmitBufferGyro != nullptr)",
                         __func__, queue.receiveBuffer(nullptr), mSubmitBufferGyro);
                // abandon
                mBatch->disposeBuffer(&mSubmitBufferGyro);
            }
            // obtain the next buffer
            mSubmitBufferGyro = mCurrentBufferGyro;
            mSubmitBufferGyro->additional = mAdditional;
            mBatch->submitBuffer(nullptr, &mCurrentBufferGyro);
        }
    }

    return Void();
}


/*
 * Vehicle sensor listener.
 */

VclListener::VclListener(
    const ::android::sp<Batch>& batch,
    ImuSync* imuSync,
    const VclSensorsListenerCb& vclSensorsListenerCb) :
    mBatch(batch),
    mImuSync(imuSync),
    mVclSensorsListenerCb(vclSensorsListenerCb),
    mCurrentBuffer(nullptr),
    mTiming{INT64_C(-1), INT64_C(-1), INT64_C(-1), INT64_C(-1), INT64_C(0)}
{
    if (mBatch != nullptr) {
        mBatch->submitBuffer(nullptr, &mCurrentBuffer,
                             SUBMIT_CLEAR_PENDING_BUFFERS_BIT);
    }
}

VclListener::~VclListener()
{
    if (mBatch != nullptr) {
        mBatch->disposeBuffer(&mCurrentBuffer);
    }
}

void
VclListener::onReceiveCommand(
    const com::mitsubishielectric::ahu::common::CpuCommand& command,
    const std::vector<uint8_t>& data)
{
    int64_t timeNs = clockBootTimeNs();

    if (mBatch == nullptr) {
        return;
    }

    if (mVclSensorsListenerCb == nullptr) {
        LOC_LOGE("%s]: (mVclSensorsListenerCb == nullptr)", __func__);
        return;
    }

    VclSpeedPulse vsp{mVclSensorsListenerCb(command, data)};
    if (vsp.flags == VSP_NONE_BITS) {
        return;
    }

    if (mTiming.referenceTimeNs < INT64_C(0)) {
        mTiming = {timeNs, timeNs, vsp.t, vsp.t, INT64_C(0)};
        LOC_LOGV("%s]: VSP:"
                 "  M: tm=%lf dtm=%lf"
                 "  V: tv=%lf dtv=%lf"
                 "  [READY]",
                 __func__,
                 (1.0e-6 * timeNs), (1.0e-6 * (timeNs - mTiming.lastTimeNs)),
                 (1.0 * vsp.t), (1.0 * (vsp.t - mTiming.lastVspMs)));
        return;
    }

    mTiming.count++;

    if (mImuSync != nullptr) {
        std::atomic<int64_t>& syncInt = mImuSync->syncInt;
        std::atomic<int64_t>& imTimeNs = mImuSync->imTimestampNs;
        std::atomic<double>& vspIntvlNs = mImuSync->vspIntervalNs;

        constexpr int64_t imSampingPeriodNs =
            SensorsEventQueueCallback::samplingPeriodUs() * INT64_C(1000);
        constexpr int64_t imSampingPeriodMs =
            SensorsEventQueueCallback::samplingPeriodUs() / INT64_C(1000);

        int64_t referenceVspNs = INT64_MIN;

        if (vsp.flags & VSP_T_BIT) {
            int64_t vspElapsedMs = vsp.t - mTiming.lastVspMs;

            // try to re-sync with IM sensors if VSP discontinuity is detected.
            if ((vspElapsedMs < INT64_C(0)) || (vspElapsedMs > discontinuityMs())) {
                syncInt.store(ImuSyncInt::RESTART, std::memory_order_relaxed);
                LOC_LOGW("%s]: VSP:"
                         "  M: tm=%lf dtm=%lf"
                         "  V: tv=%lf dtv=%lf"
                         "  DISCONTINUITY vspElapsedMs=%" PRId64
                         "  [RESTART]",
                         __func__,
                         (1.0e-6 * timeNs), (1.0e-6 * (timeNs - mTiming.lastTimeNs)),
                         (1.0 * vsp.t), (1.0 * (vsp.t - mTiming.lastVspMs)),
                         vspElapsedMs);
                imTimeNs.store(INT64_MAX, std::memory_order_relaxed);
                vspIntvlNs.store(-DBL_MAX, std::memory_order_relaxed);
                mTiming = {timeNs, timeNs, vsp.t, vsp.t, INT64_C(0)};
                return;
            }

            // skip unstable VSP on startup
            if (mTiming.count == INT64_C(1)) {
                if ((vspElapsedMs < (intervalMs() - imSampingPeriodMs)) ||
                    (vspElapsedMs > (intervalMs() + imSampingPeriodMs))) {
                    LOC_LOGW("%s]: VSP:"
                             "  M: tm=%lf dtm=%lf"
                             "  V: tv=%lf dtv=%lf"
                             "  UNSTABLE VCPU VSP",
                             __func__,
                             (1.0e-6 * timeNs), (1.0e-6 * (timeNs - mTiming.lastTimeNs)),
                             (1.0 * vsp.t), (1.0 * (vsp.t - mTiming.lastVspMs)));
                    mTiming = {timeNs, timeNs, vsp.t, vsp.t, INT64_C(0)};
                    return;
                }
            }

            referenceVspNs = mTiming.referenceTimeNs
                + ((vsp.t - mTiming.referenceVspMs) * INT64_C(1000000));
        } else {
            referenceVspNs = mTiming.referenceTimeNs
                + (mTiming.count * intervalMs() * INT64_C(1000000));
        }

        double elapsedNs = timeNs - mTiming.referenceTimeNs;
        double averageNs = elapsedNs / mTiming.count;
        vspIntvlNs.store(averageNs, std::memory_order_relaxed);

        LOC_LOGV("%s]: VSP:"
                 "  M: tm=%lf dtm=%lf (ave=%lf) tm100=%lf dtm100=%lf"
                 "  V: tv=%lf dtv=%lf",
                 __func__,
                 (1.0e-6 * timeNs), (1.0e-6 * (timeNs - mTiming.lastTimeNs)),
                 (1.0e-6 * averageNs),
                 (1.0e-6 * referenceVspNs), (1.0e-6 * (referenceVspNs - timeNs)),
                 (1.0 * vsp.t), (1.0 * (vsp.t - mTiming.lastVspMs)));

        mTiming.lastTimeNs = timeNs;
        mTiming.lastVspMs = vsp.t;

        // [READY]=>[GET SET]: try to sync with IM sensors

        int64_t sync = ImuSyncInt::GET_SET_IM;
        int64_t imNs = imTimeNs.load(std::memory_order_relaxed);

        if ((referenceVspNs + imSampingPeriodNs) > imNs) {
            syncInt.compare_exchange_strong(sync, referenceVspNs,
                                            std::memory_order_relaxed);
        } else {
            sync = syncInt.load(std::memory_order_relaxed);
        }

        if (sync == ImuSyncInt::GET_SET_IM) {
            // flush
            mBatch->disposeBuffer(&mCurrentBuffer);
            mBatch->submitBuffer(nullptr, &mCurrentBuffer,
                                 SUBMIT_CLEAR_PENDING_BUFFERS_BIT);
            // wait IM sensor event
            LOC_LOGV("%s]: VSP:"
                     "  M: tm=%lf tim=%lf tm100=%lf tim-tm100=%lf"
                     "  [GET_SET_VCL_NS]",
                     __func__,
                     (1.0e-6 * timeNs), (1.0e-6 * imNs),
                     (1.0e-6 * referenceVspNs),
                     (1.0e-6 * (imNs - referenceVspNs)));
            return;
        } else if (sync < ImuSyncInt::GET_SET_IM) {
            // wait IM sensor event
            LOC_LOGV("%s]: VSP:"
                     "  M: tm=%lf tim=%lf tm100=%lf tim-tm100=%lf"
                     "  [sync < GET_SET_IM]",
                     __func__,
                     (1.0e-6 * timeNs), (1.0e-6 * imNs),
                     (1.0e-6 * referenceVspNs),
                     (1.0e-6 * (imNs - referenceVspNs)));
            return;
        }

        // [READY]=>[GET SET]=>[GO]: if IM sensor event is received
    }

    if (mCurrentBuffer == nullptr) {
        LOC_LOGE("%s]: (mCurrentBuffer == nullptr)", __func__);
        return;
    }

    BufferVcl::PoolT& pool = mCurrentBuffer->pool;
    BufferVcl::QueueT& queue = mCurrentBuffer->queue;

    ssize_t count = 0;
    EventVcl* vcl = nullptr;
    int ret = pool.allocate(
        &vcl, EventVcl{
            timeNs, EventVclType::VSP, {.vsp = vsp}
        });
    if (ret < 0) {
        LOC_LOGE("%s]: pool.allocate(&vcl): -ENOMEM", __func__);
    } else {
        count = queue.sendBuffer(vcl);
        LOC_LOGV("%s]: received <0x%02x,0x%02x>: "
                 " vcl.timeNs=%" PRId64 " vsp t=%" PRId64
                 " fr=0x%04x fl=0x%04x rr=0x%04x rl=0x%04x"
                 " dir=0x%02x numSignals=0x%02x reverseGear=0x%02x",
                 __func__,
                 command.first, command.second,
                 vcl->timeNs, vcl->u.vsp.t,
                 vcl->u.vsp.fr, vcl->u.vsp.fl, vcl->u.vsp.rr, vcl->u.vsp.rl,
                 vcl->u.vsp.dir, vcl->u.vsp.numSignals, vcl->u.vsp.reverseGear);
    }

    if (count < 1) {
        LOC_LOGE("%s]: queue.sendBuffer(vcl): count=%zd",
                 __func__, count);
        pool.deallocate(&vcl);
        return;
    }

    // submit the current buffer and swap buffers
    BufferVcl* nextBuffer = nullptr;
    count = mBatch->submitBuffer(mCurrentBuffer, &nextBuffer);
    // LOC_LOGD("%s]: mBatch->submitBuffer: VSP: fifo=%zd buffer=%p",
    //          __func__, count, mCurrentBuffer);
    if (count < 1) {
        LOC_LOGE("%s]: mBatch->submitBuffer: count=%zd",
                 __func__, count);
        mCurrentBuffer->clear();
    } else {
        mCurrentBuffer = nextBuffer;
    }
}

void
VclListener::onError(
    const com::mitsubishielectric::ahu::common::CpuCommand& command,
    int errorCode)
{
    LOC_LOGE("%s]: command=<0x%02x,0x%02x>: errorCode=%d", __func__,
             command.first, command.second, errorCode);
}

}  // namespace libgnssins
