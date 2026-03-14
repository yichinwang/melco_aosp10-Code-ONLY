/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TextProperties.h"
#include "AssetProvider.h"
#include <MockIFileSystemProvider.h>
#include <unicode/unistr.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace test {

using earlyhmi::lib::AssetProvider;
using earlyhmi::lib::MockFileSystemHolder;
using earlyhmi::lib::MockIFileSystemProvider;
using earlyhmi::lib::TextProperties;

using ::testing::_;
using ::testing::Return;

static const uint32_t TEXT_X = 7;
static const uint32_t TEXT_Y = 8;
static const uint32_t TEXT_WIDTH = 400;
static const uint32_t TEXT_HEIGHT = 100;
static const uint32_t TEXT_SIZE = 55;
static const uint32_t RTL_SIZE = 44;
static const uint32_t TEXT_COLOR = 0x12345678;
static const uint32_t BG_COLOR = 0x4321;

static const std::string ASSETS_ROOT = "/tmp/font-test";
static const std::string FONT_PATH = ASSETS_ROOT + "/fonts/default/default/default/font";
static const std::string RTL_FONT_PATH = ASSETS_ROOT + "/fonts/default/default/default/rtlfont";

static const std::string TEXT_JSON = "{"
                                     "\"x\":7,\"y\":8,"
                                     "\"width\":400,"
                                     "\"height\":100,"
                                     "\"textName\":\"text\","
                                     "\"fontName\":\"font\","
                                     "\"fontSize\":55,"
                                     "\"rtlFontName\":\"rtlfont\","
                                     "\"rtlFontSize\":44,"
                                     "\"textColor\":\"0x12345678\","
                                     "\"backgroundColor\":\"0x4321\","
                                     "\"allCaps\": 1"
                                     "}";

TEST(libStartupHMI, testTextPropertiesCreate)
{
    MockFileSystemHolder fileSystem;

    AssetProvider::getInstance().setBaseDir(ASSETS_ROOT);
    EXPECT_CALL(*fileSystem, isFileReadable(_)).WillRepeatedly(Return(false));
    EXPECT_CALL(*fileSystem, isFileReadable(FONT_PATH)).WillRepeatedly(Return(true));
    EXPECT_CALL(*fileSystem, isFileReadable(RTL_FONT_PATH)).WillRepeatedly(Return(true));

    TextProperties properties;
    properties.readFrom(TEXT_JSON);

    ASSERT_EQ(properties.getX(), TEXT_X);
    ASSERT_EQ(properties.getY(), TEXT_Y);
    ASSERT_EQ(properties.getWidth(), TEXT_WIDTH);
    ASSERT_EQ(properties.getHeight(), TEXT_HEIGHT);
    ASSERT_EQ(properties.getTextName(), "text");
    ASSERT_EQ(properties.getFontName(), "font");
    ASSERT_EQ(properties.getFontSize(), TEXT_SIZE);
    ASSERT_EQ(properties.getRTLFontName(), "rtlfont");
    ASSERT_EQ(properties.getRTLFontSize(), RTL_SIZE);
    ASSERT_EQ(properties.getTextColor(), TEXT_COLOR);
    ASSERT_EQ(properties.getBackgroundColor(), BG_COLOR);
    ASSERT_TRUE(properties.isAllCaps());
    ASSERT_EQ(properties.getFontPath(), FONT_PATH);
    ASSERT_EQ(properties.getRTLFontPath(), RTL_FONT_PATH);
}

TEST(libStartupHMI, testTextPropertiesDefaults)
{
    TextProperties properties;

    ASSERT_EQ(properties.getX(), 0U);
    ASSERT_EQ(properties.getY(), 0U);
    ASSERT_EQ(properties.getWidth(), 0U);
    ASSERT_EQ(properties.getHeight(), 0U);
    ASSERT_EQ(properties.getTextName(), "");
    ASSERT_EQ(properties.getFontName(), "");
    ASSERT_EQ(properties.getFontSize(), 0U);
    ASSERT_EQ(properties.getTextColor(), 0xff000000U);
    ASSERT_EQ(properties.getBackgroundColor(), 0U);
    ASSERT_FALSE(properties.isAllCaps());
    ASSERT_EQ(properties.getFontPath(), "");
    ASSERT_EQ(properties.getRTLFontPath(), "");
}

}  // namespace test
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com