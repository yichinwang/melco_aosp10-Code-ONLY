/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "C2DRenderer.h"

#include "DRM/DRMConstants.h"
#include "Log/LogConstants.h"

#include <drm_fourcc.h>

#include <c2d2.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

C2D_DRIVER_SETUP_INFO set_driver_op = {
    .max_surface_template_needed =
        DRM_FRAME_BUFFERS_NUM +
        QCARCAM_FRAME_BUFFERS_NUM};  // Total number of display + camera c2d buffers

C2DRenderer::C2DRenderer()
    : mC2DRendererState{0}
{
}

C2DRenderer::~C2DRenderer() { deinit(); }

bool C2DRenderer::initDriver()
{
    bool result = true;
    do {
        if (mC2DRendererState.test(C2DInitDriverDoneBit)) {
            EarlyLogW("C2DRenderer::initDriver: Driver was already inited");
            break;
        }

        C2D_STATUS c2d_status = c2dDriverInit(&set_driver_op);

        if (c2d_status != C2D_STATUS_OK) {
            result = false;
            EarlyLogW("C2DRenderer::initDriver: init driver FAIL");
            break;
        }

        mC2DRendererState.set(C2DInitDriverDoneBit);
    } while (false);

    return result;
}

void C2DRenderer::deinitDriver()
{
    if (mC2DRendererState.test(C2DInitDriverDoneBit)) {
        c2dDriverDeInit();
    }

    mC2DRendererState.reset(C2DInitDriverDoneBit);
}

bool C2DRenderer::initDisplayContext(std::vector<IonBufferDRMObject> displayBuffers,
                                     uint32_t displayColorFormat)
{
    bool result = false;

    do {
        if (!mC2DRendererState.test(C2DInitDriverDoneBit)) {
            EarlyLogW("C2DRenderer::initDisplayContext: Driver isn't initialized");
            break;
        }

        if (mC2DRendererState.test(C2DInitDisplayDoneBit)) {
            EarlyLogW("C2DRenderer::initDisplayContext: DisplayContext was already inited");
            break;
        }

        size_t size = displayBuffers.size();
        if (size == 0) {
            EarlyLogW("C2DRenderer::initDisplayContext: No buffers passed");
            break;
        }

        C2D_RGB_FORMAT c2dFormat;

        if (!convertDisplayToC2DRGB(displayColorFormat, c2dFormat)) {
            EarlyLogW("C2DRenderer::initDisplayContext: Can't convert color format %u",
                      static_cast<uint32_t>(displayColorFormat));
            break;
        }

        EarlyLogI("C2DRenderer::initDisplayContext: %u buffers, displayColorFormat = %u",
                  static_cast<uint32_t>(size), static_cast<uint32_t>(displayColorFormat));

        for (size_t i = 0; i < size; i++) {
            std::shared_ptr<C2DRGBSurface> surface = std::make_shared<C2DRGBSurface>();

            if (!surface->create(displayBuffers[i], c2dFormat)) {
                EarlyLogW(
                    "C2DRenderer::initDisplayContext: Failed to create surface for DRM buf[%u]",
                    static_cast<uint32_t>(i));

                mC2DDisplayBuffersData.clear();
                break;
            }
            else {
                EarlyLogI("C2DRenderer::initDisplayContext: Surface is created");
                mC2DDisplayBuffersData.push_back(surface);
            }
        }

        if (mC2DDisplayBuffersData.size() == size) {
            mC2DRendererState.set(C2DInitDisplayDoneBit);
            result = true;
            EarlyLogI("C2DRenderer::initDisplayContext: init driver DONE");
        }
    } while (false);

    return result;
}

