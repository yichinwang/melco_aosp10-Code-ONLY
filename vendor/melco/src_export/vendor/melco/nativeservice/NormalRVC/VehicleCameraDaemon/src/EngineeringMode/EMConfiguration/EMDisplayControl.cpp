/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EMDisplayControl.h"
#include <com/mitsubishielectric/ahu/normalrvc/IEMDisplayControl.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

EMDisplayControl::EMDisplayControl(int width, int height)
    : mAppear{IEMDisplayControl::APPEAR_FULLSCREEN}
    , mScaling{IEMDisplayControl::SCALING_UPSCALING}
    , mBrightness{DEFAULT_BRIGHTNESS}
    , mContrast{50}
    , mHue{0}
    , mSaturation{0}
    , mLeft{0}
    , mRight{0}
    , mTop{0}
    , mDown{0}
    , mX{0}
    , mY{0}
    , mWidth{width}
    , mHeight{height}
{
}

bool EMDisplayControl::getAppear(int& appear) const
{
    bool result{true};

    appear = mAppear;

    return result;
}

bool EMDisplayControl::getScaling(int& scaling) const
{
    bool result{true};

    scaling = mScaling;

    return result;
}

bool EMDisplayControl::getBrightness(int& brightness) const
{
    bool result{true};

    brightness = mBrightness;

    return result;
}

bool EMDisplayControl::getContrast(int& contrast) const
{
    bool result{true};

    contrast = mContrast;

    return result;
}

bool EMDisplayControl::getHue(int& hue) const
{
    bool result{true};

    hue = mHue;

    return result;
}

bool EMDisplayControl::getSaturation(float& saturation) const
{
    bool result{true};

    saturation = mSaturation;

    return result;
}

bool EMDisplayControl::getLeft(int& left) const
{
    bool result{true};

    left = mLeft;

    return result;
}

bool EMDisplayControl::getRight(int& right) const
{
    bool result{true};

    right = mRight;

    return result;
}

bool EMDisplayControl::getTop(int& top) const
{
    bool result{true};

    top = mTop;

    return result;
}

bool EMDisplayControl::getDown(int& down) const
{
    bool result{true};

    down = mDown;

    return result;
}

bool EMDisplayControl::getStartPositionX(int& x) const
{
    bool result{true};

    x = mX;

    return result;
}

bool EMDisplayControl::getStartPositionY(int& y) const
{
    bool result{true};

    y = mY;

    return result;
}

bool EMDisplayControl::setAppear(int appear)
{
    bool result{true};

    mAppear = appear;

    return result;
}

bool EMDisplayControl::setScaling(int scaling)
{
    bool result{true};

    mScaling = scaling;

    return result;
}

bool EMDisplayControl::setBrightness(int brightness)
{
    bool result{true};

    mBrightness = brightness;

    return result;
}

bool EMDisplayControl::setContrast(int contrast)
{
    bool result{true};

    mContrast = contrast;

    return result;
}

bool EMDisplayControl::setHue(int hue)
{
    bool result{true};

    mHue = hue;

    return result;
}

bool EMDisplayControl::setSaturation(float saturation)
{
    bool result{true};

    mSaturation = saturation;

    return result;
}

bool EMDisplayControl::setLeft(int left)
{
    bool result{true};

    mLeft = left;

    return result;
}

bool EMDisplayControl::setRight(int right)
{
    bool result{true};

    mRight = right;

    return result;
}

bool EMDisplayControl::setTop(int top)
{
    bool result{true};

    mTop = top;

    return result;
}

bool EMDisplayControl::setDown(int down)
{
    bool result{true};

    mDown = down;

    return result;
}

bool EMDisplayControl::setStartPositionX(int x)
{
    bool result{true};

    mX = x;

    return result;
}

bool EMDisplayControl::setStartPositionY(int y)
{
    bool result{true};

    mY = y;

    return result;
}

bool EMDisplayControl::getWidth(int& width) const
{
    width = mWidth;

    return true;
}

bool EMDisplayControl::getHeight(int& height) const
{
    height = mHeight;

    return true;
}

std::unique_ptr<IDisplayControl> EMDisplayControl::clone() const
{
    return std::make_unique<EMDisplayControl>(*this);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
