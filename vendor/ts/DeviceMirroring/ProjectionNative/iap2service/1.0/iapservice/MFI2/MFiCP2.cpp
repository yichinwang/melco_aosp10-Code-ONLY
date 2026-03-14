#include <string.h>
#include <malloc.h>
#include <unistd.h>
#include <sys/ioctl.h>
#include <fcntl.h>
#include <linux/i2c.h>
#include <linux/i2c-dev.h>
#include <errno.h>
#include <utils/Log.h>
#include "MFiCP2.h"

#define TAG "mfiinterface"
#define TS_PRINT(...) __android_log_print(ANDROID_LOG_INFO, TAG, __VA_ARGS__)

#define DEFAULT_MFICP_BUS "/dev/i2c-1"
#define DEFAULT_MFICP_ADDRESS 0x11

#define IAP_AUTH_CP_CERT_PAGE_LEN               128
#define IAP_AUTH_MAX_ERROR                      5000

#define CHK_ACTION(X, LABEL, ACTION)                                             \
do {                                                                             \
    if (!(X)) {                                                                  \
        TS_PRINT("Failure at func = %s line = %d\n", __func__, __LINE__);        \
        { ACTION; }                                                              \
        goto LABEL;                                                              \
    }                                                                            \
}   while (0)

typedef struct {
    int fd;
    unsigned int slaveAddress;
} sI2CHandle;

MFiCPStatus MFiCPOpen2(MFiCPHANDLE *handle, const char* bus, int address) {
    MFiCPStatus err = MFiCP_SUCCESS;
    int uiFd = -1;
    int ret;
    int count = 0;
    sI2CHandle  *psI2cHandle;

    TS_PRINT("11111111111111111 Begin 1111111111111111111111111111\n");

    psI2cHandle = reinterpret_cast<sI2CHandle *>(malloc (sizeof (sI2CHandle)));
    CHK_ACTION(psI2cHandle, exit, err = MFiCP_FAILURE);

    if (NULL == bus) {
        uiFd = open(DEFAULT_MFICP_BUS, O_RDWR);
        psI2cHandle->slaveAddress = DEFAULT_MFICP_ADDRESS;
    } else {
        uiFd = open(bus, O_RDWR);
        psI2cHandle->slaveAddress = address;
    }
    CHK_ACTION(uiFd >= 0, exit, err = MFiCP_FAILURE);

    ret = ioctl(uiFd, I2C_TIMEOUT, 250);
    CHK_ACTION(ret >= 0, exit, err = MFiCP_FAILURE);

    psI2cHandle->fd = uiFd;

    *handle = (MFiCPHANDLE)psI2cHandle;

exit:
    if (err) {
        if (psI2cHandle) {
            free(psI2cHandle);
        }
        if (uiFd >= 0) {
            close(uiFd);
        }
    }

    return err;
}

