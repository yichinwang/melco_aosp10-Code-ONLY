/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraDisplayStatusAdapter.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

CameraDisplayStatusAdapter::CameraDisplayStatusAdapter()
    : mTgwCameraDisplayStatus(ETgwCameraDispStat::DISP_NON_CAMERA)
{
}

void CameraDisplayStatusAdapter::onCameraStateChanged(ECameraState state)
{
    switch (state) {
    case ECameraState::Started:
        mTgwCameraDisplayStatus = ETgwCameraDispStat::DISP_DIGITAL_RVC_CAMERA;
        break;
    case ECameraState::Stopped:
        mTgwCameraDisplayStatus = ETgwCameraDispStat::DISP_NON_CAMERA;
        break;
    default:
        break;
    }
}

ETgwCameraDispStat CameraDisplayStatusAdapter::getTgwCameraDisplayStatus() const
{
    return mTgwCameraDisplayStatus;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
