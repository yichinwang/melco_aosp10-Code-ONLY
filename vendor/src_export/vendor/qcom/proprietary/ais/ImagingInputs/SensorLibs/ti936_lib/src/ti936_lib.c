/**
 * @file ti936_lib.c
 *
 * Copyright (c) 2016-2018 Qualcomm Technologies, Inc.
 * All Rights Reserved.
 * Confidential and Proprietary - Qualcomm Technologies, Inc.
 */

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <fcntl.h>
#include <unistd.h>
#include "CameraSensorDeviceInterface.h"
#include "ti936_lib.h"
#include "CameraEventLog.h"
#include "SensorDebug.h"
#include "CameraPlatform.h"
/* Turn this on to disable interrupts on sleep to prevent
 * wake up of MSM
 */
#define DISABLE_INTR_ON_SLEEP 1

/* Turn this on to initialize remote serializer
 * - sets higher throughput through BCC
 */
#define INITIALIZE_SERIALIZER 0

#define TI936_SIGNAL_LOCK_NUM_TRIES 10 /* 10 tries with 20ms sleeps */
#define TI936_SIGNAL_LOCK_WAIT 20
#define TI936_SIGNAL_LOCK_PASS_WAIT 40
#define TI936_INTR_SETTLE_SLEEP 10     /* 10ms for now */
#define I2C_RETRY_COUNT 5
#define SIGNAL_LOCKED TRUE
#define SIGNAL_LOST   FALSE
#define BACK_CHANNEL_I2C_FERQ_10MB  0x5A
#define BACK_CHANNEL_I2C_FERQ_2_5MB 0x58
#define DIGITAL_INTERFACE_TYPE 1

#define AIS_LOG_TI_LIB_ERR(fmt...) SENSOR_ERROR(fmt)
#define AIS_LOG_TI_LIB_WARN(fmt...) SENSOR_WARN(fmt)
#define AIS_LOG_TI_LIB_ALWAYS(fmt...) SENSOR_WARN(fmt)
#define AIS_LOG_TI_LIB_DBG(fmt...) SENSOR_DEBUG(fmt)

typedef enum
{
    SLAVE_STATE_INVALID = 0,
    SLAVE_STATE_SERIALIZER_DETECTED,
    SLAVE_STATE_DETECTED,
    SLAVE_STATE_INITIALIZED,
    SLAVE_STATE_STREAMING,
} ti936_slave_state_t;

/* Structure that holds information regarding slave devices */
typedef struct
{
    ti936_slave_state_t slave_state;
    unsigned int rxport;
    unsigned int sensor_alias;
    unsigned int serializer_alias;
    unsigned int vc;
    unsigned int dt;
    unsigned int cid;
    unsigned int gpio_power_up;
    unsigned int gpio_power_down;
    unsigned int rxport_en;
    volatile unsigned int lock_status;
    volatile unsigned int pass_status;
    volatile unsigned int lock_pass_status;
} ti936_slave_devices_info_t;

#define MAX_INIT_SEQUENCE_SIZE 256

typedef enum
{
    TI936_STATE_INVALID = 0,
    TI936_STATE_DETECTED,
    TI936_STATE_INITIALIZED,
    TI936_STATE_SUSPEND,
    TI936_STATE_STREAMING,
} ti936_state_t;

typedef struct
{
    /* must be first element */
    sensor_lib_t sensor_lib;

    CameraMutex mutex;
    CameraThread monitor_des_rst_thread_handle;
    CameraThread dig_rst1_thread_handle;

    struct camera_input_status_t sensor_status[NUM_SUPPORT_SENSORS];
    ti936_state_t state;
    unsigned int streaming_src_mask;

    unsigned int revision;
    unsigned int slave_addr;
    uint8 input_type;
    uint8 bcc_i2c_freq;
    uint8 data_order;
    boolean use_errata;
    boolean errata_done;
    boolean init_settings_done;
    boolean under_reinit_process;
    unsigned int num_supported_sensors;
    unsigned int num_connected_sensors;
    unsigned int sensor_i2c_tbl_initialized;
    sensor_platform_func_table_t sensor_platform_fcn_tbl;
    struct camera_i2c_reg_setting init_reg_settings;
    struct camera_i2c_reg_setting reinit_reg_settings;
    unsigned int rxport_en;

    struct camera_i2c_reg_setting ti936_reg_setting;
    struct camera_i2c_reg_setting ov_reg_setting;
    struct camera_i2c_reg_setting_burst sensor_reg_setting_ext;

    struct camera_i2c_reg_array init_seq[MAX_INIT_SEQUENCE_SIZE];
    struct camera_i2c_reg_array reinit_seq[MAX_INIT_SEQUENCE_SIZE];

    unsigned int slave_alias_group;
    ti936_slave_devices_info_t ti936_sensors[NUM_SUPPORT_SENSORS];

    boolean enable_intr;
    volatile boolean intr_in_process;

    void* ctrl;
} ti936_context_t;

static int ti936_sensor_close_lib(void* ctxt);
static int ti936_sensor_power_on(void* ctxt);
static int ti936_sensor_power_off(void* ctxt);
static int ti936_sensor_power_suspend(void* ctxt, CameraPowerEventType powerEventId);
static int ti936_sensor_power_resume(void* ctxt, CameraPowerEventType powerEventId);
static int ti936_sensor_detect_device(void* ctxt);
static int ti936_sensor_detect_device_channels(void* ctxt);
static int ti936_sensor_set_numer_of_supported_sensors(void* ctxt, uint32 sensors_count);
static int ti936_sensor_set_data_order(void* ctxt, uint32 data_order);
static int ti936_sensor_set_input_mode(void* ctxt, uint32 input_mode);
static int ti936_sensor_set_bcc_speed(void* ctxt, uint32 bcc_speed);
static int ti936_sensor_allow_to_use_errata(void* ctxt, uint32 allow_to_use_errata);
static int ti936_sensor_init_setting(void* ctxt);
static int ti936_sensor_set_channel_mode(void* ctxt, unsigned int src_id_mask, unsigned int mode);
static int ti936_sensor_start_stream(void* ctxt, unsigned int src_id_mask);
static int ti936_sensor_stop_stream(void* ctxt, unsigned int src_id_mask);
static int ti936_sensor_set_platform_func_table(void* ctxt, sensor_platform_func_table_t* table);
static int ti936_calculate_exposure(void* ctxt, unsigned int src_id, sensor_exposure_info_t* exposure_info);
static int write_auto_exposure_config(void* ctxt, unsigned int src_id);
static int write_manual_exposure_config(void* ctxt, unsigned int src_id, char exp_time_l, char exp_time_h, char gain_l, char gain_h);
static int ti936_sensor_read_i2c_slave(void* ctxt, unsigned int src_id, unsigned short addr, unsigned int data_type, void* data);
static int ti936_sensor_write_i2c_slave(void* ctxt, unsigned int src_id, unsigned short addr, unsigned int data_type, void* data);
static int ti936_get_actual_input_status(void* ctxt, uint16 *input_status);
static int ti936_enable_intr_pin(ti936_context_t* pCtxt);
static int ti936_disable_intr_pin(ti936_context_t* pCtxt);
static int ti936_set_init_sequence(ti936_context_t* pCtxt);
static int read_int_sts (ti936_context_t* pCtxt, unsigned short * intr_src_mask);
static int update_latest_lock_pass_status(ti936_context_t* pCtxt, uint32 port, uint32 src_num);
static int read_lock_pass_status(ti936_context_t* pCtxt, uint32 port, uint32 src_num);
static void ti936_intr_handler(void* data);
static int ti936_dig_rst1_thread(void *arg);
static int ti936_get_interface_type(void);
static void ti936_gpo2_errata_process(ti936_context_t* pCtxt);
static void ti936_reinitialization(void* ctxt);
static int ti936_monitor_des_rst_thread(void *arg);
static unsigned int old_lock_status = FALSE;
static unsigned int old_pass_status = FALSE;
static unsigned int old_lock_pass_status = SIGNAL_LOST;
static boolean init_notify = TRUE;
static unsigned int init_timer_counter = 0;
static unsigned int last_init_timer_counter = 0;
static volatile int aborted = 0;
static boolean dig_rst1_timer_cancel = TRUE;
static unsigned int digital_reset1_timer_counter = 0;
static unsigned int ti936_open_lib_num = 0;
static volatile int stop_rst1_thread = 0;

static sensor_lib_t sensor_lib_ptr =
{
  .sensor_slave_info =
  {
      .sensor_name = SENSOR_MODEL,
      .slave_addr = TI936_0_SLAVEADDR,
      .i2c_freq_mode = SENSOR_I2C_MODE_CUSTOM,
      .addr_type = CAMERA_I2C_BYTE_ADDR,
      .data_type = CAMERA_I2C_BYTE_DATA,
      .is_init_params_valid = 1,
      .sensor_id_info =
      {
        .sensor_id = TI936_0_SLAVEADDR,
        .sensor_id_reg_addr = 0x00,
        .sensor_id_mask = 0xff00,
      },
      .power_setting_array =
      {
        .power_up_setting_a =
        {
          {
            .seq_type = CAMERA_POW_SEQ_GPIO,
            .seq_val = CAMERA_GPIO_STANDBY,
            .config_val = GPIO_OUT_HIGH,
            .delay = 0,
          },
          {
            .seq_type = CAMERA_POW_SEQ_VREG,
            .seq_val = CAMERA_VDIG,
            .config_val = 0,
            .delay = 0,
          },
          {
            .seq_type = CAMERA_POW_SEQ_VREG,
            .seq_val = CAMERA_VANA,
            .config_val = 0,
            .delay = 0,
          },
          {
            .seq_type = CAMERA_POW_SEQ_VREG,
            .seq_val = CAMERA_VIO,
            .config_val = 0,
            .delay = 0,
          },
          {
            .seq_type = CAMERA_POW_SEQ_GPIO,
            .seq_val = CAMERA_GPIO_CUSTOM1,
            .config_val = GPIO_OUT_HIGH,
            .delay = 0,
          },
        },
        .size_up = 5,
        .power_down_setting_a =
        {
          {
            .seq_type = CAMERA_POW_SEQ_GPIO,
            .seq_val = CAMERA_GPIO_CUSTOM1,
            .config_val = GPIO_OUT_LOW,
            .delay = 0,
          },
          {
            .seq_type = CAMERA_POW_SEQ_VREG,
            .seq_val = CAMERA_VIO,
            .config_val = 0,
            .delay = 0,
          },
          {
            .seq_type = CAMERA_POW_SEQ_VREG,
            .seq_val = CAMERA_VANA,
            .config_val = 0,
            .delay = 0,
          },
          {
            .seq_type = CAMERA_POW_SEQ_VREG,
            .seq_val = CAMERA_VDIG,
            .config_val = 0,
            .delay = 0,
          },
          {
            .seq_type = CAMERA_POW_SEQ_GPIO,
            .seq_val = CAMERA_GPIO_STANDBY,
            .config_val = GPIO_OUT_LOW,
            .delay = 0,
          },
        },
        .size_down = 5,
      },
  },
  .num_channels = NUM_SUPPORT_SENSORS,
  .channels =
  {
    {
      .output_mode =
      {
        .fmt = _IMG_SRC_COLOR_FMT,
        .res = {.width = SENSOR_WIDTH, .height = SENSOR_HEIGHT, .fps = 30},
        .channel_info = {.vc = 0, .dt = DT_936, .cid = CID_VC0,},
      },
      .num_subchannels = 1,
      .subchan_layout =
      {
        {
          .src_id = 0,
          .x_offset = 0,
          .y_offset = 0,
          .stride = SENSOR_WIDTH * SENSOR_BPP,
        },
      },
    },
    {
      .output_mode =
      {
        .fmt = _IMG_SRC_COLOR_FMT,
        .res = {.width = SENSOR_WIDTH, .height = SENSOR_HEIGHT, .fps = 30},
        .channel_info = {.vc = 1, .dt = DT_936, .cid = CID_VC1,},
      },
      .num_subchannels = 1,
      .subchan_layout =
      {
        {
          .src_id = 1,
          .x_offset = 0,
          .y_offset = 0,
          .stride = SENSOR_WIDTH * SENSOR_BPP,
        },
      },
    },
  },
  .num_subchannels = NUM_SUPPORT_SENSORS,
  .subchannels =
  {
    {
      .src_id = 0,
      .modes =
      {
        {
          .fmt = _IMG_SRC_COLOR_FMT,
          .res = {.width = SENSOR_WIDTH, .height = SENSOR_HEIGHT, .fps = 30},
          .channel_info = {.vc = 0, .dt = DT_936, .cid = CID_VC0,},
          .crop_info = {.width = SENSOR_WIDTH, .height = SENSOR_HEIGHT, .x_offset = 0, .y_offset = 0},
        },
      },
      .num_modes = 1,
    },
    {
      .src_id = 1,
      .modes =
      {
        {
          .fmt = _IMG_SRC_COLOR_FMT,
          .res = {.width = SENSOR_WIDTH, .height = SENSOR_HEIGHT, .fps = 30},
          .channel_info = {.vc = 1, .dt = DT_936, .cid = CID_VC1,},
          .crop_info = {.width = SENSOR_WIDTH, .height = SENSOR_HEIGHT, .x_offset = 0, .y_offset = 0},
        },
      },
      .num_modes = 1,
    },
  },
  .sensor_output =
  {
    .output_format = SENSOR_YCBCR,
    .connection_mode = SENSOR_MIPI_CSI,
    .raw_output = SENSOR_8_BIT_DIRECT,
    .filter_arrangement = SENSOR_UYVY,
  },
  .sensor_num_frame_skip = 1,
  .sensor_num_HDR_frame_skip = 2,
  .sensor_max_pipeline_frame_delay = 1,
  .pixel_array_size_info =
  {
    .active_array_size =
    {
      .width = SENSOR_WIDTH,
      .height = SENSOR_HEIGHT,
    },
    .left_dummy = 0,
    .right_dummy = 0,
    .top_dummy = 0,
    .bottom_dummy = 0,
  },
  .out_info_array =
  {
    .out_info =
    {
      {
        /* full size 4:3 @ 30 fps */
        .x_output = _CAMTIMING_XOUT,
        .y_output = _CAMTIMING_YOUT,
        .line_length_pclk = _CAMTIMING_CLKS_PER_LINE,
        .frame_length_lines = _CAMTIMING_TOTAL_LINES,
        .vt_pixel_clk = _CAMTIMING_VT_CLK,
        .op_pixel_clk = _CAMTIMING_OP_CLK,
        .binning_factor = 1,
        .min_fps = 30.0,
        .max_fps = 30.0,
        .mode = SENSOR_DEFAULT_MODE,
        .offset_x = 0,
        .offset_y = 0,
        .scale_factor = 0,
      },
    },
    .size = 1,
  },
  .csi_params =
  {
    .lane_cnt = 4,
    .settle_cnt = SETTLE_COUNT,
    .lane_mask = 0x1f,
    .combo_mode = 0,
    .is_csi_3phase = 0,
  },
  .sensor_close_lib = ti936_sensor_close_lib,
  .exposure_func_table =
  {
    .sensor_calculate_exposure = &ti936_calculate_exposure,
  },
  .sensor_capability = (1 << SENSOR_CAPABILITY_EXPOSURE_CONFIG),
  .sensor_custom_func =
  {
    .sensor_set_platform_func_table = &ti936_sensor_set_platform_func_table,
    .sensor_power_on = &ti936_sensor_power_on,
    .sensor_power_off = &ti936_sensor_power_off,
    .sensor_power_suspend = ti936_sensor_power_suspend,
    .sensor_power_resume = ti936_sensor_power_resume,
    .sensor_detect_device = &ti936_sensor_detect_device,
    .sensor_detect_device_channels = &ti936_sensor_detect_device_channels,
    .sensor_set_number_of_supported_sensors = &ti936_sensor_set_numer_of_supported_sensors,
    .sensor_set_input_mode = &ti936_sensor_set_input_mode,
    .sensor_set_bcc_speed = &ti936_sensor_set_bcc_speed,
    .sensor_allow_to_use_errata = &ti936_sensor_allow_to_use_errata,
    .sensor_set_data_order = &ti936_sensor_set_data_order,
    .sensor_init_setting = &ti936_sensor_init_setting,
    .sensor_set_channel_mode = &ti936_sensor_set_channel_mode,
    .sensor_start_stream = &ti936_sensor_start_stream,
    .sensor_stop_stream = &ti936_sensor_stop_stream,
    .sensor_read_i2c_slave = &ti936_sensor_read_i2c_slave,
    .sensor_write_i2c_slave = &ti936_sensor_write_i2c_slave,
    .sensor_get_actual_input_status = &ti936_get_actual_input_status,
    .sensor_get_camera_interface_type = &ti936_get_interface_type,
  },
  .use_sensor_custom_func = TRUE,
};


