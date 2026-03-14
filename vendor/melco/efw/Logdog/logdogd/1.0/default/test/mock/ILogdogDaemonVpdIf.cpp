/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <mitsubishielectric/ahu/logdogd/1.0/ILogdogDaemonVpdIf.h>

namespace sandbox {

::android::sp<mitsubishielectric::ahu::logdogd::V1_0::ILogdogDaemonVpdIf> logdogDaemonVpdIf;

}

namespace mitsubishielectric {
namespace ahu {
namespace logdogd {
namespace V1_0 {

::android::status_t ILogdogDaemonVpdIf::registerAsService(const std::string& /*serviceName*/)
{
    sandbox::logdogDaemonVpdIf = this;
    return 0;
}

}  // namespace V1_0
}  // namespace logdogd
}  // namespace ahu
}  // namespace mitsubishielectric
