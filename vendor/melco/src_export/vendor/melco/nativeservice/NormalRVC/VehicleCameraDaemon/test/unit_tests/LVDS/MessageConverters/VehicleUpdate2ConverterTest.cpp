/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "LVDS/Data/VehicleUpdate2/VehicleUpdate2Data.h"
#include "LVDS/MessageConverters/LvdsMsgConverter.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class VehicleUpdate2ConverterTest : public ::testing::Test {
protected:
    LvdsMsgConverter<VehicleUpdate2Data> mConverter;
};

TEST_F(VehicleUpdate2ConverterTest, convert_NeutralSwSts_toVector)
{
    VehicleUpdate2Data inData;
    memset(&inData, 0, sizeof(VehicleUpdate2Data));

    std::vector<uint8_t> outVector;

    // ENeutralStatus::SNA = 3, 3-4 bit = first byte = 00011000
    inData.NeutralSwSts = ENeutralStatus::SNA;

    auto result = mConverter.convert(inData, outVector);

    EXPECT_TRUE(result);
    EXPECT_EQ(outVector.size(), sizeof(VehicleUpdate2Data));
    EXPECT_EQ(outVector[0], 0b00011000);

    for (unsigned i = 0; i < sizeof(VehicleUpdate2Data); i++) {
        if (i == 0) {
            continue;
        }

        EXPECT_EQ(outVector[i], 0);
    }
}

TEST_F(VehicleUpdate2ConverterTest, convert_NeutralSwSts_toData)
{
    auto inVector = std::vector<uint8_t>(sizeof(VehicleUpdate2Data), 0);

    inVector[0] = 0b00011000;

    VehicleUpdate2Data outData;

    auto result = mConverter.convert(inVector, outData);

    EXPECT_TRUE(result);
    EXPECT_EQ(outData.ZoomViewReq, EZoomViewReq::Default);
    EXPECT_EQ(outData.LwsAngle, 0);
    EXPECT_EQ(outData.VCSteeringCfactor, EVCSteeringCfactor::Type1);
    EXPECT_EQ(outData.ShiftLeverPosition, EShiftLeverPosition::NO_SELECTION_ACTIVE_OR_AVAILABLE);
    EXPECT_EQ(outData.ASCMStat, EAirSuspensionStatus::NO_MESS);
    EXPECT_EQ(outData.VehicleSpeedVSOSig, 0);
    EXPECT_EQ(outData.ReverseGearStatus, EReverseGearStatus::NOT_INSERTED);
    EXPECT_EQ(outData.NeutralSwSts, ENeutralStatus::SNA);
}

TEST_F(VehicleUpdate2ConverterTest, convert_ReverseGearStatus_toVector)
{
    VehicleUpdate2Data inData;
    memset(&inData, 0, sizeof(VehicleUpdate2Data));

    std::vector<uint8_t> outVector;

    // EReverseGearStatus::SNA = 3, 22-23 bit = third byte = 11000000
    inData.ReverseGearStatus = EReverseGearStatus::SNA;

    auto result = mConverter.convert(inData, outVector);

    EXPECT_TRUE(result);
    EXPECT_EQ(outVector.size(), sizeof(VehicleUpdate2Data));
    EXPECT_EQ(outVector[2], 0b11000000);

    for (unsigned i = 0; i < sizeof(VehicleUpdate2Data); i++) {
        if (i == 2) {
            continue;
        }

        EXPECT_EQ(outVector[i], 0);
    }
}

