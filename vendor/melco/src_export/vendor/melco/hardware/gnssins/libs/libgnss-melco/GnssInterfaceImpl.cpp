// -*- C++ -*-
/*
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

/* Copyright (c) 2017-2020, The Linux Foundation. All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are
 * met:
 *     * Redistributions of source code must retain the above copyright
 *       notice, this list of conditions and the following disclaimer.
 *     * Redistributions in binary form must reproduce the above
 *       copyright notice, this list of conditions and the following
 *       disclaimer in the documentation and/or other materials provided
 *       with the distribution.
 *     * Neither the name of The Linux Foundation, nor the names of its
 *       contributors may be used to endorse or promote products derived
 *       from this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED "AS IS" AND ANY EXPRESS OR IMPLIED
 * WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED WARRANTIES OF
 * MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NON-INFRINGEMENT
 * ARE DISCLAIMED.  IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS
 * BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR
 * CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF
 * SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR
 * BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY,
 * WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE
 * OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN
 * IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 *
 */

#define LOG_TAG "LocSvcMe_GnssInterfaceImpl"

#include <pthread.h>
#include <functional>

#include <utils/RefBase.h>

#include <vendor/mitsubishielectric/ahu/hardware/gnss/1.0/IGnssIns.h>

#include <location_interface.h>
#include <log_util.h>

#include <libgnssins/libgnssins.h>

#include "GnssInsAdapter.h"
#include "BufferGnss.h"

using libgnssmelco::BufferGnss;
using libgnssmelco::GnssInsAdapter;

struct GnssIns
{
    ~GnssIns();

    ::android::sp<libgnssins::Batch> batch;
    ::android::sp<libgnssins::ThreadIns> threadIns;
    ::android::sp<libgnssins::ThreadImu> threadImu;
    ::android::sp<libgnssins::ThreadTiming> threadTiming;
    ::android::sp<GnssInsAdapter> gnssAdapter;
};

static pthread_mutex_t gMutex = PTHREAD_MUTEX_INITIALIZER;
static GnssIns gGnssIns{};
static thread_local ::android::sp<GnssInsAdapter> tGnssAdapter{};

static int initialize(GnssIns& gnssIns);
static void finalize(GnssIns& gnssIns);

/*
 * This dtor should be called by __cxa_finalize()
 * on exit (the C runtime library) or early shared library unload (dlclose()).
 */
GnssIns::~GnssIns()
{
    pthread_mutex_lock(&gMutex);
    {
        finalize(*this);
    }
    pthread_mutex_unlock(&gMutex);
}