bool C2DRenderer::initCameraContext(std::vector<IonBufferMemObject> cameraBuffers,
                                    qcarcam_color_fmt_t cameraColorFormat,
                                    const ClippingRect& clipping,
                                    const ClippingRect& displayAdj,
                                    const EResizeMode resizeMode)
{
    bool result = false;

    do {
        if (!mC2DRendererState.test(C2DInitDriverDoneBit)) {
            EarlyLogW("C2DRenderer::initCameraContext: Driver isn't initialized");
            break;
        }

        if (mC2DRendererState.test(C2DInitCameraDoneBit)) {
            EarlyLogW("C2DRenderer::initCameraContext: CameraContext was already inited");
            break;
        }

        size_t size = cameraBuffers.size();

        if (size == 0) {
            EarlyLogW("C2DRenderer::initCameraContext: No buffers passed");
            break;
        }

        mCameraClipping = clipping;
        mDisplayAdj = displayAdj;
        mResizeMode = resizeMode;

        EarlyLogI("C2DRenderer::initCameraContext: %u buffers, colorFormat "
                  "= %u, clipping [%u:%u][%u:%u], displayAdj [%u:%u][%u:%u], ResizeMode = %u",
                  static_cast<uint32_t>(size), static_cast<uint32_t>(cameraColorFormat),
                  static_cast<uint16_t>(mCameraClipping.clippingtop),
                  static_cast<uint16_t>(mCameraClipping.clippingleft),
                  static_cast<uint16_t>(mCameraClipping.clippingbottom),
                  static_cast<uint16_t>(mCameraClipping.clippingright),
                  static_cast<uint16_t>(mDisplayAdj.clippingtop),
                  static_cast<uint16_t>(mDisplayAdj.clippingleft),
                  static_cast<uint16_t>(mDisplayAdj.clippingbottom),
                  static_cast<uint16_t>(mDisplayAdj.clippingright),
                  static_cast<uint8_t>(mResizeMode));

        if (convertQCarCamToC2DYUV(cameraColorFormat, mCameraColorFormat)) {
            for (size_t i = 0; i < size; i++) {
                std::shared_ptr<C2DYUVSurface> sufrace = std::make_shared<C2DYUVSurface>();

                if (!sufrace->create(cameraBuffers[i], mCameraColorFormat)) {
                    EarlyLogW("C2DRenderer::initCameraContext: Failed to create surface [%u]",
                              static_cast<uint32_t>(i));
                    mC2DCameraBuffersData.clear();
                    break;
                }
                else {
                    mC2DCameraBuffersData.push_back(sufrace);
                }
            }

            if (mC2DCameraBuffersData.size() == size) {
                mC2DRendererState.set(C2DInitCameraDoneBit);
                result = true;
            }
        }
        else {
            EarlyLogW("C2DRenderer::initClientData: failed. Unsupported color format");
        }
    } while (false);
    return result;
}

void C2DRenderer::deinitDisplayContext()
{
    for (auto& buffer : mC2DDisplayBuffersData) {
        buffer->free();
    }
    mC2DDisplayBuffersData.clear();
    mC2DRendererState.reset(C2DInitDisplayDoneBit);
}

void C2DRenderer::deinitCameraContext()
{
    for (auto& buffer : mC2DCameraBuffersData) {
        buffer->free();
    }
    mC2DCameraBuffersData.clear();
    mC2DRendererState.reset(C2DInitCameraDoneBit);
}

void C2DRenderer::deinit()
{
    deinitDisplayContext();

    deinitCameraContext();

    deinitDriver();

    mC2DRendererState.reset();

    EarlyLogI("C2DRenderer::deinit: done");
}

