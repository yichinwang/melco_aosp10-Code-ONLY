/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    transport.c
/// @brief    transport.
/// @details  transport.
/// @version 1.0
/// @author  chengjie
/// @date    2018-09-23
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-09-23               chengjie      Create.
/////////////////////////////////////////////////////////////////
#include <sys/socket.h>
#include <sys/un.h>
#include <sys/types.h>
#include <stddef.h>
#include <string.h>
#include <unistd.h>
#include <stdio.h>
#include <stdlib.h>
#include <pthread.h>
#include <errno.h>
#include <cutils/sockets.h>
#include "transport.h"
#include <utils/Log.h>

#define SOCKET_ADDRESS "BT_SOCKET_ADDRESS"
#define WIFI_SOCKET_ADDRESS "WIFI_SOCKET_ADDRESS"

#define HEAD_SOCKET_PACKET_SIZE 2
#define BYTE_SIZE 8

#define TAG "transport"
#define TS_PRINT(...) __android_log_print(ANDROID_LOG_INFO, TAG, __VA_ARGS__)

#define WAIT_TIME_10MS 10000

#define PACKAGE_SIZE 1000

#define POLL_NORMAL_ERROR -1
#define POLL_DISCONNECT_ERROR -2

pthread_mutex_t mutex = PTHREAD_MUTEX_INITIALIZER;

int gTransportError = 50;   // usb transport write times

int Transport_Init(int transport_type, int transport_mode) {
    /*TODO: Add your code if there is something to init.*/

    TS_PRINT("Transport_Init type[%d], mode[%d]", transport_type, transport_mode);

    switch ( transport_type ) {
        case TRANSPORT_TYPE_USB:
            /*TODO: Add your code here*/
            if (transport_mode == TRANSPORT_MODE_USB_DEVICE) {
                /*iPod use DEVICE mode.*/
            } else {
                /*carplay use HOST mode*/
            }

            break;

        case TRANSPORT_TYPE_BT:
            /*TODO: Add your code here*/
            if (transport_mode == TRANSPORT_MODE_USB_DEVICE) {
                /*iPod use DEVICE mode.*/

            } else {
                /*carplay use HOST mode*/
            }
            break;

        case TRANSPORT_TYPE_WIFI:
            /*TODO: Add your code here*/
            break;

        default:
            TS_PRINT("[libiAPTransport][Func=%s] Wrong transport_type=%d\n",
                     __func__, transport_type);
            break;
    }

    return 0;
}

int Transport_Open(int transport_type, int transport_mode, const char *devnode) {
    int fd = -1;

    TS_PRINT("Transport_Open type[%d], mode[%d], devNode[%s]", transport_type, transport_mode,
        devnode);

    switch ( transport_type ) {
        case TRANSPORT_TYPE_USB:
            if ( devnode ) {
                fd = open(devnode, O_RDWR);

                if ( fd < 0 ) {
                    TS_PRINT("[libiAPTransport] open devnode:[%s] failed\n", devnode);
                }
            } else {
                TS_PRINT("[libiAPTransport] devnode == NULL\n");
            }

            break;

        case TRANSPORT_TYPE_BT:
            /*TODO: Add your code here.*/
            if (1) {
                fd = socket_local_client(
                    SOCKET_ADDRESS, ANDROID_SOCKET_NAMESPACE_ABSTRACT, SOCK_STREAM);
                TS_PRINT("native socket address:%s\n", SOCKET_ADDRESS);
                if (fd < 0) {
                    TS_PRINT("[libiAPTransport] open failed and socketId:%d\n", fd);
                }
            } else {
                TS_PRINT("[libiAPTransport] devnode == NULL\n");
            }
            break;

        case TRANSPORT_TYPE_WIFI:
            /*TODO: Add your code here*/
            if (1) {
                fd = socket_local_client(
                    WIFI_SOCKET_ADDRESS, ANDROID_SOCKET_NAMESPACE_ABSTRACT, SOCK_STREAM);
                TS_PRINT("native WIFI socket address:%s\n", WIFI_SOCKET_ADDRESS);
                if (fd < 0) {
                    TS_PRINT("[libiAPTransport] open failed and socketId:%d\n", fd);
                }
            } else {
                TS_PRINT("[libiAPTransport] devnode == NULL\n");
            }
            break;

        default:
            TS_PRINT("[libiAPTransport][Func=%s] Wrong transport_type=%d\n",
                     __func__, transport_type);
            break;
    }

    TS_PRINT("Transport_Open exist");

    return fd;
}

