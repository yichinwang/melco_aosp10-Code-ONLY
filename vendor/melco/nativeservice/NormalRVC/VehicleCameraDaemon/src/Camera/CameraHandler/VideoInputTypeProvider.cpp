/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VideoInputTypeProvider.h"
#include "Log/VehicleCameraDaemonLog.h"
namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

VideoInputTypeProvider::VideoInputTypeProvider(const CamType mainCamera)
    : mMainCamera(mainCamera)
{
}

qcarcam_input_desc_t VideoInputTypeProvider::getVideoInputType(ECameraTarget targetCamera)
{
    qcarcam_input_desc_t videoInputType{QCARCAM_INPUT_MAX};
    switch (targetCamera) {
    case ECameraTarget::MainCam:
        if (mMainCamera == CamType::CT_ARVC) {
            videoInputType = QCARCAM_INPUT_TYPE_ANALOG_MEDIA;
        }
        else if (mMainCamera == CamType::CT_CHMSL) {
            videoInputType = QCARCAM_INPUT_TYPE_DIGITAL_MEDIA;
        }
        else {
            videoInputType = QCARCAM_INPUT_TYPE_EXT_REAR;
        }
        break;
    case ECameraTarget::OptionCam1:
        videoInputType = QCARCAM_INPUT_TYPE_ANALOG_MEDIA;
        break;
    case ECameraTarget::OptionCam2:
        videoInputType = QCARCAM_INPUT_TYPE_DIGITAL_MEDIA;
        break;
    default:
        MLOGW(LogFuncId::NRVC, LogId::VideoInputTypeProvider_getVideoInputType_wrong_target_camera,
              static_cast<uint8_t>(targetCamera));
        break;
    }
    return videoInputType;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
