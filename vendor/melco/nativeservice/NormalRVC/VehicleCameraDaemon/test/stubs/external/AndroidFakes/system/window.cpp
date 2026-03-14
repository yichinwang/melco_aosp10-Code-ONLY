/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "window.h"

int32_t ANativeWindow_unlockAndPost(ANativeWindow* window) { return 0; }

int32_t ANativeWindow_lock(ANativeWindow* window,
                           ANativeWindow_Buffer* outBuffer,
                           ARect* inOutDirtyBounds)
{
    return 0;
}

void ANativeWindow_release(ANativeWindow* window) {}

void ANativeWindow_acquire(ANativeWindow* window) {}

int32_t ANativeWindow_setBuffersGeometry(ANativeWindow* window,
                                         int32_t width,
                                         int32_t height,
                                         int32_t format)
{
    return 0;
}
