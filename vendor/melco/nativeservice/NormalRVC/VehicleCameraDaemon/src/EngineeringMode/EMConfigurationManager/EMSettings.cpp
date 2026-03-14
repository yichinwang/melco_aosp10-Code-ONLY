/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EMSettings.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

EMSettings::EMSettings(const CameraParameters& cameraParams,
                       const std::shared_ptr<IDisplayControl>& control)
    : mCameraParameters{cameraParams}
    , mControl{control}
{
}

std::shared_ptr<IDisplayControl> EMSettings::getDisplayControl() const { return mControl; }

const CameraParameters& EMSettings::getCameraParameters() const { return mCameraParameters; }

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