TEST_F(VehicleUpdate2ConverterTest, convert_ReverseGearStatus_toData)
{
    auto inVector = std::vector<uint8_t>(sizeof(VehicleUpdate2Data), 0);

    inVector[2] = 0b11000000;

    VehicleUpdate2Data outData;

    auto result = mConverter.convert(inVector, outData);

    EXPECT_TRUE(result);
    EXPECT_EQ(outData.ZoomViewReq, EZoomViewReq::Default);
    EXPECT_EQ(outData.LwsAngle, 0);
    EXPECT_EQ(outData.VCSteeringCfactor, EVCSteeringCfactor::Type1);
    EXPECT_EQ(outData.ShiftLeverPosition, EShiftLeverPosition::NO_SELECTION_ACTIVE_OR_AVAILABLE);
    EXPECT_EQ(outData.ASCMStat, EAirSuspensionStatus::NO_MESS);
    EXPECT_EQ(outData.VehicleSpeedVSOSig, 0);
    EXPECT_EQ(outData.ReverseGearStatus, EReverseGearStatus::SNA);
    EXPECT_EQ(outData.NeutralSwSts, ENeutralStatus::NOT_NEUTRAL);
}

TEST_F(VehicleUpdate2ConverterTest, convert_ZoomViewReq_toVector)
{
    VehicleUpdate2Data inData;
    memset(&inData, 0, sizeof(VehicleUpdate2Data));

    std::vector<uint8_t> outVector;

    // EZoomViewReq::SNA = 3, 24-25 bit = fourth byte = 00000011
    inData.ZoomViewReq = EZoomViewReq::SNA;

    auto result = mConverter.convert(inData, outVector);

    EXPECT_TRUE(result);
    EXPECT_EQ(outVector.size(), sizeof(VehicleUpdate2Data));
    EXPECT_EQ(outVector[3], 0b00000011);

    for (unsigned i = 0; i < sizeof(VehicleUpdate2Data); i++) {
        if (i == 3) {
            continue;
        }

        EXPECT_EQ(outVector[i], 0);
    }
}

TEST_F(VehicleUpdate2ConverterTest, convert_ZoomViewReq_toData)
{
    auto inVector = std::vector<uint8_t>(sizeof(VehicleUpdate2Data), 0);
    inVector[3] = 0b00000011;

    VehicleUpdate2Data outData;

    auto result = mConverter.convert(inVector, outData);

    EXPECT_TRUE(result);
    EXPECT_EQ(outData.ZoomViewReq, EZoomViewReq::SNA);
    EXPECT_EQ(outData.LwsAngle, 0);
    EXPECT_EQ(outData.VCSteeringCfactor, EVCSteeringCfactor::Type1);
    EXPECT_EQ(outData.ShiftLeverPosition, EShiftLeverPosition::NO_SELECTION_ACTIVE_OR_AVAILABLE);
    EXPECT_EQ(outData.ASCMStat, EAirSuspensionStatus::NO_MESS);
    EXPECT_EQ(outData.VehicleSpeedVSOSig, 0);
    EXPECT_EQ(outData.ReverseGearStatus, EReverseGearStatus::NOT_INSERTED);
    EXPECT_EQ(outData.NeutralSwSts, ENeutralStatus::NOT_NEUTRAL);
}

TEST_F(VehicleUpdate2ConverterTest, convert_LwsAngle_toVector)
{
    VehicleUpdate2Data inData;
    memset(&inData, 0, sizeof(VehicleUpdate2Data));

    std::vector<uint8_t> outVector;

    // 255, 56-71 bit = eigth byte = 11111111
    inData.LwsAngle = 255;

    auto result = mConverter.convert(inData, outVector);

    EXPECT_TRUE(result);
    EXPECT_EQ(outVector.size(), sizeof(VehicleUpdate2Data));
    EXPECT_EQ(outVector[7], 0b11111111);

    for (unsigned i = 0; i < sizeof(VehicleUpdate2Data); i++) {
        if (i == 7) {
            continue;
        }

        EXPECT_EQ(outVector[i], 0);
    }
}

