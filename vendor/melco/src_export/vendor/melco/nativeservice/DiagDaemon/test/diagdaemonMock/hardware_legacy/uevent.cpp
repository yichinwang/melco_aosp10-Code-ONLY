/*
 * Copyright (C) 2008 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

#include "TestFlags.h"
#include <hardware_legacy/uevent.h>

#include <iostream>
#include <poll.h>
#include <pthread.h>
#include <stdio.h>
#include <string.h>
#include <unistd.h>

#include <linux/netlink.h>
#include <sys/queue.h>
#include <sys/socket.h>
#include <sys/un.h>

LIST_HEAD(uevent_handler_head, uevent_handler) uevent_handler_list;
pthread_mutex_t uevent_handler_list_lock = PTHREAD_MUTEX_INITIALIZER;

struct uevent_handler {
    void (*handler)(void* data, const char* msg, int msg_len);
    void* handler_data;
    LIST_ENTRY(uevent_handler) list;
};

static int fd = -1;
static int uevent_success = 0;

/* Returns 0 on failure, 1 on success */
int uevent_init()
{
    if (!uevent_success) {
        uevent_success = 1;
        return 0;
    }
    uevent_success = 0;
    return 1;
}

int uevent_next_event(char* buffer, int buffer_length)
{
    if (!uevent_success) {
        uevent_success = 1;
        return 0;
    }
    uevent_success = 0;
    strcpy(buffer, "/devices/platform/soc/88c000.i2c/i2c-3/3-004b\0\0\0\0");
    return strlen(buffer);
}
