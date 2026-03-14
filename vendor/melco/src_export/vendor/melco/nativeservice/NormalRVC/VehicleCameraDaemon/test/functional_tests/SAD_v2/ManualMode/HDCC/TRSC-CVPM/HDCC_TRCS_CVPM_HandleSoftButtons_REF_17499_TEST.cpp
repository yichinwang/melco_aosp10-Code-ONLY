/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <cstdint>

#include <gtest/gtest.h>

#include "HDCC_TRCS_CVPM_HandleSoftButtons_REF_17499.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

struct HandleButtonParams {
    VehicleLineIdSR22 carLine;
    ETransmissionEquipped transmission;
    ECameraDisplaySts cameraView;
    uint8_t vcpuResponse;
};

class HDCC_TRCS_CVPM_HandleSoftButtons_REF_17499_TEST
    : public ::testing::TestWithParam<HandleButtonParams> {
public:
    HDCC_TRCS_CVPM_HandleSoftButtons_REF_17499 mSequence;
};

INSTANTIATE_TEST_CASE_P(
    SoftButtonParam,
    HDCC_TRCS_CVPM_HandleSoftButtons_REF_17499_TEST,
    testing::Values(HandleButtonParams{VehicleLineIdSR22::VL_DJ, ETransmissionEquipped::AUTOMATIC,
                                       ECameraDisplaySts::VIEW_1, 1},
                    HandleButtonParams{VehicleLineIdSR22::VL_DJ, ETransmissionEquipped::AUTOMATIC,
                                       ECameraDisplaySts::VIEW_1, 2},
                    HandleButtonParams{VehicleLineIdSR22::VL_DJ, ETransmissionEquipped::AUTOMATIC,
                                       ECameraDisplaySts::VIEW_1, 3},
                    HandleButtonParams{VehicleLineIdSR22::VL_DJ, ETransmissionEquipped::AUTOMATIC,
                                       ECameraDisplaySts::VIEW_1, 4},
                    HandleButtonParams{VehicleLineIdSR22::VL_DJ, ETransmissionEquipped::MANUAL,
                                       ECameraDisplaySts::VIEW_1, 1},
                    HandleButtonParams{VehicleLineIdSR22::VL_DJ, ETransmissionEquipped::MANUAL,
                                       ECameraDisplaySts::VIEW_1, 2},
                    HandleButtonParams{VehicleLineIdSR22::VL_DJ, ETransmissionEquipped::MANUAL,
                                       ECameraDisplaySts::VIEW_1, 3},
                    HandleButtonParams{VehicleLineIdSR22::VL_DJ, ETransmissionEquipped::MANUAL,
                                       ECameraDisplaySts::VIEW_1, 4},
                    HandleButtonParams{VehicleLineIdSR22::VL_D2, ETransmissionEquipped::AUTOMATIC,
                                       ECameraDisplaySts::VIEW_1, 1},
                    HandleButtonParams{VehicleLineIdSR22::VL_D2, ETransmissionEquipped::AUTOMATIC,
                                       ECameraDisplaySts::VIEW_1, 2},
                    HandleButtonParams{VehicleLineIdSR22::VL_D2, ETransmissionEquipped::AUTOMATIC,
                                       ECameraDisplaySts::VIEW_1, 3},
                    HandleButtonParams{VehicleLineIdSR22::VL_D2, ETransmissionEquipped::AUTOMATIC,
                                       ECameraDisplaySts::VIEW_1, 4},
                    HandleButtonParams{VehicleLineIdSR22::VL_D2, ETransmissionEquipped::MANUAL,
                                       ECameraDisplaySts::VIEW_1, 1},
                    HandleButtonParams{VehicleLineIdSR22::VL_D2, ETransmissionEquipped::MANUAL,
                                       ECameraDisplaySts::VIEW_1, 2},
                    HandleButtonParams{VehicleLineIdSR22::VL_D2, ETransmissionEquipped::MANUAL,
                                       ECameraDisplaySts::VIEW_1, 3},
                    HandleButtonParams{VehicleLineIdSR22::VL_D2, ETransmissionEquipped::MANUAL,
                                       ECameraDisplaySts::VIEW_1, 4},
                    HandleButtonParams{VehicleLineIdSR22::VL_DJ, ETransmissionEquipped::AUTOMATIC,
                                       ECameraDisplaySts::VIEW_5, 7},
                    HandleButtonParams{VehicleLineIdSR22::VL_DJ, ETransmissionEquipped::AUTOMATIC,
                                       ECameraDisplaySts::VIEW_6, 7},
                    HandleButtonParams{VehicleLineIdSR22::VL_DJ, ETransmissionEquipped::AUTOMATIC,
                                       ECameraDisplaySts::VIEW_7, 7},
                    HandleButtonParams{VehicleLineIdSR22::VL_DJ, ETransmissionEquipped::MANUAL,
                                       ECameraDisplaySts::VIEW_5, 7},
                    HandleButtonParams{VehicleLineIdSR22::VL_DJ, ETransmissionEquipped::MANUAL,
                                       ECameraDisplaySts::VIEW_6, 7},
                    HandleButtonParams{VehicleLineIdSR22::VL_DJ, ETransmissionEquipped::MANUAL,
                                       ECameraDisplaySts::VIEW_7, 7},
                    HandleButtonParams{VehicleLineIdSR22::VL_D2, ETransmissionEquipped::AUTOMATIC,
                                       ECameraDisplaySts::VIEW_5, 7},
                    HandleButtonParams{VehicleLineIdSR22::VL_D2, ETransmissionEquipped::AUTOMATIC,
                                       ECameraDisplaySts::VIEW_6, 7},
                    HandleButtonParams{VehicleLineIdSR22::VL_D2, ETransmissionEquipped::AUTOMATIC,
                                       ECameraDisplaySts::VIEW_7, 7},
                    HandleButtonParams{VehicleLineIdSR22::VL_D2, ETransmissionEquipped::MANUAL,
                                       ECameraDisplaySts::VIEW_5, 7},
                    HandleButtonParams{VehicleLineIdSR22::VL_D2, ETransmissionEquipped::MANUAL,
                                       ECameraDisplaySts::VIEW_6, 7},
                    HandleButtonParams{VehicleLineIdSR22::VL_D2, ETransmissionEquipped::MANUAL,
                                       ECameraDisplaySts::VIEW_7, 7}));

TEST_P(HDCC_TRCS_CVPM_HandleSoftButtons_REF_17499_TEST, handleSoftButtonWithResponse)
{
    mSequence.setUpCarline(GetParam().carLine);
    mSequence.setUpTransmission(GetParam().transmission);
    mSequence.setUpTargetView(GetParam().cameraView);
    mSequence.setUpVCpuResponse(GetParam().vcpuResponse);
    mSequence.sendResponse(true);

    mSequence.setUpSequence();
}

TEST_P(HDCC_TRCS_CVPM_HandleSoftButtons_REF_17499_TEST, handleSoftButtonWithoutResponse)
{
    mSequence.setUpCarline(GetParam().carLine);
    mSequence.setUpTransmission(GetParam().transmission);
    mSequence.setUpTargetView(GetParam().cameraView);
    mSequence.setUpVCpuResponse(GetParam().vcpuResponse);
    mSequence.sendResponse(false);

    mSequence.setUpSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com