/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DefaultConfigArvcGenerator.h"

#include "Log/VehicleCameraDaemonLog.h"

#include <com/mitsubishielectric/ahu/normalrvc/IEMDisplayControl.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const Resolution RVCM_RESOLUTION{720, 507};
}  // namespace

DefaultConfigArvcGenerator::DefaultConfigArvcGenerator(
    IEMConfigProvider& configProvider,
    IDisplayInfoProvider& displayInfoProvider,
    ICameraClippingProvider& cameraClippingProvider)
    : DefaultConfigGenerator{configProvider, displayInfoProvider, cameraClippingProvider,
                             RVCM_RESOLUTION}
{
}

void DefaultConfigArvcGenerator::adjustSize()
{
    mAppear = IEMDisplayControl::APPEAR_FULLSCREEN;
    mScaling = IEMDisplayControl::SCALING_UPSCALING;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
