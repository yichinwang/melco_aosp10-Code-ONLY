/**
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "VehicleHAL"

#include "CpuComClient.h"
#include "CpuComSubscription.h"
#include "VehicleHalLog.h"
#include "VehicleSpeedStorage.h"
#include "VendorVehicleHal.h"

#include <vhal_v2_0/EmulatedVehicleHal.h>
#include <vhal_v2_0/VehicleHalManager.h>

#include <hidl/HidlTransportSupport.h>
#include <log/log.h>

#include <memory>

using namespace android::hardware;
using namespace vendor::hardware::automotive::vehicle::V1_0;

using com::mitsubishielectric::ahu::cpucom::v2::ICpuCom;

int main(int /* argc */, char* /* argv */[])
{
    auto store = std::make_unique<VehiclePropertyStore>();
    auto hal = std::make_unique<impl::EmulatedVehicleHal>(store.get());
    auto emulator = std::make_unique<impl::VehicleEmulator>(hal.get());
    auto aospImpl = std::make_unique<VehicleHalManager>(hal.get());

    initLogMessages();

    VehicleSpeedStorage speedStorage{*hal.get()};

    std::shared_ptr<ICpuCom> cpuCom(ICpuCom::create());
    CpuComSubscription cpuComSubscription(cpuCom);
    CpuComClient cpuComClient{cpuCom, speedStorage, cpuComSubscription};
    ::android::sp<IVehicle> service = new VendorVehicleHal(*aospImpl.get(), speedStorage);

    configureRpcThreadpool(4 /*maxThreads*/, true /*callerWillJoin*/);

    ALOGI("Registering as service...");
    android::status_t status = service->registerAsService();
    if (status != android::OK) {
        ALOGE("Unable to register vehicle service (%d)", status);
        return 1;
    }

    ALOGI("Ready");
    joinRpcThreadpool();
    terminateLogMessages();

    return 0;
}
