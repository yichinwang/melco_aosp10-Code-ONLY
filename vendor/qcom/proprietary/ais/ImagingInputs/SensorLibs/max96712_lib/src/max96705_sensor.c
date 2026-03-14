/**
 * @file max96705_sensor.c
 *
 * Copyright (c) 2019 Qualcomm Technologies, Inc.
 * All Rights Reserved.
 * Confidential and Proprietary - Qualcomm Technologies, Inc.
 */

#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#include "max96705_sensor.h"

#define ADD_I2C_REG_ARRAY(_a_, _size_, _addr_, _val_, _delay_) \
do { \
    _a_[_size_].reg_addr = _addr_; \
    _a_[_size_].reg_data = _val_; \
    _a_[_size_].delay = _delay_; \
    _size_++; \
} while(0)

#define CID_VC0        0
#define CID_VC1        4
#define CID_VC2        8
#define CID_VC3        12

static int ser96705_detect(max96712_context_t* ctxt, uint32 link);
static int ser96705_get_link_cfg(max96712_context_t* ctxt, uint32 link, max96712_link_cfg_t* p_cfg);
static int ser96705_init_link(max96712_context_t* ctxt, uint32 link);
static int ser96705_start_link(max96712_context_t* ctxt, uint32 link);
static int ser96705_stop_link(max96712_context_t* ctxt, uint32 link);
static int ser96705_vsync_setup(max96712_context_t* ctxt);
static int ser96705_turn_on_HV_EN(max96712_context_t* ctxt);
static int ser96705_enable_serialization(max96712_context_t* ctxt);
static int ser96705_turn_off_HIM(max96712_context_t* ctxt);
static int ser96705_turn_on_HIM(max96712_context_t* ctxt);
static int ser96705_enable_config_link(max96712_context_t* ctxt);
static int ser96705_linkA_translate(max96712_context_t* ctxt);
static int ser96705_linkB_translate(max96712_context_t* ctxt);
static int ser96705_linkC_translate(max96712_context_t* ctxt);
static int ser96705_linkD_translate(max96712_context_t* ctxt);

/*Custom functions operate on serilizer */
max96712_sensor_t ser96705_info = {
    .detect = ser96705_detect,
    .get_link_cfg = ser96705_get_link_cfg,
    .gmsl_vsync_setup = ser96705_vsync_setup,
    .gmsl_turn_on_HV_EN = ser96705_turn_on_HV_EN,
    .enable_serialization = ser96705_enable_serialization,
    .configure_gmsl_link = ser96705_enable_config_link,
    .linkA_translate = ser96705_linkA_translate,
    .linkB_translate = ser96705_linkB_translate,
    .linkC_translate = ser96705_linkC_translate,
    .linkD_translate = ser96705_linkD_translate,

    .turn_off_HIM = ser96705_turn_off_HIM,
    .turn_on_HIM = ser96705_turn_on_HIM,
    .init_link = ser96705_init_link,
    .start_link = ser96705_start_link,
    .stop_link = ser96705_stop_link,
};

static struct camera_i2c_reg_setting cam_ser_reg_setting =
{
    .reg_array = NULL,
    .size = 0,
    .addr_type = CAMERA_I2C_BYTE_ADDR,
    .data_type = CAMERA_I2C_BYTE_DATA,
};

static struct camera_i2c_reg_setting cam_sensor_reg_setting =
{
    .reg_array = NULL,
    .size = 0,
    .addr_type = CAMERA_I2C_WORD_ADDR,
    .data_type = CAMERA_I2C_WORD_DATA,
};

