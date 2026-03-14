/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TextLayout.h"
#include "MockFreetype.h"
#include "MockHarfbuzz.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace test {

static const uint32_t SCREEN_WIDTH = 1280;
static const uint32_t SCREEN_HEIGHT = 768;
static const float TEXT_SIZE = 5.5;
static const uint32_t COLOR_ARGB = 0x88FF8844;
const std::string ASSETS_ROOT = "/tmp/hmiassets";
static const std::string FONT_PATH = ASSETS_ROOT + "/fonts/FIAT/default/default/FontName";
auto BACKGROUND_BUFFER = new unsigned char[SCREEN_WIDTH * SCREEN_HEIGHT * 4];
lib::ImageInfo BACKGROUND_INFO(SCREEN_WIDTH, SCREEN_HEIGHT, BACKGROUND_BUFFER);

using testing::Assign;
using testing::InSequence;
using testing::StrEq;

TEST(libStartupHMI, testDrawBitmap)
{
    const int SRC_WIDTH = 4;
    const int SRC_HEIGHT = 3;
    const int DST_WIDTH = 5;
    const int DST_HEIGHT = 4;

    // Vertical stripes 12.5% gray, black, 75% red, 75% green, 75% blue
    uint32_t backgroudData[] = {
        0x20202020, 0xff000000, 0xffc00000, 0xff00c000, 0xff0000c0,  // row 0
        0x20202020, 0xff000000, 0xffc00000, 0xff00c000, 0xff0000c0,  // row 1
        0x20202020, 0xff000000, 0xffc00000, 0xff00c000, 0xff0000c0,  // row 2
        0x20202020, 0xff000000, 0xffc00000, 0xff00c000, 0xff0000c0,  // row 3
    };

    auto backgroudBuffer = new unsigned char[SCREEN_WIDTH * SCREEN_HEIGHT * 4];
    memcpy(backgroudBuffer, backgroudData, sizeof(backgroudData));

    lib::ImageInfo dstBitmap(DST_WIDTH, DST_HEIGHT, (unsigned char*)backgroudBuffer);
    FT_Bitmap srcBitmap;

    // Horizontal stripes 0%, 25%, 100%
    uint8_t srcBuf[] = {
        0x00, 0x00, 0x00, 0x00,  // 0% - transparent
        0x40, 0x40, 0x40, 0x40,  // 25%
        0xff, 0xff, 0xff, 0xff,  // 100% - opaque
    };

    srcBitmap.rows = SRC_HEIGHT;
    srcBitmap.width = SRC_WIDTH;
    srcBitmap.pitch = SRC_WIDTH;
    srcBitmap.buffer = srcBuf;

    drawBitmap(dstBitmap, &srcBitmap, 0, 0, 0xa08060);

    uint32_t expectedBuffer[] = {
        0x20202020, 0xff000000, 0xffc00000, 0xff00c000, 0xff0000c0,  // 0% alfa - unchanged
        0x57403830, 0xff282018, 0xffb82018, 0xff28b018, 0xff0000c0,  // 25% alfa
        0xffa08060, 0xffa08060, 0xffa08060, 0xffa08060, 0xff0000c0,  // 100% alfa
        0x20202020, 0xff000000, 0xffc00000, 0xff00c000, 0xff0000c0,  // x >= height - untouched
    };

    const uint32_t* destbuf = (uint32_t*)dstBitmap.getData();
    for (int y = 0; y < DST_HEIGHT; ++y) {
        for (int x = 0; x < DST_WIDTH; ++x) {
            EXPECT_EQ(destbuf[y * DST_WIDTH + x], expectedBuffer[y * DST_WIDTH + x])
                << "At x=" << x << ",y=" << y;
        }
    }
}

TEST(libStartupHMI, testFontInfoErr1)
{
    MockFreetypeHolder freetype;
    FT_Library_ ftlib;
    EXPECT_CALL(*freetype, FT_New_Face(&ftlib, _, _, _)).WillOnce(Return(1));  // Error
    auto fontInfo = lib::FontInfo::create(&ftlib, FONT_PATH.c_str(), TEXT_SIZE, COLOR_ARGB);
}

