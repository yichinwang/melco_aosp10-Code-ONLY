/*!
 * Copyright (c) 2016-2020 Qualcomm Technologies, Inc.
 * All Rights Reserved.
 * Confidential and Proprietary - Qualcomm Technologies, Inc.
 */
#include <stdlib.h>
#include <time.h>
#include <string.h>
#include <errno.h>
#include <stdio.h>

#include "ais_engine.h"
#include "ais_res_mgr.h"
#include "ais_buffer_manager.h"
#include "ais_ife_configurer.h"
#include "ais_input_configurer.h"
#include "ais_csi_configurer.h"
#include "ais_proc_chain.h"
#include "CameraDeviceManager.h"
#include "CameraEventLog.h"

#include "CameraPlatform.h"
#include <CameraInfoTypeWrapper.h>

//////////////////////////////////////////////////////////////////////////////////
/// MACRO DEFINES
//////////////////////////////////////////////////////////////////////////////////
#define AIS_API CAM_API

#define AIS_API_ENTER() AIS_LOG_ENTER(ENGINE, MED, "");
#define AIS_API_ENTER_HNDL(_ctxt_) AIS_LOG_ENTER(ENGINE, MED, "%p", _ctxt_);


#define CHECK_AIS_CTXT_MAGIC(_hndl_) (AIS_CTXT_MAGIC == _hndl_->magic)

#define USR_CTXT_MAGIC 0xA1500000
#define USR_CTXT_MAGIC_MASK 0xFFF00000
#define CHECK_USR_CTXT_MAGIC(_hndl_) (USR_CTXT_MAGIC == (_hndl_ & USR_CTXT_MAGIC_MASK))

#define USR_CTXT_IDX_MASK  0x00007E00
#define USR_CTXT_IDX_SHIFT 9

#define USR_CTXT_RAND_MASK 0x000F81FF

#define USR_IDX_FROM_HNDL(_hndl_) (((_hndl_ & USR_CTXT_IDX_MASK) >> USR_CTXT_IDX_SHIFT) - 1)

#define USR_NEW_HNDL(_idx_) \
(USR_CTXT_MAGIC | \
(rand() & USR_CTXT_RAND_MASK) | \
(USR_CTXT_IDX_MASK & ((_idx_ + 1) << USR_CTXT_IDX_SHIFT)))

#define NANOSEC_TO_SEC 1000000000L

#define USR_CTXT_SET_MASK(_bitmask_, _param_) ((_bitmask_) |= 1 << (_param_))
#define USR_CTXT_CHECK_MASK(_bitmask_, _param_) ((_bitmask_) & (1 << (_param_)))

#define FPS_FRAME_COUNT 330

#define CAMERA_POWER_SUSPEND_DEFAULT CAMERA_POWER_DOWN
#define CAMERA_POWER_RESUME_DEFAULT CAMERA_POWER_UP
//////////////////////////////////////////////////////////////////////////////////
/// FORWARD DECLARE FUNCTIONS
//////////////////////////////////////////////////////////////////////////////////

//////////////////////////////////////////////////////////////////////////////////
/// GLOBAL VARIABLES
//////////////////////////////////////////////////////////////////////////////////
unsigned int old_counter = 0;
unsigned int counter = 0;

//////////////////////////////////////////////////////////////////////////////////
/// FUNCTIONS
//////////////////////////////////////////////////////////////////////////////////


/**
 * Deinitialize
 *
 * @brief Deinitialize AIS Engine & frees resources
 *
 * @return n/a
 */
void AisEngine::Deinitialize(void)
{
    int i;
    CameraResult rc = CAMERA_SUCCESS;

    m_eventHandlerIsExit = TRUE;

    CameraSetSignal(m_delaySuspend);

    for (i = 0; i < NUM_EVENT_HNDLR_POOL; i++)
    {
        CameraSetSignal(m_eventHandlerSignal);
    }

    for (i = 0; i < NUM_EVENT_HNDLR_POOL; i++)
    {
        if (m_eventHandlerThreadId[i])
        {
            CameraJoinThread(m_eventHandlerThreadId[i], NULL);
            CameraReleaseThread(m_eventHandlerThreadId[i]);
            m_eventHandlerThreadId[i] = NULL;
        }
    }

    CameraDestroySignal(m_eventHandlerSignal);
    m_eventHandlerSignal = NULL;

    CameraDestroySignal(m_delaySuspend);
    m_delaySuspend = NULL;

    for (i = 0; i < AIS_ENGINE_QUEUE_MAX; i++)
    {
        if (m_eventQ[i])
        {
            CameraQueueDestroy(m_eventQ[i]);
        }
    }

    rc = CameraPlatformClockEnable();
    if (CAMERA_SUCCESS == rc)
    {
        // Initialize all configurers
        for (i = 0; i < AIS_CONFIGURER_MAX; i++)
        {
            if (m_Configurers[i])
            {
                rc = m_Configurers[i]->Deinit();
                m_Configurers[i] = NULL;
            }
        }
        CameraPlatformClockDisable();
    }
    else
    {
        AIS_LOG(ENGINE, ERROR, "CameraPlatformClockEnable failed before deinit, skip deinit");
    }

    if (m_ResourceManager)
    {
        m_ResourceManager->Deinit();
        m_ResourceManager = NULL;
    }

    if (m_ProcChainManager)
    {
        m_ProcChainManager->Deinit();
        m_ProcChainManager = NULL;
    }

    if (m_DeviceManager)
    {
        m_DeviceManager->Uninitialize();
        m_DeviceManager = NULL;
    }

    CameraDestroyMutex(m_mutex);
    CameraDestroyMutex(m_usrCtxtMapMutex);

    CameraPlatformDeinit();

    m_state = AIS_ENGINE_STATE_UNINITIALIZED;
}

AisEngine::AisEngine()
{
    time_t t;
    srand((unsigned) time(&t));

    m_magic = AIS_CTXT_MAGIC;
    m_state = AIS_ENGINE_STATE_UNINITIALIZED;
    m_clientCount = 0;

    m_mutex = NULL;
    m_delaySuspend = NULL;

    m_isPowerGranular = FALSE;

    m_eventHandlerSignal = NULL;
    std_memset(m_eventHandlerThreadId, 0x0, sizeof(m_eventHandlerThreadId));
    m_eventHandlerIsExit = FALSE;
    std_memset(m_eventQ, 0x0, sizeof(m_eventQ));
    m_usrCtxtMapMutex = NULL;

    std_memset(m_usrCtxtMap, 0x0, sizeof(m_usrCtxtMap));
    m_DeviceManager = NULL;

    m_ResourceManager = NULL;
    m_ProcChainManager = NULL;
    std_memset(m_Configurers, 0x0, sizeof(m_Configurers));
}

AisEngine::~AisEngine()
{

}

CameraResult AisEngine::CameraPowerEventCallback(CameraPowerEventType powerEventId, void* UsrData)
{
    CameraResult rc = CAMERA_SUCCESS;
    AisEngine* pEngine = (AisEngine*) UsrData;

    if (!pEngine)
    {
        AIS_LOG(ENGINE, ERROR, "AisEngine not present");
        return CAMERA_EBADSTATE;
    }

    rc = pEngine->ProcessPowerEvent(powerEventId);

    return rc;
}

CameraResult AisEngine::Initialize(qcarcam_init_t* pInitParams)
{
    CameraResult rc = CAMERA_SUCCESS;
    int i;

    if (TRUE != CameraPlatformInit())
    {
        return CAMERA_EFAILED;
    }

    rc = CameraCreateMutex(&m_mutex);

    if (CAMERA_SUCCESS == rc)
    {
        rc = CameraCreateMutex(&m_usrCtxtMapMutex);
    }

    if (CAMERA_SUCCESS == rc)
    {
        rc = CameraCreateSignal(&m_delaySuspend);
    }

    if (CAMERA_SUCCESS == rc)
    {
        rc = CameraPlatformRegisterPowerCallback(AisEngine::CameraPowerEventCallback, this);
    }

    if (CAMERA_SUCCESS == rc)
    {
        CameraQueueCreateParamType sCreateParams;
        int i;

        /*create buffer done Q*/
        STD_ZEROAT(&sCreateParams);
        sCreateParams.nCapacity = EVENT_QUEUE_MAX_SIZE;
        sCreateParams.nDataSizeInBytes = sizeof(AisEventMsgType);
        sCreateParams.eLockType = CAMERAQUEUE_LOCK_THREAD;
        for (i = 0; i < AIS_ENGINE_QUEUE_MAX; i++)
        {
            rc = CameraQueueCreate(&m_eventQ[i], &sCreateParams);
            AIS_LOG_ON_ERR(ENGINE, rc, "Failed to create event queue: %d", rc);
        }
    }

    if (CAMERA_SUCCESS == rc)
    {
        rc = CameraCreateSignal(&m_eventHandlerSignal);
        AIS_LOG_ON_ERR(ENGINE, rc, "Failed to create signal: %d", rc);
    }

    if (CAMERA_SUCCESS == rc)
    {
        m_eventHandlerIsExit = FALSE;

        for (i = 0; i < NUM_EVENT_HNDLR_POOL; i++)
        {
            char name[64];
            snprintf(name, sizeof(name), "engine_evnt_hndlr_%d", i);

            if (0 !=  CameraCreateThread(CAMERA_THREAD_PRIO_HIGH_REALTIME,
                    0,
                    AisEngine::EventHandler,
                    this,
                    0x8000,
                    name,
                    &m_eventHandlerThreadId[i]))
            {
                AIS_LOG(ENGINE, ERROR, "CameraCreateThread failed");
                rc = CAMERA_EFAILED;
                break;
            }
        }
    }

    if (CAMERA_SUCCESS == rc)
    {
        m_DeviceManager = CameraDeviceManager::CreateInstance();
        if (m_DeviceManager)
        {
            rc = m_DeviceManager->Initialize();
        }
        else
        {
            rc = CAMERA_EFAILED;
        }
    }

    if (CAMERA_SUCCESS == rc)
    {
        m_Configurers[AIS_CONFIGURER_INPUT] = AisInputConfigurer::GetInstance();
        m_Configurers[AIS_CONFIGURER_IFE] = AisIFEConfigurer::GetInstance();
        m_Configurers[AIS_CONFIGURER_CSI] = AisCSIConfigurer::GetInstance();
    }

    // Initialize all configurers
    for (i = 0; i < AIS_CONFIGURER_MAX && CAMERA_SUCCESS == rc; i++)
    {
        CameraLogEvent(CAMERA_ENGINE_EVENT_CONFIGURERS_INIT_START, i, 0);

        if (!m_Configurers[i])
        {
            rc = CAMERA_EFAILED;
        }
        else
        {
            rc = m_Configurers[i]->Init();
        }

        CameraLogEvent(CAMERA_ENGINE_EVENT_CONFIGURERS_INIT_DONE, i, rc);
    }

    // Initialize resource manager
    if (CAMERA_SUCCESS == rc)
    {
        m_ResourceManager = AisResourceManager::GetInstance();
        rc = m_ResourceManager->Init();
    }

    if (CAMERA_SUCCESS == rc)
    {
        m_ProcChainManager = AisProcChainManager::GetInstance();
        rc = m_ProcChainManager->Init();
    }

    if (CAMERA_SUCCESS == rc)
    {
        if (pInitParams && (pInitParams->flags & AIS_INITIALIZE_POWER_INPUT_GRANULAR))
        {
            m_isPowerGranular = TRUE;
        }

        AIS_LOG(ENGINE, HIGH, "m_isPowerGranular %d", m_isPowerGranular);

        if (pInitParams && (pInitParams->flags & AIS_INITIALIZE_DEFER_INPUT_DETECTION))
        {
            m_state = AIS_ENGINE_STATE_DETECTION_PENDING;
        }
        else
        {
            CameraLogEvent(CAMERA_ENGINE_EVENT_INPUT_PROBE, 0, 0);
            rc = AisInputConfigurer::GetInstance()->DetectAll();
            CameraLogEvent(CAMERA_ENGINE_EVENT_INPUT_PROBE_DONE, 0, rc);

            m_state = AIS_ENGINE_STATE_SUSPEND_PENDING;
        }
    }

    if (CAMERA_SUCCESS == rc)
    {
        CameraResetSignal(m_delaySuspend);

        AisEventMsgType sEvent;
        sEvent.eventId = (m_state == AIS_ENGINE_STATE_SUSPEND_PENDING) ?
                AIS_EVENT_DELAYED_SUSPEND : AIS_EVENT_DEFER_INPUT_DETECT;
        rc = QueueEvent(&sEvent);
        //If fail to enqueue event, then suspend right away
        if (CAMERA_SUCCESS != rc)
        {
            AIS_LOG(ENGINE, ERROR, "Failed (%d) to enqueue delayed suspend. Will suspend right away", rc);
            rc = PowerSuspend(CAMERA_POWER_SUSPEND_DEFAULT);
        }
    }

    if (CAMERA_SUCCESS == rc)
    {
        CameraLogEvent(CAMERA_ENGINE_EVENT_INITIALIZE_DONE, 0, 0);
    }
    else
    {
        /*clean up on error*/
        Deinitialize();
    }

    return rc;
}

/**
 * ais_initialize
 *
 * @brief Initialize AIS context, modules & resources
 *
 * @return CameraResult
 */
CameraResult AisEngine::ais_initialize(qcarcam_init_t* p_init_params)
{
    return Initialize(p_init_params);
}

/**
 * ais_uninitialize
 *
 * @brief Uninitialize AIS context, modules & resources
 *
 * @return CameraResult
 */
CameraResult AisEngine::ais_uninitialize(void)
{
    CameraResult rc = CAMERA_SUCCESS;

    if (AIS_ENGINE_STATE_UNINITIALIZED != m_state)
    {
        int i;
        for (i = 0; i<MAX_USR_CONTEXTS; i++)
        {
            if (m_usrCtxtMap[i].in_use)
            {
                (void)ais_close((qcarcam_hndl_t)(m_usrCtxtMap[i].phndl));
            }
        }

        Deinitialize();
    }
    else
    {
        AIS_LOG(ENGINE, ERROR, "Engine already uninitialized, should not happen");
        rc = CAMERA_EBADSTATE;
    }

    DestroyInstance();

    return rc;
}

CameraResult AisEngine::ProcessPowerEvent(CameraPowerEventType powerEventId)
{
    CameraResult rc = CAMERA_SUCCESS;

    if (powerEventId == CAMERA_POWER_SUSPEND || powerEventId == CAMERA_POWER_DOWN)
    {
        Lock();
        if (m_clientCount)
        {
            Unlock();
            AIS_LOG(ENGINE, ERROR, "Active clients present, m_clientCount: %d", m_clientCount);
            return CAMERA_EBADSTATE;
        }
        Unlock();
        rc = PowerSuspend(powerEventId);
        AIS_LOG(ENGINE, HIGH, "PowerSuspend - S2R or Hibernation suspend with rc = %d", rc);
    }
    else
    {
        Lock();
        if (m_clientCount)
        {
            Unlock();
            AIS_LOG(ENGINE, ERROR, "Active clients already present, m_clientCount: %d", m_clientCount);
            return CAMERA_EBADSTATE;
        }
        Unlock();
        rc = PowerResume(powerEventId);
        AIS_LOG(ENGINE, HIGH, "PowerResume - S2R or Hibernation restore with rc = %d", rc);
    }

    return rc;
}

/**
 * PowerSuspend
 *
 * @brief Goes into low power mode
 *
 * @return CameraResult
 */
CameraResult AisEngine::PowerSuspend(CameraPowerEventType powerEventId)
{
    CameraResult rc = CAMERA_SUCCESS;
    int i;
    enum CameraType cameraType = getCameraType();

    CameraLogEvent(CAMERA_ENGINE_EVENT_POWER_SUSPEND_START, 0, 0);

    for (i = 0; i < AIS_CONFIGURER_MAX && CAMERA_SUCCESS == rc; i++)
    {
        rc = m_Configurers[i]->PowerSuspend(NULL, FALSE, powerEventId);
        if (cameraType == CT_NOCAM)
        {
            rc = CAMERA_SUCCESS;
        }
    }

    rc = CameraSensorI2C_PowerDown();

    rc = CameraPlatformClockDisable();

    rc = CAMERA_SUCCESS;

    CameraLogEvent(CAMERA_ENGINE_EVENT_POWER_SUSPEND_DONE, 0, rc);

    m_state = AIS_ENGINE_STATE_SUSPEND;

    return rc;
}

/**
 * PowerResume
 *
 * @brief Power back up
 *
 * @return CameraResult
 */
CameraResult AisEngine::PowerResume(CameraPowerEventType powerEventId)
{
    CameraResult rc = CAMERA_SUCCESS;
    int i = 0;

    CameraLogEvent(CAMERA_ENGINE_EVENT_POWER_RESUME_START, 0, 0);

    rc = CameraPlatformClockEnable();

    (void)CameraSensorI2C_PowerUp();

    if (!m_isPowerGranular)
    {
        for (i = 0; i < AIS_CONFIGURER_MAX && CAMERA_SUCCESS == rc; i++)
        {
            rc = m_Configurers[i]->PowerResume(NULL, m_isPowerGranular, powerEventId);
        }
    }

    CameraLogEvent(CAMERA_ENGINE_EVENT_POWER_RESUME_DONE, 0, rc);

    m_state = AIS_ENGINE_STATE_READY;

    return rc;
}

/**
 * AssignNewHndl
 *
 * @brief Assigns handle to new user context ptr
 *        Finds free slot in handle to usr_ctxt mapping table and
 *        creates new handle for user context using available index
 *
 * @param AisUsrCtxt
 *
 * @return uintptr_t - new handle
 */
uintptr_t AisEngine::AssignNewHndl(AisUsrCtxt* usr_ctxt)
{
    uintptr_t hndl = 0;
    uint32 idx;

    CameraLockMutex(m_usrCtxtMapMutex);

    for (idx = 0; idx < MAX_USR_CONTEXTS; idx++)
    {
        if (!m_usrCtxtMap[idx].in_use)
        {
            m_usrCtxtMap[idx].in_use = AIS_USR_CTXT_MAP_USED;
            m_usrCtxtMap[idx].usr_ctxt = usr_ctxt;
            m_usrCtxtMap[idx].phndl = USR_NEW_HNDL(idx);
            usr_ctxt->m_mapIdx = idx;
            hndl = m_usrCtxtMap[idx].phndl;
            break;
        }
    }

    CameraUnlockMutex(m_usrCtxtMapMutex);

    if (idx == MAX_USR_CONTEXTS)
    {
        AIS_LOG(ENGINE, ERROR, "Exceed Max number of contexts (%d)", MAX_USR_CONTEXTS);
    }

    return hndl;
}

/**
 * ReleaseHndl
 *
 * @brief Frees index in mapping table used by user_hndl
 *
 * @note: user_hndl is assumed to be validated through GetUsrCtxt
 *
 * @param user_hndl
 *
 * @return n/a
 */
void AisEngine::ReleaseHndl(void* user_hndl)
{
    uint32 idx;
    uintptr_t hndl = (uintptr_t)user_hndl;

    idx = USR_IDX_FROM_HNDL(hndl);

    if (idx < MAX_USR_CONTEXTS)
    {
        AisUsrCtxt* usr_ctxt = NULL;

        CameraLockMutex(m_usrCtxtMapMutex);

        m_usrCtxtMap[idx].refcount--;

        if (0 == m_usrCtxtMap[idx].refcount)
        {
            usr_ctxt = (AisUsrCtxt*)m_usrCtxtMap[idx].usr_ctxt;
            memset(&m_usrCtxtMap[idx], 0x0, sizeof(m_usrCtxtMap[idx]));
        }
        else
        {
            m_usrCtxtMap[idx].in_use = AIS_USR_CTXT_MAP_DESTROY;
        }

        CameraUnlockMutex(m_usrCtxtMapMutex);

        if (usr_ctxt)
        {
            AisUsrCtxt::DestroyUsrCtxt(usr_ctxt);
        }
    }
}

