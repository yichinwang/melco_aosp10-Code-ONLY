

/*==========================> INCLUDE FILES <==================================*/
#include <time.h>
#include <fcntl.h>
#include <errno.h>
#include <string.h>
#include "qnx_hal_options.h"

#ifdef SXM_HAL_GPIO_STANDARD
#include <stdio.h>
#include <dcmd_gpio.h>
#elif defined(SXM_HAL_GPIO_ON_UART)
#include "uart_gpio.h"
#elif defined(SXM_HAL_GPIO_ON_I2C)
#include <i2c.h>
#endif /* SXM_HAL_GPIO_STANDARD */

#ifdef SXM_HAL_GPIO_ON_I2C

/******************************/
/* GPIO  REGISTER ADDRESS     */
/******************************/
/* MAX7310 registers */
#define PORT_EXT_INPUT_REG_ADDR       0x00
#define PORT_EXT_OUTPUT_REG_ADDR      0x01
#define PORT_EXT_POLARITY_REG_ADDR    0x02
#define PORT_EXT_CONFIG_REG_ADDR      0x03
#define PORT_EXT_TIMEOUT_REG_ADDR     0x04
#define PORT_EXT_REG_NUM	      0x05




/******************************/
/* GPIO I2C MESSAGES          */
/******************************/
/* Message to write I2C Expander Port
Resource Manager */
typedef struct {
    i2c_send_t      hdr;
    unsigned char   bytes[8];
}WriteMsg;

typedef struct {
    i2c_recv_t      hdr;
    unsigned char   bytes[8];
}ReadMsg;

typedef struct {
    i2c_sendrecv_t  hdr;
    unsigned char   bytes[8];
}WriteReadMsg;


/******************************/
/* GPIO PORT EXP REGISTERS    */
/******************************/
typedef struct {
    unsigned char input_reg;
    unsigned char output_reg;
    unsigned char polarity_reg;
    unsigned char config_reg;
    unsigned char timeout_reg;
} ExtPortReg;

/*******************************************************************************
*
* Function    : gpio_port_exp_write
*
* Description : This function writes to register in the I2C GPIO expander port
*
* Parameters  :
*          1  : port_exp_device_addr
*          2  : port_exp_reg_addr
*          3  : port_exp_data
*
* Returns     : 0 => Ok, otherwise -1
*
*
*******************************************************************************/

static int gpio_port_exp_write(unsigned int port_exp_device_addr, unsigned char port_exp_reg_addr, unsigned char port_exp_data ) {

    WriteMsg Writemsg;
    int i2c_fd = -1;
    int err = 0;
    int result = SXM_HAL_EXIT_OK;

    /********************************************/
    /* STEP 1: BUILD I2C PORT EXPANDER MSG      */
    /********************************************/
    /* GPIO expander port register address */
     //msg.hdr.slave.addr = port_exp_device_addr;
    Writemsg.hdr.slave.addr = port_exp_device_addr;

     /* GPIO I2C expander I2C format parameters */
    Writemsg.hdr.slave.fmt = I2C_ADDRFMT_7BIT;
    Writemsg.hdr.len = 2;
    Writemsg.hdr.stop = 1;

    /* I2C payload, one byte to write and value to
    change GPIO logic level */
   // msg.bytes[0] = port_exp_reg_addr;
    Writemsg.bytes[0] = port_exp_reg_addr;
    Writemsg.bytes[1] = port_exp_data;

    /********************************************/
    /* STEP 2: OPEN CONNECTION TO I2C EXPANDER  */
    /* PORT GPIO RESOURCE MANAGER               */
    /********************************************/
    /* the connection should be opened for the I2C resource manager that
    controls the GPIO pins (I2C GPIO expander port)*/
    i2c_fd = open(I2C_PATHNAME, O_RDWR);
    err = errno;
    /* Was the connection opened successfully ? */
    if (i2c_fd < 0) {
        /* FAILURE -- FAILURE -- FAILURE */
        /* NO -- error in opening the connection I2C resource manager */
        SXM_HAL_ERROR("Error of opening " I2C_PATHNAME);
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }
    /*******************************************/
    /* STEP 3: SEND I2C PORT EXPANDER MSG      */
    /********************************************/
    if ((err = devctl(i2c_fd,  (int)DCMD_I2C_SEND, &Writemsg, sizeof(WriteMsg), NULL)) != EOK) {
        SXM_HAL_ERROR("GPIO Expander Port Write Failure:");
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }

    SXM_HAL_DEBUG("GPIO Expander Port was successfully written: [0x%X]", Writemsg.bytes[1]);

    /*******************************************/
    /* STEP 4: CLOSE CONNECTION TO I2C EXPANDER  */
    /* PORT GPIO RESOURCE MANAGER               */
    /********************************************/
    result = close(i2c_fd);
    err = errno;
    if (-1 == result) {
        SXM_HAL_ERROR("Error of closing " I2C_PATHNAME " on fd = [%d]", i2c_fd);
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }
    i2c_fd = -1;

    result = SXM_HAL_EXIT_OK;
    goto success;

error:
    if (i2c_fd >= 0) {
        (void)close(i2c_fd);
        i2c_fd = -1;
    }
    SXM_HAL_ERROR("(%d) %s", err, strerror(err));
    errno = err;

success:
    return result;
}

