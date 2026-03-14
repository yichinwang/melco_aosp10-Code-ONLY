/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include <sys/inotify.h>
#include <sys/epoll.h>
#include <chrono>
#include <limits.h>
#include <memory>

#include "CheckInsertExtDevThread.h"
#include "common/CommandUtil.h"
#include "ConfigFileManager.h"
#include "externalif/RequestChecker.h"
#include "LogdogDaemonIf.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

using mitsubishielectric::ahu::logdogd::V1_0::implementation::RequestChecker;

CheckInsertExtDevThread::CheckInsertExtDevThread()
 : ThreadBase("checkinsertextd"),
   m_notifyBackupRequestCallback(nullptr)
{
    setSleepTime(100); 
    m_SpecialFileMap.clear();
}

void CheckInsertExtDevThread::initialize()
{
}

void CheckInsertExtDevThread::threadProc()
{
    if (m_notifyBackupRequestCallback)
    {
        checkInsertExtDev();
    }
    else
    {
        LDD_DEBUG_LOG("[%s(%d)] NotifyBackupRequest Callback pointer is null!!.", __FUNCTION__, __LINE__);
    }
}

void CheckInsertExtDevThread::checkInsertExtDev()
{
    static bool pathCheckOk = false;

    
    if (!pathCheckOk)
    {
        struct stat s;
#ifdef LDD_PCSIM_ON
        const std::string str = LDD_STORAGE_INIT_CHK_PATH;
#else
        const std::string str = LDD_STORAGE_PATH;
#endif
        int ret = stat(str.c_str(), &s);
        if (ret == 0)
        {
            LDD_INFO_LOG("[%s(%d)] Storage Directory found![%s].", __FUNCTION__, __LINE__, str.c_str());
            pathCheckOk = true;

#ifdef LDD_PCSIM_ON
            
            ret = stat(LDD_STORAGE_PATH.c_str(), &s);
            if (ret != 0)
            {
                LDD_INFO_LOG("[%s(%d)] Storage Directory not found[%s].", __FUNCTION__, __LINE__, LDD_STORAGE_PATH.c_str());
                CommandUtil::createDirectory(LDD_STORAGE_PATH);
                ret = stat(LDD_STORAGE_PATH.c_str(), &s);
                if (ret != 0)
                {
                    
                    LDD_INFO_LOG("[%s(%d)] Creat Failed Storage Directory[%s].", __FUNCTION__, __LINE__, LDD_STORAGE_PATH.c_str());
                    pathCheckOk = false;
                }
            }
#endif
        }
    }
    else
    {
        int iFd;
        int wFd;
        int epollFd;

        bool ret = initializeDetectionExtDev(iFd, wFd, epollFd);

        if (ret == true)
        {
            executeDetectionExtDev(iFd, wFd, epollFd);

            
            close(epollFd);
            inotify_rm_watch(iFd, wFd);
            close(iFd);
        }

        if (!isAbort())
        {
            
            
            LDD_FATAL_LOG("[%s(%d)]  Check Insert external device retry.", __FUNCTION__, __LINE__);
        }
    }
}

