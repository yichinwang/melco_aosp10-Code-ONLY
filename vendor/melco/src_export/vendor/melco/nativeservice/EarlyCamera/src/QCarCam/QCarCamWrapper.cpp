/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "QCarCamWrapper.h"
#include "LogConstants.h"

#include <algorithm>
#include <chrono>
#include <qcarcam.h>
#include <thread>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

using std::chrono_literals::operator""ms;

namespace {
const auto SLEEP_TIME{10ms};
}  // namespace

QCarCamWrapper::QCarCamWrapper()
    : mHandle{nullptr}
    , mIsQCarCamInit{false}
{
}

bool QCarCamWrapper::initialize()
{
    std::lock_guard<std::mutex> lock(mHandleMutex);

    qcarcam_ret_t ret{QCARCAM_RET_FAILED};

    if (!mIsQCarCamInit) {
        mQCarCamInit.debug_tag = DEBUG_TAG;
        mQCarCamInit.version = QCARCAM_VERSION;
        EarlyLogI("QCarCamWrapper::initialize: qcarcam_initialize - start");
        for (size_t i = 0; i < ATTEMPT; ++i) {
            ret = qcarcam_initialize(&mQCarCamInit);
            if (ret == QCARCAM_RET_OK) {
                mIsQCarCamInit = true;
                break;
            }
        }
        EarlyLogI("QCarCamWrapper::initialize: qcarcam_initialize - end");

        if (ret != QCARCAM_RET_OK) {
            EarlyLogE("QCarCamWrapper::initialize: initialze failed %d", static_cast<int32_t>(ret));
        }
    }

    return ret == QCARCAM_RET_OK;
}

bool QCarCamWrapper::queryInputs()
{
    bool result{false};
    std::vector<qcarcam_input_t> inputs;

    if (queryNumInputs(inputs)) {
        result = queryFilledInputs(inputs);
    }

    return result;
}

bool QCarCamWrapper::queryNumInputs(std::vector<qcarcam_input_t>& inputs)
{
    qcarcam_ret_t ret{QCARCAM_RET_FAILED};
    qcarcam_input_t* inputPtr = inputs.size() > 0 ? &inputs[0] : nullptr;
    uint32_t numInputs{0u};
    do {
        for (size_t i = 0; i < OPEN_ATTEMPT; ++i) {
            ret = qcarcam_query_inputs(inputPtr, inputs.size(), &numInputs);

            if (QCARCAM_RET_OK == ret && 0 != numInputs) {
                break;
            }
            std::this_thread::sleep_for(SLEEP_TIME);
        }

        if (ret != QCARCAM_RET_OK || 0 == numInputs) {
            EarlyLogE("QCarCamWrapper::queryNumInputs: Failed to query inputs ret %d",
                      static_cast<int32_t>(ret));
            ret = QCARCAM_RET_FAILED;
            break;
        }

        EarlyLogI("EarlyCamera::queryNumInputs: Retrieved %u inputs.",
                  static_cast<uint32_t>(numInputs));

        qcarcam_input_t input;
        memset(&input, 0, sizeof(qcarcam_input_t));
        inputs.insert(inputs.begin(), numInputs, input);
    } while (false);
    return ret == QCARCAM_RET_OK;
}