static int
initialize(GnssIns& gnssIns)
{
    LOC_LOGD("%s]: ", __func__);

    if (gnssIns.gnssAdapter != nullptr) {
        LOC_LOGW("%s]: already initialized", __func__);
        return 0;
    }

    libgnssins::conf::configure();
    libgnssins::log::initialize();

    ::android::sp<libgnssins::Batch> batch =
          new libgnssins::Batch(libgnssins::bufferAllocators<BufferGnss>());
    if (batch == nullptr) {
        LOC_LOGE("%s]: new libgnssins::Batch() returns nullptr", __func__);
        return -ENOMEM;
    }

    ::android::sp<GnssInsAdapter> gnssAdapter =
          new GnssInsAdapter(batch);
    if (gnssAdapter == nullptr) {
        LOC_LOGE("%s]: new libgnssins::GnssInsAdapter() returns nullptr", __func__);
        return -ENOMEM;
    }

    ::android::sp<libgnssins::ContextTiming> contextTiming =
          new libgnssins::ContextTiming();
    if (contextTiming == nullptr) {
        LOC_LOGE("%s]: new libgnssins::ContextTiming() returns nullptr", __func__);
        return -ENOMEM;
    }

    ::android::sp<libgnssins::ContextImu> contextImu =
          new libgnssins::ContextImu(
              batch, contextTiming, libgnssins::VclCmd1284CmdF987::choose());
    if (contextImu == nullptr) {
        LOC_LOGE("%s]: new libgnssins::ContextImu() returns nullptr", __func__);
        return -ENOMEM;
    }

    libgnssins::InsInput insInput{
        std::bind(
            std::mem_fn(&GnssInsAdapter::gnssToNgpsCb), gnssAdapter,
            std::placeholders::_1, std::placeholders::_2, std::placeholders::_3)
    };

    libgnssins::InsReport insReport{
        std::bind(
            std::mem_fn(&GnssInsAdapter::reportInsPositionCb), gnssAdapter,
            std::placeholders::_1),
        std::bind(
            std::mem_fn(&GnssInsAdapter::reportGnssPositionCb), gnssAdapter,
            std::placeholders::_1)
    };

    ::android::sp<libgnssins::ContextIns> contextIns =
          new libgnssins::ContextIns(
              batch, contextTiming, contextImu, insInput, insReport);
    if (contextIns == nullptr) {
        LOC_LOGE("%s]: new libgnssins::ContextIns() returns nullptr", __func__);
        return -ENOMEM;
    }

    ::android::sp<libgnssins::ThreadTiming> threadTiming =
          new libgnssins::ThreadTiming(contextTiming);
    if (threadTiming == nullptr) {
        LOC_LOGE("%s]: new libgnssins::ThreadTiming() returns nullptr", __func__);
        return -ENOMEM;
    }

    ::android::sp<libgnssins::ThreadImu> threadImu =
          new libgnssins::ThreadImu(contextImu);
    if (threadImu == nullptr) {
        LOC_LOGE("%s]: new libgnssins::ThreadImu() returns nullptr", __func__);
        return -ENOMEM;
    }

    ::android::sp<libgnssins::ThreadIns> threadIns =
          new libgnssins::ThreadIns(contextIns);
    if (threadIns == nullptr) {
        LOC_LOGE("%s]: new libgnssins::ThreadIns() returns nullptr", __func__);
        return -ENOMEM;
    }

    gnssIns.batch = batch;
    gnssIns.threadIns = threadIns;
    gnssIns.threadImu = threadImu;
    gnssIns.threadTiming = threadTiming;
    gnssIns.gnssAdapter = gnssAdapter;

    threadIns->run("ContextIns");
    threadImu->run("ContextImu");
    threadTiming->run("ContextTiming");

    return 0;
}

static void
finalize(GnssIns& gnssIns)
{
    LOC_LOGD("%s]: ", __func__);

    if (gnssIns.gnssAdapter == nullptr) {
        LOC_LOGW("%s]: not initialized", __func__);
        return;
    }

    if (gnssIns.threadIns != nullptr) {
        LOC_LOGD("%s]: threadIns->requestExit() / join()", __func__);
        if (gnssIns.batch != nullptr) {
            gnssIns.batch->submitMsg({libgnssins::MSG_ID_STOP, {}});
        }
        gnssIns.threadIns->requestExit();
        // ContextIns::execute() can still wait for Batch::transact().
        if (gnssIns.batch != nullptr) {
            gnssIns.batch->submitMsg({libgnssins::MSG_ID_STOP, {}});
        }
        gnssIns.threadIns->join();
    }

    if (gnssIns.threadImu != nullptr) {
        LOC_LOGD("%s]: threadImu->requestExitAndWait()", __func__);
        gnssIns.threadImu->requestExitAndWait();
        gnssIns.threadImu->tearDown();
    }

    if (gnssIns.threadTiming != nullptr) {
        LOC_LOGD("%s]: threadTiming->requestExitAndWait()", __func__);
        gnssIns.threadTiming->requestExitAndWait();
    }

    gnssIns.gnssAdapter = nullptr;
    gnssIns.threadIns = nullptr;
    gnssIns.threadImu = nullptr;
    gnssIns.threadTiming = nullptr;
    gnssIns.batch = nullptr;

    libgnssins::log::finalize();

    LOC_LOGD("%s]: gnssIns.gnssAdapter == %p", __func__, gnssIns.gnssAdapter.get());
}

