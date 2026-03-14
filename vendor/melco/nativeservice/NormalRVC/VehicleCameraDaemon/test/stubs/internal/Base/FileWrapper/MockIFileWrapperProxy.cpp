/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MockIFileWrapperProxy.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

MockIFileWrapperProxy::MockIFileWrapperProxy(NiceMock<MockIFileWrapper>& fileWrapper)
    : mFileWrapper{fileWrapper} {};

size_t MockIFileWrapperProxy::readFile(std::string& buf, size_t count) const
{
    return mFileWrapper.readFile(buf, count);
}
bool MockIFileWrapperProxy::writeFile(const std::string& buf) const
{
    return mFileWrapper.writeFile(buf);
}
size_t MockIFileWrapperProxy::getFileSize() const { return mFileWrapper.getFileSize(); }
bool MockIFileWrapperProxy::seekFile(int64_t offset, FilePosition from) const
{
    return mFileWrapper.seekFile(offset, from);
}
std::pair<bool, int16_t> MockIFileWrapperProxy::pollFile(int32_t timeout, int16_t events) const
{
    return mFileWrapper.pollFile(timeout, events);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com