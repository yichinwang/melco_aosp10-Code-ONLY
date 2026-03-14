/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "LVDS/MessageConverters/LvdsMsgConverter.h"
#include "LVDS/Data/VehicleUpdate1/VehicleUpdate1Data.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class VehicleUpdate1ConverterTest : public ::testing::Test {
protected:
    LvdsMsgConverter<VehicleUpdate1Data> mConverter;
};

TEST_F(VehicleUpdate1ConverterTest, convert_VehLineRVCM_toVector)
{
    VehicleUpdate1Data inData;
    memset(&inData, 0, sizeof(VehicleUpdate1Data));

    std::vector<uint8_t> outVector;

    // EVehLineRVCM::SNA = 255, 0-7 bit = first byte = 11111111
    inData.VCVehLineRVCM = EVehLineRVCM::SNA;

    auto result = mConverter.convert(inData, outVector);

    EXPECT_TRUE(result);
    EXPECT_EQ(outVector.size(), sizeof(VehicleUpdate1Data));
    EXPECT_EQ(outVector[0], 0b11111111);

    for (unsigned i = 1 /* Skip first byte */; i < sizeof(VehicleUpdate1Data); i++) {
        EXPECT_EQ(outVector[i], 0);
    }
}

TEST_F(VehicleUpdate1ConverterTest, convert_VehLineRVCM_toData)
{
    auto inVector = std::vector<uint8_t>(sizeof(VehicleUpdate1Data), 0);
    inVector[0] = 0b11111111;

    VehicleUpdate1Data outData;

    auto result = mConverter.convert(inVector, outData);

    EXPECT_TRUE(result);
    EXPECT_EQ(outData.VCVehLineRVCM, EVehLineRVCM::SNA);
    EXPECT_EQ(outData.VCTransEquipped, ETransmissionEquipped::AUTOMATIC);
    EXPECT_EQ(outData.NetCfgASCM, ENetCfgASCM::NotPresent);
    EXPECT_EQ(outData.VCWhlBaseLength, EWhlBaseLength::NotUsed);
    EXPECT_EQ(outData.TgwCameraDispStat, ETgwCameraDispStat::DISP_NON_CAMERA);
    EXPECT_EQ(outData.WallAlertInnerRight, EWallAlert::NoObjectDetected);
    EXPECT_EQ(outData.WallAlertInnerLeft, EWallAlert::NoObjectDetected);
    EXPECT_EQ(outData.WallAlertOuterRight, EWallAlert::NoObjectDetected);
    EXPECT_EQ(outData.WallAlertOuterLeft, EWallAlert::NoObjectDetected);
    EXPECT_EQ(outData.VirtualWallPrsnt, EVirtualWallPrsnt::NotPresent);
}

TEST_F(VehicleUpdate1ConverterTest, convert_VCTransEquipped_toVector)
{
    VehicleUpdate1Data inData;
    memset(&inData, 0, sizeof(VehicleUpdate1Data));

    std::vector<uint8_t> outVector;

    // ETransEquipped::Manual = 1, 8 bit = second byte = 00000001
    inData.VCTransEquipped = ETransmissionEquipped::MANUAL;

    auto result = mConverter.convert(inData, outVector);

    EXPECT_TRUE(result);
    EXPECT_EQ(outVector.size(), sizeof(VehicleUpdate1Data));
    EXPECT_EQ(outVector[1], 0b00000001);

    for (unsigned i = 0; i < sizeof(VehicleUpdate1Data); i++) {
        if (i == 1) {
            continue;
        }

        EXPECT_EQ(outVector[i], 0);
    }
}

