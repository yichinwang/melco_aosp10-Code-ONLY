/**
 * @file adv728x_lib.c
 * @brief adapt sensor lib interfaces for adv728x
 * Copyright (c) 2021 Mitsubishi Electric Corp.
 */

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <fcntl.h>
#include <unistd.h>
#include "CameraSensorDeviceInterface.h"
#include "adv728x_lib.h"
#include "CameraEventLog.h"
#include "SensorDebug.h"
#include <time.h>
#include <stdbool.h>
#include <errno.h>

/**
 * Instruction to enable adv728x cvbs driver
 * 1, define SAMPLE_ADV728x in camera_config.c
 * 2, if using polling for interrupt, define ADV728x_INTR_USE_POLL in adv728x.h
 *    and change .intr_type = CAMERA_GPIO_INTR_PMIC, to CAMERA_GPIO_INTR_POLL
 * 3, add -lais_adv728xS to LDFLAGS in libais/common.mk
 * 4, compile camera and upload all program an libs to board
 * 5, change input_id to 10 for cvbs config files
 * 6, kill avin_server to avoid interferences
 */

/* Turn this on to disable interrupts on sleep to prevent
 * wake up of MSM
 */
#define DISABLE_INTR_ON_SLEEP 1
/* Turn this on to initialize remote serializer
 * - sets higher throughput through BCC
 */
#define INITIALIZE_SERIALIZER 0
#define ARRAY_SIZE(x) (sizeof(x) / sizeof((x)[0]))
#define ADV728X_SIGNAL_LOCK_NUM_TRIES 10 /* 10 tries with 20ms sleeps */
#define ADV728X_SIGNAL_LOCK_WAIT 20
#define ADV728X_SIGNAL_LOCK_PASS_WAIT 40
#define ADV728X_INTR_SETTLE_SLEEP 10     /* 10ms for now */
#define INTERRUPT_CLEAR_NUM_TRIES 3
#define I2C_RETRY_COUNT 5
#define SIGNAL_LOCKED TRUE
#define SIGNAL_LOST   FALSE
#define STATUS_SLEEP                6000
#define ADV728X_DEFAULT_ID 0
#define ANALOG_INTERFACE_TYPE 2
#define AIS_LOG_TI_LIB(level, fmt...) SERR(fmt)
#define AIS_LOG_TI_LIB_ERR(fmt...) SERR(fmt)
#define AIS_LOG_TI_LIB_WARN(fmt...) SERR(fmt)
#define AIS_LOG_TI_LIB_ALWAYS(fmt...) SERR(fmt)
#define AIS_LOG_TI_LIB_INFO(fmt...) SERR(fmt)
#define AIS_LOG_TI_LIB_VERB(fmt...) SERR(fmt)
#define AIS_LOG_TI_LIB_DBG(fmt...) SERR(fmt)
#define AIS_LOG_TI_LIB_FREQ(fmt...) SERR(fmt)

#define CLAMP(x, low, high) \
	(((x) > (high)) ? (high) : (((x) < (low)) ? (low) : (x)))

enum color_ctrl_param {
    BRIGHTNESS,
    CONTRAST,
    HUE,
    SATURATION,
    SATURATION_U,
    SATURATION_V,
}; 

typedef enum
{
    ADV728X_STATE_INVALID = 0,
    ADV728X_STATE_DETECTED,
    ADV728X_STATE_INITIALIZED,
    ADV728X_STATE_SUSPEND,
    ADV728X_STATE_STREAMING,
} adv728x_state_t;

/* Structure that holds information regarding slave devices */
typedef struct
{
    /* must be first element */
    sensor_lib_t sensor_lib;
    CameraMutex mutex;
    adv728x_state_t state;
    unsigned int streaming_src_mask;
    unsigned int revision;
    unsigned int slave_addr;
    unsigned int srcId;
    unsigned int num_supported_sensors;
    unsigned int num_connected_sensors;
    volatile unsigned int lock_status;
    unsigned int sensor_i2c_tbl_initialized;
    sensor_platform_func_table_t sensor_platform_fcn_tbl;
    struct camera_i2c_reg_setting init_reg_settings;
    struct camera_i2c_reg_setting adv728x_reg_setting;
    boolean enable_intr;
    boolean is_cvbs;
    boolean init_settings_done;
    volatile boolean intr_in_process;
    void* ctrl;
    int power_state;
} adv728x_context_t;

static int adv728x_sensor_close_lib(void* ctxt);
static int adv728x_sensor_power_on(void* ctxt);
static int adv728x_sensor_power_off(void* ctxt);
static int adv728x_sensor_power_suspend(void* ctxt, CameraPowerEventType powerEventId);
static int adv728x_sensor_power_resume(void* ctxt, CameraPowerEventType powerEventId);
static int adv728x_sensor_detect_device(void* ctxt);
static int adv728x_sensor_detect_device_channels(void* ctxt);
static int adv728x_sensor_init_setting(void* ctxt);
static int adv728x_sensor_set_channel_mode(void* ctxt, unsigned int src_id_mask, unsigned int mode);
static int adv728x_sensor_start_stream(void* ctxt, unsigned int src_id_mask);
static int adv728x_sensor_start_stream_for_id(void* ctxt, unsigned int src_id_mask, unsigned int src_id);
static int adv728x_sensor_stop_stream(void* ctxt, unsigned int src_id_mask);
static int adv728x_sensor_set_platform_func_table(void* ctxt, sensor_platform_func_table_t* table);
static int adv728x_sensor_config_resolution( void* ctxt, int32 width, int32 height );
static int adv728x_sensor_field_info_query (void* ctxt, boolean *even_field, uint64_t *field_ts);
static int adv728x_sensor_param_config(void* ctxt, qcarcam_param_t param, unsigned int src_id, void* p_param);
static int adv728x_get_actual_input_status(void* ctxt, uint16 *input_status);
static int adv728x_get_interface_type(void);
//static int adv728x_enable_intr_pin(adv728x_context_t* pCtxt);
//static int adv728x_disable_intr_pin(adv728x_context_t* pCtxt);
//static int adv728x_set_init_sequence(adv728x_context_t* pCtxt);
//static int read_lock_pass_status(adv728x_context_t* pCtxt, uint32 port);
//static void adv728x_intr_handler(void* data);
static unsigned int old_lock_status = SIGNAL_LOST;
static unsigned int old_pass_status = FALSE;
static boolean init_notify = TRUE;