static ti936_slave_devices_info_t ti936_sensors_init_table[] =
{
  {
      .rxport = 1,
      .sensor_alias = TI936_0_OV_SENSOR_ALIAS0,
      .serializer_alias = TI936_0_SERIALIZER_ALIAS_RX0,
      .vc = VC0,
      .dt = CSI_DT_YUV422_8,
      .cid = CID_VC0,
      .gpio_power_up = PWR_GPIO_UP,
      .gpio_power_down = PWR_GPIO_DOWN,
      .rxport_en = RXPORT_EN_RX0,
  },
  {
      .rxport = 0,
      .sensor_alias = TI936_0_OV_SENSOR_ALIAS1,
      .serializer_alias = TI936_0_SERIALIZER_ALIAS_RX1,
      .vc = VC1,
      .dt = CSI_DT_YUV422_8,
      .cid = CID_VC1,
      .gpio_power_up = PWR_GPIO_UP,
      .gpio_power_down = PWR_GPIO_DOWN,
      .rxport_en = RXPORT_EN_RX1,
  },
};

static struct camera_i2c_reg_array ov_init_reg_array[] = INIT_OV;
static struct camera_i2c_reg_array ov_start_reg_array[] = START_OV;
static struct camera_i2c_reg_array ov_stop_reg_array[] = STOP_OV;
#if defined SENSOR_FCA43165A
static struct camera_i2c_reg_array ov_manual_exp_reg_array[] = ENABLE_MANUAL_EXP_OV;
#endif
static struct camera_i2c_reg_array ov_auto_exp_reg_array[] = ENABLE_AUTO_EXP_OV;

#if INITIALIZE_SERIALIZER
static struct camera_i2c_reg_array ti936_serializer_regs[] = INIT_SERIALIZER;
static struct camera_i2c_reg_setting ti936_serializer_setting =
{
    .reg_array = ti936_serializer_regs,
    .size = ARRAY_SIZE(ti936_serializer_regs),
    .addr_type = CAMERA_I2C_BYTE_ADDR,
    .data_type = CAMERA_I2C_BYTE_DATA,
};
#endif

static struct camera_i2c_reg_array ti936_start_reg_array[] = START_REG_ARRAY;
static struct camera_i2c_reg_array ti936_stop_reg_array[] = STOP_REG_ARRAY;
static struct camera_i2c_reg_array ti936_init_intr_reg_array[] = INIT_INTR_ARRAY;
static struct camera_i2c_reg_array ti936_pat_gen_reg_array[] = PATTERN_GEN_ARRAY;
static struct camera_i2c_reg_array ti936_pat_gen_on_reg_array[] = PATTERN_GEN_ON_ARRAY;
static struct camera_i2c_reg_array ti936_pat_gen_off_reg_array[] = PATTERN_GEN_OFF_ARRAY;

/**
 * FUNCTION: ti936_sensor_open_lib
 *
 * DESCRIPTION: Open sensor library and returns data pointer
 **/
static void* ti936_sensor_open_lib(void* ctrl, void* arg)
{
    unsigned int i = 0, rc = 0;

    ti936_context_t* pCtxt = calloc(1, sizeof(ti936_context_t));
    if (pCtxt)
    {
        sensor_open_lib_t* device_info = (sensor_open_lib_t*)arg;

        /* default to dev id 0 */
        pCtxt->slave_addr = TI936_0_SLAVEADDR;
        pCtxt->slave_alias_group = TI936_0_OV_SENSOR_ALIAS_GROUP;
        memcpy(&pCtxt->sensor_lib, &sensor_lib_ptr, sizeof(pCtxt->sensor_lib));
        memcpy(&pCtxt->ti936_sensors, ti936_sensors_init_table, sizeof(pCtxt->ti936_sensors));

        pCtxt->ctrl = ctrl;
        pCtxt->state = TI936_STATE_INVALID;
        pCtxt->sensor_lib.sensor_slave_info.camera_id = device_info->cameraId;
        pCtxt->num_supported_sensors = NUM_SUPPORT_SENSORS;
        pCtxt->revision = TI936_REV_ID_2;
        pCtxt->rxport_en = 0xff;

        pCtxt->input_type = _MODE_FPD3_INPUT_RAW;
        pCtxt->data_order = CAMERA_DATA_MSB_ORDER;
        pCtxt->bcc_i2c_freq = BACK_CHANNEL_I2C_FERQ_2_5MB;
        pCtxt->ti936_reg_setting.addr_type = CAMERA_I2C_BYTE_ADDR;
        pCtxt->ti936_reg_setting.data_type = CAMERA_I2C_BYTE_DATA;
        pCtxt->ov_reg_setting.addr_type = CAMERA_I2C_WORD_ADDR;
        pCtxt->ov_reg_setting.data_type = SENSOR_I2C_DATA_TYPE;

        pCtxt->use_errata = FALSE;
        pCtxt->errata_done = FALSE;

        for (i = 0; i < pCtxt->num_supported_sensors; i++)
        {
            pCtxt->ti936_sensors[i].slave_state = SLAVE_STATE_INVALID;
        }

        CameraCreateMutex(&pCtxt->mutex);

        ti936_open_lib_num++;
        aborted = 0;
        if (pCtxt->sensor_lib.disable_lib == 0 && (ti936_open_lib_num == 1)) {
            if (pCtxt->dig_rst1_thread_handle == NULL) {
                stop_rst1_thread = 0;
                rc = CameraCreateThread(0, 0, &ti936_dig_rst1_thread, pCtxt, 0, "dig_rst1", &pCtxt->dig_rst1_thread_handle);
                if (rc)
                    AIS_LOG_TI_LIB_ERR("ti936_dig_rst1_thread failed, %d", rc);
            }
            if (pCtxt->monitor_des_rst_thread_handle == NULL) {
                rc = CameraCreateThread(CAMERA_THREAD_PRIO_DEFAULT, 0, &ti936_monitor_des_rst_thread, pCtxt, 0, "monitor_des_rst", &pCtxt->monitor_des_rst_thread_handle);
                if (rc)
                    CAM_MSG(ERROR, "monitor_des_rst_thread failed, %d", rc);
            }
        }
    }

    return pCtxt;
}

static int ti936_sensor_close_lib(void* ctxt)
{
    ti936_context_t* pCtxt = (ti936_context_t*)ctxt;
    aborted = 1;
    if (ti936_open_lib_num == 1) {
        if (pCtxt->monitor_des_rst_thread_handle)
        {
           CameraJoinThread(pCtxt->monitor_des_rst_thread_handle, NULL);
           CameraReleaseThread(pCtxt->monitor_des_rst_thread_handle);
           pCtxt->monitor_des_rst_thread_handle = NULL;
        }
        if (pCtxt->dig_rst1_thread_handle)
        {
           stop_rst1_thread = 1;
           CameraJoinThread(pCtxt->dig_rst1_thread_handle, NULL);
           CameraReleaseThread(pCtxt->dig_rst1_thread_handle);
           pCtxt->dig_rst1_thread_handle = NULL;
        }
    }
    ti936_open_lib_num--;
    CameraDestroyMutex(pCtxt->mutex);
    free(pCtxt);
    return 0;
}

#ifdef ANDROID
static void place_marker(const char *name)
{
   int fd = open("/sys/bootkpi/marker_entry", O_WRONLY);
   if (fd > 0)
   {
       write(fd, name, strlen(name));
       close(fd);
   }
   else
   {
     AIS_LOG_TI_LIB_ERR("failed to open bootkpi");
   }
}
#elif defined(__QNXNTO__)
#define place_marker(_name_) CAM_MSG(HIGH, _name_)
#else
#define place_marker(_name_)
#endif
#define ADD_I2C_REG_ARRAY(_a_, _size_, _addr_, _val_, _delay_) \
do { \
    _a_[_size_].reg_addr = _addr_; \
    _a_[_size_].reg_data = _val_; \
    _a_[_size_].delay = _delay_; \
    _size_++; \
} while(0)

#define TI936_PORT_SEL(_rxport_) ((1 << (_rxport_&0x3)) | ((_rxport_&0x3) << 4))

static void initialization_timer(ti936_context_t* pCtxt)
{
   last_init_timer_counter = init_timer_counter;
   //Should be delay 1s if camera_power_on is on or it detects 1st lock
   for ( ; init_timer_counter > 0 ; init_timer_counter--) {
        if (pCtxt->state == TI936_STATE_SUSPEND) {
            AIS_LOG_TI_LIB_ALWAYS("Set initialization timer to 0ms at shutdown");
            init_timer_counter = 0;
            break;
        }
        CameraSleep(10); //wait 10ms
   }
}

