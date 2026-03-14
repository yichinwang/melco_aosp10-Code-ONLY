
/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DefaultConfigGenerator.h"

#include "Log/VehicleCameraDaemonLog.h"

#include <com/mitsubishielectric/ahu/normalrvc/IEMDisplayControl.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

DefaultConfigGenerator::DefaultConfigGenerator(IEMConfigProvider& configProvider,
                                               IDisplayInfoProvider& displayInfoProvider,
                                               ICameraClippingProvider& cameraClippingProvider,
                                               Resolution imageResolution)
    : BaseDefaultConfigGenerator{configProvider, cameraClippingProvider.getCameraClipping(),
                                 provideDisplayResolution(displayInfoProvider), imageResolution}
{
}

Resolution DefaultConfigGenerator::provideDisplayResolution(
    IDisplayInfoProvider& displayInfoProvider)
{
    Resolution resolution;
    if (!displayInfoProvider.getDisplayResolution(resolution)) {
        MLOGW(LogFuncId::NRVC,
              LogId::DefaultConfigGenerator_provideDisplayResolution_invalidCameraResolution);
    }
    return resolution;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