bool CheckInsertExtDevThread::initializeDetectionExtDev(int& iFd, int& wFd, int& epollFd)
{
    bool ret = false;

    
    iFd = inotify_init();
    if (iFd != -1)
    {
        LDD_INFO_LOG("[%s(%d)] Storage Directory inotify_init [%d].", __FUNCTION__, __LINE__, iFd);

        
        wFd = inotify_add_watch(iFd, LDD_STORAGE_PATH.c_str(), IN_CREATE | IN_DELETE);
        if (wFd != -1)
        {
            LDD_INFO_LOG("[%s(%d)] Storage Directory inotify_add watch[%d].", __FUNCTION__, __LINE__, wFd);

            
            epollFd = epoll_create(LDD_EXTDEV_DETECT_MAX_EVENT);
            if (epollFd != -1)
            {
                LDD_INFO_LOG("[%s(%d)] epoll_create [%d].", __FUNCTION__, __LINE__, epollFd);

                
                struct epoll_event ev;
                memset(&ev, 0, sizeof(ev));
                ev.events = EPOLLIN;
                ev.data.fd = iFd;

                if (epoll_ctl(epollFd, EPOLL_CTL_ADD, iFd, &ev) != -1)
                {
                    LDD_INFO_LOG("[%s(%d)] epoll_ctl add. (iFd=%d)", __FUNCTION__, __LINE__, iFd);
                    ret = true;
                }
                else
                {
                    close(epollFd);
                    inotify_rm_watch(iFd, wFd);
                    close(iFd);
                    LDD_FATAL_LOG("[%s(%d)] epoll_ctl error. (iFd=%d)", __FUNCTION__, __LINE__, iFd);
                }
            }
            else
            {
                inotify_rm_watch(iFd, wFd);
                close(iFd);
                LDD_FATAL_LOG("[%s(%d)] epoll_create error[%d(%s)].", __FUNCTION__, __LINE__, errno, strerror(errno));
            }

        }
        else
        {
            close(iFd);
            LDD_FATAL_LOG("[%s(%d)] Storage Directory inotify_add watch error[%d(%s)].", __FUNCTION__, __LINE__, errno, strerror(errno));
        }
    }
    else
    {
        LDD_FATAL_LOG("[%s(%d)] Storage Directory inotify_init error[%d(%s)].", __FUNCTION__, __LINE__, errno, strerror(errno));
    }

    return ret;
}

