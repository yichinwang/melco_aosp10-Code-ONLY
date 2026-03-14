/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DT25_CVADAS_DRVC_SVC_TRSC_RVCM_Diag_Process_CommandID_0312_REF_31059.h"

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

class DT25_CVADAS_DRVC_SVC_TRSC_RVCM_Diag_Process_CommandID_0312_REF_31059_TEST
    : public ::testing::TestWithParam<CamType> {
protected:
    DT25_CVADAS_DRVC_SVC_TRSC_RVCM_Diag_Process_CommandID_0312_REF_31059 mSequence;
};

TEST_P(DT25_CVADAS_DRVC_SVC_TRSC_RVCM_Diag_Process_CommandID_0312_REF_31059_TEST,
       Diag_command_0312_signal_present)
{
    mSequence.setUpMainCameraType(GetParam());
    mSequence.setUpIgnition(EIgnition::RUN);
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);

    mSequence.setUpSuppression();
    mSequence.setUpSequence();
    mSequence.startSequence();
}

TEST_P(DT25_CVADAS_DRVC_SVC_TRSC_RVCM_Diag_Process_CommandID_0312_REF_31059_TEST,
       Diag_command_0312_invalid_payload)
{
    mSequence.setUpMainCameraType(GetParam());
    mSequence.setUpIgnition(EIgnition::RUN);
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setInvalidPayload();

    mSequence.setUpSuppression();
    mSequence.setUpSequence();
    mSequence.startSequence();
}

TEST_P(DT25_CVADAS_DRVC_SVC_TRSC_RVCM_Diag_Process_CommandID_0312_REF_31059_TEST,
       Diag_command_0312_signal_absent)
{
    mSequence.setUpMainCameraType(GetParam());
    mSequence.setUpIgnition(EIgnition::RUN);
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setSignalAbsent();

    mSequence.setUpSuppression();
    mSequence.setUpSequence();
    mSequence.startSequence();
}

TEST_P(DT25_CVADAS_DRVC_SVC_TRSC_RVCM_Diag_Process_CommandID_0312_REF_31059_TEST,
       Diag_command_0312_reverse_during_diag)
{
    mSequence.enableReverseDuringDiag();
    mSequence.setUpMainCameraType(GetParam());
    mSequence.setUpIgnition(EIgnition::RUN);
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);

    mSequence.setUpSuppression();
    mSequence.setUpSequence();
    mSequence.startSequence();
}

TEST_P(DT25_CVADAS_DRVC_SVC_TRSC_RVCM_Diag_Process_CommandID_0312_REF_31059_TEST,
       Diag_command_0312_camera_visible)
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
    DT25_CVADAS_DRVC_SVC_TRSC_RVCM_Diag_Process_CommandID_0312_REF_31059_TEST::ParamType;

INSTANTIATE_TEST_CASE_P(REF_31059,
                        DT25_CVADAS_DRVC_SVC_TRSC_RVCM_Diag_Process_CommandID_0312_REF_31059_TEST,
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
