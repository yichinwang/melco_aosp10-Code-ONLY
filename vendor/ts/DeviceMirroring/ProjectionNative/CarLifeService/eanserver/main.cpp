/*******************************************************************
 *  Copyright(c) 2017-2020 Thundersoft Company
 *  All rights reserved.
 *
 *  File name:main.cpp
 *
 *  Author:
 *      SunQi
 *  Date:
 *      2019/04/27
 *
 ******************************************************************/

#include <stdlib.h>
#include <stdio.h>
#include <poll.h>
#include <string.h>
#include <unistd.h>
#include <sys/time.h>
#include <pthread.h>
#include <sys/types.h>
#include <sys/stat.h>
#include <fcntl.h>
#include "CCarLifeLibWrapper.h"
#include "CConnectManager.h"
#include "ConnectServerManager.h"
#include "CarlifeLog.h"
#include <cutils/properties.h>


#define SLEEP_TIME 100*1000
#define MAX_WAIT_POLL_EVENTS_COUNT 200

#define UNUSED(x) (void)x
#define MSG_CMD_HU_PROTOCOL_VERSION 0x00018001

#define LOG_TAG "CarLifeEanService"
#define PROPERTY_NAME "carlife.eap.server.run"
#define PROPERTY_NAME_LAUNCH_APP_START "carlife.eap.server.launch.start"
#define PROPERTY_NAME_EAP_SERVER_START "carlife.eap.server.start"

static const int TOTAL_SOCKET_SERVER_COUNT = 6;

// All requisite buffer's size.
static const int MSG_CMD_HEAD_SIZE_BYTE = 8;
static const int EAP_MSG_LEN_OFFSET = 4;
static const int MSG_VIDEO_HEAD_SIZE_BYTE = 12;
static const int LEN_OF_MSG_HEAD = 8;
static const int SEND_BUFFER_SIZE = 320 * 1024;
static const int RECEIVE_BUFFER_SIZE = 320 * 1024;
static const int EAN_BULK_BUFFER_SIZE = 4096;
static const int CLIFE_DATA_BUFFER_SIZE = 64 * 1024;
static const int CLIFE_DATA_BUFFER_MAX_SIZE = 500 * 1024;

static const char* CARLIFE_EAN_BULK_EP = "/dev/ipodeant0";

static bool ProtocolNegotiationStarted = false;

// Flag that control thread loop
static bool gStopReadDriverData   = false;
static bool gStopReadSocket    = false;
static bool gStartControlEP = false;
int fdEan = -1;
pthread_barrier_t b;
pthread_mutex_t mEanWriteMutex;

pthread_t id_g_cmd_server;
pthread_t id_g_video_server;
pthread_t id_g_media_server;
pthread_t id_g_tts_server;
pthread_t id_g_vr_server;
pthread_t id_g_touch_server;
pthread_t id_read_driver_data;

// convert between int and char.
bool intTochars(int data, char* target);
int charsToInt(char data1, char data2, char data3, char data4);
int charsToShort(char data1, char data2);

