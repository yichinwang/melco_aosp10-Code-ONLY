/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "InitialCrop.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

const int32_t NO_CROP_OFFSET{0};
const int32_t NO_CROP_DOWN{0};
const int32_t NO_CROP_DIVISION_RATIO{1};
const int32_t DEINTERLACE_OFFSET{24};
const int32_t DEINTERLACE_DOWN{3};
const int32_t DEINTERLACE_DIVISION_RATIO{1};

const CropType NO_CROP_VALUE{NO_CROP_OFFSET, NO_CROP_DOWN, NO_CROP_DIVISION_RATIO};
const CropType DEINTERLACE_VALUE{DEINTERLACE_OFFSET, DEINTERLACE_DOWN, DEINTERLACE_DIVISION_RATIO};

InitialCrop::InitialCrop(const ECameraTarget targetCamera,
                         IChecker<ECameraTarget>& analogueCameraChecker)
    : mCropType{NO_CROP_VALUE}
{
    if (analogueCameraChecker.check(targetCamera)) {
        mCropType = DEINTERLACE_VALUE;
    }
}

CropType InitialCrop::getInitialCrop() const { return mCropType; }

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
