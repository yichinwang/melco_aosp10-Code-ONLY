/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include "logdogd.h"
#include "CollectInfoManagerThread.h"
#include "externalif/RequestChecker.h"
#include "LogBackupManager.h"
#include "SamFunctionController.h"
#include "common/CommandUtil.h"
#include "externalif/VehicleConfigClient.h"

using mitsubishielectric::ahu::logdogd::V1_0::implementation::RequestChecker;

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

CollectInfoManagerThread* CollectInfoManagerThread::m_instance = nullptr;

CollectInfoManagerThread* CollectInfoManagerThread::getInstance()
{
    if(m_instance == nullptr)
    {
        m_instance = new CollectInfoManagerThread();
        m_instance->threadStart();
    }

    return m_instance;
}

CollectInfoManagerThread::CollectInfoManagerThread()
 : ThreadBase("collectinfomana")
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);
    setSleepTime(0); 

    
    for(int i = 0; i<LDD_MAX_REQUEST_NO; i++)
    {
        m_requestNo.insert(std::make_pair(i, false));
    }

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

void CollectInfoManagerThread::threadProc()
{
    
    checkAcquireRequest();

    
    checkAcquireComplete();
}

void CollectInfoManagerThread::checkAcquireRequest()
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    std::lock_guard<std::mutex> lkRequest(mtx_acquireRequest);
    for (auto itr = m_acquireRequest.begin(); itr != m_acquireRequest.end(); ++itr)
    {
        int requestNo = itr->first;
        std::pair<int, LDD_COLLECTINFO_REQUEST_KIND> itrSec = itr->second;
        int outputKind = itrSec.first;
        LDD_COLLECTINFO_REQUEST_KIND requestKind = itrSec.second;

        bool isReqOK = true;
        
        bool needsScreenCapture  = false;
        bool needsSystemResource = false;
        bool isShipment = false;

        
        
        if (requestKind == LDD_COLLECTINFO_REQUEST_KIND_SCREENCAPTURE_DIAG
            || requestKind == LDD_COLLECTINFO_REQUEST_KIND_SCREENCAPTURE_INTERNAL)
        {
            const int checkResult = checkScreenCaptureReq(outputKind);
            if (checkResult != LDD_MSG_RESULT_SUCCESS)
            {
                LDD_ERROR_LOG("[%s] LogdogDaemon failed in capturing ScreenCapture. result:%d requestNo:%d", __FUNCTION__, checkResult, requestNo);
                isReqOK = false;

                
                notifyRequestScreenCaptureResult(false, checkResult, outputKind, "");

                
                releaseRequestNumber(requestNo);
            }
            needsScreenCapture = true;
        }
        
        else if (requestKind == LDD_COLLECTINFO_REQUEST_KIND_SNAPSHOT)
        {
            needsScreenCapture = true;
            needsSystemResource = true;
        }
        else if (requestKind == LDD_COLLECTINFO_REQUEST_KIND_SHIPMENT)
        {
            needsScreenCapture = false;
            needsSystemResource = true;
            isShipment = true;
        }

        if (isReqOK)
        {
            CollectInfoRequestThread* pTh = getCollectInfoRequestThread(outputKind, requestKind);
            pTh->threadStart();

            m_requestThread.insert(std::make_pair(requestNo, pTh));


            daemonReqCollectInfo(requestNo, needsScreenCapture, needsSystemResource, isShipment);
            LDD_INFO_LOG("[%s(%d)] daemonReqCollectInfo(%d, %s, %s, %s)"
                , __FUNCTION__, __LINE__, requestNo, (needsScreenCapture ? "T" : "F"), (needsSystemResource ? "T" : "F"), (isShipment ? "T" : "F"));
        }
    }

    
    std::lock_guard<std::mutex> lk(mtx_joinCollectInfoAcquire);
    m_acquireRequest.clear();

    LDD_DEBUG_LOG("[%s(%d)] unlock(mtx_joinCollectInfoAcquire).", __FUNCTION__, __LINE__);
    LDD_DEBUG_LOG("[%s(%d)] unlock(mtx_acquireRequest).", __FUNCTION__, __LINE__);
    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

