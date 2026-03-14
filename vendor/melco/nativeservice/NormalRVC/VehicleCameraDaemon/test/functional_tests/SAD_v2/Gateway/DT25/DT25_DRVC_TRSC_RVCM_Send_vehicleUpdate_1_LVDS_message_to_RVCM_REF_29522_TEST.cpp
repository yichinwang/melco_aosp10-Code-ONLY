/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SAD_v2/Gateway/DT25/DT25_DRVC_TRSC_RVCM_Send_vehicleUpdate_1_LVDS_message_to_RVCM_REF_29522.h"
#include "Base/ETgwCameraDispStat.h"
#include "ConfigProvider/Config.h"
#include "SAD_v2/TestParamPrinter.h"
#include "gtest/gtest-param-test.h"
#include <gtest/gtest.h>
#include <optional>
#include <tuple>

namespace com::mitsubishielectric::ahu::normalrvc {

typedef std::tuple<CamType,
                   std::optional<AirSuspensionValidity>,
                   std::optional<Wheelbase>,
                   std::optional<EBodyTypes>,
                   std::optional<EDuallyPrsnt>>
    TestParam;

class DT25_DRVC_TRSC_RVCM_Send_vehicleUpdate_1_LVDS_message_to_RVCM_REF_29522_TEST
    : public ::testing::TestWithParam<TestParam> {
protected:
    DT25_DRVC_TRSC_RVCM_Send_vehicleUpdate_1_LVDS_message_to_RVCM_REF_29522 mDB;
};

TEST_P(DT25_DRVC_TRSC_RVCM_Send_vehicleUpdate_1_LVDS_message_to_RVCM_REF_29522_TEST, test)
{
    mDB.setUpMainCameraType(std::get<CamType>(GetParam()));
    mDB.setCanNode27(std::get<std::optional<AirSuspensionValidity>>(GetParam()));
    mDB.setWheelBase(std::get<std::optional<Wheelbase>>(GetParam()));
    mDB.setBodyType(std::get<std::optional<EBodyTypes>>(GetParam()));
    mDB.setDualRearWheelsPresent(std::get<std::optional<EDuallyPrsnt>>(GetParam()));
    mDB.setUpSuppression();
    mDB.setUpSequence();
    mDB.startSequence();
    mDB.stopSequence();
}

INSTANTIATE_TEST_CASE_P(
    DT25_DRVC_TRSC_RVCM_Air_Suspension_Validity_test,
    DT25_DRVC_TRSC_RVCM_Send_vehicleUpdate_1_LVDS_message_to_RVCM_REF_29522_TEST,
    testing::Combine(
        testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM),
        testing::Values(std::optional<AirSuspensionValidity>(),
                        std::optional<AirSuspensionValidity>(AirSuspensionValidity::PRESENT),
                        std::optional<AirSuspensionValidity>(AirSuspensionValidity::ABSENT),
                        std::optional<AirSuspensionValidity>(AirSuspensionValidity::UNDEFINED)),
        testing::Values(std::optional<Wheelbase>(Wheelbase::TYPE_1)),
        testing::Values(std::optional<EBodyTypes>(EBodyTypes::ABSENT)),
        testing::Values(std::optional<EDuallyPrsnt>(EDuallyPrsnt::PRESENT))),
    [](const testing::TestParamInfo<
        DT25_DRVC_TRSC_RVCM_Send_vehicleUpdate_1_LVDS_message_to_RVCM_REF_29522_TEST::ParamType>&
           info) { return test::getParamValueCombinationStr(info.index == 0, info.param); });

