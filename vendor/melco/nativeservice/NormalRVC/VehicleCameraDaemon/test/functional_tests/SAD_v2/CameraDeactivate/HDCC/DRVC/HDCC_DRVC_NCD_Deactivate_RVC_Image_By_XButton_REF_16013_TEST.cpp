/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HDCC_DRVC_NCD_Deactivate_RVC_Image_By_XButton_REF_16013.h"
#include <gtest/gtest.h>

using namespace ::testing;
using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

class HDCC_DRVC_NCD_Deactivate_RVC_Image_By_xButton_REF_16013_TEST : public ::testing::Test {
protected:
    void TearDown() override { mDeactivateByButton.stopSequence(); }

    HDCC_DRVC_NCD_Deactivate_RVC_Image_By_xButton_REF_16013 mDeactivateByButton;
};

TEST_F(HDCC_DRVC_NCD_Deactivate_RVC_Image_By_xButton_REF_16013_TEST, test)
{
    mDeactivateByButton.setUpSequence();
    mDeactivateByButton.startSequence();
}

}  // namespace com::mitsubishielectric::ahu::normalrvc