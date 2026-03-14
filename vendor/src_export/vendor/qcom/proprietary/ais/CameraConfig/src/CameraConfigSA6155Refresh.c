/**
 * @file CameraConfigSA6155Refresh.h
 *
 * @brief SA6155 Refresh Camera Board Definition
 *
 * Copyright (c) 2021 Mitsubishi Electric Corp.
 *
 */

/*============================================================================
                        INCLUDE FILES
============================================================================*/
#include "CameraConfig.h"
#include <CameraInfoTypeWrapper.h>

#include "CameraEventLog/inc/CameraEventLog.h"
#include "SensorDebug.h"

#include "cutils/properties.h"

// PMIC/TLMM pins and TLMM interrupt pins
#if defined(__QNXNTO__) && !defined(CAMERA_UNITTEST)
#include "gpio_devctl.h"
#else
#define GPIO_PIN_CFG(output, pull, strength, func) 0
#endif

/* ===========================================================================
                SA6155 Definitions
=========================================================================== */
/*              CSI     lanes   IFEs   I2C Port    Sensors
 * ti936         0        4      0    /dev/cci0    2 x FCA43165A YUV SENSORS
*/

/* --------------------------------------------------------------------------
** Constant / Define Declarations
** ----------------------------------------------------------------------- */

/* --------------------------------------------------------------------------
** Type Declarations
** ----------------------------------------------------------------------- */
#ifdef AIS_BUILD_STATIC_DEVICES
extern CameraResult CameraSensorDevice_Open_ti936(CameraDeviceHandleType** ppNewHandle,
	CameraDeviceIDType deviceId);
extern CameraResult CameraSensorDevice_Open_adv728x(CameraDeviceHandleType** ppNewHandle,
	CameraDeviceIDType deviceId);
#elif defined(CAMERA_CONFIG_SENSORSTUB)
extern CameraResult CameraSensorDevice_Open_sensorstub(CameraDeviceHandleType** ppNewHandle,
        CameraDeviceIDType deviceId);
#else
#endif

/* --------------------------------------------------------------------------
** Global Object Definitions
** ----------------------------------------------------------------------- */

