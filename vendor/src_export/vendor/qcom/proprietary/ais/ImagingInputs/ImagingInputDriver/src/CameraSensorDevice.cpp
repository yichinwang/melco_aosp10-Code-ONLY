/**
 * @file CameraSensorDevice.cpp
 *
 * This file contains the implementation of the CameraDevice API for the
 * Common Camera Sensor Driver.
 *
 * Copyright (c) 2014-2020 Qualcomm Technologies, Inc.
 * All Rights Reserved.
 * Confidential and Proprietary - Qualcomm Technologies, Inc.
 */

/* ========================================================================== */
/*                        INCLUDE FILES                                       */
/* ========================================================================== */
#include "CameraResult.h"
#include "CameraOSServices.h"

#include "AEEstd.h"
#include <string.h>

#include "CameraCommonTypes.h"
#include "CameraDeviceManager.h"
#include "CameraSensorDeviceInterface.h"
#include "SensorDriver.h"
#include <CameraInfoTypeWrapper.h>

/* ========================================================================== */
/*                        DATA DECLARATIONS                                   */
/* ========================================================================== */

/* -------------------------------------------------------------------------- */
/* Constant / Define Declarations                                             */
/* -------------------------------------------------------------------------- */

/* -------------------------------------------------------------------------- */
/* Type Declarations                                                          */
/* -------------------------------------------------------------------------- */

/* -------------------------------------------------------------------------- */
/* Global Object Definitions                                                  */
/* -------------------------------------------------------------------------- */

/* -------------------------------------------------------------------------- */
/* Local Object Definitions                                                   */
/* -------------------------------------------------------------------------- */

/* -------------------------------------------------------------------------- */
/* Forward Declarations                                                       */
/* -------------------------------------------------------------------------- */


/* **************************************************************************
 * Camera Device Interface
 * ************************************************************************** */

/* ========================================================================== */
/*                        MACRO DEFINITIONS                                   */
/* ========================================================================== */
#define ANALOG_TYPE(x) (((x) == CT_ARVC)||((x) == CT_AUX)||((x) == CT_T_SVC)||((x) == CT_CHMSL)||((x) == CT_SUB_CHMSL))

/* ========================================================================== */
/*                        FUNCTION DEFINITIONS                                */
/* ========================================================================== */
extern "C" CameraResult CameraSensorDevice_Open(CameraDeviceHandleType** ppNewHandle,
        CameraDeviceIDType deviceId, sensor_lib_interface_t* pSensorLibInterface)
{
    CameraResult result = CAMERA_SUCCESS;
    CameraSensorDevice* pCameraSensorDevice = NULL;

    AIS_LOG(SENSOR_DEV, HIGH, "Opening device 0x%x", deviceId);

    // Sanity check input parameters
    if (ppNewHandle == NULL || pSensorLibInterface == NULL)
    {
        AIS_LOG(SENSOR_DEV, ERROR, "null params");
        return CAMERA_EMEMPTR;
    }

    // Allocate instance memory
    pCameraSensorDevice = new CameraSensorDevice(deviceId, pSensorLibInterface);
    if (pCameraSensorDevice != NULL)
    {
        result = pCameraSensorDevice->Initialize();

        if (CAMERA_SUCCESS == result)
        {
            *ppNewHandle = pCameraSensorDevice;
        }
        else
        {
            delete pCameraSensorDevice;
            *ppNewHandle = NULL;
        }
    }
    else
    {
        result = CAMERA_ENOMEMORY;
    }

    AIS_LOG(SENSOR_DEV, HIGH, "Open device 0x%x return %d", deviceId, result);

    return result;
} // CameraSensorDevice_Open

static unsigned int qcarcam_get_stride(qcarcam_color_fmt_t fmt, unsigned int width)
{
    unsigned int stride = 0;
    switch (fmt)
    {
    case QCARCAM_FMT_RGB_888:
        stride = width * 3;
        break;
    case QCARCAM_FMT_MIPIRAW_8:
        stride = width;
        break;
    case QCARCAM_FMT_MIPIRAW_10:
        if (0 == (width % 4))
            stride = width * 5 / 4;
        break;
    case QCARCAM_FMT_MIPIRAW_12:
        if (0 == (width % 2))
            stride = width * 3 / 2;
        break;
    case QCARCAM_FMT_UYVY_8:
    case QCARCAM_FMT_PLAIN16_10:
    case QCARCAM_FMT_PLAIN16_12:
    case QCARCAM_FMT_PLAIN16_14:
    case QCARCAM_FMT_PLAIN16_16:
        return width * 2;
    case QCARCAM_FMT_UYVY_10:
        if (0 == (width % 4))
            stride = width * 2 * 5 / 4;
        break;
    case QCARCAM_FMT_UYVY_12:
        if (0 == (width % 2))
            stride = width * 2 * 3 / 2;
        break;
    case QCARCAM_FMT_NV12:
    case QCARCAM_FMT_NV21:
        stride = width * 3/2;
        break;
    default:
        break;
    }

    return stride;
}

/* ---------------------------------------------------------------------------
*    FUNCTION        CameraSensorDevice_LoadSensorLibs
*    DESCRIPTION     Open camera sensor libraries
*    DEPENDENCIES    None
*    PARAMETERS      CameraSensorDevice Pointer
*    RETURN VALUE    CameraResult type based on the condition of return
*    SIDE EFFECTS    None
 * ------------------------------------------------------------------------ */
