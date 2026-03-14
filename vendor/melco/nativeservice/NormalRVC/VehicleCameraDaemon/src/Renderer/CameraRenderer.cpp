/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <com/mitsubishielectric/ahu/normalrvc/IEMDisplayControl.h>

#include "CameraRenderer.h"
#include "ConfigProvider/Config.h"
#include "Log/VehicleCameraDaemonLog.h"

#include <color_metadata.h>
#include <qdMetaData.h>
#include <sync/sync.h>

using namespace android;
using namespace com::mitsubishielectric::ahu::normalrvc;

CameraRenderer::BufferUnit::BufferUnit(ANativeWindowBuffer* buffer, int fence, void* fileDes)
    : nativeBuffer{buffer}
    , fenceFd{fence}
    , fd{fileDes}
    , status{EBufferStatus::OWNED_BY_CAMERA}
{
}

CameraRenderer::CameraRenderer(const ECameraTarget targetCamera,
                               const IDisplayInfoProvider& displayInfoProvider,
                               IChecker<ECameraTarget>& analogueCameraChecker,
                               IInitialCrop& initialCrop,
                               std::weak_ptr<ISurfaceHolder> cameraSurfaceHolder,
                               const EOptionCamType optionCamType)
    : mConnected{false}
    , mAnalogueCameraChecker{analogueCameraChecker}
    , mTargetCamera{targetCamera}
    , mCameraSurfaceHolder(cameraSurfaceHolder)
    , mOptionCamType{optionCamType}
    , mProvider{nullptr}
    , mInitialCrop{initialCrop}
    , mX{0}
    , mY{0}
    , mLeft{0}
    , mTop{0}
    , mRight{0}
    , mDown{0}
    , mSurfaceHeight{0u}
    , mDisplayWidth{0u}
    , mDisplayHeight{0u}
    , mScaling{IEMDisplayControl::SCALING_UPSCALING}
    , mAppear{IEMDisplayControl::APPEAR_FULLSCREEN}
    , mFirstWeave{false}
    , mMinNumUndequeuedBuffers{0}
    , mWindowBuffCounter{0}
{
    MLOGD(LogFuncId::NRVC, LogId::CameraRenderer_ctor, static_cast<int8_t>(mTargetCamera));

    Resolution resolution;

    if (!displayInfoProvider.getDisplayResolution(resolution)) {
        MLOGE(LogFuncId::NRVC, LogId::CameraRenderer_ctor_get_display_resolution_failed_ret,
              static_cast<int8_t>(mTargetCamera));
        return;
    }

    mDisplayWidth = resolution.width;
    mDisplayHeight = resolution.height;
    MLOGI(LogFuncId::NRVC, LogId::CameraRenderer_ctor_display_resolution,
          static_cast<uint32_t>(mDisplayWidth), static_cast<uint32_t>(mDisplayHeight),
          static_cast<int8_t>(mTargetCamera));
}

sp<Surface> CameraRenderer::getSurface() const
{
    auto cameraSurface = mCameraSurfaceHolder.lock();

    return cameraSurface ? cameraSurface->getSurface() : nullptr;
}

bool CameraRenderer::isSurfaceVisible() const
{
    bool result = false;
    auto cameraSurface = mCameraSurfaceHolder.lock();
    if (cameraSurface && cameraSurface->isSurfaceVisible()) {
        result = true;
    }
    return result;
}

bool CameraRenderer::showSurface()
{
    auto cameraSurface = mCameraSurfaceHolder.lock();
    if (cameraSurface && !cameraSurface->isSurfaceVisible()) {
        MLOGD(LogFuncId::NRVC, LogId::CameraRenderer_showSurface,
              static_cast<int8_t>(mTargetCamera));
    }
    else {
        MLOGE(LogFuncId::NRVC, LogId::CameraRenderer_showSurface_operationFailed,
              static_cast<int8_t>(mTargetCamera));
    }

    return cameraSurface && cameraSurface->showSurface();
}

bool CameraRenderer::hideSurface()
{
    auto cameraSurface = mCameraSurfaceHolder.lock();
    if (cameraSurface && cameraSurface->isSurfaceVisible()) {
        MLOGD(LogFuncId::NRVC, LogId::CameraRenderer_hideSurface,
              static_cast<int8_t>(mTargetCamera));
    }
    else {
        MLOGE(LogFuncId::NRVC, LogId::CameraRenderer_hideSurface_operationFailed,
              static_cast<int8_t>(mTargetCamera));
    }

    return cameraSurface && cameraSurface->hideSurface();
}

