/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ImageLoader.h"
#include "gmock/gmock.h"
#include <gtest/gtest.h>
#include <png.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

const std::string ASSETS_ROOT = "/tmp/hmiassets";
const std::string IMG_PATH = ASSETS_ROOT + "/images/FIAT/default/default";

static png_struct __png_struct_mock = (png_struct){
    .n = 0,
};
static png_info __png_info_mock = (png_info){
    .n = 1,
};

TEST(libStartupHMI_Platform_Integration, ImageLoaderDestructor)
{
    ImageLoader* imageLoader = new ImageLoader();
    delete imageLoader;
}

TEST(libStartupHMI_Platform_Integration, testInitImageInfo)
{
    system(("mkdir -p " + IMG_PATH).c_str());
    system(("touch " + IMG_PATH + "/acceptButtonPush.png").c_str());

    __png_structp_mock_set(&__png_struct_mock);
    __png_infop_mock_set(&__png_info_mock);

    std::shared_ptr<ImageLoader> imageLoader = std::make_shared<ImageLoader>();

    std::unique_ptr<ImageInfo> imageInfo =
        imageLoader->getImageInfo((IMG_PATH + "/acceptButtonPush.png").c_str());

    ASSERT_TRUE(imageInfo);

    system(("rm -rf " + ASSETS_ROOT).c_str());
}

TEST(libStartupHMI_Platform_Integration, testInitImageInfoLongjmp)
{
    system(("mkdir -p " + IMG_PATH).c_str());
    system(("touch " + IMG_PATH + "/acceptButtonPush.png").c_str());

    __png_structp_mock_set(&__png_struct_mock);
    __png_infop_mock_set(&__png_info_mock);
    __png_longjmp_mode_set(true);

    std::shared_ptr<ImageLoader> imageLoader = std::make_shared<ImageLoader>();

    std::unique_ptr<ImageInfo> imageInfo =
        imageLoader->getImageInfo((IMG_PATH + "/acceptButtonPush.png").c_str());

    ASSERT_FALSE(imageInfo);

    __png_mock_reset();
    system(("rm -rf " + ASSETS_ROOT).c_str());
}

TEST(libStartupHMI_Platform_Integration, testInitImageInfoSizeAndColor)
{
    system(("mkdir -p " + IMG_PATH).c_str());
    system(("touch " + IMG_PATH + "/acceptButtonPush.png").c_str());

    __png_structp_mock_set(&__png_struct_mock);
    __png_infop_mock_set(&__png_info_mock);
    __png_image_width_mock_set(20);
    __png_image_height_mock_set(20);
    __png_color_type_mock_set(PNG_COLOR_TYPE_PALETTE);
    __png_bit_depth_mock_set(16);
    __png_valid_mock_set(true);

    std::shared_ptr<ImageLoader> imageLoader = std::make_shared<ImageLoader>();

    std::unique_ptr<ImageInfo> imageInfo =
        imageLoader->getImageInfo((IMG_PATH + "/acceptButtonPush.png").c_str());
    ASSERT_TRUE(imageInfo);

    __png_bit_depth_mock_set(5);
    __png_color_type_mock_set(PNG_COLOR_TYPE_RGB);
    imageInfo = imageLoader->getImageInfo((IMG_PATH + "/acceptButtonPush.png").c_str());
    ASSERT_TRUE(imageInfo);

    __png_color_type_mock_set(PNG_COLOR_TYPE_GRAY_ALPHA);
    imageInfo = imageLoader->getImageInfo((IMG_PATH + "/acceptButtonPush.png").c_str());
    ASSERT_TRUE(imageInfo);

    __png_color_type_mock_set(PNG_COLOR_TYPE_GRAY);
    imageInfo = imageLoader->getImageInfo((IMG_PATH + "/acceptButtonPush.png").c_str());
    ASSERT_TRUE(imageInfo);

    __png_bit_depth_mock_set(16);
    imageInfo = imageLoader->getImageInfo((IMG_PATH + "/acceptButtonPush.png").c_str());
    ASSERT_TRUE(imageInfo);

    system(("rm -rf " + ASSETS_ROOT).c_str());
}

TEST(libStartupHMI_Platform_Integration, testInitImageInfoWrongPath)
{
    std::shared_ptr<ImageLoader> imageLoader = std::make_shared<ImageLoader>();
    std::unique_ptr<ImageInfo> imageInfo = imageLoader->getImageInfo("nowhere.png");
    ASSERT_FALSE(imageInfo);
}

TEST(libStartupHMI_Platform_Integration, testInitNullData)
{
    system(("mkdir -p " + IMG_PATH).c_str());
    system(("touch " + IMG_PATH + "/acceptButtonPush.png").c_str());

    std::shared_ptr<ImageLoader> imageLoader = std::make_shared<ImageLoader>();

    __png_mock_reset();
    std::unique_ptr<ImageInfo> imageInfo =
        imageLoader->getImageInfo((IMG_PATH + "/acceptButtonPush.png").c_str());
    ASSERT_FALSE(imageInfo);

    __png_structp_mock_set(&__png_struct_mock);
    imageInfo = imageLoader->getImageInfo((IMG_PATH + "/acceptButtonPush.png").c_str());
    ASSERT_FALSE(imageInfo);

    system(("rm -rf " + ASSETS_ROOT).c_str());
}

TEST(libStartupHMI_Platform_Integration, testFailedFileClose)
{
    system(("mkdir -p " + IMG_PATH).c_str());
    system(("touch " + IMG_PATH + "/acceptButtonPush.png").c_str());

    std::shared_ptr<ImageLoader> imageLoader = std::make_shared<ImageLoader>();

    __png_mock_reset();
    __png_structp_mock_set(&__png_struct_mock);
    __png_infop_mock_set(&__png_info_mock);
    __png_failed_read_mode_set(true);

    std::unique_ptr<ImageInfo> imageInfo =
        imageLoader->getImageInfo((IMG_PATH + "/acceptButtonPush.png").c_str());

    ASSERT_TRUE(imageInfo);

    system(("rm -rf " + ASSETS_ROOT).c_str());
}

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