bool QCarCamWrapper::queryFilledInputs(std::vector<qcarcam_input_t>& inputs)
{
    qcarcam_ret_t ret{QCARCAM_RET_FAILED};
    uint32_t queryFilled{0u};
    do {
        qcarcam_input_t* inputPtr = inputs.size() > 0 ? &inputs[0] : nullptr;

        ret = qcarcam_query_inputs(inputPtr, inputs.size(), &queryFilled);

        if (QCARCAM_RET_OK != ret) {
            EarlyLogE("QCarCamWrapper::queryFilledInputs: Failed to fill list of query inputs %d",
                      static_cast<int32_t>(ret));
            break;
        }

        EarlyLogI("QCarCamWrapper::queryFilledInputs: Filled list of %u inputs",
                  static_cast<uint32_t>(queryFilled));

        if (queryFilled == 0) {
            ret = QCARCAM_RET_FAILED;

            EarlyLogE("QCarCamWrapper::queryFilledInputs: Failed to find query input");
            break;
        }

        mInputs.clear();

        for (uint32_t i = 0; i < queryFilled; ++i) {
            logQueryVideoInput(inputs[i]);
            std::shared_ptr<QCarCamInputData> qinput{std::make_shared<QCarCamInputData>()};
            qinput->input = static_cast<EQCarCamInput>(inputs[i].desc);
            qinput->resolution.height = inputs[i].res[0].height;
            qinput->resolution.width = inputs[i].res[0].width;
            qinput->colorformat = inputs[i].color_fmt[0];
            mInputs.emplace_back(qinput);
        }
    } while (false);
    return ret == QCARCAM_RET_OK;
}

std::shared_ptr<QCarCamInputData> QCarCamWrapper::open(const EQCarCamInput desc)
{
    std::lock_guard<std::mutex> lock(mHandleMutex);
    std::shared_ptr<QCarCamInputData> input;
    auto iter = std::find_if(mInputs.begin(), mInputs.end(),
                             [desc](auto qinput) { return qinput->input == desc; });
    if (iter != mInputs.end()) {
        input = *iter;
        EarlyLogI("QCarCamWrapper::open: qcarcam_open - start");
        for (size_t i = 0; i < OPEN_ATTEMPT; ++i) {
            mHandle = qcarcam_open(static_cast<qcarcam_input_desc_t>(desc));
            if (mHandle) {
                break;
            }

            std::this_thread::sleep_for(SLEEP_TIME);
        }
        EarlyLogI("QCarCamWrapper::open: qcarcam_open - end");
    }
    else {
        EarlyLogE("QCarCamWrapper::open: unknown input");
    }

    if (!mHandle) {
        EarlyLogE("QCarCamWrapper::open: open failed");
        input = nullptr;
    }

    return input;
}

bool QCarCamWrapper::start()
{
    std::lock_guard<std::mutex> lock(mHandleMutex);

    qcarcam_ret_t ret{QCARCAM_RET_FAILED};

    if (mHandle) {
        EarlyLogI("QCarCamWrapper::start: qcarcam_start - start");
        for (size_t i = 0; i < ATTEMPT; ++i) {
            ret = qcarcam_start(mHandle);
            if (ret == QCARCAM_RET_OK) {
                break;
            }
        }
        EarlyLogI("QCarCamWrapper::start: qcarcam_start - end");

        if (ret != QCARCAM_RET_OK) {
            EarlyLogE("QCarCamWrapper::start: start failed %d", static_cast<int32_t>(ret));
        }
    }

    return ret == QCARCAM_RET_OK;
}

bool QCarCamWrapper::stop()
{
    std::lock_guard<std::mutex> lock(mHandleMutex);

    qcarcam_ret_t ret{QCARCAM_RET_FAILED};

    if (mHandle) {
        EarlyLogI("QCarCamWrapper::stop: qcarcam_stop - start");
        for (size_t i = 0; i < ATTEMPT; ++i) {
            ret = qcarcam_stop(mHandle);
            if (ret == QCARCAM_RET_OK) {
                break;
            }
        }
        EarlyLogI("QCarCamWrapper::stop: qcarcam_stop - end");

        if (ret != QCARCAM_RET_OK) {
            EarlyLogE("QCarCamWrapper::stop: stop failed %d", static_cast<int32_t>(ret));
        }
    }

    return ret == QCARCAM_RET_OK;
}