void CollectInfoManagerThread::checkAcquireComplete()
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    std::lock_guard<std::mutex> lock(mtx_acquireComplete);
    
    for (auto itr = m_acquireComplete.begin(); itr != m_acquireComplete.end(); ++itr)
    {
        int requestNo = itr->first;
        std::string infoDirName = itr->second;
        LDD_INFO_LOG("[%s(%d)] requestNo[%d] infoDirName[%s].", __FUNCTION__, __LINE__, requestNo, infoDirName.c_str());

        if (m_requestThread.count(requestNo))
        {
            mtx_requestThread.lock();
            CollectInfoRequestThread* pTh = m_requestThread[requestNo];
            pTh->setInfoDirName(infoDirName);
            bool isJoinDone = pTh->isJoinDone();
            bool isDiagScreenCaptureRequest = pTh->isDiagScreenCaptureRequest();
            bool isAdbScreenCaptureRequest = pTh->isAdbScreenCaptureRequest();

            pTh->notifyComplete();

            if (isDiagScreenCaptureRequest || isAdbScreenCaptureRequest)
            {
                

                mtx_requestThread.unlock();
                LDD_DEBUG_LOG("[%s(%d)] unlock(mtx_requestThread).", __FUNCTION__, __LINE__);

                pTh->threadJoin();

                
                TransferFileInfo info;
                info.extInfo = LDD_MSG_RESULT_SUCCESS;
                info.outputKind = pTh->getOutputKind();
                info.extDevPath = "";
                info.backupKind = LDD_EXT_KIND_SCREENCAPTURE;
                info.triggerType = isAdbScreenCaptureRequest ? LDD_TRIGGER_TYPE_GETSCREENCAPTURE
                        : LDD_TRIGGER_TYPE_DIAG;
                info.fileName = "";
                const bool isSuccess = saveScreenCapture(info, infoDirName);

                
                notifyRequestScreenCaptureResult(isSuccess, info.extInfo, info.outputKind, info.fileName);

                delete pTh;
                m_requestThread.erase(requestNo);
                LDD_DEBUG_LOG("[%s(%d)] m_requestThread.erase(%d);", __FUNCTION__, __LINE__, requestNo);

                
                releaseRequestNumber(requestNo);
            }
            else
            {
                

                if (!isJoinDone)
                {
                    
                    
                    LDD_WARN_LOG("[%s(%d)] Called before 'join process'requestNo(%d)", __FUNCTION__, __LINE__, requestNo);

                    delete pTh;
                    m_requestThread.erase(requestNo);
                    LDD_DEBUG_LOG("[%s(%d)] m_requestThread.erase(%d);", __FUNCTION__, __LINE__, requestNo);

                    
                    releaseRequestNumber(requestNo);
                }

                mtx_requestThread.unlock();
                LDD_DEBUG_LOG("[%s(%d)] unlock(mtx_requestThread).", __FUNCTION__, __LINE__);
            }
        }
        else
        {
            
            
            
            LDD_WARN_LOG("[%s(%d)] requestNo(%d) thread not found!", __FUNCTION__, __LINE__, requestNo);
        }
    }

    m_acquireComplete.clear();

    LDD_DEBUG_LOG("[%s(%d)] unlock(mtx_acquireComplete).", __FUNCTION__, __LINE__);
    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

int CollectInfoManagerThread::setAcquireRequest(const int outputKind, const LDD_COLLECTINFO_REQUEST_KIND requestKind)
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    int requestNo = getRequestNumber();
    if (requestNo == -1)
    {
        LDD_INFO_LOG("[%s(%d)] faild get request number.", __FUNCTION__, __LINE__);
    }
    else
    {
        {
            std::lock_guard<std::mutex> lock(mtx_acquireRequest);
            m_acquireRequest.insert(std::make_pair(requestNo, std::make_pair(outputKind, requestKind)));
        }

        
        setNotify(true);
    }

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
    return requestNo;
}

