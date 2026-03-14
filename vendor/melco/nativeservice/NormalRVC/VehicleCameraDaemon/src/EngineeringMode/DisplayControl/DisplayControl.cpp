/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DisplayControl.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

DisplayControl::DisplayControl(std::weak_ptr<IClippingSettings> clipping,
                               IQualitySettings& quality,
                               std::weak_ptr<IScalingSettings> scaling)
    : mClipping{clipping}
    , mQuality{quality}
    , mScaling{scaling}
    , mDisplayControl{nullptr}
    , mControlMutex{}
{
}

android::binder::Status DisplayControl::getStartPositionX(int32_t* _aidl_return)
{
    std::lock_guard<std::mutex> lock(mControlMutex);
    MLOGD(LogFuncId::NRVC, LogId::DisplayControl_getStartPositionX);

    auto result = ::android::binder::Status::fromExceptionCode(
        ::android::binder::Status::EX_SERVICE_SPECIFIC);

    do {
        if (!mDisplayControl) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_DisplayControl_is_null);
            break;
        }

        int value{0};
        if (!mDisplayControl->getStartPositionX(value)) {
            MLOGW(LogFuncId::NRVC,
                  LogId::DisplayControl_getStartPositionX_Failed_to_get_startPositionX);
            break;
        }

        *_aidl_return = value;
        result = ::android::binder::Status::ok();

    } while (0);

    return result;
}

android::binder::Status DisplayControl::setStartPositionX(int32_t x)
{
    MLOGD(LogFuncId::NRVC, LogId::DisplayControl_setStartPositionX, x);

    auto result = ::android::binder::Status::fromExceptionCode(
        ::android::binder::Status::EX_SERVICE_SPECIFIC);

    do {
        if (!mDisplayControl) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_DisplayControl_is_null);
            break;
        }

        auto clipping = mClipping.lock();

        if (!clipping) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_setStartPositionX_Clipping_is_null);
            break;
        }

        if (!clipping->setStartPositionX(x)) {
            break;
        }

        if (!mDisplayControl->setStartPositionX(x)) {
            MLOGW(LogFuncId::NRVC,
                  LogId::DisplayControl_setStartPositionX_Failed_to_set_startPositionX);
            break;
        }

        result = ::android::binder::Status::ok();

    } while (0);

    return result;
}

android::binder::Status DisplayControl::getStartPositionY(int32_t* _aidl_return)
{
    std::lock_guard<std::mutex> lock(mControlMutex);
    MLOGD(LogFuncId::NRVC, LogId::DisplayControl_getStartPositionY);

    auto result = ::android::binder::Status::fromExceptionCode(
        ::android::binder::Status::EX_SERVICE_SPECIFIC);

    do {
        if (!mDisplayControl) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_DisplayControl_is_null);
            break;
        }

        int value{0};
        if (!mDisplayControl->getStartPositionY(value)) {
            MLOGW(LogFuncId::NRVC,
                  LogId::DisplayControl_getStartPositionY_Failed_to_get_startPositionY);
            break;
        }

        *_aidl_return = value;
        result = ::android::binder::Status::ok();

    } while (0);

    return result;
}

android::binder::Status DisplayControl::setStartPositionY(int32_t y)
{
    std::lock_guard<std::mutex> lock(mControlMutex);
    MLOGD(LogFuncId::NRVC, LogId::DisplayControl_setStartPositionY, y);

    auto result = ::android::binder::Status::fromExceptionCode(
        ::android::binder::Status::EX_SERVICE_SPECIFIC);

    do {
        if (!mDisplayControl) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_DisplayControl_is_null);
            break;
        }

        auto clipping = mClipping.lock();

        if (!clipping) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_setStartPositionY_Clipping_is_null);
            break;
        }

        if (!clipping->setStartPositionY(y)) {
            break;
        }

        if (!mDisplayControl->setStartPositionY(y)) {
            MLOGW(LogFuncId::NRVC,
                  LogId::DisplayControl_setStartPositionY_Failed_to_set_startPositionY);
            break;
        }

        result = ::android::binder::Status::ok();

    } while (0);

    return result;
}

