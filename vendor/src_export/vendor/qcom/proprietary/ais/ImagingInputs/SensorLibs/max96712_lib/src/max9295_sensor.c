/**
 * @file max9295_sensor.c
 *
 * Copyright (c) 2019 Qualcomm Technologies, Inc.
 * All Rights Reserved.
 * Confidential and Proprietary - Qualcomm Technologies, Inc.
 */

#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#include "max9295_sensor.h"

#define ADD_I2C_REG_ARRAY(_a_, _size_, _addr_, _val_, _delay_) \
do { \
    _a_[_size_].reg_addr = _addr_; \
    _a_[_size_].reg_data = _val_; \
    _a_[_size_].delay = _delay_; \
    _size_++; \
} while(0)


static int ser9295_detect(max96712_context_t* ctxt, uint32 link);
static int ser9295_get_link_cfg(max96712_context_t* ctxt, uint32 link, max96712_link_cfg_t* p_cfg);
static int ser9295_init_link(max96712_context_t* ctxt, uint32 link);
static int ser9295_start_link(max96712_context_t* ctxt, uint32 link);
static int ser9295_stop_link(max96712_context_t* ctxt, uint32 link);

/*Custom functions operate on serilizer */
max96712_sensor_t ser9295_info = {
    .detect = ser9295_detect,
    .get_link_cfg = ser9295_get_link_cfg,

    .init_link = ser9295_init_link,
    .start_link = ser9295_start_link,
    .stop_link = ser9295_stop_link,
};

static struct camera_i2c_reg_setting cam_ser_reg_setting =
{
    .reg_array = NULL,
    .size = 0,
    .addr_type = CAMERA_I2C_WORD_ADDR,
    .data_type = CAMERA_I2C_BYTE_DATA,
};

static struct camera_i2c_reg_setting cam_sensor_reg_setting =
{
    .reg_array = NULL,
    .size = 0,
    .addr_type = CAMERA_I2C_WORD_ADDR,
    .data_type = CAMERA_I2C_WORD_DATA,
};

static struct camera_i2c_reg_array ser9295_gmsl_0[] = CAM_SER9295_ADDR_CHNG_A;
static struct camera_i2c_reg_array ser9295_gmsl_1[] = CAM_SER9295_ADDR_CHNG_B;
static struct camera_i2c_reg_array ser9295_gmsl_2[] = CAM_SER9295_ADDR_CHNG_C;
static struct camera_i2c_reg_array ser9295_gmsl_3[] = CAM_SER9295_ADDR_CHNG_D;
static struct camera_i2c_reg_array ser9295_init_0[] = CAM_SER9295_INIT_A;
static struct camera_i2c_reg_array ser9295_init_1[] = CAM_SER9295_INIT_B;
static struct camera_i2c_reg_array ser9295_init_2[] = CAM_SER9295_INIT_C;
static struct camera_i2c_reg_array ser9295_init_3[] = CAM_SER9295_INIT_D;
static struct camera_i2c_reg_array ser9295_start_reg[] = CAM_SER9295_START;
static struct camera_i2c_reg_array ser9295_stop_reg[] = CAM_SER9295_STOP;
static struct camera_i2c_reg_array ser9295_init_array[] = CAM_SNSR_INIT;

// List of serializer addresses we support
static uint16 supported_ser_addr[] = {0xC4, 0x88, 0x80};