CameraResult CameraSensorDevice::LoadSensorLibs()
{
    CameraResult result = CAMERA_SUCCESS;
    sensor_open_lib_t device_info = {};
    sensor_lib_t *SensorDriverData;
    enum CameraType TypeOfCamera;
    enum CamInput curentInput = CI_MAIN;
    int width = 0;
    int height = 0;
    int reset_camera_type_to_main = 0;
    device_info.boardType = CameraPlatformGetCameraHwBoardType();
    device_info.config = CameraPlatformGetInputDeviceConfig(m_deviceId, &device_info.cameraId);

    m_SensorData.ps_SensorLibData =
            (sensor_lib_t*) m_sensorLibInterface.sensor_open_lib(
                    &m_SensorDriver,
                    &device_info);

    if (NULL == m_SensorData.ps_SensorLibData)
    {
        // Failed to open the Sensor Data File,
        SENSOR_ERROR("Sensor Data Not Found.");
        result = CAMERA_EUNSUPPORTED;
        return result;
    }
    SensorDriverData = m_SensorData.ps_SensorLibData;
    TypeOfCamera = getCameraType();
    if (TypeOfCamera == CT_MULTIPLE)
    {
        /* Possible combinations of input camera types if both analog and digital
         * types are present:
         *     :  main  | optional 1 | optional 2
         * ---------------------------------------
         * type: digital|   analog   |   analog
         * type: digital|  digital   |   analog
         * type: digital|   analog   |  digital
         * type: digital|   analog   |    none
         * type: digital|    none    |   analog
         * type: analog |  digital   |  digital
         * type: analog |   analog   |  digital
         * type: analog |  digital   |   analog
         * type: analog |  digital   |    none
         * type: analog |    none    |  digital
         * type:  none  |    none    |   analog
         * */
        TypeOfCamera = getCameraTypeForInput(CI_MAIN);

        switch(m_deviceId)
        {
        case CAMERADEVICEID_INPUT_0:
            if(ANALOG_TYPE(TypeOfCamera)) {
               /* If main camera is analog - we need to check, are there digital
                * camera on other input to configure it
                * */
                curentInput = CI_OPT_1;
                TypeOfCamera = getCameraTypeForInput(curentInput);
                if (ANALOG_TYPE(TypeOfCamera) || (TypeOfCamera == CT_NOCAM)) {
                    curentInput = CI_OPT_2;
                    TypeOfCamera = getCameraTypeForInput(curentInput);
                    if (ANALOG_TYPE(TypeOfCamera))
                        TypeOfCamera = CT_NOCAM;
                }
            }
            if (ANALOG_TYPE(TypeOfCamera) || TypeOfCamera == CT_NOCAM)
                reset_camera_type_to_main = 1;
            break;
        case CAMERADEVICEID_INPUT_1:
            if ((TypeOfCamera == CT_NOCAM) && (getCameraTypeForInput(CI_OPT_2) == CT_SUB_CHMSL)) {
                /* Exclusion. For case if only one optional camea used.
                 * */
                SENSOR_ERROR("Switch to opt.2 input");
                curentInput = CI_OPT_2;
                break;  
            } else {
               if ((!ANALOG_TYPE(TypeOfCamera)) && (TypeOfCamera != CT_NOCAM)) {
                  /* If main camera is digital - we need to check, are there analog
                   * camera on other input to configure it
                   * */
                   curentInput = CI_OPT_1;
                   TypeOfCamera = getCameraTypeForInput(curentInput);
                   if (!ANALOG_TYPE(TypeOfCamera)) {
                       curentInput = CI_OPT_2;
                       TypeOfCamera = getCameraTypeForInput(curentInput);
                       if (!ANALOG_TYPE(TypeOfCamera))
                           TypeOfCamera = CT_NOCAM;
                   }
               }
               if (!ANALOG_TYPE(TypeOfCamera))
                   reset_camera_type_to_main = 1;
               }
            break;
        default:
            break;
        }
    }

    if (reset_camera_type_to_main) {
        SENSOR_ERROR("Camera type %u not supported for input %u. Switch to main type",
                     TypeOfCamera, m_deviceId);
        if ((TypeOfCamera == CT_NOCAM) &&\
            (ANALOG_TYPE(getCameraTypeForInput(CI_MAIN)) ||\
            (getCameraTypeForInput(CI_MAIN) == CT_NOCAM)) &&\
            (ANALOG_TYPE(getCameraTypeForInput(CI_OPT_1)) ||\
            (getCameraTypeForInput(CI_OPT_1) == CT_NOCAM)) &&\
            (ANALOG_TYPE(getCameraTypeForInput(CI_OPT_2)) ||\
            (getCameraTypeForInput(CI_OPT_2) == CT_NOCAM)) &&\
            (SensorDriverData->sensor_custom_func.sensor_get_camera_interface_type) &&\
            (SensorDriverData->sensor_custom_func.sensor_get_camera_interface_type() == 1))
        {
            sensor_lib_t* pSensorLib = m_SensorData.ps_SensorLibData;
            if (pSensorLib)
            {
                pSensorLib->sensor_close_lib(pSensorLib);
            }
            return result;
        }
        TypeOfCamera = getCameraTypeForInput(CI_MAIN);
    }

    if (TypeOfCamera == CT_NOCAM)
        return result;

    if (SensorDriverData->use_sensor_custom_func &&
            SensorDriverData->sensor_custom_func.sensor_set_number_of_supported_sensors)
    {
        SensorDriverData->\
            sensor_custom_func.sensor_set_number_of_supported_sensors((void *)SensorDriverData, getSubchanelsForInput(curentInput));
    }

    if (getCameraDataType(curentInput) == DT_CSI)
    {
        if (SensorDriverData->use_sensor_custom_func)
        {
                if (SensorDriverData->sensor_custom_func.sensor_set_input_mode)
                    SensorDriverData->\
                        sensor_custom_func.sensor_set_input_mode((void *)SensorDriverData, MODE_CSI);

                if (SensorDriverData->sensor_custom_func.sensor_set_bcc_speed)
                    SensorDriverData->\
                        sensor_custom_func.sensor_set_bcc_speed((void *)SensorDriverData, BCC_I2C_FERQ_10MBPS);
        }
    }

    if (getCameraBitOrder(curentInput) == DO_LSB)
    {
        if ((SensorDriverData->use_sensor_custom_func) &&
                SensorDriverData->sensor_custom_func.sensor_set_data_order)
            SensorDriverData->\
                sensor_custom_func.sensor_set_data_order((void *)SensorDriverData, CAMERA_DATA_LSB_ORDER);
    }

    if (getCameraDataType(curentInput) == DT_DVPA)
    {
        if ((SensorDriverData->use_sensor_custom_func) &&
                SensorDriverData->sensor_custom_func.sensor_allow_to_use_errata)
            SensorDriverData->\
                sensor_custom_func.sensor_allow_to_use_errata((void *)SensorDriverData, 1);
    }

    width = getCameraImageWidth(curentInput);
    height = getCameraImageHeight(curentInput);
    if ((m_deviceId == CAMERADEVICEID_INPUT_0) && (width > 0 && height > 0))
    {
        for (unsigned int i = 0; i < SensorDriverData->num_channels; i++)
        {
            SensorDriverData->channels[i].output_mode.res.width = width;
            SensorDriverData->channels[i].output_mode.res.height = height;
            for (unsigned int j = 0; j < SensorDriverData->channels[i].num_subchannels; j++)
                SensorDriverData->channels[i].subchan_layout[j].stride = qcarcam_get_stride(SensorDriverData->channels[i].output_mode.fmt, width);
        }
        for (unsigned int i = 0; i < SensorDriverData->num_subchannels; i++)
        {
            for (unsigned int j = 0; j < SensorDriverData->subchannels[i].num_modes; j++)
            {
                SensorDriverData->subchannels[i].modes[j].res.width = width;
                SensorDriverData->subchannels[i].modes[j].res.height = height;
                SensorDriverData->subchannels[i].modes[j].crop_info.width = width;
                SensorDriverData->subchannels[i].modes[j].crop_info.height = height;
                SensorDriverData->subchannels[i].modes[j].crop_info.x_offset  = 0;
                SensorDriverData->subchannels[i].modes[j].crop_info.y_offset  = 0;
            }
        }
    }
    return result;
}

/* ---------------------------------------------------------------------------
*    FUNCTION        CameraSensorDevice_UnloadSensorLibs
*    DESCRIPTION     Closes any open camera sensor libraries
*    DEPENDENCIES    None
*    PARAMETERS      CameraSensorDevice Pointer
*    RETURN VALUE    CameraResult type based on the condition of return
*    SIDE EFFECTS    None
 * ------------------------------------------------------------------------ */
CameraResult CameraSensorDevice::UnloadSensorLibs()
{
    CameraResult result = CAMERA_SUCCESS;
    sensor_lib_t* pSensorLib = m_SensorData.ps_SensorLibData;
    if (pSensorLib)
    {
        pSensorLib->sensor_close_lib(pSensorLib);
    }

    m_SensorData.ps_SensorLibData = NULL;

    return result;
}

CameraResult CameraSensorDevice::Initialize()
{
    CameraResult result = CAMERA_SUCCESS;

    m_pfnClientCallback = NULL;
    m_pClientData = NULL;

    result = LoadSensorLibs();
    if (CAMERA_SUCCESS == result)
    {
        result = DriverInitialize();

        if (CAMERA_SUCCESS != result)
        {
            (void)UnloadSensorLibs();
        }
    }

    return result;
}

void CameraSensorDevice::Uninitialize()
{
    (void)DriverUninitialize();

    (void)UnloadSensorLibs();
}

