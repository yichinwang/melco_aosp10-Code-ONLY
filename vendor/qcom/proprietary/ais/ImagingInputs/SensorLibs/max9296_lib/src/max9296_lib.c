/**
 * @file max9296_lib.c
 * Copyright (c) 2017-2020 Qualcomm Technologies, Inc.
 * All Rights Reserved.
 * Confidential and Proprietary - Qualcomm Technologies, Inc.
 */

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <fcntl.h>
#include <time.h>

#include <ctype.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <stdbool.h>
#include <unistd.h>
#include <time.h>
#include <errno.h>
#include <pthread.h>
#include <sys/system_properties.h>

#include "CameraSensorDeviceInterface.h"
#include "CameraEventLog.h"
#include "max9296_lib.h"

#include "ar0231.h"
#include "ar0231_ext_isp.h"
#include "ar0820.h"
#include "ar0234_ext_fpga.h"


#define MAX9296_INTR_SETTLE_SLEEP 100 //100ms for now

static int max9296_sensor_close_lib(void* ctxt);
static int max9296_sensor_power_suspend(void* ctxt, CameraPowerEventType powerEventId);
static int max9296_sensor_power_resume(void* ctxt, CameraPowerEventType powerEventId);
static int max9296_sensor_detect_device(void* ctxt);
static int max9296_sensor_detect_device_channels(void* ctxt);
static int max9296_sensor_init_setting(void* ctxt);
static int max9296_sensor_set_channel_mode(void* ctxt, unsigned int src_id_mask, unsigned int mode);
static int max9296_sensor_start_stream(void* ctxt, unsigned int src_id_mask);
static int max9296_sensor_stop_stream(void* ctxt, unsigned int src_id_mask);
static int max9296_sensor_set_platform_func_table(void* ctxt, sensor_platform_func_table_t* table);
static int max9296_calculate_exposure(void* ctxt, unsigned int src_id, sensor_exposure_info_t* exposure_info);
static int max9296_sensor_exposure_config(void* ctxt, unsigned int src_id, sensor_exposure_info_t* exposure_info);
static int max9296_sensor_hdr_exposure_config(void* ctxt, unsigned int src_id, qcarcam_hdr_exposure_config_t* hdr_exposure);
static int max9296_sensor_gamma_config(void* ctxt, unsigned int src_id, qcarcam_gamma_config_t* gamma);
static int max9296_sensor_s_param(void* ctxt, qcarcam_param_t id, unsigned int src_id, void* param);
static int max9296_sensor_g_param(void* ctxt, qcarcam_param_t id, unsigned int src_id, void* param);


#ifdef MAX9296_ENABLE_INTR_HANDLER
static int max9296_intr_read_global_error(void* ctxt, bool* err_flag);
static int max9296_intr_clear_cnt(void* ctxt);
static int max9296_intr_read_status(void* ctxt, unsigned short* intr_link_src);
static void max9296_intr_handler(void* data);
#endif
static int max9296_sensor_enter_sleep(void* ctxt);
static int max9296_sensor_wake_up(void* ctxt);

static sensor_lib_t sensor_lib_ptr =
{
  .sensor_slave_info =
  {
      .sensor_name = SENSOR_MODEL,
      .slave_addr = MSM_DES_0_SLAVEADDR,
      .i2c_freq_mode = SENSOR_I2C_MODE_CUSTOM,
      .addr_type = CAMERA_I2C_WORD_ADDR,
      .data_type = CAMERA_I2C_BYTE_DATA,
      .sensor_id_info =
      {
        .sensor_id_reg_addr = 0x00,
        .sensor_id = MSM_DES_0_SLAVEADDR,
        .sensor_id_mask = 0xff00,
      },
      .power_setting_array =
      {
        .power_up_setting_a =
        {
          {
            .seq_type = CAMERA_POW_SEQ_VREG,
            .seq_val = CAMERA_VDIG,
            .config_val = 0,
            .delay = 0,
          },
          {
            .seq_type = CAMERA_POW_SEQ_GPIO,
            .seq_val = CAMERA_GPIO_RESET,
            .config_val = GPIO_OUT_LOW,
            .delay = 1,
          },
          {
            .seq_type = CAMERA_POW_SEQ_GPIO,
            .seq_val = CAMERA_GPIO_RESET,
            .config_val = GPIO_OUT_HIGH,
            .delay = 20,
          },
        },
        .size_up = 3,
        .power_down_setting_a =
        {
          {
            .seq_type = CAMERA_POW_SEQ_GPIO,
            .seq_val = CAMERA_GPIO_RESET,
            .config_val = GPIO_OUT_LOW,
            .delay = 1,
          },
          {
            .seq_type = CAMERA_POW_SEQ_VREG,
            .seq_val = CAMERA_VDIG,
            .config_val = 0,
            .delay = 0,
          },
        },
        .size_down = 2,
      },
      .is_init_params_valid = 1,
  },
  .csi_params =
  {
    .lane_cnt = 4,
    .settle_cnt = 0xE,
    .lane_mask = 0x1F,
    .combo_mode = 0,
    .is_csi_3phase = 0,
  },
  .sensor_close_lib = max9296_sensor_close_lib,
  .exposure_func_table =
  {
    .sensor_calculate_exposure = &max9296_calculate_exposure,
    .sensor_exposure_config = &max9296_sensor_exposure_config,
    .sensor_hdr_exposure_config = &max9296_sensor_hdr_exposure_config,
  },
  .sensor_capability = (1 << SENSOR_CAPABILITY_EXPOSURE_CONFIG | 1 << SENSOR_CAPABILITY_GAMMA_CONFIG |
                          1 << SENSOR_CAPABILITY_VENDOR_PARAM),
  .sensor_custom_func =
  {
    .sensor_set_platform_func_table = &max9296_sensor_set_platform_func_table,
    .sensor_power_suspend = max9296_sensor_power_suspend,
    .sensor_power_resume = max9296_sensor_power_resume,
    .sensor_detect_device = &max9296_sensor_detect_device,
    .sensor_detect_device_channels = &max9296_sensor_detect_device_channels,
    .sensor_init_setting = &max9296_sensor_init_setting,
    .sensor_set_channel_mode = &max9296_sensor_set_channel_mode,
    .sensor_start_stream = &max9296_sensor_start_stream,
    .sensor_stop_stream = &max9296_sensor_stop_stream,
    .sensor_s_param = &max9296_sensor_s_param,
    .sensor_g_param = &max9296_sensor_g_param,
  },
  .use_sensor_custom_func = TRUE,
};

#ifdef MAX9296_DEFAULT_BAYER
static max9296_topology_config_t default_config =
{
    .boardType = CAMERA_HW_BOARD_ADPAIR_V2_PL195,
    .opMode = MAXIM_OP_MODE_DEFAULT,
    .num_of_cameras = 1,
    .sensors = {
        { .id = MAXIM_SENSOR_ID_AR0231, .mode = 0 }
    },
    .powersave_mode = CAMERA_POWERSAVE_MODE_NONE,
};
#else
static max9296_topology_config_t default_config =
{
    .boardType = CAMERA_HW_BOARD_ADPAIR_V2_PL195,
    .opMode = MAXIM_OP_MODE_DEFAULT,
    .num_of_cameras = 2,
    .sensors = {
        { .id = MAXIM_SENSOR_ID_AR0231_EXT_ISP, .mode = 0 },
        { .id = MAXIM_SENSOR_ID_AR0231_EXT_ISP, .mode = 0 },
    },
    .powersave_mode = CAMERA_POWERSAVE_MODE_NONE,
};
#endif

static max9296_sensor_info_t max9296_sensors_init_table[] =
{
  {
      .state = SENSOR_STATE_INVALID,
      .serializer_alias = MSM_DES_0_ALIAS_ADDR_CAM_SER_0,
      .sensor_alias = MSM_DES_0_ALIAS_ADDR_CAM_SNSR_0,
  },
  {
      .state = SENSOR_STATE_INVALID,
      .serializer_alias = MSM_DES_0_ALIAS_ADDR_CAM_SER_1,
      .sensor_alias = MSM_DES_0_ALIAS_ADDR_CAM_SNSR_1,
  },
};

static struct camera_i2c_reg_array max9296_mode_split_receiver[] = CAM_DES_INIT_SPLITTER_MODE_RECEIVER;
static struct camera_i2c_reg_array max9296_mode_split_sender[] = CAM_DES_INIT_SPLITTER_MODE_SENDER;
static struct camera_i2c_reg_array max9296_mode_link_receiver[] = CAM_DES_INIT_LINK_MODE_RECEIVER;
static struct camera_i2c_reg_array max9296_start_reg_array[] = CAM_DES_START;
static struct camera_i2c_reg_array max9296_stop_reg_array[] = CAM_DES_STOP;
static struct camera_i2c_reg_array max9296_reg_array_disable_reverse[] = CAM_DES_DISABLE_I2C_REVERSE;
#ifdef MAX9296_ENABLE_INTR_HANDLER
static struct camera_i2c_reg_array max9296_intr_enable_array[] = CAM_DES_INTR_INIT;
static struct camera_i2c_reg_array max9296_intr_disable_array[] = CAM_DES_INTR_DEINIT;
static struct camera_i2c_reg_array max9296_intr_read_clear_array[] = CAM_DES_INTR_READ_CLEAR;
#endif
static struct camera_i2c_reg_array io_expander_array[] = IO_EXPANDER_READ;

/**
 * UTILITY MACROS
 */

/*Adds I2C command to i2c reg array*/
#define ADD_I2C_REG_ARRAY(_a_, _size_, _addr_, _val_, _delay_) \
do { \
    _a_[_size_].reg_addr = _addr_; \
    _a_[_size_].reg_data = _val_; \
    _a_[_size_].delay = _delay_; \
    _size_++; \
} while(0)

static struct camera_i2c_reg_setting io_expander_reg_setting =
{
    .reg_array = NULL,
    .size = 0,
    .addr_type = CAMERA_I2C_BYTE_ADDR,
    .data_type = CAMERA_I2C_BYTE_DATA,
};

