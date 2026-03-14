/**
 * @file imx_gw5200.c
 *
 * Copyright (c) 2019-2020 Qualcomm Technologies, Inc.
 * All Rights Reserved.
 * Confidential and Proprietary - Qualcomm Technologies, Inc.
 */

#include "imx_gw5200.h"

#define INIT_DESER \
{ \
    { 0x5B, 0x30, _tids90ub_delay_}, \
    { 0x5d, SENSOR_DEFAULT_ADDR, _tids90ub_delay_ }, \
}

#define MODESEL_imx_gw5200_951 \
{ \
    { 0x03, 0x50, _imx_gw5200_delay_}, \
}

#define BC_GPIO0_EN \
{ \
    { 0x0E, 0x10, _imx_gw5200_delay_}, \
    { 0x0D, 0x10, _imx_gw5200_delay_}, \
}

#define INIT_imx_gw5200 {}
#define START_imx_gw5200 {}
#define STOP_imx_gw5200 {}

static struct camera_i2c_reg_array imx_gw5200_tids90ub_init[] = INIT_DESER;

static struct camera_i2c_reg_array imx_gw5200_mode_sel[] = MODESEL_imx_gw5200_951;
static struct camera_i2c_reg_array imx_gw5200_set_fsync[] = BC_GPIO0_EN;

#if 0 //@todo
static struct camera_i2c_reg_array imx_gw5200_init[] = INIT_imx_gw5200;
static struct camera_i2c_reg_array imx_gw5200_start[] = START_imx_gw5200;
static struct camera_i2c_reg_array imx_gw5200_stop[] = STOP_imx_gw5200;
#endif

static img_src_channel_info_t imx_gw5200_channel_info[TIDS90UB_PORT_MAX] =
{
    {.vc = VC0, .dt = SENSOR_DT, .cid = CID_VC0},
    {.vc = VC1, .dt = SENSOR_DT, .cid = CID_VC1},
    {.vc = VC2, .dt = SENSOR_DT, .cid = CID_VC2},
    {.vc = VC3, .dt = SENSOR_DT, .cid = CID_VC3}
};

static img_src_mode_t imx424_gw5200_ti953_output_mode[IMX424_GW5200_TI953_MODE_MAX] =
{
  [IMX424_GW5200_TI953_MODE_2MP] =
  {
      .fmt = SENSOR_FORMAT,
      .res = {.width = IMX424_2MP_SENSOR_WIDTH, .height = IMX424_2MP_SENSOR_HEIGHT, .fps = 30.0f},
  },
  [IMX424_GW5200_TI953_MODE_7_2MP] =
  {
      .fmt = SENSOR_FORMAT,
      .res = {.width = IMX424_7_4MP_SENSOR_WIDTH, .height = IMX424_7_4MP_SENSOR_WIDTH, .fps = 30.0f},
  },
};

static img_src_mode_t imx490_gw5200_ti953_output_mode =
{
  .fmt = SENSOR_FORMAT,
  .res = {.width = IMX490_5MP_SENSOR_WIDTH, .height = IMX490_5MP_SENSOR_HEIGHT, .fps = 30.0f},
};

static img_src_mode_t imx424_gw5200_ti951_output_mode[IMX424_GW5200_TI951_MODE_MAX] =
{
    [IMX424_GW5200_TI951_MODE_4MP] =
    {
        .fmt = SENSOR_FORMAT,
        .res = {.width = IMX424_4MP_SENSOR_WIDTH, .height = IMX424_4MP_SENSOR_HEIGHT, .fps = 30.0f},
    },
    [IMX424_GW5200_TI951_MODE_1_7MP] =
    {
        .fmt = SENSOR_FORMAT,
        .res = {.width = IMX424_1_7MP_SENSOR_WIDTH, .height = IMX424_1_7MP_SENSOR_HEIGHT, .fps = 30.0f},
    },
    [IMX424_GW5200_TI951_MODE_7_4MP] =
    {
        .fmt = SENSOR_FORMAT,
        .res = {.width = IMX424_7_4MP_SENSOR_WIDTH, .height = IMX424_7_4MP_SENSOR_HEIGHT, .fps = 30.0f},
    },
};