int eanDataWrite(char* head, int lenHead, char* msg, int lenMsg) {
    pthread_mutex_lock(&mEanWriteMutex);
    // CarlifeLog::d("eanserver::Enter eanDataWrite");
    if ((NULL == head) || (NULL == msg)) {
        CarlifeLog::d("eanserver::eanDataWrite NULL point!");
        pthread_mutex_unlock(&mEanWriteMutex);
        return -1;
    }

    // CarlifeLog::d("eanserver::fdEan[%d] lenHead[%d] lenMsg[%d]", fdEan, lenHead, lenMsg);

    int writedLen = -1;

    writedLen = write(fdEan, head, lenHead);
    if (writedLen < 0) {
        CarlifeLog::d("eanserver::eanDataWrite ean write head fail! writedLen:%d, errno:%d %s",
             writedLen, errno, strerror(errno));
        pthread_mutex_unlock(&mEanWriteMutex);
        return -1;
    }
    // CarlifeLog::d("eanserver::ean write head success [%d].", writedLen);

    writedLen = -1;
    while (lenMsg > 0) {
        if (lenMsg > EAN_BULK_BUFFER_SIZE) {
            writedLen = write(fdEan, msg, EAN_BULK_BUFFER_SIZE);
            // CarlifeLog::d("eanserver::ean write msg data1 writedLen:%d lenMsg:%d", writedLen,
            // lenMsg);
            if (writedLen > 0) {
                lenMsg = lenMsg - writedLen;
                strncpy(msg, msg + writedLen, lenMsg);
                memset(msg + lenMsg, 0, writedLen);
            } else {
                CarlifeLog::d("eanserver::ean write msg1 error writedLen:%d, errno:%d %s",
                     writedLen, errno, strerror(errno));
                pthread_mutex_unlock(&mEanWriteMutex);
                return -1;
            }
        } else {
            writedLen = write(fdEan, msg, lenMsg);
            // CarlifeLog::d("eanserver::ean write msg data2 writedLen:%d lenMsg:%d", writedLen,
            // lenMsg);
            if (writedLen > 0) {
                lenMsg = lenMsg - writedLen;
                if (lenMsg > 0) {
                    strncpy(msg, msg + writedLen, lenMsg);
                    memset(msg + lenMsg, 0, writedLen);
                }
            } else {
                CarlifeLog::d("eanserver::ean write msg2 error writedLen:%d, errno:%d %s",
                     writedLen, errno, strerror(errno));
                pthread_mutex_unlock(&mEanWriteMutex);
                return -1;
            }
        }
    }
    pthread_mutex_unlock(&mEanWriteMutex);
    return lenHead + lenMsg;
}