/*******************************************************************************
*
* Function    :  gpio_port_exp_read
*
* Description : This function read registers from the I2C GPIO expander port
*
* Parameters  :
*          1  : port_exp_device_addr
*          2  : p_in_port_exp_reg_addr_out_val
*
* Returns     : 0 => Ok, otherwise -1
*
*******************************************************************************/

static int gpio_port_exp_read(unsigned int port_exp_device_addr, unsigned char* p_in_port_exp_reg_addr_out_val) {

    WriteReadMsg Writereadmsg;
    int i2c_fd = -1;
    int err = 0;
    int result = SXM_HAL_EXIT_OK;

    /********************************************/
    /* STEP 1: BUILD I2C PORT EXPANDER MSG      */
    /********************************************/
    /* GPIO expander port register address */
     //msg.hdr.slave.addr = port_exp_device_addr;
    Writereadmsg.hdr.slave.addr = port_exp_device_addr;

     /* GPIO I2C expander I2C format parameters */
    Writereadmsg.hdr.slave.fmt = I2C_ADDRFMT_7BIT;
    Writereadmsg.hdr.send_len = 1;
    Writereadmsg.hdr.recv_len = 1;
    Writereadmsg.hdr.stop = 1;

    /* I2C payload, one byte to write and value to
    change GPIO logic level */
    Writereadmsg.bytes[0] = *p_in_port_exp_reg_addr_out_val;

    /********************************************/
    /* STEP 2: OPEN CONNECTION TO I2C EXPANDER  */
    /* PORT GPIO RESOURCE MANAGER               */
    /********************************************/
    /* the connection should be opened for the I2C resource manager that
    controls the GPIO pins (I2C GPIO expander port)*/
    i2c_fd = open(I2C_PATHNAME, O_RDWR);
    err = errno;
    /* Was the connection opened successfully ? */
    if (i2c_fd < 0) {
        /* FAILURE -- FAILURE -- FAILURE */
        /* NO -- error in opening the connection I2C resource manager */
        SXM_HAL_ERROR("Error of opening " I2C_PATHNAME);
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }

    /*******************************************/
    /* STEP 3: READ PORT EXPANDER REGISTERS    */
    /*******************************************/
    if ((err = devctl(i2c_fd, (int)DCMD_I2C_SENDRECV, &Writereadmsg, sizeof(WriteReadMsg), NULL)) != 0) {
        SXM_HAL_ERROR("GPIO Expander Port Read Failure:");
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }

    //return received msg:
    *p_in_port_exp_reg_addr_out_val = Writereadmsg.bytes[0];
    SXM_HAL_DEBUG("GPIO Expander Port was successfully read: [0x%X]", Writereadmsg.bytes[0]);

    /*******************************************/
    /* STEP 4: CLOSE CONNECTION TO I2C EXPANDER  */
    /* PORT GPIO RESOURCE MANAGER               */
    /********************************************/
    result = close(i2c_fd);
    err = errno;
    if (-1 == result) {
        SXM_HAL_ERROR("Error of closing " I2C_PATHNAME " on fd = [%d]", i2c_fd);
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }
    i2c_fd = -1;

    result = SXM_HAL_EXIT_OK;
    goto success;

error:
    if (i2c_fd >= 0) {
        (void)close(i2c_fd);
        i2c_fd = -1;
    }
    SXM_HAL_ERROR("(%d) %s", err, strerror(err));
    errno = err;

success:
    return result;
}
#endif /* SXM_HAL_GPIO_ON_I2C */
/*==========================> STATIC PARAMETERS <==============================*/