void CheckInsertExtDevThread::executeDetectionExtDev(int iFd, int wFd, int epollFd)
{
    int eventNum;
    struct epoll_event eEvents[LDD_EXTDEV_DETECT_MAX_EVENT];

    
    setSpecialFileInfo();

    /* Wait for events */
    while (1)
    {
        if (isAbort())
        {
            
            return;
        }

        LDD_DEBUG_LOG("[%s(%d)] Storage Directory Change Wait.", __FUNCTION__, __LINE__);
        memset(eEvents, 0, sizeof(eEvents));

        eventNum = epoll_wait(epollFd, eEvents, 1, 500); 
        if (eventNum == 0)
        {
            LDD_DEBUG_LOG("[%s] epoll_wait timeout.", __FUNCTION__);
            continue;
        }
        else if (eventNum != -1)
        {
            LDD_INFO_LOG("[%s(%d)] epoll wakeup[%d].", __FUNCTION__, __LINE__, eventNum);

            for (int i = 0 ; i < eventNum ; i++)
            {
                if (eEvents[i].events & EPOLLIN)
                {
                    struct inotify_event *event = nullptr;
                    char eventBuff[LDD_EXTDEV_DETECT_EVENT_BUFFER];
                    memset(eventBuff, 0, sizeof(eventBuff));

                    /* Inotify events are available */
                    int numBytes = read(iFd, eventBuff, sizeof(eventBuff));
                    if (numBytes < (int)sizeof(*event))
                    {
                        LDD_DEBUG_LOG("[%s(%d)] epoll event size short[%d:%d].", __FUNCTION__, __LINE__, numBytes, (int)sizeof(*event));
                        continue;
                    }

                    LDD_DEBUG_LOG("[%s(%d)] len[%d:%d].", __FUNCTION__, __LINE__, numBytes, (int)sizeof(*event));

                    int eventPos = 0;
                    while (numBytes >= (int)sizeof(*event))
                    {
                        int eventSize = 0;

                        event = (struct inotify_event *)(eventBuff + eventPos);

                        LDD_DEBUG_LOG("[%s(%d)] wd[%d].", __FUNCTION__, __LINE__, event->wd);
                        LDD_DEBUG_LOG("[%s(%d)] name[%s(%d)].", __FUNCTION__, __LINE__, event->name, event->len);
                        const std::string deviceName(event->name, strnlen(event->name, event->len));

                        if ((event->wd == wFd) && (event->len > 0))
                        {
                            int outputKind = LDD_OUTPUT_KIND_NONE;
#ifndef LDD_TYPES_STORAGE_ON
                            if (deviceName != "emulated" &&
                                deviceName != "self")
                            {
                                outputKind = LDD_OUTPUT_KIND_USB_MEMORY;
                            }
#else
                            if (deviceName.find("usb") == 0)
                            {
                                outputKind = LDD_OUTPUT_KIND_USB_MEMORY;
                            }
                            else if (deviceName.find("sd") == 0)
                            {
                                outputKind = LDD_OUTPUT_KIND_SD_CARD;
                            }
#endif
                            if (outputKind != LDD_OUTPUT_KIND_NONE)
                            {
                                LDD_INFO_LOG("[%s] Received inotify event.[mask: %x, name: %s, event->len: %d, event->cookie: %d]",
                                                __FUNCTION__, event->mask, event->name, event->len, event->cookie);

                                std::string extDevPath = LDD_STORAGE_PATH + "/" + deviceName;
                                struct stat s_dir;
                                int ret_stat_dir = stat(extDevPath.c_str(), &s_dir);
                                if ((ret_stat_dir == 0) && (S_ISDIR(s_dir.st_mode)))
                                {
                                    if (event->mask & IN_CREATE)
                                    {
                                        LDD_INFO_LOG("[%s] External Device Insert Detect! [%s]", __FUNCTION__, extDevPath.c_str());
                                        const int determinedPeriodicTime =
                                            checkSpecialFile(extDevPath);

                                        std::string tagString = "";
                                        int bkReqKind = LDD_EXT_KIND_NONE;
                                        if (judgeBackupKind(&outputKind, &bkReqKind, &tagString))
                                        {
                                            LDD_INFO_LOG("[%s] External Device Backup Request!(%d) [%s]", __FUNCTION__, bkReqKind, extDevPath.c_str());

                                            setDetectExtDevPath(outputKind, extDevPath);
                                            LDD_INFO_LOG("[%s] Save path for external device [%s]", __FUNCTION__, getDetectExtDevPath(outputKind).c_str());

                                            if (std::string(tagString) == "Periodic") {
                                                LDD_INFO_LOG("[%s] Periodic true", __FUNCTION__);
                                                tagString = "";

                                                // create a new timeoutThread
                                                startPeriodicThread(outputKind, extDevPath,
                                                    determinedPeriodicTime);
                                            } else if (std::string(tagString) == "Screencapture")
                                            {
                                                if(m_notifyScreencaptureRequestCallback) {
                                                    tagString = "";
                                                    m_notifyScreencaptureRequestCallback(outputKind);
                                                }
                                            } else
                                            {
                                                if (m_notifyBackupRequestCallback) {
                                                    m_notifyBackupRequestCallback(outputKind, bkReqKind, LDD_TRIGGER_TYPE_EXTDEV, LDD_PRIORITY_INTERNAL_LOW, tagString);
                                                }
                                            }
                                        }

                                        LDD_INFO_LOG("[%s] Clear path for external device [%s]", __FUNCTION__, getDetectExtDevPath(outputKind).c_str());
                                        setDetectExtDevPath(outputKind, "");
                                    }
                                    else if (event->mask & IN_DELETE)
                                    {
                                        LDD_INFO_LOG("[%s] External Device Eject Detect! [%s]", __FUNCTION__, extDevPath.c_str());
                                    }
                                }
                            }
                        }

                        
                        eventSize = sizeof(*event) + event->len;
                        numBytes -= eventSize;
                        if((eventSize > 0) && (eventSize < (INT_MAX - eventPos)))
                        {
                            eventPos += eventSize;
                        }
                        else
                        {
                            LDD_WARN_LOG("[%s(%d)] Signed integer operation overflow",
                                __FUNCTION__, __LINE__);
                            break;
                        }
                    }
                }
            }
        }
        else if (errno == EINTR)
        {
            LDD_WARN_LOG("[%s(%d)] epoll_wait continue[%d(%s)].", __FUNCTION__, __LINE__, errno, strerror(errno));
            continue;
        }
        else
        {
            LDD_FATAL_LOG("[%s(%d)] epoll_wait error[%d(%s)].", __FUNCTION__, __LINE__, errno, strerror(errno));
            break;
        }
    }

    return;
}

