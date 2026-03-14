/*
 *******************************************************************************
 * Copyright (c) 1999-2020 Redbend. All Rights Reserved.
 *******************************************************************************
 */
#include "custom_ops.h"
#include "RB_UaCustomApi.h" // Needed in order to use API in custom operations

#include <string.h> // for memset
#include <time.h>   //for nanosleep
#ifndef NULL
#define NULL ((void *)0)
#endif

static int PrintFirstBytes(void *rb_ua_ctx, unsigned int data_size);

static int HelloWorldFunc(UNUSED const char *part_name, UNUSED const char *part_path, UNUSED CustomOpAction_t action, UNUSED int argc,
                          UNUSED char *const argv[], UNUSED void *rb_ua_ctx)
{
#define DATA_BUF_SIZE (4)
#define STRING_BUF_SIZE ((DATA_BUF_SIZE << 2) + 1)
#define DATA_SIZE_TO_PRNT (32)

    unsigned int data_size;
    int i;
    int ret = 1;

    switch (action)
    {
    // The following operation will occur during the scout stage. No change to real
    // filesystem should occur at this stage.
    // If error is returned, the whole update will fail, and no change will occur.
    case RB_UA_ACTION_SCOUT:
        RB_UaLogPrint(rb_ua_ctx, "%s: Scouting hello world\n", __func__);
        return 0;

    // The following operation will occur during the update stage. This happens after all
    // the partitions were scouted and matched the source in the delta.
    // In the current implementation, exit the switch-case and perform the rest of the
    // function.
    case RB_UA_ACTION_UPDATE:
        RB_UaLogPrint(rb_ua_ctx, "%s: Hello partition %s!\n", __func__, part_name);
        RB_UaLogPrint(rb_ua_ctx, "%s: Operation name is %s\n", __func__, argv[0]);
        break;

    // Note: In the future, there might be more actions. 'default' section must
    // be provided
    default:
        RB_UaLogPrint(rb_ua_ctx, "Hello world! unknown operation %d\n", action);
        return 1;
    }

    // Print CO Arguments
    if (argc > 1)
    {
        RB_UaLogPrint(rb_ua_ctx, "%s: Operation args are :\n", __func__);
        for (i = 1; i < argc; i++)
            RB_UaLogPrint(rb_ua_ctx, "Arg %d > %s\n", i, argv[i]);
    }

    // Check if there is a data file attached. Return value of non-zero indicates
    // no data file is given
    if (RB_UaOpenData(rb_ua_ctx, NULL))
        goto end;

    // Get data file size
    if (RB_UaGetDataSize(rb_ua_ctx, &data_size))
    {
        RB_UaLogPrint(rb_ua_ctx, "%s: Data file attached , Failed to get size\n", __func__);
        goto end;
    }

    RB_UaLogPrint(rb_ua_ctx, "%s: Data file attached , Size is %lu Bytes\n", __func__, data_size);

    // Perform some operation on the data file. In this example, print its first
    // bytes to log
    ret = PrintFirstBytes(rb_ua_ctx, data_size);
end:
    // Close the data file
    // TODO: Currently RB_UaCloseData can be called even if open failed. Need to fix
    // it to return handle from open, and check its validity
    RB_UaCloseData(rb_ua_ctx);

    return ret;
}

static int ScoutFail(UNUSED const char *part_name, UNUSED const char *part_path, UNUSED CustomOpAction_t action, UNUSED int argc,
                     UNUSED char *const argv[], UNUSED void *rb_ua_ctx)
{
    switch (action)
    {
    // ScoutFail purpose is to fail the scout so return failure
    case RB_UA_ACTION_SCOUT:
        RB_UaLogPrint(rb_ua_ctx, "%s - Fail the scout\n", __func__);
        return 1;
        break;

    // This case should not happen, but return 0 because if someone used this
    // function he expect it to fail.
    case RB_UA_ACTION_UPDATE:
        RB_UaLogPrint(rb_ua_ctx, "%s - ScoutFail with update action ?\n", __func__);
        return 0;
        break;

    default:
        RB_UaLogPrint(rb_ua_ctx, "%s - unknown operation %d\n", __func__, action);
        return 0;
    }
    return 0;
}

static int UpdateFail(UNUSED const char *part_name, UNUSED const char *part_path, UNUSED CustomOpAction_t action, UNUSED int argc,
                      UNUSED char *const argv[], UNUSED void *rb_ua_ctx)
{
    switch (action)
    {
    // this func do nothing in the scout phase
    case RB_UA_ACTION_SCOUT:
        return 0;
        break;

    // UpdateFail purpose is to fail the update so return failure
    case RB_UA_ACTION_UPDATE:
        RB_UaLogPrint(rb_ua_ctx, "Custom Op - Fail the update\n");
        return 1;
        break;

    default:
        RB_UaLogPrint(rb_ua_ctx, "Custom Op - unknown operation %d\n", action);
        return 0;
    }
    return 0;
}