static int max9296_set_default(max9296_context_t * pCtxt, const sensor_open_lib_t* device_info)
{
    pCtxt->max9296_config = default_config;

    if (MAXIM_DESER_ID_DEFAULT != device_info->config->type)
    {
        int i;

        pCtxt->max9296_config.boardType = device_info->boardType;
        pCtxt->max9296_config.opMode = device_info->config->opMode;
        pCtxt->max9296_config.powersave_mode = device_info->config->powerSaveMode;
        pCtxt->max9296_config.num_of_cameras = STD_MIN(device_info->config->numSensors, MAXIM_LINK_MAX);
        for(i = 0; i < pCtxt->max9296_config.num_of_cameras; i++)
        {
            pCtxt->max9296_config.sensors[i].id = device_info->config->sensors[i].type;
            pCtxt->max9296_config.sensors[i].mode = device_info->config->sensors[i].snsrModeId;
        }
    }

    memcpy(&pCtxt->max9296_sensors, max9296_sensors_init_table, sizeof(pCtxt->max9296_sensors));

    /*default to dev id 0*/
    switch (pCtxt->subdev_id)
    {
    case 1:
    case 3:
        pCtxt->slave_addr = MSM_DES_1_SLAVEADDR;
        pCtxt->max9296_sensors[0].serializer_alias = MSM_DES_1_ALIAS_ADDR_CAM_SER_0;
        pCtxt->max9296_sensors[1].serializer_alias = MSM_DES_1_ALIAS_ADDR_CAM_SER_1;
        pCtxt->max9296_sensors[0].sensor_alias = MSM_DES_1_ALIAS_ADDR_CAM_SNSR_0;
        pCtxt->max9296_sensors[1].sensor_alias = MSM_DES_1_ALIAS_ADDR_CAM_SNSR_1;
        break;
    default:
        pCtxt->slave_addr = MSM_DES_0_SLAVEADDR;
        break;
    }

    return 0;
}

/**
 * FUNCTION: sensor_open_lib
 *
 * DESCRIPTION: Open sensor library and returns data pointer
 **/
static void* max9296_sensor_open_lib(void* ctrl, void* arg)
{
    max9296_context_t* pCtxt = CameraAllocate(CAMERA_ALLOCATE_ID_SENSOR_DRIVER_CTXT, sizeof(max9296_context_t));

    SHIGH("max9296_sensor_open_lib()");

    if (pCtxt)
    {
        CameraResult rc;
        unsigned int i = 0;
        sensor_open_lib_t* device_info = (sensor_open_lib_t*)arg;

        memset(pCtxt, 0x0, sizeof(*pCtxt));

        pCtxt->subdev_id = device_info->config->subdevId;

        rc = CameraCreateMutex(&pCtxt->mutex);
        if (rc)
        {
            CameraFree(CAMERA_ALLOCATE_ID_SENSOR_DRIVER_CTXT, pCtxt);
            return NULL;
        }

        memcpy(&pCtxt->sensor_lib, &sensor_lib_ptr, sizeof(pCtxt->sensor_lib));

        pCtxt->ctrl = ctrl;
        pCtxt->sensor_lib.sensor_slave_info.camera_id = device_info->cameraId;
        pCtxt->state = MAX9296_STATE_INVALID;

        pCtxt->max9296_reg_setting.addr_type = CAMERA_I2C_WORD_ADDR;
        pCtxt->max9296_reg_setting.data_type = CAMERA_I2C_BYTE_DATA;

        max9296_set_default(pCtxt, device_info);

        SHIGH("board_type = %d, powersave_mode = %d",
                pCtxt->max9296_config.boardType, pCtxt->max9296_config.powersave_mode);

        pCtxt->num_supported_sensors = STD_MIN(pCtxt->max9296_config.num_of_cameras, MAXIM_LINK_MAX);

        if (pCtxt->subdev_id == 0)
            pCtxt->num_supported_sensors = 1;

        for (i = 0; i < pCtxt->num_supported_sensors; i++)
        {
            pCtxt->max9296_sensors[i].state = SENSOR_STATE_INVALID;
            pCtxt->max9296_sensors[i].signal_status = INTR_SIGNAL_STATUS_NONE;
        }

        pCtxt->sensor_lib.sensor_slave_info.sensor_id_info.sensor_id = pCtxt->slave_addr;

    }

    return pCtxt;
}

/**
 * FUNCTION: max9296_sensor_close_lib
 *
 * DESCRIPTION: Closes sensor library
 **/
static int max9296_sensor_close_lib(void* ctxt)
{
    max9296_context_t* pCtxt = (max9296_context_t*)ctxt;
    int i;

    for (i = 0; i < MAXIM_LINK_MAX; i++)
    {
        if (pCtxt->max9296_sensors[i].pSensorCtxt)
            CameraFree(CAMERA_ALLOCATE_ID_SENSOR_DRIVER_CTXT, pCtxt->max9296_sensors[i].pSensorCtxt);
    }

    CameraDestroyMutex(pCtxt->mutex);
    CameraFree(CAMERA_ALLOCATE_ID_SENSOR_DRIVER_CTXT, pCtxt);

    return 0;
}

static unsigned int max9296_get_bpp_from_dt(uint32 dt)
{
    switch(dt)
    {
    case 0:
        return 8;
    case CSI_DT_RAW8:
        return 8;
    case CSI_DT_RAW10:
        return 10;
    case CSI_DT_RAW12:
        return 12;
    case CSI_DT_RAW14:
        return 14;
    case CSI_DT_RAW16:
        return 16;
    case CSI_DT_RAW20:
        return 20;
    default:
        SERR("get bpp for dt 0x%x not implemented", dt);
        return 8;
    }
}

/**
 * FUNCTION: max9296_set_init_sequence
 *
 * DESCRIPTION: max9296_set_init_sequence
 **/
static int max9296_set_init_sequence(max9296_context_t* pCtxt)
{
    int rc = 0;

    SENSOR_HIGH("max9296_set_init_sequence()");

    if (pCtxt->max9296_config.opMode != MAXIM_OP_MODE_RECEIVER)
    {
        uint32 i = 0;
        if (pCtxt->num_supported_sensors > 1)
        {
            struct camera_i2c_reg_array write_regs[] = { {0x0010, 0x20, _max9296_delay_} };

            //Dual mode to program both cameras
            pCtxt->max9296_reg_setting.reg_array = write_regs;
            pCtxt->max9296_reg_setting.size = STD_ARRAY_SIZE(write_regs);
            pCtxt->max9296_reg_setting.reg_array[0].reg_data |= pCtxt->sensor_lib.src_id_enable_mask;

            if (!pCtxt->serdes_init_status)
            {
                rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(pCtxt->ctrl, pCtxt->slave_addr, &pCtxt->max9296_reg_setting);
                if (rc)
                {
                    SERR("Unable to set deserailzer 0x%x I2C Mode 0x%x. Fatal error!", pCtxt->slave_addr, pCtxt->sensor_lib.src_id_enable_mask);
                    return -1;
                }

                CameraMicroSleep(MAX9296_SELECT_LINK_DELAY);
            }

            SENSOR_WARN("Setting MAX9296 I2C to 0x%x", pCtxt->sensor_lib.src_id_enable_mask);
        }

        for (i = 0; i < pCtxt->num_supported_sensors; i++)
        {
            max9296_sensor_info_t* pSensor = &pCtxt->max9296_sensors[i];
            if (pCtxt->sensor_lib.src_id_enable_mask & (1 << i))
            {
                rc = pSensor->sensor->init_link(pCtxt, i);
            }
        }
    }
    else //MAXIM_OP_MODE_RECEIVER
    {
        //Set them to intialize as data is coming from another mizar and not actual cameras here
        if (2 == pCtxt->max9296_config.num_of_cameras)
        {
            pCtxt->max9296_reg_setting.reg_array = max9296_mode_split_receiver;
            pCtxt->max9296_reg_setting.size = STD_ARRAY_SIZE(max9296_mode_split_receiver);
            pCtxt->max9296_sensors[0].state = SENSOR_STATE_INITIALIZED;
            pCtxt->max9296_sensors[1].state = SENSOR_STATE_INITIALIZED;

            rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(
                           pCtxt->ctrl, pCtxt->slave_addr, &pCtxt->max9296_reg_setting);
            if (rc)
            {
                SERR("Failed to init de-serializer(0x%x)", pCtxt->slave_addr);
            }
        }
        else
        {
            pCtxt->max9296_reg_setting.reg_array = max9296_mode_link_receiver;
            pCtxt->max9296_reg_setting.size = STD_ARRAY_SIZE(max9296_mode_link_receiver);
            pCtxt->max9296_sensors[0].state = SENSOR_STATE_INITIALIZED;

            rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(
                           pCtxt->ctrl, pCtxt->slave_addr, &pCtxt->max9296_reg_setting);
            if (rc)
            {
                SERR("Failed to init de-serializer(0x%x)", pCtxt->slave_addr);
            }
        }
    }

#ifdef DEBUG_SINGLE_SENSOR
    pCtxt->max9296_reg_setting.reg_array = max9296_mode_split_sender;
    pCtxt->max9296_reg_setting.size = STD_ARRAY_SIZE(max9296_mode_split_sender);
    rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(
                   pCtxt->ctrl, pCtxt->slave_addr, &pCtxt->max9296_reg_setting);
    if (rc)
    {
        SERR("Failed to init de-serializer(0x%x)", pCtxt->slave_addr);
    }
#else
    {
        img_src_subchannel_t *pSubchannels = pCtxt->sensor_lib.subchannels;
        unsigned char val = 0;
        unsigned int seq_size = 0;
        unsigned int i = 0;

        val = 0x2 | (max9296_get_bpp_from_dt(pCtxt->pipelines[0].dt) << 3);
        ADD_I2C_REG_ARRAY(pCtxt->init_array, seq_size, 0x0313, val, _max9296_delay_);

        val = pCtxt->pipelines[0].dt | ((pCtxt->pipelines[1].dt & 0x30) << 2);
        ADD_I2C_REG_ARRAY(pCtxt->init_array, seq_size, 0x0316, val, _max9296_delay_);

        val = (pCtxt->pipelines[1].dt & 0x0F) | ((pCtxt->pipelines[2].dt & 0x3C) << 2);
        ADD_I2C_REG_ARRAY(pCtxt->init_array, seq_size, 0x0317, val, _max9296_delay_);

        val = (pCtxt->pipelines[2].dt & 0x03) | (pCtxt->pipelines[3].dt << 2);
        ADD_I2C_REG_ARRAY(pCtxt->init_array, seq_size, 0x0318, val, _max9296_delay_);

        val = max9296_get_bpp_from_dt(pCtxt->pipelines[1].dt) |
            ((max9296_get_bpp_from_dt(pCtxt->pipelines[2].dt) & 0x1C) << 3);
        ADD_I2C_REG_ARRAY(pCtxt->init_array, seq_size, 0x0319, val, _max9296_delay_);

        val = (max9296_get_bpp_from_dt(pCtxt->pipelines[2].dt) & 0x3) |
            (max9296_get_bpp_from_dt(pCtxt->pipelines[3].dt) << 2);
        ADD_I2C_REG_ARRAY(pCtxt->init_array, seq_size, 0x031A, val, _max9296_delay_);

        for (i = 0; i < pCtxt->sensor_lib.num_subchannels; i++)
        {
            uint32 stream_id = pSubchannels[i].src_id;
            uint32 vc = pSubchannels[i].modes[0].channel_info.vc;
            uint32 dt = pSubchannels[i].modes[0].channel_info.dt;

            ADD_I2C_REG_ARRAY(pCtxt->init_array, seq_size, 0x040D + (0x40*stream_id), dt, _max9296_delay_);
            ADD_I2C_REG_ARRAY(pCtxt->init_array, seq_size, 0x040E + (0x40*stream_id), ((vc << 6) | dt), _max9296_delay_);
        }

        /* default to mode split sender */
        memcpy(&pCtxt->init_array[seq_size],
            max9296_mode_split_sender,
            sizeof(max9296_mode_split_sender));

        seq_size += STD_ARRAY_SIZE(max9296_mode_split_sender);

        for (i = 0; i < seq_size; i++)
        {
            SLOW("%d - 0x%x, 0x%x, %d", i,
                pCtxt->init_array[i].reg_addr, pCtxt->init_array[i].reg_data, pCtxt->init_array[i].delay);
        }

        pCtxt->max9296_reg_setting.reg_array = pCtxt->init_array;
        pCtxt->max9296_reg_setting.size = seq_size;
        rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(
                       pCtxt->ctrl, pCtxt->slave_addr, &pCtxt->max9296_reg_setting);
        if (rc)
        {
            SERR("Failed to init de-serializer(0x%x)", pCtxt->slave_addr);
        }
    }
#endif /*DEBUG_SINGLE_SENSOR*/

    if (!rc)
    {
        pCtxt->state = MAX9296_STATE_INITIALIZED;
    }

    return rc;
}