int Transport_Read(int transport_type,
                   int transport_mode,
                   int  fd,
                   unsigned char *rbuffer,
                   int rbuffsize) {
    int readbyte = -1;
    TS_PRINT("Transport_Read enter");
    if (fd < 0) {
        TS_PRINT("[libiAPTransport]Transport_Read wrong,and fd = %d\n", fd);
        return -1;
    }

    switch ( transport_type ) {
        case TRANSPORT_TYPE_USB:
            if ( fd >= 0 ) {
                /*iPod use DEVICE mode*/
                readbyte = read(fd, rbuffer, rbuffsize);
            }

            break;

        case TRANSPORT_TYPE_BT:
            /*TODO: Add your code here.*/

            //usleep(10000000);

            if (fd >= 0) {
                TS_PRINT("read start\n");
                readbyte = read(fd, rbuffer, rbuffsize);
                TS_PRINT("read success:%d\n", rbuffer[0]);
            }
            break;

        case TRANSPORT_TYPE_WIFI:
            /*TODO: Add your code here.*/
            if (fd >= 0) {
                TS_PRINT("read start\n");
                readbyte = read(fd, rbuffer, rbuffsize);
                TS_PRINT("read success:%d\n", rbuffer[0]);
            }
            break;

        default:
            TS_PRINT("[libiAPTransport][Func=%s] Wrong transport_type=%d\n",
                     __func__, transport_type);
            break;
    }
    /*
    char buf[1024 * 10] = "\0";
    for (int i = 0; i < readbyte;i++)
    {
        sprintf(buf + 3*i,"%02x ",rbuffer[i]);
    }
    TS_PRINT("[libiAPTransport] rbuffer : [%s]",buf);
    */
    TS_PRINT("Transport_Read exist");

    return readbyte;
}

int Transport_Write(int transport_type,
                    int transport_mode,
                    int fd,
                    unsigned char *wbuffer,
                    int wbuffsize) {
    int writebyte = -1;
    TS_PRINT("Transport_Write Enter");
    if (fd < 0) {
        TS_PRINT("[libiAPTransport]Transport_Write wrong,and fd = %d\n", fd);
        return -1;
    }
    /*
    TS_PRINT("[libiAPTransport]wbuffsize=%d\n", wbuffsize);
    char buf[1024 * 10] = "\0";
    for (int i = 0; i < wbuffsize;i++)
    {
        sprintf(buf + 3*i,"%02x ",wbuffer[i]);
    }
    TS_PRINT("[libiAPTransport] wbuffer : [%s]",buf);
    */
    switch (transport_type) {
        case TRANSPORT_TYPE_USB: {
         // CACDF-102484 Add an unpacking mechanism of Transport_Write to avoid system stuck and restart.
             while (wbuffsize > PACKAGE_SIZE) {
                 TS_PRINT("DEBUG wbuffsize:%d ", wbuffsize);
                 writebyte = write(fd, wbuffer, PACKAGE_SIZE);
                 // CACDF-152623, sleep 1ms after write
                 usleep(1000);

                 if ( writebyte < 0 ) {
                     TS_PRINT("[libiAPTransport]writebyte=%d,errno=%d, err=%s\n",
                             writebyte, errno, strerror(errno));
                     int i = 0;
                     for (; i < gTransportError; i++) {
                         usleep(20000);
                         writebyte = write(fd, wbuffer, PACKAGE_SIZE);
                         if (writebyte >= 0) {
                             TS_PRINT("[libiAPTransport]writebyte=%d,i=%d.\n",
                                 writebyte, i*1000);
                             gTransportError = 5;
                             break;
                         } else {
                             TS_PRINT("write error:%d\n", i*1000);
                         }
                         if (i == gTransportError) {
                             return writebyte;
                         }
                     }
                 } else {
                     // write success
                     gTransportError = 5;
                 }
                 wbuffsize = wbuffsize - PACKAGE_SIZE;
                 wbuffer = wbuffer + PACKAGE_SIZE;
             }
             TS_PRINT("DEBUG wbuffsize:%d ", wbuffsize);
             writebyte = write(fd, wbuffer, wbuffsize);
             if ( writebyte < 0 ) {
                 TS_PRINT("[libiAPTransport]writebyte=%d,errno=%d, err=%s\n",
                         writebyte, errno, strerror(errno));
                 int i = 0;
                 for (; i < gTransportError; i++) {
                     usleep(20000);
                     writebyte = write(fd, wbuffer, wbuffsize);
                     if (writebyte >= 0) {
                         TS_PRINT("[libiAPTransport]writebyte=%d,i=%d.\n",
                             writebyte, i*1000);
                         gTransportError = 5;
                         break;
                     } else {
                         TS_PRINT("write error:%d\n", i*1000);
                     }
                     if (i == gTransportError) {
                         return writebyte;
                     }
                 }
             } else {
                     // write success
                     gTransportError = 5;
             }
         }
         break;

        case TRANSPORT_TYPE_BT: {
            /*TODO: Add your code here*/
            //strcat(wbuffer, lengthChar);
            unsigned char * pTemp = (unsigned char *)malloc(wbuffsize + HEAD_SOCKET_PACKET_SIZE + 1);
            if (pTemp == NULL) {
                TS_PRINT("[libiAPTransport] malloc failed,errno=%d, err=%s\n",
                        errno, strerror(errno));
                break;
            }

            memset(pTemp, 0, wbuffsize + HEAD_SOCKET_PACKET_SIZE + 1);
            pTemp[0] = wbuffsize & 0xff;
            pTemp[1] = (wbuffsize >> BYTE_SIZE) & 0xff;
            memcpy(pTemp + HEAD_SOCKET_PACKET_SIZE, wbuffer, wbuffsize);
            wbuffsize = wbuffsize + HEAD_SOCKET_PACKET_SIZE;
            writebyte = write(fd, pTemp, wbuffsize);

            if (writebyte < 0) {
                TS_PRINT("[libiAPTransport]writebyte=%d,errno=%d, err=%s\n",
                     writebyte, errno, strerror(errno));
            }
            free(pTemp);
            pTemp = NULL;
        }
        //usleep(3000);
        break;

        case TRANSPORT_TYPE_WIFI: {
            /*TODO: Add your code here*/
            //strcat(wbuffer, lengthChar);
            unsigned char * pTemp = (unsigned char *)malloc(wbuffsize + HEAD_SOCKET_PACKET_SIZE + 1);
            if (pTemp == NULL) {
                TS_PRINT("[libiAPTransport] malloc failed,errno=%d, err=%s\n",
                    errno, strerror(errno));
                break;
            }

            memset(pTemp, 0, wbuffsize + HEAD_SOCKET_PACKET_SIZE + 1);
            pTemp[0] = wbuffsize & 0xff;
            pTemp[1] = (wbuffsize >> BYTE_SIZE) & 0xff;
            memcpy(pTemp + HEAD_SOCKET_PACKET_SIZE, wbuffer, wbuffsize);
            wbuffsize = wbuffsize + HEAD_SOCKET_PACKET_SIZE;
            writebyte = write(fd, pTemp, wbuffsize);

            if (writebyte < 0) {
                TS_PRINT("[libiAPTransport]writebyte=%d,errno=%d, err=%s\n",
                    writebyte, errno, strerror(errno));
            }
            free(pTemp);
            pTemp = NULL;
        }

        break;

        default:
            TS_PRINT("[libiAPTransport][Func=%s] Wrong transport_type=%d\n",
                     __func__, transport_type);
            break;
    }

    TS_PRINT("Transport_Write Exist");
    return writebyte;
}