static sensor_lib_t sensor_lib_ptr =
{
    .sensor_slave_info =
    {
        .sensor_name = SENSOR_MODEL,
        .slave_addr = ADV728X_0_SLAVEADDR,
        .addr_type = CAMERA_I2C_BYTE_ADDR,
        .data_type = CAMERA_I2C_BYTE_DATA,
        .i2c_freq_mode = SENSOR_I2C_MODE_CUSTOM,
        .is_init_params_valid = 1,
        .power_setting_array =
        {
            //check the programming document for details
            .power_up_setting_a =
            {
                {
                    .seq_type = CAMERA_POW_SEQ_GPIO,
                    .seq_val = CAMERA_GPIO_STANDBY,
                    .config_val = GPIO_OUT_HIGH,
                    .delay = 0,
                },
                {
                    .seq_type = CAMERA_POW_SEQ_GPIO,
                    .seq_val = CAMERA_GPIO_RESET,
                    .config_val = GPIO_OUT_LOW,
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
                    .delay = 5,
                },
                {
                    .seq_type = CAMERA_POW_SEQ_GPIO,
                    .seq_val = CAMERA_GPIO_RESET,
                    .config_val = GPIO_OUT_HIGH,
                    .delay = 5,
                },
            },
            .size_up = 6,
            .power_down_setting_a =
            {
                {
                    .seq_type = CAMERA_POW_SEQ_GPIO,
                    .seq_val = CAMERA_GPIO_RESET,
                    .config_val = GPIO_OUT_LOW,
                    .delay = 2,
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
    .num_channels = 1,
    .channels =
    {
        {
            .output_mode =
            {
                .fmt = QCARCAM_FMT_UYVY_8,
                .res = {.width = 720, .height = 507, .fps = 30.0f},
                .channel_info = {.vc = 0, .dt = DT_ADV728x, .cid = CID_VC0,},
                .interlaced = TRUE,
              },
            .num_subchannels = 1,
            .subchan_layout =
            {
                {
                    .src_id = 0,
                    .x_offset = 0,
                    .y_offset = 0,
                    .stride = 1440,
                },
            },
        },
    },
    .num_subchannels = 2,
    .subchannels =
    {
        {
            .src_id = 0,
            .modes =
            {
                {
                    .fmt = QCARCAM_FMT_UYVY_8,
                    .res = {.width = 720, .height = 507, .fps = 30.0f},
                    .channel_info = {.vc = 0, .dt = DT_ADV728x, .cid = CID_VC0,},
                    .crop_info = {.width = 720, .height = 507, .x_offset = 0, .y_offset = 0},
                    .interlaced = TRUE,
                },
            },
            .num_modes = 1,
        },
        {
            .src_id = 1,
            .modes =
            {
                {
                    .fmt = QCARCAM_FMT_UYVY_8,
                    .res = {.width = 720, .height = 507, .fps = 30.0f},
                    .channel_info = {.vc = 0, .dt = DT_ADV728x, .cid = CID_VC0,},
                    .crop_info = {.width = 720, .height = 507, .x_offset = 0, .y_offset = 0},
                    .interlaced = TRUE,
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
    .csi_params =
    {
        .lane_cnt = 1,
        .settle_cnt = ADV728X_SETTLE_COUNT,
        .lane_mask = 0x1F,
        .combo_mode = 0,
        .is_csi_3phase = 0,
    },
    .sensor_close_lib = &adv728x_sensor_close_lib,
    .sensor_capability = (1 << SENSOR_CAPABILITY_COLOR_CONFIG),
    .sensor_custom_func =
    {
        .sensor_power_on = &adv728x_sensor_power_on,
        .sensor_power_off = &adv728x_sensor_power_off,
        .sensor_power_suspend = &adv728x_sensor_power_suspend,
        .sensor_power_resume = &adv728x_sensor_power_resume,
        .sensor_detect_device = &adv728x_sensor_detect_device,
        .sensor_detect_device_channels = &adv728x_sensor_detect_device_channels,
        .sensor_init_setting = &adv728x_sensor_init_setting,
        .sensor_set_channel_mode = &adv728x_sensor_set_channel_mode,
        .sensor_start_stream = &adv728x_sensor_start_stream,
        .sensor_start_stream_for_id = &adv728x_sensor_start_stream_for_id,
        .sensor_stop_stream = &adv728x_sensor_stop_stream,
        .sensor_config_resolution = &adv728x_sensor_config_resolution,
        .sensor_query_field = &adv728x_sensor_field_info_query,
        .sensor_set_platform_func_table = &adv728x_sensor_set_platform_func_table,
        .sensor_s_param = &adv728x_sensor_param_config,
        .sensor_get_actual_input_status = &adv728x_get_actual_input_status,
        .sensor_get_camera_interface_type = &adv728x_get_interface_type,
    },
    .use_sensor_custom_func = TRUE,
};

static struct camera_i2c_reg_array adv728x_init_regs[] = INIT_ADV728X_ARRAY;
static struct camera_i2c_reg_array adv728x_set_irq_regs[] = SET_IRQ_ADV728X_ARRAY;
static struct camera_i2c_reg_array adv728x_reset_irq_regs[] = RESET_IRQ_ADV728X_ARRAY;
static struct camera_i2c_reg_array adv728x_fast_switch_regs[] = FASTSWITCH_ADV728X_ARRAY;
static struct camera_i2c_reg_array adv728x_csi_init_regs[] = INIT_CSI_ADV728X_ARRAY;
static struct camera_i2c_reg_array adv728x_csi_1_on_regs[] = ADV728X_CSI_1_ON_ARRAY;
static struct camera_i2c_reg_array adv728x_csi_2_on_regs[] = ADV728X_CSI_2_ON_ARRAY;

static int adv728x_get_actual_input_status(void* ctxt, uint16 *input_status)
{
    adv728x_context_t* pCtxt = (adv728x_context_t*)ctxt;

    CameraLockMutex(pCtxt->mutex);
    *input_status |= pCtxt->lock_status << (pCtxt->srcId ? AIS_INPUT_ID_3 : AIS_INPUT_ID_2);
    AIS_LOG_TI_LIB_INFO("E %s: input_status to %d, srcid is %d",
                            __func__, pCtxt->lock_status, pCtxt->srcId);
    CameraUnlockMutex(pCtxt->mutex);

    return 0;
}

static void adv728x_notify_input_status(void* ctxt, unsigned int lock_status)
{
    adv728x_context_t* pCtxt = (adv728x_context_t*)ctxt;
    struct camera_input_status_t sensor_status;

    sensor_status.src = pCtxt->srcId;
    if (pCtxt->lock_status != lock_status || init_notify) {
          pCtxt->lock_status = lock_status;
          if (pCtxt->lock_status)
                sensor_status.event = INPUT_SIGNAL_VALID_EVENT;
          else
                sensor_status.event = INPUT_SIGNAL_LOST_EVENT;

          pCtxt->sensor_platform_fcn_tbl.input_status_cb(pCtxt->ctrl, &sensor_status);

          AIS_LOG_TI_LIB_INFO("E %s: Notify input_status to %d, decoder is %s locked",
                                        __func__, pCtxt->lock_status, pCtxt->lock_status ? "" : "not");
    }
}

static void adv728x_intr_handler(void* ctxt)
{
    adv728x_context_t* pCtxt = (adv728x_context_t*)ctxt;
    if (ctxt != NULL)
    {
        uint8_t int_status1;
        uint8_t retry_counter = 0;
        int rc = 0;
        struct camera_i2c_reg_array dummy_reg[1];

        AIS_LOG_TI_LIB_ERR("E %s %p", __func__, ctxt);

        CameraLockMutex(pCtxt->mutex);
        if (!(pCtxt->state >= ADV728X_STATE_DETECTED && pCtxt->power_state))
          goto EXIT_FLAG;

        pCtxt->adv728x_reg_setting.delay = 0;
        pCtxt->adv728x_reg_setting.reg_array = dummy_reg;
        pCtxt->adv728x_reg_setting.size = ARRAY_SIZE(dummy_reg);
        pCtxt->adv728x_reg_setting.reg_array[0].delay = 0;

        do {
            /* Select Interrupt/VDP sub map */
            pCtxt->adv728x_reg_setting.reg_array[0].reg_addr =
		    				ADV728X_IO_REG_ADI_CTRL1_ADDR;
            pCtxt->adv728x_reg_setting.reg_array[0].reg_data =
		    	ADV728X_REG_SETFIELD(ADV728X_EN_INT_VDP_SUBMAP_VAL, ADV728X_IO_SUB_USR_EN);
            rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
						pCtxt->ctrl,
						pCtxt->slave_addr,
						&pCtxt->adv728x_reg_setting);

            pCtxt->adv728x_reg_setting.reg_array[0].reg_addr =
		    				ADV728X_INT_REG_STATUS1_ADDR;
            if ((rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_read(
					    pCtxt->ctrl,
					    pCtxt->slave_addr,
					    &pCtxt->adv728x_reg_setting)))
            {
                AIS_LOG_TI_LIB_ERR("Unable to read lock 1");
            }
            int_status1 = pCtxt->adv728x_reg_setting.reg_array[0].reg_data;

            pCtxt->adv728x_reg_setting.reg_array[0].reg_addr =
		    				ADV728X_INT_REG_CLEAR1_ADDR;
            pCtxt->adv728x_reg_setting.reg_array[0].reg_data = int_status1;
            rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
					    pCtxt->ctrl,
					    pCtxt->slave_addr,
					    &pCtxt->adv728x_reg_setting);

            if (ADV728X_REG_GETFIELD(int_status1, ADV728X_INT1_SD_LOCK_Q) ||
			    ADV728X_REG_GETFIELD(int_status1, ADV728X_INT1_SD_UNLOCK_Q)) {
                uint8_t status1;

                pCtxt->adv728x_reg_setting.reg_array[0].reg_addr =
						ADV728X_IO_REG_ADI_CTRL1_ADDR;
                pCtxt->adv728x_reg_setting.reg_array[0].reg_data =
			ADV728X_REG_SETFIELD(ADV728X_EN_USR_SUBMAP_VAL, ADV728X_IO_SUB_USR_EN);
                rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
						pCtxt->ctrl,
						pCtxt->slave_addr,
						&pCtxt->adv728x_reg_setting);

                usleep(STATUS_SLEEP);

                pCtxt->adv728x_reg_setting.reg_array[0].reg_addr =
						ADV728X_IO_REG_STATUS1_ADDR;
                if ((rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_read(
						pCtxt->ctrl,
						pCtxt->slave_addr,
						&pCtxt->adv728x_reg_setting)))
                {
                    AIS_LOG_TI_LIB_ERR("Unable to raw status 2");
                }
                status1 = pCtxt->adv728x_reg_setting.reg_array[0].reg_data;

                adv728x_notify_input_status(pCtxt, ADV728X_REG_GETFIELD(status1, ADV728X_IO_IN_LOCK) ? 1 : 0);
            }
            retry_counter++;
        } while (int_status1 && retry_counter < INTERRUPT_CLEAR_NUM_TRIES);
        /* Select user sub map */
        pCtxt->adv728x_reg_setting.reg_array[0].reg_addr = ADV728X_IO_REG_ADI_CTRL1_ADDR;
        pCtxt->adv728x_reg_setting.reg_array[0].reg_data =
                          ADV728X_REG_SETFIELD(ADV728X_EN_USR_SUBMAP_VAL, ADV728X_IO_SUB_USR_EN);
        rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
						pCtxt->ctrl,
						pCtxt->slave_addr,
						&pCtxt->adv728x_reg_setting);

EXIT_FLAG:

        CameraUnlockMutex(pCtxt->mutex);
        if (retry_counter >= INTERRUPT_CLEAR_NUM_TRIES)
            adv728x_sensor_power_on(pCtxt);
    }
}


static int adv728x_sensor_power_on(void* ctxt) {
    int rc = 0;
    adv728x_context_t* pCtxt = (adv728x_context_t*)ctxt;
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
        rc = pCtxt->sensor_platform_fcn_tbl.setup_gpio_interrupt(pCtxt->ctrl,
                 CAMERA_GPIO_INTR, adv728x_intr_handler, pCtxt);
        rc = (rc == CAMERA_SUCCESS) ? 0 : -1;
        pCtxt->power_state = !rc;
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

static int adv728x_sensor_power_off(void* ctxt) {
    int rc = 0;
    adv728x_context_t* pCtxt = (adv728x_context_t*)ctxt;
    AIS_LOG_TI_LIB_ERR("E %s %p", __func__, ctxt);

    if (ctxt == NULL)
    {
        rc = -1;
        goto EXIT_FLAG;
    }
    if (pCtxt->state == ADV728X_STATE_STREAMING)
    {
        adv728x_sensor_stop_stream(ctxt, 0xff);
    }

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

static int adv728x_sensor_power_resume(void* ctxt, CameraPowerEventType powerEventId)
{
    int rc = 0;
    adv728x_context_t* pCtxt = (adv728x_context_t*)ctxt;

    AIS_LOG_TI_LIB_ERR("E %s %p", __func__, ctxt);

    if (ctxt == NULL)
    {
        rc = -1;
        goto EXIT_FLAG;
    }
    if (powerEventId == CAMERA_POWER_RESUME || powerEventId == CAMERA_POWER_UP) {
        CameraLockMutex(pCtxt->mutex);
        pCtxt->power_state = 1;
        CameraUnlockMutex(pCtxt->mutex);
        adv728x_sensor_init_setting(ctxt);
    }
EXIT_FLAG:

    AIS_LOG_TI_LIB_ERR("X %s %p", __func__, ctxt, rc);

    return rc;
}

static int adv728x_sensor_power_suspend(void* ctxt, CameraPowerEventType powerEventId)
{
    int rc = 0;
    adv728x_context_t* pCtxt = (adv728x_context_t*)ctxt;
    struct camera_i2c_reg_array dummy_reg[1];

    AIS_LOG_TI_LIB_ERR("E %s %p", __func__, ctxt);

    if (ctxt == NULL)
    {
        rc = -1;
        goto EXIT_FLAG;
    }
    if (powerEventId == CAMERA_POWER_SUSPEND || powerEventId == CAMERA_POWER_DOWN)
    {
        CameraLockMutex(pCtxt->mutex);

        pCtxt->power_state = 0;
        pCtxt->adv728x_reg_setting.delay = 0;
        pCtxt->adv728x_reg_setting.reg_array = adv728x_reset_irq_regs;
        pCtxt->adv728x_reg_setting.size = ARRAY_SIZE(adv728x_reset_irq_regs);
        rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
                    pCtxt->ctrl,
                    pCtxt->slave_addr,
                    &pCtxt->adv728x_reg_setting);

        pCtxt->adv728x_reg_setting.delay = 0;
        pCtxt->adv728x_reg_setting.reg_array = dummy_reg;
        pCtxt->adv728x_reg_setting.size = ARRAY_SIZE(dummy_reg);
        pCtxt->adv728x_reg_setting.reg_array[0].delay = 0;
        pCtxt->adv728x_reg_setting.reg_array[0].reg_addr = ADV728X_IO_REG_PWR_MGMT_ADDR;
        pCtxt->adv728x_reg_setting.reg_array[0].reg_data = 0x01;
        rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
                    pCtxt->ctrl,
                    pCtxt->slave_addr,
                    &pCtxt->adv728x_reg_setting);
        CameraUnlockMutex(pCtxt->mutex);
    }
EXIT_FLAG:

    AIS_LOG_TI_LIB_ERR("X %s %p %d", __func__, ctxt, rc);

    return rc;
}

/**
 * FUNCTION: adv728x_sensor_open_lib
 *
 * DESCRIPTION: Open sensor library and returns data pointer
 **/

static void* adv728x_sensor_open_lib(void* ctrl, void* arg)
{
    unsigned int i=0;

    adv728x_context_t* pCtxt = calloc(1, sizeof(adv728x_context_t));
    if (pCtxt)
    {
        sensor_open_lib_t* device_info = (sensor_open_lib_t*)arg;

        pCtxt->slave_addr = ADV728X_0_SLAVEADDR;
        memcpy(&pCtxt->sensor_lib, &sensor_lib_ptr, sizeof(pCtxt->sensor_lib));
        pCtxt->ctrl = ctrl;
        pCtxt->state = ADV728X_STATE_INVALID;
        pCtxt->sensor_lib.sensor_slave_info.camera_id = device_info->cameraId;
        pCtxt->num_supported_sensors = NUM_SUPPORT_SENSORS;
        pCtxt->revision = ADV728X_ID;

        pCtxt->adv728x_reg_setting.addr_type = CAMERA_I2C_BYTE_ADDR;
        pCtxt->adv728x_reg_setting.data_type = CAMERA_I2C_BYTE_DATA;

        CameraCreateMutex(&pCtxt->mutex);
    }

    return pCtxt;
}
static int adv728x_sensor_close_lib(void* ctxt)
{
    SHIGH("close adv728x lib called");
    adv728x_context_t* pCtxt = (adv728x_context_t*)ctxt;
    CameraDestroyMutex(pCtxt->mutex);
    free(ctxt);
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

/**
 * FUNCTION: adv728x_sensor_init_setting
 *
 * DESCRIPTION: init setting of adv728x driver
 **/
static int adv728x_sensor_init_setting (void* ctxt)
{
    int rc = 0;
    adv728x_context_t* pCtxt =  (adv728x_context_t* )ctxt;
    AIS_LOG_TI_LIB_DBG("adv728x_sensor_init_setting called");
    struct camera_i2c_reg_array dummy_reg[1];

    CameraLockMutex(pCtxt->mutex);
    if (pCtxt->sensor_lib.serdes_init_status && !pCtxt->init_settings_done) {
        rc = pCtxt->sensor_platform_fcn_tbl.setup_gpio_interrupt(pCtxt->ctrl,
                 CAMERA_GPIO_INTR, adv728x_intr_handler, pCtxt);
        pCtxt->power_state = (rc == CAMERA_SUCCESS) ? 1 : 0;
        if (!pCtxt->power_state) {
            AIS_LOG_TI_LIB_ERR("Interrupt handler was not setted %d", rc);
        } else {
            adv728x_intr_handler(pCtxt); // notify latest status and clear interrupt status
        }

        goto set;
    }

    pCtxt->adv728x_reg_setting.delay = 0;
    pCtxt->adv728x_reg_setting.reg_array = dummy_reg;
    pCtxt->adv728x_reg_setting.size = ARRAY_SIZE(dummy_reg);
    pCtxt->adv728x_reg_setting.reg_array[0].delay = 0;
    pCtxt->adv728x_reg_setting.reg_array[0].reg_addr = ADV728X_IO_REG_PWR_MGMT_ADDR;
    pCtxt->adv728x_reg_setting.reg_array[0].reg_data = 0x00;
    rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
                pCtxt->ctrl,
                pCtxt->slave_addr,
                &pCtxt->adv728x_reg_setting);
    pCtxt->adv728x_reg_setting.reg_array[0].reg_addr = 0x52;
    pCtxt->adv728x_reg_setting.reg_array[0].reg_data = 0xC0;
    rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
                pCtxt->ctrl,
                pCtxt->slave_addr,
                &pCtxt->adv728x_reg_setting);

    pCtxt->adv728x_reg_setting.reg_array[0].reg_addr = ADV728X_IO_REG_VIDEO_SEL_2_ADDR;
    pCtxt->adv728x_reg_setting.reg_array[0].reg_data = 0x54;
    rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
                pCtxt->ctrl,
                pCtxt->slave_addr,
                &pCtxt->adv728x_reg_setting);

    pCtxt->adv728x_reg_setting.delay = 0;
    pCtxt->adv728x_reg_setting.reg_array = adv728x_init_regs;
    pCtxt->adv728x_reg_setting.size = ARRAY_SIZE(adv728x_init_regs);
    rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
                pCtxt->ctrl,
                pCtxt->slave_addr,
                &pCtxt->adv728x_reg_setting);

    pCtxt->adv728x_reg_setting.delay = 0;
    pCtxt->adv728x_reg_setting.reg_array = adv728x_set_irq_regs;
    pCtxt->adv728x_reg_setting.size = ARRAY_SIZE(adv728x_set_irq_regs);
    rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
                pCtxt->ctrl,
                pCtxt->slave_addr,
                &pCtxt->adv728x_reg_setting);
set:
    if (rc) {
        SERR("Error in adv728x init. rc %d", rc);
    } else {
        pCtxt->state = ADV728X_STATE_INITIALIZED;
    };

    if (!pCtxt->init_settings_done)
        pCtxt->init_settings_done = TRUE;

    AIS_LOG_TI_LIB_ERR("init rez:%d",rc);
    CameraUnlockMutex(pCtxt->mutex);
    return 0;
}