TEST_F(VehicleUpdate2ConverterTest, convert_LwsAngle_toData)
{
    auto inVector = std::vector<uint8_t>(sizeof(VehicleUpdate2Data), 0);
    inVector[7] = 0b11111111;

    VehicleUpdate2Data outData;

    auto result = mConverter.convert(inVector, outData);

    EXPECT_TRUE(result);
    EXPECT_EQ(outData.ZoomViewReq, EZoomViewReq::Default);
    EXPECT_EQ(outData.LwsAngle, 255);
    EXPECT_EQ(outData.VCSteeringCfactor, EVCSteeringCfactor::Type1);
    EXPECT_EQ(outData.ShiftLeverPosition, EShiftLeverPosition::NO_SELECTION_ACTIVE_OR_AVAILABLE);
    EXPECT_EQ(outData.ASCMStat, EAirSuspensionStatus::NO_MESS);
    EXPECT_EQ(outData.VehicleSpeedVSOSig, 0);
    EXPECT_EQ(outData.ReverseGearStatus, EReverseGearStatus::NOT_INSERTED);
    EXPECT_EQ(outData.NeutralSwSts, ENeutralStatus::NOT_NEUTRAL);
}

TEST_F(VehicleUpdate2ConverterTest, convert_VCSteeringCfactor_toVector)
{
    VehicleUpdate2Data inData;
    memset(&inData, 0, sizeof(VehicleUpdate2Data));

    std::vector<uint8_t> outVector;

    // EVCSteeringCfactor::Type3 = 2, 72-73 bit = tenth byte = 00000010
    inData.VCSteeringCfactor = EVCSteeringCfactor::Type3;

    auto result = mConverter.convert(inData, outVector);

    EXPECT_TRUE(result);
    EXPECT_EQ(outVector.size(), sizeof(VehicleUpdate2Data));
    EXPECT_EQ(outVector[9], 0b00000010);

    for (unsigned i = 0; i < sizeof(VehicleUpdate2Data); i++) {
        if (i == 9) {
            continue;
        }

        EXPECT_EQ(outVector[i], 0);
    }
}

TEST_F(VehicleUpdate2ConverterTest, convert_VCSteeringCfactor_toData)
{
    auto inVector = std::vector<uint8_t>(sizeof(VehicleUpdate2Data), 0);
    inVector[9] = 0b00000010;

    VehicleUpdate2Data outData;

    auto result = mConverter.convert(inVector, outData);

    EXPECT_TRUE(result);
    EXPECT_EQ(outData.ZoomViewReq, EZoomViewReq::Default);
    EXPECT_EQ(outData.LwsAngle, 0);
    EXPECT_EQ(outData.VCSteeringCfactor, EVCSteeringCfactor::Type3);
    EXPECT_EQ(outData.ShiftLeverPosition, EShiftLeverPosition::NO_SELECTION_ACTIVE_OR_AVAILABLE);
    EXPECT_EQ(outData.ASCMStat, EAirSuspensionStatus::NO_MESS);
    EXPECT_EQ(outData.VehicleSpeedVSOSig, 0);
    EXPECT_EQ(outData.ReverseGearStatus, EReverseGearStatus::NOT_INSERTED);
    EXPECT_EQ(outData.NeutralSwSts, ENeutralStatus::NOT_NEUTRAL);
}

TEST_F(VehicleUpdate2ConverterTest, convert_ShiftLeverPosition_toVector)
{
    VehicleUpdate2Data inData;
    memset(&inData, 0, sizeof(VehicleUpdate2Data));

    std::vector<uint8_t> outVector;

    // EShiftLeverPosition::SNA = 15, 88-91 bit = twelveth byte = 00001111
    inData.ShiftLeverPosition = EShiftLeverPosition::SNA;

    auto result = mConverter.convert(inData, outVector);

    EXPECT_TRUE(result);
    EXPECT_EQ(outVector.size(), sizeof(VehicleUpdate2Data));
    EXPECT_EQ(outVector[11], 0b00001111);

    for (unsigned i = 0; i < sizeof(VehicleUpdate2Data); i++) {
        if (i == 11) {
            continue;
        }

        EXPECT_EQ(outVector[i], 0);
    }
}

