/*!
 * Copyright (c) 2016-2020 Qualcomm Technologies, Inc.
 * All Rights Reserved.
 * Confidential and Proprietary - Qualcomm Technologies, Inc.
 */

#include "ais_csi_configurer.h"

#include "CameraMIPICSI2Types.h"

//////////////////////////////////////////////////////////////////////////////////
/// MACRO DEFINITIONS
//////////////////////////////////////////////////////////////////////////////////

//////////////////////////////////////////////////////////////////////////////////
/// TYPE DEFINITIONS
//////////////////////////////////////////////////////////////////////////////////

//////////////////////////////////////////////////////////////////////////////////
/// GLOBAL VARIABLES
//////////////////////////////////////////////////////////////////////////////////
///@brief AisCSIConfigurer singleton
AisCSIConfigurer* AisCSIConfigurer::m_pCsiPhyConfigurerInstance = nullptr;

//////////////////////////////////////////////////////////////////////////////////
/// FORWARD DECLARE FUNCTIONS
//////////////////////////////////////////////////////////////////////////////////

//////////////////////////////////////////////////////////////////////////////////
/// FUNCTIONS
//////////////////////////////////////////////////////////////////////////////////

/**
 * AisCSIConfigurer::GetInstance
 *
 * @brief Gets the singleton instance for AisCSIConfigurer
 */
AisCSIConfigurer* AisCSIConfigurer::GetInstance()
{
    if(m_pCsiPhyConfigurerInstance == nullptr)
    {
        m_pCsiPhyConfigurerInstance = new AisCSIConfigurer();
    }

    return m_pCsiPhyConfigurerInstance;
}

/**
 * AisCSIConfigurer::DestroyInstance
 *
 * @brief Destroy the singleton instance of the AisCSIConfigurer class
 */
void AisCSIConfigurer::DestroyInstance()
{
    if(m_pCsiPhyConfigurerInstance != nullptr)
    {
        delete m_pCsiPhyConfigurerInstance;
        m_pCsiPhyConfigurerInstance = nullptr;
    }
}

/**
 * CsiPhyDeviceCallback
 *
 * @brief CSIPHY Device Callback function
 *
 * @param pClientData
 * @param uidEvent
 * @param nEventDataLen
 * @param pEventData
 *
 * @return CameraResult
 */
CameraResult AisCSIConfigurer::CsiPhyDeviceCallback(void* pClientData,
        uint32 uidEvent, int nEventDataLen, void* pEventData)
{
    CameraResult rc = CAMERA_SUCCESS;
    AisCSIConfigurer* pCsiCtxt = (AisCSIConfigurer*)pClientData;

    AIS_LOG(ENGINE, ERROR, "Received CSI %p callback %d", pCsiCtxt, uidEvent);

    //For now, we do not expect any callbacks so simply print error

    return rc;
}

/**
 * Init
 *
 * @brief Initialize the Configurer.
 *
 * @return CameraResult
 */
CameraResult AisCSIConfigurer::Init(void)
{
    CameraResult rc = CAMERA_SUCCESS;
    CameraDeviceInfoType cameraDeviceInfo[CSIPHY_CORE_MAX];
    uint32 nCameraDeviceInfoLenReq;
    uint32 nDevice;

    //Get handle to all CSIPHYs
    memset(cameraDeviceInfo, 0, sizeof(cameraDeviceInfo));
    rc = mDeviceManagerContext->GetAvailableDevices(
        CAMERA_DEVICE_CATEGORY_CSIPHY,
        &cameraDeviceInfo[0],
        CSIPHY_CORE_MAX,
        &nCameraDeviceInfoLenReq);

    if (CAMERA_SUCCESS != rc)
    {
        AIS_LOG(ENGINE, ERROR, "Failed to get available csiphy devices");
        goto end;
    }
    else if (nCameraDeviceInfoLenReq > CSIPHY_CORE_MAX)
    {
        AIS_LOG(ENGINE, ERROR, "Queried more csiphy (%d) than maximum (%d)",
                nCameraDeviceInfoLenReq, CSIPHY_CORE_MAX);
        rc = CAMERA_ENEEDMORE;
        goto end;
    }

    m_nDevices = nCameraDeviceInfoLenReq;

    //Open, set callback and reset all CSIPHYs
    for (nDevice = 0; nDevice < m_nDevices && CAMERA_SUCCESS == rc; ++nDevice)
    {
        rc = mDeviceManagerContext->DeviceOpen(cameraDeviceInfo[nDevice].deviceID,
                        &m_CSIPHYCoreCtxt[nDevice].hCsiPhyHandle);
        AIS_LOG(ENGINE, HIGH, "open CsiPhyHandle %p", m_CSIPHYCoreCtxt[nDevice].hCsiPhyHandle);
        AIS_LOG_ON_ERR(ENGINE, rc, "Open CsiPhy%d failed with rc %d ", nDevice, rc);

        if (CAMERA_SUCCESS == rc)
        {
            rc = CameraDeviceRegisterCallback(m_CSIPHYCoreCtxt[nDevice].hCsiPhyHandle, CsiPhyDeviceCallback, this);
            AIS_LOG_ON_ERR(ENGINE, rc, "Registercallback CsiPhy%d failed with rc %d ", nDevice, rc);
        }

        if (CAMERA_SUCCESS == rc)
        {
            rc = CameraDeviceControl(m_CSIPHYCoreCtxt[nDevice].hCsiPhyHandle, CSIPHY_CMD_ID_RESET,
                    NULL, 0, NULL, 0, NULL);
            AIS_LOG_ON_ERR(ENGINE, rc, "PowerON CsiPhy%d failed with rc %d ", nDevice, rc);
        }
    }

end:
    return rc;
}