bool CameraRenderer::connectToBufferProvider(IBufferProvider* provider, int& qErr)
{
    bool result{false};
    ANativeWindow* wnd = getSurface().get();
    mWindowBuffCounter = 0;
    do {
        if (!provider) {
            MLOGE(LogFuncId::NRVC,
                  LogId::CameraRenderer_connectToBufferProvider_IBufferProvider_is_nullptr,
                  static_cast<int8_t>(mTargetCamera));
            break;
        }

        if (mConnected) {
            if (mProvider == provider) {
                MLOGD(
                    LogFuncId::NRVC,
                    LogId::
                        CameraRenderer_connectToBufferProvider_already_connected_to_this_IBufferProvider,
                    reinterpret_cast<uint64_t>(mProvider), static_cast<int8_t>(mTargetCamera));
                result = true;
            }
            else {
                MLOGE(
                    LogFuncId::NRVC,
                    LogId::
                        CameraRenderer_connectToBufferProvider_connected_to_another_IBufferProvider,
                    reinterpret_cast<uint64_t>(mProvider), static_cast<int8_t>(mTargetCamera));
            }
            break;
        }

        mProvider = nullptr;

        if (!wnd) {
            MLOGW(LogFuncId::NRVC, LogId::CameraRenderer_connectToBufferProvider_Surface_is_null,
                  static_cast<int8_t>(mTargetCamera));

            break;
        }

        mMinNumUndequeuedBuffers = 0;
        int wret = wnd->query(wnd, NATIVE_WINDOW_MIN_UNDEQUEUED_BUFFERS, &mMinNumUndequeuedBuffers);
        if (wret) {
            MLOGE(
                LogFuncId::NRVC,
                LogId::
                    CameraRenderer_connectToBufferProvider_Query_NATIVE_WINDOW_MIN_UNDEQUEUED_BUFFERS_failed_error,
                static_cast<int32_t>(wret), static_cast<int8_t>(mTargetCamera));

            qErr = wret;

            break;
        }

        MLOGD(LogFuncId::NRVC,
              LogId::CameraRenderer_connectToBufferProvider_Minimum_number_of_buffers_wnd,
              mMinNumUndequeuedBuffers, reinterpret_cast<uint64_t>(wnd),
              static_cast<int8_t>(mTargetCamera));

        // TODO: collerate minNumUndequeuedBuffers and MAX_BUFFERS
        int ret = native_window_set_buffer_count(wnd, MAX_BUFFERS);
        if (ret) {
            MLOGE(
                LogFuncId::NRVC,
                LogId::CameraRenderer_connectToBufferProvider_native_window_set_buffer_count_return,
                static_cast<int32_t>(ret), static_cast<int8_t>(mTargetCamera));
        }

        auto width = provider->getBufferWidth();
        auto height = provider->getBufferHeight();

        if (!width || !height) {
            MLOGE(LogFuncId::NRVC,
                  LogId::CameraRenderer_connectToBufferProvider_invalid_buffer_dimension,
                  static_cast<uint32_t>(width), static_cast<uint32_t>(height),
                  static_cast<int8_t>(mTargetCamera));
            break;
        }

        MLOGD(LogFuncId::NRVC,
              LogId::CameraRenderer_connectToBufferProvider_Buffer_dimension_width_height,
              static_cast<uint32_t>(width), static_cast<uint32_t>(height),
              static_cast<int8_t>(mTargetCamera));

        ret = native_window_set_buffers_dimensions(wnd, width, height);
        if (ret) {
            MLOGE(
                LogFuncId::NRVC,
                LogId::
                    CameraRenderer_connectToBufferProvider_native_window_set_buffers_dimensions_return,
                static_cast<int32_t>(ret), static_cast<int8_t>(mTargetCamera));
        }

        ret = native_window_set_scaling_mode(wnd, NATIVE_WINDOW_SCALING_MODE_SCALE_TO_WINDOW);
        if (ret) {
            MLOGE(
                LogFuncId::NRVC,
                LogId::CameraRenderer_connectToBufferProvider_native_window_set_scaling_mode_return,
                static_cast<int32_t>(ret), static_cast<int8_t>(mTargetCamera));
        }

        ret = native_window_api_connect(wnd, NATIVE_WINDOW_API_CAMERA);
        if (ret) {
            MLOGE(LogFuncId::NRVC,
                  LogId::CameraRenderer_connectToBufferProvider_native_window_api_connect_return,
                  static_cast<int32_t>(ret), static_cast<int8_t>(mTargetCamera));
        }

        std::vector<void*> fileDescriptors;

        for (unsigned i = 0; i < MAX_BUFFERS; ++i) {
            ANativeWindowBuffer* window_buf{nullptr};
            int fenceFd{0};
            int err = wnd->dequeueBuffer(wnd, &window_buf, &fenceFd);

            if (0 == err && window_buf) {
                // TODO: check if any fence is not equal to -1
                MLOGD(LogFuncId::NRVC,
                      LogId::CameraRenderer_connectToBufferProvider_dequeue_buffer_and_fence,
                      reinterpret_cast<uint64_t>(window_buf), static_cast<int32_t>(fenceFd),
                      static_cast<int8_t>(mTargetCamera));

                struct private_handle_t* private_hndl =
                    (struct private_handle_t*)window_buf->handle;
                if (private_hndl) {
                    auto fileDes = (void*)(uintptr_t)(private_hndl->fd);

                    mBufferUnits.emplace_back(window_buf, fenceFd, fileDes);
                    fileDescriptors.push_back(fileDes);

                    fillBufferMetaData(private_hndl, provider->getBufferInputDesc());
                }
                else {
                    MLOGD(LogFuncId::NRVC,
                          LogId::CameraRenderer_connectToBufferProvider_window_buf_handle_is_null,
                          static_cast<int8_t>(mTargetCamera));
                    break;
                }
            }
            else {
                MLOGD(
                    LogFuncId::NRVC,
                    LogId::
                        CameraRenderer_connectToBufferProvider_Dequeue_buffer_failed_for_stream_fence_error,
                    static_cast<int32_t>(fenceFd), static_cast<int32_t>(err),
                    static_cast<int8_t>(mTargetCamera));
                break;
            }
        }

        if (mBufferUnits.size() <= static_cast<uint32_t>(mMinNumUndequeuedBuffers)) {
            MLOGE(LogFuncId::NRVC,
                  LogId::CameraRenderer_connectToBufferProvider_dequeued_buffers_less_than_minimum,
                  static_cast<uint32_t>(mBufferUnits.size()),
                  static_cast<int32_t>(mMinNumUndequeuedBuffers),
                  static_cast<int8_t>(mTargetCamera));

            break;
        }

        bool isError{false};

        for (auto& unit : mBufferUnits) {
            int err = wnd->cancelBuffer(wnd, unit.nativeBuffer, unit.fenceFd);
            if (err) {
                MLOGE(
                    LogFuncId::NRVC,
                    LogId::
                        CameraRenderer_connectToBufferProvider_Cancel_buffer_failed_error_window_fence,
                    static_cast<int32_t>(err), static_cast<int32_t>(unit.fenceFd),
                    reinterpret_cast<uint64_t>(unit.nativeBuffer),
                    static_cast<int8_t>(mTargetCamera));
                isError = true;
                break;
            }
        }

        if (isError) {
            break;
        }

        if (!provider->submitBuffers(fileDescriptors)) {
            MLOGE(LogFuncId::NRVC,
                  LogId::CameraRenderer_connectToBufferProvider_failed_to_submit_buffers,
                  static_cast<int8_t>(mTargetCamera));
            break;
        }

        MLOGD(LogFuncId::NRVC,
              LogId::CameraRenderer_connectToBufferProvider_Renderer_connected_successfully,
              static_cast<int8_t>(mTargetCamera));

        mProvider = provider;
        mConnected = true;
        result = true;
        if (mAnalogueCameraChecker.check(mTargetCamera)) {
            auto height = (mProvider) ? mProvider->getBufferHeight() : 0u;
            auto stride = (mProvider) ? mProvider->getBufferStride() : 0u;
            std::unique_ptr<WeaveHandler> weaveHandler(std::make_unique<WeaveHandler>(
                mOptionCamType, height, stride, mDisplayWidth, mDisplayHeight));
            mWeaveHandler = std::move(weaveHandler);
            mFirstWeave = true;
            MLOGD(LogFuncId::NRVC, LogId::CameraRenderer_connectToBufferProvider_createWeaveHandler,
                  static_cast<int32_t>(height), static_cast<int32_t>(stride),
                  static_cast<int32_t>(mDisplayWidth), static_cast<int32_t>(mDisplayHeight),
                  static_cast<int8_t>(mTargetCamera));
        }

    } while (false);

    if (!mConnected) {
        clearBuffers();
    }
    else {
        // Get buffers onwership from the window (surface)
        for (uint32_t i = 0; i < mBufferUnits.size(); ++i) {
            int fenceFd = 0;
            ANativeWindowBuffer* window_buf = nullptr;
            int res = wnd->dequeueBuffer(wnd, &window_buf, &fenceFd);
            if (res != 0) {
                MLOGE(LogFuncId::NRVC,
                      LogId::CameraRenderer_connectToBufferProvider_Get_buffers_onwership_error,
                      static_cast<int32_t>(res), static_cast<int8_t>(mTargetCamera));
            }
            MLOGD(LogFuncId::NRVC,
                  LogId::CameraRenderer_connectToBufferProvider_Get_buffers_onwership,
                  reinterpret_cast<uint64_t>(window_buf), static_cast<int32_t>(fenceFd),
                  static_cast<int32_t>(res), static_cast<int8_t>(mTargetCamera));
        }
        if (!applySettings()) {
            MLOGW(LogFuncId::NRVC,
                  LogId::CameraRenderer_connectToBufferProvider_failed_to_apply_settings,
                  static_cast<int8_t>(mTargetCamera));
        }
    }

    return result;
}