static void ti936_gpo2_errata_process(ti936_context_t* pCtxt)
{
    int rc = 0;
    unsigned int i = 0;
    struct camera_i2c_reg_array dummy_reg[1], port_chg_regs[3];
    unsigned short port_chg_regs_size = 0;

    /* detect far end serializer */
    if (pCtxt->use_errata && !pCtxt->errata_done) {
        struct camera_i2c_reg_array ti936_gpio_errata_regs[] = GPIO_ERRATA;
        pCtxt->ti936_reg_setting.delay = 0;
        pCtxt->ti936_reg_setting.addr_type = CAMERA_I2C_BYTE_ADDR;
        pCtxt->ti936_reg_setting.data_type = CAMERA_I2C_BYTE_DATA;
        pCtxt->ti936_reg_setting.reg_array = dummy_reg;
        pCtxt->ti936_reg_setting.size = ARRAY_SIZE(dummy_reg);
        pCtxt->ti936_reg_setting.reg_array[0].delay = 0;
        pCtxt->ti936_reg_setting.reg_array[0].reg_addr = 0x0C;
        pCtxt->ti936_reg_setting.reg_array[0].reg_data = (0xA8 | 1 << pCtxt->ti936_sensors[0].rxport);
        rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
                        pCtxt->ctrl,
                        pCtxt->slave_addr,
                        &pCtxt->ti936_reg_setting);
        if (rc)
           AIS_LOG_TI_LIB_ERR("Failed to set RX_PORT_CTL");

        pCtxt->ti936_reg_setting.reg_array[0].reg_addr = 0x04;
        pCtxt->ti936_reg_setting.reg_array[0].reg_data = 0x00;
        pCtxt->ti936_reg_setting.size = ARRAY_SIZE(dummy_reg);
        rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_read(
           pCtxt->ctrl,
           pCtxt->slave_addr,
           &pCtxt->ti936_reg_setting);
        if (rc)
        {
           AIS_LOG_TI_LIB_ERR("Failed to read device sts");
        }
        else {
            if (!(pCtxt->ti936_reg_setting.reg_array[0].reg_data & 0x04)) {
                AIS_LOG_TI_LIB_ERR("skip gpo2_errata due to detect unlock status");
                return;
            }
        }

        initialization_timer(pCtxt);

        if (pCtxt->state == TI936_STATE_SUSPEND)
            return;

        for (i = 0; i < pCtxt->num_supported_sensors; i++)
        {
            port_chg_regs_size = 0;
            ADD_I2C_REG_ARRAY(port_chg_regs, port_chg_regs_size, 0x4c,
                    TI936_PORT_SEL(pCtxt->ti936_sensors[i].rxport),
                        _reg_delay_);
            ADD_I2C_REG_ARRAY(port_chg_regs, port_chg_regs_size, 0x5c,
                              pCtxt->ti936_sensors[i].serializer_alias,
                              _reg_delay_);
            ADD_I2C_REG_ARRAY(port_chg_regs, port_chg_regs_size, 0x58, 0x58,
                              _reg_delay_);
            pCtxt->ti936_reg_setting.reg_array = port_chg_regs;
            pCtxt->ti936_reg_setting.size = port_chg_regs_size;
            rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
                            pCtxt->ctrl,
                            pCtxt->slave_addr,
                            &pCtxt->ti936_reg_setting);
            if (rc)
            {
                AIS_LOG_TI_LIB_ERR("Failed to set rxport%d",
                                   pCtxt->ti936_sensors[i].rxport);
                continue;
            }

            pCtxt->ti936_reg_setting.reg_array = ti936_gpio_errata_regs;
            pCtxt->ti936_reg_setting.size = ARRAY_SIZE(ti936_gpio_errata_regs);
            rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
                            pCtxt->ctrl,
                            pCtxt->ti936_sensors[i].serializer_alias,
                            &pCtxt->ti936_reg_setting);
            if (rc) {
                AIS_LOG_TI_LIB_ERR("Failed to set gpio_errata");
                return;
            }
        }

        if (!rc) {
                pCtxt->errata_done = TRUE;
                dig_rst1_timer_cancel = TRUE;
                digital_reset1_timer_counter = 150;// Set 15 s after errata settings
                AIS_LOG_TI_LIB_ALWAYS("gpio errata done");
        }
    }
}

static int ti936_set_init_sequence(ti936_context_t* pCtxt)
{
    struct camera_i2c_reg_array *init_seq = pCtxt->init_seq;
    struct camera_i2c_reg_array dummy_reg[1];

    unsigned short init_seq_size = 0;
    unsigned int i = 0;
    int ret = 0;

    if (pCtxt->sensor_lib.serdes_init_status && !pCtxt->init_settings_done) {
        for (i = 0; i < pCtxt->num_supported_sensors; i++)
            pCtxt->ti936_sensors[i].slave_state = SLAVE_STATE_SERIALIZER_DETECTED;
        return 0;
    }

    /* detect far end serializer */
    pCtxt->ti936_reg_setting.delay = 0;
    pCtxt->ti936_reg_setting.reg_array = dummy_reg;
    pCtxt->ti936_reg_setting.size = ARRAY_SIZE(dummy_reg);

    pCtxt->ti936_reg_setting.reg_array[0].delay = 0;
    for (i = 0; i < pCtxt->num_supported_sensors; i++)
    {
        /* LOCK to protect RX_SELECT register and subsequent RX operations */
        CameraLockMutex(pCtxt->mutex);

        pCtxt->ti936_reg_setting.reg_array[0].reg_addr = 0x4c;
        pCtxt->ti936_reg_setting.reg_array[0].reg_data = TI936_PORT_SEL(pCtxt->ti936_sensors[i].rxport);
        pCtxt->ti936_reg_setting.size = ARRAY_SIZE(dummy_reg);
        ret = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
                pCtxt->ctrl,
                pCtxt->slave_addr,
                &pCtxt->ti936_reg_setting);
        if (ret)
        {
            AIS_LOG_TI_LIB_ERR("Failed to set rxport%d",
                               pCtxt->ti936_sensors[i].rxport);
            CameraUnlockMutex(pCtxt->mutex);
            continue;
        }

        pCtxt->ti936_reg_setting.reg_array[0].reg_addr = 0x5b;
        pCtxt->ti936_reg_setting.size = ARRAY_SIZE(dummy_reg);
        ret = pCtxt->sensor_platform_fcn_tbl.i2c_slave_read(
                pCtxt->ctrl,
                pCtxt->slave_addr,
                &pCtxt->ti936_reg_setting);

        CameraUnlockMutex(pCtxt->mutex);

        if (ret)
        {
            AIS_LOG_TI_LIB_ERR("Unable to read far end serializer for rxport%d",
                               pCtxt->ti936_sensors[i].rxport);
            continue;
        }
        else
        {
            /* if SER ALIAS ID not 0 then far end serializer is present */
            if (pCtxt->ti936_reg_setting.reg_array[0].reg_data & 0xfe)
            {
                pCtxt->ti936_sensors[i].slave_state = SLAVE_STATE_SERIALIZER_DETECTED;
            }
        }
    }

    /*set init sequence*/
    CameraLockMutex(pCtxt->mutex);
    ADD_I2C_REG_ARRAY(init_seq, init_seq_size, 0x1f, CSI_400MBPS, _reg_delay_);
    ADD_I2C_REG_ARRAY(init_seq, init_seq_size, 0x32, 0x01, _reg_delay_);
    if (pCtxt->num_supported_sensors == 2)
        ADD_I2C_REG_ARRAY(init_seq, init_seq_size, 0x0C, 0xAB, _reg_delay_);
    else
        ADD_I2C_REG_ARRAY(init_seq, init_seq_size, 0x0C, (0xA8 | 1 << pCtxt->ti936_sensors[0].rxport), _reg_delay_);
    ADD_I2C_REG_ARRAY(init_seq, init_seq_size, 0x07, 0x7E, _reg_delay_);

    for ( i= 0; i < pCtxt->num_supported_sensors; i++)
    {
        ADD_I2C_REG_ARRAY(init_seq, init_seq_size, 0x4c, TI936_PORT_SEL(pCtxt->ti936_sensors[i].rxport), _reg_delay_);
        ADD_I2C_REG_ARRAY(init_seq, init_seq_size, 0x6e, 0x00, _start_delay_);

        ADD_I2C_REG_ARRAY(init_seq, init_seq_size, 0x70, (pCtxt->ti936_sensors[i].vc|pCtxt->ti936_sensors[i].dt), _reg_delay_);

        ADD_I2C_REG_ARRAY(init_seq, init_seq_size, 0x58, pCtxt->bcc_i2c_freq, _reg_delay_);
        ADD_I2C_REG_ARRAY(init_seq, init_seq_size, 0x5c, pCtxt->ti936_sensors[i].serializer_alias, _reg_delay_);
        ADD_I2C_REG_ARRAY(init_seq, init_seq_size, 0x5d, SENSOR_ID, _reg_delay_);
        ADD_I2C_REG_ARRAY(init_seq, init_seq_size, 0x65, pCtxt->ti936_sensors[i].sensor_alias, _reg_delay_);
        ADD_I2C_REG_ARRAY(init_seq, init_seq_size, 0x7c, (_MODE_8_10|_FV_POLARITY|pCtxt->data_order), _reg_delay_);
        ADD_I2C_REG_ARRAY(init_seq, init_seq_size, 0x6f, 0x08, _reg_delay_);
        ADD_I2C_REG_ARRAY(init_seq, init_seq_size, 0x6d, (0x7c|pCtxt->input_type), _reg_delay_);
    }

    pCtxt->init_reg_settings.reg_array = init_seq;
    pCtxt->init_reg_settings.size = init_seq_size;
    pCtxt->init_reg_settings.addr_type = CAMERA_I2C_BYTE_ADDR;
    pCtxt->init_reg_settings.data_type = CAMERA_I2C_BYTE_DATA;

    ret = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
            pCtxt->ctrl,
            pCtxt->slave_addr,
            &pCtxt->init_reg_settings);
    CameraUnlockMutex(pCtxt->mutex);
    if (ret)
    {
        AIS_LOG_TI_LIB_ERR("Failed to set init sequence");
    }

    /* Clearing reg_setting as it was set to a local variable */
    pCtxt->ti936_reg_setting.reg_array = NULL;
    return ret;
}

static int ti936_enable_intr_pin(ti936_context_t* pCtxt)
{
    int rc = 0;
#if DISABLE_INTR_ON_SLEEP
    struct camera_i2c_reg_array dummy_reg[1];
    struct camera_i2c_reg_setting ti936_reg_setting;

    ti936_reg_setting.delay = 0;
    ti936_reg_setting.addr_type = CAMERA_I2C_BYTE_ADDR;
    ti936_reg_setting.data_type = CAMERA_I2C_BYTE_DATA;
    ti936_reg_setting.reg_array = dummy_reg;
    ti936_reg_setting.size = ARRAY_SIZE(dummy_reg);
    ti936_reg_setting.reg_array[0].delay = 0;
    ti936_reg_setting.reg_array[0].reg_addr = 0x23;

    if (pCtxt->num_supported_sensors == 2)
         ti936_reg_setting.reg_array[0].reg_data = 0x83;
    else
         ti936_reg_setting.reg_array[0].reg_data = (0x80 | 1 << pCtxt->ti936_sensors[0].rxport);                

    rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
            pCtxt->ctrl,
            pCtxt->slave_addr,
            &ti936_reg_setting);
    if (rc)
    {
        AIS_LOG_TI_LIB_ERR("ti936 0x%x failed to ti936_enable_intr_pin", pCtxt->slave_addr);
    }
#endif

    return rc;
}

static int ti936_disable_intr_pin(ti936_context_t* pCtxt)
{
    int rc = 0;
#if DISABLE_INTR_ON_SLEEP
    struct camera_i2c_reg_array ti936_disable_intr[] = {{ 0x23, 0x0, 0 },};

    pCtxt->ti936_reg_setting.reg_array = ti936_disable_intr;
    pCtxt->ti936_reg_setting.size = ARRAY_SIZE(ti936_disable_intr);

    rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
            pCtxt->ctrl,
            pCtxt->slave_addr,
            &pCtxt->ti936_reg_setting);
    if (rc)
    {
        AIS_LOG_TI_LIB_ERR("ti936 0x%x failed to ti936_disable_intr_pin", pCtxt->slave_addr);
    }
#endif

    return rc;
}

static int ti936_sensor_power_on(void* ctxt) {
    int rc = 0;
    ti936_context_t* pCtxt = (ti936_context_t*)ctxt;
    AIS_LOG_TI_LIB_ERR("E %s %p", __func__, ctxt);

    if (ctxt == NULL)
    {
        rc = -1;
        goto EXIT_FLAG;
    }

    CameraLockMutex(pCtxt->mutex);

    rc = pCtxt->sensor_platform_fcn_tbl.execute_power_setting(pCtxt->ctrl,
            pCtxt->sensor_lib.sensor_slave_info.power_setting_array.power_up_setting_a,
            pCtxt->sensor_lib.sensor_slave_info.power_setting_array.size_up, CAMERA_POWER_UP);
    if (rc == CAMERA_SUCCESS)
    {
        rc = 0;
    }
    else
    {
        rc = -2;
    }
    CameraUnlockMutex(pCtxt->mutex);

EXIT_FLAG:

   AIS_LOG_TI_LIB_ERR("E %s %p rc:%d", __func__, ctxt, rc);
   return 0;
}

static int ti936_sensor_power_off(void* ctxt) {
    int rc = 0;
    ti936_context_t* pCtxt = (ti936_context_t*)ctxt;
    AIS_LOG_TI_LIB_ERR("E %s %p", __func__, ctxt);

    if (ctxt == NULL)
    {
        rc = -1;
        goto EXIT_FLAG;
    }

    ti936_sensor_stop_stream(ctxt, 0xff);

    CameraLockMutex(pCtxt->mutex);

    rc = pCtxt->sensor_platform_fcn_tbl.execute_power_setting(pCtxt->ctrl,
            pCtxt->sensor_lib.sensor_slave_info.power_setting_array.power_down_setting_a,
            pCtxt->sensor_lib.sensor_slave_info.power_setting_array.size_down, CAMERA_POWER_DOWN);
    rc = (rc == CAMERA_SUCCESS) ? 0 : -1;

    CameraUnlockMutex(pCtxt->mutex);

EXIT_FLAG:

   AIS_LOG_TI_LIB_ERR("E %s %p rc:%d", __func__, ctxt, rc);
   return 0;
}

static int ti936_sensor_power_suspend(void* ctxt, CameraPowerEventType powerEventId)
{
    int rc = 0;
    int num_tries = 0;
    if (powerEventId == CAMERA_POWER_DOWN || powerEventId == CAMERA_POWER_SUSPEND) {
        ti936_context_t* pCtxt = (ti936_context_t*)ctxt;

        ti936_disable_intr_pin(pCtxt);
        dig_rst1_timer_cancel = TRUE;
        digital_reset1_timer_counter = 0; // // Set 0 (Stop digital reset thread)
        pCtxt->state = TI936_STATE_SUSPEND;

        while (pCtxt->intr_in_process && num_tries < 3)
        {
            CameraSleep(TI936_INTR_SETTLE_SLEEP);
            num_tries++;
        }
    }
    return rc;
}

