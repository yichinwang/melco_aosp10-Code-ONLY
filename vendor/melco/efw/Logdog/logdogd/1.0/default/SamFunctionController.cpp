/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include <dlfcn.h>

#include "logdogd.h"
#include "logdogdDefine.h"
#include "LogBackupManager.h"
#include "SamFunctionController.h"
#include "common/LogdogSerialLogWrite.h"
#include "externalif/SAMClientNotifierLogdog.h"

//using com::mitsubishielectric::ahu::samproxylib::SAMSocketListener;
//using com::mitsubishielectric::ahu::samproxylib::isamntfr_t;

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

SamFunctionController* SamFunctionController::m_instance = nullptr;

/**
 * Constructor
 */
SamFunctionController::SamFunctionController()
    : m_extMemExportHandle(nullptr),
      m_pExtMemLogBackup(nullptr),
      m_pExtMemFile(nullptr),
      m_pExtMemLogKind(nullptr)//,
//      m_samListener(nullptr)
{
}

/**
 * Destructor
 */
SamFunctionController::~SamFunctionController()
{
}

/**
 * Getting instance.
 * @return SamFunctionController object
 */
SamFunctionController& SamFunctionController::getInstance()
{
    if(m_instance == nullptr)
    {
        m_instance = new SamFunctionController();
    }

    return *m_instance;
}

void SamFunctionController::initialize()
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

#ifdef LDD_SAM_ON
    LDD_INFO_LOG("[%s(%d)] SAM socket listener start.", __FUNCTION__, __LINE__);

    
/*    m_samListener = new SAMSocketListener(isamntfr_t(new SAMClientNotifierLogdog()));
    if (m_samListener)
    {
        m_samListener->start();
    }*/
#else  
#ifdef LDD_DEBUGAUTH_ON
    std::vector<int> samFunction; // disabled by default
#else
    std::vector<int> samFunction{LDD_SAM_FUNCTION_GETALLLOG, LDD_SAM_FUNCTION_USBMOVE}; // enabled by default
#endif
    extMemExportEnable(samFunction);
#endif  

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

void SamFunctionController::terminate()
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    
    closeExtMemLibrary();

    
/*    if (m_samListener)
    {
        m_samListener->stop();
        delete m_samListener;
        m_samListener = nullptr;
    }*/

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

bool SamFunctionController::isSamFunction()
{
    return ((m_extMemExportHandle != nullptr) ? true : false);
}

void SamFunctionController::closeExtMemLibrary()
{
    
    if (m_extMemExportHandle)
    {
        dlclose(m_extMemExportHandle);
        LDD_INFO_LOG("[%s(%d)] Close external memory library.", __FUNCTION__, __LINE__);
        m_extMemExportHandle = nullptr;
    }

    
    clearExtMemSymbol();
}

void SamFunctionController::clearExtMemSymbol()
{
    
    m_pExtMemLogBackup = nullptr;
    m_pExtMemFile = nullptr;
    m_pExtMemLogKind = nullptr;
}

int SamFunctionController::judgeIncludeAllLog()
{
    int ret = LDD_COLLECT_LOG_SYSTEM;

    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    if (m_pExtMemLogKind != nullptr)
    {
        ret = (*m_pExtMemLogKind)();
        LDD_INFO_LOG("[%s(%d)] Collect %s logs.", __FUNCTION__, __LINE__, (ret == LDD_COLLECT_LOG_ALL) ? "all" : "some");
    }
    else
    {
        LDD_INFO_LOG("[%s(%d)] Collect some logs.(LogKind symbol is not loaded)", __FUNCTION__, __LINE__);
    }

    LDD_DEBUG_LOG("[%s(%d)] end(%d).", __FUNCTION__, __LINE__, ret);
    return ret;
}

