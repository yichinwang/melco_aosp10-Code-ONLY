/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "SAD_v2/DTC/DT25/DT25_DRVC_TRSC_RVCM_Send_LVDS_error_status_on_DTC_clear_notification_REF_28680.h"

namespace com::mitsubishielectric::ahu::normalrvc {

class DT25_DRVC_TRSC_RVCM_Send_LVDS_error_status_on_DTC_clear_notification_REF_28680_TEST
    : public ::testing::TestWithParam<std::tuple<CamType, bool, bool, bool, bool>> {
protected:
    void TearDown() override { test.stopSequence(); }

    DT25_DRVC_TRSC_RVCM_Send_LVDS_error_status_on_DTC_clear_notification_REF_28680 test;
};

TEST_P(DT25_DRVC_TRSC_RVCM_Send_LVDS_error_status_on_DTC_clear_notification_REF_28680_TEST,
       DTCGeneralCase)
{
    test.setUpIgnition(EIgnition::RUN);
    test.setUpMainCameraType(std::get<CamType>(GetParam()));
    test.setEnableCondition(std::get<1>(GetParam()));
    test.setInternalErrorStatus(std::get<2>(GetParam()));
    test.setCommunicationsTimeout(std::get<3>(GetParam()));
    test.setExternalErrorStatus(std::get<4>(GetParam()));
    test.setUpSuppression();
    test.setUpSequence();
    test.startSequence();
}

INSTANTIATE_TEST_CASE_P(
    DT25_DRVC_TRSC_RVCM,
    DT25_DRVC_TRSC_RVCM_Send_LVDS_error_status_on_DTC_clear_notification_REF_28680_TEST,
    testing::Values(
        std::tuple<CamType, bool, bool, bool, bool>(CamType::CT_DRVC, true, true, true, true),
        std::tuple<CamType, bool, bool, bool, bool>(CamType::CT_DRVC, true, true, false, false),
        std::tuple<CamType, bool, bool, bool, bool>(CamType::CT_DRVC, true, false, true, false),
        std::tuple<CamType, bool, bool, bool, bool>(CamType::CT_DRVC, true, false, false, true),
        std::tuple<CamType, bool, bool, bool, bool>(CamType::CT_DRVC, false, true, true, true),
        std::tuple<CamType, bool, bool, bool, bool>(CamType::CT_TRSC_RVCM, true, true, true, true),
        std::tuple<CamType, bool, bool, bool, bool>(CamType::CT_TRSC_RVCM,
                                                    true,
                                                    true,
                                                    false,
                                                    false),
        std::tuple<CamType, bool, bool, bool, bool>(CamType::CT_TRSC_RVCM,
                                                    true,
                                                    false,
                                                    true,
                                                    false),
        std::tuple<CamType, bool, bool, bool, bool>(CamType::CT_TRSC_RVCM,
                                                    true,
                                                    false,
                                                    false,
                                                    true),
        std::tuple<CamType, bool, bool, bool, bool>(CamType::CT_TRSC_RVCM,
                                                    false,
                                                    true,
                                                    true,
                                                    true)));

}  // namespace com::mitsubishielectric::ahu::normalrvc