void CheckInsertExtDevThread::daemonCallback(const int determinedPeriodicTime) const
{
    logdogd::V1_0::implementation::logdog_hal_event_t ev = {};
    ev.type = logdogd::V1_0::implementation::DAEMON_EVENT_NOTIFY_PERIODIC_LOGGING_TIMEOUT;
    ev.periodicTimeout = determinedPeriodicTime;

    (void)logdogd::V1_0::implementation::LogdogDaemonIf::callback(&ev,
        RequestChecker::getLogdogDaemonIf());
}

void CheckInsertExtDevThread::timeoutThread(int outputKind, int bkReqKind, const std::string &tagString,
        const std::string &extDevPath, const int &determinedPeriodicTime) {
    struct stat s;
    LDD_INFO_LOG("[%s] Starting the periodic logging thread with %d timeout", __FUNCTION__, determinedPeriodicTime);

    std::unique_lock<std::mutex> lk(m_timeoutThreadMtx);
    m_timeoutThreadIsRunning = true;

    while (1) {
        if (stat(extDevPath.c_str(), &s) != 0) {
            LDD_INFO_LOG("[%s] External device Ejected. Exiting the thread [%s]", __FUNCTION__,
                    getDetectExtDevPath(outputKind).c_str());
            setDetectExtDevPath(outputKind, "");
            break;
        }

        LDD_INFO_LOG("[%s] External device is still used [%s]", __FUNCTION__,
                getDetectExtDevPath(outputKind).c_str());

        daemonCallback(determinedPeriodicTime);

        if (m_notifyBackupRequestCallback) {
            setDetectExtDevPath(outputKind, extDevPath);
            m_notifyBackupRequestCallback(outputKind, bkReqKind, LDD_TRIGGER_TYPE_EXTDEV, LDD_PRIORITY_INTERNAL_LOW, tagString);
        }

        // wait either untill timeout passes or the timeoutThread is interrupted
        bool isInterrupted = m_timeoutThreadCv.wait_for(lk, std::chrono::minutes(determinedPeriodicTime),
                [&]{return m_timeoutThreadIsInterrupted;});

        if (isInterrupted) {
            LDD_INFO_LOG("[%s] Thread has been interrupted. Exiting the thread [%s]", __FUNCTION__,
                    getDetectExtDevPath(outputKind).c_str());
            break;
        }
    }

    m_timeoutThreadIsRunning = false;
    lk.unlock();
    // notify a CheckInsertExtDeviceThread that the timeoutThread is finished
    m_timeoutThreadCv.notify_all();
}