static void
initialize()
{
    pthread_mutex_lock(&gMutex);
    {
        initialize(gGnssIns);
        tGnssAdapter = gGnssIns.gnssAdapter;
    }
    pthread_mutex_unlock(&gMutex);
}

static void
deinitialize()
{
    pthread_mutex_lock(&gMutex);
    {
        tGnssAdapter = nullptr;
        finalize(gGnssIns);
    }
    pthread_mutex_unlock(&gMutex);
}

static void
addClient(LocationAPI* client, const LocationCallbacks& callbacks)
{
    if (tGnssAdapter == nullptr) {
        return;
    }

    tGnssAdapter->addClientCommand(client, callbacks);
}

static void
removeClient(LocationAPI* client, removeClientCompleteCallback rmClientCb)
{
    if (tGnssAdapter == nullptr) {
        return;
    }

    tGnssAdapter->removeClientCommand(client, rmClientCb);
}

static void
requestCapabilities(LocationAPI* client)
{
    if (tGnssAdapter == nullptr) {
        return;
    }

    tGnssAdapter->requestCapabilitiesCommand(client);
}

static uint32_t
startTracking(LocationAPI* client, TrackingOptions& options)
{
    if (tGnssAdapter == nullptr) {
        return 0;
    }

    return tGnssAdapter->startTrackingInsCommand(client, options);
}

static void
updateTrackingOptions(LocationAPI* client, uint32_t id, TrackingOptions& options)
{
    if (tGnssAdapter == nullptr) {
        return;
    }

    tGnssAdapter->updateTrackingOptionsInsCommand(client, id, options);
}

static void
stopTracking(LocationAPI* client, uint32_t id)
{
    if (tGnssAdapter == nullptr) {
        return;
    }

    tGnssAdapter->stopTrackingCommand(client, id);
}

static void
gnssNiResponse(LocationAPI* client, uint32_t id, GnssNiResponse response)
{
    if (tGnssAdapter == nullptr) {
        return;
    }

    tGnssAdapter->gnssNiResponseCommand(client, id, response);
}

static void
setControlCallbacks(LocationControlCallbacks& controlCallbacks)
{
    if (tGnssAdapter == nullptr) {
        return;
    }

    return tGnssAdapter->setControlCallbacksCommand(controlCallbacks);
}

static uint32_t
enable(LocationTechnologyType techType)
{
    if (tGnssAdapter == nullptr) {
        return 0;
    }

    return tGnssAdapter->enableCommand(techType);
}

static void
disable(uint32_t id)
{
    if (tGnssAdapter == nullptr) {
        return;
    }

    return tGnssAdapter->disableCommand(id);
}

static uint32_t*
gnssUpdateConfig(GnssConfig config)
{
    if (tGnssAdapter == nullptr) {
        return nullptr;
    }

    return tGnssAdapter->gnssUpdateConfigCommand(config);
}

static uint32_t*
gnssGetConfig(GnssConfigFlagsMask mask)
{
    if (tGnssAdapter == nullptr) {
        return nullptr;
    }

    return tGnssAdapter->gnssGetConfigCommand(mask);
}

static void
gnssUpdateSvTypeConfig(GnssSvTypeConfig& config)
{
    if (tGnssAdapter == nullptr) {
        return;
    }

    return tGnssAdapter->gnssUpdateSvTypeConfigCommand(config);
}

static void
gnssGetSvTypeConfig(GnssSvTypeConfigCallback& callback)
{
    if (tGnssAdapter == nullptr) {
        return;
    }

    return tGnssAdapter->gnssGetSvTypeConfigCommand(callback);
}

static void
gnssResetSvTypeConfig()
{
    if (tGnssAdapter == nullptr) {
        return;
    }

    return tGnssAdapter->gnssResetSvTypeConfigCommand();
}