/**
 * GetUsrCtxt
 *
 * @brief Get user context pointer from handle
 *
 * @param user_hndl
 *
 * @return AisUsrCtxt*  - NULL if fail
 */
AisUsrCtxt* AisEngine::GetUsrCtxt(void* user_hndl)
{
    uint32 idx;
    uintptr_t hndl = (uintptr_t)user_hndl;

    if (!CHECK_USR_CTXT_MAGIC(hndl))
    {
        AIS_LOG(ENGINE, ERROR, "invalid hndl ptr %p", hndl);
        return NULL;
    }

    idx = USR_IDX_FROM_HNDL(hndl);

    CameraLockMutex(m_usrCtxtMapMutex);
    if(idx < MAX_USR_CONTEXTS &&
       hndl == m_usrCtxtMap[idx].phndl &&
       m_usrCtxtMap[idx].in_use)
    {
        m_usrCtxtMap[idx].refcount++;
        CameraUnlockMutex(m_usrCtxtMapMutex);
        return (AisUsrCtxt*)m_usrCtxtMap[idx].usr_ctxt;
    }
    else
    {
        AIS_LOG(ENGINE, ERROR, "invalid hndl ptr %p", hndl);
    }

    CameraUnlockMutex(m_usrCtxtMapMutex);

    return NULL;
}

/**
 * PutUsrCtxt
 *
 * @brief relinquishes user ctxt
 *
 * @param usr_ctxt
 *
 * @return none
 */
void AisEngine::PutUsrCtxt(AisUsrCtxt* usr_ctxt)
{
    RelinquishUsrCtxt(usr_ctxt->m_mapIdx);
}

/**
 * AcquireUsrCtxt
 *
 * @brief Increments refcount of usr_ctxt handle if handle is in use
 *
 * @param idx
 *
 * @return AisUsrCtxt*  - NULL if fail
 */
AisUsrCtxt* AisEngine::AcquireUsrCtxt(unsigned int idx)
{
    if (idx < MAX_USR_CONTEXTS)
    {
        CameraLockMutex(m_usrCtxtMapMutex);
        if(AIS_USR_CTXT_MAP_USED == m_usrCtxtMap[idx].in_use)
        {
            m_usrCtxtMap[idx].refcount++;
            CameraUnlockMutex(m_usrCtxtMapMutex);

            return (AisUsrCtxt*)m_usrCtxtMap[idx].usr_ctxt;
        }
        CameraUnlockMutex(m_usrCtxtMapMutex);
    }

    return NULL;
}

/**
 * RelinquishUsrCtxt
 *
 * @brief Decrement refcount and cleanup if handle is being closed and last user
 *
 * @param idx
 *
 * @return none
 */
void AisEngine::RelinquishUsrCtxt(unsigned int idx)
{
    if (idx < MAX_USR_CONTEXTS)
    {
        AisUsrCtxt* usr_ctxt = NULL;

        CameraLockMutex(m_usrCtxtMapMutex);

        if (AIS_USR_CTXT_MAP_UNUSED != m_usrCtxtMap[idx].in_use)
        {
            m_usrCtxtMap[idx].refcount--;

            if (AIS_USR_CTXT_MAP_DESTROY == m_usrCtxtMap[idx].in_use &&
                !m_usrCtxtMap[idx].refcount)
            {
                m_usrCtxtMap[idx].in_use = AIS_USR_CTXT_MAP_UNUSED;
                usr_ctxt = (AisUsrCtxt*)m_usrCtxtMap[idx].usr_ctxt;
                m_usrCtxtMap[idx].usr_ctxt = NULL;
            }
        }

        CameraUnlockMutex(m_usrCtxtMapMutex);

        if (usr_ctxt)
        {
            AisUsrCtxt::DestroyUsrCtxt(usr_ctxt);
        }
    }
}

/**
 * IsInputAvailable
 *
 * @brief Checks the qcarcam input id is valid & available
 *
 * @param desc
 *
 * @return boolean - TRUE if valid
 */
boolean AisEngine::IsInputAvailable(qcarcam_input_desc_t desc)
{
    return (CAMERA_SUCCESS == AisInputConfigurer::GetInstance()->IsInputAvailable(desc));
}

/**
 * InitMutex
 *
 * @brief Initialize user context mutexes
 *
 * @param usr_ctxt
 *
 * @return CameraResult
 */
CameraResult AisUsrCtxt::InitMutex(void)
{
    CameraResult rc;
    pthread_condattr_t attr;

    rc = CameraCreateMutex(&m_mutex);
    if (CAMERA_SUCCESS == rc)
    {
        if (EOK != (rc = pthread_condattr_init(&attr)))
        {
            AIS_LOG(ENGINE, ERROR, "pthread_cond_attr_init failed: %s", strerror(rc));
        }
        else
        {
#ifndef __INTEGRITY
            if (EOK != (rc = pthread_condattr_setclock(&attr, CLOCK_MONOTONIC)))
            {
                AIS_LOG(ENGINE, ERROR, "pthread_cond_attr_setclock failed: %s", strerror(rc));
            }
#endif
            if (EOK != (rc = pthread_cond_init(&m_bufferDoneQCond, &attr)))
            {
                AIS_LOG(ENGINE, ERROR, "pthread_cond_init(cond_buffer_done_q) failed: %s", strerror(rc));
            }
            else if (EOK != (rc = pthread_mutex_init(&m_bufferDoneQMutex, 0)))
            {
                pthread_cond_destroy(&m_bufferDoneQCond);
            }

            // clean up - ignore non-fatal error
            int rc1 = EOK;
            if (EOK != (rc1 = pthread_condattr_destroy(&attr)))
            {
                AIS_LOG(ENGINE, ERROR, "pthread_condattr_destroy() failed: %s", strerror(rc1));
            }
        }

        if (CAMERA_SUCCESS != rc)
        {
            CameraDestroyMutex(m_mutex);
        }
    }
    return ERRNO_TO_RESULT(rc);
}

/**
 * DeinitMutex
 *
 * @brief Deinitialize user context mutexes
 *
 * @param usr_ctxt
 *
 * @return CameraResult
 */
CameraResult AisUsrCtxt::DeinitMutex(void)
{
    int rc = EOK;
    int tmprc;

    rc = pthread_cond_destroy(&m_bufferDoneQCond);
    tmprc = pthread_mutex_destroy(&m_bufferDoneQMutex);
    if (EOK == rc) {rc = tmprc;}

    CameraDestroyMutex(m_mutex);

    return ERRNO_TO_RESULT(rc);
}

/**
 * InitUserBufferLists
 *
 * @brief Initializes user buffer lists (i.e. INPUT and OUTPUT list)
 *
 * @return CameraResult
 */
CameraResult AisUsrCtxt::InitUserBufferLists(void)
{
    CameraResult rc = CAMERA_EFAILED;
    uint32 idx;

    for (idx = AIS_BUFLIST_OUTPUT_USR; idx <= AIS_BUFLIST_LAST_USR; idx++)
    {
        m_bufferList[idx] = AisBufferList::Create((AisBuflistIdType)idx, QCARCAM_MAX_NUM_BUFFERS);
        if (!m_bufferList[idx])
        {
            rc = CAMERA_ENOMEMORY;
            break;
        }
    }

    return rc;
}

/**
 * InitBufferLists
 *
 * @brief Initializes buffer lists from buffer list definition
 *
 * @param pBuflistDef
 *
 * @return CameraResult
 */
CameraResult AisUsrCtxt::InitBufferLists(AisBuflistDefType* pBuflistDef)
{
    CameraResult rc = CAMERA_EFAILED;

    if (m_bufferList[pBuflistDef->id] && pBuflistDef->id > AIS_BUFLIST_LAST_USR)
    {
        AIS_LOG(ENGINE, ERROR, "internal buffer list %d already allocated!", pBuflistDef->id);
    }
    else
    {
        if (pBuflistDef->id <= AIS_BUFLIST_LAST_USR)
        {
            if (!m_bufferList[pBuflistDef->id])
            {
                AIS_LOG(ENGINE, ERROR, "user buffer list %d not allocated!", pBuflistDef->id);
                return rc;
            }

            AisBufferList* pBufferList = m_bufferList[pBuflistDef->id];
            pBufferList->m_maxBuffers = pBuflistDef->allocParams.maxBuffers;
            pBufferList->Init(pBuflistDef->GetBuf, pBuflistDef->PutBuf, pBuflistDef->AllocBuf);

            rc = CAMERA_SUCCESS;
        }
        else
        {
            m_bufferList[pBuflistDef->id] = AisBufferList::Create(pBuflistDef->id, pBuflistDef->allocParams.maxBuffers);
            if (m_bufferList[pBuflistDef->id])
            {
                AisBufferList* pBufferList = m_bufferList[pBuflistDef->id];
                pBufferList->Init(pBuflistDef->GetBuf, pBuflistDef->PutBuf, pBuflistDef->AllocBuf);

                rc = CAMERA_SUCCESS;
            }
        }
    }

    return rc;
}

/**
 * FreeUserBufferLists
 *
 * @brief Free user buffer lists. Unmaps buffers that are mapped
 *
 * @return CameraResult
 */
CameraResult AisUsrCtxt::FreeUserBufferLists(void)
{
    uint32 i;

    for (i = 0; i <= AIS_BUFLIST_LAST_USR; i++)
    {
        if (m_bufferList[i])
        {
            (void)AisBufferManager::UnmapBuffers(m_bufferList[i]);

            m_bufferList[i]->Destroy();
            m_bufferList[i] = NULL;
        }
    }

    return CAMERA_SUCCESS;
}

/**
 * FreeBufferLists
 *
 * @brief Free internal buffer lists. Frees and Unmaps buffers.
 *
 * @return CameraResult
 */
CameraResult AisUsrCtxt::FreeInternalBufferLists(void)
{
    uint32 i;

    for (i = (AIS_BUFLIST_LAST_USR+1); i < AIS_BUFLIST_MAX; i++)
    {
        if (m_bufferList[i])
        {
            uint32 j;

            for (j = 0; j < m_bufferList[i]->m_nBuffers; j++)
            {
                CameraBufferFree(&m_bufferList[i]->m_pBuffers[j]);
            }

            m_bufferList[i]->Destroy();
            m_bufferList[i] = NULL;
        }
    }

    return CAMERA_SUCCESS;
}

CameraResult AisUsrCtxt::InitOperationMode(void)
{
    CameraResult rc;

    m_numStreams = AisInputConfigurer::GetInstance()-> GetInputNumStreams(m_inputId);

    rc = AisInputConfigurer::GetInstance()->GetParam(this, AIS_INPUT_CTRL_INPUT_INTERF, NULL);

    if (CAMERA_SUCCESS == rc)
    {
        rc = InitUserBufferLists();
    }

    return rc;
}

/**
 * CreateUsrCtxt
 *
 * @brief Create new user context
 *
 * @param input_id - qcarcam input id
 *
 * @return AisUsrCtxt* - NULL if fail
 */
AisUsrCtxt* AisUsrCtxt::CreateUsrCtxt(qcarcam_input_desc_t input_id)
{
    AisUsrCtxt* pUsrCtxt = new AisUsrCtxt;

    if (pUsrCtxt)
    {
        CameraResult result = CAMERA_SUCCESS;
        CameraQueueCreateParamType sCreateParams = {};

        pUsrCtxt->m_magic = USR_CTXT_MAGIC;

        /*create buffer done Q*/
        sCreateParams.nCapacity = QCARCAM_MAX_NUM_BUFFERS;
        sCreateParams.nDataSizeInBytes = sizeof(qcarcam_frame_info_t);
        sCreateParams.eLockType = CAMERAQUEUE_LOCK_THREAD;
        result = CameraQueueCreate(&pUsrCtxt->m_bufferDoneQ, &sCreateParams);

        if(result == CAMERA_SUCCESS)
        {
            result = pUsrCtxt->InitMutex();
        }

        if (result == CAMERA_SUCCESS)
        {
            pUsrCtxt->m_inputId = input_id;

            result = pUsrCtxt->InitOperationMode();

            pUsrCtxt->m_usrSettings.n_latency_max = 1;
            pUsrCtxt->m_usrSettings.n_latency_reduce_rate = 1;
        }
        else
        {
            AIS_LOG(ENGINE, ERROR, "Failed to create user context %d", result);
            delete pUsrCtxt;
            pUsrCtxt = NULL;
        }
    }
    else
    {
        AIS_LOG(ENGINE, ERROR, "Failed to allocate handle");
    }

    return pUsrCtxt;
}

/**
 * DestroyUsrCtxt
 *
 * @brief Destroy user context
 *
 * @param usr_ctxt
 *
 * @return n/a
 */
void AisUsrCtxt::DestroyUsrCtxt(AisUsrCtxt* pUsrCtxt)
{
    CameraResult result;

    AIS_LOG(ENGINE, HIGH, "%p", pUsrCtxt);

    if (pUsrCtxt)
    {
        pUsrCtxt->FreeInternalBufferLists();

        pUsrCtxt->FreeUserBufferLists();

        result = CameraQueueDestroy(pUsrCtxt->m_bufferDoneQ);
        AIS_LOG_ON_ERR(ENGINE, (CAMERA_SUCCESS != result), " CameraQueueDestroy Failed usrctx %p result=%d", pUsrCtxt, result);

        pUsrCtxt->DeinitMutex();
        AIS_LOG_ON_ERR(ENGINE, (CAMERA_SUCCESS != result), " deinit_cond_mutex Failed usrctx %p result=%d", pUsrCtxt, result);

        delete pUsrCtxt;
    }
}

/**
 * InjectionStart
 *
 * @brief Submits new postprocessing job for input buffer
 *
 * @param pUsrCtxt
 * @param idx  -  input buffer index ready to inject
 *
 * @return CameraResult
 */
CameraResult AisEngine::InjectionStart(AisUsrCtxt* pUsrCtxt, uint32 idx)
{
    CameraResult rc;

    AIS_LOG(ENGINE, LOW, "InjectionStart %d", idx);

    rc = pUsrCtxt->m_bufferList[AIS_BUFLIST_INPUT_USR]->PutBuf(pUsrCtxt, pUsrCtxt->m_bufferList[AIS_BUFLIST_INPUT_USR], idx);

    if (CAMERA_SUCCESS == rc)
    {
        AisEventMsgType sEvent = {};

        sEvent.eventId = AIS_EVENT_PPROC_JOB;
        sEvent.payload.pprocJob.pUsrCtxt = pUsrCtxt;
        sEvent.payload.pprocJob.current_hop = 0;
        sEvent.payload.pprocJob.bufInIdx = idx;
        sEvent.payload.pprocJob.frameInfo.seq_no = 1;
        CameraGetTime((uint64*)&sEvent.payload.pprocJob.frameInfo.timestamp);

        //acquire user context for pprocJob. Completion of pprocJob will release context
        AcquireUsrCtxt(pUsrCtxt->m_mapIdx);
        QueueEvent(&sEvent);
    }

    return rc;
}

/**
 * AisUsrCtxt::Reserve
 *
 * @brief Reserve HW pipeline resources for user context
 *
 * @param usr_ctxt
 *
 * @return CameraResult
 */
CameraResult AisUsrCtxt::Reserve(void)
{
    CameraResult rc = CAMERA_SUCCESS;

    AIS_LOG(ENGINE, HIGH, "m_state %d", m_state);


    if (AIS_USR_STATE_OPENED == m_state)
    {
        //Get proc chain and initialize buffer lists
        rc = AisProcChainManager::GetInstance()->GetProcChain(this);
        if (CAMERA_SUCCESS == rc)
        {
            uint32 i;
            for (i = 0; i < m_pProcChainDef->nBuflist; i++)
            {
                rc = InitBufferLists(&m_pProcChainDef->pBufferlistDef[i]);
            }
        }

        if (CAMERA_SUCCESS == rc)
        {
            rc = AisResourceManager::GetInstance()->Reserve(this);
        }

        if (CAMERA_SUCCESS == rc)
        {
            m_state = AIS_USR_STATE_RESERVED;
        }
        else
        {
            FreeInternalBufferLists();
            m_pProcChainDef = NULL;
        }
    }
    return rc;
}

/**
 * AisUsrCtxt::Release
 *
 * @brief Release HW pipeline resources for user context
 *
 * @param usr_ctxt
 *
 * @return CameraResult
 */
CameraResult AisUsrCtxt::Release(void)
{
    CameraResult rc = CAMERA_SUCCESS;

    if (AIS_USR_STATE_RESERVED == m_state)
    {
        m_state = AIS_USR_STATE_OPENED;

        //release then free buffer lists
        rc = AisResourceManager::GetInstance()->Release(this);

        FreeInternalBufferLists();

        m_pProcChainDef = NULL;
    }

    return rc;
}

///////////////////////////////////////////////////////////////////////////////
/// PowerResumeForStart
///
/// @brief PowerResume in ais_start
///
/// @param pUsrCtxt       Handle of input
///
/// @return CameraResult
///////////////////////////////////////////////////////////////////////////////
CameraResult AisEngine:: PowerResumeForStart(AisUsrCtxt* pUsrCtxt)
{
    int i,rc = 0;

    ais_configurer_type_t config_seq[AIS_CONFIGURER_MAX] =
                    {AIS_CONFIGURER_INPUT, AIS_CONFIGURER_CSI, AIS_CONFIGURER_IFE};

    for (i = 0; i < AIS_CONFIGURER_MAX; i++)
    {
            if (m_isPowerGranular)
            {
                CameraLogEvent(CAMERA_ENGINE_EVENT_POWER_RESUME_START, config_seq[i], 0);
                rc = m_Configurers[config_seq[i]]->PowerResume(pUsrCtxt, m_isPowerGranular, CAMERA_POWER_RESUME_DEFAULT);
                CameraLogEvent(CAMERA_ENGINE_EVENT_POWER_RESUME_DONE, config_seq[i], 0);
                if (CAMERA_SUCCESS != rc)
                {
                    break;
                }
            }
    }

    return rc;
}

///////////////////////////////////////////////////////////////////////////////
/// PowerSuspendForStop
///
/// @brief PowerSuspend in ais_stop
///
/// @param pUsrCtxt
///
/// @return CameraResult
///////////////////////////////////////////////////////////////////////////////
CameraResult AisEngine::PowerSuspendForStop(AisUsrCtxt* pUsrCtxt)
{
    int i,rc = 0;

    ais_configurer_type_t stop_seq[AIS_CONFIGURER_MAX] =
        {AIS_CONFIGURER_INPUT, AIS_CONFIGURER_CSI, AIS_CONFIGURER_IFE};

    for (i = 0; i < AIS_CONFIGURER_MAX; i++)
    {
            if (m_isPowerGranular)
            {
                CameraLogEvent(CAMERA_ENGINE_EVENT_POWER_SUSPEND_START, stop_seq[i], 0);
                rc = m_Configurers[stop_seq[i]]->PowerSuspend(pUsrCtxt, m_isPowerGranular, CAMERA_POWER_SUSPEND_DEFAULT);
                CameraLogEvent(CAMERA_ENGINE_EVENT_POWER_SUSPEND_DONE, stop_seq[i], 0);
                if (rc != CAMERA_SUCCESS)
                {
                    break;
                }
            }
    }

    return rc;
}

