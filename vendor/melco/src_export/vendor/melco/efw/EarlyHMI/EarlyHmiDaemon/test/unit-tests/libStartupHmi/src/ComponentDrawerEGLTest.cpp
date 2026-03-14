/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AssetFileCreator.h"
#include <AbstractButton.h>
#include <ColorLayerComponent.h>
#include <ComponentDrawerEGL.h>
#include <GLES/glext.h>
#include <ImageComponent.h>
#include <MockFreetype.h>
#include <MockHarfbuzz.h>
#include <MockIFileSystemProvider.h>
#include <TextButton.h>
#include <png.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

using earlyhmi::lib::MockFileSystemHolder;
using earlyhmi::lib::MockIFileSystemProvider;
using earlyhmi::test::MockFreetypeHolder;
using earlyhmi::test::MockHarfbuzzHolder;

static const std::string ASSETS_ROOT = "/tmp/hmiassets";
static const std::string TEXT_FILE = "dummy-text-file";
static const std::string FONT_FILE = "dummy-font-file";
static const std::string TEXT_PATH = ASSETS_ROOT + "/strings/FIAT/default/default/" + TEXT_FILE;
static const std::string FONT_PATH = ASSETS_ROOT + "/fonts/FIAT/default/default/" + FONT_FILE;
static const std::string IMAGE_PATH = ASSETS_ROOT + "/images/FIAT/default/default/";
static const std::string TEXT_JSON =
    "{\"textName\":\"dummy-text-file\",\"fontName\":\"dummy-font-file\",\"fontSize\":55,"
    "\"textColor\":\"0\",\"width\":1280,\"height\":768}";

static png_struct __png_struct_mock = (png_struct){
    .n = 0,
};
static png_info __png_info_mock = (png_info){
    .n = 1,
};

void initFileSystem(MockIFileSystemProvider& fileSystem)
{
    AssetProvider::getInstance().setBaseDir(ASSETS_ROOT);
    EXPECT_CALL(fileSystem, isFileReadable(_)).WillRepeatedly(Return(false));
    EXPECT_CALL(fileSystem, isFileReadable(FONT_PATH)).WillRepeatedly(Return(true));
    EXPECT_CALL(fileSystem, isFileReadable(TEXT_PATH)).WillRepeatedly(Return(true));
    EXPECT_CALL(fileSystem, isFileReadable(IMAGE_PATH + "ImagePath")).WillRepeatedly(Return(true));
    EXPECT_CALL(fileSystem, isFileReadable(IMAGE_PATH + "PushedImagePath"))
        .WillRepeatedly(Return(true));
}

TEST(libStartupHMI_Platform_Main_DRM, TextDrawerEGLDestructor)
{
    TextProperties properties;
    std::unique_ptr<TextDrawerEGL> drawer = std::make_unique<TextDrawerEGL>(
        std::make_shared<TextComponent>(1, properties, true, 0), 0, 0);
}

TEST(libStartupHMI_Platform_Main_DRM, ImageDrawerEGLDestructor)
{
    std::unique_ptr<ImageDrawerEGL> drawer = std::make_unique<ImageDrawerEGL>(
        std::make_shared<ImageComponent>(1, 0, 0, true, "ImagePath"), 0, 0,
        std::make_shared<ImageLoader>());
}

TEST(libStartupHMI_Platform_Main_DRM, ButtonDrawerEGLDestructor)
{
    std::unique_ptr<ButtonDrawerEGL> drawer = std::make_unique<ButtonDrawerEGL>(
        std::make_shared<AbstractButton>(1, 0, 0, true, "ImagePath", "PushedImagePath"), 0, 0,
        std::make_shared<ImageLoader>());
}

TEST(libStartupHMI_Platform_Main_DRM, ColorLayerDrawerEGLDestructor)
{
    std::unique_ptr<ColorLayerDrawerEGL> drawer = std::make_unique<ColorLayerDrawerEGL>(
        std::make_shared<ColorLayerComponent>(1, 0, 0, true, 0x00000000), 0, 0);
}