static maxim_pipeline_t ser9295_isp_pipelines[MAXIM_LINK_MAX] =
{
    {
        .id = MAXIM_PIPELINE_X,
        .mode =
        {
            .fmt = FMT_96712,
            .res = {.fps = 60.0f},
            .channel_info = {.vc = 0, .dt = DT_96712, .cid = CID_VC0},
        },
    },
    {
        .id = MAXIM_PIPELINE_X,
        .mode =
        {
            .fmt = FMT_96712,
            .res = {.fps = 60.0f},
            .channel_info = {.vc = 1, .dt = DT_96712, .cid = CID_VC1},
        },
    },
    {
        .id = MAXIM_PIPELINE_X,
        .mode =
        {
            .fmt = FMT_96712,
            .res = {.fps = 60.0f},
            .channel_info = {.vc = 2, .dt = DT_96712, .cid = CID_VC2},
        },
    },
    {
        .id = MAXIM_PIPELINE_X,
        .mode =
        {
            .fmt = FMT_96712,
            .res = {.fps = 60.0f},
            .channel_info = {.vc = 3, .dt = DT_96712, .cid = CID_VC3},
        },
    }
};

/**
*******************************************************************************
 * FUNCTION:     ser9295_detect
 *
 * DESCRIPTION:  Detect far end serializer
*******************************************************************************
**/
static int ser9295_detect(max96712_context_t* ctxt, uint32 link)
{
    SHIGH("ser9295_detect()");

    if(ctxt == NULL)
    {
        SERR("Invalid ctxt pointer (0x%x)",ctxt);
        return -1;
    }

    max96712_context_t* pCtxt = (max96712_context_t*)ctxt;
    int rc = 0;
    int i = 0;
    int num_addr = STD_ARRAY_SIZE(supported_ser_addr);
    struct camera_i2c_reg_array read_reg[] = {{0, 0, 0}};
    max96712_sensor_info_t* pSensor = &pCtxt->max96712_sensors[link];
    sensor_platform_func_table_t* sensor_fcn_tbl = &pCtxt->platform_fcn_tbl;

    cam_ser_reg_setting.reg_array = read_reg;
    cam_ser_reg_setting.size = STD_ARRAY_SIZE(read_reg);

    /* Detect far end serializer */
    for (i = 0; i < num_addr; i++)
    {
        cam_ser_reg_setting.reg_array[0].reg_addr = CAM_SER_CHIP_ID_REG_ADDR;
        rc = sensor_fcn_tbl->i2c_slave_read(pCtxt->ctrl, supported_ser_addr[i], &cam_ser_reg_setting);
        if (!rc)
        {
            pSensor->serializer_addr = supported_ser_addr[i];
            break;
        }
    }

    if (i == num_addr)
    {
        SENSOR_WARN("No Camera connected to Link %d of MAX96712 0x%x", link, pCtxt->write_slave_addr);
    }
    else
    {
        SENSOR_WARN("Detected Camera connected to Link %d, Ser ID[0x%x]: 0x%x",
            link, CAM_SER_CHIP_ID_REG_ADDR, cam_ser_reg_setting.reg_array[0].reg_data);
    }
    return rc;
}

/**
 * FUNCTION: ser9295_get_link_cfg
 *
 * DESCRIPTION: Gets the settings for each serializer pipeline
 **/
static int ser9295_get_link_cfg(max96712_context_t* ctxt, uint32 link, max96712_link_cfg_t* p_cfg)
{
    (void)ctxt;

    p_cfg->num_pipelines = NO_OF_SERIALIZER_PIPELINES;
    p_cfg->pipelines[0] = ser9295_isp_pipelines[link];
    return 0;
}

/**
 * FUNCTION: ser9295_init_link
 *
 * DESCRIPTION: Initialization of ser9295 camera module is performed here
 **/