static uint32_t
gnssDeleteAidingData(GnssAidingData& data)
{
    if (tGnssAdapter == nullptr) {
        return 0;
    }

    return tGnssAdapter->gnssDeleteAidingDataCommand(data);
}

static void
gnssUpdateXtraThrottle(const bool enabled)
{
    if (tGnssAdapter == nullptr) {
        return;
    }

    tGnssAdapter->gnssUpdateXtraThrottleCommand(enabled);
}

static void
injectLocation(double latitude, double longitude, float accuracy)
{
    if (tGnssAdapter == nullptr) {
        return;
    }

    tGnssAdapter->injectLocationCommand(latitude, longitude, accuracy);
}

static void
injectTime(int64_t time, int64_t timeReference, int32_t uncertainty)
{
    if (tGnssAdapter == nullptr) {
        return;
    }

    tGnssAdapter->injectTimeCommand(time, timeReference, uncertainty);
}

static void
agpsInit(const AgpsCbInfo& cbInfo)
{
    if (tGnssAdapter == nullptr) {
        return;
    }

    tGnssAdapter->initAgpsCommand(cbInfo);
}

static void
agpsDataConnOpen(AGpsExtType agpsType, const char* apnName, int apnLen, int ipType)
{
    if (tGnssAdapter == nullptr) {
        return;
    }

    tGnssAdapter->dataConnOpenCommand(
        agpsType, apnName, apnLen, (AGpsBearerType)ipType);
}

static void
agpsDataConnClosed(AGpsExtType agpsType)
{
    if (tGnssAdapter == nullptr) {
        return;
    }

    tGnssAdapter->dataConnClosedCommand(agpsType);
}

static void
agpsDataConnFailed(AGpsExtType agpsType)
{
    if (tGnssAdapter == nullptr) {
        return;
    }

    tGnssAdapter->dataConnFailedCommand(agpsType);
}

static void
getDebugReport(GnssDebugReport& report)
{
    if (tGnssAdapter == nullptr) {
        return;
    }

    tGnssAdapter->getDebugReport(report);
}

static void
updateConnectionStatus(bool connected, int8_t type,
                       bool roaming, NetworkHandle networkHandle) {
    if (tGnssAdapter == nullptr) {
        return;
    }

    tGnssAdapter->getSystemStatus()->eventConnectionStatus(
        connected, type,roaming, networkHandle);
}

static void
odcpiInit(const OdcpiRequestCallback& callback, OdcpiPrioritytype priority)
{
    if (tGnssAdapter == nullptr) {
        return;
    }

    tGnssAdapter->initOdcpiCommand(callback, priority);
}

static void
odcpiInject(const Location& location)
{
    if (tGnssAdapter == nullptr) {
        return;
    }

    tGnssAdapter->injectOdcpiCommand(location);
}

static void
blockCPI(double latitude, double longitude, float accuracy,
                     int blockDurationMsec, double latLonDiffThreshold) {
    if (tGnssAdapter == nullptr) {
        return;
    }

    tGnssAdapter->blockCPICommand(latitude, longitude, accuracy,
                                  blockDurationMsec, latLonDiffThreshold);
}

static void
getGnssEnergyConsumed(GnssEnergyConsumedCallback energyConsumedCb)
{
    if (tGnssAdapter == nullptr) {
        return;
    }

    tGnssAdapter->getGnssEnergyConsumedCommand(energyConsumedCb);
}

static void
enableNfwLocationAccess(bool enable)
{
    if (tGnssAdapter == nullptr) {
        return;
    }

    tGnssAdapter->nfwControlCommand(enable);
}

static void
nfwInit(const NfwCbInfo& cbInfo)
{
    if (tGnssAdapter == nullptr) {
        return;
    }

    tGnssAdapter->initNfwCommand(cbInfo);
}

static void
getPowerStateChanges(std::function<void(bool)> powerStateCb)
{
    if (tGnssAdapter == nullptr) {
        return;
    }

    tGnssAdapter->getPowerStateChangesCommand(powerStateCb);
}