static struct camera_i2c_reg_array ser96705_init[] = CAM_SER96705_INIT;
static struct camera_i2c_reg_array ser96705_start_reg[] = CAM_SER96705_START;
static struct camera_i2c_reg_array ser96705_stop_reg[] = CAM_SER96705_STOP;
static struct camera_i2c_reg_array ser96705_init_array[] = CAM_SNSR_IMX019_INIT;
static struct camera_i2c_reg_array ser96705_him_on[] = CAM_SER96705_HIM_ON;
static struct camera_i2c_reg_array ser96705_vs_setup[] = CAM_SER96705_VSYNC_SETUP;
static struct camera_i2c_reg_array ser96705_enable_hven[] = CAM_SER96705_HV_EN;
static struct camera_i2c_reg_array ser96705_him_off[] = CAM_SER96705_HIM_OFF;
static struct camera_i2c_reg_array ser96705_enable_cfg_link[] = CAM_SER96705_EN_CONFIG_LINK;
static struct camera_i2c_reg_array ser96705_en_serialization[] = CAM_SER96705_EN_SERIALIZATION;

// List of serializer addresses we support
static uint16 supported_ser_addr[] = {0xC4, 0x88, 0x80};

static maxim_pipeline_t ser96705_isp_pipelines[MAXIM_LINK_MAX] =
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

typedef struct
{
    float exp;       //exp in ms
    float real_gain; //total real gain
}ser96705_exp_table_t;

ser96705_exp_table_t g_ser96705_exp_table[] =
{
    { 0,0 },
};

typedef struct
{
    unsigned int pclk_count;
    unsigned int line_count;
    unsigned int fine_integration_time;

    float exposure_time;
    float real_gain;

    unsigned int gain_idx;
    float dig_gain;
    char analog_gain;
    char lcg_hcg;
}ser96705_hdr_exp_t;

typedef struct
{
    //init params
    float max_exp;
    float min_exp;
    float max_gain;
    float min_gain;
    float step_ratio;
    uint32 num_steps;

    //exposure table
    ser96705_exp_table_t* exp_table;

    uint32 current_step;

}ser96705_contxt_t;


struct gain_table_t
{
    float real_gain;
    char analog_gain;
    char lcg_hcg;
};

static struct gain_table_t gain_table[] =
{
    { 0, 0x00, 0 },
};

int ser96705_linkA_translate(max96712_context_t* ctxt)
{
    SHIGH("ser96705_linkA addr translation");
    if(ctxt == NULL)
    {
        SERR("Invalid ctxt pointer (0x%x)",ctxt);
        return -1;
    }
    max96712_context_t* pCtxt = (max96712_context_t*)ctxt;
    int rc = 0;
    max96712_sensor_info_t* pSensor = &pCtxt->max96712_sensors[0];
    sensor_platform_func_table_t* sensor_fcn_tbl = &pCtxt->platform_fcn_tbl;

    struct camera_i2c_reg_array write1[] = {
        {0x00, 0x82, 0 }
    };
    cam_ser_reg_setting.reg_array = write1;
    cam_ser_reg_setting.size = STD_ARRAY_SIZE(write1);
    rc = sensor_fcn_tbl->i2c_slave_write_array(pCtxt->ctrl,0x80, &cam_ser_reg_setting);
    if (rc)
    {
        SERR("Failed to change linkA addr");
    }
    else
    {
        SHIGH("Changed linkA addr");
    }

    struct camera_i2c_reg_array write2[] = {
        {0x09, 0xC4, 0 },
        {0x0A, 0x82, 0 },
        {0x0B, 0x22, 0 },
        {0x0C, 0x20, 0 }
    };

    cam_ser_reg_setting.reg_array = write2;
    cam_ser_reg_setting.size = STD_ARRAY_SIZE(write2);
    rc = sensor_fcn_tbl->i2c_slave_write_array(pCtxt->ctrl,0x82, &cam_ser_reg_setting);
    if (rc)
    {
        SERR("Failed to complete linkA addr change");
    }
    else
    {
        SHIGH("Completed linkA addr change");
    }

    return rc;
}

