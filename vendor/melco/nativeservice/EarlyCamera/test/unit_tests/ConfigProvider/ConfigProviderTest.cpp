/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider/ConfigProvider.h"
#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::earlycamera {

class ConfigProviderTest : public ::testing::Test {
protected:
    ConfigProvider mConfigProvider;
};

TEST_F(ConfigProviderTest, setup_FFC_camera)
{
    std::string cmdLine(
        "ffc,none,none,none,1024,767,0,0,2,1,10,11,12,13,0,0,0,0,"
        "18,19,20,21,0,0,0,0,26,27,28,29,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,"
        " ");

    mConfigProvider.readCmdLine(cmdLine);

    EXPECT_EQ(mConfigProvider.getCameraType(), ECamType::FFC);

    EXPECT_EQ(mConfigProvider.getCameraResolution().width, 1024);
    EXPECT_EQ(mConfigProvider.getCameraResolution().height, 767);

    EXPECT_EQ(mConfigProvider.getClipping().clippingtop, 10);
    EXPECT_EQ(mConfigProvider.getClipping().clippingbottom, 11);
    EXPECT_EQ(mConfigProvider.getClipping().clippingleft, 12);
    EXPECT_EQ(mConfigProvider.getClipping().clippingright, 13);

    EXPECT_EQ(mConfigProvider.getDisplayAdj().clippingtop, 26);
    EXPECT_EQ(mConfigProvider.getDisplayAdj().clippingbottom, 27);
    EXPECT_EQ(mConfigProvider.getDisplayAdj().clippingleft, 28);
    EXPECT_EQ(mConfigProvider.getDisplayAdj().clippingright, 29);

    EXPECT_EQ(mConfigProvider.getResizeMode(), EResizeMode::KeepAspectRatio);
}

TEST_F(ConfigProviderTest, setup_none_camera)
{
    std::string cmdLine(
        "none,none,none,none,1024,767,0,0,2,1,10,11,12,13,0,0,0,0,"
        "18,19,20,21,0,0,0,0,26,27,28,29,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,"
        " ");

    mConfigProvider.readCmdLine(cmdLine);

    EXPECT_EQ(mConfigProvider.getCameraType(), ECamType::NOCAM);

    EXPECT_EQ(mConfigProvider.getCameraResolution().width, 0);
    EXPECT_EQ(mConfigProvider.getCameraResolution().height, 0);

    EXPECT_EQ(mConfigProvider.getClipping().clippingtop, 0);
    EXPECT_EQ(mConfigProvider.getClipping().clippingbottom, 0);
    EXPECT_EQ(mConfigProvider.getClipping().clippingleft, 0);
    EXPECT_EQ(mConfigProvider.getClipping().clippingright, 0);

    EXPECT_EQ(mConfigProvider.getDisplayAdj().clippingtop, 0);
    EXPECT_EQ(mConfigProvider.getDisplayAdj().clippingbottom, 0);
    EXPECT_EQ(mConfigProvider.getDisplayAdj().clippingleft, 0);
    EXPECT_EQ(mConfigProvider.getDisplayAdj().clippingright, 0);

    EXPECT_EQ(mConfigProvider.getResizeMode(), EResizeMode::KeepAspectRatio);
}

}  // namespace com::mitsubishielectric::ahu::earlycamera