static img_src_mode_t imx424_gw5200_ti971_output_mode[IMX424_GW5200_TI971_MODE_MAX] =
{
    [IMX424_GW5200_TI971_MODE_2MP] =
    {
        .fmt = SENSOR_FORMAT,
        .res = {.width = IMX424_2MP_SENSOR_WIDTH, .height = IMX424_2MP_SENSOR_HEIGHT, .fps = 30.0f},
    },
    [IMX424_GW5200_TI971_MODE_4MP] =
    {
        .fmt = SENSOR_FORMAT,
        .res = {.width = IMX424_4MP_SENSOR_WIDTH, .height = IMX424_4MP_SENSOR_HEIGHT, .fps = 30.0f},
    },
    [IMX424_GW5200_TI971_MODE_7_4MP] =
    {
        .fmt = SENSOR_FORMAT,
        .res = {.width = IMX424_7_4MP_SENSOR_WIDTH, .height = IMX424_7_4MP_SENSOR_HEIGHT, .fps = 30.0f},
    },
};

static int imx_gw5200_detect(tids90ub_context_t* ctxt, uint32 port);
static int imx_gw5200_get_port_cfg(tids90ub_context_t* ctxt, uint32 port, tids90ub_port_cfg_t* p_cfg);
static int imx_gw5200_init_port(tids90ub_context_t* ctxt, uint32 port);
static int imx_gw5200_start_port(tids90ub_context_t* ctxt, uint32 port);
static int imx_gw5200_stop_port(tids90ub_context_t* ctxt, uint32 port);
static int imx_gw5200_set_port_fsync(tids90ub_context_t* ctxt, uint32 port);
static int imx_gw5200_set_port_fwdchannel_mode(tids90ub_context_t* ctxt, uint32 port);
static int imx_gw5200_apply_exposure(tids90ub_context_t* ctxt, uint32 port, sensor_exposure_info_t* exposure_info);
static int imx_gw5200_apply_hdr_exposure(tids90ub_context_t* ctxt, uint32 port, qcarcam_hdr_exposure_config_t* hdr_exposure);

static tids90ub_sensor_t imx_gw5200_info = {
    .detect = imx_gw5200_detect,
    .get_port_cfg = imx_gw5200_get_port_cfg,

    .init_port = imx_gw5200_init_port,
    .start_port = imx_gw5200_start_port,
    .stop_port = imx_gw5200_stop_port,
    .set_port_fsync = imx_gw5200_set_port_fsync,
    .set_port_fwdchannel_mode = imx_gw5200_set_port_fwdchannel_mode,
    .apply_exposure = imx_gw5200_apply_exposure,
    .apply_hdr_exposure = imx_gw5200_apply_hdr_exposure
};


static struct camera_i2c_reg_setting imx_gw5200_reg_setting =
{
    .reg_array = NULL,
    .size = 0,
    .addr_type = CAMERA_I2C_BYTE_ADDR,
    .data_type = CAMERA_I2C_BYTE_DATA,
};

tids90ub_sensor_t* imx_gw5200_get_sensor_info(void)
{
    return &imx_gw5200_info;
}

