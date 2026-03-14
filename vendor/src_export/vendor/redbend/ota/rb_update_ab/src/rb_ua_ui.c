/*
 *******************************************************************************
 * Copyright (c) 1999-2020 Redbend. All Rights Reserved.
 *******************************************************************************
 */
#define _GNU_SOURCE
#include <stdarg.h>
#include <stdio.h>
#include <stdlib.h>
#include <fcntl.h>
#include <limits.h>
#include <RB_UaApi.h>

#include "common.h"

#ifdef AB_UPDATE_LIB
#include "rb_ab_update_callbacks.h"
#endif

#include <sys/types.h>
#include <unistd.h>

#define MAX_LEN 256 // The maximum of ui_print
#define UNUSED __attribute__((__unused__))

#ifdef ANDROID_UI_RECOVERY
static int ui_fd = -1;

#define DPRINTF(ui_fd, fmt, ...)                                                                                                           \
    do                                                                                                                                     \
    {                                                                                                                                      \
        char _buf[MAX_LEN];                                                                                                                \
        int len = snprintf(_buf, MAX_LEN, fmt, ##__VA_ARGS__);                                                                             \
        write(ui_fd, _buf, len);                                                                                                           \
    } while (0)

// updater binary reports it's progress to recovery by using a pipe
// we can use the same pipe to reports our status to recovery in the same way,
// thus we need to find the pipe fd which is passed to updater which should be our parent.
static int get_ui_pipe_fd(void)
{
    FILE *fp = NULL;
    char cmdline[PATH_MAX] = {
        0,
    };
    char *tmp, buf[PATH_MAX] = {
                   0,
               };
    int rc, i = 0, t = 0;

    snprintf(cmdline, sizeof(cmdline), "/proc/%d/cmdline", getppid());
    fp = fopen(cmdline, "r");
    if (!fp)
        return fileno(stderr);

    rc = fread(buf, 1, sizeof(buf), fp);
    fclose(fp);
    if (rc < 0)
        return fileno(stderr);

    tmp = buf;
    while (i < rc && t < 2)
    {
        if (!*tmp)
            t++;
        tmp++;
        i++;
    }

    if (i < rc && t == 2)
        return atoi(tmp);
    else
        return fileno(stderr);
}
#endif

void RB_Ua_UiInit(UNUSED int show_text)
{
#ifdef ANDROID_UI
    ui_init();
    ui_set_background(BACKGROUND_ICON_INSTALLING);
    ui_show_text(show_text); // Enable text on screen
    ui_reset_progress();
    ui_show_progress(1, 0);
    printf("RB Update Agent using internal UI\n");
#elif defined(ANDROID_UI_RECOVERY)
    if (ui_fd == -1)
        ui_fd = get_ui_pipe_fd();

    DPRINTF(ui_fd, "progress %f %d\n", 1.0, 0);
    printf("RB Update Agent using recovery UI\n");
#else
    printf("UI init\n");
    printf("RB Update Agent running without UI\n");
#endif
}

void RB_Ua_UiExit(void)
{
#ifdef ANDROID_UI
    ui_exit();
#elif defined(ANDROID_UI_RECOVERY)
    if (ui_fd != -1)
    {
        close(ui_fd);
        ui_fd = -1;
    }
#else
    printf("UI Exit\n");
#endif
}

void RB_Ua_UiPrint(const char *fmt, ...)
{
    va_list arg_list;
#if defined(ANDROID_UI) || defined(ANDROID_UI_RECOVERY)
    static char buf[MAX_LEN];

    va_start(arg_list, fmt);
    vsnprintf(buf, MAX_LEN, fmt, arg_list);
    va_end(arg_list);

#ifdef ANDROID_UI
    ui_print("%s", buf);
#elif defined(AB_UPDATE_LIB)
    update_engine_log("%s", buf);
#else
    DPRINTF(ui_fd, "ui_print %s\n", buf);
    DPRINTF(ui_fd, "%s", "ui_print\n");
#endif
#else
    va_start(arg_list, fmt);
    vprintf(fmt, arg_list);
    va_end(arg_list);
#endif
}

void RB_Ua_UiProgress(int progress)
{
#ifdef ANDROID_UI
    ui_set_progress((float)(progress) / 100);
#elif defined(ANDROID_UI_RECOVERY)
    DPRINTF(ui_fd, "set_progress %f\n", (float)(progress) / 100);
#elif defined(AB_UPDATE_LIB)
    update_engine_set_progress((double)(progress) / 100);
#else
    printf("UI Progress: %d%%\n", progress);
#endif
}
