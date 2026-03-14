/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DefaultCameraClippingProvider.h"
#include "CameraClippingDetectionConstants.h"
#include "Log/VehicleCameraDaemonLog.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

DefaultCameraClippingProvider::DefaultCameraClippingProvider(
    CarlineType carlineType,
    CamType camType,
    std::weak_ptr<IMeDevinfoReader<CameraSubpartitionData>> meDevinfoReader)
    : mMeDevinfoReader{meDevinfoReader}
{
    using namespace clipping_ranges;

    switch (carlineType) {
    case CarlineType::CL_DS:
        mTop = {.from = low_res::TOP_FROM, .to = low_res::TOP_TO};
        mBottom = {.from = low_res::BOTTOM_FROM, .to = low_res::BOTTOM_TO};
        mLeft = {.from = low_res::LEFT_FROM, .to = low_res::LEFT_TO};
        mRight = {.from = low_res::RIGHT_FROM, .to = low_res::RIGHT_TO};
        break;
    case CarlineType::CL_D2:
    case CarlineType::CL_DD:
    case CarlineType::CL_DF:
    case CarlineType::CL_DP:
    case CarlineType::CL_DJ:
        if (camType == CamType::CT_ARVC) {
            mTop = {.from = low_res::TOP_FROM, .to = low_res::TOP_TO};
            mBottom = {.from = low_res::BOTTOM_FROM, .to = low_res::BOTTOM_TO};
            mLeft = {.from = low_res::LEFT_FROM, .to = low_res::LEFT_TO};
            mRight = {.from = low_res::RIGHT_FROM, .to = low_res::RIGHT_TO};
        }
        else {
            mTop = {.from = mid_res::TOP_FROM, .to = mid_res::TOP_TO};
            mBottom = {.from = mid_res::BOTTOM_FROM, .to = mid_res::BOTTOM_TO};
            mLeft = {.from = mid_res::LEFT_FROM, .to = mid_res::LEFT_TO};
            mRight = {.from = mid_res::RIGHT_FROM, .to = mid_res::RIGHT_TO};
        }
        break;
    case CarlineType::CL_WL:
        if (camType == CamType::CT_SVC) {
            mTop = {.from = mid_res::TOP_FROM, .to = mid_res::TOP_TO};
            mBottom = {.from = mid_res::BOTTOM_FROM, .to = mid_res::BOTTOM_TO};
            mLeft = {.from = mid_res::LEFT_FROM, .to = mid_res::LEFT_TO};
            mRight = {.from = mid_res::RIGHT_FROM, .to = mid_res::RIGHT_TO};
        }
        else {
            mTop = {.from = high_res::TOP_FROM, .to = high_res::TOP_TO};
            mBottom = {.from = high_res::BOTTOM_FROM, .to = high_res::BOTTOM_TO};
            mLeft = {.from = high_res::LEFT_FROM, .to = high_res::LEFT_TO};
            mRight = {.from = high_res::RIGHT_FROM, .to = high_res::RIGHT_TO};
        }
        break;
    case CarlineType::CL_DT:
    case CarlineType::CL_DT25:
        mTop = {.from = mid_res::TOP_FROM, .to = mid_res::TOP_TO};
        mBottom = {.from = mid_res::BOTTOM_FROM, .to = mid_res::BOTTOM_TO};
        mLeft = {.from = mid_res::LEFT_FROM, .to = mid_res::LEFT_TO};
        mRight = {.from = mid_res::RIGHT_FROM, .to = mid_res::RIGHT_TO};
        break;
    default:
        break;
        MLOGW(LogFuncId::NRVC, LogId::DefaultCameraClippingProvider_ctor_Undefined_carline,
              static_cast<uint8_t>(carlineType));
    }
}

