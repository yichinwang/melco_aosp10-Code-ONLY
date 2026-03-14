/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <EGL/egl.h>

bool mockEglDisplayNoDisplay = true;
bool mockEglInitialize = true;
bool mockEglCreateWindowNoSurface = true;
bool mockEglCreateContextNoContext = true;
int mockEglMakeCurrentReturn = 1;

int mockTimesEglSwapBuffersCalled = 0;
int mockTimesEglTerminateCalled = 0;
int mockTimesEglDestroyContextCalled = 0;
int mockTimesEglMakeCurrentCalled = 0;
int mockTimesEglDestroySurfaceCalled = 0;

void eglDestroyContext(EGLDisplay dpy, EGLContext ctx)
{
    (void)dpy;
    (void)ctx;
    mockTimesEglDestroyContextCalled += 1;
}

int eglMakeCurrent(EGLDisplay dpy, EGLSurface draw, EGLSurface read, EGLContext ctx)
{
    (void)dpy;
    (void)draw;
    (void)read;
    (void)ctx;
    mockTimesEglMakeCurrentCalled += 1;
    return mockEglMakeCurrentReturn;
}

void eglDestroySurface(EGLDisplay dpy, EGLSurface surface)
{
    (void)dpy;
    (void)surface;
    mockTimesEglDestroySurfaceCalled += 1;
}

void eglTerminate(EGLDisplay dpy)
{
    (void)dpy;
    mockTimesEglTerminateCalled += 1;
}
EGLContext eglCreateContext(EGLDisplay dpy,
                            EGLConfig config,
                            EGLContext share_context,
                            const EGLint* attrib_list)
{
    (void)dpy;
    (void)config;
    (void)share_context;
    (void)attrib_list;
    if (mockEglCreateContextNoContext) {
        return EGL_NO_CONTEXT;
    }
    return (EGLContext)1;
}

int eglGetError(void) { return 0; }

EGLDisplay eglGetDisplay(EGLNativeDisplayType display_id)
{
    (void)display_id;
    if (mockEglDisplayNoDisplay) {
        return EGL_NO_DISPLAY;
    }
    return (EGLDisplay)1;
}
int eglInitialize(EGLDisplay dpy, EGLint* major, EGLint* minor)
{
    (void)dpy;
    (void)major;
    (void)minor;
    return mockEglInitialize;
}
int eglChooseConfig(EGLDisplay dpy,
                    const EGLint* attrib_list,
                    EGLConfig* configs,
                    EGLint config_size,
                    EGLint* num_config)
{
    (void)dpy;
    (void)attrib_list;
    (void)configs;
    (void)config_size;
    (void)num_config;
    return 0;
}

EGLSurface eglCreateWindowSurface(EGLDisplay dpy,
                                  EGLConfig config,
                                  EGLNativeWindowType win,
                                  const EGLint* attrib_list)
{
    (void)dpy;
    (void)config;
    (void)win;
    (void)attrib_list;
    if (mockEglCreateWindowNoSurface) {
        return EGL_NO_SURFACE;
    }
    return (EGLSurface)1;
}

int eglQuerySurface(EGLDisplay dpy, EGLSurface surface, EGLint attribute, EGLint* value)
{
    (void)dpy;
    (void)surface;
    (void)attribute;
    (void)value;
    return 0;
}

int eglSwapBuffers(EGLDisplay dpy, EGLSurface surface)
{
    (void)dpy;
    (void)surface;
    mockTimesEglSwapBuffersCalled += 1;
    return 0;
}

int glEnable(int) { return 0; }

int glTexEnvx(GLenum target, GLenum pname, GLfixed param)
{
    (void)target;
    (void)pname;
    (void)param;
    return 0;
}

int glBlendFunc(int, int) { return 0; }