#ifdef SXM_HAL_GPIO_STANDARD

typedef enum {SHDN_PIN = 1, RESET_PIN, } pin_t;


/*******************************************************************************
*
* Function    : sxm_hal_gpio_cmd
*
* Description : Sends gpio expander command
*
* Parameters  :
*          1  : port = port number
*          2  : num  = bank index
*          3  : dcmd = A device-specific command for the process managing the open device.
*          4  : data = data to be sent to the driver.
*
* Returns     : 0 => Ok, otherwise -1
*
*******************************************************************************/
static int sxm_hal_gpio_cmd(int port, int num, int dcmd, int data) {
    char path[255];
    int result = SXM_HAL_EXIT_OK;
    int err = 0;
    int status = 0;
    int fd;

    snprintf(path, sizeof(path), GPIO_FILE_PATH_PATTERN,
             GPIO_MASTER_DEFAULT_PATH,
             "gpio-pca9555",
             port,
             num);

    if ((fd = open(path, O_WRONLY)) <0 ) {
        SXM_HAL_ERROR("GPIO Driver Open Failure");
        err = EBADF;
        goto error;
    }

    err = devctl(fd, dcmd, &data, sizeof(data), &status);
    close(fd);

    if (err != EOK) {
        SXM_HAL_DEBUG("GPIO Expander Command send thru devctl error: port[%d], num[%d], dcmd[0x%X], data[0x%X]",
                      port, num, dcmd, data);
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }

    SXM_HAL_DEBUG("GPIO Expander Command was successfully sent: port[%d], num[%d], dcmd[0x%X], data[0x%X]",
                  port, num, dcmd, data);

    result = SXM_HAL_EXIT_OK;
    goto success;

error:
    SXM_HAL_ERROR("(%d) %s", err, strerror(err));
    errno = err;

success:
    return result;
}

/*******************************************************************************
*
* Function    : sxm_hal_gpio_direction
*
* Description : Sends gpio direction
*
* Parameters  :
*          1  : port = port number;
*          2  : num  = bank index;
*          3  : direction = gpio direction.
*
* Returns     : 0 => Ok, otherwise -1
*
*******************************************************************************/
static int sxm_hal_gpio_direction(int port, int num, int direction) {
    return sxm_hal_gpio_cmd(port, num, (int)DCMD_GPIO_SET_DIRECTION, direction);
}

/*******************************************************************************
*
* Function    : sxm_hal_gpio_level
*
* Description : Sends gpio level
*
* Parameters  :
*          1  : port = port number;
*          2  : num  = bank index;
*          3  : gpio_value = gpio value.
*
* Returns     : 0 => Ok, otherwise -1
*
*******************************************************************************/
static int sxm_hal_gpio_level(int port, int num, int gpio_value) {
    return sxm_hal_gpio_cmd(port, num, (int)DCMD_GPIO_SET_VALUE, gpio_value);
}

