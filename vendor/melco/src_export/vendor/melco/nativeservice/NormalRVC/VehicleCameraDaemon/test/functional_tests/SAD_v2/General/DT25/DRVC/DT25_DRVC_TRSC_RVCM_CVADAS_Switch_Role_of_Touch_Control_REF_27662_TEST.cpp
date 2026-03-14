/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SAD_v2/General/DT25/DRVC/DT25_DRVC_TRSC_RVCM_CVADAS_Switch_Role_of_Touch_Control_REF_27662.h"
#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

class DT25_DRVC_TRSC_RVCM_CVADAS_Switch_Role_of_Touch_Control_REF_27662_TEST
    : public ::testing::TestWithParam<CamType> {
protected:
    void TearDown() override { mSwitchRoleOfTouchControl.stopSequence(); }

    DT25_DRVC_TRSC_RVCM_CVADAS_Switch_Role_of_Touch_Control_REF_27662 mSwitchRoleOfTouchControl;
};

TEST_P(DT25_DRVC_TRSC_RVCM_CVADAS_Switch_Role_of_Touch_Control_REF_27662_TEST, test)
{
    mSwitchRoleOfTouchControl.setUpMainCameraType(GetParam());
    mSwitchRoleOfTouchControl.setUpIgnition(EIgnition::RUN);
    mSwitchRoleOfTouchControl.setUpSuppression();
    mSwitchRoleOfTouchControl.setUpSequence();
    mSwitchRoleOfTouchControl.startSequence();
}

INSTANTIATE_TEST_CASE_P(DT25_DRVC_TRSC_RVCM,
                        DT25_DRVC_TRSC_RVCM_CVADAS_Switch_Role_of_Touch_Control_REF_27662_TEST,
                        testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM));

}  // namespace com::mitsubishielectric::ahu::normalrvc
