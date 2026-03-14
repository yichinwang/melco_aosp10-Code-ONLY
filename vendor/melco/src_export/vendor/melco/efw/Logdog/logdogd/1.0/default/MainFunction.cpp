/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include <libMelcoCommon.h>
#include <libCpuCom.h>
#include <libVehicleConfig.h>
#include <LibVehiclePwrLog.h>

#include "logdogd.h"
#include "MainFunction.h"
#include "LogBackupManager.h"
#include "LogcatManager.h"
#include "logdogdDefine.h"
#include "cutils/properties.h"
#include "externalif/RequestCheckerThread.h"
#include "externalif/exlogger/ExLoggerTransmissionManager.h"

#include <signal.h>
#include <algorithm>
#include <sys/prctl.h>
#include "logdogdriver.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

using namespace com::mitsubishielectric::ahu::dauthlib;

void signalHandler(int, siginfo_t *, void *);
void signalFunction(int id);

std::mutex MainFunction::que_mtx;
MainFunction* MainFunction::m_instance = nullptr;


MainFunction* MainFunction::getInstance()
{
    if(m_instance == nullptr)
    {
        m_instance = new MainFunction();
    }

    return m_instance;
}

/**
 * Constructor
 */
MainFunction::MainFunction()
 : m_mainFunctionStatus(LDD_LOGDOGD_STATUS_NON_OPERATION),
   mp_cyclicLogWrtT_(nullptr),
   mp_LogdogSerialLogWrtT_(nullptr),
   mp_LogdogInternalLogWrtT_(nullptr),
   mp_EventLogWrtT_(nullptr),
   mp_RequestCheckerT_(nullptr),
   mp_VcpuComClientT_(nullptr),
   m_isKernelPanic(false),
   m_snapshotLogBackupDone(false)
{
    m_accOnTimespec.tv_sec  = 0;
    m_accOnTimespec.tv_nsec = 0;
}

/**
 * Destructor
 */
MainFunction::~MainFunction()
{
    terminateLogs();
}

/**
 * Initializing the main function.
 * @return 0: success, -1: failure
 */
int MainFunction::initialize()
{
    LDD_INFO_LOG("[MainFunction::%s] start.", __FUNCTION__);

    setMainFunctionStatus(LDD_LOGDOGD_STATUS_APP_INITIALIZING);

    
    struct timespec ts;
    clock_gettime(CLOCK_REALTIME, &ts);
    m_accOnTimespec = ts;

    static bool initialized = false;
    if (!initialized)
    {
        int result = ConfigFileManager::getInstance().readLogdogConfig();
        if (result != 0)
        {
            LDD_FATAL_LOG("[%s] LogdogConfig failed to read.", __FUNCTION__);
            return -1;
        }

        result = ConfigFileManager::getInstance().readCyclicLogDefTable();
        if (result != 0)
        {
            LDD_FATAL_LOG("[%s] CyclicLogDefTable failed to read.", __FUNCTION__);
            return -1;
        }

        result = ConfigFileManager::getInstance().readSerialLogDefTable();
        if (result != 0)
        {
            LDD_FATAL_LOG("[%s] SerialLogDefTable failed to read.", __FUNCTION__);
            return -1;
        }

        sigActionInitialize();

        result = ConfigFileManager::getInstance().setDeviceConfig();
        if (result != 0)
        {
            LDD_FATAL_LOG("[%s] DeviceConfig failed to setting.", __FUNCTION__);
            return -1;
        }
        initializeLogs();
        
        LogcatManager::getInstance().setRingBufferSize();

        m_isKernelPanic = checkKernelPanic();

        
        LogBackupManager::getInstance()->initialize(m_isKernelPanic);

        debugAuthInitialize();



        initializeDone();

        
        if (threadInitialize())
        {
            
            mp_cyclicLogWrtT_->makeLogTimeDat();

        }

        setMainFunctionStatus(LDD_LOGDOGD_STATUS_NORMAL_OPERATION);
        initialized = true;
    }

    LDD_INFO_LOG("[MainFunction::%s] end.", __FUNCTION__);

    return 0;
}