/**
 * FUNCTION: adv728x_sensor_detect_device
 *
 * DESCRIPTION: detect and initialize ADV728X driver
 **/
static int adv728x_sensor_detect_device (void* ctxt)
{
    int rc = 0;
    adv728x_context_t* pCtxt = (adv728x_context_t*)ctxt;
    struct camera_i2c_reg_array dummy_reg[1];
    AIS_LOG_TI_LIB_DBG("detect adv728x 0x%x", pCtxt->slave_addr);
    CameraLockMutex(pCtxt->mutex);
    if (pCtxt->state >= ADV728X_STATE_DETECTED)
    {
        AIS_LOG_TI_LIB_DBG("already detected");
        CameraUnlockMutex(pCtxt->mutex);
        return 0;
    }
    if (pCtxt->sensor_lib.serdes_init_status && !pCtxt->init_settings_done)
            goto detected;

    if (!pCtxt->sensor_i2c_tbl_initialized ||
        !pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array ||
        !pCtxt->sensor_platform_fcn_tbl.i2c_slave_read)
    {
      AIS_LOG_TI_LIB_ERR("I2C function table not initialized");
      CameraUnlockMutex(pCtxt->mutex);
      return -1;
    }
    pCtxt->adv728x_reg_setting.delay = 0;
    pCtxt->adv728x_reg_setting.reg_array = dummy_reg;
    pCtxt->adv728x_reg_setting.size = ARRAY_SIZE(dummy_reg);
    pCtxt->adv728x_reg_setting.reg_array[0].delay = 0;
    /* read bridge chip revision ID */
    pCtxt->adv728x_reg_setting.reg_array[0].reg_addr = ADV728X_REV_ADDR;
    if ((rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_read(
                pCtxt->ctrl,
                pCtxt->slave_addr,
                &pCtxt->adv728x_reg_setting)))
    {
            AIS_LOG_TI_LIB_ERR("Unable to read bridge chip revision ID");
            goto error;
    }
    pCtxt->revision = pCtxt->adv728x_reg_setting.reg_array[0].reg_data;
    switch(pCtxt->revision)
    {
        case ADV728X_ID:
            AIS_LOG_TI_LIB_DBG("adv728x found");
            break;
        default: {
            rc = -1;
            AIS_LOG_TI_LIB_ERR("adv728x unknown rev found 0x%x", pCtxt->adv728x_reg_setting.reg_array[0].reg_data);
            goto error;
        }
    }
detected:
    pCtxt->state = ADV728X_STATE_DETECTED;
error:
    CameraUnlockMutex(pCtxt->mutex);
    return rc;
}