int ser96705_linkB_translate(max96712_context_t* ctxt)
{
    SHIGH("ser96705_linkB addr translation");
    if(ctxt == NULL)
    {
        SERR("Invalid ctxt pointer (0x%x)",ctxt);
        return -1;
    }
    max96712_context_t* pCtxt = (max96712_context_t*)ctxt;
    int rc = 0;
    max96712_sensor_info_t* pSensor = &pCtxt->max96712_sensors[0];
    sensor_platform_func_table_t* sensor_fcn_tbl = &pCtxt->platform_fcn_tbl;

    struct camera_i2c_reg_array write1[] = {
        {0x00, 0x84, 0 }
    };
    cam_ser_reg_setting.reg_array = write1;
    cam_ser_reg_setting.size = STD_ARRAY_SIZE(write1);
    rc = sensor_fcn_tbl->i2c_slave_write_array(pCtxt->ctrl,0x80, &cam_ser_reg_setting);
    if (rc)
    {
        SERR("Failed to change linkB addr");
    }
    else
    {
        SHIGH("Changed linkB addr");
    }

    struct camera_i2c_reg_array write2[] = {
        {0x09, 0xC4, 0 },
        {0x0A, 0x84, 0 },
        {0x0B, 0x24, 0 },
        {0x0C, 0x20, 0 }
    };

    cam_ser_reg_setting.reg_array = write2;
    cam_ser_reg_setting.size = STD_ARRAY_SIZE(write2);
    rc = sensor_fcn_tbl->i2c_slave_write_array(pCtxt->ctrl,0x84, &cam_ser_reg_setting);
    if (rc)
    {
        SERR("Failed to complete linkB addr change");
    }
    else
    {
        SHIGH("Completed linkB addr change");
    }

    return rc;
}

int ser96705_linkC_translate(max96712_context_t* ctxt)
{
    SHIGH("ser96705_linkC addr translation");
    if(ctxt == NULL)
    {
        SERR("Invalid ctxt pointer (0x%x)",ctxt);
        return -1;
    }
    max96712_context_t* pCtxt = (max96712_context_t*)ctxt;
    int rc = 0;
    max96712_sensor_info_t* pSensor = &pCtxt->max96712_sensors[0];
    sensor_platform_func_table_t* sensor_fcn_tbl = &pCtxt->platform_fcn_tbl;

    struct camera_i2c_reg_array write1[] = {
        {0x00, 0x86, 0 }
    };
    cam_ser_reg_setting.reg_array = write1;
    cam_ser_reg_setting.size = STD_ARRAY_SIZE(write1);
    rc = sensor_fcn_tbl->i2c_slave_write_array(pCtxt->ctrl,0x80, &cam_ser_reg_setting);
    if (rc)
    {
        SERR("Failed to change linkC addr");
    }
    else
    {
        SHIGH("Changed linkC addr");
    }

    struct camera_i2c_reg_array write2[] = {
        {0x09, 0xC4, 0 },
        {0x0A, 0x86, 0 },
        {0x0B, 0x26, 0 },
        {0x0C, 0x20, 0 }
    };

    cam_ser_reg_setting.reg_array = write2;
    cam_ser_reg_setting.size = STD_ARRAY_SIZE(write2);
    rc = sensor_fcn_tbl->i2c_slave_write_array(pCtxt->ctrl,0x86, &cam_ser_reg_setting);
    if (rc)
    {
        SERR("Failed to complete linkC addr change");
    }
    else
    {
        SHIGH("Completed linkC addr change");
    }

    return rc;
}

int ser96705_linkD_translate(max96712_context_t* ctxt)
{
    SHIGH("ser96705_linkD addr translation");
    if(ctxt == NULL)
    {
        SERR("Invalid ctxt pointer (0x%x)",ctxt);
        return -1;
    }
    max96712_context_t* pCtxt = (max96712_context_t*)ctxt;
    int rc = 0;
    max96712_sensor_info_t* pSensor = &pCtxt->max96712_sensors[0];
    sensor_platform_func_table_t* sensor_fcn_tbl = &pCtxt->platform_fcn_tbl;

    struct camera_i2c_reg_array write1[] = {
        {0x00, 0x88, 0 }
    };
    cam_ser_reg_setting.reg_array = write1;
    cam_ser_reg_setting.size = STD_ARRAY_SIZE(write1);
    rc = sensor_fcn_tbl->i2c_slave_write_array(pCtxt->ctrl,0x80, &cam_ser_reg_setting);
    if (rc)
    {
        SERR("Failed to change linkD addr");
    }
    else
    {
        SHIGH("Changed linkD addr");
    }

    struct camera_i2c_reg_array write2[] = {
        {0x09, 0xC4, 0 },
        {0x0A, 0x88, 0 },
        {0x0B, 0x28, 0 },
        {0x0C, 0x20, 0 }
    };

    cam_ser_reg_setting.reg_array = write2;
    cam_ser_reg_setting.size = STD_ARRAY_SIZE(write2);
    rc = sensor_fcn_tbl->i2c_slave_write_array(pCtxt->ctrl,0x88, &cam_ser_reg_setting);
    if (rc)
    {
        SERR("Failed to complete linkD addr change");
    }
    else
    {
        SHIGH("Completed linkD addr change");
    }

    return rc;
}