android::binder::Status DisplayControl::getTop(int32_t* _aidl_return)
{
    std::lock_guard<std::mutex> lock(mControlMutex);
    MLOGD(LogFuncId::NRVC, LogId::DisplayControl_getTop);

    auto result = ::android::binder::Status::fromExceptionCode(
        ::android::binder::Status::EX_SERVICE_SPECIFIC);

    do {
        if (!mDisplayControl) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_DisplayControl_is_null);
            break;
        }

        int value{0};
        if (!mDisplayControl->getTop(value)) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_getTop_Failed_to_get_top);
            break;
        }

        *_aidl_return = value;
        result = ::android::binder::Status::ok();

    } while (0);

    return result;
}

android::binder::Status DisplayControl::setTop(int32_t top)
{
    std::lock_guard<std::mutex> lock(mControlMutex);
    MLOGD(LogFuncId::NRVC, LogId::DisplayControl_setTop, top);

    auto result = ::android::binder::Status::fromExceptionCode(
        ::android::binder::Status::EX_SERVICE_SPECIFIC);

    do {
        if (!mDisplayControl) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_DisplayControl_is_null);
            break;
        }

        auto clipping = mClipping.lock();

        if (!clipping) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_setTop_Clipping_is_null);
            break;
        }

        if (!clipping->setTop(top)) {
            break;
        }

        if (!mDisplayControl->setTop(top)) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_setTop_Failed_to_set_top);
            break;
        }

        result = ::android::binder::Status::ok();

    } while (0);

    return result;
}

android::binder::Status DisplayControl::getDown(int32_t* _aidl_return)
{
    std::lock_guard<std::mutex> lock(mControlMutex);
    MLOGD(LogFuncId::NRVC, LogId::DisplayControl_getDown);

    auto result = ::android::binder::Status::fromExceptionCode(
        ::android::binder::Status::EX_SERVICE_SPECIFIC);

    do {
        if (!mDisplayControl) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_DisplayControl_is_null);
            break;
        }

        int value{0};
        if (!mDisplayControl->getDown(value)) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_getDown_Failed_to_get_down);
            break;
        }

        *_aidl_return = value;
        result = ::android::binder::Status::ok();

    } while (0);

    return result;
}

android::binder::Status DisplayControl::setDown(int32_t down)
{
    std::lock_guard<std::mutex> lock(mControlMutex);
    MLOGD(LogFuncId::NRVC, LogId::DisplayControl_setDown, down);

    auto result = ::android::binder::Status::fromExceptionCode(
        ::android::binder::Status::EX_SERVICE_SPECIFIC);

    do {
        if (!mDisplayControl) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_DisplayControl_is_null);
            break;
        }

        auto clipping = mClipping.lock();

        if (!clipping) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_setDown_Clipping_is_null);
            break;
        }

        if (!clipping->setDown(down)) {
            break;
        }

        if (!mDisplayControl->setDown(down)) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_setDown_Failed_to_set_down);
            break;
        }

        result = ::android::binder::Status::ok();

    } while (0);

    return result;
}

android::binder::Status DisplayControl::getLeft(int32_t* _aidl_return)
{
    std::lock_guard<std::mutex> lock(mControlMutex);
    MLOGD(LogFuncId::NRVC, LogId::DisplayControl_getLeft);

    auto result = ::android::binder::Status::fromExceptionCode(
        ::android::binder::Status::EX_SERVICE_SPECIFIC);

    do {
        if (!mDisplayControl) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_DisplayControl_is_null);
            break;
        }

        int value{0};
        if (!mDisplayControl->getLeft(value)) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_getLeft_Failed_to_get_left);
            break;
        }

        *_aidl_return = value;
        result = ::android::binder::Status::ok();

    } while (0);

    return result;
}

android::binder::Status DisplayControl::setLeft(int32_t left)
{
    std::lock_guard<std::mutex> lock(mControlMutex);
    MLOGD(LogFuncId::NRVC, LogId::DisplayControl_setLeft, left);

    auto result = ::android::binder::Status::fromExceptionCode(
        ::android::binder::Status::EX_SERVICE_SPECIFIC);

    do {
        if (!mDisplayControl) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_DisplayControl_is_null);
            break;
        }

        auto clipping = mClipping.lock();

        if (!clipping) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_setLeft_Clipping_is_null);
            break;
        }

        if (!clipping->setLeft(left)) {
            break;
        }

        if (!mDisplayControl->setLeft(left)) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_setLeft_Failed_to_set_left);
            break;
        }

        result = ::android::binder::Status::ok();

    } while (0);

    return result;
}

