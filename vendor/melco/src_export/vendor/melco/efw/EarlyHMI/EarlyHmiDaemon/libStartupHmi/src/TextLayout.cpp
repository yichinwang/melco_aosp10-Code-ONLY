/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TextLayout.h"
#include "EarlyHMIDaemonLog.h"
#include "OperationOverflow.h"
#include <UTF8Utils.h>
#include <hb-ft.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

typedef struct {
    uint8_t b;
    uint8_t g;
    uint8_t r;
    uint8_t a;
} ColorARGB;

void drawBitmap(ImageInfo& dstBitmap,
                FT_Bitmap* srcBitmap,
                uint32_t xpos,
                uint32_t ypos,
                uint32_t color)
{
    uint16_t colorB = color & 0xff;
    color = color >> 8;
    uint16_t colorG = color & 0xff;
    color = color >> 8;
    uint16_t colorR = color & 0xff;

    for (int i = 0; i < (int)srcBitmap->rows && ypos + i < dstBitmap.getHeight(); ++i) {
        auto ptr = reinterpret_cast<ColorARGB*>(dstBitmap.getData()) +
                   dstBitmap.getWidth() * (ypos + i) + xpos;
        for (int j = 0; j < (int)srcBitmap->width && xpos + j < dstBitmap.getWidth(); ++j) {
            uint16_t alfa = *(uint8_t*)(srcBitmap->buffer + i * srcBitmap->pitch + j);
            alfa += alfa >> 7;  // The fast way of alfa = alfa * 256 / 255
            auto calcParARGB = [&](const uint16_t v1, const uint8_t v2) -> uint8_t {
                uint16_t res1 = 0, res2 = 0;
                overflow::isMul(v1, alfa, res1);
                overflow::isSub((uint16_t)256, alfa, res2);
                overflow::isMul((uint16_t)v2, res2, res2);
                overflow::isAdd(res1, res2, res1);
                return (res1 >> 8);
            };
            ptr->b = calcParARGB(colorB, ptr->b);
            ptr->g = calcParARGB(colorG, ptr->g);
            ptr->r = calcParARGB(colorR, ptr->r);
            ptr->a = calcParARGB(255, ptr->a);
            ptr++;
        }
    }
}

FontInfo::FontInfo(FT_Library library, const char* fontName, float size, uint32_t color)
    : m_color(color)
{
    MLOGD(impl::LogFuncId::EARLYHMI, impl::LogId::FontInfo_load_font_debug, std::string(fontName));
    FT_Error error = FT_New_Face(library, fontName, 0, &m_face);
    if (error) {
        MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::FontInfo_error_loading_font, (int)error);
        m_face = nullptr;
        return;
    }

    error = FT_Set_Pixel_Sizes(m_face, 0, size);
    if (error) {
        MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::FontInfo_error_set_pixel_size, (int)error);
        FT_Done_Face(m_face);
        m_face = nullptr;
        return;
    }

    m_hbFont = hb_ft_font_create_referenced(m_face);
}

FontInfo::~FontInfo()
{
    if (m_hbFont)
        hb_font_destroy(m_hbFont);
    if (m_face)
        FT_Done_Face(m_face);
}

FT_Error FontInfo::renderGlyph(ImageInfo& bitmap, uint32_t glyphId, uint32_t xpos, uint32_t ypos)
{
    FT_Error error = FT_Load_Glyph(m_face, glyphId, FT_LOAD_RENDER);
    if (!error) {
        FT_GlyphSlot slot = m_face->glyph;
        uint32_t tmpXPos = 0, tmpYPos = 0;
        overflow::isAdd(xpos, (uint32_t)slot->bitmap_left, tmpXPos);
        overflow::isSub(ypos, (uint32_t)slot->bitmap_top, tmpYPos);
        drawBitmap(bitmap, &slot->bitmap, tmpXPos, tmpYPos, m_color);
    }

    return error;
}

void TextSegment::setText(const std::string& text)
{
    m_text = text;
    m_glyphs.clear();
    m_width = 0;
    if (text.empty())
        return;

    hb_buffer_t* buf = hb_buffer_create();
    hb_buffer_add_utf8(buf, text.c_str(), (int)text.size(), 0, -1);

    hb_buffer_guess_segment_properties(buf);

    hb_shape(m_font->getHbFont(), buf, nullptr, 0);

    unsigned int glyph_count = 0;
    hb_glyph_info_t* glyph_info = hb_buffer_get_glyph_infos(buf, &glyph_count);
    hb_glyph_position_t* glyph_pos = hb_buffer_get_glyph_positions(buf, &glyph_count);

    hb_position_t penX = 0;
    for (unsigned int i = 0; i < glyph_count; ++i) {
        hb_codepoint_t glyphid = glyph_info[i].codepoint;
        hb_position_t x_offset = glyph_pos[i].x_offset;
        hb_position_t y_offset = glyph_pos[i].y_offset;
        hb_position_t x_advance = glyph_pos[i].x_advance;

        int tmpX = 0;
        overflow::isAdd(penX, x_offset, tmpX);

        m_glyphs.push_back({.x = tmpX, .y = y_offset, .id = glyphid});

        overflow::isAdd(penX, x_advance, penX);
    }
    if (penX < 0) {
        for (auto& glyph : m_glyphs)
            overflow::isSub(glyph.x, penX, glyph.x);
    }
    m_width = std::abs((penX + 63) >> 6);
    hb_buffer_destroy(buf);
}