bool C2DRenderer::drawBuffer(const IonBufferMemObject& fromBuffer,
                             const IonBufferMemObject& toBuffer)
{
    bool result = false;

    C2D_STATUS c2d_status = C2D_STATUS_OK;
    C2D_OBJECT c2dObject = {};
    c2d_ts_handle c2d_timestamp = NULL;

    do {
        uint8_t frameIndex = fromBuffer.getIndex();
        uint8_t displayIndex = toBuffer.getIndex();

        if (frameIndex >= mC2DCameraBuffersData.size()) {
            EarlyLogW("C2DRenderer::drawFromBuffer : failed to find buffer with idx = %u",
                      frameIndex);
            break;
        }

        if (displayIndex >= mC2DDisplayBuffersData.size()) {
            EarlyLogW("C2DRenderer::drawFromBuffer : failed to find display buffer with idx = %u",
                      displayIndex);
            break;
        }

        if (!mC2DCameraBuffersData[frameIndex]) {
            EarlyLogW("C2DRenderer::drawFromBuffer : Frame surface is null");
            break;
        }

        if (!mC2DDisplayBuffersData[displayIndex]) {
            EarlyLogW("C2DRenderer::drawFromBuffer : Display surface is null");
            break;
        }

        if (!mC2DCameraBuffersData[frameIndex]->update(fromBuffer, mCameraColorFormat)) {
            EarlyLogW("C2DRenderer::drawFromBuffer : update surface failed");
            break;
        }

        unsigned int target_id = mC2DDisplayBuffersData[displayIndex]->getSurfaceId();
        c2dObject.surface_id = mC2DCameraBuffersData[frameIndex]->getSurfaceId();

        Resolution16_t clippingSize = mCameraClipping.getClippedSize(fromBuffer.getResolution());
        c2dObject.source_rect.x = (mCameraClipping.clippingleft) << 16;
        c2dObject.source_rect.y = (mCameraClipping.clippingtop) << 16;
        c2dObject.source_rect.height = (clippingSize.height) << 16;
        c2dObject.source_rect.width = (clippingSize.width) << 16;

        Resolution16_t adjustmentSize = mDisplayAdj.getClippedSize(toBuffer.getResolution());
        c2dObject.target_rect.x = mDisplayAdj.clippingleft << 16;
        c2dObject.target_rect.y = mDisplayAdj.clippingtop << 16;
        c2dObject.target_rect.height = (adjustmentSize.height) << 16;
        c2dObject.target_rect.width = (adjustmentSize.width) << 16;

        c2dObject.config_mask |= C2D_SOURCE_RECT_BIT | C2D_TARGET_RECT_BIT;

        c2d_status = c2dDraw(target_id, C2D_TARGET_ROTATE_0, 0x0, 0, 0, &c2dObject, 1);

        if (C2D_STATUS_OK != c2d_status) {
            EarlyLogW("C2DRenderer::drawFromBuffer : c2dDraw Failed with status %d\n",
                      static_cast<int32_t>(c2d_status));
            break;
        }

        c2d_status = c2dFlush(target_id, &c2d_timestamp);

        if (C2D_STATUS_OK != c2d_status) {
            EarlyLogW("C2DRenderer::drawFromBuffer : c2dFlush Failed with status %d\n",
                      static_cast<int32_t>(c2d_status));
            break;
        }

        c2d_status = c2dWaitTimestamp(c2d_timestamp);

        if (C2D_STATUS_OK != c2d_status) {
            EarlyLogW("C2DRenderer::drawFromBuffer : c2dWaitTimestamp failed with status %d",
                      static_cast<int32_t>(c2d_status));
            break;
        }

        result = true;

    } while (false);

    return result;
}

bool C2DRenderer::convertQCarCamToC2DYUV(qcarcam_color_fmt_t convertFrom, C2D_YUV_FORMAT& convertTo)
{
    bool result = true;

    switch (convertFrom) {
    case QCARCAM_FMT_UYVY_8:  // Discussed to support only this pixel format of camera
        convertTo = C2D_COLOR_FORMAT_422_UYVY;
        break;
    case QCARCAM_FMT_YUYV_8:
        convertTo = C2D_COLOR_FORMAT_422_YUYV;
        break;
    default:
        result = false;
        break;
    }

    return result;
}

bool C2DRenderer::convertDisplayToC2DRGB(uint32_t displayColorFromat, C2D_RGB_FORMAT& convertTo)
{
    bool result = true;

    switch (displayColorFromat) {
    case DRM_FORMAT_ARGB8888:
        convertTo = C2D_COLOR_FORMAT_8888_ARGB;
        break;
    case DRM_FORMAT_RGBA8888:
        convertTo = C2D_COLOR_FORMAT_8888_RGBA;
        break;
    default:
        result = false;
    }

    return result;
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
