/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SAD_v2/General/DT25/DRVC/DT25_DRVC_TRSC_RVCM_Camera_Clipping_REF_28877.h"
#include "SAD_v2/AutoMode/DT25/DRVC/DT25_DRVC_TRSC_RVCM_Activate_Camera_Screen_By_ShiftLeverPosition_REF_27502.h"
#include "SAD_v2/ManualMode/DT25/DRVC/DT25_DRVC_TRSC_RVCM_Activate_Camera_Image_By_Camera_Icon_REF_27571.h"
#include <gtest/gtest.h>

using namespace ::testing;
using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

class DT25_DRVC_TRSC_RVCM_Camera_Clipping_REF_28877_TEST
    : public ::testing::TestWithParam<CamType> {
};

TEST_P(DT25_DRVC_TRSC_RVCM_Camera_Clipping_REF_28877_TEST, auto_mode)
{
    DT25_DRVC_TRSC_RVCM_Camera_Clipping_REF_28877<
        DT25_DRVC_TRSC_RVCM_Activate_Camera_Screen_By_ShiftLeverPosition_REF_27502>
        clipping;

    clipping.setUpMainCameraType(GetParam());
    clipping.setUpIgnition(EIgnition::RUN);
    clipping.setUpSuppression();
    clipping.setUpSequence();
    clipping.startSequence();
    clipping.stopSequence();
}

TEST_P(DT25_DRVC_TRSC_RVCM_Camera_Clipping_REF_28877_TEST, manual_mode)
{
    DT25_DRVC_TRSC_RVCM_Camera_Clipping_REF_28877<
        DT25_DRVC_TRSC_RVCM_Activate_Camera_Image_By_Camera_Icon_REF_27571>
        clipping;

    clipping.setUpMainCameraType(GetParam());
    clipping.setUpIgnition(EIgnition::RUN);
    clipping.setUpSuppression();
    clipping.setUpSequence();
    clipping.startSequence();
    clipping.stopSequence();
}

INSTANTIATE_TEST_CASE_P(DT25_DRVC_TRSC_RVCM,
                        DT25_DRVC_TRSC_RVCM_Camera_Clipping_REF_28877_TEST,
                        testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM));

}  // namespace com::mitsubishielectric::ahu::normalrvc
