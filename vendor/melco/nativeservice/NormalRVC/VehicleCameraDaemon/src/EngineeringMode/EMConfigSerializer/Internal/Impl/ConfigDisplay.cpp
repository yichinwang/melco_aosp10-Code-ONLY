/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigDisplay.h"

#include "Log/VehicleCameraDaemonLog.h"

#include <algorithm>

#include <com/mitsubishielectric/ahu/normalrvc/IEMDisplayControl.h>

namespace {

using std::string;

const string DisplayNodeName = "display";
const string AppearAttrName = "appear";
const string ScalingAttrName = "scaling";
const string ResolutionAttrName = "resolution";
const string DefaultStr = "default";
const string BrightnessNodeName = "brightness";
const string HueNodeName = "hue";
const string ContrastNodeName = "contrast";
const string SaturationNodeName = "saturation";
const string TopNodeName = "top";
const string DownNodeName = "down";
const string RightNodeName = "right";
const string LeftNodeName = "left";
const string StartPosXNodeName = "startpos_x";
const string StartPosYNodeName = "startpos_y";
const string FullScreenValue = "fullscreen";
const string DownScalingValue = "downscaling";
const string UpScalingValue = "upscaling";
const char ResolutionSeparator = 'x';

}  // namespace

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using namespace std;

ConfigDisplay::ConfigDisplay(const string& xpath, xmlXPathContextPtr xPathContext)
    : ConfigObject{DisplayNodeName, xpath, xPathContext}
    , mAppear{}
    , mScaling{}
    , mWidth{}
    , mHeight{}
    , mBrightness{}
    , mHue{}
    , mContrast{}
    , mSaturation{}
    , mTop{}
    , mDown{}
    , mRight{}
    , mLeft{}
    , mStartPosX{}
    , mStartPosY{}
{
}

bool ConfigDisplay::parse()
{
    auto result = false;

    if (parseCommonValues()) {
        if (parseColorValues()) {
            if (parseGeometryValues()) {
                result = true;
            }
        }
    }

    return result;
}

xmlNodePtr ConfigDisplay::serialize() const
{
    xmlNodePtr displayNode = nullptr;

    string appear;
    string scaling;
    string resolution;
    if (appearToString(appear) && scalingToString(scaling) && resolutionToString(resolution)) {
        displayNode = xmlNewNode(nullptr, BAD_CAST DisplayNodeName.c_str());

        xmlNewProp(displayNode, BAD_CAST AppearAttrName.c_str(), BAD_CAST appear.c_str());
        xmlNewProp(displayNode, BAD_CAST ScalingAttrName.c_str(), BAD_CAST scaling.c_str());
        xmlNewProp(displayNode, BAD_CAST ResolutionAttrName.c_str(), BAD_CAST resolution.c_str());

        addChildNode(displayNode, BrightnessNodeName, mBrightness);
        addChildNode(displayNode, HueNodeName, mHue);
        addChildNode(displayNode, ContrastNodeName, mContrast);
        addChildNode(displayNode, SaturationNodeName, mSaturation);
        addChildNode(displayNode, TopNodeName, mTop);
        addChildNode(displayNode, DownNodeName, mDown);
        addChildNode(displayNode, RightNodeName, mRight);
        addChildNode(displayNode, LeftNodeName, mLeft);
        addChildNode(displayNode, StartPosXNodeName, mStartPosX);
        addChildNode(displayNode, StartPosYNodeName, mStartPosY);
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::ConfigDisplay_serialize_serialize_failed);
    }

    return displayNode;
}

uint8_t ConfigDisplay::appear() const { return mAppear; }

uint8_t ConfigDisplay::scaling() const { return mScaling; }

uint16_t ConfigDisplay::width() const { return mWidth; }

uint16_t ConfigDisplay::height() const { return mHeight; }

uint8_t ConfigDisplay::brightness() const { return mBrightness; }

int16_t ConfigDisplay::hue() const { return mHue; }

uint8_t ConfigDisplay::contrast() const { return mContrast; }

float ConfigDisplay::saturation() const { return mSaturation; }

uint16_t ConfigDisplay::top() const { return mTop; }

uint16_t ConfigDisplay::down() const { return mDown; }

uint16_t ConfigDisplay::right() const { return mRight; }

uint16_t ConfigDisplay::left() const { return mLeft; }

uint16_t ConfigDisplay::startPosX() const { return mStartPosX; }

uint16_t ConfigDisplay::startPosY() const { return mStartPosY; }

void ConfigDisplay::setAppear(uint8_t value) { mAppear = value; }