TEST(libStartupHMI_Platform_Main_DRM, doInitialize_ButtonBackgroundIsEmpty)
{
    TextProperties properties;

    std::shared_ptr<TextButton> textButton = std::make_shared<TextButton>(
        1, true, "ImagePath", "PushedImagePath", properties, properties);

    std::shared_ptr<ImageLoader> imageLoader = std::make_shared<ImageLoader>();

    std::unique_ptr<TextButtonDrawerEGL> drawer =
        std::make_unique<TextButtonDrawerEGL>(textButton, 0, 0, imageLoader);

    drawer->doInitialize();
}

TEST(libStartupHMI_Platform_Main_DRM, TextButtonDrawerEGLDestructor)
{
    TextProperties properties;

    std::shared_ptr<TextButton> textButton = std::make_shared<TextButton>(
        1, true, "ImagePath", "PushedImagePath", properties, properties);

    std::shared_ptr<ImageLoader> imageLoader = std::make_shared<ImageLoader>();

    std::unique_ptr<TextButtonDrawerEGL> drawer =
        std::make_unique<TextButtonDrawerEGL>(textButton, 0, 0, imageLoader);

    drawer->doInitialize();
}

TEST(libStartupHMI_Platform_Main_DRM, ColorLayerDrawerEglDoDraw)
{
    glMock::resetCounters();
    std::shared_ptr<ColorLayerComponent> component =
        std::make_shared<ColorLayerComponent>(1, 0, 0, true, 0x00000000);
    std::shared_ptr<ColorLayerDrawerEGL> drawer =
        std::make_shared<ColorLayerDrawerEGL>(component, 0, 0);

    drawer->doInitialize();  // nothing to test, empty method

    drawer->doDraw();
    EXPECT_EQ(glMock::getGlClearColorTimesCalled(), 1);
    EXPECT_EQ(glMock::getGlClearTimesCalled(), 1);
}

TEST(libStartupHMI_Platform_Main_DRM, ImageDrawerEGL)
{
    AssetProvider::getInstance().setBaseDir(ASSETS_ROOT);
    system(("mkdir -p " + IMAGE_PATH).c_str());
    system(("touch " + IMAGE_PATH + "ImagePath").c_str());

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

    imageDrawer->doInitialize();
    EXPECT_EQ(glMock::getGlGenTexturesTimesCalled(), 1);

    imageDrawer->doDraw();
    EXPECT_EQ(glMock::getGlDrawTexiOESTimesCalled(), 1);

    glMock::resetMocks();
    system(("rm -rf " + ASSETS_ROOT).c_str());
}

TEST(libStartupHMI_Platform_Main_DRM, ButtonDrawerEGL)
{
    AssetProvider::getInstance().setBaseDir(ASSETS_ROOT);
    system(("mkdir -p " + IMAGE_PATH).c_str());
    system(("touch " + IMAGE_PATH + "ImagePath").c_str());
    system(("touch " + IMAGE_PATH + "PushedImagePath").c_str());

    __png_structp_mock_set(&__png_struct_mock);
    __png_infop_mock_set(&__png_info_mock);

    glMock::resetCounters();
    glMock::setGlGenTexturesTextureId(1);
    //    SkData::setMakeFromFileNameReturn(SkData::build(nullptr, 0, nullptr, nullptr));

    std::shared_ptr<AbstractButton> abstractButton =
        std::make_shared<AbstractButton>(1, 0, 0, true, "ImagePath", "PushedImagePath");
    std::shared_ptr<ImageLoader> imageLoader = std::make_shared<ImageLoader>();
    std::shared_ptr<ButtonDrawerEGL> buttonDrawer =
        std::make_shared<ButtonDrawerEGL>(abstractButton, 0, 0, imageLoader);

    buttonDrawer->doInitialize();
    EXPECT_EQ(glMock::getGlGenTexturesTimesCalled(), 2);

    buttonDrawer->doDraw();
    EXPECT_EQ(glMock::getGlDrawTexiOESTimesCalled(), 1);

    abstractButton->setPressedState(true);
    buttonDrawer->doDraw();
    EXPECT_EQ(glMock::getGlDrawTexiOESTimesCalled(), 2);

    glMock::resetMocks();
    system(("rm -rf " + ASSETS_ROOT).c_str());
}

