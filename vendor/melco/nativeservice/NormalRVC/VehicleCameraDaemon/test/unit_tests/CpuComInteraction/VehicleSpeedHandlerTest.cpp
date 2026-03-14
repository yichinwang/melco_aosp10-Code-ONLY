/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComInteraction/VehicleSpeed/VehicleSpeedHandler.h"
#include "AutomaticMode/MockIVcpuSpeedEventListener.h"
#include "Base/CameraDaemonConstants.h"
#include "CpuComInteraction/CpuComInteractionConstants.h"

#include <gtest/gtest.h>

#include <array>
#include <vector>

using ::testing::_;

using std::array;
using std::vector;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class VehicleSpeedHandlerTest : public ::testing::Test {
protected:
    VehicleSpeedHandler mVehicleSpeedHandler;
    MockIVcpuSpeedEventListener mVcpuSpeedEventListener;

public:
    VehicleSpeedHandlerTest() { mVehicleSpeedHandler.addListener(mVcpuSpeedEventListener); }
};

TEST_F(VehicleSpeedHandlerTest, get_command_test)
{
    EXPECT_EQ(mVehicleSpeedHandler.getCommand(), VEHICLE_SPEED_NOTIFICATION);
}

TEST_F(VehicleSpeedHandlerTest, get_request_test)
{
    EXPECT_EQ(mVehicleSpeedHandler.getRequestCommand(), NA_REQUEST);
}

TEST_F(VehicleSpeedHandlerTest, empty_payload)
{
    EXPECT_CALL(mVcpuSpeedEventListener, onSpeed(_)).Times(0);

    mVehicleSpeedHandler.process({});  // empty payload
}

TEST_F(VehicleSpeedHandlerTest, small_payload)
{
    std::vector<uint8_t> payload{0, 0, 0};
    EXPECT_CALL(mVcpuSpeedEventListener, onSpeed(_)).Times(0);

    mVehicleSpeedHandler.process(payload);
}

TEST_F(VehicleSpeedHandlerTest, unknown_speed_km_h_test)
{
    SpeedData speedData{VEHICLE_SPEED_UNKNOWN, VEHICLE_SPEED_VSO_SNA_VALUE};
    const vector<uint8_t> UNKNOWN_SPEED_KM_H_PAYLOAD{0x14, 0x01, 0x00,
                                                     0x00, 0x1F, 0xFF};  // 5121, 8191

    EXPECT_CALL(mVcpuSpeedEventListener, onSpeed(speedData)).Times(1);

    mVehicleSpeedHandler.process(UNKNOWN_SPEED_KM_H_PAYLOAD);
}

TEST_F(VehicleSpeedHandlerTest, zero_speed_km_h_test)
{
    const vector<uint8_t> ZERO_SPEED_KM_H_PAYLOAD{0x00, 0x00, 0x00,
                                                  0x00, 0x1F, 0xFF};  // 0(0km/h), 8191
    SpeedData speedData{VEHICLE_SPEED_UNKNOWN, VEHICLE_SPEED_VSO_SNA_VALUE};

    EXPECT_CALL(mVcpuSpeedEventListener, onSpeed(speedData)).Times(1);

    mVehicleSpeedHandler.process(ZERO_SPEED_KM_H_PAYLOAD);
}

TEST_F(VehicleSpeedHandlerTest, not_zero_speed_km_h_test)
{
    const vector<uint8_t> NOT_ZERO_SPEED_KM_H_PAYLOAD{0x01, 0x01, 0x00,
                                                      0x00, 0x1F, 0xFF};  // 257(25.7km/h), 8191
    SpeedData speedData{VEHICLE_SPEED_UNKNOWN, VEHICLE_SPEED_VSO_SNA_VALUE};

    EXPECT_CALL(mVcpuSpeedEventListener, onSpeed(speedData)).Times(1);

    mVehicleSpeedHandler.process(NOT_ZERO_SPEED_KM_H_PAYLOAD);
}