static int max9296_sensor_enter_sleep(void* ctxt)
{
    max9296_context_t* pCtxt = (max9296_context_t*)ctxt;
    int32 rc = 0;

    SHIGH("enter");

    CameraLockMutex(pCtxt->mutex);
    struct camera_i2c_reg_array write_regs[] = {
                                                 {0x0010, 0x43, _max9296_delay_}, // reset_link = 1;
                                                 {0x000c, 0x0a, _max9296_delay_}, // wake up disable
                                                 {0x0010, 0x4b, _max9296_delay_}}; // sleep_mode = 1;
    pCtxt->max9296_reg_setting.reg_array = write_regs;
    pCtxt->max9296_reg_setting.size = STD_ARRAY_SIZE(write_regs);

    rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(pCtxt->ctrl, pCtxt->slave_addr, &pCtxt->max9296_reg_setting);
    if (rc)
    {
        SERR("Sleep failed, Unable to disable 0x%x I2C.", pCtxt->slave_addr);
        goto EXIT;
    }

EXIT:
    CameraUnlockMutex(pCtxt->mutex);
    return rc;
}

static int max9296_sensor_wake_up(void* ctxt)
{
    max9296_context_t* pCtxt = (max9296_context_t*)ctxt;
    struct camera_i2c_reg_array dummy_reg[] = {{0, 0, 0}};
    int32 i;
    int32 rc = 0;

    CameraLockMutex(pCtxt->mutex);
    //do dummy transaction
    for (i = 0; i < 3; i++)
    {
        pCtxt->max9296_reg_setting.reg_array = dummy_reg;
        pCtxt->max9296_reg_setting.size = STD_ARRAY_SIZE(dummy_reg);
        pCtxt->max9296_reg_setting.reg_array[0].reg_addr = 0x10;
        if ((pCtxt->platform_fcn_tbl.i2c_slave_read(pCtxt->ctrl, pCtxt->slave_addr,
                        &pCtxt->max9296_reg_setting)))
        {
            SENSOR_WARN("Dummy transfer to read from the MAX9296 De-serialzer 0x%x (0x%08x)",
                    pCtxt->slave_addr, pCtxt->sensor_lib.sensor_slave_info.camera_id);
        }
        else
        {
            break;
        }
        CameraSleep(5);
    }

    struct camera_i2c_reg_array write_regs[] = {{0x0010, 0x43, _max9296_delay_}, // reset_link = 0
                                                {0x0010, 3, _max9296_delay_},    // sleep_mode = 0
                                                {0x000c, 0x3a, _max9296_delay_}};// wake up enable
    pCtxt->max9296_reg_setting.reg_array = write_regs;
    pCtxt->max9296_reg_setting.size = STD_ARRAY_SIZE(write_regs);

    if ((rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(pCtxt->ctrl, pCtxt->slave_addr, &pCtxt->max9296_reg_setting)))
    {
        SERR("Unable to i2c_slave_write_array 0x%x I2C.", pCtxt->slave_addr);
        goto EXIT;
    }

    // check local lock state
    pCtxt->max9296_reg_setting.reg_array = dummy_reg;
    pCtxt->max9296_reg_setting.size = STD_ARRAY_SIZE(dummy_reg);
    pCtxt->max9296_reg_setting.reg_array[0].reg_addr = MSM_DES_CTRL3_REG_ADDR;
    for (i = 0; i< 50; i++)
    {
        if ((rc = pCtxt->platform_fcn_tbl.i2c_slave_read(pCtxt->ctrl, pCtxt->slave_addr,
                        &pCtxt->max9296_reg_setting)))
        {
            SERR("Failed to read de-serializer(0x%x) revision", pCtxt->slave_addr);
            goto EXIT;
        }
        if (pCtxt->max9296_reg_setting.reg_array[0].reg_data & 0x08)
        {
            SHIGH("break, success read serializer(0x%x), count=0x%x, reg[0x%x]= 0x%x", pCtxt->slave_addr, i,
                    pCtxt->max9296_reg_setting.reg_array[0].reg_addr, pCtxt->max9296_reg_setting.reg_array[0].reg_data);
            break;
        }
        CameraSleep(5);
    }

EXIT:
    CameraUnlockMutex(pCtxt->mutex);

    return rc;
}

#if 0
static void io_expander_log(void* ctxt)
{
    int rc;
    unsigned int slave_addr = IO_EXPANDER_ADDR;
    max9296_context_t* pCtxt = (max9296_context_t*)ctxt;
    int array_size = STD_ARRAY_SIZE(io_expander_array);
    for (int i = 0; i < array_size; i++)
    {
        io_expander_reg_setting.reg_array = &io_expander_array[i];
        io_expander_reg_setting.size = 1;
        if ((rc = pCtxt->platform_fcn_tbl.i2c_slave_read(pCtxt->ctrl, slave_addr,
                        &io_expander_reg_setting)))
        {
            SERR("Unable to read from the io_expander slave 0x%x reg 0x%x",
                    slave_addr, io_expander_reg_setting.reg_array[0].reg_addr);
            continue;
        }
        SHIGH("io_expander_reg_setting - 0x%x, 0x%x",
                io_expander_reg_setting.reg_array[0].reg_addr,
                io_expander_reg_setting.reg_array[0].reg_data)
    }
}
#endif

static void io_expander_detect(void* ctxt)
{
    max9296_context_t* pCtxt = (max9296_context_t*)ctxt;
    unsigned int slave_addr = IO_EXPANDER_ADDR;
    int rc;
    struct camera_i2c_reg_array dummy_reg[] = {{0, 0, 0}};
    uint8 regDirVal;

    pCtxt->is_gpio_expander_poweron = FALSE;
    pCtxt->is_gpio_expander_used = FALSE;

    io_expander_reg_setting.reg_array = dummy_reg;
    io_expander_reg_setting.size = STD_ARRAY_SIZE(dummy_reg);
    io_expander_reg_setting.reg_array[0].reg_addr = 0x0f;
    if (!pCtxt->serdes_init_status)
    {
        rc = pCtxt->platform_fcn_tbl.i2c_slave_read(pCtxt->ctrl, slave_addr, &io_expander_reg_setting);
        if (rc)
        {
            SWARN("Unable to read io_expander 0x%x.", slave_addr);
            return;
        }
    }
    else
    {
        io_expander_reg_setting.reg_array[0].reg_data = 0xfc;
    }

    SHIGH("io_expander_reg_setting - 0x%x, 0x%x",
                    io_expander_reg_setting.reg_array[0].reg_addr,
                    io_expander_reg_setting.reg_array[0].reg_data)

    regDirVal = io_expander_reg_setting.reg_array[0].reg_data;

    /**
     * check the initial power status for every max9296 connected sensors rather than the total(0XFF)
     * when only subdev 0/2 is power on(0xf3), this can avoid the unecessary power on and delay
     */
    if (pCtxt->subdev_id == 0 || pCtxt->subdev_id == 2)
    {
        pCtxt->is_gpio_expander_poweron = (regDirVal & 0x03) ? TRUE : FALSE;
    }
    else
    {
        pCtxt->is_gpio_expander_poweron = (regDirVal & 0x0C) ? TRUE : FALSE;
    }
    pCtxt->is_gpio_expander_used = TRUE;
}