/**
 * AisUsrCtxt::Start
 *
 * @brief Start HW pipeline resources for user context
 *
 * @param usr_ctxt
 *
 * @return CameraResult
 */
CameraResult AisUsrCtxt::Start(void)
{
    CameraResult rc = CAMERA_SUCCESS;

    AIS_LOG(ENGINE, HIGH, "m_state=%d", m_state);

    if (AIS_USR_STATE_RESERVED == m_state)
    {
        int i = 0;
        ais_configurer_type_t config_seq[AIS_CONFIGURER_MAX] =
                        {AIS_CONFIGURER_INPUT, AIS_CONFIGURER_CSI, AIS_CONFIGURER_IFE};

        AisEngine* pEngine = AisEngine::GetInstance();

        for (i = 0; i < AIS_CONFIGURER_MAX; i++)
        {
            CameraLogEvent(CAMERA_ENGINE_EVENT_CONFIGURERS_CONFIG, config_seq[i], 0);
            rc = pEngine->m_Configurers[config_seq[i]]->Config(this);
            CameraLogEvent(CAMERA_ENGINE_EVENT_CONFIGURERS_CONFIG_DONE, config_seq[i], rc);
            if (CAMERA_SUCCESS != rc)
            {
                break;
            }

            /*Allocate internal buffers if needed*/
            if (AIS_CONFIGURER_INPUT == i)
            {
                int j;
                for (j = 0; j < (int)m_pProcChainDef->nBuflist; j++)
                {
                    if (m_pProcChainDef->pBufferlistDef[j].AllocBuf)
                    {
                        rc = m_pProcChainDef->pBufferlistDef[j].AllocBuf(this,
                            &m_pProcChainDef->pBufferlistDef[j]);
                    }

                    if (CAMERA_SUCCESS != rc)
                    {
                        AIS_LOG(ENGINE, ERROR, "Failed to allocate bufferlist %d", m_pProcChainDef->pBufferlistDef[j].id);
                        break;
                    }
                }
            }

            if (CAMERA_SUCCESS != rc)
            {
                break;
            }
        }

        /*Create PProc Sessions*/
        if (CAMERA_SUCCESS == rc)
        {
            if (m_pProcChainDef)
            {
                for (i = 0; i < (int)m_pProcChainDef->nProc; i++)
                {
                    rc = m_pProcChainDef->pProcChain[i].pPProc->CreateSession(this, &m_pProcChainDef->pProcChain[i]);
                    if (CAMERA_SUCCESS != rc)
                    {
                        AIS_LOG(ENGINE, ERROR, "Failed to create session for Node %d", m_pProcChainDef->pProcChain[i].id);
                        break;
                    }
                    // Apply existing settings
                    if (m_pProcChainDef->pProcChain[i].pPProc)
                    {
                        rc = m_pProcChainDef->pProcChain[i].pPProc->SetParams(this);
                        if (rc != CAMERA_SUCCESS)
                        {
                            AIS_LOG(ENGINE, ERROR, "Failed SetParam on node %d", i);
                        }
                    }
                }
            }
        }

        if (CAMERA_SUCCESS == rc && m_opMode != QCARCAM_OPMODE_INJECT)
        {
            CameraLogEvent(CAMERA_ENGINE_EVENT_QUEUE_BUFFERS, 0, 0);
            rc = ((AisIFEConfigurer*)pEngine->m_Configurers[AIS_CONFIGURER_IFE])->QueueBuffers(this);

            /*start all resources*/
            if (CAMERA_SUCCESS == rc)
            {
                ais_configurer_type_t start_seq[AIS_CONFIGURER_MAX] =
                    {AIS_CONFIGURER_CSI, AIS_CONFIGURER_IFE, AIS_CONFIGURER_INPUT};

                CameraGetTime(&m_startTime);
                m_isPendingStart = TRUE;

                for (i = 0; i < AIS_CONFIGURER_MAX; i++)
                {
                    CameraLogEvent(CAMERA_ENGINE_EVENT_CONFIGURERS_START, start_seq[i], 0);
                    rc = pEngine->m_Configurers[start_seq[i]]->Start(this);
                    CameraLogEvent(CAMERA_ENGINE_EVENT_CONFIGURERS_START_DONE, start_seq[i], rc);
                    if (CAMERA_SUCCESS != rc)
                    {
                        break;
                    }
                }

                if (CAMERA_SUCCESS != rc)
                {
                    for (; i >= 0; i--)
                    {
                        (void)pEngine->m_Configurers[start_seq[i]]->Stop(this);
                    }
                    m_isPendingStart = FALSE;
                }
            }
        }

        CameraLogEvent(CAMERA_ENGINE_EVENT_USRCTXT_START, 0, rc);

        /*if success then we are buffer pending state*/
        if (CAMERA_SUCCESS == rc)
        {
            m_state = AIS_USR_STATE_STREAMING;
            m_get_frame_err_cnt = 0;
        }

    }

    return rc;
}




/**
 * AisUsrCtxt::Stop
 *
 * @brief Stop HW pipeline resources for user context
 *
 * @return CameraResult
 */
CameraResult AisUsrCtxt::Stop(void)
{
    CameraResult rc = CAMERA_SUCCESS;

    if (AIS_USR_STATE_STOP_PENDING == m_state)
    {
        uint32 i = 0;
        uint32 streamIdx;
        CameraResult tmpRet;
        AisEngine* pEngine = AisEngine::GetInstance();

        /*For offline injection, do not need stop any configurers*/
        if (m_opMode != QCARCAM_OPMODE_INJECT)
        {
            ais_configurer_type_t stop_seq[AIS_CONFIGURER_MAX] =
                {AIS_CONFIGURER_INPUT, AIS_CONFIGURER_CSI, AIS_CONFIGURER_IFE};
            for (i = 0; i < AIS_CONFIGURER_MAX; i++)
            {
                tmpRet = pEngine->m_Configurers[stop_seq[i]]->Stop(this);
                if (rc == CAMERA_SUCCESS) { rc = tmpRet;}
            }
        }

        pthread_mutex_lock(&m_bufferDoneQMutex);

        tmpRet = CameraQueueClear(m_bufferDoneQ);
        if (rc == CAMERA_SUCCESS) { rc = tmpRet;}

        /*reclaim all buffers*/
        for (streamIdx = 0; streamIdx < m_numStreams; streamIdx++)
        {
            AisBufferList* pBufferList = m_bufferList[m_streams[streamIdx].resources.ife_stream.buffer_list_idx];
            for (i = 0; i < pBufferList->m_nBuffers; i++)
            {
                pBufferList->SetBufferState(i, AIS_BUFFER_INITIALIZED);
            }
        }

        //Destroy PProc sessions
        for (i = 0; i < m_pProcChainDef->nProc; i++)
        {
            m_pProcChainDef->pProcChain[i].pPProc->DestroySession(this, &m_pProcChainDef->pProcChain[i]);
        }

        //Signal buffer done q
        if (EOK != (tmpRet = pthread_cond_signal(&m_bufferDoneQCond)))
        {
            AIS_LOG(ENGINE, ERROR, "pthread_cond_signal failed: %s",
                    strerror(tmpRet));
            rc = ERRNO_TO_RESULT(tmpRet);
        }

        pthread_mutex_unlock(&m_bufferDoneQMutex);

        m_state = AIS_USR_STATE_RESERVED;
    }

    return rc;
}

/**
 * AisUsrCtxt::Pause
 *
 * @brief Pause HW pipeline resources for user context.
 *        For now we only stop IFE.
 *
 * @return CameraResult
 */
CameraResult AisUsrCtxt::Pause(void)
{
    CameraResult rc = CAMERA_SUCCESS;

    if (AIS_USR_STATE_STREAMING == m_state ||
        AIS_USR_STATE_PAUSE_PENDING == m_state)
    {
        AisEngine* pEngine = AisEngine::GetInstance();

        rc = pEngine->m_Configurers[AIS_CONFIGURER_IFE]->Pause(this);
        if (CAMERA_SUCCESS == rc)
        {
            CameraResult tmpRet;
            uint32 i;
            uint32 streamIdx;

            m_state = AIS_USR_STATE_PAUSED;

            pthread_mutex_lock(&m_bufferDoneQMutex);

            rc = CameraQueueClear(m_bufferDoneQ);

            /* Reset all the buffer states */
            for (uint32 bufIdx = AIS_BUFLIST_OUTPUT_USR; bufIdx < AIS_BUFLIST_MAX; bufIdx++)
            {
                AisBufferList* pBufferList = m_bufferList[bufIdx];
                if (pBufferList != NULL)
                {
                    for (i = 0; i < pBufferList->m_nBuffers; i++)
                    {
                        /*do not reclaim buffers that are currently with the user*/
                        if (bufIdx == AIS_BUFLIST_INPUT_USR && AIS_USER_ACQUIRED == pBufferList->GetBufferState(i))
                        {
                            continue;
                        }
                        else
                        {
                            pBufferList->SetBufferState(i, AIS_BUFFER_INITIALIZED);
                        }
                    }
                }
            }
            //Signal buffer done q
            if (EOK != (tmpRet = pthread_cond_signal(&m_bufferDoneQCond)))
            {
                AIS_LOG(ENGINE, ERROR, "pthread_cond_signal failed: %s",
                        strerror(tmpRet));
                rc = ERRNO_TO_RESULT(tmpRet);
            }
            pthread_mutex_unlock(&m_bufferDoneQMutex);
        }
        //@todo what state if fail?
    }

    return rc;
}

/**
 * AisUsrCtxt::Resume
 *
 * @brief Resume HW pipeline resources for user context.
 *        For now we only restart IFE.
 *
 * @return CameraResult
 */
CameraResult AisUsrCtxt::Resume(void)
{
    CameraResult rc = CAMERA_SUCCESS;

    if (AIS_USR_STATE_PAUSED == m_state)
    {
        AisEngine* pEngine = AisEngine::GetInstance();

        rc = ((AisIFEConfigurer*)pEngine->m_Configurers[AIS_CONFIGURER_IFE])->QueueBuffers(this);
        if (CAMERA_SUCCESS == rc)
        {
            rc = pEngine->m_Configurers[AIS_CONFIGURER_IFE]->Resume(this);
        }

        if (CAMERA_SUCCESS == rc)
        {
            m_state = AIS_USR_STATE_STREAMING;
            m_get_frame_err_cnt = 0;
        }
    }

    return rc;
}

///////////////////////////////////////////////////////////////////////////////
/// ais_query_inputs
///
/// @brief Queries available inputs. To get the number of available inputs to query, call with p_inputs set to NULL.
///
/// @param p_inputs   Pointer to array inputs. If NULL, then ret_size returns number of available inputs to query
/// @param size       Number of elements in array
/// @param ret_size   If p_inputs is set, number of elements in array that were filled
///                   If p_inputs is NULL, number of available inputs to query
///
/// @return CAMERA_SUCCESS if successful
///         CAMERA_EITEMBUSY if engine is in detection.
///////////////////////////////////////////////////////////////////////////////
CameraResult AisEngine::ais_query_inputs(qcarcam_input_t* p_inputs, unsigned int size, unsigned int* ret_size)
{
    CameraResult rc = CAMERA_SUCCESS;

    AIS_API_ENTER();

    if (!ret_size)
    {
        AIS_LOG(ENGINE, ERROR, "Bad ret_size ptr");
        rc = CAMERA_EMEMPTR;
    }
    else
    {
        rc = AisInputConfigurer::GetInstance()->QueryInputs(p_inputs, size, ret_size);

        if (m_state == AIS_ENGINE_STATE_DETECTION_PENDING &&
            rc == CAMERA_SUCCESS)
        {
            rc = CAMERA_EITEMBUSY;
        }
    }

    return rc;
}

///////////////////////////////////////////////////////////////////////////////
/// ais_open
///
/// @brief Opens handle to input
///
/// @param desc   Unique identifier of input to be opened
///
/// @return NOT NULL if successful; NULL on failure
///////////////////////////////////////////////////////////////////////////////
/* Check input is available (physically connected as well as SW resource)
 * Create SW context */
qcarcam_hndl_t AisEngine::ais_open(qcarcam_input_desc_t desc)
{
    qcarcam_hndl_t qcarcam_hndl = NULL;

    AIS_API_ENTER();

    if (IsInputAvailable(desc))
    {
        AIS_LOG(ENGINE, LOW, "input id %d", desc);
        AisUsrCtxt* pUsrCtxt = AisUsrCtxt::CreateUsrCtxt(desc);
        if (pUsrCtxt)
        {
            qcarcam_hndl = (qcarcam_hndl_t)AssignNewHndl(pUsrCtxt);
            if (qcarcam_hndl)
            {
                AIS_LOG(ENGINE, HIGH, "%p [%p, %d]", pUsrCtxt, qcarcam_hndl, desc);
                pUsrCtxt->m_qcarcamHndl = qcarcam_hndl;
                pUsrCtxt->m_state = AIS_USR_STATE_OPENED;

                Lock();
                if (0 == m_clientCount)
                {
                    /*If detection of pending suspend, cancel delayed suspend*/
                    if (AIS_ENGINE_STATE_DETECTION_PENDING == m_state ||
                        AIS_ENGINE_STATE_SUSPEND_PENDING == m_state)
                    {
                        m_state = AIS_ENGINE_STATE_READY;
                        CameraSetSignal(m_delaySuspend);
                    }
                    else
                    {
                        PowerResume(CAMERA_POWER_RESUME_DEFAULT);
                        AIS_LOG(ENGINE, HIGH, "Powerresume default = %d", CAMERA_POWER_RESUME_DEFAULT);
                    }
                }
                m_clientCount++;
                Unlock();
            }
            else
            {
                AIS_LOG(ENGINE, ERROR, "Failed to get new hndl");
                AisUsrCtxt::DestroyUsrCtxt(pUsrCtxt);
            }
        }
    }
    else
    {
        AIS_LOG(ENGINE, ERROR, "Invalid input id %d", desc);
    }


    return qcarcam_hndl;
}

///////////////////////////////////////////////////////////////////////////////
/// ais_close
///
/// @brief Closes handle to input
///
/// @param hndl   Handle of input that was opened
///
/// @return CAMERA_SUCCESS if successful
///////////////////////////////////////////////////////////////////////////////
CameraResult AisEngine::ais_close(qcarcam_hndl_t hndl)
{
    CameraResult rc = CAMERA_SUCCESS;
    AisUsrCtxt* pUsrCtxt;

    AIS_API_ENTER_HNDL(hndl);

    pUsrCtxt = GetUsrCtxt(hndl);
    if (pUsrCtxt)
    {
        CameraLockMutex(pUsrCtxt->m_mutex);

        if(pUsrCtxt->m_state == AIS_USR_STATE_STREAMING ||
           pUsrCtxt->m_state == AIS_USR_STATE_PAUSED ||
           pUsrCtxt->m_state == AIS_USR_STATE_ERROR)
        {
            AIS_LOG(ENGINE, HIGH, "%p in state %d.  Need to stop first.",
                hndl, pUsrCtxt->m_state);

            CameraUnlockMutex(pUsrCtxt->m_mutex);
            /*stop the context to release resources*/
            rc = ais_stop(hndl);
            AIS_LOG_ON_ERR(ENGINE, rc, "Failed to stop handle %p rc %d", hndl, rc);
            CameraLockMutex(pUsrCtxt->m_mutex);
        }

        pUsrCtxt->m_state = AIS_USR_STATE_UNINITIALIZED;

        CameraUnlockMutex(pUsrCtxt->m_mutex);

        /*release handle*/
        ReleaseHndl(hndl);

        Lock();
        m_clientCount--;
        if (0 == m_clientCount)
        {
            PowerSuspend(CAMERA_POWER_SUSPEND_DEFAULT);
        }
        Unlock();
    }
    else
    {
        AIS_LOG(ENGINE, ERROR, "Invalid hndl %p", hndl);
        rc = CAMERA_EBADHANDLE;
    }

    return rc;
}

