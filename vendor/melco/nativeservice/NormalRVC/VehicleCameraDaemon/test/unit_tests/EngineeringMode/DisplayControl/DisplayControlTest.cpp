/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EngineeringMode/DisplayControl/DisplayControl.h"
#include "EngineeringMode/DisplayControl/MockIDisplayControl.h"
#include "EngineeringMode/EMConfiguration/EMDisplayControl.h"
#include "QualitySettings/MockIQualitySettings.h"
#include "Renderer/MockIClippingSettings.h"
#include "Renderer/MockIScalingSettings.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using ::testing::_;
using ::testing::DefaultValue;
using ::testing::Return;

class DisplayControlTest : public ::testing::Test {
protected:
    std::shared_ptr<MockIClippingSettings> mMockIClippingSettings{
        std::make_shared<MockIClippingSettings>()};

    MockIQualitySettings mMockIQualitySettings;
    std::shared_ptr<MockIScalingSettings> mMockIScalingSettings{
        std::make_shared<MockIScalingSettings>()};
    DisplayControl mDisplayControl{mMockIClippingSettings, mMockIQualitySettings,
                                   mMockIScalingSettings};

    std::shared_ptr<EMDisplayControl> mSpEMDisplayControl{nullptr};
    int mWidth{0};
    int mHeight{0};

    std::shared_ptr<MockIDisplayControl> mMockIDisplayControl =
        std::make_shared<MockIDisplayControl>();

    void configureValidCases()
    {
        mSpEMDisplayControl = std::make_shared<EMDisplayControl>(mWidth, mHeight);
        DefaultValue<bool>::Set(true);
        EXPECT_CALL(*mMockIClippingSettings, setStartPositionX(_)).Times(2);
        EXPECT_CALL(*mMockIClippingSettings, setStartPositionY(_)).Times(2);
        EXPECT_CALL(*mMockIClippingSettings, setTop(_)).Times(2);
        EXPECT_CALL(*mMockIClippingSettings, setDown(_)).Times(2);
        EXPECT_CALL(*mMockIClippingSettings, setLeft(_)).Times(2);
        EXPECT_CALL(*mMockIClippingSettings, setRight(_)).Times(2);
        EXPECT_CALL(mMockIQualitySettings, setBrightness(_)).Times(1);
        EXPECT_CALL(mMockIQualitySettings, setDisplayQualitySettings(_, _, _)).Times(1);
        EXPECT_CALL(*mMockIScalingSettings, setAppear(_)).Times(1);
        EXPECT_CALL(*mMockIScalingSettings, setScaling(_)).Times(1);
        EXPECT_TRUE(mDisplayControl.setDisplayControl(mSpEMDisplayControl));
        DefaultValue<bool>::Clear();
    }

    void configureReturnTrueByDefaultForOnCallFunctions()
    {
        mDisplayControl.setDisplayControl(mMockIDisplayControl);
        ON_CALL((*mMockIDisplayControl), getStartPositionX(_)).WillByDefault(Return(true));
        ON_CALL(*mMockIClippingSettings, setStartPositionX(_)).WillByDefault(Return(true));
        ON_CALL((*mMockIDisplayControl), getStartPositionY(_)).WillByDefault(Return(true));
        ON_CALL(*mMockIClippingSettings, setStartPositionY(_)).WillByDefault(Return(true));
        ON_CALL((*mMockIDisplayControl), getTop(_)).WillByDefault(Return(true));
        ON_CALL(*mMockIClippingSettings, setTop(_)).WillByDefault(Return(true));
        ON_CALL((*mMockIDisplayControl), getDown(_)).WillByDefault(Return(true));
        ON_CALL(*mMockIClippingSettings, setDown(_)).WillByDefault(Return(true));
        ON_CALL((*mMockIDisplayControl), getLeft(_)).WillByDefault(Return(true));
        ON_CALL(*mMockIClippingSettings, setLeft(_)).WillByDefault(Return(true));
        ON_CALL((*mMockIDisplayControl), getRight(_)).WillByDefault(Return(true));
        ON_CALL(*mMockIClippingSettings, setRight(_)).WillByDefault(Return(true));
        ON_CALL((*mMockIDisplayControl), getBrightness(_)).WillByDefault(Return(true));
        ON_CALL(mMockIQualitySettings, setBrightness(_)).WillByDefault(Return(true));
        ON_CALL((*mMockIDisplayControl), getContrast(_)).WillByDefault(Return(true));
        ON_CALL(mMockIQualitySettings, setContrast(_)).WillByDefault(Return(true));
        ON_CALL((*mMockIDisplayControl), getHue(_)).WillByDefault(Return(true));
        ON_CALL(mMockIQualitySettings, setHue(_)).WillByDefault(Return(true));
        ON_CALL((*mMockIDisplayControl), getSaturation(_)).WillByDefault(Return(true));
        ON_CALL(mMockIQualitySettings, setSaturation(_)).WillByDefault(Return(true));
        ON_CALL((*mMockIDisplayControl), getAppear(_)).WillByDefault(Return(true));
        ON_CALL(*mMockIScalingSettings, setAppear(_)).WillByDefault(Return(true));
        ON_CALL((*mMockIDisplayControl), getScaling(_)).WillByDefault(Return(true));
        ON_CALL(*mMockIScalingSettings, setScaling(_)).WillByDefault(Return(true));
    }
};

