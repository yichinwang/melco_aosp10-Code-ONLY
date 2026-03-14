/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ComponentDrawerBase.h"

#include <EGL/egl.h>
#include <GLES/glext.h>

#include "AbstractButton.h"
#include "ImageComponent.h"
#include "ImageLoader.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

void ComponentDrawerBase::initialize()
{
    if (!m_initialized && getComponent()->isVisible()) {
        doInitialize();
        m_initialized = true;
    }
}

void ComponentDrawerBase::draw()
{
    if (!m_initialized) {
        initialize();
    }

    doDraw();
}

// LCOV_EXCL_START
}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
// LCOV_EXCL_STOP
