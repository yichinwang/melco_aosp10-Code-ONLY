/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HDCC_DRVC_NCD_Deactivate_RVC_Image_By_Ignition_Status_In_Manual_Mode_REF_15986.h"
#include <gtest/gtest.h>

using namespace ::testing;
using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

class HDCC_DRVC_NCD_Deactivate_RVC_Image_By_Ignition_Status_In_Manual_Mode_REF_15986_TEST
    : public ::testing::TestWithParam<EIgnitionSR22> {
protected:
    void TearDown() override { mDeactivateByIgnition.stopSequence(); }

    HDCC_DRVC_NCD_Deactivate_RVC_Image_By_Ignition_Status_In_Manual_Mode_REF_15986
        mDeactivateByIgnition;
};

TEST_P(HDCC_DRVC_NCD_Deactivate_RVC_Image_By_Ignition_Status_In_Manual_Mode_REF_15986_TEST,
       test_with_AUTOMATIC_Transmission)
{
    mDeactivateByIgnition.setUpTransmission(ETransmissionEquipped::AUTOMATIC);
    mDeactivateByIgnition.setUpIgnitionStatus(GetParam());

    mDeactivateByIgnition.setUpSequence();
    mDeactivateByIgnition.startSequence();
}

TEST_P(HDCC_DRVC_NCD_Deactivate_RVC_Image_By_Ignition_Status_In_Manual_Mode_REF_15986_TEST,
       test_with_MANUAL_Transmission)
{
    mDeactivateByIgnition.setUpTransmission(ETransmissionEquipped::MANUAL);
    mDeactivateByIgnition.setUpIgnitionStatus(GetParam());

    mDeactivateByIgnition.setUpSequence();
    mDeactivateByIgnition.startSequence();
}

INSTANTIATE_TEST_CASE_P(
    HDCC_DRVC,
    HDCC_DRVC_NCD_Deactivate_RVC_Image_By_Ignition_Status_In_Manual_Mode_REF_15986_TEST,
    testing::Values(EIgnitionSR22::IGN_LK,
                    EIgnitionSR22::OFF_ACC,
                    EIgnitionSR22::START,
                    EIgnitionSR22::SNA));

}  // namespace com::mitsubishielectric::ahu::normalrvc