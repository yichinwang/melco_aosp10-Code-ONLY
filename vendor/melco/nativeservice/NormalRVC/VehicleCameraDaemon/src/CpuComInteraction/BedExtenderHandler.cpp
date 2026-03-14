/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BedExtenderHandler.h"
#include "Log/VehicleCameraDaemonLog.h"

using std::vector;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

BedExtenderHandler::BedExtenderHandler(std::weak_ptr<ICameraActor> actor)
    : mBedExtenderActor(actor)
{
}

const common::CpuCommand& BedExtenderHandler::getCommand() const
{
    return BED_EXTENDER_NOTIFICATION;
}

const common::CpuCommand& BedExtenderHandler::getRequestCommand() const
{
    return BED_EXTENDER_REQUEST;
}

bool BedExtenderHandler::process(const vector<uint8_t>& payload)
{
    bool result{true};
    auto bedExtenderActor = mBedExtenderActor.lock();
    if (BED_EXTENDER_NOTIFICATION_DATA_SIZE != payload.size()) {
        MLOGW(LogFuncId::NRVC, LogId::BedExtenderHandler_process_Data_size_is_wrong,
              payload.size());

        result = false;
    }
    else if (BED_EXTENDER_FAIL_PRESENT == payload[BED_EXTENDER_FAIL_STS]) {
        MLOGW(LogFuncId::NRVC,
              LogId::BedExtenderHandler_process_Data_BedExtenderFailSts_Fail_Present);
    }
    else if (BED_EXTENDER_ACTIVE == payload[BED_EXTENDER_STS] ||
             INCOMPLETE_BED_EXTENDER_TRUE == payload[INCOMPLETE_BED_EXTENDER_STATUS]) {
        MLOGI(LogFuncId::NRVC, LogId::BedExtenderHandler_process_Data_data_is,
              payload[BED_EXTENDER_STS], payload[INCOMPLETE_BED_EXTENDER_STATUS]);
        if (bedExtenderActor) {
            if (!bedExtenderActor->enable()) {
                MLOGW(LogFuncId::NRVC,
                      LogId::BedExtenderHandler_process_failed_to_enable_bed_extender);
            }
        }
        else {
            MLOGW(LogFuncId::NRVC, LogId::BedExtenderHandler_process_bedExtender_actor_is_null);
        }
    }
    else if (BED_EXTENDER_NOT_ACTIVE == payload[BED_EXTENDER_STS] &&
             INCOMPLETE_BED_EXTENDER_FALSE == payload[INCOMPLETE_BED_EXTENDER_STATUS]) {
        MLOGI(LogFuncId::NRVC, LogId::BedExtenderHandler_process_Data_data_is,
              payload[BED_EXTENDER_STS], payload[INCOMPLETE_BED_EXTENDER_STATUS]);
        if (bedExtenderActor) {
            if (!bedExtenderActor->disable()) {
                MLOGW(LogFuncId::NRVC,
                      LogId::BedExtenderHandler_process_failed_to_disable_bed_extender);
            }
        }
        else {
            MLOGW(LogFuncId::NRVC, LogId::BedExtenderHandler_process_bedExtender_actor_is_null);
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::BedExtenderHandler_process_Data_not_active);
        result = false;
    }

    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
