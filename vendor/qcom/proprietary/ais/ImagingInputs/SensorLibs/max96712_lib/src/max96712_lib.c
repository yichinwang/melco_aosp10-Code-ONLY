/**
 * @file max96712_lib.c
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

#include "CameraSensorDeviceInterface.h"
#include "CameraEventLog.h"
#include "max96712_lib.h"

#include "max9295_sensor.h"
#include "max96705_sensor.h"

#define MAX96712_ENABLE_CONFIG_PARSER

#ifdef MAX96712_ENABLE_CONFIG_PARSER
/* INI file parser header file                                                */
#include "inifile_parser.h"

/* Input INI file to be parsed                                                */
#define FILE_NAME    "/data/misc/camera/qcarcam_config.ini"

#endif /* MAX96712_ENABLE_CONFIG_PARSER */

static int max96712_sensor_close_lib(void* ctxt);
static int max96712_sensor_power_suspend(void* ctxt, CameraPowerEventType powerEventId);
static int max96712_sensor_power_resume(void* ctxt, CameraPowerEventType powerEventId);
static int max96712_sensor_detect_device(void* ctxt);
static int max96712_sensor_detect_device_channels(void* ctxt);
static int max96712_sensor_init_setting(void* ctxt);
static int max96712_sensor_set_channel_mode(void* ctxt, unsigned int src_id_mask, unsigned int mode);
static int max96712_sensor_start_stream(void* ctxt, unsigned int src_id_mask);
static int max96712_sensor_stop_stream(void* ctxt, unsigned int src_id_mask);
static int max96712_sensor_set_platform_func_table(void* ctxt, sensor_platform_func_table_t* table);

/*
 * Describes the Deserializer settings
 */
static sensor_lib_t sensor_lib_ptr =
{
    .sensor_slave_info =
    {
       .sensor_name = SENSOR_MODEL,
       .slave_addr = MSM_DES_0_WRITE_SLAVEADDR,
       .i2c_freq_mode = SENSOR_I2C_MODE_CUSTOM,
       .addr_type = CAMERA_I2C_WORD_ADDR,
       .data_type = CAMERA_I2C_BYTE_DATA,
       .sensor_id_info =
       {
         .sensor_id_reg_addr = 0x00,
         .sensor_id = MSM_DES_0_WRITE_SLAVEADDR,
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
            .delay = 1,
          },
          {
            .seq_type = CAMERA_POW_SEQ_GPIO,
            .seq_val = CAMERA_GPIO_RESET,
            .config_val = GPIO_OUT_LOW,
            .delay = 10,
          },
          {
            .seq_type = CAMERA_POW_SEQ_GPIO,
            .seq_val = CAMERA_GPIO_RESET,
            .config_val = GPIO_OUT_HIGH,
            .delay = 400,
          },
        },
        .size_up = 3,
        .power_down_setting_a =
        {
          {
            .seq_type = CAMERA_POW_SEQ_VREG,
            .seq_val = CAMERA_VDIG,
            .config_val = GPIO_OUT_LOW,
            .delay = 0,
          },
        },
        .size_down = 1,
      },
      .is_init_params_valid = 1,
    },
    .csi_params =
    {
      .lane_cnt = 4, /*4 lane mode is selected */
      .settle_cnt = 0xE,
      .lane_mask = 0x1F,
      .combo_mode = 0,
      .is_csi_3phase = 0,
    },
    .sensor_close_lib = max96712_sensor_close_lib,
    .sensor_capability = 0,
    /*custom functions that were defined in the driver */
    .sensor_custom_func =
    {
      .sensor_set_platform_func_table = &max96712_sensor_set_platform_func_table,
      .sensor_power_suspend = &max96712_sensor_power_suspend,
      .sensor_power_resume = &max96712_sensor_power_resume,
      .sensor_detect_device = &max96712_sensor_detect_device,
      .sensor_detect_device_channels = &max96712_sensor_detect_device_channels,
      .sensor_init_setting = &max96712_sensor_init_setting,
      .sensor_set_channel_mode = &max96712_sensor_set_channel_mode,
      .sensor_start_stream = &max96712_sensor_start_stream,
      .sensor_stop_stream = &max96712_sensor_stop_stream,
    },
    .use_sensor_custom_func = TRUE,
};

/*
 * Describes the sensor Id for each Deserializer
 */
static max96712_topology_config_t default_config =
{
    /* ToDo: Change the ID once the camera connection is fixed
        for each Deseializer */
    .opMode = MAXIM_OP_MODE_DEFAULT,
    .num_of_cameras = 4,
    .parking_mode = 1,
    .traffic_jam_assist = 1,
    .highway_assist = 1,
    .sensor_id_des_0 = {
        MAXIM_SENSOR_ID_ISX019,
        MAXIM_SENSOR_ID_ISX019,
        MAXIM_SENSOR_ID_ISX019,
        MAXIM_SENSOR_ID_ISX019,
    },
    .sensor_id_des_1 = {
        MAXIM_SENSOR_ID_IMX390,
        MAXIM_SENSOR_ID_IMX390,
        MAXIM_SENSOR_ID_IMX390,
        MAXIM_SENSOR_ID_IMX390,
    },
    .sensor_id_des_2 = {
        MAXIM_SENSOR_ID_IMX390,
        MAXIM_SENSOR_ID_IMX390,
        MAXIM_SENSOR_ID_IMX390,
        MAXIM_SENSOR_ID_IMX390,
    },
    /* Set 1 for starting the camera
     * from particular link*/
    .parking_mode_id = {
        .deser_0_start ={
            1, 1, 1, 1,
        },
        .deser_1_start ={
            0, 0, 0, 0,
        },
        .deser_2_start ={
            0, 0, 0, 0,
        },
    },
    .highway_assist_id = {
        .deser_0_start ={
            0, 0, 0, 0,
        },
        .deser_1_start ={
            1, 1, 1, 1,
        },
        .deser_2_start ={
            0, 0, 0, 0,
        },
    },
    .traffic_jam_assist_id = {
        .deser_0_start ={
            0, 0, 0, 0,
        },
        .deser_1_start ={
            0, 0, 0, 0,
        },
        .deser_2_start ={
            1, 1, 1, 1,
        },
    },
};

static struct camera_i2c_reg_setting cam_ser_reg_setting =
{
    .reg_array = NULL,
    .size = 0,
    .addr_type = CAMERA_I2C_WORD_ADDR,
    .data_type = CAMERA_I2C_BYTE_DATA,
};

/*
 * Describes sensor-specific information for each connected sensor to De-serilizer
 */
