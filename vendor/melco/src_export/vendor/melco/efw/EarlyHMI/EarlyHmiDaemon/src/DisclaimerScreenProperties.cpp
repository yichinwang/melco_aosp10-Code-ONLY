/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DisclaimerScreenProperties.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace impl {

static const std::string PARAM_BG_FILL_COLOR = "bgFillColor";
static const std::string PARAM_BG_IMAGE_X = "bgImageX";
static const std::string PARAM_BG_IMAGE_Y = "bgImageY";
static const std::string PARAM_LOGO_IMAGE_X = "logoImageX";
static const std::string PARAM_LOGO_IMAGE_Y = "logoImageY";
static const std::string PARAM_TITLE = "title";
static const std::string PARAM_TEXT1 = "text1";
static const std::string PARAM_TEXT2 = "text2";
static const std::string PARAM_TEXT3 = "text3";
static const std::string PARAM_ACCEPT_TEXT = "acceptText";
static const std::string PARAM_ACCEPT_PUSHED_TEXT = "acceptPushedText";
static const std::string PARAM_LOADING_TEXT = "loadingText";
static const std::string PARAM_TEXT_LINE_SPACING = "textLineSpacing";

uint32_t DisclaimerScreenProperties::getBgFillColor()
{
    return getARGBColorParam(PARAM_BG_FILL_COLOR, 0xff000000);
}

uint32_t DisclaimerScreenProperties::getBgImageX() { return getUIntParam(PARAM_BG_IMAGE_X, 0); }

uint32_t DisclaimerScreenProperties::getBgImageY() { return getUIntParam(PARAM_BG_IMAGE_Y, 0); }

uint32_t DisclaimerScreenProperties::getLogoImageX() { return getUIntParam(PARAM_LOGO_IMAGE_X, 0); }

uint32_t DisclaimerScreenProperties::getLogoImageY() { return getUIntParam(PARAM_LOGO_IMAGE_Y, 0); }

std::shared_ptr<TextProperties> DisclaimerScreenProperties::getTitle()
{
    return getCompoundParam<TextProperties>(PARAM_TITLE);
}

std::shared_ptr<TextProperties> DisclaimerScreenProperties::getText1()
{
    return getCompoundParam<TextProperties>(PARAM_TEXT1);
}

std::shared_ptr<TextProperties> DisclaimerScreenProperties::getText2()
{
    return getCompoundParam<TextProperties>(PARAM_TEXT2);
}

std::shared_ptr<TextProperties> DisclaimerScreenProperties::getText3()
{
    return getCompoundParam<TextProperties>(PARAM_TEXT3);
}

std::shared_ptr<TextProperties> DisclaimerScreenProperties::getAcceptText()
{
    return getCompoundParam<TextProperties>(PARAM_ACCEPT_TEXT);
}

std::shared_ptr<TextProperties> DisclaimerScreenProperties::getAcceptPushedText()
{
    return getCompoundParam<TextProperties>(PARAM_ACCEPT_PUSHED_TEXT);
}

std::shared_ptr<TextProperties> DisclaimerScreenProperties::getLoadingText()
{
    return getCompoundParam<TextProperties>(PARAM_LOADING_TEXT);
}

float DisclaimerScreenProperties::getTextLineSpacing()
{
    return getFloatParam(PARAM_TEXT_LINE_SPACING, 0);
}

// LCOV_EXCL_START
}  // namespace impl
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
   // LCOV_EXCL_STOP