static int io_expander_reset(void* ctxt)
{
    max9296_context_t* pCtxt = (max9296_context_t*)ctxt;
    unsigned int slave_addr = IO_EXPANDER_ADDR;
    int rc;


    /* Writing consecutively 0x12 and 0x34 to RegReset register will reset all
       registers to their default values */
    struct camera_i2c_reg_array write_regs[] = {
        {0x7d, 0x12, _max9296_delay_},
        {0x7d, 0x34, _max9296_delay_},
    };

    io_expander_reg_setting.reg_array = write_regs;
    io_expander_reg_setting.size = STD_ARRAY_SIZE(write_regs);

    if (!pCtxt->serdes_init_status)
    {
        rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(pCtxt->ctrl, slave_addr, &io_expander_reg_setting);
        if (rc)
        {
            SERR("Unable to reset io_expander 0x%x on boardType %d", slave_addr, pCtxt->max9296_config.boardType);
            goto EXIT;
        }
    }

    int array_size = STD_ARRAY_SIZE(io_expander_array);
    for (int i = 0; i < array_size; i++)
    {
        io_expander_reg_setting.reg_array = &io_expander_array[i];
        io_expander_reg_setting.size = 1;

        if (!pCtxt->serdes_init_status)
        {
            if ((rc = pCtxt->platform_fcn_tbl.i2c_slave_read(pCtxt->ctrl, slave_addr,
                            &io_expander_reg_setting)))
            {
                SERR("Unable to read from the io_expander slave 0x%x reg 0x%x",
                        slave_addr, io_expander_reg_setting.reg_array[0].reg_addr);
                continue;
            }
        }
        else
        {
            rc = 0;
            if (i == 0)
                io_expander_reg_setting.reg_array[0].reg_data = 0x0;
            else if (i == 1)
                io_expander_reg_setting.reg_array[0].reg_data = 0xff;
            else if (i == 2)
                io_expander_reg_setting.reg_array[0].reg_data = 0xf0;
            else if (i == 3)
                io_expander_reg_setting.reg_array[0].reg_data = 0x0;
        }

        SHIGH("io_expander_reg_setting - 0x%x, 0x%x",
                io_expander_reg_setting.reg_array[0].reg_addr,
                io_expander_reg_setting.reg_array[0].reg_data)
    }

EXIT:
    return rc;
}

static int io_expander_control_pwr(void*ctxt, uint8 enable)
{
    max9296_context_t* pCtxt = (max9296_context_t*)ctxt;

    struct camera_i2c_reg_array dummy_reg[] = {{0, 0, 0}};
    uint8 regDirVal;
    int rc;

    unsigned int slave_addr = IO_EXPANDER_ADDR;
    io_expander_reg_setting.reg_array = dummy_reg;
    io_expander_reg_setting.size = STD_ARRAY_SIZE(dummy_reg);
    io_expander_reg_setting.reg_array[0].reg_addr = 0x0f;
    rc = pCtxt->platform_fcn_tbl.i2c_slave_read(pCtxt->ctrl, slave_addr, &io_expander_reg_setting);
    if (rc)
    {
        SERR("Unable to read io_expander 0x%x. Fatal error!", slave_addr);
        return rc;
    }

    SHIGH("io_expander_reg_setting - 0x%x, 0x%x",
            io_expander_reg_setting.reg_array[0].reg_addr,
            io_expander_reg_setting.reg_array[0].reg_data)

    regDirVal = io_expander_reg_setting.reg_array[0].reg_data;
    if (enable)
    {
        if (pCtxt->subdev_id == 0 || pCtxt->subdev_id == 2)
        {
            regDirVal |= 0xf3;
        }
        else
        {
            regDirVal |= 0xfc;
        }
    }
    else
    {
        if (pCtxt->subdev_id == 0 || pCtxt->subdev_id == 2)
        {
            regDirVal &= 0xfc;
        }
        else
        {
            regDirVal &= 0xf3;
        }
    }

    io_expander_reg_setting.reg_array[0].reg_data = regDirVal;
    rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(pCtxt->ctrl, slave_addr, &io_expander_reg_setting);
    if (rc)
    {
        SERR("Unable to set io_expander 0x%x. Fatal error!", slave_addr);
        return rc;
    }

    return rc;
}

static void max9296_sensor_delay(void* ctxt)
{
#ifdef MAX9296_DETECT_SEQUENTIAL
    max9296_context_t* pCtxt = (max9296_context_t*)ctxt;
    // Allow sensors to fully power up before trying to detect it

    // Only needed for first subdev_id since all sensors will be powered on by this time
    if (pCtxt->subdev_id == 0)
    {
        SHIGH("250ms delay for sensor power up");
        CameraSleep(250);
    }
#else
    (void)ctxt;

    SHIGH("250ms delay for sensor power up");
    CameraSleep(250);
#endif
}

static int max9296_sensor_power_suspend(void* ctxt, CameraPowerEventType powerEventId)
{
    int rc = 0;
    uint32 i = 0;

    max9296_context_t* pCtxt = (max9296_context_t*)ctxt;

    if (CAMERA_POWERSAVE_MODE_NONE == pCtxt->max9296_config.powersave_mode)
    {
        SHIGH("skipping as powersave_mode_none");
        return rc;
    }

    if (INTR_SIGNAL_STATUS_LOST == pCtxt->max9296_sensors[MAXIM_LINK_A].signal_status
            || INTR_SIGNAL_STATUS_LOST == pCtxt->max9296_sensors[MAXIM_LINK_B].signal_status)
    {
        SHIGH("detected intr signal lost, no need to power suspend");
        return rc;
    }

#ifdef MAX9296_ENABLE_INTR_HANDLER
    CameraLockMutex(pCtxt->mutex);
    pCtxt->max9296_reg_setting.reg_array = max9296_intr_disable_array;
    pCtxt->max9296_reg_setting.size = STD_ARRAY_SIZE(max9296_intr_disable_array);

    SLOW("disable max9296 intr");

    if ((rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(
                    pCtxt->ctrl,
                    pCtxt->slave_addr,
                    &pCtxt->max9296_reg_setting)))
    {
        SERR("Failed to disable max9296_intr_disable_array (0x%x)", pCtxt->slave_addr);
    }

    CameraUnlockMutex(pCtxt->mutex);
#endif

    //Power down sensors through io expander only if it is used
    if (pCtxt->is_gpio_expander_used)
    {
        rc |=io_expander_control_pwr(pCtxt, 0);
        if (rc)
        {
            SERR("Power down sensors through GPIO expander failed");
            return -1;
        }
    }

    if (CAMERA_POWERSAVE_MODE_SLEEP == pCtxt->max9296_config.powersave_mode)
    {
        rc = max9296_sensor_enter_sleep(pCtxt);
        if (rc)
        {
            SERR("Enter sleep mode failed");
        }
    }
    else if (CAMERA_POWERSAVE_MODE_POWEROFF == pCtxt->max9296_config.powersave_mode)
    {
        rc = pCtxt->platform_fcn_tbl.execute_power_setting(pCtxt->ctrl,
                pCtxt->sensor_lib.sensor_slave_info.power_setting_array.power_down_setting_a,
                pCtxt->sensor_lib.sensor_slave_info.power_setting_array.size_down,
                powerEventId);
        if (rc)
        {
            SERR("Poweroff failed");
        }
    }

    if (!rc)
    {
        if (pCtxt->state == MAX9296_STATE_INITIALIZED)
        {
            pCtxt->state = MAX9296_STATE_SUSPEND;
            for (i = 0; i < pCtxt->num_supported_sensors; i++)
            {
                max9296_sensor_info_t* pSensor = &pCtxt->max9296_sensors[i];
                SHIGH("sensor state %d", pSensor->state);
                if (pSensor->state == SENSOR_STATE_INITIALIZED)
                {
                    pSensor->state = SENSOR_STATE_DETECTED;
                }
                pSensor->signal_status = INTR_SIGNAL_STATUS_NONE;
            }
        }
    }

    return rc;
}