/**
 *******************************************************************************
 * FUNCTION:     ser96705_vsync_setup
 *
 * DESCRIPTION:  Tunes Vsync timing
*****execute_once**************************************************************************
**/
int ser96705_vsync_setup(max96712_context_t* ctxt)
{
    SHIGH("ser96705_vsync_setup");
    if(ctxt == NULL)
    {
        SERR("Invalid ctxt pointer (0x%x)",ctxt);
        return -1;
    }
    max96712_context_t* pCtxt = (max96712_context_t*)ctxt;
    int rc = 0;
    max96712_sensor_info_t* pSensor = &pCtxt->max96712_sensors[0];
    sensor_platform_func_table_t* sensor_fcn_tbl = &pCtxt->platform_fcn_tbl;

    cam_ser_reg_setting.reg_array = ser96705_vs_setup;
    cam_ser_reg_setting.size = STD_ARRAY_SIZE(ser96705_vs_setup);
    rc = sensor_fcn_tbl->i2c_slave_write_array(pCtxt->ctrl,0xC4, &cam_ser_reg_setting);
    if (rc)
    {
        SERR("Failed to setup vsync on serializer address (0x%x) of MAX96712 0x%x",
            pSensor->serializer_addr, pCtxt->write_slave_addr);
    }
    else
    {
        SHIGH("Tuned vsync timing on serializer address 0x%x", pSensor->serializer_addr);
    }
    return rc;
}

/**
*******************************************************************************
 * FUNCTION:     ser96705_turn_on_HV_EN
 *
 * DESCRIPTION:  HSYNC/VSYNC Encoding Enable
*****execute_once**************************************************************************
**/
int ser96705_turn_on_HV_EN(max96712_context_t* ctxt)
{
    SHIGH("ser96705_turn_on_HV_EN");
    if(ctxt == NULL)
    {
        SERR("Invalid ctxt pointer (0x%x)",ctxt);
        return -1;
    }
    max96712_context_t* pCtxt = (max96712_context_t*)ctxt;
    int rc = 0;
    max96712_sensor_info_t* pSensor = &pCtxt->max96712_sensors[0];
    sensor_platform_func_table_t* sensor_fcn_tbl = &pCtxt->platform_fcn_tbl;

    cam_ser_reg_setting.reg_array = ser96705_enable_hven;
    cam_ser_reg_setting.size = STD_ARRAY_SIZE(ser96705_enable_hven);
    rc = sensor_fcn_tbl->i2c_slave_write_array(pCtxt->ctrl,0xC4, &cam_ser_reg_setting);
    if (rc)
    {
        SERR("Failed to turn on hven on serializer address (0x%x) of MAX96712 0x%x",
            pSensor->serializer_addr, pCtxt->write_slave_addr);
    }
    else
    {
        SHIGH("Turned on hven on serializer address 0x%x", pSensor->serializer_addr);
    }
    return rc;
}