void MainFunction::initializeLogs()
{
    com::mitsubishielectric::ahu::common::InitializeCommonLogMessages();
    com::mitsubishielectric::ahu::cpucom::InitializeLibCpuComLogMessages();
    com::mitsubishielectric::ahu::vehicleconfig::InitializeLibVehicleConfigLogMessages();
    com::mitsubishielectric::ahu::vehiclepwrmgr::lib::InitializeLibVehiclePwrLogMessages();
}

void MainFunction::terminateLogs()
{
    com::mitsubishielectric::ahu::vehiclepwrmgr::lib::TerminateLibVehiclePwrLogMessages();
    com::mitsubishielectric::ahu::vehicleconfig::TerminateLibVehicleConfigLogMessages();
    com::mitsubishielectric::ahu::cpucom::TerminateLibCpuComLogMessages();
    com::mitsubishielectric::ahu::common::TerminateCommonLogMessages();
}

void MainFunction::initializeDone()
{
    
    char sValue[] = "running";
    property_set("vendor.logdog", sValue);

    
    char value[PROPERTY_VALUE_MAX];
    property_get("vendor.logdog", value, "");
    LDD_INFO_LOG("[MainFunction::%s] set vendor.logdog[%s]", __FUNCTION__, value);
}

bool MainFunction::debugAuthInitialize()
{
    LDD_INFO_LOG("[MainFunction::%s] start", __FUNCTION__);
    IDebugAuthClient *da_clientPtr = DebugAuthSocketBuilder::createDebugAuthClient(
            std::bind(&DebugAuthNotifier::notify, DebugAuthNotifier::getInstance(),
            std::placeholders::_1, std::placeholders::_2));
    if (da_clientPtr == nullptr)
    {
        LDD_WARN_LOG("[MainFunction::%s] da_clientPtr is null", __FUNCTION__);
        return false;
    }
    LDD_INFO_LOG("[MainFunction::%s] da_clientPtr is not null", __FUNCTION__);
    m_daClient.reset(std::move(da_clientPtr));
    try {
        m_daClient->start();
    } catch (std::bad_alloc&) {
        LDD_WARN_LOG("[MainFunction::%s] da_clientPtr bad_alloc", __FUNCTION__);
    }

    return true;
}

/**
 * Running the main function.
 * @return void
 */
void MainFunction::exec()
{
    
    
    static unsigned int count = 0;
    count++;

    
    if (isNextStatQueue())
    {
        std::lock_guard<std::mutex> lock(que_mtx);
        LDD_INFO_LOG("[MainFunction::%s] Stat queuing data size[%d].", __FUNCTION__, static_cast<int>(m_nextStatQue.size()));

        LDD_LOGDOGD_STATUS nextStat = m_nextStatQue.front();
        setMainFunctionStatus(nextStat);
        m_nextStatQue.pop_front();
    }

    LDD_DEBUG_LOG("[%s] start state[%d] count[%u].", __FUNCTION__, m_mainFunctionStatus, count);

    switch (m_mainFunctionStatus)
    {
        case LDD_LOGDOGD_STATUS_NON_OPERATION:
        case LDD_LOGDOGD_STATUS_APP_INITIALIZING:
            LDD_DEBUG_LOG("[%s] NOP.", __FUNCTION__);
            break;
        case LDD_LOGDOGD_STATUS_NORMAL_OPERATION:
            normalOperation(count);
            break;
        case LDD_LOGDOGD_STATUS_APP_STOPPING:
            appStop(count);
            break;
        case LDD_LOGDOGD_STATUS_SUSPEND:
            suspended(count);
            break;
        case LDD_LOGDOGD_STATUS_APP_RESTARTING:
            appRestart(count);
            break;
        case LDD_LOGDOGD_STATUS_ABORT:
        default:
            
            break;
    }

    
    if (count == 100000) count = 0;
}

bool MainFunction::isNextStatQueue()
{
    return (m_nextStatQue.empty()) ? false : true;
}

void MainFunction::notifyMainFunctionAppStop()
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    std::lock_guard<std::mutex> lock(que_mtx);

    m_nextStatQue.push_back(LDD_LOGDOGD_STATUS_APP_STOPPING);
    LDD_DEBUG_LOG("[MainFunction::%s] LogBackupManager suspend flag:%d.", __FUNCTION__, LogBackupManager::getInstance()->isSuspended());
}

