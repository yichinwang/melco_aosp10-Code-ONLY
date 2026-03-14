/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>
#include <logdogdDefine.h>
#include <mitsubishielectric/ahu/logdogd/1.0/ILogdogDaemonCallback.h>
#include <mitsubishielectric/ahu/logdogd/1.0/ILogdogDaemonIf.h>
#include <mitsubishielectric/ahu/logdogd/1.0/ILogdogDaemonWrapper.h>
#include <LogdogDaemonCallback.h>
#include <stdio.h>

namespace sandbox {

extern ::android::sp<mitsubishielectric::ahu::logdogd::V1_0::ILogdogDaemonWrapper>
    logdogDaemonWrapper;

}

TEST(logdogd, HAC_10616_Logdog_should_notify_PeriodicLogging_Timeout)
{
    // 1 binder
    for (int c = 0; c < 10; ++c) {
        if (sandbox::logdogDaemonWrapper != nullptr) {
            break;
        }
    }
    EXPECT_NE(::android::sp<mitsubishielectric::ahu::logdogd::V1_0::ILogdogDaemonWrapper>(),
              sandbox::logdogDaemonWrapper);

    // 2 connect
    ::android::sp<mitsubishielectric::ahu::logdogd::V1_0::ILogdogDaemonIf> logdogDaemonIf;
    LogdogDaemonCallback cb(logdogDaemonIf);

    mitsubishielectric::ahu::logdogd::V1_0::ILogdogDaemonWrapper::createLogdogDaemonInterface_cb
        ccb = [&logdogDaemonIf](
                  int32_t result,
                  const ::android::sp<mitsubishielectric::ahu::logdogd::V1_0::ILogdogDaemonIf>&
                      daemonif) -> void {
        if (result == 0) {
            logdogDaemonIf = daemonif;
        }
    };
    sandbox::logdogDaemonWrapper->createLogdogDaemonInterface(&cb, ccb);
    EXPECT_NE(::android::sp<mitsubishielectric::ahu::logdogd::V1_0::ILogdogDaemonIf>(),
              logdogDaemonIf);

    // call init
    logdogDaemonIf->startInterface(false);

    // call backup
    logdogDaemonIf->requestBackup(LDD_TRIGGER_TYPE_DIAG, LDD_OUTPUT_KIND_USB_MEMORY, 2, false,
                                  ::android::hardware::hidl_string("TEST"));

    sleep(30);
    ASSERT_EQ(0, cb.count_notifyLogStartResultSucc);
    ASSERT_EQ(0, cb.count_notifyLogEndResultSucc);
    ASSERT_EQ(0, cb.count_notifyLogEndResultMoveSucc);  // move to USB

    cb.notifyPeriodicLoggingTimeout(0);
    ASSERT_EQ(0, cb.periodicLoggingTimeout);

    cb.notifyPeriodicLoggingTimeout(5);
    ASSERT_EQ(5, cb.periodicLoggingTimeout);
}
