/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "OperationOverflow.h"
#include <EarlyHMIDaemonLog.h>
#include <FrameUnpacker.h>
#include <IFrame.h>
#include <IFrameTaskSource.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

namespace {
const uint8_t RGB_PIXEL_SIZE = 3;
const uint8_t ARGB_PIXEL_SIZE = 4;
const ssize_t MAX_FRAME_SIZE = 100000000;
}  // namespace

FrameUnpacker::FrameUnpacker(ssize_t frameSize, IFrameTaskSource& taskSource, int idx)
    : m_idx(idx)
    , m_size(std::min(frameSize, MAX_FRAME_SIZE))  // in pixels
    , m_buffer(m_size * ARGB_PIXEL_SIZE)
    , m_taskSource(taskSource)
{
    MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::FrameUnpacker_create, m_idx);
    m_thread = std::thread(&FrameUnpacker::doRun, this);
}

FrameUnpacker::~FrameUnpacker()
{
    MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::FrameUnpacker_start_destroy, m_idx);
    m_thread.join();

    if (mIsInitialized) {
        int errorCode = inflateEnd(&mStream);
        if (errorCode < 0) {
            MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::AnimationLoader_error_end_strm);
        }
        mIsInitialized = false;
    }

    MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::FrameUnpacker_destroyed, m_idx);
}

void FrameUnpacker::doRun()
{
    while (auto task = m_taskSource.getTask()) {
        task->performUnpack(
            [this](unsigned char* buf, unsigned int size) { return decodeDeflate(buf, size); });
    }
    MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::FrameUnpacker_doRun_end, m_idx);
}

/*!
 * @brief decodes data encoded with deflate
 * @param encoded is a pointer to encoded data
 * @param decoded is a destination for decoded data
 * @param encodedSize size of the encoded data
 * @return errorCode from zlib
 */
unsigned char* FrameUnpacker::decodeDeflate(unsigned char* inbuf, unsigned int compressedSize)
{
    int errorCode = 0;
    mStream.avail_in = compressedSize;
    mStream.next_in = static_cast<Bytef*>(inbuf);
    overflow::isMul(m_size, (unsigned int)RGB_PIXEL_SIZE, mStream.avail_out);
    mStream.next_out = static_cast<Bytef*>(m_buffer.data() + m_size);

    if (!mIsInitialized) {
        errorCode = inflateInit(&mStream);
        if (errorCode < 0) {
            MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::AnimationLoader_failed_inflate_init);
            goto end;
        }
        mIsInitialized = true;
    }
    else {
        errorCode = inflateReset2(&mStream, MAX_WBITS);
        if (errorCode < 0) {
            MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::AnimationLoader_failed_inflate_reset);
            goto end;
        }
    }

    errorCode = inflate(&mStream, Z_FINISH);
    if (errorCode < 0) {
        MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::AnimationLoader_failed_inflate_stream);
        goto end;
    }

    RGB2ARGB();
    return m_buffer.data();
end:
    return nullptr;
}

/*!
 * @brief converts data from RGB format to ARGB
 * @param src data in RGB format
 * @return same data in the ARGB format
 */
void FrameUnpacker::RGB2ARGB()
{
    auto ret = m_buffer.begin();
    auto src = m_buffer.begin() + m_size;
    for (; src < m_buffer.end() && ret < m_buffer.end();) {
        *ret++ = *src++;
        *ret++ = *src++;
        *ret++ = *src++;
        *ret++ = 0xff;
    }
}

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com