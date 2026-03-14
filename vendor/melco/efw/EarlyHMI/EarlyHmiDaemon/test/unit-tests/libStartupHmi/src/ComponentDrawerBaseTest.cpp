/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <ComponentDrawerEGL.h>
#include <ImageComponent.h>
#include <gtest/gtest.h>
#include <png.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

const std::string ASSETS_ROOT = "/tmp/hmiassets";

static png_struct __png_struct_mock = (png_struct){
    .n = 0,
};
static png_info __png_info_mock = (png_info){
    .n = 1,
};

TEST(libStartupHMI_Platform_Integration, ComponentDrawerBaseInitialize)
{
    AssetProvider::getInstance().setBaseDir(ASSETS_ROOT);
    system(("mkdir -p " + ASSETS_ROOT + "/images/FIAT/default/default").c_str());
    system(("touch " + ASSETS_ROOT + "/images/FIAT/default/default/ImagePath").c_str());

    __png_structp_mock_set(&__png_struct_mock);
    __png_infop_mock_set(&__png_info_mock);

    glMock::resetCounters();
    //    SkData::setMakeFromFileNameReturn(SkData::build(nullptr, 0, nullptr, nullptr));

    std::shared_ptr<ImageComponent> imageComponent =
        std::make_shared<ImageComponent>(1, 0, 0, true, "ImagePath");
    std::shared_ptr<ImageLoader> imageLoader = std::make_shared<ImageLoader>();
    std::shared_ptr<ImageDrawerEGL> imageDrawer =
        std::make_shared<ImageDrawerEGL>(imageComponent, 0, 0, imageLoader);

    imageDrawer->initialize();
    EXPECT_EQ(glMock::getGlGenTexturesTimesCalled(), 1);

    // If initialized then will be ignored
    imageDrawer->initialize();
    EXPECT_EQ(glMock::getGlGenTexturesTimesCalled(), 1);

    system(("rm -rf " + ASSETS_ROOT).c_str());
}

TEST(libStartupHMI_Platform_Integration, ComponentDrawerBaseInitializeInvisible)
{
    AssetProvider::getInstance().setBaseDir(ASSETS_ROOT);
    system(("mkdir -p " + ASSETS_ROOT + "/images/FIAT/default/default").c_str());
    system(("touch " + ASSETS_ROOT + "/images/FIAT/default/default/ImagePath").c_str());

    __png_structp_mock_set(&__png_struct_mock);
    __png_infop_mock_set(&__png_info_mock);

    glMock::resetCounters();
    //    SkData::setMakeFromFileNameReturn(SkData::build(nullptr, 0, nullptr, nullptr));

    std::shared_ptr<ImageComponent> imageComponent =
        std::make_shared<ImageComponent>(1, 0, 0, false, "ImagePath");
    std::shared_ptr<ImageLoader> imageLoader = std::make_shared<ImageLoader>();
    std::shared_ptr<ImageDrawerEGL> imageDrawer =
        std::make_shared<ImageDrawerEGL>(imageComponent, 0, 0, imageLoader);

    imageDrawer->initialize();
    EXPECT_EQ(glMock::getGlGenTexturesTimesCalled(), 0);

    system(("rm -rf " + ASSETS_ROOT).c_str());
}

TEST(libStartupHMI_Platform_Integration, ComponentDrawerBaseDraw)
{
    AssetProvider::getInstance().setBaseDir(ASSETS_ROOT);
    system(("mkdir -p " + ASSETS_ROOT + "/images/FIAT/default/default").c_str());
    system(("touch " + ASSETS_ROOT + "/images/FIAT/default/default/ImagePath").c_str());

    __png_structp_mock_set(&__png_struct_mock);
    __png_infop_mock_set(&__png_info_mock);

    glMock::resetCounters();
    glMock::setGlGenTexturesTextureId(1);
    //    SkData::setMakeFromFileNameReturn(SkData::build(nullptr, 0, nullptr, nullptr));

    std::shared_ptr<ImageComponent> imageComponent =
        std::make_shared<ImageComponent>(1, 0, 0, true, "ImagePath");
    std::shared_ptr<ImageLoader> imageLoader = std::make_shared<ImageLoader>();
    std::shared_ptr<ImageDrawerEGL> imageDrawer =
        std::make_shared<ImageDrawerEGL>(imageComponent, 0, 0, imageLoader);

    imageDrawer->draw();
    EXPECT_EQ(glMock::getGlGenTexturesTimesCalled(), 1);
    EXPECT_EQ(glMock::getGlDrawTexiOESTimesCalled(), 1);

    imageDrawer->draw();
    EXPECT_EQ(glMock::getGlGenTexturesTimesCalled(), 1);
    EXPECT_EQ(glMock::getGlDrawTexiOESTimesCalled(), 2);

    glMock::resetMocks();

    system(("rm -rf " + ASSETS_ROOT).c_str());
}

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
