/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "tpapploggerd"

#include <dlfcn.h>

#include "tpapplogger.h"
#include "common/CyclicLogWrite.h"
#include "externalif/SAMClientNotifierTPAppLogger.h"
#include "TPAppLoggerManager.h"
#include "SamFunctionController.h"

namespace mitsubishielectric {
namespace ahu {
namespace tpapploggerd {

using namespace com::mitsubishielectric::ahu::dauthlib;

/**
 * Constructor
 */
SamFunctionController::SamFunctionController()
    : m_exportLibHandle(nullptr)
{
}

/**
 * Destructor
 */
SamFunctionController::~SamFunctionController()
{
}

/**
 * Getting instance
 *
 * @return SamFunctionController instance
 */
__attribute__((noinline)) SamFunctionController& SamFunctionController::getInstance()
{
    static SamFunctionController sInstance;
    return sInstance;
}

/**
 * Initialization function
 *
 * @return true: success, false: failure
 */
bool SamFunctionController::initialize()
{
    bool ret = false;

    TLD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

#ifdef TLD_SAM_ON
    // SAM daemon connection
    const SAMClientNotifierTPAppLogger& samNotifier = SAMClientNotifierTPAppLogger::getInstance();
    notifyFunction_t samBinder = nullptr;
    try {
        // coverity[cert_err59_cpp_violation:SUPPRESS]
        // coverity[misra_c_2012_rule_17_7_violation:SUPPRESS]
        samBinder = std::bind(
                &SAMClientNotifierTPAppLogger::notify,
                samNotifier,
                std::placeholders::_1, std::placeholders::_2);
    } catch (const std::length_error& ex) {
        (void)ex;
        TLD_WARN_LOG("[%s(%d)] SAM notifier binding failed: %s.",
            __FUNCTION__, __LINE__, ex.what().c_str());
    }
    IDebugAuthClient *da_clientPtr = samBinder != nullptr ?
        DebugAuthSocketBuilder::createDebugAuthClient(samBinder) : nullptr;
    if (da_clientPtr == nullptr)
    {
        TLD_WARN_LOG("[%s(%d)] SAM socket listener start failed.", __FUNCTION__, __LINE__);
        CyclicLogWrite::LogOutW(LOGID_SAM_SOCKET_LISTENER_START_ERROR);
    }
    else
    {
        m_daClient.reset(std::move(da_clientPtr));

        TLD_INFO_LOG("[%s(%d)] SAM socket listener start.", __FUNCTION__, __LINE__);
        CyclicLogWrite::LogOutI(LOGID_SAM_SOCKET_LISTENER_START);

        try {
            // coverity[cert_err59_cpp_violation:SUPPRESS]
            m_daClient->start();
        } catch (std::bad_alloc&) {
            TLD_WARN_LOG("[%s(%d)] daClient bad_alloc", __FUNCTION__, __LINE__);
        }

        ret = true;
    }
#else  // TLD_SAM_ON
    // When SAM support is disabled, load USB export library at startup
    std::vector<int> samFunction{TLD_SAM_FUNCTION_USBEXPORT};
    exportLogEnable(samFunction);

    ret = true;
#endif  // TLD_SAM_ON

    TLD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);

