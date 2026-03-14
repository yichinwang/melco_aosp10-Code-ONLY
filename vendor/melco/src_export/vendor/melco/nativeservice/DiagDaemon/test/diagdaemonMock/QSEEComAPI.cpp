/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "QSEEComAPI.h"

int QSEE_flag = 0;

int32_t QSEECom_start_app(QSEECom_handle** pHandle,
                          const char* string,
                          const char* string1,
                          const uint32_t size)
{
    if (QSEE_flag == 0) {
        return 0;
    }
    return -1;
}

int32_t QSEECom_shutdown_app(QSEECom_handle** pHandle) { return 0; }

int32_t QSEECOM_ALIGN(int32_t len) { return 0; }

int32_t QSEECom_send_cmd(QSEECom_handle* pHandle,
                         void* pVoid,
                         int32_t len,
                         void* pRsp,
                         int32_t len1)
{
    return 0;
}
