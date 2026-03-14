/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "InternalConfigImporter.h"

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

InternalConfigImporter::InternalConfigImporter(
    IXmlFileCreator& xmlFileCreator,
    ICarConfigBuilder& configBuilder,
    std::initializer_list<IConfigImporterListenerRef> listeners,
    IFileWrapperFactory& fileWrapperFactory)

    : ExporterNotifier(listeners)
    , mXmlFileCreator(xmlFileCreator)
    , mConfigBuilder(configBuilder)
    , mFileWrapperFactory(fileWrapperFactory)
{
}

bool InternalConfigImporter::importConfig(ConfigData& cfgData)
{
    MLOGD(LogFuncId::NRVC, LogId::InternalConfigImporter_importConfig_importCameraConfig);

    auto result = false;

    do {
        if (!mConfigBuilder.isValid()) {
            MLOGW(LogFuncId::NRVC, LogId::InternalConfigImporter_importConfig_carDataEmpty);

            break;
        }

        lock_guard<mutex> lock(mConfigFileMutex);

        if (!tryParseConfigFile()) {
            MLOGW(LogFuncId::NRVC, LogId::InternalConfigImporter_importConfig_parseConfigFailed);

            break;
        }

        auto cfgRoot = mConfigFile->configRoot();
        if (!cfgRoot) {
            MLOGW(LogFuncId::NRVC, LogId::InternalConfigImporter_importConfig_configRootNull);

            break;
        }

        notify(mConfigFile);

        cfgData.mCameras.clear();

        result = mConfigBuilder.buildConfigData(cfgRoot, cfgData);
    } while (false);

    return result;
}

bool InternalConfigImporter::tryParseConfigFile()
{
    auto result = false;

    auto configFile = make_shared<ConfigFile>(mFileWrapperFactory);

    do {
        if (configFile->parse(InternalEMCfgFileName)) {
            mConfigFile = configFile;
            result = true;

            break;
        }

        MLOGD(LogFuncId::NRVC,
              LogId::InternalConfigImporter_tryParseConfigFile_tryCreateDefaultConfig);

        if (!createDefaultEmConfigFile()) {
            MLOGW(LogFuncId::NRVC,
                  LogId::InternalConfigImporter_tryParseConfigFile_failedCreateDefaultConfig);

            break;
        }

        if (!configFile->parse(InternalEMCfgFileName)) {
            MLOGW(LogFuncId::NRVC,
                  LogId::InternalConfigImporter_tryParseConfigFile_failedParseDefaultConfig);

            break;
        }

        mConfigFile = configFile;
        result = true;
    } while (false);

    return result;
}

void InternalConfigImporter::onConfigImported(const IConfigFilePtr configFile)
{
    lock_guard<mutex> lock(mConfigFileMutex);
    mConfigFile = configFile;

    notify(mConfigFile);
}

bool InternalConfigImporter::createDefaultEmConfigFile()
{
    auto result = true;

    if (!mXmlFileCreator.createXmlFile(InternalEMCfgFileName)) {
        MLOGW(LogFuncId::NRVC,
              LogId::InternalConfigImporter_createDefaultEmConfigFile_writeContentFailed);

        result = false;
    }

    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
