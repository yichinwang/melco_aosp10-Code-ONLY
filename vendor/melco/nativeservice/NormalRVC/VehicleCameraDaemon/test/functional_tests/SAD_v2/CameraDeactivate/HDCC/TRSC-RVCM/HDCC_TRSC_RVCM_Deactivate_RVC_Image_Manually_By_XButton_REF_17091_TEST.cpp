/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HDCC_TRSC_RVCM_Deactivate_RVC_Image_Manually_By_XButton_REF_17091.h"
#include <gtest/gtest.h>

using namespace ::testing;
using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

TEST(HDCC_TRSC_RVCM_Deactivate_RVC_Image_Manually_By_XButton_REF_17091_TEST, test)
{
    HDCC_TRSC_RVCM_Deactivate_RVC_Image_Manually_By_XButton_REF_17091 mDeactivateByButton;
    EXPECT_CALL(mDeactivateByButton.getVehicleConfigMock(), getByte(_, _))
        .WillRepeatedly(Return(common::ERR_SUCCESS));

    EXPECT_CALL(mDeactivateByButton.getQCarCamMock(), qcarcam_s_param(HANDLER, _, _))
        .Times(testing::AnyNumber());

    mDeactivateByButton.setUpSequence();
}

}  // namespace com::mitsubishielectric::ahu::normalrvc
