/*!
 * Copyright (c) 2016-2020 Qualcomm Technologies, Inc.
 * All Rights Reserved.
 * Confidential and Proprietary - Qualcomm Technologies, Inc.
 */

#include "ais_input_configurer.h"


///@brief AisEngine singleton
AisInputConfigurer* AisInputConfigurer::m_pInputConfigurerInstance = nullptr;

/***************************************************************************************************************************
*   AisInputConfigurer::GetInstance
*
*   @brief
*       Gets the singleton instance for ChiDevice
***************************************************************************************************************************/
AisInputConfigurer* AisInputConfigurer::GetInstance()
{
    if(m_pInputConfigurerInstance == nullptr)
    {
        m_pInputConfigurerInstance = new AisInputConfigurer();
    }

    return m_pInputConfigurerInstance;
}

/***************************************************************************************************************************
*   AisInputConfigurer::DestroyInstance
*
*   @brief
*       Destroy the singleton instance of the AisInputConfigurer class
*
*   @return
*       void
***************************************************************************************************************************/
void AisInputConfigurer::DestroyInstance()
{
    if(m_pInputConfigurerInstance != nullptr)
    {
        delete m_pInputConfigurerInstance;
        m_pInputConfigurerInstance = nullptr;
    }
}

CameraResult AisInputConfigurer::Init(void)
{
    CameraResult result = CAMERA_SUCCESS;
    CameraDeviceInfoType cameraDeviceInfo[MAX_CAMERA_INPUT_DEVICES] = {};
    uint32 devIdx;
    uint32 nCameraDeviceInfoLenReq = 0;

    //Get platform channel mapping info
    CameraChannelInfoType* cameraDataChannel =
        (CameraChannelInfoType*) CameraAllocate(CAMERA_ALLOCATE_ID_AIS_MODULE_CTXT,
                    MAX_CAMERA_INPUT_CHANNELS*sizeof(CameraChannelInfoType));
    int numChannels = MAX_CAMERA_INPUT_CHANNELS;

    if (0 == CameraPlatformGetChannelData(cameraDataChannel, &numChannels))
    {
        int i;
        for (i = 0; i < numChannels; i++)
        {
            m_InputMappingTable[i].sInfo = cameraDataChannel[i];

            //initialize number of streams based on opmdoe
            if (m_InputMappingTable[i].sInfo.opMode == QCARCAM_OPMODE_PAIRED_INPUT)
            {
                m_InputMappingTable[i].numStreams = 2;
            }
            else
            {
                m_InputMappingTable[i].numStreams = 1;
            }
        }
        m_nInputMapping = numChannels;

    }
    else
    {
        AIS_LOG(ENGINE, ERROR, "GetChannelData failed rc %d ", result);
        result = CAMERA_EFAILED;
    }

    CameraFree(CAMERA_ALLOCATE_ID_AIS_MODULE_CTXT, cameraDataChannel);

    //free first then goto error if failed
    if (CAMERA_SUCCESS != result)
        goto error;

    // Get the list of available sensor device drivers from the
    // CameraDeviceManager
    result = mDeviceManagerContext->GetAvailableDevices(
        CAMERA_DEVICE_CATEGORY_SENSOR,
        &cameraDeviceInfo[0],
        MAX_CAMERA_INPUT_DEVICES,
        &nCameraDeviceInfoLenReq);

    if (CAMERA_SUCCESS != result)
    {
        AIS_LOG(ENGINE, ERROR, "Failed to get available input devices");
        goto error;
    }
    else if (nCameraDeviceInfoLenReq > MAX_CAMERA_INPUT_DEVICES)
    {
        AIS_LOG(ENGINE, ERROR, "Queried more inputs (%d) than can handle (%d)",
                nCameraDeviceInfoLenReq, MAX_CAMERA_INPUT_DEVICES);
        result = CAMERA_ENEEDMORE;
        goto error;
    }

    m_nInputDevices = nCameraDeviceInfoLenReq;

    // Search list of sensor device drivers to determine which ones are
    // actually available for use
    for (devIdx = 0;
         devIdx < m_nInputDevices;
         ++devIdx)
    {
        unsigned int i;

        m_InputDevices[devIdx].sDeviceInfo = cameraDeviceInfo[devIdx];
        m_InputDevices[devIdx].devId = cameraDeviceInfo[devIdx].deviceID;

        for(i = 0; i < m_nInputMapping; i++)
        {
            uint32 srcIdx;
            for (srcIdx = 0; srcIdx < m_InputMappingTable[i].numStreams; srcIdx++)
            {
                if (m_InputMappingTable[i].sInfo.inputSrc[srcIdx].devId == m_InputDevices[devIdx].devId)
                {
                    m_InputMappingTable[i].devIdx[srcIdx] = devIdx;
                }
            }
        }

        AIS_LOG(ENGINE, HIGH, "Open sensor with ID: 0x%x ...",
                m_InputDevices[devIdx].sDeviceInfo.deviceID);

        CameraInputDeviceInterfaceType inputInterface;
        result = CameraPlatformGetInputDeviceInterface(m_InputDevices[devIdx].devId, &inputInterface);

        if (result != CAMERA_SUCCESS)
        {
            AIS_LOG(ENGINE, ERROR, "Could not get sensor interface info for device ID : 0x%x",
                    m_InputDevices[devIdx].sDeviceInfo.deviceID);
            continue;
        }

        m_InputDevices[devIdx].csid = inputInterface.csid;
        m_InputDevices[devIdx].csiphy = inputInterface.csiphy;
        m_InputDevices[devIdx].numLanes = inputInterface.numLanes;
        m_InputDevices[devIdx].laneAssign = inputInterface.laneAssign;

        result = mDeviceManagerContext->DeviceOpen(m_InputDevices[devIdx].sDeviceInfo.deviceID,
                &m_InputDevices[devIdx].hDevice);

        // If the sensor driver did not open successfully, ignore it and move
        // on. Otherwise, if the sensor driver was successfully opened, then
        // add this sensor to the list of available ones.
        if (CAMERA_SUCCESS != result)
        {
            m_InputDevices[devIdx].hDevice = NULL;
            AIS_LOG(ENGINE, ERROR, "Could not open sensor with ID: 0x%x",
                    m_InputDevices[devIdx].sDeviceInfo.deviceID);
            continue;
        }

        result = CameraDeviceRegisterCallback(m_InputDevices[devIdx].hDevice,
            AisInputConfigurer::InputDeviceCallback, this);
        if (CAMERA_SUCCESS != result)
        {
            AIS_LOG(ENGINE, ERROR, "Could not set callback for sensor with ID: 0x%x",
                    m_InputDevices[devIdx].sDeviceInfo.deviceID);
            continue;
        }
    }

    return CAMERA_SUCCESS;

error:
    return result;
}

CameraResult AisInputConfigurer::Deinit(void)
{
    CameraResult result = CAMERA_SUCCESS;
    uint32 device;

    for (device = 0;
         device < m_nInputDevices;
         ++device)
    {
        if (m_InputDevices[device].hDevice)
        {
            result |= CameraDeviceClose(m_InputDevices[device].hDevice);
        }
    }

    DestroyInstance();

    return CAMERA_SUCCESS;
}

