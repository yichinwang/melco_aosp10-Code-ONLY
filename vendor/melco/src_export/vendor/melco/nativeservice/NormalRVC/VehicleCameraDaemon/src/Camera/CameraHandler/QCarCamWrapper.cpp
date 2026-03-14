/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "QCarCamWrapper.h"
#include "Log/VehicleCameraDaemonLog.h"

#include <algorithm>
#include <iterator>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

bool QCarCamWrapper::mIsQCarCamInit = false;
qcarcam_init_t QCarCamWrapper::mQCarCam_init = {};

QCarCamWrapper::QCarCamWrapper()
    : mHandle(nullptr)
{
    MLOGI(LogFuncId::NRVC, LogId::QCarCamWrapper_constructor);

    initQCarCam();
}

QCarCamWrapper::~QCarCamWrapper()
{
    MLOGI(LogFuncId::NRVC, LogId::QCarCamWrapper_desctructor);

    if (mIsQCarCamInit) {
        mIsQCarCamInit = false;
        qcarcam_uninitialize();
    }
}

void QCarCamWrapper::initQCarCam()
{
    if (!mIsQCarCamInit) {
        qcarcam_ret_t ret = QCARCAM_RET_OK;
        mQCarCam_init.version = QCARCAM_VERSION;
        mQCarCam_init.debug_tag = "qcarcam_ncd";

        ret = qcarcam_initialize(&mQCarCam_init);
        if (ret != QCARCAM_RET_OK) {
            MLOGW(LogFuncId::NRVC, LogId::QCarCamWrapper_initialize_qcarcam_Failed,
                  static_cast<uint8_t>(ret));
        }
        else {
            mIsQCarCamInit = true;
        }
        qcarcam_switch_to_logcat();
    }
}

qcarcam_ret_t QCarCamWrapper::queryInputs(std::vector<qcarcam_input_t>& inputs, uint32_t& retSize)
{
    qcarcam_ret_t err = QCARCAM_RET_FAILED;

    if (mIsQCarCamInit) {
        qcarcam_input_t* inputPtr = inputs.size() > 0 ? &inputs[0] : nullptr;
        err = qcarcam_query_inputs(inputPtr, inputs.size(), &retSize);
    }
    return err;
}

bool QCarCamWrapper::isEqual(qcarcam_hndl_t handle)
{
    std::lock_guard<std::mutex> lock(mHandleMutex);

    return mHandle == handle;
}

bool QCarCamWrapper::open(qcarcam_input_desc_t desc)
{
    std::lock_guard<std::mutex> lock(mHandleMutex);

    auto result = false;

    if (mIsQCarCamInit) {
        qcarcam_ret_t err = QCARCAM_RET_FAILED;

        if (mHandle != nullptr) {
            MLOGW(LogFuncId::NRVC, LogId::QCarCamWrapper_open_power_resume);
            err = qcarcam_power_resume(mHandle);
            MLOGW(LogFuncId::NRVC, LogId::QCarCamWrapper_open_cameraPowerResume, err);
        }

        if (QCARCAM_RET_OK != err || mHandle == nullptr) {
            MLOGW(LogFuncId::NRVC, LogId::QCarCamWrapper_open_camera_open);
            mHandle = qcarcam_open(desc);
            MLOGW(LogFuncId::NRVC, LogId::QCarCamWrapper_open_camera_open_end);
        }

        if (mHandle != nullptr) {
            notifyListeners<&ICameraStateListener::onCameraStateChanged>(ECameraState::Opened);
            result = true;
        }
        else {
            MLOGW(LogFuncId::NRVC, LogId::QCarCamWrapper_open_cameraOpenFailed);
        }
    }
    return result;
}

qcarcam_ret_t QCarCamWrapper::start()
{
    std::lock_guard<std::mutex> lock(mHandleMutex);

    qcarcam_ret_t err = QCARCAM_RET_FAILED;

    if (mHandle) {
        MLOGW(LogFuncId::NRVC, LogId::QCarCamWrapper_start_camera_start);
        err = qcarcam_start(mHandle);
        MLOGW(LogFuncId::NRVC, LogId::QCarCamWrapper_start_camera_start_end);
        if (QCARCAM_RET_OK != err) {
            MLOGW(LogFuncId::NRVC, LogId::QCarCamWrapper_start_cameraStartFailed,
                  static_cast<uint8_t>(err));
        }
        else {
            notifyListeners<&ICameraStateListener::onCameraStateChanged>(ECameraState::Started);
        }
    }

    return err;
}

