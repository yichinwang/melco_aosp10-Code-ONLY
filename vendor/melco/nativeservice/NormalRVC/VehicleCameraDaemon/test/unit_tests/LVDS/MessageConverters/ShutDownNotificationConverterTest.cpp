/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "LVDS/Data/ShutDownNotification/ShutDownNotificationData.h"
#include "LVDS/MessageConverters/LvdsMsgConverter.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class ShutDownNotificationConverterTest : public ::testing::Test {
protected:
    LvdsMsgConverter<ShutDownNotificationData> mConverter;
};

TEST_F(ShutDownNotificationConverterTest, convert_toVector)
{
    ShutDownNotificationData inData;
    memset(&inData, 0, sizeof(ShutDownNotificationData));

    std::vector<uint8_t> outVector;

    inData.PowerDown = true;

    auto result = mConverter.convert(inData, outVector);

    EXPECT_TRUE(result);
    EXPECT_EQ(outVector.size(), sizeof(ShutDownNotificationData));
    EXPECT_EQ(outVector[0], 0b00000001);
}

TEST_F(ShutDownNotificationConverterTest, convert_toData)
{
    auto inVector = std::vector<uint8_t>(sizeof(ShutDownNotificationData), 0);
    inVector[0] = 0b00000001;

    ShutDownNotificationData outData;

    auto result = mConverter.convert(inVector, outData);

    EXPECT_TRUE(result);
    EXPECT_EQ(outData.PowerDown, true);
}

TEST_F(ShutDownNotificationConverterTest, empty_vector)
{
    std::vector<uint8_t> inVector;

    ShutDownNotificationData outData;

    auto result = mConverter.convert(inVector, outData);

    EXPECT_FALSE(result);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