CameraResult AisInputConfigurer::PowerSuspend(AisUsrCtxt* pUsrCtxt, bool nGranular, CameraPowerEventType powerEventId)
{
    CameraResult result = CAMERA_SUCCESS;
    CameraResult tmpResult = CAMERA_SUCCESS;
    uint32 devIdx;

    if (!nGranular)
    {
        for (devIdx = 0; devIdx < m_nInputDevices; ++devIdx)
        {
            if (!m_InputDevices[devIdx].hDevice ||
                m_InputDevices[devIdx].state == AIS_INPUT_STATE_UNAVAILABLE)
            {
                AIS_LOG(ENGINE, LOW, "devIdx: 0x%x is not attached", devIdx);
                continue;
            }

            if (m_InputDevices[devIdx].state == AIS_INPUT_STATE_SUSPEND)
            {
                AIS_LOG(ENGINE, LOW, "devIdx: 0x%x already power suspend", devIdx);
                continue;
            }

            tmpResult = CameraDeviceControl(m_InputDevices[devIdx].hDevice,
                                            Camera_Sensor_AEEUID_CTL_STATE_POWER_SUSPEND,
                                            &powerEventId, sizeof(powerEventId), NULL, 0, NULL);
            if (CAMERA_SUCCESS != tmpResult)
            {
                AIS_LOG(ENGINE, ERROR, "PowerSuspend failed for sensor ID 0x%x",
                        m_InputDevices[devIdx].sDeviceInfo.deviceID);
                result = tmpResult;
                continue;
            }
            m_InputDevices[devIdx].state = AIS_INPUT_STATE_SUSPEND;

            tmpResult = CameraDeviceControl(m_InputDevices[devIdx].hDevice,
                                            Camera_Sensor_AEEUID_CTL_STATE_POWER_OFF,
                                            &powerEventId, sizeof(powerEventId), NULL, 0, NULL);
            if (CAMERA_SUCCESS != tmpResult)
            {
                AIS_LOG(ENGINE, ERROR, "PowerOff failed for sensor ID 0x%x",
                        m_InputDevices[devIdx].sDeviceInfo.deviceID);
                result = tmpResult;
                continue;
            }
            m_InputDevices[devIdx].state = AIS_INPUT_STATE_OFF;
        }
    }
    else
    {
        uint32 streamIdx;

        if (NULL == pUsrCtxt)
        {
            AIS_LOG(ENGINE, ERROR, "input ctxt param is NULL");
            return CAMERA_EBADPARM;
        }

        for (streamIdx = 0; streamIdx < pUsrCtxt->m_numStreams; streamIdx++)
        {
            uint32 devId = pUsrCtxt->m_streams[streamIdx].inputCfg.devId;

            if (!m_InputDevices[devId].hDevice ||
                    m_InputDevices[devId].state == AIS_INPUT_STATE_UNAVAILABLE)
            {
                AIS_LOG(ENGINE, ERROR, "devIdx: 0x%x is not attached", devId);
                return CAMERA_EFAILED;
            }

            if (m_InputDevices[devId].state == AIS_INPUT_STATE_SUSPEND)
            {
                AIS_LOG(ENGINE, LOW, "devId: 0x%x already power suspend", devId);
                return result;
            }

            AIS_LOG(ENGINE, HIGH, "devId: 0x%x, refcnt: %d", devId, m_InputDevices[devId].refcnt);
            if (m_InputDevices[devId].refcnt == 0)
            {
                result = CameraDeviceControl(m_InputDevices[devId].hDevice,
                        Camera_Sensor_AEEUID_CTL_STATE_POWER_SUSPEND,
                        &powerEventId, sizeof(powerEventId), NULL, 0, NULL);
                if (CAMERA_SUCCESS != result)
                {
                    AIS_LOG(ENGINE, ERROR, "PowerSuspend failed for sensor ID 0x%x",
                            m_InputDevices[devId].sDeviceInfo.deviceID);
                    return result;
                }
                m_InputDevices[devId].state = AIS_INPUT_STATE_SUSPEND;

                result = CameraDeviceControl(m_InputDevices[devId].hDevice,
                                            Camera_Sensor_AEEUID_CTL_STATE_POWER_OFF,
                                            &powerEventId, sizeof(powerEventId), NULL, 0, NULL);
                if (CAMERA_SUCCESS != result)
                {
                    AIS_LOG(ENGINE, ERROR, "PowerOff failed for sensor ID 0x%x",
                            m_InputDevices[devId].sDeviceInfo.deviceID);
                    return result;
                }
                m_InputDevices[devId].state = AIS_INPUT_STATE_OFF;
            }
        }
    }

    return CAMERA_SUCCESS;
}

CameraResult AisInputConfigurer::PowerResume(AisUsrCtxt* pUsrCtxt, bool nGranular, CameraPowerEventType powerEventId)
{
    CameraResult result = CAMERA_SUCCESS;
    CameraResult tmpResult = CAMERA_SUCCESS;
    uint32 devIdx;

    if (!nGranular)
    {
        for (devIdx = 0; devIdx < m_nInputDevices; ++devIdx)
        {
            if (!m_InputDevices[devIdx].hDevice ||
                m_InputDevices[devIdx].state == AIS_INPUT_STATE_UNAVAILABLE)
            {
                AIS_LOG(ENGINE, LOW, "devIdx: 0x%x is not attached", devIdx);
                continue;
            }

            if ((m_InputDevices[devIdx].state != AIS_INPUT_STATE_SUSPEND)
                && (m_InputDevices[devIdx].state != AIS_INPUT_STATE_OFF))
            {
                AIS_LOG(ENGINE, HIGH, "devIdx: 0x%x already power resume", devIdx);
                continue;
            }

            tmpResult = CameraDeviceControl(m_InputDevices[devIdx].hDevice,
                                            Camera_Sensor_AEEUID_CTL_STATE_POWER_ON,
                                            &powerEventId, sizeof(powerEventId), NULL, 0, NULL);
            if (CAMERA_SUCCESS != tmpResult)
            {
                AIS_LOG(ENGINE, ERROR, "PowerON failed for sensor ID 0x%x",
                        m_InputDevices[devIdx].sDeviceInfo.deviceID);
                result = tmpResult;
                continue;
            }
            m_InputDevices[devIdx].state = AIS_INPUT_STATE_ON;

            tmpResult = CameraDeviceControl(m_InputDevices[devIdx].hDevice,
                                            Camera_Sensor_AEEUID_CTL_STATE_POWER_RESUME,
                                            &powerEventId, sizeof(powerEventId), NULL, 0, NULL);
            if (CAMERA_SUCCESS != tmpResult)
            {
                AIS_LOG(ENGINE, ERROR, "PowerResume failed for sensor ID 0x%x",
                        m_InputDevices[devIdx].sDeviceInfo.deviceID);
                result = tmpResult;
                continue;
            }
            m_InputDevices[devIdx].state = AIS_INPUT_STATE_RESUME;
        }
    }
    else
    {
        uint32 streamIdx;

        if (NULL == pUsrCtxt)
        {
            AIS_LOG(ENGINE, ERROR, "input ctxt param is NULL");
            return CAMERA_EBADPARM;
        }

        for (streamIdx = 0; streamIdx < pUsrCtxt->m_numStreams; streamIdx++)
        {
            uint32 devId = pUsrCtxt->m_streams[streamIdx].inputCfg.devId;

            if (!m_InputDevices[devId].hDevice ||
                    m_InputDevices[devId].state == AIS_INPUT_STATE_UNAVAILABLE)
            {
                AIS_LOG(ENGINE, ERROR, "devIdx: 0x%x is not attached", devId);
                return CAMERA_EFAILED;
            }
            AIS_LOG(ENGINE, HIGH, "enter device ID: 0x%x, devId %d, state %d",
                    m_InputDevices[devId].sDeviceInfo.deviceID, devId, m_InputDevices[devId].state);

            if ((m_InputDevices[devId].state != AIS_INPUT_STATE_SUSPEND)
                    && (m_InputDevices[devId].state != AIS_INPUT_STATE_OFF))
            {
                AIS_LOG(ENGINE, HIGH, "devId: 0x%x already power resume", devId);
                return CAMERA_SUCCESS;
            }

            result = CameraDeviceControl(m_InputDevices[devId].hDevice,
                    Camera_Sensor_AEEUID_CTL_STATE_POWER_ON,
                    &powerEventId, sizeof(powerEventId), NULL, 0, NULL);
            if (CAMERA_SUCCESS != result)
            {
                AIS_LOG(ENGINE, ERROR, "PowerOn failed for sensor ID 0x%x",
                        m_InputDevices[devId].sDeviceInfo.deviceID);
               return result;
            }
            m_InputDevices[devId].state = AIS_INPUT_STATE_ON;

            result = CameraDeviceControl(m_InputDevices[devId].hDevice,
                    Camera_Sensor_AEEUID_CTL_STATE_POWER_RESUME,
                    &powerEventId, sizeof(powerEventId), NULL, 0, NULL);
            if (CAMERA_SUCCESS != result)
            {
                AIS_LOG(ENGINE, ERROR, "PowerResume failed for sensor ID 0x%x",
                        m_InputDevices[devId].sDeviceInfo.deviceID);
                return result;
            }

            m_InputDevices[devId].state = AIS_INPUT_STATE_RESUME;

            AIS_LOG(ENGINE, HIGH, "exit: devId=%d, state=%d", devId, m_InputDevices[devId].state);
        }
    }
    return CAMERA_SUCCESS;
}

