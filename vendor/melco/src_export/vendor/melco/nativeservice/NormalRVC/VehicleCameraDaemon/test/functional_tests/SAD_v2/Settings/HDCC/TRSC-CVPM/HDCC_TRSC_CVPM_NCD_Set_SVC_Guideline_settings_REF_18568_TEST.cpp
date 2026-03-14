/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_TRSC_CVPM_NCD_Set_SVC_Guideline_settings_REF_18568.h"

using namespace ::testing;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_TRSC_CVPM_NCD_Set_SVC_Guideline_settings_REF_18568_TEST
    : public ::testing::TestWithParam<EVehicleSettingStatus> {
protected:
    HDCC_TRSC_CVPM_NCD_Set_SVC_Guideline_settings_REF_18568 mSettings;

protected:
    void SetUp() override
    {
        EXPECT_CALL(mSettings.getVehicleConfigMock(), getByte(_, _))
            .WillRepeatedly(Return(common::ERR_SUCCESS));

        EXPECT_CALL(mSettings.getQCarCamMock(), qcarcam_s_param(HANDLER, _, _))
            .Times(testing::AnyNumber());
    }
};

INSTANTIATE_TEST_CASE_P(SettingStatus,
                        HDCC_TRSC_CVPM_NCD_Set_SVC_Guideline_settings_REF_18568_TEST,
                        testing::Values(EVehicleSettingStatus::OFF, EVehicleSettingStatus::ON));

TEST_P(HDCC_TRSC_CVPM_NCD_Set_SVC_Guideline_settings_REF_18568_TEST, isRecieved)
{
    mSettings.setIsRecieveCommand(true);
    mSettings.setVehicleStatus(GetParam());
    mSettings.setUpSequence();
}

TEST_P(HDCC_TRSC_CVPM_NCD_Set_SVC_Guideline_settings_REF_18568_TEST, isNOTRecieved)
{
    mSettings.setIsRecieveCommand(false);
    mSettings.setVehicleStatus(GetParam());
    mSettings.setUpSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