std::string TextSegment::splitByWidthAndSpace(uint32_t width)
{
    if (m_text.empty())
        return "";

    TextSegment tmpSegment(m_font, "", false);

    // Scan and store all UTF8 character positions
    std::vector<unsigned int> utfPos;
    for (const char* ptr = m_text.c_str(); ptr < m_text.c_str() + m_text.size();) {
        utfPos.push_back(ptr - m_text.c_str());
        UTF8Utils::NextUnichar(&ptr);
    }
    utfPos.push_back(m_text.size());

    auto firstIt = utfPos.begin(), midIt = utfPos.begin(), lastIt = utfPos.end() - 1;

    // Binary search of the string that fits in the width
    while (lastIt > firstIt) {
        midIt = firstIt + (lastIt - firstIt) / 2;
        tmpSegment.setText(m_text.substr(0, *midIt));
        if (tmpSegment.m_width < width) {
            firstIt = midIt + 1;
        }
        else
            lastIt = midIt;
    }
    if (midIt > utfPos.begin() && tmpSegment.m_width >= width)
        --midIt;

    auto nextWordIt = midIt;

    typedef std::vector<unsigned int>::iterator utfPosIterator;
    auto scanBack = [](utfPosIterator first, utfPosIterator last, std::string& text,
                       bool isSpaceFlag) -> utfPosIterator {
        while (last > first) {
            auto index = static_cast<std::string::size_type>(*last);
            if ((index < text.size()) &&  // LCOV_EXCL_BR_LINE
                (isSpaceFlag == (bool)isspace(text[index])))
                --last;
            else
                break;
        }
        return last;
    };
    // Scan back to the last space before current word
    midIt = scanBack(utfPos.begin(), midIt, m_text, false);

    if (midIt > utfPos.begin()) {
        nextWordIt = midIt + 1;
        // Scan back to the first space
        midIt = scanBack(utfPos.begin(), midIt, m_text, true);
        ++midIt;
    }
    else
        midIt = nextWordIt;  // Break the very first word, it is too long

    unsigned int endPos = 0;
    overflow::isSub((unsigned int)m_text.size(), *nextWordIt, endPos);
    std::string tail = m_text.substr(*nextWordIt, endPos);
    setText(m_text.substr(0, *midIt));
    return tail;
}

void TextSegment::render(ImageInfo& bitmap, uint32_t xpos, uint32_t ypos)
{
    for (GlyphInfo& glyph : m_glyphs) {
        uint32_t tmpXPos = glyph.x >> 6, tmpYPos = glyph.y >> 6;
        overflow::isAdd(tmpXPos, xpos, tmpXPos);
        overflow::isAdd(tmpYPos, ypos, tmpYPos);
        m_font->renderGlyph(bitmap, glyph.id, tmpXPos, tmpYPos);
    }
}

TextLayout::TextLayout()
    : m_verticalAlign(Center_AlignMode)
    , m_horizontalAlign(Center_AlignMode)
    , m_verticalSpacing(0.0F)
{
    int error = FT_Init_FreeType(&m_library);
    if (error) {
        m_library = nullptr;
    }
}

TextLayout::~TextLayout()
{
    // Ensure fonts are deleted before library deinit
    m_rtlFont.reset();
    m_mainFont.reset();
    if (m_library)
        FT_Done_FreeType(m_library);
}

void TextLayout::setMainFont(const char* fontName, uint32_t size, uint32_t color)
{
    if (fontName) {
        m_mainFont = FontInfo::create(m_library, fontName, (float)size, color);
    }
    else {
        m_mainFont.reset();
    }
}

void TextLayout::setRTLFont(const char* fontName, uint32_t size, uint32_t color)
{
    if (fontName && strlen(fontName)) {
        m_rtlFont = FontInfo::create(m_library, fontName, (float)size, color);
    }
    else {
        m_rtlFont.reset();
    }
}