android::binder::Status DisplayControl::getRight(int32_t* _aidl_return)
{
    std::lock_guard<std::mutex> lock(mControlMutex);
    MLOGD(LogFuncId::NRVC, LogId::DisplayControl_getRight);

    auto result = ::android::binder::Status::fromExceptionCode(
        ::android::binder::Status::EX_SERVICE_SPECIFIC);

    do {
        if (!mDisplayControl) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_DisplayControl_is_null);
            break;
        }

        int value{0};
        if (!mDisplayControl->getRight(value)) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_getRight_Failed_to_get_right);
            break;
        }

        *_aidl_return = value;
        result = ::android::binder::Status::ok();

    } while (0);

    return result;
}

android::binder::Status DisplayControl::setRight(int32_t right)
{
    std::lock_guard<std::mutex> lock(mControlMutex);
    MLOGD(LogFuncId::NRVC, LogId::DisplayControl_setRight, right);

    auto result = ::android::binder::Status::fromExceptionCode(
        ::android::binder::Status::EX_SERVICE_SPECIFIC);

    do {
        if (!mDisplayControl) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_DisplayControl_is_null);
            break;
        }

        auto clipping = mClipping.lock();

        if (!clipping) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_setRight_Clipping_is_null);
            break;
        }

        if (!clipping->setRight(right)) {
            break;
        }

        if (!mDisplayControl->setRight(right)) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_setRight_Failed_to_set_right);
            break;
        }

        result = ::android::binder::Status::ok();

    } while (0);

    return result;
}

android::binder::Status DisplayControl::getBrightness(int32_t* _aidl_return)
{
    std::lock_guard<std::mutex> lock(mControlMutex);
    MLOGD(LogFuncId::NRVC, LogId::DisplayControl_getBrightness);

    auto result = ::android::binder::Status::fromExceptionCode(
        ::android::binder::Status::EX_SERVICE_SPECIFIC);

    do {
        if (!mDisplayControl) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_DisplayControl_is_null);
            break;
        }

        int value{0};
        if (!mDisplayControl->getBrightness(value)) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_getBrightness_Failed_to_get_brightness);
            break;
        }

        *_aidl_return = value;
        result = ::android::binder::Status::ok();

    } while (0);

    return result;
}

android::binder::Status DisplayControl::setBrightness(int32_t brightness)
{
    std::lock_guard<std::mutex> lock(mControlMutex);
    MLOGD(LogFuncId::NRVC, LogId::DisplayControl_setBrightness_Set_brightness, brightness);

    auto result = ::android::binder::Status::fromExceptionCode(
        ::android::binder::Status::EX_SERVICE_SPECIFIC);

    do {
        if (!mDisplayControl) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_DisplayControl_is_null);
            break;
        }

        if (!mQuality.setBrightness(brightness)) {
            break;
        }

        if (!mDisplayControl->setBrightness(brightness)) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_setBrightness_Failed_to_set_brightness);
            break;
        }

        result = ::android::binder::Status::ok();

    } while (0);

    return result;
}

::android::binder::Status DisplayControl::getContrast(int32_t* _aidl_return)
{
    std::lock_guard<std::mutex> lock(mControlMutex);
    MLOGD(LogFuncId::NRVC, LogId::DisplayControl_getContrast);

    auto result = ::android::binder::Status::fromExceptionCode(
        ::android::binder::Status::EX_SERVICE_SPECIFIC);

    do {
        if (!mDisplayControl) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_DisplayControl_is_null);
            break;
        }

        int value{0};
        if (!mDisplayControl->getContrast(value)) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_getContrast_Failed_to_get_contrast);
            break;
        }

        *_aidl_return = value;
        result = ::android::binder::Status::ok();

    } while (0);

    return result;
}

::android::binder::Status DisplayControl::setContrast(int32_t contrast)
{
    std::lock_guard<std::mutex> lock(mControlMutex);
    MLOGD(LogFuncId::NRVC, LogId::DisplayControl_setContrast_Set_contrast, contrast);

    auto result = ::android::binder::Status::fromExceptionCode(
        ::android::binder::Status::EX_SERVICE_SPECIFIC);

    do {
        if (!mDisplayControl) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_DisplayControl_is_null);
            break;
        }

        if (!mQuality.setContrast(contrast)) {
            break;
        }

        if (!mDisplayControl->setContrast(contrast)) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_setContrast_Failed_to_set_contrast);
            break;
        }

        result = ::android::binder::Status::ok();

    } while (0);

    return result;
}

