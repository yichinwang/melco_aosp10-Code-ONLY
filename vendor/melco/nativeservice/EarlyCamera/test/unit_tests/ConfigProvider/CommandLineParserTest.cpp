/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider/CommandLineParser.h"
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

class CommandLineParserTest : public ::testing::Test {
protected:
    CommandLineParser mCommandLineParser;
};

TEST_F(CommandLineParserTest, setup_empty_config)
{
    std::string cmdLine(
        "cam_sensor_serdes_dev.medevinfo=none,none,none,none,0,0,0,0,0,0,0,0,0,0,0");
    auto result = mCommandLineParser.parseCommandLine(cmdLine);

    EXPECT_EQ(result[CAMERA_TYPE_POS], static_cast<uint16_t>(ECamType::NOCAM));

    EXPECT_EQ(result[RESOLUTION_WIDTH_DATA_POS], 0);
    EXPECT_EQ(result[RESOLUTION_HEIGHT_DATA_POS], 0);

    EXPECT_EQ(result[CLIPPING_TOP_DATA_POS], 0);
    EXPECT_EQ(result[CLIPPING_BOTTOM_DATA_POS], 0);
    EXPECT_EQ(result[CLIPPING_LEFT_DATA_POS], 0);
    EXPECT_EQ(result[CLIPPING_RIGHT_DATA_POS], 0);
}

TEST_F(CommandLineParserTest, setup_too_long_data)
{
    std::string cmdLine(
        "cam_sensor_serdes_dev.medevinfo=none,none,none,none,0,0,0,0,0,0,0,0,0,0,0,"
        "0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,"
        "0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,"
        "0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,"
        "0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,"
        "0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,"
        "0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,"
        "0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,"
        "0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,"
        "0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,"
        "0,0,0,0,0,0,0,0,0,0");
    auto result = mCommandLineParser.parseCommandLine(cmdLine);

    EXPECT_EQ(result[CAMERA_TYPE_POS], static_cast<uint16_t>(ECamType::NOCAM));

    EXPECT_EQ(result[RESOLUTION_WIDTH_DATA_POS], 0);
    EXPECT_EQ(result[RESOLUTION_HEIGHT_DATA_POS], 0);

    EXPECT_EQ(result[CLIPPING_TOP_DATA_POS], 0);
    EXPECT_EQ(result[CLIPPING_BOTTOM_DATA_POS], 0);
    EXPECT_EQ(result[CLIPPING_LEFT_DATA_POS], 0);
    EXPECT_EQ(result[CLIPPING_RIGHT_DATA_POS], 0);
}

TEST_F(CommandLineParserTest, setup_empty_string)
{
    std::string cmdLine("");
    auto result = mCommandLineParser.parseCommandLine(cmdLine);

    EXPECT_EQ(result[CAMERA_TYPE_POS], static_cast<uint16_t>(ECamType::NOCAM));

    EXPECT_EQ(result[RESOLUTION_WIDTH_DATA_POS], 0);
    EXPECT_EQ(result[RESOLUTION_HEIGHT_DATA_POS], 0);

    EXPECT_EQ(result[CLIPPING_TOP_DATA_POS], 0);
    EXPECT_EQ(result[CLIPPING_BOTTOM_DATA_POS], 0);
    EXPECT_EQ(result[CLIPPING_LEFT_DATA_POS], 0);
    EXPECT_EQ(result[CLIPPING_RIGHT_DATA_POS], 0);
}