static max96712_sensor_info_t max96712_sensors_init_table[] =
{
    {
      .state = SENSOR_STATE_INVALID,
      .serializer_addr = MSM_DES_0_ADDR_CAM_SER_0,
      .sensor_addr = MSM_DES_0_ADDR_CAM_SNSR_0,
    },
    {
      .state = SENSOR_STATE_INVALID,
      .serializer_addr = MSM_DES_0_ADDR_CAM_SER_1,
      .sensor_addr = MSM_DES_0_ADDR_CAM_SNSR_1,
    },
    {
      .state = SENSOR_STATE_INVALID,
      .serializer_addr = MSM_DES_0_ADDR_CAM_SER_2,
      .sensor_addr = MSM_DES_0_ADDR_CAM_SNSR_2,
    },
    {
      .state = SENSOR_STATE_INVALID,
      .serializer_addr = MSM_DES_0_ADDR_CAM_SER_3,
      .sensor_addr = MSM_DES_0_ADDR_CAM_SNSR_3,
  },
};

/*
 * Describes the register configuration macros for Deserializer.
 */
static struct camera_i2c_reg_array max96712_mode_split_receiver[] = CAM_DES_INIT_SPLITTER_MODE_RECEIVER;
static struct camera_i2c_reg_array max96712_mode_split_sender[] = CAM_DES_INIT_SPLITTER_MODE_SENDER;
static struct camera_i2c_reg_array max96712_0_init_settings[] = CAM_DES0_INIT;
static struct camera_i2c_reg_array max96712_mode_link_receiver[] = CAM_DES_INIT_LINK_MODE_RECEIVER;
static struct camera_i2c_reg_array max96712_start_reg_array[] = CAM_DES_START;
static struct camera_i2c_reg_array max96712_stop_reg_array[] = CAM_DES_STOP;
static struct camera_i2c_reg_array max96712_reg_array_disable_reverse[] = CAM_DES_DISABLE_I2C_REVERSE;
static struct camera_i2c_reg_array max96712_setup0_gmsl1[] = CAM_DES_SETUP0_GMSL1;
static struct camera_i2c_reg_array max96712_setup1_gmsl1[] = CAM_DES_SETUP1_GMSL1;
static struct camera_i2c_reg_array max96712_setup1a_gmsl1[] = CAM_DES_SETUP1a_GMSL1;
static struct camera_i2c_reg_array max96712_setup2_gmsl1[] = CAM_DES_SETUP2_GMSL1;
static struct camera_i2c_reg_array max96712_setup3_gmsl1[] = CAM_DES_SETUP3_GMSL1;
static struct camera_i2c_reg_array max96712_setup5_gmsl1[] = CAM_DES_SETUP5_GMSL1;

#define ADD_I2C_REG_ARRAY(_a_, _size_, _addr_, _val_, _delay_) \
do { \
    _a_[_size_].reg_addr = _addr_; \
    _a_[_size_].reg_data = _val_; \
    _a_[_size_].delay = _delay_; \
    _size_++; \
} while(0)


#ifdef MAX96712_ENABLE_CONFIG_PARSER
/**
 * FUNCTION: ini_parser_cb
 *
 * DESCRIPTION: call-back functionality, will be invoked from the inifile parser
 *              and updates the config structure members
 **/
static int ini_parser_cb(void* config, const char* section, const char* param_name,
                   char* param_value, int id)
{
    max96712_topology_config_t* pconfig = (max96712_topology_config_t*)config;
    const char* def_sec1 = "topology"; // exact section name and param names to be provided in .ini file
    int i = 0;

    #define MATCH(s, n) strcmp(section, s) == 0 && strcmp(param_name, n) == 0
    if (MATCH(def_sec1, "op_mode"))
    {
        pconfig->opMode = strtoul(param_value, NULL, 0);
    }
    else if (MATCH(def_sec1, "num_of_cameras"))
    {
        pconfig->num_of_cameras = atoi(param_value);
    }
    else if (MATCH (def_sec1, "Deserializer1") && (id == 3))
    {
       /* ToDo: Optimize the code by adding
        * the atoi logic in one function */
        for (i = 0; param_value[i] != '\0' ; i++)
        {
            if(*(param_value + i) != ' ')
            {
                static int j = 0;
                pconfig->sensor_id_des_0[j]  = (*(param_value + i) - 48);
                j++;
            }
        }
    }
    else if (MATCH (def_sec1, "Deserializer2")  && (id == 0))
    {
        for (i = 0; param_value[i] != '\0'; i++)
        {
            if(*(param_value + i) != ' ')
            {
                static int j = 0;
                pconfig->sensor_id_des_1[j]  = (*(param_value + i) - 48);
                j++;
            }
        }
    }
    else if (MATCH (def_sec1, "Deserializer3")  && (id == 1))
    {
        for (i = 0; i < param_value[i] != '\0'; i++)
        {
            if(*(param_value + i) != ' ')
            {
                static int j = 0;
                pconfig->sensor_id_des_2[j]  = (*(param_value + i) - 48);
                j++;
            }
        }
    }
    else if (MATCH (def_sec1, "Parking Mode") && (id == 3))
    {
        pconfig->parking_mode = atoi(param_value);
    }
    else if (MATCH (def_sec1, "Parking_Mode_Port1") && (id == 3))
    {
        for (i = 0; i < param_value[i] != '\0'; i++)
        {
            if(*(param_value + i) != ' ')
            {
                static int j = 0;
                pconfig->parking_mode_id.deser_0_start[j] =
                   (*(param_value + i) - 48);
                j++;
            }
        }
    }
    else if (MATCH (def_sec1, "HWC"))
    {
        pconfig->highway_assist = atoi(param_value);
    }
    else if(MATCH (def_sec1, "HWC_Port2") && (id == 0))
    {
       /* ToDo: Optimize the code by adding
	* the atoi logic in one function */
        for (i = 0; i < param_value[i] != '\0'; i++)
        {
            if(*(param_value + i) != ' ')
            {
                static int j = 0;
                pconfig->highway_assist_id.deser_1_start[j] =
                    (*(param_value + i) - 48);
                j++;
             }
        }
    }
    else if(MATCH (def_sec1, "HWC_Port3") && (id == 1))
    {
        for (i = 0; i < param_value[i] != '\0'; i++)
        {
            if(*(param_value + i) != ' ')
            {
                static int j = 0;
                pconfig->highway_assist_id.deser_2_start[j] =
                    (*(param_value + i) - 48);
                j++;
            }
        }
    }
    else if (MATCH (def_sec1, "TJC"))
    {
        pconfig->traffic_jam_assist = atoi(param_value);
    }
    else if(MATCH (def_sec1, "TJC_Port2") && (id == 0))
    {
        for (i = 0; i < param_value[i] != '\0'; i++)
        {
            if(*(param_value + i) != ' ')
            {
                static int j = 0;
                pconfig->traffic_jam_assist_id.deser_1_start[j] = (*(param_value + i) - 48);
                j++;
            }
        }
    }
    else if(MATCH (def_sec1, "TJC_Port3")  && (id == 1))
    {
        for (i = 0; i < param_value[i] != '\0'; i++)
        {
            if(*(param_value + i) != ' ')
            {
                static int j = 0;
                pconfig->traffic_jam_assist_id.deser_2_start[j] =
                    (*(param_value + i) - 48);
                j++;
            }
        }
    }
    else
    {
        return 0;  /* unknown section/name, error */
    }

    printf("Identified section = %s, param_name = %s\n", section, param_name);
    return 1;
}
#endif