CameraResult CameraSensorDevice::ControlStub(
    uint32 uidControl,
    const void* pIn, int nInLen,
    void* pOut, int nOutLen, int* pnOutLenReq)
{
    CameraResult result = CAMERA_SUCCESS;
    static int isUnusedCameraPoweredOff = 0;

    if (m_info.sensorState == POWER_OFF && isUnusedCameraPoweredOff) {
        return result;
    }

    switch (uidControl)
    {
    case Camera_Sensor_AEEUID_CTL_DETECT_DEVICE:
        result = Detect();
        break;

    case Camera_Sensor_AEEUID_CTL_DETECT_DEVICE_CHANNELS:
        CCameraSensorDriver_DetectChannels(pIn, nInLen, pOut, nOutLen, pnOutLenReq);
        result = PowerOff();
        isUnusedCameraPoweredOff = 1;
        break;

    default:
        result = PowerOff();
        isUnusedCameraPoweredOff = 1;
        SENSOR_ERROR("Forbidden operation with not supported sensor %d", result);
        break;
    }

    return result;
}

CameraResult CameraSensorDevice::Control(
    uint32 uidControl,
    const void* pIn, int nInLen,
    void* pOut, int nOutLen, int* pnOutLenReq)
{
    CameraResult result = CAMERA_SUCCESS;

    // Sanity check input parameters
    if (((NULL == pIn) && nInLen) ||
        ((NULL == pOut) && nOutLen))
    {
        return CAMERA_EMEMPTR;
    }

    if (m_SensorData.ps_SensorLibData->disable_lib) {
        return ControlStub(uidControl, pIn, nInLen, pOut, nOutLen, pnOutLenReq);
    }

    switch (uidControl)
    {
    case Camera_Sensor_AEEUID_CTL_STATE_POWER_ON:
        result = PowerOn();
        break;

    case Camera_Sensor_AEEUID_CTL_STATE_POWER_OFF:
        m_SensorData.ps_SensorLibData->serdes_init_status = 0;
        result = PowerOff();
        break;

    case Camera_Sensor_AEEUID_CTL_STATE_RESET:
        result = Reset();
        break;

    case Camera_Sensor_AEEUID_CTL_STATE_POWER_SUSPEND:
    {
        CameraPowerEventType* nEvent = NULL;
        if (pIn && nInLen == sizeof(int))
        {
            AIS_LOG(SENSOR_DEV, HIGH, "Enter power suspend");
            nEvent = (CameraPowerEventType*)pIn;
            result = PowerSuspend(*nEvent);
        }
        else
        {
            result = CAMERA_EBADPARM;
        }
        break;
    }

    case Camera_Sensor_AEEUID_CTL_STATE_POWER_RESUME:
    {
        CameraPowerEventType* nEvent = NULL;
        if (pIn && nInLen == sizeof(int))
        {
            AIS_LOG(SENSOR_DEV, HIGH, "Enter power resume");
            nEvent = (CameraPowerEventType*)pIn;
            result = PowerResume(*nEvent);
        }
        else
        {
            result = CAMERA_EBADPARM;
        }
        break;
    }

    case Camera_Sensor_AEEUID_CTL_DETECT_DEVICE:
        result = Detect();
        break;

    case Camera_Sensor_AEEUID_CTL_DETECT_DEVICE_CHANNELS:
        result = CCameraSensorDriver_DetectChannels(pIn, nInLen, pOut, nOutLen, pnOutLenReq);
        break;

    case Camera_Sensor_AEEUID_CTL_STATE_FRAME_OUTPUT_START:
        result = CCameraSensorDriver_OutputStart(pIn, nInLen, pOut, nOutLen, pnOutLenReq);
        break;

    case Camera_Sensor_AEEUID_CTL_STATE_FRAME_OUTPUT_STOP:
        result = CCameraSensorDriver_OutputStop(pIn, nInLen, pOut, nOutLen, pnOutLenReq);
        break;

    case Camera_Sensor_AEEUID_CTL_INFO_CHANNELS:
        result = CCameraSensorDriver_Info_Channels(pIn, nInLen, pOut, nOutLen, pnOutLenReq);
        break;

    case Camera_Sensor_AEEUID_CTL_INFO_SUBCHANNELS:
        result = CCameraSensorDriver_Info_Subchannels(pIn, nInLen, pOut, nOutLen, pnOutLenReq);
        break;

    case Camera_Sensor_AEEUID_CTL_CSI_INFO_PARAMS:
        result = CCameraSensorDriver_Info_Csi_Params(pIn, nInLen, pOut, nOutLen, pnOutLenReq);
        break;

    case Camera_Sensor_AEEUID_CTL_INFO_CHROMATIX:
        result = CCameraSensorDriver_GetInfoChromatix(pIn, nInLen, pOut, nOutLen, pnOutLenReq);
        break;

    case Camera_Sensor_AEEUID_CTL_CONFIG_MODE:
        result = CCameraSensorDriver_ConfigMode(pIn, nInLen, pOut, nOutLen, pnOutLenReq);
        break;

    case Camera_Sensor_AEEUID_CTL_CONFIG_RESOLUTION:
        result = CCameraSensorDriver_ConfigResolution(pIn, nInLen, pOut, nOutLen, pnOutLenReq);
        break;

    case Camera_Sensor_AEEUID_CTL_QUERY_FIELD:
        result = CCameraSensorDriver_QueryField(pIn, nInLen, pOut, nOutLen, pnOutLenReq);
        break;

    case Camera_Sensor_AEEUID_CTL_CONFIG_SENSOR_PARAMS:
        result = CCameraSensorDriver_ConfigParam(pIn, nInLen, pOut, nOutLen, pnOutLenReq);
        break;
    case Camera_Sensor_AEEUID_CTL_GET_VENDOR_PARAM:
        result = CCameraSensorDriver_GetVendorParam(pIn, nInLen, pOut, nOutLen, pnOutLenReq);
        break;
    case Camera_Sensor_AEEUID_CTL_CONFIG_SENSOR_I2C_GATEWAY:
        result = CCameraSensorDriver_I2CGateway(pIn, nInLen, pOut, nOutLen, pnOutLenReq);
        break;
    case Camera_Sensor_AEEUID_CTL_INPUT_STATUS:
        result = CCameraSensorDriver_InputStatus(pIn, nInLen, pOut, nOutLen, pnOutLenReq);
        break;
    default:
        return CAMERA_EUNSUPPORTED;
    }

    return result;
}

CameraResult CameraSensorDevice::Close()
{
    CameraResult result = CAMERA_SUCCESS;

    Uninitialize();

    delete this;

    return result;
}

CameraResult CameraSensorDevice::RegisterCallback(
    CameraDeviceCallbackType pfnCallback,
    void* pClientData)
{
    CameraResult result = CAMERA_SUCCESS;

    if (NULL == pfnCallback)
    {
        result = CAMERA_EMEMPTR;
    }
    else
    {
        m_pfnClientCallback = pfnCallback;
        m_pClientData = pClientData;
    }

    return result;
}

/* ---------------------------------------------------------------------------
*    FUNCTION        CCameraSensorDriver_Initialize
*    DESCRIPTION     Initializes camera sensor driver and hardware
*    DEPENDENCIES    None
*    PARAMETERS      CameraSensorDevice Pointer
*    RETURN VALUE    CameraResult type based on the condition of return
*    SIDE EFFECTS    None
* ------------------------------------------------------------------------ */
CameraResult CameraSensorDevice::DriverInitialize()
{
    CameraResult result = CAMERA_EUNSUPPORTED;

    SENSOR_FUNCTIONENTRY("");

    m_info.sensorState = POWER_ON;

    result = m_SensorDriver.Initialize(this,
            m_SensorData.ps_SensorLibData);

    if (0 == m_SensorData.ps_SensorLibData->serdes_init_status)
    {
        /* make sure sensor is truly OFF */
        m_info.sensorState = POWER_OFF;
    }

    SENSOR_FUNCTIONEXIT("result %d", result);

    return result;
} /* CCameraSensorDriver_Initialize */

