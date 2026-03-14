/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SurfaceHolderFactory.h"
#include "CameraSurfaceHolder.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

SurfaceHolderFactory::SurfaceHolderFactory()
//: mSession{new android::SurfaceComposerClient()}
{
}

std::shared_ptr<ISurfaceCreator> SurfaceHolderFactory::createSurfaceHolder(
    ESurfaceType surfaceType,
    const std::string& name,
    const int32_t layer,
    const int32_t scFormat,
    android::wp<android::SurfaceComposerClient> session)
{
    std::shared_ptr<ISurfaceCreator> resultSurface(nullptr);

    switch (surfaceType) {
    case ESurfaceType::HMISurface:
        resultSurface = std::make_shared<SurfaceHolder>(name, layer, scFormat, session);
        break;
    case ESurfaceType::MainCamSurface:
    case ESurfaceType::Sub1CamSurface:
    case ESurfaceType::Sub2CamSurface:
        resultSurface = std::make_shared<CameraSurfaceHolder>(name, layer, scFormat, session);
        break;
    default:
        MLOGD(LogFuncId::NRVC,
              LogId::SurfaceHolderFactory_createSurfaceHolder_UndefinedSurfaceType);
        break;
    }
    return resultSurface;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
