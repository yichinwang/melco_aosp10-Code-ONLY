/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DefaultConfigFfcSvcGenerator.h"

#include "ConfigProvider/DisplayResolutionHolder.h"
#include <com/mitsubishielectric/ahu/normalrvc/IEMDisplayControl.h>

#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const Resolution CVPM_RESOLUTION{1024, 768};
}  // namespace

DefaultConfigFfcSvcGenerator::DefaultConfigFfcSvcGenerator(
    IEMConfigProvider& configProvider,
    ERadioDisplayType radioDisplayType,
    IDisplayInfoProvider& displayInfoProvider)
    : BaseDefaultConfigGenerator{configProvider,
                                 {},
                                 provideDisplayResolution(radioDisplayType, displayInfoProvider),
                                 provideCameraImageResolution(radioDisplayType)}
{
}

Resolution DefaultConfigFfcSvcGenerator::provideCameraImageResolution(
    ERadioDisplayType radioDisplayType)
{
    return CVPM_RESOLUTION;
}

Resolution DefaultConfigFfcSvcGenerator::provideDisplayResolution(
    ERadioDisplayType radioDisplayType,
    IDisplayInfoProvider& displayInfoProvider)
{
    Resolution resolution;
    if (!(DisplayResolutionHolder::findResolution(radioDisplayType, resolution) ||
          displayInfoProvider.getDisplayResolution(resolution))) {
        MLOGW(LogFuncId::NRVC,
              LogId::DefaultConfigFfcSvcGenerator_provideDisplayResolution_invalidCameraResolution);
    }
    return resolution;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
