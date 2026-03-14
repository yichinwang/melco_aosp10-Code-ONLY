/////////////////////////////////////////////////////////////////
/// Copyright (C) 2018-2018 ThunderSoft Co., Ltd.
/// All rights reserved.
/////////////////////////////////////////////////////////////////
/// @file     MfiChipManager.cpp
/// @brief    mfi chip manager
/// @details  mfi chip manager
/// @version 1.0
/// @author  chaoyankai
/// @date    2018-03-12
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-07-6               chaoyankai         Create.
/////////////////////////////////////////////////////////////////

#include "MfiChipManager.h"
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/types.h>
#include <unistd.h>
#include <sys/socket.h>
#include <sys/un.h>
#include <cutils/sockets.h>
#include <cutils/properties.h>
#include <fcntl.h>
#include <errno.h>
#include <malloc.h>
#include <net/if.h>
#include <netinet/in.h>
#include <linux/netlink.h>
#include <linux/rtnetlink.h>
#include <vendor/ts/iapinterface/iap2service/1.0/types.h>
#include <iostream>
#include <list>
#include <string>
#include <vector>
#include "./util/Iap2Log.h"
#include "./MFI/MFiCP.h"
#include "./MFI2/MFiCP2.h"


extern android::Mutex gMFiChipLock;
namespace android {

#define kMFiAuthReg_AuthControlStatus           0x10
#define kMFiAuthFlagError                       0x80
#define kMFiAuthControl_GenerateSignature       1
#define kMFiAuthReg_SignatureSize               0x11
#define kMFiAuthReg_SignatureData               0x12
#define kMFiAuthReg_ChallengeSize               0x20
#define kMFiAuthReg_ChallengeData               0x21
#define kMFiAuthReg_DeviceCertificateSize       0x30
#define kMFiAuthReg_DeviceCertificateData1      0x31

#define IAP_AUTH_CP_CERT_PAGE_LEN               128
#define IAP_AUTH_CP_HIG_LEN                     64
#define IAP_AUTH_MAX_ERROR                      5000

#define MAXLINE 1024

#define MAX_PAYLOAD     1024
#define IFNAME_SIZE     16
#define COMMAND_SIZE    64
#define NET_IFACE_USB   "usb0"
#define NET_IFACE_WIFI  "softap0"
#define ADDR_IPV4       AF_INET
#define ADDR_IPV6       AF_INET6

unsigned char certData[MAXLINE] = { 0 };
unsigned int certDataLen;
unsigned char inSigData[MAXLINE] = { 0 };
unsigned int inSigDataLen;
unsigned char outSigData[MAXLINE] = { 0 };
unsigned int outSigDataLen;

#define PORT 1236
#define BACKLOG 5

#define MFI_I2C_BUS_KEY_STR "vendor.mfi.i2c.bus"
#define MFI_I2C_ADDR_KEY_STR "vendor.mfi.i2c.address"
#define DEFAULT_MFI_ADDRESS 0x11

static MFiCPHANDLE s_MfiHandle = NULL;

MfiChipManager *MfiChipManager::gInstance = nullptr;
Mutex MfiChipManager::gLock;

int getPlatformMfiChipBus(char* bus, char* addr) {
    if ((bus == NULL) || (addr == NULL)) {
        return -1;
    }

    if (property_get(MFI_I2C_BUS_KEY_STR, bus, NULL) > 0) {
        Iap2Log::d("getPlatformMfiChipBus mfi.i2c.bus = %s\n", bus);
    } else {
        return -1;
    }

    if (property_get(MFI_I2C_ADDR_KEY_STR, addr, NULL) > 0) {
        Iap2Log::d("getPlatformMfiChipBus mfi.i2c.address = %s\n", addr);
    } else {
        return -1;
    }

    return 0;
}

MfiChipManager::MfiChipManager() {
    Iap2Log::d("MfiChipManager::construct!");
#if 0
    mIapMfiChipThread     = new IapMfiChipThread();
    mIapMfiChipThread->run("IapMfiChipThread");
#endif
}

MfiChipManager::~MfiChipManager() {}

MfiChipManager *MfiChipManager::getInstance() {
    if (gInstance != nullptr) {
        return gInstance;
    }

    Mutex::Autolock lock(gLock);

    if (gInstance == nullptr) {
        gInstance = new MfiChipManager();
    }

    return gInstance;
}

bool MfiChipManager::IapMfiChipThread::threadLoop() {
    Iap2Log::d("MfiChipManager::IapMfiChipThread::threadLoop");
#if 0
    // not used.
    int listenfd, connfd;
    struct sockaddr_in sockaddr;
    unsigned char buff[MAXLINE];
    int n;

    memset(&sockaddr, 0, sizeof(sockaddr));

    sockaddr.sin_family = AF_INET;
    sockaddr.sin_addr.s_addr = htonl(INADDR_ANY);
    sockaddr.sin_port = htons(10004);

    listenfd = socket(AF_INET, SOCK_STREAM, 0);

    bind(listenfd, (struct sockaddr *)&sockaddr, sizeof(sockaddr));

    listen(listenfd, 1024);

    Iap2Log::d("Wait for the iap client connecting...\n");
    connfd = accept(listenfd, (struct sockaddr*)NULL, NULL);
    if (connfd < 0) {
        Iap2Log::d("accept error:%s", strerror(errno));
        return false;
    } else {
        Iap2Log::d("iap client connect success, client_fd = %d", connfd);
    }

    unsigned char buf[200] = { 0 };
    unsigned char size;

    while (1) {
        memset(buf, 0, 200);
        memset(buff, 0, MAXLINE);

        Iap2Log::d("begin receive from iap client ");
        n = recv(connfd, buff, MAXLINE, 0);
        // buff[n] = '\0';
        Iap2Log::d("recv msg from iap client:%x:%x", buff[0], buff[1]);

        if (buff[0] == 0x33) {
            Mutex::Autolock lock(gLock);

            Iap2Log::d("iap client: read data from mfi chip");

            MFiCPHANDLE inHandle = NULL;
            MFiCPOpen(&inHandle, "/dev/i2c-1", 17);
            if (inHandle == NULL) {
                Iap2Log::d("iap client read: mfi handle is null!");
                continue;
            }

            int len = 0;
            int ret = MFiCPReadRegister(inHandle, buff[1], buf, buff[2], &len);

            MFiCPClose(inHandle);
            inHandle = NULL;

            Iap2Log::d("iap client: MFiCP_read ret=[%d], len=[%d]\n", ret, len);

            send(connfd, buf, buff[2], 0);
        } else if (buff[0] == 0x44) {
            Mutex::Autolock lock(gLock);

            Iap2Log::d("iap client: write data to mfi chip");

            MFiCPHANDLE inHandle = NULL;
            MFiCPOpen(&inHandle, "/dev/i2c-1", 17);
            if (inHandle == NULL) {
                Iap2Log::d("iap client write: mfi handle is null!");
                continue;
            }

            unsigned char buf[100] = { 0 };
            memcpy(buf, buff+3, buff[2]);
            /* Iap2Log::d("%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d",
                buf[0], buf[1], buf[2], buf[3], buf[4], buf[5], buf[6], buf[7], buf[8], buf[9], buf[10],buf[11],buf[12],
                buf[13],buf[14],buf[15],buf[16],buf[17],buf[18],buf[19],buf[20],buf[21],buf[22],buf[23],buf[24]);
            */

            int len = 0;
            int ret = MFiCPWriteRegister(inHandle, buff[1], buf, buff[2], &len);

            Iap2Log::d("iap client: MFiCP_write ret=[%d], size=[%d], retlen=[%d]\n",
                ret, buff[2], len);

            MFiCPClose(inHandle);
            inHandle = NULL;

        } else if (buff[0] == 0x55) {
            Mutex::Autolock lock(gLock);
            Iap2Log::d("iap client: open mfichip donothing");

            /*
            MFiCPOpen(&s_MfiHandle, "/dev/i2c-1", 17);
            if (s_MfiHandle == NULL) {
                Iap2Log::d("MFiCP_read mfi handle is null!");
                return false;
            }*/

            unsigned char buf[10] = { 0x56 };
            send(connfd, buf, 1, 0);
        } else if (buff[0] == 0x66) {
            Mutex::Autolock lock(gLock);
            Iap2Log::d("close mfichip, do nothing");

            // MFiCPClose(s_MfiHandle);
            // s_MfiHandle = NULL;
        }
    }
#endif
    return true;
}


int MfiChipManager::Iap_GetCertificationData(uint8_t* certData, uint16_t* certDataLen) {
    Iap2Log::d("MfiChipManager::Iap_GetCertificationData");

    Mutex::Autolock lock(gMFiChipLock);

    MFiCPStatus err = MFiCP_SUCCESS;
    MFiCPHANDLE inHandle = NULL;
    unsigned int uwIndex = 0;
    uint16_t certLen;
    unsigned char buf3[2] = {0};
    unsigned char cert[IAP_AUTH_CP_CERT_PAGE_LEN];
    unsigned char certPageAddr = kMFiAuthReg_DeviceCertificateData1;

    char mfiBus[PROPERTY_VALUE_MAX] = {0};
    char mfiAddr[PROPERTY_VALUE_MAX] = {0};
    getPlatformMfiChipBus(mfiBus, mfiAddr);

    // add test code start
    // define error data, all 0
    unsigned char last_cert[IAP_AUTH_CP_CERT_PAGE_LEN] = {0};
    unsigned char error_data[IAP_AUTH_CP_CERT_PAGE_LEN] = {0};

    int retryCount = 2;
    while (retryCount > 0) {
        err = MFiCPOpen2(&inHandle, (const char*)mfiBus, atoi((const char*)mfiAddr));

        // add test code start
        if (err == MFiCP_FAILURE) {
            Iap2Log::d("MfiChipManager::iPod_GetCertificationData MFiCPOpen failed, goto retry");
            retryCount--;
            usleep(30);
            continue;
        }
        // end

        err = MFiCPReadRegister2(inHandle, kMFiAuthReg_DeviceCertificateSize, buf3, 2);
        // add test code start
        if (err == MFiCP_FAILURE) {
            Iap2Log::d("MfiChipManager::iPod_GetCertificationData CERTIFICATE SIZE failed, goto retry");
            retryCount--;
            MFiCPClose2(inHandle);
            inHandle = NULL;
            usleep(30);
            continue;
        }
        // end

        certLen = (buf3[0] << 8) | buf3[1];
        *certDataLen = certLen;

        for (uwIndex = 0; uwIndex < certLen; uwIndex += IAP_AUTH_CP_CERT_PAGE_LEN) {
            int retry = 2;
            while (retry > 0) {
                memset(cert, 0, sizeof(cert));
                if ((certLen - uwIndex) >= IAP_AUTH_CP_CERT_PAGE_LEN) {
                    err = MFiCPReadRegister2(inHandle, certPageAddr, &cert[0], IAP_AUTH_CP_CERT_PAGE_LEN);

                    if (memcmp(error_data, cert, IAP_AUTH_CP_CERT_PAGE_LEN) == 0) {
                        Iap2Log::d("MfiChipManager::iPod_GetCertificationData error_data, goto retry");
                        retry--;
                        usleep(30);
                        continue;
                    } else if (uwIndex > 0) {
                        if (memcmp(last_cert, cert, IAP_AUTH_CP_CERT_PAGE_LEN) == 0) {
                            Iap2Log::d("MfiChipManager::iPod_GetCertificationData same data with last, goto retry");
                            retry--;
                            usleep(30);
                            continue;
                        }
                    }
                    memcpy(&certData[uwIndex], cert, IAP_AUTH_CP_CERT_PAGE_LEN);
                } else {
                    err = MFiCPReadRegister2(inHandle, certPageAddr, &cert[0], certLen - uwIndex);
                    if (memcmp(error_data, cert, IAP_AUTH_CP_CERT_PAGE_LEN) == 0) {
                        Iap2Log::d("MfiChipManager::iPod_GetCertificationData error data, goto retry");
                        retry--;
                        usleep(30);
                        continue;
                    } else if (uwIndex > 0) {
                        if (memcmp(last_cert, cert, certLen - uwIndex) == 0) {
                            Iap2Log::d("MfiChipManager::iPod_GetCertificationData same data with last, goto retry");
                            retry--;
                            usleep(30);
                            continue;
                        }
                    }
                    memcpy(&certData[uwIndex], cert, certLen - uwIndex);
                }
                break;
            }
            if (retry == 0) {
                err = MFiCP_FAILURE;
                Iap2Log::d("MfiChipManager::iPod_GetCertificationData retry failed.");
                break;
            }

            memcpy(last_cert, cert, IAP_AUTH_CP_CERT_PAGE_LEN);
            certPageAddr++;
        }
        MFiCPClose2(inHandle);
        inHandle = NULL;
        if (err == MFiCP_SUCCESS && *certDataLen != 0) {
            Iap2Log::d("MfiChipManager::iPod_GetCertificationData success");
            break;
        }
        retryCount--;
        certPageAddr = kMFiAuthReg_DeviceCertificateData1;
        if (retryCount > 0) {
            Iap2Log::d("MfiChipManager::iPod_GetCertificationData error, retry");
        }
        usleep(30);
    }

    Iap2Log::d("MfiChipManager::iPod_GetCertificationData exit len = %d\n", *certDataLen);

    return 0;
}

int MfiChipManager::Iap_GetSigData(int inSigDataLen,
    unsigned char *inSigData,
    unsigned char  *outSigData,
    uint16_t *outSigDataLen) {

    Mutex::Autolock lock(gMFiChipLock);

    Iap2Log::d("MfiChipManager::Iap_GetSigData enter");

    MFiCPStatus err = MFiCP_SUCCESS;
    MFiCPHANDLE inHandle = NULL;
    unsigned char buf1[32] = { 0 };
    unsigned char error_data[IAP_AUTH_CP_HIG_LEN] = {0};
    size_t signatureLen;

    Iap2Log::d("MfiChipManager::CarPlay inSigDataLen %d", inSigDataLen);

/*
    Iap2Log::d("%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d",
        inSigData[0], inSigData[1], inSigData[2], inSigData[3], inSigData[4], inSigData[5], inSigData[6],
        inSigData[7], inSigData[8], inSigData[9], inSigData[10],inSigData[11],inSigData[12],
        inSigData[13],inSigData[14],inSigData[15],inSigData[16],inSigData[17],inSigData[18],
        inSigData[19],inSigData[20],inSigData[21],inSigData[22],inSigData[23],inSigData[24]);
*/

    char mfiBus[PROPERTY_VALUE_MAX] = {0};
    char mfiAddr[PROPERTY_VALUE_MAX] = {0};
    getPlatformMfiChipBus(mfiBus, mfiAddr);

    err = MFiCPOpen2(&inHandle, (const char*)mfiBus, atoi((const char*)mfiAddr));

    buf1[0] = (unsigned char)((inSigDataLen >> 8) & 0xFF);
    buf1[1] = (unsigned char)(inSigDataLen & 0xFF);

    err = MFiCPWriteRegister2(inHandle, kMFiAuthReg_ChallengeSize, buf1, 2);

    /* status check.
	usleep(10000);
    buf1[0] = 0;
    err = MFiCPReadRegister2(inHandle, kMFiAuthReg_AuthControlStatus, buf1, 1);*/

    err = MFiCPWriteRegister2(inHandle, kMFiAuthReg_ChallengeData,
        (unsigned char *)inSigData, inSigDataLen);

    /* status check.
	usleep(10000);
    buf1[0] = 0;
    err = MFiCPReadRegister2(inHandle, kMFiAuthReg_AuthControlStatus, buf1, 1);*/

    /* Generate the signature. */
    buf1[0] = kMFiAuthControl_GenerateSignature;
    err = MFiCPWriteRegister2(inHandle, kMFiAuthReg_AuthControlStatus, buf1, 1);

    // CACDF-32379.
    // optimize mfi access seq.
    // reduce the unused calling.
    // err = MFiCPReadRegister2(inHandle, kMFiAuthReg_AuthControlStatus, buf1, 1);

    /* status check. */
    usleep(200000);
    buf1[0] = 0;
    err = MFiCPReadRegister2(inHandle, kMFiAuthReg_AuthControlStatus, buf1, 1);

    /* Read the signature. */
    err = MFiCPReadRegister2(inHandle, kMFiAuthReg_SignatureSize, buf1, 2);
    signatureLen = (buf1[0] << 8) | buf1[1];

    *outSigDataLen = signatureLen;
    int retryCount = 2;
    while (retryCount > 0) {
        err = MFiCPReadRegister2(inHandle, kMFiAuthReg_SignatureData, outSigData, signatureLen);
        if (err == MFiCP_FAILURE) {
            Iap2Log::d("MfiChipManager::iPod_GetSigData MFiCPReadRegister2 failed, goto retry");
            MFiCPClose2(inHandle);
            usleep(1*1000);
            retryCount--;
            err = MFiCPOpen2(&inHandle, (const char*)mfiBus, atoi((const char*)mfiAddr));
            if (err == MFiCP_FAILURE) {
                Iap2Log::d("MfiChipManager::iPod_GetSigData mficp_open failed\n");
                return MFiCP_FAILURE;
            }
            continue;
        } else {
            if (memcmp(error_data, outSigData, IAP_AUTH_CP_HIG_LEN) == 0) {
                Iap2Log::d("MfiChipManager::iPod_GetSigData error_data, goto retry");
                retryCount--;
                usleep(30);
                continue;
            }
        }
        Iap2Log::d("MfiChipManager::iPod_GetSigData out outSigDataLen = %d\n", *outSigDataLen);
        break;
    }
    MFiCPClose2(inHandle);
    return 0;
}
}  //  namespace android