/*******************************************************************************
*
* Function    : sxm_hal_gpio_toggle
*
* Description : gpio toggle
*
* Parameters  :
*          1  : pin = pin number;
*          2  : dir = true => enable reset; false = disable
*
* Returns     : 0 => Ok, otherwise -1
*
*******************************************************************************/
static int sxm_hal_gpio_toggle(pin_t pin, int dir) {
    int result = SXM_HAL_EXIT_OK;
    int err = 0;

    if (pin == SHDN_PIN) {
        if (dir) {
            result = sxm_hal_gpio_level(SHDN_PIN_PORT, SHDN_PIN_LINE, VAL_1);
        } else {
            result = sxm_hal_gpio_level(SHDN_PIN_PORT, SHDN_PIN_LINE, VAL_0);
        }
    } else if (pin == RESET_PIN) {
        if (dir) {
            /* Set MSTR_RESET low */
        	result = sxm_hal_gpio_level(RESET_PIN_PORT, RESET_PIN_LINE, VAL_0);
        } else {
            /* Set MSTR_RESET high */
        	result = sxm_hal_gpio_level(RESET_PIN_PORT, RESET_PIN_LINE, VAL_1);
        }
    }
    err = errno;
    if (result != SXM_HAL_EXIT_OK) {
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }

    result = SXM_HAL_EXIT_OK;
    goto success;

error:
    SXM_HAL_ERROR("(%d) %s", err, strerror(err));
    errno = err;

success:
    return result;
}
#endif /* SXM_HAL_GPIO_STANDARD */

/*******************************************************************************
*
* Function    :  sxm_hal_gpio_shdn_init

* Description :  This functions initializes the shutdown pin as an output and
*                initializes to LOW which puts the SDAR to shutdown or power down
*                condition.
*
* Parameters  :  None
*
*
* Returns     :  None
*
*
*******************************************************************************/

static int sxm_hal_gpio_shdn_init(void) {
    int err = 0;
    int result = SXM_HAL_EXIT_OK;

#ifdef SXM_HAL_GPIO_STANDARD
    result = sxm_hal_gpio_direction(SHDN_PIN_PORT, SHDN_PIN_LINE, DIRECTION_OUT);
    err = errno;
    if (SXM_HAL_EXIT_OK != result) {
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }

    result = sxm_hal_gpio_toggle(SHDN_PIN, VAL_0);
    err = errno;
    if (SXM_HAL_EXIT_OK != result) {
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }
    sleep(1);
#elif defined(SXM_HAL_GPIO_ON_I2C)
    unsigned char temp_reg;

    /* configure the shdn pin as an output,Clear the bit in
    * the configuration register to enable the corresponding
    *   port pin as an output. */
    temp_reg = PORT_EXT_CONFIG_REG_ADDR;
    result = gpio_port_exp_read(PORT_EXP_SHDN_PIN_DEVICE_ADDR, &temp_reg);
    err = errno;
    if (SXM_HAL_EXIT_OK != result) {
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }
    temp_reg = temp_reg & (unsigned char)~PORT_EXT_SHDN_PIN_MASK;
    result = gpio_port_exp_write(PORT_EXP_SHDN_PIN_DEVICE_ADDR,PORT_EXT_CONFIG_REG_ADDR,temp_reg);
    err = errno;
    if (SXM_HAL_EXIT_OK != result) {
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }

    /* default the shdn pin to low or shutdown/power down condition */
    temp_reg = PORT_EXT_OUTPUT_REG_ADDR;
    result = gpio_port_exp_read(PORT_EXP_SHDN_PIN_DEVICE_ADDR, &temp_reg);
    err = errno;
    if (SXM_HAL_EXIT_OK != result) {
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }

    temp_reg = temp_reg & (unsigned char)~PORT_EXT_SHDN_PIN_MASK;
    result = gpio_port_exp_write(PORT_EXP_SHDN_PIN_DEVICE_ADDR,PORT_EXT_OUTPUT_REG_ADDR,temp_reg);
    err = errno;
    if (SXM_HAL_EXIT_OK != result) {
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }
#elif defined(SXM_HAL_GPIO_ON_UART)
	result = sxm_hal_hw_set_uart_shdn_signal(GPIO_SHDN_PWRDWN);
	err = errno;
	if (SXM_HAL_EXIT_OK != result) {
		result = SXM_HAL_EXIT_FAIL;
		goto error;
	}
	sleep(1);
#endif /* SXM_HAL_GPIO_STANDARD */
    result = SXM_HAL_EXIT_OK;
    goto success;

error:
    SXM_HAL_ERROR("(%d) %s", err, strerror(err));
    errno = err;

success:
    return result;
}

