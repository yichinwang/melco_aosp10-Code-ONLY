/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VehicleSpeedLogger.h"
#include "Base/CameraDaemonConstants.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

VehicleSpeedLogger::VehicleSpeedLogger()
    : mSpeed{0}
    , mLogSpeed{0}
{
}

void VehicleSpeedLogger::logSpeed(uint16_t speed)
{
    if (mSpeed != speed) {
        if (BEGIN_RANGE_SPEED <= speed && END_RANGE_SPEED >= speed &&
            ABS_SPEED_DIFF <= abs(static_cast<int>(mLogSpeed - speed))) {
            mLogSpeed = speed;
            MLOGD(LogFuncId::NRVC, LogId::VehicleSpeedLogger_onSpeed_current_speed,
                  static_cast<uint32_t>(mLogSpeed));
        }

        mSpeed = speed;
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
