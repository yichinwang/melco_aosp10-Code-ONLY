/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DefaultConfigImporter.h"

#include "EngineeringMode/EMConfigSerializer/Internal/Impl/ConfigFile.h"
#include "Log/VehicleCameraDaemonLog.h"

#include "Base/FileWrapper/FileWrapperFactory.h"
#include "EngineeringMode/EMConfigSerializer/XmlSerializerStrings.h"

using std::make_shared;
using std::string;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

DefaultConfigImporter::DefaultConfigImporter(
    ICarConfigBuilder& carConfigBuilder,
    std::unique_ptr<IDefaultConfigGenerator> generateDefaultConfig,
    std::initializer_list<IConfigImporterListenerRef> listeners,
    IFileWrapperFactory& fileWrapperFactory)
    : ExporterNotifier(listeners)
    , mCarConfigBuilder(carConfigBuilder)
    , mGenerateDefaultConfig{std::move(generateDefaultConfig)}
    , mFileWrapperFactory{fileWrapperFactory}
{
}

bool DefaultConfigImporter::importConfig(CurrentConfigData& cfgData)
{
    MLOGD(LogFuncId::NRVC, LogId::DefaultConfigImporter_importConfig_importDefaultConfig);

    auto result = false;

    do {
        if (!tryParseConfigFile()) {
            MLOGW(LogFuncId::NRVC,
                  LogId::DefaultConfigImporter_importCurrentConfig_parseConfigFailed);

            break;
        }

        auto configRoot = mConfigFile->configRoot();
        if (!configRoot) {
            MLOGW(LogFuncId::NRVC, LogId::DefaultConfigImporter_importCurrentConfig_configRootNull);

            break;
        }

        notify(mConfigFile);

        result = mCarConfigBuilder.buildCurrentConfigData(configRoot, cfgData);
    } while (false);

    return result;
}

bool DefaultConfigImporter::tryParseConfigFile()
{
    auto result = false;

    auto configFile = make_shared<ConfigFile>(mFileWrapperFactory);

    do {
        if (configFile->parse(DefaultCurrentCfgFileName)) {
            mConfigFile = configFile;
            result = true;

            break;
        }

        MLOGD(LogFuncId::NRVC,
              LogId::DefaultConfigImporter_tryParseConfigFile_tryCreateDefaultConfig);

        if (!createDefaultCurrentConfig()) {
            MLOGW(LogFuncId::NRVC,
                  LogId::DefaultConfigImporter_tryParseConfigFile_failedCreateDefaultConfig);

            break;
        }

        if (!configFile->parse(DefaultCurrentCfgFileName)) {
            MLOGW(LogFuncId::NRVC,
                  LogId::DefaultConfigImporter_tryParseConfigFile_failedParseDefaultConfig);

            break;
        }

        mConfigFile = configFile;
        result = true;

    } while (false);

    return result;
}

bool DefaultConfigImporter::createDefaultCurrentConfig()
{
    MLOGD(LogFuncId::NRVC,
          LogId::DefaultConfigImporter_createDefaultCurrentConfig_createDefaultConfig);

    auto result = false;

    do {
        std::unique_ptr<IFileWrapper> fileWrapper = mFileWrapperFactory.createFileWrapper(
            DefaultCurrentCfgFileName, EOpenMode::WriteToFile);

        if (!fileWrapper) {
            MLOGW(LogFuncId::NRVC,
                  LogId::DefaultConfigImporter_createDefaultCurrentConfig_openDefaultXmlFileFailed,
                  DefaultCurrentCfgFileName.c_str(), errno);

            break;
        }

        auto writeResult{false};
        if (mGenerateDefaultConfig != nullptr) {
            std::string configText;
            if (mGenerateDefaultConfig->getDefaultConfig(configText)) {
                writeResult = fileWrapper->writeFile(configText);
            }
            else {
                MLOGW(LogFuncId::NRVC,
                      DefaultConfigImporter_createDefaultCurrentConfig_generateDefaultConfigFailed);
            }
        }

        if (!writeResult) {
            MLOGW(LogFuncId::NRVC,
                  DefaultConfigImporter_createDefaultCurrentConfig_writeDefaultXmlFailed,
                  DefaultCurrentCfgFileName.c_str(), errno);

            break;
        }

        result = true;

    } while (false);

    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