static int max9296_sensor_power_resume(void* ctxt, CameraPowerEventType powerEventId)
{
    int rc = 0;
    uint32 i = 0;

    SHIGH("enter 0x%p", ctxt);
    max9296_context_t* pCtxt = (max9296_context_t*)ctxt;

    //Power Resume only the bridge chips with sensors connected
    if ((CAMERA_POWERSAVE_MODE_NONE == pCtxt->max9296_config.powersave_mode)
            || !pCtxt->num_connected_sensors)
    {
        SHIGH("skipping as no sensor need to resume");
        return rc;
    }

    if (INTR_SIGNAL_STATUS_VALID == pCtxt->max9296_sensors[MAXIM_LINK_A].signal_status
            || INTR_SIGNAL_STATUS_VALID == pCtxt->max9296_sensors[MAXIM_LINK_B].signal_status)
    {
        SHIGH("detected intr signal valid, already power on");
        return rc;
    }

    // wake up
    if (CAMERA_POWERSAVE_MODE_SLEEP == pCtxt->max9296_config.powersave_mode)
    {
        rc = max9296_sensor_wake_up(pCtxt);
    }
    else // POWERSAVE_MODE_POWEROFF mode
    {
        rc = pCtxt->platform_fcn_tbl.execute_power_setting(pCtxt->ctrl,
                pCtxt->sensor_lib.sensor_slave_info.power_setting_array.power_up_setting_a,
                pCtxt->sensor_lib.sensor_slave_info.power_setting_array.size_up,
                powerEventId);
    }

    // for V3 daughter card, need to power on the remote and delay when SLEEP & POWEROFF mode
    if (pCtxt->is_gpio_expander_used)
    {
        rc |=io_expander_control_pwr(pCtxt, 1);
        if (rc)
        {
            SERR("Power up sensors through io expander failed");
            return -1;
        }
        max9296_sensor_delay(pCtxt);
    }
    else if (CAMERA_POWERSAVE_MODE_POWEROFF == pCtxt->max9296_config.powersave_mode)
    { // for V2 daughter card, need to power on the total, need delay when POWEROFF mode
        max9296_sensor_delay(pCtxt);
    }

    for (i = 0; i < pCtxt->num_supported_sensors; i++)
    {
        max9296_sensor_info_t* pSensor = &pCtxt->max9296_sensors[i];

        if (pSensor->state != SENSOR_STATE_DETECTED)
        {
            SHIGH("No need to detect deserailzer 0x%x I2C Mode Link %d.", pCtxt->slave_addr, i);
            continue;
        }

        // Enable I2C forwarding and select link
        struct camera_i2c_reg_array write_regs[] = {
            {0x0001, 0x02, _max9296_delay_},
            {0x0010, 0x20 | (1 << i), _max9296_delay_}
        };
        pCtxt->max9296_reg_setting.reg_array = write_regs;
        pCtxt->max9296_reg_setting.size = STD_ARRAY_SIZE(write_regs);

        if ((rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(pCtxt->ctrl, pCtxt->slave_addr, &pCtxt->max9296_reg_setting)))
        {
            SERR("Unable to set deserailzer 0x%x I2C Mode Link %d. Fatal error!", pCtxt->slave_addr, i);
            return -1;
        }

        CameraMicroSleep(MAX9296_SELECT_LINK_DELAY);

        rc = pSensor->sensor->detect(pCtxt, i);
    }

    rc = max9296_sensor_init_setting(pCtxt);

#ifdef MAX9296_ENABLE_INTR_HANDLER
    CameraLockMutex(pCtxt->mutex);
    pCtxt->max9296_reg_setting.reg_array = max9296_intr_enable_array;
    pCtxt->max9296_reg_setting.size = STD_ARRAY_SIZE(max9296_intr_enable_array);

    SLOW("max9296_init_enable_array");

    if ((rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(
                    pCtxt->ctrl,
                    pCtxt->slave_addr,
                    &pCtxt->max9296_reg_setting)))
    {
        SERR("Failed to start max9296_init_intr_array (0x%x)", pCtxt->slave_addr);
    }
    CameraUnlockMutex(pCtxt->mutex);
#endif

    pCtxt->state = MAX9296_STATE_INITIALIZED;

    return rc;
}

static int max9296_sensor_remap_channels(max9296_context_t* pCtxt)
{
    int rc = 0;
    uint32 i = 0;

    if (pCtxt->state != MAX9296_STATE_DETECTED)
    {
        SHIGH("max9296 0x%x not be detected - wrong state", pCtxt->slave_addr);
        return -1;
    }

    for (i = 0; i < pCtxt->num_supported_sensors; i++)
    {
        max9296_sensor_info_t* pSensor = &pCtxt->max9296_sensors[i];

        pSensor->mode = pCtxt->max9296_config.sensors[i].mode;

        switch (pCtxt->max9296_config.sensors[i].id)
        {
        case MAXIM_SENSOR_ID_AR0231:
            pSensor->sensor = ar0231_get_sensor_info();
            break;
        case MAXIM_SENSOR_ID_AR0231_EXT_ISP:
            pSensor->sensor = ar0231_ext_isp_get_sensor_info();
            break;
        case MAXIM_SENSOR_ID_AR0820:
            pSensor->sensor = ar0820_get_sensor_info();
            break;
        case MAXIM_SENSOR_ID_AR0234_EXT_FPGA:
            pSensor->sensor = &ar0234_ext_fpga_info;
            break;
        default:
            SERR("Slave ID %d NOT SUPPORTED", pCtxt->max9296_config.sensors[i].id);
            /* no break */
        case MAXIM_SENSOR_ID_INVALID:
            pSensor->state = SENSOR_STATE_UNSUPPORTED;
            break;
        }

        if (!pSensor->sensor)
        {
            continue;
        }

        if (pCtxt->num_supported_sensors > 1)
        {
            // Enable I2C forwarding and select link
            struct camera_i2c_reg_array write_regs[] = {
                {0x0001, 0x02, _max9296_delay_},
                {0x0010, 0x20 | (1 << i), _max9296_delay_}
            };
            pCtxt->max9296_reg_setting.reg_array = write_regs;
            pCtxt->max9296_reg_setting.size = STD_ARRAY_SIZE(write_regs);

            if (!pCtxt->serdes_init_status)
            {
                if ((rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(pCtxt->ctrl, pCtxt->slave_addr, &pCtxt->max9296_reg_setting)))
                {
                    SERR("Unable to set deserailzer 0x%x I2C Mode Link %d. Fatal error!", pCtxt->slave_addr, i);
                    return -1;
                }

                CameraMicroSleep(MAX9296_SELECT_LINK_DELAY);
            }
        }
        else
        {
            CameraMicroSleep(MAX9296_LINK_DETECT_DELAY);
        }

        rc = pSensor->sensor->detect(pCtxt, i);
        if (!rc)
        {
            pSensor->state = SENSOR_STATE_DETECTED;
            pCtxt->sensor_lib.src_id_enable_mask |= (1 << i);
            pCtxt->num_connected_sensors++;
        }
    }

    return 0;
}

static int max9296_sensor_detect_device(void* ctxt)
{
    int rc = 0;
    struct camera_i2c_reg_array dummy_reg[] = {{0, 0, 0}};
    max9296_context_t* pCtxt = (max9296_context_t*)ctxt;
    char boot_complete[10] = {0};

    SHIGH("detect max9296 0x%x", pCtxt->slave_addr);

    if (pCtxt->state >= MAX9296_STATE_DETECTED)
    {
        SHIGH("already detected");
        return 0;
    }

    if (!pCtxt->platform_fcn_tbl_initialized)
    {
        SERR("I2C function table not initialized");
        return -1;
    }

    if (pCtxt->subdev_id == 0)
    {
        __system_property_get("vendor.sys.boot_completed", boot_complete);

        if(!strncmp(boot_complete,"1",10))
	{
            SERR("%s: ENTER, Boot_complete is 1, hence pCtxt->serdes_init_status = 0", __func__);
	}
	else
	{
            rc = pCtxt->platform_fcn_tbl.serdes_init_status(pCtxt->ctrl, &pCtxt->serdes_init_status);
            if (rc)
            {
               SERR("Failed to read serdes status");
               return -1;
            }
	}
    }
    else
    {
        pCtxt->serdes_init_status = 0;
    }

    //check if io expander present and mis-configured boardType
    io_expander_detect(pCtxt);
    if (pCtxt->is_gpio_expander_used)
    {
        SHIGH("Detected GPIO Expander is_poweron %d", pCtxt->is_gpio_expander_poweron);
        if (!pCtxt->is_gpio_expander_poweron)
        { // if the gpio expander is not power on, reset it to power on all the four sensors
            rc = io_expander_reset(pCtxt);
            if (rc)
            {
                SERR("Failed to reset GPIO Expander. Fatal Error!");
                return rc;
            }
        }
    }
    else if (pCtxt->max9296_config.boardType == CAMERA_HW_BOARD_ADPAIR_V3_PM731
                || pCtxt->max9296_config.boardType == CAMERA_HW_BOARD_ADPSTAR_V2_PK901)
    {
          SERR("Failed to detect GPIO Expander on board type %d", pCtxt->max9296_config.boardType)
          return -1;
    }

    //Detect MAX9296
    pCtxt->max9296_reg_setting.reg_array = dummy_reg;
    pCtxt->max9296_reg_setting.size = STD_ARRAY_SIZE(dummy_reg);
    pCtxt->max9296_reg_setting.reg_array[0].reg_addr = MSM_DES_CHIP_ID_REG_ADDR;

    if (!pCtxt->serdes_init_status)
    {
        if ((rc = pCtxt->platform_fcn_tbl.i2c_slave_read(pCtxt->ctrl, pCtxt->slave_addr,
                        &pCtxt->max9296_reg_setting)))
        {
            SERR("Unable to read from the MAX9296 De-serialzer 0x%x (0x%08x)",
                    pCtxt->slave_addr, pCtxt->sensor_lib.sensor_slave_info.camera_id);
            return -1;
        }
    }
    else
    {
        pCtxt->max9296_reg_setting.reg_array[0].reg_data = 0x94;
    }

    if (MAXIM_OP_MODE_RECEIVER == pCtxt->max9296_config.opMode)
    {
        pCtxt->max9296_reg_setting.reg_array = max9296_reg_array_disable_reverse;
        pCtxt->max9296_reg_setting.size = STD_ARRAY_SIZE(max9296_reg_array_disable_reverse);

        // Disable any reverse channel for  I2C commands in case another board is connected to this board
        // Since the I2C addresses are common, this causes corruption in each other's programming
        // If this was a sender board then we don't want to disbale as we want to be able send I2C to cameras (so remove then)
        if ((rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(
                  pCtxt->ctrl,
                  pCtxt->slave_addr,
                  &pCtxt->max9296_reg_setting)))
        {
            SERR("Failed to disable reverse channel on msm deserializer(0x%x)", pCtxt->slave_addr);
            return -1;;
        }
    }

    pCtxt->max9296_reg_setting.reg_array = dummy_reg;
    pCtxt->max9296_reg_setting.size = STD_ARRAY_SIZE(dummy_reg);
    pCtxt->max9296_reg_setting.reg_array[0].reg_addr = MSM_DES_REVISION_REG_ADDR;
    if (!pCtxt->serdes_init_status)
    {
        rc = pCtxt->platform_fcn_tbl.i2c_slave_read( pCtxt->ctrl, pCtxt->slave_addr,
                &pCtxt->max9296_reg_setting);
        if (rc)
        {
            SERR("Failed to read de-serializer(0x%x) revision", pCtxt->slave_addr);
        }
    }
    else
    {
        rc = 0;
        pCtxt->max9296_reg_setting.reg_array[0].reg_data = 0x7;
    }

    if (!rc)
    {
        //Check if its an ES4 or later chip
        if (pCtxt->max9296_reg_setting.reg_array[0].reg_data != MSM_DES_REVISION_ES2)
        {
            pCtxt->revision = 4;
        }
        else
        {
            pCtxt->revision = 2;
        }
        SENSOR_WARN("MAX9296 revision %d detected!", pCtxt->revision);

        /*Only if detecting them sequentially do we need to disable i2c to other devices to allow faster remapping*/
#ifdef MAX9296_DETECT_SEQUENTIAL
        // Disable I2C forwarding to allow other devices on the same I2C bus remap their sensors
        struct camera_i2c_reg_array write_regs[] = { {0x0001, 0x12, _max9296_delay_} };
        pCtxt->max9296_reg_setting.reg_array = write_regs;
        pCtxt->max9296_reg_setting.size = STD_ARRAY_SIZE(write_regs);

        if ((rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(pCtxt->ctrl, pCtxt->slave_addr, &pCtxt->max9296_reg_setting)))
        {
            SERR("Unable to disable 0x%x I2C.", pCtxt->slave_addr);
            return -1;
        }
#endif /*MAX9296_DETECT_SEQUENTIAL*/
        pCtxt->state = MAX9296_STATE_DETECTED;
    }

    return rc;
}