CameraResult AisInputConfigurer::FillStreamCSIParams(AisUsrCtxt* pUsrCtxt, AisUsrCtxtStreamType* pStream)
{
    CameraResult rc = CAMERA_SUCCESS;
    Camera_Sensor_MipiCsiInfoType csiInfo = {};
    uint32 devId = pStream->inputCfg.devId;
    uint32 srcId = pStream->inputCfg.srcId;

    AisInputCsiParamsType* pCsiParams = &pStream->inputCfg.csiInfo;

    rc = CameraDeviceControl(m_InputDevices[devId].hDevice,
            Camera_Sensor_AEEUID_CTL_CSI_INFO_PARAMS,
            NULL, 0, &csiInfo, sizeof(csiInfo), NULL);

    if (CAMERA_SUCCESS == rc)
    {
        pCsiParams->num_lanes = csiInfo.num_lanes; // TODO check against m_InputDevices[devId].numLanes;
        pCsiParams->lane_mask = csiInfo.lane_mask;
        pCsiParams->lane_assign = m_InputDevices[devId].laneAssign;
        pCsiParams->settle_count = csiInfo.settle_count;
        pCsiParams->is_csi_3phase = csiInfo.is_csi_3phase;
    }

    AIS_LOG_ON_ERR(ENGINE, (CAMERA_SUCCESS != rc),
            "Error retrieving csi params for devId %d srcId %d result=%d",
            devId, srcId, rc);

    return rc;
}

CameraResult AisInputConfigurer::FillStreamInputModeInfo(AisUsrCtxt* pUsrCtxt, AisUsrCtxtStreamType* pStream)
{
    CameraResult rc = CAMERA_SUCCESS;

    AisInputModeInfoType* pModeInfo = &pStream->inputCfg.inputModeInfo;
    uint32 devId = pStream->inputCfg.devId;
    uint32 srcId = pStream->inputCfg.srcId;
    uint32 currentMode = 0;  //Todo: This needs to be set and queried

    rc = CameraDeviceControl(m_InputDevices[devId].hDevice,
            Camera_Sensor_AEEUID_CTL_INFO_SUBCHANNELS,
            NULL, 0,
            &m_InputDevices[devId].subchannelsInfo,
            sizeof(m_InputDevices[devId].subchannelsInfo), NULL);

    if (CAMERA_SUCCESS == rc)
    {
        rc = GetModeInfo(pUsrCtxt, pStream, currentMode, pModeInfo);
    }

    AIS_LOG_ON_ERR(ENGINE, (CAMERA_SUCCESS != rc),
            "Error retrieving input mode info for devId %d srcId %d result=%d",
            devId, srcId, rc);

    return rc;
}