bool CameraRenderer::processBuffer(unsigned index, qcarcam_field_t field_type, int& qErr)
{
    bool result{false};

    do {
        if (!mConnected) {
            MLOGE(LogFuncId::NRVC,
                  LogId::CameraRenderer_ProcessBuffer_not_connected_failed_to_process,
                  static_cast<int8_t>(mTargetCamera));
            break;
        }

        if (mBufferUnits.empty() ||
            !(0 <= index && index < static_cast<unsigned>(mBufferUnits.size())) ||
            mBufferUnits[index].status != EBufferStatus::OWNED_BY_CAMERA) {
            MLOGW(LogFuncId::NRVC, LogId::CameraRenderer_processBuffer_buffer_not_owned_by_camera,
                  static_cast<int32_t>(index), static_cast<int8_t>(mTargetCamera),
                  static_cast<int32_t>(mBufferUnits.size()));
            break;
        }

        mBufferUnits[index].status = EBufferStatus::TRANSFER_TO_WINDOW;

        ANativeWindow* wnd = getSurface().get();
        if (!wnd) {
            MLOGE(LogFuncId::NRVC, LogId::CameraRenderer_processBuffer_Surface_is_null,
                  static_cast<int8_t>(mTargetCamera));
            break;
        }

        if (mAnalogueCameraChecker.check(mTargetCamera)) {
            if (mWeaveHandler) {
                mWeaveHandler->processWeave(mBufferUnits[index].nativeBuffer->handle, field_type);
            }
            else {
                MLOGW(LogFuncId::NRVC, LogId::CameraRenderer_processBuffer_WeaveHandler_is_nullptr);
                break;
            }
        }

        if (mFirstWeave) {
            mFirstWeave = false;
            break;
        }

        int err =
            wnd->queueBuffer(wnd, mBufferUnits[index].nativeBuffer, mBufferUnits[index].fenceFd);
        if (err) {
            MLOGW(LogFuncId::NRVC,
                  LogId::CameraRenderer_processBuffer_queueBuffer_returned_with_error,
                  static_cast<int32_t>(err), static_cast<int8_t>(mTargetCamera));
            mBufferUnits[index].status = EBufferStatus::TRANSFER_TO_CAMERA;

            qErr = err;

            break;
        }
        else {
            ++mWindowBuffCounter;
            mBufferUnits[index].status = EBufferStatus::OWNED_BY_WINDOW;
        }

        if (mWindowBuffCounter > mMinNumUndequeuedBuffers) {
            int fenceFd{NO_FENCE};
            ANativeWindowBuffer* window_buf{nullptr};
            result = wnd->dequeueBuffer(wnd, &window_buf, &fenceFd);
            if (result) {
                MLOGE(LogFuncId::NRVC,
                      LogId::CameraRenderer_processBuffer_dequeueBuffer_returned_with_error,
                      static_cast<int32_t>(result), static_cast<int8_t>(mTargetCamera));
                break;
            }
            else {
                --mWindowBuffCounter;

                bool found = false;
                for (uint32_t i = 0; i < mBufferUnits.size(); ++i) {
                    if (mBufferUnits[i].nativeBuffer == window_buf) {
                        found = true;
                        mBufferUnits[i].fenceFd = fenceFd;
                        mBufferUnits[i].status = EBufferStatus::TRANSFER_TO_CAMERA;
                        break;
                    }
                }
                if (!found) {
                    MLOGE(LogFuncId::NRVC, LogId::CameraRenderer_processBuffer_window_buf_not_found,
                          static_cast<int8_t>(mTargetCamera));
                }
            }
        }

        for (uint32_t i = 0; i < mBufferUnits.size(); ++i) {
            if (mBufferUnits[i].status == EBufferStatus::TRANSFER_TO_CAMERA) {
                if (mBufferUnits[i].fenceFd != NO_FENCE) {
                    int rc = sync_wait(mBufferUnits[i].fenceFd, 0);
                    if (rc != 0) {
                        continue;  // buff is not ready
                    }
                    close(mBufferUnits[i].fenceFd);
                    mBufferUnits[i].fenceFd = NO_FENCE;
                }

                if (mProvider->releaseBuffer(i)) {
                    mBufferUnits[i].status = EBufferStatus::OWNED_BY_CAMERA;
                }
            }
        }

        result = true;

    } while (false);

    return result;
}

