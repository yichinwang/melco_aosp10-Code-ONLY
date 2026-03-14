/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Camera/CameraHandler/CameraHandler.h"
#include "Log/VehicleCameraDaemonLog.h"

#include <chrono>
#include <gralloc_priv.h>
#include <signal.h>
#include <string>
#include <unistd.h>
#include <utils/Errors.h>

using namespace android;
using namespace com::mitsubishielectric::ahu::normalrvc;
using std::chrono_literals::operator""ms;
using std::chrono::duration_cast;
using std::chrono::nanoseconds;

namespace {
const unsigned int QCARCAM_API_VERSION = (QCARCAM_VERSION_MAJOR << 8) | (QCARCAM_VERSION_MINOR);
};  // namespace

CameraHandler::CameraHandler(const ECameraTarget targetCamera,
                             IBufferConsumer& renderer,
                             IFrameRateManager& stats,
                             ISurfaceErrorHandler& surfaceErrorHandler,
                             const std::shared_ptr<IQCarCamWrapper>& wrapper,
                             IQCarCamEventSubscriber& qCarCamSubscriber,
                             qcarcam_input_desc_t cameraType)
    : mCameraState{0}
    , mTargetCamera{targetCamera}
    , mRenderer{renderer}
    , mFrameRateManager{stats}
    , mSurfaceErrorHandler{surfaceErrorHandler}
    , mQCarCamWrapper{wrapper}
    , mQCarCamSubscriber{qCarCamSubscriber}
    , mCameraType{cameraType}
    , mIsFirstFrame{true}
    , mIsFramePaused{false}
{
    mSurfaceErrorHandler.addSurfaceRecoverStatusListener(*this);
}

CameraHandler::~CameraHandler() { mSurfaceErrorHandler.removeSurfaceRecoverStatusListener(*this); }

bool CameraHandler::initialize()
{
    MLOGD(LogFuncId::NRVC, LogId::CameraHandler_initialize, static_cast<int8_t>(mTargetCamera));
    std::lock_guard<std::mutex> lock(mInitializeMutex);

    if (!mCameraState.test(EStateInitializedBit)) {
        if (!queryVideoInput()) {
            MLOGW(LogFuncId::NRVC, LogId::CameraHandler_initialize_Query_inputs_failed,
                  static_cast<int8_t>(mTargetCamera));
        }
        else {
            MLOGD(LogFuncId::NRVC, LogId::CameraHandler_initialize_Query_inputs_succeeded,
                  static_cast<int8_t>(mTargetCamera));
            mCameraState.set(EStateInitializedBit);
        }
    }

    return mCameraState.test(EStateInitializedBit);
}

bool CameraHandler::openCamera()
{
    MLOGD(LogFuncId::NRVC, LogId::CameraHandler_openCamera, static_cast<int8_t>(mTargetCamera));

    auto result = false;

    if (initialize()) {
        result = mQCarCamWrapper->open(mInput->desc);

        mQCarCamSubscriber.subscribe(mQCarCamWrapper);

        if (!result) {
            MLOGW(LogFuncId::NRVC, LogId::CameraHandler_openCamera_Failed_to_open_camera,
                  static_cast<int8_t>(mTargetCamera));
        }
    }
    else {
        MLOGE(LogFuncId::NRVC, LogId::CameraHandler_openCamera_Initialize_failed,
              static_cast<int8_t>(mTargetCamera));
    }

    return result;
}