TEST_F(VehicleUpdate1ConverterTest, convert_VCTransEquipped_toData)
{
    auto inVector = std::vector<uint8_t>(sizeof(VehicleUpdate1Data), 0);
    inVector[0] = 0b11111111;
    inVector[1] = 0b00000001;

    VehicleUpdate1Data outData;

    auto result = mConverter.convert(inVector, outData);

    EXPECT_TRUE(result);
    EXPECT_EQ(outData.VCVehLineRVCM, EVehLineRVCM::SNA);
    EXPECT_EQ(outData.VCTransEquipped, ETransmissionEquipped::MANUAL);
    EXPECT_EQ(outData.NetCfgASCM, ENetCfgASCM::NotPresent);
    EXPECT_EQ(outData.VCWhlBaseLength, EWhlBaseLength::NotUsed);
    EXPECT_EQ(outData.TgwCameraDispStat, ETgwCameraDispStat::DISP_NON_CAMERA);
    EXPECT_EQ(outData.WallAlertInnerRight, EWallAlert::NoObjectDetected);
    EXPECT_EQ(outData.WallAlertInnerLeft, EWallAlert::NoObjectDetected);
    EXPECT_EQ(outData.WallAlertOuterRight, EWallAlert::NoObjectDetected);
    EXPECT_EQ(outData.WallAlertOuterLeft, EWallAlert::NoObjectDetected);
    EXPECT_EQ(outData.VirtualWallPrsnt, EVirtualWallPrsnt::NotPresent);
}

TEST_F(VehicleUpdate1ConverterTest, convert_NetCfgASCM_toVector)
{
    VehicleUpdate1Data inData;
    memset(&inData, 0, sizeof(VehicleUpdate1Data));

    std::vector<uint8_t> outVector;

    // ENetCfgASCM::Present = 1, 13 bit = first byte = 00100000
    inData.NetCfgASCM = ENetCfgASCM::Present;

    auto result = mConverter.convert(inData, outVector);

    EXPECT_TRUE(result);
    EXPECT_EQ(outVector.size(), sizeof(VehicleUpdate1Data));
    EXPECT_EQ(outVector[1], 0b00100000);

    for (unsigned i = 0; i < sizeof(VehicleUpdate1Data); i++) {
        if (i == 1) {
            continue;
        }

        EXPECT_EQ(outVector[i], 0);
    }
}

TEST_F(VehicleUpdate1ConverterTest, convert_NetCfgASCM_toData)
{
    auto inVector = std::vector<uint8_t>(sizeof(VehicleUpdate1Data), 0);
    inVector[0] = 0b11111111;
    inVector[1] = 0b00100000;

    VehicleUpdate1Data outData;

    auto result = mConverter.convert(inVector, outData);

    EXPECT_TRUE(result);
    EXPECT_EQ(outData.VCVehLineRVCM, EVehLineRVCM::SNA);
    EXPECT_EQ(outData.VCTransEquipped, ETransmissionEquipped::AUTOMATIC);
    EXPECT_EQ(outData.NetCfgASCM, ENetCfgASCM::Present);
    EXPECT_EQ(outData.VCWhlBaseLength, EWhlBaseLength::NotUsed);
    EXPECT_EQ(outData.TgwCameraDispStat, ETgwCameraDispStat::DISP_NON_CAMERA);
    EXPECT_EQ(outData.WallAlertInnerRight, EWallAlert::NoObjectDetected);
    EXPECT_EQ(outData.WallAlertInnerLeft, EWallAlert::NoObjectDetected);
    EXPECT_EQ(outData.WallAlertOuterRight, EWallAlert::NoObjectDetected);
    EXPECT_EQ(outData.WallAlertOuterLeft, EWallAlert::NoObjectDetected);
    EXPECT_EQ(outData.VirtualWallPrsnt, EVirtualWallPrsnt::NotPresent);
}

TEST_F(VehicleUpdate1ConverterTest, convert_WhlBaseLength_toVector)
{
    VehicleUpdate1Data inData;
    memset(&inData, 0, sizeof(VehicleUpdate1Data));

    std::vector<uint8_t> outVector;

    // EWhlBaseLength::Length2 = 2, 32-35 bit = fifth byte = 0b00000010
    inData.VCWhlBaseLength = EWhlBaseLength::Length2;

    auto result = mConverter.convert(inData, outVector);

    EXPECT_TRUE(result);
    EXPECT_EQ(outVector.size(), sizeof(VehicleUpdate1Data));
    EXPECT_EQ(outVector[4], 0b00000010);

    for (unsigned i = 0; i < sizeof(VehicleUpdate1Data); i++) {
        if (i == 4) {
            continue;
        }

        EXPECT_EQ(outVector[i], 0);
    }
}

