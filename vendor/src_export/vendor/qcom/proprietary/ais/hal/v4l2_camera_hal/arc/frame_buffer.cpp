/* Copyright 2017 The Chromium OS Authors. All rights reserved.
 * Use of this source code is governed by a BSD-style license that can be
 * found in the LICENSE file.
 */

#define LOG_TAG "FrameBuffer"
#include "arc/frame_buffer.h"

#include <sys/mman.h>

#include <utility>

#include "arc/common.h"
#include "arc/image_processor.h"
#include <gralloc_priv.h>

namespace arc {

FrameBuffer::FrameBuffer()
    : data_(nullptr),
      data_size_(0),
      buffer_size_(0),
      width_(0),
      height_(0),
      fourcc_(0) {}

FrameBuffer::~FrameBuffer() {}

int FrameBuffer::SetDataSize(size_t data_size) {
  if (data_size > buffer_size_) {
    LOGF(ERROR) << "Buffer overflow: Buffer only has " << buffer_size_
                << ", but data needs " << data_size;
    return -EINVAL;
  }
  data_size_ = data_size;
  return 0;
}

AllocatedFrameBuffer::AllocatedFrameBuffer(int buffer_size) {
  buffer_.reset(new uint8_t[buffer_size]);
  buffer_size_ = buffer_size;
  data_ = buffer_.get();
}

AllocatedFrameBuffer::AllocatedFrameBuffer(uint8_t* buffer, int buffer_size) {
  buffer_.reset(buffer);
  buffer_size_ = buffer_size;
  data_ = buffer_.get();
}

AllocatedFrameBuffer::~AllocatedFrameBuffer() {}

int AllocatedFrameBuffer::SetDataSize(size_t size) {
  if (size > buffer_size_) {
    buffer_.reset(new uint8_t[size]);
    buffer_size_ = size;
    data_ = buffer_.get();
  }
  data_size_ = size;
  return 0;
}

void AllocatedFrameBuffer::Reset() { memset(data_, 0, buffer_size_); }

V4L2FrameBuffer::V4L2FrameBuffer(base::ScopedFD fd, int buffer_size,
                                 uint32_t width, uint32_t height,
                                 uint32_t fourcc)
    : fd_(std::move(fd)), is_mapped_(false) {
  buffer_size_ = buffer_size;
  width_ = width;
  height_ = height;
  fourcc_ = fourcc;
}

V4L2FrameBuffer::~V4L2FrameBuffer() {
  if (Unmap()) {
    LOGF(ERROR) << "Unmap failed";
  }
}

int V4L2FrameBuffer::Map() {
  base::AutoLock l(lock_);
  if (is_mapped_) {
    LOGF(ERROR) << "The buffer is already mapped";
    return -EINVAL;
  }
  void* addr = mmap(NULL, buffer_size_, PROT_READ, MAP_SHARED, fd_.get(), 0);
  if (addr == MAP_FAILED) {
    LOGF(ERROR) << "mmap() failed: " << strerror(errno);
    return -EINVAL;
  }
  data_ = static_cast<uint8_t*>(addr);
  is_mapped_ = true;
  return 0;
}

int V4L2FrameBuffer::Unmap() {
  base::AutoLock l(lock_);
  if (is_mapped_ && munmap(data_, buffer_size_)) {
    LOGF(ERROR) << "mummap() failed: " << strerror(errno);
    return -EINVAL;
  }
  is_mapped_ = false;
  return 0;
}

GrallocFrameBuffer::GrallocFrameBuffer(buffer_handle_t buffer, uint32_t width,
                                       uint32_t height, uint32_t fourcc,
                                       uint32_t device_buffer_length,
                                       uint32_t stream_usage)
    : buffer_(buffer),
      is_mapped_(false),
      device_buffer_length_(device_buffer_length),
      stream_usage_(stream_usage) {

          s_pGrallocModule = NULL;
          s_pGrallocDevice = NULL;
          hw_get_module(GRALLOC_HARDWARE_MODULE_ID, &s_pGrallocModule);
          if (NULL != s_pGrallocModule)
          {
              gralloc1_device_t* pGrallocDevice = NULL;
              int grallocResult  = gralloc1_open(s_pGrallocModule, &pGrallocDevice);
              if (NULL != pGrallocDevice)
              {
                  s_pGrallocDevice = reinterpret_cast<hw_device_t*>(pGrallocDevice);
              }
              else
              {
                  LOGF(ERROR) << "Failed to open the Gralloc device error"<<grallocResult;
              }
          }
          else
          {
              LOGF(ERROR) << "Failed to get Gralloc module";
          }

          width_ = width;
          height_ = height;
          fourcc_ = fourcc;

      }

GrallocFrameBuffer::~GrallocFrameBuffer() {
  if (Unmap()) {
    LOGF(ERROR) << "Unmap failed";
  }
}

int GrallocFrameBuffer::Map() {
    base::AutoLock l(lock_);
    if (is_mapped_) {
        LOGF(ERROR) << "The buffer is already mapped";
        return -EINVAL;
    }

    void* addr = NULL;
    int ret = 0;
    switch (fourcc_) {
        case V4L2_PIX_FMT_YUV420:
        case V4L2_PIX_FMT_YVU420:
        case V4L2_PIX_FMT_YUYV:
            {
            android_ycbcr      androidYuvInfo[2] = { {0}, {0} };

            gralloc1_device_t* pGrallocDevice = reinterpret_cast<gralloc1_device_t*>(s_pGrallocDevice);
            void**                  ppBaseAddress = NULL;

            ppBaseAddress=(void **)malloc(sizeof(uint64_t *));


            gralloc1_rect_t    grallocAccessRegion  = { 0 };
            long long              producerUsage        = GRALLOC1_PRODUCER_USAGE_NONE;
            long long              consumerUsage        = GRALLOC1_CONSUMER_USAGE_NONE;
            int                acquireFence         = -1;   ///@todo (ESX-8729) Need to set valid acquire fence

            grallocAccessRegion.left   = 0;
            grallocAccessRegion.top    = 0;
            grallocAccessRegion.width  = width_;
            grallocAccessRegion.height = height_;

            producerUsage = GRALLOC1_PRODUCER_USAGE_CPU_WRITE | GRALLOC1_PRODUCER_USAGE_CPU_READ;
            consumerUsage = GRALLOC1_CONSUMER_USAGE_CPU_READ;

            if (GRALLOC1_ERROR_NONE != reinterpret_cast<GRALLOC1_PFN_LOCK>(pGrallocDevice->getFunction(
                            pGrallocDevice,
                            GRALLOC1_FUNCTION_LOCK))(
                            pGrallocDevice,
                            buffer_,
                            producerUsage,
                            consumerUsage,
                            &grallocAccessRegion,
                            ppBaseAddress,
                            acquireFence))
            {
                LOGF(ERROR) << "In GRALLOC1_FUNCTION_LOCK failed";
                free(ppBaseAddress);
                return -EINVAL;
            }
			
            free(ppBaseAddress);

            if (GRALLOC1_ERROR_NONE == reinterpret_cast<GRALLOC1_PFN_PERFORM> (
                        pGrallocDevice->getFunction(pGrallocDevice, GRALLOC1_FUNCTION_PERFORM)) (
                        pGrallocDevice,
                        GRALLOC_MODULE_PERFORM_GET_YUV_PLANE_INFO,
                        buffer_,
                        &androidYuvInfo))
            {
                // Gralloc fills in androidYuvInfo[0] with the top field and androidYuvInfo[1] with the bottom field
                // Ignore the bottom field for now
                //memcpy(&yuv_data, &(androidYuvInfo[0]), sizeof(android_ycbcr));
                addr = androidYuvInfo[0].y;
            }
            else
                return -EINVAL;
            break;
            }
        case V4L2_PIX_FMT_RGB32:
        case V4L2_PIX_FMT_BGR32:
            {

                gralloc1_device_t* pGrallocDevice_rec = reinterpret_cast<gralloc1_device_t*>(s_pGrallocDevice);
                void**                  ppBaseAddress_rec = NULL;


				gralloc1_rect_t    grallocAccessRegion_rec  = { 0 };
                long long              producerUsage_rec        = GRALLOC1_PRODUCER_USAGE_NONE;
                long long              consumerUsage_rec        = GRALLOC1_CONSUMER_USAGE_NONE;
                int                acquireFence_rec         = -1;

                grallocAccessRegion_rec.left   = 0;
                grallocAccessRegion_rec.top    = 0;
                grallocAccessRegion_rec.width  = width_;
                grallocAccessRegion_rec.height = height_;

                producerUsage_rec = GRALLOC1_PRODUCER_USAGE_CPU_WRITE | GRALLOC1_PRODUCER_USAGE_CPU_READ;
                consumerUsage_rec = GRALLOC1_CONSUMER_USAGE_CPU_READ;

                ppBaseAddress_rec=(void **)malloc(sizeof(uint64_t *));
                // LOGF(ERROR) << "ppBaseAddress_rec malloc: "<< ppBaseAddress_rec;

                if (GRALLOC1_ERROR_NONE != reinterpret_cast<GRALLOC1_PFN_LOCK>(pGrallocDevice_rec->getFunction(
                                pGrallocDevice_rec,
                                GRALLOC1_FUNCTION_LOCK))(
                                pGrallocDevice_rec,
                                buffer_,
                                producerUsage_rec,
                                consumerUsage_rec,
                                &grallocAccessRegion_rec,
                                ppBaseAddress_rec,
                                acquireFence_rec))
                {
					LOGF(ERROR) << "In GRALLOC1_FUNCTION_LOCK failed";
					free(ppBaseAddress_rec);
                    return -EINVAL;
                }

				free(ppBaseAddress_rec);

                if (GRALLOC1_ERROR_NONE == reinterpret_cast<GRALLOC1_PFN_PERFORM> (
                            pGrallocDevice_rec->getFunction(pGrallocDevice_rec, GRALLOC1_FUNCTION_PERFORM)) (
                            pGrallocDevice_rec,
                            GRALLOC_MODULE_PERFORM_GET_RGB_DATA_ADDRESS,
                            buffer_,
                            &addr)) {
                    //do nothing.
                }
                else
                    return -EINVAL;
                break;
            }
        default:
            return -EINVAL;
    }

    data_ = static_cast<uint8_t*>(addr);
    if (fourcc_ == V4L2_PIX_FMT_YVU420 || fourcc_ == V4L2_PIX_FMT_YUV420 ||
            fourcc_ == V4L2_PIX_FMT_NV21 || fourcc_ == V4L2_PIX_FMT_RGB32 ||
            fourcc_ == V4L2_PIX_FMT_BGR32) {
        buffer_size_ = ImageProcessor::GetConvertedSize(fourcc_, width_, height_);
        // LOGF(WARNING) << "buffer_size_ optined is "<<buffer_size_;
    }
    is_mapped_ = true;
    return 0;
}

int GrallocFrameBuffer::Unmap() {
  base::AutoLock l(lock_);
  is_mapped_ = false;
  return 0;
}

}  // namespace arc