bool QCarCamWrapper::close()
{
    std::lock_guard<std::mutex> lock(mHandleMutex);

    qcarcam_ret_t ret{QCARCAM_RET_FAILED};

    if (mHandle) {
        EarlyLogI("QCarCamWrapper::close: qcarcam_close - start");
        ret = qcarcam_close(mHandle);
        EarlyLogI("QCarCamWrapper::close: qcarcam_close - end");
        if (ret != QCARCAM_RET_OK) {
            EarlyLogE("QCarCamWrapper::close: close failed %d", static_cast<int32_t>(ret));
        }
    }
    mHandle = nullptr;

    return ret == QCARCAM_RET_OK;
}

bool QCarCamWrapper::setHalfFramerate()
{
    std::lock_guard<std::mutex> lock(mHandleMutex);

    qcarcam_ret_t ret{QCARCAM_RET_FAILED};
    qcarcam_param_value_t paramvalue;
    paramvalue.frame_rate_config.frame_drop_mode = QCARCAM_KEEP_EVERY_2FRAMES;
    paramvalue.frame_rate_config.frame_drop_period = 0;
    paramvalue.frame_rate_config.frame_drop_pattern = 0;

    if (mHandle) {
        for (size_t i = 0; i < ATTEMPT; ++i) {
            ret = qcarcam_s_param(mHandle, QCARCAM_PARAM_FRAME_RATE, &paramvalue);
            if (ret == QCARCAM_RET_OK) {
                break;
            }
        }

        if (ret != QCARCAM_RET_OK) {
            EarlyLogE("QCarCamWrapper::setHalfFramerate: setHalfFramerate failed %d",
                      static_cast<int32_t>(ret));
        }
    }

    return ret == QCARCAM_RET_OK;
}

bool QCarCamWrapper::getFrame(uint8_t& index, std::chrono::nanoseconds timeout)
{
    std::lock_guard<std::mutex> lock(mHandleMutex);

    qcarcam_ret_t ret{QCARCAM_RET_FAILED};

    qcarcam_frame_info_t frameInfo;

    if (mHandle) {
        for (size_t i = 0; i < FRAME_ATTEMPT; ++i) {
            ret = qcarcam_get_frame(mHandle, &frameInfo, timeout.count(), 0);
            if (ret == QCARCAM_RET_OK) {
                index = frameInfo.idx;
                break;
            }
            else if (ret == QCARCAM_RET_BADSTATE) {
                break;
            }
        }

        if (ret != QCARCAM_RET_OK) {
            EarlyLogW("QCarCamWrapper::getFrame: getFrame failed %d", static_cast<int32_t>(ret));
        }
    }

    return ret == QCARCAM_RET_OK;
}

bool QCarCamWrapper::setCallback(QCarCamCallback* callback)
{
    std::lock_guard<std::mutex> lock(mHandleMutex);

    qcarcam_ret_t ret{QCARCAM_RET_FAILED};
    qcarcam_param_value_t paramvalue;
    paramvalue.ptr_value = callback ? reinterpret_cast<void*>(callback->onQCarCamEvent) : nullptr;
    if (mHandle) {
        for (size_t i = 0; i < ATTEMPT; ++i) {
            ret = qcarcam_s_param(mHandle, QCARCAM_PARAM_EVENT_CB, &paramvalue);
            if (ret == QCARCAM_RET_OK) {
                break;
            }
        }

        if (ret != QCARCAM_RET_OK) {
            EarlyLogE("QCarCamWrapper::setCallback: setCallback failed %d",
                      static_cast<int32_t>(ret));
        }
    }

    return ret == QCARCAM_RET_OK;
}

bool QCarCamWrapper::setEventMask(const qcarcam_event_t eventMask)
{
    std::lock_guard<std::mutex> lock(mHandleMutex);

    qcarcam_ret_t ret{QCARCAM_RET_FAILED};
    qcarcam_param_value_t paramvalue;
    paramvalue.uint_value = static_cast<uint32_t>(eventMask);

    if (mHandle) {
        for (size_t i = 0; i < ATTEMPT; ++i) {
            ret = qcarcam_s_param(mHandle, QCARCAM_PARAM_EVENT_MASK, &paramvalue);
            if (ret == QCARCAM_RET_OK) {
                break;
            }
        }

        if (ret != QCARCAM_RET_OK) {
            EarlyLogE("QCarCamWrapper::setEventMask: setEventMask failed %d",
                      static_cast<int32_t>(ret));
        }
    }

    return ret == QCARCAM_RET_OK;
}

