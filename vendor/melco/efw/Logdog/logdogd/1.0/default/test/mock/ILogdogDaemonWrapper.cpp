/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <mitsubishielectric/ahu/logdogd/1.0/ILogdogDaemonWrapper.h>

namespace sandbox {

::android::sp<mitsubishielectric::ahu::logdogd::V1_0::ILogdogDaemonWrapper> logdogDaemonWrapper;

}

namespace mitsubishielectric {
namespace ahu {
namespace logdogd {
namespace V1_0 {

::android::status_t ILogdogDaemonWrapper::registerAsService(const std::string& /*serviceName*/)
{
    sandbox::logdogDaemonWrapper = this;
    return 0;
}

}  // namespace V1_0
}  // namespace logdogd
}  // namespace ahu
}  // namespace mitsubishielectric