TEST_F(DisplayControlTest, InvalidDisplayControl_setStartPositionX_getStartPositionX)
{
    int32_t ret{0};
    const int32_t val{0};
    int32_t* _aidl_return = &ret;
    EXPECT_FALSE(mDisplayControl.setStartPositionX(val).isOk());
    EXPECT_FALSE(mDisplayControl.getStartPositionX(_aidl_return).isOk());
}

TEST_F(DisplayControlTest, InvalidDisplayControl_getStartPositionX)
{
    mDisplayControl.setDisplayControl(mMockIDisplayControl);
    int32_t ret{0};
    int32_t* _aidl_return = &ret;
    ON_CALL((*mMockIDisplayControl), getStartPositionX(_)).WillByDefault(Return(false));
    EXPECT_FALSE(mDisplayControl.getStartPositionX(_aidl_return).isOk());
}

TEST_F(DisplayControlTest, InvalidDisplayControl_setStartPositionX_ClippingSettings)
{
    mDisplayControl.setDisplayControl(mMockIDisplayControl);
    const int32_t x{100};
    ON_CALL(*mMockIClippingSettings, setStartPositionX(_)).WillByDefault(Return(false));
    EXPECT_FALSE(mDisplayControl.setStartPositionX(x).isOk());
}

TEST_F(DisplayControlTest, InvalidDisplayControl_setStartPositionX)
{
    mDisplayControl.setDisplayControl(mMockIDisplayControl);
    const int32_t x{110};
    ON_CALL(*mMockIClippingSettings, setStartPositionX(_)).WillByDefault(Return(true));
    ON_CALL((*mMockIDisplayControl), setStartPositionX(_)).WillByDefault(Return(false));
    EXPECT_FALSE(mDisplayControl.setStartPositionX(x).isOk());
}

TEST_F(DisplayControlTest, ValidDisplayControl_setStartPositionX_getStartPositionX)
{
    configureValidCases();
    int32_t ret{0};
    int32_t* _aidl_return = &ret;
    const int32_t posX{12345};
    ON_CALL(*mMockIClippingSettings, setStartPositionX(_)).WillByDefault(Return(true));
    EXPECT_CALL(*mMockIClippingSettings, setStartPositionX(_)).Times(1);
    EXPECT_TRUE(mDisplayControl.setStartPositionX(posX).isOk());
    EXPECT_TRUE(mDisplayControl.getStartPositionX(_aidl_return).isOk());
    EXPECT_EQ(posX, *_aidl_return);
}

TEST_F(DisplayControlTest, InvalidDisplayControl_setStartPositionY_getStartPositionY)
{
    int32_t ret{0};
    const int32_t val{0};
    int32_t* _aidl_return = &ret;
    EXPECT_FALSE(mDisplayControl.setStartPositionY(val).isOk());
    EXPECT_FALSE(mDisplayControl.getStartPositionY(_aidl_return).isOk());
}

TEST_F(DisplayControlTest, InvalidDisplayControl_getStartPositionY)
{
    mDisplayControl.setDisplayControl(mMockIDisplayControl);
    int32_t ret{0};
    int32_t* _aidl_return = &ret;
    ON_CALL((*mMockIDisplayControl), getStartPositionY(_)).WillByDefault(Return(false));
    EXPECT_FALSE(mDisplayControl.getStartPositionY(_aidl_return).isOk());
}

