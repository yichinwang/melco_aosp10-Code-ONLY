#include "CameraUnitFactory.h"
#include "Camera/CameraControl/IAutoModeEventNotifier.h"
#include "Camera/EventQueue/EventTypes/InternalCameraEventAdapter.h"
#include "CameraUnit.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

CameraUnitFactory::CameraUnitFactory(
    CarlineType carLine,
    ICameraTypeProvider& cameraTypeProvider,
    std::shared_ptr<IEventQueue<InternalCameraEvent>> cameraEventQueue,
    IDisplayInfoProvider& displayInfoTypeProvider,
    ISurfaceManager& surfaceManager,
    ISurfaceErrorHandler& surfaceErrorHandler,
    IVideoInputTypeProvider& videoInputTypeProvider,
    std::shared_ptr<IEventQueue<CameraRequest>> cameraRequestQueuePusher,
    std::weak_ptr<IAutoModeEventNotifier> autoModeEventNotifier,
    std::weak_ptr<IChatteringEventNotifier> chatteringEventNotifier)
    : mCarlineType{carLine}
    , mCameraTypeProvider{cameraTypeProvider}
    , mCameraEventQueue{cameraEventQueue}
    , mDisplayInfoProvider{displayInfoTypeProvider}
    , mSurfaceManager{surfaceManager}
    , mSurfaceErrorHandler{surfaceErrorHandler}
    , mVideoInputTypeProvider{videoInputTypeProvider}
    , mCameraRequestQueuePusher{cameraRequestQueuePusher}
    , mAutoModeEventNotifier{autoModeEventNotifier}
    , mChatteringEventNotifier{chatteringEventNotifier}
{
}

std::unique_ptr<ICameraUnit> CameraUnitFactory::createCameraUnit(const ECameraTarget camera,
                                                                 const EOptionCamType optionCamType)
{
    logCameraType(camera, optionCamType);

    std::unique_ptr<ICameraUnit> unit = nullptr;
    auto cameraEventQueue = std::make_shared<InternalCameraEventAdapter>(mCameraEventQueue, camera);

    qcarcam_input_desc_t videoInputType = mVideoInputTypeProvider.getVideoInputType(camera);

    if (videoInputType != QCARCAM_INPUT_MAX) {
        unit = std::make_unique<CameraUnit>(
            mCarlineType, camera, optionCamType, mCameraTypeProvider, cameraEventQueue,
            mCameraRequestQueuePusher, mDisplayInfoProvider, mSurfaceManager, mSurfaceErrorHandler,
            mAutoModeEventNotifier, mChatteringEventNotifier, videoInputType);
    }
    else {
        MLOGW(LogFuncId::NRVC,
              LogId::CameraUnitFactory_createCameraUnit_failed_to_create_CameraUnit,
              static_cast<int8_t>(camera));
    }
    return unit;
}

void CameraUnitFactory::logCameraType(const ECameraTarget camera,
                                      const EOptionCamType optionCamType)
{
    if (camera == ECameraTarget::MainCam) {
        MLOGD(LogFuncId::NRVC, LogId::CameraUnitFactory_createCameraUnit_for_main_camera,
              static_cast<uint8_t>(mCameraTypeProvider.getCameraType()),
              static_cast<int8_t>(camera));
    }
    else {
        MLOGD(LogFuncId::NRVC, LogId::CameraUnitFactory_createCameraUnit_for_sub_camera,
              static_cast<uint8_t>(optionCamType), static_cast<int8_t>(camera));
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
