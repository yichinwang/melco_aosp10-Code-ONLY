/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EMFacade.h"

#include "ConfigProvider/CarLineDetector.h"
#include "EngineeringMode/DefaultCurrentConfig/DefaultConfigArvcGenerator.h"
#include "EngineeringMode/DefaultCurrentConfig/DefaultConfigDrvcGenerator.h"
#include "EngineeringMode/DefaultCurrentConfig/DefaultConfigFfcSvcGenerator.h"
#include "EngineeringMode/DefaultCurrentConfig/DefaultConfigGenerator.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
Resolution ARVC_IMAGE_RESOLUTION{720, 507};
Resolution DRVC_IMAGE_RESOLUTION{1024, 767};
Resolution CVPM_IMAGE_RESOLUTION{1024, 768};
Resolution CVADAS_IMAGE_RESOLUTION{1024, 768};
Resolution DT_RVCM_IMAGE_RESOLUTION{1024, 768};
}  // namespace

EMFacade::EMFacade(CamType camType,
                   IConfigProvider<ERadioDisplayType>& radioDisplayType,
                   IEMConfigProvider& EMConfigProvider,
                   IDisplayInfoProvider& displayProvider,
                   std::weak_ptr<IClippingSettings> clipping,
                   IQualitySettings& quality,
                   std::weak_ptr<IScalingSettings> scaling,
                   std::weak_ptr<ICameraResolution> cameraResolution,
                   std::weak_ptr<ICameraActor> cameraActor,
                   std::weak_ptr<IEventQueuePusher<ECameraEvent>> eventAdapter,
                   IInternalCameraEventSubscription& cameraEventSubscription,
                   ICameraClippingProvider& cameraClippingProvider,
                   IFileWrapperFactory& fileWrapperFactory,
                   IVehicleLineIDProvider& vehicleLineIDProvider)
    : mXmlFileCreator{createCameraEMConfigGenerator(EMConfigProvider,
                                                    camType,
                                                    radioDisplayType,
                                                    displayProvider,
                                                    cameraClippingProvider,
                                                    vehicleLineIDProvider),
                      fileWrapperFactory}

    , mCarConfigUpdater{}
    , mCarConfigBuilder{EMConfigProvider}
    , mUsbMountDetector{}

    , mExternalCfgExporter{mCarConfigUpdater, mUsbMountDetector}
    , mInternalCfgExporter{mXmlFileCreator,
                           mCarConfigUpdater,
                           {mExternalCfgExporter},
                           fileWrapperFactory}
    , mDefaultCfgExporter{mCarConfigUpdater}

    , mInternalCfgImporter{mXmlFileCreator,
                           mCarConfigBuilder,
                           {mInternalCfgExporter, mExternalCfgExporter},
                           fileWrapperFactory}
    , mExternalCfgImporter{mCarConfigBuilder,
                           mUsbMountDetector,
                           {mExternalCfgExporter, mInternalCfgImporter},
                           fileWrapperFactory}
    , mDefaultCfgImporter{mCarConfigBuilder,
                          createDefaultConfigGenerator(EMConfigProvider,
                                                       camType,
                                                       radioDisplayType,
                                                       displayProvider,
                                                       cameraClippingProvider,
                                                       vehicleLineIDProvider),
                          {mDefaultCfgExporter},
                          fileWrapperFactory}

    , mSerializer{mInternalCfgImporter, mExternalCfgImporter, mDefaultCfgImporter,
                  mInternalCfgExporter, mExternalCfgExporter, mDefaultCfgExporter}

    , mDefaultConfigFactory{displayProvider}
    , mCurrentConfigFactory{}
    , mExternalConfigFactory{}
    , mEMConfigBuilder{mSerializer, mDefaultConfigFactory, mCurrentConfigFactory,
                       mExternalConfigFactory}

    , mDisplayControl{new DisplayControl(clipping, quality, scaling)}
    , mEMConfigurationManager{*mDisplayControl, displayProvider, cameraResolution, mDisplayControl,
                              quality}

    , mEMNormalModeSetting{mEMConfigBuilder, mEMConfigurationManager}

    , mEngineeringMode{new EngineeringMode{mEMConfigBuilder, mEMConfigurationManager, cameraActor,
                                           mEMNormalModeSetting, eventAdapter}}
{
    mListenersStack.push(
        [&] { cameraEventSubscription.addCameraEventListener(*mEngineeringMode.get()); },
        [&] { cameraEventSubscription.removeCameraEventListener(*mEngineeringMode.get()); });
}