static int ser9295_init_link(max96712_context_t* ctxt, uint32 link)
{
    SHIGH("ser9295_init_link()");

    if(ctxt == NULL)
    {
        SERR("Invalid ctxt pointer (0x%x)",ctxt);
        return -1;
    }

    max96712_context_t* pCtxt = ctxt;
    max96712_sensor_info_t* pSensor = &pCtxt->max96712_sensors[link];
    int rc;

    if (SENSOR_STATE_DETECTED == pSensor->state)
    {
        struct camera_i2c_reg_array read_reg[] = {{0, 0, 0}};

        switch(link)
        {
            case 0:
                cam_ser_reg_setting.reg_array = ser9295_init_0;
                cam_ser_reg_setting.size = STD_ARRAY_SIZE(ser9295_init_0);
            break;
            case 1:
                cam_ser_reg_setting.reg_array = ser9295_init_1;
                cam_ser_reg_setting.size = STD_ARRAY_SIZE(ser9295_init_1);
            break;
            case 2:
                cam_ser_reg_setting.reg_array = ser9295_init_2;
                cam_ser_reg_setting.size = STD_ARRAY_SIZE(ser9295_init_2);
            break;
            case 3:
                cam_ser_reg_setting.reg_array = ser9295_init_3;
                cam_ser_reg_setting.size = STD_ARRAY_SIZE(ser9295_init_3);
            break;
            default:
                SERR("Unable to select proper link (%d)",link);
            break;
        }
        rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(pCtxt->ctrl,
             pSensor->serializer_addr, &cam_ser_reg_setting);
        if (rc)
        {
            SERR("Failed to init camera serializer(0x%x)", pSensor->serializer_addr);
            return -1;
        }

        pSensor->state = SENSOR_STATE_INITIALIZED;
    }
    else
    {
        SERR("ser9295 %d init in wrong state %d", link, pSensor->state);
        rc = -1;
    }

    return rc;
}

/**
 * FUNCTION: ser9295_start_link
 *
 * DESCRIPTION: Custom function which is responsible for start sensor streaming
 **/
static int ser9295_start_link(max96712_context_t* ctxt, uint32 link)
{
    SHIGH("ser9295_start_link()");

    if(ctxt == NULL)
    {
        SERR("Invalid ctxt pointer (0x%x)",ctxt);
        return -1;
    }

    max96712_context_t* pCtxt = ctxt;
    max96712_sensor_info_t* pSensor = &pCtxt->max96712_sensors[link];
    int rc;

    if (SENSOR_STATE_INITIALIZED == pSensor->state)
    {
        SHIGH("starting serializer");
        cam_ser_reg_setting.reg_array = ser9295_start_reg;
        cam_ser_reg_setting.size = STD_ARRAY_SIZE(ser9295_start_reg);
        rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(
            pCtxt->ctrl,
            pSensor->serializer_addr,
            &cam_ser_reg_setting);
        if (rc)
        {
            SERR("serializer 0x%x failed to start", pSensor->serializer_addr);
        }
        else
        {
            pSensor->state = SENSOR_STATE_STREAMING;
        }
    }
    else
    {
        SERR("ser9295 %d start in wrong state %d", link, pSensor->state);
        rc = -1;
    }

    return rc;
}

/**
 * FUNCTION: ser9295_stop_link
 *
 * DESCRIPTION: Custom function which is responsible for stop sensor streaming
 **/
static int ser9295_stop_link(max96712_context_t* ctxt, uint32 link)
{
    SHIGH("ser9295_stop_link()");

    if(ctxt == NULL)
    {
        SERR("Invalid ctxt pointer (0x%x)",ctxt);
        return -1;
    }

    max96712_context_t* pCtxt = ctxt;
    max96712_sensor_info_t* pSensor = &pCtxt->max96712_sensors[link];
    int rc;

    if (SENSOR_STATE_STREAMING == pSensor->state)
    {
        cam_ser_reg_setting.reg_array = ser9295_stop_reg;
        cam_ser_reg_setting.size = STD_ARRAY_SIZE(ser9295_stop_reg);
        if ((rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(
            pCtxt->ctrl,
            pSensor->serializer_addr,
            &cam_ser_reg_setting)))
        {
            SERR("Failed to stop serializer(0x%x)", pSensor->serializer_addr);
        }

        pSensor->state = SENSOR_STATE_INITIALIZED;
    }
    else
    {
        SERR("ser9295 %d start in wrong state %d", link, pSensor->state);
        rc = -1;
    }

    return rc;
}