static int ti936_sensor_power_resume(void* ctxt, CameraPowerEventType powerEventId)
{
    int rc = 0;
    if (powerEventId == CAMERA_POWER_RESUME || powerEventId == CAMERA_POWER_UP) {
        ti936_context_t* pCtxt = (ti936_context_t*)ctxt;

        pCtxt->state = TI936_STATE_INVALID;
        pCtxt->errata_done = FALSE;
        init_notify = TRUE;

        AIS_LOG_TI_LIB_ALWAYS("Set initialization timer to 500ms at cold/warm boot");
        init_timer_counter = 50;

        rc = ti936_sensor_detect_device(pCtxt);
        if (rc != CAMERA_SUCCESS)
            return rc;

        rc = ti936_sensor_detect_device_channels(pCtxt);
        if (rc != CAMERA_SUCCESS)
            return rc;

        rc = ti936_sensor_init_setting(pCtxt);
        if (rc != CAMERA_SUCCESS)
            return rc;

        rc = ti936_enable_intr_pin(pCtxt);

        ti936_intr_handler(pCtxt);
    }
    return rc;
}

static int ti936_sensor_detect_device(void* ctxt)
{
    int rc = 0;

    ti936_context_t* pCtxt = (ti936_context_t*)ctxt;
    struct camera_i2c_reg_array dummy_reg[1], port_chg_regs[3];
    unsigned short port_chg_regs_size = 0;
    unsigned int i = 0;

    AIS_LOG_TI_LIB_DBG("detect ti936 0x%x", pCtxt->slave_addr);

    if (pCtxt->state >= TI936_STATE_DETECTED)
    {
        AIS_LOG_TI_LIB_DBG("already detected");
        return 0;
    }

    if (!pCtxt->sensor_i2c_tbl_initialized ||
        !pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array ||
        !pCtxt->sensor_platform_fcn_tbl.i2c_slave_read)
    {
      AIS_LOG_TI_LIB_ERR("I2C function table not initialized");
      return -1;
    }

    CameraLockMutex(pCtxt->mutex);

    if (pCtxt->sensor_lib.serdes_init_status && !pCtxt->init_settings_done) {
        pCtxt->errata_done = TRUE;
        goto error;
    }

    usleep(10000);
    pCtxt->ti936_reg_setting.delay = 0;
    pCtxt->ti936_reg_setting.reg_array = dummy_reg;
    pCtxt->ti936_reg_setting.size = ARRAY_SIZE(dummy_reg);
    pCtxt->ti936_reg_setting.reg_array[0].delay = 0;

    /* read bridge chip revision ID */
    pCtxt->ti936_reg_setting.reg_array[0].reg_addr = TI936_REV_ADDR;
    if ((rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_read(
                pCtxt->ctrl,
                pCtxt->slave_addr,
                &pCtxt->ti936_reg_setting)))
    {
            AIS_LOG_TI_LIB_ERR("Unable to read bridge chip revision ID");
            goto error;
    }

    pCtxt->revision = pCtxt->ti936_reg_setting.reg_array[0].reg_data;
    switch(pCtxt->revision)
    {
        case TI936_REV_ID_2:
            AIS_LOG_TI_LIB_DBG("ti936 rev 2 found");
            break;
        default: {
            rc = -1;
            AIS_LOG_TI_LIB_ERR("ti936 unknown rev found 0x%x", pCtxt->ti936_reg_setting.reg_array[0].reg_data);
            goto error;
        }
    }

    ti936_gpo2_errata_process(pCtxt);

error:
    pCtxt->state = TI936_STATE_DETECTED;

    pCtxt->ti936_reg_setting.reg_array = NULL;
    CameraUnlockMutex(pCtxt->mutex);

    return 0;
}


static int read_int_sts(ti936_context_t* pCtxt, unsigned short *intr_src_mask)
{
    int rc = 0, num_tries = 0;
    unsigned short inter_ports = 0;

    unsigned int i = 0;
    struct camera_i2c_reg_setting ti936_reg_setting;
    struct camera_i2c_reg_array dummy_reg[1];

    if (pCtxt == NULL)
    {
        AIS_LOG_TI_LIB_ERR("Invalid ti936 context state");
        return -1;
    }

    if (intr_src_mask == NULL)
    {
        AIS_LOG_TI_LIB_ERR("Invalid src mask");
        return -1;
    }

    if (pCtxt->state == TI936_STATE_SUSPEND)
    {
        AIS_LOG_TI_LIB_ERR("Do not read int status due to suspend state");
        return rc;
    }

    ti936_reg_setting.delay = 0;
    ti936_reg_setting.addr_type = CAMERA_I2C_BYTE_ADDR;
    ti936_reg_setting.data_type = CAMERA_I2C_BYTE_DATA;
    ti936_reg_setting.reg_array = dummy_reg;
    ti936_reg_setting.size = ARRAY_SIZE(dummy_reg);
    ti936_reg_setting.reg_array[0].delay = 0;
    ti936_reg_setting.reg_array[0].reg_addr = 0x24; /* INTS register */

    while(num_tries < I2C_RETRY_COUNT){
      rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_read(
                  pCtxt->ctrl,
                  pCtxt->slave_addr,
                  &ti936_reg_setting);
      if(!rc)
        break;

      num_tries++;
      CameraSleep(1);
    }
    if (rc)
    {
        AIS_LOG_TI_LIB_ERR("Failed to read INTS register");
        return -rc;

    }
    else
    {
        AIS_LOG_TI_LIB_ALWAYS("read INT status as = 0x%x", ti936_reg_setting.reg_array[0].reg_data);
    }

    for (i = 0; i < pCtxt->num_supported_sensors; i++)
    {
        if (ti936_reg_setting.reg_array[0].reg_data & (1 << pCtxt->ti936_sensors[i].rxport))
        {
            inter_ports |= 1 << pCtxt->ti936_sensors[i].rxport;
        }
    }

    *intr_src_mask = inter_ports;

    return rc;
}

static int update_latest_lock_pass_status(ti936_context_t* pCtxt, uint32 rx_port, uint32 src_num)
{
    int rc = 0, num_tries = 0;
    unsigned short sts0_data, sts1_data, sts2_data, sts3_data;
    struct camera_i2c_reg_setting ti936_reg_setting;
    struct camera_i2c_reg_array dummy_reg[1];

    if (pCtxt->state == TI936_STATE_SUSPEND) {
        AIS_LOG_TI_LIB_ERR("Do not update lock and pass status due to suspend state");
        return rc;
    }

    ti936_reg_setting.delay = 0;
    ti936_reg_setting.addr_type = CAMERA_I2C_BYTE_ADDR;
    ti936_reg_setting.data_type = CAMERA_I2C_BYTE_DATA;
    ti936_reg_setting.reg_array = dummy_reg;
    ti936_reg_setting.size = ARRAY_SIZE(dummy_reg);
    ti936_reg_setting.reg_array[0].delay = 0;
    ti936_reg_setting.reg_array[0].reg_addr = 0x4c;
    ti936_reg_setting.reg_array[0].reg_data = TI936_PORT_SEL(rx_port);
    /* LOCK to protect RX_SELECT register and subsequent RX operations */
    while (num_tries < I2C_RETRY_COUNT) {
        rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
                pCtxt->ctrl,
                pCtxt->slave_addr,
                &ti936_reg_setting);
        if (!rc)
            break;
        num_tries++;
        CameraSleep(TI936_SIGNAL_LOCK_PASS_WAIT);
    }

    if (rc)
    {
        AIS_LOG_TI_LIB_ERR("Failed to set port %d ", rx_port);
        sts0_data = 0x123; // error number & lock and pass error
        sts1_data = 0x0;   // lock and pass error
        sts2_data = 0x0;   // error
        sts3_data = 0x0;   // error
        goto error;
    }
    else
    {
        /* Read Port status register */
        ti936_reg_setting.reg_array[0].reg_addr = 0xdb;
        while (num_tries < I2C_RETRY_COUNT) {
            rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_read(
                      pCtxt->ctrl,
                      pCtxt->slave_addr,
                      &ti936_reg_setting);
            if (!rc)
                break;

            num_tries++;
            CameraSleep(TI936_SIGNAL_LOCK_PASS_WAIT);
        }
        if (rc) {
            AIS_LOG_TI_LIB_ERR("Failed to read PORT_ISR_LO port %d ", rx_port);
            sts0_data = 0x123; // error number & lock and pass error
            sts1_data = 0x0;   // lock and pass error
            sts2_data = 0x0;   // error
            sts3_data = 0x0;   // error
            goto error;
        }

        sts0_data = ti936_reg_setting.reg_array[0].reg_data;

        ti936_reg_setting.reg_array[0].reg_addr = 0x4d; /* RX_PORT_STS1 */
        while (num_tries < I2C_RETRY_COUNT) {
            rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_read(
                      pCtxt->ctrl,
                      pCtxt->slave_addr,
                      &ti936_reg_setting);
            if (!rc)
                break;

            num_tries++;
            CameraSleep(TI936_SIGNAL_LOCK_PASS_WAIT);
        }

        if (rc) {
            AIS_LOG_TI_LIB_ERR("Failed to read RX_PORT_STATUS1 port %d ", rx_port);
            sts0_data = 0x123; // error number & lock and pass error
            sts1_data = 0x0;   // lock and pass error
            sts2_data = 0x0;   // error
            sts3_data = 0x0;   // error
            goto error;
        }

        sts1_data = ti936_reg_setting.reg_array[0].reg_data;

        ti936_reg_setting.reg_array[0].reg_addr = 0x4e; /* RX_PORT_STS2 */
        while (num_tries < I2C_RETRY_COUNT) {
            rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_read(
                      pCtxt->ctrl,
                      pCtxt->slave_addr,
                      &ti936_reg_setting);
            if (!rc)
                break;

            num_tries++;
            CameraSleep(TI936_SIGNAL_LOCK_PASS_WAIT);
        }

        if (rc) {
            AIS_LOG_TI_LIB_ERR("Failed to read RX_PORT_STATUS2 port %d ", rx_port);
            sts0_data = 0x123; // error number & lock and pass error
            sts1_data = 0x0;   // lock and pass error
            sts2_data = 0x0;   // error
            sts3_data = 0x0;   // error
            goto error;
        }

        sts2_data = ti936_reg_setting.reg_array[0].reg_data;

        ti936_reg_setting.reg_array[0].reg_addr = 0x7a; /* CSI_RX_STS */
        while (num_tries < I2C_RETRY_COUNT) {
            rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_read(
                      pCtxt->ctrl,
                      pCtxt->slave_addr,
                      &ti936_reg_setting);
            if (!rc)
                break;

            num_tries++;
            CameraSleep(TI936_SIGNAL_LOCK_PASS_WAIT);
        }

        if (rc) {
            AIS_LOG_TI_LIB_ERR("Failed to read CSI_RX_STS port %d ", rx_port);
            sts0_data = 0x123; // error number & lock and pass error
            sts1_data = 0x0;   // lock and pass error
            sts2_data = 0x0;   // error
            sts3_data = 0x0;   // error
            goto error;
        }

        sts3_data = ti936_reg_setting.reg_array[0].reg_data;

    }

