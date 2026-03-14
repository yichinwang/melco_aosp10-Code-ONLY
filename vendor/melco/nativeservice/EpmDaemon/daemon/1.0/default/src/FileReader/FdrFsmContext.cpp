/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FdrFsmContext.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

void FdrFsmContext::setCurrentHandle(uint16_t handle) { mHandle = handle; }
uint16_t FdrFsmContext::getCurrentHandle() const { return mHandle; }

void FdrFsmContext::setCurrentFileName(const std::string& name) { mFileName = name; }
std::string FdrFsmContext::getCurrentFileName() const { return mFileName; }

void FdrFsmContext::setSystemLogSize(uint32_t size) { mExpectedSystemLogSize = size; }
uint32_t FdrFsmContext::getSystemLogSize() const { return mExpectedSystemLogSize; }

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