/**
 * FUNCTION: adv728x_sensor_detect_device_channels
 *
 * DESCRIPTION: open ADV728X instance
 **/
static int adv728x_sensor_get_lock_status (void* ctxt)
{
    adv728x_context_t* pCtxt = (adv728x_context_t*)ctxt;
    int rc = 0;
    unsigned int status1 = 0;
    unsigned int status3 = 0;
    unsigned int err_count = 0;
    struct camera_i2c_reg_array dummy_reg[1];

    while (!((status1 & ADV728X_IO_IN_LOCK_BMSK) && (status1 & ADV728X_IO_FSC_LOCK_BMSK) &&
         (status3 & ADV728X_IO_INST_HLOCK_BMSK))) {
        pCtxt->adv728x_reg_setting.delay = 0;
        pCtxt->adv728x_reg_setting.reg_array = dummy_reg;
        pCtxt->adv728x_reg_setting.size = ARRAY_SIZE(dummy_reg);
        pCtxt->adv728x_reg_setting.reg_array[0].delay = 0;
        pCtxt->adv728x_reg_setting.reg_array[0].reg_addr = ADV728X_IO_REG_STATUS1_ADDR;
        if ((rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_read(
                    pCtxt->ctrl,
                    pCtxt->slave_addr,
                    &pCtxt->adv728x_reg_setting)))
        {
            AIS_LOG_TI_LIB_ERR("Unable to read lock 1");
        }
        status1 = pCtxt->adv728x_reg_setting.reg_array[0].reg_data;

        pCtxt->adv728x_reg_setting.reg_array[0].reg_addr = ADV728X_IO_REG_STATUS3_ADDR;
        if ((rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_read(
                    pCtxt->ctrl,
                    pCtxt->slave_addr,
                    &pCtxt->adv728x_reg_setting)))
        {
                AIS_LOG_TI_LIB_ERR("Unable to read lock 3");
        }
        status3 = pCtxt->adv728x_reg_setting.reg_array[0].reg_data;

        if (++err_count > ADV728X_SIGNAL_LOCK_NUM_TRIES) {
                AIS_LOG_TI_LIB_ERR("%s: unable to obtain lock, status1 = 0x%x, status3 = 0x%x",__func__, status1, status3);
                adv728x_notify_input_status(pCtxt, 0);
                return rc;
        }
        usleep(ADV728X_SIGNAL_LOCK_WAIT * 1000);//wait 20ms
    }

    AIS_LOG_TI_LIB_INFO("%s: current status1 = 0x%x, status3 = 0x%x",__func__, status1, status3);
    adv728x_notify_input_status(pCtxt, 1);

    return rc;
}