bool CameraHandler::connectCamera()
{
    bool result{true};
    int qErr{0};
    if (!mCameraState.test(EStateConnectedBit)) {
        if (mRenderer.connectToBufferProvider(this, qErr)) {
            mCameraState.set(EStateConnectedBit);
            MLOGD(LogFuncId::NRVC,
                  LogId::CameraHandler_connectCamera_Connected_to_renderer_successfully,
                  static_cast<int8_t>(qErr), static_cast<int8_t>(mTargetCamera));
        }
        else {
            MLOGW(LogFuncId::NRVC,
                  LogId::CameraHandler_connectCamera_Cant_connect_camera_to_surface,
                  static_cast<int8_t>(mTargetCamera));
            if (qErr == android::DEAD_OBJECT && mCameraState.test(EStatePendingConnectionBit)) {
                mSurfaceErrorHandler.onErrorReceived();
            }
            result = false;
        }
    }
    else {
        MLOGD(LogFuncId::NRVC,
              LogId::CameraHandler_connectCamera_Camera_already_connected_to_renderer,
              static_cast<int8_t>(mTargetCamera));
    }

    return result;
}

void CameraHandler::disconnectCamera()
{
    if (mCameraState.test(EStateConnectedBit)) {
        mRenderer.disconnectFromBufferProvider();
        mCameraState.reset(EStateConnectedBit);
        MLOGD(LogFuncId::NRVC,
              LogId::CameraHandler_disconnectCamera_Disconnected_from_renderer_successfully,
              static_cast<int8_t>(mTargetCamera));
    }
    else {
        MLOGD(LogFuncId::NRVC,
              LogId::CameraHandler_disconnectCamera_Camera_already_disconnected_from_renderer,
              static_cast<int8_t>(mTargetCamera));
    }
}

void CameraHandler::onSurfacesRecovered()
{
    MLOGD(LogFuncId::NRVC, LogId::CameraHandler_onSurfacesRecovered,
          static_cast<int8_t>(mTargetCamera));

    if (mCameraState.test(EStatePendingConnectionBit)) {
        MLOGD(LogFuncId::NRVC, LogId::CameraHandler_onSurfacesRecovered_reconnect_to_renderer,
              static_cast<int8_t>(mTargetCamera));
        mCameraState.reset(EStatePendingConnectionBit);
        connectCamera();
    }
    else if (mCameraState.test(EStateStartedBit)) {
        MLOGD(LogFuncId::NRVC, LogId::CameraHandler_onSurfacesRecovered_process_stop_start,
              static_cast<int8_t>(mTargetCamera));
        stop();
        if (!mCameraState.test(EStateFramesPendingSurfacesRecoveringBit)) {
            // Need to keep suspend camera paused
            std::lock_guard<std::mutex> lock(mFrameMutex);
            mIsFramePaused = true;
        }
        else {
            mCameraState.reset(EStateFramesPendingSurfacesRecoveringBit);
        }

        start();
    }
}

unsigned CameraHandler::getBufferWidth() const { return (mInput) ? mInput->res[0].width : 0u; }

unsigned CameraHandler::getBufferHeight() const { return (mInput) ? mInput->res[0].height : 0u; }

unsigned CameraHandler::getBufferStride() const
{
    return (mInput) ? getQCarCamStride(mInput->color_fmt[0], mInput->res[0].width) : 0u;
}

bool CameraHandler::releaseBuffer(unsigned index)
{
    bool result{false};
    do {
        if (!mCameraState.test(EStateStartedBit)) {
            MLOGW(LogFuncId::NRVC, LogId::CameraHandler_releaseBuffer_camera_already_stopped,
                  static_cast<int8_t>(mTargetCamera));
            break;
        }

        if (!mQCarCamWrapper) {
            MLOGW(LogFuncId::NRVC, LogId::CameraHandler_releaseBuffer_QCarCam_wrapper_is_null,
                  static_cast<int8_t>(mTargetCamera));

            break;
        }

        auto status = mQCarCamWrapper->releaseFrame(index);

        if (QCARCAM_RET_OK != status) {
            MLOGW(LogFuncId::NRVC, LogId::CameraHandler_releaseBuffer_Failed_to_release_buffer,
                  static_cast<int>(status), static_cast<int8_t>(mTargetCamera));

            break;
        }
        result = true;

    } while (false);
    return result;
}

