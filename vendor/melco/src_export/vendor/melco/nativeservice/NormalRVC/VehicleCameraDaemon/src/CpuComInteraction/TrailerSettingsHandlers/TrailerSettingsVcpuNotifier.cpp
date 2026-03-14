/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TrailerSettingsVcpuNotifier.h"
#include "CpuComInteraction/CpuCommands.h"
#include "LVDS/MessageConverters/BitOrderConverter.h"
#include "Log/VehicleCameraDaemonLog.h"

#include "CpuComInteraction/DisplayView/Data/VcpuCmdDataConverter.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

TrailerSettingsVcpuNotifier::TrailerSettingsVcpuNotifier(ICpuComClient& cpuComClient)
    : mCpuComClient{cpuComClient}
{
}

bool TrailerSettingsVcpuNotifier::notifyTrailerSettings(
    const TrailerSettingsData& settingsData) const
{
    bool status{false};
    std::vector<uint8_t> data{};

    do {
        TrailerSettingsData trailerSettingsData{
            BitOrderConverter::changeBitsOrder(static_cast<uint16_t>(settingsData.height), 16),
            BitOrderConverter::changeBitsOrder(static_cast<uint16_t>(settingsData.length), 16),
            static_cast<ETrailerType>(settingsData.type),
            BitOrderConverter::changeBitsOrder(static_cast<uint16_t>(settingsData.width), 16)};

        if (!VcpuCmdDataConverter<TrailerSettingsData>::convert(trailerSettingsData, data)) {
            MLOGW(LogFuncId::NRVC,
                  LogId ::TrailerSettingsVcpuNotifier_notifyTrailerSettings_filedToConvert);
            break;
        }

        if (!mCpuComClient.sendCommand(TRAILER_SURROUND_SETTINGS_REQUEST, data)) {
            MLOGW(LogFuncId::NRVC,
                  LogId::TrailerSettingsVcpuNotifier_notifyTrailerSettings_errorSentCommand,
                  convertCpuCommand(TRAILER_SURROUND_SETTINGS_REQUEST));
            break;
        }

        status = true;

    } while (false);

    return status;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
