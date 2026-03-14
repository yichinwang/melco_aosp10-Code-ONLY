/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ImageLoader.h"
#include "EarlyHMIDaemonLog.h"
#include "OperationOverflow.h"
#include <cerrno>
#include <png.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

const uint32_t BYTES_PER_PIXEL = 4;

std::unique_ptr<ImageInfo> ImageLoader::getImageInfo(const std::string& filePath)
{
    int width, height;
    png_byte color_type;
    png_byte bit_depth;

    png_structp png = png_create_read_struct(PNG_LIBPNG_VER_STRING, nullptr, nullptr, nullptr);
    if (!png) {
        return nullptr;  // TODO error log
    }
    png_infop info = png_create_info_struct(png);
    if (!info) {
        return nullptr;
    }
    if (setjmp(png_jmpbuf(png))) {
        return nullptr;
    }
    png_set_alpha_mode(png, PNG_ALPHA_PREMULTIPLIED, PNG_DEFAULT_sRGB);

    FILE* fp = fopen(filePath.c_str(), "rb");
    if (fp == NULL)
        return nullptr;
    png_init_io(png, fp);
    png_read_info(png, info);

    width = png_get_image_width(png, info);
    height = png_get_image_height(png, info);
    color_type = png_get_color_type(png, info);
    bit_depth = png_get_bit_depth(png, info);

    if (bit_depth == 16)
        png_set_strip_16(png);

    if (color_type == PNG_COLOR_TYPE_PALETTE)
        png_set_palette_to_rgb(png);

    // PNG_COLOR_TYPE_GRAY_ALPHA is always 8 or 16bit depth.
    if (color_type == PNG_COLOR_TYPE_GRAY && bit_depth < 8)
        png_set_expand_gray_1_2_4_to_8(png);

    if (png_get_valid(png, info, PNG_INFO_tRNS))
        png_set_tRNS_to_alpha(png);

    // These color_type don't have an alpha channel then fill it with 0xff.
    if (color_type == PNG_COLOR_TYPE_RGB || color_type == PNG_COLOR_TYPE_GRAY ||
        color_type == PNG_COLOR_TYPE_PALETTE)
        png_set_filler(png, 0xFF, PNG_FILLER_AFTER);

    if (color_type == PNG_COLOR_TYPE_GRAY || color_type == PNG_COLOR_TYPE_GRAY_ALPHA)
        png_set_gray_to_rgb(png);

    png_read_update_info(png, info);

    int sizeData = 0;
    overflow::isMul(width, height, sizeData);
    overflow::isMul(sizeData, (int)BYTES_PER_PIXEL, sizeData);
    auto imageData = new uint8_t[sizeData];
    std::unique_ptr<ImageInfo> image = std::make_unique<ImageInfo>(width, height, imageData);

    auto row_pointers = new png_bytep[width];
    int partShift = 0;
    overflow::isMul(width, (int)BYTES_PER_PIXEL, partShift);
    for (int y = 0; y < height; ++y) {
        int tmp = 0;
        overflow::isMul(y, partShift, tmp);
        row_pointers[y] = imageData + tmp;
    }

    png_read_image(png, row_pointers);

    int error = fclose(fp);
    if (error)
        MLOGE(impl::LogFuncId::EARLYHMI, impl::LogId::ImageLoader_getImageInfo_fclose_error,
              strerror(errno));

    png_destroy_read_struct(&png, &info, nullptr);
    delete[] row_pointers;  // LCOV_EXCL_BR_LINE

    return image;
}

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