TEST_F(VehicleUpdate2ConverterTest, convert_ShiftLeverPosition_toData)
{
    auto inVector = std::vector<uint8_t>(sizeof(VehicleUpdate2Data), 0);
    inVector[11] = 0b00001111;

    VehicleUpdate2Data outData;

    auto result = mConverter.convert(inVector, outData);

    EXPECT_TRUE(result);
    EXPECT_EQ(outData.ZoomViewReq, EZoomViewReq::Default);
    EXPECT_EQ(outData.LwsAngle, 0);
    EXPECT_EQ(outData.VCSteeringCfactor, EVCSteeringCfactor::Type1);
    EXPECT_EQ(outData.ShiftLeverPosition, EShiftLeverPosition::SNA);
    EXPECT_EQ(outData.ASCMStat, EAirSuspensionStatus::NO_MESS);
    EXPECT_EQ(outData.VehicleSpeedVSOSig, 0);
    EXPECT_EQ(outData.ReverseGearStatus, EReverseGearStatus::NOT_INSERTED);
    EXPECT_EQ(outData.NeutralSwSts, ENeutralStatus::NOT_NEUTRAL);
}

TEST_F(VehicleUpdate2ConverterTest, convert_ASCMStat_toVector)
{
    VehicleUpdate2Data inData;
    memset(&inData, 0, sizeof(VehicleUpdate2Data));

    std::vector<uint8_t> outVector;

    // EAirSuspensionStatus::SNA = 15, 92-95 bit = twelveth byte = 11110000
    inData.ASCMStat = EAirSuspensionStatus::SNA;

    auto result = mConverter.convert(inData, outVector);

    EXPECT_TRUE(result);
    EXPECT_EQ(outVector.size(), sizeof(VehicleUpdate2Data));
    EXPECT_EQ(outVector[11], 0b11110000);

    for (unsigned i = 0; i < sizeof(VehicleUpdate2Data); i++) {
        if (i == 11) {
            continue;
        }

        EXPECT_EQ(outVector[i], 0);
    }
}

TEST_F(VehicleUpdate2ConverterTest, convert_ASCMStat_toData)
{
    auto inVector = std::vector<uint8_t>(sizeof(VehicleUpdate2Data), 0);
    inVector[11] = 0b11110000;

    VehicleUpdate2Data outData;

    auto result = mConverter.convert(inVector, outData);

    EXPECT_TRUE(result);
    EXPECT_EQ(outData.ZoomViewReq, EZoomViewReq::Default);
    EXPECT_EQ(outData.LwsAngle, 0);
    EXPECT_EQ(outData.VCSteeringCfactor, EVCSteeringCfactor::Type1);
    EXPECT_EQ(outData.ShiftLeverPosition, EShiftLeverPosition::NO_SELECTION_ACTIVE_OR_AVAILABLE);
    EXPECT_EQ(outData.ASCMStat, EAirSuspensionStatus::SNA);
    EXPECT_EQ(outData.VehicleSpeedVSOSig, 0);
    EXPECT_EQ(outData.ReverseGearStatus, EReverseGearStatus::NOT_INSERTED);
    EXPECT_EQ(outData.NeutralSwSts, ENeutralStatus::NOT_NEUTRAL);
}

TEST_F(VehicleUpdate2ConverterTest, convert_VehicleSpeedVSOSig_toVector)
{
    VehicleUpdate2Data inData;
    memset(&inData, 0, sizeof(VehicleUpdate2Data));

    std::vector<uint8_t> outVector;

    // 255, 99-111 bit = thirteenth byte = 11111000, fourteenth = 00000111
    inData.VehicleSpeedVSOSig = 255;

    auto result = mConverter.convert(inData, outVector);

    EXPECT_TRUE(result);
    EXPECT_EQ(outVector.size(), sizeof(VehicleUpdate2Data));
    EXPECT_EQ(outVector[12], 0b11111000);
    EXPECT_EQ(outVector[13], 0b00000111);

    for (unsigned i = 0; i < sizeof(VehicleUpdate2Data); i++) {
        if (i == 12 || i == 13) {
            continue;
        }

        EXPECT_EQ(outVector[i], 0);
    }
}