TEST_F(VehicleUpdate1ConverterTest, convert_WhlBaseLength_toData)
{
    auto inVector = std::vector<uint8_t>(sizeof(VehicleUpdate1Data), 0);
    inVector[0] = 0b11111111;
    inVector[4] = 0b00000010;

    VehicleUpdate1Data outData;

    auto result = mConverter.convert(inVector, outData);

    EXPECT_TRUE(result);
    EXPECT_EQ(outData.VCVehLineRVCM, EVehLineRVCM::SNA);
    EXPECT_EQ(outData.VCTransEquipped, ETransmissionEquipped::AUTOMATIC);
    EXPECT_EQ(outData.NetCfgASCM, ENetCfgASCM::NotPresent);
    EXPECT_EQ(outData.VCWhlBaseLength, EWhlBaseLength::Length2);
    EXPECT_EQ(outData.TgwCameraDispStat, ETgwCameraDispStat::DISP_NON_CAMERA);
    EXPECT_EQ(outData.WallAlertInnerRight, EWallAlert::NoObjectDetected);
    EXPECT_EQ(outData.WallAlertInnerLeft, EWallAlert::NoObjectDetected);
    EXPECT_EQ(outData.WallAlertOuterRight, EWallAlert::NoObjectDetected);
    EXPECT_EQ(outData.WallAlertOuterLeft, EWallAlert::NoObjectDetected);
    EXPECT_EQ(outData.VirtualWallPrsnt, EVirtualWallPrsnt::NotPresent);
}

TEST_F(VehicleUpdate1ConverterTest, convert_ETgwCameraDispStat_toVector)
{
    VehicleUpdate1Data inData;
    memset(&inData, 0, sizeof(VehicleUpdate1Data));

    std::vector<uint8_t> outVector;

    // ETgwCameraDispStat::DISP_DIGITAL_RVC_CAMERA = 1, 40-43 bit = sisth byte = 00000001
    inData.TgwCameraDispStat = ETgwCameraDispStat::DISP_DIGITAL_RVC_CAMERA;

    auto result = mConverter.convert(inData, outVector);

    EXPECT_TRUE(result);
    EXPECT_EQ(outVector.size(), sizeof(VehicleUpdate1Data));
    EXPECT_EQ(outVector[5], 0b00000001);

    for (unsigned i = 0; i < sizeof(VehicleUpdate1Data); i++) {
        if (i == 5) {
            continue;
        }

        EXPECT_EQ(outVector[i], 0);
    }
}

TEST_F(VehicleUpdate1ConverterTest, convert_ETgwCameraDispStat_toData)
{
    auto inVector = std::vector<uint8_t>(sizeof(VehicleUpdate1Data), 0);
    inVector[0] = 0b11111111;
    inVector[5] = 0b00000001;

    VehicleUpdate1Data outData;

    auto result = mConverter.convert(inVector, outData);

    EXPECT_TRUE(result);
    EXPECT_EQ(outData.VCVehLineRVCM, EVehLineRVCM::SNA);
    EXPECT_EQ(outData.VCTransEquipped, ETransmissionEquipped::AUTOMATIC);
    EXPECT_EQ(outData.NetCfgASCM, ENetCfgASCM::NotPresent);
    EXPECT_EQ(outData.VCWhlBaseLength, EWhlBaseLength::NotUsed);
    EXPECT_EQ(outData.TgwCameraDispStat, ETgwCameraDispStat::DISP_DIGITAL_RVC_CAMERA);
    EXPECT_EQ(outData.WallAlertInnerRight, EWallAlert::NoObjectDetected);
    EXPECT_EQ(outData.WallAlertInnerLeft, EWallAlert::NoObjectDetected);
    EXPECT_EQ(outData.WallAlertOuterRight, EWallAlert::NoObjectDetected);
    EXPECT_EQ(outData.WallAlertOuterLeft, EWallAlert::NoObjectDetected);
    EXPECT_EQ(outData.VirtualWallPrsnt, EVirtualWallPrsnt::NotPresent);
}