error:
        AIS_LOG_TI_LIB_ALWAYS("read RX port %d status [0x%x, 0x%x, 0x%x, 0x%x]",
                           rx_port, sts0_data, sts1_data, sts2_data, sts3_data);

        if (pCtxt->use_errata)
           AIS_LOG_TI_LIB_ALWAYS("last_init_timer=%d errata is %s",last_init_timer_counter, pCtxt->errata_done ? "done" : "NOT done");

        pCtxt->ti936_sensors[src_num].lock_status = ((sts1_data & 0x01) == 0x1) ? TRUE : FALSE;
        pCtxt->ti936_sensors[src_num].pass_status = ((sts1_data & 0x02) == 0x2) ? TRUE : FALSE;
        pCtxt->ti936_sensors[src_num].lock_pass_status = ((sts1_data & 0x03) == 0x3) ? SIGNAL_LOCKED : SIGNAL_LOST;

    return rc;
}
static int read_lock_pass_status(ti936_context_t* pCtxt, uint32 rx_port, uint32 src_num)
{
    int rc = 0;
    struct camera_input_status_t sensor_status;

    sensor_status.src = src_num;

    CameraLockMutex(pCtxt->mutex);

    if (pCtxt->sensor_lib.serdes_init_status && !pCtxt->init_settings_done)
    {
        struct camera_i2c_reg_setting ti936_reg_setting;
        struct camera_i2c_reg_array dummy_reg[1];
        ti936_reg_setting.delay = 0;
        ti936_reg_setting.addr_type = CAMERA_I2C_BYTE_ADDR;
        ti936_reg_setting.data_type = CAMERA_I2C_BYTE_DATA;
        ti936_reg_setting.reg_array = dummy_reg;
        ti936_reg_setting.size = ARRAY_SIZE(dummy_reg);
        ti936_reg_setting.reg_array[0].delay = 0;
        ti936_reg_setting.reg_array[0].reg_addr = 0x04;
        ti936_reg_setting.reg_array[0].reg_data = 0x00;
        rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_read(
           pCtxt->ctrl,
           pCtxt->slave_addr,
           &ti936_reg_setting);
        if (rc)
        {
           AIS_LOG_TI_LIB_ERR("Failed to read device sts");
           pCtxt->ti936_sensors[src_num].lock_status = FALSE;
           pCtxt->ti936_sensors[src_num].pass_status = FALSE;
           pCtxt->ti936_sensors[src_num].lock_pass_status = SIGNAL_LOST;
        }
        else {
           pCtxt->ti936_sensors[src_num].lock_status =
             ((ti936_reg_setting.reg_array[0].reg_data & 0x04) == 0x4) ? TRUE : FALSE;
           pCtxt->ti936_sensors[src_num].pass_status =
             (ti936_reg_setting.reg_array[0].reg_data & 0x08) ? TRUE : FALSE;
           pCtxt->ti936_sensors[src_num].lock_pass_status =
             ((ti936_reg_setting.reg_array[0].reg_data & 0x0c) == 0xc) ? SIGNAL_LOCKED : SIGNAL_LOST;
        }

        goto lock_pass;
    }

    CameraUnlockMutex(pCtxt->mutex);

    CameraSleep(TI936_SIGNAL_LOCK_PASS_WAIT);

    CameraLockMutex(pCtxt->mutex);
    rc = update_latest_lock_pass_status(pCtxt, rx_port, src_num);

lock_pass:

        if (pCtxt->ti936_sensors[src_num].lock_status) {
           pCtxt->ti936_reg_setting.reg_array = ti936_pat_gen_off_reg_array;
           pCtxt->ti936_reg_setting.size = ARRAY_SIZE(ti936_pat_gen_off_reg_array);
           rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
                   pCtxt->ctrl,
                   pCtxt->slave_addr,
                   &pCtxt->ti936_reg_setting);
           if (rc)
           {
               AIS_LOG_TI_LIB_ERR("ti936 0x%x failed to pattern gen off",
                                 pCtxt->slave_addr);
           }

           if (!pCtxt->errata_done && pCtxt->use_errata) {
               AIS_LOG_TI_LIB_ALWAYS("Set initialization timer to 1000ms by detecting 1st lock");
               init_timer_counter = 100;
               ti936_gpo2_errata_process(pCtxt);
               //Update latest status after gpo2_errata_process
               rc = update_latest_lock_pass_status(pCtxt, rx_port, src_num);
           }
           if (!pCtxt->use_errata && ((!old_lock_status) || init_notify)) {
               dig_rst1_timer_cancel = TRUE;
               digital_reset1_timer_counter = 150; // Set 15 s for vehicles other than 913a
           }
        } else {
           pCtxt->ti936_reg_setting.reg_array = ti936_pat_gen_on_reg_array;
           pCtxt->ti936_reg_setting.size = ARRAY_SIZE(ti936_pat_gen_on_reg_array);
           rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
                   pCtxt->ctrl,
                   pCtxt->slave_addr,
                   &pCtxt->ti936_reg_setting);
           if (rc)
           {
               AIS_LOG_TI_LIB_ERR("ti936 0x%x failed to pattern gen on",
                                 pCtxt->slave_addr);
           }

           pCtxt->errata_done = FALSE;
           dig_rst1_timer_cancel = TRUE;
           digital_reset1_timer_counter = 0; // Set 0 (Stop digital reset thread)
        }

        if (pCtxt->ti936_sensors[src_num].lock_pass_status == SIGNAL_LOCKED)
           sensor_status.event = INPUT_SIGNAL_VALID_EVENT;
        else
           sensor_status.event = INPUT_SIGNAL_LOST_EVENT;

        if(old_lock_pass_status != pCtxt->ti936_sensors[src_num].lock_pass_status || init_notify){
          AIS_LOG_TI_LIB_ALWAYS("Notify Video is %s",
                           pCtxt->ti936_sensors[src_num].lock_pass_status == SIGNAL_LOCKED ? "LOCKED" : "UNLOCKED");

          pCtxt->sensor_platform_fcn_tbl.input_status_cb(pCtxt->ctrl, &sensor_status);
          old_lock_pass_status = pCtxt->ti936_sensors[src_num].lock_pass_status;
        }

        if (old_pass_status && (!pCtxt->ti936_sensors[src_num].pass_status)) {
            dig_rst1_timer_cancel = TRUE;
            digital_reset1_timer_counter = 130; // Set 13 s by detecting 1st pass error
        }
        old_lock_status = pCtxt->ti936_sensors[src_num].lock_status;
        old_pass_status = pCtxt->ti936_sensors[src_num].pass_status;

    CameraUnlockMutex(pCtxt->mutex);

    return rc;
}

static void ti936_intr_handler(void* data)
{
    unsigned int i = 0;
    int rc = 0;
    unsigned short intr_srcs = 0x0f;

    ti936_context_t* pCtxt = (ti936_context_t*)data;

    if(pCtxt == NULL)
    {
        AIS_LOG_TI_LIB_ERR("Invalid ti936 context");
        return;
    }

    if (pCtxt->state < TI936_STATE_INITIALIZED)
    {
        AIS_LOG_TI_LIB_ERR("Invalid ti936 context state");
        return;
    }

    if (pCtxt->state == TI936_STATE_SUSPEND)
    {
        AIS_LOG_TI_LIB_DBG("Received interrupt in suspend state");
        return;
    }

    pCtxt->intr_in_process = TRUE;
    AIS_LOG_TI_LIB_ERR("ti936_intr_handler %x!", pCtxt->slave_addr);

    while ((intr_srcs & 0x0F) && (pCtxt->state != TI936_STATE_SUSPEND))
    {
        for (i = 0; i < pCtxt->num_supported_sensors; i++)
        {
            if (!(intr_srcs & (1 << pCtxt->ti936_sensors[i].rxport)))
                continue;

            read_lock_pass_status(pCtxt, pCtxt->ti936_sensors[i].rxport, i);
        }

        CameraSleep(TI936_INTR_SETTLE_SLEEP);

        rc = read_int_sts(pCtxt, &intr_srcs);
        if (rc < 0)
        {
          AIS_LOG_TI_LIB_ERR("Failed to read INTS status");
          intr_srcs = 0x0f;
        }
    }

    pCtxt->intr_in_process = FALSE;
}

static int ti936_sensor_detect_device_channels(void* ctxt)
{
    int rc = 0;
    unsigned int i = 0;
    struct camera_i2c_reg_array dummy_reg[1];
    struct camera_i2c_reg_setting ti936_reg_setting;
    static unsigned int intr_thread_setup_done = 0;

    ti936_context_t* pCtxt = (ti936_context_t*)ctxt;

    AIS_LOG_TI_LIB_DBG("initialize ti936 0x%x with %d sensors",
                       pCtxt->slave_addr,
                       pCtxt->num_supported_sensors);

    if (pCtxt->state >= TI936_STATE_INITIALIZED)
    {
        AIS_LOG_TI_LIB_ERR("already detected %d out of %d",
                           pCtxt->num_connected_sensors,
                           pCtxt->num_supported_sensors);
        return 0;
    }
    else if (pCtxt->state != TI936_STATE_DETECTED)
    {
        AIS_LOG_TI_LIB_ERR("ti936 0x%x not detected - wrong state",
                           pCtxt->slave_addr);
        return -1;
    }

    if(!intr_thread_setup_done){
      pCtxt->enable_intr = FALSE;
      rc = pCtxt->sensor_platform_fcn_tbl.setup_gpio_interrupt(pCtxt->ctrl,
              CAMERA_GPIO_INTR, ti936_intr_handler, pCtxt);
      intr_thread_setup_done = 1;
    }

    rc = ti936_set_init_sequence(pCtxt);
    if (!rc)
    {
        struct camera_i2c_reg_array dummy_reg[1];

        pCtxt->num_connected_sensors = 0;
        for (i = 0; i < pCtxt->num_supported_sensors; i++)
        {
#if INITIALIZE_SERIALIZER
           /* initialize remote serializer */
           if (pCtxt->ti936_sensors[i].slave_state == SLAVE_STATE_SERIALIZER_DETECTED){
              rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
                     pCtxt->ctrl,
                     pCtxt->ti936_sensors[i].serializer_alias,
                     &ti936_serializer_setting);
              if (rc)
              {
                  AIS_LOG_TI_LIB_ERR("Failed to init serializer(0x%x)",
                                     pCtxt->ti936_sensors[i].serializer_alias);
                  continue;
              }

              ti936_reg_setting.delay = 0;
              ti936_reg_setting.addr_type = CAMERA_I2C_BYTE_ADDR;
              ti936_reg_setting.data_type = CAMERA_I2C_BYTE_DATA;
              ti936_reg_setting.reg_array = dummy_reg;
              ti936_reg_setting.size = ARRAY_SIZE(dummy_reg);
              ti936_reg_setting.reg_array[0].delay = 0;
              ti936_reg_setting.reg_array[0].reg_addr = 0x01;
              ti936_reg_setting.reg_array[0].reg_data = 0x06;

              rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
                          pCtxt->ctrl,
                          pCtxt->slave_addr,
                          &ti936_reg_setting);

              if(!rc)
                AIS_LOG_TI_LIB_ERR("gpio_errata done");
           }
#endif

            pCtxt->ti936_sensors[i].slave_state = SLAVE_STATE_DETECTED;
            pCtxt->rxport_en &= pCtxt->ti936_sensors[i].rxport_en;
            pCtxt->sensor_lib.src_id_enable_mask |= (1 << i);
            pCtxt->num_connected_sensors++;

            /* read initial status of the sensor */
            rc = read_lock_pass_status(pCtxt, pCtxt->ti936_sensors[i].rxport, i);
            if (rc)
            {
                AIS_LOG_TI_LIB_ERR("sensor 0x%x could not read initial status",
                                   pCtxt->ti936_sensors[i].sensor_alias);
            }
        }

        pCtxt->state = TI936_STATE_INITIALIZED;

        /* *setup interrupts* */
        pCtxt->enable_intr = TRUE;

        pCtxt->ti936_reg_setting.reg_array = ti936_pat_gen_reg_array;
        pCtxt->ti936_reg_setting.size = ARRAY_SIZE(ti936_pat_gen_reg_array);
        rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
                pCtxt->ctrl,
                pCtxt->slave_addr,
                &pCtxt->ti936_reg_setting);
        if (rc)
        {
            AIS_LOG_TI_LIB_ERR("ti936 0x%x failed to pattern gen",
                               pCtxt->slave_addr);
        }

        if (pCtxt->sensor_lib.serdes_init_status && !pCtxt->init_settings_done)
        {
            return 0;
        }
        pCtxt->ti936_reg_setting.reg_array = ti936_init_intr_reg_array;
        pCtxt->ti936_reg_setting.size = ARRAY_SIZE(ti936_init_intr_reg_array);
        rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
                pCtxt->ctrl,
                pCtxt->slave_addr,
                &pCtxt->ti936_reg_setting);
        if (rc)
        {
            AIS_LOG_TI_LIB_ERR("ti936 0x%x failed to init interrupt",
                               pCtxt->slave_addr);
        }

        ti936_reg_setting.delay = 0;
        ti936_reg_setting.addr_type = CAMERA_I2C_BYTE_ADDR;
        ti936_reg_setting.data_type = CAMERA_I2C_BYTE_DATA;
        ti936_reg_setting.reg_array = dummy_reg;
        ti936_reg_setting.size = ARRAY_SIZE(dummy_reg);
        ti936_reg_setting.reg_array[0].delay = 0;
        ti936_reg_setting.reg_array[0].reg_addr = 0x23;

        if (pCtxt->num_supported_sensors == 2)
                ti936_reg_setting.reg_array[0].reg_data = 0x83;
        else
                ti936_reg_setting.reg_array[0].reg_data = (0x80 | 1 << pCtxt->ti936_sensors[i].rxport);

        rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
                      pCtxt->ctrl,
                      pCtxt->slave_addr,
                      &ti936_reg_setting);
        if(rc)
            AIS_LOG_TI_LIB_ERR("ti936 0x%x failed to INTERRUPT_CTL",
                               pCtxt->slave_addr);
        /* ****************** */

        place_marker("QCAR - sensor probed");
        AIS_LOG_TI_LIB_DBG("ti936 detected %d out of %d",
                           pCtxt->num_connected_sensors,
                           pCtxt->num_supported_sensors);
    } else {

        pCtxt->num_connected_sensors = 0;
        for (i = 0; i < pCtxt->num_supported_sensors; i++)
        {
            pCtxt->ti936_sensors[i].slave_state = SLAVE_STATE_DETECTED;
            pCtxt->rxport_en &= pCtxt->ti936_sensors[i].rxport_en;
            pCtxt->sensor_lib.src_id_enable_mask |= (1 << i);
            pCtxt->num_connected_sensors++;
        }

        pCtxt->state = TI936_STATE_INITIALIZED;

        /* *setup interrupts* */
        pCtxt->enable_intr = TRUE;

        place_marker("QCAR - sensor probed");
        AIS_LOG_TI_LIB_DBG("ti936 detected %d out of %d",
                           pCtxt->num_connected_sensors,
                           pCtxt->num_supported_sensors);

        AIS_LOG_TI_LIB_ERR("ti936 reinitialization start due to init sequence failed");
        /* Execute reinitialization process */
        struct camera_i2c_reg_array dummy_reg[1];
        struct camera_i2c_reg_setting ti936_reg_setting;

        ti936_reg_setting.delay = 0;
        ti936_reg_setting.addr_type = CAMERA_I2C_BYTE_ADDR;
        ti936_reg_setting.data_type = CAMERA_I2C_BYTE_DATA;
        ti936_reg_setting.reg_array = dummy_reg;
        ti936_reg_setting.size = ARRAY_SIZE(dummy_reg);
        ti936_reg_setting.reg_array[0].delay = 0;
        ti936_reg_setting.reg_array[0].reg_addr = 0x65; //SlaveAlias[0]
        ti936_reg_setting.reg_array[0].reg_data = 0x00; // Force setting 0

        CameraLockMutex(pCtxt->mutex);
        pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
               pCtxt->ctrl,
               pCtxt->slave_addr,
               &ti936_reg_setting);
        CameraUnlockMutex(pCtxt->mutex);

        pCtxt->under_reinit_process = TRUE;
    }

    return 0;
}