TEST_F(VehicleUpdate2ConverterTest, convert_VehicleSpeedVSOSig_toData)
{
    auto inVector = std::vector<uint8_t>(sizeof(VehicleUpdate2Data), 0);
    inVector[12] = 0b11111000;
    inVector[13] = 0b00000111;

    VehicleUpdate2Data outData;

    auto result = mConverter.convert(inVector, outData);

    EXPECT_TRUE(result);
    EXPECT_EQ(outData.ZoomViewReq, EZoomViewReq::Default);
    EXPECT_EQ(outData.LwsAngle, 0);
    EXPECT_EQ(outData.VCSteeringCfactor, EVCSteeringCfactor::Type1);
    EXPECT_EQ(outData.ShiftLeverPosition, EShiftLeverPosition::NO_SELECTION_ACTIVE_OR_AVAILABLE);
    EXPECT_EQ(outData.ASCMStat, EAirSuspensionStatus::NO_MESS);
    EXPECT_EQ(outData.VehicleSpeedVSOSig, 255);
    EXPECT_EQ(outData.ReverseGearStatus, EReverseGearStatus::NOT_INSERTED);
    EXPECT_EQ(outData.NeutralSwSts, ENeutralStatus::NOT_NEUTRAL);
}

TEST_F(VehicleUpdate2ConverterTest, convert_EReverseStatus_toVector)
{
    VehicleUpdate2Data inData;
    memset(&inData, 0, sizeof(VehicleUpdate2Data));

    std::vector<uint8_t> outVector;

    inData.ReverseStatus = EReverseStatus::ACTIVE;

    auto result = mConverter.convert(inData, outVector);

    EXPECT_TRUE(result);
    EXPECT_EQ(outVector.size(), sizeof(VehicleUpdate2Data));
    EXPECT_EQ(outVector[14], 0b1000);

    for (unsigned i = 0; i < sizeof(VehicleUpdate2Data); i++) {
        if (i == 14) {
            continue;
        }

        EXPECT_EQ(outVector[i], 0);
    }
}

TEST_F(VehicleUpdate2ConverterTest, convert_EReverseStatus_toData)
{
    auto inVector = std::vector<uint8_t>(sizeof(VehicleUpdate2Data), 0);
    inVector[14] = 0b1000;

    VehicleUpdate2Data outData;

    auto result = mConverter.convert(inVector, outData);

    EXPECT_TRUE(result);
    EXPECT_EQ(outData.ZoomViewReq, EZoomViewReq::Default);
    EXPECT_EQ(outData.LwsAngle, 0);
    EXPECT_EQ(outData.VCSteeringCfactor, EVCSteeringCfactor::Type1);
    EXPECT_EQ(outData.ShiftLeverPosition, EShiftLeverPosition::NO_SELECTION_ACTIVE_OR_AVAILABLE);
    EXPECT_EQ(outData.ASCMStat, EAirSuspensionStatus::NO_MESS);
    EXPECT_EQ(outData.VehicleSpeedVSOSig, 0);
    EXPECT_EQ(outData.ReverseGearStatus, EReverseGearStatus::NOT_INSERTED);
    EXPECT_EQ(outData.NeutralSwSts, ENeutralStatus::NOT_NEUTRAL);
    EXPECT_EQ(outData.ReverseStatus, EReverseStatus::ACTIVE);
}

TEST_F(VehicleUpdate2ConverterTest, empty_vector)
{
    std::vector<uint8_t> inVector;
    VehicleUpdate2Data outData;

    auto result = mConverter.convert(inVector, outData);

    EXPECT_FALSE(result);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