void MainFunction::notifyMainFunctionRestart()
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    std::lock_guard<std::mutex> lock(que_mtx);

    m_nextStatQue.push_back(LDD_LOGDOGD_STATUS_APP_RESTARTING);
    LDD_DEBUG_LOG("[MainFunction::%s] LogBackupManager suspend flag:%d.", __FUNCTION__, LogBackupManager::getInstance()->isSuspended());
}

void MainFunction::timeUpdate()
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    
    struct timespec ts;
    clock_gettime(CLOCK_REALTIME, &ts);

    if (mp_cyclicLogWrtT_)
    {
        mp_cyclicLogWrtT_->makeLogTimeDat();
    }

    KmsgLogWriteThread::getInstance()->setTimeUpdateLogStr(ts);

}

void MainFunction::backupEventLog()
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    if(mp_EventLogWrtT_)
    {
        mp_EventLogWrtT_->backupEventLog();
    }
}

void MainFunction::execExternalLoggerConnectStartup()
{
    if (isProductEnabled()) {
        return;
    }

    LDD_INFO_LOG("[%s] Logdog ExLogger daemon enabled!!", __FUNCTION__);

    char sValue[] = "start";
    property_set("vendor.logdogexloggerd", sValue);

    
    char value[PROPERTY_VALUE_MAX];
    property_get("vendor.logdogexloggerd", value, "");
    LDD_INFO_LOG("[%s] set vendor.logdogexloggerd[%s]", __FUNCTION__, value);

    
    ExLoggerTransmissionManager::getInstance()->starting();
}

void MainFunction::setSnapshotLogBackupDone()
{
    LDD_DEBUG_LOG("[MainFunction::%s(%d)] start.", __FUNCTION__, __LINE__);
    m_snapshotLogBackupDone = true;
    LDD_DEBUG_LOG("[MainFunction::%s(%d)] end.", __FUNCTION__, __LINE__);
}

void MainFunction::setPropertyPstoreClearRequest()
{
    LDD_DEBUG_LOG("[MainFunction::%s(%d)] start.", __FUNCTION__, __LINE__);
    const char sValue[] = "1";
    property_set("vendor.pstore.clear.request", sValue);

    
    char value[PROPERTY_VALUE_MAX];
    property_get("vendor.pstore.clear.request", value, "");
    LDD_INFO_LOG("[MainFunction::%s] set vendor.pstore.clear.request[%s]", __FUNCTION__, value);
    LDD_DEBUG_LOG("[MainFunction::%s(%d)] end.", __FUNCTION__, __LINE__);
}