void* thread_socket_read(void* argc) {
    int socketId = static_cast<int>(*(reinterpret_cast<int*>(argc)));

    if (ConnectServerManager::getInstance()->createSocketServer(socketId)) {
        CarlifeLog::d("eanserver::createSocketServer-%d create successfully!", socketId);
    } else {
        CarlifeLog::d("eanserver::createSocketServer-%d create failed!", socketId);
        return NULL;
    }

    pthread_barrier_wait(&b);

    // Init msg head.
    char head[LEN_OF_MSG_HEAD] = {0};
    char* msg = NULL;
    intTochars(socketId, head);
    int lenMsgHead = -1;
    int lenMsgData = -1;
    int lenMsg = -1;
    int msgType = -1;
    gStopReadSocket = false;

    while (!gStopReadSocket) {
        if (gStopReadSocket) {
            CarlifeLog::d("eanserver::socket-%d is disconnected when read data.", socketId);
            return NULL;
        }

        msg = new char[MSG_VIDEO_HEAD_SIZE_BYTE];
        msgType = -1;
        if (NULL == msg) {
            CarlifeLog::d("eanserver::socket-%d new msg faild.", socketId);
            return NULL;
        }

        if (socketId == MSG_CHANNEL_ID_AUDIO || socketId == MSG_CHANNEL_ID_TTS) {
            // this two sockets no need read
            usleep(500 * 1000);
            continue;
        }

        memset(msg, 0, MSG_VIDEO_HEAD_SIZE_BYTE);
        if ((socketId == MSG_CHANNEL_ID_CMD) || (socketId == MSG_CHANNEL_ID_TOUCH)) {
            if (false == ConnectServerManager::getInstance()->readData(
                        socketId, reinterpret_cast<u8*>(msg), MSG_CMD_HEAD_SIZE_BYTE)) {
                delete[] msg;
                msg = NULL;
                gStopReadSocket = true;
                CarlifeLog::d("eanserver::socket-%d read head err.", socketId);
                continue;
            }
            lenMsgHead = MSG_CMD_HEAD_SIZE_BYTE;
            lenMsgData = charsToShort(msg[0], msg[1]);
            msgType = charsToInt(msg[4], msg[5], msg[6], msg[7]);
            // CarlifeLog::d("eanserver::socket-%d read head %d %d %d %d %d %d %d %d msgType[%d]",
            //       socketId, msg[0], msg[1], msg[2], msg[3], msg[4], msg[5],
            //       msg[6], msg[7], msgType);

        } else {
            if (false == ConnectServerManager::getInstance()->readData(
                        socketId, reinterpret_cast<u8*>(msg), MSG_VIDEO_HEAD_SIZE_BYTE)) {
                delete[] msg;
                msg = NULL;
                gStopReadSocket = true;
                CarlifeLog::d("eanserver::socket-%d read head err.", socketId);
                continue;
            }
            lenMsgHead = MSG_VIDEO_HEAD_SIZE_BYTE;
            lenMsgData = charsToInt(msg[0], msg[1], msg[2], msg[3]);
        }

        // CarlifeLog::d("eanserver::socketId:%d lenMsgHead:%d lenMsgData:%d",
        //       socketId, lenMsgHead, lenMsgData);
        intTochars(lenMsgHead + lenMsgData, head + EAP_MSG_LEN_OFFSET);

        lenMsg = lenMsgHead + lenMsgData;

        if (MSG_VIDEO_HEAD_SIZE_BYTE < lenMsg) {
            char *tmpMsg = new char[MSG_VIDEO_HEAD_SIZE_BYTE];
            if (NULL == tmpMsg) {
                CarlifeLog::d("eanserver::socket-%d new tmpMsg faild.", socketId);
                delete[] msg;
                msg = NULL;
                return NULL;
            }

            memcpy(tmpMsg, msg, MSG_VIDEO_HEAD_SIZE_BYTE);
            delete[] msg;
            msg = new char[lenMsg];
            memset(msg, 0, lenMsg);
            memcpy(msg, tmpMsg, MSG_VIDEO_HEAD_SIZE_BYTE);
            delete[] tmpMsg;
            tmpMsg = NULL;
        }

        if (false == ConnectServerManager::getInstance()->readData(
                    socketId, reinterpret_cast<u8*>(msg + lenMsgHead), lenMsgData)) {
            delete[] msg;
            msg = NULL;
            gStopReadSocket = true;
            CarlifeLog::d("eanserver::socket-%d read data err.", socketId);
            return NULL;
        }

        if (eanDataWrite(head, LEN_OF_MSG_HEAD, msg, lenMsg) < 0) {
            if (msgType == MSG_CMD_HU_PROTOCOL_VERSION) {
                CarlifeLog::d("eanserver::socket-%d eanDataWrite err is MSG_CMD_HU_PROTOCOL_VERSION "
                    "ignore ",
                    socketId);
            } else {
                gStopReadSocket = true;
                CarlifeLog::d("eanserver::socket-%d eanDataWrite err.", socketId);
                delete[] msg;
                msg = NULL;
                return NULL;
            }
        } else {
            if (!ProtocolNegotiationStarted) {
                ProtocolNegotiationStarted = true;
            }
        }

        // CarlifeLog::d("eanserver::eanDataWrite finish");
        delete[] msg;
        msg = NULL;
    }
    return NULL;
}

void createSocketServer() {
    pthread_barrier_init(&b, NULL, TOTAL_SOCKET_SERVER_COUNT + 1);

    int cmdId = MSG_CHANNEL_ID_CMD;
    pthread_create(&id_g_cmd_server, NULL, thread_socket_read, &cmdId);

    int videoId = MSG_CHANNEL_ID_VIDEO;
    pthread_create(&id_g_video_server, NULL, thread_socket_read, &videoId);

    int mediaId = MSG_CHANNEL_ID_AUDIO;
    pthread_create(&id_g_media_server, NULL, thread_socket_read, &mediaId);

    int ttsId = MSG_CHANNEL_ID_TTS;
    pthread_create(&id_g_tts_server, NULL, thread_socket_read, &ttsId);

    int vrId = MSG_CHANNEL_ID_VR;
    pthread_create(&id_g_vr_server, NULL, thread_socket_read, &vrId);

    int touchId = MSG_CHANNEL_ID_TOUCH;
    pthread_create(&id_g_touch_server, NULL, thread_socket_read, &touchId);

    property_set(PROPERTY_NAME_EAP_SERVER_START, "1");
    CarlifeLog::d("eanserver::PROPERTY_NAME_EAP_SERVER_START set to 1");
    pthread_barrier_wait(&b);
    pthread_barrier_destroy(&b);
}