void CollectInfoManagerThread::setAcquireComplete(const int requestNo, const std::string infoDirName)
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    {
        std::lock_guard<std::mutex> lock(mtx_acquireComplete);
        m_acquireComplete.insert(std::make_pair(requestNo, infoDirName));
        LDD_DEBUG_LOG("[%s(%d)] unlock(mtx_acquireComplete).", __FUNCTION__, __LINE__);
    }

    
    setNotify(true);

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

std::string CollectInfoManagerThread::threadJoinCollectInfoAcquire(int& requestNo)
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);
    std::string infoDirName = "";

    
    
    while(1)
    {
        int count = 0;
        {
            
            std::lock_guard<std::mutex> lk(mtx_joinCollectInfoAcquire);
            count = m_acquireRequest.count(requestNo);
            LDD_DEBUG_LOG("[%s(%d)] unlock(mtx_joinCollectInfoAcquire).", __FUNCTION__, __LINE__);
        }

        if (count == 0)
        {
            LDD_DEBUG_LOG("[%s(%d)] checkAcquireRequest() complete OK!.", __FUNCTION__, __LINE__);
            break;
        }
        usleep(1 * 1000); 
    }

    mtx_requestThread.lock();
    if (m_requestThread.count(requestNo))
    {
        CollectInfoRequestThread* pTh = m_requestThread[requestNo];
        

        mtx_requestThread.unlock();
        LDD_DEBUG_LOG("[%s(%d)] unlock(mtx_requestThread).", __FUNCTION__, __LINE__);

        LDD_INFO_LOG("[%s(%d)] thread Join start.", __FUNCTION__, __LINE__);
        pTh->threadJoin();
        LDD_INFO_LOG("[%s(%d)] thread Join end.", __FUNCTION__, __LINE__);

        if (pTh->getExecResult() == LDD_THREAD_EXEC_RESULT_SUCCESS)
        {
            
            infoDirName = pTh->getInfoDirName();
        }

        delete pTh;
        m_requestThread.erase(requestNo);
        LDD_DEBUG_LOG("[%s(%d)] m_requestThread.erase(%d).", __FUNCTION__, __LINE__, requestNo);

        
        releaseRequestNumber(requestNo);
    }
    else
    {
        
        
        LDD_WARN_LOG("[%s(%d)] requestNo(%d) thread not found!", __FUNCTION__, __LINE__, requestNo);
        mtx_requestThread.unlock();
        LDD_DEBUG_LOG("[%s(%d)] unlock(mtx_requestThread).", __FUNCTION__, __LINE__);
    }

    LDD_DEBUG_LOG("[%s(%d)] end. return[%s]", __FUNCTION__, __LINE__, infoDirName.c_str());
    return infoDirName;
}

void CollectInfoManagerThread::threadAbortCollectInfoAcquire(const int requestNo)
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    mtx_requestThread.lock();
    if (m_requestThread.count(requestNo))
    {
        CollectInfoRequestThread* pTh = m_requestThread[requestNo];

        mtx_requestThread.unlock();
        LDD_DEBUG_LOG("[%s(%d)] unlock(mtx_requestThread).", __FUNCTION__, __LINE__);

        LDD_INFO_LOG("[%s(%d)] thread Abort start.", __FUNCTION__, __LINE__);
        
        pTh->threadAbort();
        LDD_INFO_LOG("[%s(%d)] thread Abort end.", __FUNCTION__, __LINE__);
    }
    else
    {
        
        LDD_WARN_LOG("[%s(%d)] requestNo(%d) thread not found!", __FUNCTION__, __LINE__, requestNo);
        mtx_requestThread.unlock();
        LDD_DEBUG_LOG("[%s(%d)] unlock(mtx_requestThread).", __FUNCTION__, __LINE__);
    }

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