/* ---------------------------------------------------------------------------
*    FUNCTION        CCameraSensorDriver_Uninitialize
*    DESCRIPTION     Uninitializes camera sensor driver and hardware
*    DEPENDENCIES    None
*    PARAMETERS      CameraSensorDevice Pointer
*    RETURN VALUE    CameraResult type based on the condition of return
*    SIDE EFFECTS    None
* ------------------------------------------------------------------------ */
CameraResult CameraSensorDevice::DriverUninitialize()
{
    CameraResult result = CAMERA_EUNSUPPORTED;

    SENSOR_FUNCTIONENTRY("");

    /* Power off the sensor */
    (void)PowerOff();

    result = m_SensorDriver.Uninitialize();

    SENSOR_FUNCTIONEXIT("result %d", result);

    return result;
} /* CCameraSensorDriver_Uninitialize */

/* ===========================================================================
PUBLIC SENSOR CONTROL FUNCTION DEFINITIONS
=========================================================================== */

/* ---------------------------------------------------------------------------
*    FUNCTION        PowerOn
*    DESCRIPTION     Configure PMIC/GPIO to apply power to sensor
*                    Enable clock to sensor
*    DEPENDENCIES    None
*    PARAMETERS      None
*    RETURN VALUE    CameraResult type based on the condition of return
*    SIDE EFFECTS    None
* ------------------------------------------------------------------------ */
CameraResult CameraSensorDevice::PowerOn()
{
    CameraResult result = CAMERA_EUNSUPPORTED;

    SENSOR_FUNCTIONENTRY("");

    /* Power on the sensor */
    result = PowerOn_Internal();
    if (CAMERA_SUCCESS != result)
    {
        // PowerOnInternal Failed, Failed to detect the sensor successfully.
        // Return this Camera Sensor unsupported
        SENSOR_ERROR("PowerOnInternal Failed, result %d", result);
        return CAMERA_EUNSUPPORTED;
    }

    if (m_SensorDriver.InitializeRegisters())
    {
        SENSOR_ERROR("InitializeRegisters Failed");
        return CAMERA_EUNSUPPORTED;
    }

    m_info.sensorState = STANDBY;

    SENSOR_FUNCTIONEXIT("result %d", result);

    return result;
} /* PowerOn */

/* ---------------------------------------------------------------------------
*    FUNCTION        PowerOff
*    DESCRIPTION     Disable clock to sensor
*                    Configure PMIC/GPIO to stop power to sensor
*    DEPENDENCIES    None
*    PARAMETERS      None
*    RETURN VALUE    CameraResult type based on the condition of return
*    SIDE EFFECTS    None
* ------------------------------------------------------------------------ */
CameraResult CameraSensorDevice::PowerOff()
{
    CameraResult result = CAMERA_EUNSUPPORTED;

    SENSOR_FUNCTIONENTRY("");

    /* Power off the sensor */
    result = PowerOff_Internal();

    SENSOR_FUNCTIONEXIT("result %d", result);

    return result;
} /* PowerOff */

/* ---------------------------------------------------------------------------
*    FUNCTION        PowerSuspend
*    DESCRIPTION     Configure PMIC/GPIO to apply power to sensor
*                    Enable clock to sensor
*    DEPENDENCIES    None
*    PARAMETERS      None
*    RETURN VALUE    CameraResult type based on the condition of return
*    SIDE EFFECTS    None
* ------------------------------------------------------------------------ */
CameraResult CameraSensorDevice::PowerSuspend(CameraPowerEventType powerEventId)
{
    CameraResult result = CAMERA_SUCCESS;

    SENSOR_FUNCTIONENTRY("");

    result = m_SensorDriver.PowerSuspend(powerEventId);
    if (CAMERA_SUCCESS != result)
    {
        SENSOR_ERROR("PowerSuspend Failed");
    }

    SENSOR_FUNCTIONEXIT("result %d", result);

    return result;
} /* PowerSuspend */

/* ---------------------------------------------------------------------------
*    FUNCTION        PowerResume
*    DESCRIPTION     Configure PMIC/GPIO to apply power to sensor
*                    Enable clock to sensor
*    DEPENDENCIES    None
*    PARAMETERS      None
*    RETURN VALUE    CameraResult type based on the condition of return
*    SIDE EFFECTS    None
* ------------------------------------------------------------------------ */
CameraResult CameraSensorDevice::PowerResume(CameraPowerEventType powerEventId)
{
    CameraResult result = CAMERA_SUCCESS;

    SENSOR_FUNCTIONENTRY("");

    result = m_SensorDriver.PowerResume(powerEventId);
    if (CAMERA_SUCCESS != result)
    {
        SENSOR_ERROR("PowerResume Failed");
    }

    SENSOR_FUNCTIONEXIT("result %d", result);

    return result;
} /* PowerResume */

/* ---------------------------------------------------------------------------
*    FUNCTION        CCameraSensorDriver_Detect
*    DESCRIPTION     Determine if the the sensor controlled
*                    by this sensor driver is attached.
*    DEPENDENCIES    None
*    PARAMETERS      None
*    RETURN VALUE    CameraResult type based on the condition of return
*    SIDE EFFECTS    None
* ------------------------------------------------------------------------ */
CameraResult CameraSensorDevice::Detect()
{
    CameraResult result = CAMERA_EUNSUPPORTED;

    SENSOR_FUNCTIONENTRY("");

    if (POWER_OFF != m_info.sensorState && m_SensorData.ps_SensorLibData->serdes_init_status == 0)
    {
        AIS_LOG(SENSOR_DEV, ERROR, "Sensor not powered off");
        return CAMERA_EBADSTATE;
    }

    result = PowerOn_Internal();
    if (CAMERA_SUCCESS == result)
    {
        /* Device detecting */
        if (CAMERA_SUCCESS == m_SensorDriver.DetectDevice())
        {
            AIS_LOG(SENSOR_DEV, LOW, "Sensor Detection Success");
            result = CAMERA_SUCCESS;
        }
        else
        {
            SENSOR_ERROR("Sensor Detection Failed, Return Unsupported");
            result = PowerOff_Internal();
            if (result != CAMERA_SUCCESS)
            {
                SENSOR_ERROR("PowerOff_Internal failed");
            }
            result = CAMERA_EUNSUPPORTED;
        }
    }

    SENSOR_FUNCTIONEXIT("result %d", result);

    return result;
} /* CCameraSensorDriver_Detect */

/* ---------------------------------------------------------------------------
*    FUNCTION        CCameraSensorDriver_Detect_Channels
*    DESCRIPTION     Determine if the sensor attached is the sensor controlled
*                    by this sensor driver.
*    DEPENDENCIES    None
*    PARAMETERS      None
*    RETURN VALUE    CameraResult type based on the condition of return
*    SIDE EFFECTS    None
* ------------------------------------------------------------------------ */
CameraResult CameraSensorDevice::CCameraSensorDriver_DetectChannels (
        const void* pIn, int nInLen,
        void* pOut, int nOutLen, int* pnOutLenReq)
{
    CameraResult result = CAMERA_EUNSUPPORTED;

    (void)pIn;
    (void)nInLen;
    (void)pnOutLenReq;

    SENSOR_FUNCTIONENTRY("");

    if (POWER_OFF == m_info.sensorState)
    {
        AIS_LOG(SENSOR_DEV, ERROR, "Sensor not powered on");
        return CAMERA_EBADSTATE;
    }

    /* Device detecting */
    if (CAMERA_SUCCESS == m_SensorDriver.DetectDeviceChannels())
    {
        AIS_LOG(SENSOR_DEV, LOW, "Sensor Channels Detection Success");
        // Copy connected sensors information to out variable
        if (pOut &&  (sizeof(m_SensorDriver.m_pSensorLib->src_id_enable_mask) == nOutLen))
        {
            memcpy(pOut, &m_SensorDriver.m_pSensorLib->src_id_enable_mask, nOutLen);
        }

        (void)InitializeData();

        result = CAMERA_SUCCESS;
    }
    else
    {
        SENSOR_ERROR("Sensor Detection Failed, Return Unsupported");
        result = CAMERA_EUNSUPPORTED;
    }

    SENSOR_FUNCTIONEXIT("result %d", result);

    return result;
} /* CCameraSensorDriver_Detect_Channels */

