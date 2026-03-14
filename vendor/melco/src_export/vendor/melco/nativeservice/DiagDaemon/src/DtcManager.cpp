/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DtcManager.h"
#include "CommandListener.h"
#include "CpuCom.h"
#include "CpuComClient.h"
#include "DiagDaemonLog.h"
#include "Log.h"
#include <algorithm>
#include <fstream>
#include <functional>
#include <iterator>
#include <memory>

#include "DtcManagerUtility.h"
#include "EventHandlers/EventNames.h"
#include "uEvent/UEventObserver.h"

void com::mitsubishielectric::ahu::diagdaemon::DtcManager::threadFunction()
{
    while (true) {
        sleep(3600);
        MLOGV(common::diag_daemon, DaemonIsAlive);
    }
}

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace diagdaemon {

class DtcManagerUtility;

DtcManager::DtcManager() {}

DtcManager::~DtcManager() {}

void DtcManager::notificationHandler(const std::string& event_name, int status) const
{
    MLOGI(common::FunctionID::diag_daemon, LogID::DtcManager_NotificationHandler_Called, status,
          event_name);
    DtcData::getInstance().observers_.at(event_name)(status);
}

void DtcManager::initialize()
{
    MLOGD(common::FunctionID::diag_daemon, LogID::DaemonStarted);

    dtcManagerUtility.initialize();

    if (!DtcData::getInstance().mCpuCommClient.start()) {
        MLOGE(common::FunctionID::diag_daemon, LogID::CpuComClient_start_CpuCom_is_not_initialized);
    }
    else {
        MLOGI(common::FunctionID::diag_daemon, LogID::CpuComClient_started);
    }

    setupProperty();

    UEventObserver* uEventObserver = &UEventObserver::getInstance();

    DtcData::getInstance().mTouchScreenLocketEventHandler.eventSetup();
    DtcData::getInstance().mUsbMediaHubOpenCircuitEventHandler.eventSetup();
    DtcData::getInstance().mUsbMediaHubOverCurrentEventHandler.eventSetup();
    DtcData::getInstance().mDcsdTouchscreenLockEventHandler.eventSetup();
    DtcData::getInstance().mDcsdOpenCircuitEventHandler.eventSetup();

    uEventObserver->startEventWait();
    DtcData::getInstance().mStartupSplashCopyEventHandler.eventSetup();
    threadFunction();
}

void DtcManager::setupProperty()
{
    uint8_t archi = getVehicleInfo(mArchi);
    std::string property = "";
    std::string key_string = "";
    uint8_t columnIndex = 0;
    uint8_t carline = 0;
    uint8_t brandLine = 0;
    MLOGI(common::FunctionID::diag_daemon, LogID::VehicleInfo, archi);
    if (archi == 0x03) {
        carline = getVehicleInfo(mPNetVehicleLine);
        brandLine = getVehicleInfo(mPNetVehicleBrand);
        key_string = mPNetVehicleLine;
    }
    else {
        carline = getVehicleInfo(mProxiVehicleLine);
        brandLine = getVehicleInfo(mProxiBrand);
        key_string = mProxiVehicleLine;
    }
    auto carlineString = std::to_string(carline);
    auto brandLineString = std::to_string(brandLine);

    std::string themeConfig;
    if (carline == 0 || brandLine == 0) {
        // Carline or brandLine is wrong
        MLOGI(common::FunctionID::diag_daemon, LogID::VehicleInfoFail, carline, brandLine);
    }
    else {
        MLOGI(common::FunctionID::diag_daemon, LogID::VehicleInfo, carline);
        MLOGI(common::FunctionID::diag_daemon, LogID::VehicleInfo, brandLine);

        property = android_property_get();
        std::ifstream csv("/vendor/etc/PSD_ThemeLoadConfig/THEME_LOAD_CONFIG.CSV");
        if (csv.is_open()) {
            columnIndex = findColumnIndex(csv, key_string);
            MLOGD(common::FunctionID::diag_daemon, LogID::FuseReader_appShutdownFailed,
                  columnIndex);
            for (CSVIterator it(csv); it != CSVIterator(); ++it) {
                if ((*it)[columnIndex] == carlineString) {
                    if ((*it)[columnIndex + 1] == brandLineString) {
                        MLOGD(common::FunctionID::diag_daemon, LogID::VehicleInfo_Match);
                        MLOGD(common::FunctionID::diag_daemon, LogID::VehicleInfo_S1,
                              (*it)[columnIndex]);
                        MLOGD(common::FunctionID::diag_daemon, LogID::VehicleInfo_S2,
                              (*it)[columnIndex + 1]);
                        MLOGD(common::FunctionID::diag_daemon, LogID::VehicleInfo_S3,
                              (*it)[columnIndex + 2]);
                        themeConfig = (*it)[columnIndex + 2];
                        break;
                    }
                }
                MLOGD(common::FunctionID::diag_daemon, LogID::VehicleInfo_IF_Exit);
            }
            MLOGD(common::FunctionID::diag_daemon, LogID::VehicleInfo_For_Exit);
        }
        else {
            MLOGI(common::FunctionID::diag_daemon, LogID::VehicleInfo_CSVFail);
        }

        if ((property == "None") || (std::to_string(carline) != themeConfig) ||
            (std::to_string(brandLine) != themeConfig)) {
            int res = android_property_set(themeConfig);
            if (res != 0) {
                MLOGD(common::FunctionID::diag_daemon, LogID::VehicleInfo_Property_Set, res);
            }
        }
    }
}

void DtcManager::terminate()
{
    UEventObserver* uEventObserver = &UEventObserver::getInstance();
    uEventObserver->stop();

    MLOGD(common::FunctionID::diag_daemon, LogID::DaemonTerminated);
}

}  // namespace diagdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