///////////////////////////////////////////////////////////////////////////////
/// ais_g_param
///
/// @brief Get parameter value
///
/// @param hndl     Handle of input
/// @param param    Parameter to get
/// @param p_value  Pointer to structure of value that will be retrieved
///
/// @return CAMERA_SUCCESS if successful
///////////////////////////////////////////////////////////////////////////////
CameraResult AisEngine::ais_g_param(qcarcam_hndl_t hndl, qcarcam_param_t param, qcarcam_param_value_t* p_value)
{
    CameraResult rc = CAMERA_SUCCESS;
    AisUsrCtxt* pUsrCtxt;

    AIS_API_ENTER_HNDL(hndl);

    pUsrCtxt = GetUsrCtxt(hndl);
    if (pUsrCtxt)
    {
        if (!p_value)
        {
            AIS_LOG(ENGINE, ERROR, "Null pointer for param %d", param);
            rc = CAMERA_EMEMPTR;
        }
        else if (AIS_USR_STATE_UNINITIALIZED == pUsrCtxt->m_state)
        {
            AIS_LOG(ENGINE, ERROR, "usrctxt %p in incorrect state %d",
                    pUsrCtxt, pUsrCtxt->m_state);
            rc = CAMERA_EBADSTATE;
        }
        else
        {
            switch (param)
            {
            case QCARCAM_PARAM_EVENT_CB:
                p_value->ptr_value = (void*)pUsrCtxt->m_eventCbFcn;
                break;
            case QCARCAM_PARAM_EVENT_MASK:
                p_value->uint_value = pUsrCtxt->m_eventMask;
                break;
            case QCARCAM_PARAM_EXPOSURE:
                if (USR_CTXT_CHECK_MASK(pUsrCtxt->m_usrSettings.bitmask, QCARCAM_PARAM_EXPOSURE))
                {
                    p_value->exposure_config = pUsrCtxt->m_usrSettings.exposure_params;
                }
                else
                {
                    AIS_LOG(ENGINE, ERROR, "Exposure param not set");
                    rc = CAMERA_EBADSTATE;
                }
                break;
            case QCARCAM_PARAM_HDR_EXPOSURE:
                if (USR_CTXT_CHECK_MASK(pUsrCtxt->m_usrSettings.bitmask, QCARCAM_PARAM_HDR_EXPOSURE))
                {
                    p_value->hdr_exposure_config = pUsrCtxt->m_usrSettings.hdr_exposure;
                }
                else
                {
                    AIS_LOG(ENGINE, ERROR, "HDR Exposure param not set");
                    rc = CAMERA_EBADSTATE;
                }
                break;
            case QCARCAM_PARAM_FRAME_RATE:
                if (USR_CTXT_CHECK_MASK(pUsrCtxt->m_usrSettings.bitmask, QCARCAM_PARAM_FRAME_RATE))
                {
                    /* Get this parameter from the user context */
                    p_value->frame_rate_config.frame_drop_mode =
                        pUsrCtxt->m_usrSettings.frame_rate_config.frame_drop_mode;
                    p_value->frame_rate_config.frame_drop_period =
                        pUsrCtxt->m_usrSettings.frame_rate_config.frame_drop_period;
                    p_value->frame_rate_config.frame_drop_pattern =
                        pUsrCtxt->m_usrSettings.frame_rate_config.frame_drop_pattern;

                }
                else
                {
                    p_value->frame_rate_config.frame_drop_mode = QCARCAM_KEEP_ALL_FRAMES;
                }
                break;
            case QCARCAM_PARAM_PRIVATE_DATA:
                if (USR_CTXT_CHECK_MASK(pUsrCtxt->m_usrSettings.bitmask, QCARCAM_PARAM_PRIVATE_DATA))
                {
                    p_value->ptr_value = pUsrCtxt->m_usrSettings.pPrivData;
                }
                else
                {
                    AIS_LOG(ENGINE, ERROR, "PRIVATE_DATA param not set");
                    rc = CAMERA_EBADSTATE;
                }
                break;
            case QCARCAM_PARAM_HUE:
                if (USR_CTXT_CHECK_MASK(pUsrCtxt->m_usrSettings.bitmask, QCARCAM_PARAM_HUE))
                {
                    /* Get this parameter from the user context */
                    p_value->float_value =
                        pUsrCtxt->m_usrSettings.hue_param;
                }
                else
                {
                    AIS_LOG(ENGINE, ERROR, "Hue param not set");
                    rc = CAMERA_EBADSTATE;
                }
                break;
            case QCARCAM_PARAM_SATURATION:
                if (USR_CTXT_CHECK_MASK(pUsrCtxt->m_usrSettings.bitmask, QCARCAM_PARAM_SATURATION))
                {
                    /* Get this parameter from the user context */
                    p_value->float_value =
                        pUsrCtxt->m_usrSettings.saturation_param;
                }
                else
                {
                    AIS_LOG(ENGINE, ERROR, "Saturation param not set");
                    rc = CAMERA_EBADSTATE;
                }
                break;
            case QCARCAM_PARAM_OPMODE:
                p_value->uint_value = (uint32)pUsrCtxt->m_opMode;
                break;
            case QCARCAM_PARAM_GAMMA:
                if (USR_CTXT_CHECK_MASK(pUsrCtxt->m_usrSettings.bitmask, QCARCAM_PARAM_GAMMA))
                {
                    /* Get this parameter from the user context */
                    if (pUsrCtxt->m_usrSettings.gamma_params.config_type == QCARCAM_GAMMA_EXPONENT &&
                        p_value->gamma_config.config_type == QCARCAM_GAMMA_EXPONENT)
                    {
                        p_value->gamma_config.gamma.f_value =
                            pUsrCtxt->m_usrSettings.gamma_params.f_value;
                    }
                    else if (pUsrCtxt->m_usrSettings.gamma_params.config_type == QCARCAM_GAMMA_KNEEPOINTS &&
                            p_value->gamma_config.config_type == QCARCAM_GAMMA_KNEEPOINTS)
                    {
                        if (p_value->gamma_config.gamma.table.length !=
                            pUsrCtxt->m_usrSettings.gamma_params.length)
                        {
                            AIS_LOG(ENGINE, ERROR, "Gamma table length does not match");
                            rc = CAMERA_EBADPARM;
                        }
                        else if (!p_value->gamma_config.gamma.table.p_value)
                        {
                            AIS_LOG(ENGINE, ERROR, "Invalid ptr");
                            rc = CAMERA_EBADPARM;
                        }
                        else
                        {
                            memcpy(p_value->gamma_config.gamma.table.p_value,
                                    pUsrCtxt->m_usrSettings.gamma_params.table,
                                    pUsrCtxt->m_usrSettings.gamma_params.length*sizeof(unsigned int));
                        }
                    }
                    else
                    {
                        AIS_LOG(ENGINE, ERROR, "Unsupported Gamma config type (%d)", p_value->gamma_config.config_type);
                        rc = CAMERA_EBADPARM;
                    }
                }
                else
                {
                    AIS_LOG(ENGINE, ERROR, "Gamma param not set");
                    rc = CAMERA_EBADSTATE;
                }
                break;
            case QCARCAM_PARAM_ISP_CTRLS:
            {
                if (AIS_USR_STATE_STREAMING != pUsrCtxt->m_state)
                {
                    if (USR_CTXT_CHECK_MASK(pUsrCtxt->m_usrSettings.bitmask, QCARCAM_PARAM_ISP_CTRLS))
                    {
                        p_value->isp_ctrls = pUsrCtxt->m_usrSettings.isp_ctrls;
                    }
                    else
                    {
                        AIS_LOG(ENGINE, ERROR, "ISP ctrls not set");
                        rc = CAMERA_EBADSTATE;
                    }
                    break;
                }

                //TODO:: Call GetPram only for ISP node
                if (pUsrCtxt->m_pProcChainDef)
                {
                    for (int i = 0; i < (int)pUsrCtxt->m_pProcChainDef->nProc; i++)
                    {
                        if (pUsrCtxt->m_pProcChainDef->pProcChain[i].pPProc)
                        {
                            rc = pUsrCtxt->m_pProcChainDef->pProcChain[i].pPProc->GetParams(pUsrCtxt, &p_value->isp_ctrls);
                            if (rc != CAMERA_SUCCESS)
                            {
                                AIS_LOG(ENGINE, ERROR, "Failed to get ISP param from node %d", i);
                            }
                        }
                    }
                }
                break;
            }
            case QCARCAM_PARAM_VENDOR:
            {
                rc = AisInputConfigurer::GetInstance()->GetParam(pUsrCtxt,
                            AIS_INPUT_CTRL_VENDOR_PARAM, &p_value->vendor_param);
                if (rc != CAMERA_SUCCESS)
                {
                    AIS_LOG(ENGINE, ERROR, "Failed to get vendor config");
                }
                break;
            }
            case QCARCAM_PARAM_SYSTEM_STATUS:
                if (AIS_USR_STATE_UNINITIALIZED == pUsrCtxt->m_state)
                {
                    AIS_LOG(ENGINE, ERROR, "%s usrctxt %p in incorrect state %d",
                            __func__, pUsrCtxt, pUsrCtxt->m_state);
                    rc = CAMERA_EBADSTATE;
                }
                else
                {
                    rc = AisInputConfigurer::GetInstance()->GetParam(pUsrCtxt,
                                          AIS_INPUT_CTRL_SYSTEM_STATUS, NULL);
                    if (rc == CAMERA_SUCCESS)
                    {
                        memcpy(p_value->lvds_message,
                               pUsrCtxt->m_usrSettings.lvds_message,
                               (size_t)LVDS_SYSTEM_STATUS_SIZE);
                    }
                    else
                    {
                        AIS_LOG(ENGINE, ERROR, "ais_config_input_g_param failed: %d", rc);
                    }
                }
                break;
            case QCARCAM_PARAM_DIAGNOSTIC_RESPONSE:
                if (AIS_USR_STATE_UNINITIALIZED == pUsrCtxt->m_state)
                {
                    AIS_LOG(ENGINE, ERROR, "%s usrctxt %p in incorrect state %d",
                            __func__, pUsrCtxt, pUsrCtxt->m_state);
                    rc = CAMERA_EBADSTATE;
                }
                else
                {
                    rc = AisInputConfigurer::GetInstance()->GetParam(pUsrCtxt,
                                          AIS_INPUT_DIAGNOSTIC_RESPONSE, NULL);
                    if (rc == CAMERA_SUCCESS)
                    {
                        memcpy(p_value->lvds_message,
                               pUsrCtxt->m_usrSettings.lvds_message,
                               (size_t)LVDS_DIAGNOSTIC_RESPONSE_SIZE);
                    }
                    else
                    {
                        AIS_LOG(ENGINE, ERROR, "ais_config_input_g_param failed: %d", rc);
                    }
                }
                break;
            case QCARCAM_PARAM_INPUT_STATUS:
                p_value->uint_value = 0xff;
                [[fallthrough]];
                /* no break */
            case QCARCAM_PARAM_INPUT_N_STATUS:
                if (AIS_USR_STATE_UNINITIALIZED == pUsrCtxt->m_state)
                {
                    AIS_LOG(ENGINE, ERROR, "%s usrctxt %p in incorrect state %d",
                            __func__, pUsrCtxt, pUsrCtxt->m_state);
                    rc = CAMERA_EBADSTATE;
                }
                else
                {
                    rc = AisInputConfigurer::GetInstance()->GetParam(pUsrCtxt,
                                          AIS_INPUT_CTRL_INPUT_STATUS, &p_value->uint_value);
                    if (rc != CAMERA_SUCCESS)
                        rc = CAMERA_EBADSTATE;
                }
                break;
            default:
                AIS_LOG(ENGINE, ERROR, "Unsupported param %d", param);
                rc = CAMERA_EUNSUPPORTED;
                break;
            }
        }

        PutUsrCtxt(pUsrCtxt);
    }
    else
    {
        AIS_LOG(ENGINE, ERROR, "Invalid hndl %p", hndl);
        rc = CAMERA_EBADHANDLE;
    }
    return rc;
}

///////////////////////////////////////////////////////////////////////////////
/// ais_s_param
///
/// @brief Set parameter
///
/// @param hndl     Handle of input
/// @param param    Parameter to set
/// @param p_value  Pointer to structure of value that will be set
///
/// @return CAMERA_SUCCESS if successful
///////////////////////////////////////////////////////////////////////////////
CameraResult AisEngine::ais_s_param(qcarcam_hndl_t hndl, qcarcam_param_t param, const qcarcam_param_value_t* p_value)
{
    CameraResult rc = CAMERA_SUCCESS;
    AisUsrCtxt* pUsrCtxt;

    AIS_API_ENTER_HNDL(hndl);

    pUsrCtxt = GetUsrCtxt(hndl);
    if (pUsrCtxt)
    {
        if (!p_value)
        {
            AIS_LOG(ENGINE, ERROR, "Null pointer for param %d", param);
            rc = CAMERA_EMEMPTR;
        }
        else if (AIS_USR_STATE_UNINITIALIZED == pUsrCtxt->m_state)
        {
            AIS_LOG(ENGINE, ERROR, "Usrctxt %p in incorrect state %d",
                    pUsrCtxt, pUsrCtxt->m_state);
            rc = CAMERA_EBADSTATE;
        }
        else
        {
            CameraLockMutex(pUsrCtxt->m_mutex);

            switch (param)
            {
            case QCARCAM_PARAM_EVENT_CB:
                pUsrCtxt->m_eventCbFcn = (qcarcam_event_cb_t)p_value->ptr_value;
                break;
            case QCARCAM_PARAM_EVENT_MASK:
                pUsrCtxt->m_eventMask = p_value->uint_value;
                break;
            case QCARCAM_PARAM_EXPOSURE:
                pUsrCtxt->m_usrSettings.exposure_params = p_value->exposure_config;

                /* Send this parameter to sensor */
                rc = AisInputConfigurer::GetInstance()->SetParam(pUsrCtxt,
                    AIS_INPUT_CTRL_EXPOSURE_CONFIG, NULL);
                if (rc == CAMERA_SUCCESS)
                {
                    USR_CTXT_SET_MASK(pUsrCtxt->m_usrSettings.bitmask, QCARCAM_PARAM_EXPOSURE);
                }
                break;
            case QCARCAM_PARAM_HDR_EXPOSURE:
                pUsrCtxt->m_usrSettings.hdr_exposure = p_value->hdr_exposure_config;

                /* Send this parameter to sensor */
                rc = AisInputConfigurer::GetInstance()->SetParam(pUsrCtxt,
                    AIS_INPUT_CTRL_HDR_EXPOSURE_CONFIG, NULL);
                if (rc == CAMERA_SUCCESS)
                {
                    USR_CTXT_SET_MASK(pUsrCtxt->m_usrSettings.bitmask, QCARCAM_PARAM_HDR_EXPOSURE);
                }
                break;
            case QCARCAM_PARAM_SATURATION:
                pUsrCtxt->m_usrSettings.saturation_param = p_value->float_value;

                /* Send this parameter to sensor */
                rc = AisInputConfigurer::GetInstance()->SetParam(pUsrCtxt,
                    AIS_INPUT_CTRL_SATURATION_CONFIG, NULL);
                if (rc == CAMERA_SUCCESS)
                {
                    USR_CTXT_SET_MASK(pUsrCtxt->m_usrSettings.bitmask, QCARCAM_PARAM_SATURATION);
                }
                break;
            case QCARCAM_PARAM_HUE:
                pUsrCtxt->m_usrSettings.hue_param = p_value->float_value;

                /* Send this parameter to sensor */
                rc = AisInputConfigurer::GetInstance()->SetParam(pUsrCtxt,
                    AIS_INPUT_CTRL_HUE_CONFIG, NULL);
                if (rc == CAMERA_SUCCESS)
                {
                    USR_CTXT_SET_MASK(pUsrCtxt->m_usrSettings.bitmask, QCARCAM_PARAM_HUE);
                }
                break;
            case QCARCAM_PARAM_RESOLUTION:
                if (AIS_USR_STATE_OPENED != pUsrCtxt->m_state &&
                    AIS_USR_STATE_RESERVED != pUsrCtxt->m_state)
                {
                    AIS_LOG(ENGINE, ERROR, "Usrctxt %p in incorrect state %d",
                            pUsrCtxt, pUsrCtxt->m_state);
                    rc = CAMERA_EBADSTATE;
                }
                else
                {
                    USR_CTXT_SET_MASK(pUsrCtxt->m_usrSettings.bitmask, QCARCAM_PARAM_RESOLUTION);

                    pUsrCtxt->m_usrSettings.width = p_value->res_value.width;
                    pUsrCtxt->m_usrSettings.height = p_value->res_value.height;
                }
                break;
            case QCARCAM_PARAM_FRAME_RATE:
                pUsrCtxt->m_usrSettings.frame_rate_config.frame_drop_mode =
                    p_value->frame_rate_config.frame_drop_mode;
                pUsrCtxt->m_usrSettings.frame_rate_config.frame_drop_period =
                    p_value->frame_rate_config.frame_drop_period;
                pUsrCtxt->m_usrSettings.frame_rate_config.frame_drop_pattern =
                    p_value->frame_rate_config.frame_drop_pattern;
//@todo: update framedrop rate if streaming
#if 0
                if (AIS_USR_STATE_STREAMING == pUsrCtxt->m_state)
                {
                    rc = ais_config_ife_framedrop_update(g_ais_ctxt.configurers[AIS_CONFIGURER_IFE].hndl, pUsrCtxt);
                }
#endif
                if (rc == CAMERA_SUCCESS)
                {
                    USR_CTXT_SET_MASK(pUsrCtxt->m_usrSettings.bitmask, QCARCAM_PARAM_FRAME_RATE);
                }
                break;
            case QCARCAM_PARAM_INJECTION_START:
                rc = InjectionStart(pUsrCtxt, p_value->uint_value);
                break;
            case QCARCAM_PARAM_PRIVATE_DATA:
                pUsrCtxt->m_usrSettings.pPrivData = p_value->ptr_value;
                USR_CTXT_SET_MASK(pUsrCtxt->m_usrSettings.bitmask, QCARCAM_PARAM_PRIVATE_DATA);
                break;
            case QCARCAM_PARAM_OPMODE:
                if (p_value->uint_value >= QCARCAM_OPMODE_MAX)
                {
                    AIS_LOG(ENGINE, ERROR, "Invalid operation mode %d", p_value->uint_value);
                    rc = CAMERA_EBADPARM;
                }
                else
                {
                    pUsrCtxt->m_opMode = (qcarcam_opmode_type)p_value->uint_value;
                }
                break;
            case QCARCAM_PARAM_GAMMA:
            {
                if (p_value->gamma_config.config_type ==
                    QCARCAM_GAMMA_EXPONENT)
                {
                    pUsrCtxt->m_usrSettings.gamma_params.f_value
                        = p_value->gamma_config.gamma.f_value;
                }
                else if (p_value->gamma_config.config_type ==
                    QCARCAM_GAMMA_KNEEPOINTS)
                {
                    unsigned int len = p_value->gamma_config.gamma.table.length;
                    unsigned int* pTable = p_value->gamma_config.gamma.table.p_value;
                    if (!len || !pTable || len > QCARCAM_MAX_GAMMA_TABLE)
                    {
                        AIS_LOG(ENGINE, ERROR, "Invalid gamma table size (%d) or ptr(%p)", len, pTable);
                        rc = CAMERA_EBADPARM;
                    }
                    else
                    {
                        memcpy(pUsrCtxt->m_usrSettings.gamma_params.table, pTable, len * sizeof(*pTable));
                        pUsrCtxt->m_usrSettings.gamma_params.length = len;
                    }
                }
                else
                {
                    AIS_LOG(ENGINE, ERROR, "Unsupported Gamma config type (%d)", p_value->gamma_config.config_type);
                    rc = CAMERA_EBADPARM;
                }

                if (CAMERA_SUCCESS == rc)
                {
                    pUsrCtxt->m_usrSettings.gamma_params.config_type =
                        p_value->gamma_config.config_type;

                    /* Send this parameter to sensor */
                    rc = AisInputConfigurer::GetInstance()->SetParam(pUsrCtxt,
                            AIS_INPUT_CTRL_GAMMA_CONFIG, NULL);
                    if (rc == CAMERA_SUCCESS)
                    {
                        USR_CTXT_SET_MASK(pUsrCtxt->m_usrSettings.bitmask, QCARCAM_PARAM_GAMMA);
                    }
                }
                break;
            }
            case QCARCAM_PARAM_ISP_CTRLS:
            {
                pUsrCtxt->m_usrSettings.isp_ctrls = p_value->isp_ctrls;

                if (AIS_USR_STATE_STREAMING != pUsrCtxt->m_state)
                {
                    USR_CTXT_SET_MASK(pUsrCtxt->m_usrSettings.bitmask, QCARCAM_PARAM_ISP_CTRLS);
                    break;
                }

                //TODO:: Call SetParam only on ISP node
                if (pUsrCtxt->m_pProcChainDef)
                {
                    for (int i = 0; i < (int)pUsrCtxt->m_pProcChainDef->nProc; i++)
                    {
                        if (pUsrCtxt->m_pProcChainDef->pProcChain[i].pPProc)
                        {
                            rc = pUsrCtxt->m_pProcChainDef->pProcChain[i].pPProc->SetParams(pUsrCtxt);
                            if (rc != CAMERA_SUCCESS)
                            {
                                AIS_LOG(ENGINE, ERROR, "Failed Set ISP Param on node %d", i);
                                break;
                            }
                        }
                    }
                }

                if (rc == CAMERA_SUCCESS)
                {
                    USR_CTXT_SET_MASK(pUsrCtxt->m_usrSettings.bitmask, QCARCAM_PARAM_ISP_CTRLS);
                }
                break;
            }
            case QCARCAM_PARAM_VENDOR:
                {
                    rc = AisInputConfigurer::GetInstance()->SetParam(pUsrCtxt,
                            AIS_INPUT_CTRL_VENDOR_PARAM, (void*)&p_value->vendor_param);
                    if (rc != CAMERA_SUCCESS)
                    {
                        AIS_LOG(ENGINE, ERROR, "Failed Set vendor param");
                    }
                }
                break;
            case QCARCAM_PARAM_GRID_ZOOM:
                if (AIS_USR_STATE_UNINITIALIZED == pUsrCtxt->m_state)
                {
                    AIS_LOG(ENGINE, ERROR, "%s usrctxt %p in incorrect state %d",
                            __func__, pUsrCtxt, pUsrCtxt->m_state);
                    rc = CAMERA_EBADSTATE;
                }
                if (rc == CAMERA_SUCCESS)
                {
                    memcpy(pUsrCtxt->m_usrSettings.lvds_message,
                           p_value->lvds_message, (size_t)LVDS_GRID_ZOOM_SIZE);

                    /* Send this parameter to sensor */
                    rc = AisInputConfigurer::GetInstance()->SetParam(pUsrCtxt,
                                  AIS_INPUT_CTRL_GRID_ZOOM, NULL);
                    if (rc == CAMERA_SUCCESS)
                    {
                        USR_CTXT_SET_MASK(pUsrCtxt->m_usrSettings.bitmask, QCARCAM_PARAM_GRID_ZOOM);
                    }
                }
                break;
            case QCARCAM_PARAM_SYSTEM_STATUS:
                if (AIS_USR_STATE_UNINITIALIZED == pUsrCtxt->m_state)
                {
                     AIS_LOG(ENGINE, ERROR, "%s usrctxt %p in incorrect state %d",
                            __func__, pUsrCtxt, pUsrCtxt->m_state);
                    rc = CAMERA_EBADSTATE;
                }
                if (rc == CAMERA_SUCCESS)
                {
                    memcpy(pUsrCtxt->m_usrSettings.lvds_message,
                           p_value->lvds_message, (size_t)LVDS_SYSTEM_STATUS_SIZE);

                    /* Send this parameter to sensor */
                    rc = AisInputConfigurer::GetInstance()->SetParam(pUsrCtxt,
                                  AIS_INPUT_CTRL_SYSTEM_STATUS, NULL);
                    if (rc == CAMERA_SUCCESS)
                    {
                        USR_CTXT_SET_MASK(pUsrCtxt->m_usrSettings.bitmask, QCARCAM_PARAM_SYSTEM_STATUS);
                    }
                }
                break;
            case QCARCAM_PARAM_VEHICLE_UPDATE_1:
                if (AIS_USR_STATE_UNINITIALIZED == pUsrCtxt->m_state)
                {
                    AIS_LOG(ENGINE, ERROR, "%s usrctxt %p in incorrect state %d",
                            __func__, pUsrCtxt, pUsrCtxt->m_state);
                    rc = CAMERA_EBADSTATE;
                }
                if (rc == CAMERA_SUCCESS)
                {
                    memcpy(pUsrCtxt->m_usrSettings.lvds_message,
                           p_value->lvds_message, (size_t)LVDS_VEHICLE_UPD_1_SIZE);

                    /* Send this parameter to sensor */
                    rc = AisInputConfigurer::GetInstance()->SetParam(pUsrCtxt,
                                  AIS_INPUT_CTRL_VEHICLE_UPDATE_1, NULL);
                    if (rc == CAMERA_SUCCESS)
                    {
                        USR_CTXT_SET_MASK(pUsrCtxt->m_usrSettings.bitmask, QCARCAM_PARAM_VEHICLE_UPDATE_1);
                    }
                }
                break;
            case QCARCAM_PARAM_VEHICLE_UPDATE_2:
                if (AIS_USR_STATE_UNINITIALIZED == pUsrCtxt->m_state)
                {
                    AIS_LOG(ENGINE, ERROR, "%s usrctxt %p in incorrect state %d",
                            __func__, pUsrCtxt, pUsrCtxt->m_state);
                    rc = CAMERA_EBADSTATE;
                }
                if (rc == CAMERA_SUCCESS)
                {
                    memcpy(pUsrCtxt->m_usrSettings.lvds_message,
                           p_value->lvds_message, (size_t)LVDS_VEHICLE_UPD_2_SIZE);

                    /* Send this parameter to sensor */
                    rc = AisInputConfigurer::GetInstance()->SetParam(pUsrCtxt,
                                  AIS_INPUT_CTRL_VEHICLE_UPDATE_2, NULL);
                    if (rc == CAMERA_SUCCESS)
                    {
                        USR_CTXT_SET_MASK(pUsrCtxt->m_usrSettings.bitmask, QCARCAM_PARAM_VEHICLE_UPDATE_2);
                    }
                }
                break;
            case QCARCAM_PARAM_PWR_SHUTDOWN_NOTIFICATION:
                if (AIS_USR_STATE_UNINITIALIZED == pUsrCtxt->m_state)
                {
                    AIS_LOG(ENGINE, ERROR, "%s usrctxt %p in incorrect state %d",
                            __func__, pUsrCtxt, pUsrCtxt->m_state);
                    rc = CAMERA_EBADSTATE;
                }
                if (rc == CAMERA_SUCCESS)
                {
                    memcpy(pUsrCtxt->m_usrSettings.lvds_message,
                           p_value->lvds_message, (size_t)LVDS_PWR_SHUTDOWN_NTF_SIZE);

                    /* Send this parameter to sensor */
                    rc = AisInputConfigurer::GetInstance()->SetParam(pUsrCtxt,
                                  AIS_INPUT_CTRL_PWR_SHUTDOWN_NOTIFICATION, NULL);
                    if (rc == CAMERA_SUCCESS)
                    {
                        USR_CTXT_SET_MASK(pUsrCtxt->m_usrSettings.bitmask, QCARCAM_PARAM_PWR_SHUTDOWN_NOTIFICATION);
                    }
                }
                break;
            case QCARCAM_PARAM_DIAGNOSTIC_REQUEST:
                if (AIS_USR_STATE_UNINITIALIZED == pUsrCtxt->m_state)
                {
                    AIS_LOG(ENGINE, ERROR, "%s usrctxt %p in incorrect state %d",
                            __func__, pUsrCtxt, pUsrCtxt->m_state);
                    rc = CAMERA_EBADSTATE;
                }
                if (rc == CAMERA_SUCCESS)
                {
                    memcpy(pUsrCtxt->m_usrSettings.lvds_message,
                           p_value->lvds_message, (size_t)LVDS_DIAGNOSTIC_REQUEST_SIZE);

                    /* Send this parameter to sensor */
                    rc = AisInputConfigurer::GetInstance()->SetParam(pUsrCtxt,
                                  AIS_INPUT_DIAGNOSTIC_REQUEST, NULL);
                    if (rc == CAMERA_SUCCESS)
                    {
                        USR_CTXT_SET_MASK(pUsrCtxt->m_usrSettings.bitmask, QCARCAM_PARAM_DIAGNOSTIC_REQUEST);
                    }
                }
                break;
            default:
                AIS_LOG(ENGINE, ERROR, "Unsupported param %d", param);
                rc = CAMERA_EUNSUPPORTED;
                break;
            }

            CameraUnlockMutex(pUsrCtxt->m_mutex);
        }

        PutUsrCtxt(pUsrCtxt);
    }
    else
    {
        AIS_LOG(ENGINE, ERROR, "Invalid hndl %p", hndl);
        rc = CAMERA_EBADHANDLE;
    }
    return rc;
}

