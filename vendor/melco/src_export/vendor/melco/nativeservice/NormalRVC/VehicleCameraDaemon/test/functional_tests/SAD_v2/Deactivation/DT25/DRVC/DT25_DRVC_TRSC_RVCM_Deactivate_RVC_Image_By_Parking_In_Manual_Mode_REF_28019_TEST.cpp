/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DT25_DRVC_TRSC_RVCM_Deactivate_RVC_Image_By_Parking_In_Manual_Mode_REF_28019.h"
#include <gtest/gtest.h>

using namespace ::testing;
using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

class DT25_DRVC_TRSC_RVCM_Deactivate_RVC_Image_By_Parking_In_Manual_Mode_REF_28019_TEST
    : public ::testing::TestWithParam<CamType> {
protected:
    void TearDown() override { mDeactivateByParking.stopSequence(); }

    DT25_DRVC_TRSC_RVCM_Deactivate_RVC_Image_By_Parking_In_Manual_Mode_REF_28019
        mDeactivateByParking;
};

TEST_P(DT25_DRVC_TRSC_RVCM_Deactivate_RVC_Image_By_Parking_In_Manual_Mode_REF_28019_TEST, test)
{
    mDeactivateByParking.setUpMainCameraType(GetParam());
    mDeactivateByParking.setUpSuppression();
    mDeactivateByParking.setUpSequence();
    mDeactivateByParking.startSequence();
}

INSTANTIATE_TEST_CASE_P(
    DT25_DRVC_TRSC_RVCM,
    DT25_DRVC_TRSC_RVCM_Deactivate_RVC_Image_By_Parking_In_Manual_Mode_REF_28019_TEST,
    testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM));

}  // namespace com::mitsubishielectric::ahu::normalrvc