void CheckInsertExtDevThread::setSpecialFileInfo()
{
    struct SpecialFileInfo specialFileInfo;
    LogdogConfig* logdogConfig = ConfigFileManager::getInstance().getLogdogConfig();

    
    m_SpecialFileMap.clear();

    
    specialFileInfo.fileName = logdogConfig->getExternalMemoryBackupSpecialFileSnapshot();
    specialFileInfo.isFind = false;
    m_SpecialFileMap.insert(std::make_pair(LDD_SPECIAL_FILE_KIND_SNAPSHOT, specialFileInfo));
    LDD_DEBUG_LOG("[%s] External Device Special File(Snapshot)[%s].", __FUNCTION__, m_SpecialFileMap[LDD_SPECIAL_FILE_KIND_SNAPSHOT].fileName.c_str());

    
    specialFileInfo.fileName = logdogConfig->getExternalMemoryBackupSpecialFileSnapshotToUsb();
    specialFileInfo.isFind = false;
    m_SpecialFileMap.insert(std::make_pair(LDD_SPECIAL_FILE_KIND_SNAPSHOT_TO_EXTDEV, specialFileInfo));
    LDD_DEBUG_LOG("[%s] External Device Special File(SnapshotToExtDev)[%s].", __FUNCTION__, m_SpecialFileMap[LDD_SPECIAL_FILE_KIND_SNAPSHOT_TO_EXTDEV].fileName.c_str());

    
    specialFileInfo.fileName = logdogConfig->getExternalMemoryBackupSpecialFileUsb();
    specialFileInfo.isFind = false;
    m_SpecialFileMap.insert(std::make_pair(LDD_SPECIAL_FILE_KIND_LOGGET, specialFileInfo));
    LDD_DEBUG_LOG("[%s] External Device Special File(ExtDev)[%s].", __FUNCTION__, m_SpecialFileMap[LDD_SPECIAL_FILE_KIND_LOGGET].fileName.c_str());

    specialFileInfo.fileName = logdogConfig->getExternalMemoryBackupSpecialFileCopyUsb();
    specialFileInfo.isFind = false;
    m_SpecialFileMap.insert(std::make_pair(LDD_SPECIAL_FILE_KIND_LOGCOPY, specialFileInfo));
    LDD_DEBUG_LOG("[%s] External Device Special File(ExtDevCopy)[%s].", __FUNCTION__, m_SpecialFileMap[LDD_SPECIAL_FILE_KIND_LOGCOPY].fileName.c_str());

    specialFileInfo.fileName = logdogConfig->getExternalMemoryBackupSpecialFileBugreport();
    specialFileInfo.isFind = false;
    m_SpecialFileMap.insert(std::make_pair(LDD_SPECIAL_FILE_KIND_BUGREPORT, specialFileInfo));
    LDD_DEBUG_LOG("[%s] External Device Special File(Bugreport)[%s].", __FUNCTION__, m_SpecialFileMap[LDD_SPECIAL_FILE_KIND_BUGREPORT].fileName.c_str());


    specialFileInfo.fileName = logdogConfig->getExternalMemoryBackupSpecialFilePeriodic();
    specialFileInfo.isFind = false;
    m_SpecialFileMap.insert(std::make_pair(LDD_SPECIAL_FILE_KIND_PERIODIC, specialFileInfo));
    LDD_DEBUG_LOG("[%s] External Device Special File(Bugreport)[%s].", __FUNCTION__, m_SpecialFileMap[LDD_SPECIAL_FILE_KIND_PERIODIC].fileName.c_str());

    specialFileInfo.fileName = logdogConfig->getExternalMemoryBackupSpecialFileScreenCapture();
    specialFileInfo.isFind = false;
    m_SpecialFileMap.insert(std::make_pair(LDD_SPECIAL_FILE_KIND_SCREENCAPTURE, specialFileInfo));
    LDD_DEBUG_LOG("[%s] External Device Special File(Screencapture)[%s].", __FUNCTION__, m_SpecialFileMap[LDD_SPECIAL_FILE_KIND_SCREENCAPTURE].fileName.c_str());
}