TEST(libStartupHMI, testFontInfoErr2)
{
    MockFreetypeHolder freetype;
    FT_Library_ ftlib;
    EXPECT_CALL(*freetype, FT_New_Face(&ftlib, _, _, _)).WillOnce(Return(0));
    EXPECT_CALL(*freetype, FT_Set_Pixel_Sizes(_, _, _)).WillOnce(Return(1));  // Error
    EXPECT_CALL(*freetype, FT_Done_Face(_)).WillOnce(Return(0));
    auto fontInfo = lib::FontInfo::create(&ftlib, FONT_PATH.c_str(), TEXT_SIZE, COLOR_ARGB);
}

TEST(libStartupHMI, testRenderGlyphErr)
{
    MockFreetypeHolder freetype;
    MockHarfbuzzHolder harfbuzz;
    FT_Library_ ftlib;
    harfbuzz.initNormal(1, 0);
    EXPECT_CALL(*freetype, FT_New_Face(&ftlib, _, _, _))
        .WillOnce(DoAll(SetArgPointee<3>(&freetype.data.font), Return(0)));
    EXPECT_CALL(*freetype, FT_Set_Pixel_Sizes(_, _, _)).WillOnce(Return(0));
    EXPECT_CALL(*freetype, FT_Load_Glyph(_, _, _)).WillOnce(Return(1));
    EXPECT_CALL(*freetype, FT_Done_Face(_)).WillOnce(Return(0));

    auto fontInfo = lib::FontInfo::create(&ftlib, FONT_PATH.c_str(), TEXT_SIZE, COLOR_ARGB);

    fontInfo->renderGlyph(BACKGROUND_INFO, 0, 0, 0);
}

TEST(libStartupHMI, testSetTextErr)
{
    MockFreetypeHolder freetype;
    MockHarfbuzzHolder harfbuzz;

    hb_glyph_position_t pos;
    pos.x_advance = -1;
    harfbuzz.data.glyphPosition = pos;

    freetype.initNormal(0, 1);
    harfbuzz.initNormal(1, 1);

    std::shared_ptr<lib::FontInfo> mainFont =
        lib::FontInfo::create(&freetype.data.ftlib, FONT_PATH.c_str(), TEXT_SIZE, COLOR_ARGB);

    lib::TextSegmentsPtr segments = std::make_shared<lib::TextSegments>();
    segments->emplace_back(mainFont, "This is a dummy string", false);
}

TEST(libStartupHMI, testSplitByWidthAndSpace1)
{
    MockFreetypeHolder freetype;
    MockHarfbuzzHolder harfbuzz;

    freetype.initNormal(0, 1);
    harfbuzz.initNormal(1, 0);
    harfbuzz.ignoreUninteresting();

    std::shared_ptr<lib::FontInfo> mainFont =
        lib::FontInfo::create(&freetype.data.ftlib, FONT_PATH.c_str(), TEXT_SIZE, COLOR_ARGB);

    {
        InSequence s;

        EXPECT_CALL(*harfbuzz,
                    hb_buffer_add_utf8(&harfbuzz.data.hbBuffer, StrEq("ПРИВЕТ!!"), 14, _, _))
            .WillOnce(Assign(&harfbuzz.data.glyphPosition.x_advance, 64 * 8));
        EXPECT_CALL(*harfbuzz, hb_buffer_add_utf8(&harfbuzz.data.hbBuffer, StrEq("ПРИВ"), 8, _, _))
            .WillOnce(Assign(&harfbuzz.data.glyphPosition.x_advance, 64 * 4));
        EXPECT_CALL(*harfbuzz, hb_buffer_add_utf8(&harfbuzz.data.hbBuffer, StrEq("ПР"), 4, _, _))
            .WillOnce(Assign(&harfbuzz.data.glyphPosition.x_advance, 64 * 2));
        EXPECT_CALL(*harfbuzz, hb_buffer_add_utf8(&harfbuzz.data.hbBuffer, StrEq("ПРИ"), 6, _, _))
            .WillOnce(Assign(&harfbuzz.data.glyphPosition.x_advance, 64 * 3));
        EXPECT_CALL(*harfbuzz, hb_buffer_add_utf8(&harfbuzz.data.hbBuffer, StrEq("ПР"), 4, _, _))
            .WillOnce(Assign(&harfbuzz.data.glyphPosition.x_advance, 64 * 2));
    }

    lib::TextSegment seg = lib::TextSegment(mainFont, "ПРИВЕТ!!", false);
    EXPECT_EQ(seg.getWidth(), 8U);
    EXPECT_EQ(seg.splitByWidthAndSpace(3), "ИВЕТ!!");
}