void CameraRenderer::disconnectFromBufferProvider()
{
    if (mConnected) {
        ANativeWindow* wnd = getSurface().get();
        if (!wnd) {
            MLOGE(LogFuncId::NRVC,
                  LogId::CameraRenderer_disconnectFromBufferProvider_Surface_is_null,
                  static_cast<int8_t>(mTargetCamera));
            return;
        }

        // return buffers to the window
        for (uint32_t i = 0; i < mBufferUnits.size(); ++i) {
            int res = wnd->cancelBuffer(wnd, mBufferUnits[i].nativeBuffer, mBufferUnits[i].fenceFd);
            if (res != 0) {
                MLOGE(LogFuncId::NRVC,
                      LogId::CameraRenderer_disconnectFromBufferProvider_cancelBuffer,
                      static_cast<int32_t>(res), static_cast<int8_t>(mTargetCamera));
            }
        }

        auto ret = native_window_api_disconnect(wnd, NATIVE_WINDOW_API_CAMERA);
        if (ret) {
            MLOGE(
                LogFuncId::NRVC,
                LogId::
                    CameraRenderer_disconnectFromBufferProvider_failed_to_disconnect_from_camera_API,
                static_cast<int8_t>(mTargetCamera));
        }
        else {
            MLOGD(LogFuncId::NRVC,
                  LogId::CameraRenderer_disconnectFromBufferProvider_disconnected_from_camera_API,
                  static_cast<int8_t>(mTargetCamera));
        }

        clearBuffers();

        mConnected = false;
        mWeaveHandler.reset();
    }
}

bool CameraRenderer::setStartPositionX(int x)
{
    MLOGD(LogFuncId::NRVC, LogId::CameraRenderer_setStartPositionX_setStartPositionX,
          static_cast<int8_t>(mTargetCamera));

    bool result{false};

    auto cameraSurface = mCameraSurfaceHolder.lock();

    if (cameraSurface && cameraSurface->operator bool()) {
        std::lock_guard<std::mutex> lock(mSettingsMutex);
        mX = x;

        updateCameraPosition();

        result = true;
        MLOGD(LogFuncId::NRVC, LogId::CameraRenderer_setStartPositionX_new_position_x_y,
              static_cast<int32_t>(x), static_cast<int32_t>(mY.load()),
              static_cast<int8_t>(mTargetCamera));
    }
    else {
        MLOGE(LogFuncId::NRVC, LogId::CameraRenderer_setStartPositionX_SurfaceControl_is_empty,
              static_cast<int8_t>(mTargetCamera));
    }

    return result;
}

bool CameraRenderer::getStartPositionX(int& x) const
{
    bool result{true};

    x = mX.load();

    return result;
}

bool CameraRenderer::updateVerticalCameraPosition(int y, unsigned surfaceHeight)
{
    status_t status = NO_ERROR;

    auto cameraSurface = mCameraSurfaceHolder.lock();

    if (cameraSurface && cameraSurface->operator bool()) {
        y = calculateVerticalPosition(y, surfaceHeight);
        auto status = cameraSurface->setPosition(mX.load(), y);

        if (NO_ERROR != status) {
            MLOGE(LogFuncId::NRVC,
                  LogId::CameraRenderer_updateVerticalCameraPosition_setPositionXY_failed_status,
                  static_cast<int32_t>(mX.load()), static_cast<int32_t>(y),
                  static_cast<int32_t>(status), static_cast<int8_t>(mTargetCamera));
        }
    }
    else {
        status = BAD_VALUE;
        MLOGE(LogFuncId::NRVC,
              LogId::CameraRenderer_updateVerticalCameraPosition_SurfaceControl_is_null,
              static_cast<int8_t>(mTargetCamera));
    }

    return NO_ERROR == status;
}

bool CameraRenderer::setStartPositionY(int y)
{
    MLOGD(LogFuncId::NRVC, LogId::CameraRenderer_setStartPositionY_setStartPositionY,
          static_cast<int8_t>(mTargetCamera));

    bool result{false};

    std::lock_guard<std::mutex> lock(mSettingsMutex);
    if (updateVerticalCameraPosition(y, mSurfaceHeight)) {
        mY = y;

        updateCameraPosition();

        result = true;
        MLOGD(LogFuncId::NRVC, LogId::CameraRenderer_setStartPositionY_new_position_x_y,
              static_cast<int32_t>(mX.load()), static_cast<int32_t>(y),
              static_cast<int8_t>(mTargetCamera));
    }
    else {
        MLOGD(LogFuncId::NRVC, LogId::CameraRenderer_setStartPositionY_new_position_x_y_failed,
              static_cast<int32_t>(mX.load()), static_cast<int32_t>(y),
              static_cast<int8_t>(mTargetCamera));
    }

    return result;
}

bool CameraRenderer::getStartPositionY(int& y) const
{
    bool result{true};

    y = mY.load();

    return result;
}

bool CameraRenderer::setTop(int top)
{
    bool result{true};

    MLOGD(LogFuncId::NRVC, LogId::CameraRenderer_setTop, static_cast<int32_t>(top),
          static_cast<int8_t>(mTargetCamera));

    if (mTop != top) {
        std::lock_guard<std::mutex> lock(mSettingsMutex);
        auto oldTop = mTop.exchange(top);

        result = applySettings();
        if (!result) {
            mTop = oldTop;
        }
    }

    return result;
}

bool CameraRenderer::getTop(int& top) const
{
    bool result{true};

    top = mTop;

    return result;
}

bool CameraRenderer::setDown(int down)
{
    bool result{true};

    MLOGD(LogFuncId::NRVC, LogId::CameraRenderer_setDown, static_cast<int32_t>(down),
          static_cast<int8_t>(mTargetCamera));

    if (mDown != down) {
        std::lock_guard<std::mutex> lock(mSettingsMutex);
        auto oldDown = mDown.exchange(down);

        result = applySettings();
        if (!result) {
            mDown = oldDown;
        }
    }

    return result;
}

