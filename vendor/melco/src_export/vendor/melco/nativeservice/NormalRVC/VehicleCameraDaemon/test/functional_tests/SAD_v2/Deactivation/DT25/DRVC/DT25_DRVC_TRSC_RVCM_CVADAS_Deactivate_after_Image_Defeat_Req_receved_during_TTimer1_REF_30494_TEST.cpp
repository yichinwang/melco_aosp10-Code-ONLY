/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_after_Image_Defeat_Req_receved_during_TTimer1_REF_30494.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

class
    DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_after_Image_Defeat_Req_receved_during_TTimer1_REF_30494_TEST
    : public ::testing::Test {
};

TEST_F(
    DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_after_Image_Defeat_Req_receved_during_TTimer1_REF_30494_TEST,
    test)
{
    DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_after_Image_Defeat_Req_receved_during_TTimer1_REF_30494<
        DT25_CVADAS_Activate_Camera_Screen_By_ShiftLeverPosition_REF_30370>
        dB;

    dB.setUpTTimer1Status(true);
    dB.setUpIgnition(EIgnition::RUN);
    dB.setUpMainCameraType(CamType::CT_CVADAS);
    dB.setUpSuppression();
    dB.setUpSequence();
    dB.startSequence();
    dB.stopSequence();
}

}  // namespace com::mitsubishielectric::ahu::normalrvc