bool CameraHandler::submitBuffers(const std::vector<void*>& fds)
{
    bool result{false};

    if (!fds.empty()) {
        if (mCameraState.test(EStateOpenedBit)) {
            std::vector<qcarcam_buffer_t> cameraBuffers;

            for (auto& fileDes : fds) {
                qcarcam_buffer_t buf;

                buf.n_planes = 1;

                auto& plane = buf.planes[0];

                plane.width = mInput->res[0].width;
                plane.height = mInput->res[0].height;
                plane.stride = getQCarCamStride(mInput->color_fmt[0], mInput->res[0].width);
                plane.size = plane.height * plane.stride;
                plane.p_buf = fileDes;

                cameraBuffers.push_back(buf);

                MLOGD(LogFuncId::NRVC,
                      LogId::CameraHandler_submitBuffers_plane_size_qcarcam_color_fmt,
                      static_cast<uint32_t>(plane.size), static_cast<int32_t>(mInput->color_fmt[0]),
                      static_cast<int8_t>(mTargetCamera));

                MLOGD(LogFuncId::NRVC, LogId::CameraHandler_submitBuffers_added_file_descriptor,
                      reinterpret_cast<int64_t>(fileDes), static_cast<int8_t>(mTargetCamera));
            }

            qcarcam_buffers_t p_buffers;

            p_buffers.color_fmt = mInput->color_fmt[0];
            p_buffers.buffers = cameraBuffers.data();
            p_buffers.n_buffers = cameraBuffers.size();
            p_buffers.flags = 0;

            auto status = mQCarCamWrapper->setBuffers(p_buffers);

            if (QCARCAM_RET_OK == status) {
                result = true;
                MLOGD(LogFuncId::NRVC, LogId::CameraHandler_submitBuffers_submitted_buffers,
                      static_cast<uint64_t>(cameraBuffers.size()),
                      static_cast<int8_t>(mTargetCamera));
            }
            else {
                MLOGE(LogFuncId::NRVC, LogId::CameraHandler_submitBuffers_failed_to_set_buffers,
                      static_cast<int>(status), static_cast<int8_t>(mTargetCamera));
            }
        }
        else {
            MLOGE(LogFuncId::NRVC, LogId::CameraHandler_submitBuffers_CameraHandler_not_started,
                  static_cast<int8_t>(mTargetCamera));
        }
    }
    else {
        MLOGE(LogFuncId::NRVC, LogId::CameraHandler_submitBuffers_no_file_descriptors_to_set,
              static_cast<int8_t>(mTargetCamera));
    }

    return result;
}

bool CameraHandler::open()
{
    bool result{false};

    MLOGD(LogFuncId::NRVC, LogId::CameraHandler_open, static_cast<int8_t>(mTargetCamera));

    do {
        if (!initialize()) {
            MLOGW(LogFuncId::NRVC, LogId::CameraHandler_open_not_initialized,
                  static_cast<int8_t>(mTargetCamera));
            break;
        }

        if (!mCameraState.test(EStateOpenedBit)) {
            if (!openCamera()) {
                MLOGW(LogFuncId::NRVC, LogId::CameraHandler_open_Cant_open_camera_ret,
                      static_cast<int8_t>(mTargetCamera));
                break;
            }
            mCameraState.set(EStateOpenedBit);
            MLOGD(LogFuncId::NRVC, LogId::CameraHandler_open_Camera_opened_successfully,
                  static_cast<int8_t>(mTargetCamera));
        }
        else {
            MLOGD(LogFuncId::NRVC, LogId::CameraHandler_open_Camera_already_opened,
                  static_cast<int8_t>(mTargetCamera));
        }
        result = true;
    } while (false);

    return result;
}