MFiCPStatus MFiCPReadRegister2(MFiCPHANDLE handle, unsigned char reg, unsigned char *buf,
    unsigned char size) {
    MFiCPStatus err = MFiCP_SUCCESS;
    int rStatus;
    unsigned int count;
    unsigned int uiFd;

    struct i2c_rdwr_ioctl_data msgQ;
    sI2CHandle *i2cHandle = reinterpret_cast<sI2CHandle *>(handle);

    /*
     * Get the register address
     */
    count = 0;
    uiFd = i2cHandle->fd;

    CHK_ACTION(handle, exit, err = MFiCP_FAILURE);

    msgQ.nmsgs = 1;
    msgQ.msgs = (struct i2c_msg *)malloc(msgQ.nmsgs * sizeof(struct i2c_msg));
    CHK_ACTION(handle, exit, err = MFiCP_FAILURE);

    if (msgQ.msgs == NULL) {
        return MFiCP_FAILURE;
    }

    /*
     * Write cycle first
     */
    while (1) {
        msgQ.msgs[0].len = 1;
        msgQ.msgs[0].addr = i2cHandle->slaveAddress;
        /*
         * Load the register address from which the read operation is intended
         */
        msgQ.msgs[0].buf = &reg;
        msgQ.msgs[0].flags = 0;         /* Write */

        /*
         * Now read the bytes
         */
        rStatus = ioctl(uiFd, I2C_RDWR, (uint64_t)&msgQ);
        if (rStatus < 0) {
            count++;
            CHK_ACTION(count <= IAP_AUTH_MAX_ERROR, exit, err = MFiCP_FAILURE);
        } else {
            break;
        }
        usleep(500);
    }

    /*
     * Read cycle now
     */
    while (1) {
        /*
         * Now send the read address of the Slave
         */
        msgQ.msgs[0].len = size;
        msgQ.msgs[0].addr = i2cHandle->slaveAddress;
        msgQ.msgs[0].buf = (unsigned char *)buf;
        msgQ.msgs[0].flags = I2C_M_RD;

        /*
         * Now read the bytes
         */
        rStatus = ioctl(uiFd, I2C_RDWR, (uint64_t)&msgQ);
        if (rStatus < 0) {
            count++;
            CHK_ACTION(count <= IAP_AUTH_MAX_ERROR, exit, err = MFiCP_FAILURE);
        } else {
            break;
        }
        usleep(500);
    }

    /*
     * Free the msgQ memory after using
     */
exit:
    if (msgQ.msgs) {
        free(msgQ.msgs);
    }

    return err;
}

MFiCPStatus MFiCPWriteRegister2(MFiCPHANDLE handle, unsigned char reg,
    unsigned char *buf, unsigned char size) {
    MFiCPStatus err = MFiCP_SUCCESS;
    int rStatus;
    unsigned int count;
    unsigned int uiFd;
    unsigned char *pcMsgBuff = NULL;
    struct i2c_rdwr_ioctl_data msgQ;

    /*
     * Get the register address
     */
    struct i2c_msg msgs[1];
    sI2CHandle *i2cHandle = reinterpret_cast<sI2CHandle *>(handle);

    count = 0;
    uiFd = i2cHandle->fd;

    CHK_ACTION(handle, exit, err = MFiCP_FAILURE);

    pcMsgBuff = (unsigned char *)malloc(size + 1);
    CHK_ACTION(pcMsgBuff, exit, err = MFiCP_FAILURE);

    pcMsgBuff[0] = reg;
    memcpy(&pcMsgBuff[1], buf, size);
    /*
     * Load the register address to which write operation is intended
     */
    while (1) {
        msgQ.nmsgs = 1;
        msgQ.msgs = &msgs[0];

        (msgQ.msgs[0]).len = size + 1;
        (msgQ.msgs[0]).addr = i2cHandle->slaveAddress;
        (msgQ.msgs[0]).buf = &pcMsgBuff[0];
        (msgQ.msgs[0]).flags = 0;   /* Write */

        /*
         * Now write the bytes
         */
        rStatus = ioctl(uiFd, I2C_RDWR, (uint64_t)&msgQ);
        if (rStatus < 0) {
            count++;
            CHK_ACTION(count <= IAP_AUTH_MAX_ERROR, exit, err = MFiCP_FAILURE);
        } else {
            break;
        }
        usleep(500);
    }

exit:
    /*
     * Free the msgQ memory after using
     */
    if (pcMsgBuff) {
        free(pcMsgBuff);
    }

    return err;
}

MFiCPStatus MFiCPClose2(MFiCPHANDLE handle) {
    if (handle == NULL) {
        return MFiCP_SUCCESS;
    }

    sI2CHandle *psI2cHandle = reinterpret_cast<sI2CHandle *>(handle);
    CHK_ACTION(psI2cHandle, exit, MFiCP_FAILURE);

    close(psI2cHandle->fd);
    free(psI2cHandle);

    TS_PRINT("11111111111111111 End 1111111111111111111111111111\n");

exit:
    return MFiCP_SUCCESS;
}
