/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "dcsd_datatypes.h"
#include "dcsdproto_constants.h"
#include <gtest/gtest.h>
#include <list>
#include <memory>

using namespace com::mitsubishielectric::ahu::dcsd_daemon;

enum PAYLOAD_OFFSET {
    OFFSET_COORDINATES = 0x03,
    OFFSET_HEADER = 0x03,
    OFFSET_VELOCITY = 0x04,
    OFFSET_TOUCH_V28 = 0x07,
    OFFSET_TOUCH_V29 = 0x04,
};

TEST(U_MRL18429_DcsdDataTypes, TypeCoordinates)
{
    DcsdDataTypeCoordinates base;
    DcsdDataTypeCoordinatesElevenBit elevenBit;
    DcsdDataTypeCoordinatesElevenBitV29 elevenBitV29;

    const DcsdDataTypeCoordinates baseR;
    DcsdDataTypeTouchTenBits tenBitsR(baseR);
    EXPECT_EQ(tenBitsR.getShift(), OFFSET_TOUCH_V28);

    EXPECT_THROW(base.set(nullptr, 0), std::invalid_argument);
    EXPECT_THROW(elevenBit.set(nullptr, 0), std::invalid_argument);
    EXPECT_THROW(elevenBitV29.set(nullptr, 0), std::invalid_argument);

    std::array<DcsdDataTypeCoordinates, 3> instanceArr = {base, elevenBit, elevenBitV29};

    for (auto& instance : instanceArr) {
        EXPECT_NO_THROW(instance.getShift());
        EXPECT_EQ(instance.getShift(), OFFSET_COORDINATES);

        uint8_t touch1023_1023[] = {0xF1, 0xFF, 0xFF};
        EXPECT_NO_THROW(instance.set(touch1023_1023, 0));
        EXPECT_EQ(instance.set(touch1023_1023, 0), OFFSET_COORDINATES);
        EXPECT_EQ(instance.getTouchPresent(), true);
        EXPECT_EQ(instance.getX(), 0x03FF);
        EXPECT_EQ(instance.getY(), 0x03FF);

        uint8_t touch0_0[] = {0x01, 0x00, 0x00};
        EXPECT_NO_THROW(instance.set(touch0_0, 0));
        EXPECT_EQ(instance.getTouchPresent(), true);
        EXPECT_EQ(instance.getX(), 0x00);
        EXPECT_EQ(instance.getY(), 0x00);

        uint8_t noTouch1_1[] = {0x0E, 0x01, 0x01};
        EXPECT_NO_THROW(instance.set(noTouch1_1, 0));
        EXPECT_EQ(instance.getTouchPresent(), false);
        EXPECT_EQ(instance.getX(), 0x01);
        EXPECT_EQ(instance.getY(), 0x01);

        uint8_t touchX_X[] = {0x01, 0xFF, 0x00};
        EXPECT_NO_THROW(instance.set(touchX_X, 0));
        EXPECT_EQ(instance.getTouchPresent(), true);
        EXPECT_EQ(instance.getX(), 0x3F);
        EXPECT_EQ(instance.getY(), 0x300);
    }
}

TEST(U_MRL18429_DcsdDataTypes, TypeVelocity)
{
    DcsdDataTypeVelocity instance;

    EXPECT_NO_THROW(instance.getShift());
    EXPECT_EQ(instance.getShift(), OFFSET_VELOCITY);

    EXPECT_THROW(instance.set(nullptr, 0), std::invalid_argument);

    uint8_t velocity0_0[] = {0x00, 0x00, 0x00, 0x00};
    EXPECT_NO_THROW(instance.set(velocity0_0, 0));
    EXPECT_EQ(instance.set(velocity0_0, 0), OFFSET_VELOCITY);
    EXPECT_EQ(instance.getX(), 0x0000);
    EXPECT_EQ(instance.getY(), 0x0000);

    uint8_t velocity00ff_ff00[] = {0x00, 0xFF, 0xFF, 0x00};
    EXPECT_NO_THROW(instance.set(velocity00ff_ff00, 0));
    EXPECT_EQ(instance.set(velocity00ff_ff00, 0), OFFSET_VELOCITY);
    EXPECT_EQ(instance.getX(), 0x00FF);
    EXPECT_EQ(instance.getY(), 0xFF00);
}

TEST(U_MRL18429_DcsdDataTypes, TypeTouch)
{
    DcsdDataTypeTouchTenBitsLite bitsLite;

    EXPECT_THROW(bitsLite.set(nullptr, 0), std::invalid_argument);
    uint8_t raw_data[] = {0x00, 0xF0, 0x0F};
    EXPECT_NO_THROW(bitsLite.set(raw_data, 0););
    EXPECT_EQ(bitsLite.set(raw_data, 0), OFFSET_TOUCH_V28);
    EXPECT_EQ(bitsLite.getShift(), OFFSET_TOUCH_V28);
    EXPECT_EQ(nullptr, nullptr);
    EXPECT_NE(bitsLite.getCoordinates(), nullptr);

    DcsdDataTypeTouchTenBits tenBits;
    EXPECT_THROW(tenBits.set(nullptr, 0), std::invalid_argument);
    EXPECT_EQ(tenBits.getShift(), OFFSET_TOUCH_V28);
    EXPECT_NE(tenBits.getVelocity(), nullptr);
    EXPECT_NE(tenBits.getCoordinates(), nullptr);

    DcsdDataTypeTouchElevenBits elevenBits;
    EXPECT_THROW(elevenBits.set(nullptr, 0), std::invalid_argument);
    EXPECT_EQ(elevenBits.getShift(), OFFSET_TOUCH_V28);
    EXPECT_NE(elevenBits.getVelocity(), nullptr);
    EXPECT_NE(elevenBits.getCoordinates(), nullptr);

    DcsdDataTypeTouchElevenBitsV29 elevenBitsV29;
    EXPECT_THROW(elevenBitsV29.set(nullptr, 0), std::invalid_argument);
    EXPECT_EQ(elevenBitsV29.getShift(), OFFSET_TOUCH_V29);
    EXPECT_EQ(nullptr, nullptr);
    EXPECT_NE(elevenBitsV29.getCoordinates(), nullptr);
}

class U_MRL18429_DcsdDataTrivialHeader : public ::testing::Test {
protected:
    void SetUp() override {}
    void TearDown() override {}

    class TrivialHeaderHelper : public DcsdDataTrivialHeader {
    public:
        size_t Set(const uint8_t* raw_data) { return set(raw_data, 0); }

    } helper;
};

TEST_F(U_MRL18429_DcsdDataTrivialHeader, TrivialHeader)
{
    EXPECT_THROW(helper.Set(nullptr), std::invalid_argument);
    EXPECT_EQ(helper.getShift(), OFFSET_HEADER);
    uint8_t raw_data[] = {0x00, 0xF0, 0x0F};
    EXPECT_NO_THROW(helper.Set(raw_data));
    EXPECT_EQ(helper.Set(raw_data), OFFSET_HEADER);
    EXPECT_EQ(helper.getMessageCounter(), 0x00);
    EXPECT_EQ(helper.getErrorStatus(), 0xF0);
    EXPECT_EQ(helper.getGestureId(), 0x0F);
}