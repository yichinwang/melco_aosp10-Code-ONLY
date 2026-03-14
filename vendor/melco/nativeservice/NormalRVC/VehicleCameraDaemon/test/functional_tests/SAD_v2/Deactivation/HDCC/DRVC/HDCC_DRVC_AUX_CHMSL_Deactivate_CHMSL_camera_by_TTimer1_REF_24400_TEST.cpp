/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#ifndef com_mitsubishielectric_ahu_normalrvc_HDCC_DRVC_AUX_CHMSL_DEACTIVATE_CHMSL_CAMERA_BY_TTIMER1_REF_24400_TEST_H_
#define com_mitsubishielectric_ahu_normalrvc_HDCC_DRVC_AUX_CHMSL_DEACTIVATE_CHMSL_CAMERA_BY_TTIMER1_REF_24400_TEST_H_

#include "HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_TTimer1_REF_24400.h"

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

class HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_TTimer1_REF_24400_TEST
    : public ::testing::TestWithParam<VehicleLineIdSR22> {
};

TEST_P(HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_TTimer1_REF_24400_TEST,
       BY_GEARPOSITION_AUX_CHMSL)
{
    HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_TTimer1_REF_24400 mActivateCHMSLSubCamera(
        EMainCameraActivationType::BY_GEARPOSITION);

    mActivateCHMSLSubCamera.setUpCarline(GetParam());
    mActivateCHMSLSubCamera.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mActivateCHMSLSubCamera.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);
    mActivateCHMSLSubCamera.setUpSequence();

    mActivateCHMSLSubCamera.startSequence();

    mActivateCHMSLSubCamera.stopSequence();
}

TEST_P(HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_TTimer1_REF_24400_TEST,
       BY_REVERSEGEAR_AUX_CHMSL)
{
    HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_TTimer1_REF_24400 mActivateCHMSLSubCamera(
        EMainCameraActivationType::BY_REVERSEGEAR);

    mActivateCHMSLSubCamera.setUpCarline(GetParam());
    mActivateCHMSLSubCamera.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mActivateCHMSLSubCamera.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);
    mActivateCHMSLSubCamera.setUpSequence();

    mActivateCHMSLSubCamera.startSequence();

    mActivateCHMSLSubCamera.stopSequence();
}

TEST_P(HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_TTimer1_REF_24400_TEST,
       BY_GEARPOSITION_NONE_CHMSL)
{
    HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_TTimer1_REF_24400 mActivateCHMSLSubCamera(
        EMainCameraActivationType::BY_GEARPOSITION);

    mActivateCHMSLSubCamera.setUpCarline(GetParam());
    mActivateCHMSLSubCamera.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_ABSENT);
    mActivateCHMSLSubCamera.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);
    mActivateCHMSLSubCamera.setUpSequence();

    mActivateCHMSLSubCamera.startSequence();

    mActivateCHMSLSubCamera.stopSequence();
}

TEST_P(HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_TTimer1_REF_24400_TEST,
       BY_REVERSEGEAR_NONE_CHMSL)
{
    HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_TTimer1_REF_24400 mActivateCHMSLSubCamera(
        EMainCameraActivationType::BY_REVERSEGEAR);

    mActivateCHMSLSubCamera.setUpCarline(GetParam());
    mActivateCHMSLSubCamera.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_ABSENT);
    mActivateCHMSLSubCamera.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);
    mActivateCHMSLSubCamera.setUpSequence();

    mActivateCHMSLSubCamera.startSequence();

    mActivateCHMSLSubCamera.stopSequence();
}

INSTANTIATE_TEST_SUITE_P(OptionalCameras,
                         HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_TTimer1_REF_24400_TEST,
                         ::testing::Values(VehicleLineIdSR22::VL_DJ, VehicleLineIdSR22::VL_D2));

}  // namespace com::mitsubishielectric::ahu::normalrvc

#endif  // com_mitsubishielectric_ahu_normalrvc_HDCC_DRVC_AUX_CHMSL_DEACTIVATE_CHMSL_CAMERA_BY_TTIMER1_REF_24400_TEST_H
