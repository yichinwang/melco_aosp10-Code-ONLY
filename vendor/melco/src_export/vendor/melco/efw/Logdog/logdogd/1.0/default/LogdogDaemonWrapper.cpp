/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LogdogDaemonWrapper.h"
#include "LogdogDaemonIf.h"
#include <jni.h>

namespace mitsubishielectric {
namespace ahu {
namespace logdogd {
namespace V1_0 {
namespace implementation {

/**
 * Registers callback to Logdog daemon and returns request interface of Logdog daemon through lambda callback.
 *
 * @param callback [in] Class object of callback function of the client
 */
Return<void> LogdogDaemonWrapper::createLogdogDaemonInterface(const sp<ILogdogDaemonCallback>& callback, createLogdogDaemonInterface_cb _hidl_cb) {
    sp<LogdogDaemonIf> daemonIfImpl = new LogdogDaemonIf(callback, this);
    int32_t result = JNI_OK;
    _hidl_cb(result, daemonIfImpl);
    return Void();
}

/**
 * Provides class instance of LogdogDamonWrapper
 */
ILogdogDaemonWrapper *LogdogDaemonWrapper::getInstance() {
    return new(std::nothrow) LogdogDaemonWrapper();
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace logdogd
}  // namespace ahu
}  // namespace mitsubishielectric
