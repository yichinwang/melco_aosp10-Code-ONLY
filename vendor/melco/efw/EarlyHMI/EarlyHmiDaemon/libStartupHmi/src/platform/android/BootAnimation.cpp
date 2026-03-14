/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

/*
 * Copyright (C) 2007 The Android Open Source Project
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

#include "BootAnimation.h"

#include <GLES/gl.h>
#include <GLES/glext.h>

#include "EarlyHMIDaemonLog.h"
#include "IFrameTaskSource.h"
#include "OperationOverflow.h"
#include <utils/String8.h>

// LCOV_EXCL_START
namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

using ::android::String8;

// ---------------------------------------------------------------------------

BootAnimation::BootAnimation(std::shared_ptr<IFrameTaskSource>& animationLoader)
    : BootAnimationBase(animationLoader)
    , mTextureId(0)
{
}

void BootAnimation::activatePlatform()
{
    // Check if npot textures are supported
    mUseNpotTextures = false;
    String8 gl_extensions;
    const char* exts = reinterpret_cast<const char*>(glGetString(GL_EXTENSIONS));
    if (!exts) {
        glGetError();
    }
    else {
        gl_extensions.setTo(exts);
        if ((gl_extensions.find("GL_ARB_texture_non_power_of_two") != -1) ||
            (gl_extensions.find("GL_OES_texture_npot") != -1)) {
            mUseNpotTextures = true;
        }
    }

    glGenTextures(1, &mTextureId);
    glBindTexture(GL_TEXTURE_2D, mTextureId);
}

void BootAnimation::deactivatePlatform()
{
    if (mTextureId != 0) {
        glDeleteTextures(1, &mTextureId);
    }
}

void BootAnimation::drawPlatform()
{
    // prepare texture
    int width = m_AnimationLoader->getWidth();
    int height = m_AnimationLoader->getHeight();
    const void* rowDataPtr = m_AnimationLoader->getNextFrame();

    if (rowDataPtr) {
        GLint crop[4] = {0, height, width, -height};
        auto calcT = [&](const int v) -> int {
            int t = 0;
            overflow::isSub(31, __builtin_clz(v), t);
            overflow::isLShift(1, t, t);
            return t;
        };
        int tw = calcT(width);
        int th = calcT(height);
        if (tw < width)
            tw <<= 1;
        if (th < height)
            th <<= 1;

        if (!mUseNpotTextures && (tw != width || th != height)) {
            glTexImage2D(GL_TEXTURE_2D, 0, GL_BGRA_EXT, tw, th, 0, GL_BGRA_EXT, GL_UNSIGNED_BYTE,
                         0);
            glTexSubImage2D(GL_TEXTURE_2D, 0, 0, 0, width, height, GL_BGRA_EXT, GL_UNSIGNED_BYTE,
                            rowDataPtr);
        }
        else {
            glTexImage2D(GL_TEXTURE_2D, 0, GL_BGRA_EXT, width, height, 0, GL_BGRA_EXT,
                         GL_UNSIGNED_BYTE, rowDataPtr);
        }

        // draw texture
        glTexParameteriv(GL_TEXTURE_2D, GL_TEXTURE_CROP_RECT_OES, crop);
        glTexParameterx(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
        glTexParameterx(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);

        glDrawTexiOES(0, 0, 0, width, height);
        m_AnimationLoader->releaseFrame();
    }
    else {
        MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::BootAnimation_rowdataptr_error);
    }
}

// ---------------------------------------------------------------------------

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
   // LCOV_EXCL_STOP