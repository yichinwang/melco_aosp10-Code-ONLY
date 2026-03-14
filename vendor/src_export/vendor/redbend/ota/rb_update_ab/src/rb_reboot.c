/*
 *******************************************************************************
 * Copyright (c) 1999-2020 Redbend. All Rights Reserved.
 *******************************************************************************
 */

#include <sys/cdefs.h>
#include <stddef.h>

#ifndef AB_UPDATE_LIB
#include "RB_UaApi.h"
#ifdef ANDROID
#include "cutils/android_reboot.h"
#include "cutils/properties.h"
#endif
#ifdef QNX
#include <sys/shutdown.h>
#endif
#endif // sysMapFile

void RB_Ua_Reboot(__attribute__((__unused__)) int is_wipe)
{
#ifndef AB_UPDATE_LIB
#ifdef ANDROID
    android_reboot(ANDROID_RB_RESTART, 0, 0);

#ifdef ANDROID_RB_PROPERTY
    // if android_reboot failed we try to reboot using sys.powerctl
    property_set(ANDROID_RB_PROPERTY, "reboot,");
#endif

#endif
#ifdef QNX
    shutdown_system(SHUTDOWN_REBOOT, FLAG_FAST);
    exit(0);
#endif
#endif // AB_UPDATE_LIB
    return;
}