void ConfigDisplay::setScaling(uint8_t value) { mScaling = value; }

void ConfigDisplay::setBrightness(uint8_t value) { mBrightness = value; }

void ConfigDisplay::setHue(int16_t value) { mHue = value; }

void ConfigDisplay::setContrast(uint8_t value) { mContrast = value; }

void ConfigDisplay::setSaturation(float value) { mSaturation = value; }

void ConfigDisplay::setTop(uint16_t value) { mTop = value; }

void ConfigDisplay::setDown(uint16_t value) { mDown = value; }

void ConfigDisplay::setRight(uint16_t value) { mRight = value; }

void ConfigDisplay::setLeft(uint16_t value) { mLeft = value; }

void ConfigDisplay::setStartPosX(uint16_t value) { mStartPosX = value; }

void ConfigDisplay::setStartPosY(uint16_t value) { mStartPosY = value; }

bool ConfigDisplay::parseAppear()
{
    auto result = false;
    string strValue;
    if (getAttributeText(AppearAttrName, strValue)) {
        if (strValue == DefaultStr) {
            mAppear = IEMDisplayControl::APPEAR_DEFAULT;
            result = true;
            MLOGD(LogFuncId::NRVC, LogId::ConfigDisplay_parseAppear_value_of_appear_is_default);
        }

        if (strValue == FullScreenValue) {
            mAppear = IEMDisplayControl::APPEAR_FULLSCREEN;
            result = true;
            MLOGD(LogFuncId::NRVC, LogId::ConfigDisplay_parseAppear_value_of_appear_is_fullscreen);
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::ConfigDisplay_parseAppear_fail_parse_appear);
    }

    return result;
}

bool ConfigDisplay::parseScaling()
{
    auto result = false;
    string strValue;

    if (getAttributeText(ScalingAttrName, strValue)) {
        if (strValue == DefaultStr) {
            mScaling = IEMDisplayControl::SCALING_DEFAULT;
            result = true;
            MLOGD(LogFuncId::NRVC, LogId::ConfigDisplay_parseScaling_value_of_scalling_is_default);
        }

        if (strValue == DownScalingValue) {
            mScaling = IEMDisplayControl::SCALING_DOWNSCALING;
            result = true;
            MLOGD(LogFuncId::NRVC,
                  LogId::ConfigDisplay_parseScaling_value_of_scalling_is_downscaling);
        }

        if (strValue == UpScalingValue) {
            mScaling = IEMDisplayControl::SCALING_UPSCALING;
            result = true;
            MLOGD(LogFuncId::NRVC,
                  LogId::ConfigDisplay_parseScaling_value_of_scalling_is_upscaling);
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::ConfigDisplay_parseScaling_fail_parse_scaling);
    }

    return result;
}

bool ConfigDisplay::parseResolution()
{
    auto result = false;
    string strValue;

    if (getAttributeText(ResolutionAttrName, strValue)) {
        auto splitter = find(strValue.begin(), strValue.end(), ResolutionSeparator);
        if (splitter != strValue.end()) {
            if (stringToValue(string(strValue.begin(), splitter), mWidth) &&
                stringToValue(string(++splitter, strValue.end()), mHeight)) {
                result = true;
                MLOGD(LogFuncId::NRVC, LogId::ConfigDisplay_parseResolution_success_resolution,
                      mWidth, mHeight);
            }
            else {
                MLOGW(LogFuncId::NRVC,
                      LogId::ConfigDisplay_parseResolution_fail_convert_string_to_value);
            }
        }
        else {
            MLOGW(LogFuncId::NRVC, LogId::ConfigDisplay_parseResolution_splittret_not_find);
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::ConfigDisplay_parseResolution_fail_getAttributeText);
    }

    return result;
}

bool ConfigDisplay::appearToString(string& outValue) const
{
    auto result = false;
    switch (mAppear) {
    case IEMDisplayControl::APPEAR_DEFAULT:
        outValue = DefaultStr;
        result = true;
        MLOGD(LogFuncId::NRVC, LogId::ConfigDisplay_appearToString_value_of_appear_is_default);
        break;
    case IEMDisplayControl::APPEAR_FULLSCREEN:
        outValue = FullScreenValue;
        MLOGD(LogFuncId::NRVC, LogId::ConfigDisplay_appearToString_value_of_appear_is_fullscreen);
        result = true;
        break;
    default:
        MLOGW(LogFuncId::NRVC, LogId::ConfigDisplay_appearToString_value_of_appear_undefine);
    }

    return result;
}