bool MainFunction::threadInitialize()
{
    LDD_DEBUG_LOG("[MainFunction::%s(%d)] start.", __FUNCTION__, __LINE__);

    bool ret;

    
    mp_LogdogInternalLogWrtT_ = new LogdogInternalLogWriteThread();
    mp_LogdogInternalLogWrtT_->initialize();
    mp_LogdogInternalLogWrtT_->threadStart();

    
    mp_EventLogWrtT_ = new EventLogWriteThread();
    mp_EventLogWrtT_->initialize();
    mp_EventLogWrtT_->threadStart();

    
    LogdogSerialManagerThread::getInstance().initialize();
    LogdogSerialManagerThread::getInstance().threadStart();

    
    mp_VcpuComClientT_ = new VcpuComClientThread();
    mp_VcpuComClientT_->threadStart();

    
    KmsgLogWriteThread::getInstance()->setAccOnLogStr(m_accOnTimespec);
    KmsgLogWriteThread::getInstance()->initialize();
    KmsgLogWriteThread::getInstance()->threadStart();

    
    KmsgLogWriteThread::getInstance()->setTimeUpdateLogStr(m_accOnTimespec);

    if (m_isKernelPanic)
    {
        
        LogBackupManager::getInstance()->addSetSnapshotLogBackupDoneCallback(std::bind(&MainFunction::setSnapshotLogBackupDone, this)); 
        
        LogBackupManager::getInstance()->addSetPropertyPstoreClearRequestCallback(std::bind(&MainFunction::setPropertyPstoreClearRequest, this)); 

        usleep(100 * 1000); 

        int result = LogBackupManager::getInstance()->requestLogBackup(
            LDD_OUTPUT_KIND_UFS,
            LDD_EXT_KIND_SNAPSHOT,
            LDD_TRIGGER_TYPE_RESET_KPANIC,
            LDD_PRIORITY_INTERNAL_SPECIAL_MID,
            LDD_TAG_STRING_RESET_KPANIC);
        LDD_INFO_LOG("[MainFunction::%s(%d)] requestLogBackup result:[%d]", __FUNCTION__, __LINE__, result);

        if (result != LDD_MSG_RESULT_SUCCESS)
        {
            
            m_snapshotLogBackupDone = true;
        }
        ret = false;
    }
    else
    {
        
        mp_cyclicLogWrtT_ = new CyclicLogWriteThread();
        mp_cyclicLogWrtT_->initialize();
        mp_cyclicLogWrtT_->threadStart();

        
        mp_LogdogSerialLogWrtT_ = new LogdogSerialLogWriteThread();
        mp_LogdogSerialLogWrtT_->initialize();
        mp_LogdogSerialLogWrtT_->threadStart();

        ret = true;
    }

    
    GetsslogManagerThread::getInstance().initialize();
    GetsslogManagerThread::getInstance().threadStart();

    GetScreenCaptureThread::getInstance().initialize();
    GetScreenCaptureThread::getInstance().threadStart();

    
    mp_RequestCheckerT_ = new RequestCheckerThread();
    mp_RequestCheckerT_->threadStart();

    LDD_DEBUG_LOG("[MainFunction::%s(%d)] end.", __FUNCTION__, __LINE__);

    return ret;
}

void MainFunction::sigActionInitialize()
{
    LDD_DEBUG_LOG("[MainFunction::%s(%d)] start.", __FUNCTION__, __LINE__);

    
    struct sigaction sig;
    sigset_t sigset; 

    
    int retSig = sigemptyset(&sigset);
    if (retSig < 0)
    {
        LDD_ERROR_LOG("[MainFunction::%s(%d)] error initialize signal!", __FUNCTION__, __LINE__);
    }
    else
    {
        sig.sa_mask = sigset; 
        sig.sa_sigaction = signalHandler; 
        sig.sa_flags = SA_SIGINFO;
        sigaction(MLD_SIG_BACKUP, &sig, NULL);

        LDD_INFO_LOG("[MainFunction::%s(%d)] initialize signal!", __FUNCTION__, __LINE__);
    }

    LDD_DEBUG_LOG("[MainFunction::%s(%d)] end.", __FUNCTION__, __LINE__);
}

void MainFunction::setMainFunctionStatus(LDD_LOGDOGD_STATUS stat)
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    LDD_LOGDOGD_STATUS prevStat;
    prevStat = m_mainFunctionStatus;

    switch (stat)
    {
        case LDD_LOGDOGD_STATUS_NON_OPERATION:
            
            break;
        case LDD_LOGDOGD_STATUS_APP_INITIALIZING:
            switch (m_mainFunctionStatus)
            {
                case LDD_LOGDOGD_STATUS_NON_OPERATION:
                    m_mainFunctionStatus = LDD_LOGDOGD_STATUS_APP_INITIALIZING;
                    break;
                default:
                    
                    break;
            }
            break;

        case LDD_LOGDOGD_STATUS_NORMAL_OPERATION:
            switch (m_mainFunctionStatus)
            {
                case LDD_LOGDOGD_STATUS_APP_INITIALIZING:
                case LDD_LOGDOGD_STATUS_APP_RESTARTING:
                    m_mainFunctionStatus = LDD_LOGDOGD_STATUS_NORMAL_OPERATION;
                    break;
                default:
                    
                    break;
            }
            break;

        case LDD_LOGDOGD_STATUS_APP_RESTARTING:
            switch (m_mainFunctionStatus)
            {
                case LDD_LOGDOGD_STATUS_APP_STOPPING:
                case LDD_LOGDOGD_STATUS_SUSPEND:
                    m_mainFunctionStatus = LDD_LOGDOGD_STATUS_APP_RESTARTING;
                    break;
                default:
                    
                    break;
            }
            break;

        case LDD_LOGDOGD_STATUS_APP_STOPPING:
            switch (m_mainFunctionStatus)
            {
                case LDD_LOGDOGD_STATUS_APP_INITIALIZING:
                case LDD_LOGDOGD_STATUS_NORMAL_OPERATION:
                case LDD_LOGDOGD_STATUS_APP_RESTARTING:
                    m_mainFunctionStatus = LDD_LOGDOGD_STATUS_APP_STOPPING;
                    
                    break;
                default:
                    
                    break;
            }
            break;

        case LDD_LOGDOGD_STATUS_SUSPEND:
            switch (m_mainFunctionStatus)
            {
                case LDD_LOGDOGD_STATUS_APP_STOPPING:
                    m_mainFunctionStatus = LDD_LOGDOGD_STATUS_SUSPEND;
                    
                    break;
                default:
                    
                    break;
            }
            break;

        case LDD_LOGDOGD_STATUS_ABORT:
        default:
            
            break;
    }

    LDD_INFO_LOG("[MainFunction::%s] setStat[%d] prevStat[%d] -> nextStat[%d]", __FUNCTION__, stat, prevStat, m_mainFunctionStatus);
}