/*******************************************************************************
*
* Function    :  sxm_hal_gpio_reset_init

* Description :  This functions initializes the reset pin as an output and
*                initializes to LOW which puts the SDAR micro to reset condition
*
* Parameters  :  None
*
*
* Returns     :  0 => Ok, otherwise -1
*
*
*******************************************************************************/

static int sxm_hal_gpio_reset_init(void) {
    int err = 0;
    int result = SXM_HAL_EXIT_OK;

#ifdef SXM_HAL_GPIO_STANDARD
    result = sxm_hal_gpio_direction(RESET_PIN_PORT, RESET_PIN_LINE, DIRECTION_OUT);
    err = errno;
    if (SXM_HAL_EXIT_OK != result) {
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }
    result = sxm_hal_gpio_toggle(RESET_PIN, VAL_1);
    err = errno;
    if (SXM_HAL_EXIT_OK != result) {
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }
    sleep(1);
#elif defined(SXM_HAL_GPIO_ON_I2C)
    unsigned char temp_reg;

    /* configure the shdn pin as an output,Clear the bit in
    * the configuration register to enable the corresponding
    *   port pin as an output. */
    temp_reg = PORT_EXT_CONFIG_REG_ADDR;
    result = gpio_port_exp_read(PORT_EXP_RESET_PIN_DEVICE_ADDR, &temp_reg);
    err = errno;
    if (SXM_HAL_EXIT_OK != result) {
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }
    temp_reg = temp_reg & (unsigned char)~PORT_EXT_RESET_PIN_MASK;
    result = gpio_port_exp_write(PORT_EXP_RESET_PIN_DEVICE_ADDR,PORT_EXT_CONFIG_REG_ADDR,temp_reg);
    err = errno;
    if (SXM_HAL_EXIT_OK != result) {
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }

    /* default the shdn pin to low or shutdown/power down condition */
    temp_reg = PORT_EXT_OUTPUT_REG_ADDR;
    result = gpio_port_exp_read(PORT_EXP_RESET_PIN_DEVICE_ADDR, &temp_reg);
    err = errno;
    if (SXM_HAL_EXIT_OK != result) {
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }
    temp_reg = temp_reg & (unsigned char)~PORT_EXT_RESET_PIN_MASK;
    result = gpio_port_exp_write(PORT_EXP_RESET_PIN_DEVICE_ADDR,PORT_EXT_OUTPUT_REG_ADDR,temp_reg);
    err = errno;
    if (SXM_HAL_EXIT_OK != result) {
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }
#elif defined(SXM_HAL_GPIO_ON_UART)
    result = sxm_hal_hw_set_uart_reset_signal(GPIO_RESET_LOW);
    err = errno;
    if (SXM_HAL_EXIT_OK != result) {
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }
#endif /* SXM_HAL_GPIO_STANDARD */

    result = SXM_HAL_EXIT_OK;
    goto success;

error:
    SXM_HAL_ERROR("(%d) %s", err, strerror(err));
    errno = err;

success:
    return result;
}

/*******************************************************************************
*
* Function    : sxm_hal_gpio_shdn_pin
*
* Description :
*
* Parameters  :
*          1  : shdn_state
*
*
* Returns     :  0 => Ok, otherwise -1
*
*
*******************************************************************************/