#ifdef MAX9296_ENABLE_INTR_HANDLER
static int max9296_intr_read_global_error(void* ctxt, bool* err_flag)
{
    struct camera_i2c_reg_array dummy_reg[] = {{0, 0, 0}};
    int rc = 0;

    *err_flag = 0;
    max9296_context_t* pCtxt = (max9296_context_t*)ctxt;

    CameraLockMutex(pCtxt->mutex);
    pCtxt->max9296_reg_setting.reg_array = dummy_reg;
    pCtxt->max9296_reg_setting.size = STD_ARRAY_SIZE(dummy_reg);
    pCtxt->max9296_reg_setting.reg_array[0].reg_addr = MSM_DES_CTRL3_REG_ADDR;

    if ((rc = pCtxt->platform_fcn_tbl.i2c_slave_read(pCtxt->ctrl, pCtxt->slave_addr,
                    &pCtxt->max9296_reg_setting)))
    {
        SERR("Unable to read from the MAX9296 slave 0x%x reg 0x%x",
                pCtxt->slave_addr,pCtxt->max9296_reg_setting.reg_array[0].reg_addr);
        goto EXIT;
    }

    *err_flag = (pCtxt->max9296_reg_setting.reg_array[0].reg_data & 0x04) == 0 ? false : true;

EXIT:
    CameraUnlockMutex(pCtxt->mutex);

    return rc;
}


static int max9296_intr_clear_cnt(void* ctxt)
{
    max9296_context_t* pCtxt = (max9296_context_t*)ctxt;
    int array_size = STD_ARRAY_SIZE(max9296_intr_read_clear_array);
    int rc = 0;

    CameraLockMutex(pCtxt->mutex);

    /* Read one register at a time for now
     * @Todo: use a burst read API to read all at once.
     */
    for (int i = 0; i < array_size; i++)
    {
        pCtxt->max9296_reg_setting.reg_array = &max9296_intr_read_clear_array[i];
        pCtxt->max9296_reg_setting.size = 1;
        if ((rc = pCtxt->platform_fcn_tbl.i2c_slave_read(pCtxt->ctrl, pCtxt->slave_addr,
                        &pCtxt->max9296_reg_setting)))
        {
            SERR("Unable to read from the MAX9296 slave 0x%x reg 0x%x",
                    pCtxt->slave_addr,pCtxt->max9296_reg_setting.reg_array[0].reg_addr);
            goto EXIT;
        }
    }

EXIT:
    CameraUnlockMutex(pCtxt->mutex);

    return rc;
}

static int max9296_intr_read_status(void* ctxt, unsigned short* intr_link_src)
{
    struct camera_i2c_reg_array dummy_reg[] = {{0, 0, 0}};
    unsigned short intr3_val = 0, intr5_val = 0, intr7_val = 0;
    int rc = 0;

    max9296_context_t* pCtxt = (max9296_context_t*)ctxt;
    *intr_link_src = 0;

    CameraLockMutex(pCtxt->mutex);
    /* DEC_ERR */
    pCtxt->max9296_reg_setting.reg_array = dummy_reg;
    pCtxt->max9296_reg_setting.size = STD_ARRAY_SIZE(dummy_reg);
    pCtxt->max9296_reg_setting.reg_array[0].reg_addr = MSM_DES_INTR3_REG_ADDR;
    if ((rc = pCtxt->platform_fcn_tbl.i2c_slave_read(pCtxt->ctrl, pCtxt->slave_addr,
              &pCtxt->max9296_reg_setting)))
    {
        SERR("Unable to read from the MAX9296 slave 0x%x reg 0x%x",
            pCtxt->slave_addr, pCtxt->max9296_reg_setting.reg_array[0].reg_addr);
        goto EXIT;
    }
    intr3_val = pCtxt->max9296_reg_setting.reg_array[0].reg_data & MSM_DES_INTR_DEC_ERR_MASK;

    /* EOM_ERR */
    pCtxt->max9296_reg_setting.reg_array = dummy_reg;
    pCtxt->max9296_reg_setting.size = STD_ARRAY_SIZE(dummy_reg);
    pCtxt->max9296_reg_setting.reg_array[0].reg_addr = MSM_DES_INTR5_REG_ADDR;
    if ((rc = pCtxt->platform_fcn_tbl.i2c_slave_read(pCtxt->ctrl, pCtxt->slave_addr,
              &pCtxt->max9296_reg_setting)))
    {
        SERR("Unable to read from the MAX9296 slave 0x%x reg 0x%x",
            pCtxt->slave_addr,pCtxt->max9296_reg_setting.reg_array[0].reg_addr);
        goto EXIT;
    }
    intr5_val = pCtxt->max9296_reg_setting.reg_array[0].reg_data & MSM_DES_INTR_EOM_ERR_MASK;

    /* CRC_ERR */
    pCtxt->max9296_reg_setting.reg_array = dummy_reg;
    pCtxt->max9296_reg_setting.size = STD_ARRAY_SIZE(dummy_reg);
    pCtxt->max9296_reg_setting.reg_array[0].reg_addr = MSM_DES_INTR7_REG_ADDR;
    if ((rc = pCtxt->platform_fcn_tbl.i2c_slave_read(pCtxt->ctrl, pCtxt->slave_addr,
              &pCtxt->max9296_reg_setting)))
    {
        SERR("Unable to read from the MAX9296 slave 0x%x reg 0x%x",
            pCtxt->slave_addr,pCtxt->max9296_reg_setting.reg_array[0].reg_addr);
        goto EXIT;
    }
    intr7_val = pCtxt->max9296_reg_setting.reg_array[0].reg_data & MSM_DES_INTR_CRC_ERR_MASK;

EXIT:
    CameraUnlockMutex(pCtxt->mutex);

    SERR("intr3_val=0x%02x, intr5_val=0x%02x, intr7_val=0x%02x",
            intr3_val, intr5_val, intr7_val);

    if ((intr3_val & 0x01) || (intr5_val & (1 << 6))) {
        //notify Link A signal lost;
        *intr_link_src |= 1 << MAXIM_LINK_A;
    }
    if ((intr3_val & 0x02) || (intr5_val & (1 << 7))) {
        //notify Link B signal lost;
        *intr_link_src |= 1 << MAXIM_LINK_B;
    }

    return rc;
}

static void max9296_intr_handler(void* data)
{
    max9296_context_t* pCtxt = (max9296_context_t*)data;
    unsigned short link_src = 0;
    bool err_flag = false;
    struct camera_input_status_t sensor_status;
    int rc = 0;

    if(pCtxt == NULL)
    {
        SERR("Invalid max9296 context");
        return;
    }

    if (pCtxt->state != MAX9296_STATE_STREAMING)
    {
        SHIGH("max9296 context state %d not in streaming", pCtxt->state);
        return;
    }

    /* read ctrl3 status, reflect reverse value of ERRB pin */
    rc = max9296_intr_read_global_error(pCtxt, &err_flag);

    /* get which camera got signal error */
    rc |= max9296_intr_read_status(pCtxt, &link_src);
    SHIGH("INTR enter 0x%x, err_flag 0x%x, link_src 0x%x",
            pCtxt->slave_addr, err_flag, link_src);

    if (rc)
    {
        SERR("read reverse_pin or intr_status error rc = %d", rc);
        return;
    }

    while(link_src)
    {
        /* send signal lost event */
        for (uint32 i = MAXIM_LINK_A; i < pCtxt->num_supported_sensors; i++)
        {
            if ((link_src & (1 << i))
                    && ((pCtxt->max9296_sensors[i].signal_status == INTR_SIGNAL_STATUS_NONE)
                        || (pCtxt->max9296_sensors[i].signal_status == INTR_SIGNAL_STATUS_VALID)))
            {
                memset(&sensor_status, 0, sizeof(sensor_status));
                sensor_status.src = i;
                sensor_status.event = INPUT_SIGNAL_LOST_EVENT;
                pCtxt->platform_fcn_tbl.input_status_cb(pCtxt->ctrl, &sensor_status);
                pCtxt->max9296_sensors[i].signal_status = INTR_SIGNAL_STATUS_LOST;
                SHIGH("notify signal lost");
            }
        }
        CameraSleep(MAX9296_INTR_SETTLE_SLEEP);

        rc = max9296_intr_clear_cnt(pCtxt);
        rc |= max9296_intr_read_status(pCtxt, &link_src);
        rc |= max9296_intr_read_global_error(pCtxt, &err_flag);

        if (rc)
        {
            SERR("loop read register faid, rc = %d", rc);
            break;
        }
        SHIGH("err_flag 0x%x, link_src 0x%x", err_flag, link_src);

        if (!err_flag)
        {
            max9296_intr_read_status(pCtxt, &link_src);
            SHIGH("second read link_src 0x%x", link_src);
            for (uint32 i = MAXIM_LINK_A; i < pCtxt->num_supported_sensors; i++)
            {
                if (!(link_src & (1 << i)) && (pCtxt->max9296_sensors[i].signal_status == INTR_SIGNAL_STATUS_LOST))
                {
                    memset(&sensor_status, 0, sizeof(sensor_status));
                    sensor_status.src = i;
                    sensor_status.event = INPUT_SIGNAL_VALID_EVENT;
                    pCtxt->platform_fcn_tbl.input_status_cb(pCtxt->ctrl, &sensor_status);
                    pCtxt->max9296_sensors[i].signal_status = INTR_SIGNAL_STATUS_VALID;
                    SHIGH("notify signal valid");
                }
            }
        }
    }

    return;
}
#endif /*MAX9296_ENABLE_INTR_HANDLER*/