static int imx_gw5200_detect(tids90ub_context_t* ctxt, uint32 port)
{
    int rc = 0;
    tids90ub_context_t* pCtxt = (tids90ub_context_t*)ctxt;
    tids90ub_sensor_info_t* pSensor = &pCtxt->sensors[port];
    struct camera_i2c_reg_array read_reg[] = {{0, 0, 0}};

    /*read chip id*/
    imx_gw5200_reg_setting.reg_array = read_reg;
    imx_gw5200_reg_setting.size = STD_ARRAY_SIZE(read_reg);

    imx_gw5200_reg_setting.reg_array[0].delay = 0;
    imx_gw5200_reg_setting.reg_array[0].reg_data = 0;
    imx_gw5200_reg_setting.reg_array[0].reg_addr = 0;
    if ((rc = pCtxt->platform_fcn_tbl.i2c_slave_read(
            pCtxt->ctrl,
            pSensor->serializer_alias,
            &imx_gw5200_reg_setting))) {
        SERR("IMX SER (0x%x) unable to read ID", pSensor->serializer_alias);
        rc = 0;
        //@TODO return -1;
    }

#if 0
    imx_gw5200_reg_setting.reg_array[0].reg_addr = SLAVE_IDENT_PID_REG;
    if ((rc = pCtxt->platform_fcn_tbl.i2c_slave_read(
            pCtxt->ctrl,
            pSensor->sensor_alias,
            &imx_gw5200_reg_setting))) {
        SERR("IMX424 (0x%x) unable to read ID", pSensor->sensor_alias);
        return -1;
    }

    if (SLAVE_IDENT_PID_ID != imx_gw5200_reg_setting.reg_array[0].reg_data)
    {
        SERR("IMX424(0x%x) read back incorrect ID 0x%x. Expecting 0x%x.",
                pSensor->sensor_alias,
                imx_gw5200_reg_setting.reg_array[0].reg_data,
                SLAVE_IDENT_PID_ID);
        return -1;
    }
#endif
    SWARN("Detected IMX Ser 0x%x", read_reg[0].reg_data);

    pSensor->state = TIDS90UB_SENSOR_STATE_DETECTED;

    return rc;
}

static int imx_gw5200_get_port_cfg(tids90ub_context_t* ctxt, uint32 port, tids90ub_port_cfg_t* p_cfg)
{
    (void)ctxt;

    switch (p_cfg->sensor_id)
    {
    case TIDS90UB_SENSOR_ID_IMX424_GW5200_TI953:
        if (ctxt->config.sensors[port].sensor_mode < IMX424_GW5200_TI953_MODE_MAX)
        {
            p_cfg->mode = imx424_gw5200_ti953_output_mode[ctxt->config.sensors[port].sensor_mode];
        }
        break;
    case TIDS90UB_SENSOR_ID_IMX490_GW5200_TI953:
        p_cfg->mode = imx490_gw5200_ti953_output_mode;
        break;
    case TIDS90UB_SENSOR_ID_IMX424_GW5200_TI951:
        if (ctxt->config.sensors[port].sensor_mode < IMX424_GW5200_TI951_MODE_MAX)
        {
            p_cfg->mode = imx424_gw5200_ti951_output_mode[ctxt->config.sensors[port].sensor_mode];
        }
        break;
    case TIDS90UB_SENSOR_ID_IMX424_GW5200_TI971:
        if (ctxt->config.sensors[port].sensor_mode < IMX424_GW5200_TI971_MODE_MAX)
        {
            p_cfg->mode = imx424_gw5200_ti971_output_mode[ctxt->config.sensors[port].sensor_mode];
        }
        break;
    default:
        p_cfg->mode = imx424_gw5200_ti953_output_mode[IMX424_GW5200_TI953_MODE_DEFAULT];
        break;
    }

    p_cfg->mode.channel_info = imx_gw5200_channel_info[port];

    p_cfg->deser_config = imx_gw5200_tids90ub_init;
    p_cfg->deser_config_size = STD_ARRAY_SIZE(imx_gw5200_tids90ub_init);

    return 0;
}

static int imx_gw5200_init_port(tids90ub_context_t* ctxt, uint32 port)
{
    tids90ub_context_t* pCtxt = ctxt;
    tids90ub_sensor_info_t* pSensor = &pCtxt->sensors[port];
    int rc = 0;

    if (TIDS90UB_SENSOR_STATE_DETECTED == pSensor->state)
    {
#if 0 //@todo
        imx_gw5200_reg_setting.reg_array = imx_gw5200_init;
        imx_gw5200_reg_setting.size = STD_ARRAY_SIZE(imx_gw5200_init);
        rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(
                    pCtxt->ctrl,
                    pSensor->serializer_alias, &imx_gw5200_reg_setting);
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
        SERR("IMX %d init in wrong state %d", port, pSensor->state);
        rc = -1;
    }

    return rc;
}

