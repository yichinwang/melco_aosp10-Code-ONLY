/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EGLWindowManager.h"

#include "EarlyHMIDaemonLog.h"
#include "SystemVarsProvider.h"

#include <sys/syscall.h>
#include <unistd.h>

#include <GLES/gl.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

#ifndef GL_ONE
#define GL_ONE 1
#endif

EGLWindowManager::EGLWindowManager()
    : m_EGLDisplay(nullptr)
    , m_EGLSurface(nullptr)
    , m_EGLConfig(nullptr)
    , m_NativeDisplay(nullptr)
    , m_NativeWindow(0)
    , m_Width(0)
    , m_Height(0)
{
}

// LCOV_EXCL_START
EGLWindowManager::~EGLWindowManager()
{
    MLOGD(impl::LogFuncId::EARLYHMI, impl::LogId::EGLWindowManager_destructor_debug);
}
// LCOV_EXCL_STOP

bool EGLWindowManager::initialize()
{
    MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::EGLWindowManager_initialize);
    m_NativeDisplay = createNativeDisplay();
    m_NativeWindow = createNativeWindow();

    bool ret = initializePlatform();

    if (!ret) {
        return false;
    }

    ret = initializeEGL();

    if (!ret) {
        return false;
    }

    return true;
}

void EGLWindowManager::finalize()
{
    MLOGD(impl::LogFuncId::EARLYHMI, impl::LogId::EGLWindowManager_finalize_start_debug);
    if (m_EGLDisplay != nullptr) {
        for (auto val : m_EGLContexts) {
            eglDestroyContext(m_EGLDisplay, val.second);
        }

        if (m_EGLSurface != nullptr) {
            eglMakeCurrent(m_EGLDisplay, EGL_NO_SURFACE, EGL_NO_SURFACE, EGL_NO_CONTEXT);
            eglDestroySurface(m_EGLDisplay, m_EGLSurface);
        }

        eglTerminate(m_EGLDisplay);
    }

    destroyNativeWindow();
    destroyNativeDisplay();
    MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::EGLWindowManager_finalize_end);
}

bool EGLWindowManager::switchCurrent()
{
    MLOGD(impl::LogFuncId::EARLYHMI, impl::LogId::EGLWindowManager_switchCurrent_debug);
    EGLContext eglContext;

    pid_t threadId = syscall(SYS_gettid);

    if (m_EGLContexts.find(threadId) == m_EGLContexts.end()) {
        MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::EGLWindowManager_switch_createinfo, threadId);
        EGLint ctxattr[] = {EGL_CONTEXT_CLIENT_VERSION, 1, EGL_NONE};
        eglContext = eglCreateContext(m_EGLDisplay, m_EGLConfig, EGL_NO_CONTEXT, ctxattr);

        if (eglContext == EGL_NO_CONTEXT) {
            MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::EGLWindowManager_switch_createctx_err,
                  eglGetError());
            return false;
        }

        m_EGLContexts[threadId] = eglContext;
    }
    else {
        MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::EGLWindowManager_switch_context, threadId);
        eglContext = m_EGLContexts[threadId];
    }

    bool ret = eglMakeCurrent(m_EGLDisplay, m_EGLSurface, m_EGLSurface, eglContext);

    if (ret == EGL_FALSE) {
        MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::EGLWindowManager_switch_makeEGLcurrent,
              eglGetError());
        return false;
    }

    glEnable(GL_TEXTURE_2D);
    glTexEnvx(GL_TEXTURE_ENV, GL_TEXTURE_ENV_MODE, GL_REPLACE);
    glBlendFunc(GL_ONE, GL_ONE_MINUS_SRC_ALPHA);
    glEnable(GL_BLEND);
    MLOGD(impl::LogFuncId::EARLYHMI, impl::LogId::EGLWindowManager_switchCurrent_true_debug);

    return true;
}

bool EGLWindowManager::initializeEGL()
{
    MLOGD(impl::LogFuncId::EARLYHMI, impl::LogId::EGLWindowManager_initializeEGL_debug);
    m_EGLDisplay = eglGetDisplay(static_cast<EGLNativeDisplayType>(m_NativeDisplay));

    if (m_EGLDisplay == EGL_NO_DISPLAY) {
        MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::EGLWindowManager_init_getdisplay_error,
              eglGetError());
        return false;
    }

    bool ret = eglInitialize(m_EGLDisplay, nullptr, nullptr);

    if (!ret) {
        MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::EGLWindowManager_init_eglinit_error,
              eglGetError());
        return false;
    }

    const EGLint attribs[] = {
#if 0
        EGL_BUFFER_SIZE,
        16,
#else
        EGL_RED_SIZE,
        8,
        EGL_GREEN_SIZE,
        8,
        EGL_BLUE_SIZE,
        8,
        EGL_ALPHA_SIZE,
        8,
#endif
        EGL_RENDERABLE_TYPE,
        EGL_OPENGL_ES_BIT,
        EGL_NONE
    };

    EGLint numConfigs;

    eglChooseConfig(m_EGLDisplay, attribs, &m_EGLConfig, 1, &numConfigs);

    m_EGLSurface = eglCreateWindowSurface(m_EGLDisplay, m_EGLConfig, m_NativeWindow, nullptr);

    if (m_EGLSurface == EGL_NO_SURFACE) {
        MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::EGLWindowManager_init_createsurface_error,
              eglGetError());
        return false;
    }

    eglQuerySurface(m_EGLDisplay, m_EGLSurface, EGL_WIDTH, &m_Width);
    eglQuerySurface(m_EGLDisplay, m_EGLSurface, EGL_HEIGHT, &m_Height);

    //    SystemVarsProvider::getInstance().setDisplayResolution("1280x768");
    SystemVarsProvider::getInstance().setDisplayResolution(std::to_string(m_Width) + 'x' +
                                                           std::to_string(m_Height));

    MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::EGLWindowManager_init_newsurface_info, m_Width,
          m_Height);

    return true;
}

void EGLWindowManager::clear() { glClear(GL_COLOR_BUFFER_BIT); }

void EGLWindowManager::flush() { eglSwapBuffers(m_EGLDisplay, m_EGLSurface); }

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