static int sxm_hal_gpio_shdn_pin(int shdn_state)
{
    int err = 0;
    int result = SXM_HAL_EXIT_OK;

#ifdef SXM_HAL_GPIO_STANDARD
    /* shutdown  ? */
    if(shdn_state == GPIO_SHDN_PWRUP)
        /* disable shutdown of the SDAR module */
        result = sxm_hal_gpio_toggle(SHDN_PIN, VAL_1);
    else
        /* shutdown the SDAR module */
        result = sxm_hal_gpio_toggle(SHDN_PIN, VAL_0);
    err = errno;
    if (SXM_HAL_EXIT_OK != result) {
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }
#elif defined(SXM_HAL_GPIO_ON_I2C)
    unsigned char temp_reg;

    /* get value of the expander port output register */
    temp_reg = PORT_EXT_OUTPUT_REG_ADDR;
    result = gpio_port_exp_read(PORT_EXP_SHDN_PIN_DEVICE_ADDR, &temp_reg);
    err = errno;
    if (SXM_HAL_EXIT_OK != result) {
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }

    /* shutdown  ? */
    if(shdn_state == GPIO_SHDN_PWRUP)
        /* disable shutdown of the SDAR module */
    temp_reg = temp_reg | PORT_EXT_SHDN_PIN_MASK;
    else
    /* shutdown the SDAR module */
    temp_reg = temp_reg & (unsigned char)~PORT_EXT_SHDN_PIN_MASK;

    /* set the new state of the shutdown pin */
    result = gpio_port_exp_write(PORT_EXP_SHDN_PIN_DEVICE_ADDR,PORT_EXT_OUTPUT_REG_ADDR,temp_reg);
    err = errno;
    if (SXM_HAL_EXIT_OK != result) {
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }
#elif defined(SXM_HAL_GPIO_ON_UART)
    result = sxm_hal_hw_set_uart_shdn_signal(shdn_state);
    err = errno;
    if (SXM_HAL_EXIT_OK != result) {
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }
#endif /* SXM_HAL_GPIO_STANDARD */

    result = SXM_HAL_EXIT_OK;
    goto success;

error:
    SXM_HAL_ERROR("(%d) %s", err, strerror(err));
    errno = err;

success:
    return result;
}

/*******************************************************************************
*
* Function    : sxm_hal_gpio_reset_pin
*
* Description :
*                
* Parameters  :
*          1  : reset_state
*
* Returns     : 0 => Ok, otherwise -1
*                
*
*******************************************************************************/

static int sxm_hal_gpio_reset_pin(int reset_state)
{
    int err = 0;
    int result = SXM_HAL_EXIT_OK;

#ifdef SXM_HAL_GPIO_STANDARD
    if(reset_state == GPIO_RESET_HIGH)
        /*  release the SDAR micro from reset condition */
        result = sxm_hal_gpio_toggle(RESET_PIN, VAL_0);
    else
        /* put the SDAR micro in reset condition */
        result = sxm_hal_gpio_toggle(RESET_PIN, VAL_1);
    err = errno;
    if (SXM_HAL_EXIT_OK != result) {
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }
#elif defined(SXM_HAL_GPIO_ON_I2C)
    unsigned char temp_reg;

    /* get value of the expander port output register */
    temp_reg =  PORT_EXT_OUTPUT_REG_ADDR;
    result = gpio_port_exp_read(PORT_EXP_RESET_PIN_DEVICE_ADDR, &temp_reg);
    err = errno;
    if (SXM_HAL_EXIT_OK != result) {
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }

     /* shutdown  ? */
    if(reset_state == GPIO_RESET_HIGH)
    /*  release the SDAR micro from reset condition */
        temp_reg = temp_reg | PORT_EXT_RESET_PIN_MASK;
    else
    /* put the SDAR micro in reset condition */
        temp_reg = temp_reg & (unsigned char)~PORT_EXT_RESET_PIN_MASK;
    /* set the new state of the reset pin */
    result = gpio_port_exp_write(PORT_EXP_RESET_PIN_DEVICE_ADDR,PORT_EXT_OUTPUT_REG_ADDR,temp_reg);
    err = errno;
    if (SXM_HAL_EXIT_OK != result) {
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }
#elif defined(SXM_HAL_GPIO_ON_UART)
	result = sxm_hal_hw_set_uart_reset_signal(reset_state);
	err = errno;
	if (SXM_HAL_EXIT_OK != result) {
		result = SXM_HAL_EXIT_FAIL;
		goto error;
	}
#endif /* SXM_HAL_GPIO_STANDARD */

    result = SXM_HAL_EXIT_OK;
    goto success;

error:
    SXM_HAL_ERROR("(%d) %s", err, strerror(err));
    errno = err;

success:
    return result;
}