bool EMFacade::isEnabled() const
{
    bool result{false};
    if (mEngineeringMode != nullptr) {
        result = mEngineeringMode->isEnabled();
    }

    return result;
}
bool EMFacade::enable()
{
    bool result{false};
    if (mEngineeringMode != nullptr) {
        result = mEngineeringMode->enable();
    }

    return result;
}

void EMFacade::applyNormalModeSettings() { mEMNormalModeSetting.applyNormalModeSettings(); }

void EMFacade::getEngineeringMode(android::sp<IEngineeringMode>& em) { em = mEngineeringMode; }

void EMFacade::subsribeOnEM(IEngineeringModeStateListener& emStateListener)
{
    mListenersStack.registerListener(*mEngineeringMode.get(), emStateListener);
}

bool EMFacade::collectSettings() { return mEMConfigurationManager.collectSettings(); }

bool EMFacade::restoreSettings() { return mEMConfigurationManager.restoreSettings(); }

EMConfigurationManager& EMFacade::getEMConfigurationManager() { return mEMConfigurationManager; }

std::unique_ptr<IDefaultConfigGenerator> EMFacade::createDefaultConfigGenerator(
    IEMConfigProvider& EMConfigProvider,
    CamType camType,
    IConfigProvider<ERadioDisplayType>& radioDisplayTypeProvider,
    IDisplayInfoProvider& displayProvider,
    ICameraClippingProvider& cameraClippingProvider,
    IVehicleLineIDProvider& vehicleLineIDProvider)
{
    std::unique_ptr<IDefaultConfigGenerator> configGenerator = nullptr;
    uint8_t id = vehicleLineIDProvider.getVehicleLineID();
    CarlineType carlineType = CarLineDetector::vehicleLineIDToCarLineType(id);

    if (vehicleLineIDProvider.isTruck()) {
        // Pnet carlines
        if (camType == CamType::CT_DRVC) {
            configGenerator = std::make_unique<DefaultConfigGenerator>(
                EMConfigProvider, displayProvider, cameraClippingProvider, DRVC_IMAGE_RESOLUTION);
        }
        else if (camType == CamType::CT_TRSC_RVCM) {
            Resolution res = carlineType == CarlineType::CL_DT ? DT_RVCM_IMAGE_RESOLUTION
                                                               : DRVC_IMAGE_RESOLUTION;
            configGenerator = std::make_unique<DefaultConfigGenerator>(
                EMConfigProvider, displayProvider, cameraClippingProvider, res);
        }
        else if (camType == CamType::CT_SVC || camType == CamType::CT_TRSC_CVPM) {
            configGenerator = std::make_unique<DefaultConfigGenerator>(
                EMConfigProvider, displayProvider, cameraClippingProvider, CVPM_IMAGE_RESOLUTION);
        }
        else if (camType == CamType::CT_ARVC) {
            configGenerator = std::make_unique<DefaultConfigGenerator>(
                EMConfigProvider, displayProvider, cameraClippingProvider, ARVC_IMAGE_RESOLUTION);
        }
    }
    // DT25 is special on Atlantis carlines
    else if (carlineType == CarlineType::CL_DT25) {
        if (camType == CamType::CT_DRVC || camType == CamType::CT_TRSC_RVCM ||
            camType == CamType::CT_CVADAS) {
            Resolution resolution =
                camType == CamType::CT_CVADAS ? CVADAS_IMAGE_RESOLUTION : DRVC_IMAGE_RESOLUTION;
            configGenerator = std::make_unique<DefaultConfigGenerator>(
                EMConfigProvider, displayProvider, cameraClippingProvider, resolution);
        }
    }
    // Other Atlantis carlines
    else if (camType == CamType::CT_DRVC) {
        configGenerator = std::make_unique<DefaultConfigDrvcGenerator>(
            EMConfigProvider, radioDisplayTypeProvider.receiveParameter(), displayProvider,
            cameraClippingProvider);
    }
    else if (camType == CamType::CT_SVC || camType == CamType::CT_FFC) {
        configGenerator = std::make_unique<DefaultConfigFfcSvcGenerator>(
            EMConfigProvider, radioDisplayTypeProvider.receiveParameter(), displayProvider);
    }
    else if (camType == CamType::CT_ARVC) {
        configGenerator = std::make_unique<DefaultConfigArvcGenerator>(
            EMConfigProvider, displayProvider, cameraClippingProvider);
    }

    return configGenerator;
}