bool CameraRenderer::getDown(int& down) const
{
    bool result{true};

    down = mDown;

    return result;
}

bool CameraRenderer::setLeft(int left)
{
    bool result{true};

    MLOGD(LogFuncId::NRVC, LogId::CameraRenderer_setLeft, static_cast<int32_t>(left),
          static_cast<int8_t>(mTargetCamera));

    if (mLeft != left) {
        std::lock_guard<std::mutex> lock(mSettingsMutex);
        auto oldLeft = mLeft.exchange(left);

        result = applySettings();
        if (!result) {
            mLeft = oldLeft;
        }
    }

    return result;
}

bool CameraRenderer::getLeft(int& left) const
{
    bool result{true};

    left = mLeft;

    return result;
}

bool CameraRenderer::setRight(int right)
{
    bool result{true};

    MLOGD(LogFuncId::NRVC, LogId::CameraRenderer_setRight, static_cast<int32_t>(right),
          static_cast<int8_t>(mTargetCamera));

    if (mRight != right) {
        std::lock_guard<std::mutex> lock(mSettingsMutex);
        auto oldRight = mRight.exchange(right);

        result = applySettings();
        if (!result) {
            mRight = oldRight;
        }
    }

    return result;
}

bool CameraRenderer::getRight(int& right) const
{
    bool result{true};

    right = mRight;

    return result;
}

bool CameraRenderer::getAppear(int& appear) const
{
    auto result = true;

    appear = mAppear;

    return result;
}

bool CameraRenderer::setAppear(int appear)
{
    bool result = true;

    if (mAppear != appear) {
        std::lock_guard<std::mutex> lock(mSettingsMutex);
        auto oldAppear = mAppear.exchange(appear);

        result = applySettings();
        if (!result) {
            mAppear = oldAppear;
        }
    }

    return result;
}

bool CameraRenderer::getScaling(int& scaling) const
{
    auto result{true};

    scaling = mScaling;

    return result;
}

bool CameraRenderer::setScaling(int scaling)
{
    MLOGD(LogFuncId::NRVC, LogId::CameraRenderer_setScaling_setScaling,
          static_cast<int8_t>(mTargetCamera));

    bool result = true;

    if (mScaling != scaling) {
        std::lock_guard<std::mutex> lock(mSettingsMutex);
        auto oldScaling = mScaling.exchange(scaling);

        result = applySettings();
        if (!result) {
            mScaling = oldScaling;
        }
    }

    return result;
}

bool CameraRenderer::getCropRect(android_native_rect_t& cropRect)
{
    MLOGD(LogFuncId::NRVC, LogId::CameraRenderer_getCropRect_getCropRect,
          static_cast<int8_t>(mTargetCamera));

    bool result{false};

    auto cameraSurface = mCameraSurfaceHolder.lock();

    if (mConnected) {
        CropType cropParams = mInitialCrop.getInitialCrop();
        int offset{cropParams.offset}, down{cropParams.down}, k{cropParams.divisionRatio};

        cropRect.left = mLeft;
        if (((offset >= 0) && (mTop < (std::numeric_limits<int>::max() - offset))) ||
            ((offset < 0) && (mTop > (std::numeric_limits<int>::min() - offset)))) {
            cropRect.top = offset + mTop;
        }
        unsigned bufferWidth = mProvider->getBufferWidth();
        if (bufferWidth <= std::numeric_limits<int>::max()) {
            __builtin_ssub_overflow(bufferWidth, mRight, &cropRect.right);
        }
        if (((down >= 0) && (mDown < (std::numeric_limits<int>::max() - down))) ||
            ((down < 0) && (mDown > (std::numeric_limits<int>::min() - down)))) {
            unsigned bufferHeight = mProvider->getBufferHeight();
            if (bufferHeight <= std::numeric_limits<int>::max()) {
                int32_t aggDown = down + mDown;
                int rat = static_cast<int>(bufferHeight) / k;
                __builtin_ssub_overflow(rat, aggDown, &cropRect.bottom);
            }
        }
        if (cameraSurface && !cameraSurface->isSurfaceVisible()) {
            MLOGD(LogFuncId::NRVC, LogId::CameraRenderer_getCropRect_user_crop_target_crop,
                  static_cast<int32_t>(mLeft.load()), static_cast<int32_t>(mTop.load()),
                  static_cast<int32_t>(mRight.load()), static_cast<int32_t>(mDown.load()),
                  static_cast<int32_t>(cropRect.left), static_cast<int32_t>(cropRect.top),
                  static_cast<int32_t>(cropRect.right), static_cast<int32_t>(cropRect.bottom),
                  static_cast<int8_t>(mTargetCamera));
        }

        result = true;
    }
    else {
        MLOGE(LogFuncId::NRVC, LogId::CameraRenderer_getCropRect_renderer_not_connected,
              static_cast<int8_t>(mTargetCamera));
    }

    return result;
}

bool CameraRenderer::applyCropping(ANativeWindow* window, const android_native_rect_t& cropRect)
{
    bool result{false};

    do {
        if (!window) {
            MLOGE(LogFuncId::NRVC, LogId::CameraRenderer_applyCropping_native_window_is_null,
                  static_cast<int8_t>(mTargetCamera));
            break;
        }

        if (cropRect.left >= cropRect.right || cropRect.top >= cropRect.bottom) {
            MLOGE(LogFuncId::NRVC, LogId::CameraRenderer_applyCropping_failed_to_set_crop_oversize,
                  static_cast<int32_t>(cropRect.left), static_cast<int32_t>(cropRect.top),
                  static_cast<int32_t>(cropRect.right), static_cast<int32_t>(cropRect.bottom),
                  static_cast<int8_t>(mTargetCamera));
            break;
        }

        auto res = native_window_set_crop(window, &cropRect);

        if (res != ::android::OK) {
            MLOGE(LogFuncId::NRVC, LogId::CameraRenderer_applyCropping_failed_to_set_crop_status,
                  static_cast<int32_t>(cropRect.left), static_cast<int32_t>(cropRect.top),
                  static_cast<int32_t>(cropRect.right), static_cast<int32_t>(cropRect.bottom),
                  static_cast<int32_t>(res), static_cast<int8_t>(mTargetCamera));
            break;
        }

        MLOGD(LogFuncId::NRVC, LogId::CameraRenderer_applyCropping_set_crop,
              static_cast<int32_t>(cropRect.left), static_cast<int32_t>(cropRect.top),
              static_cast<int32_t>(cropRect.right), static_cast<int32_t>(cropRect.bottom),
              static_cast<int8_t>(mTargetCamera));

        result = true;

    } while (false);

    return result;
}

