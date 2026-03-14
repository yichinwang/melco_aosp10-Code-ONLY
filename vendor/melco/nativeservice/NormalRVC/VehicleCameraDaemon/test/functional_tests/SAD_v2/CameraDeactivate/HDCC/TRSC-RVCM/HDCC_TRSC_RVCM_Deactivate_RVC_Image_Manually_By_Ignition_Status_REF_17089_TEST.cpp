/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HDCC_TRSC_RVCM_Deactivate_RVC_Image_Manually_By_Ignition_Status_REF_17089.h"
#include <gtest/gtest.h>

using namespace ::testing;
using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

class HDCC_TRSC_RVCM_Deactivate_RVC_Image_Manually_By_Ignition_Status_REF_17089_TEST
    : public ::testing::TestWithParam<EIgnitionSR22> {
protected:
    HDCC_TRSC_RVCM_Deactivate_RVC_Image_Manually_By_Ignition_Status_REF_17089 mDeactivateByIgnition;

protected:
    void SetUp() override
    {
        EXPECT_CALL(mDeactivateByIgnition.getVehicleConfigMock(), getByte(_, _))
            .WillRepeatedly(Return(common::ERR_SUCCESS));

        EXPECT_CALL(mDeactivateByIgnition.getQCarCamMock(), qcarcam_s_param(HANDLER, _, _))
            .Times(testing::AnyNumber());
    }
};

TEST_P(HDCC_TRSC_RVCM_Deactivate_RVC_Image_Manually_By_Ignition_Status_REF_17089_TEST, test)
{
    mDeactivateByIgnition.setUpIgnition(GetParam());
    mDeactivateByIgnition.setUpSequence();
}

INSTANTIATE_TEST_CASE_P(
    HDCC_TRSC,
    HDCC_TRSC_RVCM_Deactivate_RVC_Image_Manually_By_Ignition_Status_REF_17089_TEST,
    testing::Values(EIgnitionSR22::START,
                    EIgnitionSR22::IGN_LK,
                    EIgnitionSR22::OFF_ACC,
                    EIgnitionSR22::SNA,
                    EIgnitionSR22::RUN));

}  // namespace com::mitsubishielectric::ahu::normalrvc