TEST_F(DisplayControlTest, InvalidDisplayControl_setStartPositionY_ClippingSettings)
{
    mDisplayControl.setDisplayControl(mMockIDisplayControl);
    const int32_t y{150};
    ON_CALL(*mMockIClippingSettings, setStartPositionY(_)).WillByDefault(Return(false));
    EXPECT_FALSE(mDisplayControl.setStartPositionY(y).isOk());
}

TEST_F(DisplayControlTest, InvalidDisplayControl_setStartPositionY)
{
    mDisplayControl.setDisplayControl(mMockIDisplayControl);
    const int32_t y{160};
    ON_CALL(*mMockIClippingSettings, setStartPositionY(_)).WillByDefault(Return(true));
    ON_CALL((*mMockIDisplayControl), setStartPositionY(_)).WillByDefault(Return(false));
    EXPECT_FALSE(mDisplayControl.setStartPositionY(y).isOk());
}

TEST_F(DisplayControlTest, ValidDisplayControl_setStartPositionY_getStartPositionY)
{
    configureValidCases();
    int32_t ret{0};
    int32_t* _aidl_return = &ret;
    const int32_t posY{12345};
    ON_CALL(*mMockIClippingSettings, setStartPositionY(_)).WillByDefault(Return(true));
    EXPECT_CALL(*mMockIClippingSettings, setStartPositionY(_)).Times(1);
    EXPECT_TRUE(mDisplayControl.setStartPositionY(posY).isOk());
    EXPECT_TRUE(mDisplayControl.getStartPositionY(_aidl_return).isOk());
    EXPECT_EQ(posY, *_aidl_return);
}

TEST_F(DisplayControlTest, InvalidDisplayControl_setTop_getTop)
{
    int32_t ret{0};
    const int32_t val{0};
    int32_t* _aidl_return = &ret;
    EXPECT_FALSE(mDisplayControl.setTop(val).isOk());
    EXPECT_FALSE(mDisplayControl.getTop(_aidl_return).isOk());
}

TEST_F(DisplayControlTest, InvalidDisplayControl_getTop)
{
    mDisplayControl.setDisplayControl(mMockIDisplayControl);
    int32_t ret{0};
    int32_t* _aidl_return = &ret;
    ON_CALL((*mMockIDisplayControl), getTop(_)).WillByDefault(Return(false));
    EXPECT_FALSE(mDisplayControl.getTop(_aidl_return).isOk());
}

TEST_F(DisplayControlTest, InvalidDisplayControl_setTop_ClippingSettings)
{
    mDisplayControl.setDisplayControl(mMockIDisplayControl);
    const int32_t top{200};
    ON_CALL(*mMockIClippingSettings, setTop(_)).WillByDefault(Return(false));
    EXPECT_FALSE(mDisplayControl.setTop(top).isOk());
}

TEST_F(DisplayControlTest, InvalidDisplayControl_setTop)
{
    mDisplayControl.setDisplayControl(mMockIDisplayControl);
    const int32_t top{210};
    ON_CALL(*mMockIClippingSettings, setTop(_)).WillByDefault(Return(true));
    ON_CALL((*mMockIDisplayControl), setTop(_)).WillByDefault(Return(false));
    EXPECT_FALSE(mDisplayControl.setTop(top).isOk());
}

TEST_F(DisplayControlTest, ValidDisplayControl_setTop_getTop)
{
    configureValidCases();
    int32_t ret{0};
    int32_t* _aidl_return = &ret;
    const int32_t top{12345};
    ON_CALL(*mMockIClippingSettings, setTop(_)).WillByDefault(Return(true));
    EXPECT_CALL(*mMockIClippingSettings, setTop(_)).Times(1);
    EXPECT_TRUE(mDisplayControl.setTop(top).isOk());
    EXPECT_TRUE(mDisplayControl.getTop(_aidl_return).isOk());
    EXPECT_EQ(top, *_aidl_return);
}

TEST_F(DisplayControlTest, InvalidDisplayControl_setDown_getDown)
{
    int32_t ret{0};
    const int32_t val{0};
    int32_t* _aidl_return = &ret;
    EXPECT_FALSE(mDisplayControl.setDown(val).isOk());
    EXPECT_FALSE(mDisplayControl.getDown(_aidl_return).isOk());
}