bool CameraHandler::close()
{
    bool result{false};

    MLOGD(LogFuncId::NRVC, LogId::CameraHandler_close, static_cast<int8_t>(mTargetCamera));
    do {
        if (mCameraState.test(EStateStartedBit)) {
            MLOGW(LogFuncId::NRVC, LogId::CameraHandler_close_Cant_stop_camera,
                  static_cast<int8_t>(mTargetCamera));
            break;
        }

        if (mCameraState.test(EStateOpenedBit)) {
            mQCarCamSubscriber.unsubscribe(mQCarCamWrapper);

            auto ret = mQCarCamWrapper->close();
            if (QCARCAM_RET_OK != ret) {
                MLOGW(LogFuncId::NRVC, LogId::CameraHandler_close_Cant_close_camera_ret, ret,
                      static_cast<int8_t>(mTargetCamera));
                break;
            }

            mCameraState.reset(EStateOpenedBit);
            MLOGD(LogFuncId::NRVC, LogId::CameraHandler_close_Camera_closed_successfully,
                  static_cast<int8_t>(mTargetCamera));
        }
        else {
            MLOGD(LogFuncId::NRVC, LogId::CameraHandler_close_Camera_already_closed,
                  static_cast<int8_t>(mTargetCamera));
        }

        result = true;
    } while (false);

    return result;
}

bool CameraHandler::start()
{
    std::lock_guard<std::mutex> lock(mFrameMutex);
    bool result{false};
    LogHash();
    MLOGD(LogFuncId::NRVC, LogId::CameraHandler_start, static_cast<int8_t>(mTargetCamera));
    auto notifyInoperable{true};

    do {
        if (mCameraState.test(EStateStartedBit)) {
            MLOGD(LogFuncId::NRVC, LogId::CameraHandler_start_Camera_already_started,
                  static_cast<int8_t>(mTargetCamera));
            notifyInoperable = false;
            break;
        }

        if (!isOpened()) {
            break;
        }

        mCameraState.set(EStatePendingConnectionBit);

        connectCamera();

        if (!mCameraState.test(EStateConnectedBit)) {
            break;
        }

        mCameraState.reset(EStatePendingConnectionBit);

        auto ret = mQCarCamWrapper->start();

        if (QCARCAM_RET_OK != ret) {
            MLOGW(LogFuncId::NRVC, LogId::CameraHandler_start_Cant_start_camera_ret, ret,
                  static_cast<int8_t>(mTargetCamera));
            disconnectCamera();
            break;
        }

        mCameraState.set(EStateStartedBit);
        notifyInoperable = false;

        MLOGD(LogFuncId::NRVC, LogId::CameraHandler_start_started_camera_successfully,
              static_cast<int8_t>(mTargetCamera));

        mCameraState.reset(EStateUnavailableBit);
        mFrameRateManager.onFrame();

        result = true;

    } while (false);

    if (notifyInoperable) {
        mCameraState.set(EStateUnavailableBit);
    }

    return result;
}

bool CameraHandler::processFrame()
{
    std::unique_lock<std::mutex> lock(mFrameMutex);
    bool result{false};
    do {
        if (mIsFramePaused) {
            MLOGW(LogFuncId::NRVC, LogId::CameraHandler_processFrame_framePaused,
                  static_cast<int8_t>(mTargetCamera));
            break;
        }

        if (mCameraState.test(EStateFramesPendingSurfacesRecoveringBit)) {
            break;
        }

        if (mCameraState.test(EStateCameraPausedBit)) {
            break;
        }

        if (!mCameraState.test(EStateStartedBit)) {
            MLOGW(LogFuncId::NRVC,
                  LogId::CameraHandler_processFrame_Start_failed_camera_isnt_started,
                  static_cast<int8_t>(mTargetCamera));
            break;
        }

        mFrameRateManager.onFrame();

        const auto get_frame_timeout{50ms};
        qcarcam_frame_info_t frame_info{};
        qcarcam_ret_t ret =
            mQCarCamWrapper->getFrame(frame_info, duration_cast<nanoseconds>(get_frame_timeout), 0);
        if (QCARCAM_RET_OK != ret) {
            MLOGW(LogFuncId::NRVC, LogId::CameraHandler_processFrame_Cant_get_frame_ret, ret,
                  static_cast<int8_t>(mTargetCamera));
            break;
        }

        if (frame_info.idx < 0) {
            MLOGW(LogFuncId::NRVC, LogId::CameraHandler_processFrame_invalid_frame_info_index,
                  static_cast<int8_t>(mTargetCamera));
            break;
        }

        auto idx = static_cast<unsigned>(frame_info.idx);
        int32_t qErr{0};
        mRenderer.processBuffer(idx, frame_info.field_type, qErr);
        if (qErr == android::DEAD_OBJECT) {
            mCameraState.set(EStateFramesPendingSurfacesRecoveringBit);
            lock.unlock();
            mSurfaceErrorHandler.onErrorReceived();
            break;
        }

        if (mIsFirstFrame) {
            MLOGD(LogFuncId::NRVC, LogId::CameraHandler_processFrame_First_frame_done,
                  static_cast<int8_t>(mTargetCamera));
        }

        mIsFirstFrame = false;

        result = true;
    } while (false);

    return result;
}