TEST_F(VehicleUpdate1ConverterTest, convert_WallAlertInnerRight_toVector)
{
    VehicleUpdate1Data inData;
    memset(&inData, 0, sizeof(VehicleUpdate1Data));

    std::vector<uint8_t> outVector;

    // EWallAlert::SNA = 7, 44-46 bit = sixth byte = 01110000
    inData.WallAlertInnerRight = EWallAlert::SNA;

    auto result = mConverter.convert(inData, outVector);

    EXPECT_TRUE(result);
    EXPECT_EQ(outVector.size(), sizeof(VehicleUpdate1Data));
    EXPECT_EQ(outVector[5], 0b01110000);

    for (unsigned i = 0; i < sizeof(VehicleUpdate1Data); i++) {
        if (i == 5) {
            continue;
        }

        EXPECT_EQ(outVector[i], 0);
    }
}

TEST_F(VehicleUpdate1ConverterTest, convert_WallAlertInnerRight_toData)
{
    auto inVector = std::vector<uint8_t>(sizeof(VehicleUpdate1Data), 0);
    inVector[0] = 0b11111111;
    inVector[5] = 0b01110000;

    VehicleUpdate1Data outData;

    auto result = mConverter.convert(inVector, outData);

    EXPECT_TRUE(result);
    EXPECT_EQ(outData.VCVehLineRVCM, EVehLineRVCM::SNA);
    EXPECT_EQ(outData.VCTransEquipped, ETransmissionEquipped::AUTOMATIC);
    EXPECT_EQ(outData.NetCfgASCM, ENetCfgASCM::NotPresent);
    EXPECT_EQ(outData.VCWhlBaseLength, EWhlBaseLength::NotUsed);
    EXPECT_EQ(outData.TgwCameraDispStat, ETgwCameraDispStat::DISP_NON_CAMERA);
    EXPECT_EQ(outData.WallAlertInnerRight, EWallAlert::SNA);
    EXPECT_EQ(outData.WallAlertInnerLeft, EWallAlert::NoObjectDetected);
    EXPECT_EQ(outData.WallAlertOuterRight, EWallAlert::NoObjectDetected);
    EXPECT_EQ(outData.WallAlertOuterLeft, EWallAlert::NoObjectDetected);
    EXPECT_EQ(outData.VirtualWallPrsnt, EVirtualWallPrsnt::NotPresent);
}

TEST_F(VehicleUpdate1ConverterTest, convert_WallAlertInnerLeft_toVector)
{
    VehicleUpdate1Data inData;
    memset(&inData, 0, sizeof(VehicleUpdate1Data));

    std::vector<uint8_t> outVector;

    // EWallAlert::SNA = 7, 47-49 bit = sixth byte = 10000000, seventh bit = 00000011
    inData.WallAlertInnerLeft = EWallAlert::SNA;

    auto result = mConverter.convert(inData, outVector);

    EXPECT_TRUE(result);
    EXPECT_EQ(outVector.size(), sizeof(VehicleUpdate1Data));
    EXPECT_EQ(outVector[5], 0b10000000);
    EXPECT_EQ(outVector[6], 0b00000011);

    for (unsigned i = 0; i < sizeof(VehicleUpdate1Data); i++) {
        if (i == 5 || i == 6) {
            continue;
        }

        EXPECT_EQ(outVector[i], 0);
    }
}

