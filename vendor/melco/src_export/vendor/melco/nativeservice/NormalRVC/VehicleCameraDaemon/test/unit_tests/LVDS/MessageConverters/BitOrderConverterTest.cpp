/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "LVDS/MessageConverters/BitOrderConverter.h"
#include "LVDS/MessageConverters/LvdsMsgConverter.h"
#include "LVDS/Messages/VehicleUpdate2/VehicleUpdate2Msg.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class BitOrderConverterTest : public ::testing::Test {
protected:
    LvdsMsgConverter<VehicleUpdate2Data> mConverter;
};

TEST_F(BitOrderConverterTest, testVsoSig)
{
    VehicleUpdate2Data msg = {};
    msg.VehicleSpeedVSOSig = BitOrderConverter::changeBitsOrder(0x011F, 13);
    std::vector<uint8_t> outputVec;
    mConverter.convert(msg, outputVec);

    // hexadecimal value is 0x011F
    // so first byte will be 0x01, but because we have only five bits in first byte
    // it will be shifted by 3 bits, and will be equal 0x08
    // second byte will be 0x1f
    EXPECT_EQ(0x08, outputVec[12]);
    EXPECT_EQ(0x1f, outputVec[13]);
}

TEST_F(BitOrderConverterTest, testLwsAngle1)
{
    VehicleUpdate2Data msg = {};
    msg.LwsAngle = BitOrderConverter::changeBitsOrder(0x3840, 16);
    std::vector<uint8_t> outputVec;
    mConverter.convert(msg, outputVec);
    EXPECT_EQ(0x38, outputVec[7]);
    EXPECT_EQ(0x40, outputVec[8]);
}

TEST_F(BitOrderConverterTest, testLwsAngle2)
{
    VehicleUpdate2Data msg = {};
    msg.LwsAngle = BitOrderConverter::changeBitsOrder(0x1c20, 16);
    std::vector<uint8_t> outputVec;
    mConverter.convert(msg, outputVec);
    EXPECT_EQ(0x1c, outputVec[7]);
    EXPECT_EQ(0x20, outputVec[8]);
}

TEST_F(BitOrderConverterTest, testLwsAngle3)
{
    VehicleUpdate2Data msg = {};
    msg.LwsAngle = BitOrderConverter::changeBitsOrder(0x0000, 16);
    std::vector<uint8_t> outputVec;
    mConverter.convert(msg, outputVec);
    EXPECT_EQ(0x00, outputVec[7]);
    EXPECT_EQ(0x00, outputVec[8]);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