///////////////////////////////////////////////////////////////////////////////
/// ais_s_buffers
///
/// @brief Set buffers
///
/// @param hndl       Handle of input
/// @param p_buffers  Pointer to set buffers structure
///
/// @return CAMERA_SUCCESS if successful
///////////////////////////////////////////////////////////////////////////////
CameraResult AisEngine::ais_s_buffers(qcarcam_hndl_t hndl, qcarcam_buffers_t* p_buffers)
{
    CameraResult rc = CAMERA_SUCCESS;
    AisUsrCtxt* pUsrCtxt;

    AIS_API_ENTER_HNDL(hndl);

    pUsrCtxt = GetUsrCtxt(hndl);
    if (pUsrCtxt)
    {
        CameraLockMutex(pUsrCtxt->m_mutex);

        /*check we are in correct state*/
        if (!p_buffers)
        {
            AIS_LOG(ENGINE, ERROR, "p_buffers is NULL");
            rc = CAMERA_EMEMPTR;
        }
        else if (AIS_USR_STATE_OPENED != pUsrCtxt->m_state &&
            AIS_USR_STATE_RESERVED != pUsrCtxt->m_state)
        {
            AIS_LOG(ENGINE, ERROR, "Usrctxt %p in incorrect state %d",
                    pUsrCtxt, pUsrCtxt->m_state);
            rc = CAMERA_EBADSTATE;
        }
        else if (p_buffers->n_buffers < MIN_USR_NUMBER_OF_BUFFERS || p_buffers->n_buffers > QCARCAM_MAX_NUM_BUFFERS)
        {
            AIS_LOG(ENGINE, ERROR, "Invalid number of buffers set [%d] for user %p. Need in range [%d->%d]",
                    p_buffers->n_buffers, pUsrCtxt, MIN_USR_NUMBER_OF_BUFFERS, QCARCAM_MAX_NUM_BUFFERS);
            rc = CAMERA_EBADPARM;
        }
        else
        {
            AisBufferList* pBufferList;

            pBufferList = pUsrCtxt->m_bufferList[AIS_BUFLIST_OUTPUT_USR];
            if (pBufferList->m_nBuffers)
            {
                AIS_LOG(ENGINE, HIGH, "ais_s_buffers usrctxt %p unmap buffers", pUsrCtxt);
                rc = AisBufferManager::UnmapBuffers(pBufferList);
            }

            rc = AisBufferManager::MapBuffers(pBufferList, p_buffers);

        }

        CameraUnlockMutex(pUsrCtxt->m_mutex);

        PutUsrCtxt(pUsrCtxt);
    }
    else
    {
        AIS_LOG(ENGINE, ERROR, "Invalid hndl %p", hndl);
        rc = CAMERA_EBADHANDLE;
    }
    return rc;
}

///////////////////////////////////////////////////////////////////////////////
/// ais_s_input_buffers
///
/// @brief Set buffers
///
/// @param hndl       Handle of input
/// @param p_buffers  Pointer to set buffers structure
///
/// @return CAMERA_SUCCESS if successful
///////////////////////////////////////////////////////////////////////////////
CameraResult AisEngine::ais_s_input_buffers(qcarcam_hndl_t hndl, qcarcam_buffers_t* p_buffers)
{
    CameraResult rc = CAMERA_SUCCESS;
    AisUsrCtxt* pUsrCtxt;

    AIS_API_ENTER_HNDL(hndl);

    pUsrCtxt = GetUsrCtxt(hndl);
    if (pUsrCtxt)
    {
        /*check we are in correct state*/
        if (!p_buffers)
        {
            AIS_LOG(ENGINE, ERROR, "p_buffers is NULL");
            rc = CAMERA_EMEMPTR;
        }
        else if (AIS_USR_STATE_OPENED != pUsrCtxt->m_state &&
            AIS_USR_STATE_RESERVED != pUsrCtxt->m_state)
        {
            AIS_LOG(ENGINE, ERROR, "Usrctxt %p in incorrect state %d",
                    pUsrCtxt, pUsrCtxt->m_state);
            rc = CAMERA_EBADSTATE;
        }
        else if (!pUsrCtxt->m_bufferList[AIS_BUFLIST_INPUT_USR])
        {
            AIS_LOG(ENGINE, ERROR, "Input does not allow injection");
            rc = CAMERA_EUNSUPPORTED;
        }
        else if (p_buffers->n_buffers < MIN_USR_NUMBER_OF_INPUT_BUFFERS || p_buffers->n_buffers > QCARCAM_MAX_NUM_BUFFERS)
        {
            AIS_LOG(ENGINE, ERROR, "Invalid number of buffers set [%d] for user %p. Need in range [%d->%d]",
                    p_buffers->n_buffers, pUsrCtxt, MIN_USR_NUMBER_OF_BUFFERS, QCARCAM_MAX_NUM_BUFFERS);
            rc = CAMERA_EBADPARM;
        }
        else
        {
            AisBufferList* pBufferList;

            pBufferList = pUsrCtxt->m_bufferList[AIS_BUFLIST_INPUT_USR];
            if (pBufferList->m_nBuffers)
            {
                AIS_LOG(ENGINE, HIGH, "ais_s_buffers usrctxt %p unmap buffers", pUsrCtxt);
                rc = AisBufferManager::UnmapBuffers(pBufferList);
            }

            rc = AisBufferManager::MapBuffers(pBufferList, p_buffers);
        }

        CameraUnlockMutex(pUsrCtxt->m_mutex);

        PutUsrCtxt(pUsrCtxt);
    }
    else
    {
        AIS_LOG(ENGINE, ERROR, "Invalid hndl %p", hndl);
        rc = CAMERA_EBADHANDLE;
    }
    return rc;
}

///////////////////////////////////////////////////////////////////////////////
/// ais_start
///
/// @brief Start input
///
/// @param hndl       Handle of input
///
/// @return CAMERA_SUCCESS if successful
///////////////////////////////////////////////////////////////////////////////
CameraResult AisEngine::ais_start(qcarcam_hndl_t hndl)
{
    CameraResult rc = CAMERA_SUCCESS;
    AisUsrCtxt* pUsrCtxt;

    AIS_API_ENTER_HNDL(hndl);

    pUsrCtxt = GetUsrCtxt(hndl);
    if (pUsrCtxt)
    {

        CameraLockMutex(pUsrCtxt->m_mutex);

        AisBufferList* p_buffer_list;
        p_buffer_list = pUsrCtxt->m_bufferList[AIS_BUFLIST_OUTPUT_USR];

        if (AIS_USR_STATE_OPENED != pUsrCtxt->m_state &&
            AIS_USR_STATE_RESERVED != pUsrCtxt->m_state)
        {
            AIS_LOG(ENGINE, ERROR, "Usrctxt %p in incorrect state %d",
                    pUsrCtxt, pUsrCtxt->m_state);
            CameraUnlockMutex(pUsrCtxt->m_mutex);
            rc = CAMERA_EBADSTATE;
        }
        else if (!p_buffer_list->m_nBuffers)
        {
            AIS_LOG(ENGINE, ERROR, "Usrctxt %p no buffers set",
                                pUsrCtxt);
            CameraUnlockMutex(pUsrCtxt->m_mutex);
            rc = CAMERA_EBADSTATE;
        }
        else
        {
            /*reserve first*/
            rc = pUsrCtxt->Reserve();
            CameraUnlockMutex(pUsrCtxt->m_mutex);

            Lock();

            /*configure and start*/
            if (CAMERA_SUCCESS == rc)
            {
                PowerResumeForStart(pUsrCtxt);
                CameraLockMutex(m_mutex);
                rc = pUsrCtxt->Start();
                CameraUnlockMutex(m_mutex);

                if (CAMERA_SUCCESS != rc)
                {
                    CameraLockMutex(pUsrCtxt->m_mutex);
                    (void)pUsrCtxt->Release();
                    CameraUnlockMutex(pUsrCtxt->m_mutex);
                }
            }
            Unlock();
        }

        PutUsrCtxt(pUsrCtxt);

        AIS_LOG_ON_ERR(ENGINE, (CAMERA_SUCCESS != rc), "Failed to start usrctx %p rc=%d", pUsrCtxt, rc);
    }
    else
    {
        AIS_LOG(ENGINE, ERROR, "Invalid hndl %p", hndl);
        rc = CAMERA_EBADHANDLE;
    }

    return rc;
}

///////////////////////////////////////////////////////////////////////////////
/// ais_stop
///
/// @brief Stop input that was started
///
/// @param hndl       Handle of input
///
/// @return CAMERA_SUCCESS if successful
///////////////////////////////////////////////////////////////////////////////
CameraResult AisEngine::ais_stop(qcarcam_hndl_t hndl)
{
    CameraResult rc = CAMERA_SUCCESS;
    AisUsrCtxt* pUsrCtxt;

    AIS_API_ENTER_HNDL(hndl);

    pUsrCtxt = GetUsrCtxt(hndl);
    if (pUsrCtxt)
    {
        CameraResult tmpRet = CAMERA_SUCCESS;

        CameraLockMutex(pUsrCtxt->m_mutex);

        if (pUsrCtxt->m_state != AIS_USR_STATE_STREAMING &&
            pUsrCtxt->m_state != AIS_USR_STATE_PAUSED &&
            pUsrCtxt->m_state != AIS_USR_STATE_ERROR)

        {
            AIS_LOG(ENGINE, ERROR, "Usrctxt %p in incorrect state %d",
                                pUsrCtxt, pUsrCtxt->m_state);
            CameraUnlockMutex(pUsrCtxt->m_mutex);
            rc = CAMERA_EBADSTATE;
        }
        else
        {

            //wait for any ppjob in progress to finish
            pUsrCtxt->m_state = AIS_USR_STATE_STOP_PENDING;

            while (pUsrCtxt->m_ppjobInProgress > 0)
            {
                AIS_LOG(ENGINE, ERROR, "Wait for pproc jobinprogress %d", pUsrCtxt->m_ppjobInProgress);
                CameraUnlockMutex(pUsrCtxt->m_mutex);
                CameraSleep(1);
                CameraLockMutex(pUsrCtxt->m_mutex);
            }

            CameraUnlockMutex(pUsrCtxt->m_mutex);

            Lock();

            CameraLockMutex(pUsrCtxt->m_mutex);
            tmpRet = pUsrCtxt->Stop();
            if (rc == CAMERA_SUCCESS) { rc = tmpRet;}
            CameraUnlockMutex(pUsrCtxt->m_mutex);

            PowerSuspendForStop(pUsrCtxt);

            CameraLockMutex(pUsrCtxt->m_mutex);
            tmpRet = pUsrCtxt->Release();
            if (rc == CAMERA_SUCCESS) { rc = tmpRet;}
            CameraUnlockMutex(pUsrCtxt->m_mutex);

            Unlock();
        }

        PutUsrCtxt(pUsrCtxt);
    }
    else
    {
        AIS_LOG(ENGINE, ERROR, "Invalid hndl %p", hndl);
        rc = CAMERA_EBADHANDLE;
    }
    return rc;
}

///////////////////////////////////////////////////////////////////////////////
/// ais_pause
///
/// @brief Pause input that was started. Does not relinquish resource
///
/// @param hndl       Handle of input
///
/// @return CAMERA_SUCCESS if successful
///////////////////////////////////////////////////////////////////////////////
CameraResult AisEngine::ais_pause(qcarcam_hndl_t hndl)
{
    CameraResult rc = CAMERA_SUCCESS;
    AisUsrCtxt* pUsrCtxt;

    AIS_API_ENTER_HNDL(hndl);

    pUsrCtxt = GetUsrCtxt(hndl);
    if (pUsrCtxt)
    {
        CameraLockMutex(pUsrCtxt->m_mutex);

        /*must be streaming to pause*/
        if (pUsrCtxt->m_state != AIS_USR_STATE_STREAMING)
        {
            AIS_LOG(ENGINE, ERROR, "Usrctxt %p in incorrect state %d",
                                pUsrCtxt, pUsrCtxt->m_state);
            rc = CAMERA_EBADSTATE;
            CameraUnlockMutex(pUsrCtxt->m_mutex);
        }
        else
        {
            //wait for any ppjob in progress to finish
            pUsrCtxt->m_state = AIS_USR_STATE_PAUSE_PENDING;

            while (pUsrCtxt->m_ppjobInProgress > 0)
            {
                AIS_LOG(ENGINE, ERROR, "Wait for pproc jobinprogress %d", pUsrCtxt->m_ppjobInProgress);
                CameraUnlockMutex(pUsrCtxt->m_mutex);
                CameraSleep(1);
                CameraLockMutex(pUsrCtxt->m_mutex);
            }

            CameraUnlockMutex(pUsrCtxt->m_mutex);

            Lock();

            CameraLockMutex(pUsrCtxt->m_mutex);
            rc = pUsrCtxt->Pause();
            CameraUnlockMutex(pUsrCtxt->m_mutex);
            Unlock();
        }

        PutUsrCtxt(pUsrCtxt);
    }
    else
    {
        AIS_LOG(ENGINE, ERROR, "Invalid hndl %p", hndl);
        rc = CAMERA_EBADHANDLE;
    }

    return rc;
}