bool CameraRenderer::applySettings()
{
    MLOGD(LogFuncId::NRVC, LogId::CameraRenderer_applySettings_applySettings,
          static_cast<int8_t>(mTargetCamera));

    bool result{false};

    do {
        if (!mConnected) {
            MLOGE(LogFuncId::NRVC, LogId::CameraRenderer_applySettings_renderer_not_connected,
                  static_cast<int8_t>(mTargetCamera));
            break;
        }

        auto surface = getSurface();
        if (!surface.get()) {
            MLOGE(LogFuncId::NRVC, LogId::CameraRenderer_applySettings_surface_is_empty,
                  static_cast<int8_t>(mTargetCamera));
            break;
        }

        surface->setAsyncMode(true);

        ANativeWindow* wnd = surface.get();
        if (!wnd) {
            MLOGE(LogFuncId::NRVC, LogId::CameraRenderer_applySettings_native_window_is_empty,
                  static_cast<int8_t>(mTargetCamera));
            break;
        }

        android_native_rect_t crop{};
        if (!getCropRect(crop)) {
            MLOGE(LogFuncId::NRVC, LogId::CameraRenderer_applySettings_getCropRect_failed,
                  static_cast<int8_t>(mTargetCamera));
            break;
        }

        if (!applyCropping(wnd, crop)) {
            MLOGE(LogFuncId::NRVC, LogId::CameraRenderer_applySettings_applyCropping_failed,
                  static_cast<int8_t>(mTargetCamera));
            break;
        }

        uint32_t newSurfaceHeight = 0;
        uint32_t newSurfaceWidth = 0;
        auto clippingWidth = crop.right - crop.left;
        auto clippingHeight = crop.bottom - crop.top;

        if (clippingWidth <= 0 || clippingHeight <= 0) {
            MLOGW(LogFuncId::NRVC, LogId::CameraRenderer_applySettings_incorrectClippingSize,
                  static_cast<int32_t>(clippingWidth), static_cast<int32_t>(clippingHeight),
                  static_cast<int8_t>(mTargetCamera));

            break;
        }

        if (!applyScaling(clippingWidth,
                          clippingHeight * mInitialCrop.getInitialCrop().divisionRatio,
                          newSurfaceWidth, newSurfaceHeight)) {
            MLOGW(LogFuncId::NRVC, LogId::CameraRenderer_applySettings_applyScalingFailed,
                  static_cast<uint32_t>(newSurfaceHeight), static_cast<int8_t>(mTargetCamera));
            break;
        }

        if (newSurfaceHeight != mSurfaceHeight) {
            if (!updateVerticalCameraPosition(mY, newSurfaceHeight)) {
                MLOGW(LogFuncId::NRVC,
                      LogId::CameraRenderer_applySettings_updateVerticalOffsetFailed,
                      static_cast<int8_t>(mTargetCamera));

                break;
            }

            mSurfaceHeight = newSurfaceHeight;
        }

        mSurfaceWidth = newSurfaceWidth;

        updateCameraPosition();

        result = true;
    } while (false);

    return result;
}

void CameraRenderer::clearBuffers() { mBufferUnits.clear(); }

bool CameraRenderer::applyScaling(int clippingWidth,
                                  int clippingHeight,
                                  uint32_t& newSurfaceWidth,
                                  uint& newSurfaceHeight)
{
    MLOGD(LogFuncId::NRVC, LogId::CameraRenderer_applyScaling_applyScaling,
          static_cast<int8_t>(mTargetCamera));

    auto result = false;

    if (clippingWidth <= 0 || clippingHeight <= 0) {
        MLOGE(LogFuncId::NRVC, LogId::CameraRenderer_applyScaling_incorrectClippingSize,
              static_cast<int32_t>(clippingWidth), static_cast<int32_t>(clippingHeight),
              static_cast<int8_t>(mTargetCamera));
    }
    else if (clippingWidth <= static_cast<int>(mDisplayWidth) &&
             clippingHeight <= static_cast<int>(mDisplayHeight)) {
        result =
            clippingLessDisplay(clippingWidth, clippingHeight, newSurfaceWidth, newSurfaceHeight);
    }
    else if (clippingWidth > static_cast<int>(mDisplayWidth) &&
             clippingHeight > static_cast<int>(mDisplayHeight)) {
        result =
            clippingMoreDisplay(clippingWidth, clippingHeight, newSurfaceWidth, newSurfaceHeight);
    }
    else if (clippingWidth > static_cast<int>(mDisplayWidth) ||
             clippingHeight > static_cast<int>(mDisplayHeight)) {
        result = clippingSideModeDisplay(clippingWidth, clippingHeight, newSurfaceWidth,
                                         newSurfaceHeight);
    }
    return result;
}

bool CameraRenderer::clippingLessDisplay(int clippingWidth,
                                         int clippingHeight,
                                         uint32_t& newSurfaceWidth,
                                         uint& newSurfaceHeight)
{
    MLOGD(LogFuncId::NRVC, LogId::CameraRenderer_clippingLessDisplay_clippingLessDisplay,
          static_cast<int32_t>(clippingWidth), static_cast<int32_t>(clippingHeight));

    auto result = false;
    if (mScaling == IEMDisplayControl::SCALING_UPSCALING) {
        if (mAppear == IEMDisplayControl::APPEAR_FULLSCREEN ||
            (mAppear == IEMDisplayControl::APPEAR_DEFAULT &&
             mAnalogueCameraChecker.check(mTargetCamera))) {
            if ((result = updateSurfaceSize(mDisplayWidth, mDisplayHeight))) {
                newSurfaceHeight = mDisplayHeight;
                newSurfaceWidth = mDisplayWidth;
            }
        }
        else {
            result = updateCameraSizeWithAspectRatio(clippingWidth, clippingHeight, newSurfaceWidth,
                                                     newSurfaceHeight);
        }
    }
    else if ((result = updateSurfaceSize(clippingWidth, clippingHeight))) {
        newSurfaceHeight = clippingHeight;
        newSurfaceWidth = clippingWidth;
    }

    return result;
}