TEST(libStartupHMI, testSplitByWidthAndSpace2)
{
    MockFreetypeHolder freetype;
    MockHarfbuzzHolder harfbuzz;

    freetype.initNormal(0, 1);
    harfbuzz.initNormal(1, 0);
    harfbuzz.ignoreUninteresting();

    std::shared_ptr<lib::FontInfo> mainFont =
        lib::FontInfo::create(&freetype.data.ftlib, FONT_PATH.c_str(), TEXT_SIZE, COLOR_ARGB);

    {
        InSequence s;

        EXPECT_CALL(*harfbuzz, hb_buffer_add_utf8(&harfbuzz.data.hbBuffer, StrEq("АБВ"), 6, _, _))
            .WillOnce(Assign(&harfbuzz.data.glyphPosition.x_advance, 64 * 3));
        EXPECT_CALL(*harfbuzz, hb_buffer_add_utf8(&harfbuzz.data.hbBuffer, StrEq("А"), 2, _, _))
            .WillOnce(Assign(&harfbuzz.data.glyphPosition.x_advance, 64 * 1));
        EXPECT_CALL(*harfbuzz, hb_buffer_add_utf8(&harfbuzz.data.hbBuffer, StrEq("АБ"), 4, _, _))
            .WillOnce(Assign(&harfbuzz.data.glyphPosition.x_advance, 64 * 2));
        EXPECT_CALL(*harfbuzz, hb_buffer_add_utf8(&harfbuzz.data.hbBuffer, StrEq("АБ"), 4, _, _))
            .WillOnce(Assign(&harfbuzz.data.glyphPosition.x_advance, 64 * 2));
    }

    lib::TextSegment seg(mainFont, "АБВ", false);
    EXPECT_EQ(seg.getWidth(), 3U);
    EXPECT_EQ(seg.splitByWidthAndSpace(4), "В");
}

TEST(libStartupHMI, testSplitByWidthAndSpace3)
{
    MockFreetypeHolder freetype;
    MockHarfbuzzHolder harfbuzz;

    freetype.initNormal(0, 1);
    harfbuzz.initNormal(1, 0);
    harfbuzz.ignoreUninteresting();

    std::shared_ptr<lib::FontInfo> mainFont =
        lib::FontInfo::create(&freetype.data.ftlib, FONT_PATH.c_str(), TEXT_SIZE, COLOR_ARGB);

    EXPECT_CALL(*harfbuzz, hb_buffer_add_utf8(&harfbuzz.data.hbBuffer, StrEq("А"), 2, _, _))
        .WillOnce(Assign(&harfbuzz.data.glyphPosition.x_advance, 64 * 1));

    lib::TextSegment seg(mainFont, "А", false);
    EXPECT_EQ(seg.getWidth(), 1U);
    EXPECT_EQ(seg.splitByWidthAndSpace(3), "А");
}

TEST(libStartupHMI, testSplitByWidthAndSpace4)
{
    MockFreetypeHolder freetype;
    MockHarfbuzzHolder harfbuzz;

    freetype.initNormal(0, 1);
    harfbuzz.initNormal(1, 0);
    harfbuzz.ignoreUninteresting();

    std::shared_ptr<lib::FontInfo> mainFont =
        lib::FontInfo::create(&freetype.data.ftlib, FONT_PATH.c_str(), TEXT_SIZE, COLOR_ARGB);

    lib::TextSegment seg(mainFont, "", false);
    EXPECT_EQ(seg.splitByWidthAndSpace(1), "");
}