void CameraHandler::pauseFrame(bool status)
{
    MLOGW(LogFuncId::NRVC, LogId::CameraHandler_pauseFrame_isFramePaused, static_cast<bool>(status),
          static_cast<int8_t>(mTargetCamera));

    std::lock_guard<std::mutex> lock(mFrameMutex);
    mIsFramePaused = status;
    mIsFirstFrame = true;
    mFrameRateManager.onFrame();
}

bool CameraHandler::stop()
{
    bool result{false};
    LogHash();
    std::lock_guard<std::mutex> lock(mFrameMutex);
    MLOGD(LogFuncId::NRVC, LogId::CameraHandler_stop, static_cast<int8_t>(mTargetCamera));

    mIsFirstFrame = true;

    qcarcam_ret_t ret{QCARCAM_RET_OK};

    do {
        if (mCameraState.test(EStateUnavailableBit)) {
            mCameraState.reset(EStateUnavailableBit);
            break;
        }

        if (!mCameraState.test(EStateStartedBit)) {
            MLOGD(LogFuncId::NRVC, LogId::CameraHandler_stop_Camera_already_stopped,
                  static_cast<int8_t>(mTargetCamera));
            break;
        }

        mIsFramePaused = true;

        ret = mQCarCamWrapper->stop();
        if (QCARCAM_RET_OK != ret) {
            MLOGW(LogFuncId::NRVC, LogId::CameraHandler_stop_Cant_stop_camera_ret, ret,
                  static_cast<int8_t>(mTargetCamera));
            mIsFramePaused = false;
            break;
        }
        mCameraState.reset(EStateStartedBit);

        disconnectCamera();

        mIsFramePaused = false;

        MLOGD(LogFuncId::NRVC, LogId::CameraHandler_stop_camera_stopped_successfully,
              static_cast<int8_t>(mTargetCamera));
        result = true;
    } while (false);

    return result;
}

bool CameraHandler::isStarted() const { return mCameraState.test(EStateStartedBit); }

bool CameraHandler::isOpened() const { return mCameraState.test(EStateOpenedBit); }

bool CameraHandler::isSupportedResolution(int width, int height)
{
    bool result = false;

    if (initialize()) {
        for (unsigned int i = 0; i < mInput->num_res; ++i) {
            if (mInput->res[i].width == static_cast<unsigned>(width) &&
                mInput->res[i].height == static_cast<unsigned>(height)) {
                result = true;
                break;
            }
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::CameraHandler_checkSupportResolution_Input_is_not_init,
              static_cast<int8_t>(mTargetCamera));
    }

    return result;
}

bool CameraHandler::getCurrentResolution(Resolution& resolution)
{
    bool result = false;

    if (mInput) {
        if (mInput->num_res > 0) {
            resolution.width = mInput->res[0].width;
            resolution.height = mInput->res[0].height;
            result = true;
        }
    }
    return result;
}

qcarcam_input_desc_t CameraHandler::getBufferInputDesc() const
{
    return (mInput) ? mInput->desc : QCARCAM_INPUT_MAX;
}

