/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AecpTimeoutControl.h"
#include "AvtpReceiver.h"
#include "AvtpSocket.h"
#include "Gpio.h"
#include "SystemPropertyBool.h"
#include "Timer.h"
#include "ZipFileReader.h"

#include "EpmdHolder.h"

#include "EpmdLog.h"

#include <Executors.h>
#include <PeriodicTaskExecutor.h>
#include <ThreadPool.h>

#include <hidl/HidlTransportSupport.h>

using namespace com::mitsubishielectric::ahu::appservice::epm::daemon::V1_0::implementation;

namespace common = com::mitsubishielectric::ahu::common;

static const std::string LOOPBACK_GPIO_PATH = "/sys/devices/platform/lan9360/cfg";
static const std::string HW_RESET_GPIO_PATH = "/sys/devices/platform/lan9360/rst_n";
static const std::string VBUS_GPIO_PATH = "/sys/devices/platform/lan9360/vbus";

int main()
{
    initLogMessages();

    AvtpSocket avtpSocket;
    AvtpReceiver avtpReceiver{avtpSocket};

    Gpio loopbackGpio{LOOPBACK_GPIO_PATH};
    Gpio hwResetGpio{HW_RESET_GPIO_PATH};
    Gpio vbusGpio{VBUS_GPIO_PATH};

    AecpTimeoutControl aecpTimeoutControl;
    AecpTimeoutControl aecpResponseTimeoutControl;

    common::SingleThreadExecutor healthCheckExecutor;
    common::PeriodicTaskExecutor healthCheckPeriodicExecutor{healthCheckExecutor};

    common::SingleThreadExecutor diagExecutor;
    common::PeriodicTaskExecutor diagPeriodicExecutor{diagExecutor};

    common::SingleThreadExecutor updateFsmExecutor;
    common::SingleThreadExecutor fdrFsmExecutor;

    ZipFileReader zipFileReader;

    common::SingleThreadExecutor stopDiagReadTimerExecutor;
    Timer stopDiagReadTimer{stopDiagReadTimerExecutor};
    SystemPropertyBool systemPropertyBool;

    EpmdHolder holder{avtpSocket,
                      avtpReceiver,
                      loopbackGpio,
                      hwResetGpio,
                      vbusGpio,
                      aecpTimeoutControl,
                      aecpResponseTimeoutControl,
                      healthCheckPeriodicExecutor,
                      diagPeriodicExecutor,
                      updateFsmExecutor,
                      fdrFsmExecutor,
                      zipFileReader,
                      stopDiagReadTimer,
                      systemPropertyBool};

    common::ThreadPool threadPool{2};
    threadPool.push([objectPtr = &aecpTimeoutControl] { objectPtr->mainLoop(); });
    threadPool.push([objectPtr = &aecpResponseTimeoutControl] { objectPtr->mainLoop(); });

    android::hardware::configureRpcThreadpool(1, true);
    const android::status_t status = holder.getService()->registerAsService();

    if (status == android::OK) {
        MLOGI(LogId::service_halStarted);
        android::hardware::joinRpcThreadpool();
    }

    MLOGE(LogId::service_cannotStartHal);

    terminateLogMessages();

    return -1;
}
