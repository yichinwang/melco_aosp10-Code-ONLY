/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "C2DYUVSurface.h"
#include "Log/LogConstants.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

bool C2DYUVSurface::create(const IonBufferMemObject& buffer, C2D_YUV_FORMAT colorFormat)
{
    bool result = false;

    int stride = buffer.getStride();

    do {
        if (!stride) {
            EarlyLogW("C2DYUVSurface::create: Wrong color format or resolution");
            break;
        }
        if (isSurfaceCreated()) {
            EarlyLogW("C2DYUVSurface::create: Surface is already created");
            break;
        }

        if (!mapAddr(buffer)) {
            break;
        }

        C2D_YUV_SURFACE_DEF c2d_yuv_surface_def;
        c2d_yuv_surface_def.format = colorFormat;
        c2d_yuv_surface_def.width = buffer.getResolution().width;
        c2d_yuv_surface_def.height = buffer.getResolution().height;
        c2d_yuv_surface_def.stride0 = stride;
        c2d_yuv_surface_def.plane0 = buffer.getMappedPointer();
        C2D_SURFACE_TYPE surface_type =
            (C2D_SURFACE_TYPE)(C2D_SURFACE_YUV_HOST | C2D_SURFACE_WITH_PHYS);

        c2d_yuv_surface_def.phys0 = mGPUAddr;

        result = createSurface(C2D_SOURCE | C2D_TARGET, surface_type, &c2d_yuv_surface_def);
    } while (false);

    return result;
}

bool C2DYUVSurface::update(const IonBufferMemObject& buffer, C2D_YUV_FORMAT colorFormat)
{
    bool result = false;

    if (isSurfaceCreated()) {
        int stride = buffer.getStride();

        C2D_YUV_SURFACE_DEF c2d_yuv_surface_def = {};
        C2D_SURFACE_TYPE surface_type =
            (C2D_SURFACE_TYPE)(C2D_SURFACE_YUV_HOST | C2D_SURFACE_WITH_PHYS);

        c2d_yuv_surface_def.format = colorFormat;
        c2d_yuv_surface_def.width = buffer.getResolution().width;
        c2d_yuv_surface_def.height = buffer.getResolution().height;
        c2d_yuv_surface_def.stride0 = stride;
        c2d_yuv_surface_def.stride1 = stride;
        c2d_yuv_surface_def.plane0 = buffer.getMappedPointer();
        c2d_yuv_surface_def.plane1 =
            (void*)((unsigned char*)c2d_yuv_surface_def.plane0 +
                    (buffer.getResolution().width * buffer.getResolution().height));
        c2d_yuv_surface_def.phys0 = mGPUAddr;

        result = updateSurface(C2D_SOURCE, surface_type, &c2d_yuv_surface_def);
    }
    else {
        EarlyLogW("C2DYUVSurface::update: Surface was not created");
    }
    return result;
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