TEST_F(CommandLineParserTest, setup_string_without_medevinfo)
{
    std::string cmdLine(
        "rcupdate.rcu_expedited=1 rcu_nocbs=0-7 console=ttyMSM0,115200n8 androidboot.hardware=qcom "
        "androidboot.console=ttyMSM0 androidboot.memcg=1 lpm_levels.sleep_disabled=1 "
        "video=vfb:640x400,bpp=32,memsize=3072000 msm_rtb.filter=0x237 service_locator.enable=1 "
        "swiotlb=2048 firmware_class.path=/vendor/firmware_mnt/image "
        "earlycon=msm_geni_serial,0x880000 androidboot.recover_usb=1 "
        "androidboot.usbcontroller=a600000.dwc3 hibernate=nocompress noswap_randomize quiet "
        "log_buf_len=1M androidboot.selinux=enforcing buildvariant=userdebug "
        "androidboot.verifiedbootstate=orange androidboot.keymaster=1 "
        "early_userspace=PARTUUID=f975ecd9-22a1-b664-af1c-33f9f8d350a3 "
        "androidboot.vbmeta.device=PARTUUID=e7016f3a-f2de-7601-e962-cf6380cd8dbf "
        "androidboot.vbmeta.avb_version=1.0 androidboot.vbmeta.device_state=unlocked "
        "androidboot.vbmeta.hash_alg=sha256 androidboot.vbmeta.size=6208 "
        "androidboot.vbmeta.digest="
        "f29fd8450afcd7de09dd520af106fee21c9fcd480e041f72d363db9558841902 "
        "androidboot.veritymode=disabled androidboot.bootdevice=1d84000.ufshc "
        "androidboot.boot_devices=soc/1d84000.ufshc androidboot.serialno=c5143084 "
        "androidboot.baseband=apq msm_drm.dsi_display0=acsd-1024x768: ");
    auto result = mCommandLineParser.parseCommandLine(cmdLine);

    EXPECT_EQ(result[CAMERA_TYPE_POS], static_cast<uint16_t>(ECamType::NOCAM));

    EXPECT_EQ(result[RESOLUTION_WIDTH_DATA_POS], 0);
    EXPECT_EQ(result[RESOLUTION_HEIGHT_DATA_POS], 0);

    EXPECT_EQ(result[CLIPPING_TOP_DATA_POS], 0);
    EXPECT_EQ(result[CLIPPING_BOTTOM_DATA_POS], 0);
    EXPECT_EQ(result[CLIPPING_LEFT_DATA_POS], 0);
    EXPECT_EQ(result[CLIPPING_RIGHT_DATA_POS], 0);
}

TEST_F(CommandLineParserTest, setup_dummystring)
{
    std::string cmdLine(
        "Lorem ipsum dolor sit amet,=consectetur adipiscing elit, sed do eiusmod tempor=incididunt "
        "ut labore et dolore magna aliqua. Ut enim ad minim veniam, quis=nostrud exercitation "
        "ullamco laboris=nisi, ut, aliquip, ex, ea commodo consequat. Duis aute irure dolor in "
        "reprehenderit in voluptate velit esse=cillum dolore eu fugiat nulla pariatur. Excepteur "
        "sint occaecat cupidatat non proident, sunt in culpa=qui officia deserunt mollit anim id "
        "est laborum.");
    auto result = mCommandLineParser.parseCommandLine(cmdLine);

    EXPECT_EQ(result[CAMERA_TYPE_POS], static_cast<uint16_t>(ECamType::NOCAM));

    EXPECT_EQ(result[RESOLUTION_WIDTH_DATA_POS], 0);
    EXPECT_EQ(result[RESOLUTION_HEIGHT_DATA_POS], 0);

    EXPECT_EQ(result[CLIPPING_TOP_DATA_POS], 0);
    EXPECT_EQ(result[CLIPPING_BOTTOM_DATA_POS], 0);
    EXPECT_EQ(result[CLIPPING_LEFT_DATA_POS], 0);
    EXPECT_EQ(result[CLIPPING_RIGHT_DATA_POS], 0);
}

TEST_F(CommandLineParserTest, setup_config_DRVC)
{
    std::string cmdLine(
        "drvc,none,none,none,1024,767,0,0,2,1,10,11,12,13,0,0,0,0,"
        "18,19,20,21,0,0,0,0,26,27,28,29,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,"
        " ");

    auto result = mCommandLineParser.parseCommandLine(cmdLine);

    EXPECT_EQ(result[CAMERA_TYPE_POS], static_cast<uint16_t>(ECamType::DRVC));

    EXPECT_EQ(result[RESOLUTION_WIDTH_DATA_POS], 1024);
    EXPECT_EQ(result[RESOLUTION_HEIGHT_DATA_POS], 767);

    EXPECT_EQ(result[CLIPPING_TOP_DATA_POS], 10);
    EXPECT_EQ(result[CLIPPING_BOTTOM_DATA_POS], 11);
    EXPECT_EQ(result[CLIPPING_LEFT_DATA_POS], 12);
    EXPECT_EQ(result[CLIPPING_RIGHT_DATA_POS], 13);

    EXPECT_EQ(result[DISPLAY_ADJ_TOP_DATA_POS], 26);
    EXPECT_EQ(result[DISPLAY_ADJ_BOTTOM_DATA_POS], 27);
    EXPECT_EQ(result[DISPLAY_ADJ_LEFT_DATA_POS], 28);
    EXPECT_EQ(result[DISPLAY_ADJ_RIGHT_DATA_POS], 29);
}