static int ti936_sensor_set_numer_of_supported_sensors(void* ctxt, uint32 sensors_count)
{
    ti936_context_t* pCtxt = (ti936_context_t*)ctxt;

    if (pCtxt->num_supported_sensors < sensors_count)
        return -1;

    pCtxt->num_supported_sensors = sensors_count;

    return 0;
}

static int ti936_sensor_set_data_order(void* ctxt, uint32 data_order)
{
    ti936_context_t* pCtxt = (ti936_context_t*)ctxt;

    if (data_order)
        pCtxt->data_order = data_order;

    return 0;
}


static int ti936_sensor_set_input_mode(void* ctxt, uint32 input_mode)
{
    ti936_context_t* pCtxt = (ti936_context_t*)ctxt;

    if (input_mode == MODE_CSI)
        pCtxt->input_type = _MODE_FPD3_INPUT_CSI;
    else
        pCtxt->input_type = _MODE_FPD3_INPUT_RAW;

    return 0;
}

static int ti936_sensor_set_bcc_speed(void* ctxt, uint32 bcc_speed)
{
    ti936_context_t* pCtxt = (ti936_context_t*)ctxt;

    if (bcc_speed == BCC_I2C_FERQ_10MBPS)
        pCtxt->bcc_i2c_freq = BACK_CHANNEL_I2C_FERQ_10MB;
    else
        pCtxt->bcc_i2c_freq = BACK_CHANNEL_I2C_FERQ_2_5MB;

    return 0;
}

static int ti936_sensor_allow_to_use_errata(void* ctxt, uint32 allow_to_use_errata)
{
    ti936_context_t* pCtxt = (ti936_context_t*)ctxt;

    if (allow_to_use_errata)
        pCtxt->use_errata = TRUE;

    return 0;
}

static int ti936_sensor_init_setting (void* ctxt)
{
    (void)ctxt;

    int rc = 0;
    int err = 0;
    unsigned int i = 0;
    struct camera_i2c_reg_array set_group_alias[2];
    unsigned short set_group_size = 0;
    struct camera_i2c_reg_array set_indiv_alias[8];
    unsigned short set_indiv_size = 0;
    ti936_context_t* pCtxt = (ti936_context_t*)ctxt;
    unsigned int src_mask = 0;

    if (pCtxt->sensor_lib.serdes_init_status && !pCtxt->init_settings_done)
    {
        pCtxt->ti936_sensors[0].slave_state = SLAVE_STATE_INITIALIZED;
        pCtxt->init_settings_done = TRUE;
        return rc;
    }
    CameraLockMutex(pCtxt->mutex);
    for (i = 0; i < pCtxt->num_supported_sensors; i++)
    {
        if (SLAVE_STATE_DETECTED == pCtxt->ti936_sensors[i].slave_state)
        {
            src_mask |= (1 << pCtxt->ti936_sensors[i].rxport);
            ADD_I2C_REG_ARRAY(set_indiv_alias, set_indiv_size, 0x4c, TI936_PORT_SEL(pCtxt->ti936_sensors[i].rxport), _reg_delay_);
            ADD_I2C_REG_ARRAY(set_indiv_alias, set_indiv_size, 0x65, pCtxt->ti936_sensors[i].sensor_alias, _reg_delay_);
        }
    }

    place_marker("QCAR sensor init");

    if (!src_mask)
    {
        AIS_LOG_TI_LIB_DBG("skipping as no sensors detected");
        CameraUnlockMutex(pCtxt->mutex);
        return 0;
    }

    ADD_I2C_REG_ARRAY(set_group_alias, set_group_size, 0x4c, src_mask & 0x0f, _reg_delay_);
    ADD_I2C_REG_ARRAY(set_group_alias, set_group_size, 0x65, pCtxt->slave_alias_group, _reg_delay_);


    /* set group slave alias */
    pCtxt->ti936_reg_setting.reg_array = set_group_alias;
    pCtxt->ti936_reg_setting.size = set_group_size;
    rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
            pCtxt->ctrl,
            pCtxt->slave_addr,
            &pCtxt->ti936_reg_setting);
    if (rc)
    {
        err = rc;
        AIS_LOG_TI_LIB_DBG("ti936 0x%x failed to set group alias",
                           pCtxt->slave_addr);
        goto RESET_ALIAS;
    }

    /* init all slaves */
    pCtxt->ov_reg_setting.reg_array = ov_init_reg_array;
    pCtxt->ov_reg_setting.size = ARRAY_SIZE(ov_init_reg_array);
    AIS_LOG_TI_LIB_DBG("initializing %d registers for slave %x",
                       pCtxt->ov_reg_setting.size, pCtxt->slave_alias_group);

    if (pCtxt->ov_reg_setting.size)
    {
        rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
                pCtxt->ctrl,
                pCtxt->slave_alias_group,
                &pCtxt->ov_reg_setting);
        if (rc)
        {
            err = rc;
            AIS_LOG_TI_LIB_ERR("sensor 0x%x failed to init",
                               pCtxt->ti936_sensors[i].sensor_alias);
            goto RESET_ALIAS;
        }
    }

    for (i = 0; i < pCtxt->num_supported_sensors; i++)
    {
        if ((1 << pCtxt->ti936_sensors[i].rxport) & src_mask)
        {
            pCtxt->ti936_sensors[i].slave_state = SLAVE_STATE_INITIALIZED;
        }
    }

RESET_ALIAS:
    pCtxt->ti936_reg_setting.reg_array = set_indiv_alias;
    pCtxt->ti936_reg_setting.size = set_indiv_size;
    rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
            pCtxt->ctrl,
            pCtxt->slave_addr,
            &pCtxt->ti936_reg_setting);
    if (rc)
    {
        err = rc;
        AIS_LOG_TI_LIB_ERR("ti936 0x%x failed to set indiv alias",
                           pCtxt->slave_addr);
    }

    CameraUnlockMutex(pCtxt->mutex);

    /* TODO: cleanup initialized slaves in case of error */
    place_marker("QCAR sensor initialized");

    if (err != 0) {
        AIS_LOG_TI_LIB_ERR("start reinit process since ti936_sensor_init_setting failed");
        /* Execute reinitialization process */
        struct camera_i2c_reg_array dummy_reg[1];
        struct camera_i2c_reg_setting ti936_reg_setting;

        ti936_reg_setting.delay = 0;
        ti936_reg_setting.addr_type = CAMERA_I2C_BYTE_ADDR;
        ti936_reg_setting.data_type = CAMERA_I2C_BYTE_DATA;
        ti936_reg_setting.reg_array = dummy_reg;
        ti936_reg_setting.size = ARRAY_SIZE(dummy_reg);
        ti936_reg_setting.reg_array[0].delay = 0;
        ti936_reg_setting.reg_array[0].reg_addr = 0x65; //SlaveAlias[0]
        ti936_reg_setting.reg_array[0].reg_data = 0x00; // Force setting 0

        CameraLockMutex(pCtxt->mutex);
        pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
               pCtxt->ctrl,
               pCtxt->slave_addr,
               &ti936_reg_setting);
        CameraUnlockMutex(pCtxt->mutex);

        pCtxt->under_reinit_process = TRUE;
    }
    
    return 0;
}

static int ti936_sensor_set_channel_mode (void* ctxt, unsigned int src_id_mask, unsigned int mode)
{
    (void)ctxt;
    (void)mode;
    (void)src_id_mask;

  return 0;
}

static int ti936_sensor_start_stream(void* ctxt, unsigned int src_id_mask)
{
    int rc = 0;
    unsigned int i = 0;
    unsigned int started_mask = 0;

    ti936_context_t* pCtxt = (ti936_context_t*)ctxt;

    /* start slaves first */
    for (i = 0; i < pCtxt->num_supported_sensors; i++)
    {
        if ((1 << i) & src_id_mask)
        {
            ti936_slave_devices_info_t* ti936_slave = &pCtxt->ti936_sensors[i];
            if (SLAVE_STATE_INITIALIZED == ti936_slave->slave_state)
            {
                int num_tries = 0;

                AIS_LOG_TI_LIB_DBG("starting slave %x [%d]",
                                   ti936_slave->sensor_alias,
                                   ti936_slave->lock_pass_status);
                if (pCtxt->ov_reg_setting.size)
                {
                    CameraLockMutex(pCtxt->mutex);
                    pCtxt->ov_reg_setting.reg_array = ov_start_reg_array;
                    pCtxt->ov_reg_setting.size = ARRAY_SIZE(ov_start_reg_array);
                    rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
                            pCtxt->ctrl,
                            ti936_slave->sensor_alias,
                            &pCtxt->ov_reg_setting);
                    CameraUnlockMutex(pCtxt->mutex);
                    if (rc)
                    {
                        AIS_LOG_TI_LIB_ERR("sensor 0x%x failed to start",
                                           ti936_slave->sensor_alias);
                        break;
                    }
                }

                while (ti936_slave->lock_pass_status != SIGNAL_LOCKED)
                {
                    if (TI936_SIGNAL_LOCK_NUM_TRIES == num_tries)
                    {
                        /* TODO: in case of error, cleanup other sensors that were started */
                        AIS_LOG_TI_LIB_ERR("ti936 0x%x not locked timeout",
                                           ti936_slave->sensor_alias);
                        break;
                    }
                    AIS_LOG_TI_LIB_ERR("ti936 0x%x not locked try %d",
                                       ti936_slave->sensor_alias, num_tries);

                    CameraSleep(TI936_SIGNAL_LOCK_WAIT);
                    num_tries++;
                }

                pCtxt->sensor_status[i].src = i;
                if(ti936_slave->lock_pass_status == SIGNAL_LOCKED)
                {
                    pCtxt->sensor_status[i].event = INPUT_SIGNAL_VALID_EVENT;
                }
                else
                {
                    pCtxt->sensor_status[i].event = INPUT_SIGNAL_LOST_EVENT;
                }

                read_lock_pass_status(pCtxt, pCtxt->ti936_sensors[i].rxport, i);
                init_notify = FALSE;

                pCtxt->ti936_sensors[i].slave_state = SLAVE_STATE_STREAMING;
                started_mask |= (1 << i);
            }
            else
            {
                /*TODO: change this to SERR once we limit which slaves to start*/
                AIS_LOG_TI_LIB_ERR("sensor 0x%x not ready to start (state=%d) - bad state",
                        ti936_slave->sensor_alias, ti936_slave->slave_state);
                read_lock_pass_status(pCtxt, pCtxt->ti936_sensors[i].rxport, i);
            }
        }
    }

    /* TODO: in case of error, cleanup other sensors that were started */

    /* then start ti936 transmitter if not already started */
    if (!rc &&
        TI936_STATE_INITIALIZED == pCtxt->state &&
        started_mask)
    {
        AIS_LOG_TI_LIB_ALWAYS("starting ti936 0x%x transmitter (%x)",
                           pCtxt->slave_addr, started_mask);

        CameraLockMutex(pCtxt->mutex);
        pCtxt->ti936_reg_setting.reg_array = ti936_start_reg_array;
        pCtxt->ti936_reg_setting.size = ARRAY_SIZE(ti936_start_reg_array);
        rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
                pCtxt->ctrl,
                pCtxt->slave_addr,
                &pCtxt->ti936_reg_setting);
        CameraUnlockMutex(pCtxt->mutex);
        if (rc)
        {
            AIS_LOG_TI_LIB_ERR("ti936 0x%x failed to start", pCtxt->slave_addr);
        }

        pCtxt->streaming_src_mask |= started_mask;
        pCtxt->state = TI936_STATE_STREAMING;
    }

    place_marker("QCAR sensor started");

    return rc;
}

static int ti936_sensor_stop_stream(void* ctxt, unsigned int src_id_mask)
{
    int rc = 0;
    unsigned int i = 0;

    ti936_context_t* pCtxt = (ti936_context_t*)ctxt;

    /* stop transmitter first if no more clients */
    if (!rc && TI936_STATE_STREAMING == pCtxt->state)
    {
        pCtxt->streaming_src_mask &= (~src_id_mask);
        AIS_LOG_TI_LIB_ALWAYS("stopping ti936 0x%x transmitter (%x)",
                           pCtxt->slave_addr, pCtxt->streaming_src_mask);

        /* stop if no slaves streaming */
        if (!pCtxt->streaming_src_mask)
        {
            CameraLockMutex(pCtxt->mutex);
            pCtxt->ti936_reg_setting.reg_array = ti936_stop_reg_array;
            pCtxt->ti936_reg_setting.size = ARRAY_SIZE(ti936_stop_reg_array);
            rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
                        pCtxt->ctrl,
                        pCtxt->slave_addr,
                        &pCtxt->ti936_reg_setting);
            CameraUnlockMutex(pCtxt->mutex);
            if (rc)
            {
                AIS_LOG_TI_LIB_ERR("ti936 0x%x failed to stop",
                                   pCtxt->slave_addr);
            }

            pCtxt->state = TI936_STATE_INITIALIZED;
        }
    }

    /* then stop slaves */
    for (i = 0; i < pCtxt->num_supported_sensors; i++)
    {
        if ((1 << i) & src_id_mask)
        {
            AIS_LOG_TI_LIB_DBG("stopping slave %x",
                               pCtxt->ti936_sensors[i].sensor_alias);

            if (SLAVE_STATE_STREAMING == pCtxt->ti936_sensors[i].slave_state)
            {
                if (pCtxt->ov_reg_setting.size)
                {
                    CameraLockMutex(pCtxt->mutex);
                    pCtxt->ov_reg_setting.reg_array = ov_stop_reg_array;
                    pCtxt->ov_reg_setting.size = ARRAY_SIZE(ov_stop_reg_array);
                    rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
                            pCtxt->ctrl,
                            pCtxt->ti936_sensors[i].sensor_alias,
                            &pCtxt->ov_reg_setting);
                    CameraUnlockMutex(pCtxt->mutex);
                    if (rc)
                    {
                        AIS_LOG_TI_LIB_ERR("sensor 0x%x failed to stop",
                                           pCtxt->ti936_sensors[i].sensor_alias);
                        break;
                    }
                }
                pCtxt->ti936_sensors[i].slave_state = SLAVE_STATE_INITIALIZED;
            }
            else
            {
                /* TODO: change this to SERR once we limit which slaves to stop */
                AIS_LOG_TI_LIB_DBG("sensor 0x%x not in state to stop (state=%d) - bad state",
                                   pCtxt->ti936_sensors[i].sensor_alias,
                                   pCtxt->ti936_sensors[i].slave_state);
            }
        }
    }

    /* TODO: cleanup in case of failure */


    place_marker("QCAR sensor stopped");

    return rc;
}