TEST_F(DisplayControlTest, InvalidDisplayControl_getDown)
{
    mDisplayControl.setDisplayControl(mMockIDisplayControl);
    int32_t ret{0};
    int32_t* _aidl_return = &ret;
    ON_CALL((*mMockIDisplayControl), getDown(_)).WillByDefault(Return(false));
    EXPECT_FALSE(mDisplayControl.getDown(_aidl_return).isOk());
}

TEST_F(DisplayControlTest, InvalidDisplayControl_setDown_ClippingSettings)
{
    mDisplayControl.setDisplayControl(mMockIDisplayControl);
    const int32_t down{250};
    ON_CALL(*mMockIClippingSettings, setDown(_)).WillByDefault(Return(false));
    EXPECT_FALSE(mDisplayControl.setDown(down).isOk());
}

TEST_F(DisplayControlTest, InvalidDisplayControl_setDown)
{
    mDisplayControl.setDisplayControl(mMockIDisplayControl);
    const int32_t down{260};
    ON_CALL(*mMockIClippingSettings, setDown(_)).WillByDefault(Return(true));
    ON_CALL((*mMockIDisplayControl), setDown(_)).WillByDefault(Return(false));
    EXPECT_FALSE(mDisplayControl.setDown(down).isOk());
}

TEST_F(DisplayControlTest, ValidDisplayControl_setDown_getDown)
{
    configureValidCases();
    int32_t ret{0};
    int32_t* _aidl_return = &ret;
    const int32_t down{12345};
    ON_CALL(*mMockIClippingSettings, setDown(_)).WillByDefault(Return(true));
    EXPECT_CALL(*mMockIClippingSettings, setDown(_)).Times(1);
    EXPECT_TRUE(mDisplayControl.setDown(down).isOk());
    EXPECT_TRUE(mDisplayControl.getDown(_aidl_return).isOk());
    EXPECT_EQ(down, *_aidl_return);
}

TEST_F(DisplayControlTest, InvalidDisplayControl_setLeft_getLeft)
{
    int32_t ret{0};
    const int32_t val{0};
    int32_t* _aidl_return = &ret;
    EXPECT_FALSE(mDisplayControl.setLeft(val).isOk());
    EXPECT_FALSE(mDisplayControl.getLeft(_aidl_return).isOk());
}

TEST_F(DisplayControlTest, InvalidDisplayControl_getLeft)
{
    mDisplayControl.setDisplayControl(mMockIDisplayControl);
    int32_t ret{0};
    int32_t* _aidl_return = &ret;
    ON_CALL((*mMockIDisplayControl), getLeft(_)).WillByDefault(Return(false));
    EXPECT_FALSE(mDisplayControl.getLeft(_aidl_return).isOk());
}

TEST_F(DisplayControlTest, InvalidDisplayControl_setLeft_ClippingSettings)
{
    mDisplayControl.setDisplayControl(mMockIDisplayControl);
    const int32_t left{250};
    ON_CALL(*mMockIClippingSettings, setLeft(_)).WillByDefault(Return(false));
    EXPECT_FALSE(mDisplayControl.setLeft(left).isOk());
}

TEST_F(DisplayControlTest, InvalidDisplayControl_setLeft)
{
    mDisplayControl.setDisplayControl(mMockIDisplayControl);
    const int32_t left{260};
    ON_CALL(*mMockIClippingSettings, setLeft(_)).WillByDefault(Return(true));
    ON_CALL((*mMockIDisplayControl), setLeft(_)).WillByDefault(Return(false));
    EXPECT_FALSE(mDisplayControl.setLeft(left).isOk());
}

TEST_F(DisplayControlTest, ValidDisplayControl_setLeft_getLeft)
{
    configureValidCases();
    int32_t ret{0};
    int32_t* _aidl_return = &ret;
    const int32_t left{12345};
    ON_CALL(*mMockIClippingSettings, setLeft(_)).WillByDefault(Return(true));
    EXPECT_CALL(*mMockIClippingSettings, setLeft(_)).Times(1);
    EXPECT_TRUE(mDisplayControl.setLeft(left).isOk());
    EXPECT_TRUE(mDisplayControl.getLeft(_aidl_return).isOk());
    EXPECT_EQ(left, *_aidl_return);
}

