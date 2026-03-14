/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "SAD_v2/DTC/DT25/DT25_DRVC_TRSC_RVCM_Send_DTC_notification_default_values_on_DTC_clear_notification_REF_28506.h"

namespace com::mitsubishielectric::ahu::normalrvc {

class
    DT25_DRVC_TRSC_RVCM_Send_DTC_notification_default_values_on_DTC_clear_notification_REF_28506_TEST
    : public ::testing::TestWithParam<std::tuple<bool, CamType>> {
protected:
    void TearDown() override { test.stopSequence(); }

    DT25_DRVC_TRSC_RVCM_Send_DTC_notification_default_values_on_DTC_clear_notification_REF_28506
        test;

    enum { ENABLE_CONDITION, CAM_TYPE };
};

TEST_P(
    DT25_DRVC_TRSC_RVCM_Send_DTC_notification_default_values_on_DTC_clear_notification_REF_28506_TEST,
    generalTestCase)
{
    test.setUpIgnition(EIgnition::RUN);
    test.setUpMainCameraType(std::get<CAM_TYPE>(GetParam()));
    test.setEnableCondition(std::get<ENABLE_CONDITION>(GetParam()));
    test.setUpSuppression();
    test.setUpSequence();
    test.startSequence();
}

INSTANTIATE_TEST_CASE_P(
    DT25_DRVC_TRSC_RVCM,
    DT25_DRVC_TRSC_RVCM_Send_DTC_notification_default_values_on_DTC_clear_notification_REF_28506_TEST,
    testing::Values(std::make_tuple(true, CamType::CT_DRVC),
                    std::make_tuple(true, CamType::CT_TRSC_RVCM),
                    std::make_tuple(false, CamType::CT_DRVC),
                    std::make_tuple(false, CamType::CT_TRSC_RVCM)));

}  // namespace com::mitsubishielectric::ahu::normalrvc
