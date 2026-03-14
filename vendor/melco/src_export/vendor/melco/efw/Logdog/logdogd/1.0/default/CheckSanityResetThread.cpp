/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include <sys/inotify.h>
#include <sys/epoll.h>

#include "CheckSanityResetThread.h"
#include "common/CommandUtil.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

CheckSanityResetThread::CheckSanityResetThread()
 : ThreadBase("checksanityrest"),
   m_notifyBackupRequestCallback(nullptr)
{
    setSleepTime(100); 
}

void CheckSanityResetThread::initialize()
{
}

void CheckSanityResetThread::threadProc()
{
    if (m_notifyBackupRequestCallback)
    {
        checkSanityReset();
    }
    else
    {
        LDD_DEBUG_LOG("[%s(%d)] NotifyBackupRequest Callback pointer is null!!.", __FUNCTION__, __LINE__);
    }
}

void CheckSanityResetThread::checkSanityReset()
{
    static bool pathCheckOk = false;

    
    if (!pathCheckOk)
    {
        struct stat s;
        std::string str = "";
#ifdef LDD_PCSIM_ON
        str = LDD_SANITY_RESET_INIT_CHK_PATH; 
#else
        str = LDD_SANITY_RESET_FILE;
#endif
        int ret = stat(str.c_str(), &s);
        if (ret == 0)
        {
            LDD_INFO_LOG("[%s(%d)] Found Sanity Reset check file![%s].", __FUNCTION__, __LINE__, str.c_str());
            pathCheckOk = true;

#ifdef LDD_PCSIM_ON
            
            ret = stat(LDD_SANITY_RESET_FILE.c_str(), &s);
            if (ret != 0)
            {
                LDD_INFO_LOG("[%s(%d)] Sanity Reset check file not found[%s].", __FUNCTION__, __LINE__, LDD_SANITY_RESET_FILE.c_str());
                char data = '0';
                CommandUtil::writeFileAppendOnly(LDD_SANITY_RESET_FILE, &data, 1);
                ret = stat(LDD_SANITY_RESET_FILE.c_str(), &s);
                if (ret != 0)
                {
                    
                    LDD_INFO_LOG("[%s(%d)] Creat Failed Sanity Reset check file[%s].", __FUNCTION__, __LINE__, LDD_SANITY_RESET_FILE.c_str());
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

        bool ret = initializeDetectionSanityReset(iFd, wFd, epollFd);

        if (ret == true)
        {
            executeDetectionSanityReset(iFd, wFd, epollFd);

            
            close(epollFd);
            inotify_rm_watch(iFd, wFd);
            close(iFd);
        }

        if (!isAbort())
        {
            
            
            LDD_FATAL_LOG("[%s(%d)]  Check Sanity Reset retry.", __FUNCTION__, __LINE__);
        }
    }
}

bool CheckSanityResetThread::initializeDetectionSanityReset(int& iFd, int& wFd, int& epollFd)
{
    bool ret = false;

    
    iFd = inotify_init();
    if (iFd != -1)
    {
        LDD_INFO_LOG("[%s(%d)] Sanity Reset file inotify_init [%d].", __FUNCTION__, __LINE__, iFd);

        
        wFd = inotify_add_watch(iFd, LDD_SANITY_RESET_FILE.c_str(), IN_ATTRIB | IN_MODIFY);
        if (wFd != -1)
        {
            LDD_INFO_LOG("[%s(%d)] Sanity Reset file inotify_add watch[%d].", __FUNCTION__, __LINE__, wFd);

            
            epollFd = epoll_create(LDD_SANITY_RESET_MAX_EVENT);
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
            LDD_FATAL_LOG("[%s(%d)] Sanity Reset file inotify_add watch error[%d(%s)].", __FUNCTION__, __LINE__, errno, strerror(errno));
        }
    }
    else
    {
        LDD_FATAL_LOG("[%s(%d)] Sanity Reset file inotify_init error[%d(%s)].", __FUNCTION__, __LINE__, errno, strerror(errno));
    }

    return ret;
}

void CheckSanityResetThread::executeDetectionSanityReset(int iFd, int wFd, int epollFd)
{
    int eventNum;
    struct epoll_event eEvents[LDD_SANITY_RESET_MAX_EVENT];

    /* Wait for events */
    while (1)
    {
        if (isAbort())
        {
            
            return;
        }

        LDD_DEBUG_LOG("[%s(%d)] Sanity Reset file Change Wait.", __FUNCTION__, __LINE__);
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
                    char eventBuff[LDD_SANITY_RESET_EVENT_BUFFER];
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

                        LDD_INFO_LOG("[%s] Received inotify event.[mask: %x, name: %s, event->len: %d, event->cookie: %d]",
                                        __FUNCTION__, event->mask, event->name, event->len, event->cookie);

                        if (event->wd == wFd)
                        {
                            LDD_INFO_LOG("[%s(%d)] Sanity Reset file Change Detect!", __FUNCTION__, __LINE__);

                            bool resetFlag = checkSanityResetData();

                            if (resetFlag == true)
                            {
                                LDD_INFO_LOG("[%s(%d)] Sanity Reset Request!", __FUNCTION__, __LINE__);

                                if (m_notifyBackupRequestCallback)
                                {
                                    m_notifyBackupRequestCallback(LDD_OUTPUT_KIND_UFS, LDD_EXT_KIND_SNAPSHOT, LDD_TRIGGER_TYPE_RESET_SANITY, LDD_PRIORITY_INTERNAL_SPECIAL_HIGH, LDD_TAG_STRING_RESET_SANITY);
                                    break;
                                }
                            }
                        }

                        
                        eventSize = sizeof(*event) + event->len;
                        numBytes -= eventSize;
                        eventPos += eventSize;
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

bool CheckSanityResetThread::checkSanityResetData()
{
    int ret = false;

    FILE* const fp = CommandUtil::openFile(LDD_SANITY_RESET_FILE, "rb");

    if (fp)
    {
        char data = 0;
        int readSize = CommandUtil::readFile(&data, sizeof(data), fp);

        if((readSize > 0) && (data == '0'))
        {
            LDD_INFO_LOG("[%s(%d)] Sanity Reset flag ON!", __FUNCTION__, __LINE__);
            ret = true;
        }
        else
        {
            LDD_INFO_LOG("[%s(%d)] Sanity Reset flag OFF!", __FUNCTION__, __LINE__);
        }

        CommandUtil::closeFile(fp);
    }

    return ret;
}

}
}
}
