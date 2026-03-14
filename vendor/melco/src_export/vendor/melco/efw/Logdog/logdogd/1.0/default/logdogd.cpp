/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "logdogd"
#include <mitsubishielectric/ahu/logdogd/1.0/ILogdogDaemonWrapper.h>
#include <mitsubishielectric/ahu/logdogd/1.0/ILogdogDaemonVpdIf.h>
#include <hidl/LegacySupport.h>
#include <pthread.h>
#include <signal.h>
#include <sysexits.h>
#include <unistd.h>
#include <time.h>
#include <sys/prctl.h>

#include "logdogd.h"
#include "LogdogDaemonWrapper.h"
#include "LogdogDaemonVpdIf.h"
#include "MainFunction.h"
#include "externalif/NativeCallbackLogdog.h"
#include "ResourceLogger.h"
#include "LogcatManager.h"

#ifndef LDD_PCSIM_ON
#include "ClientCreator.h" 
#endif


#ifdef LDD_PCSIM_SUSPEND_RESUME_DEBUG_ON
#include "LogBackupManager.h"
using mitsubishielectric::ahu::logdogdaemon::LogBackupManager;
#endif

using mitsubishielectric::ahu::logdogd::V1_0::ILogdogDaemonWrapper;
using mitsubishielectric::ahu::logdogd::V1_0::implementation::LogdogDaemonWrapper;
using mitsubishielectric::ahu::logdogd::V1_0::ILogdogDaemonVpdIf;
using mitsubishielectric::ahu::logdogd::V1_0::implementation::LogdogDaemonVpdIf;
using mitsubishielectric::ahu::logdogdaemon::LDD_LOGDOGD_STATUS;
using mitsubishielectric::ahu::logdogdaemon::MainFunction;
using mitsubishielectric::ahu::logdogdaemon::NativeCallbackLogdog;
using mitsubishielectric::ahu::logdogdaemon::ResourceLogger;

using android::hardware::configureRpcThreadpool;
using android::hardware::joinRpcThreadpool;
using android::sp;

#ifndef LDD_PCSIM_ON
using com::mitsubishielectric::ahu::vehiclepwrmgr::lib::ClientCreator;
using com::mitsubishielectric::ahu::vehiclepwrmgr::lib::INativeClient;
using com::mitsubishielectric::ahu::vehiclepwrmgr::lib::INativeCallback;
#else
using mitsubishielectric::ahu::logdogdaemon::ClientCreator;
using mitsubishielectric::ahu::logdogdaemon::INativeClient;
using mitsubishielectric::ahu::logdogdaemon::INativeCallback;
#endif


#ifdef LDD_PCSIM_SUSPEND_RESUME_DEBUG_ON


void testSuspendResumeRun()
{
    MainFunction* mainFunc = MainFunction::getInstance();
    LDD_INFO_LOG("logdogd suspend/resume test run start");

    while (1)
    {
        
        LDD_INFO_LOG("logdogd suspend/resume test wait 100 sec... next isLogSavingState");
        sleep(100); 

        while (1)
        {
            
            bool bRet = LogBackupManager::getInstance()->isLogSavingState();
            LDD_INFO_LOG("logdogd suspend/resume exec LogBackupManager::isLogSavingState() return [%d]", bRet);
            if (bRet == false)
            {
                
                LDD_INFO_LOG("logdogd suspend/resume exec Mainfunction::notifyMainFunctionAppStop()");
                mainFunc->notifyMainFunctionAppStop();
                break;
            }

            sleep(5); 
        }

        
        LDD_INFO_LOG("logdogd suspend/resume test wait 50 sec... next restart");
        sleep(50); 

        
        LDD_INFO_LOG("logdogd suspend/resume exec Mainfunction::notifyMainFunctionRestart()");
        mainFunc->notifyMainFunctionRestart();
    }
}
#endif