static int imx_gw5200_start_port(tids90ub_context_t* ctxt, uint32 port)
{
    tids90ub_context_t* pCtxt = ctxt;
    tids90ub_sensor_info_t* pSensor = &pCtxt->sensors[port];
    int rc = 0;

    if (TIDS90UB_SENSOR_STATE_INITIALIZED == pSensor->state)
    {
        SHIGH("starting serializer");
#if 0 //@todo
        imx_gw5200_reg_setting.reg_array = imx_gw5200_start;
        imx_gw5200_reg_setting.size = STD_ARRAY_SIZE(imx_gw5200_start);
        rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(
            pCtxt->ctrl,
            pSensor->serializer_alias,
            &imx_gw5200_reg_setting);
        if (rc)
        {
            SERR("serializer 0x%x failed to start", pSensor->serializer_alias);
        }
#endif
    }
    else
    {
        SERR("IMX %d start in wrong state %d", port, pSensor->state);
        rc = -1;
    }

    return rc;
}

static int imx_gw5200_stop_port(tids90ub_context_t* ctxt, uint32 port)
{
    tids90ub_context_t* pCtxt = ctxt;
    tids90ub_sensor_info_t* pSensor = &pCtxt->sensors[port];
    int rc = 0;

    if (TIDS90UB_SENSOR_STATE_STREAMING == pSensor->state)
    {
#if 0 //@todo
        imx_gw5200_reg_setting.reg_array = imx_gw5200_stop;
        imx_gw5200_reg_setting.size = STD_ARRAY_SIZE(imx_gw5200_stop);
        if ((rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(
            pCtxt->ctrl,
            pSensor->serializer_alias,
            &imx_gw5200_reg_setting)))
        {
            SERR("Failed to stop serializer(0x%x)", pSensor->serializer_alias);
        }
#endif
    }
    else
    {
        SERR("IMX %d stop in wrong state %d", port, pSensor->state);
        rc = -1;
    }

    return rc;
}

static int imx_gw5200_set_port_fsync(tids90ub_context_t* ctxt, uint32 port)
{
    tids90ub_context_t* pCtxt = ctxt;
    tids90ub_sensor_info_t* pSensor = &pCtxt->sensors[port];
    int rc = 0;

    if (TIDS90UB_SENSOR_STATE_DETECTED == pSensor->state)
    {
        imx_gw5200_reg_setting.reg_array = imx_gw5200_set_fsync;
        imx_gw5200_reg_setting.size = STD_ARRAY_SIZE(imx_gw5200_set_fsync);
        rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(
            pCtxt->ctrl,
            pSensor->serializer_alias,
            &imx_gw5200_reg_setting);
        if (rc)
        {
            SERR("Failed to set fsync for serializer 0x%x", pSensor->serializer_alias);
        }
    }
    else
    {
        SERR("IMX %d set_port_fsync in wrong state %d", port, pSensor->state);
        rc = -1;
    }

    return rc;
}

static int imx_gw5200_set_port_fwdchannel_mode(tids90ub_context_t* ctxt, uint32 port)
{
    tids90ub_context_t* pCtxt = ctxt;
    tids90ub_sensor_info_t* pSensor = &pCtxt->sensors[port];
    int rc = 0;

    if(pSensor->port_cfg.sensor_id == TIDS90UB_SENSOR_ID_IMX424_GW5200_TI951)
    {
        imx_gw5200_reg_setting.reg_array = imx_gw5200_mode_sel;
        imx_gw5200_reg_setting.size = STD_ARRAY_SIZE(imx_gw5200_mode_sel);
        rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(
            pCtxt->ctrl,
            SENSOR_DEFAULT_ADDR,
            &imx_gw5200_reg_setting);
        if (rc)
        {
            SERR("Failed to set fwdchannel mode for serializer 0x%x", SENSOR_DEFAULT_ADDR);
        }
    }

    return rc;
}

static int imx_gw5200_apply_exposure(tids90ub_context_t* ctxt, uint32 port, sensor_exposure_info_t* exposure_info)
{
    int rc = 0;

    CAM_UNUSED(ctxt);
    CAM_UNUSED(port);
    CAM_UNUSED(exposure_info);

    return rc;
}

static int imx_gw5200_apply_hdr_exposure(tids90ub_context_t* ctxt, uint32 port, qcarcam_hdr_exposure_config_t* hdr_exposure)
{
    int rc = 0;

    CAM_UNUSED(ctxt);
    CAM_UNUSED(port);
    CAM_UNUSED(hdr_exposure);

    return rc;
}