/* --------------------------------------------------------------------------
** Local Object Definitions
** ----------------------------------------------------------------------- */
static const CameraBoardType cameraBoardDefinitionDefault =
{ // Configuration
    .boardType = CAMERA_HW_BOARD_REFRESH,
    .boardName = "SA6155_REFRESH",
    .i2c =
    {
        {
            .i2cDevname = "cci0",
            .i2ctype = CAMERA_I2C_TYPE_CCI,
            .device_id = 0,
            .port_id = 0,
            .sda_pin = {
                .num = 32,
                .config = GPIO_PIN_CFG(GPIO_OUTPUT, GPIO_PULL_UP, GPIO_STRENGTH_2MA, 1),
            },
            .scl_pin = {
                .num = 33,
                .config = GPIO_PIN_CFG(GPIO_OUTPUT, GPIO_PULL_UP, GPIO_STRENGTH_2MA, 1),
            },
        },
        {
            .i2cDevname = "cci1",
            .i2ctype = CAMERA_I2C_TYPE_CCI,
            .device_id = 0,
            .port_id = 1,
            .sda_pin = {
                .num = 34,
                .config = GPIO_PIN_CFG(GPIO_OUTPUT, GPIO_PULL_UP, GPIO_STRENGTH_2MA, 1),
            },
            .scl_pin = {
                .num = 35,
                .config = GPIO_PIN_CFG(GPIO_OUTPUT, GPIO_PULL_UP, GPIO_STRENGTH_2MA, 1),
            },
        }
    },
    .camera =
    {
        {
            .devId = CAMERADEVICEID_INPUT_0,
            .driverInfo = {
                .deviceCategory = CAMERA_DEVICE_CATEGORY_SENSOR,
                .strDeviceLibraryName = "ais_ti936",
                .strCameraDeviceOpenFn = "CameraSensorDevice_Open_ti936",
#ifdef AIS_BUILD_STATIC_DEVICES
                .pfnCameraDeviceOpen = CameraSensorDevice_Open_ti936,
#endif
            },
            .devConfig = {
                    .subdevId = 0,
                    .type = 0,
                    .numSensors = 2,
                    .powerSaveMode = CAMERA_POWERSAVE_MODE_POWEROFF,
                    .sensors = {
                            {.type = 2, .snsrModeId = 0},
                            {.type = 2, .snsrModeId = 0},
                    }
            },
            .csiInfo = {
                .csiId = 0,
                .numLanes = 4,
                .laneAssign = CAMERA_DEFAULT_CSI_LANE_ASSIGN,
                .ifeMap = 0x0,
                .numIfeMap = 1
            },
            .gpioConfig = {
                    [CAMERA_GPIO_STANDBY] = {
                            .num = 63,
                            .config = GPIO_PIN_CFG(GPIO_OUTPUT, GPIO_PULL_UP, GPIO_STRENGTH_2MA, 0),
                    },
                    [CAMERA_GPIO_CUSTOM1] = {
                            .num = 64,
                            .config = GPIO_PIN_CFG(GPIO_OUTPUT, GPIO_PULL_UP, GPIO_STRENGTH_2MA, 0),
                    }
            },
            .i2cPort = {
                .i2ctype = CAMERA_I2C_TYPE_CCI,
                .device_id = 0,
                .port_id = 0,
            },
            .intr = {
                    {.gpio_id = CAMERA_GPIO_INTR, .pin_id = 117, .intr_type = CAMERA_GPIO_INTR_TLMM,
                            .trigger = CAMERA_GPIO_TRIGGER_FALLING, .gpio_cfg = {0, 0x30, 0, 0}},
                    {.gpio_id = CAMERA_GPIO_INVALID,},
                    {.gpio_id = CAMERA_GPIO_INVALID,},
            }
        },
        {
            .devId = CAMERADEVICEID_INPUT_1,
            .driverInfo = {
                .deviceCategory = CAMERA_DEVICE_CATEGORY_SENSOR,
                .strDeviceLibraryName = "ais_adv728x",
                .strCameraDeviceOpenFn = "CameraSensorDevice_Open_adv728x",
#ifdef AIS_BUILD_STATIC_DEVICES
                .pfnCameraDeviceOpen = CameraSensorDevice_Open_adv728x,
#endif
            },
            .devConfig = {
                    .subdevId = 0,
                    .type = 0,
                    .numSensors = 2,
                    .powerSaveMode = CAMERA_POWERSAVE_MODE_POWEROFF,
                    .sensors = {
                            {.type = 2, .snsrModeId = 0},
                            {.type = 2, .snsrModeId = 0},
                    }
            },
            .csiInfo = {
                .csiId = 1,
                .numLanes = 2,
                .laneAssign = CAMERA_DEFAULT_CSI_LANE_ASSIGN,
                .ifeMap = 0x1,
                .numIfeMap = 1
            },
            .i2cPort = {
                .i2ctype = CAMERA_I2C_TYPE_CCI,
                .device_id = 0,
                .port_id = 1,
            },
            .intr = {
                    {.gpio_id = CAMERA_GPIO_INTR, .pin_id = 119, .intr_type = CAMERA_GPIO_INTR_TLMM,
                            .trigger = CAMERA_GPIO_TRIGGER_FALLING, .gpio_cfg = {0, 0x30, 0, 0}},
                    {.gpio_id = CAMERA_GPIO_INVALID,},
                    {.gpio_id = CAMERA_GPIO_INVALID,},
            }
        }
    },
};

static const CameraChannelInfoType InputDeviceChannelInfoDefault[] =
{
    { /*TI936*/
        .aisInputId = AIS_INPUT_ID_0,
        .inputSrc = {
            { .devId = CAMERADEVICEID_INPUT_0, .srcId = 0}
        },
        .opMode = QCARCAM_OPMODE_RAW_DUMP
    },
    { /*TI936*/
        .aisInputId = AIS_INPUT_ID_1,
        .inputSrc = {
            { .devId = CAMERADEVICEID_INPUT_0, .srcId = 1}
        },
        .opMode = QCARCAM_OPMODE_RAW_DUMP
    },
    { /*ADV728x*/
        .aisInputId = AIS_INPUT_ID_2,
        .inputSrc = {
            { .devId = CAMERADEVICEID_INPUT_1, .srcId = 0}
        },
        .opMode = QCARCAM_OPMODE_RAW_DUMP
    },
    { /*ADV728x*/
        .aisInputId = AIS_INPUT_ID_3,
        .inputSrc = {
            { .devId = CAMERADEVICEID_INPUT_1, .srcId = 1}
        },
        .opMode = QCARCAM_OPMODE_RAW_DUMP
    },
};

