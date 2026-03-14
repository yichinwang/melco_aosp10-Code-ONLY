/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Log/RvcmI2cLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using namespace ::mitsubishielectric::ahu::logdoglib;

namespace {
const int INVALID_LOG_ID{0xFF};
const int DIAGNOSTIC_REQUEST{0x3C};
const int DIAGNOSTIC_RESPONSE{0x3D};
const int GRID_ZOOM_REQUEST{0x40};
const int SYSTEM_STATUS{0x42};
const int VEHICLE_UPDATE_1{0x46};
const int VEHICLE_UPDATE_2{0x48};
const int POWER_SHUTDOWN_NOTIFCATION{0x50};
}  // namespace

int ConvertELvdsMsgIdToLogId(const ELvdsMsgIds msgId)
{
    int logId{INVALID_LOG_ID};
    switch (msgId) {
    case ELvdsMsgIds::FirmwareRequest:
        logId = DIAGNOSTIC_REQUEST;
        break;
    case ELvdsMsgIds::FirmwareResponse:
        logId = DIAGNOSTIC_RESPONSE;
        break;
    case ELvdsMsgIds::GridZoomRequest:
        logId = GRID_ZOOM_REQUEST;
        break;
    case ELvdsMsgIds::SystemStatus:
        logId = SYSTEM_STATUS;
        break;
    case ELvdsMsgIds::VehicleUpdate1:
        logId = VEHICLE_UPDATE_1;
        break;
    case ELvdsMsgIds::VehicleUpdate2:
        logId = VEHICLE_UPDATE_2;
        break;
    case ELvdsMsgIds::ShutDownNotification:
        logId = POWER_SHUTDOWN_NOTIFCATION;
        break;
    default:
        break;
    }
    return logId;
}

void InitializeRvcmI2cLog() { LogdogCyclic::getInstance(LogFuncId::RVCM_I2C).initialize(); }

void TerminateRvcmI2cLog() { LogdogCyclic::getInstance(LogFuncId::RVCM_I2C).terminate(); }

void LogRvcmI2c(const ELvdsMsgIds msgId, const uint8_t msgLen, const std::vector<uint8_t>& msgData)
{
    int logId = ConvertELvdsMsgIdToLogId(msgId);
    if (logId != INVALID_LOG_ID) {
        if (msgData.size() >= msgLen) {
            LogdogCyclicData cyclog{logId};
            std::vector<uint8_t> logData{msgData.begin(), msgData.begin() + msgLen};
            if (logId != DIAGNOSTIC_REQUEST) {
                cyclog.put(msgLen);
            }
            else {
                // msgData for DIAGNOSTIC_REQUEST contains length byte(msgLen).
            }
            for (uint8_t d : logData) {
                cyclog.put(d);
            }
            LogdogCyclic::getInstance(LogFuncId::RVCM_I2C).write(cyclog.make(), LOG_LEVEL_INFO);
        }
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com