::android::binder::Status DisplayControl::getHue(int32_t* _aidl_return)
{
    std::lock_guard<std::mutex> lock(mControlMutex);
    MLOGD(LogFuncId::NRVC, LogId::DisplayControl_getHue);

    auto result = ::android::binder::Status::fromExceptionCode(
        ::android::binder::Status::EX_SERVICE_SPECIFIC);

    do {
        if (!mDisplayControl) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_DisplayControl_is_null);
            break;
        }

        int value{0};
        if (!mDisplayControl->getHue(value)) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_getHue_Failed_to_get_hue);
            break;
        }

        *_aidl_return = value;
        result = ::android::binder::Status::ok();

    } while (0);

    return result;
}

::android::binder::Status DisplayControl::setHue(int32_t hue)
{
    std::lock_guard<std::mutex> lock(mControlMutex);
    MLOGD(LogFuncId::NRVC, LogId::DisplayControl_setHue, hue);

    auto result = ::android::binder::Status::fromExceptionCode(
        ::android::binder::Status::EX_SERVICE_SPECIFIC);

    do {
        if (!mDisplayControl) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_DisplayControl_is_null);
            break;
        }

        if (!mQuality.setHue(hue)) {
            break;
        }

        if (!mDisplayControl->setHue(hue)) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_setHue_Failed_to_set_hue);
            break;
        }

        result = ::android::binder::Status::ok();

    } while (0);

    return result;
}

::android::binder::Status DisplayControl::getSaturation(float* _aidl_return)
{
    std::lock_guard<std::mutex> lock(mControlMutex);
    MLOGD(LogFuncId::NRVC, LogId::DisplayControl_getSaturation);

    auto result = ::android::binder::Status::fromExceptionCode(
        ::android::binder::Status::EX_SERVICE_SPECIFIC);

    do {
        if (!mDisplayControl) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_DisplayControl_is_null);
            break;
        }

        float value{0};
        if (!mDisplayControl->getSaturation(value)) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_getSaturation_Failed_to_get_saturation);
            break;
        }

        *_aidl_return = value;
        result = ::android::binder::Status::ok();

    } while (0);

    return result;
}

::android::binder::Status DisplayControl::setSaturation(float saturation)
{
    std::lock_guard<std::mutex> lock(mControlMutex);
    MLOGD(LogFuncId::NRVC, LogId::DisplayControl_setSaturation, saturation);

    auto result = ::android::binder::Status::fromExceptionCode(
        ::android::binder::Status::EX_SERVICE_SPECIFIC);

    do {
        if (!mDisplayControl) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_DisplayControl_is_null);
            break;
        }

        if (!mQuality.setSaturation(saturation)) {
            break;
        }

        if (!mDisplayControl->setSaturation(saturation)) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_setSaturation_Failed_to_set_saturation);
            break;
        }

        result = ::android::binder::Status::ok();

    } while (0);

    return result;
}

::android::binder::Status DisplayControl::getAppear(int32_t* _aidl_return)
{
    std::lock_guard<std::mutex> lock(mControlMutex);
    MLOGD(LogFuncId::NRVC, LogId::DisplayControl_getAppear);

    auto result = ::android::binder::Status::fromExceptionCode(
        ::android::binder::Status::EX_SERVICE_SPECIFIC);

    do {
        if (!mDisplayControl) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_DisplayControl_is_null);
            break;
        }

        int value{0};
        if (!mDisplayControl->getAppear(value)) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_getAppear_Failed_to_get_appear);
            break;
        }

        *_aidl_return = value;
        result = ::android::binder::Status::ok();

    } while (0);

    return result;
}