///////////////////////////////////////////////////////////////////////////////
/// ais_resume
///
/// @brief Resumes input that was paused
///
/// @param hndl       Handle of input
///
/// @return CAMERA_SUCCESS if successful
///////////////////////////////////////////////////////////////////////////////
CameraResult AisEngine::ais_resume(qcarcam_hndl_t hndl)
{
    CameraResult rc = CAMERA_SUCCESS;
    AisUsrCtxt* pUsrCtxt;

    AIS_API_ENTER_HNDL(hndl);

    pUsrCtxt = GetUsrCtxt(hndl);
    if (pUsrCtxt)
    {
        CameraLockMutex(pUsrCtxt->m_mutex);

        /*must be in paused state to resume*/
        if (pUsrCtxt->m_state != AIS_USR_STATE_PAUSED)
        {
            rc = CAMERA_EBADSTATE;
            CameraUnlockMutex(pUsrCtxt->m_mutex);
        }
        else
        {
            CameraUnlockMutex(pUsrCtxt->m_mutex);

            Lock();
            CameraLockMutex(pUsrCtxt->m_mutex);
            rc = pUsrCtxt->Resume();
            CameraUnlockMutex(pUsrCtxt->m_mutex);
            Unlock();
        }

        PutUsrCtxt(pUsrCtxt);
    }
    else
    {
        AIS_LOG(ENGINE, ERROR, "Invalid hndl %p", hndl);
        rc = CAMERA_EBADHANDLE;
    }
    return rc;
}

///////////////////////////////////////////////////////////////////////////////
/// ais_get_frame
///
/// @brief Get available frame
///
/// @param hndl          Handle of input
/// @param p_frame_info  Pointer to frame information that will be filled
/// @param timeout       Max wait time in ms for frame to be available before timeout
/// @param flags         Flags
///
/// @return CAMERA_SUCCESS if successful; CAMERA_EEXPIRED if timeout
///////////////////////////////////////////////////////////////////////////////
CameraResult AisEngine::ais_get_frame(qcarcam_hndl_t hndl,
        qcarcam_frame_info_t* p_frame_info,
        unsigned long long int timeout,
        unsigned int flags)
{
    CameraResult rc = CAMERA_SUCCESS;
    struct timespec t;
    struct timespec to;
    AisUsrCtxt* pUsrCtxt;

    AIS_API_ENTER_HNDL(hndl);

    pUsrCtxt = GetUsrCtxt(hndl);
    if (pUsrCtxt)
    {
        if (!p_frame_info)
        {
            AIS_LOG(ENGINE, ERROR, "p_frame_info is null");
            PutUsrCtxt(pUsrCtxt);
            return CAMERA_EMEMPTR;
        }

        CameraLockMutex(pUsrCtxt->m_mutex);

        /*must be started to be able to get frame*/
        if (pUsrCtxt->m_state != AIS_USR_STATE_STREAMING)
        {
            AIS_LOG(ENGINE, ERROR, "Usrctxt %p in incorrect state %d",
                                pUsrCtxt, pUsrCtxt->m_state);
            CameraUnlockMutex(pUsrCtxt->m_mutex);
            if ((pUsrCtxt->m_eventCbFcn && (pUsrCtxt->m_eventMask & QCARCAM_EVENT_ERROR)) &&
                (pUsrCtxt->m_state == AIS_USR_STATE_ERROR))
            {
                AIS_LOG(ENGINE, ERROR, "Notify QCARCAM_FATAL_ERROR due to incorrect state(AIS_USR_STATE_ERROR)");
                qcarcam_event_payload_t input_event;
                input_event.uint_payload = QCARCAM_FATAL_ERROR;
                pUsrCtxt->m_eventCbFcn(pUsrCtxt->m_qcarcamHndl, QCARCAM_EVENT_ERROR, &input_event);
            }
            PutUsrCtxt(pUsrCtxt);
            return CAMERA_EBADSTATE;
        }

        CameraUnlockMutex(pUsrCtxt->m_mutex);

        if (timeout != QCARCAM_TIMEOUT_NO_WAIT && timeout != QCARCAM_TIMEOUT_INIFINITE)
        {
#ifndef __INTEGRITY
            if (-1 == clock_gettime(CLOCK_MONOTONIC, &to))
#else
            if (-1 == clock_gettime(CLOCK_REALTIME, &to))
#endif
            {
                AIS_LOG(ENGINE, ERROR, "clock_gettime failed: %s", strerror(errno));
                rc = ERRNO_TO_RESULT(errno);
            }
            else
            {
#if defined (__QNXNTO__)
                nsec2timespec(&t, timeout);
#else
                t.tv_sec = timeout / NANOSEC_TO_SEC;
                t.tv_nsec = timeout % NANOSEC_TO_SEC;
#endif

                AIS_LOG(ENGINE, LOW, "t.tv_sec %d t.tv_nsec %d: timeout %d ns ",
                    t.tv_sec,  t.tv_nsec, timeout);

                to.tv_sec  += t.tv_sec;
                to.tv_nsec += t.tv_nsec;
                if (to.tv_nsec >= NANOSEC_TO_SEC)
                {
                    to.tv_sec  += 1;
                    to.tv_nsec -= NANOSEC_TO_SEC;
                }
            }
        }

        if (CAMERA_SUCCESS == rc)
        {
            int result = EOK;
            boolean isEmpty = TRUE;

            pthread_mutex_lock(&pUsrCtxt->m_bufferDoneQMutex);

            do {
                /*in case of abort*/
                if (pUsrCtxt->m_state != AIS_USR_STATE_STREAMING)
                {
                    AIS_LOG(ENGINE, ERROR, "abort called %d", pUsrCtxt->m_state);
                    rc = CAMERA_ENOMORE;
                    isEmpty = TRUE;
                    break;
                }

                rc = CameraQueueIsEmpty(pUsrCtxt->m_bufferDoneQ, &isEmpty);

                if (isEmpty)
                {
                    if (QCARCAM_TIMEOUT_NO_WAIT == timeout)
                    {
                        rc = CAMERA_ENOMORE;
                    }
                    else if (QCARCAM_TIMEOUT_INIFINITE == timeout)
                    {
                        result = pthread_cond_wait(&pUsrCtxt->m_bufferDoneQCond,
                                &pUsrCtxt->m_bufferDoneQMutex);
                    }
                    else
                    {
                        result = pthread_cond_timedwait(&pUsrCtxt->m_bufferDoneQCond,
                                &pUsrCtxt->m_bufferDoneQMutex, &to);
                    }
                }
                else
                {
                    //Something in Q, break out of loop
                    result = EOK;
                    break;
                }

                AIS_LOG(ENGINE, LOW, "ais_get_frame usrctxt %p isEmpty %d result %d rc %d",
                        pUsrCtxt, isEmpty, result, rc);

            } while (isEmpty && (EOK == result) && rc == CAMERA_SUCCESS);

            pthread_mutex_unlock(&pUsrCtxt->m_bufferDoneQMutex);

            if (EOK != result)
            {
                AIS_LOG(ENGINE, ERROR, "pthread_cond_wait failed: %s", strerror(result));
                rc = ERRNO_TO_RESULT(result);
                if (pUsrCtxt->m_input_signal_status == QCARCAM_INPUT_SIGNAL_VALID)
                    pUsrCtxt->m_get_frame_err_cnt++;
            }
            else if(CAMERA_SUCCESS != rc)
            {
                AIS_LOG(ENGINE, ERROR, "CameraQueueIsEmpty call failed: %d", rc);
                if (pUsrCtxt->m_input_signal_status == QCARCAM_INPUT_SIGNAL_VALID)
                    pUsrCtxt->m_get_frame_err_cnt++;
            }
            else if (!isEmpty)
            {
                rc = CameraQueueDequeue(pUsrCtxt->m_bufferDoneQ, p_frame_info);

                if (rc == CAMERA_SUCCESS)
                {
                    AisBufferList* p_buffer_list;
                    p_buffer_list = pUsrCtxt->m_bufferList[AIS_BUFLIST_OUTPUT_USR];

                    rc = p_buffer_list->SetBufferState(p_frame_info->idx, AIS_USER_ACQUIRED);
                    pUsrCtxt->m_get_frame_err_cnt = 0;
                }

            }

            if ( pUsrCtxt->m_eventCbFcn && (pUsrCtxt->m_get_frame_err_cnt >  GET_FRAME_ERR_COUNTER) &&
                 pUsrCtxt->m_input_signal_status == QCARCAM_INPUT_SIGNAL_VALID )
            {
                AIS_LOG(ENGINE, ERROR, "Notify QCARCAM_EVENT_GET_FRAME_ERROR counter=%d", pUsrCtxt->m_get_frame_err_cnt);
                qcarcam_event_payload_t input_event;
                input_event.uint_payload = QCARCAM_GET_FRAME_ERROR;
                pUsrCtxt->m_eventCbFcn(pUsrCtxt->m_qcarcamHndl, QCARCAM_EVENT_ERROR, &input_event);
                pUsrCtxt->m_get_frame_err_cnt = 0;
            }

            AIS_LOG(ENGINE, LOW, "ais_get_frame usrctxt %p rc=%d, idx=%d", pUsrCtxt, rc, p_frame_info->idx);
        }
        PutUsrCtxt(pUsrCtxt);
    }
    else
    {
        AIS_LOG(ENGINE, ERROR, "Invalid hndl %p", hndl);
        rc = CAMERA_EBADHANDLE;
    }
    return rc;
}

///////////////////////////////////////////////////////////////////////////////
/// ais_release_frame
///
/// @brief Re-enqueue frame buffers
///
/// @param hndl       Handle of input
/// @param idx        Index into the qcarcam_buffers_t buffers table to reenqueue
///
/// @return CAMERA_SUCCESS if successful
///////////////////////////////////////////////////////////////////////////////
CameraResult AisEngine::ais_release_frame(qcarcam_hndl_t hndl, unsigned int idx)
{
    CameraResult rc = CAMERA_SUCCESS;
    AisUsrCtxt* pUsrCtxt;

    AIS_API_ENTER_HNDL(hndl);

    pUsrCtxt = GetUsrCtxt(hndl);
    if (pUsrCtxt)
    {
        CameraLockMutex(pUsrCtxt->m_mutex);

        /*must be streaming to be able to release frame*/
        if (pUsrCtxt->m_state != AIS_USR_STATE_STREAMING)
        {
            AIS_LOG(ENGINE, ERROR, "usrctxt %p in incorrect state %d",
                                pUsrCtxt, pUsrCtxt->m_state);
            rc = CAMERA_EBADSTATE;
        }
        else
        {
            AisBufferList* pBufferList = pUsrCtxt->m_bufferList[AIS_BUFLIST_OUTPUT_USR];
            if (pBufferList->GetBufferState(idx) == AIS_USER_ACQUIRED)
            {
                rc = pBufferList->PutBuf(pUsrCtxt, pBufferList, idx);

                if( rc != CAMERA_SUCCESS)
                {
                    AIS_LOG(ENGINE, ERROR, "PutBuf %u failed %d", idx, rc);
                }
            }
            else
            {
                AIS_LOG(ENGINE, ERROR, "buffer %u has already been released", idx);
                rc = CAMERA_EBADSTATE;
            }

        }

        CameraUnlockMutex(pUsrCtxt->m_mutex);

        PutUsrCtxt(pUsrCtxt);
    }
    else
    {
        AIS_LOG(ENGINE, ERROR, "Invalid hndl %p", hndl);
        rc = CAMERA_EBADHANDLE;
    }
    return rc;
}

///////////////////////////////////////////////////////////////////////////////
/// ais_power_resume
///
/// @brief power resume handle to input
///
/// @param hndl   Handle of input that was opened
///
/// @return CAMERA_SUCCESS if successful
///////////////////////////////////////////////////////////////////////////////
CameraResult AisEngine::ais_power_resume(qcarcam_hndl_t hndl)
{
    CameraResult rc = CAMERA_SUCCESS;
    AisUsrCtxt* pUsrCtxt;

    AIS_API_ENTER_HNDL(hndl);

    pUsrCtxt = GetUsrCtxt(hndl);
    if (pUsrCtxt)
    {
        Lock();
        if (0 == m_clientCount)
        {
           /*If detection of pending suspend, cancel delayed suspend*/
           if (AIS_ENGINE_STATE_DETECTION_PENDING == m_state ||
               AIS_ENGINE_STATE_SUSPEND_PENDING == m_state)
           {
               m_state = AIS_ENGINE_STATE_READY;
               CameraSetSignal(m_delaySuspend);
           }
           else
           {
               PowerResume(CAMERA_POWER_RESUME_DEFAULT);
               AIS_LOG(ENGINE, HIGH, "Powerresume default = %d", CAMERA_POWER_RESUME_DEFAULT);
           }
        }
        m_clientCount++;
        Unlock();
        PutUsrCtxt(pUsrCtxt);
    }
    else
    {
        AIS_LOG(ENGINE, ERROR, "Invalid hndl %p", hndl);
        rc = CAMERA_EBADHANDLE;
    }

    return rc;
}

///////////////////////////////////////////////////////////////////////////////
/// ais_power_suspend
///
/// @brief power suspend handle to input
///
/// @param hndl   Handle of input that was opened
///
/// @return CAMERA_SUCCESS if successful
///////////////////////////////////////////////////////////////////////////////
CameraResult AisEngine::ais_power_suspend(qcarcam_hndl_t hndl)
{
    CameraResult rc = CAMERA_SUCCESS;
    AisUsrCtxt* pUsrCtxt;

    AIS_API_ENTER_HNDL(hndl);

    pUsrCtxt = GetUsrCtxt(hndl);
    if (pUsrCtxt)
    {
        Lock();
        if (1 == m_clientCount)
        {
            m_clientCount = 0;
            PowerSuspend(CAMERA_POWER_SUSPEND_DEFAULT);
        }
        if (m_clientCount)
            m_clientCount--;
        Unlock();
        PutUsrCtxt(pUsrCtxt);
    }
    else
    {
        AIS_LOG(ENGINE, ERROR, "Invalid hndl %p", hndl);
        rc = CAMERA_EBADHANDLE;
    }

    return rc;
}

//////////////////////////////////////////////////////////////////////////////////
/// INTERNAL ENGINE FUNCTIONS
//////////////////////////////////////////////////////////////////////////////////

/**
 * FindUsrCtxt
 *
 * @brief Returns user context that first matches the match_func
 *
 * @note: Caller must call PutUsrCtxt() on returned context when done
 *
 * @param match_func  match function
 * @param match       match function argument

 * @return AisUsrCtxt*     NULL if not found
 */
AisUsrCtxt* AisEngine::FindUsrCtxt(ais_usr_ctxt_match_func match_func, void* match)
{
    uint32 idx;
    AisUsrCtxt* pUsrCtxt;

    for (idx = 0; idx < MAX_USR_CONTEXTS; idx++)
    {
        pUsrCtxt = AcquireUsrCtxt(idx);
        if (pUsrCtxt)
        {
            if (match_func(pUsrCtxt, match))
            {
                return pUsrCtxt;
            }
            RelinquishUsrCtxt(idx);
        }
    }

    return NULL;
}

/**
 * TraverseUsrCtxt
 *
 * @brief Executes op_func for all contexts that match the match_func
 *
 * @param match_func match function
 * @param match match data parameter
 * @param op_func operate function
 * @param user_data operate function parameter
 *
 * @return boolean TRUE if callback success
 */
uint32 AisEngine::TraverseUsrCtxt(ais_usr_ctxt_match_func match_func, void* match,
        ais_usr_ctxt_operate_func op_func, void* user_data)
{
    uint32 idx;
    boolean ret = FALSE;
    AisUsrCtxt* pUsrCtxt;

    for (idx = 0; idx < MAX_USR_CONTEXTS; idx++)
    {
        pUsrCtxt = AcquireUsrCtxt(idx);
        if (pUsrCtxt)
        {
            if (match_func(pUsrCtxt, match))
            {
                CameraLockMutex(pUsrCtxt->m_mutex);
                ret = op_func(pUsrCtxt, user_data);
                CameraUnlockMutex(pUsrCtxt->m_mutex);
            }
            RelinquishUsrCtxt(idx);
        }
    }

    return ret;
}

/**
 * AisUsrCtxtMatchCsid
 *
 * @brief Matches user context using csid core
 *
 * @param pUsrCtxt
 * @param match  (AisEventIfeErrorType*)
 * @return boolean TRUE if match
 */
static boolean AisUsrCtxtMatchCsid(AisUsrCtxt* pUsrCtxt, void* match)
{
    boolean bFound = FALSE;
    uint32 streamIdx;

    for (streamIdx = 0; streamIdx < pUsrCtxt->m_numStreams; streamIdx++)
    {
        if (pUsrCtxt->m_streams[streamIdx].resources.csid == ((AisEventIfeErrorType*)match)->ifeCore)
        {
            bFound = TRUE;
            break;
        }
    }

    return bFound;
}

/**
 * AisUsrCtxtMatchIfe
 *
 * @brief Matches user context using ifeid
 *
 * @param usr_ctxt
 * @param match  (AisEventSofType*)
 * @return boolean TRUE if match
 */
static boolean AisUsrCtxtMatchIfe(AisUsrCtxt* pUsrCtxt, void* match)
{
    boolean bFound = FALSE;
    uint32 streamIdx;

    for (streamIdx = 0; streamIdx < pUsrCtxt->m_numStreams; streamIdx++)
    {
        AisIfeStreamType* pIfeStream = &pUsrCtxt->m_streams[streamIdx].resources.ife_stream;
        if ((pIfeStream->ifeCore == ((AisEventSofType*)match)->ifeCore) &&
            (pIfeStream->ifeInterf == ((AisEventSofType*)match)->ifeInput))
        {
            bFound = TRUE;
            break;
        }
    }

    return bFound;
}

/**
 * AisUsrCtxtSendErrorCb
 *
 * @brief handles kinds of errors. Notifies users they have been aborted and enters user
 * context state machine to error state. User will have to take appropriate measures.
 * Usually it is stop/start use case or close it.
 * @param pUsrCtxt
 * @param user_data
 * @return boolean TRUE if success
 */
static boolean AisUsrCtxtSendErrorCb(AisUsrCtxt* pUsrCtxt, void* user_data)
{
    boolean bSendError = FALSE;
    AIS_LOG(ENGINE, HIGH, "Error for context %p", pUsrCtxt);

    CameraLockMutex(pUsrCtxt->m_mutex);
    if (AIS_USR_STATE_STREAMING == pUsrCtxt->m_state)
    {
        pUsrCtxt->m_state = AIS_USR_STATE_ERROR;
        bSendError = TRUE;
    }
    CameraUnlockMutex(pUsrCtxt->m_mutex);

    if (bSendError)
    {
        if (pUsrCtxt->m_eventCbFcn && (pUsrCtxt->m_eventMask & QCARCAM_EVENT_ERROR))
        {
            AIS_LOG(ENGINE, HIGH, "Send error for context %p", pUsrCtxt);
            pUsrCtxt->m_eventCbFcn(pUsrCtxt->m_qcarcamHndl, QCARCAM_EVENT_ERROR, (qcarcam_event_payload_t*)user_data);
        }
    }

    return TRUE;
}

/**
 * AisUsrCtxtMatchInputStatus
 *
 * @brief Matches user context with same sensor
 *
 * @param pUsrCtxt
 * @param match  (AisEventInputSignalType*)
 * @return boolean TRUE if match
 */
static boolean AisUsrCtxtMatchInputStatus(AisUsrCtxt* pUsrCtxt, void* match)
{
    boolean bFound = FALSE;
    uint32 streamIdx;

    for (streamIdx = 0; streamIdx < pUsrCtxt->m_numStreams; streamIdx++)
    {
        if ((pUsrCtxt->m_streams[streamIdx].inputCfg.devId == ((AisEventInputSignalType*)match)->devId) &&
            (pUsrCtxt->m_streams[streamIdx].inputCfg.srcId == ((AisEventInputSignalType*)match)->srcId))
        {
            bFound = TRUE;
            break;
        }
    }

    return bFound;
}

