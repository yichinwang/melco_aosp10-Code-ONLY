/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SAD_v2/Gateway/DT25/DT25_DRVC_TRSC_RVCM_Send_gridZoomRequest_LVDS_message_to_RVCM_REF_29529.h"
#include "ConfigProvider/Config.h"
#include "CpuComInteraction/EVehicleSettingStatus.h"
#include "SAD_v2/TestParamPrinter.h"
#include "gtest/gtest-param-test.h"
#include <cstdint>
#include <gtest/gtest.h>
#include <optional>
#include <tuple>

namespace com::mitsubishielectric::ahu::normalrvc {

typedef std::tuple<CamType, std::optional<bool>> TestParam;

class DT25_DRVC_TRSC_RVCM_Send_gridZoomRequest_LVDS_message_to_RVCM_REF_29529_TEST
    : public ::testing::TestWithParam<TestParam> {
protected:
    DT25_DRVC_TRSC_RVCM_Send_gridZoomRequest_LVDS_message_to_RVCM_REF_29529 mDB;
};

TEST_P(DT25_DRVC_TRSC_RVCM_Send_gridZoomRequest_LVDS_message_to_RVCM_REF_29529_TEST, test)
{
    mDB.setUpMainCameraType(std::get<CamType>(GetParam()));
    mDB.setDynamicGridlineProperty(std::get<std::optional<bool>>(GetParam()));

    mDB.setUpSuppression();
    mDB.setUpSequence();
    mDB.startSequence();
    mDB.stopSequence();
}

INSTANTIATE_TEST_CASE_P(
    DT25_DRVC_TRSC_RVCM,
    DT25_DRVC_TRSC_RVCM_Send_gridZoomRequest_LVDS_message_to_RVCM_REF_29529_TEST,
    testing::Combine(
        /* Camera Type */
        testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM),
        /* Dynamic Gridline */
        testing::Values(std::optional<bool>(),
                        std::optional<bool>(false),
                        std::optional<bool>(true))),
    [](const testing::TestParamInfo<
        DT25_DRVC_TRSC_RVCM_Send_gridZoomRequest_LVDS_message_to_RVCM_REF_29529_TEST::ParamType>&
           info) { return test::getParamValueCombinationStr(info.index == 0, info.param); });

}  // namespace com::mitsubishielectric::ahu::normalrvc