int Transport_Poll(int transport_type, int transport_mode, int  fd, int timeout_ms) {
    int retval = -1;
    if (fd < 0) {
        TS_PRINT("[libiAPTransport]Transport_Poll wrong,and fd = %d\n", fd);
        return -1;
    }
    struct pollfd fds;
    // timeout_ms = 1000;
    switch (transport_type) {
        case TRANSPORT_TYPE_USB:

#if 1
            // TS_PRINT("Transport_Poll USB poll enter timeout_ms[%d]", timeout_ms);
            memset(&fds, 0, sizeof(struct pollfd));
            fds.fd = fd;
            fds.events = (POLLIN | POLLRDNORM | POLLRDBAND | POLLPRI);
            retval = poll(&fds, 1, timeout_ms);
            // TS_PRINT("Transport_Poll USB poll exist retval[%d]", retval);


            if (retval < 0) {
                return POLL_NORMAL_ERROR;
            } else if (retval == 0) {
                return retval;
            } else {
                if (fds.revents & (POLLERR | POLLHUP | POLLNVAL)) {
                    /*special*/

                    TS_PRINT("USB poll exist with error retval[%d](stack will handle it) fds.revents[0x%x]",
                        retval, fds.revents);

                    // sleep 10ms if error occur
                    usleep(WAIT_TIME_10MS);
                    return POLL_DISCONNECT_ERROR;
                }
            }
#else
            TS_PRINT("Transport_Poll select enter timeout_ms[%d]", timeout_ms);

            fd_set readfd;
            struct timeval timeout;

            FD_ZERO(&readfd);
            FD_SET(fd, &readfd);

            timeout.tv_sec = 1;
            timeout.tv_usec = 0;

            retval = select(fd+1, &readfd, NULL, NULL, &timeout);

            TS_PRINT("Transport_Poll select exist retval[%d]", retval);

            if (retval == -1) {
            } else if (retval) {
                if (FD_ISSET(fd, &readfd)) {
                    TS_PRINT("Transport_Poll select exist normal");
                    return 0;
                }
            } else if (retval == 0) {
            }

#endif

            break;

        case TRANSPORT_TYPE_BT:
            /*TODO: Add your code here*/

#if 1
            TS_PRINT("Transport_Poll BT poll enter timeout_ms[%d]", timeout_ms);
            memset(&fds, 0, sizeof(struct pollfd));
            fds.fd = fd;
            fds.events = (POLLIN | POLLRDNORM | POLLRDBAND | POLLPRI);;
            retval = poll(&fds, 1, timeout_ms);
            TS_PRINT("Transport_Poll BT poll exist retval[%d]", retval);


            if (retval < 0) {
                return retval;
            } else if (retval == 0) {
                return retval;
            } else {
                if (fds.revents & (POLLERR | POLLHUP | POLLNVAL)) {
                    /*special*/
                    return -1;
                }
            }
#else
            TS_PRINT("Transport_Poll select enter timeout_ms[%d]", timeout_ms);

            fd_set readfd;
            struct timeval timeout;

            FD_ZERO(&readfd);
            FD_SET(fd, &readfd);

            timeout.tv_sec = 1;
            timeout.tv_usec = 0;

            retval = select(fd+1, &readfd, NULL, NULL, &timeout);

            TS_PRINT("Transport_Poll select exist retval[%d]", retval);

            if (retval == -1) {
            } else if (retval) {
                if (FD_ISSET(fd, &readfd)) {
                    TS_PRINT("Transport_Poll select exist normal");
                    return 0;
                }
            } else if (retval == 0) {
            }

#endif

            break;

        case TRANSPORT_TYPE_WIFI:
            /*TODO: Add your code here*/
#if 1
            // TS_PRINT("Transport_Poll poll WIFI enter timeout_ms[%d]", timeout_ms);
            memset(&fds, 0, sizeof(struct pollfd));
            fds.fd = fd;
            fds.events = (POLLIN | POLLRDNORM | POLLRDBAND | POLLPRI);;
            retval = poll(&fds, 1, timeout_ms);
            // TS_PRINT("Transport_Poll poll WIFI exist retval[%d]", retval);


            if (retval < 0) {
                return retval;
            } else if (retval == 0) {
                return retval;
            } else {
                if (fds.revents & (POLLERR | POLLHUP | POLLNVAL)) {
                    /*special*/
                    return -1;
                }
            }
#else
            TS_PRINT("Transport_Poll select enter timeout_ms[%d]", timeout_ms);

            fd_set readfd;
            struct timeval timeout;

            FD_ZERO(&readfd);
            FD_SET(fd, &readfd);

            timeout.tv_sec = 1;
            timeout.tv_usec = 0;

            retval = select(fd+1, &readfd, NULL, NULL, &timeout);

            TS_PRINT("Transport_Poll select exist retval[%d]", retval);

            if (retval == -1) {
            } else if (retval) {
                if (FD_ISSET(fd, &readfd)) {
                    TS_PRINT("Transport_Poll select exist normal");
                    return 0;
                }
            } else if (retval == 0) {
            }

#endif
            break;

        default:
            // TS_PRINT("[libiAPTransport][Func=%s] Wrong transport_type=%d\n",
            //          __func__, transport_type);
            break;
    }

    return retval;
}

