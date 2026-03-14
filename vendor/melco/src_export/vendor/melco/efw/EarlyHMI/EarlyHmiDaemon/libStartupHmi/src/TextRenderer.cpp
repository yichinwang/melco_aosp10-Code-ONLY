/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TextRenderer.h"
#include "SystemContext.h"
#include "TextLayout.h"
#include "UTF8Utils.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

const uint32_t BYTES_PER_PIXEL = 4;

std::unique_ptr<ImageInfo> TextRenderer::getRenderedText(ImageInfo& backgroundImage,
                                                         const TextProperties& properties,
                                                         float lineSpacing)
{
    std::string textStr;
    SystemContext::getFileSystemProvider().readString(properties.getTextPath(), textStr);

    if (properties.isAllCaps())
        textStr = UTF8Utils::UTF8ToUpper(textStr);

    uint32_t width = properties.getWidth();
    uint32_t height = properties.getHeight();
    size_t dataSize = width * height * BYTES_PER_PIXEL;

    auto buf = new unsigned char[dataSize];

    if (backgroundImage.getData() != nullptr) {
        memcpy(buf, backgroundImage.getData(), dataSize);
    }
    else {
        uint32_t* ptr = (uint32_t*)buf;
        uint32_t bgColor = properties.getBackgroundColor();
        for (unsigned int i = 0; i < height; i++)
            for (unsigned int j = 0; j < width; j++)
                *ptr++ = bgColor;
    }

    std::unique_ptr<ImageInfo> imageInfo = std::make_unique<ImageInfo>(width, height, buf);

    TextLayout textLayout;
    textLayout.setVerticalSpacing(lineSpacing);
    uint32_t fontSize = properties.getFontSize(), textColor = properties.getTextColor();
    textLayout.setMainFont(properties.getFontPath().c_str(), fontSize, textColor);

    fontSize = properties.getRTLFontSize(), textColor = properties.getTextColor();
    textLayout.setRTLFont(properties.getRTLFontPath().c_str(), fontSize, textColor);

    textLayout.renderTextBox(*imageInfo, textStr.c_str());

    return imageInfo;
}  // LCOV_EXCL_LINE

// LCOV_EXCL_START
}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
   // LCOV_EXCL_STOP
