/*
 *******************************************************************************
 * Copyright (c) 1999-2020 Redbend. All Rights Reserved.
 *******************************************************************************
 */

#define _XOPEN_SOURCE 500
#include <unistd.h>
#include <sys/types.h>
#include <sys/stat.h>
#include <fcntl.h>
#include <errno.h>
#include <stdio.h>
#include <string.h>
#include <stdlib.h>

#include <RB_UaCustomApi.h>
#include <RB_UaApi.h>

#define LOG_PREFIX "RB GetDelta: "
#include <ua_log_api.h>

/* Updates can be in files (STD) or uncrypted in a block device */
typedef enum
{
    DELTA_TYPE_NONE = -1,
    DELTA_TYPE_STD,
    DELTA_TYPE_UNCRYPT,
} delta_type_t;

typedef struct
{
    delta_type_t type;
    unsigned long long delta_size;
    union
    {
        int iHandle;
        void *pHandle;
    };
} delta_handle_t;

long RB_UaGetDelta64(void *inHandle, unsigned char *outBuffer, unsigned long long inOffset, unsigned long inSize)
{
    delta_handle_t *deltaHandle = (delta_handle_t *)inHandle;
    int fd;
    ssize_t res = 0;
    unsigned long tot = 0;

    if (!deltaHandle)
        return -1;

#if defined(__linux__) || defined(__ANDROID__)
    if (deltaHandle->type == DELTA_TYPE_UNCRYPT)
        return RB_UaGetUncryptedDelta64(deltaHandle->pHandle, outBuffer, inOffset, inSize);
#endif

    fd = deltaHandle->iHandle;
    do
    {
        res = pread(fd, outBuffer + tot, inSize - tot, inOffset + tot);
        tot += res;
        if (res == -1)
        {
            UA_LOG(LOG_LEVEL_VERBOSE, "Error while reading delta %s (err %d)\n", strerror(errno), errno);
            break;
        }
    } while (res && tot < inSize);

    return res < 0 ? -1 : 0;
}
long RB_UaGetDelta(void *inHandle, unsigned char *outBuffer, unsigned long inOffset, unsigned long inSize)
{
    return RB_UaGetDelta64(inHandle, outBuffer, (unsigned long long)inOffset, inSize);
}

void *RB_UaOpenDelta(char *inDeltaPath)
{
    delta_handle_t *deltaHandle;
    struct stat st;

    if (!inDeltaPath)
    {
        return NULL;
    }

    deltaHandle = malloc(sizeof(delta_handle_t));
    if (!deltaHandle)
    {
        return NULL;
    }

    deltaHandle->type = DELTA_TYPE_NONE;

    if (*inDeltaPath == '@')
    {
#if defined(__linux__) || defined(__ANDROID__)
        deltaHandle->pHandle = RB_UaOpenUncryptedDelta(inDeltaPath);
        if (!deltaHandle->pHandle)
            goto End;
        deltaHandle->type = DELTA_TYPE_UNCRYPT;
        RB_UaGetUncryptedDeltaSize64(deltaHandle->pHandle, &deltaHandle->delta_size);
#endif
    }
    else
    {
        if (RB_UaMountPath(inDeltaPath) < 0)
        {
            UA_LOG(LOG_LEVEL_VERBOSE, "Unable to mount delta path\n");
            goto End;
        }

        if (stat(inDeltaPath, &st))
        {
            UA_LOG(LOG_LEVEL_VERBOSE, "Unable to access delta path\n");
            goto End;
        }

        if (S_ISDIR(st.st_mode))
        {
            UA_LOG(LOG_LEVEL_VERBOSE, "Delta path is a directory\n");
            goto End;
        }

        int fd = open(inDeltaPath, O_RDONLY);
        if (fd < 0)
            goto End;

        deltaHandle->type = DELTA_TYPE_STD;
        deltaHandle->iHandle = fd;
        deltaHandle->delta_size = st.st_size;
    }

End:
    if (deltaHandle->type == DELTA_TYPE_NONE)
    {
        free(deltaHandle);
        deltaHandle = NULL;
    }

    return (void *)deltaHandle;
}

void RB_UaCloseDelta(void *inHandle)
{
    delta_handle_t *deltaHandle = (delta_handle_t *)inHandle;
    if (!deltaHandle)
        return;
    if (deltaHandle->type == DELTA_TYPE_UNCRYPT)
    {
#if defined(__linux__) || defined(__ANDROID__)
        RB_UaCloseUncryptedDelta(deltaHandle->pHandle);
#endif
    }
    else
        close(deltaHandle->iHandle);
    free(deltaHandle);
}

long RB_UaGetDeltaSize64(void *inHandle, unsigned long long *outSize)
{
    delta_handle_t *deltaHandle = (delta_handle_t *)inHandle;

    if (!deltaHandle || !outSize)
        return -1;
    *outSize = deltaHandle->delta_size;
    return 0;
}
