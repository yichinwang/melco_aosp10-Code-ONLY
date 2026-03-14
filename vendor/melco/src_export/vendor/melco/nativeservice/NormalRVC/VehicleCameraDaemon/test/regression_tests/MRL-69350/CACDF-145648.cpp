/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#ifndef com_mitsubishielectric_ahu_normalrvc_CACDF_145648_H_
#define com_mitsubishielectric_ahu_normalrvc_CACDF_145648_H_

#include "Camera/CameraHandler/VideoInputTypeProvider.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

TEST(CACDF_145648, QCARCAM_INPUT_TYPE_CT_CHMSL)
{
    VideoInputTypeProvider videoInputTypeProvider{CamType::CT_CHMSL};

    EXPECT_EQ(videoInputTypeProvider.getVideoInputType(ECameraTarget::MainCam),
              QCARCAM_INPUT_TYPE_DIGITAL_MEDIA);
}

TEST(CACDF_145648, QCARCAM_INPUT_TYPE_CT_ARVC)
{
    VideoInputTypeProvider videoInputTypeProvider{CamType::CT_ARVC};

    EXPECT_EQ(videoInputTypeProvider.getVideoInputType(ECameraTarget::MainCam),
              QCARCAM_INPUT_TYPE_ANALOG_MEDIA);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

#endif  // com_mitsubishielectric_ahu_normalrvc_CACDF_145648_H_