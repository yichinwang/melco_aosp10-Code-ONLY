/////////////////////////////////////////////////////////////////
/// Copyright (C) 2018-2018 ThunderSoft Co., Ltd.
/// All rights reserved.
/////////////////////////////////////////////////////////////////
/// @file     CarlifeLogdog.cpp
/// @brief
/// @details
/// @version 1.0
/// @author  hemingxuan
/// @date    2020-03-06
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2020-03-06               hemingxuan        Create.
/////////////////////////////////////////////////////////////////
#include "CarlifeLogdog.h"
#include <stdarg.h>
#include <stdio.h>
#include <stdlib.h>
#include <unistd.h>
#include <exception>

#include "LogdogCyclic.h"
#include "LogdogSerial.h"

#define MAX_BUFFER_SIZE 1024

#define TS_PRINT printf

#define FUNC_ID_SERVICE 1042
#define FUNC_ID_NATIVE_IAP_LIB 1043
#define FUNC_ID_NATIVE_CARPLAY_LIB 1044
#define FUNC_ID_CARPLAY_SERVICE 1045
#define FUNC_ID_IAP_SERVICE 1046

#define GENERAL_FUNC_ID 19000

static bool gLogdogInitFlag = false;

int getFuncIdByLogID(LOG_ID ID);
void logdog_init(LOG_ID id);
void logdog_deinit(LOG_ID id);

void carlife_print_log_e(LOG_ID ID, const char *format, ...) {
    va_list vas;
    va_start(vas, format);
    char *tmpPtr = reinterpret_cast<char *>(malloc(MAX_BUFFER_SIZE));

    if (tmpPtr != NULL) {
        vsnprintf(tmpPtr, MAX_BUFFER_SIZE, format, vas);
        int size = strlen(tmpPtr);
        carlife_print_log_print(ID, _LOG_LEVEL_ERROR, tmpPtr, size);
    }

    if (tmpPtr != NULL) {
        free(tmpPtr);
        tmpPtr = NULL;
    }

    va_end(vas);
}

void carlife_print_log_w(LOG_ID ID, const char *format, ...) {
    va_list vas;
    va_start(vas, format);
    char *tmpPtr = reinterpret_cast<char *>(malloc(MAX_BUFFER_SIZE));

    if (tmpPtr != NULL) {
        vsnprintf(tmpPtr, MAX_BUFFER_SIZE, format, vas);
        int size = strlen(tmpPtr);
        carlife_print_log_print(ID, _LOG_LEVEL_WARN, tmpPtr, size);
    }

    if (tmpPtr != NULL) {
        free(tmpPtr);
        tmpPtr = NULL;
    }

    va_end(vas);
}

void carlife_print_log_i(LOG_ID ID, const char *format, ...) {
    va_list vas;
    va_start(vas, format);
    char *tmpPtr = reinterpret_cast<char *>(malloc(MAX_BUFFER_SIZE));

    if (tmpPtr != NULL) {
        vsnprintf(tmpPtr, MAX_BUFFER_SIZE, format, vas);
        int size = strlen(tmpPtr);
        carlife_print_log_print(ID, _LOG_LEVEL_INFO, tmpPtr, size);
    }

    if (tmpPtr != NULL) {
        free(tmpPtr);
        tmpPtr = NULL;
    }

    va_end(vas);
}

void carlife_print_log_d(LOG_ID ID, const char *format, ...) {
    va_list vas;
    va_start(vas, format);
    char *tmpPtr = reinterpret_cast<char *>(malloc(MAX_BUFFER_SIZE));

    if (tmpPtr != NULL) {
        vsnprintf(tmpPtr, MAX_BUFFER_SIZE, format, vas);
        int size = strlen(tmpPtr);
        carlife_print_log_print(ID, _LOG_LEVEL_INFO, tmpPtr, size);
    }

    if (tmpPtr != NULL) {
        free(tmpPtr);
        tmpPtr = NULL;
    }

    va_end(vas);
}

void carlife_print_logdog(LOG_ID ID, int level, const char *format, va_list vas) {
    char *tmpPtr = reinterpret_cast<char *>(malloc(MAX_BUFFER_SIZE));
    if (tmpPtr != NULL) {
        vsnprintf(tmpPtr, MAX_BUFFER_SIZE, format, vas);
        int size = strlen(tmpPtr);
        carlife_print_log_print(ID, level, tmpPtr, size);
    }

    if (tmpPtr != NULL) {
        free(tmpPtr);
        tmpPtr = NULL;
    }
}

void carlife_print_log_print(LOG_ID ID, int level, char *buf, int size) {
    TS_PRINT("iap_print_log_print LOG_ID = %d, level = %d\n", ID, level);

    if (buf == nullptr || size <= 0) {
        TS_PRINT("iap_print_log_print paramter failed! \n");
        return;
    }

    if (!gLogdogInitFlag) {
        logdog_init(ID);
    }

    int typeID = getFuncIdByLogID(ID);
    try {
        int ret = mitsubishielectric::ahu::logdoglib::LogdogCyclic::getInstance(typeID).write(
            mitsubishielectric::ahu::logdoglib::LogdogCyclicData(GENERAL_FUNC_ID)
                .put(size, buf)
                .make(),
                level);
        TS_PRINT("iap_print_log_print ret = %d\n", ret);
    } catch (...) {
        TS_PRINT("iap_print_log_print exception!!!!! .\n");
        logdog_deinit(ID);
        gLogdogInitFlag = false;
    }
}

int getFuncIdByLogID(LOG_ID ID) {
    int type = FUNC_ID_NATIVE_IAP_LIB;

    if (ID == ID_IAPSERVICE) {
        type = FUNC_ID_IAP_SERVICE;
    } else if (ID == ID_IAPLIB) {
        type = FUNC_ID_NATIVE_IAP_LIB;
    } else {
        type = FUNC_ID_SERVICE;
    }

    return type;
}

void logdog_init(LOG_ID id) {
    int type = getFuncIdByLogID(id);
    try {
        int ret = mitsubishielectric::ahu::logdoglib::LogdogCyclic::getInstance(type).initialize();
        TS_PRINT("logdog_init ret = %d\n", ret);
        gLogdogInitFlag = true;
    } catch (...) {
        gLogdogInitFlag = false;
        TS_PRINT("logdog_init exception!!!!! .\n");
    }
}

void logdog_deinit(LOG_ID id) {
    int type = getFuncIdByLogID(id);
    try {
        int ret = mitsubishielectric::ahu::logdoglib::LogdogCyclic::getInstance(type).terminate();
        TS_PRINT("logdog_deinit LogdogCyclic.terminate() ret:%d", ret);
    } catch (...) {
        TS_PRINT("logdog_deinit exception!!!!! .\n");
    }
}