/**
*
 * AisUsrCtxtMatchVendorEvent
 *
 * @brief Matches user context with same sensor
 *
 * @param pUsrCtxt
 * @param match  (AisEventVendorType*)
 * @return boolean TRUE if match
 */
static boolean AisUsrCtxtMatchVendorEvent(AisUsrCtxt* pUsrCtxt, void* match)
{
    boolean bFound = FALSE;
    uint32 streamIdx;

    for (streamIdx = 0; streamIdx < pUsrCtxt->m_numStreams; streamIdx++)
    {
        if ((pUsrCtxt->m_streams[streamIdx].inputCfg.devId == ((AisEventVendorType*)match)->dev_id) &&
            (pUsrCtxt->m_streams[streamIdx].inputCfg.srcId == ((AisEventVendorType*)match)->src_id))
        {
            bFound = TRUE;
            break;
        }
    }

    return bFound;
}


/**
 * ais_usr_ctxt_input_status
 *
 * @brief handles input signal changes. Notifies users they have been aborted and initiates recovery
 *
 * @param pUsrCtxt
 * @param user_data
 * @return boolean TRUE if success
 */
static boolean AisUsrCtxtInputStatus(AisUsrCtxt* pUsrCtxt, void* user_data)
{
    qcarcam_event_payload_t *input_event = (qcarcam_event_payload_t*)user_data;

    if (((old_counter > input_event->counter) && !(old_counter==0xFFFFFFFF)) ||
        (old_counter == 0 && input_event->counter == 0xFFFFFFFF)){
        AIS_LOG(ENGINE, ERROR, "notification order is inversed");
        goto end;
    }

    if (pUsrCtxt->m_eventCbFcn && (pUsrCtxt->m_eventMask & QCARCAM_EVENT_INPUT_SIGNAL))
    {
        AIS_LOG(ENGINE, HIGH, "Send input Status for context %p", pUsrCtxt);
        pUsrCtxt->m_eventCbFcn(pUsrCtxt->m_qcarcamHndl, QCARCAM_EVENT_INPUT_SIGNAL, (qcarcam_event_payload_t*)user_data);
        pUsrCtxt->m_input_signal_status = input_event->uint_payload;
        old_counter = input_event->counter;
    }

end:
    return TRUE;
}

/**
*
 * AisUsrCtxtVendorEvent
 *
 * @brief handles vendor event.
 *
 * @param pUsrCtxt
 * @param user_data
 * @return boolean TRUE if success
 */
static boolean AisUsrCtxtVendorEvent(AisUsrCtxt* pUsrCtxt, void* user_data)
{
    if (pUsrCtxt->m_eventCbFcn && (pUsrCtxt->m_eventMask & QCARCAM_EVENT_VENDOR))
    {
        AIS_LOG(ENGINE, HIGH, "Send vendor event for context %p", pUsrCtxt);
        pUsrCtxt->m_eventCbFcn(pUsrCtxt->m_qcarcamHndl, QCARCAM_EVENT_VENDOR, (qcarcam_event_payload_t*)user_data);
    }

    return TRUE;
}


/**
 * ais_usr_ctxt_match_ife_frame_done

 *
 * @brief Matches user context with ife frame done event
 *
 * @param usr_ctxt
 * @param match  (AisEventFrameDoneType*)
 * @return boolean TRUE if match
 */
static boolean AisUsrCtxtMatchIfeFrameDone(AisUsrCtxt* pUsrCtxt, void* match)
{
    boolean bFound = FALSE;

    if (AIS_USR_STATE_STREAMING == pUsrCtxt->m_state)
    {
        uint32 streamIdx;

        for (streamIdx = 0; streamIdx < pUsrCtxt->m_numStreams; streamIdx++)
        {
            AisIfeStreamType* pIfeStream = &pUsrCtxt->m_streams[streamIdx].resources.ife_stream;
            if ((pIfeStream->ifeCore == ((AisEventFrameDoneType*)match)->ifeCore) &&
                (pIfeStream->ifeOutput == ((AisEventFrameDoneType*)match)->ifeOutput))
            {
                bFound = TRUE;
                break;
            }
        }
    }

    return bFound;
}

/**
 * AisUsrCtxtMatchIfeError
 *
 * @brief Matches user context with ife error event
 *
 * @param pUsrCtxt
 * @param match  (AisEventIfeErrorType*)
 * @return boolean TRUE if match
 */
static boolean AisUsrCtxtMatchIfeError(AisUsrCtxt* pUsrCtxt, void* match)
{
    boolean bFound = FALSE;

    for (uint32 stream = 0; stream < pUsrCtxt->m_numStreams; stream++)
    {
        AisIfeStreamType* pIfeStream = &pUsrCtxt->m_streams[stream].resources.ife_stream;
        if ((pIfeStream->ifeCore == ((AisEventIfeErrorType*)match)->ifeCore) &&
            (pIfeStream->ifeOutput == ((AisEventIfeErrorType*)match)->ifeOutput))
        {
            bFound = TRUE;
            break;
        }
    }

    return bFound;
}

/**
 * AisUsrCtxtFieldInfoInsert
 *
 * @brief  insert field info into user context
 *
 * @param pUsrCtxt
 * @param AisFieldInfoType
 * @return CameraResult  CAMERA_SUCCESS on success
 */
static CameraResult AisUsrCtxtFieldInfoInsert(AisUsrCtxt* pUsrCtxt, AisFieldInfoType field_info)
{
    CameraResult result = CAMERA_SUCCESS;
    int i;

    //context must be streaming
    if (pUsrCtxt->m_state != AIS_USR_STATE_STREAMING)
    {
        AIS_LOG(ENGINE, HIGH, "Don't insert field info into context %p in bad state %d",
                        pUsrCtxt, pUsrCtxt->m_state);
        return CAMERA_EBADSTATE;
    }

    for (i = 0; i < AIS_FIELD_BUFFER_SIZE; i++)
    {
        if (pUsrCtxt->m_fieldInfo[i].valid != TRUE)
        {
            pUsrCtxt->m_fieldInfo[i] = field_info;
            pUsrCtxt->m_fieldInfo[i].valid = TRUE;
            AIS_LOG(ENGINE, MED, "Insert [%d]: %llu, %llu, %d %d",
                i, pUsrCtxt->m_fieldInfo[i].sof_ts/1000,
                pUsrCtxt->m_fieldInfo[i].field_ts/1000,
                pUsrCtxt->m_fieldInfo[i].target_frame_id,
                pUsrCtxt->m_fieldInfo[i].even_field);
            break;
        }
    }

    if (i == AIS_FIELD_BUFFER_SIZE)
    {
        int min_idx = 0;
        uint64_t min_sof_ts = pUsrCtxt->m_fieldInfo[0].sof_ts;
        for (i = 1; i < AIS_FIELD_BUFFER_SIZE; i++)
        {
            if (pUsrCtxt->m_fieldInfo[i].sof_ts < min_sof_ts)
            {
                min_sof_ts = pUsrCtxt->m_fieldInfo[i].sof_ts;
                min_idx = i;
            }
        }
        pUsrCtxt->m_fieldInfo[min_idx] = field_info;
        pUsrCtxt->m_fieldInfo[min_idx].valid = TRUE;
        AIS_LOG(ENGINE, MED, "Overwrite [%d]: %llu, %llu, %d %d",
            min_idx, pUsrCtxt->m_fieldInfo[min_idx].sof_ts/1000,
            pUsrCtxt->m_fieldInfo[min_idx].field_ts/1000,
            pUsrCtxt->m_fieldInfo[min_idx].target_frame_id,
            pUsrCtxt->m_fieldInfo[min_idx].even_field);
    }

    return result;
}

/**
 * AisUsrCtxtCalcField
 *
 * @brief figure out field type in the current frame
 *
 * @param pUsrCtxt
 * @param AisEventFrameDoneType
 * @return CameraResult  CAMERA_SUCCESS on success
 */
static CameraResult AisUsrCtxtCalcField(AisUsrCtxt* pUsrCtxt, AisEventFrameDoneType* pFrameDone)
{
    CameraResult result = CAMERA_SUCCESS;
    int i, temp_idx, f1_idx = -1;
    uint32_t frame_id = pFrameDone->frameInfo.seq_no;
    uint64_t frame_ts = pFrameDone->frameInfo.timestamp;
    AisFieldInfoType field_info;

    for (i = 0; i < AIS_FIELD_BUFFER_SIZE; i++)
    {
        if (pUsrCtxt->m_fieldInfo[i].valid == TRUE)
        {
            field_info = pUsrCtxt->m_fieldInfo[i];
            if (field_info.target_frame_id <= frame_id)
            {
                pUsrCtxt->m_fieldInfo[i].valid = FALSE;
                f1_idx = i;
            }
        }
    }

    if (f1_idx == -1)
    {
        pFrameDone->frameInfo.field_type = QCARCAM_FIELD_UNKNOWN;
        AIS_LOG(ENGINE, ERROR, "Not enough field info for current frame %d, %d, %llu", frame_id, f1_idx, frame_ts);
        for (i = 0; i < AIS_FIELD_BUFFER_SIZE; i++)
        {
            AIS_LOG(ENGINE, ERROR, "[%d]: %llu-%llu %d %d", i,
                           pUsrCtxt->m_fieldInfo[i].sof_ts, pUsrCtxt->m_fieldInfo[i].field_ts,
                           pUsrCtxt->m_fieldInfo[i].target_frame_id, pUsrCtxt->m_fieldInfo[i].even_field);
        }
    }
    else
    {
        pFrameDone->frameInfo.field_type = pUsrCtxt->m_fieldInfo[f1_idx].even_field ?
                                                       QCARCAM_FIELD_EVEN : QCARCAM_FIELD_ODD;
    }

    return result;
}

/**
 * QueueEvent
 *
 * @brief Queues events for engine
 *
 * @param pMsg
 *
 * @return CameraResult
 */
CameraResult AisEngine::QueueEvent(AisEventMsgType* pMsg)
{
    CameraResult result;

    AIS_LOG(ENGINE, LOW, "q_event %d", pMsg->eventId);

    result = CameraQueueEnqueue(m_eventQ[AIS_ENGINE_QUEUE_EVENTS], pMsg);
    if (result == CAMERA_SUCCESS)
    {
        result = CameraSetSignal(m_eventHandlerSignal);
    }
    else
    {
        AIS_LOG(ENGINE, ERROR,"Failed to enqueue event %d (%d)", pMsg->eventId, result);
    }
    return result;
}

/**
 * ProcessRawFrameDone
 *
 * @brief Process RAW frame done event. Queues new PPROC job.
 *
 * @param pMsg
 */
void AisEngine::ProcessRawFrameDone(AisEventMsgType* pMsg)
{
    AisUsrCtxt* pUsrCtxt;
    AisEventFrameDoneType* pFrameDone = &pMsg->payload.ifeFrameDone;

    pUsrCtxt = FindUsrCtxt(AisUsrCtxtMatchIfeFrameDone, pFrameDone);
    if (pUsrCtxt)
    {
        AisEventMsgType sNewJob = {};
        uint32 streamIdx;

        CameraLockMutex(pUsrCtxt->m_mutex);
        if (pUsrCtxt->m_state != AIS_USR_STATE_STREAMING)
        {
            AIS_LOG(ENGINE, HIGH, "ctxt %p aborted!", pUsrCtxt);
            CameraUnlockMutex(pUsrCtxt->m_mutex);
            PutUsrCtxt(pUsrCtxt);
            return;
        }

        if (pUsrCtxt->m_isPendingStart)
        {
            AIS_LOG(ENGINE, HIGH, "IFE %d Output %d First Frame buffer %d",
                    pFrameDone->ifeCore, pFrameDone->ifeOutput, pFrameDone->frameInfo.idx);
            pUsrCtxt->m_isPendingStart = FALSE;
        }

        for (streamIdx = 0; streamIdx < pUsrCtxt->m_numStreams; streamIdx++)
        {
            AisIfeStreamType* pIfeStream = &pUsrCtxt->m_streams[streamIdx].resources.ife_stream;
            if (pIfeStream->ifeCore == pFrameDone->ifeCore &&
                pIfeStream->ifeOutput == pFrameDone->ifeOutput)
            {
                break;
            }
        }

        if (streamIdx == pUsrCtxt->m_numStreams)
        {
            AIS_LOG(ENGINE, ERROR, "Could not find matching stream for FrameDone %d %d",
                    pFrameDone->ifeCore, pFrameDone->ifeOutput);
            streamIdx = 0;
        }

        if (pUsrCtxt->m_streams[streamIdx].inputCfg.inputModeInfo.interlaced)
        {
            AisUsrCtxtCalcField(pUsrCtxt, pFrameDone);
        }

        CameraUnlockMutex(pUsrCtxt->m_mutex);

        sNewJob.eventId = AIS_EVENT_PPROC_JOB;
        sNewJob.payload.pprocJob.pUsrCtxt = pUsrCtxt;
        sNewJob.payload.pprocJob.current_hop = 0;
        sNewJob.payload.pprocJob.streamIdx = streamIdx;
        sNewJob.payload.pprocJob.frameInfo = pFrameDone->frameInfo;
        sNewJob.payload.pprocJob.bufInIdx = pFrameDone->frameInfo.idx;
        QueueEvent(&sNewJob);
        //PutUsrCtxt(usr_ctxt); <== do not relinquish until PP job is complete!
    }
}

/**
 * ProcessPProcJob
 *
 * @brief Process PPROC Job
 *
 * @param pMsg
 */
void AisEngine::ProcessPProcJob(AisEventMsgType* pMsg)
{
    CameraResult result;
    AisEventPProcJobType* pPPJob = &pMsg->payload.pprocJob;
    AisUsrCtxt* pUsrCtxt = pPPJob->pUsrCtxt;
    //AcquireUsrCtxt() <== usr_ctxt was not relinquished yet, so do not need to re-acquire

    CameraLockMutex(pUsrCtxt->m_mutex);
    if (pUsrCtxt->m_state != AIS_USR_STATE_STREAMING)
    {
        AIS_LOG(ENGINE, HIGH, "job %p aborted!", pUsrCtxt);
        CameraUnlockMutex(pUsrCtxt->m_mutex);
        PutUsrCtxt(pUsrCtxt);
        return;
    }
    pUsrCtxt->m_ppjobInProgress++;
    CameraUnlockMutex(pUsrCtxt->m_mutex);


    pPPJob->pProcChain = &pUsrCtxt->m_pProcChainDef->pProcChain[pPPJob->current_hop];
    result = pPPJob->pProcChain->pPProc->ProcessEvent(pUsrCtxt, pMsg);

    //bail out on failure in one of the stages
    if (CAMERA_SUCCESS != result)
    {
        //ENEEDMORE is abort on purpose and need not print as error
        AIS_LOG_ON_ERR(ENGINE, (CAMERA_ENEEDMORE != result), "job %p failed on hop %d (%d)",
                pUsrCtxt, pPPJob->current_hop, result);

        CameraLockMutex(pUsrCtxt->m_mutex);
        pUsrCtxt->m_ppjobInProgress--;
        CameraUnlockMutex(pUsrCtxt->m_mutex);

        PutUsrCtxt(pUsrCtxt);
    }

}

/**
 * ProcessPProcJobDone
 *
 * @brief Process PPROC Job done and moves it to next hop
 *
 * @param pMsg
 */
void AisEngine::ProcessPProcJobDone(AisEventMsgType* pMsg)
{
    AisEventPProcJobType* pPPJob = &pMsg->payload.pprocJob;
    AisUsrCtxt* pUsrCtxt = pPPJob->pUsrCtxt;
    boolean isFinished = FALSE;

    if (CAMERA_SUCCESS != pPPJob->status)
    {
        //bail out on failure in one of the stages
        AIS_LOG_ON_ERR(ENGINE, (CAMERA_ENEEDMORE != pPPJob->status), "job %p failed on hop %d (%d)",
                pUsrCtxt, pPPJob->current_hop, pPPJob->status);
        isFinished = TRUE;
    }
    else
    {
        pPPJob->bufInIdx = pPPJob->bufOutIdx;

        pPPJob->current_hop++;

        if (pPPJob->current_hop == pUsrCtxt->m_pProcChainDef->nProc)
        {
            AIS_LOG(ENGINE, MED, "job %p finished hop %d", pUsrCtxt, pPPJob->current_hop);
            isFinished = TRUE;
        }
        else
        {
            AIS_LOG(ENGINE, MED, "job %p next hop %d", pUsrCtxt, pPPJob->current_hop);
            pMsg->eventId = AIS_EVENT_PPROC_JOB;
            QueueEvent(pMsg);
        }
    }

    CameraLockMutex(pUsrCtxt->m_mutex);
    pUsrCtxt->m_ppjobInProgress--;
    CameraUnlockMutex(pUsrCtxt->m_mutex);

    if(isFinished)
    {
        PutUsrCtxt(pUsrCtxt);
    }
}

/**
 * ProcessSOF
 *
 * @brief Process SOF (start of frame) event
 *
 * @param pMsg
 */
void AisEngine::ProcessSOF(AisEventMsgType* pMsg)
{
    CameraResult result;
    AisEventSofType* sof_info = &pMsg->payload.sofInfo;
    AisUsrCtxt* pUsrCtxt = FindUsrCtxt(AisUsrCtxtMatchIfe, sof_info);
    if (pUsrCtxt)
    {
        CameraLockMutex(pUsrCtxt->m_mutex);
        if (AIS_USR_STATE_STREAMING == pUsrCtxt->m_state &&
            pUsrCtxt->m_streams[0].inputCfg.inputModeInfo.interlaced)
        {
            AisFieldInfoType field_info;

            result = m_Configurers[AIS_CONFIGURER_INPUT]->GetParam(pUsrCtxt,
                                  AIS_INPUT_CTRL_FIELD_TYPE, &field_info);
            if (result == CAMERA_SUCCESS)
            {
                field_info.sof_ts = sof_info->timestamp;
                field_info.target_frame_id = sof_info->frameId;
                AisUsrCtxtFieldInfoInsert(pUsrCtxt, field_info);
            }
            else
            {
                AIS_LOG(ENGINE, ERROR, "InputConfigurer GetParam failed: %d", result);
            }

        }
        CameraUnlockMutex(pUsrCtxt->m_mutex);
        PutUsrCtxt(pUsrCtxt);
    }
    else
    {
        AIS_LOG(ENGINE, ERROR, "Can't find user context for SOF ife %d input %d",
                sof_info->ifeCore, sof_info->ifeInput);
    }
}

/**
 * ProcessDeferInputDetect
 *
 * @brief Process deferred input detection. Detects available inputs and publishes them.
 *
 * @param pMsg
 */
void AisEngine::ProcessDeferInputDetect(AisEventMsgType* pMsg)
{
    AIS_LOG(ENGINE, HIGH, "Process defer detect");

    CameraLogEvent(CAMERA_ENGINE_EVENT_INPUT_PROBE, 0, 0);
    (void)AisInputConfigurer::GetInstance()->DetectAll();
    CameraLogEvent(CAMERA_ENGINE_EVENT_INPUT_PROBE_DONE, 0, 0);

    /*If no clients yet, go to suspend pending*/
    Lock();
    if(AIS_ENGINE_STATE_DETECTION_PENDING == m_state)
    {
        m_state = AIS_ENGINE_STATE_SUSPEND_PENDING;
    }
    Unlock();

    ProcessDelayedSuspend(pMsg);
}

/**
 * ProcessDelayedSuspend
 *
 * @brief Process delayed suspend event. Waits for timeout before going into suspend.
 *        If it is signaled in that time, it aborts going into suspend.
 *
 * @param pMsg
 */