/**
 * FUNCTION: max96712_read_ini_file
 *
 * DESCRIPTION: Parsing the parameters from INI file and in case of error
 * using the default parameter
 **/
int max96712_read_ini_file(max96712_context_t * pCtxt, int subdev_id)
{
#ifdef MAX96712_ENABLE_CONFIG_PARSER
    FILE* fp;
    int error = 0;
    const char* filename = FILE_NAME;

    fp = fopen(filename, "r");
    if (!fp)
    {
        printf("Couldn't open %s\n", filename);
        error = -1;
        goto def_set;
    }

    inifile_parser(fp, ini_parser_cb, &pCtxt->max96712_config, subdev_id);

    printf("topology section params: op_mode = %d, No_of_camera %d Parking_mode = %d \n traffic_assist_mode = %d \n Highway assist mode = %d",
            pCtxt->max96712_config.opMode,
            pCtxt->max96712_config.num_of_cameras,
            pCtxt->max96712_config.parking_mode,
            pCtxt->max96712_config.traffic_jam_assist,
            pCtxt->max96712_config.highway_assist
            );

    /* checking valid ranges */
    if(pCtxt->max96712_config.opMode < 0 || pCtxt->max96712_config.opMode > 1)
    {
        printf("Unsupported value of opMode param value = %d\n", pCtxt->max96712_config.opMode);
        error = -1;
        goto def_set;
    }

    if(pCtxt->max96712_config.num_of_cameras != 1 &&
            pCtxt->max96712_config.num_of_cameras != 2 &&
            pCtxt->max96712_config.num_of_cameras != 4)
    {
        printf("Unsupported value of num_of_cameras param value = %d\n", pCtxt->max96712_config.num_of_cameras);
        error = -1;
        goto def_set;
    }

def_set:
    if(error)
    {
        memcpy(&pCtxt->max96712_config, &default_config, sizeof(max96712_topology_config_t));
        printf("using default topology params: %d, %d\n",
                pCtxt->max96712_config.opMode,
                pCtxt->max96712_config.num_of_cameras
                );
    }

    if(fp)
        fclose(fp);
#else
    pCtxt->max96712_config = default_config;
#endif
    return 0;
}


/**
 * FUNCTION:  max96712_sensor_open_lib
 *
 * DESCRIPTION:  Open sensor library (libais_max96712.so),
 *               an instance of structure max96712_context_t is created for each De-serilizer,
 *               updating Sensor init table of each De-serilizer accordingly
 **/
static void* max96712_sensor_open_lib(void* ctrl, void* arg)
{
    unsigned int i = 0;
    SHIGH("max96712_sensor_open_lib()");

    if (ctrl == NULL || arg == NULL)
    {
       SERR("Invalid pointer ctrl = 0x%x arg = 0x%x", ctrl, arg);
       return NULL;
    }

    sensor_open_lib_t* device_info = (sensor_open_lib_t*)arg;

    max96712_context_t* pCtxt = calloc(1, sizeof(max96712_context_t));
    if(pCtxt ==  NULL)
    {
        SERR("Unable to allocate memory for max96712 context");
        return NULL;
    }

    max96712_read_ini_file(pCtxt,device_info->config->subdevId );

    memcpy(&pCtxt->sensor_lib, &sensor_lib_ptr, sizeof(pCtxt->sensor_lib));
    memcpy(&pCtxt->max96712_sensors, max96712_sensors_init_table, sizeof(pCtxt->max96712_sensors));

    pCtxt->ctrl = ctrl;
    pCtxt->sensor_lib.sensor_slave_info.camera_id = device_info->cameraId;
    pCtxt->state = MAX96712_STATE_INVALID;

    /*default to dev id 0*/
    switch (device_info->config->subdevId)
    {
        case 0:
            /* As deserializer 2 is connected on CSI 0 */
            SHIGH("==== DESERIALIZER 2 ====\n");
            pCtxt->num_supported_sensors = MAXIM_LINK_MAX;
            pCtxt->read_slave_addr = MSM_DES_1_READ_SLAVEADDR;
            pCtxt->write_slave_addr = MSM_DES_1_WRITE_SLAVEADDR;
            pCtxt->max96712_sensors[0].serializer_addr = MSM_DES_1_ADDR_CAM_SER_0;
            pCtxt->max96712_sensors[1].serializer_addr = MSM_DES_1_ADDR_CAM_SER_1;
            pCtxt->max96712_sensors[2].serializer_addr = MSM_DES_1_ADDR_CAM_SER_2;
            pCtxt->max96712_sensors[3].serializer_addr = MSM_DES_1_ADDR_CAM_SER_3;
            pCtxt->max96712_sensors[0].sensor_addr = MSM_DES_1_ADDR_CAM_SNSR_0;
            pCtxt->max96712_sensors[1].sensor_addr = MSM_DES_1_ADDR_CAM_SNSR_1;
            pCtxt->max96712_sensors[2].sensor_addr = MSM_DES_1_ADDR_CAM_SNSR_2;
            pCtxt->max96712_sensors[3].sensor_addr = MSM_DES_1_ADDR_CAM_SNSR_3;
            memcpy(&pCtxt->max96712_config.sensor_id, &pCtxt->max96712_config.sensor_id_des_1,
                MAXIM_LINK_MAX * sizeof(pCtxt->max96712_config.sensor_id[0]));
        break;
        case 1:
            /* As deserializer 3 is connected on CSI 1 */
            SHIGH("==== DESERIALIZER 3 ====\n");
            pCtxt->num_supported_sensors = MAXIM_LINK_MAX;
            pCtxt->read_slave_addr = MSM_DES_2_READ_SLAVEADDR;
            pCtxt->write_slave_addr = MSM_DES_2_WRITE_SLAVEADDR;
            pCtxt->max96712_sensors[0].serializer_addr = MSM_DES_2_ADDR_CAM_SER_0;
            pCtxt->max96712_sensors[1].serializer_addr = MSM_DES_2_ADDR_CAM_SER_1;
            pCtxt->max96712_sensors[2].serializer_addr = MSM_DES_2_ADDR_CAM_SER_2;
            pCtxt->max96712_sensors[3].serializer_addr = MSM_DES_2_ADDR_CAM_SER_3;
            pCtxt->max96712_sensors[0].sensor_addr = MSM_DES_2_ADDR_CAM_SNSR_0;
            pCtxt->max96712_sensors[1].sensor_addr = MSM_DES_2_ADDR_CAM_SNSR_1;
            pCtxt->max96712_sensors[2].sensor_addr = MSM_DES_2_ADDR_CAM_SNSR_2;
            pCtxt->max96712_sensors[3].sensor_addr = MSM_DES_2_ADDR_CAM_SNSR_3;
            memcpy(&pCtxt->max96712_config.sensor_id, &pCtxt->max96712_config.sensor_id_des_2,
                MAXIM_LINK_MAX * sizeof(pCtxt->max96712_config.sensor_id[0]));
        break;
        case 3:
            /* As deserializer 1 is connected on CSI 3 */
            SHIGH("==== DESERIALIZER 1 ====\n");
            pCtxt->num_supported_sensors = MAXIM_LINK_MAX;
            pCtxt->read_slave_addr = MSM_DES_0_READ_SLAVEADDR;
            pCtxt->write_slave_addr = MSM_DES_0_WRITE_SLAVEADDR;
            pCtxt->max96712_sensors[0].serializer_addr = MSM_DES_0_ADDR_CAM_SER_0;
            pCtxt->max96712_sensors[1].serializer_addr = MSM_DES_0_ADDR_CAM_SER_1;
            pCtxt->max96712_sensors[2].serializer_addr = MSM_DES_0_ADDR_CAM_SER_2;
            pCtxt->max96712_sensors[3].serializer_addr = MSM_DES_0_ADDR_CAM_SER_3;
            pCtxt->max96712_sensors[0].sensor_addr = MSM_DES_0_ADDR_CAM_SNSR_0;
            pCtxt->max96712_sensors[1].sensor_addr = MSM_DES_0_ADDR_CAM_SNSR_1;
            pCtxt->max96712_sensors[2].sensor_addr = MSM_DES_0_ADDR_CAM_SNSR_2;
            pCtxt->max96712_sensors[3].sensor_addr = MSM_DES_0_ADDR_CAM_SNSR_3;
            memcpy(&pCtxt->max96712_config.sensor_id, &pCtxt->max96712_config.sensor_id_des_0,
                MAXIM_LINK_MAX * sizeof(pCtxt->max96712_config.sensor_id[0]));
        break;
        default:
            SERR("Invalid Subdev Id %d",device_info->config->subdevId);
            free(pCtxt);
            /* Returning invalid context as deserializer
             * selection is not proper */
            return NULL;
    }
    pCtxt->max96712_reg_setting.addr_type = CAMERA_I2C_WORD_ADDR;
    pCtxt->max96712_reg_setting.data_type = CAMERA_I2C_BYTE_DATA;

    for (i = 0; i < pCtxt->num_supported_sensors; i++)
    {
        pCtxt->max96712_sensors[i].state = SENSOR_STATE_INVALID;
    }

    pCtxt->subdev_id = device_info->config->subdevId;
    pCtxt->sensor_lib.sensor_slave_info.sensor_id_info.sensor_id = pCtxt->write_slave_addr;

    return pCtxt;
}

