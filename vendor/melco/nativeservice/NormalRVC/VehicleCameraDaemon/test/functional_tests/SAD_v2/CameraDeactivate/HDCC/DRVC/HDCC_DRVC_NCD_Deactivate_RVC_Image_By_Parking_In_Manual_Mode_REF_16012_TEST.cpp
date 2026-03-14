/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HDCC_DRVC_NCD_Deactivate_RVC_Image_By_Parking_In_Manual_Mode_REF_16012.h"
#include <gtest/gtest.h>

using namespace ::testing;
using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

class HDCC_DRVC_NCD_Deactivate_RVC_Image_By_Parking_In_Manual_Mode_REF_16012_TEST
    : public ::testing::Test {
protected:
    void TearDown() override { mDeactivateByParking.stopSequence(); }

    HDCC_DRVC_NCD_Deactivate_RVC_Image_By_Parking_In_Manual_Mode_REF_16012 mDeactivateByParking;
};

TEST_F(HDCC_DRVC_NCD_Deactivate_RVC_Image_By_Parking_In_Manual_Mode_REF_16012_TEST, test)
{
    mDeactivateByParking.setUpTransmission(ETransmissionEquipped::AUTOMATIC);

    mDeactivateByParking.setUpSequence();
    mDeactivateByParking.startSequence();
}

}  // namespace com::mitsubishielectric::ahu::normalrvc