static int UpdateProgress(UNUSED const char *part_name, UNUSED const char *part_path, UNUSED CustomOpAction_t action, UNUSED int argc,
                          UNUSED char *const argv[], UNUSED void *rb_ua_ctx)
{
    int i;
    switch (action)
    {

    case RB_UA_ACTION_SCOUT:
        return 0;
        break;

    case RB_UA_ACTION_UPDATE:
        RB_UaLogPrint(rb_ua_ctx, "Custom Op - Report progress.\n");
        for (i = 1; i <= 100; i++)
        {
#if defined(__linux__) || defined(__QNX__)
            struct timespec req = {.tv_sec = 0, .tv_nsec = 100 * 1000000};

            nanosleep(&req, NULL);
#endif
            RB_UaSetProgress(rb_ua_ctx, i);
        }
        return 0;
        break;

    default:
        RB_UaLogPrint(rb_ua_ctx, "Custom Op - unknown operation %d\n", action);
        return 0;
    }
    return 0;
}

#if defined(__linux__) || defined(ANDROID)
int CreateAvbVerity(UNUSED const char *part_name, UNUSED const char *part_path, UNUSED CustomOpAction_t action, UNUSED int argc,
                    UNUSED char *const argv[], UNUSED void *rb_ua_ctx);
#endif

static RB_UaCustomOperation_t RB_UaCustomOperations[] = {{"HelloWorld", HelloWorldFunc},
                                                         {"ScoutFail", ScoutFail},
                                                         {"UpdateFail", UpdateFail},
                                                         {"UpdateProgress", UpdateProgress},
#if defined(__linux__) || defined(ANDROID)
                                                         {"CreateAvbVerity", CreateAvbVerity},
#endif

                                                         // Put here your functions, in the same format

                                                         // Must be last
                                                         {NULL, NULL}};

RB_UaCustomOperation_t *GetCustomOperations(void) { return RB_UaCustomOperations; }

// Convert 1Byte hex to 2 ascii chars (0xA3 => 0x60 'A' , 0x30 '3')
#define HEX2CHAR(x, hc, lc)                                                                                                                \
    do                                                                                                                                     \
    {                                                                                                                                      \
        char c;                                                                                                                            \
        c = ((x >> 4) & 0xF);                                                                                                              \
        if (c < 10)                                                                                                                        \
            hc = c + '0';                                                                                                                  \
        else                                                                                                                               \
            hc = c - 10 + 'A';                                                                                                             \
        c = x & 0xF;                                                                                                                       \
        if (c < 10)                                                                                                                        \
            lc = c + '0';                                                                                                                  \
        else                                                                                                                               \
            lc = c - 10 + 'A';                                                                                                             \
    } while (0)

static int PrintFirstBytes(void *rb_ua_ctx, unsigned int data_size)
{
    char strBuf[STRING_BUF_SIZE] = {
        0,
    };
    unsigned char dataBuf[DATA_BUF_SIZE] = {
        0,
    };
    unsigned long i, j;
    unsigned int offset = 0, bytes_to_read;

    // Print first data of the file
    RB_UaLogPrint(rb_ua_ctx, "%s: first %lu Bytes of the data file:\n", __func__, DATA_SIZE_TO_PRNT);

    // Trim the size to DATA_BUF_SIZE
    if (data_size > DATA_SIZE_TO_PRNT)
        data_size = DATA_SIZE_TO_PRNT;

    while (data_size)
    {
        // calc how many bytes to read from the data file
        if (data_size >= DATA_BUF_SIZE)
            bytes_to_read = DATA_BUF_SIZE;
        else
        {
            memset(dataBuf, 0, DATA_BUF_SIZE);
            bytes_to_read = data_size;
        }

        // read data from the file to dataBuf
        if (RB_UaGetData(rb_ua_ctx, offset, bytes_to_read, dataBuf) == -1)
            return -1;

        // advance the offset
        offset += bytes_to_read; /* parasoft-suppress BD-PB-VOVR */
        data_size -= bytes_to_read;

        // convert hex values in the file to ascii presentation
        for (j = 0, i = 0; i < DATA_BUF_SIZE; i++, j += 3)
        {
            HEX2CHAR(dataBuf[i], strBuf[j], strBuf[j + 1]);
            strBuf[j + 2] = ' ';
        }

        // put tab between the "hex" and the ascii
        strBuf[DATA_BUF_SIZE * 3] = '\t';

        // convert all non-ascii chars to '.' and add all
        // chars to the string
        for (j = (DATA_BUF_SIZE * 3), i = 0; i < DATA_BUF_SIZE; i++, j++)
        {
            if (dataBuf[i] < 32 || dataBuf[i] > 126)
                strBuf[j] = '.';
            else
                strBuf[j] = dataBuf[i];
        }
        strBuf[j] = '\0';

        RB_UaLogPrint(rb_ua_ctx, "%s\n", strBuf);
    }

    return 0;
}