TEST_F(VehicleSpeedHandlerTest, unknown_speed_miles_h_test)
{
    const int16_t VEHICLE_SPEED_UNKNOWN_IN_MILES = VEHICLE_SPEED_UNKNOWN * 1000 / 1609 + 1;
    const vector<uint8_t> UNKNOWN_SPEED_MILES_H_PAYLOAD{(VEHICLE_SPEED_UNKNOWN_IN_MILES >> 8),
                                                        (VEHICLE_SPEED_UNKNOWN_IN_MILES & 0xff),
                                                        0x01,
                                                        0x00,
                                                        0x1F,
                                                        0xFF};  // 3183, 8191
    SpeedData speedData{VEHICLE_SPEED_UNKNOWN, VEHICLE_SPEED_VSO_SNA_VALUE};

    EXPECT_CALL(mVcpuSpeedEventListener, onSpeed(speedData)).Times(1);

    mVehicleSpeedHandler.process(UNKNOWN_SPEED_MILES_H_PAYLOAD);
}

TEST_F(VehicleSpeedHandlerTest, zero_speed_miles_h_test)
{
    const vector<uint8_t> ZERO_SPEED_MILES_H_PAYLOAD{0x00, 0x00, 0x01,
                                                     0x00, 0x1F, 0xFF};  // 0(m/h), 8191
    SpeedData speedData{VEHICLE_SPEED_UNKNOWN, VEHICLE_SPEED_VSO_SNA_VALUE};
    EXPECT_CALL(mVcpuSpeedEventListener, onSpeed(speedData)).Times(1);

    mVehicleSpeedHandler.process({0x00, 0x00, 0x01, 0x00, 0x1F, 0xFF});
}

TEST_F(VehicleSpeedHandlerTest, not_zero_speed_miles_h_test)
{
    SpeedData speedData{VEHICLE_SPEED_UNKNOWN, VEHICLE_SPEED_VSO_SNA_VALUE};
    const vector<uint8_t> NOT_ZERO_SPEED_MILES_H_PAYLOAD{0x01, 0x01, 0x01,
                                                         0x00, 0x1F, 0xFF};  // 25.7(m/h), 8191

    EXPECT_CALL(mVcpuSpeedEventListener, onSpeed(speedData)).Times(1);

    mVehicleSpeedHandler.process(NOT_ZERO_SPEED_MILES_H_PAYLOAD);
}

TEST_F(VehicleSpeedHandlerTest, sna_speed_vso_sig)
{
    const std::vector<uint8_t> VEHICLE_SPEED_VSO_SNA_VALUE_PAYLOAD{0x14, 0x01, 0x00,
                                                                   0x00, 0x1F, 0xFF};  // 5121, 8191
    SpeedData speedData{VEHICLE_SPEED_UNKNOWN, VEHICLE_SPEED_VSO_SNA_VALUE};

    EXPECT_CALL(mVcpuSpeedEventListener, onSpeed(speedData)).Times(1);

    mVehicleSpeedHandler.process(VEHICLE_SPEED_VSO_SNA_VALUE_PAYLOAD);
}

TEST_F(VehicleSpeedHandlerTest, zero_speed_vso_sig)
{
    const int16_t ZERO_SPEED_VSO_SIG = 0;
    const std::vector<uint8_t> ZERO_SPEED_VSO_SIG_PAYLOAD{0x14, 0x01, 0x00,
                                                          0x00, 0x00, 0x00};  // 5191, 0
    SpeedData speedData{VEHICLE_SPEED_UNKNOWN, ZERO_SPEED_VSO_SIG};

    EXPECT_CALL(mVcpuSpeedEventListener, onSpeed(speedData)).Times(1);

    mVehicleSpeedHandler.process(ZERO_SPEED_VSO_SIG_PAYLOAD);
}

TEST_F(VehicleSpeedHandlerTest, not_zero_speed_vso_sig)
{
    const int16_t NOT_ZERO_SPEED_VSO_SIG = 257;
    const std::vector<uint8_t> NOT_ZERO_SPEED_VSO_SIG_PAYLOAD{0x14, 0x01, 0x00,
                                                              0x00, 0x01, 0x01};  // 5191, 257
    SpeedData speedData{VEHICLE_SPEED_UNKNOWN, NOT_ZERO_SPEED_VSO_SIG};

    EXPECT_CALL(mVcpuSpeedEventListener, onSpeed(speedData)).Times(1);

    mVehicleSpeedHandler.process(NOT_ZERO_SPEED_VSO_SIG_PAYLOAD);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