/**
 * FUNCTION: max96712_sensor_close_lib
 *
 * DESCRIPTION: Closes the instance sensor library (libais_max96712.so).
 *              Free the all allocated memory.
 **/
static int max96712_sensor_close_lib(void* ctxt)
{
    SHIGH("max96712_sensor_close_lib()");
    if(ctxt != NULL)
    {
        free(ctxt);
    }
    return 0;
}

int ser_addr_translation(max96712_context_t* pCtxt, int i)
{
    int rc = 0;

    max96712_sensor_info_t* pSensor = &pCtxt->max96712_sensors[0];

    switch(i)
    {
        case 0:
             rc = pSensor->sensor->linkA_translate(pCtxt);
             break;
        case 1:
             rc = pSensor->sensor->linkB_translate(pCtxt);
             break;
        case 2:
             rc = pSensor->sensor->linkC_translate(pCtxt);
             break;
        case 3:
             rc = pSensor->sensor->linkD_translate(pCtxt);
             break;
    }
    return rc;
}

/**
 * FUNCTION: max96712_set_init_sequence
 *
 * DESCRIPTION: Write the Register configuration for Deserializer according to selected mode.
 **/
static int max96712_set_init_sequence(max96712_context_t* pCtxt)
{
    int rc = 0;
    SENSOR_HIGH("max96712_set_init_sequence()");

    if(pCtxt == NULL)
    {
        SERR("Invalid pCtxt pointer (0x%x)",pCtxt);
        return -1;
    }

    if (pCtxt->max96712_config.opMode != MAXIM_OP_MODE_RECEIVER)
    {
        int i = 0;

        for (i = 0; i < MAXIM_LINK_MAX; i++)
        {
            max96712_sensor_info_t* pSensor = &pCtxt->max96712_sensors[i];
            if (pCtxt->sensor_lib.src_id_enable_mask & (1 << i))
            {
                rc = pSensor->sensor->init_link(pCtxt, i);
            }
        }
    }
    else //MAXIM_OP_MODE_RECEIVER
    {
        /* ToDo: For Broadcast */
    }

    /* Enable GMSL only for Deserializer 1 */
    if(pCtxt->subdev_id == DESER1_SUBDEV_ID)
    {
        max96712_sensor_info_t* pSensor = &pCtxt->max96712_sensors[0];
        pCtxt->max96712_reg_setting.reg_array = max96712_0_init_settings;
        pCtxt->max96712_reg_setting.size = STD_ARRAY_SIZE(max96712_0_init_settings);
        rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(
            pCtxt->ctrl, pCtxt->write_slave_addr, &pCtxt->max96712_reg_setting);
        if (rc)
        {
            SERR("Failed to init de-serializer(0x%x)", pCtxt->write_slave_addr);
        }

        rc = pSensor->sensor->gmsl_vsync_setup(pCtxt);
        if (rc)
        {
            SERR("Failed to setup vsync timing on deser 0x%x", pCtxt->write_slave_addr);
        }

        rc = pSensor->sensor->gmsl_turn_on_HV_EN(pCtxt);
        if (rc)
        {
            SERR("Failed to turn on HV EN on deser 0x%x", pCtxt->write_slave_addr);
        }

        pCtxt->max96712_reg_setting.reg_array = max96712_setup5_gmsl1;
        pCtxt->max96712_reg_setting.size = STD_ARRAY_SIZE(max96712_setup5_gmsl1);
        rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(
            pCtxt->ctrl, pCtxt->write_slave_addr, &pCtxt->max96712_reg_setting);
        if (rc)
        {
            SERR("Failed to write max96712_setup5_gmsl1 sequence on deserializer 0x%x", pCtxt->write_slave_addr);
        }

        rc = pSensor->sensor->enable_serialization(pCtxt);
        if(!rc)
        {
            // Read link lock for all the links
            pCtxt->max96712_reg_setting.reg_array[0].reg_addr = 0x0BCB; //link lock for link A
            if ((rc = pCtxt->platform_fcn_tbl.i2c_slave_read(pCtxt->ctrl, pCtxt->read_slave_addr,
                &pCtxt->max96712_reg_setting)))
            {
                SERR("Unable to read link A lock from the MAX96712 De-serialzer 0x%x",pCtxt->write_slave_addr);
            }

            pCtxt->max96712_reg_setting.reg_array[0].reg_addr = 0x0CCB; //link lock for link B
            if ((rc = pCtxt->platform_fcn_tbl.i2c_slave_read(pCtxt->ctrl, pCtxt->read_slave_addr,
                &pCtxt->max96712_reg_setting)))
            {
                SERR("Unable to read link B lock from the MAX96712 De-serialzer 0x%x",pCtxt->write_slave_addr);
            }

            pCtxt->max96712_reg_setting.reg_array[0].reg_addr = 0x0DCB; //link lock for link C
            if ((rc = pCtxt->platform_fcn_tbl.i2c_slave_read(pCtxt->ctrl, pCtxt->read_slave_addr,
                &pCtxt->max96712_reg_setting)))
            {
                SERR("Unable to read link C lock from the MAX96712 De-serialzer 0x%x",pCtxt->write_slave_addr);
            }

            pCtxt->max96712_reg_setting.reg_array[0].reg_addr = 0x0ECB; //link lock for link D
            if ((rc = pCtxt->platform_fcn_tbl.i2c_slave_read(pCtxt->ctrl, pCtxt->read_slave_addr,
                &pCtxt->max96712_reg_setting)))
            {
                SERR("Unable to read link D lock from the MAX96712 De-serialzer 0x%x",pCtxt->write_slave_addr);
            }
        }
        else
        {
           SERR("Serial Link not established \n");
        }
    }
    else
    {
        pCtxt->max96712_reg_setting.reg_array = max96712_mode_split_sender;
        pCtxt->max96712_reg_setting.size = STD_ARRAY_SIZE(max96712_mode_split_sender);
        rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(
            pCtxt->ctrl, pCtxt->write_slave_addr, &pCtxt->max96712_reg_setting);
        if (rc)
        {
            SERR("Failed to init de-serializer(0x%x)", pCtxt->write_slave_addr);
        }
    }

    if(!rc)
    {
        pCtxt->state = MAX96712_STATE_INITIALIZED;
    }

    return rc;
}

