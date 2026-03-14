/*====*====*====*====*====*====*====*====*====*====*====*====*====*====*====*
  Copyright (c) 2018 Qualcomm Technologies, Inc.
  All Rights Reserved.
  Confidential and Proprietary - Qualcomm Technologies, Inc.

  Virtual Diag Configuration Parser

  GENERAL DESCRIPTION

  Implementation of parsing virtual diag configuration

*====*====*====*====*====*====*====*====*====*====*====*====*====*====*====*/

/*===========================================================================

  EDIT HISTORY FOR MODULE

  $Header:

  when       who    what, where, why
  --------   ---    ----------------------------------------------------------
  06/04/18   ztu    Created

===========================================================================*/

#include <errno.h>
#include <stdio.h>
#include <stdlib.h>
#include <unistd.h>
#include <string.h>
#include <endian.h>
#ifdef USE_GLIB
#include <glib.h>
#endif
#ifdef ANDROID
#include <cutils/properties.h>
#endif
#include <sys/types.h>
#include <sys/stat.h>
#include <fcntl.h>

#include "comdef.h"
#include "virt_diag.h"

#define CONFIG_FILE_PATH    "etc/virt_diag.conf"
#define CONFIG_GROUP_NAME   "General"
#define CONFIG_SERVER_IP    "ServerIP"
#define CONFIG_PORT_NUMBER  "PortNumber"

#define SERVER_IP_DEFAULT   "192.168.1.1"
#define PORT_NUMBER_DEFAULT 5555

#define VMID_PATH           "/proc/device-tree/soc/qcom,hab/vmid"
#define VMID_DEFAULT        0xFF

#ifdef USE_GLIB
static GKeyFile *g_keyfile = NULL;
#endif
static const char *server_ip_default = SERVER_IP_DEFAULT;

#ifdef USE_GLIB
static GKeyFile *load_config_file(void)
{
    GKeyFile *keyfile = NULL;
    GError *error = NULL;

    keyfile = g_key_file_new();

    if (!g_key_file_load_from_file(keyfile, CONFIG_FILE_PATH, 0, &error)) {
        VDIAG_LOGE("diag: unable to load %s: %s\n", CONFIG_FILE_PATH,
                error->message);
        g_clear_error(&error);

        g_key_file_free(keyfile);
        keyfile = NULL;
    }

    return keyfile;
}
#endif

const char *config_get_server_ip(void)
{
#if defined(ANDROID)
    static char server_ip[PROPERTY_VALUE_MAX];

    property_get("vendor.virtdiag.server_ip", server_ip, server_ip_default);

    return server_ip;
#elif defined(USE_GLIB)
    char *server_ip = NULL;
    GError *error = NULL;

    if (!g_keyfile) {
        g_keyfile = load_config_file();
        if (!g_keyfile)
            goto err_out;
    }

    server_ip = g_key_file_get_string(g_keyfile, CONFIG_GROUP_NAME,
            CONFIG_SERVER_IP, &error);
    if (!server_ip) {
        VDIAG_LOGE("diag: unable to get %s: %s\n", CONFIG_SERVER_IP,
                error->message);
        g_clear_error(&error);
        goto err_out;
    } else {
        VDIAG_LOGD("diag: get %s (%s)\n", CONFIG_SERVER_IP, server_ip);
        return server_ip;
    }

err_out:
    VDIAG_LOGD("diag: use default %s (%s)\n", CONFIG_SERVER_IP,
            server_ip_default);
    return server_ip_default;
#endif
}

int config_get_port_number(void)
{
#if defined(ANDROID)
    return property_get_int32("vendor.virtdiag.port_number",
            PORT_NUMBER_DEFAULT);
#elif defined(USE_GLIB)
    GError *error = NULL;
    int port_num = 0;

    if (!g_keyfile) {
        g_keyfile = load_config_file();
        if (!g_keyfile)
            goto err_out;
    }

    port_num = g_key_file_get_integer(g_keyfile, CONFIG_GROUP_NAME,
            CONFIG_PORT_NUMBER, &error);
    if (!port_num) {
        VDIAG_LOGE("diag: unable to get %s: %s\n", CONFIG_PORT_NUMBER,
                error->message);
        g_clear_error(&error);
        goto err_out;
    } else {
        VDIAG_LOGD("diag: get %s (%d)\n", CONFIG_PORT_NUMBER, port_num);
        return port_num;
    }

err_out:
    VDIAG_LOGD("diag: use default %s (%d)\n", CONFIG_PORT_NUMBER,
            PORT_NUMBER_DEFAULT);
    return PORT_NUMBER_DEFAULT;
#endif
}

int config_get_vmid(void)
{
    int fd = 0;
    int tmp = 0;
    int ret = 0;
    int vmid = VMID_DEFAULT;

    fd = open(VMID_PATH, O_RDONLY);
    if (fd > 0) {
        ret = read(fd, (char *)&tmp, sizeof(tmp));
        if (ret < 0) {
            VDIAG_LOGE("diag: failed to read %s, errno(%d)\n", VMID_PATH,
                    errno);
        } else {
            vmid = be32toh(tmp);
        }
        close(fd);
    } else {
        VDIAG_LOGE("diag: failed to open %s, errno(%d)\n", VMID_PATH, errno);
        VDIAG_LOGD("diag: use default vmid (%d)\n", VMID_DEFAULT);
    }

    return vmid;
}