static int max9296_sensor_detect_device_channels(void* ctxt)
{
    int rc = 0;
    uint32 i = 0;

    max9296_context_t* pCtxt = (max9296_context_t*)ctxt;

    SHIGH("initialize max9296 0x%x with %d sensors", pCtxt->slave_addr, pCtxt->num_supported_sensors);
    if(pCtxt->subdev_id == 0)
    {
       ais_log_kpi(AIS_EVENT_KPI_DETECT_SENSORS_START);
    }

    if (pCtxt->state >= MAX9296_STATE_INITIALIZED)
    {
        SERR("already detected %d out of %d", pCtxt->num_connected_sensors, pCtxt->num_supported_sensors);
        rc = 0;
        goto EXIT;
    }
    else if (pCtxt->state != MAX9296_STATE_DETECTED)
    {
        SERR("MAX9296 0x%x not detected - wrong state", pCtxt->slave_addr);
        rc = -1;
        goto EXIT;
    }

    if (pCtxt->max9296_config.opMode == MAXIM_OP_MODE_RECEIVER)
    {
        //If receiver board no need to check for cameras just use what the use has indicated in the ini file
        pCtxt->num_connected_sensors = pCtxt->max9296_config.num_of_cameras;
        SENSOR_WARN("Receiver side forcing camera to %d", pCtxt->num_connected_sensors);
    }

    if (pCtxt->is_gpio_expander_used)
    { // for daughter card V3, if it is not power on, need to delay
        if (!pCtxt->is_gpio_expander_poweron)
        {
            if (!pCtxt->serdes_init_status)
                max9296_sensor_delay(pCtxt);
        }
    }
    else
    { // for daughter card V2, must delay
        max9296_sensor_delay(pCtxt);
    }

    if (0 != (rc = max9296_sensor_remap_channels(pCtxt)))
    {
        SERR("Unable to remap deserailzer 0x%x", pCtxt->slave_addr);
        rc = -1;
        goto EXIT;
    }

    for (i = 0; i < pCtxt->num_supported_sensors; i++)
    {
        max9296_sensor_info_t* pSensor = &pCtxt->max9296_sensors[i];

        if (pSensor->state != SENSOR_STATE_DETECTED)
        {
            continue;
        }

        rc = pSensor->sensor->get_link_cfg(pCtxt, i, &pSensor->link_cfg);

        if (!rc)
        {
            int stream_id = i;
            int j = 0;

            if (pSensor->link_cfg.num_pipelines > MAX_LINK_PIPELINES)
            {
                SERR("Only support max of %d pipelines per link", MAX_LINK_PIPELINES);
                pSensor->link_cfg.num_pipelines = MAX_LINK_PIPELINES;
            }

            /**
             * @todo: for now we only support single pipeline per link.
             * We fix assignment of stream_id as 0 for link A and 1 for link B
             *
             * for (j = 0; j < pSensor->link_cfg.num_pipelines; j++)
             */
            {
                img_src_channel_t *pChannel = &pCtxt->sensor_lib.channels[pCtxt->sensor_lib.num_channels];
                img_src_subchannel_t *pSubChannel = &pCtxt->sensor_lib.subchannels[pCtxt->sensor_lib.num_subchannels];
                img_src_subchannel_layout_t layout = {
                    .src_id = stream_id,
                };

                pCtxt->pipelines[stream_id] = pSensor->link_cfg.pipelines[j].mode.channel_info;

                pChannel->num_subchannels = 1;
                pChannel->output_mode = pSensor->link_cfg.pipelines[j].mode;
                pChannel->subchan_layout[0] = layout;

                pSubChannel->src_id = stream_id;
                pSubChannel->modes[0] = pSensor->link_cfg.pipelines[j].mode;
                pSubChannel->num_modes = 1;

                pSensor->link_cfg.pipelines[j].stream_id = stream_id;

                pCtxt->sensor_lib.num_channels++;
                pCtxt->sensor_lib.num_subchannels++;
            }
        }
    }

#ifdef MAX9296_ENABLE_INTR_HANDLER
    /* INTR init */
    if (pCtxt->sensor_lib.num_channels)
    {
        rc = pCtxt->platform_fcn_tbl.setup_gpio_interrupt(pCtxt->ctrl,
                CAMERA_GPIO_INTR, max9296_intr_handler, pCtxt);
        if (!rc)
        {
            CameraLockMutex(pCtxt->mutex);
            pCtxt->max9296_reg_setting.reg_array = max9296_intr_enable_array;
            pCtxt->max9296_reg_setting.size = STD_ARRAY_SIZE(max9296_intr_enable_array);

            SLOW("setup_gpio_interrupt and max9296_intr_enable_array for (0x%x)", pCtxt->slave_addr);

            if (!pCtxt->serdes_init_status)
            {
                if ((rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(
                                pCtxt->ctrl,
                                pCtxt->slave_addr,
                                &pCtxt->max9296_reg_setting)))
                {
                    SERR("Failed to start max9296_init_intr_array (0x%x)", pCtxt->slave_addr);
                }
            }
            CameraUnlockMutex(pCtxt->mutex);

            pCtxt->max9296_sensors[MAXIM_LINK_A].signal_status = INTR_SIGNAL_STATUS_NONE;
            pCtxt->max9296_sensors[MAXIM_LINK_B].signal_status = INTR_SIGNAL_STATUS_NONE;
        }
    }
#endif /*MAX9296_ENABLE_INTR_HANDLER*/

EXIT:
    if (!pCtxt->num_connected_sensors)
    {
        if (pCtxt->is_gpio_expander_used)
        {  /**
            * when no sensor is detected, set the is_gpio_expander_used = false
            * to avoid the power off again on powersuspend when !Granular mode
            */
            pCtxt->is_gpio_expander_used = FALSE;
            rc = io_expander_control_pwr(pCtxt, 0);
            if (rc)
            {
                 SERR("Failed to power off io expander");
            }
        }
    }

    if(pCtxt->subdev_id == 0)
    {
       ais_log_kpi(AIS_EVENT_KPI_DETECT_SENSORS_END);
    }

    CameraLogEvent(CAMERA_SENSOR_EVENT_PROBED, 0, 0);

    return rc;
}

static int max9296_sensor_init_setting(void* ctxt)
{
    int rc = 0;

    max9296_context_t* pCtxt = (max9296_context_t*)ctxt;

    if (!pCtxt->num_connected_sensors)
    {
        SHIGH("skipping as no sensors detected");
        return 0;
    }
    else
    {
        CameraLogEvent(CAMERA_SENSOR_EVENT_INITIALIZE_START, 0, 0);
        if(pCtxt->subdev_id == 0)
        {
           ais_log_kpi(AIS_EVENT_KPI_SENSOR_PROG_START);
        }
        rc = max9296_set_init_sequence(pCtxt);
        if(pCtxt->subdev_id == 0)
        {
           ais_log_kpi(AIS_EVENT_KPI_SENSOR_PROG_END);
        }

        CameraLogEvent(CAMERA_SENSOR_EVENT_INITIALIZE_DONE, 0, 0);
    }

    return rc;
}

static int max9296_sensor_set_channel_mode(void* ctxt, unsigned int src_id_mask, unsigned int mode)
{
    (void)ctxt;
    (void)mode;
    (void)src_id_mask;

    SHIGH("max9296_sensor_set_channel_mode()");

    return 0;
}

static int max9296_sensor_start_stream(void* ctxt, unsigned int src_id_mask)
{
    int rc = 0;
    unsigned int i = 0;
    unsigned int started_mask = 0;

    max9296_context_t* pCtxt = (max9296_context_t*)ctxt;

    SHIGH("max9296_sensor_start_stream()");

    //Now start the cameras
    for (i = 0; i < pCtxt->num_supported_sensors; i++)
    {
        if ((1 << i) & src_id_mask)
        {
            if (SENSOR_STATE_INITIALIZED == pCtxt->max9296_sensors[i].state)
            {
                SENSOR_WARN("starting slave %x", pCtxt->max9296_sensors[i].serializer_alias);
                {
                    CameraLockMutex(pCtxt->mutex);

                    //Only write to camera if sender
                    if (!pCtxt->max9296_config.opMode)
                    {
                        pCtxt->max9296_sensors[i].sensor->start_link(pCtxt, i);
                    }

                   CameraUnlockMutex(pCtxt->mutex);
                }

                pCtxt->max9296_sensors[i].state = SENSOR_STATE_STREAMING;
                started_mask |= (1 << i);
            }
            else
            {
                /*TODO: change this to SERR once we limit which slaves to start*/
                SHIGH("sensor 0x%x not ready to start (state=%d) - bad state",
                        pCtxt->max9296_sensors[i].serializer_alias, pCtxt->max9296_sensors[i].state);
            }
        }
    }


    if (!rc &&
        MAX9296_STATE_INITIALIZED == pCtxt->state &&
        started_mask)
    {
#ifdef MAX9296_ENABLE_INTR_HANDLER
        unsigned short link_src;
        bool err_flag = false;
        max9296_intr_read_global_error(pCtxt, &err_flag);
        if (err_flag)
        {
            max9296_intr_clear_cnt(pCtxt);
            max9296_intr_read_status(pCtxt, &link_src);
        }
#endif /*MAX9296_ENABLE_INTR_HANDLER*/

        CameraLockMutex(pCtxt->mutex);
        //@todo: dynamically only start needed streams
        pCtxt->max9296_reg_setting.reg_array = max9296_start_reg_array;
        pCtxt->max9296_reg_setting.size = STD_ARRAY_SIZE(max9296_start_reg_array);

        SHIGH("starting deserializer");
        //Start the deserialzer
        if ((rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(
                    pCtxt->ctrl,
                    pCtxt->slave_addr,
                    &pCtxt->max9296_reg_setting)))
        {
            SERR("Failed to start de-serializer(0x%x)", pCtxt->slave_addr);
        }
        CameraUnlockMutex(pCtxt->mutex);

        pCtxt->streaming_src_mask |= started_mask;
        pCtxt->state = MAX9296_STATE_STREAMING;
    }

    CameraLogEvent(CAMERA_SENSOR_EVENT_STREAM_START, 0, 0);
    SHIGH("max9296(0x%x) streaming...", pCtxt->slave_addr);

    return rc;
}