/*******************************************************************************
*
* Function    :  sxm_hal_gpio_init

* Description :
*
* Parameters  :  None
*
* Returns     :  None
*
*
*******************************************************************************/
void sxm_hw_gpio_init(void) {
    /* configuration and initialization of the reset  pin */
    int err = 0;
    int result = SXM_HAL_EXIT_OK;
    struct timespec sleepSpec;

    result = sxm_hal_gpio_reset_init();
    err = errno;
    if (SXM_HAL_EXIT_OK != result) {
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }

    /* configuration and initialization of the shut down  pin */
    result = sxm_hal_gpio_shdn_init();
    err = errno;
    if (SXM_HAL_EXIT_OK != result) {
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }

    sleepSpec.tv_sec = UART_SHDN_RESET_TIME_SEC;
    sleepSpec.tv_nsec = UART_SHDN_RESET_TIME_NSEC;
    nanosleep(&sleepSpec, NULL);

    result = SXM_HAL_EXIT_OK;
    goto success;

error:
    SXM_HAL_ERROR("(%d) %s", err, strerror(err));
    errno = err;

success:
    return; //result;
}

/*******************************************************************************
*
* Function    :  sxm_hal_gpio_term

* Description :  
*
* Parameters  :  None
*
*
* Returns     :  None
*
*
*******************************************************************************/
void sxm_hw_gpio_term(void) {
    return;
}

/************************************************************************
 *                                                                      *
 *            External Interface                                        *
 *            ==================                                        *
 *                                                                      *
 ************************************************************************/
/*******************************************************************************
*
* Function    :  sxm_hal_hw_powerup

* Description :  This functions performs SAT receiver power up sequence with required timings
*
* Parameters  :  None
*
* Returns     :  None
*
*
*******************************************************************************/
void sxm_hal_hw_powerup(void) {
    int err = 0;
    int result = SXM_HAL_EXIT_OK;
    struct timespec sleepSpec;

    SXM_HAL_ENTER_API("");

    result = sxm_hal_gpio_shdn_pin(GPIO_SHDN_PWRUP);
    err = errno;
    if (SXM_HAL_EXIT_OK != result) {
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }
    sleepSpec.tv_sec = UART_SHDN_RESET_TIME_SEC;
    sleepSpec.tv_nsec = UART_SHDN_RESET_TIME_NSEC;
    nanosleep(&sleepSpec, NULL);

    result = sxm_hal_gpio_reset_pin(GPIO_RESET_HIGH);
    err = errno;
    if (SXM_HAL_EXIT_OK != result) {
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }
    sleepSpec.tv_sec = UART_RESET_CONTINUE_TIME_SEC;
    sleepSpec.tv_nsec = UART_RESET_CONTINUE_TIME_NSEC;
    nanosleep(&sleepSpec, NULL);

    result = SXM_HAL_EXIT_OK;
    goto success;

error:
    SXM_HAL_ERROR("(%d) %s", err, strerror(err));
    errno = err;

success:
    SXM_HAL_LEAVE_API("");
    return;
}

/*******************************************************************************
*
* Function    :  sxm_hal_hw_powerdown

* Description :  This functions performs SAT receiver power down sequence with required timings
*
* Parameters  :  None
*
* Returns     :  None
*
*
*******************************************************************************/
void sxm_hal_hw_powerdown(void) {
    int err = 0;
    int result = SXM_HAL_EXIT_OK;
    struct timespec sleepSpec;

    SXM_HAL_ENTER_API("");

    result = sxm_hal_gpio_reset_pin(GPIO_RESET_LOW);
    err = errno;
    if (SXM_HAL_EXIT_OK != result) {
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }
    sleepSpec.tv_sec = UART_SHDN_RESET_TIME_SEC;
    sleepSpec.tv_nsec = UART_SHDN_RESET_TIME_NSEC;
    nanosleep(&sleepSpec, NULL);

    result = sxm_hal_gpio_shdn_pin(GPIO_SHDN_PWRDWN);
    err = errno;
    if (SXM_HAL_EXIT_OK != result) {
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }
    sleepSpec.tv_sec = UART_RESET_CONTINUE_TIME_SEC;
    sleepSpec.tv_nsec = UART_RESET_CONTINUE_TIME_NSEC;
    nanosleep(&sleepSpec, NULL);

    result = SXM_HAL_EXIT_OK;
    goto success;

error:
    SXM_HAL_ERROR("(%d) %s", err, strerror(err));
    errno = err;

success:
    SXM_HAL_LEAVE_API("");
    return;
}