TEST_F(VehicleUpdate1ConverterTest, convert_WallAlertInnerLeft_toData)
{
    auto inVector = std::vector<uint8_t>(sizeof(VehicleUpdate1Data), 0);
    inVector[0] = 0b11111111;
    inVector[5] = 0b10000000;
    inVector[6] = 0b00000011;

    VehicleUpdate1Data outData;

    auto result = mConverter.convert(inVector, outData);

    EXPECT_TRUE(result);
    EXPECT_EQ(outData.VCVehLineRVCM, EVehLineRVCM::SNA);
    EXPECT_EQ(outData.VCTransEquipped, ETransmissionEquipped::AUTOMATIC);
    EXPECT_EQ(outData.NetCfgASCM, ENetCfgASCM::NotPresent);
    EXPECT_EQ(outData.VCWhlBaseLength, EWhlBaseLength::NotUsed);
    EXPECT_EQ(outData.TgwCameraDispStat, ETgwCameraDispStat::DISP_NON_CAMERA);
    EXPECT_EQ(outData.WallAlertInnerRight, EWallAlert::NoObjectDetected);
    EXPECT_EQ(outData.WallAlertInnerLeft, EWallAlert::SNA);
    EXPECT_EQ(outData.WallAlertOuterRight, EWallAlert::NoObjectDetected);
    EXPECT_EQ(outData.WallAlertOuterLeft, EWallAlert::NoObjectDetected);
    EXPECT_EQ(outData.VirtualWallPrsnt, EVirtualWallPrsnt::NotPresent);
}

TEST_F(VehicleUpdate1ConverterTest, convert_WallAlertOuterRight_toVector)
{
    VehicleUpdate1Data inData;
    memset(&inData, 0, sizeof(VehicleUpdate1Data));

    std::vector<uint8_t> outVector;

    // EWallAlert::SNA = 7, 50-52 bit = seventh byte = 00011100
    inData.WallAlertOuterRight = EWallAlert::SNA;

    auto result = mConverter.convert(inData, outVector);

    EXPECT_TRUE(result);
    EXPECT_EQ(outVector.size(), sizeof(VehicleUpdate1Data));
    EXPECT_EQ(outVector[6], 0b00011100);

    for (unsigned i = 0; i < sizeof(VehicleUpdate1Data); i++) {
        if (i == 6) {
            continue;
        }

        EXPECT_EQ(outVector[i], 0);
    }
}

TEST_F(VehicleUpdate1ConverterTest, convert_WallAlertOuterRight_toData)
{
    auto inVector = std::vector<uint8_t>(sizeof(VehicleUpdate1Data), 0);
    inVector[0] = 0b11111111;
    inVector[6] = 0b00011100;

    VehicleUpdate1Data outData;

    auto result = mConverter.convert(inVector, outData);

    EXPECT_TRUE(result);
    EXPECT_EQ(outData.VCVehLineRVCM, EVehLineRVCM::SNA);
    EXPECT_EQ(outData.VCTransEquipped, ETransmissionEquipped::AUTOMATIC);
    EXPECT_EQ(outData.NetCfgASCM, ENetCfgASCM::NotPresent);
    EXPECT_EQ(outData.VCWhlBaseLength, EWhlBaseLength::NotUsed);
    EXPECT_EQ(outData.TgwCameraDispStat, ETgwCameraDispStat::DISP_NON_CAMERA);
    EXPECT_EQ(outData.WallAlertInnerRight, EWallAlert::NoObjectDetected);
    EXPECT_EQ(outData.WallAlertInnerLeft, EWallAlert::NoObjectDetected);
    EXPECT_EQ(outData.WallAlertOuterRight, EWallAlert::SNA);
    EXPECT_EQ(outData.WallAlertOuterLeft, EWallAlert::NoObjectDetected);
    EXPECT_EQ(outData.VirtualWallPrsnt, EVirtualWallPrsnt::NotPresent);
}

TEST_F(VehicleUpdate1ConverterTest, convert_WallAlertOuterLeft_toVector)
{
    VehicleUpdate1Data inData;
    memset(&inData, 0, sizeof(VehicleUpdate1Data));

    std::vector<uint8_t> outVector;

    // EWallAlert::SNA = 7, 53-55 bit = sevent byte = 11100000
    inData.WallAlertOuterLeft = EWallAlert::SNA;

    auto result = mConverter.convert(inData, outVector);

    EXPECT_TRUE(result);
    EXPECT_EQ(outVector.size(), sizeof(VehicleUpdate1Data));
    EXPECT_EQ(outVector[6], 0b11100000);

    for (unsigned i = 0; i < sizeof(VehicleUpdate1Data); i++) {
        if (i == 6) {
            continue;
        }

        EXPECT_EQ(outVector[i], 0);
    }
}

