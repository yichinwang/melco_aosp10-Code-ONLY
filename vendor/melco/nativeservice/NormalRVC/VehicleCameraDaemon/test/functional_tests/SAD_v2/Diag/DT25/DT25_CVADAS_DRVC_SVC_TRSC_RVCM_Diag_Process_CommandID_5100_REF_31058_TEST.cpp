/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DT25_CVADAS_DRVC_SVC_TRSC_RVCM_Diag_Process_CommandID_5100_REF_31058.h"

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

class DT25_CVADAS_DRVC_SVC_TRSC_RVCM_Diag_Process_CommandID_5100_REF_31058_TEST
    : public ::testing::TestWithParam<CamType> {
protected:
    DT25_CVADAS_DRVC_SVC_TRSC_RVCM_Diag_Process_CommandID_5100_REF_31058 mSequence;
};

TEST_P(DT25_CVADAS_DRVC_SVC_TRSC_RVCM_Diag_Process_CommandID_5100_REF_31058_TEST, Diag_command_5100)
{
    mSequence.setUpMainCameraType(GetParam());
    mSequence.setUpIgnition(EIgnition::RUN);
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);

    mSequence.setUpSuppression();
    mSequence.setUpSequence();
    mSequence.startSequence();
}

TEST_P(DT25_CVADAS_DRVC_SVC_TRSC_RVCM_Diag_Process_CommandID_5100_REF_31058_TEST,
       Diag_process_5100_reverse_durign_diag)
{
    mSequence.enableReverseDuringDiag();
    mSequence.setUpMainCameraType(GetParam());
    mSequence.setUpIgnition(EIgnition::RUN);
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);

    mSequence.setUpSuppression();
    mSequence.setUpSequence();
    mSequence.startSequence();
}

TEST_P(DT25_CVADAS_DRVC_SVC_TRSC_RVCM_Diag_Process_CommandID_5100_REF_31058_TEST,
       Diag_command_5100_camera_visible)
{
    mSequence.setUpMainCameraType(GetParam());
    mSequence.setUpIgnition(EIgnition::RUN);
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.enableCameraVisibility();

    mSequence.setUpSuppression();
    mSequence.setUpSequence();
    mSequence.startSequence();
}

using TestClassParam =
    DT25_CVADAS_DRVC_SVC_TRSC_RVCM_Diag_Process_CommandID_5100_REF_31058_TEST::ParamType;

INSTANTIATE_TEST_CASE_P(REF_31058,
                        DT25_CVADAS_DRVC_SVC_TRSC_RVCM_Diag_Process_CommandID_5100_REF_31058_TEST,
                        testing::Values(CamType::CT_DRVC,
                                        CamType::CT_TRSC_RVCM,
                                        CamType::CT_CVADAS),
                        [](const testing::TestParamInfo<TestClassParam>& info) {
                            auto camType = info.param;
                            std::string cameraName;
                            switch (camType) {
                            case CamType::CT_DRVC:
                                cameraName = "DRVC";
                                break;
                            case CamType::CT_TRSC_RVCM:
                                cameraName = "TRSC_RVCM";
                                break;
                            case CamType::CT_CVADAS:
                                cameraName = "CVADAS";
                                break;
                            }

                            return cameraName;
                        });

}  // namespace com::mitsubishielectric::ahu::normalrvc
