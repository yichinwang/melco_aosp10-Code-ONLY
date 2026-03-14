/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TextProperties.h"
#include "AssetProvider.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

static const std::string PARAM_X = "x";
static const std::string PARAM_Y = "y";
static const std::string PARAM_WIDTH = "width";
static const std::string PARAM_HEIGHT = "height";
static const std::string PARAM_TEXT_NAME = "textName";
static const std::string PARAM_FONT_NAME = "fontName";
static const std::string PARAM_FONT_SIZE = "fontSize";
static const std::string PARAM_RTL_FONT_NAME = "rtlFontName";
static const std::string PARAM_RTL_FONT_SIZE = "rtlFontSize";
static const std::string PARAM_TEXT_COLOR = "textColor";
static const std::string PARAM_BG_COLOR = "backgroundColor";
static const std::string PARAM_ALL_CAPS = "allCaps";

uint32_t TextProperties::getX() const { return getUIntParam(PARAM_X, 0); }

uint32_t TextProperties::getY() const { return getUIntParam(PARAM_Y, 0); }

uint32_t TextProperties::getWidth() const { return getUIntParam(PARAM_WIDTH, 0); }

uint32_t TextProperties::getHeight() const { return getUIntParam(PARAM_HEIGHT, 0); }

std::string TextProperties::getTextName() const { return getStringParam(PARAM_TEXT_NAME, ""); }

std::string TextProperties::getFontName() const { return getStringParam(PARAM_FONT_NAME, ""); }

std::string TextProperties::getRTLFontName() const
{
    return getStringParam(PARAM_RTL_FONT_NAME, "");
}

uint32_t TextProperties::getFontSize() const { return getUIntParam(PARAM_FONT_SIZE, 0); }

uint32_t TextProperties::getRTLFontSize() const
{
    return getUIntParam(PARAM_RTL_FONT_SIZE, getUIntParam(PARAM_FONT_SIZE, 0));
}

uint32_t TextProperties::getTextColor() const
{
    return getARGBColorParam(PARAM_TEXT_COLOR, 0xff000000);
}

uint32_t TextProperties::getBackgroundColor() const
{
    return getARGBColorParam(PARAM_BG_COLOR, 0x00000000);
}

std::string TextProperties::getTextPath() const
{
    std::string textName = getTextName();
    return AssetProvider::getInstance().getAssetPath(textName, AssetProvider::Text);
}

std::string TextProperties::getFontPath() const
{
    std::string fontName = getFontName();
    return AssetProvider::getInstance().getAssetPath(fontName, AssetProvider::Font);
}

std::string TextProperties::getRTLFontPath() const
{
    std::string fontName = getRTLFontName();
    if (fontName.empty())
        return "";
    return AssetProvider::getInstance().getAssetPath(fontName, AssetProvider::Font);
}

bool TextProperties::isAllCaps() const { return getUIntParam(PARAM_ALL_CAPS, 0); }

// LCOV_EXCL_START
}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
// LCOV_EXCL_STOP