static int adv728x_sensor_detect_device_channels (void* ctxt)
{
    adv728x_context_t* pCtxt = (adv728x_context_t*)ctxt;
    int rc = 0;

    SHIGH(" adv728x_sensor_detect_device_channels called");

    pCtxt->sensor_lib.src_id_enable_mask = 3;
    return rc;
}

/**
 * FUNCTION: adv728x_sensor_set_channel_mode
 *
 * DESCRIPTION: connect adv728x input port
 **/
static int adv728x_sensor_set_channel_mode (void* ctxt, unsigned int src_id_mask, unsigned int mode)
{
    (void) mode;
    (void) src_id_mask;
    (void) *ctxt;

    return 0;
}

/**
 * FUNCTION: adv728x_sensor_set_color_params
 *
 * DESCRIPTION: Set brightness, hue, contrast and saturation
 **/
static int adv728x_sensor_set_color_params (void* ctxt, enum color_ctrl_param id, float control_value)
{
    int rc = 0;
    int reg_val;
    bool cmd_id_supported = false;
    struct camera_i2c_reg_array dummy_reg[1];
    adv728x_context_t* pCtxt =  (adv728x_context_t* )ctxt;

    if (control_value < -1 || control_value > 1) {
        SERR("value should be within [(-1,0) or (0,1)], Not supported");
        return -EINVAL;
    }
    reg_val = control_value * 128;

    CameraLockMutex(pCtxt->mutex);
  
    if (id == HUE)
        reg_val = CLAMP(reg_val, -127, 128);
    else
        reg_val = CLAMP(reg_val, -128, 127);

    pCtxt->adv728x_reg_setting.delay = 0;
    pCtxt->adv728x_reg_setting.reg_array = dummy_reg;
    pCtxt->adv728x_reg_setting.size = ARRAY_SIZE(dummy_reg);
    pCtxt->adv728x_reg_setting.reg_array[0].delay = 0;

    switch (id) {
        case BRIGHTNESS:
            cmd_id_supported = true;
            reg_val += 256;
            if (reg_val >= 256)
                reg_val -= 256;
            pCtxt->adv728x_reg_setting.reg_array[0].reg_addr = ADV728X_IO_REG_BRIGHTNESS_ADJ_ADDR;
            break;
        case CONTRAST:
            cmd_id_supported = true;
            reg_val += 128;
            pCtxt->adv728x_reg_setting.reg_array[0].reg_addr = ADV728X_IO_REG_CONTRAST_ADDR;
            break;
        case HUE:
            cmd_id_supported = true;
            reg_val = 256 - reg_val;
            if (reg_val >= 256)
                reg_val -= 256;
            pCtxt->adv728x_reg_setting.reg_array[0].reg_addr = ADV728X_IO_REG_HUE_ADJ_ADDR;
            break;
        case SATURATION_U:
            cmd_id_supported = true;
            reg_val += 128;
            pCtxt->adv728x_reg_setting.reg_array[0].reg_addr = ADV728X_IO_REG_SD_SAT_CB_CH_ADDR;
            break;
        case SATURATION_V:
            cmd_id_supported = true;
            reg_val += 128;
            pCtxt->adv728x_reg_setting.reg_array[0].reg_addr = ADV728X_IO_REG_SD_SAT_CR_CH_ADDR;
            break;
        case SATURATION:
        default:
            break;
    }

    if (cmd_id_supported) {
        pCtxt->adv728x_reg_setting.reg_array[0].reg_data = reg_val;
        rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
                pCtxt->ctrl,
                pCtxt->slave_addr,
                &pCtxt->adv728x_reg_setting);
    }

    CameraUnlockMutex(pCtxt->mutex);
    if (rc < 0) {
        SERR("Failed to set %d color paramer: rc %d(%s)", id, rc, strerror(errno));
        return -EINVAL;
    }
    return rc;
}

