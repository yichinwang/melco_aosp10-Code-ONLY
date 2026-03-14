/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "LVDS/Data/SystemStatus/SystemStatusData.h"
#include "LVDS/MessageConverters/LvdsMsgConverter.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class SystemStatusConverterTest : public ::testing::Test {
protected:
    LvdsMsgConverter<SystemStatusData> mConverter;
};

TEST_F(SystemStatusConverterTest, convert_DynamicGridSts_toVector)
{
    SystemStatusData inData;
    memset(&inData, 0, sizeof(SystemStatusData));

    std::vector<uint8_t> outVector;

    // EDynamicGridSts::ON = 1, 2 bit = first byte = 00000010
    inData.DynamicGridSts = EDynamicGridSts::ON;

    auto result = mConverter.convert(inData, outVector);

    EXPECT_TRUE(result);
    EXPECT_EQ(outVector.size(), sizeof(SystemStatusData));
    EXPECT_EQ(outVector[0], 0b00000010);

    for (unsigned i = 1 /* Skip first byte */; i < sizeof(SystemStatusData); i++) {
        EXPECT_EQ(outVector[i], 0);
    }
}

TEST_F(SystemStatusConverterTest, convert_DynamicGridSts_toData)
{
    auto inVector = std::vector<uint8_t>(sizeof(SystemStatusData), 0);
    inVector[0] = 0b00000010;

    SystemStatusData outData;

    auto result = mConverter.convert(inVector, outData);

    EXPECT_TRUE(result);

    EXPECT_EQ(outData.DynamicGridSts, EDynamicGridSts::ON);
    EXPECT_EQ(outData.CommunicationsTimeout, false);
    EXPECT_EQ(outData.InternalErrorStatus, false);
    EXPECT_EQ(outData.ExternalErrorStatus, false);
    EXPECT_EQ(outData.ZoomViewResp, EZoomViewResp::Zoom1x);
}

TEST_F(SystemStatusConverterTest, convert_InternalErrorStatus_toVector)
{
    SystemStatusData inData;
    memset(&inData, 0, sizeof(SystemStatusData));

    std::vector<uint8_t> outVector;

    // 6 bit = first byte = 01000000
    inData.InternalErrorStatus = true;

    auto result = mConverter.convert(inData, outVector);

    EXPECT_TRUE(result);
    EXPECT_EQ(outVector.size(), sizeof(SystemStatusData));
    EXPECT_EQ(outVector[0], 0b01000000);

    for (unsigned i = 1 /* Skip first byte */; i < sizeof(SystemStatusData); i++) {
        EXPECT_EQ(outVector[i], 0);
    }
}

TEST_F(SystemStatusConverterTest, convert_InternalErrorStatus_toData)
{
    auto inVector = std::vector<uint8_t>(sizeof(SystemStatusData), 0);
    inVector[0] = 0b01000000;

    SystemStatusData outData;

    auto result = mConverter.convert(inVector, outData);

    EXPECT_TRUE(result);
    EXPECT_EQ(outData.DynamicGridSts, EDynamicGridSts::OFF);
    EXPECT_EQ(outData.CommunicationsTimeout, false);
    EXPECT_EQ(outData.InternalErrorStatus, true);
    EXPECT_EQ(outData.ExternalErrorStatus, false);
    EXPECT_EQ(outData.ZoomViewResp, EZoomViewResp::Zoom1x);
}

TEST_F(SystemStatusConverterTest, convert_CommunicationsTimeout_toVector)
{
    SystemStatusData inData;
    memset(&inData, 0, sizeof(SystemStatusData));

    std::vector<uint8_t> outVector;

    // 7 bit = first byte = 10000000
    inData.CommunicationsTimeout = true;

    auto result = mConverter.convert(inData, outVector);

    EXPECT_TRUE(result);
    EXPECT_EQ(outVector.size(), sizeof(SystemStatusData));
    EXPECT_EQ(outVector[0], 0b10000000);

    for (unsigned i = 1 /* Skip first byte */; i < sizeof(SystemStatusData); i++) {
        EXPECT_EQ(outVector[i], 0);
    }
}