static void
injectLocationExt(const GnssLocationInfoNotification &locationInfo)
{
   if (tGnssAdapter == nullptr) {
        return;
    }

    tGnssAdapter->injectLocationExtCommand(locationInfo);
}

static void
updateBatteryStatus(bool charging)
{
    if (tGnssAdapter == nullptr) {
        return;
    }

    tGnssAdapter->getSystemStatus()->updatePowerConnectState(charging);
}

static void
updateSystemPowerState(PowerStateType systemPowerState)
{
   if (tGnssAdapter == nullptr) {
        return;
    }

    tGnssAdapter->updateSystemPowerStateCommand(systemPowerState);
}

static uint32_t
setConstrainedTunc (bool enable, float tuncConstraint, uint32_t energyBudget)
{
    if (tGnssAdapter == nullptr) {
        return 0;
    }

    return tGnssAdapter->setConstrainedTuncCommand(enable, tuncConstraint, energyBudget);
}

static uint32_t
setPositionAssistedClockEstimator(bool enable)
{
    if (tGnssAdapter == nullptr) {
        return 0;
    }

    return tGnssAdapter->setPositionAssistedClockEstimatorCommand(enable);
}

static uint32_t
gnssUpdateSvConfig(const GnssSvTypeConfig& svTypeConfig, const GnssSvIdConfig& svIdConfig)
{
    if (tGnssAdapter == nullptr) {
        return 0;
    }

    return tGnssAdapter->gnssUpdateSvConfigCommand(svTypeConfig, svIdConfig);
}

static uint32_t
gnssResetSvConfig()
{
    if (tGnssAdapter == nullptr) {
        return 0;
    }

    return tGnssAdapter->gnssResetSvConfigCommand();
}

static uint32_t
configLeverArm(const LeverArmConfigInfo& configInfo)
{
    if (tGnssAdapter == nullptr) {
        return 0;
    }

    return tGnssAdapter->configLeverArmCommand(configInfo);
}

static bool
isSS5HWEnabled()
{
    if (tGnssAdapter == nullptr) {
        return false;
    }

    return tGnssAdapter->isSS5HWEnabled();
}

static uint32_t
configRobustLocation(bool enable, bool enableForE911)
{
    if (tGnssAdapter == nullptr) {
        return 0;
    }

    return tGnssAdapter->configRobustLocationCommand(enable, enableForE911);
}

static const GnssInterface gGnssInterface = {
    sizeof(GnssInterface),
    initialize,
    deinitialize,
    addClient,
    removeClient,
    requestCapabilities,
    startTracking,
    updateTrackingOptions,
    stopTracking,
    gnssNiResponse,
    setControlCallbacks,
    enable,
    disable,
    gnssUpdateConfig,
    gnssGetConfig,
    gnssUpdateSvTypeConfig,
    gnssGetSvTypeConfig,
    gnssResetSvTypeConfig,
    gnssDeleteAidingData,
    gnssUpdateXtraThrottle,
    injectLocation,
    injectTime,
    agpsInit,
    agpsDataConnOpen,
    agpsDataConnClosed,
    agpsDataConnFailed,
    getDebugReport,
    updateConnectionStatus,
    odcpiInit,
    odcpiInject,
    blockCPI,
    getGnssEnergyConsumed,
    enableNfwLocationAccess,
    nfwInit,
    getPowerStateChanges,
    injectLocationExt,
    updateBatteryStatus,
    updateSystemPowerState,
    setConstrainedTunc,
    setPositionAssistedClockEstimator,
    gnssUpdateSvConfig,
    gnssResetSvConfig,
    configLeverArm,
    configRobustLocation,
    isSS5HWEnabled,
};

extern "C"
const GnssInterface*
getGnssInterface()
{
    gGnssInterface.initialize();
    return &gGnssInterface;
}

extern "C"
::vendor::mitsubishielectric::ahu::hardware::gnss::V1_0::IGnssIns*
getGnssInsInterface()
{
    return tGnssAdapter.get();
}
