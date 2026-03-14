/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <tuple>

#include <gtest/gtest.h>

#include "HDCC_CHMSL_Shutdown_On_Ignition_REF_19834.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_CHMSL_Shutdown_On_Ignition_REF_19834_TEST
    : public testing::TestWithParam<
          std::tuple<VehicleLineIdSR22, ETransmissionEquipped, EIgnitionSR22>> {
protected:
    HDCC_CHMSL_Shutdown_On_Ignition_REF_19834 mShutDownSequence;

    void SetUp() override
    {
        EXPECT_CALL(*mShutDownSequence.mCameraIconListener,
                    onCameraIconStatusChange(_)).Times(AnyNumber());
        mShutDownSequence.setUpCarline(std::get<CARLINE>(GetParam()));
        mShutDownSequence.setUpTransmission(std::get<TRANSMISSION>(GetParam()));
        mShutDownSequence.setUpIgnition(std::get<IGNITION>(GetParam()));
    }

private:
    enum { CARLINE = 0, TRANSMISSION, IGNITION };
};

TEST_P(HDCC_CHMSL_Shutdown_On_Ignition_REF_19834_TEST, WithoutCancellation)
{
    mShutDownSequence.setUpShutdownCancellation(false);
    mShutDownSequence.setUpSequence();
}

TEST_P(HDCC_CHMSL_Shutdown_On_Ignition_REF_19834_TEST, WithCancellation)
{
    mShutDownSequence.setUpShutdownCancellation(true);
    mShutDownSequence.setUpSequence();
}

INSTANTIATE_TEST_CASE_P(HDCC_CHMSL_Shutdown,
                        HDCC_CHMSL_Shutdown_On_Ignition_REF_19834_TEST,
                        testing::Values(std::make_tuple(VehicleLineIdSR22::VL_DJ,
                                                        ETransmissionEquipped::AUTOMATIC,
                                                        EIgnitionSR22::IGN_LK),
                                        std::make_tuple(VehicleLineIdSR22::VL_DJ,
                                                        ETransmissionEquipped::AUTOMATIC,
                                                        EIgnitionSR22::OFF_ACC),
                                        std::make_tuple(VehicleLineIdSR22::VL_DJ,
                                                        ETransmissionEquipped::AUTOMATIC,
                                                        EIgnitionSR22::START),
                                        std::make_tuple(VehicleLineIdSR22::VL_DJ,
                                                        ETransmissionEquipped::AUTOMATIC,
                                                        EIgnitionSR22::SNA),
                                        std::make_tuple(VehicleLineIdSR22::VL_DJ,
                                                        ETransmissionEquipped::MANUAL,
                                                        EIgnitionSR22::IGN_LK),
                                        std::make_tuple(VehicleLineIdSR22::VL_DJ,
                                                        ETransmissionEquipped::MANUAL,
                                                        EIgnitionSR22::OFF_ACC),
                                        std::make_tuple(VehicleLineIdSR22::VL_DJ,
                                                        ETransmissionEquipped::MANUAL,
                                                        EIgnitionSR22::START),
                                        std::make_tuple(VehicleLineIdSR22::VL_DJ,
                                                        ETransmissionEquipped::MANUAL,
                                                        EIgnitionSR22::SNA),
                                        std::make_tuple(VehicleLineIdSR22::VL_D2,
                                                        ETransmissionEquipped::AUTOMATIC,
                                                        EIgnitionSR22::IGN_LK),
                                        std::make_tuple(VehicleLineIdSR22::VL_D2,
                                                        ETransmissionEquipped::AUTOMATIC,
                                                        EIgnitionSR22::OFF_ACC),
                                        std::make_tuple(VehicleLineIdSR22::VL_D2,
                                                        ETransmissionEquipped::AUTOMATIC,
                                                        EIgnitionSR22::START),
                                        std::make_tuple(VehicleLineIdSR22::VL_D2,
                                                        ETransmissionEquipped::AUTOMATIC,
                                                        EIgnitionSR22::SNA),
                                        std::make_tuple(VehicleLineIdSR22::VL_D2,
                                                        ETransmissionEquipped::MANUAL,
                                                        EIgnitionSR22::IGN_LK),
                                        std::make_tuple(VehicleLineIdSR22::VL_D2,
                                                        ETransmissionEquipped::MANUAL,
                                                        EIgnitionSR22::OFF_ACC),
                                        std::make_tuple(VehicleLineIdSR22::VL_D2,
                                                        ETransmissionEquipped::MANUAL,
                                                        EIgnitionSR22::START),
                                        std::make_tuple(VehicleLineIdSR22::VL_D2,
                                                        ETransmissionEquipped::MANUAL,
                                                        EIgnitionSR22::SNA)));
}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