bool CameraRenderer::clippingMoreDisplay(int clippingWidth,
                                         int clippingHeight,
                                         uint32_t& newSurfaceWidth,
                                         uint& newSurfaceHeight)
{
    MLOGD(LogFuncId::NRVC, LogId::CameraRenderer_clippingMoreDisplay_clippingMoreDisplay,
          static_cast<int32_t>(clippingWidth), static_cast<int32_t>(clippingHeight));

    auto result = false;
    if (mScaling == IEMDisplayControl::SCALING_UPSCALING ||
        mScaling == IEMDisplayControl::SCALING_DEFAULT) {
        if ((result = updateSurfaceSize(clippingWidth, clippingHeight))) {
            newSurfaceHeight = clippingHeight;
            newSurfaceWidth = clippingWidth;
        }
    }
    else if (mScaling == IEMDisplayControl::SCALING_DOWNSCALING) {
        if (mAppear == IEMDisplayControl::APPEAR_DEFAULT) {
            result = updateCameraSizeWithAspectRatio(clippingWidth, clippingHeight, newSurfaceWidth,
                                                     newSurfaceHeight);
        }
        else if ((result = updateSurfaceSize(mDisplayWidth, mDisplayHeight))) {
            newSurfaceHeight = mDisplayHeight;
            newSurfaceWidth = mDisplayWidth;
        }
    }
    return result;
}

bool CameraRenderer::clippingSideModeDisplay(int clippingWidth,
                                             int clippingHeight,
                                             uint32_t& newSurfaceWidth,
                                             uint& newSurfaceHeight)
{
    MLOGD(LogFuncId::NRVC, LogId::CameraRenderer_clippingSideModeDisplay_clippingSideModeDisplay,
          static_cast<int32_t>(clippingWidth), static_cast<int32_t>(clippingHeight));

    auto result = false;
    if (mAppear == IEMDisplayControl::APPEAR_FULLSCREEN) {
        if ((result = updateSurfaceSize(mDisplayWidth, mDisplayHeight))) {
            newSurfaceHeight = mDisplayHeight;
            newSurfaceWidth = mDisplayWidth;
        }
    }
    else {
        if (mScaling == IEMDisplayControl::SCALING_DEFAULT) {
            if ((result = updateSurfaceSize(clippingWidth, clippingHeight))) {
                newSurfaceHeight = clippingHeight;
                newSurfaceWidth = clippingWidth;
            }
        }
        else {
            int width = mDisplayWidth;
            int height = mDisplayHeight;

            recalculateSurfaceSize(clippingWidth, clippingHeight, width, height,
                                   mScaling == IEMDisplayControl::SCALING_UPSCALING);

            if ((result = updateSurfaceSize(width, height))) {
                newSurfaceHeight = height;
                newSurfaceWidth = width;
            }
        }
    }
    return result;
}

void CameraRenderer::recalculateSurfaceSize(int clippingWidth,
                                            int clippingHeight,
                                            int& width,
                                            int& height,
                                            bool upscaling)
{
    if (upscaling) {
        if (clippingWidth > static_cast<int>(mDisplayWidth)) {
            width = static_cast<int>(
                static_cast<float>(clippingWidth) *
                (static_cast<float>(mDisplayHeight) / static_cast<float>(clippingHeight)));
            height = mDisplayHeight;
        }
        else {
            height = static_cast<int>(
                static_cast<float>(clippingHeight) *
                (static_cast<float>(mDisplayWidth) / static_cast<float>(clippingWidth)));
            width = mDisplayWidth;
        }
    }
    else {
        if (clippingWidth > static_cast<int>(mDisplayWidth)) {
            height = static_cast<int>(
                static_cast<float>(clippingHeight) *
                (static_cast<float>(mDisplayWidth) / static_cast<float>(clippingWidth)));
            width = mDisplayWidth;
        }
        else {
            width = static_cast<int>(
                static_cast<float>(clippingWidth) *
                (static_cast<float>(mDisplayHeight) / static_cast<float>(clippingHeight)));
            height = mDisplayHeight;
        }
    }

    if (width < 1) {
        MLOGE(LogFuncId::NRVC, LogId::CameraRenderer_recalculateSurfaceSize_incorrectSurfaceWidth,
              static_cast<int32_t>(width), static_cast<int8_t>(mTargetCamera));
    }

    if (height < 1) {
        MLOGE(LogFuncId::NRVC, LogId::CameraRenderer_recalculateSurfaceSize_incorrectSurfaceHeight,
              static_cast<int32_t>(height), static_cast<int8_t>(mTargetCamera));
    }

    MLOGI(LogFuncId::NRVC, LogId::CameraRenderer_recalculateSurfaceSize,
          static_cast<int32_t>(width), static_cast<int32_t>(height),
          static_cast<int8_t>(mTargetCamera));
}