/**
 * FUNCTION: adv728x_sensor_start_stream
 *
 * DESCRIPTION: ADV728X start stream
 **/
static int adv728x_sensor_start_stream(void* ctxt, unsigned int src_id_mask)
{
    return adv728x_sensor_start_stream_for_id(ctxt, src_id_mask, ADV728X_DEFAULT_ID);
}

static int adv728x_sensor_start_stream_for_id(void* ctxt, unsigned int src_id_mask, unsigned int src_id)
{
    int rc = 0;
    uint8_t int_status1, int_status2, raw_status2;
    uint8_t retry_counter = 0;
    struct camera_i2c_reg_array dummy_reg[1];
    adv728x_context_t* pCtxt =  (adv728x_context_t* )ctxt;

    AIS_LOG_TI_LIB_DBG("adv728x_sensor_start_stream called id %u scd:%u", src_id_mask, src_id);
    CameraLockMutex(pCtxt->mutex);
    pCtxt->adv728x_reg_setting.delay = 0;
    pCtxt->adv728x_reg_setting.reg_array = dummy_reg;
    pCtxt->adv728x_reg_setting.size = ARRAY_SIZE(dummy_reg);
    pCtxt->adv728x_reg_setting.reg_array[0].delay = 0;

    if (pCtxt->srcId != src_id) {
        pCtxt->adv728x_reg_setting.reg_array[0].reg_addr = ADV728X_IO_REG_INPUT_CTRL_ADDR;
        pCtxt->adv728x_reg_setting.reg_array[0].reg_data = 0x10;

        rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
                    pCtxt->ctrl,
                    pCtxt->slave_addr,
                    &pCtxt->adv728x_reg_setting);
    }

    pCtxt->adv728x_reg_setting.reg_array[0].reg_addr = ADV728X_IO_REG_INPUT_CTRL_ADDR;
    pCtxt->adv728x_reg_setting.reg_array[0].reg_data = src_id == ADV728X_INPUT_1 ? ADV728X_MUX_INPUT_1 : ADV728X_MUX_INPUT_0;
    rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
                pCtxt->ctrl,
                pCtxt->slave_addr,
                &pCtxt->adv728x_reg_setting);

    pCtxt->srcId = src_id;

    pCtxt->adv728x_reg_setting.delay = 0;
    pCtxt->adv728x_reg_setting.reg_array = adv728x_fast_switch_regs;
    pCtxt->adv728x_reg_setting.size = ARRAY_SIZE(adv728x_fast_switch_regs);
    rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
                pCtxt->ctrl,
                pCtxt->slave_addr,
                &pCtxt->adv728x_reg_setting);

    rc = adv728x_sensor_get_lock_status(pCtxt);

    pCtxt->adv728x_reg_setting.delay = 0;
    pCtxt->adv728x_reg_setting.reg_array = adv728x_csi_init_regs;
    pCtxt->adv728x_reg_setting.size = ARRAY_SIZE(adv728x_csi_init_regs);

    rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
                pCtxt->ctrl,
                ADV728X_IO_REG_CSI_TX_SADDR,
                &pCtxt->adv728x_reg_setting);

    init_notify = FALSE;

    /* Power up MIPI CSI-2 Tx */
    pCtxt->adv728x_reg_setting.delay = 0;
    pCtxt->adv728x_reg_setting.reg_array = dummy_reg;
    pCtxt->adv728x_reg_setting.size = ARRAY_SIZE(dummy_reg);
    pCtxt->adv728x_reg_setting.reg_array[0].delay = 0;
    pCtxt->adv728x_reg_setting.reg_array[0].reg_addr = ADV728X_CSI_REG_CSITX_PWRDN;
    pCtxt->adv728x_reg_setting.reg_array[0].reg_data = 0x00;

    rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
                pCtxt->ctrl,
                ADV728X_IO_REG_CSI_TX_SADDR,
                &pCtxt->adv728x_reg_setting);
    if (rc) {
        SERR("Error in adv728x stream ON. rc %d", rc);
    } else {
        pCtxt->state = ADV728X_STATE_STREAMING;
    }
    CameraUnlockMutex(pCtxt->mutex);
    return rc;
}


