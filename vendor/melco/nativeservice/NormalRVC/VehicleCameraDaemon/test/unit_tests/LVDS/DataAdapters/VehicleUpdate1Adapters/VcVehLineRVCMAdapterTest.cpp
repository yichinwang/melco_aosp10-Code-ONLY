/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "LVDS/DataAdapters/VehicleUpdate1Adapters/VcVehLineRVCMAdapter.h"

#include "ConfigProvider/Config.h"
#include "ConfigProvider/MockIBodyTypesProvider.h"
#include "ConfigProvider/MockIConfigProvider.h"
#include "ConfigProvider/MockIGearBoxTypeProvider.h"
#include "ConfigProvider/MockIMeVehicleLineProvider.h"
#include "ConfigProvider/MockIVehicleLineIDProvider.h"

#include <Error.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using common::ERR_FAILED;
using common::ERR_SUCCESS;
using ::testing::_;
using testing::Return;
using testing::SetArgReferee;

class VcVehLineRVCMAdapterContext {
protected:
    MockIMeVehicleLineProvider mMeVehiceLineProvider;
    MockIVehicleLineIDProvider mVehicleLineIDProvider;
    MockIBodyTypesProvider mBodyTypesProvider;
};

class VcVehLineRVCMAdapterTestCommon
    : public VcVehLineRVCMAdapterContext
    , public testing::TestWithParam<std::tuple<uint8_t, EVehLineRVCM>> {
};

class VcVehLineRVCMAdapterTestDT25
    : public VcVehLineRVCMAdapterContext
    , public testing::TestWithParam<std::tuple<EBodyTypes, EVehLineRVCM>> {
    void SetUp() override
    {
        EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID())
            .WillOnce(Return(static_cast<uint8_t>(VehicleLineID::VL_DT25)));
    }
};

TEST_P(VcVehLineRVCMAdapterTestCommon, getVcVehLineRVCM_Common)
{
    EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID())
        .WillOnce(Return(std::get<0>(GetParam())));

    if (static_cast<VehicleLineIdSR22>(std::get<0>(GetParam())) == VehicleLineIdSR22::VL_D2) {
        EXPECT_CALL(mMeVehiceLineProvider, getMeVehicleLineID())
            .WillOnce(Return(std::get<0>(GetParam())));
    }

    VcVehLineRVCMAdapter mVcVehLineRVCMAdapter{mVehicleLineIDProvider, mMeVehiceLineProvider,
                                               mBodyTypesProvider};

    ASSERT_EQ(mVcVehLineRVCMAdapter.getVcVehLineRVCM(), std::get<1>(GetParam()));
}

TEST_P(VcVehLineRVCMAdapterTestDT25, getVcVehLineRVCM_DT25)
{
    EXPECT_CALL(mBodyTypesProvider, getBodyTypes()).WillOnce(Return(std::get<0>(GetParam())));

    VcVehLineRVCMAdapter mVcVehLineRVCMAdapter{mVehicleLineIDProvider, mMeVehiceLineProvider,
                                               mBodyTypesProvider};

    ASSERT_EQ(mVcVehLineRVCMAdapter.getVcVehLineRVCM(), std::get<1>(GetParam()));
}

INSTANTIATE_TEST_CASE_P(
    VcVehLineRVCMAdapterCommonTestSetup,
    VcVehLineRVCMAdapterTestCommon,
    testing::Values(
        std::make_tuple(static_cast<uint8_t>(VehicleLineIdSR22::VL_DS), EVehLineRVCM::VEH_DS),
        std::make_tuple(static_cast<uint8_t>(VehicleLineIdSR22::VL_D2), EVehLineRVCM::VEH_D2),
        std::make_tuple(static_cast<uint8_t>(VehicleLineIdSR22::VL_DD), EVehLineRVCM::VEH_DD),
        std::make_tuple(static_cast<uint8_t>(VehicleLineIdSR22::VL_DP), EVehLineRVCM::VEH_DP),
        std::make_tuple(static_cast<uint8_t>(VehicleLineIdSR22::VL_DJ), EVehLineRVCM::VEH_DJ),
        std::make_tuple(static_cast<uint8_t>(VehicleLineIdSR22::VL_RU), EVehLineRVCM::VEH_RU),
        std::make_tuple(static_cast<uint8_t>(VehicleLineIdSR22::VL_DF), EVehLineRVCM::VEH_DF),
        std::make_tuple(static_cast<uint8_t>(VehicleLineIdSR22::VL_DT), EVehLineRVCM::VEH_DT),
        std::make_tuple(static_cast<uint8_t>(VehicleLineID::VL_WL), EVehLineRVCM::VEH_WL),
        std::make_tuple(static_cast<uint8_t>(VehicleLineID::VL_INVALID), EVehLineRVCM::SNA),
        std::make_tuple(static_cast<uint8_t>(VehicleLineID::SNA), EVehLineRVCM::SNA),
        std::make_tuple(155 /*some undefined value*/, EVehLineRVCM::SNA)));

INSTANTIATE_TEST_CASE_P(
    VcVehLineRVCMAdapterDT25TestSetup,
    VcVehLineRVCMAdapterTestDT25,
    testing::Values(std::make_tuple(EBodyTypes::ABSENT, EVehLineRVCM::VEH_NONE),
                    std::make_tuple(EBodyTypes::TYPE_1, EVehLineRVCM::VEH_D2),
                    std::make_tuple(EBodyTypes::TYPE_2, EVehLineRVCM::VEH_DD),
                    std::make_tuple(EBodyTypes::TYPE_3, EVehLineRVCM::VEH_DF),
                    std::make_tuple(EBodyTypes::TYPE_4, EVehLineRVCM::VEH_DJ),
                    std::make_tuple(EBodyTypes::TYPE_5, EVehLineRVCM::VEH_DP),
                    std::make_tuple(EBodyTypes::TYPE_6, EVehLineRVCM::VEH_DX),
                    std::make_tuple(EBodyTypes::TYPE_7, EVehLineRVCM::VEH_DT25),
                    std::make_tuple(static_cast<EBodyTypes>(8) /*some undefined value*/,
                                    EVehLineRVCM::SNA)));

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
