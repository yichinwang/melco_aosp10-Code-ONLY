/////////////////////////////////////////////////////////////////
/// Copyright (C) 2018-2018 ThunderSoft Co., Ltd.
/// All rights reserved.
/////////////////////////////////////////////////////////////////
/// @file     MFiCP.cpp
/// @brief    MFi authentification device interface
/// @details  MFi authentification device interface
/// @version 1.0
/// @author  Abing
/// @date    2018-07-13
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-07-13             Abing            Create.
/////////////////////////////////////////////////////////////////

#include <string.h>
#include <malloc.h>
#include <unistd.h>
#include <sys/ioctl.h>
#include <fcntl.h>
#include <utils/Log.h>
#include <linux/i2c.h>
#include <linux/i2c-dev.h>
#include <errno.h>

#include "MFiCP.h"

#define DEFAULT_MFICP_BUS "/dev/i2c-1"
#define DEFAULT_MFICP_ADDRESS 0x11

#define IAP_AUTH_CP_CERT_PAGE_LEN               128
#define IAP_AUTH_MAX_ERROR                      5000

#define TAG "mfichip"
#define TS_PRINT(...) __android_log_print(ANDROID_LOG_INFO, TAG, __VA_ARGS__)

#define CHK_ACTION(X, LABEL, ACTION)                                                   \
    do {                                                                               \
        if (!(X)) {                                                                    \
            TS_PRINT("Failure at func = %s line = %d\n", __func__, __LINE__);          \
            { ACTION; }                                                                \
            goto LABEL;                                                                \
        }                                                                              \
    }   while (0)

#define CHK_SUCCESS(ERR, LABEL)                                                        \
    do {                                                                               \
        int localErr;                                                                  \
        localErr = static_cast<int>(ERR);                                                         \
        \
        if (localErr != 0) {                                                           \
            TS_PRINT("Failure at func = %s line = %d\n", __func__, __LINE__);          \
            goto LABEL;                                                                \
        }                                                                              \
    }   while (0)


MFiCPStatus MFiCPOpen(MFiCPHANDLE *handle, const char *bus, int address) {
    MFiCPStatus err = MFiCP_SUCCESS;
    int uiFd = -1;
    int ret;
    int count = 0;
    sI2CHandle  *psI2cHandle;

    TS_PRINT("222222222222222222222 Begin 22222222222222222222222222\n");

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

MFiCPStatus MFiCPReadRegister(MFiCPHANDLE handle,
                              unsigned char reg,
                              unsigned char *buf,
                              unsigned char size,
                              int *readsize) {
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
    msgQ.msgs = reinterpret_cast<struct i2c_msg *>(malloc(msgQ.nmsgs * sizeof(struct i2c_msg)));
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

    *readsize = rStatus;
    /*
     * Free the msgQ memory after using
     */
exit:

    if (msgQ.msgs) {
        free(msgQ.msgs);
    }

    return err;
}

MFiCPStatus MFiCPWriteRegister(MFiCPHANDLE handle,
                               unsigned char reg,
                               unsigned char *buf,
                               unsigned char size,
                               int *writesize) {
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
    *writesize = rStatus;
exit:

    /*
     * Free the msgQ memory after using
     */
    if (pcMsgBuff) {
        free(pcMsgBuff);
    }

    return err;
}

MFiCPStatus MFiCPClose(MFiCPHANDLE handle) {
    MFiCPStatus err = MFiCP_SUCCESS;
    sI2CHandle  *psI2cHandle = reinterpret_cast<sI2CHandle *>(handle);
    CHK_ACTION(psI2cHandle, exit, err = MFiCP_FAILURE);
    close(psI2cHandle->fd);
    free(psI2cHandle);

    TS_PRINT("2222222222222222222 End 2222222222222222222222222222222\n");

exit:
    return err;
}