bool intTochars(int data, char* target) {
    if ((NULL == target) || (sizeof(target) < sizeof(int))) {
        return false;
    }

    target[0] = ((data >> 24) & 0xFF);
    target[1] = ((data >> 16) & 0xFF);
    target[2] = ((data >> 8)  & 0xFF);
    target[3] = ((data >> 0)  & 0xFF);

    return true;
}

int charsToInt(char data1, char data2, char data3, char data4) {
    int a = 0;
    a |= ((data1 << 24) & 0xFF000000);
    a |= ((data2 << 16) & 0xFF0000);
    a |= ((data3 << 8)  & 0xFF00);
    a |= ((data4 << 0)  & 0xFF);

    return a;
}

int charsToShort(char data1, char data2) {
    int a = 0;
    a |= ((data1 << 8)  & 0xFF00);
    a |= ((data2 << 0)  & 0xFF);

    return a;
}

void writeDataToSocket(char* carlifeData, int typeMsg, int lenMsg) {
    if (NULL == carlifeData) {
        CarlifeLog::d("eanserver::writeDataToSocket null point.");
        return;
    }

    // CarlifeLog::d("eanserver::write data to socket typeMsg:%d lenMsg:%d", typeMsg, lenMsg);

    bool ret = ConnectServerManager::getInstance()->writeData
            (typeMsg, reinterpret_cast<u8*>(carlifeData + LEN_OF_MSG_HEAD), lenMsg);

    if (!ret) {
        CarlifeLog::d("eanserver::write data to socket typeMsg:%d failed", typeMsg);
    }
}

static int carlifeDataIndex = 0;
static int flag = 0;
static int typeMsg = -1;
static int lenMsg = -1;
static char *carlifeData = NULL;

bool analyzeData(char* eanData, int dataLen) {
    // CarlifeLog::d("eanserver::Enter analyzeData");
    if ((NULL == eanData) || (NULL == carlifeData)) {
        CarlifeLog::d("eanserver::analyzeData null point.");
        return false;
    }

    int dataLength = 0;
    memcpy((carlifeData + carlifeDataIndex), eanData, dataLen);

    carlifeDataIndex += dataLen;

    while (true) {
        if (0 == flag) {
            if (carlifeDataIndex >= LEN_OF_MSG_HEAD) {
                typeMsg = charsToInt(carlifeData[0], carlifeData[1],
                                   carlifeData[2], carlifeData[3]);
                lenMsg  = charsToInt(carlifeData[4], carlifeData[5],
                                   carlifeData[6], carlifeData[7]);

                // CarlifeLog::d("eanserver::There is msg head typeMsg = %d lenMsg = %d",
                //     typeMsg, lenMsg);

                if (lenMsg <= 0) {
                    // CarlifeLog::d("eanserver::lenMsg is [%d] continue",lenMsg);
                    continue;
                }

                dataLength = lenMsg + LEN_OF_MSG_HEAD + EAN_BULK_BUFFER_SIZE + 1;

                if (dataLength > CLIFE_DATA_BUFFER_SIZE) {
                    if (dataLength > CLIFE_DATA_BUFFER_MAX_SIZE) {
                        CarlifeLog::d("eanserver::data is wrong");
                        return false;
                    }

                    char *clifeDataBak = new char[carlifeDataIndex];
                    memset(clifeDataBak, 0, carlifeDataIndex);
                    memcpy(clifeDataBak, carlifeData, carlifeDataIndex);
                    delete[] carlifeData;
                    carlifeData = new char[dataLength];
                    memset(carlifeData, 0, dataLength);
                    memcpy(carlifeData, clifeDataBak, carlifeDataIndex);
                    delete[] clifeDataBak;
                    clifeDataBak = NULL;
                }
                flag = 1;
            } else {
                break;
            }
        }
        if (1 == flag) {
            if ((carlifeDataIndex - LEN_OF_MSG_HEAD) >= lenMsg) {
                int len = 0;
                writeDataToSocket(carlifeData, typeMsg, lenMsg);
                len = carlifeDataIndex - LEN_OF_MSG_HEAD - lenMsg;
                if (0 == len) {
                    // CarlifeLog::d("eanserver::There is no data in carlifeData.");
                    memset(carlifeData, 0, CLIFE_DATA_BUFFER_SIZE);
                } else {
                    memcpy(carlifeData, (carlifeData + LEN_OF_MSG_HEAD + lenMsg), len);
                }
                carlifeDataIndex = len;
                flag = 0;
            } else {
                break;
            }
        }
        // CarlifeLog::d("eanserver::analyzeData 02 flag = %d", flag);
    }

    return true;
}