::android::binder::Status DisplayControl::setAppear(int32_t appear)
{
    std::lock_guard<std::mutex> lock(mControlMutex);
    MLOGD(LogFuncId::NRVC, LogId::DisplayControl_setAppear, appear);

    auto result = ::android::binder::Status::fromExceptionCode(
        ::android::binder::Status::EX_SERVICE_SPECIFIC);

    do {
        if (!mDisplayControl) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_DisplayControl_is_null);
            break;
        }

        auto scaling = mScaling.lock();

        if (!scaling) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_setAppear_Scaling_is_null);
            break;
        }

        if (!scaling->setAppear(appear)) {
            break;
        }

        if (!mDisplayControl->setAppear(appear)) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_setAppear_Failed_to_set_appear);
            break;
        }

        result = ::android::binder::Status::ok();

    } while (0);

    return result;
}

::android::binder::Status DisplayControl::getScaling(int32_t* _aidl_return)
{
    std::lock_guard<std::mutex> lock(mControlMutex);
    MLOGD(LogFuncId::NRVC, LogId::DisplayControl_getScaling);

    auto result = ::android::binder::Status::fromExceptionCode(
        ::android::binder::Status::EX_SERVICE_SPECIFIC);

    do {
        if (!mDisplayControl) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_DisplayControl_is_null);
            break;
        }

        int value{0};
        if (!mDisplayControl->getScaling(value)) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_setScaling_Failed_to_get_scaling);
            break;
        }

        *_aidl_return = value;
        result = ::android::binder::Status::ok();

    } while (0);

    return result;
}

::android::binder::Status DisplayControl::setScaling(int32_t scaling)
{
    std::lock_guard<std::mutex> lock(mControlMutex);
    MLOGD(LogFuncId::NRVC, LogId::DisplayControl_setScaling, scaling);

    auto result = ::android::binder::Status::fromExceptionCode(
        ::android::binder::Status::EX_SERVICE_SPECIFIC);

    do {
        if (!mDisplayControl) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_DisplayControl_is_null);
            break;
        }

        auto scaling_ptr = mScaling.lock();

        if (!scaling_ptr) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_setScaling_Scaling_is_null);
            break;
        }

        if (!scaling_ptr->setScaling(scaling)) {
            break;
        }

        if (!mDisplayControl->setScaling(scaling)) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_setScaling_Failed_to_set_scaling);
            break;
        }

        result = ::android::binder::Status::ok();

    } while (0);

    return result;
}

bool DisplayControl::setDisplayControl(const std::shared_ptr<IDisplayControl>& displayControl)
{
    std::lock_guard<std::mutex> lock(mControlMutex);
    bool result{true};

    MLOGD(LogFuncId::NRVC, LogId::DisplayControl_setDisplayControl);

    if (displayControl) {
        mDisplayControl = displayControl;

        int iValue{0};

        resetCropping();

        auto clipping = mClipping.lock();

        if (clipping) {
            if (!mDisplayControl->getStartPositionX(iValue)) {
                MLOGW(LogFuncId::NRVC,
                      LogId::DisplayControl_setDisplayControl_Failed_to_get_startPositionX);
            }
            else if (!clipping->setStartPositionX(iValue)) {
                MLOGW(LogFuncId::NRVC,
                      LogId::DisplayControl_setDisplayControl_Failed_to_set_startPositionX);
            }

            if (!mDisplayControl->getStartPositionY(iValue)) {
                MLOGW(LogFuncId::NRVC,
                      LogId::DisplayControl_setDisplayControl_Failed_to_get_startPositionY);
            }
            else if (!clipping->setStartPositionY(iValue)) {
                MLOGW(LogFuncId::NRVC,
                      LogId::DisplayControl_setDisplayControl_Failed_to_set_startPositionY);
            }

            if (!mDisplayControl->getTop(iValue)) {
                MLOGW(LogFuncId::NRVC, LogId::DisplayControl_setDisplayControl_Failed_to_get_top);
            }
            else if (!clipping->setTop(iValue)) {
                MLOGW(LogFuncId::NRVC, LogId::DisplayControl_setDisplayControl_Failed_to_set_top);
            }

            if (!mDisplayControl->getDown(iValue)) {
                MLOGW(LogFuncId::NRVC, LogId::DisplayControl_setDisplayControl_Failed_to_get_down);
            }
            else if (!clipping->setDown(iValue)) {
                MLOGW(LogFuncId::NRVC, LogId::DisplayControl_setDisplayControl_Failed_to_set_down);
            }

            if (!mDisplayControl->getLeft(iValue)) {
                MLOGW(LogFuncId::NRVC, LogId::DisplayControl_setDisplayControl_Failed_to_get_left);
            }
            else if (!clipping->setLeft(iValue)) {
                MLOGW(LogFuncId::NRVC, LogId::DisplayControl_setDisplayControl_Failed_to_set_left);
            }

            if (!mDisplayControl->getRight(iValue)) {
                MLOGW(LogFuncId::NRVC, LogId::DisplayControl_setDisplayControl_Failed_to_get_right);
            }
            else if (!clipping->setRight(iValue)) {
                MLOGW(LogFuncId::NRVC, LogId::DisplayControl_setDisplayControl_Failed_to_set_right);
            }
        }

        setQualitySettings();

        auto scaling = mScaling.lock();

        if (scaling) {
            if (!mDisplayControl->getAppear(iValue)) {
                MLOGW(LogFuncId::NRVC,
                      LogId::DisplayControl_setDisplayControl_Failed_to_get_appear);
            }
            else if (!scaling->setAppear(iValue)) {
                MLOGW(LogFuncId::NRVC,
                      LogId::DisplayControl_setDisplayControl_Failed_to_set_appear);
            }

            if (!mDisplayControl->getScaling(iValue)) {
                MLOGW(LogFuncId::NRVC,
                      LogId::DisplayControl_setDisplayControl_Failed_to_get_scaling);
            }
            else if (!scaling->setScaling(iValue)) {
                MLOGW(LogFuncId::NRVC,
                      LogId::DisplayControl_setDisplayControl_Failed_to_set_scaling);
            }
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::DisplayControl_DisplayControl_is_null);
        result = false;
    }

    return result;
}