qcarcam_ret_t QCarCamWrapper::close()
{
    MLOGW(LogFuncId::NRVC, LogId::QCarCamWrapper_close_startClosing);
    notifyListeners<&ICameraStateListener::onCameraStateChanged>(ECameraState::Closed);

    std::lock_guard<std::mutex> lock(mHandleMutex);
    MLOGW(LogFuncId::NRVC, LogId::QCarCamWrapper_close_mutexLocked);

    qcarcam_ret_t err = QCARCAM_RET_FAILED;

    if (mHandle) {
        MLOGW(LogFuncId::NRVC, LogId::QCarCamWrapper_close_power_suspend);
        err = qcarcam_power_suspend(mHandle);
        MLOGW(LogFuncId::NRVC, LogId::QCarCamWrapper_close_power_suspend_end,
              static_cast<uint8_t>(err));
    }

    if (QCARCAM_RET_OK != err) {
        MLOGW(LogFuncId::NRVC, LogId::QCarCamWrapper_close_close);
        err = qcarcam_close(mHandle);
        MLOGW(LogFuncId::NRVC, LogId::QCarCamWrapper_close_close_end);
        mHandle = nullptr;
    }

    MLOGW(LogFuncId::NRVC, LogId::QCarCamWrapper_close_finished, static_cast<uint8_t>(err));

    return err;
}

qcarcam_ret_t QCarCamWrapper::stop()
{
    std::lock_guard<std::mutex> lock(mHandleMutex);

    qcarcam_ret_t err = QCARCAM_RET_FAILED;

    if (mHandle) {
        MLOGW(LogFuncId::NRVC, LogId::QCarCamWrapper_stop_camera_stop);
        err = qcarcam_stop(mHandle);
        MLOGW(LogFuncId::NRVC, LogId::QCarCamWrapper_stop_camera_stop_end);
        if (QCARCAM_RET_OK != err) {
            MLOGW(LogFuncId::NRVC, LogId::QCarCamWrapper_stop_cameraStopFailed,
                  static_cast<uint8_t>(err));
        }
        else {
            notifyListeners<&ICameraStateListener::onCameraStateChanged>(ECameraState::Stopped);
        }
    }

    return err;
}

qcarcam_ret_t QCarCamWrapper::getParam(qcarcam_param_t param, qcarcam_param_value_t& value)
{
    std::lock_guard<std::mutex> lock(mHandleMutex);

    qcarcam_ret_t err = QCARCAM_RET_FAILED;

    if (mHandle) {
        err = qcarcam_g_param(mHandle, param, &value);
    }

    return err;
}

qcarcam_ret_t QCarCamWrapper::setParam(qcarcam_param_t param, const qcarcam_param_value_t& value)
{
    std::lock_guard<std::mutex> lock(mHandleMutex);

    qcarcam_ret_t err = QCARCAM_RET_FAILED;

    if (mHandle) {
        err = qcarcam_s_param(mHandle, param, &value);
    }

    return err;
}

qcarcam_ret_t QCarCamWrapper::setBuffers(qcarcam_buffers_t& buffers)
{
    std::lock_guard<std::mutex> lock(mHandleMutex);

    qcarcam_ret_t err = QCARCAM_RET_FAILED;

    if (mHandle) {
        err = qcarcam_s_buffers(mHandle, &buffers);
    }

    return err;
}

qcarcam_ret_t QCarCamWrapper::getFrame(qcarcam_frame_info_t& frameInfo,
                                       std::chrono::nanoseconds timeout,
                                       uint32_t flags)
{
    std::lock_guard<std::mutex> lock(mHandleMutex);

    qcarcam_ret_t err = QCARCAM_RET_FAILED;

    if (mHandle) {
        err = qcarcam_get_frame(mHandle, &frameInfo, timeout.count(), flags);
    }

    return err;
}

qcarcam_ret_t QCarCamWrapper::releaseFrame(uint32_t idx)
{
    std::lock_guard<std::mutex> lock(mHandleMutex);

    qcarcam_ret_t err = QCARCAM_RET_FAILED;

    if (mHandle) {
        err = qcarcam_release_frame(mHandle, idx);
    }

    return err;
}

bool QCarCamWrapper::isOpened() const
{
    std::lock_guard<std::mutex> lock(mHandleMutex);

    return mHandle != nullptr;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