TEST_F(SystemStatusConverterTest, convert_CommunicationsTimeout_toData)
{
    auto inVector = std::vector<uint8_t>(sizeof(SystemStatusData), 0);
    inVector[0] = 0b10000000;

    SystemStatusData outData;

    auto result = mConverter.convert(inVector, outData);

    EXPECT_TRUE(result);
    EXPECT_EQ(outData.DynamicGridSts, EDynamicGridSts::OFF);
    EXPECT_EQ(outData.CommunicationsTimeout, true);
    EXPECT_EQ(outData.InternalErrorStatus, false);
    EXPECT_EQ(outData.ExternalErrorStatus, false);
    EXPECT_EQ(outData.ZoomViewResp, EZoomViewResp::Zoom1x);
}

TEST_F(SystemStatusConverterTest, convert_ExternalErrorStatus_toVector)
{
    SystemStatusData inData;
    memset(&inData, 0, sizeof(SystemStatusData));

    std::vector<uint8_t> outVector;

    // 8 bit = second byte = 00000001
    inData.ExternalErrorStatus = true;

    auto result = mConverter.convert(inData, outVector);

    EXPECT_TRUE(result);
    EXPECT_EQ(outVector.size(), sizeof(SystemStatusData));
    EXPECT_EQ(outVector[1], 0b00000001);

    for (unsigned i = 0; i < sizeof(SystemStatusData); i++) {
        if (i == 1) {
            continue;
        }

        EXPECT_EQ(outVector[i], 0);
    }
}

TEST_F(SystemStatusConverterTest, convert_ExternalErrorStatus_toData)
{
    auto inVector = std::vector<uint8_t>(sizeof(SystemStatusData), 0);
    inVector[1] = 0b00000001;

    SystemStatusData outData;

    auto result = mConverter.convert(inVector, outData);

    EXPECT_TRUE(result);
    EXPECT_EQ(outData.DynamicGridSts, EDynamicGridSts::OFF);
    EXPECT_EQ(outData.CommunicationsTimeout, false);
    EXPECT_EQ(outData.InternalErrorStatus, false);
    EXPECT_EQ(outData.ExternalErrorStatus, true);
    EXPECT_EQ(outData.ZoomViewResp, EZoomViewResp::Zoom1x);
}

TEST_F(SystemStatusConverterTest, convert_ZoomViewResp_toVector)
{
    SystemStatusData inData;
    memset(&inData, 0, sizeof(SystemStatusData));

    std::vector<uint8_t> outVector;

    // EZoomViewResp::SNA = 7, 10-12 bit = second byte = 00011100
    inData.ZoomViewResp = EZoomViewResp::SNA;

    auto result = mConverter.convert(inData, outVector);

    EXPECT_TRUE(result);
    EXPECT_EQ(outVector.size(), sizeof(SystemStatusData));
    EXPECT_EQ(outVector[1], 0b00011100);

    for (unsigned i = 0; i < sizeof(SystemStatusData); i++) {
        if (i == 1) {
            continue;
        }

        EXPECT_EQ(outVector[i], 0);
    }
}

TEST_F(SystemStatusConverterTest, convert_ZoomViewResp_toData)
{
    auto inVector = std::vector<uint8_t>(sizeof(SystemStatusData), 0);
    inVector[1] = 0b00011100;

    SystemStatusData outData;

    auto result = mConverter.convert(inVector, outData);

    EXPECT_TRUE(result);
    EXPECT_EQ(outData.DynamicGridSts, EDynamicGridSts::OFF);
    EXPECT_EQ(outData.CommunicationsTimeout, false);
    EXPECT_EQ(outData.InternalErrorStatus, false);
    EXPECT_EQ(outData.ExternalErrorStatus, false);
    EXPECT_EQ(outData.ZoomViewResp, EZoomViewResp::SNA);
}

TEST_F(SystemStatusConverterTest, empty_vector)
{
    std::vector<uint8_t> inVector;
    SystemStatusData outData;

    auto result = mConverter.convert(inVector, outData);

    EXPECT_FALSE(result);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