bool ConfigDisplay::scalingToString(string& outValue) const
{
    auto result = false;
    switch (mScaling) {
    case IEMDisplayControl::SCALING_DEFAULT:
        outValue = DefaultStr;
        MLOGD(LogFuncId::NRVC, LogId::ConfigDisplay_scalingToString_value_of_scaling_is_default);
        result = true;
        break;
    case IEMDisplayControl::SCALING_DOWNSCALING:
        outValue = DownScalingValue;
        MLOGD(LogFuncId::NRVC,
              LogId::ConfigDisplay_scalingToString_value_of_scaling_is_downscaling);
        result = true;
        break;
    case IEMDisplayControl::SCALING_UPSCALING:
        outValue = UpScalingValue;
        MLOGD(LogFuncId::NRVC, LogId::ConfigDisplay_scalingToString_value_of_scaling_is_upscaling);
        result = true;
        break;
    default:
        MLOGW(LogFuncId::NRVC, LogId::ConfigDisplay_scalingToString_value_of_scaling_is_undefine);
    }

    return result;
}

bool ConfigDisplay::resolutionToString(string& outValue) const
{
    outValue = to_string(mWidth) + ResolutionSeparator + to_string(mHeight);

    MLOGD(LogFuncId::NRVC, LogId::ConfigDisplay_resolutionToString_resolution_is, outValue.c_str());

    return true;
}

bool ConfigDisplay::parseCommonValues()
{
    auto result = false;

    if (parseAppear()) {
        if (parseScaling()) {
            if (parseResolution()) {
                result = true;
            }
        }
    }

    return result;
}

bool ConfigDisplay::parseColorValues()
{
    auto result = false;

    if (getNodeContent(BrightnessNodeName, mBrightness)) {
        if (getNodeContent(HueNodeName, mHue)) {
            if (getNodeContent(ContrastNodeName, mContrast)) {
                if (getNodeContent(SaturationNodeName, mSaturation)) {
                    result = true;
                    MLOGD(LogFuncId::NRVC,
                          LogId::ConfigDisplay_parseColorValues_success_parse_color_values,
                          mBrightness, mHue, mContrast, mSaturation);
                }
                else {
                    MLOGW(
                        LogFuncId::NRVC,
                        LogId::ConfigDisplay_parseColorValues_false_getNodeContent_for_saturation);
                }
            }
            else {
                MLOGW(LogFuncId::NRVC,
                      LogId::ConfigDisplay_parseColorValues_false_getNodeContent_for_contrast);
            }
        }
        else {
            MLOGW(LogFuncId::NRVC,
                  LogId::ConfigDisplay_parseColorValues_false_getNodeContent_for_hue);
        }
    }
    else {
        MLOGW(LogFuncId::NRVC,
              LogId::ConfigDisplay_parseColorValues_false_getNodeContent_for_brightness);
    }

    return result;
}

bool ConfigDisplay::parseGeometryValues()
{
    auto result = false;

    if (getNodeContent(TopNodeName, mTop)) {
        if (getNodeContent(DownNodeName, mDown)) {
            if (getNodeContent(RightNodeName, mRight)) {
                if (getNodeContent(LeftNodeName, mLeft)) {
                    if (getNodeContent(StartPosXNodeName, mStartPosX)) {
                        if (getNodeContent(StartPosYNodeName, mStartPosY)) {
                            result = true;
                            MLOGD(
                                LogFuncId::NRVC,
                                LogId::
                                    ConfigDisplay_parseGeometryValues_success_parse_geometry_values,
                                mTop, mDown, mRight, mLeft, mStartPosX, mStartPosY);
                        }
                        else {
                            MLOGW(
                                LogFuncId::NRVC,
                                LogId::
                                    ConfigDisplay_parseGeometryValues_false_getNodeContent_for_startpos_y);
                        }
                    }
                    else {
                        MLOGW(
                            LogFuncId::NRVC,
                            LogId::
                                ConfigDisplay_parseGeometryValues_false_getNodeContent_for_startpos_x);
                    }
                }
                else {
                    MLOGW(LogFuncId::NRVC,
                          LogId::ConfigDisplay_parseGeometryValues_false_getNodeContent_for_left);
                }
            }
            else {
                MLOGW(LogFuncId::NRVC,
                      LogId::ConfigDisplay_parseGeometryValues_false_getNodeContent_for_right);
            }
        }
        else {
            MLOGW(LogFuncId::NRVC,
                  LogId::ConfigDisplay_parseGeometryValues_false_getNodeContent_for_down);
        }
    }
    else {
        MLOGW(LogFuncId::NRVC,
              LogId::ConfigDisplay_parseGeometryValues_false_getNodeContent_for_top);
    }

    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
