/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "EngineeringMode/EMConfiguration/EMDisplayControl.h"
#include "EngineeringMode/EMConfiguration/EMModelCurrentConfigFactory.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const int appear = 1;
const int scaling = 2;
const int brightness = 3;
const int contrast = 4;
const int hue = 5;
const int saturation = 6;
const int left = 7;
const int right = 8;
const int top = 9;
const int down = 10;
const int x = 11;
const int y = 12;

const int width = 1024;
const int height = 768;

const char name[] = "name";

const int size = 1;
}  // namespace

class EMModelCurrentConfigFactoryTest : public testing::Test {
protected:
    void SetUp() override
    {
        mDisplayControl = createDisplayControl(width, height);
        mCurrentConfigData = {.mDisplayControl = mDisplayControl,
                              .mCameraParams = {height, width, name}};
    }

    EMModelCurrentConfigFactory mConfigFactory;

    std::shared_ptr<IDisplayControl> mDisplayControl;
    CurrentConfigData mCurrentConfigData;

private:
    std::shared_ptr<IDisplayControl> createDisplayControl(int aWidth, int aHeight)
    {
        auto displayControl = std::make_shared<EMDisplayControl>(aWidth, aHeight);
        displayControl->setAppear(appear);
        displayControl->setScaling(scaling);
        displayControl->setBrightness(brightness);
        displayControl->setContrast(contrast);
        displayControl->setHue(hue);
        displayControl->setSaturation(saturation);
        displayControl->setLeft(left);
        displayControl->setRight(right);
        displayControl->setTop(top);
        displayControl->setDown(down);
        displayControl->setStartPositionX(x);
        displayControl->setStartPositionY(y);

        return displayControl;
    }
};

TEST_F(EMModelCurrentConfigFactoryTest, CreateDisplayConfig)
{
    auto displayConfig = mConfigFactory.createCurrentDisplayConfig(mDisplayControl);

    ASSERT_EQ(displayConfig->getDisplayResolutionWidth(), width);
    ASSERT_EQ(displayConfig->getDisplayResolutionHeight(), height);
    ASSERT_EQ(displayConfig->getDisplayControl().lock(), mDisplayControl);
}

TEST_F(EMModelCurrentConfigFactoryTest, CreateDisplayConfigList)
{
    auto displayConfigList = mConfigFactory.createCurrentDisplayConfigList(mCurrentConfigData);

    ASSERT_EQ(displayConfigList->getSize(), size);
    ASSERT_EQ(displayConfigList->getItem(0).lock()->getDisplayResolutionWidth(), width);
    ASSERT_EQ(displayConfigList->getItem(0).lock()->getDisplayResolutionHeight(), height);
    ASSERT_EQ(displayConfigList->getItem(0).lock()->getDisplayControl().lock(), mDisplayControl);
}

TEST_F(EMModelCurrentConfigFactoryTest, CreateCameraConfig)
{
    auto cameraConfig = mConfigFactory.createCurrentCameraConfig(mCurrentConfigData);

    ASSERT_EQ(cameraConfig->getName(), name);
    ASSERT_EQ(cameraConfig->getCameraResolutionWidth(), width);
    ASSERT_EQ(cameraConfig->getCameraResolutionHeight(), height);
    ASSERT_EQ(cameraConfig->getDisplayInfoList().lock()->getSize(), size);
    ASSERT_EQ(
        cameraConfig->getDisplayInfoList().lock()->getItem(0).lock()->getDisplayControl().lock(),
        mDisplayControl);
}

TEST_F(EMModelCurrentConfigFactoryTest, CreateCameraConfigList)
{
    auto cameraConfigList = mConfigFactory.createCurrentCameraConfigList(mCurrentConfigData);

    ASSERT_EQ(cameraConfigList->getSize(), size);
    ASSERT_EQ(cameraConfigList->getItem(0).lock()->getName(), name);
    ASSERT_EQ(cameraConfigList->getItem(0).lock()->getCameraResolutionWidth(), width);
    ASSERT_EQ(cameraConfigList->getItem(0).lock()->getCameraResolutionHeight(), height);
    ASSERT_EQ(cameraConfigList->getItem(0).lock()->getDisplayInfoList().lock()->getSize(), size);
    ASSERT_EQ(cameraConfigList->getItem(0)
                  .lock()
                  ->getDisplayInfoList()
                  .lock()
                  ->getItem(0)
                  .lock()
                  ->getDisplayControl()
                  .lock(),
              mDisplayControl);
}

TEST_F(EMModelCurrentConfigFactoryTest, CreateCameraConfigListNullDisplayControl)
{
    mCurrentConfigData.mDisplayControl = nullptr;
    auto cameraConfigList = mConfigFactory.createCurrentCameraConfigList(mCurrentConfigData);

    ASSERT_EQ(cameraConfigList, nullptr);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