void MainFunction::normalOperation(unsigned int count)
{
    static bool requestRebootMcpuDone = false;

    LDD_DEBUG_LOG("[MainFunction::%s] requestRebootMcpuDone=%s,m_isKernelPanic=%s,m_snapshotLogBackupDone=%s", __FUNCTION__, requestRebootMcpuDone?"true":"false", m_isKernelPanic?"true":"false", m_snapshotLogBackupDone?"true":"false");

    
    if ((requestRebootMcpuDone == false) && m_isKernelPanic && m_snapshotLogBackupDone)
    {
        char cValue[PROPERTY_VALUE_MAX];
        property_get("vendor.pstore.clear.request", cValue, "");
        std::string value(cValue);
        LDD_INFO_LOG("[MainFunction::%s] get vendor.pstore.clear.request[%s]", __FUNCTION__, value.c_str());
        if (value == "2" || value == "3")
        {
            requestRebootMcpuDone = requestRebootMcpu(); 
        }
    }
}

void MainFunction::suspended(unsigned int count)
{
    LDD_DEBUG_LOG("[MainFunction::%s] start.", __FUNCTION__);
    LDD_DEBUG_LOG("[MainFunction::%s] end.", __FUNCTION__);
}

void MainFunction::appStop(unsigned int count)
{
    LDD_INFO_LOG("[MainFunction::%s] start.", __FUNCTION__);
    LDD_INFO_LOG("[MainFunction::%s] LogBackupManager suspend flag:%d.", __FUNCTION__, LogBackupManager::getInstance()->isSuspended());

    
    LogBackupManager::getInstance()->notifyBackupFunctionSuspend();

    
    if(mp_EventLogWrtT_)
    {
        mp_EventLogWrtT_->backupEventLog();
    }

    LDD_INFO_LOG("[%s(%d)] Logdog Sync Start !", __FUNCTION__, __LINE__);
    sync();
    LDD_INFO_LOG("[%s(%d)] Logdog Sync End !", __FUNCTION__, __LINE__);

    setMainFunctionStatus(LDD_LOGDOGD_STATUS_SUSPEND);

    LDD_INFO_LOG("[MainFunction::%s] end.", __FUNCTION__);
}

void MainFunction::appRestart(unsigned int count)
{
    LDD_INFO_LOG("[MainFunction::%s] start.", __FUNCTION__);
    LDD_INFO_LOG("[MainFunction::%s] LogBackupManager suspend flag:%d.", __FUNCTION__, LogBackupManager::getInstance()->isSuspended());

    LogBackupManager::getInstance()->notifyBackupFunctionResume();

    
    if (mp_EventLogWrtT_)
    {
        mp_EventLogWrtT_->initialState();
    }

    setMainFunctionStatus(LDD_LOGDOGD_STATUS_NORMAL_OPERATION);

    
    timeUpdate();

    LDD_INFO_LOG("[MainFunction::%s] end.", __FUNCTION__);
}