TEST(libStartupHMI_Platform_Main_DRM, TextDrawerEGLImageInfoNotNull)
{
    std::string dummyString = "This is a dummy string";
    MockFileSystemHolder fileSystem;
    MockFreetypeHolder freetype;
    MockHarfbuzzHolder harfbuzz;
    initFileSystem(*fileSystem);
    freetype.initNormal(1, 1);
    harfbuzz.initNormal(1, 1);

    EXPECT_CALL(*fileSystem, readString(TEXT_PATH, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(dummyString), Return(true)));

    TextProperties properties;
    properties.readFrom(TEXT_JSON);
    std::shared_ptr<TextComponent> textComp =
        std::make_shared<TextComponent>(1, properties, true, 0);
    std::shared_ptr<TextDrawerEGL> textDrawer = std::make_shared<TextDrawerEGL>(textComp, 0, 0);

    glMock::resetCounters();

    textDrawer->doInitialize();
    EXPECT_EQ(glMock::getGlGenTexturesTimesCalled(), 1);

    textDrawer->doDraw();
    EXPECT_EQ(glMock::getGlDrawTexiOESTimesCalled(), 0);
}

TEST(libStartupHMI_Platform_Main_DRM, ImageDrawerEGLImageInfoNullptr)
{
    glMock::resetCounters();

    std::shared_ptr<ImageComponent> imageComponent =
        std::make_shared<ImageComponent>(1, 0, 0, true, "ImagePath");
    std::shared_ptr<ImageLoader> imageLoader = std::make_shared<ImageLoader>();
    std::shared_ptr<ImageDrawerEGL> imageDrawer =
        std::make_shared<ImageDrawerEGL>(imageComponent, 0, 0, imageLoader);

    imageDrawer->doInitialize();
    EXPECT_EQ(glMock::getGlGenTexturesTimesCalled(), 0);
}

TEST(libStartupHMI_Platform_Main_DRM, ImageDrawerEGLDrawInvisibleImage)
{
    AssetProvider::getInstance().setBaseDir(ASSETS_ROOT);

    system(("mkdir -p " + IMAGE_PATH).c_str());
    system(("touch " + IMAGE_PATH + "ImagePath").c_str());
    system(("touch " + IMAGE_PATH + "PushedImagePath").c_str());

    __png_structp_mock_set(&__png_struct_mock);
    __png_infop_mock_set(&__png_info_mock);

    glMock::resetCounters();

    std::shared_ptr<ImageComponent> imageComponent =
        std::make_shared<ImageComponent>(1, 0, 0, false, "ImagePath");
    std::shared_ptr<ImageLoader> imageLoader = std::make_shared<ImageLoader>();
    std::shared_ptr<ImageDrawerEGL> imageDrawer =
        std::make_shared<ImageDrawerEGL>(imageComponent, 0, 0, imageLoader);

    imageDrawer->doInitialize();
    EXPECT_EQ(glMock::getGlGenTexturesTimesCalled(), 1);

    imageDrawer->doDraw();
    EXPECT_EQ(glMock::getGlDrawTexiOESTimesCalled(), 0);

    system(("rm -rf " + ASSETS_ROOT).c_str());
}

