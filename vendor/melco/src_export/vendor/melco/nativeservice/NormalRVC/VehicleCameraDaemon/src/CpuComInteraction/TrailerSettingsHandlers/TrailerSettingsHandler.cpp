/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TrailerSettingsHandler.h"
#include "CpuComInteraction/DisplayView/Data/VcpuCmdDataConverter.h"
#include "CpuComInteraction/CpuComInteractionConstants.h"
#include "LVDS/MessageConverters/BitOrderConverter.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

const common::CpuCommand& TrailerSettingsHandler::getCommand() const
{
    return TRAILER_SURROUND_STATUS_NOTIFICATION;
}

const common::CpuCommand& TrailerSettingsHandler::getRequestCommand() const
{
    return TRAILER_SURROUND_STATUS_REQUEST;
}

bool TrailerSettingsHandler::process(const std::vector<uint8_t>& payload)
{
    bool result{true};
    TrailerSettingsData trailerSettingsData{};

    MLOGD(LogFuncId::NRVC, LogId::TrailerSettingsHandler_process_trailer_settings_notification);

    do {
        if (sizeof(TrailerSettingsData) > payload.size()) {
            MLOGW(LogFuncId::NRVC, LogId::TrailerSettingsHandler_process_data_size_is_wrong,
                  static_cast<uint32_t>(payload.size()));

            break;
        }

        if (!VcpuCmdDataConverter<TrailerSettingsData>::convert(payload, trailerSettingsData)) {
            MLOGW(LogFuncId::NRVC,
                  LogId::TrailerSettingsHandler_process_trailer_settings_convertation_failed);
            break;
        }

        mTrailerSettingsData.height = BitOrderConverter::changeBitsOrder(
            static_cast<uint16_t>(trailerSettingsData.height), 16);
        mTrailerSettingsData.length = BitOrderConverter::changeBitsOrder(
            static_cast<uint16_t>(trailerSettingsData.length), 16);
        mTrailerSettingsData.width = BitOrderConverter::changeBitsOrder(
            static_cast<uint16_t>(trailerSettingsData.width), 16);
        mTrailerSettingsData.type = trailerSettingsData.type;

        notifyListeners<&ITrailerSettingsDataListener::onTrailerSettingsData>(mTrailerSettingsData);
        result = true;

    } while (false);

    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