TEST(libStartupHMI, testTextLayoutErr)
{
    MockFreetypeHolder freetype;
    EXPECT_CALL(*freetype, FT_Init_FreeType).WillOnce(Return(6));
    EXPECT_CALL(*freetype, FT_Done_FreeType).Times(0);
    lib::TextLayout textLayout;
}

TEST(libStartupHMI, testSetFontErr)
{
    MockFreetypeHolder freetype;
    FT_Library_ ftlib;
    EXPECT_CALL(*freetype, FT_Init_FreeType).WillOnce(DoAll(SetArgPointee<0>(&ftlib), Return(0)));
    EXPECT_CALL(*freetype, FT_Done_FreeType(&ftlib)).WillOnce(Return(0));

    lib::TextLayout textLayout;
    textLayout.setMainFont(nullptr, TEXT_SIZE, COLOR_ARGB);
    textLayout.setRTLFont(nullptr, TEXT_SIZE, COLOR_ARGB);
}

TEST(libStartupHMI, testSplitByFont1)
{
    MockFreetypeHolder freetype;
    MockHarfbuzzHolder harfbuzz;
    freetype.initNormal(1, 1);
    harfbuzz.initNormal(1, 13);

    std::string dummyString_1 = "This is a\r dummy string";
    std::string dummyString_2 = "This is a\r\n dummy string";
    std::string dummyString_3 = "This is a\n\r dummy string";
    std::string dummyString_4 = "This is a dummy string\n \n";

    lib::TextLayout textLayout;
    textLayout.setMainFont(FONT_PATH.c_str(), TEXT_SIZE, COLOR_ARGB);

    EXPECT_EQ(textLayout.splitByFont(dummyString_1)->begin()->getText(), "This is a");
    EXPECT_EQ(textLayout.splitByFont(dummyString_1)->size(), 2U);

    EXPECT_EQ(textLayout.splitByFont(dummyString_2)->begin()->getText(), "This is a");
    EXPECT_EQ(textLayout.splitByFont(dummyString_2)->size(), 2U);

    EXPECT_EQ(textLayout.splitByFont(dummyString_3)->begin()->getText(), "This is a");
    EXPECT_EQ(textLayout.splitByFont(dummyString_3)->size(), 2U);

    EXPECT_EQ(textLayout.splitByFont(dummyString_4)->size(), 1U);
}

TEST(libStartupHMI, testSplitByFont2)
{
    MockFreetypeHolder freetype;
    MockHarfbuzzHolder harfbuzz;
    freetype.initNormal(1, 2);
    harfbuzz.initNormal(2, 3);

    std::string dummyString = "Dummy string with Z character";

    lib::TextLayout textLayout;
    textLayout.setMainFont(FONT_PATH.c_str(), TEXT_SIZE, COLOR_ARGB);
    textLayout.setRTLFont(FONT_PATH.c_str(), TEXT_SIZE, COLOR_ARGB);

    EXPECT_EQ(textLayout.splitByFont(dummyString)->begin()->getText(), "Dummy string with ");
}

TEST(libStartupHMI, testSplitByFont3)
{
    MockFreetypeHolder freetype;
    MockHarfbuzzHolder harfbuzz;
    freetype.initNormal(1, 1);
    harfbuzz.initNormal(1, 0);

    lib::TextLayout textLayout;
    textLayout.setMainFont(FONT_PATH.c_str(), TEXT_SIZE, COLOR_ARGB);

    EXPECT_TRUE(textLayout.splitByFont("")->empty());
}

