/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DefaultConfigExporter.h"

#include "EngineeringMode/EMConfigSerializer/XmlSerializerStrings.h"
#include "Log/VehicleCameraDaemonLog.h"

using std::lock_guard;
using std::mutex;
using std::string;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

DefaultConfigExporter::DefaultConfigExporter(ICarConfigUpdater& configUpdater)
    : mConfigUpdater(configUpdater)
{
}

bool DefaultConfigExporter::exportConfig(const CurrentConfigData& cfgData)
{
    auto result = false;
    lock_guard<mutex> lock(mConfigFileMutex);

    if (mConfigFile) {
        auto configRoot = mConfigFile->configRoot();
        if (configRoot) {
            if (mConfigUpdater.updateCurrentConfig(configRoot, cfgData)) {
                result = mConfigFile->write(DefaultCurrentCfgFileName);
            }
            else {
                MLOGW(LogFuncId::NRVC,
                      LogId::DefaultConfigExporter_exportConfig_updateConfigFailed);
            }
        }
        else {
            MLOGW(LogFuncId::NRVC, LogId::DefaultConfigExporter_exportConfig_configRootNull);
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::DefaultConfigExporter_exportConfig_configFileNull);
    }

    return result;
}

void DefaultConfigExporter::onConfigImported(const IConfigFilePtr configFile)
{
    lock_guard<mutex> lock(mConfigFileMutex);

    mConfigFile = configFile;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