/* ---------------------------------------------------------------------------
*    FUNCTION        CCameraSensorDriver_OutputStart
*    DESCRIPTION     Enable Straming
*    DEPENDENCIES    None
*    PARAMETERS      None
*    RETURN VALUE    CameraResult type based on the condition of return
*    SIDE EFFECTS    None
* ------------------------------------------------------------------------ */
CameraResult CameraSensorDevice::CCameraSensorDriver_OutputStart (
    const void* pIn, int nInLen,
    void* pOut, int nOutLen, int* pnOutLenReq)
{
    CameraResult result = CAMERA_EUNSUPPORTED;
    (void) nInLen;
    (void) pOut;
    (void) nOutLen;
    (void) pnOutLenReq;

    SENSOR_FUNCTIONENTRY("");
    /* Sanity check input parameters */
    if (NULL == pIn)
    {
        AIS_LOG(SENSOR_DEV, ERROR, "Invalid input");
        return CAMERA_EBADPARM;
    }

    if (m_info.sensorState == STANDBY)
    {
        m_SensorDriver.lastStreamingSrcId = *((uint32 *)pIn);
        result = m_SensorDriver.StartStream();
        if (CAMERA_SUCCESS == result)
        {
            m_info.sensorState = ACTIVE;
        }
        else
        {
            SENSOR_ERROR("sensor failed to start streaming");
        }
    }
    else
    {
        SENSOR_ERROR("sensor already streaming");
        result = CAMERA_EALREADY;
    }

    SENSOR_FUNCTIONEXIT("result %d", result);

    return result;
} /* CCameraSensorDriver_OutputStart */

/* ---------------------------------------------------------------------------
*    FUNCTION        CCameraSensorDriver_OutputStop
*    DESCRIPTION     Stop Steaming
*    DEPENDENCIES    None
*    PARAMETERS      None
*    RETURN VALUE    CameraResult type based on the condition of return
*    SIDE EFFECTS    None
* ------------------------------------------------------------------------ */
CameraResult CameraSensorDevice::CCameraSensorDriver_OutputStop (
    const void* pIn, int nInLen,
    void* pOut, int nOutLen, int* pnOutLenReq)
{
    CameraResult result = CAMERA_EUNSUPPORTED;

    SENSOR_FUNCTIONENTRY("");

    if (m_info.sensorState == ACTIVE)
    {
        (void)m_SensorDriver.StopStream();

        m_info.sensorState = STANDBY;

        result = CAMERA_SUCCESS;
    }
    else
    {
        SENSOR_ERROR("sensor already not streaming");
        result = CAMERA_EALREADY;
    }

    SENSOR_FUNCTIONEXIT("result %d", result);

    return result;
} /* CCameraSensorDriver_OutputStop */

/* ---------------------------------------------------------------------------
*    FUNCTION        Reset
*    DESCRIPTION     Configure sensor to POR defaults
*                    Reset driver
*    DEPENDENCIES    None
*    PARAMETERS      None
*    RETURN VALUE    CameraResult type based on the condition of return
*    SIDE EFFECTS    None
* ------------------------------------------------------------------------ */
CameraResult CameraSensorDevice::Reset()
{
    CameraResult result = CAMERA_EUNSUPPORTED;

    SENSOR_FUNCTIONENTRY("");

    /* Power off the sensor */
    result = PowerOff();
    if (CAMERA_SUCCESS != result) return result;

    /* Power on the sensor */
    result = PowerOn();
    if (CAMERA_SUCCESS != result) return result;

    SENSOR_FUNCTIONEXIT("result %d", result);

    return result;
} /* Reset */

/* ---------------------------------------------------------------------------
*    FUNCTION        CCameraSensorDriver_Info_Channels
*    DESCRIPTION     Get Channels information
*
*    DEPENDENCIES    None
*    PARAMETERS      None
*    RETURN VALUE    CameraResult type based on the condition of return
*    SIDE EFFECTS    None
* ------------------------------------------------------------------------ */
CameraResult CameraSensorDevice::CCameraSensorDriver_Info_Channels(
    const void* pIn, int nInLen,
    void* pOut, int nOutLen, int* pnOutLenReq)
{
    CameraResult result = CAMERA_EUNSUPPORTED;

    SENSOR_FUNCTIONENTRY("");

    (void)pIn;
    (void)nInLen;

    if (pnOutLenReq)
    {
        *pnOutLenReq = sizeof(Camera_Sensor_ChannelsInfoType);
    }

    if (pOut)
    {
        if (nOutLen == sizeof (Camera_Sensor_ChannelsInfoType))
        {
            /* Copy the data */
            Camera_Sensor_ChannelsInfoType* pChannelsInfo = (Camera_Sensor_ChannelsInfoType*)pOut;
            *pChannelsInfo = m_info.channelsInfo;
            result = CAMERA_SUCCESS;
        }
        else
        {
            result = CAMERA_EBADPARM;
        }
    }

    SENSOR_FUNCTIONEXIT("result %d", result);

    return result;
} /* CCameraSensorDriver_Info_Channels */


/* ---------------------------------------------------------------------------
*    FUNCTION        CCameraSensorDriver_Info_Subhannels
*    DESCRIPTION     Get Subchannels information
*
*    DEPENDENCIES    None
*    PARAMETERS      None
*    RETURN VALUE    CameraResult type based on the condition of return
*    SIDE EFFECTS    None
* ------------------------------------------------------------------------ */
CameraResult CameraSensorDevice::CCameraSensorDriver_Info_Subchannels(
    const void* pIn, int nInLen,
    void* pOut, int nOutLen, int* pnOutLenReq)
{
    CameraResult result = CAMERA_SUCCESS;

    SENSOR_FUNCTIONENTRY("");

    (void)pIn;
    (void)nInLen;

    if (pnOutLenReq)
    {
        *pnOutLenReq = sizeof(Camera_Sensor_SubchannelsInfoType);
    }

    if (pOut)
    {
        if (nOutLen == sizeof (Camera_Sensor_SubchannelsInfoType))
        {
            /* Copy the data */
            Camera_Sensor_SubchannelsInfoType* pSubchannelsInfo = (Camera_Sensor_SubchannelsInfoType*)pOut;
            *pSubchannelsInfo = m_info.subchannelsInfo;
            result = CAMERA_SUCCESS;
        }
        else
        {
            result = CAMERA_EBADPARM;
        }
    }

    SENSOR_FUNCTIONEXIT("result %d", result);

    return result;
} /* CCameraSensorDriver_Info_Subhannels */

