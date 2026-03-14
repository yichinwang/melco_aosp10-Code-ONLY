#include "CameraSwitchControllerFactory.h"

#include "CameraSwitchController.h"
#include "ConfigProvider/OptionCamTypeProvider.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

CameraSwitchControllerFactory::CameraSwitchControllerFactory(
    ICameraUnitFactory& cameraUnitFactory,
    ICameraTypeProvider& cameraTypeProvider,
    IOptionCamTypeProvider& cameraOptionProvider,
    std::weak_ptr<IEventQueuePusher<ImageShownEvent>> imageShownEventQueue,
    ICameraRequestsQueueHandler& cameraRequestsQueue,
    std::weak_ptr<ICameraModeContext> cameraModeContext,
    ISurfaceRecoverStatusSubscriber& surfaceRecoverStatusSubscriber)
    : mCameraUnitFactory{cameraUnitFactory}
    , mCameraTypeProvider{cameraTypeProvider}
    , mCameraOptionProvider{cameraOptionProvider}
    , mImageShownEventQueue{imageShownEventQueue}
    , mCameraRequestsQueue{cameraRequestsQueue}
    , mCameraModeContext{cameraModeContext}
    , mSurfaceRecoverStatusSubscriber{surfaceRecoverStatusSubscriber}
{
}

std::shared_ptr<ICameraSwitchController>
CameraSwitchControllerFactory::createCameraSwitchController()
{
    std::shared_ptr<CameraSwitchController> mCameraSwitchController =
        std::make_shared<CameraSwitchController>(mImageShownEventQueue, mCameraModeContext,
                                                 mSurfaceRecoverStatusSubscriber);

    // create and add main camera unit
    CamType mainCamType = mCameraTypeProvider.getCameraType();
    if (mainCamType != CamType::CT_NOCAM) {
        std::unique_ptr<ICameraUnit> unit =
            mCameraUnitFactory.createCameraUnit(ECameraTarget::MainCam, EOptionCamType::OC_NONE);

        if (unit) {
            mCameraRequestsQueue.addRequestHandler(ECameraTarget::MainCam,
                                                   unit->getICameraRequestsHandler());
            if (!mCameraSwitchController->putCamera(ECameraTarget::MainCam, std::move(unit))) {
                MLOGW(
                    LogFuncId::NRVC,
                    LogId::
                        CameraSwitchControllerFactory_createCameraSwitchController_failed_to_add_CameraUnit,
                    static_cast<int8_t>(ECameraTarget::MainCam));
            }
        }
    }

    std::vector<EOptionCamType> option_cameras = mCameraOptionProvider.getOrderedOptionCameras();
    int optionsSize = option_cameras.size();
    if (optionsSize > MAX_NUMBER_OPTION_CAMERAS) {
        MLOGW(
            LogFuncId::NRVC,
            LogId::
                CameraSwitchControllerFactory_createCameraSwitchController_wrong_sub_cameras_number,
            static_cast<int32_t>(optionsSize));

        optionsSize = MAX_NUMBER_OPTION_CAMERAS;
    }

    for (int i = 0; i < optionsSize; i++) {
        EOptionCamType optionType = option_cameras[i];
        if (optionType != EOptionCamType::OC_NONE) {
            ECameraTarget targetCam = optionIndexToCameraTarget(i);

            MLOGD(
                LogFuncId::NRVC,
                LogId::
                    CameraSwitchControllerFactory_createCameraSwitchController_creating_sub_camera_unit,
                static_cast<uint8_t>(optionType), static_cast<int8_t>(targetCam));

            std::unique_ptr<ICameraUnit> unit =
                mCameraUnitFactory.createCameraUnit(targetCam, optionType);

            if (unit) {
                mCameraRequestsQueue.addRequestHandler(targetCam,
                                                       unit->getICameraRequestsHandler());

                if (!mCameraSwitchController->putCamera(targetCam, std::move(unit))) {
                    MLOGW(
                        LogFuncId::NRVC,
                        LogId::
                            CameraSwitchControllerFactory_createCameraSwitchController_failed_to_add_CameraUnit,
                        static_cast<int8_t>(targetCam));
                }
            }
        }
    }

    return mCameraSwitchController;
}

ECameraTarget CameraSwitchControllerFactory::optionIndexToCameraTarget(int index)
{
    return static_cast<ECameraTarget>(index + 1);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