int Transport_Close(int transport_type, int transport_mode, int fd) {
    int ret = -1;

    TS_PRINT("Transport_Close enter");
    if (fd < 0) {
        TS_PRINT("[libiAPTransport]Transport_Close wrong,and fd = %d\n", fd);
        return -1;
    }

    switch ( transport_type ) {
        case TRANSPORT_TYPE_USB:
            if ( fd >= 0 ) {
                ret = close(fd);
                gTransportError = 50;
            }

            break;

        case TRANSPORT_TYPE_BT:
            /*TODO: Add your code here*/
            if ( fd >= 0 ) {
                ret = close(fd);
            }
            break;

        case TRANSPORT_TYPE_WIFI:
            /*TODO: Add your code here*/
            if (fd >= 0) {
                ret = close(fd);
            }
            break;

        default:
            TS_PRINT("[libiAPTransport][Func=%s] Wrong transport_type=%d\n",
                     __func__, transport_type);
            break;
    }

    TS_PRINT("Transport_Close exist");

    return ret;
}

int Transport_DeInit(int transport_type, int transport_mode) {
    TS_PRINT("Transport_DeInit enter");

    switch ( transport_type ) {
        case TRANSPORT_TYPE_USB:
            /*TODO: Add your code here*/
            break;

        case TRANSPORT_TYPE_BT:
            /*TODO: Add your code here*/
            break;

        case TRANSPORT_TYPE_WIFI:
            /*TODO: Add your code here*/
            break;

        default:
            TS_PRINT("[libiAPTransport][Func=%s] Wrong transport_type=%d\n",
                     __func__, transport_type);
            break;
    }

    TS_PRINT("Transport_DeInit exist");

    return 0;
}

