/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigBuilder.h"
#include "EngineeringMode/EMConfiguration/EMDisplayControl.h"
#include "Log/VehicleCameraDaemonLog.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

ConfigBuilder::ConfigBuilder(ICarConfigSerializer& serializer,
                             IEMModelDefaultConfigFactory& defaultConfigFactory,
                             IEMModelCurrentConfigFactory& currentConfigFactory,
                             IEMModelExternalConfigFactory& externalConfigFactory)
    : mSerializer(serializer)
    , mDefaultConfigFactory(defaultConfigFactory)
    , mCurrentConfigFactory(currentConfigFactory)
    , mExternalConfigFactory(externalConfigFactory)
{
}

ICameraConfigListPtr ConfigBuilder::loadConfig(EMConfigType configType)
{
    ICameraConfigListPtr cameraConfigList = nullptr;
    auto isExternal = true;
    switch (configType) {
    case EMConfigType::EMDefaultConfig:
        cameraConfigList = mDefaultConfigFactory.createDefaultCameraConfigList();
        break;
    case EMConfigType::EMCurrentConfig:
        cameraConfigList = getCurrentConfig();
        break;
    case EMConfigType::EMInternalConfig:
        isExternal = false;
        [[fallthrough]];
    case EMConfigType::EMExternalConfig:
        cameraConfigList = getEMConfig(isExternal);
        break;
    default:
        MLOGW(LogFuncId::NRVC, LogId::ConfigBuilder_loadConfig_wrong_config_type,
              static_cast<int>(configType));
    }

    return cameraConfigList;
}

bool ConfigBuilder::saveConfig(bool isExternal)
{
    bool value{false};

    value = mSerializer.exportConfig(mExternalConfigData, isExternal);
    if (!value) {
        MLOGW(LogFuncId::NRVC, LogId::ConfigBuilder_saveConfig_failed_to_export_external_config);
    }

    return value;
}

bool ConfigBuilder::saveCurrentConfig(const std::unique_ptr<const IEMSettings>& currentConfig)
{
    bool value{false};

    if (currentConfig) {
        CurrentConfigData currentConfigData;

        currentConfigData.mCameraParams = currentConfig->getCameraParameters();
        currentConfigData.mDisplayControl = currentConfig->getDisplayControl();

        value = mSerializer.exportCurrentConfig(currentConfigData);
        if (!value) {
            MLOGW(LogFuncId::NRVC, LogId::ConfigBuilder_saveConfig_failed_to_export_current_config);
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::ConfigBuilder_saveConfig_current_config_is_empty);
    }

    return value;
}

ICameraConfigListPtr ConfigBuilder::getCurrentConfig()
{
    ICameraConfigListPtr configList = nullptr;
    CurrentConfigData currentConfigData;
    if (mSerializer.importCurrentConfig(currentConfigData)) {
        configList = mCurrentConfigFactory.createCurrentCameraConfigList(currentConfigData);
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::ConfigBuilder_getCurrentConfig_failed_to_load_current_config);
        MLOGD(LogFuncId::NRVC, LogId::ConfigBuilder_getCurrentConfig_loading_default_config);

        configList = mDefaultConfigFactory.createDefaultCameraConfigList();
    }

    return configList;
}

ICameraConfigListPtr ConfigBuilder::getEMConfig(bool isExternal)
{
    mExternalCameraConfigList = nullptr;

    if (mSerializer.importConfig(mExternalConfigData, isExternal)) {
        mExternalCameraConfigList =
            mExternalConfigFactory.createExternalCameraConfigList(mExternalConfigData);
    }
    else {
        MLOGW(LogFuncId::NRVC,
              LogId::ConfigBuilder_getExternalConfig_failed_to_load_external_config);
    }

    return mExternalCameraConfigList;
}