/**
*******************************************************************************
 * FUNCTION:    max96712_sensor_power_suspend
 *
 * DESCRIPTION: Change the state for MAX96712 as suspend
*******************************************************************************
**/
static int max96712_sensor_power_suspend(void* ctxt, CameraPowerEventType powerEventId)
{
    int rc = 0;
    if(ctxt == NULL)
    {
        SERR("Invalid Ctxt pointer (0x%x)", ctxt);
        return -1;
    }

    (void)powerEventId;
    max96712_context_t* pCtxt = (max96712_context_t*)ctxt;
    pCtxt->state = MAX96712_STATE_SUSPEND;

    return rc;
}

/**
*******************************************************************************
 * FUNCTION:    max96712_sensor_power_resume
 *
 * DESCRIPTION: Change the state for MAX96712 as resume after it suspended.
*******************************************************************************
**/
static int max96712_sensor_power_resume(void* ctxt, CameraPowerEventType powerEventId)
{
    int rc = 0;

    if(ctxt == NULL)
    {
        SERR("Invalid ctxt pointer (0x%x)", ctxt);
        return -1;
    }

    (void)powerEventId;
    max96712_context_t* pCtxt = (max96712_context_t*)ctxt;
    pCtxt->state = MAX96712_STATE_INITIALIZED;

    return rc;
}

/**
*******************************************************************************
 * FUNCTION:    max96712_setup_gmsl1
 *
 * DESCRIPTION:  Set up the gmsl link for deserializer1 to use isx019 camera
*******************************************************************************
**/
int max96712_setup_gmsl1(max96712_context_t* pCtxt)
{
    int rc = 0;

    SHIGH("max96712_setup_gmsl1");

    max96712_sensor_info_t* pSensor = &pCtxt->max96712_sensors[0];

    pCtxt->max96712_reg_setting.reg_array = max96712_setup0_gmsl1;
    pCtxt->max96712_reg_setting.size = STD_ARRAY_SIZE(max96712_setup0_gmsl1);
    rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(
                   pCtxt->ctrl, pCtxt->write_slave_addr, &pCtxt->max96712_reg_setting);
    if (rc)
    {
        SERR("Failed to write max96712_setup0_gmsl1 sequence on  0x%x", pCtxt->write_slave_addr);
    }

    rc = pSensor->sensor->turn_off_HIM(pCtxt);
    if(rc)
    {
        SERR("Failed to turn off HIM on 0x%x", pCtxt->write_slave_addr);
    }

    pCtxt->max96712_reg_setting.reg_array = max96712_setup1_gmsl1;
    pCtxt->max96712_reg_setting.size = STD_ARRAY_SIZE(max96712_setup1_gmsl1);
    rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(
                   pCtxt->ctrl, pCtxt->write_slave_addr, &pCtxt->max96712_reg_setting);
    if (rc)
    {
        SERR("Failed to write max96712_setup1_gmsl1 sequence on 0x%x", pCtxt->write_slave_addr);
    }

    pCtxt->max96712_reg_setting.reg_array = max96712_setup1a_gmsl1;
    pCtxt->max96712_reg_setting.size = STD_ARRAY_SIZE(max96712_setup1a_gmsl1);
    rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(
                   pCtxt->ctrl, pCtxt->write_slave_addr, &pCtxt->max96712_reg_setting);
    if (rc)
    {
        SERR("Failed to write max96712_setup1a_gmsl1 sequence on 0x%x", pCtxt->write_slave_addr);
    }

    rc = pSensor->sensor->configure_gmsl_link(pCtxt);
    if(rc)
    {
        SERR("Failed configured link on 0x%x", pCtxt->write_slave_addr);
    }

    pCtxt->max96712_reg_setting.reg_array = max96712_setup2_gmsl1;
    pCtxt->max96712_reg_setting.size = STD_ARRAY_SIZE(max96712_setup2_gmsl1);
    rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(
                   pCtxt->ctrl, pCtxt->write_slave_addr, &pCtxt->max96712_reg_setting);
    if (rc)
    {
        SERR("Failed to setup GMSL1 links on 0x%x", pCtxt->write_slave_addr);
    }

    rc = pSensor->sensor->turn_on_HIM(pCtxt);
    if(rc)
    {
        SERR("Failed to turn on HIM on 0x%x", pCtxt->write_slave_addr);
    }

    pCtxt->max96712_reg_setting.reg_array = max96712_setup3_gmsl1;
    pCtxt->max96712_reg_setting.size = STD_ARRAY_SIZE(max96712_setup3_gmsl1);
    rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(
                   pCtxt->ctrl, pCtxt->write_slave_addr, &pCtxt->max96712_reg_setting);
    if (rc)
    {
        SERR("Failed to setup GMSL1 links on 0x%x", pCtxt->write_slave_addr);
    }
    return rc;
}