void SamFunctionController::extMemExportEnable(const std::vector<int> samFunction)
{
    std::lock_guard<std::mutex> lock(lib_mtx);

    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    
    LogdogSerialLogWrite::outputSamFunctionChange(samFunction);

    int samFunctionNum = static_cast<int>(samFunction.size());
    LDD_INFO_LOG("[%s(%d)] SAM Function(num:%d).", __FUNCTION__, __LINE__, samFunctionNum);
    if (samFunctionNum == 0)
    {
        
        closeExtMemLibrary();
    }
    else
    {
        if (m_extMemExportHandle == nullptr)
        {
            m_extMemExportHandle = dlopen(LDD_EXPORT_LIB_FEATURED.c_str(), RTLD_LOCAL | RTLD_LAZY);
            if (m_extMemExportHandle != nullptr)
            {
                LDD_INFO_LOG("[%s(%d)] Success to open external memory library.", __FUNCTION__, __LINE__);
            }
            else
            {
                LDD_ERROR_LOG("[%s(%d)] Failed to open external memory library(%s).", __FUNCTION__, __LINE__, dlerror());
            }
        }
        else
        {
            LDD_ERROR_LOG("[%s(%d)] Library already loaded.", __FUNCTION__, __LINE__);

            
            clearExtMemSymbol();

        }

        if (m_extMemExportHandle != nullptr)
        {
            for (int index = 0 ; index < samFunctionNum ; index++)
            {
                if (samFunction[index] == LDD_SAM_FUNCTION_GETALLLOG)
                {
                    LDD_INFO_LOG("[%s(%d)] Load getAllLogFiles symbol.", __FUNCTION__, __LINE__);

                    
                    m_pExtMemLogKind = (int (*)())dlsym(m_extMemExportHandle, "getAllLogFiles");
                }
                else if (samFunction[index] == LDD_SAM_FUNCTION_GETSYSTEMLOG)
                {
                    LDD_INFO_LOG("[%s(%d)] Load getSystemLogFiles symbol.", __FUNCTION__, __LINE__);

                    
                    m_pExtMemLogKind = (int (*)())dlsym(m_extMemExportHandle, "getSystemLogFiles");
                }
                else if (samFunction[index] == LDD_SAM_FUNCTION_USBMOVE)
                {
                    LDD_INFO_LOG("[%s(%d)] Load USB move symbol.", __FUNCTION__, __LINE__);

                    
                    void (*pCancelCallback)(std::function<bool(void)>) = nullptr;
                    pCancelCallback = (void (*)(std::function<bool(void)>))dlsym(m_extMemExportHandle, "addIsBackupCancelCallback");

                    if (pCancelCallback != nullptr)
                    {
                        (*pCancelCallback)(std::bind(&SamFunctionController::isBackupCancel, this)); 
                    }

                    
                    void (*pSerialNumberCallback)(std::function<std::string(void)>) = nullptr;
                    pSerialNumberCallback = (void (*)(std::function<std::string(void)>))dlsym(m_extMemExportHandle, "addGetSerialNumberCallback");

                    if (pSerialNumberCallback != nullptr)
                    {
                        (*pSerialNumberCallback)(std::bind(&SamFunctionController::getSerialNumberParamValue, this)); 
                    }


                    m_pExtMemLogBackup = (bool (*)(std::string, std::string, bool))dlsym(m_extMemExportHandle, "exportLogBackupExecute");

                    m_pExtMemFile = (bool (*)(std::string, std::string, bool))dlsym(m_extMemExportHandle, "exportFileExecute");
                }
            }
        }
    }

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

bool SamFunctionController::extMemLogBackupExecute(std::string srcPath, std::string dstPath, bool isCopy)
{
    bool result = true;

    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    std::lock_guard<std::mutex> lock(lib_mtx);

    if (m_pExtMemLogBackup != nullptr)
    {
        
        result = (*m_pExtMemLogBackup)(srcPath, dstPath, isCopy);

        if (result == false)
        {
            LDD_ERROR_LOG("[%s(%d)] Backup to external memory failed!", __FUNCTION__, __LINE__);
        }
    }
    else
    {
        LDD_ERROR_LOG("[%s(%d)] External memory library was not loaded.", __FUNCTION__, __LINE__);
        result = false;
    }

    LDD_INFO_LOG("[%s(%d)] Backup to external memory result:%d", __FUNCTION__, __LINE__, result);
    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);

    return result;
}

bool SamFunctionController::extMemFileExecute(std::string srcPath, std::string dstPath, bool isWait)
{
    bool result = true;

    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    std::lock_guard<std::mutex> lock(lib_mtx);

    if (m_pExtMemFile != nullptr)
    {
        
        result = (*m_pExtMemFile)(srcPath, dstPath, isWait);

        if (result == false)
        {
            LDD_ERROR_LOG("[%s(%d)] Backup to external memory failed!", __FUNCTION__, __LINE__);
        }
    }
    else
    {
        LDD_ERROR_LOG("[%s(%d)] External memory library was not loaded!", __FUNCTION__, __LINE__);
        result = false;
    }

    LDD_INFO_LOG("[%s(%d)] Backup to external memory result:%d", __FUNCTION__, __LINE__, result);
    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);

    return result;
}

bool SamFunctionController::isBackupCancel()
{
    return LogBackupManager::getInstance()->isBackupCancel();
}

std::string SamFunctionController::getSerialNumberParamValue()
{
    return LogBackupManager::getInstance()->getSerialNumberParamValue();
}

}
}
}