std::unique_ptr<IDisplayControl> DisplayControl::cloneDisplayControl()
{
    std::lock_guard<std::mutex> lock(mControlMutex);
    return mDisplayControl ? mDisplayControl->clone() : nullptr;
}

void DisplayControl::setQualitySettings()
{
    int iValue{0};
    int iContrast{0};
    int iHue{0};
    float fSaturation{0.f};

    if (!mDisplayControl->getBrightness(iValue)) {
        MLOGW(LogFuncId::NRVC, LogId::DisplayControl_setQualitySettings_Failed_to_get_brightness);
    }
    else if (!mQuality.setBrightness(iValue)) {
        MLOGW(LogFuncId::NRVC, LogId::DisplayControl_setQualitySettings_Failed_to_set_brightness);
    }

    if (mQuality.getDisplayQualitySettings(iContrast, iHue, fSaturation)) {
        if (!mDisplayControl->getContrast(iContrast)) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_setQualitySettings_Failed_to_get_contrast);
        }

        if (!mDisplayControl->getHue(iHue)) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_setQualitySettings_Failed_to_get_hue);
        }

        if (!mDisplayControl->getSaturation(fSaturation)) {
            MLOGW(LogFuncId::NRVC,
                  LogId::DisplayControl_setQualitySettings_Failed_to_get_saturation);
        }

        if (!mQuality.setDisplayQualitySettings(iContrast, iHue, fSaturation)) {
            MLOGW(LogFuncId::NRVC,
                  LogId::DisplayControl_setQualitySettings_Failed_to_set_quality_settings);
        }
    }
    else {
        MLOGW(LogFuncId::NRVC,
              LogId::DisplayControl_setQualitySettings_Failed_to_get_current_quality_settings);
    }
}

void DisplayControl::resetCropping()
{
    auto clipping = mClipping.lock();

    if (clipping) {
        if (!clipping->setStartPositionX(0)) {
            MLOGW(LogFuncId::NRVC,
                  LogId::DisplayControl_resetCropping_Failed_to_reset_startPositionX);
        }
        if (!clipping->setStartPositionY(0)) {
            MLOGW(LogFuncId::NRVC,
                  LogId::DisplayControl_resetCropping_Failed_to_reset_startPositionX);
        }
        if (!clipping->setTop(0)) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_resetCropping_Failed_to_reset_top);
        }
        if (!clipping->setDown(0)) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_resetCropping_Failed_to_reset_down);
        }
        if (!clipping->setLeft(0)) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_resetCropping_Failed_to_reset_left);
        }
        if (!clipping->setRight(0)) {
            MLOGW(LogFuncId::NRVC, LogId::DisplayControl_resetCropping_Failed_to_reset_right);
        }
    }
}
}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