/**
*******************************************************************************
 * FUNCTION:    max96712_sensor_remap_channels
 *
 * DESCRIPTION:  Decides the Connected Sensor ID.
 *               Enables link one by one and check for camera detection.
 *               Re-enables all De-serilizer links.
*******************************************************************************
**/
static int max96712_sensor_remap_channels(max96712_context_t* pCtxt)
{
    int rc = 0;
    int i = 0;

    if(pCtxt == NULL)
    {
        SERR("Invalid pCtxt pointer (0x%x)",pCtxt);
        return -1;
    }

    if (pCtxt->state != MAX96712_STATE_DETECTED)
    {
        SHIGH("max96712 0x%x not be detected - wrong state", pCtxt->write_slave_addr);
        return -1;
    }

    for (i = 0; i < MAXIM_LINK_MAX; i++)
    {
        max96712_sensor_info_t* pSensor = &pCtxt->max96712_sensors[i];
        static int execute_once =  0;
        switch (pCtxt->max96712_config.sensor_id[i])
        {
            case MAXIM_SENSOR_ID_ISX019:
                pSensor->sensor = &ser96705_info;
                /* Setup GMSL only for deseriializer 1
                 * below portion of code should execute once only as
                 * register settings are getting broadcasted for all ISX019 sensor
                 * */
                if(execute_once ==  0)
                {
                    SHIGH("MAXIM_SENSOR_ID_ISX019");
                    rc = max96712_setup_gmsl1(pCtxt);
                    if(rc)
                    {
                        SERR("Failed to setup GMSL1");
                        return rc;
                    }
                    else
                       execute_once++;
                }
            break;
            case MAXIM_SENSOR_ID_IMX490:
            case MAXIM_SENSOR_ID_IMX224:
            case MAXIM_SENSOR_ID_IMX390:
                SHIGH("MAXIM_SENSOR_ID_IMX390");
                pSensor->sensor = &ser9295_info;
            break;
            default:
                SERR("Slave ID %d NOT SUPPORTED", pCtxt->max96712_config.sensor_id[i]);
                pSensor->state = SENSOR_STATE_UNSUPPORTED;
            continue;
        }

        if (pSensor->sensor)
        {
            if(pCtxt->max96712_config.sensor_id[i] == MAXIM_SENSOR_ID_ISX019)
            {
                // Selection of link
                struct camera_i2c_reg_array write_regs[] = {
                    {0x0006, 0x0 | (1 << i), _max96712_select_link_delay_}
                };
                pCtxt->max96712_reg_setting.reg_array = write_regs;
                pCtxt->max96712_reg_setting.size = STD_ARRAY_SIZE(write_regs);
                if ((rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(pCtxt->ctrl, pCtxt->write_slave_addr, &pCtxt->max96712_reg_setting)))
                {
                    SERR("Unable to set deserailzer 0x%x I2C Mode Link %d. Fatal error!", pCtxt->write_slave_addr, i);
                    return rc;
                }
            }
            else
            {
                // Selection of link
                struct camera_i2c_reg_array write_regs[] = {
                    {0x0006, 0xF0 | (1 << i), _max96712_select_link_delay_}
                };
                pCtxt->max96712_reg_setting.reg_array = write_regs;
                pCtxt->max96712_reg_setting.size = STD_ARRAY_SIZE(write_regs);
                if ((rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(pCtxt->ctrl, pCtxt->write_slave_addr, &pCtxt->max96712_reg_setting)))
                {
                    SERR("Unable to set deserailzer 0x%x I2C Mode Link %d. Fatal error!", pCtxt->write_slave_addr, i);
                    return rc;
                }
            }

            rc = pSensor->sensor->detect(pCtxt, i);
            if (!rc)
            {
                pCtxt->max96712_sensors[i].state = SENSOR_STATE_DETECTED;
                pCtxt->sensor_lib.src_id_enable_mask |= (1 << i);
                pCtxt->num_connected_sensors++;
            }
            else
            {
                SERR("Unable to detect serailzer on 0x%x Link %d.",  pCtxt->max96712_sensors[i].serializer_addr, i);
            }

            if(pCtxt->max96712_config.sensor_id[i] == MAXIM_SENSOR_ID_ISX019)
            {
                if(pCtxt->max96712_sensors[i].state == SENSOR_STATE_DETECTED)
                {
                    rc = ser_addr_translation(pCtxt, i);
                    if (rc)
                    {
                       SERR("Failed to change SER addresses");
                    }
                }

                struct camera_i2c_reg_array write_regs1[] = {
                    {0x0006, 0x0F, _max96712_select_link_delay_}
                };
                pCtxt->max96712_reg_setting.reg_array = write_regs1;
                pCtxt->max96712_reg_setting.size = STD_ARRAY_SIZE(write_regs1);
                if ((rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(pCtxt->ctrl, pCtxt->write_slave_addr, &pCtxt->max96712_reg_setting)))
                {
                    SERR("Unable to re-enable all links on Deserializer 1");
                    return rc;
                }
            }
            else
            {
                struct camera_i2c_reg_array write_regs1[] = {
                    {0x0006, 0xFF, _max96712_select_link_delay_}
                };
                pCtxt->max96712_reg_setting.reg_array = write_regs1;
                pCtxt->max96712_reg_setting.size = STD_ARRAY_SIZE(write_regs1);
                if ((rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(pCtxt->ctrl, pCtxt->write_slave_addr, &pCtxt->max96712_reg_setting)))
                {
                    SERR("Unable to re-enable all links");
                    return rc;
                }
            }
        }
    }

    return rc;
}

/**
*******************************************************************************
 * FUNCTION:    max96712_sensor_detect_device
 *
 * DESCRIPTION: Detection of De-serilizer is done here,
                Reading chip id from MAX96712 register to decide chip revision.
*******************************************************************************
**/
static int max96712_sensor_detect_device(void* ctxt)
{
    int rc = 0;
    SHIGH("max96712_sensor_detect_device()");

    if(ctxt == NULL)
    {
        SERR("Invalid ctxt pointer (0x%x)",ctxt);
        return -1;
    }

    struct camera_i2c_reg_array dummy_reg[] = {{0, 0, 0}};
    max96712_context_t* pCtxt = (max96712_context_t*)ctxt;

    if (pCtxt->state >= MAX96712_STATE_DETECTED)
    {
        SHIGH("already detected");
        return 0;
    }

    if (!pCtxt->platform_fcn_tbl_initialized)
    {
        SERR("I2C function table not initialized");
        return -1;
    }

    //Detect MAX96712
    pCtxt->max96712_reg_setting.reg_array = dummy_reg;
    pCtxt->max96712_reg_setting.size = STD_ARRAY_SIZE(dummy_reg);
    pCtxt->max96712_reg_setting.reg_array[0].reg_addr = MSM_DES_CHIP_ID_REG_ADDR;
    if ((rc = pCtxt->platform_fcn_tbl.i2c_slave_read(pCtxt->ctrl, pCtxt->read_slave_addr,
              &pCtxt->max96712_reg_setting)))
    {
        SERR("Unable to read from the MAX96712 De-serialzer 0x%x (0x%08x)",
            pCtxt->write_slave_addr, pCtxt->sensor_lib.sensor_slave_info.camera_id);
        return rc;
    }

    if (MAXIM_OP_MODE_RECEIVER == pCtxt->max96712_config.opMode)
    {
        pCtxt->max96712_reg_setting.reg_array = max96712_reg_array_disable_reverse;
        pCtxt->max96712_reg_setting.size = STD_ARRAY_SIZE(max96712_reg_array_disable_reverse);

        // Disable any reverse channel for  I2C commands in case another board is connected to this board
        // Since the I2C addresses are common, this causes corruption in each other's programming
        // If this was a sender board then we don't want to disbale as we want to be able send I2C to cameras (so remove then)
        if ((rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(
                  pCtxt->ctrl,
                  pCtxt->write_slave_addr,
                  &pCtxt->max96712_reg_setting)))
        {
            SERR("Failed to disable reverse channel on msm deserializer(0x%x)", pCtxt->write_slave_addr);
            return rc;
        }
    }

    pCtxt->max96712_reg_setting.reg_array = dummy_reg;
    pCtxt->max96712_reg_setting.size = STD_ARRAY_SIZE(dummy_reg);
    pCtxt->max96712_reg_setting.reg_array[0].reg_addr = MSM_DES_REVISION_REG_ADDR;
    if ((rc = pCtxt->platform_fcn_tbl.i2c_slave_read( pCtxt->ctrl, pCtxt->read_slave_addr,
              &pCtxt->max96712_reg_setting)))
    {
        SERR("Failed to read de-serializer(0x%x) revision", pCtxt->write_slave_addr);
    }
    else
    {
        SHIGH("MAX96712 with revision %d detected!", pCtxt->revision);
        pCtxt->state = MAX96712_STATE_DETECTED;
    }
    return rc;
}

