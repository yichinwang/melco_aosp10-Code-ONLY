/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "tpapploggerd"

#include <pthread.h>
#include <sysexits.h>
#include <unistd.h>

#include "tpapplogger.h"
#include "common/CyclicLogWrite.h"
#include "externalif/NativeCallbackTPAppLogger.h"
#include "MainFunction.h"

#ifndef TLD_PCSIM_ON
#include "LibVehiclePwrLog.h"
#include "ClientCreator.h" // Vehicle power daemon include
#endif

// SUSPEND/RESUME test definition
// #define TLD_PCSIM_SUSPEND_RESUME_DEBUG_ON

using mitsubishielectric::ahu::tpapploggerd::TLD_STATUS;
using mitsubishielectric::ahu::tpapploggerd::MainFunction;
using mitsubishielectric::ahu::tpapploggerd::NativeCallbackTPAppLogger;
using mitsubishielectric::ahu::tpapploggerd::CyclicLogWrite;

#ifndef TLD_PCSIM_ON
using com::mitsubishielectric::ahu::vehiclepwrmgr::lib::ClientCreator;
using com::mitsubishielectric::ahu::vehiclepwrmgr::lib::INativeClient;
using com::mitsubishielectric::ahu::vehiclepwrmgr::lib::INativeCallback;
#else
using mitsubishielectric::ahu::tpapploggerd::ClientCreator;
using mitsubishielectric::ahu::tpapploggerd::INativeClient;
using mitsubishielectric::ahu::tpapploggerd::INativeCallback;
#endif

#ifdef TLD_PCSIM_SUSPEND_RESUME_DEBUG_ON
// VPD integration test implementation
void testSuspendResumeRun()
{
    MainFunction* mainFunc = MainFunction::getInstance();
    TLD_INFO_LOG("tpapploggerd suspend/resume test run start");

    while (1)
    {
        TLD_INFO_LOG("tpapploggerd suspend/resume test wait 100 sec... next stop");
        sleep(100); // 100sec sleep

        // Simulate APP_STOP notification from VPD
        TLD_INFO_LOG("tpapploggerd suspend/resume exec Mainfunction::notifyMainFunctionAppStop()");
        mainFunc->notifyMainFunctionAppStop();

        TLD_INFO_LOG("tpapploggerd suspend/resume test wait 50 sec... next restart");
        sleep(50); // 50sec sleep

        // Simulate APP_RESTART / RESUME notification from VPD
        TLD_INFO_LOG("tpapploggerd suspend/resume exec Mainfunction::notifyMainFunctionRestart()");
        mainFunc->notifyMainFunctionRestart();
    }
}
#endif

/**
 * Main loop function
 *
 * @return void
 */
void run()
{
    CyclicLogWrite::start();

    TLD_INFO_LOG("tpapploggerd run start");
    CyclicLogWrite::LogOutI(mitsubishielectric::ahu::tpapploggerd::LOGID_DAEMON_START);

    // Callback instance creation and registration to Vehicle power daemon
    std::unique_ptr<INativeCallback> nativeCallback(new (std::nothrow) NativeCallbackTPAppLogger());
    INativeClient* nativeClient = nullptr;

#ifdef TLD_PCSIM_SUSPEND_RESUME_DEBUG_ON
// VPD integration test implementation
    int handle;
    pthread_t id;
    handle = pthread_create(&id, NULL, (void *(*)(void*))testSuspendResumeRun, NULL);
#endif

    MainFunction* mainFunc = MainFunction::getInstance();
    if (mainFunc != nullptr)
    {
        int result = mainFunc->initialize();
        if (result != 0)
        {
            // Initialization failed
            TLD_ERROR_LOG("failed to MainFunc initialize.");
            CyclicLogWrite::LogOutE(mitsubishielectric::ahu::tpapploggerd::LOGID_DAEMON_INITIALIZE_ERROR);

            return;
        }

        nativeClient = ClientCreator::CreateNativeClient();
        TLD_INFO_LOG("tpapploggerd main loop start");
        CyclicLogWrite::LogOutI(mitsubishielectric::ahu::tpapploggerd::LOGID_DAEMON_START_MAIN_LOOP);

        TLD_STATUS prevStat = TLD_STATUS::TLD_STATUS_NON_OPERATION;

        // main loop
        while(1)
        {
            mainFunc->exec();
            TLD_STATUS nowStat = mainFunc->getMainFunctionStatus();
            if (prevStat != nowStat)
            {
                if (nowStat == TLD_STATUS::TLD_STATUS_NORMAL_OPERATION)
                {
                    static bool isExecSubscribe = false;
                    // Initialization completion
                    if (!isExecSubscribe)
                    {
                        if (nativeClient)
                        {
                            TLD_INFO_LOG("tpapploggerd main exec native client subscribed!");
                            CyclicLogWrite::LogOutI(mitsubishielectric::ahu::tpapploggerd::LOGID_MAIN_SUBSCRIBE_NATIVE_CLIENT);
                            nativeClient->subscribe(nativeCallback.get());
                            isExecSubscribe = true;
                        }
                    }
                }
                else if (nowStat == TLD_STATUS::TLD_STATUS_SUSPEND)
                {
                    // Suspend tpapploggerd (Restart possible)
                    if (nativeClient)
                    {
                        TLD_INFO_LOG("tpapploggerd main exec native client stopProcessingComplete!");
                        CyclicLogWrite::LogOutI(mitsubishielectric::ahu::tpapploggerd::LOGID_MAIN_STOP_PROCESSING_COMPLETE);
                        nativeClient->stopProcessingComplete();
                    }
                }
                else if (nowStat == TLD_STATUS::TLD_STATUS_ABORT)
                {
                    // End tpapploggerd (Restart not possible)
                    TLD_ERROR_LOG("tpapploggerd main loop escaped!");
                    CyclicLogWrite::LogOutE(mitsubishielectric::ahu::tpapploggerd::LOGID_MAIN_ABORT_PROCESS);
                    break;
                }
                else
                {
                    // NOP
                }
            }

            prevStat = nowStat;

            // Execute processing without Sleep when there is a status change notification
            if (!mainFunc->isNextStatQueue())
            {
                sleep(1); // 1sec sleep
            }
        }
    }
    else
    {
        // Instance creation failed
        TLD_ERROR_LOG("failed to MainFunc instance create.");
        CyclicLogWrite::LogOutE(mitsubishielectric::ahu::tpapploggerd::LOGID_DAEMON_START_ERROR);
    }

    delete nativeClient;
}

/**
 * Main function
 *
 * @return 0
 */
int main() {
#ifndef TLD_PCSIM_ON
    com::mitsubishielectric::ahu::vehiclepwrmgr::lib::InitializeLibVehiclePwrLogMessages();
#endif

    TLD_INFO_LOG("[%s] start.", __FUNCTION__);
    TLD_INFO_LOG("getuid=%d, getgid=%d, getpid=%d", getuid(), getgid(), getpid());

    run();

#ifndef TLD_PCSIM_ON
    com::mitsubishielectric::ahu::vehiclepwrmgr::lib::TerminateLibVehiclePwrLogMessages();
#endif
    return 0; // should never get here
}

