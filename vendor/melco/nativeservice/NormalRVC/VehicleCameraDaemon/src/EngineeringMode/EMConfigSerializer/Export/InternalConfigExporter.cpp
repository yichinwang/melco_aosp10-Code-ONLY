/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "InternalConfigExporter.h"

#include "EngineeringMode/EMConfigSerializer/Internal/Impl/ConfigFile.h"
#include "Log/VehicleCameraDaemonLog.h"
#include "EngineeringMode/EMConfigSerializer/XmlSerializerStrings.h"

#include "ConfigProvider/Config.h"

using std::lock_guard;
using std::make_shared;
using std::mutex;
using std::pair;
using std::string;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

InternalConfigExporter::InternalConfigExporter(
    IXmlFileCreator& xmlFileCreator,
    ICarConfigUpdater& configUpdater,
    std::initializer_list<IConfigImporterListenerRef> listeners,
    IFileWrapperFactory& fileWrapperFactory)
    : ExporterNotifier(listeners)
    , mXmlFileCreator(xmlFileCreator)
    , mConfigUpdater(configUpdater)
    , mFileWrapperFactory(fileWrapperFactory)
{
}

bool InternalConfigExporter::exportConfig(const ConfigData& cfgData)
{
    MLOGD(LogFuncId::NRVC, LogId::InternalConfigExporter_exportConfig_exportCameraConfig);

    auto result = false;
    lock_guard<mutex> lock(mConfigFileMutex);

    do {
        if (!mConfigFile && !createDefaultEmConfigFile()) {
            MLOGW(LogFuncId::NRVC,
                  LogId::InternalConfigExporter_exportConfig_failedCreateDefaultConfig);

            break;
        }

        auto configRoot = mConfigFile->configRoot();
        if (!configRoot) {
            MLOGW(LogFuncId::NRVC, LogId::InternalConfigExporter_exportConfig_configRootNull);

            break;
        }

        if (!mConfigUpdater.updateConfig(configRoot, cfgData)) {
            MLOGW(LogFuncId::NRVC, LogId::InternalConfigExporter_exportConfig_updateConfigFailed);

            break;
        }

        notify(mConfigFile);

        result = mConfigFile->write(InternalEMCfgFileName);

    } while (false);

    return result;
}

bool InternalConfigExporter::createDefaultEmConfigFile()
{
    auto result = false;

    do {
        if (!mXmlFileCreator.createXmlFile(InternalEMCfgFileName)) {
            MLOGW(LogFuncId::NRVC,
                  LogId::InternalConfigExporter_createDefaultEmConfigFile_writeContentFailed);

            break;
        }

        auto configFile = make_shared<ConfigFile>(mFileWrapperFactory);
        result = configFile->parse(InternalEMCfgFileName);
        if (result) {
            mConfigFile = configFile;
        }
        else {
            MLOGW(LogFuncId::NRVC,
                  LogId::InternalConfigExporter_createDefaultEmConfigFile_failedParseDefaultConfig);
        }
    } while (false);

    return result;
}

void InternalConfigExporter::onConfigImported(const IConfigFilePtr configFile)
{
    lock_guard<mutex> lock(mConfigFileMutex);
    mConfigFile = configFile;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
