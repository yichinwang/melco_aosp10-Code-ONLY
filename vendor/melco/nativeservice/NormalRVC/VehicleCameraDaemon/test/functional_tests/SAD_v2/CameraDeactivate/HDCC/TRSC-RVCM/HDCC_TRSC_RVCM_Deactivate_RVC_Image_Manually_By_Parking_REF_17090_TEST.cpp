/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HDCC_TRSC_RVCM_Deactivate_RVC_Image_Manually_By_Parking_REF_17090.h"
#include <gtest/gtest.h>

using namespace ::testing;
using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

class HDCC_TRSC_RVCM_Deactivate_RVC_Image_Manually_By_Parking_REF_17090_TEST
    : public ::testing::TestWithParam<EShiftLeverPositionSR22> {
protected:
    HDCC_TRSC_RVCM_Deactivate_RVC_Image_Manually_By_Parking_REF_17090 mDeactivateByParking;

protected:
    void SetUp() override
    {
        EXPECT_CALL(mDeactivateByParking.getVehicleConfigMock(), getByte(_, _))
            .WillRepeatedly(Return(common::ERR_SUCCESS));

        EXPECT_CALL(mDeactivateByParking.getQCarCamMock(), qcarcam_s_param(HANDLER, _, _))
            .Times(testing::AnyNumber());
    }
};

TEST_P(HDCC_TRSC_RVCM_Deactivate_RVC_Image_Manually_By_Parking_REF_17090_TEST, test)
{
    mDeactivateByParking.setUpShiftLeverPosition(GetParam());
    mDeactivateByParking.setUpSequence();
}

INSTANTIATE_TEST_CASE_P(HDCC_TRSC,
                        HDCC_TRSC_RVCM_Deactivate_RVC_Image_Manually_By_Parking_REF_17090_TEST,
                        testing::Values(EShiftLeverPositionSR22::PARK,
                                        EShiftLeverPositionSR22::SNA,
                                        EShiftLeverPositionSR22::REVERSE,
                                        EShiftLeverPositionSR22::DRIVE,
                                        EShiftLeverPositionSR22::NEUTRAL,
                                        EShiftLeverPositionSR22::NOT_R));

}  // namespace com::mitsubishielectric::ahu::normalrvc