bool CameraRenderer::updateCameraSizeWithAspectRatio(int clippingWidth,
                                                     int clippingHeight,
                                                     uint32_t& newSurfaceWidth,
                                                     uint& newSurfaceHeight)
{
    MLOGD(LogFuncId::NRVC, LogId::CameraRenderer_updateCameraSizeWithAspectRatio,
          static_cast<int32_t>(clippingWidth), static_cast<int32_t>(clippingHeight),
          static_cast<int8_t>(mTargetCamera));

    auto result = false;
    auto clipAreaWidth = static_cast<float>(clippingWidth);
    auto clipAreaHeight = static_cast<float>(clippingHeight);
    auto displayWidth = static_cast<float>(mDisplayWidth);
    auto displayHeight = static_cast<float>(mDisplayHeight);

    if (displayWidth > 0 && displayHeight > 0) {
        auto cameraAspectRatio = clipAreaWidth / clipAreaHeight;
        auto displayAspectRatio = displayWidth / displayHeight;

        int32_t scaledClipAreaWidth;
        int32_t scaledClipAreaHeight;

        if (cameraAspectRatio > displayAspectRatio) {
            scaledClipAreaWidth = displayWidth;
            scaledClipAreaHeight = displayWidth / cameraAspectRatio + 0.5;
        }
        else {
            scaledClipAreaWidth = displayHeight * cameraAspectRatio + 0.5;
            scaledClipAreaHeight = displayHeight;
        }

        if ((result = updateSurfaceSize(scaledClipAreaWidth, scaledClipAreaHeight))) {
            newSurfaceHeight = scaledClipAreaHeight;
            newSurfaceWidth = scaledClipAreaWidth;
        }
    }
    else {
        if (displayWidth < 0) {
            MLOGE(LogFuncId::NRVC,
                  LogId::CameraRenderer_updateCameraSizeWithAspectRatio_incorrectDisplayWidth,
                  static_cast<float>(displayWidth), static_cast<int8_t>(mTargetCamera));
        }
        else {
            MLOGE(LogFuncId::NRVC,
                  LogId::CameraRenderer_updateCameraSizeWithAspectRatio_incorrectDisplayHeight,
                  static_cast<float>(displayHeight), static_cast<int8_t>(mTargetCamera));
        }
    }

    return result;
}

bool CameraRenderer::updateSurfaceSize(int32_t newWidth, int32_t newHeight)
{
    auto cameraSurface = mCameraSurfaceHolder.lock();
    auto result = false;

    MLOGI(LogFuncId::NRVC, LogId::CameraRenderer_updateSurfaceSize_updateSurfaceSize,
          static_cast<int32_t>(newWidth), static_cast<int32_t>(newHeight),
          static_cast<int8_t>(mTargetCamera));

    do {
        if (newWidth < 1 || newHeight < 1) {
            MLOGE(LogFuncId::NRVC, LogId::CameraRenderer_updateSurfaceSize_incorrectSurfaceSize,
                  static_cast<int32_t>(newWidth), static_cast<int32_t>(newHeight),
                  static_cast<int8_t>(mTargetCamera));
            break;
        }

        if (cameraSurface && !cameraSurface->operator bool()) {
            MLOGE(LogFuncId::NRVC, LogId::CameraRenderer_updateSurfaceSize_SurfaceControlNull,
                  static_cast<int8_t>(mTargetCamera));
            break;
        }

        auto status = cameraSurface->setSize(newWidth, newHeight);
        if (::android::OK != status) {
            MLOGE(LogFuncId::NRVC, LogId::CameraRenderer_updateSurfaceSize_setSurfaceSizeFailed,
                  static_cast<int32_t>(status), static_cast<int8_t>(mTargetCamera));
            break;
        }

        MLOGI(LogFuncId::NRVC, LogId::CameraRenderer_updateSurfaceSize_setSurfaceSizeSuccess,
              static_cast<int8_t>(mTargetCamera));

        result = true;
    } while (false);

    return result;
}

void CameraRenderer::fillBufferMetaData(struct private_handle_t* private_hndl,
                                        const qcarcam_input_desc_t inputDesc)
{
    if (private_hndl != nullptr) {
        ColorSpace_t colorSpace = ITU_R_601_FR;
        bool result{true};

        switch (inputDesc) {
        case QCARCAM_INPUT_TYPE_EXT_REAR:
            colorSpace = ITU_R_709;
            break;
        case QCARCAM_INPUT_TYPE_DIGITAL_MEDIA:
        case QCARCAM_INPUT_TYPE_ANALOG_MEDIA:
            // use ITU_R_601_FR
            break;
        default:
            MLOGE(LogFuncId::NRVC,
                  LogId::CameraRenderer_fillBufferMetaData_inputDesc_is_not_supported,
                  static_cast<uint32_t>(inputDesc), static_cast<int8_t>(mTargetCamera));

            result = false;
            break;
        }

        if (result) {
            setMetaData(private_hndl, UPDATE_COLOR_SPACE, &colorSpace);
            MLOGD(LogFuncId::NRVC, LogId::CameraRenderer_fillBufferMetaData_set_buffer_meta_data, 0,
                  static_cast<uint32_t>(colorSpace), static_cast<int8_t>(mTargetCamera));
        }
    }
    else {
        MLOGE(LogFuncId::NRVC, LogId::CameraRenderer_fillBufferMetaData_handler_is_nullptr,
              static_cast<int8_t>(mTargetCamera));
    }
}

void CameraRenderer::updateCameraPosition()
{
    auto cameraSurface = mCameraSurfaceHolder.lock();

    int64_t startX = mX;
    int64_t startY = mY;

    if (mDisplayWidth > mSurfaceWidth) {
        startX = ((static_cast<int64_t>(mDisplayWidth) - mSurfaceWidth) >> 1u) + mX;
    }

    if (mDisplayHeight > mSurfaceHeight) {
        startY = ((static_cast<int64_t>(mDisplayHeight) - mSurfaceHeight) >> 1u) + mY;
    }

    if (cameraSurface->setPosition(startX, startY) == ::android::OK) {
        MLOGW(LogFuncId::NRVC, LogId::CameraRenderer_updateCameraPosition_UpdateCameraPositionTo,
              static_cast<int32_t>(startX), static_cast<int32_t>(startY),
              static_cast<int8_t>(mTargetCamera));
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::CameraRenderer_updateCameraPosition_FailedToSetPosition,
              static_cast<int32_t>(startX), static_cast<int32_t>(startY),
              static_cast<int8_t>(mTargetCamera));
    }
}

int CameraRenderer::calculateVerticalPosition(int y, int surfaceHeight)
{
    // invert Y axis to bind a renderer surface to the left bottom (instead of top) corner
    uint32_t res = mDisplayHeight - surfaceHeight;
    if (res > mDisplayHeight || res < static_cast<uint32_t>(y)) {
        MLOGD(LogFuncId::NRVC, LogId::CameraRenderer_calculateVerticalPosition_int_wrap,
              static_cast<uint32_t>(mDisplayHeight), static_cast<int32_t>(surfaceHeight),
              static_cast<int32_t>(y), static_cast<int8_t>(mTargetCamera));
    }
    else {
        res = res - y;
    }
    return res;
}