std::unique_ptr<ICameraEMConfigGenerator> EMFacade::createCameraEMConfigGenerator(
    IEMConfigProvider& EMConfigProvider,
    CamType camType,
    IConfigProvider<ERadioDisplayType>& radioDisplayTypeProvider,
    IDisplayInfoProvider& displayProvider,
    ICameraClippingProvider& cameraClippingProvider,
    IVehicleLineIDProvider& vehicleLineIDProvider)
{
    std::unique_ptr<ICameraEMConfigGenerator> configGenerator = nullptr;
    uint8_t id = vehicleLineIDProvider.getVehicleLineID();
    CarlineType carlineType = CarLineDetector::vehicleLineIDToCarLineType(id);

    if (vehicleLineIDProvider.isTruck()) {
        // Pnet carlines
        if (camType == CamType::CT_DRVC) {
            configGenerator = std::make_unique<DefaultConfigGenerator>(
                EMConfigProvider, displayProvider, cameraClippingProvider, DRVC_IMAGE_RESOLUTION);
        }
        else if (camType == CamType::CT_TRSC_RVCM) {
            Resolution res = carlineType == CarlineType::CL_DT ? DT_RVCM_IMAGE_RESOLUTION
                                                               : DRVC_IMAGE_RESOLUTION;
            configGenerator = std::make_unique<DefaultConfigGenerator>(
                EMConfigProvider, displayProvider, cameraClippingProvider, res);
        }
        else if (camType == CamType::CT_SVC || camType == CamType::CT_TRSC_CVPM) {
            configGenerator = std::make_unique<DefaultConfigGenerator>(
                EMConfigProvider, displayProvider, cameraClippingProvider, CVPM_IMAGE_RESOLUTION);
        }
        else if (camType == CamType::CT_ARVC) {
            configGenerator = std::make_unique<DefaultConfigGenerator>(
                EMConfigProvider, displayProvider, cameraClippingProvider, ARVC_IMAGE_RESOLUTION);
        }
    }
    // DT25 is special on Atlantis carlines
    else if (carlineType == CarlineType::CL_DT25) {
        if (camType == CamType::CT_DRVC || camType == CamType::CT_TRSC_RVCM ||
            camType == CamType::CT_CVADAS) {
            Resolution resolution =
                camType == CamType::CT_CVADAS ? CVADAS_IMAGE_RESOLUTION : DRVC_IMAGE_RESOLUTION;
            configGenerator = std::make_unique<DefaultConfigGenerator>(
                EMConfigProvider, displayProvider, cameraClippingProvider, resolution);
        }
    }
    // Other Atlantis carlines
    else if (camType == CamType::CT_DRVC) {
        configGenerator = std::make_unique<DefaultConfigDrvcGenerator>(
            EMConfigProvider, radioDisplayTypeProvider.receiveParameter(), displayProvider,
            cameraClippingProvider);
    }
    else if (camType == CamType::CT_SVC || camType == CamType::CT_FFC) {
        configGenerator = std::make_unique<DefaultConfigFfcSvcGenerator>(
            EMConfigProvider, radioDisplayTypeProvider.receiveParameter(), displayProvider);
    }
    else if (camType == CamType::CT_ARVC) {
        configGenerator = std::make_unique<DefaultConfigArvcGenerator>(
            EMConfigProvider, displayProvider, cameraClippingProvider);
    }

    return configGenerator;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
