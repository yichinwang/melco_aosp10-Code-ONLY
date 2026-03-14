/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "tpapploggerd"

#include <sys/inotify.h>
#include <sys/epoll.h>

#include "tpapplogger.h"
#include "common/CommonUtil.h"
#include "common/CyclicLogWrite.h"
#include "CheckInsertUsbThread.h"

namespace mitsubishielectric {
namespace ahu {
namespace tpapploggerd {

/**
 * Constructor
 */
CheckInsertUsbThread::CheckInsertUsbThread()
 : ThreadBase(),
   m_notifyCollectRequestCallback(nullptr)
{
    // 100ms Wait of base class main loop
    setSleepTime(100);
}

/**
 * Destructor
 */
CheckInsertUsbThread::~CheckInsertUsbThread()
{
}


/**
 * Initialization function
 *
 * @return void
 */
void CheckInsertUsbThread::initialize()
{
}

/**
 * Thread processing function
 *
 * @return void
 */
void CheckInsertUsbThread::threadProc()
{
    TLD_INFO_LOG("[%s(%d)] Start CheckInsertUsbThread.", __FUNCTION__, __LINE__);
    CyclicLogWrite::LogOutI(LOGID_CHECK_INSERT_USB_START);

    if (m_notifyCollectRequestCallback)
    {
        checkInsertUSB();
    }
    else
    {
        TLD_DEBUG_LOG("[%s(%d)] Notify Collect Request Callback pointer is null!!.", __FUNCTION__, __LINE__);
    }
}

/**
 * USB memory insertion detection function
 *
 * @return void
 */
void CheckInsertUsbThread::checkInsertUSB()
{
    static bool pathCheckOk = false;

    // Hold until USB detection path is available
    if (!pathCheckOk)
    {
        struct stat s;
        std::string str = "";
#ifdef TLD_PCSIM_ON
        // Initial check of PC version
        str = TLD_STORAGE_INIT_CHK_PATH;
#else
        str = TLD_STORAGE_PATH;
#endif
        int ret = stat(str.c_str(), &s);
        if (ret == 0)
        {
            TLD_INFO_LOG("[%s(%d)] Storage Directory found![%s].", __FUNCTION__, __LINE__, str.c_str());
            CyclicLogWrite::LogOutI(LOGID_EXTERNAL_DEVICE_STORAGE_FOUND, {str}, {32});
            pathCheckOk = true;

#ifdef TLD_PCSIM_ON
            // On PCSim, the folder to be monitored does not exist by default.
            // Create it if it does not exist.
            ret = stat(TLD_STORAGE_PATH.c_str(), &s);
            if (ret != 0)
            {
                TLD_INFO_LOG("[%s(%d)] Storage Directory not found[%s].", __FUNCTION__, __LINE__, TLD_STORAGE_PATH.c_str());
                CommonUtil::createDirectory(TLD_STORAGE_PATH);
                ret = stat(TLD_STORAGE_PATH.c_str(), &s);
                if (ret != 0)
                {
                    // If folder creation fails, retry until it can be created
                    TLD_INFO_LOG("[%s(%d)] Create Failed Storage Directory[%s].", __FUNCTION__, __LINE__, TLD_STORAGE_PATH.c_str());
                    pathCheckOk = false;
                }
            }
#endif
        }
    }
    else
    {
        int iFd = -1;
        int wFd = -1;
        int epollFd = -1;

        bool ret = initializeDetectionUSB(iFd, wFd, epollFd);

        if (ret == true)
        {
            executeDetectionUSB(iFd, wFd, epollFd);

            // Release all due to epoll_wait error
            close(epollFd);
            inotify_rm_watch(iFd, wFd);
            close(iFd);
        }

        if (!isAbort())
        {
            // Retry if initialization fails
            TLD_WARN_LOG("[%s(%d)]  Check Insert USB retry.", __FUNCTION__, __LINE__);
            CyclicLogWrite::LogOutW(LOGID_CHECK_INSERT_USB_INITIALIZE_ERROR);
        }
    }
}

/**
 * USB memory insertion detection initialization function
 *
 * @param[out] iFd - initialization file descriptor
 * @param[out] wFd - watched file descriptor
 * @param[out] epollFd - epoll file descriptor
 * @return true: success, false: failure
 */
bool CheckInsertUsbThread::initializeDetectionUSB(int& iFd, int& wFd, int& epollFd)
{
    bool ret = false;

    // Create the file descriptor for accessing the inotify API
    iFd = inotify_init();
    if (iFd != -1)
    {
        TLD_INFO_LOG("[%s(%d)] Storage Directory inotify_init [%d].", __FUNCTION__, __LINE__, iFd);

        // Watched path registration
        wFd = inotify_add_watch(iFd, TLD_STORAGE_PATH.c_str(), IN_CREATE | IN_DELETE);
        if (wFd != -1)
        {
            TLD_INFO_LOG("[%s(%d)] Storage Directory inotify_add watch[%d].", __FUNCTION__, __LINE__, wFd);

            // Acquisition of FD for epoll
            epollFd = epoll_create(TLD_USB_DETECT_MAX_EVENT);
            if (epollFd != -1)
            {
                TLD_INFO_LOG("[%s(%d)] epoll_create [%d].", __FUNCTION__, __LINE__, epollFd);

                // Notify input to epoll FD
                struct epoll_event ev;
                memset(&ev, 0, sizeof(ev));
                ev.events = EPOLLIN;
                ev.data.fd = iFd;

                if (epoll_ctl(epollFd, EPOLL_CTL_ADD, iFd, &ev) != -1)
                {
                    TLD_INFO_LOG("[%s(%d)] epoll_ctl add. (iFd=%d)", __FUNCTION__, __LINE__, iFd);
                    CyclicLogWrite::LogOutI(LOGID_CHECK_INSERT_USB_INITIALIZE_COMPLETE);
                    ret = true;
                }
                else
                {
                    close(epollFd);
                    inotify_rm_watch(iFd, wFd);
                    close(iFd);
                    TLD_WARN_LOG("[%s(%d)] epoll_ctl error. (iFd=%d)", __FUNCTION__, __LINE__, iFd);
                    CyclicLogWrite::LogOutW(LOGID_INOTIFY_EPOLL_CTL_ERROR);
                }
            }
            else
            {
                TLD_WARN_LOG("[%s(%d)] epoll_create error[%d(%s)].", __FUNCTION__, __LINE__, errno, strerror(errno));
                CyclicLogWrite::LogOutW(LOGID_INOTIFY_EPOLL_CREATE_ERROR, {errno});
                inotify_rm_watch(iFd, wFd);
                close(iFd);
            }

        }
        else
        {
            TLD_WARN_LOG("[%s(%d)] Storage Directory inotify_add watch error[%d(%s)].", __FUNCTION__, __LINE__, errno, strerror(errno));
            CyclicLogWrite::LogOutW(LOGID_INOTIFY_ADD_WATCH_ERROR, {errno});
            close(iFd);
        }
    }
    else
    {
        TLD_WARN_LOG("[%s(%d)] Storage Directory inotify_init error[%d(%s)].", __FUNCTION__, __LINE__, errno, strerror(errno));
        CyclicLogWrite::LogOutW(LOGID_INOTIFY_INIT_ERROR, {errno});
    }

    return ret;
}

/**
 * USB memory insertion detection execution function
 *
 * @param[in] iFd - initialization file descriptor
 * @param[in] wFd - watched file descriptor
 * @param[in] epollFd - epoll file descriptor
 * @return void
 */
void CheckInsertUsbThread::executeDetectionUSB(const int iFd, const int wFd, const int epollFd)
{
    int eventNum;
    struct epoll_event eEvents[TLD_USB_DETECT_MAX_EVENT];

    // Wait for events
    while (1)
    {
        if (isAbort())
        {
            // Break out of the loop if abort
            break;
        }

//        TLD_DEBUG_LOG("[%s(%d)] Storage Directory Change Wait.", __FUNCTION__, __LINE__);
        memset(eEvents, 0, sizeof(eEvents));

        eventNum = epoll_wait(epollFd, eEvents, 1, 500); // 500ms Timeout
        if (eventNum == 0)
        {
//            TLD_DEBUG_LOG("[%s] epoll_wait timeout.", __FUNCTION__);
        }
        else if (eventNum != -1)
        {
            TLD_INFO_LOG("[%s(%d)] epoll wakeup[%d].", __FUNCTION__, __LINE__, eventNum);
            CyclicLogWrite::LogOutI(LOGID_INOTIFY_EPOLL_WAKEUP);

            for (int i = 0 ; i < eventNum ; i++)
            {
                if (eEvents[i].events & EPOLLIN)
                {
                    struct inotify_event *event = nullptr;
                    char eventBuff[TLD_USB_DETECT_EVENT_BUFFER];
                    memset(eventBuff, 0, sizeof(eventBuff));

                    // Inotify events are available
                    int numBytes = read(iFd, eventBuff, sizeof(eventBuff));

                    if (numBytes < static_cast<int>(sizeof(*event)))
                    {
                        TLD_DEBUG_LOG("[%s(%d)] epoll event size short[%d:%d].", __FUNCTION__, __LINE__, numBytes, static_cast<int>(sizeof(*event)));
                        continue;
                    }

                    TLD_DEBUG_LOG("[%s(%d)] len[%d:%d].", __FUNCTION__, __LINE__, numBytes, static_cast<int>(sizeof(*event)));

                    int eventPos = 0;
                    while (numBytes >= static_cast<int>(sizeof(*event)))
                    {
                        int eventSize = 0;

                        event = (struct inotify_event *)(eventBuff + eventPos);

                        TLD_DEBUG_LOG("[%s(%d)] wd[%d].", __FUNCTION__, __LINE__, event->wd);
                        TLD_DEBUG_LOG("[%s(%d)] name[%s(%d)].", __FUNCTION__, __LINE__, event->name, event->len);
                        const std::string deviceName(event->name, strnlen(event->name, event->len));

                        if ((event->wd == wFd) && (event->len > 0))
                        {
                            if ((deviceName != std::string("emulated")) &&
                                (deviceName != std::string("self")))
                            {
                                TLD_INFO_LOG("[%s] Received inotify event.[mask: %x, name: %s, event->len: %d, event->cookie: %d]",
                                                __FUNCTION__, event->mask, event->name, event->len, event->cookie);
                                CyclicLogWrite::LogOutI(LOGID_INOTIFY_EVENT,
                                    {static_cast<int>(event->mask), static_cast<int>(event->len),
                                     static_cast<int>(event->cookie)}, {deviceName}, {32});

                                if (event->mask & IN_ISDIR)
                                {
                                    std::string usbPath = TLD_STORAGE_PATH + "/" + deviceName;

                                    if (event->mask & IN_CREATE)
                                    {
                                        TLD_INFO_LOG("[%s] USB Insert Detect! [%s]", __FUNCTION__, usbPath.c_str());
                                        CyclicLogWrite::LogOutI(LOGID_EXTERNAL_DEVICE_INSERT_DETECT, {usbPath}, {128});
                                        if (checkSpecialFile(usbPath))
                                        {
                                            if (m_notifyCollectRequestCallback)
                                            {
                                                TLD_INFO_LOG("[%s] USB Insert Request! [%s]", __FUNCTION__, usbPath.c_str());
                                                CyclicLogWrite::LogOutI(LOGID_EXTERNAL_DEVICE_INSERT_REQUEST);
                                                m_notifyCollectRequestCallback(usbPath);
                                            }
                                        }
                                        else
                                        {
                                            TLD_INFO_LOG("[%s] No special file!", __FUNCTION__);
                                            CyclicLogWrite::LogOutI(LOGID_EXTERNAL_DEVICE_NO_SPECIAL_FILE);
                                        }
                                    }
                                    else if (event->mask & IN_DELETE)
                                    {
                                        TLD_INFO_LOG("[%s] USB Eject Detect! [%s]", __FUNCTION__, usbPath.c_str());
                                        CyclicLogWrite::LogOutI(LOGID_EXTERNAL_DEVICE_EJECT_DETECT, {usbPath}, {128});
                                    }
                                    else
                                    {
                                        TLD_DEBUG_LOG("[%s] USB Unknown event detect.", __FUNCTION__);
                                    }
                                }
                            }
                        }

                        // Next event offset calculation
                        eventSize = sizeof(*event) + event->len;
                        numBytes -= eventSize;
                        if (eventPos <= TLD_USB_DETECT_EVENT_BUFFER - eventSize)
                        {
                            eventPos += eventSize;
                        }
                        else
                        {
                            TLD_DEBUG_LOG("[%s] Event buffer position is out of bounds.", __FUNCTION__);
                            break;
                        }
                    }
                }
            }
        }
        else if (errno == EINTR)
        {
            TLD_INFO_LOG("[%s(%d)] epoll_wait continue[%d(%s)].", __FUNCTION__, __LINE__, errno, strerror(errno));
            CyclicLogWrite::LogOutI(LOGID_INOTIFY_EPOLL_WAIT_CONTINUE, {errno});
        }
        else
        {
            TLD_WARN_LOG("[%s(%d)] epoll_wait error[%d(%s)].", __FUNCTION__, __LINE__, errno, strerror(errno));
            CyclicLogWrite::LogOutW(LOGID_INOTIFY_EPOLL_WAIT_ERROR, {errno});
            break;
        }
    }

    return;
}

/**
 * Check special files
 *
 * @param[in] usbPath - USB memory path
 * @return true: Special file available, false: No special file
 */
bool CheckInsertUsbThread::checkSpecialFile(const std::string usbPath)
{
    bool ret = false;

    for (int retry = 0 ; retry < TLD_USB_DETECT_SPECIAL_FILE_RETRY_MAX ; retry++)
    {
        TLD_DEBUG_LOG("[%s] USB Special File retry num:%d", __FUNCTION__, retry);

        std::string usbFilePath = usbPath + "/" + TLD_USB_SPECIAL_FILE_NAME;

        struct stat s;
        int ret_stat = stat(usbFilePath.c_str(), &s);
        if (ret_stat == 0)
        {
            // Check normal file & file size 0
            if (S_ISREG(s.st_mode) && s.st_size == 0)
            {
                TLD_INFO_LOG("[%s] USB Special File(%s) Found!", __FUNCTION__, TLD_USB_SPECIAL_FILE_NAME.c_str());
                CyclicLogWrite::LogOutI(LOGID_EXTERNAL_DEVICE_SPECIAL_FILE_FOUND, {TLD_USB_SPECIAL_FILE_NAME}, {32});
                ret = true;
            }
            else
            {
                TLD_INFO_LOG("[%s] Special File(%s) error! [size:%d].", __FUNCTION__, TLD_USB_SPECIAL_FILE_NAME.c_str(), static_cast<int>(s.st_size));
                CyclicLogWrite::LogOutI(LOGID_EXTERNAL_DEVICE_SPECIAL_FILE_NOT_FOUND, {TLD_USB_SPECIAL_FILE_NAME}, {32});
                ret = false;
            }

            break;
        }
        else
        {
            TLD_DEBUG_LOG("[%s] Special File(%s) stat error! [errorno:%d(%s)].", __FUNCTION__, TLD_USB_SPECIAL_FILE_NAME.c_str(), errno, strerror(errno));
        }

        // Even if USB path is detected, there is a time lag until the detection of files in it
        usleep(100 * 1000);
    }

    return ret;
}

} // namespace tpapploggerd
} // namespace ahu
} // namespace mitsubishielectric