/* ---------------------------------------------------------------------------
*    FUNCTION        CCameraSensorDriver_Info_Csi_Params
*    DESCRIPTION     Get csi parameter information
*
*    DEPENDENCIES    None
*    PARAMETERS      None
*    RETURN VALUE    CameraResult type based on the condition of return
*    SIDE EFFECTS    None
* ------------------------------------------------------------------------ */
CameraResult CameraSensorDevice::CCameraSensorDriver_Info_Csi_Params (
    const void* pIn, int nInLen,
    void* pOut, int nOutLen, int* pnOutLenReq)
{
    CameraResult result = CAMERA_SUCCESS;

    SENSOR_FUNCTIONENTRY("");

    (void)this;
    (void)pIn;
    (void)nInLen;

    if (pnOutLenReq)
    {
        *pnOutLenReq = sizeof(Camera_Sensor_MipiCsiInfoType);
    }

    if (pOut)
    {
        if (nOutLen == sizeof (Camera_Sensor_MipiCsiInfoType))
        {
            /* Populate the data */
            Camera_Sensor_MipiCsiInfoType* pMipiCsiInfo = (Camera_Sensor_MipiCsiInfoType*)pOut;
            pMipiCsiInfo->num_lanes = m_SensorDriver.m_pSensorLib->csi_params.lane_cnt;
            pMipiCsiInfo->lane_mask = m_SensorDriver.m_pSensorLib->csi_params.lane_mask;
            pMipiCsiInfo->settle_count = m_SensorDriver.m_pSensorLib->csi_params.settle_cnt;
            pMipiCsiInfo->is_csi_3phase = m_SensorDriver.m_pSensorLib->csi_params.is_csi_3phase;
            result = CAMERA_SUCCESS;
        }
        else
        {
            result = CAMERA_EBADPARM;
        }
    }

    SENSOR_FUNCTIONEXIT("result %d", result);

    return result;
} /* CCameraSensorDriver_Info_Csi_Params */

/* ---------------------------------------------------------------------------
*    FUNCTION        CCameraSensorDriver_GetInfoChromatix
*    DESCRIPTION     Retrieve the chromatix information
*    DEPENDENCIES    None
*    PARAMETERS      CCameraSensorDriver pointer, output pointer, output length,
*                    required output length pointer
*    RETURN VALUE    CameraResult type based on the condition of return
*    SIDE EFFECTS    None
* ------------------------------------------------------------------------ */
CameraResult CameraSensorDevice::CCameraSensorDriver_GetInfoChromatix(
    const void* pIn, int nInLen,
    void* pOut, int nOutLen, int* pnOutLenReq)
{
    CameraResult result = CAMERA_EUNSUPPORTED;

    SENSOR_FUNCTIONENTRY("");

    SENSOR_FUNCTIONEXIT("result %d", result);

    return result;
} /* CCameraSensorDriver_GetInfoChromatix */

/* ---------------------------------------------------------------------------
*    FUNCTION        CCameraSensorDriver_ConfigMode
*    DESCRIPTION     Configure resolution to Sensor
*
*    DEPENDENCIES    None
*    PARAMETERS      None
*    RETURN VALUE    CameraResult type based on the condition of return
*    SIDE EFFECTS    None
* ------------------------------------------------------------------------ */
CameraResult CameraSensorDevice::CCameraSensorDriver_ConfigMode(
    const void* pIn, int nInLen,
    void* pOut, int nOutLen, int* pnOutLenReq)
{
    CameraResult result = CAMERA_SUCCESS;

    SENSOR_FUNCTIONENTRY("");

    if (pIn && nInLen == sizeof (uint32))
    {
        result = m_SensorDriver.SetSensorMode(*((uint32*)pIn));
    }
    else
    {
        result = CAMERA_EBADPARM;
    }

    SENSOR_FUNCTIONEXIT("result %d", result);

    return result;
} /* CCameraSensorDriver_ConfigMode */

/* ---------------------------------------------------------------------------
*    FUNCTION        CCameraSensorDriver_ConfigResolution
*    DESCRIPTION     Configure resolution to Sensor
*
*    DEPENDENCIES    None
*    PARAMETERS      None
*    RETURN VALUE    CameraResult type based on the condition of return
*    SIDE EFFECTS    None
* ------------------------------------------------------------------------ */
CameraResult CameraSensorDevice::CCameraSensorDriver_ConfigResolution(
    const void* pIn, int nInLen,
    void* pOut, int nOutLen, int* pnOutLenReq)
{
    CameraResult result = CAMERA_SUCCESS;

    SENSOR_FUNCTIONENTRY("");

    if (pIn && nInLen == sizeof (Camera_Size))
    {
        /* Config Resolution */
        Camera_Size* pResConfig = (Camera_Size*)pIn;
        result = m_SensorDriver.ConfigResolution(pResConfig);
        if (CAMERA_SUCCESS != result)
        {
            AIS_LOG(SENSOR_DEV, ERROR, "Failed to set Resolution");
        }
        else
        {
            m_info.subchannelsInfo.subchannels[0].modes[0].res.width = pResConfig->width;
            m_info.subchannelsInfo.subchannels[0].modes[0].res.height = pResConfig->height;
        }
    }
    else
    {
        result = CAMERA_EBADPARM;
    }

    SENSOR_FUNCTIONEXIT("result %d", result);

    return result;
} /* CCameraSensorDriver_ConfigResolution */

/* ---------------------------------------------------------------------------
*    FUNCTION        CCameraSensorDriver_QueryField
*    DESCRIPTION     Get Field type from Sensor
*
*    DEPENDENCIES    None
*    PARAMETERS      None
*    RETURN VALUE    CameraResult type based on the condition of return
*    SIDE EFFECTS    None
* ------------------------------------------------------------------------ */
CameraResult CameraSensorDevice::CCameraSensorDriver_QueryField(
    const void* pIn, int nInLen,
    void* pOut, int nOutLen, int* pnOutLenReq)
{
    CameraResult result = CAMERA_SUCCESS;

    SENSOR_FUNCTIONENTRY("");

    if (pOut && nOutLen != sizeof (Camera_Sensor_FieldType))
    {
        Camera_Sensor_FieldType* pFieldType = (Camera_Sensor_FieldType*)pOut;
        result = m_SensorDriver.QueryField(pFieldType);
        if (CAMERA_SUCCESS != result)
        {
            AIS_LOG(SENSOR_DEV, ERROR, "Failed to get Field type");
        }
        else
        {
            AIS_LOG(SENSOR_DEV, HIGH, "Get Field type: %d %llu", pFieldType->even_field, pFieldType->field_ts);
        }
    }
    else
    {
        result = CAMERA_EBADPARM;
    }

    SENSOR_FUNCTIONEXIT("result %d", result);

    return result;
} /* CCameraSensorDriver_ConfigResolution */

/* ---------------------------------------------------------------------------
*    FUNCTION        CCameraSensorDriver_ConfigExposure
*    DESCRIPTION     Set the manuual exposure time and gain
*
*    DEPENDENCIES    None
*    PARAMETERS      None
*    RETURN VALUE    CameraResult type based on the condition of return
*    SIDE EFFECTS    None
* ------------------------------------------------------------------------ */
CameraResult CameraSensorDevice::CCameraSensorDriver_ConfigParam(
    const void* pIn, int nInLen,
    void* pOut, int nOutLen, int* pnOutLenReq)
{
    CameraResult result = CAMERA_SUCCESS;
    (void)pnOutLenReq;
    (void)pOut;
    (void)nOutLen;

    /* Sanity check input parameters */
    if ((NULL == pIn)  ||
        ((NULL != pIn) && (sizeof(Camera_Sensor_ParamConfigType) != nInLen)))
    {
        AIS_LOG(SENSOR_DEV, ERROR, "Invalid input");
        return CAMERA_EBADPARM;
    }

    SENSOR_FUNCTIONENTRY("");
    if (POWER_OFF == m_info.sensorState)
    {
        AIS_LOG(SENSOR_DEV, ERROR, "Sensor not powered on");
        return CAMERA_EBADSTATE;
    }

    result = m_SensorDriver.ConfigParam((Camera_Sensor_ParamConfigType *)pIn);
    if (result)
    {
        AIS_LOG(SENSOR_DEV, ERROR, "Failed to set Exposure Config result = %d",result);
    }

    SENSOR_FUNCTIONEXIT("result %d", result);

    return result;
} /* CCameraSensorDriver_ConfigParam */

