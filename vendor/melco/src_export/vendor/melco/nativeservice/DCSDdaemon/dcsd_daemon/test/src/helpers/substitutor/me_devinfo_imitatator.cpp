/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "me_devinfo_imitatator.h"
#include "common.h"
#include "external_controls_handler/devinfo_common.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

MeDevinfoImitatator::MeDevinfoImitatator()
    : ISubstituteFile(ME_DEVINFO_DEVICE_NAME, ME_DEVINFO_FD_BASE)
    , read_buffer_({})
    , read_buffer_size_(/*PARTITION_SIZE * MAX_PARTITIONS*/ 0)
    , read_count_(0)
    , write_buffer_({})
{
}

void MeDevinfoImitatator::setReadBuffer(std::vector<char> bufferValue)
{
    read_buffer_ = bufferValue;
}

void MeDevinfoImitatator::resetWriteBuffer()
{ /*write_buffer_.fill({0});*/
}

void MeDevinfoImitatator::resetReadBufferCounter() { read_count_ = 0; }

void MeDevinfoImitatator::setOpenHandler(ISubstituteFile::OnEvent event_handler)
{
    on_get_descriptor_ = event_handler;
}

void MeDevinfoImitatator::setReadBufferSize(uint32_t size) { read_buffer_size_ = size; }

std::vector<char> MeDevinfoImitatator::getWriteBuffer() const { return write_buffer_; }

uint32_t MeDevinfoImitatator::getReadBufferCounter() const { return read_count_; }

ssize_t MeDevinfoImitatator::read(int /*fd*/, void* buf, size_t n)
{
    ssize_t ret = 0;
    if (n != /*PARTITION_SIZE * MAX_PARTITIONS*/ 0) {
        fprintf(stderr, "MeDevinfoImitatator::read() invalid size = %zu\n", n);
    }
    else {
        std::vector<char>& data = *reinterpret_cast<std::vector<char>*>(buf);
        data = read_buffer_;
        ret = read_buffer_size_;
        read_count_++;
    }
    return static_cast<ssize_t>(ret);
}

ssize_t MeDevinfoImitatator::write(int /*fd*/, const void* buf, size_t n)
{
    if (buf != nullptr) {
        const std::vector<char>& data = *reinterpret_cast<const std::vector<char>*>(buf);
        write_buffer_ = data;
    }
    return static_cast<ssize_t>(n);
}

int MeDevinfoImitatator::ioctl(int /*fd*/, unsigned long /*request*/, va_list /*ar*/) { return 1; }

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