TextSegmentsPtr TextLayout::splitByFont(std::string text)
{
    TextSegmentsPtr segments = std::make_shared<TextSegments>();
    const char* curChar = text.c_str();
    const char* lastChar;
    const char* segStart = curChar;
    const char* endChar = curChar + text.size();
    int32_t uniChar;
    enum CharClass { EOL, MAIN, RTL, ENDTEXT } lastClass = EOL, newClass;

    while (lastClass != ENDTEXT) {
        lastChar = curChar;

        if (curChar >= endChar) {
            uniChar = 0;
        }
        else if (*curChar == '\r') {  // Convert any combination of CR or LF to single LF
            curChar++;
            uniChar = '\n';
            if (*curChar == '\n') {
                curChar++;
            }
        }
        else if (*curChar == '\n') {
            curChar++;
            uniChar = '\n';
            if (*curChar == '\r') {
                curChar++;
            }
        }
        else {
            uniChar = UTF8Utils::NextUnichar(&curChar);
        }
        // Here uniChar can be LTR char, RTL char, '\n' or zero (end of text)
        if (uniChar == 0)
            newClass = ENDTEXT;
        else if (uniChar == '\n')
            newClass = EOL;
        else if (m_rtlFont && m_rtlFont->getCharIndex(uniChar))
            newClass = RTL;
        else
            newClass = MAIN;

        while (newClass == EOL && curChar < endChar && isspace(*curChar))
            curChar++;

        if (lastClass == MAIN && newClass != MAIN) {
            segments->emplace_back(m_mainFont,
                                   text.substr(segStart - text.c_str(), lastChar - segStart),
                                   newClass == EOL);
        }
        if (lastClass == RTL && newClass != RTL) {
            segments->emplace_back(m_rtlFont,
                                   text.substr(segStart - text.c_str(), lastChar - segStart),
                                   newClass == EOL);
        }
        if (lastClass != newClass) {
            segStart = lastChar;
        }
        lastClass = newClass;
    }
    if (!segments->empty())
        (segments->end() - 1)->setEOL(false);

    return segments;
}  // LCOV_EXCL_LINE

int TextLayout::trimTextByWidth(TextSegmentsPtr segmentsPtr, uint32_t width)
{
    uint32_t curLineWidth = 0;
    int countLines = 1;
    TextSegments& seg = *segmentsPtr;

    for (unsigned int i = 0; i < seg.size(); i++) {
        if (curLineWidth + seg[i].getWidth() > width) {
            // Cut the segment and place its second part to the next line
            std::string tail = seg[i].splitByWidthAndSpace(width - curLineWidth);
            seg.emplace(seg.begin() + i + 1, seg[i].getFont(), tail, seg[i].getEOL());
            seg[i].setEOL(true);
        }
        else {
            curLineWidth += seg[i].getWidth();
        }
        if (seg[i].getEOL()) {
            curLineWidth = 0;
            overflow::isAdd(countLines, 1, countLines);
        }
    }
    return countLines;
}

void TextLayout::renderTextBox(ImageInfo& bitmap, const char* str)
{
    if (!m_mainFont)
        return;  // Error loading font file

    float fSpacingMul = 1.0;
    float fSpacingAdd = m_verticalSpacing;
    uint32_t width = bitmap.getWidth();
    uint32_t height = bitmap.getHeight();

    if (width <= 0 || *str == 0) {
        return;
    }

    float maxHeight = m_mainFont->getHeight();
    float maxAscent = m_mainFont->getAscent();
    float maxDescent = m_mainFont->getDescent();
    if (m_rtlFont) {
        maxHeight = std::max(maxHeight, m_rtlFont->getHeight());
        maxAscent = std::max(maxAscent, m_rtlFont->getAscent());
        maxDescent = std::min(maxDescent, m_rtlFont->getDescent());
    }

    float x, y, scaledSpacing;

    scaledSpacing = maxHeight * fSpacingMul + fSpacingAdd;

    TextSegmentsPtr segments = splitByFont(str);
    int countLines = trimTextByWidth(segments, width);

    //  compute Y position for first line
    {
        float textHeight = maxHeight;

        if (m_verticalAlign != Start_AlignMode) {
            textHeight += scaledSpacing * (float)(countLines - 1);
        }

        switch (m_verticalAlign) {
        case Start_AlignMode:
            y = 0;
            break;
        case Center_AlignMode:
            y = (height - textHeight) * 0.5F;
            break;
        default:
            y = height - textHeight;
            break;
        }
        y += maxAscent;
    }

    auto lineStart = segments->begin(), lineEnd = lineStart;
    while (lineEnd < segments->end()) {
        float lineWidth = 0;
        // Scan for EOL
        while (lineEnd < segments->end() && !lineEnd->getEOL()) {
            lineWidth += lineEnd->getWidth();
            lineEnd++;
        }
        if (lineEnd < segments->end()) {
            lineWidth += lineEnd->getWidth();  // EOL segment
            lineEnd++;
        }

        switch (m_horizontalAlign) {
        case Start_AlignMode:
            x = 0;
            break;
        case Center_AlignMode:
            x = (width - lineWidth) * 0.5F;
            break;
        default:
            x = width - lineWidth;
            break;
        }

        if (m_rtlFont)
            x = width - x;

        if (y - maxDescent > 0) {
            while (lineStart < lineEnd) {
                if (m_rtlFont)
                    x -= lineStart->getWidth();

                lineStart->render(bitmap, x, y);
                if (!m_rtlFont)
                    x += lineStart->getWidth();

                lineStart++;
            }
        }
        lineStart = lineEnd;
        y += scaledSpacing;
        if (y - maxDescent >= height) {
            break;
        }
    }
}

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