/* ---------------------------------------------------------------------------
*    FUNCTION        CCameraSensorDriver_I2CGateway
*    DESCRIPTION     Read/Write Slave registers via I2C backchannel
*
*    DEPENDENCIES    None
*    PARAMETERS      None
*    RETURN VALUE    CameraResult type based on the condition of return
*    SIDE EFFECTS    None
* ------------------------------------------------------------------------ */
CameraResult CameraSensorDevice::CCameraSensorDriver_I2CGateway (
    const void* pIn, int nInLen,
    void* pOut, int nOutLen, int* pnOutLenReq)
{
    CameraResult result = CAMERA_SUCCESS;
    unsigned short message_id;
    (void)pnOutLenReq;
    (void)pOut;
    (void)nOutLen;

    SENSOR_FUNCTIONENTRY("");
    if (POWER_OFF == m_info.sensorState)
    {
        AIS_LOG(SENSOR_DEV, ERROR, "Sensor not powered on");
        return CAMERA_EBADSTATE;
    }

    /* Sanity check input parameters */
    if ((NULL == pIn) && (NULL == pOut))
    {
        AIS_LOG(SENSOR_DEV, ERROR, "Invalid params");
        return CAMERA_EMEMPTR;
    }
    if (NULL != pIn)
    {
        if (sizeof(Camera_Sensor_ParamConfigType) == nInLen)
        {
            message_id = ((Camera_Sensor_ParamConfigType *)pIn)->param.sensor_lvds_config.message_id;
            switch (message_id) {
            case LVDS_ZOOM_REQ_ID:
            case LVDS_SYSTEM_STATUS_ID:
            case LVDS_VEHICLE_UPD_1_ID:
            case LVDS_VEHICLE_UPD_2_ID:
            case LVDS_PWR_SHUTDOWN_NTF_ID:
            case LVDS_DIAGNOSTIC_REQUEST_ID:
            case LVDS_DIAGNOSTIC_RESPONSE_ID:
                break;
            default:
                AIS_LOG(SENSOR_DEV, ERROR, "invalid message ID");
                return CAMERA_EBADPARM;
            }
            result = m_SensorDriver.I2CGateway(message_id,
                                               ((Camera_Sensor_ParamConfigType *)pIn)->param.sensor_lvds_config.lvds_message);
        } else {
            AIS_LOG(SENSOR_DEV, ERROR, "Invalid input param size");
        }
    }
    if (NULL != pOut) {
        if (sizeof(Camera_Sensor_ParamConfigType) == nOutLen)
        {
            message_id = ((Camera_Sensor_ParamConfigType *)pOut)->param.sensor_lvds_config.message_id;
            switch (message_id) {
            case LVDS_ZOOM_REQ_ID:
            case LVDS_SYSTEM_STATUS_ID:
            case LVDS_VEHICLE_UPD_1_ID:
            case LVDS_VEHICLE_UPD_2_ID:
            case LVDS_PWR_SHUTDOWN_NTF_ID:
            case LVDS_DIAGNOSTIC_REQUEST_ID:
            case LVDS_DIAGNOSTIC_RESPONSE_ID:
                break;
            default:
                AIS_LOG(SENSOR_DEV, ERROR, "invalid message ID");
                return CAMERA_EBADPARM;
            }
            result = m_SensorDriver.I2CGateway(message_id + 1,
                                               ((Camera_Sensor_ParamConfigType *)pOut)->param.sensor_lvds_config.lvds_message);
            if (result)
            {
                AIS_LOG(SENSOR_DEV, ERROR, "Failed to config param result = %d", result);
            }
        } else {
            AIS_LOG(SENSOR_DEV, ERROR, "Invalid output param size");
        }
    }

    SENSOR_FUNCTIONEXIT("result %d", result);

    return result;
} /* CCameraSensorDriver_I2CGateway */

/* ---------------------------------------------------------------------------
*    FUNCTION        CCameraSensorDriver_InputStatus
*    DESCRIPTION     Provides actual input status for camera input
*
*    DEPENDENCIES    None
*    PARAMETERS      pOut Input status value to be returned. CAMERA_SUCCESS or CAMERA_EFAILED
*    RETURN VALUE    CameraResult type based on the condition of return
*    SIDE EFFECTS    None
* ------------------------------------------------------------------------ */
CameraResult CameraSensorDevice::CCameraSensorDriver_InputStatus (
    const void *pIn, int nInLen,
    void* pOut, int nOutLen, int* pnOutLenReq)
{
    CameraResult result = CAMERA_SUCCESS;
    unsigned short message_id;
    byte *bOut = (byte *)pOut;
    byte inputMask = 0xff;
    (void)pnOutLenReq;
    (void)nInLen;
    (void)pIn;

    SENSOR_FUNCTIONENTRY("");
    if (POWER_OFF == m_info.sensorState)
    {
        AIS_LOG(SENSOR_DEV,ERROR, "Sensor not powered on");
        return CAMERA_EBADSTATE;
    }

    /* Sanity check input parameters */
    if (NULL == pOut)
    {
        AIS_LOG(SENSOR_DEV,ERROR, "Invalid params");
        return CAMERA_EMEMPTR;
    }

    if(*bOut != 0xff)
    {
        inputMask = 1 << (*bOut);
    }

    *bOut = !!(m_SensorDriver.GetActualInputStatus() & inputMask) ? CAMERA_SUCCESS : CAMERA_EFAILED;

    SENSOR_FUNCTIONEXIT("result %d", result);

    return result;
} /* CCameraSensorDriver_InputStatus */

/* ---------------------------------------------------------------------------
*    FUNCTION        CCameraSensorDriver_GetVendorParam
*    DESCRIPTION     Get the vendor param
*
*    DEPENDENCIES    None
*    PARAMETERS      None
*    RETURN VALUE    CameraResult type based on the condition of return
*    SIDE EFFECTS    None
* ------------------------------------------------------------------------ */
CameraResult CameraSensorDevice::CCameraSensorDriver_GetVendorParam(
    const void* pIn, int nInLen,
    void* pOut, int nOutLen, int* pnOutLenReq)
{
    CameraResult result = CAMERA_SUCCESS;

    SENSOR_FUNCTIONENTRY("");

    if (pOut && nOutLen == sizeof (Camera_Sensor_ParamConfigType))
    {
        Camera_Sensor_ParamConfigType* pConfig = (Camera_Sensor_ParamConfigType*)pOut;
        result = m_SensorDriver.GetVendorParam(pConfig);
        if (CAMERA_SUCCESS != result)
        {
            AIS_LOG(SENSOR_DEV, ERROR, "Failed to get Vendor Param %u result=%d",
                pConfig->param.pVendorParam->data[0], result);
        }
        else
        {
            AIS_LOG(SENSOR_DEV, HIGH, "Get Vendor Param %u", pConfig->param.pVendorParam->data[0]);
        }
    }
    else
    {
        result = CAMERA_EBADPARM;
    }

    SENSOR_FUNCTIONEXIT("result %d", result);


    return result;
} /* CCameraSensorDriver_GetVendorParam */