TEST(libStartupHMI, testTrimTextByWidth1)
{
    MockFreetypeHolder freetype;
    MockHarfbuzzHolder harfbuzz;

    freetype.initNormal(1, 1);
    harfbuzz.initNormal(1, 0);
    harfbuzz.ignoreUninteresting();

    lib::TextLayout textLayout;
    std::shared_ptr<lib::FontInfo> mainFont =
        lib::FontInfo::create(&freetype.data.ftlib, FONT_PATH.c_str(), TEXT_SIZE, COLOR_ARGB);

    {
        InSequence s;

        EXPECT_CALL(*harfbuzz,
                    hb_buffer_add_utf8(&harfbuzz.data.hbBuffer, StrEq("A BCDE"), 6, _, _))
            .WillOnce(Assign(&harfbuzz.data.glyphPosition.x_advance, 64 * 6));
        EXPECT_CALL(*harfbuzz, hb_buffer_add_utf8(&harfbuzz.data.hbBuffer, StrEq("F"), 1, _, _))
            .WillOnce(Assign(&harfbuzz.data.glyphPosition.x_advance, 64 * 1));
        EXPECT_CALL(*harfbuzz, hb_buffer_add_utf8(&harfbuzz.data.hbBuffer, StrEq("A B"), 3, _, _))
            .WillOnce(Assign(&harfbuzz.data.glyphPosition.x_advance, 64 * 3));
        EXPECT_CALL(*harfbuzz, hb_buffer_add_utf8(&harfbuzz.data.hbBuffer, StrEq("A BCD"), 5, _, _))
            .WillOnce(Assign(&harfbuzz.data.glyphPosition.x_advance, 64 * 5));
        EXPECT_CALL(*harfbuzz, hb_buffer_add_utf8(&harfbuzz.data.hbBuffer, StrEq("A BC"), 4, _, _))
            .WillOnce(Assign(&harfbuzz.data.glyphPosition.x_advance, 64 * 4));
        EXPECT_CALL(*harfbuzz, hb_buffer_add_utf8(&harfbuzz.data.hbBuffer, StrEq("A"), 1, _, _))
            .WillOnce(Assign(&harfbuzz.data.glyphPosition.x_advance, 64 * 1));
        EXPECT_CALL(*harfbuzz, hb_buffer_add_utf8(&harfbuzz.data.hbBuffer, StrEq("BCDE"), 4, _, _))
            .WillOnce(Assign(&harfbuzz.data.glyphPosition.x_advance, 64 * 4));
    }

    lib::TextSegmentsPtr testSegments = std::make_shared<lib::TextSegments>();
    testSegments->emplace_back(mainFont, "A BCDE", true);
    testSegments->emplace(testSegments->end(), mainFont, "F", false);

    EXPECT_EQ(textLayout.trimTextByWidth(testSegments, 4), 3);
    EXPECT_EQ(testSegments->at(0).getText(), "A");
    EXPECT_EQ(testSegments->at(1).getText(), "BCDE");
    EXPECT_EQ(testSegments->at(2).getText(), "F");
    EXPECT_EQ(testSegments->size(), 3U);
}

TEST(libStartupHMI, testTrimTextByWidth2)
{
    MockFreetypeHolder freetype;
    MockHarfbuzzHolder harfbuzz;

    freetype.initNormal(1, 1);
    harfbuzz.initNormal(1, 0);
    harfbuzz.ignoreUninteresting();

    lib::TextLayout textLayout;
    textLayout.setMainFont(FONT_PATH.c_str(), TEXT_SIZE, COLOR_ARGB);

    {
        InSequence s;

        EXPECT_CALL(*harfbuzz, hb_buffer_add_utf8(&harfbuzz.data.hbBuffer, StrEq("ABC"), 3, _, _))
            .WillOnce(Assign(&harfbuzz.data.glyphPosition.x_advance, 64 * 3));
        EXPECT_CALL(*harfbuzz, hb_buffer_add_utf8(&harfbuzz.data.hbBuffer, StrEq("DEF"), 3, _, _))
            .WillOnce(Assign(&harfbuzz.data.glyphPosition.x_advance, 64 * 3));
    }

    EXPECT_EQ(textLayout.trimTextByWidth(textLayout.splitByFont("ABC\nDEF\n"), 10), 2);
}