/**
*******************************************************************************
 * FUNCTION:     ser96705_enable_link
 *
 * DESCRIPTION:  Enable gmsl links
*******************************************************************************
**/
int ser96705_enable_serialization(max96712_context_t* ctxt)
{
    SHIGH("ser96705_enable_serialization");
    if(ctxt == NULL)
    {
        SERR("Invalid ctxt pointer (0x%x)",ctxt);
        return -1;
    }

    max96712_context_t* pCtxt = (max96712_context_t*)ctxt;
    int rc = 0;
    max96712_sensor_info_t* pSensor = &pCtxt->max96712_sensors[0];
    sensor_platform_func_table_t* sensor_fcn_tbl = &pCtxt->platform_fcn_tbl;

    cam_ser_reg_setting.reg_array = ser96705_en_serialization;
    cam_ser_reg_setting.size = STD_ARRAY_SIZE(ser96705_en_serialization);
    rc = sensor_fcn_tbl->i2c_slave_write_array(pCtxt->ctrl,0xC4, &cam_ser_reg_setting);
    if (rc)
    {
        SERR("Failed to enable link on serializer address (0x%x) of MAX96712 0x%x",
            pSensor->serializer_addr, pCtxt->write_slave_addr);
    }
    else
    {
        SHIGH("Enabled link on serializer address 0x%x", pSensor->serializer_addr);
    }
    return rc;
}

/**
*******************************************************************************
 * FUNCTION:     ser96705_turn_on_HIM
 *
 * DESCRIPTION:  turn on High-Immunity Mode
*******************************************************************************
**/
int ser96705_turn_on_HIM(max96712_context_t* ctxt)
{
    SHIGH("ser96705_turn_on_HIM");
    if(ctxt == NULL)
    {
        SERR("Invalid ctxt pointer (0x%x)",ctxt);
        return -1;
    }
    max96712_context_t* pCtxt = (max96712_context_t*)ctxt;
    int rc = 0;
    max96712_sensor_info_t* pSensor = &pCtxt->max96712_sensors[0];
    sensor_platform_func_table_t* sensor_fcn_tbl = &pCtxt->platform_fcn_tbl;

    cam_ser_reg_setting.reg_array = ser96705_him_on;
    cam_ser_reg_setting.size = STD_ARRAY_SIZE(ser96705_him_on);
    rc = sensor_fcn_tbl->i2c_slave_write_array(pCtxt->ctrl,pSensor->serializer_addr, &cam_ser_reg_setting);
    if (rc)
    {
        SERR("Failed to turn on him on serializer address (0x%x) of MAX96712 0x%x",
            pSensor->serializer_addr, pCtxt->write_slave_addr);
    }
    else
    {
        SHIGH("Turned on him on serializer address 0x%x", pSensor->serializer_addr);
    }
    return rc;
}

/**
*******************************************************************************
  FUNCTION:     ser96705_turn_off_HIM
  nce
 *
 * DESCRIPTION:  turn off High-Immunity Mode
*******************************************************************************
**/
int ser96705_turn_off_HIM(max96712_context_t* ctxt)
{
    SHIGH("ser96705_turn_off_HIM");
    if(ctxt == NULL)
    {
        SERR("Invalid ctxt pointer (0x%x)",ctxt);
        return -1;
    }
    max96712_context_t* pCtxt = (max96712_context_t*)ctxt;
    int rc = 0;
    max96712_sensor_info_t* pSensor = &pCtxt->max96712_sensors[0];
    sensor_platform_func_table_t* sensor_fcn_tbl = &pCtxt->platform_fcn_tbl;

    cam_ser_reg_setting.reg_array = ser96705_him_off;
    cam_ser_reg_setting.size = STD_ARRAY_SIZE(ser96705_him_off);
    rc = sensor_fcn_tbl->i2c_slave_write_array(pCtxt->ctrl,pSensor->serializer_addr, &cam_ser_reg_setting);
    if (rc)
    {
        SERR("Failed to turn off him on serializer address (0x%x) of MAX96712 0x%x",
            pSensor->serializer_addr, pCtxt->write_slave_addr);
    }
    else
    {
        SHIGH("Turned off him on serializer address 0x%x", pSensor->serializer_addr);
    }
    return rc;
}