TEST_F(DisplayControlTest, InvalidDisplayControl_setRight_getRight)
{
    int32_t ret{0};
    const int32_t val{0};
    int32_t* _aidl_return = &ret;
    EXPECT_FALSE(mDisplayControl.setRight(val).isOk());
    EXPECT_FALSE(mDisplayControl.getRight(_aidl_return).isOk());
}

TEST_F(DisplayControlTest, InvalidDisplayControl_getRight)
{
    mDisplayControl.setDisplayControl(mMockIDisplayControl);
    int32_t ret{0};
    int32_t* _aidl_return = &ret;
    ON_CALL((*mMockIDisplayControl), getRight(_)).WillByDefault(Return(false));
    EXPECT_FALSE(mDisplayControl.getRight(_aidl_return).isOk());
}

TEST_F(DisplayControlTest, InvalidDisplayControl_setRight_ClippingSettings)
{
    mDisplayControl.setDisplayControl(mMockIDisplayControl);
    const int32_t right{300};
    ON_CALL(*mMockIClippingSettings, setRight(_)).WillByDefault(Return(false));
    EXPECT_FALSE(mDisplayControl.setRight(right).isOk());
}

TEST_F(DisplayControlTest, InvalidDisplayControl_setRight)
{
    mDisplayControl.setDisplayControl(mMockIDisplayControl);
    const int32_t right{310};
    ON_CALL(*mMockIClippingSettings, setRight(_)).WillByDefault(Return(true));
    ON_CALL((*mMockIDisplayControl), setRight(_)).WillByDefault(Return(false));
    EXPECT_FALSE(mDisplayControl.setRight(right).isOk());
}

TEST_F(DisplayControlTest, ValidDisplayControl_setRight_getRight)
{
    configureValidCases();
    int32_t ret{0};
    int32_t* _aidl_return = &ret;
    const int32_t right{12345};
    ON_CALL(*mMockIClippingSettings, setRight(_)).WillByDefault(Return(true));
    EXPECT_CALL(*mMockIClippingSettings, setRight(_)).Times(1);
    EXPECT_TRUE(mDisplayControl.setRight(right).isOk());
    EXPECT_TRUE(mDisplayControl.getRight(_aidl_return).isOk());
    EXPECT_EQ(right, *_aidl_return);
}

TEST_F(DisplayControlTest, InvalidDisplayControl_setBrightness_getBrightness)
{
    int32_t ret{0};
    const int32_t val{0};
    int32_t* _aidl_return = &ret;
    EXPECT_FALSE(mDisplayControl.setBrightness(val).isOk());
    EXPECT_FALSE(mDisplayControl.getBrightness(_aidl_return).isOk());
}

TEST_F(DisplayControlTest, InvalidDisplayControl_getBrightness)
{
    mDisplayControl.setDisplayControl(mMockIDisplayControl);
    int32_t ret{0};
    int32_t* _aidl_return = &ret;
    ON_CALL((*mMockIDisplayControl), getBrightness(_)).WillByDefault(Return(false));
    EXPECT_FALSE(mDisplayControl.getBrightness(_aidl_return).isOk());
}

TEST_F(DisplayControlTest, InvalidDisplayControl_setBrightness_QualitySettings)
{
    mDisplayControl.setDisplayControl(mMockIDisplayControl);
    const int32_t brightness{300};
    ON_CALL(mMockIQualitySettings, setBrightness(_)).WillByDefault(Return(false));
    EXPECT_FALSE(mDisplayControl.setBrightness(brightness).isOk());
}

TEST_F(DisplayControlTest, InvalidDisplayControl_setBrightness)
{
    mDisplayControl.setDisplayControl(mMockIDisplayControl);
    const int32_t brightness{320};
    ON_CALL(mMockIQualitySettings, setBrightness(_)).WillByDefault(Return(true));
    ON_CALL((*mMockIDisplayControl), setBrightness(_)).WillByDefault(Return(false));
    EXPECT_FALSE(mDisplayControl.setBrightness(brightness).isOk());
}