bool DefaultCameraClippingProvider::checkClippingRange(const NCDRect& clipping) const
{
    bool res{false};

    do {
        if (isDefault()) {
            MLOGW(
                LogFuncId::NRVC,
                LogId::
                    DefaultCameraClippingProvider_checkClippingRange_Checker_misconfigured_undefined_carline);
            break;
        }

        if (!mTop.includes(clipping.top)) {
            MLOGW(
                LogFuncId::NRVC,
                LogId::
                    DefaultCameraClippingProvider_checkClippingRange_Camera_clipping_top_is_not_between_and,
                static_cast<int32_t>(clipping.top), static_cast<int32_t>(mTop.from),
                static_cast<int32_t>(mTop.to));
            break;
        }

        if (!mBottom.includes(clipping.bottom)) {
            MLOGW(
                LogFuncId::NRVC,
                LogId::
                    DefaultCameraClippingProvider_checkClippingRange_Camera_clipping_bottom_is_not_between_and,
                static_cast<int32_t>(clipping.bottom), static_cast<int32_t>(mBottom.from),
                static_cast<int32_t>(mBottom.to));
            break;
        }

        if (!mLeft.includes(clipping.left)) {
            MLOGW(
                LogFuncId::NRVC,
                LogId::
                    DefaultCameraClippingProvider_checkClippingRange_Camera_clipping_left_is_not_between_and,
                static_cast<int32_t>(clipping.left), static_cast<int32_t>(mLeft.from),
                static_cast<int32_t>(mLeft.to));
            break;
        }

        if (!mRight.includes(clipping.right)) {
            MLOGW(
                LogFuncId::NRVC,
                LogId::
                    DefaultCameraClippingProvider_checkClippingRange_Camera_clipping_right_is_not_between_and,
                static_cast<int32_t>(clipping.right), static_cast<int32_t>(mRight.from),
                static_cast<int32_t>(mRight.to));
            break;
        }

        res = true;
    } while (false);

    if (!res) {
        MLOGW(
            LogFuncId::NRVC,
            LogId::DefaultCameraClippingProvider_checkClippingRange_Clipping_is_not_in_normal_range,
            static_cast<int32_t>(clipping.top), static_cast<int32_t>(clipping.bottom),
            static_cast<int32_t>(clipping.left), static_cast<int32_t>(clipping.right));
    }

    return res;
}

NCDRect DefaultCameraClippingProvider::getCameraClipping() const
{
    CameraSubpartitionData data;

    auto meDevinforeader = mMeDevinfoReader.lock();
    if (meDevinforeader) {
        data = meDevinforeader->getSubpartitionData();
    }
    NCDRect clipping;

    do {
        if (!data.isValid()) {
            MLOGW(
                LogFuncId::NRVC,
                LogId::
                    DefaultCameraClippingProvider_getCameraClipping_Camera_subpartition_is_invalid);
            break;
        }

        clipping = data.getCameraClipping();
        Resolution resolution{data.getCameraResolution()};
        if (!checkClippingRange(clipping) || !checkAccordanceToResolution(clipping, resolution)) {
            MLOGW(
                LogFuncId::NRVC,
                LogId::DefaultCameraClippingProvider_getCameraClipping_Resetting_to_zero_clipping);
            clipping = {};
            break;
        }
        else {
            MLOGW(LogFuncId::NRVC,
                  LogId::DefaultCameraClippingProvider_getCameraClipping_resolution_obtained,
                  static_cast<int32_t>(resolution.width), static_cast<int32_t>(resolution.height));
        }
    } while (false);

    return clipping;
}

bool DefaultCameraClippingProvider::checkAccordanceToResolution(const NCDRect& clipping,
                                                                const Resolution& resolution) const
{
    bool res{false};

    do {
        uint32_t sum = static_cast<uint32_t>(clipping.left) + static_cast<uint32_t>(clipping.right);
        if (sum < static_cast<uint32_t>(clipping.left) ||
            sum >= static_cast<uint32_t>(resolution.width)) {
            MLOGW(
                LogFuncId::NRVC,
                LogId::
                    DefaultCameraClippingProvider_checkAccordanceToResolution_Clipping_does_not_fit_to_horizontal_resolution,
                static_cast<int32_t>(clipping.left), static_cast<int32_t>(clipping.right),
                static_cast<int32_t>(resolution.width));
            break;
        }

        sum = static_cast<uint32_t>(clipping.top) + static_cast<uint32_t>(clipping.bottom);
        if (sum < static_cast<uint32_t>(clipping.top) ||
            sum >= static_cast<uint32_t>(resolution.height)) {
            MLOGW(
                LogFuncId::NRVC,
                LogId::
                    DefaultCameraClippingProvider_checkAccordanceToResolution_Clipping_does_not_fit_to_vertical_resolution,
                static_cast<int32_t>(clipping.top), static_cast<int32_t>(clipping.bottom),
                static_cast<int32_t>(resolution.height));
            break;
        }

        res = true;
    } while (false);

    return res;
}

bool DefaultCameraClippingProvider::isDefault() const
{
    return mTop.isDefaultInitialized() && mBottom.isDefaultInitialized() &&
           mLeft.isDefaultInitialized() && mRight.isDefaultInitialized();
}
