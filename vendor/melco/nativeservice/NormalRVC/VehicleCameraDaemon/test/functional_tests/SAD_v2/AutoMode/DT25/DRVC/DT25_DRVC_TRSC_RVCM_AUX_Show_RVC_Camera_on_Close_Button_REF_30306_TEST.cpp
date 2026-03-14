/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "DT25_DRVC_TRSC_RVCM_AUX_Show_RVC_Camera_on_Close_Button_REF_30306.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

class DT25_DRVC_TRSC_RVCM_AUX_Show_previos_Camera_on_Close_Button_REF_30306_TEST
    : public ::testing::TestWithParam<CamType> {
protected:
    void TearDown() override { mSequence.stopSequence(); }

protected:
    DT25_DRVC_TRSC_RVCM_AUX_Show_previos_Camera_on_Close_Button_REF_30306<
        DT25_DRVC_TRSC_RVCM_Activate_Camera_Screen_By_ShiftLeverPosition_REF_27502>
        mSequence;
};

TEST_P(DT25_DRVC_TRSC_RVCM_AUX_Show_previos_Camera_on_Close_Button_REF_30306_TEST, switchToAux1)
{
    auto camera = GetParam();

    mSequence.setUpTTimer1Status(false);
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setOptionalCamera(AuxCamera::AUX1);
    mSequence.setUpMainCameraType(camera);
    mSequence.setUpIgnition(EIgnition::RUN);
    mSequence.setUpSuppression();
    mSequence.setUpSequence();
    mSequence.startSequence();
}

TEST_P(DT25_DRVC_TRSC_RVCM_AUX_Show_previos_Camera_on_Close_Button_REF_30306_TEST, switchToAux2)
{
    auto camera = GetParam();

    mSequence.setUpTTimer1Status(false);
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setOptionalCamera(AuxCamera::AUX2);
    mSequence.setUpMainCameraType(camera);
    mSequence.setUpIgnition(EIgnition::RUN);
    mSequence.setUpSuppression();
    mSequence.setUpSequence();
    mSequence.startSequence();
}

INSTANTIATE_TEST_CASE_P(REF_30306,
                        DT25_DRVC_TRSC_RVCM_AUX_Show_previos_Camera_on_Close_Button_REF_30306_TEST,
                        ::testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM));

}  // namespace com::mitsubishielectric::ahu::normalrvc