int CheckInsertExtDevThread::checkSpecialFile(std::string extDevPath)
{
    int determinedPeriodicTime = 0;
    int retryMax = LDD_EXTDEV_DETECT_SPECIAL_FILE_RETRY_MAX;
    for (int retry = 0 ; retry < retryMax ; retry++)
    {
        LDD_DEBUG_LOG("[%s] External Device Special File retry num:%d", __FUNCTION__, retry);

        int specialFileNum = static_cast<int>(m_SpecialFileMap.size());
        for (int index = 0 ; index < specialFileNum ; index++)
        {
            if (m_SpecialFileMap[index].isFind == false)
            {
                std::string extDevFilePath = extDevPath + "/" + m_SpecialFileMap[index].fileName;

                struct stat s;
                int ret_stat;

                if (m_SpecialFileMap[index].fileName == m_SpecialFileMap[LDD_SPECIAL_FILE_KIND_PERIODIC].fileName) {
                    LDD_INFO_LOG("[%s] Found: [%s]", __FUNCTION__, m_SpecialFileMap[LDD_SPECIAL_FILE_KIND_PERIODIC].fileName.c_str());
                    for (std::size_t i = 1; i <= 60; ++i) {
                        std::string periodic_timeout = extDevPath + "/" + m_SpecialFileMap[LDD_SPECIAL_FILE_KIND_PERIODIC].fileName + std::to_string(i);
                        ret_stat = stat(periodic_timeout.c_str(), &s);
                        if (ret_stat == 0) {
                            LDD_INFO_LOG("[%s] Found: [%s]", __FUNCTION__, periodic_timeout.c_str());
                            determinedPeriodicTime = i;
                            break;
                        }
                    }
                } else {
                    ret_stat = stat(extDevFilePath.c_str(), &s);
                }

                if (ret_stat == 0)
                {
                    
                    if (S_ISREG(s.st_mode) && s.st_size == 0)
                    {
                        LDD_INFO_LOG("[%s] External Device Special File(%s) Found!", __FUNCTION__, m_SpecialFileMap[index].fileName.c_str());
                        m_SpecialFileMap[index].isFind = true;

                        
                        retryMax = retry + LDD_EXTDEV_DETECT_SPECIAL_FILE_RETRY_ADD;
                        LDD_INFO_LOG("[%s] Change Special File retry MAX:%d", __FUNCTION__, retryMax);
                    }
                    else
                    {
                        LDD_WARN_LOG("[%s] Special File(%s) error! [size:%d].", __FUNCTION__, m_SpecialFileMap[index].fileName.c_str(), (int)s.st_size);
                    }
                }
                else
                {
                    LDD_DEBUG_LOG("[%s] Special File(%s) stat error! [errorno:%d(%s)].", __FUNCTION__, m_SpecialFileMap[index].fileName.c_str(), errno, strerror(errno));
                }
            }
        }

        
        usleep(100 * 1000);
    }

    return determinedPeriodicTime;
}