/* ===========================================================================
PRIVATE FUNCTION DEFINITIONS
=========================================================================== */

/* ---------------------------------------------------------------------------
*    FUNCTION        PowerOn_Internal
*    DESCRIPTION     Configure PMIC/GPIO to apply power to sensor
*                    Enable clock to sensor
*    DEPENDENCIES    None
*    PARAMETERS      None
*    RETURN VALUE    CameraResult type based on the condition of return
*    SIDE EFFECTS    None
* ------------------------------------------------------------------------ */
CameraResult CameraSensorDevice::PowerOn_Internal()
{
    CameraResult result = CAMERA_SUCCESS;

    SENSOR_FUNCTIONENTRY("");


    if (POWER_OFF != m_info.sensorState)
    {
        AIS_LOG(SENSOR_DEV, HIGH, "Sensor already powered on");
        return CAMERA_SUCCESS; //@todo: should we return CAMERA_EALREADY?
    }

    result = m_SensorDriver.PowerOn();
    if (CAMERA_SUCCESS == result)
    {
        m_info.sensorState = POWER_ON;
    }
    else
    {
        AIS_LOG(SENSOR_DEV, ERROR, "Failed to power on sensor");
    }

    SENSOR_FUNCTIONEXIT("result %d", result);

    return result;
} /* PowerOn_Internal */

/* ---------------------------------------------------------------------------
*    FUNCTION        PowerOff_Internal
*    DESCRIPTION     Disable clock to sensor
*                    Configure PMIC/GPIO to stop power to sensor
*    DEPENDENCIES    None
*    PARAMETERS      None
*    RETURN VALUE    CameraResult type based on the condition of return
*    SIDE EFFECTS    None
* ------------------------------------------------------------------------ */
CameraResult CameraSensorDevice::PowerOff_Internal()
{
    CameraResult result = CAMERA_SUCCESS;

    SENSOR_FUNCTIONENTRY("");

    if (POWER_OFF == m_info.sensorState)
    {
        AIS_LOG(SENSOR_DEV, HIGH, "Sensor already powered off");
        return CAMERA_SUCCESS; //@todo: should we return CAMERA_EALREADY?
    }

    result = m_SensorDriver.PowerOff();
    if (CAMERA_SUCCESS != result)
    {
        AIS_LOG(SENSOR_DEV, ERROR, "Failed to power off sensor");
    }

    m_info.sensorState = POWER_OFF;

    SENSOR_FUNCTIONEXIT("result %d", result);

    return result;
} /* PowerOff_Internal */

void CameraSensorDevice::CameraSensorDriver_DumpChannelData()
{
    unsigned int i=0, j=0;
    AIS_LOG(SENSOR_DEV, HIGH, "Subchannels %d", m_info.subchannelsInfo.num_subchannels);
    for (i=0; i<m_info.subchannelsInfo.num_subchannels; i++)
    {
        AIS_LOG(SENSOR_DEV, HIGH, "  [%d]: src_id=%d, num_modes=%d",
                i,
                m_info.subchannelsInfo.subchannels[i].src_id,
                m_info.subchannelsInfo.subchannels[i].num_modes);
        for (j=0; j<m_info.subchannelsInfo.subchannels[i].num_modes; j++)
        {
            AIS_LOG(SENSOR_DEV, HIGH, "    (%d): vc/dt/cid=%d/0x%x/%d, fmt=0x%08x, res=%d/%d, fps=%.3f",
                            j,
                            m_info.subchannelsInfo.subchannels[i].modes[j].channel_info.vc,
                            m_info.subchannelsInfo.subchannels[i].modes[j].channel_info.dt,
                            m_info.subchannelsInfo.subchannels[i].modes[j].channel_info.cid,
                            m_info.subchannelsInfo.subchannels[i].modes[j].fmt,
                            m_info.subchannelsInfo.subchannels[i].modes[j].res.width,
                            m_info.subchannelsInfo.subchannels[i].modes[j].res.height,
                            m_info.subchannelsInfo.subchannels[i].modes[j].res.fps);
        }
    }

    AIS_LOG(SENSOR_DEV, HIGH, "Channels %d", m_info.channelsInfo.num_channels);
    for (i=0; i<m_info.channelsInfo.num_channels; i++)
    {
        AIS_LOG(SENSOR_DEV, HIGH, "  [%d]: sub=%d vc/dt/cid=%d/0x%x/%d, fmt=0x%08x, res=%d/%d, fps=%.3f",
                i,
                m_info.channelsInfo.channels[i].num_subchannels,
                m_info.channelsInfo.channels[i].output_mode.channel_info.vc,
                m_info.channelsInfo.channels[i].output_mode.channel_info.dt,
                m_info.channelsInfo.channels[i].output_mode.channel_info.cid,
                m_info.channelsInfo.channels[i].output_mode.fmt,
                m_info.channelsInfo.channels[i].output_mode.res.width,
                m_info.channelsInfo.channels[i].output_mode.res.height,
                m_info.channelsInfo.channels[i].output_mode.res.fps);
        for (j=0; j<m_info.channelsInfo.channels[i].num_subchannels; j++)
        {
            AIS_LOG(SENSOR_DEV, HIGH, "    (%d): src_id=%d, offset=%d x %d",
                            j,
                            m_info.channelsInfo.channels[i].subchan_layout[j].src_id,
                            m_info.channelsInfo.channels[i].subchan_layout[j].x_offset,
                            m_info.channelsInfo.channels[i].subchan_layout[j].y_offset);
        }
    }
}

/* ---------------------------------------------------------------------------
*    FUNCTION        InitializeData
*    DESCRIPTION     Initialize sensor driver's internal variables.
*    DEPENDENCIES    None
*    PARAMETERS      None
*    RETURN VALUE    CameraResult type based on the conditon of return
*    SIDE EFFECTS    None
*    Notes           This function calls the sensor specified InitilaizeData
*                    after the completion of this function if registered,
*                    This provides option for customization for sensor driver
* ------------------------------------------------------------------------ */
CameraResult CameraSensorDevice::InitializeData()
{
    CameraResult result = CAMERA_SUCCESS;

    SENSOR_FUNCTIONENTRY("");

    m_info.channelsInfo.num_channels = m_SensorDriver.m_pSensorLib->num_channels;
    memcpy(m_info.channelsInfo.channels,
            m_SensorDriver.m_pSensorLib->channels,
            m_info.channelsInfo.num_channels*sizeof(m_info.channelsInfo.channels[0]));

    m_info.subchannelsInfo.num_subchannels = m_SensorDriver.m_pSensorLib->num_subchannels;
    memcpy(m_info.subchannelsInfo.subchannels,
            m_SensorDriver.m_pSensorLib->subchannels,
            m_info.subchannelsInfo.num_subchannels*sizeof(m_info.subchannelsInfo.subchannels[0]));

    CameraSensorDriver_DumpChannelData();

    SENSOR_FUNCTIONEXIT("result %d", result);

    return result;
} /* InitializeData */

/* ---------------------------------------------------------------------------
*    FUNCTION        SendCallback
*    DESCRIPTION     Call the input configure callback.
*    DEPENDENCIES    None
*    PARAMETERS      pMsg to be passed to input configure
*    RETURN VALUE    None
*    SIDE EFFECTS    None
* ------------------------------------------------------------------------ */
void CameraSensorDevice::SendCallback(input_message_t* pMsg)
{
    if (m_pfnClientCallback)
    {
        pMsg->device_id = m_deviceId;

        m_pfnClientCallback(m_pClientData,
                pMsg->message_id,
                sizeof(input_message_t),
                pMsg);
    }
}