TEST_F(VehicleUpdate1ConverterTest, convert_WallAlertOuterLeft_toData)
{
    auto inVector = std::vector<uint8_t>(sizeof(VehicleUpdate1Data), 0);
    inVector[0] = 0b11111111;
    inVector[6] = 0b11100000;

    VehicleUpdate1Data outData;

    auto result = mConverter.convert(inVector, outData);

    EXPECT_TRUE(result);
    EXPECT_EQ(outData.VCVehLineRVCM, EVehLineRVCM::SNA);
    EXPECT_EQ(outData.VCTransEquipped, ETransmissionEquipped::AUTOMATIC);
    EXPECT_EQ(outData.NetCfgASCM, ENetCfgASCM::NotPresent);
    EXPECT_EQ(outData.VCWhlBaseLength, EWhlBaseLength::NotUsed);
    EXPECT_EQ(outData.TgwCameraDispStat, ETgwCameraDispStat::DISP_NON_CAMERA);
    EXPECT_EQ(outData.WallAlertInnerRight, EWallAlert::NoObjectDetected);
    EXPECT_EQ(outData.WallAlertInnerLeft, EWallAlert::NoObjectDetected);
    EXPECT_EQ(outData.WallAlertOuterRight, EWallAlert::NoObjectDetected);
    EXPECT_EQ(outData.WallAlertOuterLeft, EWallAlert::SNA);
    EXPECT_EQ(outData.VirtualWallPrsnt, EVirtualWallPrsnt::NotPresent);
}

TEST_F(VehicleUpdate1ConverterTest, convert_VirtualWallPrsnt_toVector)
{
    VehicleUpdate1Data inData;
    memset(&inData, 0, sizeof(VehicleUpdate1Data));

    std::vector<uint8_t> outVector;

    // EVirtualWallPrsnt::Present = 1, 56 bit = eighth byte = 00000001
    inData.VirtualWallPrsnt = EVirtualWallPrsnt::Present;

    auto result = mConverter.convert(inData, outVector);

    EXPECT_TRUE(result);
    EXPECT_EQ(outVector.size(), sizeof(VehicleUpdate1Data));
    EXPECT_EQ(outVector[7], 0b00000001);

    for (unsigned i = 0; i < sizeof(VehicleUpdate1Data); i++) {
        if (i == 7) {
            continue;
        }

        EXPECT_EQ(outVector[i], 0);
    }
}

TEST_F(VehicleUpdate1ConverterTest, convert_VirtualWallPrsnt_toData)
{
    auto inVector = std::vector<uint8_t>(sizeof(VehicleUpdate1Data), 0);
    inVector[0] = 0b11111111;
    inVector[7] = 0b00000001;

    VehicleUpdate1Data outData;

    auto result = mConverter.convert(inVector, outData);

    EXPECT_TRUE(result);
    EXPECT_EQ(outData.VCVehLineRVCM, EVehLineRVCM::SNA);
    EXPECT_EQ(outData.VCTransEquipped, ETransmissionEquipped::AUTOMATIC);
    EXPECT_EQ(outData.NetCfgASCM, ENetCfgASCM::NotPresent);
    EXPECT_EQ(outData.VCWhlBaseLength, EWhlBaseLength::NotUsed);
    EXPECT_EQ(outData.TgwCameraDispStat, ETgwCameraDispStat::DISP_NON_CAMERA);
    EXPECT_EQ(outData.WallAlertInnerRight, EWallAlert::NoObjectDetected);
    EXPECT_EQ(outData.WallAlertInnerLeft, EWallAlert::NoObjectDetected);
    EXPECT_EQ(outData.WallAlertOuterRight, EWallAlert::NoObjectDetected);
    EXPECT_EQ(outData.WallAlertOuterLeft, EWallAlert::NoObjectDetected);
    EXPECT_EQ(outData.VirtualWallPrsnt, EVirtualWallPrsnt::Present);
}

TEST_F(VehicleUpdate1ConverterTest, empty_vector)
{
    std::vector<uint8_t> inVector;
    VehicleUpdate1Data outData;

    auto result = mConverter.convert(inVector, outData);

    EXPECT_FALSE(result);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