/**
***********************************************************************************
 * FUNCTION:    max96712_sensor_detect_device_channels
 *
 * DESCRIPTION: Fix the stream_id for each link and fills the channel information
 *              like format, resolution, virtual channel,fps.. etc for each channel
***********************************************************************************
**/
static int max96712_sensor_detect_device_channels(void* ctxt)
{
    int rc = 0;
    int i = 0;

    if(ctxt == NULL)
    {
        SERR("Invalid ctxt pointer (0x%x)",ctxt);
        return -1;
    }

    max96712_context_t* pCtxt = (max96712_context_t*)ctxt;

    SHIGH("initialize max96712 0x%x with %d sensors", pCtxt->write_slave_addr, pCtxt->num_supported_sensors);

    if (pCtxt->state >= MAX96712_STATE_INITIALIZED)
    {
        SERR("already detected %d out of %d", pCtxt->num_connected_sensors, pCtxt->num_supported_sensors);
        return 0;
    }
    else if (pCtxt->state != MAX96712_STATE_DETECTED)
    {
        SERR("MAX96712 0x%x not detected - wrong state", pCtxt->write_slave_addr);
        return -1;
    }

    if (pCtxt->max96712_config.opMode == MAXIM_OP_MODE_RECEIVER)
    {
        //If receiver board no need to check for cameras just use what the use has indicated in the ini file
        pCtxt->num_connected_sensors = pCtxt->max96712_config.num_of_cameras;
        SENSOR_WARN("Receiver side forcing camera to %d", pCtxt->num_connected_sensors);
    }

    if (0 != (rc = max96712_sensor_remap_channels(pCtxt)))
    {
        SERR("Unable to remap deserailzer 0x%x", pCtxt->write_slave_addr);
        return -1;
    }

    for (i = 0; i < MAXIM_LINK_MAX; i++)
    {
        max96712_sensor_info_t* pSensor = &pCtxt->max96712_sensors[i];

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
             * We fix assignment of stream_id as 0 for link A and 1 for link B 2 for link C and 3 for link D
             */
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

    CameraLogEvent(CAMERA_SENSOR_EVENT_PROBED, 0, 0);

    return rc;
}

/**
*******************************************************************************
 * FUNCTION:    max96712_sensor_init_setting
 *
 * DESCRIPTION: Serializer and De-serializer initialisation is performed.
*******************************************************************************
**/
static int max96712_sensor_init_setting(void* ctxt)
{
    int rc = 0;
    SHIGH("max96712_sensor_init_setting()");

    if(ctxt == NULL)
    {
        SERR("Invalid ctxt pointer (0x%x)",ctxt);
        return -1;
    }

    max96712_context_t* pCtxt = (max96712_context_t*)ctxt;

    if(!pCtxt->num_connected_sensors)
    {
        SHIGH("skipping as no sensors detected");
        return 0;
    }
    else
    {
        CameraLogEvent(CAMERA_SENSOR_EVENT_INITIALIZE_START, 0, 0);

        rc = max96712_set_init_sequence(pCtxt);
        if(rc)
        {
            SERR("Failed to set init sequence for de-serializer(0x%x)", pCtxt->write_slave_addr);
            return rc;
        }

        CameraLogEvent(CAMERA_SENSOR_EVENT_INITIALIZE_DONE, 0, 0);
    }

    return rc;
}

/**
*******************************************************************************
 * FUNCTION:    max96712_sensor_set_channel_mode
 *
 * DESCRIPTION:
*******************************************************************************
**/
static int max96712_sensor_set_channel_mode(void* ctxt, unsigned int src_id_mask, unsigned int mode)
{
    (void)ctxt;
    (void)mode;
    (void)src_id_mask;

    SHIGH("max96712_sensor_set_channel_mode()");

    return 0;
}

/**
*******************************************************************************
 * FUNCTION:   max96712_sensor_start_stream
 *
 * DESCRIPTION: writes the register configuration for starting stream on serializer
 *              as well as De-serializer
*******************************************************************************
**/
static int max96712_sensor_start_stream(void* ctxt, unsigned int src_id_mask)
{
    int rc = 0;
    unsigned int i = 0;
    unsigned int started_mask = 0;

    SHIGH("max96712_sensor_start_stream()");

    if (ctxt == NULL)
    {
        SERR("Invalid ctxt pointer (0x%x)",ctxt);
        return -1;
    }

    max96712_context_t* pCtxt = (max96712_context_t*)ctxt;

    //Now start the cameras
    for (i = 0; i < pCtxt->num_supported_sensors; i++)
    {
        if ((1 << i) & src_id_mask)
        {
            if (SENSOR_STATE_INITIALIZED == pCtxt->max96712_sensors[i].state)
            {
                SENSOR_WARN("starting slave %x", pCtxt->max96712_sensors[i].serializer_addr);
                {
                    CameraLockMutex(pCtxt->mutex);

                    //Only write to camera if sender
                    if (!pCtxt->max96712_config.opMode)
                    {
                        if(pCtxt->max96712_config.parking_mode && (pCtxt->subdev_id == 3))
                        {
                            if(pCtxt->max96712_config.parking_mode_id.deser_0_start[i])
                                 pCtxt->max96712_sensors[i].sensor->start_link(pCtxt, i);
                        }
                        if(pCtxt->max96712_config.traffic_jam_assist)
                        {
                            switch(pCtxt->subdev_id)
                            {
                             case 0:
                                 if(pCtxt->max96712_config.traffic_jam_assist_id.deser_1_start[i])
                                 {
                                     pCtxt->max96712_sensors[i].sensor->start_link(pCtxt, i);
                                 }
                             break;
                             case 1:
                                 if(pCtxt->max96712_config.traffic_jam_assist_id.deser_2_start[i])
                                 {
                                     pCtxt->max96712_sensors[i].sensor->start_link(pCtxt, i);
                                 }
                             break;
                            }
                        }
                        if(pCtxt->max96712_config.highway_assist)
                        {
                            switch(pCtxt->subdev_id)
                            {
                             case 0:
                                 if(pCtxt->max96712_config.highway_assist_id.deser_1_start[i])
                                 {
                                     pCtxt->max96712_sensors[i].sensor->start_link(pCtxt, i);
                                 }
                             break;
                             case 1:
                                 if(pCtxt->max96712_config.highway_assist_id.deser_2_start[i])
                                 {
                                     pCtxt->max96712_sensors[i].sensor->start_link(pCtxt, i);
                                 }
                             break;
                            }
                        }
                    }
                    CameraUnlockMutex(pCtxt->mutex);
                 }
                started_mask |= (1 << i);
            }
            else
            {
                /*TODO: change this to SERR once we limit which slaves to start*/
                SHIGH("sensor 0x%x with input id %d not ready to start (state=%d) - bad state",
                        pCtxt->max96712_sensors[i].serializer_addr, i, pCtxt->max96712_sensors[i].state);
            }
        }
    }

    if (MAX96712_STATE_INITIALIZED == pCtxt->state &&
        started_mask)
    {
        //@todo: dynamically only start needed streams
        pCtxt->max96712_reg_setting.reg_array = max96712_start_reg_array;
        pCtxt->max96712_reg_setting.size = STD_ARRAY_SIZE(max96712_start_reg_array);

        SHIGH("Starting deserializer");

        CameraLockMutex(pCtxt->mutex);
        //Start the deserialzer
        if ((rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(
                    pCtxt->ctrl,
                    pCtxt->write_slave_addr,
                    &pCtxt->max96712_reg_setting)))
        {
            SERR("Failed to start de-serializer(0x%x)", pCtxt->write_slave_addr);
            return rc;
        }
        CameraUnlockMutex(pCtxt->mutex);

        //Reset MIPI speed only for DES#1
        if(pCtxt->subdev_id == DESER1_SUBDEV_ID)
        {
           struct camera_i2c_reg_array write_regs[] = {
            {0x415, 0xEF , 0},
            {0x418, 0xEF , 0},
            {0x18, 0x0F , 100000}
           };

           pCtxt->max96712_reg_setting.reg_array = write_regs;
           pCtxt->max96712_reg_setting.size = STD_ARRAY_SIZE(write_regs);

           SHIGH("Executing additional sequence for DES#1");

           CameraLockMutex(pCtxt->mutex);

           //Start the deserialzer
           if ((rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(
               pCtxt->ctrl,
               pCtxt->write_slave_addr,
               &pCtxt->max96712_reg_setting)))
           {
               SERR("Failed to set additional sequuence for DES1");
           }
           CameraUnlockMutex(pCtxt->mutex);
         }

        pCtxt->streaming_src_mask |= started_mask;
        pCtxt->state = MAX96712_STATE_STREAMING;
    }

    CameraLogEvent(CAMERA_SENSOR_EVENT_STREAM_START, 0, 0);
    SHIGH("max96712(0x%x) streaming...", pCtxt->write_slave_addr);

    return rc;
}

/**
*******************************************************************************
 * FUNCTION:   max96712_sensor_stop_stream
 *
 * DESCRIPTION: writes the register configuration for stop stream on serializer
 *               as well as De-serializer
*******************************************************************************
**/
static int max96712_sensor_stop_stream(void* ctxt, unsigned int src_id_mask)
{
    int rc = 0;
    unsigned int i;
    SHIGH("max96712_sensor_stop_stream()");

    if (ctxt == NULL)
    {
        SERR("Invalid ctxt pointer (0x%x)",ctxt);
        return -1;
    }

    max96712_context_t* pCtxt = (max96712_context_t*)ctxt;

    /*stop transmitter first if no more clients*/
    if (!rc && MAX96712_STATE_STREAMING == pCtxt->state)
    {
        pCtxt->streaming_src_mask &= (~src_id_mask);
        SHIGH("stopping max96712 0x%x transmitter (%x)", pCtxt->write_slave_addr, pCtxt->streaming_src_mask);

        /*stop if no slaves streaming*/
        if (!pCtxt->streaming_src_mask)
        {
            pCtxt->max96712_reg_setting.reg_array = max96712_stop_reg_array;
            pCtxt->max96712_reg_setting.size = STD_ARRAY_SIZE(max96712_stop_reg_array);
            CameraLockMutex(pCtxt->mutex);
            if ((rc = pCtxt->platform_fcn_tbl.i2c_slave_write_array(
                    pCtxt->ctrl,
                    pCtxt->write_slave_addr,
                    &pCtxt->max96712_reg_setting)))
            {
                SERR("Failed to stop de-serializer(0x%x)", pCtxt->write_slave_addr);
            }
            CameraUnlockMutex(pCtxt->mutex);
            pCtxt->state = MAX96712_STATE_INITIALIZED;
        }
    }

    /*then stop slaves*/
    for (i = 0; i < pCtxt->num_supported_sensors; i++)
    {
        if ((1 << i) & src_id_mask)
        {
            SHIGH("stopping slave %x", pCtxt->max96712_sensors[i].serializer_addr);

            CameraLockMutex(pCtxt->mutex);

            rc = pCtxt->max96712_sensors[i].sensor->stop_link(pCtxt, i);

            CameraUnlockMutex(pCtxt->mutex);
            if (rc)
            {
                /*TODO: change this to SERR once we limit which slaves to stop*/
                SHIGH("sensor 0x%x not in state to stop (state=%d) - bad state",
                        pCtxt->max96712_sensors[i].serializer_addr, pCtxt->max96712_sensors[i].state);
            }
        }
    }

    /* TODO: cleanup in case of failure */
    CameraLogEvent(CAMERA_SENSOR_EVENT_STREAM_STOP, 0, 0);
    SHIGH("max96712(0x%x) stopped", pCtxt->write_slave_addr);

    return rc;
}

/**
 * FUNCTION: max96712_sensor_set_platform_func_table
 *
 * DESCRIPTION: Copies the initialization table in pctxt.
 **/
static int max96712_sensor_set_platform_func_table(void* ctxt, sensor_platform_func_table_t* table)
{
    SHIGH("max96712_sensor_set_platform_func_table");

    if(ctxt == NULL)
    {
        SERR("Invalid ctxt pointer (0x%x)",ctxt);
        return -1;
    }

    max96712_context_t* pCtxt = (max96712_context_t*)ctxt;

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

/**
 * FUNCTION: CameraSensorDevice_Open_max96712
 *
 * DESCRIPTION: Entry function for device driver framework
 **/
CAM_API CameraResult CameraSensorDevice_Open_max96712(CameraDeviceHandleType** ppNewHandle,
        CameraDeviceIDType deviceId)
{
    sensor_lib_interface_t sensor_lib_interface = {
            .sensor_open_lib = max96712_sensor_open_lib,
    };

    return CameraSensorDevice_Open(ppNewHandle, deviceId, &sensor_lib_interface);
}