TEST(libStartupHMI_Platform_Main_DRM, ImageDrawerEGLDrawOnDefaultTextureId)
{
    glMock::resetCounters();

    std::shared_ptr<ImageComponent> imageComponent =
        std::make_shared<ImageComponent>(1, 0, 0, true, "ImagePath");
    std::shared_ptr<ImageLoader> imageLoader = std::make_shared<ImageLoader>();
    std::shared_ptr<ImageDrawerEGL> imageDrawer =
        std::make_shared<ImageDrawerEGL>(imageComponent, 0, 0, imageLoader);

    imageDrawer->doDraw();
    EXPECT_EQ(glMock::getGlDrawTexiOESTimesCalled(), 0);

    glMock::resetMocks();
    system(("rm -rf " + ASSETS_ROOT).c_str());
}

TEST(libStartupHMI_Platform_Main_DRM, TextButtonDrawerEGL)
{
    AssetProvider::getInstance().setBaseDir(ASSETS_ROOT);
    std::string dummyString = "This is a dummy string";
    MockFileSystemHolder fileSystem;
    MockFreetypeHolder freetype;
    MockHarfbuzzHolder harfbuzz;
    initFileSystem(*fileSystem);
    freetype.initNormal(2, 2);
    harfbuzz.initNormal(2, 2);

    EXPECT_CALL(*fileSystem, readString(TEXT_PATH, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(dummyString), Return(true)));

    system(("mkdir -p " + IMAGE_PATH).c_str());
    system(("touch " + IMAGE_PATH + "ImagePath").c_str());
    system(("touch " + IMAGE_PATH + "PushedImagePath").c_str());

    __png_structp_mock_set(&__png_struct_mock);
    __png_infop_mock_set(&__png_info_mock);

    glMock::resetCounters();
    glMock::setGlGenTexturesTextureId(1);

    TextProperties properties;
    properties.readFrom(TEXT_JSON);
    std::shared_ptr<TextButton> textButton = std::make_shared<TextButton>(
        1, true, "ImagePath", "PushedImagePath", properties, properties);

    std::shared_ptr<ImageLoader> imageLoader = std::make_shared<ImageLoader>();
    std::shared_ptr<TextButtonDrawerEGL> buttonDrawer =
        std::make_shared<TextButtonDrawerEGL>(textButton, 0, 0, imageLoader);

    buttonDrawer->doInitialize();
    EXPECT_EQ(glMock::getGlGenTexturesTimesCalled(), 2);

    buttonDrawer->doDraw();
    EXPECT_EQ(glMock::getGlDrawTexiOESTimesCalled(), 1);

    textButton->setPressedState(true);
    buttonDrawer->doDraw();
    EXPECT_EQ(glMock::getGlDrawTexiOESTimesCalled(), 2);

    glMock::resetMocks();

    system(("rm -rf " + ASSETS_ROOT).c_str());
}

TEST(libStartupHMI_Platform_Main_DRM, TextButtonDrawerEGLNoImages)
{
    SimpleMockFSHolder fileSystem;
    AssetProvider::getInstance().setBaseDir(ASSETS_ROOT);

    __png_structp_mock_set(&__png_struct_mock);
    __png_infop_mock_set(&__png_info_mock);

    glMock::resetCounters();
    glMock::setGlGenTexturesTextureId(1);

    TextProperties properties;
    std::shared_ptr<TextButton> textButton = std::make_shared<TextButton>(
        1, true, "ImagePath", "PushedImagePath", properties, properties);

    std::shared_ptr<ImageLoader> imageLoader = std::make_shared<ImageLoader>();
    std::shared_ptr<TextButtonDrawerEGL> buttonDrawer =
        std::make_shared<TextButtonDrawerEGL>(textButton, 0, 0, imageLoader);

    buttonDrawer->doInitialize();
    EXPECT_EQ(glMock::getGlGenTexturesTimesCalled(), 0);

    glMock::resetMocks();
}

