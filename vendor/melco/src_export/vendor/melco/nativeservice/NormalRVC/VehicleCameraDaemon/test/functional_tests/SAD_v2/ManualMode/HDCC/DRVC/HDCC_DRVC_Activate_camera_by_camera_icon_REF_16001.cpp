/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_DRVC_Activate_camera_by_camera_icon_REF_16001.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_DRVC_Activate_camera_by_camera_icon_REF_16001_TEST
    : public ::testing::TestWithParam<ETransmissionEquipped> {
protected:
    void TearDown() override { mActivateByCameraIcon.stopSequence(); }

    HDCC_DRVC_Activate_camera_by_camera_icon_REF_16001 mActivateByCameraIcon;
};

TEST_P(HDCC_DRVC_Activate_camera_by_camera_icon_REF_16001_TEST, test)
{
    mActivateByCameraIcon.setUpTransmission(GetParam());

    mActivateByCameraIcon.setUpSequence();
    mActivateByCameraIcon.startSequence();
}

INSTANTIATE_TEST_CASE_P(HDCC_DRVC,
                        HDCC_DRVC_Activate_camera_by_camera_icon_REF_16001_TEST,
                        ::testing::Values(ETransmissionEquipped::AUTOMATIC,
                                          ETransmissionEquipped::MANUAL));

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