int CollectInfoManagerThread::getRequestNumber()
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);
    int requestNo = -1;
    
    for(int i = 0; i<LDD_MAX_REQUEST_NO; i++)
    {
        if (!m_requestNo[i])
        {
            requestNo = i;
            m_requestNo[i] = true;
            break;
        }
    }

    LDD_INFO_LOG("[%s(%d)] requestNo(%d)", __FUNCTION__, __LINE__, requestNo);
    return requestNo;
}

void CollectInfoManagerThread::releaseRequestNumber(int& requestNo)
{
    LDD_INFO_LOG("[%s(%d)] requestNo(%d);", __FUNCTION__, __LINE__, requestNo);
    m_requestNo[requestNo] = false;
    requestNo = -1;
}

void CollectInfoManagerThread::daemonReqCollectInfo(const int requestNo,
    const bool needsScreenCapture, const bool needsSystemResource, const bool isShipment) const
{
    
    LDD_INFO_LOG("[%s(%d)] Request CollectInfo Acquire.[requestNo:%d]",
            __FUNCTION__, __LINE__,
            requestNo);

    logdogd::V1_0::implementation::logdog_hal_event_t ev;
    ev.type = logdogd::V1_0::implementation::DAEMON_EVENT_REQUEST_COLLECTINFO;
    ev.requestNo = requestNo;
    ev.needsScreenCapture = needsScreenCapture;
    ev.needsSystemResource = needsSystemResource;
    ev.isShipment = isShipment;

    
    logdogd::V1_0::implementation::LogdogDaemonIf::callback(&ev, RequestChecker::getLogdogDaemonIf());
}

void CollectInfoManagerThread::notifyRequestScreenCaptureResult(const bool isSuccess, const int enabledExtraInfo, const int outputKind, std::string directoryName)
{
    const bool isShowPopup = toShowPopup();

    LDD_INFO_LOG("[%s(%d)] Notify ScreenCapture Result.[result:%d, result_ext:%d, outputKind:%d, directoryName:%s, showPopup:%d]",
            __FUNCTION__, __LINE__,
            isSuccess,
            enabledExtraInfo,
            outputKind,
            directoryName.c_str(),
            isShowPopup);

    logdogd::V1_0::implementation::logdog_hal_event_t ev;
    ev.type = logdogd::V1_0::implementation::DAEMON_EVENT_REQUEST_SCREENSHOT_RESULT;
    ev.isSuccess = isSuccess;
    ev.enabledExtraInfo = enabledExtraInfo;
    ev.outputKind = outputKind;
    ev.directoryName = directoryName;
    ev.isShowPopup = isShowPopup;

    
    logdogd::V1_0::implementation::LogdogDaemonIf::callback(&ev, RequestChecker::getLogdogDaemonIf());
}

CollectInfoRequestThread* CollectInfoManagerThread::getCollectInfoRequestThread(
    const int outputKind, const LDD_COLLECTINFO_REQUEST_KIND requestKind) const
{
    return new CollectInfoRequestThread(outputKind, requestKind);
}

int CollectInfoManagerThread::checkScreenCaptureReq(const int outputKind) const
{
    return LogBackupManager::getInstance()->checkScreenCaptureReq(outputKind);
}

bool CollectInfoManagerThread::saveScreenCapture(TransferFileInfo& info,
        const std::string& imageDirName) const
{
    return LogBackupManager::getInstance()->saveScreenCapture(info, imageDirName);
}

bool CollectInfoManagerThread::toShowPopup() const
{
    bool res = false;
    if (VehicleConfigClient::getInstance().isAllLogCollection() ||
            SamFunctionController::getInstance().isSamFunction()) {
        res = true;
    }
    return res;
}

}
}
}