bool QCarCamWrapper::releaseFrame(const uint8_t idx)
{
    std::lock_guard<std::mutex> lock(mHandleMutex);

    qcarcam_ret_t ret{QCARCAM_RET_FAILED};

    if (mHandle) {
        for (size_t i = 0; i < FRAME_ATTEMPT; ++i) {
            ret = qcarcam_release_frame(mHandle, idx);
            if (ret == QCARCAM_RET_OK) {
                break;
            }
            else if (ret == QCARCAM_RET_BADSTATE) {
                break;
            }
        }

        if (ret != QCARCAM_RET_OK) {
            EarlyLogW("QCarCamWrapper::releaseFrame: releaseFrame failed %d",
                      static_cast<int32_t>(ret));
        }
    }

    return ret == QCARCAM_RET_OK;
}

bool QCarCamWrapper::setBuffersInfo(const VideoBuffersInfo& buffers)
{
    std::lock_guard<std::mutex> lock(mHandleMutex);

    qcarcam_ret_t ret{QCARCAM_RET_FAILED};
    qcarcam_buffers_t qcarcamBuffer = videoBufferInfoToQCarCamBuffer(buffers);
    if (mHandle) {
        for (size_t i = 0; i < ATTEMPT; ++i) {
            ret = qcarcam_s_buffers(mHandle, &qcarcamBuffer);
            if (ret == QCARCAM_RET_OK) {
                break;
            }
        }

        if (ret != QCARCAM_RET_OK) {
            EarlyLogE("QCarCamWrapper::setBuffersInfo: setBuffers failed %d",
                      static_cast<int32_t>(ret));
        }
    }

    return ret == QCARCAM_RET_OK;
}

bool QCarCamWrapper::uninitialize()
{
    std::lock_guard<std::mutex> lock(mHandleMutex);

    qcarcam_ret_t ret{QCARCAM_RET_FAILED};

    if (mIsQCarCamInit) {
        ret = qcarcam_uninitialize();

        if (ret != QCARCAM_RET_OK) {
            EarlyLogE("QCarCamWrapper::uninitialize: unitialize failed %d",
                      static_cast<int32_t>(ret));
        }

        mIsQCarCamInit = false;
    }

    return ret == QCARCAM_RET_OK;
}

bool QCarCamWrapper::isEligibleHandle(const qcarcam_hndl_t handle)
{
    std::lock_guard<std::mutex> lock(mHandleMutex);

    return mHandle == handle;
}

qcarcam_buffers_t QCarCamWrapper::videoBufferInfoToQCarCamBuffer(const VideoBuffersInfo& buffers)
{
    std::vector<qcarcam_buffer_t> cameraBuffers;

    qcarcam_buffers_t qcarcamBuffers;

    for (auto& buf : buffers.getBuffers()) {
        qcarcam_buffer_t buffer;
        buffer.n_planes = 1;
        auto& plane = buffer.planes[0];
        plane.size = buf.getSize();
        plane.stride = buf.getStride();
        plane.width = buffers.getWidth();
        plane.height = buffers.getHeight();
        plane.p_buf = (void*)(uintptr_t)buf.getFD();
        cameraBuffers.push_back(buffer);
    }

    qcarcamBuffers.buffers = cameraBuffers.data();
    qcarcamBuffers.color_fmt = buffers.getColorFormat();
    qcarcamBuffers.n_buffers = cameraBuffers.size();
    qcarcamBuffers.flags = 0;

    return qcarcamBuffers;
}

void QCarCamWrapper::logQueryVideoInput(const qcarcam_input_t& qinput)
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
    EarlyLogI("QCarCamWrapper::logQueryVideoInput: Selected input: %s", iLog.c_str());
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
