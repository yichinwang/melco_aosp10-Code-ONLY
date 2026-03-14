/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <cutils/sockets.h>
#include <stdio.h>

extern "C" int socket_local_client(const char* name, int namespaceId, int type)
{
    printf("socket_local_client\n");
    return INVALID_SOCKET;
}
