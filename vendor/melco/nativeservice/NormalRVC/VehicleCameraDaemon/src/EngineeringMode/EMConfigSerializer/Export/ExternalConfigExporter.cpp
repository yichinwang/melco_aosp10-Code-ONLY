/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ExternalConfigExporter.h"

#include "Log/VehicleCameraDaemonLog.h"
#include "EngineeringMode/EMConfigSerializer/XmlSerializerStrings.h"

using std::lock_guard;
using std::mutex;
using std::string;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

ExternalConfigExporter::ExternalConfigExporter(ICarConfigUpdater& configUpdater,
                                               IUsbMountDetector& usbMountDetector)

    : mConfigUpdater(configUpdater)
    , mUsbMountDetector(usbMountDetector)
{
}

bool ExternalConfigExporter::exportConfig(const ConfigData& cfgData)
{
    MLOGD(LogFuncId::NRVC, LogId::ExternalConfigExporter_exportConfig_exportCameraConfig);

    auto result = false;
    lock_guard<mutex> lock(mConfigFileMutex);

    if (mConfigFile) {
        const auto usbMounts = mUsbMountDetector.getUsbMounts();
        const auto usbMount = usbMounts.cbegin();
        if (usbMount != usbMounts.cend()) {
            auto configRoot = mConfigFile->configRoot();
            if (configRoot) {
                if (mConfigUpdater.updateConfig(configRoot, cfgData)) {
                    auto xmlFullFileName = (*usbMount) + ExternalEMCfgFileName;
                    result = mConfigFile->write(xmlFullFileName);
                }
                else {
                    MLOGW(LogFuncId::NRVC,
                          LogId::ExternalConfigExporter_exportConfig_updateConfigFailed);
                }
            }
            else {
                MLOGW(LogFuncId::NRVC, LogId::ExternalConfigExporter_exportConfig_configRootNull);
            }
        }
        else {
            MLOGW(LogFuncId::NRVC, LogId::ExternalConfigExporter_exportConfig_usbNotDetected);
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::ExternalConfigExporter_exportConfig_configFileNull);
    }

    return result;
}

void ExternalConfigExporter::onConfigImported(const IConfigFilePtr configFile)
{
    lock_guard<mutex> lock(mConfigFileMutex);
    mConfigFile = configFile;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
