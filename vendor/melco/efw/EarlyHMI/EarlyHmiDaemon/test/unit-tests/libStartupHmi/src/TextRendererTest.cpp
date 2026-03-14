/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TextRenderer.h"
#include "AssetProvider.h"
#include "MockFreetype.h"
#include "MockHarfbuzz.h"
#include "MockIFileSystemProvider.h"
#include "UTF8Utils.h"
#include <ImageInfo.h>
#include <TextProperties.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace test {

using earlyhmi::lib::AssetProvider;
using earlyhmi::lib::ImageInfo;
using earlyhmi::lib::MockFileSystemHolder;
using earlyhmi::lib::MockIFileSystemProvider;
using earlyhmi::lib::TextProperties;
using earlyhmi::lib::TextRenderer;
using earlyhmi::test::MockFreetypeHolder;
using earlyhmi::test::MockHarfbuzzHolder;
using ::testing::SetArgReferee;

static const uint32_t SCREEN_WIDTH = 1280;
static const uint32_t SCREEN_HEIGHT = 768;
static const std::string ASSETS_ROOT = "/tmp/font-test";
static const std::string TEXT_FILE = "dummy-text-file";
static const std::string FONT_FILE = "dummy-font-file";
static const std::string TEXT_PATH = ASSETS_ROOT + "/strings/default/default/default/" + TEXT_FILE;
static const std::string FONT_PATH = ASSETS_ROOT + "/fonts/default/default/default/" + FONT_FILE;

static const float TEXT_SIZE = 55;
static const uint32_t COLOR_ARGB = 0;
static const float SPACING = 33;

static const std::string TEXT_JSON =
    "{\"textName\":\"dummy-text-file\",\"fontName\":\"dummy-font-file\",\"fontSize\":55,"
    "\"textColor\":\"0\",\"width\":1280,\"height\":768}";
static const std::string TEXT_JSON_CAPS =
    "{\"textName\":\"dummy-text-file\",\"fontName\":\"dummy-font-file\",\"fontSize\":55,"
    "\"textColor\":\"0\",\"width\":1280,\"height\":768,\"allCaps\":1}";

void initFileSystem(MockIFileSystemProvider& fileSystem)
{
    AssetProvider::getInstance().setBaseDir(ASSETS_ROOT);
    EXPECT_CALL(fileSystem, isFileReadable(_)).WillRepeatedly(Return(false));
    EXPECT_CALL(fileSystem, isFileReadable(FONT_PATH)).WillRepeatedly(Return(true));
    EXPECT_CALL(fileSystem, isFileReadable(TEXT_PATH)).WillRepeatedly(Return(true));
}

TEST(libStartupHMI, testGetRenderedText)
{
    auto backgroudBuffer = new unsigned char[SCREEN_WIDTH * SCREEN_HEIGHT * 4];
    std::string dummyString = "This is a dummy string";
    const char* curChar = dummyString.c_str();
    MockFileSystemHolder fileSystem;
    MockFreetypeHolder freetype;
    MockHarfbuzzHolder harfbuzz;
    initFileSystem(*fileSystem);
    freetype.initNormal(1, 1);
    harfbuzz.initNormal(1, 1);

    EXPECT_CALL(*fileSystem, readString(TEXT_PATH, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(dummyString), Return(true)));

    ImageInfo backgroudInfo(SCREEN_WIDTH, SCREEN_HEIGHT, backgroudBuffer);

    TextProperties properties;
    properties.readFrom(TEXT_JSON);
    auto renderedText = TextRenderer::getRenderedText(backgroudInfo, properties, SPACING);

    ASSERT_EQ(properties.getFontSize(), TEXT_SIZE);
    ASSERT_NE(renderedText->getData(), nullptr);
    ASSERT_EQ(renderedText->getWidth(), SCREEN_WIDTH);
    ASSERT_EQ(renderedText->getHeight(), SCREEN_HEIGHT);
    ASSERT_EQ(harfbuzz.data.lastString, dummyString);
}

TEST(libStartupHMI, testGetRenderedTextAllCaps)
{
    auto backgroudBuffer = new unsigned char[SCREEN_WIDTH * SCREEN_HEIGHT * 4];
    std::string dummyString = "This is a dummy string";
    std::string dummyCaps = "THIS IS A DUMMY STRING";
    MockFileSystemHolder fileSystem;
    MockFreetypeHolder freetype;
    MockHarfbuzzHolder harfbuzz;
    initFileSystem(*fileSystem);
    freetype.initNormal(1, 1);
    harfbuzz.initNormal(1, 1);

    ASSERT_EQ(UTF8Utils::UTF8ToUpper(dummyString), dummyCaps);

    EXPECT_CALL(*fileSystem, readString(TEXT_PATH, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(dummyString), Return(true)));

    ImageInfo backgroudInfo(SCREEN_WIDTH, SCREEN_HEIGHT, backgroudBuffer);

    TextProperties properties;
    properties.readFrom(TEXT_JSON_CAPS);
    auto renderedText = TextRenderer::getRenderedText(backgroudInfo, properties, SPACING);

    ASSERT_EQ(properties.getFontSize(), TEXT_SIZE);
    ASSERT_NE(renderedText->getData(), nullptr);
    ASSERT_EQ(renderedText->getWidth(), SCREEN_WIDTH);
    ASSERT_EQ(renderedText->getHeight(), SCREEN_HEIGHT);
    ASSERT_EQ(harfbuzz.data.lastString, dummyCaps);
}

TEST(libStartupHMI, testGetRenderedTextWOBackground)
{
    std::string dummyString = "This is a dummy string";
    const char* curChar = dummyString.c_str();
    MockFileSystemHolder fileSystem;
    MockFreetypeHolder freetype;
    MockHarfbuzzHolder harfbuzz;
    initFileSystem(*fileSystem);
    freetype.initNormal(1, 1);
    harfbuzz.initNormal(1, 1);

    EXPECT_CALL(*fileSystem, readString(TEXT_PATH, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(dummyString), Return(true)));

    ImageInfo backgroudInfo(SCREEN_WIDTH, SCREEN_HEIGHT, nullptr);

    TextProperties properties;
    properties.readFrom(TEXT_JSON);
    auto renderedText = TextRenderer::getRenderedText(backgroudInfo, properties, SPACING);

    ASSERT_NE(renderedText->getData(), nullptr);
    ASSERT_EQ(renderedText->getWidth(), SCREEN_WIDTH);
    ASSERT_EQ(renderedText->getHeight(), SCREEN_HEIGHT);
    ASSERT_EQ(harfbuzz.data.lastString, dummyString);
}

}  // namespace test
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
