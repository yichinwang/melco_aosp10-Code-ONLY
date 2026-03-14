/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigStatusProcessor.h"
#include "VehicleInfoDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

ConfigStatusProcessor::ConfigStatusProcessor()
    : mConfigStatusListener{nullptr}
{
}

void ConfigStatusProcessor::onConfigUpdated()
{
    if (mConfigStatusListener != nullptr) {
        MLOGI(LogFuncId::VID, LogId::ConfigStatusProcessor_notify_listener);
        mConfigStatusListener->onConfigUpdated();
    }
    else {
        MLOGI(LogFuncId::VID, LogId::ConfigStatusProcessor_listener_is_null);
    }
}

void ConfigStatusProcessor::registerConfigStatusListener(IConfigStatusListener& listener)
{
    if (mConfigStatusListener != nullptr) {
        MLOGD(LogFuncId::VID, LogId::ConfigStatusProcessor_listener_exist);
    }
    else {
        mConfigStatusListener = &listener;
    }
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