void run()
{
    LDD_INFO_LOG("logdogd run start");

    bool isSetLogSize = false;
    struct timespec startTime;
    clock_gettime(CLOCK_MONOTONIC, &startTime);

    INativeCallback* nativeCallback = new NativeCallbackLogdog();
    INativeClient* nativeClient = nullptr;

#ifdef LDD_PCSIM_SUSPEND_RESUME_DEBUG_ON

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
            
            LDD_ERROR_LOG("failed to MainFunc initialize.");
            delete nativeCallback;
            return;
        }
        nativeClient = ClientCreator::CreateLogdogClient();

        LDD_INFO_LOG("logdogd main loop start");

        int count = 0;
        LDD_LOGDOGD_STATUS prevStat = LDD_LOGDOGD_STATUS::LDD_LOGDOGD_STATUS_NON_OPERATION;

        
        while(1)
        {
            LDD_DEBUG_LOG("logdogd main loop count[%d].", count);

            mainFunc->exec();
            LDD_LOGDOGD_STATUS nowStat = mainFunc->getMainFunctionStatus();
            if (prevStat != nowStat)
            {
                if (nowStat == LDD_LOGDOGD_STATUS::LDD_LOGDOGD_STATUS_NORMAL_OPERATION)
                {
                    static bool isExecSubscribe = false;
                    
                    if (!isExecSubscribe)
                    {
                        if (nativeClient)
                        {
                            LDD_INFO_LOG("logdogd main exec native client subscribed !");
                            nativeClient->subscribe(nativeCallback);
                            isExecSubscribe = true;
                        }
                    }
                }
                else if (nowStat == LDD_LOGDOGD_STATUS::LDD_LOGDOGD_STATUS_SUSPEND)
                {
                    
                    if (nativeClient)
                    {
                        LDD_INFO_LOG("logdogd main exec native client stopProcessingComplete !");
                        nativeClient->stopProcessingComplete();
                    }
                }
                else if (nowStat == LDD_LOGDOGD_STATUS::LDD_LOGDOGD_STATUS_ABORT)
                {
                    
                    LDD_INFO_LOG("logdogd main loop escaped !");
                    break;
                }
            }

            prevStat = nowStat;

            // Invoke logcat command with delay.
            if (!isSetLogSize) {
                struct timespec currentTime;
                clock_gettime(CLOCK_MONOTONIC, &currentTime);
                if (currentTime.tv_sec > (unsigned long)startTime.tv_sec + 5) {
                    isSetLogSize = true;
                    mitsubishielectric::ahu::logdogdaemon::LogcatManager::getInstance().setRingBufferSize();
                    LDD_INFO_LOG("setRingBufferSize.");
                }
            }

            if (!mainFunc->isNextStatQueue())
            {
                
                
                sleep(1); 
                count++;
            }
        }

        delete mainFunc;
    }
    else
    {
        
        LDD_ERROR_LOG("failed to MainFunc instance create.");
    }

    delete nativeCallback;
    if (nativeClient) {
        delete nativeClient;
        nativeClient = nullptr;
    }
}

void startDaemon(void)
{
    LDD_INFO_LOG("logdogd startDaemon");
    prctl(PR_SET_NAME, "main", nullptr, nullptr, nullptr);
    run();
}

void startDaemonVpdIf(void)
{
    LDD_INFO_LOG("logdogd startDaemonVpdIf");
    prctl(PR_SET_NAME, "daemonvpdif", nullptr, nullptr, nullptr);
    android::sp<ILogdogDaemonVpdIf> srv = LogdogDaemonVpdIf::getInstance();
    configureRpcThreadpool(1, true /*callerWillJoin*/);
    if (srv != nullptr) {
        int res = srv->registerAsService();
        if(res != 0) {
            LDD_ERROR_LOG("Can't register instance of LogdogDaemonVpdIf, nullptr");
        }
    } else {
        LDD_ERROR_LOG("Can't create instance of LogdogDaemonVpdIf, nullptr");
    }

    joinRpcThreadpool();
}

void startResourceLogger(void)
{
    LDD_INFO_LOG("logdogd startResourceLogger");
    prctl(PR_SET_NAME, "resourcelogger", nullptr, nullptr, nullptr);
    ResourceLogger* resourcelogger = ResourceLogger::getInstance();
    if (resourcelogger != nullptr) {
        resourcelogger->exec();
        LDD_INFO_LOG("finish ResourceLogger");

    }
    else {
        LDD_ERROR_LOG("Can't create instance of LogdogResourceLogger, nullptr");
    }
}