/**
 * Deinit
 *
 * @brief Deinitialize the Configurer. Needs to clean up and destroy instance.
 *
 * @return CameraResult
 */
CameraResult AisCSIConfigurer::Deinit(void)
{
    uint32 i;

    //Close all devices
    for (i = 0; i < m_nDevices; i++)
    {
        if (m_CSIPHYCoreCtxt[i].hCsiPhyHandle)
        {
            CameraDeviceClose(m_CSIPHYCoreCtxt[i].hCsiPhyHandle);
            m_CSIPHYCoreCtxt[i].hCsiPhyHandle = NULL;
        }
    }

    DestroyInstance();

    return CAMERA_SUCCESS;
}

CameraResult AisCSIConfigurer::PowerSuspend(AisUsrCtxt* pUsrCtxt, bool nGranular, CameraPowerEventType powerEventId)
{
    CAM_UNUSED(pUsrCtxt);
    CAM_UNUSED(nGranular);

    return CAMERA_SUCCESS;
}

CameraResult AisCSIConfigurer::PowerResume(AisUsrCtxt* pUsrCtxt, bool nGranular, CameraPowerEventType powerEventId)
{
    CAM_UNUSED(pUsrCtxt);
    CAM_UNUSED(nGranular);

    return CAMERA_SUCCESS;
}

/**
 * Config
 *
 * @brief Configure according to user context streams.
 *
 * @param AisUsrCtxt
 *
 * @return CameraResult
 */
CameraResult AisCSIConfigurer::Config(AisUsrCtxt* pUsrCtxt)
{
    CameraResult rc = CAMERA_SUCCESS;
    uint32 streamIdx;

    for (streamIdx = 0; streamIdx < pUsrCtxt->m_numStreams; streamIdx++)
    {
        AisUsrCtxtStreamType* pStream = &pUsrCtxt->m_streams[streamIdx];

        if (CSI_INTERF_INIT == m_CSIPHYCoreCtxt[pStream->resources.csiphy].eState)
        {
            MIPICsiPhyConfig_t sMipiCsiCfg;
            AisInputCsiParamsType* csiParams = &pStream->inputCfg.csiInfo;

            memset(&sMipiCsiCfg, 0x0, sizeof(sMipiCsiCfg));
            sMipiCsiCfg.eMode = MIPICsiPhyModeDefault;

            sMipiCsiCfg.ePhase = csiParams->is_csi_3phase ? MIPICsiPhy_ThreePhase : MIPICsiPhy_TwoPhase;
            sMipiCsiCfg.nSettleCount = csiParams->settle_count;
            sMipiCsiCfg.nNumOfDataLanes = csiParams->num_lanes;
            sMipiCsiCfg.nLaneMask = csiParams->lane_mask;
            sMipiCsiCfg.nLaneAssign = csiParams->lane_assign;

            rc = CameraDeviceControl(m_CSIPHYCoreCtxt[pStream->resources.csiphy].hCsiPhyHandle, CSIPHY_CMD_ID_CONFIG,
                    &sMipiCsiCfg, sizeof(sMipiCsiCfg), NULL, 0, NULL);
            AIS_LOG_ON_ERR(ENGINE, rc, "PowerON CsiPhy%d failed with rc %d ", 0, rc);
        }
    }

    return rc;
}