bool MainFunction::checkKernelPanic()
{
    LDD_DEBUG_LOG("[MainFunction::%s(%d)] start", __FUNCTION__, __LINE__);

    bool result = false;


#ifndef LDD_PCSIM_ON
    
    struct stat s;
    int ret = stat(LDD_PSTORE_PATH.c_str(), &s);
    if (ret == 0) 
    {
        std::vector<std::string> fileList;
        CommandUtil::getFileList(LDD_PSTORE_PATH, fileList);
        result = (fileList.size() != 0); 
    }

    LDD_INFO_LOG("[MainFunction::%s(%d)] pstore file %s", __FUNCTION__, __LINE__, result ? "is found!" : "is not found.");
#endif

    LDD_DEBUG_LOG("[MainFunction::%s(%d)] end", __FUNCTION__, __LINE__);

    return result;
}


bool MainFunction::requestRebootMcpu()
{
    LDD_DEBUG_LOG("[MainFunction::%s(%d)] start.", __FUNCTION__, __LINE__);

    LDD_INFO_LOG("[MainFunction::%s(%d)] Request M-CPU reboot.", __FUNCTION__, __LINE__);
    bool isRequestOk = false;

    if (mp_VcpuComClientT_)
    {
        isRequestOk = mp_VcpuComClientT_->sendMCPURebootRequest();
        if (isRequestOk)
        {
            LDD_INFO_LOG("[MainFunction::%s(%d)] Success M-CPU reboot request.", __FUNCTION__, __LINE__);
        }
        else
        {
            LDD_INFO_LOG("[MainFunction::%s(%d)] Failed M-CPU reboot request.", __FUNCTION__, __LINE__);
        }
    }
    else
    {
        LDD_INFO_LOG("[MainFunction::%s(%d)] mp_VcpuComClientT_ is nullptr .", __FUNCTION__, __LINE__);
    }

    LDD_DEBUG_LOG("[MainFunction::%s(%d)] end.", __FUNCTION__, __LINE__);
    return isRequestOk;
}


void signalHandler(int n, siginfo_t *info, void *unused) {
    LDD_DEBUG_LOG("[%s(%d)] start. MLD_SIG_BACKUP received value[%d]", __FUNCTION__, __LINE__, info->si_int);

    if (ConfigFileManager::getInstance().getLogdogConfig()->getBackupTriggerEnabled(LDD_BACKUP_TYPE_FROM_CYCLIC_LOG))
    {
        if (MainFunction::getInstance()->isKernelPanic() == false)
        {
            std::thread threadSignal = std::thread([&info]() {
                    prctl(PR_SET_NAME, "sigfunc", nullptr, nullptr, nullptr);
                    signalFunction(info->si_int);
                });
            threadSignal.detach();
        }
        else
        {
            LDD_WARN_LOG("[%s] is kernel panic.", __FUNCTION__);
        }
    }
    else
    {
        LDD_WARN_LOG("[%s] SnapshotLog trigger not enabled(cyclic log)", __FUNCTION__);
    }

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

void signalFunction(int id)
{
    LDD_INFO_LOG("[MainFunction::%s(%d)] MLD_SIG_BACKUP start", __FUNCTION__, __LINE__);

    
    usleep(100 * 1000);

    std::string modulename = ConfigFileManager::getInstance().getCyclicLogDefTable()->getName(id);
    if (modulename.empty())
    {
        modulename = std::to_string(id);
    }
    else
    {
        std::transform(modulename.begin(), modulename.end(), modulename.begin(), ::toupper);
    }

    std::string output_str = std::string(LDD_TAG_STRING_CYCLICLOG + "_" + modulename);
    
    LogBackupManager::getInstance()->requestLogBackup(LDD_OUTPUT_KIND_STANDARD, LDD_EXT_KIND_SNAPSHOT, LDD_TRIGGER_TYPE_CYCLICLOG, LDD_PRIORITY_INTERNAL_HIGH, output_str);

    LDD_INFO_LOG("[%s(%d)] MLD_SIG_BACKUP end", __FUNCTION__, __LINE__);
}

} 
} 
} 