/**
*******************************************************************************
 * FUNCTION:     ser96705_enable_config_link
 *
 * DESCRIPTION:  Enable configuration link
*******************************************************************************
**/
int ser96705_enable_config_link(max96712_context_t* ctxt)
{
    SHIGH("ser96705_enable_config_link");
    if(ctxt == NULL)
    {
        SERR("Invalid ctxt pointer (0x%x)",ctxt);
        return -1;
    }

    max96712_context_t* pCtxt = (max96712_context_t*)ctxt;
    int rc = 0;
    max96712_sensor_info_t* pSensor = &pCtxt->max96712_sensors[0];
    sensor_platform_func_table_t* sensor_fcn_tbl = &pCtxt->platform_fcn_tbl;

    cam_ser_reg_setting.reg_array = ser96705_enable_cfg_link;
    cam_ser_reg_setting.size = STD_ARRAY_SIZE(ser96705_enable_cfg_link);
    rc = sensor_fcn_tbl->i2c_slave_write_array(pCtxt->ctrl,pSensor->serializer_addr, &cam_ser_reg_setting);
    if (rc)
    {
        SERR("Failed to enable GMSL1 link on serializer address (0x%x) of MAX96712 0x%x",
            pSensor->serializer_addr, pCtxt->write_slave_addr);
    }
    else
    {
        SHIGH("Enabled GMSL1 link on serializer address 0x%x", pSensor->serializer_addr);
    }
    return rc;
}

/**
*******************************************************************************
 * FUNCTION:     ser96705_detect
 *
 * DESCRIPTION:  Detect far end serializer
*******************************************************************************
**/
static int ser96705_detect(max96712_context_t* ctxt, uint32 link)
{
    SHIGH("ser96705_detect()");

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
 * FUNCTION: ser96705_get_link_cfg
 *
 * DESCRIPTION: Gets the settings for each serializer pipeline
 **/
static int ser96705_get_link_cfg(max96712_context_t* ctxt, uint32 link, max96712_link_cfg_t* p_cfg)
{
    (void)ctxt;

    p_cfg->num_pipelines = NO_OF_SERIALIZER_PIPELINES;
    p_cfg->pipelines[0] = ser96705_isp_pipelines[link];
    return 0;
}

/**
 * FUNCTION: ser96705_init_link
 *
 * DESCRIPTION: Initialization of ser96705 camera module is performed here
 **/
static int ser96705_init_link(max96712_context_t* ctxt, uint32 link)
{
    SHIGH("ser96705_init_link()");

    if(ctxt == NULL)
    {
        SERR("Invalid ctxt pointer (0x%x)",ctxt);
        return -1;
    }

    max96712_context_t* pCtxt = ctxt;
    max96712_sensor_info_t* pSensor = &pCtxt->max96712_sensors[link];
    int rc = 0;

    if (SENSOR_STATE_DETECTED == pSensor->state)
    {
        pSensor->state = SENSOR_STATE_INITIALIZED;
    }
    else
    {
        SERR("ser96705 %d init in wrong state %d", link, pSensor->state);
        rc = -1;
    }

    return rc;
}

/**
 * FUNCTION: ser96705_start_link
 *
 * DESCRIPTION: Custom function which is responsible for start sensor streaming
 **/
static int ser96705_start_link(max96712_context_t* ctxt, uint32 link)
{
    SHIGH("ser96705_start_link()");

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
        cam_ser_reg_setting.reg_array = ser96705_start_reg;
        cam_ser_reg_setting.size = STD_ARRAY_SIZE(ser96705_start_reg);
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
        SERR("ser96705 %d start in wrong state %d", link, pSensor->state);
        rc = -1;
    }
    return rc;
}

/**
 * FUNCTION: ser96705_stop_link
 *
 * DESCRIPTION: Custom function which is responsible for stop sensor streaming
 **/
static int ser96705_stop_link(max96712_context_t* ctxt, uint32 link)
{
    SHIGH("ser96705_stop_link()");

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
        cam_ser_reg_setting.reg_array = ser96705_stop_reg;
        cam_ser_reg_setting.size = STD_ARRAY_SIZE(ser96705_stop_reg);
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
        SERR("ser96705 %d start in wrong state %d", link, pSensor->state);
        rc = -1;
    }

    return rc;
}
