/**
 * @file ti953_pattern_gen.c
 *
 * Copyright (c) 2019 Qualcomm Technologies, Inc.
 * All Rights Reserved.
 * Confidential and Proprietary - Qualcomm Technologies, Inc.
 */

#include "ti953_pattern_gen.h"

#define INIT_DESER \
{\
    { 0x58, 0x5e, _tids90ub_delay_ }, \
}

#define INIT_pattern_gen {}
#define START_pattern_gen {}
#define STOP_pattern_gen {}

static struct camera_i2c_reg_array ti953_pattern_gen_tids90ub_init[] = INIT_DESER;

static img_src_mode_t ti953_pattern_gen_output_mode =
{
  .fmt = SENSOR_FORMAT,
  .res = {.width = SENSOR_WIDTH, .height = SENSOR_HEIGHT, .fps = 30.0f},
  .channel_info = {.vc = 0, .dt = SENSOR_DT, .cid = 0,},
};


static int ti953_pattern_gen_detect(tids90ub_context_t* ctxt, uint32 port);
static int ti953_pattern_gen_get_port_cfg(tids90ub_context_t* ctxt, uint32 port, tids90ub_port_cfg_t* p_cfg);
static int ti953_pattern_gen_init_port(tids90ub_context_t* ctxt, uint32 port);
static int ti953_pattern_gen_start_port(tids90ub_context_t* ctxt, uint32 port);
static int ti953_pattern_gen_stop_port(tids90ub_context_t* ctxt, uint32 port);
static int ti953_pattern_gen_apply_exposure(tids90ub_context_t* ctxt, uint32 port, sensor_exposure_info_t* exposure_info);
static int ti953_pattern_gen_apply_hdr_exposure(tids90ub_context_t* ctxt, uint32 port, qcarcam_hdr_exposure_config_t* hdr_exposure);

static tids90ub_sensor_t ti953_pattern_gen_info = {
    .detect = ti953_pattern_gen_detect,
    .get_port_cfg = ti953_pattern_gen_get_port_cfg,

    .init_port = ti953_pattern_gen_init_port,
    .start_port = ti953_pattern_gen_start_port,
    .stop_port = ti953_pattern_gen_stop_port,
    .apply_exposure = ti953_pattern_gen_apply_exposure,
    .apply_hdr_exposure = ti953_pattern_gen_apply_hdr_exposure
};


static struct camera_i2c_reg_setting ti953_pattern_gen_reg_setting =
{
    .reg_array = NULL,
    .size = 0,
    .addr_type = CAMERA_I2C_BYTE_ADDR,
    .data_type = CAMERA_I2C_BYTE_DATA,
};

tids90ub_sensor_t* ti953_pattern_gen_get_sensor_info(void)
{
    return &ti953_pattern_gen_info;
}

static int ti953_pattern_gen_detect(tids90ub_context_t* ctxt, uint32 port)
{
    int rc = 0;
    tids90ub_context_t* pCtxt = (tids90ub_context_t*)ctxt;
    tids90ub_sensor_info_t* pSensor = &pCtxt->sensors[port];
    struct camera_i2c_reg_array read_reg[] = {{0, 0, 0}};

    /*read chip id*/
    ti953_pattern_gen_reg_setting.reg_array = read_reg;
    ti953_pattern_gen_reg_setting.size = STD_ARRAY_SIZE(read_reg);

    ti953_pattern_gen_reg_setting.reg_array[0].delay = 0;
    ti953_pattern_gen_reg_setting.reg_array[0].reg_data = 0;
    ti953_pattern_gen_reg_setting.reg_array[0].reg_addr = 0;

    if ((rc = pCtxt->platform_fcn_tbl.i2c_slave_read(
            pCtxt->ctrl,
            pSensor->serializer_alias,
            &ti953_pattern_gen_reg_setting))) {
        SERR("ti953 SER (0x%x) unable to read ID", pSensor->serializer_alias);
        rc = 0;
        //@TODO return -1;
    }

    SWARN("Detected ti953 Ser 0x%x", read_reg[0].reg_data);

    pSensor->state = TIDS90UB_SENSOR_STATE_DETECTED;

    return rc;
}

