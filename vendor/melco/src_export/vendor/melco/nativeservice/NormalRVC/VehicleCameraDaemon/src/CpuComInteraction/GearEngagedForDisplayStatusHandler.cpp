/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GearEngagedForDisplayStatusHandler.h"
#include "Base/CameraDaemonConstants.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

const common::CpuCommand& GearEngagedForDisplayStatusHandler::getCommand() const
{
    return GEAR_ENGAGED_STATUS_NOTIFICATION;
}

const common::CpuCommand& GearEngagedForDisplayStatusHandler::getRequestCommand() const
{
    return GEAR_ENGAGED_STATUS_REQUEST;
}

bool GearEngagedForDisplayStatusHandler::process(const std::vector<uint8_t>& payload)
{
    bool status{true};

    if (payload.size() < GEAR_ENGAGED_STATUS_DATA_SIZE) {
        status = false;
    }
    else {
        uint8_t readData = payload[GEAR_ENGAGED_STATUS_DATA_INDEX];

        EGearEngagedForDisplayStatus gearEngagedStatusValue =
            static_cast<EGearEngagedForDisplayStatus>(readData);
        switch (gearEngagedStatusValue) {
        case EGearEngagedForDisplayStatus::INITIALIZE:
        case EGearEngagedForDisplayStatus::GEAR_1:
        case EGearEngagedForDisplayStatus::GEAR_2:
        case EGearEngagedForDisplayStatus::GEAR_3:
        case EGearEngagedForDisplayStatus::GEAR_4:
        case EGearEngagedForDisplayStatus::GEAR_5:
        case EGearEngagedForDisplayStatus::GEAR_6:
        case EGearEngagedForDisplayStatus::GEAR_7:
        case EGearEngagedForDisplayStatus::GEAR_8:
        case EGearEngagedForDisplayStatus::GEAR_9:
        case EGearEngagedForDisplayStatus::P:
        case EGearEngagedForDisplayStatus::N:
        case EGearEngagedForDisplayStatus::R:
        case EGearEngagedForDisplayStatus::D:
        case EGearEngagedForDisplayStatus::L:
        case EGearEngagedForDisplayStatus::M:
        case EGearEngagedForDisplayStatus::S:
        case EGearEngagedForDisplayStatus::SNA:
            if (gearEngagedStatusValue != mGearEngagedStatus) {
                mGearEngagedStatus = gearEngagedStatusValue;
                notifyListeners<&IGearEngagedStatusListener::onGearEngagedStatusChanged>(
                    mGearEngagedStatus);

                MLOGI(LogFuncId::NRVC,
                      LogId::GearEngagedForDisplayStatusHandler_process_GearEngagedStatus_changed,
                      static_cast<uint8_t>(mGearEngagedStatus));
            }
            break;
        default:
            status = false;
            break;
        }
    }

    return status;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