VideoInputStatus CameraHandler::getVideoInputStatus()
{
    VideoInputStatus inputStatus{VideoInputStatus::UNDEFINED};
    qcarcam_param_value_t param;

    unsigned int input = static_cast<unsigned int>(mInput->desc);
    param.uint_value = input;

    do {
        if (!mQCarCamWrapper) {
            MLOGW(LogFuncId::NRVC,
                  LogId::CameraHandler_getCurrentVideoInputStatus_qCarCamWrapper_is_null,
                  static_cast<int8_t>(mTargetCamera));
            break;
        }

        if (!isOpened()) {
            MLOGW(LogFuncId::NRVC, LogId::CameraHandler_getCurrentVideoInputStatus_notOpened,
                  static_cast<int8_t>(mTargetCamera));
            break;
        }

        qcarcam_ret_t ret = mQCarCamWrapper->getParam(QCARCAM_PARAM_INPUT_N_STATUS, param);

        if (QCARCAM_RET_OK != ret) {
            MLOGW(LogFuncId::NRVC,
                  LogId::CameraHandler_getCurrentVideoInputStatus_failed_getVideoInputStatus,
                  static_cast<int32_t>(ret), static_cast<int8_t>(mTargetCamera));
            break;
        }

        inputStatus = toVideoInputStatus(param.uint_value);

        MLOGD(LogFuncId::NRVC, LogId::CameraHandler_getCurrentVideoInputStatus,
              static_cast<int32_t>(inputStatus), static_cast<int8_t>(mTargetCamera));

    } while (false);

    return inputStatus;
}

bool CameraHandler::queryVideoInput()
{
    auto result = false;

    mInput.reset();

    do {
        if (!mQCarCamWrapper) {
            MLOGW(LogFuncId::NRVC, LogId::CameraHandler_queryInputs_QCarCam_wrapper_is_null,
                  static_cast<int8_t>(mTargetCamera));
            break;
        }
        uint32_t numInputs{0u};
        std::vector<qcarcam_input_t> inputs;
        auto ret = mQCarCamWrapper->queryInputs(inputs, numInputs);

        if (QCARCAM_RET_OK != ret || 0 == numInputs) {
            MLOGW(LogFuncId::NRVC,
                  LogId::CameraHandler_queryInputs_Query_inputs_failed_ret_num_inputs, ret,
                  numInputs, static_cast<int8_t>(mTargetCamera));
            break;
        }

        MLOGD(LogFuncId::NRVC, LogId::CameraHandler_queryInputs_Number_of_inputs, numInputs,
              static_cast<int8_t>(mTargetCamera));

        qcarcam_input_t input;
        memset(&input, 0, sizeof(qcarcam_input_t));
        input.flags = QCARCAM_API_VERSION;
        inputs.insert(inputs.begin(), numInputs, input);

        uint32_t queryFilled{0u};
        ret = mQCarCamWrapper->queryInputs(inputs, queryFilled);

        if (QCARCAM_RET_OK != ret) {
            MLOGE(LogFuncId::NRVC, LogId::CameraHandler_queryInputs_Query_inputs_failed_ret, ret,
                  static_cast<int8_t>(mTargetCamera));
            break;
        }

        MLOGD(LogFuncId::NRVC, LogId::CameraHandler_queryInputs_Number_of_inputs_filled,
              queryFilled, static_cast<int8_t>(mTargetCamera));

        for (uint32_t i = 0; i < queryFilled; ++i) {
            MLOGD(LogFuncId::NRVC, LogId::CameraHandler_queryInputs_Input, inputs[i].desc,
                  static_cast<int8_t>(mTargetCamera));
            logQueryVideoInput(inputs[i]);
            if (inputs[i].desc == mCameraType) {
                mInput = std::make_unique<qcarcam_input_t>(inputs[i]);
                result = true;
                break;
            }
        }

        if (!mInput) {
            MLOGE(LogFuncId::NRVC, LogId::CameraHandler_queryInputs_Not_available_input,
                  mCameraType, static_cast<int8_t>(mTargetCamera));
        }

    } while (false);

    return result;
}