#if defined(SANDBOX_APP) || defined(UNIT_TEST)
int app_main() {
#else
int main() {
#endif
    int handle1, handle2, handle3;
    pthread_t id;
    int res;

    LDD_INFO_LOG("[%s] start.", __FUNCTION__);
    LDD_INFO_LOG("getuid=%d, getgid=%d, getpid=%d", getuid(), getgid(), getpid());

    handle1 = pthread_create(&id, NULL, (void *(*)(void*))startDaemon, NULL);
    handle2 = pthread_create(&id, NULL, (void *(*)(void*))startDaemonVpdIf, NULL);
    handle3 = pthread_create(&id, NULL, (void *(*)(void*))startResourceLogger, NULL);

    prctl(PR_SET_NAME, "wrapper", nullptr, nullptr, nullptr);
    android::sp<ILogdogDaemonWrapper> srv = LogdogDaemonWrapper::getInstance();
    configureRpcThreadpool(1, true /*callerWillJoin*/);
    if (srv != nullptr) {
        res = srv->registerAsService();
        if(res != 0) {
            LDD_ERROR_LOG("Can't register instance of logdogd, nullptr");
        }
    } else {
        LDD_ERROR_LOG("Can't create instance of logdogd, nullptr");
    }

    joinRpcThreadpool();
    return 0; 
}

/*
#define MAXFD 64

int demonize(int chdir_flg)
{

    int i = 0;
    int fd = 0;
    pid_t pid = 0;


    //------------------------------------------------------
    // Status:
    // Started, with parent process (shell) waiting for TTY input
    //------------------------------------------------------


    //------------------------------------------------------
    // Fork child process to exit from parent process
    //------------------------------------------------------
    if((pid = fork()) == -1){

        return -1;

    // If child process forked, exit from parent process
    }else if(pid != 0){

        // for not calling user defined cleanup function: call _exit(0)
        _exit(0);
    }


    //------------------------------------------------------
    // Status:
    // Only child procee holding TTY
    //------------------------------------------------------


    //------------------------------------------------------
    // Detach TTY to make this process session leader, process group leader
    //------------------------------------------------------
    setsid();


    //------------------------------------------------------
    // Ignore HUP signal.
    // Preventing from sending HUP signal to child process when parent died.
    //------------------------------------------------------
    signal(SIGHUP, SIG_IGN);


    //------------------------------------------------------
    // Status:
    // As session leader, TTY will be related if TTY is opened.
    //------------------------------------------------------


    //------------------------------------------------------
    // Detach parent process (session group leader).
    // Status:
    //   No parent, no tty, no session group leader
    //------------------------------------------------------
    if((pid = fork()) == 0){
        // exit from child process
        _exit(0);
    }



    //------------------------------------------------------
    // Preparing to act as daemon
    //------------------------------------------------------

    // Changing current directory
    if(chdir_flg == 0){

        // Moving to root directory
        chdir("/");
    }



    // Closing all file descriptors taken over from parent
    for(i = 0; i < MAXFD; i++){
        close(i);
    }

    // Opening stdin, stdout, stderr as dev/null.
    // Redirecting output to dev/null to keep them away from error on closing file descriptors.
    if((fd = open("/dev/null", O_RDWR, 0) != -1)){

        // copying file descriptors
        // redirecting 0, 1 and  2 of this process to dev/null pointed by file descriptor
        dup2(fd, 0);
        dup2(fd, 1);
        dup2(fd, 2);
        if(fd < 2){
            close(fd);
        }
    }

    return (0);

}
*/

/*
int main(int argc, char** argv)
{
    // TODO: tentative implementation --- waiting for information of ACC ON design from Vehicle Power daemon

    LDD_INFO_LOG("[%s] start().", __FUNCTION__);
    LDD_INFO_LOG("getuid=%d, getgid=%d, getpid=%d", getuid(), getgid(), getpid());

    // TODO: not daemonized as system/core/logd
    //   demonize(1);

    mitsubishielectric::ahu::logdogdaemon::MainFunction* mainFunc =
      new mitsubishielectric::ahu::logdogdaemon::MainFunction();

    if (mainFunc != nullptr)
    {
        mainFunc->run();
    }

    delete mainFunc;

    // Never reached.
    return 0;
}
*/