static int max9296_sensor_stop_stream(void* ctxt, unsigned int src_id_mask)
{
    int rc = 0;
    unsigned int i;
    max9296_context_t* pCtxt = (max9296_context_t*)ctxt;

    SHIGH("max9296_sensor_stop_stream()");

    /*stop transmitter first if no more clients*/
    if (!rc && MAX9296_STATE_STREAMING == pCtxt->state)
    {
        pCtxt->streaming_src_mask &= (~src_id_mask);
        SHIGH("stopping max9296 0x%x transmitter (%x)", pCtxt->slave_addr, pCtxt->streaming_src_mask);

        /*stop if no slaves streaming*/
        if (!pCtxt->streaming_src_mask)
        {
            pCtxt->max9296_reg_setting.reg_array = max9296_stop_reg_array;
            pCtxt->max9296_reg_setting.size = STD_ARRAY_SIZE(max9296_stop_reg_array);
            CameraLockMutex(pCtxt->mutex);
            if ((rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(
                    pCtxt->ctrl,
                    pCtxt->slave_addr,
                    &pCtxt->max9296_reg_setting)))
            {
                SERR("Failed to stop de-serializer(0x%x)", pCtxt->slave_addr);
            }
            CameraUnlockMutex(pCtxt->mutex);
            pCtxt->state = MAX9296_STATE_INITIALIZED;
        }
    }

    /*then stop slaves*/
    for (i = 0; i < pCtxt->num_supported_sensors; i++)
    {
        if ((1 << i) & src_id_mask)
        {
            SHIGH("stopping slave %x", pCtxt->max9296_sensors[i].serializer_alias);

            CameraLockMutex(pCtxt->mutex);

            rc = pCtxt->max9296_sensors[i].sensor->stop_link(pCtxt, i);

            CameraUnlockMutex(pCtxt->mutex);
            if (rc)
            {
                /*TODO: change this to SERR once we limit which slaves to stop*/
                SHIGH("sensor 0x%x not in state to stop (state=%d) - bad state",
                        pCtxt->max9296_sensors[i].sensor_alias, pCtxt->max9296_sensors[i].state);
            }
        }
    }

    /* TODO: cleanup in case of failure */

    CameraLogEvent(CAMERA_SENSOR_EVENT_STREAM_STOP, 0, 0);
    SHIGH("max9296(0x%x) stopped", pCtxt->slave_addr);

    return rc;
}

static int max9296_sensor_set_platform_func_table(void* ctxt, sensor_platform_func_table_t* table)
{
    max9296_context_t* pCtxt = (max9296_context_t*)ctxt;

    if (!pCtxt->platform_fcn_tbl_initialized)
    {
        if (!table || !table->i2c_slave_write_array || !table->i2c_slave_read)
        {
            SERR("Invalid i2c func table param");
            return -1;
        }

        pCtxt->platform_fcn_tbl = *table;
        pCtxt->platform_fcn_tbl_initialized = 1;
        SLOW("i2c func table set");
    }

    return 0;
}

static int max9296_calculate_exposure(void* ctxt, unsigned int src_id, sensor_exposure_info_t* exposure_info)
{
    max9296_context_t* pCtxt = (max9296_context_t*)ctxt;
    int rc = 0;

    if (src_id < pCtxt->num_supported_sensors)
    {
        if (pCtxt->max9296_sensors[src_id].sensor &&
            pCtxt->max9296_sensors[src_id].sensor->calculate_exposure)
        {
            rc = pCtxt->max9296_sensors[src_id].sensor->calculate_exposure(pCtxt, src_id, exposure_info);
        }
    }
    else
    {
        SERR("invalid src_id %d", src_id);
        rc = -1;
    }

    return rc;
}


static int max9296_sensor_exposure_config(void* ctxt, unsigned int src_id, sensor_exposure_info_t* exposure_info)
{
    max9296_context_t* pCtxt = (max9296_context_t*)ctxt;
    int rc = 0;

    if (src_id < pCtxt->num_supported_sensors)
    {
        if (pCtxt->max9296_sensors[src_id].sensor &&
            pCtxt->max9296_sensors[src_id].sensor->apply_exposure)
        {
            rc = pCtxt->max9296_sensors[src_id].sensor->apply_exposure(pCtxt, src_id, exposure_info);
        }
    }
    else
    {
        SERR("invalid src_id %d", src_id);
        rc = -1;
    }

    return rc;
}

static int max9296_sensor_hdr_exposure_config(void* ctxt, unsigned int src_id, qcarcam_hdr_exposure_config_t* hdr_exposure)
{
    max9296_context_t* pCtxt = (max9296_context_t*)ctxt;
    int rc = 0;

    if (src_id < pCtxt->num_supported_sensors)
    {
        if (pCtxt->max9296_sensors[src_id].sensor &&
            pCtxt->max9296_sensors[src_id].sensor->apply_hdr_exposure)
        {
            rc = pCtxt->max9296_sensors[src_id].sensor->apply_hdr_exposure(pCtxt, src_id, hdr_exposure);
        }
    }
    else
    {
        SERR("invalid src_id %d", src_id);
        rc = -1;
    }

    return rc;
}

static int max9296_sensor_gamma_config(void* ctxt, unsigned int src_id, qcarcam_gamma_config_t* gamma)
{
    max9296_context_t* pCtxt = (max9296_context_t*)ctxt;
    int rc = 0;

    if (src_id < pCtxt->num_supported_sensors)
    {
        if (pCtxt->max9296_sensors[src_id].sensor &&
            pCtxt->max9296_sensors[src_id].sensor->apply_gamma)
        {
            rc = pCtxt->max9296_sensors[src_id].sensor->apply_gamma(pCtxt, src_id, gamma);
        }
        else
        {
            SERR("Unsupported gamma config for %d", src_id);
            rc = -1;
        }
    }
    else
    {
        SERR("invalid src_id %d", src_id);
        rc = -1;
    }

    return rc;
}

static int max9296_sensor_set_vendor_param(void* ctxt, unsigned int src_id, qcarcam_vendor_param_t* param)
{
    max9296_context_t* pCtxt = (max9296_context_t*)ctxt;
    int rc = 0;
    CAM_UNUSED(src_id);

    SHIGH("data[0]= %u data[1]= %u", param->data[0], param->data[1]);
    pCtxt->platform_fcn_tbl.vendor_event_cb(pCtxt->ctrl, src_id, param);


    return rc;
}


static int max9296_sensor_s_param(void* ctxt, qcarcam_param_t id, unsigned int src_id, void* param)
{
    int rc = 0;

    if (ctxt == NULL)
    {
        SERR("Invalid ctxt");
        return -1;
    }

    if (param == NULL)
    {
        SERR("Invalid params");
        return -1;
    }

    switch(id)
    {
        case QCARCAM_PARAM_GAMMA:
            rc = max9296_sensor_gamma_config(ctxt, src_id, (qcarcam_gamma_config_t*)param);
            break;
        case QCARCAM_PARAM_VENDOR:
            rc = max9296_sensor_set_vendor_param(ctxt, src_id, (qcarcam_vendor_param_t*)param);
            break;
        default:
            SERR("Param not supported = %d", id);
            rc = -1;
            break;
    }
    return rc;
}

static int max9296_sensor_get_vendor_param(void* ctxt, unsigned int src_id, qcarcam_vendor_param_t* param)
{
    max9296_context_t* pCtxt = (max9296_context_t*)ctxt;
    int rc = 0;
    CAM_UNUSED(src_id);

    SHIGH("data[0] = %u", param->data[0]);

    param->data[1] = pCtxt->revision;
    return rc;
}

static int max9296_sensor_g_param(void* ctxt, qcarcam_param_t id, unsigned int src_id, void* param)
{
    int rc = 0;

    if (ctxt == NULL)
    {
        SERR("Invalid ctxt");
        return -1;
    }

    if (param == NULL)
    {
        SERR("Invalid params");
        return -1;
    }

    switch(id)
    {
        case QCARCAM_PARAM_VENDOR:
            rc = max9296_sensor_get_vendor_param(ctxt, src_id, (qcarcam_vendor_param_t*)param);
            break;
        default:
            SERR("Param not supported = %d", id);
            rc = -1;
            break;
    }
    return rc;

}


/**
 * FUNCTION: CameraSensorDevice_Open_max9296
 *
 * DESCRIPTION: Entry function for device driver framework
 **/
CAM_API CameraResult CameraSensorDevice_Open_max9296(CameraDeviceHandleType** ppNewHandle,
        CameraDeviceIDType deviceId)
{
    sensor_lib_interface_t sensor_lib_interface = {
            .sensor_open_lib = max9296_sensor_open_lib,
    };

    return CameraSensorDevice_Open(ppNewHandle, deviceId, &sensor_lib_interface);
}