void* thread_read_driver_data(void* argc) {
    UNUSED(argc);
    int READ_TIMEOUT = 10;
    int ret = -1;
    fd_set fds;
    struct timeval timeout;
    timeout.tv_sec = READ_TIMEOUT;
    timeout.tv_usec = 0;

    char eanData[EAN_BULK_BUFFER_SIZE] = {0};
    carlifeData = new char[CLIFE_DATA_BUFFER_MAX_SIZE];
    int eanDataLen = 0;
    memset(eanData, 0, sizeof(eanData));
    memset(carlifeData, 0, CLIFE_DATA_BUFFER_MAX_SIZE);

    gStopReadDriverData = false;

    while (!gStopReadDriverData) {
        timeout.tv_sec = READ_TIMEOUT;
        FD_ZERO(&fds);
        FD_SET(fdEan, &fds);

        if (gStopReadDriverData) {
            CarlifeLog::d("eanserver::thread read driver data was stopped.");
            return NULL;
        }

        if (!ProtocolNegotiationStarted) {
            usleep(200 * 1000);
            continue;
        }

        memset(eanData, 0, sizeof(eanData));

        ret = select(fdEan + 1, &fds, NULL, NULL, NULL);
        if (ret < 0) {
            CarlifeLog::d("eanserver::eant device, select error!!!!!!!!!!!!!!!\n");
            break;
        } else if (ret == 0) {
            CarlifeLog::d("eanserver::eant device, select timeout(no message)--continue "
                "select!!!!!!!!!");
        } else if (ret > 0 && FD_ISSET(fdEan, &fds)) {
            // CarlifeLog::d("eanserver::start read");
            eanDataLen = read(fdEan, reinterpret_cast<char*>(eanData), EAN_BULK_BUFFER_SIZE);
            // CarlifeLog::d("eanserver::read eanDataLen [%d]", eanDataLen);

            if (eanDataLen < 0) {
                CarlifeLog::d("eanserver::thread_read_driver_data read ean port:%s failed fdEan:%d,errno:%d %s",
                      CARLIFE_EAN_BULK_EP, fdEan, errno, strerror(errno));
                gStopReadDriverData = true;
            } else if (eanDataLen == 0) {
                continue;
            }

            if (!gStopReadDriverData) {
                if (false == analyzeData(eanData, eanDataLen)) {
                    gStopReadDriverData = true;
                    CarlifeLog::d("eanserver::read thread analyzeData faild.");
            }
            }
        }
    }
    return NULL;
}