static int ti953_pattern_gen_get_port_cfg(tids90ub_context_t* ctxt, uint32 port, tids90ub_port_cfg_t* p_cfg)
{
    (void)ctxt;

    p_cfg->mode = ti953_pattern_gen_output_mode;
    p_cfg->mode.channel_info.vc = port;

    p_cfg->deser_config = ti953_pattern_gen_tids90ub_init;
    p_cfg->deser_config_size = STD_ARRAY_SIZE(ti953_pattern_gen_tids90ub_init);

    return 0;
}

static int ti953_pattern_gen_init_port(tids90ub_context_t* ctxt, uint32 port)
{
    tids90ub_context_t* pCtxt = ctxt;
    tids90ub_sensor_info_t* pSensor = &pCtxt->sensors[port];
    int rc = 0;

    if (TIDS90UB_SENSOR_STATE_DETECTED == pSensor->state)
    {
#if 0 //@todo
        ti953_pattern_gen_reg_setting.reg_array = ti953_pattern_gen_init;
        ti953_pattern_gen_reg_setting.size = STD_ARRAY_SIZE(ti953_pattern_gen_init);
        rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(
                    pCtxt->ctrl,
                    pSensor->serializer_alias, &ti953_pattern_gen_reg_setting);
        if (rc)
        {
            SERR("Failed to init camera serializer(0x%x)", pSensor->serializer_alias);
            return -1;
        }
#endif
        pSensor->state = TIDS90UB_SENSOR_STATE_INITIALIZED;
    }
    else
    {
        SERR("ti953 %d init in wrong state %d", port, pSensor->state);
        rc = -1;
    }

    return rc;
}

static int ti953_pattern_gen_start_port(tids90ub_context_t* ctxt, uint32 port)
{
    tids90ub_context_t* pCtxt = ctxt;
    tids90ub_sensor_info_t* pSensor = &pCtxt->sensors[port];
    int rc = 0;

    if (TIDS90UB_SENSOR_STATE_INITIALIZED == pSensor->state)
    {
        SHIGH("starting serializer");
#if 0 //@todo
        ti953_pattern_gen_reg_setting.reg_array = ti953_pattern_gen_start;
        ti953_pattern_gen_reg_setting.size = STD_ARRAY_SIZE(ti953_pattern_gen_start);
        rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(
            pCtxt->ctrl,
            pSensor->serializer_alias,
            &ti953_pattern_gen_reg_setting);
        if (rc)
        {
            SERR("serializer 0x%x failed to start", pSensor->serializer_alias);
        }
#endif
    }
    else
    {
        SERR("ar0231 %d start in wrong state %d", port, pSensor->state);
        rc = -1;
    }

    return rc;
}

static int ti953_pattern_gen_stop_port(tids90ub_context_t* ctxt, uint32 port)
{
    tids90ub_context_t* pCtxt = ctxt;
    tids90ub_sensor_info_t* pSensor = &pCtxt->sensors[port];
    int rc = 0;

    if (TIDS90UB_SENSOR_STATE_STREAMING == pSensor->state)
    {
#if 0 //@todo
        ti953_pattern_gen_reg_setting.reg_array = ti953_pattern_gen_stop;
        ti953_pattern_gen_reg_setting.size = STD_ARRAY_SIZE(ti953_pattern_gen_stop);
        if ((rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(
            pCtxt->ctrl,
            pSensor->serializer_alias,
            &ti953_pattern_gen_reg_setting)))
        {
            SERR("Failed to stop serializer(0x%x)", pSensor->serializer_alias);
        }
#endif
    }
    else
    {
        SERR("ar0231 %d stop in wrong state %d", port, pSensor->state);
        rc = -1;
    }

    return rc;
}

static int ti953_pattern_gen_apply_exposure(tids90ub_context_t* ctxt, uint32 port, sensor_exposure_info_t* exposure_info)
{
    int rc = 0;

    CAM_UNUSED(ctxt);
    CAM_UNUSED(port);
    CAM_UNUSED(exposure_info);

    return rc;
}

static int ti953_pattern_gen_apply_hdr_exposure(tids90ub_context_t* ctxt, uint32 port, qcarcam_hdr_exposure_config_t* hdr_exposure)
{
    int rc = 0;

    CAM_UNUSED(ctxt);
    CAM_UNUSED(port);
    CAM_UNUSED(hdr_exposure);

    return rc;
}