TEST(libStartupHMI, testRenderTextBoxErr1)
{
    MockFreetypeHolder freetype;
    freetype.initNormal(1, 0);

    lib::TextLayout textLayout;
    textLayout.renderTextBox(BACKGROUND_INFO, "");
}

TEST(libStartupHMI, testRenderTextBoxErr2)
{
    MockFreetypeHolder freetype;
    MockHarfbuzzHolder harfbuzz;
    freetype.initNormal(1, 1);
    harfbuzz.initNormal(1, 0);

    lib::TextLayout textLayout;
    textLayout.setMainFont(FONT_PATH.c_str(), TEXT_SIZE, COLOR_ARGB);

    textLayout.renderTextBox(BACKGROUND_INFO, "");
}

TEST(libStartupHMI, testRenderTextBoxErr3)
{
    MockFreetypeHolder freetype;
    MockHarfbuzzHolder harfbuzz;
    freetype.initNormal(1, 1);
    harfbuzz.initNormal(1, 0);

    auto backgroundBuffer = new unsigned char[0 * SCREEN_HEIGHT * 4];
    lib::ImageInfo backgorundInfo(0, SCREEN_HEIGHT, backgroundBuffer);

    std::string dummyString = "This is a dummy string";
    lib::TextLayout textLayout;
    textLayout.setMainFont(FONT_PATH.c_str(), TEXT_SIZE, COLOR_ARGB);

    textLayout.renderTextBox(backgorundInfo, dummyString.c_str());
}

TEST(libStartupHMI, testRenderTextBox1)
{
    MockFreetypeHolder freetype;
    MockHarfbuzzHolder harfbuzz;
    freetype.initNormal(1, 1);
    harfbuzz.initNormal(1, 2);

    std::string dummyString = "This is a dummy string";
    lib::TextLayout textLayout;
    textLayout.setMainFont(FONT_PATH.c_str(), TEXT_SIZE, COLOR_ARGB);

    textLayout.setHorizontalAlign(lib::Start_AlignMode);
    textLayout.renderTextBox(BACKGROUND_INFO, dummyString.c_str());
    textLayout.setHorizontalAlign(lib::End_AlignMode);
    textLayout.renderTextBox(BACKGROUND_INFO, dummyString.c_str());
}

TEST(libStartupHMI, testRenderTextBox2)
{
    MockFreetypeHolder freetype;
    MockHarfbuzzHolder harfbuzz;
    freetype.initNormal(1, 2);
    harfbuzz.initNormal(2, 3);

    std::string dummyString = "Dummy string with Z character";

    lib::TextLayout textLayout;
    textLayout.setMainFont(FONT_PATH.c_str(), TEXT_SIZE, COLOR_ARGB);
    textLayout.setRTLFont(FONT_PATH.c_str(), TEXT_SIZE, COLOR_ARGB);

    textLayout.renderTextBox(BACKGROUND_INFO, dummyString.c_str());
}

TEST(libStartupHMI, testRenderTextBox3)
{
    MockFreetypeHolder freetype;
    MockHarfbuzzHolder harfbuzz;
    freetype.initNormal(1, 1);
    // five lines rendered 3 times
    harfbuzz.initNormal(1, 15);

    std::string dummyString =
        "This is a \n dummy string \n to test text\n rendering with \nfew lines";
    lib::TextLayout textLayout;
    textLayout.setMainFont(FONT_PATH.c_str(), TEXT_SIZE, COLOR_ARGB);

    textLayout.setVerticalSpacing(150.0);
    textLayout.renderTextBox(BACKGROUND_INFO, dummyString.c_str());

    textLayout.setVerticalAlign(lib::Start_AlignMode);
    textLayout.renderTextBox(BACKGROUND_INFO, dummyString.c_str());

    textLayout.setVerticalAlign(lib::End_AlignMode);
    textLayout.renderTextBox(BACKGROUND_INFO, dummyString.c_str());
}

}  // namespace test
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