/**
 * FUNCTION: adv728x_sensor_stop_stream
 *
 * DESCRIPTION: ADV728X stop stream
 **/
static int adv728x_sensor_stop_stream(void* ctxt, unsigned int src_id_mask)
{
    int rc = 0;
    (void)src_id_mask;
    struct camera_i2c_reg_array dummy_reg[1];
    adv728x_context_t* pCtxt =  (adv728x_context_t* )ctxt;

    AIS_LOG_TI_LIB_DBG("adv728x_sensor_stop_stream called");
    CameraLockMutex(pCtxt->mutex);
    pCtxt->adv728x_reg_setting.delay = 0;
    pCtxt->adv728x_reg_setting.reg_array = dummy_reg;
    pCtxt->adv728x_reg_setting.size = ARRAY_SIZE(dummy_reg);
    pCtxt->adv728x_reg_setting.reg_array[0].delay = 0;
    pCtxt->adv728x_reg_setting.reg_array[0].reg_addr = ADV728X_CSI_REG_CSITX_PWRDN;
    pCtxt->adv728x_reg_setting.reg_array[0].reg_data = 0x80;

    rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
                pCtxt->ctrl,
                ADV728X_IO_REG_CSI_TX_SADDR,
                &pCtxt->adv728x_reg_setting);

    if (rc) {
        SERR("Error in adv728x stream ON. rc %d", rc);
    } else {
        pCtxt->state = ADV728X_STATE_INITIALIZED;
    }
    CameraUnlockMutex(pCtxt->mutex);
    return rc;
}