TEST_F(DisplayControlTest, ValidDisplayControl_setBrightness_getBrightness)
{
    configureValidCases();
    int32_t ret{0};
    int32_t* _aidl_return = &ret;
    const int32_t brightness{12345};
    ON_CALL(mMockIQualitySettings, setBrightness(_)).WillByDefault(Return(true));
    EXPECT_CALL(mMockIQualitySettings, setBrightness(_)).Times(1);
    EXPECT_TRUE(mDisplayControl.setBrightness(brightness).isOk());
    EXPECT_TRUE(mDisplayControl.getBrightness(_aidl_return).isOk());
    EXPECT_EQ(brightness, *_aidl_return);
}

TEST_F(DisplayControlTest, InvalidDisplayControl_setContrast_getContrast)
{
    int32_t ret{0};
    const int32_t val{0};
    int32_t* _aidl_return = &ret;
    EXPECT_FALSE(mDisplayControl.setContrast(val).isOk());
    EXPECT_FALSE(mDisplayControl.getContrast(_aidl_return).isOk());
}

TEST_F(DisplayControlTest, InvalidDisplayControl_getContrast)
{
    mDisplayControl.setDisplayControl(mMockIDisplayControl);
    int32_t ret{0};
    int32_t* _aidl_return = &ret;
    ON_CALL((*mMockIDisplayControl), getContrast(_)).WillByDefault(Return(false));
    EXPECT_FALSE(mDisplayControl.getContrast(_aidl_return).isOk());
}

TEST_F(DisplayControlTest, InvalidDisplayControl_setContrast_QualitySettings)
{
    mDisplayControl.setDisplayControl(mMockIDisplayControl);
    const int32_t contrast{350};
    ON_CALL(mMockIQualitySettings, setContrast(_)).WillByDefault(Return(false));
    EXPECT_FALSE(mDisplayControl.setContrast(contrast).isOk());
}

TEST_F(DisplayControlTest, InvalidDisplayControl_setContrast)
{
    mDisplayControl.setDisplayControl(mMockIDisplayControl);
    const int32_t contrast{360};
    ON_CALL(mMockIQualitySettings, setContrast(_)).WillByDefault(Return(true));
    ON_CALL((*mMockIDisplayControl), setContrast(_)).WillByDefault(Return(false));
    EXPECT_FALSE(mDisplayControl.setContrast(contrast).isOk());
}

TEST_F(DisplayControlTest, ValidDisplayControl_setContrast_getContrast)
{
    configureValidCases();
    int32_t ret{0};
    int32_t* _aidl_return = &ret;
    const int32_t contrast{12345};
    ON_CALL(mMockIQualitySettings, setContrast(_)).WillByDefault(Return(true));
    EXPECT_CALL(mMockIQualitySettings, setContrast(_)).Times(1);
    EXPECT_TRUE(mDisplayControl.setContrast(contrast).isOk());
    EXPECT_TRUE(mDisplayControl.getContrast(_aidl_return).isOk());
    EXPECT_EQ(contrast, *_aidl_return);
}

TEST_F(DisplayControlTest, InvalidDisplayControl_setHue_getHue)
{
    int32_t ret{0};
    const int32_t val{0};
    int32_t* _aidl_return = &ret;
    EXPECT_FALSE(mDisplayControl.setHue(val).isOk());
    EXPECT_FALSE(mDisplayControl.getHue(_aidl_return).isOk());
}

TEST_F(DisplayControlTest, InvalidDisplayControl_getHue)
{
    mDisplayControl.setDisplayControl(mMockIDisplayControl);
    int32_t ret{0};
    int32_t* _aidl_return = &ret;
    ON_CALL((*mMockIDisplayControl), getHue(_)).WillByDefault(Return(false));
    EXPECT_FALSE(mDisplayControl.getHue(_aidl_return).isOk());
}

TEST_F(DisplayControlTest, InvalidDisplayControl_setHue_QualitySettings)
{
    mDisplayControl.setDisplayControl(mMockIDisplayControl);
    const int32_t hue{400};
    ON_CALL(mMockIQualitySettings, setHue(_)).WillByDefault(Return(false));
    EXPECT_FALSE(mDisplayControl.setHue(hue).isOk());
}

TEST_F(DisplayControlTest, InvalidDisplayControl_setHue)
{
    mDisplayControl.setDisplayControl(mMockIDisplayControl);
    const int32_t hue{410};
    ON_CALL(mMockIQualitySettings, setHue(_)).WillByDefault(Return(true));
    ON_CALL((*mMockIDisplayControl), setHue(_)).WillByDefault(Return(false));
    EXPECT_FALSE(mDisplayControl.setHue(hue).isOk());
}