bool CheckInsertExtDevThread::judgeBackupKind(int *outputKind, int *bkReqKind, std::string *tagString)
{
    bool ret = false;

    
    
    
    
    
    if (m_SpecialFileMap[LDD_SPECIAL_FILE_KIND_BUGREPORT].isFind == true)
    {
        LDD_INFO_LOG("[%s] External Device Backup Request(Bugreport)", __FUNCTION__);
        *bkReqKind = LDD_EXT_KIND_BUGREPORT;
        *tagString = LDD_TAG_STRING_BUGREPORT;
        ret = true;
    }
    else if ((m_SpecialFileMap[LDD_SPECIAL_FILE_KIND_LOGGET].isFind == true)
            || (m_SpecialFileMap[LDD_SPECIAL_FILE_KIND_LOGCOPY].isFind == true))
    {
        if (m_SpecialFileMap[LDD_SPECIAL_FILE_KIND_SNAPSHOT_TO_EXTDEV].isFind == true)
        {
            LDD_INFO_LOG("[%s] External Device Backup Request(SnapshotToExtDev & Logget)", __FUNCTION__);
            *bkReqKind = LDD_EXT_KIND_SNAPSHOTANDLOGGET;
        }
        else if (m_SpecialFileMap[LDD_SPECIAL_FILE_KIND_SNAPSHOT].isFind == true)
        {
            LDD_INFO_LOG("[%s] External Device Backup Request(Snapshot & Logget)", __FUNCTION__);
            *outputKind = LDD_OUTPUT_KIND_STANDARD;
            *bkReqKind = LDD_EXT_KIND_SNAPSHOTANDLOGGET;
        }
        else
        {
            LDD_INFO_LOG("[%s] External Device Backup Request(Logget only)", __FUNCTION__);
            *bkReqKind = LDD_EXT_KIND_LOGGET;
        }

        *tagString = m_SpecialFileMap[LDD_SPECIAL_FILE_KIND_LOGCOPY].isFind ? LDD_TAG_STRING_COPY : "";

        ret = true;
    }
    else if (m_SpecialFileMap[LDD_SPECIAL_FILE_KIND_SNAPSHOT_TO_EXTDEV].isFind == true)
    {
        LDD_INFO_LOG("[%s] External Device Backup Request(SnapshotToExtDev only)", __FUNCTION__);
        *bkReqKind = LDD_EXT_KIND_SNAPSHOT;
        *tagString = "";
        ret = true;
    }
    else if (m_SpecialFileMap[LDD_SPECIAL_FILE_KIND_SNAPSHOT].isFind == true)
    {
        LDD_INFO_LOG("[%s] External Device Backup Request(Snapshot only)", __FUNCTION__);
        *outputKind = LDD_OUTPUT_KIND_STANDARD;
        *bkReqKind = LDD_EXT_KIND_SNAPSHOT;
        *tagString = "";
        ret = true;
    }
    else if (m_SpecialFileMap[LDD_SPECIAL_FILE_KIND_PERIODIC].isFind == true)
    {
        LDD_INFO_LOG("[%s] External Device Backup Request(Periodic)", __FUNCTION__);
        *bkReqKind = LDD_EXT_KIND_PERIODIC;
        *tagString = "Periodic";
        ret = true;
    }
    else if (m_SpecialFileMap[LDD_SPECIAL_FILE_KIND_SCREENCAPTURE].isFind == true)
    {
        LDD_INFO_LOG("[%s] External Device Backup Request(Screencapture)", __FUNCTION__);
        *bkReqKind = LDD_EXT_KIND_SCREENCAPTURE;
        *tagString = "Screencapture";
        ret = true;
    }
    else
    {
        LDD_INFO_LOG("[%s] External Device Backup Request(None)", __FUNCTION__);
        *outputKind = LDD_OUTPUT_KIND_NONE;
        *bkReqKind = LDD_EXT_KIND_NONE;
        *tagString = "";
        ret = false;
    }

    
    int specialFileNum = static_cast<int>(m_SpecialFileMap.size());
    for (int index = 0 ; index < specialFileNum ; index++)
    {
        m_SpecialFileMap[index].isFind = false;
    }

    return ret;
}

void CheckInsertExtDevThread::startPeriodicThread(int outputKind, std::string& extDevPath,
    int determinedPeriodicTime)
{

    // if the timeoutThread is performing some work (is not sleeping until timeout passes),
    // then we should wait for the end of an operation before asking it to stop.
    std::unique_lock<std::mutex> lk(m_timeoutThreadMtx);

    if (m_timeoutThreadIsRunning) {
        // stop the timeoutThread that is running
        m_timeoutThreadIsInterrupted = true;
        lk.unlock();
        m_timeoutThreadCv.notify_all();

        // wait for the timeoutThread to finish (m_timeoutThreadIsRunning is set to "false"
        // by the finished timeoutThread)
        lk.lock();
        m_timeoutThreadCv.wait(lk, [&]{return !m_timeoutThreadIsRunning;});

        m_timeoutThreadIsInterrupted = false;
    }

    std::thread t(&CheckInsertExtDevThread::timeoutThread, this, outputKind, LDD_EXT_KIND_PERIODIC,
        "SYS_PERIODIC", extDevPath, determinedPeriodicTime);
    t.detach();

    lk.unlock();
}

}
}
}
