/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FilePoller.h"
#include "LcdStatusDaemon.h"
#include "LcdStatusDaemonLog.h"
#include "LcdStatusNotificator.h"
#include "SysfsNode.h"

#include <hidl/HidlTransportSupport.h>

using namespace com::mitsubishielectric::ahu::appservice::lcdstatus::daemon::V1_0;
using namespace com::mitsubishielectric::ahu::appservice::lcdstatus::daemon::V1_0::implementation;

static constexpr const char* SYS_LCD_STATUS_PATH = "/sys/devices/platform/acsd-panel/error";
static constexpr size_t BUFFER_SIZE = 1;

int main()
{
    initLogMessages();

    SysfsNode sysfsNode{SYS_LCD_STATUS_PATH, BUFFER_SIZE};
    LcdStatusNotificator lcdStatusNotificator;
    FilePoller filePoller{lcdStatusNotificator, sysfsNode};

    android::sp<ILcdStatusDaemon> service = new LcdStatusDaemon{lcdStatusNotificator, filePoller};

    android::hardware::configureRpcThreadpool(1, true);
    android::status_t status = service->registerAsService();

    if (status == android::OK) {
        MLOGI(LogId::Daemon_halStarted);
        android::hardware::joinRpcThreadpool();
    }

    MLOGE(LogId::Daemon_cannotStartHal);

    terminateLogMessages();

    return EXIT_FAILURE;
}
