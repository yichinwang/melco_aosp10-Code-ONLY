/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "DT25_CVADAS_AUX_Switch_between_AUX_camera_screens_by_pressing_camera_icon_REF_30585.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

TEST(DT25_CVADAS_AUX_Switch_between_AUX_camera_screens_by_pressing_camera_icon_REF_30585_TEST,
     switchFromAux1ToAux2)
{
    DT25_CVADAS_AUX_Switch_between_AUX_camera_screens_by_pressing_camera_icon_REF_30585<
        DT25_CVADAS_AUX_Activate_AUX1_camera_on_CVADAS_camera_screen_REF_30584>
        sequence;

    sequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    sequence.setUpMainCameraType(CamType::CT_CVADAS);
    sequence.setOptionalCamera(AuxCamera::AUX1);
    sequence.setUpIgnition(EIgnition::RUN);
    sequence.setUpSuppression();
    sequence.setUpSequence();
    sequence.startSequence();
}

TEST(DT25_CVADAS_AUX_Switch_between_AUX_camera_screens_by_pressing_camera_icon_REF_30585_TEST,
     switchFromAux2ToAux1)
{
    DT25_CVADAS_AUX_Switch_between_AUX_camera_screens_by_pressing_camera_icon_REF_30585<
        DT25_CVADAS_AUX_Switch_between_AUX_camera_screens_by_pressing_camera_icon_REF_30585<
            DT25_CVADAS_AUX_Activate_AUX1_camera_on_CVADAS_camera_screen_REF_30584>>
        sequence;

    sequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    sequence.setUpMainCameraType(CamType::CT_CVADAS);
    sequence.setOptionalCamera(AuxCamera::AUX2);
    sequence.setUpIgnition(EIgnition::RUN);
    sequence.setUpSuppression();
    sequence.setUpSequence();
    sequence.startSequence();
}

}  // namespace com::mitsubishielectric::ahu::normalrvc
