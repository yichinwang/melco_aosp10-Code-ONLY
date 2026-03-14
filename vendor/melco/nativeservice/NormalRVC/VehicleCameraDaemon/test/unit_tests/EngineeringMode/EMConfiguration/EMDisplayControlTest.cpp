/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "EngineeringMode/EMConfiguration/EMDisplayControl.h"

#include <com/mitsubishielectric/ahu/normalrvc/IEMDisplayControl.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class EMDisplayControlTest : public ::testing::Test {
protected:
    const int mAppear = 1;
    const int mScaling = 1;

    const int mBrightness = 100;
    const int mContrast = 10;
    const int mHue = 1;
    const float mSaturation = 0.2f;

    const int mLeft = 13;
    const int mRight = 13;
    const int mTop = 13;
    const int mDown = 13;
    const int mStartPositionX = 13;
    const int mStartPositionY = 13;

    const int mWidth = 13;
    const int mHeight = 13;
};

TEST_F(EMDisplayControlTest, InitValues)
{
    EMDisplayControl ddc(0, 0);
    int iRetValue{-1};
    float fRetValue{-1};

    ddc.getAppear(iRetValue);
    EXPECT_EQ(IEMDisplayControl::APPEAR_FULLSCREEN, iRetValue);

    ddc.getScaling(iRetValue);
    EXPECT_EQ(IEMDisplayControl::SCALING_UPSCALING, iRetValue);

    ddc.getBrightness(iRetValue);
    EXPECT_EQ(DEFAULT_BRIGHTNESS, iRetValue);

    ddc.getContrast(iRetValue);
    EXPECT_EQ(50, iRetValue);

    ddc.getHue(iRetValue);
    EXPECT_EQ(0, iRetValue);

    ddc.getSaturation(fRetValue);
    EXPECT_FLOAT_EQ(0.0f, fRetValue);

    ddc.getLeft(iRetValue);
    EXPECT_EQ(0, iRetValue);

    ddc.getRight(iRetValue);
    EXPECT_EQ(0, iRetValue);

    ddc.getTop(iRetValue);
    EXPECT_EQ(0, iRetValue);

    ddc.getDown(iRetValue);
    EXPECT_EQ(0, iRetValue);

    ddc.getStartPositionX(iRetValue);
    EXPECT_EQ(0, iRetValue);

    ddc.getStartPositionY(iRetValue);
    EXPECT_EQ(0, iRetValue);

    ddc.getWidth(iRetValue);
    EXPECT_EQ(0, iRetValue);

    ddc.getHeight(iRetValue);
    EXPECT_EQ(0, iRetValue);
}

TEST_F(EMDisplayControlTest, Accessors)
{
    EMDisplayControl ddc(0, 0);
    int iRetValue{-1};
    float fRetValue{-1};

    ddc.setAppear(mAppear);
    ddc.getAppear(iRetValue);
    EXPECT_EQ(iRetValue, mAppear);

    ddc.setScaling(mScaling);
    ddc.getScaling(iRetValue);
    EXPECT_EQ(iRetValue, mScaling);

    ddc.setBrightness(mBrightness);
    ddc.getBrightness(iRetValue);
    EXPECT_EQ(iRetValue, mBrightness);

    ddc.setContrast(mContrast);
    ddc.getContrast(iRetValue);
    EXPECT_EQ(iRetValue, mContrast);

    ddc.setHue(mHue);
    ddc.getHue(iRetValue);
    EXPECT_EQ(iRetValue, mHue);

    ddc.setSaturation(mSaturation);
    ddc.getSaturation(fRetValue);
    EXPECT_FLOAT_EQ(fRetValue, mSaturation);

    ddc.setLeft(mLeft);
    ddc.getLeft(iRetValue);
    EXPECT_EQ(iRetValue, mLeft);

    ddc.setRight(mRight);
    ddc.getRight(iRetValue);
    EXPECT_EQ(iRetValue, mRight);

    ddc.setTop(mTop);
    ddc.getTop(iRetValue);
    EXPECT_EQ(iRetValue, mTop);

    ddc.setDown(mDown);
    ddc.getDown(iRetValue);
    EXPECT_EQ(iRetValue, mDown);

    ddc.setStartPositionX(mStartPositionX);
    ddc.getStartPositionX(iRetValue);
    EXPECT_EQ(iRetValue, mStartPositionX);

    ddc.setStartPositionY(mStartPositionY);
    ddc.getStartPositionY(iRetValue);
    EXPECT_EQ(iRetValue, mStartPositionY);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