/**
 * FUNCTION: adv728x_sensor_config_resolution
 *
 * DESCRIPTION: config dynamic resolution
 **/
static int adv728x_sensor_config_resolution (void* ctxt, int32 width, int32 height)
{
    int rc = 0;
    adv728x_context_t* pCtxt =  (adv728x_context_t* )ctxt;
    SHIGH("%s:resolution %dx%d settle_cnt %d lane_cnt %d", __func__, width, height,
                pCtxt->sensor_lib.csi_params.settle_cnt, pCtxt->sensor_lib.csi_params.lane_cnt);
    return rc;
}

/**
 * FUNCTION: adv728x_sensor_field_info_query
 *
 * DESCRIPTION: get the current field info
 **/
static int adv728x_sensor_field_info_query (void* ctxt, boolean *even_field, uint64_t *field_ts)
{
    int rc = 0;
    adv728x_context_t* pCtxt =  (adv728x_context_t* )ctxt;
    struct timespec ts;
    struct camera_i2c_reg_array dummy_reg[1];
//======================================================================================
    CameraLockMutex(pCtxt->mutex);
    if (1) {
        pCtxt->adv728x_reg_setting.delay = 0;
        pCtxt->adv728x_reg_setting.reg_array = dummy_reg;
        pCtxt->adv728x_reg_setting.size = ARRAY_SIZE(dummy_reg);
        pCtxt->adv728x_reg_setting.reg_array[0].delay = 0;
        pCtxt->adv728x_reg_setting.reg_array[0].reg_addr = ADV728X_IO_REG_ADI_CTRL1_ADDR;
        pCtxt->adv728x_reg_setting.reg_array[0].reg_data = ADV728X_REG_SETFIELD(ADV728X_EN_INT_VDP_SUBMAP_VAL,ADV728X_IO_SUB_USR_EN);

        if ((rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_write_array(
                    pCtxt->ctrl,
                    pCtxt->slave_addr,
                    &pCtxt->adv728x_reg_setting)))
        {
            AIS_LOG_TI_LIB_ERR("Unable to write ADI CTRL");
            goto err;
        }

        pCtxt->adv728x_reg_setting.reg_array[0].reg_addr = ADV728X_INT_REG_RAW_STATUS2_ADDR;
        if ((rc = pCtxt->sensor_platform_fcn_tbl.i2c_slave_read(
                    pCtxt->ctrl,
                    pCtxt->slave_addr,
                    &pCtxt->adv728x_reg_setting)))
        {
            AIS_LOG_TI_LIB_ERR("Unable to read status2");
            goto err;
        }

        *even_field = ADV728X_REG_GETFIELD(pCtxt->adv728x_reg_setting.reg_array[0].reg_data, ADV728X_EVEN_FIELD);
        clock_gettime(CLOCK_MONOTONIC, &ts);
        *field_ts = (uint64_t)(ts.tv_sec*1000000000 + ts.tv_nsec);
    }
err:
    CameraUnlockMutex(pCtxt->mutex);
//======================================================================================
    if (rc)
        SHIGH("X %s %p %p %p %d\n", __func__, ctxt, even_field, ts, rc);

    return rc;
}
/**
 * FUNCTION: adv728x_sensor_set_i2c_func_table
 *
 * DESCRIPTION: set i2c function table
 **/
static int adv728x_sensor_set_platform_func_table (void* ctxt, sensor_platform_func_table_t* table)
{
    adv728x_context_t* pCtxt = (adv728x_context_t*)ctxt;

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

 /** FUNCTION: adv728x_sensor_param_config
 *
 * DESCRIPTION: set color parameters
 **/
static int adv728x_sensor_param_config(void* ctxt, qcarcam_param_t param, unsigned int src_id, void* p_param)
{
    int rc = 0;
    adv728x_context_t* pCtxt =  (adv728x_context_t* )ctxt;

    if (ctxt == NULL)
    {
        SERR("adv728x_sensor_param_config Invalid ctxt");
        return -1;
    }

    if (p_param == NULL)
    {
        SERR("adv728x_sensor_param_config Invalid params");
        return -1;
    }

    switch(param)
    {
        case QCARCAM_PARAM_SATURATION:
             adv728x_sensor_set_color_params(pCtxt, SATURATION, *((float*) p_param));
             break;

        case QCARCAM_PARAM_HUE:
             adv728x_sensor_set_color_params(pCtxt, HUE, *((float*) p_param));
             break;

        default:
            SERR("adv728x_sensor_param_config. Param not supported = %d, src_id = %d", param, src_id);
            rc = -1;
            break;
    }
    return rc;
}

static int adv728x_get_interface_type(void)
{
    return ANALOG_INTERFACE_TYPE;
}

/**
 * FUNCTION: CameraSensorDevice_Open_adv728x
 *
 * DESCRIPTION: Entry function for device driver framework
 **/
CAM_API CameraResult CameraSensorDevice_Open_adv728x(CameraDeviceHandleType** ppNewHandle,
        CameraDeviceIDType deviceId)
{
    sensor_lib_interface_t sensor_lib_interface = {
            .sensor_open_lib = adv728x_sensor_open_lib,
    };
    return CameraSensorDevice_Open(ppNewHandle, deviceId, &sensor_lib_interface);
}

