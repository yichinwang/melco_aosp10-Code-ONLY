/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SAD_v2/DTC/DT25/DT25_DRVC_TRSC_RVCM_CVADAS_Process_General_enable_condition_notification_REF_28505.h"
#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {
enum { IGNITIONSTATUS = 0, MAINCAMERATYPE };

class DT25_DRVC_Process_General_enable_condition_notification_REF_28505_TEST
    : public ::testing::TestWithParam<std::tuple<EIgnition, CamType>> {
protected:
    void TearDown() override { test.stopSequence(); }

    DT25_DRVC_TRSC_RVCM_CVADAS_Process_General_enable_condition_notification_REF_28505 test;
};

TEST_P(DT25_DRVC_Process_General_enable_condition_notification_REF_28505_TEST, test)
{
    test.setUpIgnition(std::get<IGNITIONSTATUS>(GetParam()));
    test.setUpMainCameraType(std::get<MAINCAMERATYPE>(GetParam()));
    test.setUpSuppression();
    test.setUpSequence();
    test.startSequence();
}

INSTANTIATE_TEST_CASE_P(
    DT25_DRVC,
    DT25_DRVC_Process_General_enable_condition_notification_REF_28505_TEST,
    testing::Combine(testing::Values(EIgnition::START, EIgnition::RUN),
                     testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM, CamType::CT_CVADAS)));

}  // namespace com::mitsubishielectric::ahu::normalrvc