/**
 * Start
 *
 * @brief Start user context streams.
 *
 * @param AisUsrCtxt
 *
 * @return CameraResult
 */
CameraResult AisCSIConfigurer::Start(AisUsrCtxt* pUsrCtxt)
{
    CameraResult rc = CAMERA_SUCCESS;
    uint32 streamIdx;

    for (streamIdx = 0; streamIdx < pUsrCtxt->m_numStreams && CAMERA_SUCCESS == rc; streamIdx++)
    {
        AisUsrCtxtStreamType* pStream = &pUsrCtxt->m_streams[streamIdx];

        //start only if not already streaming
        if (CSI_INTERF_INIT == m_CSIPHYCoreCtxt[pStream->resources.csiphy].eState)
        {
            rc = CameraDeviceControl(m_CSIPHYCoreCtxt[pStream->resources.csiphy].hCsiPhyHandle, CSIPHY_CMD_ID_START,
                    NULL, 0, NULL, 0, NULL);
            AIS_LOG_ON_ERR(ENGINE, rc, "PowerON CsiPhy%d failed with rc %d ", 0, rc);
        }

        //Set to streaming state and update refcount
        if (CAMERA_SUCCESS == rc)
        {
            m_CSIPHYCoreCtxt[pStream->resources.csiphy].eState = CSI_INTERF_STREAMING;
            m_CSIPHYCoreCtxt[pStream->resources.csiphy].nRefCount++;
        }
        else
        {
            //clean up by stopping any started streams
            while (streamIdx)
            {
                streamIdx--;
                pStream = &pUsrCtxt->m_streams[streamIdx];
                (void)StopStream(pStream);
            }
            break;
        }
    }

    return rc;
}

/**
 * Stop
 *
 * @brief Stop user context streams.
 *
 * @param AisUsrCtxt
 *
 * @return CameraResult
 */
CameraResult AisCSIConfigurer::Stop(AisUsrCtxt* pUsrCtxt)
{
    CameraResult rc = CAMERA_SUCCESS;
    uint32 streamIdx;

    //Stop all streams
    for (streamIdx = 0; streamIdx < pUsrCtxt->m_numStreams; streamIdx++)
    {
        CameraResult tmp;
        AisUsrCtxtStreamType* pStream = &pUsrCtxt->m_streams[streamIdx];

        CAMERA_LOG_FIRST_ERROR(StopStream(pStream), rc, tmp);
    }

    return rc;
}

/**
 * StopStream
 *
 * @brief Stop CSIPHY used by a stream
 *
 * @param AisUsrCtxtStreamType
 *
 * @return CameraResult
 */
CameraResult AisCSIConfigurer::StopStream(AisUsrCtxtStreamType* pStream)
{
    CameraResult rc = CAMERA_SUCCESS;

    //Only stop if streaming and refcount reaches 0
    if (m_CSIPHYCoreCtxt[pStream->resources.csiphy].eState == CSI_INTERF_STREAMING)
    {
        m_CSIPHYCoreCtxt[pStream->resources.csiphy].nRefCount--;
        if (0 == m_CSIPHYCoreCtxt[pStream->resources.csiphy].nRefCount)
        {
            rc = CameraDeviceControl(m_CSIPHYCoreCtxt[pStream->resources.csiphy].hCsiPhyHandle, CSIPHY_CMD_ID_STOP,
                    NULL, 0, NULL, 0, NULL);
            AIS_LOG_ON_ERR(ENGINE, rc, "PowerON CsiPhy%d failed with rc %d ", 0, rc);

            m_CSIPHYCoreCtxt[pStream->resources.csiphy].eState = CSI_INTERF_INIT;
        }

    }
    else
    {
        rc = CAMERA_EBADSTATE;
    }

    return rc;
}

CameraResult AisCSIConfigurer::Resume(AisUsrCtxt* pUsrCtxt)
{
    CameraResult rc = CAMERA_SUCCESS;

    return rc;
}

CameraResult AisCSIConfigurer::Pause(AisUsrCtxt* pUsrCtxt)
{
    CameraResult rc = CAMERA_SUCCESS;

    return rc;
}


CameraResult AisCSIConfigurer::SetParam(AisUsrCtxt* pUsrCtxt, uint32 nCtrl, void *pParam)
{
    return CAMERA_SUCCESS;
}

CameraResult AisCSIConfigurer::GetParam(AisUsrCtxt* pUsrCtxt, uint32 nCtrl, void *pParam)
{
    return CAMERA_SUCCESS;
}