/* --------------------------------------------------------------------------
** Forward Declarations
** ----------------------------------------------------------------------- */

/* ===========================================================================
**                          Macro Definitions
** ======================================================================== */

/* ===========================================================================
**                          Local Function Definitions
** ======================================================================== */
void printMeDevinfoCameraType(void) {
    int camInput = 0;
    char *rawMeDevinfoData = (char *)malloc(4096);
    memset(rawMeDevinfoData, 0, 4096);
    MeDevinfoReader(rawMeDevinfoData);
    SHIGH("<====== me-devinfo camera data ======>");
    if (strlen(rawMeDevinfoData) > 0) {
        SERR("==> raw me-devinfo data:%s", rawMeDevinfoData);
    }
    SHIGH("==> CameraType {%d}", getCameraType());
    SHIGH("==> IsCameraFullScreenMode {%d}",getIsCameraFullScreenMode());
    SHIGH("==> IsCameraDataReceived {%d}",getIsCameraDataReceived());
    for (camInput = 0; camInput < CI_COUNT; camInput++) {
        SHIGH("==> [%d] Type {%d}",camInput, getCameraTypeForInput(camInput));
        SHIGH("==> [%d] Subchanels {%d}",camInput, getSubchanelsForInput(camInput));
        SHIGH("==> [%d] Width {%d}",camInput, getCameraImageWidth(camInput));
        SHIGH("==> [%d] Height {%d}",camInput, getCameraImageHeight(camInput));
        SHIGH("==> [%d] DataType {%d}",camInput, getCameraDataType(camInput));
        SHIGH("==> [%d] BitOrder {%d}",camInput, getCameraBitOrder(camInput));
        SHIGH("==> [%d] ClipT {%d}",camInput, getCameraClipTop(camInput));
        SHIGH("==> [%d] ClipB {%d}",camInput, getCameraClipBottom(camInput));
        SHIGH("==> [%d] ClipL {%d}",camInput, getCameraClipLeft(camInput));
        SHIGH("==> [%d] ClipR {%d}",camInput, getCameraClipRight(camInput));
        SHIGH("==> [%d] DisplayT {%d}",camInput, getCameraDisplayTop(camInput));
        SHIGH("==> [%d] DisplayB {%d}",camInput, getCameraDisplayBottom(camInput));
        SHIGH("==> [%d] DisplayL {%d}",camInput, getCameraDisplayLeft(camInput));
        SHIGH("==> [%d] DisplayR {%d}",camInput, getCameraDisplayRight(camInput));
        SHIGH("==> [%d] DisplayAdjT {%d}",camInput, getCameraDisplayAdjTop(camInput));
        SHIGH("==> [%d] DisplayAdjB {%d}",camInput, getCameraDisplayAdjBottom(camInput));
        SHIGH("==> [%d] DisplayAdjL {%d}",camInput, getCameraDisplayAdjLeft(camInput));
        SHIGH("==> [%d] DisplayAdjR {%d}",camInput, getCameraDisplayAdjRight(camInput));
    }
    SHIGH("<====================================>");
    free(rawMeDevinfoData);
}

int SA6155Refresh_GetCameraConfig(CameraBoardType const **ppBoardInfo,
        CameraChannelInfoType const **ppChannelInfo,
        int *nChannels)
{
    int rtnVal = -1;
    printMeDevinfoCameraType();
    if (ppBoardInfo && ppChannelInfo && nChannels)
    {
        if (getCameraType() == CT_NOCAM) {
            setIsCameraDataReceived(0);
        }

        *ppBoardInfo   = &cameraBoardDefinitionDefault;
        *ppChannelInfo = InputDeviceChannelInfoDefault;
        *nChannels     = ARRAY_SIZE(InputDeviceChannelInfoDefault);
        rtnVal         = 0;
    }

    return rtnVal;
}
