/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DefaultConfigDrvcGenerator.h"
#include "ConfigProvider/DisplayResolutionHolder.h"

#include "Log/VehicleCameraDaemonLog.h"

#include <com/mitsubishielectric/ahu/normalrvc/IEMDisplayControl.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const Resolution RVCM_RESOLUTION{1280, 799};
}  // namespace

DefaultConfigDrvcGenerator::DefaultConfigDrvcGenerator(
    IEMConfigProvider& configProvider,
    ERadioDisplayType radioDisplayType,
    IDisplayInfoProvider& displayInfoProvider,
    ICameraClippingProvider& cameraClippingProvider)
    : BaseDefaultConfigGenerator{configProvider, cameraClippingProvider.getCameraClipping(),
                                 provideDisplayResolution(radioDisplayType, displayInfoProvider),
                                 RVCM_RESOLUTION}
{
}

Resolution DefaultConfigDrvcGenerator::provideDisplayResolution(
    ERadioDisplayType radioDisplayType,
    IDisplayInfoProvider& displayInfoProvider)
{
    Resolution resolution;
    if (!(DisplayResolutionHolder::findResolution(radioDisplayType, resolution) ||
          displayInfoProvider.getDisplayResolution(resolution))) {
        MLOGW(LogFuncId::NRVC,
              LogId::DefaultConfigDrvcGenerator_provideDisplayResolution_invalidCameraResolution);
    }
    return resolution;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