static int ti936_sensor_set_platform_func_table(void* ctxt, sensor_platform_func_table_t* table)
{
    ti936_context_t* pCtxt = (ti936_context_t*)ctxt;

    if (!pCtxt->sensor_i2c_tbl_initialized)
    {
        if (!table)
        {
            AIS_LOG_TI_LIB_ERR("Invalid i2c func table param");
            return -1;
        }
        pCtxt->sensor_platform_fcn_tbl = *table;
        pCtxt->sensor_i2c_tbl_initialized = 1;
        AIS_LOG_TI_LIB_DBG("i2c func table set");
    }

    return 0;
}

struct gain_table_t
{
    float real_gain;
    char analog_gain;
    char lcg_hcg;
};

static struct gain_table_t gain_table[] =
{
    { 1.0f,  0x7, 0 },
    { 1.25f, 0x8, 0 },
    { 1.5f,  0x9, 0 },
    { 2.0f,  0xA, 0 },
    { 2.3333f, 0xB, 0 },
    { 3.0f,  0x7, 1 },
    { 3.75f, 0x8, 1 },
    { 4.5f,  0x9, 1 },
    { 6.0f, 0xA, 1 },
    { 6.9999f,0xB, 1 },
    { 10.5f, 0xC, 1 },
    { 12.0f, 0xD, 1 },
};

static int ov10635_get_gain_table_idx(float real_gain)
{
    int gain_table_size = STD_ARRAY_SIZE(gain_table);
    int last_idx = gain_table_size - 1;
    int idx = 0;

    if (real_gain >= gain_table[last_idx].real_gain)
    {
        idx = last_idx;
    }
    else
    {
        for (idx = 0; idx < last_idx; idx++)
        {
            if (real_gain < gain_table[idx+1].real_gain)
            {
                break;
            }
        }
    }

    return idx;
}

static int ti936_calculate_exposure(void* ctxt, unsigned int src_id, sensor_exposure_info_t* exposure_info)
{
    ti936_context_t* pCtxt = (ti936_context_t*)ctxt;
    int rc = 0;
    /* Exposure register value is n
       General Integration time = n*hts*1000/sclk (ms) */
    /* For FCA-43165A it is (n*hts*1000/(sclk))/8 ms */
    /* hts= value in TIMING_HTS registers 0x380c and 0x380d for FCA-43165A */
    /* This is defined in _CAMTIMING_HTS in the sensor header */
    /* sclk = 96MHz in FCA-43165A. */

    if (src_id < pCtxt->num_supported_sensors)
    {
//      if (pCtxt->ti936_sensors[src_id])
        {
            exposure_info->exp_pclk_count = exposure_info->exposure_time*_SCLK/1000;
            exposure_info->line_count = STD_MIN((unsigned int)(exposure_info->exposure_time/_CAMTIMING_HTS), (_CAMTIMING_TOTAL_LINES-1));
            AIS_LOG_TI_LIB_DBG("OV10635 [%u] : exp_time=%f => line_cnt=0x%x", src_id, exposure_info->exposure_time, exposure_info->line_count);
            exposure_info->reg_gain = ov10635_get_gain_table_idx(exposure_info->real_gain);
            exposure_info->sensor_analog_gain = gain_table[exposure_info->reg_gain].real_gain;
            exposure_info->sensor_digital_gain = exposure_info->real_gain / exposure_info->sensor_analog_gain;
            AIS_LOG_TI_LIB_DBG("OV10635 :idx = %d, gain=%0.2f, a_gain=%0.2f + d_gain=%0.2f",
                    exposure_info->reg_gain, exposure_info->real_gain,
                    exposure_info->sensor_analog_gain, exposure_info->sensor_digital_gain);
        }
    }
    else
    {
        AIS_LOG_TI_LIB_ERR("invalid src_id %d", src_id);
        rc = -1;
    }
    return 0;
}

static int write_manual_exposure_config(void* ctxt, unsigned int src_id, char exp_time_l, char exp_time_h, char gain_l, char gain_h)
{
    int rc = 0;
    struct camera_i2c_reg_setting ov_manual_reg_array;
    ti936_context_t* pCtxt = (ti936_context_t*)ctxt;
    /* Write exposure time and gain for FCA-43165A sensor */
    /* Enable the manual exposure */
    ov_manual_reg_array.reg_array = ov_manual_exp_reg_array;
    ov_manual_reg_array.size = ARRAY_SIZE(ov_manual_exp_reg_array);
    ov_manual_reg_array.addr_type = CAMERA_I2C_WORD_ADDR;
    ov_manual_reg_array.data_type = SENSOR_I2C_DATA_TYPE;
    ov_manual_reg_array.delay = _reg_delay_;
    ov_manual_reg_array.reg_array[0].reg_data = exp_time_h;
    ov_manual_reg_array.reg_array[1].reg_data = exp_time_l;
    ov_manual_reg_array.reg_array[2].reg_data = exp_time_h;
    ov_manual_reg_array.reg_array[3].reg_data = exp_time_l;
    ov_manual_reg_array.reg_array[4].reg_data = gain_h;
    ov_manual_reg_array.reg_array[5].reg_data = gain_l;
    ov_manual_reg_array.reg_array[6].reg_data = gain_h;
    ov_manual_reg_array.reg_array[7].reg_data = gain_l;
    if (ov_manual_reg_array.size)
    {
        CameraLockMutex(pCtxt->mutex);
        rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
               pCtxt->ctrl,
               pCtxt->ti936_sensors[src_id].sensor_alias,
               &ov_manual_reg_array);
        CameraUnlockMutex(pCtxt->mutex);
        if (rc)
        {
           AIS_LOG_TI_LIB_ERR("sensor 0x%x failed to write",
                              pCtxt->ti936_sensors[src_id].sensor_alias);
           return rc;
        }
    }

    return rc;
}

static int write_auto_exposure_config(void* ctxt, unsigned int src_id)
{
    struct camera_i2c_reg_setting ov_auto_reg_array;
    int rc = 0;
    ti936_context_t* pCtxt = (ti936_context_t*)ctxt;
    AIS_LOG_TI_LIB_DBG("src_id = %f", src_id);

    /* Enable the auto exposure */
    ov_auto_reg_array.reg_array = ov_auto_exp_reg_array;
    ov_auto_reg_array.size = ARRAY_SIZE(ov_auto_exp_reg_array);
    ov_auto_reg_array.addr_type = CAMERA_I2C_WORD_ADDR;
    ov_auto_reg_array.data_type = SENSOR_I2C_DATA_TYPE;
    ov_auto_reg_array.delay = _reg_delay_;
    if (ov_auto_reg_array.size)
    {
        CameraLockMutex(pCtxt->mutex);
        rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
               pCtxt->ctrl,
               pCtxt->ti936_sensors[src_id].sensor_alias,
               &ov_auto_reg_array);
        CameraUnlockMutex(pCtxt->mutex);
        if (rc)
        {
           AIS_LOG_TI_LIB_ERR("sensor 0x%x failed to write",
                              pCtxt->ti936_sensors[src_id].sensor_alias);
           return -1;
        }
    }
    return 0;
}

inline size_t ti936_check_data_size(size_t data_size)
{
    switch (data_size) {
    case CAMERA_I2C_BYTE_DATA_SIZE:
    case CAMERA_I2C_WORD_DATA_SIZE:
    case CAMERA_I2C_DWORD_DATA_SIZE:
    case CAMERA_I2C_8_BYTE_DATA_SIZE:
    case CAMERA_I2C_16_BYTE_DATA_SIZE:
        break;
    default:
        CAM_MSG(ERROR, "invalid data_type");
        return 0;
    }
    return data_size;
}

inline int user_defined_data_size_supported(unsigned short addr)
{
    return (addr == LVDS_DIAGNOSTIC_REQUEST_ID || addr == LVDS_DIAGNOSTIC_RESPONSE_ID);
}

static int ti936_sensor_read_i2c_slave(void* ctxt, unsigned int src_id, unsigned short addr, unsigned int data_size, void* data)
{
    ti936_context_t* pCtxt = (ti936_context_t*)ctxt;
    struct camera_i2c_reg_array_ext dummy_reg[1];
    int rc = 0;
    size_t checked_data_size;

    CameraLockMutex(pCtxt->mutex);
  
    checked_data_size = user_defined_data_size_supported(addr) ?
        data_size : ti936_check_data_size(data_size);

    if (pCtxt->ti936_sensors[src_id].lock_status && pCtxt->state >= TI936_STATE_INITIALIZED)
    {
        pCtxt->sensor_reg_setting_ext.delay = 0;
        pCtxt->sensor_reg_setting_ext.reg_setting = dummy_reg;
        pCtxt->sensor_reg_setting_ext.size = ARRAY_SIZE(dummy_reg);
        pCtxt->sensor_reg_setting_ext.addr_type = CAMERA_I2C_BYTE_ADDR;
        pCtxt->sensor_reg_setting_ext.data_size = checked_data_size;
        pCtxt->sensor_reg_setting_ext.reg_setting[0].reg_addr = addr;
        rc = pCtxt->sensor_platform_fcn_tbl.sensor_i2c_slave_read_burst(
                 pCtxt->ctrl,
                 pCtxt->ti936_sensors[src_id].sensor_alias,
                 &pCtxt->sensor_reg_setting_ext);
    }
    else
    {
        rc = -1;
    }

    if (rc == 0)
    {
        memset(data, 0, checked_data_size);
        memcpy(data, pCtxt->sensor_reg_setting_ext.reg_setting[0].data_array, checked_data_size);
        CAM_MSG(LOW, "sensor_i2c_slave_read OK");
    }
    else if (pCtxt->ti936_sensors[src_id].lock_status)
    {
        CAM_MSG(ERROR, "sensor_i2c_slave_read failed, %d", rc);
    }
    else
    {
        CAM_MSG(LOW, "NOT LOCKED:sensor_i2c_slave_read failed, %d", rc);
    }

    CameraUnlockMutex(pCtxt->mutex);

    return rc;
}

static int ti936_sensor_write_i2c_slave(void* ctxt, unsigned int src_id, unsigned short addr, unsigned int data_size, void* data)
{
    ti936_context_t* pCtxt = (ti936_context_t*)ctxt;
    struct camera_i2c_reg_array_ext dummy_reg[1];
    int rc = 0;
    size_t checked_data_size;

    CameraLockMutex(pCtxt->mutex);
    checked_data_size = user_defined_data_size_supported(addr) ?
                            data_size : ti936_check_data_size(data_size);

    if (pCtxt->ti936_sensors[src_id].lock_status && pCtxt->state >= TI936_STATE_INITIALIZED)
    {
        pCtxt->sensor_reg_setting_ext.delay = 0;
        pCtxt->sensor_reg_setting_ext.reg_setting = dummy_reg;
        pCtxt->sensor_reg_setting_ext.size = ARRAY_SIZE(dummy_reg);
        pCtxt->sensor_reg_setting_ext.addr_type = CAMERA_I2C_BYTE_ADDR;
        pCtxt->sensor_reg_setting_ext.data_size = checked_data_size;
        pCtxt->sensor_reg_setting_ext.delay = 0;

        memcpy(((struct camera_i2c_reg_array_ext *)(pCtxt->sensor_reg_setting_ext.reg_setting))[0].data_array,
               data, checked_data_size);
        pCtxt->sensor_reg_setting_ext.reg_setting[0].delay = 0;
        pCtxt->sensor_reg_setting_ext.reg_setting[0].reg_addr = addr;

        rc = pCtxt->sensor_platform_fcn_tbl.sensor_i2c_slave_write_burst(
                 pCtxt->ctrl,
                 pCtxt->ti936_sensors[src_id].sensor_alias,
                 (struct camera_i2c_reg_setting_burst *)&pCtxt->sensor_reg_setting_ext);
    }
    else
    {
        rc = -1;
    }

    if (rc == 0)
    {
        CAM_MSG(LOW, "sensor_i2c_slave_write_burst OK");
    }
    else if (pCtxt->ti936_sensors[src_id].lock_status)
    {
        CAM_MSG(ERROR, "sensor_i2c_slave_write_array failed, %d", rc);
    }
    else
    {
        CAM_MSG(LOW, "NOT LOCKED:sensor_i2c_slave_write_array failed, %d", rc);
    }

    CameraUnlockMutex(pCtxt->mutex);

    return rc;
}

static int ti936_get_actual_input_status(void* ctxt, uint16 *input_status)
{
    unsigned int i;
    ti936_context_t* pCtxt = (ti936_context_t*)ctxt;

    if (pCtxt->num_supported_sensors > MAX_DIGITAL_INPUT)
    {
      *input_status = 0;
      return 0;
    }
    for (i = 0; i < pCtxt->num_supported_sensors; i++)
    {
        read_lock_pass_status(pCtxt, pCtxt->ti936_sensors[i].rxport, i);
        *input_status |= pCtxt->ti936_sensors[i].lock_pass_status << i;
    }

    return 0;
}