TEST_F(CommandLineParserTest, setup_config_DRVC_NOCOMMA)
{
    std::string cmdLine("drvc,none,none,none,1024,767,0,0,2,1,10,11,12,13,0,0,0,0,"
                        "18,19,20,21,0,0,0,0,26,27,28,29,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,"
                        "0,0,0,0,0,0,0,0");

    auto result = mCommandLineParser.parseCommandLine(cmdLine);

    EXPECT_EQ(result[CAMERA_TYPE_POS], static_cast<uint16_t>(ECamType::DRVC));

    EXPECT_EQ(result[RESOLUTION_WIDTH_DATA_POS], 1024);
    EXPECT_EQ(result[RESOLUTION_HEIGHT_DATA_POS], 767);

    EXPECT_EQ(result[CLIPPING_TOP_DATA_POS], 10);
    EXPECT_EQ(result[CLIPPING_BOTTOM_DATA_POS], 11);
    EXPECT_EQ(result[CLIPPING_LEFT_DATA_POS], 12);
    EXPECT_EQ(result[CLIPPING_RIGHT_DATA_POS], 13);

    EXPECT_EQ(result[DISPLAY_ADJ_TOP_DATA_POS], 26);
    EXPECT_EQ(result[DISPLAY_ADJ_BOTTOM_DATA_POS], 27);
    EXPECT_EQ(result[DISPLAY_ADJ_LEFT_DATA_POS], 28);
    EXPECT_EQ(result[DISPLAY_ADJ_RIGHT_DATA_POS], 29);
}

TEST_F(CommandLineParserTest, setup_config_ARVC)
{
    std::string cmdLine(
        "none,none,arvc,none,1024,767,0,0,2,1,10,11,12,13,0,0,0,0,"
        "18,19,20,21,0,0,0,0,26,27,28,29,0,0,0,0,34,35,36,37,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,"
        "0,0,"
        " ");

    auto result = mCommandLineParser.parseCommandLine(cmdLine);

    EXPECT_EQ(result[CAMERA_TYPE_POS], static_cast<uint16_t>(ECamType::ARVC));

    EXPECT_EQ(result[RESOLUTION_WIDTH_DATA_POS], 1024);
    EXPECT_EQ(result[RESOLUTION_HEIGHT_DATA_POS], 767);

    EXPECT_EQ(result[CLIPPING_TOP_DATA_POS], 18);
    EXPECT_EQ(result[CLIPPING_BOTTOM_DATA_POS], 19);
    EXPECT_EQ(result[CLIPPING_LEFT_DATA_POS], 20);
    EXPECT_EQ(result[CLIPPING_RIGHT_DATA_POS], 21);

    EXPECT_EQ(result[DISPLAY_ADJ_TOP_DATA_POS], 34);
    EXPECT_EQ(result[DISPLAY_ADJ_BOTTOM_DATA_POS], 35);
    EXPECT_EQ(result[DISPLAY_ADJ_LEFT_DATA_POS], 36);
    EXPECT_EQ(result[DISPLAY_ADJ_RIGHT_DATA_POS], 37);
}
TEST_F(CommandLineParserTest, setup_config_SVC)
{
    std::string cmdLine("svc,none,t-svc,aux,1024,768,0,0,2,1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,"
                        "0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,");

    auto result = mCommandLineParser.parseCommandLine(cmdLine);

    EXPECT_EQ(result[CAMERA_TYPE_POS], static_cast<uint16_t>(ECamType::SVC));

    EXPECT_EQ(result[RESOLUTION_WIDTH_DATA_POS], 1024);
    EXPECT_EQ(result[RESOLUTION_HEIGHT_DATA_POS], 768);

    EXPECT_EQ(result[CLIPPING_TOP_DATA_POS], 0);
    EXPECT_EQ(result[CLIPPING_BOTTOM_DATA_POS], 0);
    EXPECT_EQ(result[CLIPPING_LEFT_DATA_POS], 0);
    EXPECT_EQ(result[CLIPPING_RIGHT_DATA_POS], 0);
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