TEST_F(DisplayControlTest, ValidDisplayControl_setHue_getHue)
{
    configureValidCases();
    int32_t ret{0};
    int32_t* _aidl_return = &ret;
    const int32_t hue{12345};
    ON_CALL(mMockIQualitySettings, setHue(_)).WillByDefault(Return(true));
    EXPECT_CALL(mMockIQualitySettings, setHue(_)).Times(1);
    EXPECT_TRUE(mDisplayControl.setHue(hue).isOk());
    EXPECT_TRUE(mDisplayControl.getHue(_aidl_return).isOk());
    EXPECT_EQ(hue, *_aidl_return);
}

TEST_F(DisplayControlTest, InvalidDisplayControl_setSaturation_getSaturation)
{
    float ret{0};
    const float val{.0f};
    float* _aidl_return = &ret;
    EXPECT_FALSE(mDisplayControl.setSaturation(val).isOk());
    EXPECT_FALSE(mDisplayControl.getSaturation(_aidl_return).isOk());
}

TEST_F(DisplayControlTest, InvalidDisplayControl_getSaturation)
{
    mDisplayControl.setDisplayControl(mMockIDisplayControl);
    float ret{0};
    float* _aidl_return = &ret;
    ON_CALL((*mMockIDisplayControl), getSaturation(_)).WillByDefault(Return(false));
    EXPECT_FALSE(mDisplayControl.getSaturation(_aidl_return).isOk());
}

TEST_F(DisplayControlTest, InvalidDisplayControl_setSaturation_QualitySettings)
{
    mDisplayControl.setDisplayControl(mMockIDisplayControl);
    const float saturation{450.0f};
    ON_CALL(mMockIQualitySettings, setSaturation(_)).WillByDefault(Return(false));
    EXPECT_FALSE(mDisplayControl.setSaturation(saturation).isOk());
}

TEST_F(DisplayControlTest, InvalidDisplayControl_setSaturation)
{
    mDisplayControl.setDisplayControl(mMockIDisplayControl);
    const float saturation{460.0f};
    ON_CALL(mMockIQualitySettings, setSaturation(_)).WillByDefault(Return(true));
    ON_CALL((*mMockIDisplayControl), setSaturation(_)).WillByDefault(Return(false));
    EXPECT_FALSE(mDisplayControl.setSaturation(saturation).isOk());
}

TEST_F(DisplayControlTest, ValidDisplayControl_setSaturation_getSaturation)
{
    configureValidCases();
    float ret{0};
    float* _aidl_return = &ret;
    const float saturation{.75f};
    ON_CALL(mMockIQualitySettings, setSaturation(_)).WillByDefault(Return(true));
    EXPECT_CALL(mMockIQualitySettings, setSaturation(_)).Times(1);
    EXPECT_TRUE(mDisplayControl.setSaturation(saturation).isOk());
    EXPECT_TRUE(mDisplayControl.getSaturation(_aidl_return).isOk());
    EXPECT_FLOAT_EQ(saturation, *_aidl_return);
}

TEST_F(DisplayControlTest, InvalidDisplayControl_setAppear_getAppear)
{
    int32_t ret{0};
    const int32_t val{0};
    int32_t* _aidl_return = &ret;
    EXPECT_FALSE(mDisplayControl.setAppear(val).isOk());
    EXPECT_FALSE(mDisplayControl.getAppear(_aidl_return).isOk());
}

TEST_F(DisplayControlTest, InvalidDisplayControl_getAppear)
{
    mDisplayControl.setDisplayControl(mMockIDisplayControl);
    int32_t ret{0};
    int32_t* _aidl_return = &ret;
    ON_CALL((*mMockIDisplayControl), getAppear(_)).WillByDefault(Return(false));
    EXPECT_FALSE(mDisplayControl.getAppear(_aidl_return).isOk());
}

TEST_F(DisplayControlTest, InvalidDisplayControl_setAppear_ScalingSettings)
{
    mDisplayControl.setDisplayControl(mMockIDisplayControl);
    const int32_t appear{500};
    ON_CALL(*mMockIScalingSettings, setAppear(_)).WillByDefault(Return(false));
    EXPECT_FALSE(mDisplayControl.setAppear(appear).isOk());
}