void CameraHandler::logQueryVideoInput(const qcarcam_input_t& qinput)
{
    std::string iLog{""};
    size_t name_length = strlen(qinput.name);
    if ((name_length) != 0 && (name_length < QCARCAM_INPUT_NAME_LEN)) {
        iLog.append("Camera name: ");
        iLog.append(qinput.name);
        iLog.append("; ");
    }

    iLog.append("Desc: ");
    iLog.append(std::to_string(qinput.desc));
    iLog.append("; ");

    iLog.append("Number of supported resolutions: ");
    iLog.append(std::to_string(qinput.num_res));
    if (qinput.num_res > 0) {
        iLog.append("; Array of supported resolutions in pixels [");
        std::string resolutions{""};
        for (unsigned int i = 0; i < qinput.num_res; ++i) {
            resolutions.append(std::to_string(qinput.res[i].width) + "x" +
                               std::to_string(qinput.res[i].height) + "-fps(" +
                               std::to_string(qinput.res[i].fps) + ")");
            if (i != qinput.num_res - 1) {
                resolutions.append(", ");
            }
        }
        iLog.append(resolutions + "]; ");
    }
    MLOGD(LogFuncId::NRVC, LogId::CameraHandler_logQueryVideoInput_logging_cameras_parametrs,
          static_cast<int8_t>(mTargetCamera), iLog.c_str());
}

uint32_t CameraHandler::getQCarCamStride(qcarcam_color_fmt_t fmt, uint32_t width) const
{
    uint32_t stride = 0;
    constexpr uint32_t MaxWidth = std::numeric_limits<uint32_t>::max() / 3;
    if (width < MaxWidth) {
        switch (fmt) {
        case QCARCAM_FMT_RGB_888:
            stride = width * 3;
            break;
        case QCARCAM_FMT_MIPIRAW_8:
            stride = width;
            break;
        case QCARCAM_FMT_MIPIRAW_10:
            stride = 0 == (width % 4) ? width * 5 / 4 : 0;
            break;
        case QCARCAM_FMT_MIPIRAW_12:
            stride = 0 == (width % 2) ? width * 3 / 2 : 0;
            break;
        case QCARCAM_FMT_UYVY_8:
            stride = width * 2;
            break;
        case QCARCAM_FMT_UYVY_10:
            stride = 0 == (width % 4) ? width * 2 * 5 / 4 : 0;
            break;
        case QCARCAM_FMT_UYVY_12:
            stride = 0 == (width % 2) ? width * 2 * 3 / 2 : 0;
            break;
        default:
            MLOGW(LogFuncId::NRVC, CameraHandler_getQCarCamStride_Unexpected_qcarcam_color_fmt, fmt,
                  static_cast<int8_t>(mTargetCamera));
            break;
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, CameraHandler_getQCarCamStride_Unexpected_width, width, MaxWidth);
    }

    return stride;
}

bool CameraHandler::isFramePaused()
{
    std::lock_guard<std::mutex> lock(mFrameMutex);
    return mIsFramePaused;
}

VideoInputStatus CameraHandler::toVideoInputStatus(uint32_t signal) const
{
    VideoInputStatus inputStatus{VideoInputStatus::UNDEFINED};
    switch (signal) {
    case QCARCAM_INPUT_SIGNAL_VALID:
        inputStatus = VideoInputStatus::AVAILABLE;
        break;
    case QCARCAM_INPUT_SIGNAL_LOST:
        inputStatus = VideoInputStatus::UNAVAILABLE;
        break;
    default:
        MLOGW(LogFuncId::NRVC, LogId::CameraHandler_toVideoInputStatus_UndefinedInputStatus_Signal,
              static_cast<uint32_t>(signal), static_cast<int8_t>(mTargetCamera));
    }

    return inputStatus;
}
