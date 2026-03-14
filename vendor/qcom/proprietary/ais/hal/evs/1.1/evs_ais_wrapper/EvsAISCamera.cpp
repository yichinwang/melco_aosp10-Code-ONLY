/*
 * Copyright (c) 2020 Qualcomm Technologies, Inc.
 * All Rights Reserved.
 * Confidential and Proprietary - Qualcomm Technologies, Inc.
 *
 * Not a contribution.
 *
 * Copyright (C) 2016 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

#include "EvsAISCamera.h"
#include "EvsEnumerator.h"
#include "bufferCopy.h"

#include <android/hardware_buffer.h>
#include <android-base/logging.h>
#include <ui/GraphicBufferAllocator.h>
#include <ui/GraphicBufferMapper.h>
#include <utils/SystemClock.h>
#include <functional> //for struct private_handle_t
#include <sys/mman.h> //for PROT_READ | PROT_WRITE, MAP_SHARED

#define MIN_AIS_BUF_CNT 3
#define NOT_IN_USE 0
#define ALIGN(num, to) (((num) + (to-1)) & (~(to-1))) /* To align to 8,16,32 or 64 bit values. */

namespace android {
namespace hardware {
namespace automotive {
namespace evs {
namespace V1_1 {
namespace implementation {

// Arbitrary limit on number of graphics buffers allowed to be allocated
// Safeguards against unreasonable resource consumption and provides a testable limit
static const unsigned MAX_BUFFERS_IN_FLIGHT = 100;

EvsAISCamera::EvsAISCamera(const char *deviceName,
                           unique_ptr<ConfigManager::CameraInfo> &camInfo) :
        mFramesAllowed(0),
        mFramesInUse(0),
        mCameraInfo(camInfo) {
    LOG(DEBUG) << "EvsAISCamera instantiated";

    mDescription.v1.cameraId = deviceName;
    if (camInfo != nullptr) {
        mDescription.metadata.setToExternal((uint8_t *)camInfo->characteristics,
                                            get_camera_metadata_size(camInfo->characteristics));
    }

    // Default output buffer format.
    mFormat = HAL_PIXEL_FORMAT_RGBA_8888;

    // How we expect to use the gralloc buffers we'll exchange with our client
    mUsage  = GRALLOC_USAGE_HW_TEXTURE     |
              GRALLOC_USAGE_SW_READ_RARELY |
              GRALLOC_USAGE_SW_WRITE_OFTEN;
}


EvsAISCamera::~EvsAISCamera() {
    LOG(DEBUG) << "EvsAISCamera being destroyed";
    shutdown();
}


//
// This gets called if another caller "steals" ownership of the camera
//
void EvsAISCamera::shutdown()
{
    LOG(DEBUG) << "EvsAISCamera shutdown";

    if (!mQcarcamContext) {
        LOG(WARNING) << "Ignoring this call when camera has been lost.";
        return;
    }

    // Make sure our output stream is cleaned up
    // (It really should be already)
    stopVideoStream();

    // Note:  Since stopVideoStream is blocking, no other threads can now be running

    // Close qcarcam
    qcarcam_ret_t ret;
    LOG(DEBUG) << "EvsAISCamera being destroyed";
    // Close AIS camera stream
    ret = qcarcam_close(this->mQcarcamContext);
    if (ret != QCARCAM_RET_OK)
        LOG(ERROR) << "qcarcam_close() failed";
    // Remove mQcarcamContext from Client Record
    mMultiCamQLock.lock();
    LOG(DEBUG) << "Removing mQcarcamContext = "<< this->mQcarcamContext <<" from Q";
    gQcarCamClientData *pRecord = findEventQByHndl(this->mQcarcamContext);
    if (pRecord != NULL)
        pRecord->gQcarcamContext = NOT_IN_USE;
    mMultiCamQLock.unlock();
    this->mQcarcamContext = NOT_IN_USE;
    pCurrentRecord = nullptr;

    // Drop all the graphics buffers we've been using
    if (mBuffers.size() > 0) {
        GraphicBufferAllocator& alloc(GraphicBufferAllocator::get());
        for (auto&& rec : mBuffers) {
            if (rec.inUse) {
                LOG(WARNING) << "Releasing buffer despite remote ownership";
            }
            alloc.free(rec.handle);
            rec.handle = nullptr;
        }
        mBuffers.clear();
    }
}


// Methods from ::android::hardware::automotive::evs::V1_0::IEvsCamera follow.
Return<void> EvsAISCamera::getCameraInfo(getCameraInfo_cb _hidl_cb) {
    LOG(DEBUG) << __FUNCTION__;

    // Send back our self description
    _hidl_cb(mDescription.v1);
    return Void();
}


Return<EvsResult> EvsAISCamera::setMaxFramesInFlight(uint32_t bufferCount) {
    LOG(DEBUG) << __FUNCTION__;
    std::lock_guard<std::mutex> lock(mAccessLock);

    // If we've been displaced by another owner of the camera, then we can't do anything else
    if (!mQcarcamContext) {
        LOG(WARNING) << "Ignoring setMaxFramesInFlight call when camera has been lost.";
        return EvsResult::OWNERSHIP_LOST;
    }

    // We cannot function without at least one video buffer to send data
    if (bufferCount < 1) {
        LOG(ERROR) << "Ignoring setMaxFramesInFlight with less than one buffer requested";
        return EvsResult::INVALID_ARG;
    }

    // Update our internal state
    if (!setAvailableFrames_Locked(bufferCount)) {
        return EvsResult::BUFFER_NOT_AVAILABLE;
    }

    //allocate qcarcam internal buffers
    int ret = 0, i;
    p_buffers_output.n_buffers = MIN_AIS_BUF_CNT;
    p_buffers_output.color_fmt = mAisFrameFormat;
    p_buffers_output.buffers = (qcarcam_buffer_t *)calloc(p_buffers_output.n_buffers, sizeof(*p_buffers_output.buffers));
    if (p_buffers_output.buffers == 0) {
        LOG(ERROR) << "alloc qcarcam_buffer failed";
        return EvsResult::BUFFER_NOT_AVAILABLE;
    }
    gfx_bufs = (sp<GraphicBuffer>*)calloc(p_buffers_output.n_buffers, sizeof(sp<GraphicBuffer>));
    if (0 == gfx_bufs) {
        LOG(ERROR) << "alloc gfx_bufs failed";
        return EvsResult::BUFFER_NOT_AVAILABLE;
    }
    qcarcam_mmap_buffer = (qcarcam_mapped_buffer_t*)calloc(p_buffers_output.n_buffers,
            sizeof(qcarcam_mapped_buffer_t));
    if (0 == qcarcam_mmap_buffer) {
        LOG(ERROR) << "alloc qcarcam_mmap_buffer failed";
        free(gfx_bufs);
        return EvsResult::BUFFER_NOT_AVAILABLE;
    }
    const int graphicsUsage  = android::GraphicBuffer::USAGE_HW_TEXTURE |
        android::GraphicBuffer::USAGE_SW_WRITE_OFTEN;
    const int nativeBufferFormat = mHalFrameFormat;
    for (i = 0; i < (int)p_buffers_output.n_buffers; ++i) {
        p_buffers_output.buffers[i].n_planes = 1;
        p_buffers_output.buffers[i].planes[0].width = mAisFrameWidth;
        p_buffers_output.buffers[i].planes[0].height = mAisFrameHeight;

        p_buffers_output.buffers[i].planes[0].stride =
            EvsAISCamera::getStride(mAisFrameWidth, mHalFrameFormat);
        p_buffers_output.buffers[i].planes[0].size = p_buffers_output.buffers[i].planes[0].height *
            p_buffers_output.buffers[i].planes[0].stride;

        LOG(DEBUG) <<"w="<< p_buffers_output.buffers[i].planes[0].width
                <<" h="<< p_buffers_output.buffers[i].planes[0].height<<endl
                <<"stride="<< p_buffers_output.buffers[i].planes[0].stride
                <<" size="<< p_buffers_output.buffers[i].planes[0].size;

        gfx_bufs[i] = NULL;
        gfx_bufs[i] = new GraphicBuffer(p_buffers_output.buffers[i].planes[0].width,
                p_buffers_output.buffers[i].planes[0].height,
                nativeBufferFormat,
                graphicsUsage);

        struct private_handle_t * private_hndl =
            (struct private_handle_t *)(gfx_bufs[i]->getNativeBuffer()->handle);
        p_buffers_output.buffers[i].planes[0].p_buf = (void*)(uintptr_t)(private_hndl->fd);

        qcarcam_mmap_buffer[i].size = p_buffers_output.buffers[i].planes[0].size;

        qcarcam_mmap_buffer[i].ptr = mmap(NULL, qcarcam_mmap_buffer[i].size,
                        PROT_READ | PROT_WRITE, MAP_SHARED,
                        private_hndl->fd, 0);
        if (!qcarcam_mmap_buffer[i].ptr)
            LOG(ERROR) << "mmap failed for "<<i;
    }

    LOG(DEBUG) << " calling qcarcam_s_buffers";
    p_buffers_output.flags = 0;
    ret = qcarcam_s_buffers(mQcarcamContext, &p_buffers_output);
    if (ret != QCARCAM_RET_OK) {
        LOG(ERROR) << "qcarcam_s_buffers failed!";
        return EvsResult::BUFFER_NOT_AVAILABLE;
    }

    return EvsResult::OK;
}


Return<EvsResult> EvsAISCamera::startVideoStream(const sp<IEvsCameraStream_1_0>& stream)  {
    LOG(DEBUG) << __FUNCTION__;
    std::lock_guard<std::mutex> lock(mAccessLock);

    // If we've been displaced by another owner of the camera, then we can't do anything else
    if (!mQcarcamContext) {
        LOG(WARNING) << "Ignoring startVideoStream call when camera has been lost.";
        return EvsResult::OWNERSHIP_LOST;
    }

    if (mStream.get() != nullptr) {
        LOG(ERROR) << "Ignoring startVideoStream call when a stream is already running.";
        return EvsResult::STREAM_ALREADY_RUNNING;
    }

    int ret = 0;
    qcarcam_param_value_t param;
    param.ptr_value = (void *)&EvsAISCamera::evs_ais_event_cb;
    ret = qcarcam_s_param(mQcarcamContext, QCARCAM_PARAM_EVENT_CB, &param);

    //Default qcarcam events
    param.uint_value = QCARCAM_EVENT_FRAME_READY;
    ret = qcarcam_s_param(mQcarcamContext, QCARCAM_PARAM_EVENT_MASK, &param);

    ret = qcarcam_start(mQcarcamContext);
    if (ret != QCARCAM_RET_OK) {
        LOG(ERROR) << "qcarcam_start() failed";
        return EvsResult::UNDERLYING_SERVICE_ERROR;
    } else
        LOG(DEBUG) << "qcarcam_start() success for stream "<<mDescription.v1.cameraId;

    // Record the user's callback for use when we have a frame ready
    mStream = stream;
    mStream_1_1 = IEvsCameraStream_1_1::castFrom(mStream).withDefault(nullptr);

    if (mStream_1_1 == nullptr) {
        LOG(ERROR) << "Invalid mStream_1_1 for streamId " <<mDescription.v1.cameraId
                   << " continuing with mStream1_0";
    }

    // Set the state of our background thread
    int prevRunMode = mRunMode.fetch_or(RUN);
    if (prevRunMode & RUN) {
        // The background thread is already running, so we can't start a new stream
        LOG(ERROR) << "Already in RUN state, so we can't start a new streaming thread";
        return EvsResult::OK;
    }

    // Fire up a thread to receive and dispatch the qcarcam frames
    mCaptureThread = std::thread([this](){ collectFrames(); });

    // If the client never indicated otherwise, configure ourselves for a single streaming buffer
    if (mFramesAllowed < 1) {
        if (!setAvailableFrames_Locked(1)) {
            LOG(ERROR) << "Failed to start stream because we couldn't get a graphics buffer";
            return EvsResult::BUFFER_NOT_AVAILABLE;
        }
    }

    switch (mHalFrameFormat) {
    case HAL_PIXEL_FORMAT_CbYCrY_422_I:
        mFillBufferFromVideo = fillRGBAFromUYVY;    break;
        break;
    case HAL_PIXEL_FORMAT_YCBCR_422_I:
        mFillBufferFromVideo = fillRGBAFromYUYV;    break;
        break;
    default:
        LOG(ERROR) << "Unhandled output format 0x" << std::hex <<mAisFrameFormat;
    }

    return EvsResult::OK;
}


Return<void> EvsAISCamera::doneWithFrame(const BufferDesc_1_0& buffer)  {
    doneWithFrame_impl(buffer.bufferId, buffer.memHandle);

    return Void();
}


Return<void> EvsAISCamera::stopVideoStream()  {
    LOG(DEBUG) << __FUNCTION__ <<" for stream "<<mDescription.v1.cameraId;

    qcarcam_ret_t ret = QCARCAM_RET_OK;

    if (mStream == nullptr) {
        LOG(ERROR) << "Ignoring stopVideoStream call when a stream is already stopped.";
        return Void();
    }

    if (!mQcarcamContext) {
        LOG(WARNING) << "Ignoring stopVideoStream call when camera has been lost.";
        return Void();
    }

    // Stop AIS stream
    ret = qcarcam_stop(mQcarcamContext);
    if (ret != QCARCAM_RET_OK)
        LOG(ERROR) << "qcarcam_stop() failed";

    // Indicate the background thread to stop
    int prevRunMode = mRunMode.fetch_or(STOPPING);
    if (prevRunMode == STOPPED) {
        // The background thread wasn't running, so set the flag back to STOPPED
        mRunMode = STOPPED;
    } else if (prevRunMode & STOPPING) {
        LOG(ERROR) << "stopStream called while stream is already stopping.  Reentrancy is not supported!";
        return Void();
    } else {
        if (!pCurrentRecord) {
            LOG(ERROR) << "pCurrentRecord is null";
            return Void();
        }
        pCurrentRecord->gCV.notify_one();
        // Block until the background thread is stopped
        if (mCaptureThread.joinable()) {
            mCaptureThread.join();
        }
        LOG(DEBUG) << "Capture thread stopped.";
    }

    if (mStream_1_1 != nullptr) {
        // V1.1 client is waiting on STREAM_STOPPED event.
        std::unique_lock <std::mutex> lock(mAccessLock);

        EvsEventDesc event;
        event.aType = EvsEventType::STREAM_STOPPED;
        auto result = mStream_1_1->notify(event);
        if (!result.isOk()) {
            LOG(ERROR) << "Error delivering end of stream event";
        }

        // Drop our reference to the client's stream receiver
        mStream_1_1 = nullptr;
        mStream     = nullptr;
    } else if (mStream != nullptr) {
        std::unique_lock <std::mutex> lock(mAccessLock);

        // Send one last NULL frame to signal the actual end of stream
        BufferDesc_1_0 nullBuff = {};
        auto result = mStream->deliverFrame(nullBuff);
        if (!result.isOk()) {
            LOG(ERROR) << "Error delivering end of stream marker";
        }

        // Drop our reference to the client's stream receiver
        mStream = nullptr;
    }

    return Void();
}


Return<int32_t> EvsAISCamera::getExtendedInfo(uint32_t /*opaqueIdentifier*/)  {
    LOG(DEBUG) << __FUNCTION__;
    // Return zero by default as required by the spec
    return 0;
}


Return<EvsResult> EvsAISCamera::setExtendedInfo(uint32_t /*opaqueIdentifier*/,
                                                int32_t  /*opaqueValue*/)  {
    LOG(DEBUG) << __FUNCTION__;
    std::lock_guard<std::mutex> lock(mAccessLock);

    // We don't store any device specific information in this implementation
    return EvsResult::INVALID_ARG;
}


// Methods from ::android::hardware::automotive::evs::V1_1::IEvsCamera follow.
Return<void> EvsAISCamera::getCameraInfo_1_1(getCameraInfo_1_1_cb _hidl_cb) {
    LOG(DEBUG) << __FUNCTION__;

    // Send back our self description
    _hidl_cb(mDescription);
    return Void();
}


Return<void> EvsAISCamera::getPhysicalCameraInfo(const hidl_string& id,
                                                 getPhysicalCameraInfo_cb _hidl_cb) {
    LOG(DEBUG) << __FUNCTION__;

    // This method works exactly same as getCameraInfo_1_1() in EVS HW module.
    (void)id;
    _hidl_cb(mDescription);
    return Void();
}


Return<EvsResult> EvsAISCamera::doneWithFrame_1_1(const hidl_vec<BufferDesc_1_1>& buffers)  {

    for (auto&& buffer : buffers) {
        doneWithFrame_impl(buffer.bufferId, buffer.buffer.nativeHandle);
    }

    return EvsResult::OK;
}


Return<EvsResult> EvsAISCamera::pauseVideoStream() {

    if(!qcarcam_pause(mQcarcamContext))
        return EvsResult::OK;

    return EvsResult::UNDERLYING_SERVICE_ERROR;
}


Return<EvsResult> EvsAISCamera::resumeVideoStream() {

    if(!qcarcam_resume(mQcarcamContext))
        return EvsResult::OK;

    return EvsResult::UNDERLYING_SERVICE_ERROR;
}


Return<EvsResult> EvsAISCamera::setMaster() {
    /* Because EVS HW module reference implementation expects a single client at
     * a time, this returns a success code always.
     */
    return EvsResult::OK;
}


Return<EvsResult> EvsAISCamera::forceMaster(const sp<IEvsDisplay_1_0>&) {
    /* Because EVS HW module reference implementation expects a single client at
     * a time, this returns a success code always.
     */
    return EvsResult::OK;
}


Return<EvsResult> EvsAISCamera::unsetMaster() {
    /* Because EVS HW module reference implementation expects a single client at
     * a time, there is no chance that this is called by a non-master client and
     * therefore returns a success code always.
     */
    return EvsResult::OK;
}


Return<void> EvsAISCamera::getParameterList(getParameterList_cb _hidl_cb) {
    hidl_vec<CameraParam> hidlCtrls;
    if (mCameraInfo != nullptr) {
        hidlCtrls.resize(mCameraInfo->controls.size());
        unsigned idx = 0;
        for (auto& [cid, range]: mCameraInfo->controls) {
            hidlCtrls[idx++] = cid;
        }
    }

    _hidl_cb(hidlCtrls);
    return Void();
}


Return<void> EvsAISCamera::getIntParameterRange(CameraParam id,
                                                getIntParameterRange_cb _hidl_cb) {
    if (mCameraInfo != nullptr) {
        auto range = mCameraInfo->controls[id];
        _hidl_cb(get<0>(range), get<1>(range), get<2>(range));
    } else {
        _hidl_cb(0, 0, 0);
    }

    return Void();
}


Return<void> EvsAISCamera::setIntParameter(CameraParam id, int32_t value,
                                           setIntParameter_cb _hidl_cb) {
    int ret = 0;
    qcarcam_param_value_t param;
    qcarcam_param_t qcarcamParamId;
    hidl_vec<int32_t> values;
    values.resize(1);
    values[0] = value;

    if (!convertToqcarcamParamID(id, qcarcamParamId, values, param)) {
        _hidl_cb(EvsResult::INVALID_ARG, values);
    } else {
        EvsResult result = EvsResult::OK;
        ret = qcarcam_s_param(mQcarcamContext, qcarcamParamId, &param);
        if (!ret) {
            result = EvsResult::UNDERLYING_SERVICE_ERROR;
        }

        _hidl_cb(result, values);
    }

    return Void();
}


Return<void> EvsAISCamera::getIntParameter(CameraParam id,
                                           getIntParameter_cb _hidl_cb) {
    int ret = 0;
    qcarcam_param_value_t param;
    qcarcam_param_t qcarcamParamId;
    hidl_vec<int32_t> values;
    values.resize(1);

    if (!convertToqcarcamParamID(id, qcarcamParamId, values, param)) {
        _hidl_cb(EvsResult::INVALID_ARG, values);
    } else {
        EvsResult result = EvsResult::OK;
        ret = qcarcam_g_param(mQcarcamContext, qcarcamParamId, &param);
        if (!ret) {
            result = EvsResult::INVALID_ARG;
        } else {
            convertFormqcarcamParamID(qcarcamParamId, values, param);
        }

        // Report a result
        _hidl_cb(result, values);
    }

    return Void();
}


Return<EvsResult> EvsAISCamera::setExtendedInfo_1_1(uint32_t opaqueIdentifier,
                                                    const hidl_vec<uint8_t>& opaqueValue) {
    mExtInfo.insert_or_assign(opaqueIdentifier, opaqueValue);
    return EvsResult::OK;
}


Return<void> EvsAISCamera::getExtendedInfo_1_1(uint32_t opaqueIdentifier,
                                               getExtendedInfo_1_1_cb _hidl_cb) {
    const auto it = mExtInfo.find(opaqueIdentifier);
    hidl_vec<uint8_t> value;
    auto status = EvsResult::OK;
    if (it == mExtInfo.end()) {
        status = EvsResult::INVALID_ARG;
    } else {
        value = mExtInfo[opaqueIdentifier];
    }

    _hidl_cb(status, value);
    return Void();
}


Return<void>
EvsAISCamera::importExternalBuffers(const hidl_vec<BufferDesc_1_1>& buffers,
                                    importExternalBuffers_cb _hidl_cb) {
    LOG(DEBUG) << __FUNCTION__;

    // If we've been displaced by another owner of the camera, then we can't do anything else
    if (!mQcarcamContext) {
        LOG(WARNING) << "Ignoring a request add external buffers "
                     << "when camera has been lost.";
        _hidl_cb(EvsResult::UNDERLYING_SERVICE_ERROR, mFramesAllowed);
        return {};
    }

    auto numBuffersToAdd = buffers.size();
    if (numBuffersToAdd < 1) {
        LOG(DEBUG) << "No buffers to add.";
        _hidl_cb(EvsResult::OK, mFramesAllowed);
        return {};
    }

    {
        std::scoped_lock<std::mutex> lock(mAccessLock);

        if (numBuffersToAdd > (MAX_BUFFERS_IN_FLIGHT - mFramesAllowed)) {
            numBuffersToAdd -= (MAX_BUFFERS_IN_FLIGHT - mFramesAllowed);
            LOG(WARNING) << "Exceed the limit on number of buffers.  "
                         << numBuffersToAdd << " buffers will be added only.";
        }

        GraphicBufferMapper& mapper = GraphicBufferMapper::get();
        const auto before = mFramesAllowed;
        for (auto i = 0; i < numBuffersToAdd; ++i) {
            // TODO: reject if external buffer is configured differently.
            auto& b = buffers[i];
            const AHardwareBuffer_Desc* pDesc =
                reinterpret_cast<const AHardwareBuffer_Desc *>(&b.buffer.description);

            // Import a buffer to add
            buffer_handle_t memHandle = nullptr;
            status_t result = mapper.importBuffer(b.buffer.nativeHandle,
                                                  pDesc->width,
                                                  pDesc->height,
                                                  1,
                                                  pDesc->format,
                                                  pDesc->usage,
                                                  pDesc->stride,
                                                  &memHandle);
            if (result != android::NO_ERROR || !memHandle) {
                LOG(WARNING) << "Failed to import a buffer " << b.bufferId;
                continue;
            }

            auto stored = false;
            for (auto&& rec : mBuffers) {
                if (rec.handle == nullptr) {
                    // Use this existing entry
                    rec.handle = memHandle;
                    rec.inUse = false;

                    stored = true;
                    break;
                }
            }

            if (!stored) {
                // Add a BufferRecord wrapping this handle to our set of available buffers
                mBuffers.emplace_back(memHandle);
            }

            ++mFramesAllowed;
        }

        _hidl_cb(EvsResult::OK, mFramesAllowed - before);
        return {};
    }
    //NOTE::Still we cannot pass these buffer to Qcarcam because these buffers
    //are hard coded as RGBA8888 and our camera is UYVY
    //TODO::Check the camera format if camera format match with buffer format,
    //then pass these buffer to qcarcam instead of internal buffers
}


EvsResult EvsAISCamera::doneWithFrame_impl(const uint32_t bufferId,
                                           const buffer_handle_t memHandle) {
    std::lock_guard <std::mutex> lock(mAccessLock);

    // If we've been displaced by another owner of the camera, then we can't do anything else
    if (!mQcarcamContext) {
        LOG(WARNING) << "Ignoring doneWithFrame call when camera has been lost.";
    } else {
        if (memHandle == nullptr) {
            LOG(ERROR) << "Ignoring doneWithFrame called with null handle";
        } else if (bufferId >= mBuffers.size()) {
            LOG(ERROR) << "Ignoring doneWithFrame called with invalid bufferId " << bufferId
                       << " (max is " << mBuffers.size() - 1 << ")";
        } else if (!mBuffers[bufferId].inUse) {
            LOG(ERROR) << "Ignoring doneWithFrame called on frame " << bufferId
                       << " which is already free";
        } else {
            // Mark the frame as available
            mBuffers[bufferId].inUse = false;
            mFramesInUse--;

            // If this frame's index is high in the array, try to move it down
            // to improve locality after mFramesAllowed has been reduced.
            if (bufferId >= mFramesAllowed) {
                // Find an empty slot lower in the array (which should always exist in this case)
                for (auto&& rec : mBuffers) {
                    if (rec.handle == nullptr) {
                        rec.handle = mBuffers[bufferId].handle;
                        mBuffers[bufferId].handle = nullptr;
                        break;
                    }
                }
            }
        }
    }

    return EvsResult::OK;
}


bool EvsAISCamera::setAvailableFrames_Locked(unsigned bufferCount) {
    if (bufferCount < 1) {
        LOG(ERROR) << "Ignoring request to set buffer count to zero";
        return false;
    }
    if (bufferCount > MAX_BUFFERS_IN_FLIGHT) {
        LOG(ERROR) << "Rejecting buffer request in excess of internal limit";
        return false;
    }

    // Is an increase required?
    if (mFramesAllowed < bufferCount) {
        // An increase is required
        unsigned needed = bufferCount - mFramesAllowed;
        LOG(INFO) << "Allocating " << needed << " buffers for camera frames";

        unsigned added = increaseAvailableFrames_Locked(needed);
        if (added != needed) {
            // If we didn't add all the frames we needed, then roll back to the previous state
            LOG(ERROR) << "Rolling back to previous frame queue size";
            decreaseAvailableFrames_Locked(added);
            return false;
        }
    } else if (mFramesAllowed > bufferCount) {
        // A decrease is required
        unsigned framesToRelease = mFramesAllowed - bufferCount;
        LOG(INFO) << "Returning " << framesToRelease << " camera frame buffers";

        unsigned released = decreaseAvailableFrames_Locked(framesToRelease);
        if (released != framesToRelease) {
            // This shouldn't happen with a properly behaving client because the client
            // should only make this call after returning sufficient outstanding buffers
            // to allow a clean resize.
            LOG(ERROR) << "Buffer queue shrink failed -- too many buffers currently in use?";
        }
    }

    return true;
}


unsigned EvsAISCamera::increaseAvailableFrames_Locked(unsigned numToAdd) {
    // Acquire the graphics buffer allocator
    GraphicBufferAllocator &alloc(GraphicBufferAllocator::get());

    unsigned added = 0;


    while (added < numToAdd) {
        unsigned pixelsPerLine;
        buffer_handle_t memHandle = nullptr;
        status_t result = alloc.allocate(ALIGN(mAisFrameWidth,64),
                                         mAisFrameHeight,
                                         mFormat, 1,
                                         mUsage,
                                         &memHandle, &pixelsPerLine, 0, "EvsAISCamera");
        if (result != NO_ERROR) {
            LOG(ERROR) << "Error " << result << " allocating "
                       << ALIGN(mAisFrameWidth,64) << " x " << mAisFrameHeight
                       << " graphics buffer";
            break;
        } else {
            LOG(DEBUG) << "Allocated Render RGBA buffer "<<memHandle<<endl
                <<"Width="<<ALIGN(mAisFrameWidth,64)<<" Height="<<mAisFrameHeight<<endl
                <<"Stride="<<pixelsPerLine<<" Format=0x"<<std::hex<<mFormat;
        }
        if (!memHandle) {
            LOG(ERROR) << "We didn't get a buffer handle back from the allocator";
            break;
        }
        if (mStride) {
            if (mStride != pixelsPerLine) {
                LOG(ERROR) << "We did not expect to get buffers with different strides! "<<mStride;
            }
        } else {
            // Gralloc defines stride in terms of pixels per line
            mStride = pixelsPerLine;
        }

        // Find a place to store the new buffer
        bool stored = false;
        for (auto&& rec : mBuffers) {
            if (rec.handle == nullptr) {
                // Use this existing entry
                rec.handle = memHandle;
                rec.inUse = false;
                stored = true;
                break;
            }
        }
        if (!stored) {
            // Add a BufferRecord wrapping this handle to our set of available buffers
            mBuffers.emplace_back(memHandle);
        }

        mFramesAllowed++;
        added++;
    }

    return added;
}


unsigned EvsAISCamera::decreaseAvailableFrames_Locked(unsigned numToRemove) {
    // Acquire the graphics buffer allocator
    GraphicBufferAllocator &alloc(GraphicBufferAllocator::get());

    unsigned removed = 0;

    for (auto&& rec : mBuffers) {
        // Is this record not in use, but holding a buffer that we can free?
        if ((rec.inUse == false) && (rec.handle != nullptr)) {
            // Release buffer and update the record so we can recognize it as "empty"
            alloc.free(rec.handle);
            rec.handle = nullptr;

            mFramesAllowed--;
            removed++;

            if (removed == numToRemove) {
                break;
            }
        }
    }

    return removed;
}


// This is the async callback from the video camera that tells us a frame is ready
void EvsAISCamera::forwardFrame(qcarcam_frame_info_t *frame_info) {
    bool readyForFrame = false;
    size_t idx = 0;

    // Lock scope for updating shared state
    {
        std::lock_guard<std::mutex> lock(mAccessLock);

        // Are we allowed to issue another buffer?
        if (mFramesInUse >= mFramesAllowed) {
            // Can't do anything right now -- skip this frame
            LOG(WARNING) << "Skipped a frame because too many are in flight"
                <<" mFramesInUse="<<mFramesInUse<<" mFramesAllowed="<<mFramesAllowed;
        } else {
            // Identify an available buffer to fill
            for (idx = 0; idx < mBuffers.size(); idx++) {
                if (!mBuffers[idx].inUse) {
                    if (mBuffers[idx].handle != nullptr) {
                        // Found an available record, so stop looking
                        break;
                    }
                }
            }
            if (idx >= mBuffers.size()) {
                // This shouldn't happen since we already checked mFramesInUse vs mFramesAllowed
                LOG(ERROR) << "Failed to find an available buffer slot";
            } else {
                // We're going to make the frame busy
                mBuffers[idx].inUse = true;
                mFramesInUse++;
                readyForFrame = true;
            }
        }
    }

    if (!readyForFrame) {
        // We need to return the vide buffer so it can capture a new frame
        LOG(DEBUG) << "Frame is not ready";
    } else {
        // retrive qcarcam mapped buffer
        if (!qcarcam_mmap_buffer[frame_info->idx].ptr) {
            LOG(ERROR) << "buffer is not mapped";
            return;
        }
        void *pData = (void *)qcarcam_mmap_buffer[frame_info->idx].ptr;

        // Assemble the buffer description we'll transmit below
        BufferDesc_1_1 bufDesc_1_1 = {};
        AHardwareBuffer_Desc* pDesc =
            reinterpret_cast<AHardwareBuffer_Desc *>(&bufDesc_1_1.buffer.description);
        pDesc->width  = p_buffers_output.buffers[frame_info->idx].planes[0].width;
        pDesc->height = p_buffers_output.buffers[frame_info->idx].planes[0].height;
        pDesc->layers = 1;
        pDesc->format = mFormat;
        pDesc->usage  = mUsage;
        pDesc->stride = EvsAISCamera::getStride(p_buffers_output.buffers[frame_info->idx].planes[0].width, mFormat);
        bufDesc_1_1.buffer.nativeHandle = mBuffers[idx].handle;
        bufDesc_1_1.bufferId = idx;
        bufDesc_1_1.deviceId = mDescription.v1.cameraId;
        // timestamp in microseconds.
        bufDesc_1_1.timestamp = frame_info->timestamp;

        // Lock our output buffer for writing
        // TODO(b/145459970): Sometimes, physical camera device maps a buffer
        // into the address that is about to be unmapped by another device; this
        // causes SEGV_MAPPER.
        void *targetPixels = nullptr;
        GraphicBufferMapper &mapper = GraphicBufferMapper::get();
        status_t result =
            mapper.lock(bufDesc_1_1.buffer.nativeHandle,
                        GRALLOC_USAGE_SW_WRITE_OFTEN | GRALLOC_USAGE_SW_READ_NEVER,
                        android::Rect(pDesc->width, pDesc->height),
                        (void **)&targetPixels);

        // If we failed to lock the pixel buffer, we're about to crash, but log it first
        if (!targetPixels) {
            // TODO(b/145457727): When EvsHidlTest::CameraToDisplayRoundTrip
            // test case was repeatedly executed, EVS occasionally fails to map
            // a buffer.
            LOG(ERROR) << "Camera failed to gain access to image buffer for writing - "
                       << " status: " << statusToString(result)
                       << " , error: " << strerror(errno);
        }

        // Transfer the video image into the output buffer, making any needed
        // format conversion along the way
        mFillBufferFromVideo(bufDesc_1_1, (uint8_t *)targetPixels, pData, mStride);

        // Unlock the output buffer
        mapper.unlock(bufDesc_1_1.buffer.nativeHandle);

        // Issue the (asynchronous) callback to the client -- can't be holding
        // the lock
        bool flag = false;
        if (mStream_1_1 != nullptr) {
            hidl_vec<BufferDesc_1_1> frames;
            frames.resize(1);
            frames[0] = bufDesc_1_1;
            auto result = mStream_1_1->deliverFrame_1_1(frames);
            flag = result.isOk();
        } else {
            BufferDesc_1_0 bufDesc_1_0 = {
                pDesc->width,
                pDesc->height,
                pDesc->stride,
                bufDesc_1_1.pixelSize,
                static_cast<uint32_t>(pDesc->format),
                static_cast<uint32_t>(pDesc->usage),
                bufDesc_1_1.bufferId,
                bufDesc_1_1.buffer.nativeHandle
            };

            auto result = mStream->deliverFrame(bufDesc_1_0);
            flag = result.isOk();
        }

        if (flag) {
            LOG(DEBUG) << "Delivered " << bufDesc_1_1.buffer.nativeHandle.getNativeHandle()
                       << " as id " << bufDesc_1_1.bufferId;
        } else {
            // This can happen if the client dies and is likely unrecoverable.
            // To avoid consuming resources generating failing calls, we stop sending
            // frames.  Note, however, that the stream remains in the "STREAMING" state
            // until cleaned up on the main thread.
            LOG(ERROR) << "Frame delivery call failed in the transport layer.";

            // Since we didn't actually deliver it, mark the frame as available
            std::lock_guard<std::mutex> lock(mAccessLock);
            mBuffers[idx].inUse = false;

            mFramesInUse--;
        }
    }
}


bool EvsAISCamera::convertToqcarcamParamID(CameraParam id,
        qcarcam_param_t& qcarcamParamId,
        hidl_vec<int32_t>& values,
        qcarcam_param_value_t& param) {
    switch (id) {
        case CameraParam::BRIGHTNESS:
            qcarcamParamId = QCARCAM_PARAM_BRIGHTNESS;
            if (values.size())
                param.uint_value = values[0];
            break;
        case CameraParam::CONTRAST:
            qcarcamParamId = QCARCAM_PARAM_CONTRAST;
            if (values.size())
                param.uint_value = values[0];
            break;
        case CameraParam::AUTO_EXPOSURE:
            qcarcamParamId = QCARCAM_PARAM_EXPOSURE;
            param.exposure_config.exposure_mode_type = QCARCAM_EXPOSURE_AUTO;
            break;
        case CameraParam::ABSOLUTE_EXPOSURE:
            qcarcamParamId = QCARCAM_PARAM_EXPOSURE;
            param.exposure_config.exposure_mode_type = QCARCAM_EXPOSURE_MANUAL;
            if (values.size())
                param.exposure_config.exposure_time = values[0];
            break;
        case CameraParam::AUTO_WHITE_BALANCE:
        case CameraParam::WHITE_BALANCE_TEMPERATURE:
        case CameraParam::SHARPNESS:
        case CameraParam::AUTO_FOCUS:
        case CameraParam::ABSOLUTE_FOCUS:
        case CameraParam::ABSOLUTE_ZOOM:
        default:
            LOG(ERROR) <<"Camera parameter is unknown";
            return false;
    }
    return true;
}

void EvsAISCamera::convertFormqcarcamParamID(qcarcam_param_t& qcarcamParamId,
        hidl_vec<int32_t>& values,
        qcarcam_param_value_t& param) {
    switch (qcarcamParamId) {
        case QCARCAM_PARAM_BRIGHTNESS:
            if (values.size())
                values[0] = param.uint_value;
            break;
        case QCARCAM_PARAM_CONTRAST:
            if (values.size())
                values[0] = param.uint_value;
            break;
        case QCARCAM_PARAM_EXPOSURE:
            if (values.size())
                if (QCARCAM_EXPOSURE_MANUAL == param.exposure_config.exposure_mode_type)
                    values[0] = param.exposure_config.exposure_time;
            break;
        default:
            LOG(DEBUG) <<"Unsupported ignoring";
    }
}

sp<EvsAISCamera> EvsAISCamera::Create(const char *deviceName, void *m_pAisInputList) {
    unique_ptr<ConfigManager::CameraInfo> nullCamInfo = nullptr;

    return Create(deviceName, m_pAisInputList, nullCamInfo);
}


sp<EvsAISCamera> EvsAISCamera::Create(const char *deviceName,
                                      void *AisInputList,
                                      unique_ptr<ConfigManager::CameraInfo> &camInfo,
                                      const Stream *requestedStreamCfg) {
    LOG(INFO) << "Create " << deviceName;
    int camera_id, stream_id = -1;
    qcarcam_input_t *m_pAisInputList = (qcarcam_input_t*)AisInputList;
    sscanf(deviceName, "%d", &camera_id);
    sp<EvsAISCamera> evsCamera = new EvsAISCamera(deviceName, camInfo);
    if (evsCamera == nullptr) {
        return nullptr;
    }

    //set evsCamera paramaters from qcarcam paramters
    evsCamera->mAisFrameWidth = m_pAisInputList[camera_id].res[0].width;
    evsCamera->mAisFrameHeight = m_pAisInputList[camera_id].res[0].height;
    evsCamera->mAisFrameFormat = m_pAisInputList[camera_id].color_fmt[0];
    evsCamera->mHalFrameFormat = EvsAISCamera::getQcarcamToHalFormat(evsCamera->mAisFrameFormat);

    // Validate a given stream configuration.
    if (camInfo != nullptr && requestedStreamCfg != nullptr) {
        for (auto& [id, cfg] : camInfo->streamConfigurations) {
            // RawConfiguration has id, width, height, format, direction, and
            // fps.
            if (cfg[3] == static_cast<uint32_t>(requestedStreamCfg->format)||
                    HAL_PIXEL_FORMAT_RGBA_8888 == static_cast<int32_t>(requestedStreamCfg->format)) {
                if (cfg[1] == requestedStreamCfg->width &&
                        cfg[2] == requestedStreamCfg->height) {
                    // Find exact match, update width, height and format.
                    stream_id = cfg[0];
                    evsCamera->mAisFrameWidth = requestedStreamCfg->width;
                    evsCamera->mAisFrameHeight = requestedStreamCfg->height;
                    LOG(ERROR) << "Stream config is set from input stream config";
                    break;
                }
            }
        }
        if (-1 == stream_id) {
            LOG(ERROR) << "Given stram config does not match with existing config";
            return nullptr;
        }
    } else if (camInfo != nullptr) {
        //Obtain valid streamId from CameraInfo of ConfigManager
        for (auto& [id, cfg] : camInfo->streamConfigurations) {
            if (cfg[0] == camera_id) {
                // Find exact match, update width, height and format.
                stream_id = cfg[0];
                evsCamera->mAisFrameWidth = camInfo->streamConfigurations[stream_id][1];
                evsCamera->mAisFrameHeight = camInfo->streamConfigurations[stream_id][2];
                LOG(ERROR) << "Stream config is set from xml stream config";
                break;
            }
        }
        if (-1 == stream_id) {
            LOG(ERROR) << "Given stram config does not match with existing config";
            return nullptr;
        }
    } else
        LOG(ERROR) << "Stream config is not given taking qcarcam query input values";

    // Initialize qcarcam camera
    evsCamera->mQcarcamContext = qcarcam_open((qcarcam_input_desc_t)camera_id);
    if (evsCamera->mQcarcamContext == 0)
        LOG(ERROR) << "qcarcam_open() failed";
    else {
        LOG(DEBUG) << "qcarcam_open() success for stream "<<camera_id
            <<" mQcarcamContext = "<<evsCamera->mQcarcamContext;
        mMultiCamQLock.lock();
        sQcarcamCameraArray[camera_id].gQcarcamContext = evsCamera->mQcarcamContext;
        evsCamera->pCurrentRecord = &sQcarcamCameraArray[camera_id];
        mMultiCamQLock.unlock();
    }
    evsCamera->mRunMode = STOPPED;

    // Please note that the buffer usage flag does not come from a given stream
    // configuration.
    evsCamera->mUsage  = GRALLOC_USAGE_HW_TEXTURE     |
        GRALLOC_USAGE_SW_READ_RARELY |
        GRALLOC_USAGE_SW_WRITE_OFTEN;

    LOG(ERROR) << "evsCamera->mAisFrameWidth = " << evsCamera->mAisFrameWidth <<endl
        <<"evsCamera->mAisFrameHeight = " << evsCamera->mAisFrameHeight <<endl
        <<"evsCamera->mAisFrameFormat = 0x" << std::hex <<evsCamera->mAisFrameFormat <<endl
        <<"evsCamera->mHalFrameFormat = 0x" << std::hex <<evsCamera->mHalFrameFormat;

    return evsCamera;
}

/**
 * Qcarcam event callback function
 * @param hndl
 * @param event_id
 * @param p_payload
 */
void EvsAISCamera::evs_ais_event_cb(qcarcam_hndl_t hndl, qcarcam_event_t event_id, qcarcam_event_payload_t *p_payload)
{
    int q_size = 0;
    switch (event_id)
    {
        case QCARCAM_EVENT_FRAME_READY:
            //ALOGI("received QCARCAM_EVENT_FRAME_READY");
            break;
        default:
            LOG(ERROR) << "received unsupported event "<< event_id;
            break;
    }

    //TODO::Protect with semaphore
    // This stream should be already in Queue
    mMultiCamQLock.lock();
    gQcarCamClientData *pRecord = findEventQByHndl(hndl);
    if (!pRecord) {
            LOG(ERROR) << "ERROR::Requested qcarcam_hndl "<<hndl<<" not found";
            mMultiCamQLock.unlock();
            return;
    }
    else {
        //ALOGI("Found qcarcam_hndl in the list");
    }
    mMultiCamQLock.unlock();

    // Push the event into queue
    if (pRecord)
    {
        std::unique_lock<std::mutex> lk(pRecord->gEventQLock);
        q_size = pRecord->sQcarcamList.size();
        if (q_size < 3)
        {
            pRecord->sQcarcamList.emplace_back(event_id, p_payload);
            //ALOGI("Pushed event id %d to Event Queue", (int)event_id);
        }
        else {
            LOG(ERROR) << "Max events are Queued in event Q";
        }
        lk.unlock();
        pRecord->gCV.notify_one();
    }
}

gQcarCamClientData* EvsAISCamera::findEventQByHndl(const qcarcam_hndl_t qcarcam_hndl) {
    // Find the named camera
    int i = 0;
    for (i=0; i<MAX_AIS_CAMERAS; i++) {
        if (sQcarcamCameraArray[i].gQcarcamContext == qcarcam_hndl) {
            // Found a match!
            return &sQcarcamCameraArray[i];
        }
    }
    LOG(ERROR) << "ERROR gQcarcamContext = "<< qcarcam_hndl <<" did not match!!";

    // We didn't find a match
    return nullptr;
}

// This runs on a background thread to receive and dispatch qcarcam frames
void EvsAISCamera::collectFrames() {
    int q_size = 0;
    qcarcam_ret_t ret;
    LOG(DEBUG) << "collectFrames thread running";

    if (!this->pCurrentRecord) {
        LOG(ERROR) << "ERROR::Requested qcarcam_hndl not found in the list";
        LOG(ERROR) << "VideoCapture thread ending";
        mRunMode = STOPPED;
        return;
    }
    // Run until our atomic signal is cleared
    while (mRunMode == RUN) {
        // Wait for a buffer to be ready
        std::unique_lock<std::mutex> lk(this->pCurrentRecord->gEventQLock);
        this->pCurrentRecord->gCV.wait(lk);
        // fetch events from event Q
        q_size = this->pCurrentRecord->sQcarcamList.size();
        if (q_size) {
            //ALOGI("Found %d events in the Event Queue", q_size);
            this->pCurrentRecord->sQcarcamList.pop_front();
            lk.unlock();

            ret = qcarcam_get_frame(mQcarcamContext, &frame_info, 500000000, 0);

            if (QCARCAM_RET_OK != ret)
            {
                LOG(ERROR) << "qcarcam_get_frame failed "<<mQcarcamContext<<" ret "<< ret;
            }
            else
            {
                //ALOGI("Fetched new frame from AIS");
#ifdef ENABLE_FRAME_DUMP
                dumpqcarcamFrame(&frame_info);
#endif
                forwardFrame(&frame_info);
                // We can release the buffer here because we did memcpy to app
                // RGBA8888 buffer
                ret = qcarcam_release_frame(mQcarcamContext, frame_info.idx);
                if (QCARCAM_RET_OK != ret)
                {
                    LOG(ERROR) << "qcarcam_release_frame()"<< frame_info.idx << " failed";
                }
            }
        }
        else {
            //ALOGI("Event Q is empty");
            lk.unlock();
        }
    }

    // Mark ourselves stopped
    LOG(ERROR) << "CollectFrame thread ending";
    mRunMode = STOPPED;
}

void EvsAISCamera::dumpqcarcamFrame(qcarcam_frame_info_t *frame_info)
{
    FILE *fp;
    size_t numBytesWritten = 0;
    size_t numByteToWrite = 0;
    unsigned char *pBuf = 0;
    static int frame_cnt = 0;
    char filename[128];

    if (frame_cnt > 5)
        return;

    snprintf(filename, sizeof(filename), "%s_%d","/data/vendor/camera/evs_frame",frame_cnt);

    if (NULL == frame_info)
    {
        LOG(ERROR) << "Enpty frame info";
        return;
    }

    if (!qcarcam_mmap_buffer[frame_info->idx].ptr)
    {
        LOG(ERROR) << "buffer is not mapped";
        return;
    }

    fp = fopen(filename, "w+");

    LOG(ERROR) << "dumping qcarcam frame "<< filename <<" numbytes "
        << qcarcam_mmap_buffer[frame_info->idx].size;

    if (0 != fp)
    {
        pBuf = (unsigned char *)qcarcam_mmap_buffer[frame_info->idx].ptr;
        numByteToWrite = qcarcam_mmap_buffer[frame_info->idx].size;

        numBytesWritten = fwrite(pBuf, 1, numByteToWrite, fp);

        if (numBytesWritten != numByteToWrite)
        {
            LOG(ERROR) << "error no data written to file";
        }
        fclose(fp);
    }
    else
    {
        LOG(ERROR) << "failed to open file";
        return;
    }
    frame_cnt++;
}

uint32_t EvsAISCamera::getStride(uint32_t width, uint32_t mFormat)
{
    uint32_t stride_val = 1;
    switch(mFormat)
    {
        case HAL_PIXEL_FORMAT_RGBA_8888:
            stride_val = 4;
            break;
        case HAL_PIXEL_FORMAT_CbYCrY_422_I:
            stride_val = 2;
            break;
        case HAL_PIXEL_FORMAT_RGB_888:
            stride_val = 3;
            break;
        default:
            stride_val = 2;
    }
    return (width * stride_val);
}

qcarcam_color_fmt_t EvsAISCamera::getHalToQcarcamFormat(uint32_t halFormat) {
    switch(halFormat) {
        case HAL_PIXEL_FORMAT_CbYCrY_422_I:
            return QCARCAM_FMT_UYVY_8;
        case HAL_PIXEL_FORMAT_YCBCR_422_I:
            return QCARCAM_FMT_YUYV_8;
        case HAL_PIXEL_FORMAT_RGB_888:
            return QCARCAM_FMT_RGB_888;
        case HAL_PIXEL_FORMAT_RAW8:
            return QCARCAM_FMT_MIPIRAW_8;
        case HAL_PIXEL_FORMAT_RAW10:
            return QCARCAM_FMT_MIPIRAW_10;
        case HAL_PIXEL_FORMAT_RAW12:
            return QCARCAM_FMT_MIPIRAW_12;
        default: LOG(ERROR) << "Unsupported HAL format 0x"<<std::hex<<halFormat;
                 return QCARCAM_FMT_UYVY_8;
    }
}

uint32_t EvsAISCamera::getQcarcamToHalFormat(qcarcam_color_fmt_t qcarcamFormat)
{
    switch(qcarcamFormat)
    {
        case QCARCAM_FMT_UYVY_8:
        case QCARCAM_FMT_UYVY_10:
        case QCARCAM_FMT_UYVY_12:
            return HAL_PIXEL_FORMAT_CbYCrY_422_I;
        case QCARCAM_FMT_YUYV_8:
        case QCARCAM_FMT_YUYV_10:
        case QCARCAM_FMT_YUYV_12:
            return HAL_PIXEL_FORMAT_YCBCR_422_I;
        case QCARCAM_FMT_RGB_888:
            return HAL_PIXEL_FORMAT_RGB_888;
        case QCARCAM_FMT_MIPIRAW_8:
            return HAL_PIXEL_FORMAT_RAW8;
        case QCARCAM_FMT_MIPIRAW_10:
            return HAL_PIXEL_FORMAT_RAW10;
        case QCARCAM_FMT_MIPIRAW_12:
            return HAL_PIXEL_FORMAT_RAW12;
        default: LOG(ERROR) << "Unsupported HAL format 0x"<<std::hex<<qcarcamFormat;
            return -1;
    }
}

} // namespace implementation
} // namespace V1_1
} // namespace evs
} // namespace automotive
} // namespace hardware
} // namespace android