void AisEngine::ProcessDelayedSuspend(AisEventMsgType* pMsg)
{
    CameraResult rc;

    AIS_LOG(ENGINE, HIGH, "Process delayed suspend");

    rc = CameraWaitOnSignal(m_delaySuspend, AIS_ENGINE_DELAYED_SUSPEND_TIMEOUT);

    Lock();

    AIS_LOG(ENGINE, HIGH, "rc %d, m_state %d", rc, m_state);

    /*Power suspend if timeout and still in suspend pending state*/
    if (rc == CAMERA_EEXPIRED && AIS_ENGINE_STATE_SUSPEND_PENDING == m_state)
    {
        PowerSuspend(CAMERA_POWER_SUSPEND_DEFAULT);
    }
    Unlock();
}

/**
 * ProcessEvent
 *
 * @brief Dequeues event from event Q and processes it
 *
 * @param pMsg
 *
 * @return int
 */
int AisEngine::ProcessEvent(AisEventMsgType* pMsg)
{
    CameraResult result;

    result = CameraQueueDequeue(m_eventQ[AIS_ENGINE_QUEUE_EVENTS], pMsg);
    if (CAMERA_SUCCESS != result)
    {
        if (CAMERA_ENOMORE != result)
        {
            AIS_LOG(ENGINE, ERROR, "Failed to dequeue event (%d)", result);
        }
        return 0;
    }

    switch (pMsg->eventId)
    {
    case AIS_EVENT_RAW_FRAME_DONE:
    {
        ProcessRawFrameDone(pMsg);
        break;
    }
    case AIS_EVENT_PPROC_JOB:
    {
        ProcessPProcJob(pMsg);
        break;
    }
    case AIS_EVENT_PPROC_JOB_DONE:
    {
        ProcessPProcJobDone(pMsg);
        break;
    }
    case AIS_EVENT_CSI_FATAL_ERROR:
    {
        qcarcam_event_payload_t input_event;
        input_event.uint_payload = QCARCAM_FATAL_ERROR;

        TraverseUsrCtxt(AisUsrCtxtMatchCsid, &pMsg->payload.ifeError,
                AisUsrCtxtSendErrorCb, &input_event);
        break;
    }
    case AIS_EVENT_INPUT_STATUS:
    {
        qcarcam_event_payload_t input_event;

        input_event.uint_payload = pMsg->payload.inputStatus.status;
        input_event.counter = counter++;

        TraverseUsrCtxt(AisUsrCtxtMatchInputStatus, &pMsg->payload.inputStatus,
                AisUsrCtxtInputStatus, &input_event);
        break;
    }
    case AIS_EVENT_SOF:
    {
        ProcessSOF(pMsg);
        break;
    }
    case AIS_EVENT_IFE_OUTPUT_ERROR:
    {
        qcarcam_event_payload_t ifeEvent;
        ifeEvent.uint_payload = QCARCAM_IFE_OVERFLOW_ERROR;

        TraverseUsrCtxt(AisUsrCtxtMatchIfeError, &pMsg->payload.ifeError,
                AisUsrCtxtSendErrorCb, &ifeEvent);
        break;
    }
    case AIS_EVENT_APPLY_PARAM:
    {
        AIS_LOG(ENGINE, HIGH, "Queue apply param %d", pMsg->payload.applyParam.param);

        if (QCARCAM_PARAM_HDR_EXPOSURE == pMsg->payload.applyParam.param)
        {
            AisUsrCtxt* pUsrCtxt = pMsg->payload.applyParam.pUsrCtxt;
            pUsrCtxt->m_usrSettings.hdr_exposure = pMsg->payload.applyParam.val.hdr_exposure_config;
            result = AisInputConfigurer::GetInstance()->SetParam(pUsrCtxt, AIS_INPUT_CTRL_HDR_EXPOSURE_CONFIG, NULL);
            AIS_LOG(ENGINE, HIGH, "Applied HDR Exp");
            if (result == CAMERA_SUCCESS)
            {
                USR_CTXT_SET_MASK(pUsrCtxt->m_usrSettings.bitmask, QCARCAM_PARAM_HDR_EXPOSURE);
            }
        }
        else if (QCARCAM_PARAM_EXPOSURE == pMsg->payload.applyParam.param)
        {
            AisUsrCtxt* pUsrCtxt = pMsg->payload.applyParam.pUsrCtxt;
            pUsrCtxt->m_usrSettings.exposure_params = pMsg->payload.applyParam.val.exposure_config;
            result = AisInputConfigurer::GetInstance()->SetParam(pUsrCtxt, AIS_INPUT_CTRL_EXPOSURE_CONFIG, NULL);
            AIS_LOG(ENGINE, HIGH, "Applied Exp");
            if (result == CAMERA_SUCCESS)
            {
                USR_CTXT_SET_MASK(pUsrCtxt->m_usrSettings.bitmask, QCARCAM_PARAM_EXPOSURE);
            }
        }
        break;
    }
    case AIS_EVENT_DEFER_INPUT_DETECT:
    {
        ProcessDeferInputDetect(pMsg);
        break;
    }
    case AIS_EVENT_DELAYED_SUSPEND:
    {
        ProcessDelayedSuspend(pMsg);
        break;
    }

    case AIS_EVENT_PPROC_JOB_FAIL:
    {
        qcarcam_event_payload_t input_event;
        input_event.uint_payload = pMsg->payload.pprocJob.error;
        AisUsrCtxtSendErrorCb(pMsg->payload.pprocJob.pUsrCtxt, &input_event);
        break;
    }
    case AIS_EVENT_VENDOR:
    {
        qcarcam_event_payload_t input_event;

        memcpy(input_event.array, pMsg->payload.vendorEvent.vendor_param.data, sizeof(input_event.array));

        TraverseUsrCtxt(AisUsrCtxtMatchVendorEvent, &pMsg->payload.vendorEvent,
                AisUsrCtxtVendorEvent, &input_event);
        break;
    }
    default:
        break;
    }

    return 1;
}

/**
 * EventHandler
 *
 * @brief Engine event handler thread to process engine events
 *
 * @param arg: AisEngine
 *
 * @return int
 */
int AisEngine::EventHandler(void *arg)
{
    CameraResult rc = CAMERA_SUCCESS;
    AisEngine* pEngine = (AisEngine*)arg;

    if (pEngine)
    {
        AisEventMsgType* pMsg = (AisEventMsgType*)CameraAllocate(CAMERA_ALLOCATE_ID_UNASSIGNED, sizeof(AisEventMsgType));
        if (pMsg)
        {
            while (!pEngine->m_eventHandlerIsExit)
            {
                AIS_LOG(ENGINE, LOW, "Awake; ready to work");

                (void)pEngine->ProcessEvent(pMsg);

                AIS_LOG(ENGINE, LOW, "Going to wait");
                CameraWaitOnSignal(pEngine->m_eventHandlerSignal, CAM_SIGNAL_WAIT_NO_TIMEOUT);
            }

            CameraFree(CAMERA_ALLOCATE_ID_UNASSIGNED, pMsg);
        }
        else
        {
            rc = CAMERA_ENOMEMORY;
        }

        AIS_LOG(ENGINE, HIGH, "Terminating (%d) ...", rc);
    }

    // Don't use MM_Thread_Exit.
    // - Depending on scheduler's thread exection,
    //   MM_Thread_Exit may just do "return 1",
    //   which is not what we want.

    return 0;
}

///@brief AisEngine singleton
AisEngine* AisEngine::m_pEngineInstance = nullptr;

/***************************************************************************************************************************
*   AisEngine::CreateInstance
*
*   @brief
*       Create singleton instance for AisEngine
***************************************************************************************************************************/
AisEngine* AisEngine::CreateInstance()
{
    if(m_pEngineInstance == nullptr)
    {
        m_pEngineInstance = new AisEngine();
    }

    return m_pEngineInstance;
}

/***************************************************************************************************************************
*   AisEngine::GetInstance
*
*   @brief
*       Gets the singleton instance for AisEngine
***************************************************************************************************************************/
AisEngine* AisEngine::GetInstance()
{
    return m_pEngineInstance;
}

/***************************************************************************************************************************
*   AisEngine::DestroyInstance
*
*   @brief
*       Destroy the singleton instance of the AisEngine class
*
*   @return
*       void
***************************************************************************************************************************/
void AisEngine::DestroyInstance()
{
    if(m_pEngineInstance != nullptr)
    {
        delete m_pEngineInstance;
        m_pEngineInstance = nullptr;
    }
}

///////////////////////////////////////////////////////////////////////////////
/// ais_initialize
///
/// @brief Initialize AIS engine
///
/// @param initialization parameters
///
/// @return CAMERA_SUCCESS if successful;
///////////////////////////////////////////////////////////////////////////////
AIS_API CameraResult ais_initialize(qcarcam_init_t* p_init_params)
{
    CameraResult result;
    AisEngine* pEngine = AisEngine::GetInstance();

    if (pEngine)
    {
        AIS_LOG(ENGINE, ERROR, "AisEngine already initialized");
        return CAMERA_EBADSTATE;
    }

    pEngine = AisEngine::CreateInstance();
    if (!pEngine)
    {
        return CAMERA_ENOMEMORY;
    }

    result = pEngine->ais_initialize(p_init_params);

    if (CAMERA_SUCCESS != result)
    {
        AisEngine::DestroyInstance();
    }

    return result;
}

///////////////////////////////////////////////////////////////////////////////
/// ais_uninitialize
///
/// @brief Uninitialize AIS engine
///
/// @return CAMERA_SUCCESS if successful;
///////////////////////////////////////////////////////////////////////////////
AIS_API CameraResult ais_uninitialize(void)
{
    CameraResult result = CAMERA_EBADSTATE;
    AisEngine* pEngine = AisEngine::GetInstance();

    if (pEngine)
    {
        result = pEngine->ais_uninitialize();
    }

    return result;
}


///////////////////////////////////////////////////////////////////////////////
/// ais_query_inputs
///
/// @brief Queries available inputs. To get the number of available inputs to query, call with p_inputs set to NULL.
///
/// @param p_inputs   Pointer to array inputs. If NULL, then ret_size returns number of available inputs to query
/// @param size       Number of elements in array
/// @param ret_size   If p_inputs is set, number of elements in array that were filled
///                   If p_inputs is NULL, number of available inputs to query
///
/// @return CAMERA_SUCCESS if successful
///////////////////////////////////////////////////////////////////////////////
AIS_API CameraResult ais_query_inputs(qcarcam_input_t* p_inputs, unsigned int size, unsigned int* ret_size)
{
    CameraResult result = CAMERA_EBADSTATE;
    AisEngine* pEngine = AisEngine::GetInstance();

    if (pEngine)
    {
        result = pEngine->ais_query_inputs(p_inputs, size, ret_size);
    }

    return result;
}

///////////////////////////////////////////////////////////////////////////////
/// ais_open
///
/// @brief Opens handle to input
///
/// @param desc   Unique identifier of input to be opened
///
/// @return NOT NULL if successful; NULL on failure
///////////////////////////////////////////////////////////////////////////////
AIS_API qcarcam_hndl_t ais_open(qcarcam_input_desc_t desc)
{
    AisEngine* pEngine = AisEngine::GetInstance();

    if (pEngine)
    {
        return pEngine->ais_open(desc);
    }

    return NULL;
}

///////////////////////////////////////////////////////////////////////////////
/// ais_close
///
/// @brief Closes handle to input
///
/// @param hndl   Handle of input that was opened
///
/// @return CAMERA_SUCCESS if successful
///////////////////////////////////////////////////////////////////////////////
AIS_API CameraResult ais_close(qcarcam_hndl_t hndl)
{
    CameraResult result = CAMERA_EBADSTATE;
    AisEngine* pEngine = AisEngine::GetInstance();

    if (pEngine)
    {
        result = pEngine->ais_close(hndl);
    }

    return result;
}

///////////////////////////////////////////////////////////////////////////////
/// ais_g_param
///
/// @brief Get parameter value
///
/// @param hndl     Handle of input
/// @param param    Parameter to get
/// @param p_value  Pointer to structure of value that will be retrieved
///
/// @return CAMERA_SUCCESS if successful
///////////////////////////////////////////////////////////////////////////////
AIS_API CameraResult ais_g_param(qcarcam_hndl_t hndl, qcarcam_param_t param, qcarcam_param_value_t* p_value)
{
    CameraResult result = CAMERA_EBADSTATE;
    AisEngine* pEngine = AisEngine::GetInstance();

    if (pEngine)
    {
        result = pEngine->ais_g_param(hndl, param, p_value);
    }

    return result;
}

///////////////////////////////////////////////////////////////////////////////
/// ais_s_param
///
/// @brief Set parameter
///
/// @param hndl     Handle of input
/// @param param    Parameter to set
/// @param p_value  Pointer to structure of value that will be set
///
/// @return CAMERA_SUCCESS if successful
///////////////////////////////////////////////////////////////////////////////
AIS_API CameraResult ais_s_param(qcarcam_hndl_t hndl, qcarcam_param_t param, const qcarcam_param_value_t* p_value)
{
    CameraResult result = CAMERA_EBADSTATE;
    AisEngine* pEngine = AisEngine::GetInstance();

    if (pEngine)
    {
        result = pEngine->ais_s_param(hndl, param, p_value);
    }

    return result;
}

///////////////////////////////////////////////////////////////////////////////
/// ais_s_buffers
///
/// @brief Set buffers
///
/// @param hndl       Handle of input
/// @param p_buffers  Pointer to set buffers structure
///
/// @return CAMERA_SUCCESS if successful
///////////////////////////////////////////////////////////////////////////////
AIS_API CameraResult ais_s_buffers(qcarcam_hndl_t hndl, qcarcam_buffers_t* p_buffers)
{
    CameraResult result = CAMERA_EBADSTATE;
    AisEngine* pEngine = AisEngine::GetInstance();

    if (pEngine)
    {
        result = pEngine->ais_s_buffers(hndl, p_buffers);
    }

    return result;
}

///////////////////////////////////////////////////////////////////////////////
/// ais_s_input_buffers
///
/// @brief Set input buffers
///
/// @param hndl       Handle of input
/// @param p_buffers  Pointer to set buffers structure
///
/// @return CAMERA_SUCCESS if successful
///////////////////////////////////////////////////////////////////////////////
AIS_API CameraResult ais_s_input_buffers(qcarcam_hndl_t hndl, qcarcam_buffers_t* p_buffers)
{
    CameraResult result = CAMERA_EBADSTATE;
    AisEngine* pEngine = AisEngine::GetInstance();

    if (pEngine)
    {
        result = pEngine->ais_s_input_buffers(hndl, p_buffers);
    }

    return result;
}

///////////////////////////////////////////////////////////////////////////////
/// ais_start
///
/// @brief Start input
///
/// @param hndl       Handle of input
///
/// @return CAMERA_SUCCESS if successful
///////////////////////////////////////////////////////////////////////////////
AIS_API CameraResult ais_start(qcarcam_hndl_t hndl)
{
    CameraResult result = CAMERA_EBADSTATE;
    AisEngine* pEngine = AisEngine::GetInstance();

    if (pEngine)
    {
        result = pEngine->ais_start(hndl);
    }

    return result;
}

///////////////////////////////////////////////////////////////////////////////
/// ais_stop
///
/// @brief Stop input that was started
///
/// @param hndl       Handle of input
///
/// @return CAMERA_SUCCESS if successful
///////////////////////////////////////////////////////////////////////////////
AIS_API CameraResult ais_stop(qcarcam_hndl_t hndl)
{
    CameraResult result = CAMERA_EBADSTATE;
    AisEngine* pEngine = AisEngine::GetInstance();

    if (pEngine)
    {
        result = pEngine->ais_stop(hndl);
    }

    return result;
}

///////////////////////////////////////////////////////////////////////////////
/// ais_pause
///
/// @brief Pause input that was started. Does not relinquish resource
///
/// @param hndl       Handle of input
///
/// @return CAMERA_SUCCESS if successful
///////////////////////////////////////////////////////////////////////////////
AIS_API CameraResult ais_pause(qcarcam_hndl_t hndl)
{
    CameraResult result = CAMERA_EBADSTATE;
    AisEngine* pEngine = AisEngine::GetInstance();

    if (pEngine)
    {
        result = pEngine->ais_pause(hndl);
    }

    return result;
}

///////////////////////////////////////////////////////////////////////////////
/// ais_resume
///
/// @brief Resumes input that was paused
///
/// @param hndl       Handle of input
///
/// @return CAMERA_SUCCESS if successful
///////////////////////////////////////////////////////////////////////////////
AIS_API CameraResult ais_resume(qcarcam_hndl_t hndl)
{
    CameraResult result = CAMERA_EBADSTATE;
    AisEngine* pEngine = AisEngine::GetInstance();

    if (pEngine)
    {
        result = pEngine->ais_resume(hndl);
    }

    return result;
}

///////////////////////////////////////////////////////////////////////////////
/// ais_get_frame
///
/// @brief Get available frame
///
/// @param hndl          Handle of input
/// @param p_frame_info  Pointer to frame information that will be filled
/// @param timeout       Max wait time in ns for frame to be available before timeout
/// @param flags         Flags
///
/// @return CAMERA_SUCCESS if successful; CAMERA_EEXPIRED if timeout
///////////////////////////////////////////////////////////////////////////////
AIS_API CameraResult ais_get_frame(qcarcam_hndl_t hndl, qcarcam_frame_info_t* p_frame_info,
        unsigned long long int timeout, unsigned int flags)
{
    CameraResult result = CAMERA_EBADSTATE;
    AisEngine* pEngine = AisEngine::GetInstance();

    if (pEngine)
    {
        result = pEngine->ais_get_frame(hndl, p_frame_info, timeout, flags);
    }

    return result;
}

///////////////////////////////////////////////////////////////////////////////
/// ais_release_frame
///
/// @brief Re-enqueue frame buffers
///
/// @param hndl       Handle of input
/// @param idx        Index into the qcarcam_buffers_t buffers table to reenqueue
///
/// @return CAMERA_SUCCESS if successful
///////////////////////////////////////////////////////////////////////////////
AIS_API CameraResult ais_release_frame(qcarcam_hndl_t hndl, unsigned int idx)
{
    CameraResult result = CAMERA_EBADSTATE;
    AisEngine* pEngine = AisEngine::GetInstance();

    if (pEngine)
    {
        result = pEngine->ais_release_frame(hndl, idx);
    }

    return result;
}

///////////////////////////////////////////////////////////////////////////////
/// ais_power_resume
///
/// @brief power resume handle to input
///
/// @param hndl   Handle of input that was opened
///
/// @return CAMERA_SUCCESS if successful
///////////////////////////////////////////////////////////////////////////////
AIS_API CameraResult ais_power_resume(qcarcam_hndl_t hndl)
{
    CameraResult result = CAMERA_EBADSTATE;
    AisEngine* pEngine = AisEngine::GetInstance();

    if (pEngine)
    {
        result = pEngine->ais_power_resume(hndl);
    }

    return result;
}

///////////////////////////////////////////////////////////////////////////////
/// ais_power_suspend
///
/// @brief power suspend handle to input
///
/// @param hndl   Handle of input that was opened
///
/// @return CAMERA_SUCCESS if successful
///////////////////////////////////////////////////////////////////////////////
AIS_API CameraResult ais_power_suspend(qcarcam_hndl_t hndl)
{
    CameraResult result = CAMERA_EBADSTATE;
    AisEngine* pEngine = AisEngine::GetInstance();

    if (pEngine)
    {
        result = pEngine->ais_power_suspend(hndl);
    }

    return result;
}
