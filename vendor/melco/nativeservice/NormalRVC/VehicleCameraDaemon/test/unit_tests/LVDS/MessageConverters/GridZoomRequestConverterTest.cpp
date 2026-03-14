/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "LVDS/Data/GridZoomRequest/GridZoomRequestData.h"
#include "LVDS/MessageConverters/LvdsMsgConverter.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class GridZoomRequestConverterTest : public ::testing::Test {
protected:
    LvdsMsgConverter<GridZoomRequestData> mConverter;
};

TEST_F(GridZoomRequestConverterTest, convert_DynamicGrid_toVector)
{
    GridZoomRequestData inData;
    memset(&inData, 0, sizeof(GridZoomRequestData));

    std::vector<uint8_t> outVector;

    // EDynamicGridRQSts::ON = 1, 2-3 bits = first byte = 00000100
    inData.DynamicGridRQSts = EDynamicGridRQSts::ON;

    auto result = mConverter.convert(inData, outVector);

    EXPECT_TRUE(result);
    EXPECT_EQ(outVector.size(), sizeof(GridZoomRequestData));
    EXPECT_EQ(outVector[0], 0b00000100);

    for (unsigned i = 1 /*Skip first byte*/; i < sizeof(GridZoomRequestData); i++) {
        EXPECT_EQ(outVector[i], 0);
    }
}

TEST_F(GridZoomRequestConverterTest, convert_StaticGrid_toVector)
{
    GridZoomRequestData inData;
    memset(&inData, 0, sizeof(GridZoomRequestData));

    std::vector<uint8_t> outVector;

    // EStaticGridRQSts::ON = 1, 0-1 bits = first byte = 00000001
    inData.StaticGridRQSts = EStaticGridRQSts::ON;

    auto result = mConverter.convert(inData, outVector);

    EXPECT_TRUE(result);
    EXPECT_EQ(outVector.size(), sizeof(GridZoomRequestData));
    EXPECT_EQ(outVector[0], 0b00000001);

    for (unsigned i = 1 /*Skip first byte*/; i < sizeof(GridZoomRequestData); i++) {
        EXPECT_EQ(outVector[i], 0);
    }
}

TEST_F(GridZoomRequestConverterTest, convert_VirtualWall_toVector)
{
    GridZoomRequestData inData;
    memset(&inData, 0, sizeof(GridZoomRequestData));

    std::vector<uint8_t> outVector;

    // EVirtualWallRQSts::ON = 1, 4-5 bits = first byte = 00010000
    inData.VirtualWallRQSts = EVirtualWallRQSts::ON;

    auto result = mConverter.convert(inData, outVector);

    EXPECT_TRUE(result);
    EXPECT_EQ(outVector.size(), sizeof(GridZoomRequestData));
    EXPECT_EQ(outVector[0], 0b00010000);

    for (unsigned i = 1 /*Skip first byte*/; i < sizeof(GridZoomRequestData); i++) {
        EXPECT_EQ(outVector[i], 0);
    }
}

TEST_F(GridZoomRequestConverterTest, convert_DynamicGrid_toData)
{
    auto inVector = std::vector<uint8_t>(sizeof(GridZoomRequestData), 0);
    inVector[0] = 0b00000100;

    GridZoomRequestData outData;

    auto result = mConverter.convert(inVector, outData);

    EXPECT_TRUE(result);
    EXPECT_EQ(outData.DynamicGridRQSts, EDynamicGridRQSts::ON);
    EXPECT_EQ(outData.StaticGridRQSts, EStaticGridRQSts::Default);
    EXPECT_EQ(outData.VirtualWallRQSts, EVirtualWallRQSts::Default);
}

TEST_F(GridZoomRequestConverterTest, convert_StaticGrid_toData)
{
    auto inVector = std::vector<uint8_t>(sizeof(GridZoomRequestData), 0);
    inVector[0] = 0b00000001;

    GridZoomRequestData outData;

    auto result = mConverter.convert(inVector, outData);

    EXPECT_TRUE(result);
    EXPECT_EQ(outData.DynamicGridRQSts, EDynamicGridRQSts::Default);
    EXPECT_EQ(outData.StaticGridRQSts, EStaticGridRQSts::ON);
    EXPECT_EQ(outData.VirtualWallRQSts, EVirtualWallRQSts::Default);
}

TEST_F(GridZoomRequestConverterTest, convert_VirtualWall_toData)
{
    auto inVector = std::vector<uint8_t>(sizeof(GridZoomRequestData), 0);
    inVector[0] = 0b00010000;

    GridZoomRequestData outData;

    auto result = mConverter.convert(inVector, outData);

    EXPECT_TRUE(result);
    EXPECT_EQ(outData.DynamicGridRQSts, EDynamicGridRQSts::Default);
    EXPECT_EQ(outData.StaticGridRQSts, EStaticGridRQSts::Default);
    EXPECT_EQ(outData.VirtualWallRQSts, EVirtualWallRQSts::ON);
}

TEST_F(GridZoomRequestConverterTest, empty_vector)
{
    std::vector<uint8_t> inVector;
    GridZoomRequestData outData;

    auto result = mConverter.convert(inVector, outData);

    EXPECT_FALSE(result);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