    return ret;
}

/**
 * Terminate function
 *
 * @return void
 */
void SamFunctionController::terminate()
{
    TLD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    // Library unload
    closeExportLibrary();

    TLD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

/**
 * Check SAM function validity
 *
 * @return true: enable, false: disable
 */
bool SamFunctionController::isSamFunction() const
{
    return ((m_exportLibHandle != nullptr) ? true : false);
}

/**
 * Close export library
 *
 * @return void
 */
void SamFunctionController::closeExportLibrary()
{
    // Library unload
    if (m_exportLibHandle)
    {
        dlclose(m_exportLibHandle);
        TLD_INFO_LOG("[%s(%d)] Close external memory library.", __FUNCTION__, __LINE__);
        CyclicLogWrite::LogOutI(LOGID_EXPORT_LIBRARY_CLOSE);
        m_exportLibHandle = nullptr;
    }
}

/**
 * Export library activation processing
 *
 * @param[in] samFunction - SAM function list
 * @return void
 */
void SamFunctionController::exportLogEnable(const std::vector<int>& samFunction)
{
    std::lock_guard<std::mutex> lock(lib_mtx);

    TLD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    int samFunctionNum = static_cast<int>(samFunction.size());
    TLD_INFO_LOG("[%s(%d)] SAM Function(num:%d).", __FUNCTION__, __LINE__, samFunctionNum);
    CyclicLogWrite::LogOutI(LOGID_EXPORT_LIBRARY_ENABLE, {samFunctionNum});
    if (samFunctionNum == 0)
    {
        // Library unload
        closeExportLibrary();
    }
    else
    {
        if (m_exportLibHandle == nullptr)
        {
            m_exportLibHandle = dlopen(TLD_EXPORT_LIB_FEATURED.c_str(), RTLD_LOCAL | RTLD_LAZY);
            if (m_exportLibHandle != nullptr)
            {
                TLD_INFO_LOG("[%s(%d)] Success to open external memory library.", __FUNCTION__, __LINE__);
                CyclicLogWrite::LogOutI(LOGID_EXPORT_LIBRARY_OPEN);
            }
            else
            {
                TLD_WARN_LOG("[%s(%d)] Failed to open external memory library(%s).", __FUNCTION__, __LINE__, dlerror());
                CyclicLogWrite::LogOutW(LOGID_EXPORT_LIBRARY_OPEN_ERROR);
            }
        }
        else
        {
            TLD_INFO_LOG("[%s(%d)] Library already loaded.", __FUNCTION__, __LINE__);
            CyclicLogWrite::LogOutI(LOGID_EXPORT_LIBRARY_ALREADY_LOADED);
        }
    }

    TLD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

/**
 * Output collected log to external device
 *
 * @param[in] dstPath - output destination path
 * @return true: success, false: failure
 */
bool SamFunctionController::exportCollectLog(const std::string& dstPath)
{
    bool result = false;
    bool (*pExecuteExportLog)(std::string);

    TLD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    std::lock_guard<std::mutex> lock(lib_mtx);

    if (m_exportLibHandle != nullptr)
    {
        pExecuteExportLog = (bool (*)(std::string))dlsym(m_exportLibHandle, "executeExportLog");

        if (pExecuteExportLog != nullptr)
        {
            TLD_INFO_LOG("[%s(%d)] Execute export log symbol.", __FUNCTION__, __LINE__);
            CyclicLogWrite::LogOutI(LOGID_EXPORT_LIBRARY_SYMBOL);

            result = (*pExecuteExportLog)(dstPath);

            if (result)
            {
                TLD_INFO_LOG("[%s(%d)] Output to external memory success!", __FUNCTION__, __LINE__);
                CyclicLogWrite::LogOutI(LOGID_EXPORT_LIBRARY_OUTPUT_SUCCESS);
            }
            else
            {
                TLD_WARN_LOG("[%s(%d)] Output to external memory failed!", __FUNCTION__, __LINE__);
                CyclicLogWrite::LogOutW(LOGID_EXPORT_LIBRARY_OUTPUT_FAILED);
            }
        }
        else
        {
            TLD_WARN_LOG("[%s(%d)] Symbol of export to external memory failed!", __FUNCTION__, __LINE__);
            CyclicLogWrite::LogOutW(LOGID_EXPORT_LIBRARY_SYMBOL_ERROR);
        }
    }
    else
    {
        TLD_WARN_LOG("[%s(%d)] External memory library was not loaded.", __FUNCTION__, __LINE__);
        CyclicLogWrite::LogOutW(LOGID_EXPORT_LIBRARY_NOT_LOADED);
    }

    TLD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);

    return result;
}

} // namespace tpapploggerd
} // namespace ahu
} // namespace mitsubishielectric