CameraResult AisInputConfigurer::Config(AisUsrCtxt* pUsrCtxt)
{
    CameraResult rc = CAMERA_SUCCESS;
    uint32 streamIdx;

    rc = ValidateInputId(pUsrCtxt);
    if (CAMERA_SUCCESS != rc)
    {
        AIS_LOG(ENGINE, ERROR, "Input %d not connected",(int)pUsrCtxt->m_inputId);
        return rc;
    }

    if (CAMERA_SUCCESS == rc)
    {
        //@TODO: config user passed mode here if needed
        uint32 mode = 0;
        rc = SetParam(pUsrCtxt, AIS_INPUT_CTRL_MODE, &mode);
    }

    if(CAMERA_SUCCESS == rc && (pUsrCtxt->m_usrSettings.bitmask & (1 << QCARCAM_PARAM_RESOLUTION)))
    {
        qcarcam_res_t resInfo;
        resInfo.width = pUsrCtxt->m_usrSettings.width;
        resInfo.height = pUsrCtxt->m_usrSettings.height;

        rc = SetParam(pUsrCtxt,
                AIS_INPUT_CTRL_RESOLUTION,
                &resInfo);

        AIS_LOG(ENGINE, HIGH, "QCARCAM_PARAM_RESOLUTION is set to %dx%d",
                resInfo.width,resInfo.height);
    }

    for (streamIdx = 0; streamIdx < pUsrCtxt->m_numStreams; streamIdx++)
    {
        AisUsrCtxtStreamType* pStream = &pUsrCtxt->m_streams[streamIdx];
        if (CAMERA_SUCCESS == rc)
        {
            rc = FillStreamCSIParams(pUsrCtxt, pStream);

            AIS_LOG(ENGINE, HIGH, "settle %d lanes %d mask 0x%x assign 0x%x",
                    pStream->inputCfg.csiInfo.settle_count,
                    pStream->inputCfg.csiInfo.num_lanes,
                    pStream->inputCfg.csiInfo.lane_mask,
                    pStream->inputCfg.csiInfo.lane_assign);
        }

        if (CAMERA_SUCCESS == rc)
        {
            rc = FillStreamInputModeInfo(pUsrCtxt, pStream);
            AIS_LOG(ENGINE, HIGH, "width %d height %d fps %d vc %d dt %d interlaced %d",
                    pStream->inputCfg.inputModeInfo.width, pStream->inputCfg.inputModeInfo.height,
                    pStream->inputCfg.inputModeInfo.fps, pStream->inputCfg.inputModeInfo.vc,
                    pStream->inputCfg.inputModeInfo.dt, pStream->inputCfg.inputModeInfo.interlaced);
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
CameraResult AisInputConfigurer::Start(AisUsrCtxt* pUsrCtxt)
{
    CameraResult rc = CAMERA_SUCCESS;
    uint32 streamIdx;

    for (streamIdx = 0; streamIdx < pUsrCtxt->m_numStreams && CAMERA_SUCCESS == rc; streamIdx++)
    {
        AisUsrCtxtStreamType* pStream = &pUsrCtxt->m_streams[streamIdx];

        rc = StartStream(pUsrCtxt, pStream);
        if (CAMERA_SUCCESS != rc)
        {
            //clean up by stopping any configured streams
            while (streamIdx)
            {
                streamIdx--;
                pStream = &pUsrCtxt->m_streams[streamIdx];

                (void)StopStream(pUsrCtxt, pStream);
            }
            break;
        }
    }

    return rc;
}

/**
 * StartStream
 *
 * @brief Start Input Dev used by a stream
 *
 * @param AisUsrCtxt
 * @param AisUsrCtxtStreamType
 *
 * @return CameraResult
 */
CameraResult AisInputConfigurer::StartStream(AisUsrCtxt* pUsrCtxt, AisUsrCtxtStreamType* pStream)
{
    CameraResult rc = CAMERA_SUCCESS;
    uint32 devId = pStream->inputCfg.devId;

    AIS_LOG(ENGINE, HIGH, "devId=%d, state=%d", devId, m_InputDevices[devId].state);

    //Start if not already started
    if (AIS_INPUT_STATE_ON == m_InputDevices[devId].state ||
        AIS_INPUT_STATE_RESUME == m_InputDevices[devId].state)
    {
        rc = CameraDeviceControl(m_InputDevices[devId].hDevice,
                Camera_Sensor_AEEUID_CTL_STATE_FRAME_OUTPUT_START,
                &pStream->inputCfg.srcId, 0, NULL, 0, NULL);
        AIS_LOG_ON_ERR(ENGINE, (CAMERA_SUCCESS != rc), "Failed to start input device %d rc=%d", devId, rc);
        if (CAMERA_SUCCESS == rc)
        {
            m_InputDevices[devId].state = AIS_INPUT_STATE_STREAMING;
        }
    }
    else if (AIS_INPUT_STATE_STREAMING != m_InputDevices[devId].state)
    {
        rc = CAMERA_EBADSTATE;
    }

    //If success, increment refcount
    if (CAMERA_SUCCESS == rc)
    {
        m_InputDevices[devId].refcnt++;
        AIS_LOG(ENGINE, MED, "input start refcnt %d", m_InputDevices[devId].refcnt);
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
CameraResult AisInputConfigurer::Stop(AisUsrCtxt* pUsrCtxt)
{
    CameraResult rc = CAMERA_SUCCESS;
    uint32 streamIdx;

    for (streamIdx = 0; streamIdx < pUsrCtxt->m_numStreams; streamIdx++)
    {
        CameraResult tmp_rc;

        CAMERA_LOG_FIRST_ERROR(StopStream(pUsrCtxt, &pUsrCtxt->m_streams[streamIdx]), rc, tmp_rc);;
    }

    return rc;
}

/**
 * StopStream
 *
 * @brief Stop Input Dev used by a stream
 *
 * @param AisUsrCtxtStreamType
 *
 * @return CameraResult
 */
CameraResult AisInputConfigurer::StopStream(AisUsrCtxt* pUsrCtxt, AisUsrCtxtStreamType* pStream)
{
    CameraResult rc = CAMERA_SUCCESS;
    uint32 devId = pStream->inputCfg.devId;

    //Check to ensure refcount valid
    if (m_InputDevices[devId].refcnt)
    {
        m_InputDevices[devId].refcnt--;

        AIS_LOG(ENGINE, MED, "Input stop dev: %d refcount %d",
                devId, m_InputDevices[devId].refcnt);

        //only stop if streaming and no more users
        if (0 == m_InputDevices[devId].refcnt &&
                AIS_INPUT_STATE_STREAMING == m_InputDevices[devId].state)
        {
            AIS_LOG(ENGINE, HIGH, "No active users. Stop device %d", devId);
            rc = CameraDeviceControl(m_InputDevices[devId].hDevice,
                    Camera_Sensor_AEEUID_CTL_STATE_FRAME_OUTPUT_STOP,
                    NULL, 0, NULL, 0, NULL);
            AIS_LOG_ON_ERR(ENGINE, (CAMERA_SUCCESS != rc), "Failed to stop input device %d rc=%d", devId, rc);
            m_InputDevices[devId].state = AIS_INPUT_STATE_ON;
        }
    }
    else
    {
        AIS_LOG(ENGINE, ERROR, "Trying to stop Input dev: %d but refcount %d", devId, m_InputDevices[devId].refcnt);
        rc = CAMERA_EBADSTATE;
    }

    return rc;
}

CameraResult AisInputConfigurer::Resume(AisUsrCtxt* pUsrCtxt)
{
    CameraResult rc = CAMERA_SUCCESS;

    return rc;
}

CameraResult AisInputConfigurer::Pause(AisUsrCtxt* pUsrCtxt)
{
    CameraResult rc = CAMERA_SUCCESS;

    return rc;
}


CameraResult AisInputConfigurer::SetParam(AisUsrCtxt* pUsrCtxt, uint32 nCtrl, void *param)
{
    CameraResult rc = CAMERA_SUCCESS;
    uint32 streamIdx;

    for (streamIdx = 0; streamIdx < pUsrCtxt->m_numStreams && CAMERA_SUCCESS == rc; streamIdx++)
    {
        AisUsrCtxtStreamType* pStream = &pUsrCtxt->m_streams[streamIdx];
        uint32 devId = pStream->inputCfg.devId;
        uint32 srcId = pStream->inputCfg.srcId;

        switch (nCtrl)
        {
        case AIS_INPUT_CTRL_MODE:
        {
            rc = CameraDeviceControl(m_InputDevices[devId].hDevice,
                    Camera_Sensor_AEEUID_CTL_CONFIG_MODE,
                    param, sizeof(uint32), NULL, 0, NULL);
            break;
        }
        case AIS_INPUT_CTRL_RESOLUTION:
        {
            rc = CameraDeviceControl(m_InputDevices[devId].hDevice,
                    Camera_Sensor_AEEUID_CTL_CONFIG_RESOLUTION,
                    param, sizeof(qcarcam_res_t), NULL, 0, NULL);
            break;
        }
        case AIS_INPUT_CTRL_EXPOSURE_CONFIG:
        {
            Camera_Sensor_ParamConfigType sSensorConfig;
            sSensorConfig.paramId = QCARCAM_PARAM_EXPOSURE;
            sSensorConfig.srcId = srcId;
            sSensorConfig.param.pExposureConfig = &pUsrCtxt->m_usrSettings.exposure_params;

            rc = CameraDeviceControl(m_InputDevices[devId].hDevice,
                    Camera_Sensor_AEEUID_CTL_CONFIG_SENSOR_PARAMS,
                    &sSensorConfig, sizeof(Camera_Sensor_ParamConfigType), NULL, 0, NULL);
            AIS_LOG_ON_ERR(ENGINE, (CAMERA_SUCCESS != rc),
                    "Error setting  AIS_INPUT_EXPOSURE_CONFIG for devID =%d, inputid=%d, result=%d",
                    devId, pUsrCtxt->m_inputId, rc);
            break;
        }
        case AIS_INPUT_CTRL_HDR_EXPOSURE_CONFIG:
        {
            Camera_Sensor_ParamConfigType sSensorConfig;
            sSensorConfig.paramId = QCARCAM_PARAM_HDR_EXPOSURE;
            sSensorConfig.srcId = srcId;
            sSensorConfig.param.pHdrExposureConfig = &pUsrCtxt->m_usrSettings.hdr_exposure;

            rc = CameraDeviceControl(m_InputDevices[devId].hDevice,
                    Camera_Sensor_AEEUID_CTL_CONFIG_SENSOR_PARAMS,
                    &sSensorConfig, sizeof(Camera_Sensor_ParamConfigType), NULL, 0, NULL);
            AIS_LOG_ON_ERR(ENGINE, (CAMERA_SUCCESS != rc),
                    "Error setting  AIS_INPUT_EXPOSURE_CONFIG for devID =%d, inputid=%d, result=%d",
                    devId, pUsrCtxt->m_inputId, rc);
            break;
        }
        case AIS_INPUT_CTRL_SATURATION_CONFIG:
        {
            Camera_Sensor_ParamConfigType sSensorConfig;
            sSensorConfig.paramId = QCARCAM_PARAM_SATURATION;
            sSensorConfig.srcId = srcId;
            sSensorConfig.param.fVal = pUsrCtxt->m_usrSettings.saturation_param;

            rc = CameraDeviceControl(m_InputDevices[devId].hDevice,
                    Camera_Sensor_AEEUID_CTL_CONFIG_SENSOR_PARAMS,
                    &sSensorConfig, sizeof(Camera_Sensor_ParamConfigType), NULL, 0, NULL);
            AIS_LOG_ON_ERR(ENGINE, (CAMERA_SUCCESS != rc),
                    "Error setting  AIS_INPUT_CTRL_SATURATION_CONFIG for devID =%d, inputid=%d, result=%d",
                    devId, pUsrCtxt->m_inputId, rc);
            break;
        }
        case AIS_INPUT_CTRL_HUE_CONFIG:
        {
            Camera_Sensor_ParamConfigType sSensorConfig;
            sSensorConfig.paramId = QCARCAM_PARAM_HUE;
            sSensorConfig.srcId = srcId;
            sSensorConfig.param.fVal = pUsrCtxt->m_usrSettings.hue_param;

            rc = CameraDeviceControl(m_InputDevices[devId].hDevice,
                    Camera_Sensor_AEEUID_CTL_CONFIG_SENSOR_PARAMS,
                    &sSensorConfig, sizeof(Camera_Sensor_ParamConfigType), NULL, 0, NULL);
            AIS_LOG_ON_ERR(ENGINE, (CAMERA_SUCCESS != rc),
                    "Error setting  AIS_INPUT_CTRL_HUE_CONFIG for devID =%d, inputid=%d, result=%d",
                    devId, pUsrCtxt->m_inputId, rc);
            break;
        }
        case AIS_INPUT_CTRL_GAMMA_CONFIG:
        {
            Camera_Sensor_ParamConfigType sSensorConfig;
            qcarcam_gamma_config_t gammaConfig = {};
            gammaConfig.config_type = pUsrCtxt->m_usrSettings.gamma_params.config_type;
            if (gammaConfig.config_type == QCARCAM_GAMMA_EXPONENT)
            {
                gammaConfig.gamma.f_value = pUsrCtxt->m_usrSettings.gamma_params.f_value;
            }
            else
            {
                gammaConfig.gamma.table.length = pUsrCtxt->m_usrSettings.gamma_params.length;
                gammaConfig.gamma.table.p_value = pUsrCtxt->m_usrSettings.gamma_params.table;
            }

            sSensorConfig.paramId = QCARCAM_PARAM_GAMMA;
            sSensorConfig.srcId = srcId;
            sSensorConfig.param.pGammaConfig = &gammaConfig;

            rc = CameraDeviceControl(m_InputDevices[devId].hDevice,
                    Camera_Sensor_AEEUID_CTL_CONFIG_SENSOR_PARAMS,
                    &sSensorConfig, sizeof(Camera_Sensor_ParamConfigType), NULL, 0, NULL);
            AIS_LOG_ON_ERR(ENGINE, (CAMERA_SUCCESS != rc),
                    "Error setting  AIS_INPUT_CTL_GAMMA_CONFIG for devID =%d, inputid=%d, result=%d",
                    devId, pUsrCtxt->m_inputId, rc);
            break;
        }
        case AIS_INPUT_CTRL_VENDOR_PARAM:
        {
            Camera_Sensor_ParamConfigType sSensorConfig;
            sSensorConfig.paramId = QCARCAM_PARAM_VENDOR;
            sSensorConfig.srcId = srcId;
            sSensorConfig.param.pVendorParam = (qcarcam_vendor_param_t*)param;

            rc = CameraDeviceControl(m_InputDevices[devId].hDevice,
                    Camera_Sensor_AEEUID_CTL_CONFIG_SENSOR_PARAMS,
                    &sSensorConfig, sizeof(Camera_Sensor_ParamConfigType), NULL, 0, NULL);
            AIS_LOG_ON_ERR(ENGINE, (CAMERA_SUCCESS != rc),
                    "Error setting  AIS_INPUT_CTRL_VENDOR_PARAM for devID =%d, inputid=%d, result=%d",
                    devId, pUsrCtxt->m_inputId, rc);

            break;
        }
        case AIS_INPUT_CTRL_GRID_ZOOM:
        {
            Camera_Sensor_ParamConfigType sSensorConfig;
            sSensorConfig.paramId = QCARCAM_PARAM_GRID_ZOOM;
            sSensorConfig.srcId = srcId;

            memcpy(sSensorConfig.param.sensor_lvds_config.lvds_message, pUsrCtxt->m_usrSettings.lvds_message,
                   (size_t)LVDS_GRID_ZOOM_SIZE);
            sSensorConfig.param.sensor_lvds_config.message_id = LVDS_ZOOM_REQ_ID;
            
            rc = CameraDeviceControl(m_InputDevices[devId].hDevice,
                    Camera_Sensor_AEEUID_CTL_CONFIG_SENSOR_I2C_GATEWAY,
                    &sSensorConfig, sizeof(Camera_Sensor_ParamConfigType), NULL, 0, NULL);
            
            AIS_LOG_ON_ERR(ENGINE, (CAMERA_SUCCESS != rc),
                    "Error setting  AIS_INPUT_CTRL_VENDOR_PARAM for devID =%d, inputid=%d, result=%d",
                    devId, pUsrCtxt->m_inputId, rc);

            break;
        }
        case AIS_INPUT_CTRL_SYSTEM_STATUS:
        {
            Camera_Sensor_ParamConfigType sSensorConfig;
            sSensorConfig.paramId = QCARCAM_PARAM_SYSTEM_STATUS;
            sSensorConfig.srcId = srcId;

            memcpy(sSensorConfig.param.sensor_lvds_config.lvds_message, pUsrCtxt->m_usrSettings.lvds_message,
                   (size_t)LVDS_SYSTEM_STATUS_SIZE);
            sSensorConfig.param.sensor_lvds_config.message_id = LVDS_SYSTEM_STATUS_ID;

            rc = CameraDeviceControl(m_InputDevices[devId].hDevice,
                    Camera_Sensor_AEEUID_CTL_CONFIG_SENSOR_I2C_GATEWAY,
                    &sSensorConfig, sizeof(Camera_Sensor_ParamConfigType), NULL, 0, NULL);
        
            AIS_LOG_ON_ERR(ENGINE, (CAMERA_SUCCESS != rc),
                    "Error setting  AIS_INPUT_CTRL_SYSTEM_STATUS for devID =%d, inputid=%d, result=%d",
                    devId, pUsrCtxt->m_inputId, rc);

            break;
        }
        case AIS_INPUT_CTRL_VEHICLE_UPDATE_1:
        {
            Camera_Sensor_ParamConfigType sSensorConfig;
            sSensorConfig.paramId = QCARCAM_PARAM_VEHICLE_UPDATE_1;
            sSensorConfig.srcId = srcId;
      
            memcpy(sSensorConfig.param.sensor_lvds_config.lvds_message, pUsrCtxt->m_usrSettings.lvds_message,
                   (size_t)LVDS_VEHICLE_UPD_1_SIZE);
            sSensorConfig.param.sensor_lvds_config.message_id =  LVDS_VEHICLE_UPD_1_ID;

            rc = CameraDeviceControl(m_InputDevices[devId].hDevice,
                    Camera_Sensor_AEEUID_CTL_CONFIG_SENSOR_I2C_GATEWAY,
                    &sSensorConfig, sizeof(Camera_Sensor_ParamConfigType), NULL, 0, NULL);

            AIS_LOG_ON_ERR(ENGINE, (CAMERA_SUCCESS != rc),
                    "Error setting  AIS_INPUT_CTRL_VEHICLE_UPDATE_1 for devID =%d, inputid=%d, result=%d", devId, pUsrCtxt->m_inputId, rc);

            break;
        }
        case AIS_INPUT_CTRL_VEHICLE_UPDATE_2:
        {
            Camera_Sensor_ParamConfigType sSensorConfig;
            sSensorConfig.paramId = QCARCAM_PARAM_VEHICLE_UPDATE_2;
            sSensorConfig.srcId = srcId;

            memcpy(sSensorConfig.param.sensor_lvds_config.lvds_message, pUsrCtxt->m_usrSettings.lvds_message,
                   (size_t)LVDS_VEHICLE_UPD_2_SIZE);
            sSensorConfig.param.sensor_lvds_config.message_id = LVDS_VEHICLE_UPD_2_ID;

            rc = CameraDeviceControl(m_InputDevices[devId].hDevice,
                    Camera_Sensor_AEEUID_CTL_CONFIG_SENSOR_I2C_GATEWAY,
                    &sSensorConfig, sizeof(Camera_Sensor_ParamConfigType), NULL, 0, NULL);

            AIS_LOG_ON_ERR(ENGINE, (CAMERA_SUCCESS != rc),
                    "Error setting  AIS_INPUT_CTRL_VEHICLE_UPDATE_2 for devID =%d, inputid=%d, result=%d", devId, pUsrCtxt->m_inputId, rc);

            break;
        }
        case AIS_INPUT_CTRL_PWR_SHUTDOWN_NOTIFICATION:
        {
            Camera_Sensor_ParamConfigType sSensorConfig;
            sSensorConfig.paramId = QCARCAM_PARAM_PWR_SHUTDOWN_NOTIFICATION;
            sSensorConfig.srcId = srcId;

            memcpy(sSensorConfig.param.sensor_lvds_config.lvds_message, pUsrCtxt->m_usrSettings.lvds_message,
                   (size_t)LVDS_PWR_SHUTDOWN_NTF_SIZE);
            sSensorConfig.param.sensor_lvds_config.message_id = LVDS_PWR_SHUTDOWN_NTF_ID;

            rc = CameraDeviceControl(m_InputDevices[devId].hDevice,
                    Camera_Sensor_AEEUID_CTL_CONFIG_SENSOR_I2C_GATEWAY,
                    &sSensorConfig, sizeof(Camera_Sensor_ParamConfigType), NULL, 0, NULL);

            AIS_LOG_ON_ERR(ENGINE, (CAMERA_SUCCESS != rc),
                    "Error setting  AIS_INPUT_CTRL_PWR_SHUTDOWN_NOTIFICATION for devID =%d, inputid=%d, result=%d", devId, pUsrCtxt->m_inputId, rc);

            break;
        }
        case AIS_INPUT_DIAGNOSTIC_REQUEST:
        {
            Camera_Sensor_ParamConfigType sSensorConfig;
            sSensorConfig.paramId = QCARCAM_PARAM_DIAGNOSTIC_REQUEST;
            sSensorConfig.srcId = srcId;

            memcpy(sSensorConfig.param.sensor_lvds_config.lvds_message, pUsrCtxt->m_usrSettings.lvds_message,
                   (size_t)LVDS_DIAGNOSTIC_REQUEST_SIZE);
            sSensorConfig.param.sensor_lvds_config.message_id = LVDS_DIAGNOSTIC_REQUEST_ID;

            rc = CameraDeviceControl(m_InputDevices[devId].hDevice,
                    Camera_Sensor_AEEUID_CTL_CONFIG_SENSOR_I2C_GATEWAY,
                    &sSensorConfig, sizeof(Camera_Sensor_ParamConfigType), NULL, 0, NULL);

            AIS_LOG_ON_ERR(ENGINE, (CAMERA_SUCCESS != rc),
                    "Error setting  AIS_INPUT_DIAGNOSTIC_REQUEST for devID =%d, inputid=%d, result=%d",
                    devId, pUsrCtxt->m_inputId, rc);
            break;
        }
        default:
        {
            AIS_LOG(ENGINE, ERROR, "Unsupported CTRL_ID %d", nCtrl);
            rc = CAMERA_EBADPARM;
            break;
        }
        }

    }

    return rc;
}

CameraResult AisInputConfigurer::GetParam(AisUsrCtxt* pUsrCtxt, uint32 nCtrl, void *param)
{
    CameraResult result = CAMERA_SUCCESS;

    switch (nCtrl)
    {
        case AIS_INPUT_CTRL_INPUT_INTERF:
        {
            uint32 idx;
            uint32 streamIdx;

            for (idx = 0; idx < m_nInputMapping; idx++)
            {
                if (pUsrCtxt->m_inputId == m_InputMappingTable[idx].sInfo.aisInputId)
                {
                    for (streamIdx = 0; streamIdx < pUsrCtxt->m_numStreams; streamIdx++)
                    {
                        AisUsrCtxtStreamType* pStream = &pUsrCtxt->m_streams[streamIdx];

                        pStream->inputCfg.devId = m_InputMappingTable[idx].devIdx[streamIdx];
                        pStream->inputCfg.srcId = m_InputMappingTable[idx].sInfo.inputSrc[streamIdx].srcId;
                    }

                    pUsrCtxt->m_opMode = m_InputMappingTable[idx].sInfo.opMode;
                    break;
                }
            }
        }
        break;
        case AIS_INPUT_CTRL_FIELD_TYPE:
        {
            uint32 devId = pUsrCtxt->m_streams[0].inputCfg.devId;
            result = CameraDeviceControl(m_InputDevices[devId].hDevice,
                Camera_Sensor_AEEUID_CTL_QUERY_FIELD,
                NULL, 0,
                param, sizeof(AisFieldInfoType), NULL);
            break;
        }
        case AIS_INPUT_CTRL_VENDOR_PARAM:
        {
            for (uint32 streamIdx = 0; streamIdx < pUsrCtxt->m_numStreams && CAMERA_SUCCESS == result; streamIdx++)
            {
                AisUsrCtxtStreamType* pStream = &pUsrCtxt->m_streams[streamIdx];
                uint32 devId = pStream->inputCfg.devId;
                uint32 srcId = pStream->inputCfg.srcId;

                Camera_Sensor_ParamConfigType sSensorConfig;
                sSensorConfig.paramId = QCARCAM_PARAM_VENDOR;
                sSensorConfig.srcId = srcId;
                sSensorConfig.param.pVendorParam = (qcarcam_vendor_param_t*)param;

                result = CameraDeviceControl(m_InputDevices[devId].hDevice,
                    Camera_Sensor_AEEUID_CTL_GET_VENDOR_PARAM,
                    NULL, 0,
                    &sSensorConfig, sizeof(Camera_Sensor_ParamConfigType), NULL);

                AIS_LOG_ON_ERR(ENGINE, (CAMERA_SUCCESS != result),
                    "Error getting  Camera_Sensor_AEEUID_CTL_GET_VENDOR_PARAM for devID =%d, inputid=%d, result=%d",
                    devId, pUsrCtxt->m_inputId, result);
            }
            break;
        }
        case AIS_INPUT_CTRL_SYSTEM_STATUS:
        {
            AisUsrCtxtStreamType* pStream = &pUsrCtxt->m_streams[0];
            uint32 devId = pStream->inputCfg.devId;
            uint32 srcId = pStream->inputCfg.srcId;

            Camera_Sensor_ParamConfigType sSensorConfig;
            sSensorConfig.param.sensor_lvds_config.message_id =
                    LVDS_SYSTEM_STATUS_ID;
            sSensorConfig.paramId = QCARCAM_PARAM_SYSTEM_STATUS;

            result = CameraDeviceControl(m_InputDevices[devId].hDevice,
                    Camera_Sensor_AEEUID_CTL_CONFIG_SENSOR_I2C_GATEWAY,
                    NULL, 0,
                    &sSensorConfig, sizeof(Camera_Sensor_ParamConfigType),
                    NULL);

            if (CAMERA_SUCCESS == result)
            {
                memcpy(pUsrCtxt->m_usrSettings.lvds_message,
                       sSensorConfig.param.sensor_lvds_config.lvds_message,
                       (size_t)LVDS_SYSTEM_STATUS_SIZE);
            }

            AIS_LOG_ON_ERR(ENGINE, (CAMERA_SUCCESS != result),
                "Error retrieving LVDS command for devId %d srcId %d result=%d",
                devId, srcId, result);
        }
        break;
        case AIS_INPUT_CTRL_INPUT_STATUS:
        {
            uint32 devId = 0;
            uint32* input_param = (uint32 *)param;
            if ((param == NULL) || ((*input_param) == 0xFF))
            {
                AisUsrCtxtStreamType* pStream = &pUsrCtxt->m_streams[0];
                devId = pStream->inputCfg.devId;
            }
            else
            {
                uint32 idx;
                for (idx = 0; idx < m_nInputMapping; idx++)
                {
                    if (*input_param == m_InputMappingTable[idx].sInfo.aisInputId)
                    {
                        devId = m_InputMappingTable[idx].devIdx[0];
                        break;
                    }
                }
            }
            result = CameraDeviceControl(m_InputDevices[devId].hDevice,
                    Camera_Sensor_AEEUID_CTL_INPUT_STATUS,
                    NULL, 0,
                    input_param, sizeof(uint32),
                    NULL);
            *input_param = (*input_param == CAMERA_SUCCESS) ?
                                          QCARCAM_INPUT_SIGNAL_VALID : QCARCAM_INPUT_SIGNAL_LOST;

            if (CAMERA_SUCCESS != result)
            {
                /* WA for cases if input status reciving via QCarCam API not supported
                 * by currently used driver.
                 */
                *input_param = QCARCAM_INPUT_SIGNAL_VALID;
            }
        }
        break;
        case AIS_INPUT_DIAGNOSTIC_RESPONSE:
        {
            AisUsrCtxtStreamType* pStream = &pUsrCtxt->m_streams[0];
            uint32 devId = pStream->inputCfg.devId;
            uint32 srcId = pStream->inputCfg.srcId;

            Camera_Sensor_ParamConfigType sSensorConfig;

            sSensorConfig.param.sensor_lvds_config.message_id = LVDS_DIAGNOSTIC_RESPONSE_ID;
            sSensorConfig.paramId = QCARCAM_PARAM_DIAGNOSTIC_RESPONSE;

            result = CameraDeviceControl(m_InputDevices[devId].hDevice,
                    Camera_Sensor_AEEUID_CTL_CONFIG_SENSOR_I2C_GATEWAY,
                    NULL, 0,
                    &sSensorConfig, sizeof(Camera_Sensor_ParamConfigType),
                    NULL);

            if (CAMERA_SUCCESS == result)
            {
                memcpy(pUsrCtxt->m_usrSettings.lvds_message,
                       sSensorConfig.param.sensor_lvds_config.lvds_message,
                       (size_t)LVDS_DIAGNOSTIC_RESPONSE_SIZE);
            }

            AIS_LOG_ON_ERR(ENGINE, (CAMERA_SUCCESS != result),
                    "Error setting AIS_INPUT_DIAGNOSTIC_RESPONSE for devID =%d, inputid=%d, result=%d",
                    devId, srcId, result);
        }
        break;
        default:
            AIS_LOG(ENGINE, ERROR, "Unsupported CTRL_ID %d", nCtrl);
            result = CAMERA_EBADPARM;
            break;
    }


    return result;
}


//////////////////////////////////////////////////////////////////////////////////
/// FUNCTIONS
//////////////////////////////////////////////////////////////////////////////////
CameraResult AisInputConfigurer::GetModeInfo(AisUsrCtxt* pUsrCtxt, AisUsrCtxtStreamType* pStream,
                                             uint32 mode, AisInputModeInfoType* pModeInfo)
{
    CameraResult rc = CAMERA_ERESOURCENOTFOUND;
    uint32 i;
    uint32 devId = pStream->inputCfg.devId;
    uint32 srcId = pStream->inputCfg.srcId;

    if (devId >= MAX_CAMERA_INPUT_DEVICES)
    {
        AIS_LOG(ENGINE, ERROR, "Invalid input devId %d srcId %d");
        return CAMERA_EBADPARM;
    }

    for (i = 0; i < m_InputDevices[devId].subchannelsInfo.num_subchannels; i++)
    {
        if (m_InputDevices[devId].subchannelsInfo.subchannels[i].src_id == srcId)
        {
            pModeInfo->width = m_InputDevices[devId].subchannelsInfo.subchannels[i].modes[mode].res.width;
            pModeInfo->height = m_InputDevices[devId].subchannelsInfo.subchannels[i].modes[mode].res.height;
            pModeInfo->fps = m_InputDevices[devId].subchannelsInfo.subchannels[i].modes[mode].res.fps;
            pModeInfo->vc = m_InputDevices[devId].subchannelsInfo.subchannels[i].modes[mode].channel_info.vc;
            pModeInfo->dt = m_InputDevices[devId].subchannelsInfo.subchannels[i].modes[mode].channel_info.dt;
            pModeInfo->fmt = m_InputDevices[devId].subchannelsInfo.subchannels[i].modes[mode].fmt;
            pModeInfo->interlaced = m_InputDevices[devId].subchannelsInfo.subchannels[i].modes[mode].interlaced;
            pModeInfo->crop_info.left = m_InputDevices[devId].subchannelsInfo.subchannels[i].modes[mode].crop_info.x_offset;
            pModeInfo->crop_info.top = m_InputDevices[devId].subchannelsInfo.subchannels[i].modes[mode].crop_info.y_offset;
            pModeInfo->crop_info.right = m_InputDevices[devId].subchannelsInfo.subchannels[i].modes[mode].crop_info.width + pModeInfo->crop_info.left - 1;
            pModeInfo->crop_info.bottom = m_InputDevices[devId].subchannelsInfo.subchannels[i].modes[mode].crop_info.height + pModeInfo->crop_info.top - 1;
            rc = CAMERA_SUCCESS;
            break;
        }
    }

    return rc;
}



uint32 AisInputConfigurer::GetDeviceId(uint32 device_id)
{
    uint32 devId;

    for (devId = 0; devId < m_nInputDevices; ++devId)
    {
        if (m_InputDevices[devId].devId == device_id)
        {
            return devId;
        }
    }

    return MAX_CAMERA_INPUT_DEVICES;
}

CameraResult AisInputConfigurer::InputDeviceCallback(void* pClientData,
        uint32 uidEvent, int nEventDataLen, void* pEventData)
{
    CameraResult rc = CAMERA_SUCCESS;
    AisInputConfigurer* pCtxt = (AisInputConfigurer*)pClientData;

    if (nEventDataLen != sizeof(input_message_t))
    {
        AIS_LOG(ENGINE, ERROR, "Received input callback with incorrect size=%d", nEventDataLen);
        return CAMERA_EBADPARM;
    }
    else if (!pCtxt)
    {
        AIS_LOG(ENGINE, ERROR, "Received input callback with null data");
        return CAMERA_EMEMPTR;
    }

    AIS_LOG(ENGINE, LOW, "Received %d", uidEvent);

    switch (uidEvent)
    {
    case INPUT_MSG_ID_LOCK_STATUS:
    {
        input_message_t * port_status_message = NULL;
        AisEventMsgType msg;

        port_status_message = (input_message_t *)pEventData;
        if (port_status_message != NULL)
        {
            if(port_status_message->payload.event == INPUT_SIGNAL_PASS_ERR_EVENT){
                uint32 devid = pCtxt->GetDeviceId(port_status_message->device_id);
                CameraInputDeviceInterfaceType inputInterface;
                if (CameraPlatformGetInputDeviceInterface(devid, &inputInterface))
                {
                    AIS_LOG(ENGINE, ERROR, "Could not get sensor interface info for device ID : 0x%x", devid);
                    inputInterface.csid = 0;
                }

                AIS_LOG(ENGINE, HIGH, "Notice CSI%d_FATAL_ERROR by PASS ERROR",inputInterface.csid);

                msg.eventId = AIS_EVENT_CSI_FATAL_ERROR;
                msg.payload.ifeError.bufIdx = inputInterface.csid;
            }
            else
            {

                AIS_LOG(ENGINE, HIGH, "LOCK_STATUS for source %d is %d for device-id 0x%x",
                      port_status_message->payload.src, port_status_message->payload.event, port_status_message->device_id);

                msg.eventId = AIS_EVENT_INPUT_STATUS;
                msg.payload.inputStatus.devId = pCtxt->GetDeviceId(port_status_message->device_id);
                msg.payload.inputStatus.status =((port_status_message->payload.event == INPUT_SIGNAL_VALID_EVENT)
                                                       ? QCARCAM_INPUT_SIGNAL_VALID : QCARCAM_INPUT_SIGNAL_LOST);
                msg.payload.inputStatus.srcId = port_status_message->payload.src;

                rc = AisEngine::GetInstance()->QueueEvent(&msg);
            }
        }
        else
        {
             AIS_LOG(ENGINE, ERROR, "Invalid imaging input message");
        }

        break;
    }
    case INPUT_MSG_ID_MODE_CHANGE:
    {
        AIS_LOG(ENGINE, ERROR, "Received INPUT_MSG_ID_MODE_CHANGE");
        break;
    }
    case INPUT_MSG_ID_FATAL_ERROR:
    {
        AIS_LOG(ENGINE, ERROR, "Received INPUT_MSG_ID_FATAL_ERROR");
        break;
    }
    case INPUT_MSG_ID_VENDOR_EVENT:
    {
        AisEventMsgType msg;
        input_message_t * input_message = NULL;
        input_message = (input_message_t *)pEventData;
        AIS_LOG(ENGINE, HIGH, "receive vendor event");
        if (input_message)
        {
            msg.payload.vendorEvent.src_id = input_message->vendor_payload.src;
            msg.eventId = AIS_EVENT_VENDOR;
            msg.payload.vendorEvent.vendor_param = input_message->vendor_payload.data;
            msg.payload.vendorEvent.dev_id = pCtxt->GetDeviceId(input_message->device_id);
            rc = AisEngine::GetInstance()->QueueEvent(&msg);

            AIS_LOG_ON_ERR(ENGINE, (CAMERA_SUCCESS != rc),
                "fail to enqueue vendor event rc=%d", rc);
        }
        else
        {
             AIS_LOG(ENGINE, ERROR, "Invalid imaging input message");
        }
        break;
    }
    default:
        AIS_LOG(ENGINE, ERROR, "Received unknown input msg id %d", uidEvent);
        break;
    }

    return rc;
}

/**
 * ais_config_input_detect_all
 *
 * @brief Detects all available devices
 *
 * @return CameraResult
 */
CameraResult AisInputConfigurer::DetectAll()
{
    CameraResult result = CAMERA_SUCCESS;
    uint32 devIdx;

    for (devIdx = 0;
         devIdx < m_nInputDevices;
         ++devIdx)
    {
     if(devIdx != 0)
        CameraSleep(300);

        //check that device was successfully opened and chip detected
        if (!m_InputDevices[devIdx].hDevice)
            continue;

        result = CameraDeviceControl(m_InputDevices[devIdx].hDevice,
                Camera_Sensor_AEEUID_CTL_DETECT_DEVICE,
                NULL, 0, NULL, 0, NULL);
        if (CAMERA_SUCCESS != result)
        {
            AIS_LOG(ENGINE, ERROR, "Could not detect sensor with ID: 0x%x",
                    m_InputDevices[devIdx].sDeviceInfo.deviceID);
            continue;
        }

        m_InputDevices[devIdx].state = AIS_INPUT_STATE_DETECTED;

        result = CameraDeviceControl(m_InputDevices[devIdx].hDevice,
                Camera_Sensor_AEEUID_CTL_DETECT_DEVICE_CHANNELS,
                NULL, 0, &m_InputDevices[devIdx].src_id_enable_mask,
                sizeof(m_InputDevices[devIdx].src_id_enable_mask), NULL);
        if (CAMERA_SUCCESS != result)
        {
            AIS_LOG(ENGINE, HIGH, "Could not detect channels for sensor with ID: 0x%x",
                    m_InputDevices[devIdx].sDeviceInfo.deviceID);
            continue;
        }
        AIS_LOG(ENGINE, MED, "src id enable mask = %x", m_InputDevices[devIdx].src_id_enable_mask);

        result = CameraDeviceControl(m_InputDevices[devIdx].hDevice,
                Camera_Sensor_AEEUID_CTL_INFO_CHANNELS,
                NULL,
                0,
                &m_InputDevices[devIdx].channelsInfo,
                sizeof(m_InputDevices[devIdx].channelsInfo),
                NULL);
        if (CAMERA_SUCCESS == result)
        {
            result = CameraDeviceControl(m_InputDevices[devIdx].hDevice,
                    Camera_Sensor_AEEUID_CTL_INFO_SUBCHANNELS,
                    NULL,
                    0,
                    &m_InputDevices[devIdx].subchannelsInfo,
                    sizeof(m_InputDevices[devIdx].subchannelsInfo),
                    NULL);
        }

        if (CAMERA_SUCCESS == result)
        {
            result = CameraDeviceControl(m_InputDevices[devIdx].hDevice,
                    Camera_Sensor_AEEUID_CTL_STATE_POWER_ON,
                    NULL, 0, NULL, 0, NULL);
            AIS_LOG_ON_ERR(ENGINE, (CAMERA_SUCCESS != result), "Failed to power on input device %d rc=%d", devIdx, result);
            if (CAMERA_SUCCESS == result)
            {
                m_InputDevices[devIdx].state = AIS_INPUT_STATE_ON;
            }
        }

        if (CAMERA_SUCCESS == result)
        {
            uint32 i, subchannel;
            Camera_Sensor_SubchannelsInfoType* pSubchannelsInfo = &m_InputDevices[devIdx].subchannelsInfo;

            m_InputDevices[devIdx].isAvailable = TRUE;

            for (i = 0; i < m_nInputMapping; i++)
            {
                InputMappingType* pInputMap = &m_InputMappingTable[i];

                uint32 srcIdx = 0;

                //Check and mark stream as detected
                for (srcIdx = 0; srcIdx < pInputMap->numStreams; srcIdx++)
                {
                    if (m_InputDevices[devIdx].devId != pInputMap->sInfo.inputSrc[srcIdx].devId)
                    {
                        continue;
                    }

                    for (subchannel = 0; subchannel < pSubchannelsInfo->num_subchannels; subchannel++)
                    {
                        if (pSubchannelsInfo->subchannels[subchannel].src_id ==
                                pInputMap->sInfo.inputSrc[srcIdx].srcId)
                        {
                            pInputMap->streamsAvailable++;
                            AIS_LOG(ENGINE, HIGH, "match dev 0x%x src %d  (%d out of %d)",
                                    pInputMap->sInfo.inputSrc[srcIdx].devId, pInputMap->sInfo.inputSrc[srcIdx].srcId,
                                    pInputMap->streamsAvailable, pInputMap->numStreams);
                            break;
                        }
                    }

                    if (subchannel == pSubchannelsInfo->num_subchannels)
                    {
                        AIS_LOG(ENGINE, ERROR, "Cannot match dev 0x%x src %d to sensor subchannels",
                                pInputMap->sInfo.inputSrc[srcIdx].devId, pInputMap->sInfo.inputSrc[srcIdx].srcId);
                    }

                    //If all streams detected, mark input as avaialble
                    if (pInputMap->streamsAvailable == pInputMap->numStreams)
                    {
                        AIS_LOG(ENGINE, HIGH, "Input %d available", pInputMap->sInfo.aisInputId);
                        pInputMap->isAvailable = TRUE;
                        break;
                    }
                }
            }
        }
    }

    return CAMERA_SUCCESS;
}

/**
 * IsInputAvailable
 *
 * @brief Check if qcarcam input id is available to use
 *
 * @param input_id
 *
 * @return CameraResult
 */
CameraResult AisInputConfigurer::IsInputAvailable(uint32 input_id)
{
    CameraResult rc = CAMERA_ERESOURCENOTFOUND;
    uint32 idx;

    for (idx = 0; idx < m_nInputMapping; idx++)
    {
        if (input_id == m_InputMappingTable[idx].sInfo.aisInputId)
        {
            rc = (m_InputMappingTable[idx].isAvailable) ? CAMERA_SUCCESS : CAMERA_EFAILED;
            break;
        }
    }

    return rc;
}

uint32 AisInputConfigurer::GetInputNumStreams(qcarcam_input_desc_t inputId)
{
    uint32 numStreams = 0;
    uint32 idx;

    for (idx = 0; idx < m_nInputMapping; idx++)
    {
        if (inputId == m_InputMappingTable[idx].sInfo.aisInputId)
        {
            numStreams = m_InputMappingTable[idx].numStreams;
        }
    }

    return numStreams;
}

/**
 * GetInterface
 *
 * @brief Returns input interface parameters of particular qcarcam input id and stream index
 *
 * @param interf - interf->inputId and interf->streamIdx specifies which input id to look up
 *
 * @return CameraResult
 */
CameraResult AisInputConfigurer::GetInterface(AisInputInterfaceType* interf)
{
    CameraResult rc = CAMERA_ERESOURCENOTFOUND;
    uint32 idx, devId, subchannel;

    uint32 streamIdx = interf->streamIdx;
    uint32 inputId = interf->inputId;

    for (idx = 0; idx < m_nInputMapping; idx++)
    {
        if (inputId == m_InputMappingTable[idx].sInfo.aisInputId)
        {
            devId = m_InputMappingTable[idx].devIdx[streamIdx];

            /*get cid*/
            for (subchannel = 0; subchannel < m_InputDevices[devId].subchannelsInfo.num_subchannels; subchannel++)
            {
                if (m_InputDevices[devId].subchannelsInfo.subchannels[subchannel].src_id ==
                        m_InputMappingTable[idx].sInfo.inputSrc[streamIdx].srcId)
                {
                    interf->stream.devId = devId;
                    interf->stream.srcId = m_InputMappingTable[idx].sInfo.inputSrc[streamIdx].srcId;
                    interf->stream.csiphy = m_InputDevices[devId].csiphy;
                    interf->stream.csid = m_InputDevices[devId].csid;
                    interf->stream.cid = m_InputDevices[devId].subchannelsInfo.subchannels[subchannel].modes[0].channel_info.cid;
                    interf->stream.interlaced = m_InputDevices[devId].subchannelsInfo.subchannels[subchannel].modes[0].interlaced;
                    rc = CAMERA_SUCCESS;
                    break;
                }
            }

            break;
        }
    }

    return rc;
}

/**
 * QueryInputs
 *
 * @brief Query available inputs
 *
 * @param p_inputs
 * @param size - size of p_inputs array
 * @param filled_size - If p_inputs is set, number of elements in array that were filled
 *                      If p_inputs is NULL, number of available inputs to query
 *
 * @return CameraResult
 */
CameraResult AisInputConfigurer::QueryInputs(qcarcam_input_t* p_inputs, unsigned int size,
        unsigned int* ret_size)
{
    CameraResult rc = CAMERA_SUCCESS;
    uint32 idx, dst_idx, device, j, k;
    /*cache locally as we may be in deferred detect*/
    uint32 nInputMapping = m_nInputMapping;

    if (!p_inputs)
    {
        dst_idx = 0;
        for (idx = 0; idx < nInputMapping; idx++)
        {
            if (m_InputMappingTable[idx].isAvailable)
            {
                dst_idx++;
            }
        }
        AIS_LOG(ENGINE, MED, "counted_size=%d", dst_idx);
        *ret_size = dst_idx;
        return CAMERA_SUCCESS;
    }

    for (idx = 0, dst_idx = 0; idx < nInputMapping && dst_idx < size; idx++)
    {
        /*do not advertise if it is not available*/
        if (!m_InputMappingTable[idx].isAvailable)
            continue;

        p_inputs[dst_idx].desc = (qcarcam_input_desc_t)m_InputMappingTable[idx].sInfo.aisInputId;
        AIS_LOG(ENGINE, MED, "%d - input_desc=%d", dst_idx, p_inputs[dst_idx].desc);

        device = m_InputMappingTable[idx].devIdx[0];

        /*get cid*/
        for (j = 0; j < m_InputDevices[device].subchannelsInfo.num_subchannels; j++)
        {
            if (m_InputDevices[device].subchannelsInfo.subchannels[j].src_id ==
                    m_InputMappingTable[idx].sInfo.inputSrc[0].srcId)
            {
                for (k=0; k<m_InputDevices[device].subchannelsInfo.subchannels[j].num_modes; k++)
                {
                    p_inputs[dst_idx].res[k].width = m_InputDevices[device].subchannelsInfo.subchannels[j].modes[k].res.width;
                    p_inputs[dst_idx].res[k].height = m_InputDevices[device].subchannelsInfo.subchannels[j].modes[k].res.height;
                    p_inputs[dst_idx].res[k].fps = m_InputDevices[device].subchannelsInfo.subchannels[j].modes[k].res.fps;

                    p_inputs[dst_idx].color_fmt[k] = m_InputDevices[device].subchannelsInfo.subchannels[j].modes[k].fmt;
                    AIS_LOG(ENGINE, MED, "\t\t mode[%d]: %dx%d fmt:0x%08x fps:%f", k,
                            p_inputs[dst_idx].res[k].width, p_inputs[dst_idx].res[k].height,
                            p_inputs[dst_idx].color_fmt[k], p_inputs[dst_idx].res[k].fps);
                }
                p_inputs[dst_idx].num_color_fmt = k;
                p_inputs[dst_idx].num_res = k;
                p_inputs[dst_idx].flags = QCARCAM_VERSION;
                dst_idx++;
                AIS_LOG(ENGINE, MED, "\t\t num_modes=%d", k);
                break;
            }
        }
    }

    AIS_LOG(ENGINE, MED, "filled_size=%d", dst_idx);
    *ret_size = dst_idx;

    return rc;
}

/**
 * ValidateInputId
 *
 * @brief Validate input id based on connected sensors
 *
 * @param pUsrCtxt
 *
 * @return CameraResult
 */
CameraResult AisInputConfigurer::ValidateInputId(AisUsrCtxt* pUsrCtxt)
{
    CameraResult result = CAMERA_EBADPARM;
    uint32 streamIdx;
    uint32 numFound = 0;

    /* Check all streams are available and keep count
     * At end, if number of streams available matches number of streams, return success
     */
    for (streamIdx = 0; streamIdx < pUsrCtxt->m_numStreams; streamIdx++)
    {
        AisUsrCtxtStreamType* pStream = &pUsrCtxt->m_streams[streamIdx];

        if (m_InputDevices[pStream->inputCfg.devId].src_id_enable_mask & (1 << pStream->inputCfg.srcId))
        {
            numFound++;
        }
    }

    if (numFound == pUsrCtxt->m_numStreams)
    {
        result = CAMERA_SUCCESS;
    }

    return result;
}