TEST_F(DisplayControlTest, InvalidDisplayControl_setAppear)
{
    mDisplayControl.setDisplayControl(mMockIDisplayControl);
    const int32_t appear{510};
    ON_CALL(*mMockIScalingSettings, setAppear(_)).WillByDefault(Return(true));
    ON_CALL((*mMockIDisplayControl), setAppear(_)).WillByDefault(Return(false));
    EXPECT_FALSE(mDisplayControl.setAppear(appear).isOk());
}

TEST_F(DisplayControlTest, ValidDisplayControl_setAppear_getAppear)
{
    configureValidCases();
    int32_t ret{0};
    int32_t* _aidl_return = &ret;
    const int32_t appear{12345};
    ON_CALL(*mMockIScalingSettings, setAppear(_)).WillByDefault(Return(true));
    EXPECT_CALL(*mMockIScalingSettings, setAppear(_)).Times(1);
    EXPECT_TRUE(mDisplayControl.setAppear(appear).isOk());
    EXPECT_TRUE(mDisplayControl.getAppear(_aidl_return).isOk());
    EXPECT_EQ(appear, *_aidl_return);
}

TEST_F(DisplayControlTest, InvalidDisplayControl_setScaling_getScaling)
{
    int32_t ret{0};
    const int32_t val{0};
    int32_t* _aidl_return = &ret;
    EXPECT_FALSE(mDisplayControl.setScaling(val).isOk());
    EXPECT_FALSE(mDisplayControl.getScaling(_aidl_return).isOk());
}

TEST_F(DisplayControlTest, InvalidDisplayControl_getScaling)
{
    mDisplayControl.setDisplayControl(mMockIDisplayControl);
    int32_t ret{0};
    int32_t* _aidl_return = &ret;
    ON_CALL((*mMockIDisplayControl), getScaling(_)).WillByDefault(Return(false));
    EXPECT_FALSE(mDisplayControl.getScaling(_aidl_return).isOk());
}

TEST_F(DisplayControlTest, InvalidDisplayControl_setScaling_ScalingSettings)
{
    mDisplayControl.setDisplayControl(mMockIDisplayControl);
    const int32_t scaling{550};
    ON_CALL(*mMockIScalingSettings, setScaling(_)).WillByDefault(Return(false));
    EXPECT_FALSE(mDisplayControl.setScaling(scaling).isOk());
}

TEST_F(DisplayControlTest, InvalidDisplayControl_setScaling)
{
    mDisplayControl.setDisplayControl(mMockIDisplayControl);
    const int32_t scaling{560};
    ON_CALL(*mMockIScalingSettings, setScaling(_)).WillByDefault(Return(true));
    ON_CALL((*mMockIDisplayControl), setScaling(_)).WillByDefault(Return(false));
    EXPECT_FALSE(mDisplayControl.setScaling(scaling).isOk());
}

TEST_F(DisplayControlTest, ValidDisplayControl_setScaling_getScaling)
{
    configureValidCases();
    int32_t ret{0};
    int32_t* _aidl_return = &ret;
    const int32_t scaling{12345};
    ON_CALL(*mMockIScalingSettings, setScaling(_)).WillByDefault(Return(true));
    EXPECT_CALL(*mMockIScalingSettings, setScaling(_)).Times(1);
    EXPECT_TRUE(mDisplayControl.setScaling(scaling).isOk());
    EXPECT_TRUE(mDisplayControl.getScaling(_aidl_return).isOk());
    EXPECT_EQ(scaling, *_aidl_return);
}

TEST_F(DisplayControlTest, InvalidDisplayControl_setDisplayControl)
{
    std::shared_ptr<IDisplayControl> displayControl{nullptr};
    DefaultValue<bool>::Set(true);
    EXPECT_FALSE(mDisplayControl.setDisplayControl(displayControl));
}

TEST_F(DisplayControlTest, InvalidDisplayControl_cloneDisplayControl)
{
    EXPECT_FALSE(mDisplayControl.cloneDisplayControl().get());
}

TEST_F(DisplayControlTest, ValidDisplayControl_cloneDisplayControl)
{
    configureValidCases();

    EXPECT_TRUE(mDisplayControl.cloneDisplayControl().get());
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
