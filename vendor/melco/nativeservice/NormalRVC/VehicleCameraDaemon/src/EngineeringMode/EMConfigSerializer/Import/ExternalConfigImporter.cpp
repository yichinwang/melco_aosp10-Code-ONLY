/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ExternalConfigImporter.h"

#include "EngineeringMode/EMConfigSerializer/Internal/Impl/ConfigFile.h"
#include "Log/VehicleCameraDaemonLog.h"

#include "EngineeringMode/EMConfigSerializer/XmlSerializerStrings.h"

using std::make_shared;
using std::string;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

ExternalConfigImporter::ExternalConfigImporter(
    ICarConfigBuilder& configBuilder,
    IUsbMountDetector& usbMountDetector,
    std::initializer_list<IConfigImporterListenerRef> listeners,
    IFileWrapperFactory& fileWrapperFactory)

    : ExporterNotifier(listeners)
    , mConfigBuilder(configBuilder)
    , mUsbMountDetector(usbMountDetector)
    , mFileWrapperFactory(fileWrapperFactory)
{
}

bool ExternalConfigImporter::importConfig(ConfigData& cfgData)
{
    MLOGD(LogFuncId::NRVC, LogId::ExternalConfigImporter_importConfig_importCameraConfig);

    auto result = false;

    do {
        auto usbMounts = mUsbMountDetector.getUsbMounts();
        auto usbMount = usbMounts.begin();
        if (usbMount == usbMounts.end()) {
            MLOGW(LogFuncId::NRVC, LogId::ExternalConfigImporter_importConfig_usbNotFound);

            break;
        }

        auto xmlFullFileName = (*usbMount).append(ExternalEMCfgFileName);

        MLOGD(LogFuncId::NRVC, LogId::ExternalConfigImporter_importConfig_importConfigFromFile,
              xmlFullFileName.c_str());

        auto configFile = make_shared<ConfigFile>(mFileWrapperFactory);
        if (!configFile->parse(xmlFullFileName)) {
            MLOGW(LogFuncId::NRVC, LogId::ExternalConfigImporter_importConfig_parseConfigFailed);

            break;
        }

        auto cfgRoot = configFile->configRoot();
        if (!cfgRoot) {
            MLOGW(LogFuncId::NRVC, LogId::ExternalConfigImporter_importConfig_configRootNull);

            break;
        }

        mConfigFile = configFile;
        notify(mConfigFile);

        cfgData.mCameras.clear();

        result = mConfigBuilder.buildConfigData(cfgRoot, cfgData);
    } while (false);

    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