INSTANTIATE_TEST_CASE_P(
    DT25_DRVC_TRSC_RVCM_Wheel_Base_test,
    DT25_DRVC_TRSC_RVCM_Send_vehicleUpdate_1_LVDS_message_to_RVCM_REF_29522_TEST,
    testing::Combine(
        testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM),
        testing::Values(std::optional<AirSuspensionValidity>(AirSuspensionValidity::ABSENT)),
        testing::Values(std::optional<Wheelbase>(),
                        std::optional<Wheelbase>(Wheelbase::INVALID),
                        std::optional<Wheelbase>(Wheelbase::TYPE_1),
                        std::optional<Wheelbase>(Wheelbase::TYPE_2),
                        std::optional<Wheelbase>(Wheelbase::TYPE_3),
                        std::optional<Wheelbase>(Wheelbase::TYPE_4),
                        std::optional<Wheelbase>(Wheelbase::UNDEFINED)),
        testing::Values(std::optional<EBodyTypes>(EBodyTypes::ABSENT)),
        testing::Values(std::optional<EDuallyPrsnt>(EDuallyPrsnt::NOT_PRESENT))),
    [](const testing::TestParamInfo<
        DT25_DRVC_TRSC_RVCM_Send_vehicleUpdate_1_LVDS_message_to_RVCM_REF_29522_TEST::ParamType>&
           info) { return test::getParamValueCombinationStr(info.index == 0, info.param); });

INSTANTIATE_TEST_CASE_P(
    DT25_DRVC_TRSC_RVCM_Body_Types_test,
    DT25_DRVC_TRSC_RVCM_Send_vehicleUpdate_1_LVDS_message_to_RVCM_REF_29522_TEST,
    testing::Combine(
        testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM),
        testing::Values(std::optional<AirSuspensionValidity>(AirSuspensionValidity::ABSENT)),
        testing::Values(std::optional<Wheelbase>(Wheelbase::TYPE_1)),
        testing::Values(std::optional<EBodyTypes>(EBodyTypes::ABSENT),
                        std::optional<EBodyTypes>(EBodyTypes::TYPE_1),
                        std::optional<EBodyTypes>(EBodyTypes::TYPE_2),
                        std::optional<EBodyTypes>(EBodyTypes::TYPE_3),
                        std::optional<EBodyTypes>(EBodyTypes::TYPE_4),
                        std::optional<EBodyTypes>(EBodyTypes::TYPE_5),
                        std::optional<EBodyTypes>(EBodyTypes::TYPE_6),
                        std::optional<EBodyTypes>(EBodyTypes::TYPE_7),
                        std::optional<EBodyTypes>(EBodyTypes::UNDEFINED)),
        testing::Values(std::optional<EDuallyPrsnt>(EDuallyPrsnt::NOT_PRESENT))),
    [](const testing::TestParamInfo<
        DT25_DRVC_TRSC_RVCM_Send_vehicleUpdate_1_LVDS_message_to_RVCM_REF_29522_TEST::ParamType>&
           info) { return test::getParamValueCombinationStr(info.index == 0, info.param); });

INSTANTIATE_TEST_CASE_P(
    DT25_DRVC_TRSC_RVCM_Dual_Rear_Wheel_Present_test,
    DT25_DRVC_TRSC_RVCM_Send_vehicleUpdate_1_LVDS_message_to_RVCM_REF_29522_TEST,
    testing::Combine(
        testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM),
        testing::Values(std::optional<AirSuspensionValidity>(AirSuspensionValidity::ABSENT)),
        testing::Values(std::optional<Wheelbase>(Wheelbase::INVALID)),
        testing::Values(std::optional<EBodyTypes>(EBodyTypes::ABSENT)),
        testing::Values(std::optional<EDuallyPrsnt>(),
                        std::optional<EDuallyPrsnt>(EDuallyPrsnt::NOT_PRESENT),
                        std::optional<EDuallyPrsnt>(EDuallyPrsnt::PRESENT),
                        std::optional<EDuallyPrsnt>(EDuallyPrsnt::UNDEFINED))),
    [](const testing::TestParamInfo<
        DT25_DRVC_TRSC_RVCM_Send_vehicleUpdate_1_LVDS_message_to_RVCM_REF_29522_TEST::ParamType>&
           info) { return test::getParamValueCombinationStr(info.index == 0, info.param); });

}  // namespace com::mitsubishielectric::ahu::normalrvc
