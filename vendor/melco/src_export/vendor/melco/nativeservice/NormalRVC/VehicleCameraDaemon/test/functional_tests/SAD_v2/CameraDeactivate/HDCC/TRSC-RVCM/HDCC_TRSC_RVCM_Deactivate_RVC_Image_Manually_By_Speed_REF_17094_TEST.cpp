/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HDCC_TRSC_RVCM_Deactivate_RVC_Image_Manually_By_Speed_REF_17094.h"
#include <gtest/gtest.h>

using namespace ::testing;
using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

namespace {
extern unsigned const VEHICLE_SPEED_LOW{100};
extern unsigned const VEHICLE_SPEED_HIGH{200};
}  // namespace

class HDCC_TRSC_RVCM_Deactivate_RVC_Image_Manually_By_Speed_REF_17094_TEST
    : public ::testing::TestWithParam<unsigned> {
protected:
    HDCC_TRSC_RVCM_Deactivate_RVC_Image_Manually_By_Speed_REF_17094 mDeactivateBySpeed;
};

TEST_P(HDCC_TRSC_RVCM_Deactivate_RVC_Image_Manually_By_Speed_REF_17094_TEST, DISABLED_test)
{
    mDeactivateBySpeed.setUpSpeed(GetParam());
    mDeactivateBySpeed.setUpSequence();
}

INSTANTIATE_TEST_CASE_P(HDCC_TRSC,
                        HDCC_TRSC_RVCM_Deactivate_RVC_Image_Manually_By_Speed_REF_17094_TEST,
                        testing::Values(VEHICLE_SPEED_LOW, VEHICLE_SPEED_HIGH));

}  // namespace com::mitsubishielectric::ahu::normalrvc
