/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FsResponseDispatcher.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

void FsResponseDispatcher::addListener(IEndpointFileServiceResponseListener& listener)
{
    mListeners.emplace_back(&listener);
}

void FsResponseDispatcher::notifyListeners(
    std::function<void(IEndpointFileServiceResponseListener*)> notificationFunction)
{
    for (auto listener : mListeners) {
        notificationFunction(listener);
    }
}

void FsResponseDispatcher::onOpen(const std::string& path,
                                  EFileOperationStatus status,
                                  uint16_t handle)
{
    notifyListeners(
        [&path, status, handle](auto listener) { listener->onOpen(path, status, handle); });
}

void FsResponseDispatcher::onClose(uint16_t handle, EFileOperationStatus status)
{
    notifyListeners([=](auto listener) { listener->onClose(handle, status); });
}

void FsResponseDispatcher::onRead(uint16_t handle,
                                  EFileOperationStatus status,
                                  const std::vector<uint8_t>& data)
{
    notifyListeners([=, &data](auto listener) { listener->onRead(handle, status, data); });
}

void FsResponseDispatcher::onWrite(uint16_t handle, EFileOperationStatus status)
{
    notifyListeners([=](auto listener) { listener->onWrite(handle, status); });
}

void FsResponseDispatcher::onErase(uint16_t handle, EFileOperationStatus status)
{
    notifyListeners([=](auto listener) { listener->onErase(handle, status); });
}

void FsResponseDispatcher::onVerify(uint16_t handle,
                                    EFileOperationStatus status,
                                    const file_signature& signature)
{
    notifyListeners(
        [=, &signature](auto listener) { listener->onVerify(handle, status, signature); });
}

void FsResponseDispatcher::onSign(uint16_t handle, EFileOperationStatus status)
{
    notifyListeners([=](auto listener) { listener->onSign(handle, status); });
}

void FsResponseDispatcher::onTimeout(uint16_t handle)
{
    notifyListeners([=](auto listener) { listener->onTimeout(handle); });
}

void FsResponseDispatcher::onOpenTimeout(const std::string& path)
{
    notifyListeners([=](auto listener) { listener->onOpenTimeout(path); });
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