static int ti936_get_interface_type(void)
{
    return DIGITAL_INTERFACE_TYPE;
}
/**
 * FUNCTION: CameraSensorDevice_Open_ti936
 *
 * DESCRIPTION: Entry function for device driver framework
 **/
CAM_API CameraResult CameraSensorDevice_Open_ti936(CameraDeviceHandleType** ppNewHandle,
        CameraDeviceIDType deviceId)
{
    sensor_lib_interface_t sensor_lib_interface = {
            .sensor_open_lib = ti936_sensor_open_lib,
    };

    return CameraSensorDevice_Open(ppNewHandle, deviceId, &sensor_lib_interface);
}

static void ti936_reinitialization(void* ctxt)
{
    ti936_context_t* pCtxt = (ti936_context_t*)ctxt;
    struct camera_i2c_reg_array *reinit_seq = pCtxt->reinit_seq;
    struct camera_i2c_reg_array dummy_reg[1];

    unsigned short reinit_seq_size = 0;
    unsigned int i = 0;
    int ret = 0;

    ti936_gpo2_errata_process(pCtxt);

    /* detect far end serializer */
    pCtxt->ti936_reg_setting.delay = 0;
    pCtxt->ti936_reg_setting.reg_array = dummy_reg;
    pCtxt->ti936_reg_setting.size = ARRAY_SIZE(dummy_reg);

    pCtxt->ti936_reg_setting.reg_array[0].delay = 0;
    for (i = 0; i < pCtxt->num_supported_sensors; i++)
    {
        /* LOCK to protect RX_SELECT register and subsequent RX operations */
        CameraLockMutex(pCtxt->mutex);

        pCtxt->ti936_reg_setting.reg_array[0].reg_addr = 0x4c;
        pCtxt->ti936_reg_setting.reg_array[0].reg_data = TI936_PORT_SEL(pCtxt->ti936_sensors[i].rxport);
        ret = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
                pCtxt->ctrl,
                pCtxt->slave_addr,
                &pCtxt->ti936_reg_setting);
        if (ret)
        {
            AIS_LOG_TI_LIB_ERR("Failed to set rxport%d",
                               pCtxt->ti936_sensors[i].rxport);
            continue;
        }

        pCtxt->ti936_reg_setting.reg_array[0].reg_addr = 0x5b;
        ret |= pCtxt->sensor_platform_fcn_tbl.i2c_slave_read(
                pCtxt->ctrl,
                pCtxt->slave_addr,
                &pCtxt->ti936_reg_setting);

        CameraUnlockMutex(pCtxt->mutex);

        if (ret)
        {
            AIS_LOG_TI_LIB_ERR("Unable to read far end serializer for rxport%d",
                               pCtxt->ti936_sensors[i].rxport);
            continue;
        }
    }

    /*set init sequence*/
    CameraLockMutex(pCtxt->mutex);
    ADD_I2C_REG_ARRAY(reinit_seq, reinit_seq_size, 0x1f, CSI_400MBPS, _reg_delay_);
    ADD_I2C_REG_ARRAY(reinit_seq, reinit_seq_size, 0x32, 0x01, _reg_delay_);
    if (pCtxt->num_supported_sensors == 2)
        ADD_I2C_REG_ARRAY(reinit_seq, reinit_seq_size, 0x0C, 0xAB, _reg_delay_);
    else
        ADD_I2C_REG_ARRAY(reinit_seq, reinit_seq_size, 0x0C, (0xA8 | 1 << pCtxt->ti936_sensors[0].rxport), _reg_delay_);
    ADD_I2C_REG_ARRAY(reinit_seq, reinit_seq_size, 0x07, 0x7E, _reg_delay_);

    for ( i = 0; i < pCtxt->num_supported_sensors; i++)
    {
        ADD_I2C_REG_ARRAY(reinit_seq, reinit_seq_size, 0x4c, TI936_PORT_SEL(pCtxt->ti936_sensors[i].rxport), _reg_delay_);
        ADD_I2C_REG_ARRAY(reinit_seq, reinit_seq_size, 0x6e, 0x00, _start_delay_);

        ADD_I2C_REG_ARRAY(reinit_seq, reinit_seq_size, 0x70, (pCtxt->ti936_sensors[i].vc|pCtxt->ti936_sensors[i].dt), _reg_delay_);

        ADD_I2C_REG_ARRAY(reinit_seq, reinit_seq_size, 0x58, pCtxt->bcc_i2c_freq, _reg_delay_);
        ADD_I2C_REG_ARRAY(reinit_seq, reinit_seq_size, 0x5c, pCtxt->ti936_sensors[i].serializer_alias, _reg_delay_);
        ADD_I2C_REG_ARRAY(reinit_seq, reinit_seq_size, 0x5d, SENSOR_ID, _reg_delay_);
        ADD_I2C_REG_ARRAY(reinit_seq, reinit_seq_size, 0x65, pCtxt->ti936_sensors[i].sensor_alias, _reg_delay_);
        ADD_I2C_REG_ARRAY(reinit_seq, reinit_seq_size, 0x7c, (_MODE_8_10|_FV_POLARITY|pCtxt->data_order), _reg_delay_);
        ADD_I2C_REG_ARRAY(reinit_seq, reinit_seq_size, 0x6f, 0x08, _reg_delay_);
        ADD_I2C_REG_ARRAY(reinit_seq, reinit_seq_size, 0x6d, (0x7c|pCtxt->input_type), _reg_delay_);
    }

    pCtxt->reinit_reg_settings.reg_array = reinit_seq;
    pCtxt->reinit_reg_settings.size = reinit_seq_size;
    pCtxt->reinit_reg_settings.addr_type = CAMERA_I2C_BYTE_ADDR;
    pCtxt->reinit_reg_settings.data_type = CAMERA_I2C_BYTE_DATA;

    ret |= pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
            pCtxt->ctrl,
            pCtxt->slave_addr,
            &pCtxt->reinit_reg_settings);
    if (ret)
    {
        AIS_LOG_TI_LIB_ERR("ti936 0x%x failed to reinit sequence",
                           pCtxt->slave_addr);
    }

    pCtxt->ti936_reg_setting.reg_array = ti936_init_intr_reg_array;
    pCtxt->ti936_reg_setting.size = ARRAY_SIZE(ti936_init_intr_reg_array);
    ret |= pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
                pCtxt->ctrl,
                pCtxt->slave_addr,
                &pCtxt->ti936_reg_setting);
    if (ret)
    {
        AIS_LOG_TI_LIB_ERR("ti936 0x%x failed to reinit interrupt",
                           pCtxt->slave_addr);
    }

    pCtxt->ti936_reg_setting.reg_array = dummy_reg;
    pCtxt->ti936_reg_setting.size = ARRAY_SIZE(dummy_reg);
    pCtxt->ti936_reg_setting.reg_array[0].delay = 0;
    pCtxt->ti936_reg_setting.reg_array[0].reg_addr = 0x23;

    if (pCtxt->num_supported_sensors == 2)
        pCtxt->ti936_reg_setting.reg_array[0].reg_data = 0x83;
    else
        pCtxt->ti936_reg_setting.reg_array[0].reg_data = (0x80 | 1 << pCtxt->ti936_sensors[0].rxport);

    ret |= pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
                      pCtxt->ctrl,
                      pCtxt->slave_addr,
                      &pCtxt->ti936_reg_setting);
    if (ret)
    {
        AIS_LOG_TI_LIB_ERR("ti936 0x%x failed to re-INTERRUPT_CTL",
                           pCtxt->slave_addr);
    }
    else
    {
        pCtxt->under_reinit_process = FALSE;
        AIS_LOG_TI_LIB_ALWAYS("ti936 reinitialization is done");
    }

    CameraUnlockMutex(pCtxt->mutex);

    ti936_intr_handler(pCtxt);
}

static int ti936_monitor_des_rst_thread(void *arg)
{
    ti936_context_t* pCtxt = (ti936_context_t*)arg;

    AIS_LOG_TI_LIB_ERR("ti936_monitor_des_rst_thread start");
    while (!aborted)
    {
        if (pCtxt->state == TI936_STATE_STREAMING ||
            (pCtxt->under_reinit_process && pCtxt->state == TI936_STATE_INITIALIZED))
        {
            int ret = 0;
            struct camera_i2c_reg_array dummy_reg[1];
            struct camera_i2c_reg_setting ti936_reg_setting;

            ti936_reg_setting.delay = 0;
            ti936_reg_setting.addr_type = CAMERA_I2C_BYTE_ADDR;
            ti936_reg_setting.data_type = CAMERA_I2C_BYTE_DATA;
            ti936_reg_setting.reg_array = dummy_reg;
            ti936_reg_setting.size = ARRAY_SIZE(dummy_reg);
            ti936_reg_setting.reg_array[0].delay = 0;
            ti936_reg_setting.reg_array[0].reg_addr = 0x65; //SlaveAlias[0]
            ti936_reg_setting.reg_array[0].reg_data = 0x00;

            CameraLockMutex(pCtxt->mutex);
            ret = pCtxt->sensor_platform_fcn_tbl.i2c_slave_read(
               pCtxt->ctrl,
               pCtxt->slave_addr,
               &ti936_reg_setting);
            CameraUnlockMutex(pCtxt->mutex);

            if (ret)
            {
                AIS_LOG_TI_LIB_ERR("Unable to read SlaveAlias[0]");
                goto sleep;// i2c read does not work properly due to noise, so wait until it settles down.
            }

            if (!(ti936_reg_setting.reg_array[0].reg_data & 0xfe))
            {
               struct camera_input_status_t sensor_status;

               pCtxt->under_reinit_process = TRUE;

               for (int i = 0; i < pCtxt->num_supported_sensors; i++)
               {
                   pCtxt->ti936_sensors[i].lock_status = FALSE;
                   pCtxt->ti936_sensors[i].pass_status = FALSE;
                   pCtxt->ti936_sensors[i].lock_pass_status = SIGNAL_LOST;
                   pCtxt->errata_done = FALSE;
                   sensor_status.src = i;
                   sensor_status.event = INPUT_SIGNAL_LOST_EVENT;
                   old_lock_status = FALSE;
                   old_pass_status = FALSE;
                   old_lock_pass_status = SIGNAL_LOST;
                   AIS_LOG_TI_LIB_ALWAYS("Notify Video is UNLOCKED");
                   pCtxt->sensor_platform_fcn_tbl.input_status_cb(pCtxt->ctrl, &sensor_status);
               }
               AIS_LOG_TI_LIB_ALWAYS("Set ti936 reinitialization since ti936 might be reset");
               ti936_reinitialization(pCtxt);
            }
            else
            {
               pCtxt->under_reinit_process = FALSE;
            }
        }
sleep:
        CameraSleep(100); //wait 100ms
    }
    return 0;
}

static int ti936_dig_rst1_thread(void *arg)
{
    ti936_context_t* pCtxt = (ti936_context_t*)arg;

    AIS_LOG_TI_LIB_ERR("ti936_dig_rst1_thread start");
    while (!stop_rst1_thread)
    {
        if (digital_reset1_timer_counter > 0)
            digital_reset1_timer_counter--;

        CameraSleep(100); //wait 100ms

        // Do not check for first 2 seconds(130 <= digital_reset1_timer_counter < 150)
        if (digital_reset1_timer_counter > 0 && digital_reset1_timer_counter < 130)
        {
            int ret = 0;
            struct camera_i2c_reg_array dummy_reg[1];
            dig_rst1_timer_cancel = FALSE;

            for (unsigned int i = 0; i < pCtxt->num_supported_sensors; i++)
            {
                CameraLockMutex(pCtxt->mutex);
                if ((!pCtxt->ti936_sensors[i].pass_status) && (pCtxt->ti936_sensors[i].lock_status) && !dig_rst1_timer_cancel)
                {
                    pCtxt->ti936_reg_setting.delay = 0;
                    pCtxt->ti936_reg_setting.addr_type = CAMERA_I2C_BYTE_ADDR;
                    pCtxt->ti936_reg_setting.data_type = CAMERA_I2C_BYTE_DATA;
                    pCtxt->ti936_reg_setting.reg_array = dummy_reg;
                    pCtxt->ti936_reg_setting.size = ARRAY_SIZE(dummy_reg);
                    pCtxt->ti936_reg_setting.reg_array[0].delay = 0;
                    pCtxt->ti936_reg_setting.reg_array[0].reg_addr = 0x01;
                    if (pCtxt->input_type == _MODE_FPD3_INPUT_CSI)
                        pCtxt->ti936_reg_setting.reg_array[0].reg_data = 0x1;// digital reset1 for Ser(935)
                    else
                        pCtxt->ti936_reg_setting.reg_array[0].reg_data = 0x32;// digital reset1 for Ser(913a/933)

                    ret = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
                       pCtxt->ctrl,
                       pCtxt->ti936_sensors[i].serializer_alias,
                       &pCtxt->ti936_reg_setting);
                    if (ret) {
                          AIS_LOG_TI_LIB_ERR("Failed to write digital reset1 for Ser");
                    } else {
                          AIS_LOG_TI_LIB_ERR("write digital reset1 for Ser[%d] by PASS ERROR, timer %d", i, digital_reset1_timer_counter);
                          if (digital_reset1_timer_counter >= 2)
                              digital_reset1_timer_counter = digital_reset1_timer_counter - 2;
                          else if (digital_reset1_timer_counter == 1)
                              digital_reset1_timer_counter--;

                          CameraSleep(200);
                    }
                }
                CameraUnlockMutex(pCtxt->mutex);
            }
        }
    }
    return 0;
}