TEST(libStartupHMI_Platform_Main_DRM, TextButtonDrawerEGL_ButtonBackgroundWithoutImage)
{
    AssetProvider::getInstance().setBaseDir(ASSETS_ROOT);
    std::string dummyString = "This is a dummy string";
    MockFileSystemHolder fileSystem;
    initFileSystem(*fileSystem);

    EXPECT_CALL(*fileSystem, readString(TEXT_PATH, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(dummyString), Return(true)));

    system(("mkdir -p " + IMAGE_PATH).c_str());
    system(("touch " + IMAGE_PATH + "PushedImagePath").c_str());

    glMock::resetCounters();
    glMock::setGlGenTexturesTextureId(1);

    TextProperties properties;
    properties.readFrom(TEXT_JSON);
    std::shared_ptr<TextButton> textButton = std::make_shared<TextButton>(
        1, true, "ImagePath", "PushedImagePath", properties, properties);

    std::shared_ptr<ImageLoader> imageLoader = std::make_shared<ImageLoader>();
    std::shared_ptr<TextButtonDrawerEGL> buttonDrawer =
        std::make_shared<TextButtonDrawerEGL>(textButton, 0, 0, imageLoader);

    buttonDrawer->doInitialize();
    EXPECT_EQ(glMock::getGlGenTexturesTimesCalled(), 0);

    glMock::resetMocks();
    system(("rm -rf " + ASSETS_ROOT).c_str());
}

TEST(libStartupHMI_Platform_Main_DRM, TextButtonDrawerEGL_ButtonPushedBackgroundWithoutImage)
{
    AssetProvider::getInstance().setBaseDir(ASSETS_ROOT);
    std::string dummyString = "This is a dummy string";
    MockFileSystemHolder fileSystem;
    initFileSystem(*fileSystem);

    EXPECT_CALL(*fileSystem, readString(TEXT_PATH, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(dummyString), Return(true)));

    system(("mkdir -p " + IMAGE_PATH).c_str());
    system(("touch " + IMAGE_PATH + "ImagePath").c_str());

    glMock::resetCounters();
    glMock::setGlGenTexturesTextureId(1);

    TextProperties properties;
    properties.readFrom(TEXT_JSON);
    std::shared_ptr<TextButton> textButton = std::make_shared<TextButton>(
        1, true, "ImagePath", "PushedImagePath", properties, properties);

    std::shared_ptr<ImageLoader> imageLoader = std::make_shared<ImageLoader>();
    std::shared_ptr<TextButtonDrawerEGL> buttonDrawer =
        std::make_shared<TextButtonDrawerEGL>(textButton, 0, 0, imageLoader);

    buttonDrawer->doInitialize();
    EXPECT_EQ(glMock::getGlGenTexturesTimesCalled(), 0);

    glMock::resetMocks();
    system(("rm -rf " + ASSETS_ROOT).c_str());
}

TEST(libStartupHMI_Platform_Main_DRM, TextButtonDrawerEGL_TextButtonIsEmpty)
{
    std::shared_ptr<TextButton> textButton = nullptr;

    std::shared_ptr<ImageLoader> imageLoader = std::make_shared<ImageLoader>();
    std::shared_ptr<TextButtonDrawerEGL> buttonDrawer =
        std::make_shared<TextButtonDrawerEGL>(textButton, 0, 0, imageLoader);

    buttonDrawer->doInitialize();
    EXPECT_EQ(glMock::getGlGenTexturesTimesCalled(), 0);

    glMock::resetMocks();
}

TEST(libStartupHMI_Platform_Main_DRM, TextButtonDrawerEGL_TextButtonInitByAbstractButton)
{
    std::shared_ptr<AbstractButton> abstractButton =
        std::make_shared<AbstractButton>(1, 0, 0, true, "ImagePath", "PushedImagePath");

    std::shared_ptr<ImageLoader> imageLoader = std::make_shared<ImageLoader>();
    std::shared_ptr<TextButtonDrawerEGL> buttonDrawer =
        std::make_shared<TextButtonDrawerEGL>(abstractButton, 0, 0, imageLoader);

    buttonDrawer->doInitialize();
    EXPECT_EQ(glMock::getGlGenTexturesTimesCalled(), 0);

    glMock::resetMocks();
}

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