int main(int argc, char** argv) {
    UNUSED(argc);
    UNUSED(argv);

    CarlifeLog::d("eanserver::enter CarlifeEanServer main");
    pthread_mutex_init(&mEanWriteMutex, NULL);
    while (true) {
        char prop[PROPERTY_VALUE_MAX] = {0};
        property_get(PROPERTY_NAME_LAUNCH_APP_START, prop, "0");
        int startRun = atoi(prop);
        if (!startRun) {
            usleep(100 * 1000);
            // CarlifeLog::d("eanserver::startRun is [%d] continue", startRun);
            continue;
        }

        CarlifeLog::d("eanserver::startRun is [%d]", startRun);

        fdEan = open(CARLIFE_EAN_BULK_EP, O_RDWR);
        CarlifeLog::d("eanserver::fdEan %d", fdEan);
        if (fdEan < 0) {
            CarlifeLog::d("eanserver::Open ean port %s failed,main function while continue\n",
                CARLIFE_EAN_BULK_EP);
            property_set(PROPERTY_NAME_LAUNCH_APP_START, "0");
            startRun = 0;
            continue;
        } else {
            CarlifeLog::d("eanserver::Open ean port %s success%d \n",
                CARLIFE_EAN_BULK_EP, fdEan);
        }

        struct pollfd key_pollfd;
        memset(&key_pollfd, 0, sizeof(struct pollfd));
        key_pollfd.fd = fdEan;
        key_pollfd.events = POLLIN;

        int waitPollEventsCount = MAX_WAIT_POLL_EVENTS_COUNT;
        bool gotPollEvents = false;
        CarlifeLog::d("eanserver::start poll");
        while (waitPollEventsCount > 0) {
            int ret = poll(&key_pollfd, 1, 1000);
            CarlifeLog::d("eanserver::ret[%d]", ret);
            if (ret < 0) {
                CarlifeLog::d("eanserver::ret error is [%d] break", ret);
                break;
            } else if (ret == 0) {
                CarlifeLog::d("eanserver::ret == 0 set gotPollEvents to true\n");
                gotPollEvents = true;
                break;
            } else if (ret > 0) {
                if (POLLIN & key_pollfd.revents) {
                    CarlifeLog::d("eanserver::POLLIN\n");
                    gotPollEvents = true;
                    break;
                }
            }
            usleep(SLEEP_TIME);
            --waitPollEventsCount;
        }

        if (gotPollEvents) {
            CarlifeLog::d("eanserver::gotPollEvents is true");
        } else {
            CarlifeLog::d("eanserver::gotPollEvents is false,main function while continue");
            property_set(PROPERTY_NAME_LAUNCH_APP_START, "0");
            startRun = 0;
            close(fdEan);
            continue;
        }

        // Create 6 sockets server.
        CarlifeLog::d("eanserver::createSocketServer start!");
        createSocketServer();
        CarlifeLog::d("eanserver::createSocketServer end!");

        pthread_create(&id_read_driver_data, NULL, thread_read_driver_data, NULL);
        CarlifeLog::d("eanserver::create eap data read thread end!");

        CarlifeLog::d("eanserver::start waiting thread finished in main function...");
        pthread_join(id_g_cmd_server, NULL);
        pthread_join(id_g_video_server, NULL);
        pthread_join(id_g_media_server, NULL);
        pthread_join(id_g_tts_server, NULL);
        pthread_join(id_g_vr_server, NULL);
        pthread_join(id_g_touch_server, NULL);
        pthread_join(id_read_driver_data, NULL);
        try {
            ConnectServerManager::getInstance()->disconnect();
        } catch (std::bad_alloc) {
            CarlifeLog::e("eanserver::CarlifeEanServer main catch bad_alloc exception!");
        }
        CarlifeLog::d("eanserver::all thread finished in main function...");

        property_set(PROPERTY_NAME_LAUNCH_APP_START, "0");
        property_set(PROPERTY_NAME_EAP_SERVER_START, "0");
        carlifeDataIndex = 0;
        flag = 0;
        typeMsg = -1;
        lenMsg = -1;
        delete[] carlifeData;
        carlifeData = NULL;
        gStopReadDriverData = false;
        gStopReadSocket = false;
        ProtocolNegotiationStarted = false;
        close(fdEan);
        fdEan = -1;
    }

    pthread_mutex_destroy(&mEanWriteMutex);
    CarlifeLog::d("eanserver::exit CarlifeEanServer main");
    return 0;
}
