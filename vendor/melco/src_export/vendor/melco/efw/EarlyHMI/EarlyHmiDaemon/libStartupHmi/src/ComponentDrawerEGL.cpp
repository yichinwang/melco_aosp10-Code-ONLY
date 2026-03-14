/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ComponentDrawerEGL.h"

#include <string>

#include "AbstractButton.h"
#include "ColorLayerComponent.h"
#include "ImageComponent.h"
#include "ImageLoader.h"
#include "OperationOverflow.h"
#include "TextButton.h"
#include "TextComponent.h"
#include <EGL/egl.h>
#include <GLES/glext.h>
#include <TextRenderer.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

std::unique_ptr<ImageInfo> ComponentDrawerEGL::loadImage(const std::string& fileName)
{
    return m_imageLoader->getImageInfo(fileName);
}

void ComponentDrawerEGL::initializeTexture(std::unique_ptr<ImageInfo> imageInfo,
                                           GLuint* textureID,
                                           const bool updateSize)
{
    if (imageInfo == nullptr) {
        return;
    }

    int width = imageInfo->getWidth();
    int height = imageInfo->getHeight();

    if (updateSize) {
        std::shared_ptr<Component> comp = getComponent();
        comp->setWidth(width);
        comp->setHeight(height);
    }

    GLint texture[4];

    // こうしないと逆に表示される。
    texture[0] = 0;
    texture[1] = height;
    texture[2] = width;
    texture[3] = 0 - height;

    glGenTextures(1, textureID);

    // 領域番号を使用してテクスチャ領域を指定する
    glBindTexture(GL_TEXTURE_2D, *textureID);
    glPixelStorei(GL_UNPACK_ALIGNMENT, 1);

    // 指定したテクスチャ領域にpngファイルの内容を書き出す
    glTexImage2D(GL_TEXTURE_2D, 0, GL_BGRA_EXT, width, height, 0, GL_BGRA_EXT, GL_UNSIGNED_BYTE,
                 imageInfo->getData());

    glTexParameteriv(GL_TEXTURE_2D, GL_TEXTURE_CROP_RECT_OES, texture);

    glTexParameterx(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST);
    glTexParameterx(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST);
    glTexParameterx(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_REPEAT);
    glTexParameterx(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_REPEAT);
}

void ComponentDrawerEGL::drawTexture(unsigned int textureID,
                                     unsigned int /* screenWidth */,
                                     unsigned int screenHeight)
{
    std::shared_ptr<Component> comp = getComponent();

    if (!comp->isVisible()) {
        return;
    }
    else if (textureID == 0) {
        return;
    }

    glBindTexture(GL_TEXTURE_2D, textureID);
    int width = comp->getWidth();
    int height = comp->getHeight();
    int x = comp->getX();
    int y = comp->getY();
    int tmpY = 0;
    overflow::isSub((int)screenHeight, height, tmpY);
    overflow::isSub(tmpY, y, tmpY);
    glDrawTexiOES(x, tmpY, 0, width, height);
}  // LCOV_EXCL_LINE

ImageDrawerEGL::ImageDrawerEGL(std::shared_ptr<ImageComponent> image,
                               unsigned int screenWidth,
                               unsigned int screenHeight,
                               std::shared_ptr<ImageLoader> imageLoader)
    : ComponentDrawerEGL(std::static_pointer_cast<Component>(image),
                         screenWidth,
                         screenHeight,
                         imageLoader)
    , m_image(image)
    , m_textureID(0)
{
}

void ImageDrawerEGL::doInitialize()
{
    initializeTexture(loadImage(m_image->getPath()), &m_textureID, true);
}

void ImageDrawerEGL::doDraw() { drawTexture(m_textureID, m_screenWidth, m_screenHeight); }

ImageDrawerEGL::~ImageDrawerEGL() { glDeleteTextures(1, &m_textureID); }  // LCOV_EXCL_BR_LINE

ButtonDrawerEGL::ButtonDrawerEGL(std::shared_ptr<AbstractButton> button,
                                 unsigned int screenWidth,
                                 unsigned int screenHeight,
                                 std::shared_ptr<ImageLoader> imageLoader)
    : ComponentDrawerEGL(std::static_pointer_cast<Component>(button),
                         screenWidth,
                         screenHeight,
                         imageLoader)
    , m_button(button)
    , m_textureID(0)
    , m_pushedTextureID(0)
{
}

void ButtonDrawerEGL::doInitialize()
{
    initializeTexture(loadImage(m_button->getPushedPath()), &m_pushedTextureID, true);
    initializeTexture(loadImage(m_button->getPath()), &m_textureID, true);
}

void ButtonDrawerEGL::doDraw()
{
    if (m_button->isPressedState()) {
        drawTexture(m_pushedTextureID, m_screenWidth, m_screenHeight);
    }
    else {
        drawTexture(m_textureID, m_screenWidth, m_screenHeight);
    }
}

ButtonDrawerEGL::~ButtonDrawerEGL()
{
    glDeleteTextures(1, &m_textureID);
    glDeleteTextures(1, &m_pushedTextureID);
}  // LCOV_EXCL_BR_LINE

ColorLayerDrawerEGL::ColorLayerDrawerEGL(std::shared_ptr<ColorLayerComponent> colorLayer,
                                         uint32_t screenWidth,
                                         uint32_t screenHeight)
    : ComponentDrawerEGL(std::static_pointer_cast<Component>(colorLayer),
                         screenWidth,
                         screenHeight,
                         nullptr)
    , m_colorLayer(colorLayer)
{
    m_colorLayer->setWidth(screenWidth);
    m_colorLayer->setHeight(screenHeight);
}

void ColorLayerDrawerEGL::doDraw()
{
    uint32_t color = m_colorLayer->getColor();
    GLfloat alpha = (((color) >> 24) & 0xFF) / 255.0;
    GLfloat red = (((color) >> 16) & 0xFF) / 255.0;
    GLfloat green = (((color) >> 8) & 0xFF) / 255.0;
    GLfloat blue = (((color) >> 0) & 0xFF) / 255.0;

    glClearColor(red, green, blue, alpha);

    glClear(GL_COLOR_BUFFER_BIT);
}

ColorLayerDrawerEGL::~ColorLayerDrawerEGL() {}  // LCOV_EXCL_BR_LINE

TextDrawerEGL::TextDrawerEGL(std::shared_ptr<TextComponent> textComponent,
                             unsigned int screenWidth,
                             unsigned int screenHeight)
    : ComponentDrawerEGL(textComponent, screenWidth, screenHeight, nullptr)
    , m_textComponent(textComponent)
    , m_imageTextureId(0)
{
}

void TextDrawerEGL::doInitialize()
{
    ImageInfo background(m_textComponent->getWidth(), m_textComponent->getHeight(), nullptr);

    std::unique_ptr<ImageInfo> imageInfo = TextRenderer::getRenderedText(
        background, m_textComponent->getText(), m_textComponent->getLineSpacing());
    initializeTexture(std::move(imageInfo), &m_imageTextureId, false);
}

void TextDrawerEGL::doDraw() { drawTexture(m_imageTextureId, m_screenWidth, m_screenHeight); }

TextDrawerEGL::~TextDrawerEGL() { glDeleteTextures(1, &m_imageTextureId); }  // LCOV_EXCL_BR_LINE

TextButtonDrawerEGL::TextButtonDrawerEGL(std::shared_ptr<AbstractButton> button,
                                         unsigned int screenWidth,
                                         unsigned int screenHeight,
                                         std::shared_ptr<ImageLoader> imageLoader)
    : ComponentDrawerEGL(std::static_pointer_cast<Component>(button),
                         screenWidth,
                         screenHeight,
                         imageLoader)
    , m_button(button)
    , m_textureID(0)
    , m_pushedTextureID(0)
{
}

void TextButtonDrawerEGL::doInitialize()
{
    if (!m_button)
        return;

    std::unique_ptr<ImageInfo> buttonBackground = m_imageLoader->getImageInfo(m_button->getPath());
    std::unique_ptr<ImageInfo> buttonPushedBackground =
        m_imageLoader->getImageInfo(m_button->getPushedPath());

    if (buttonBackground == nullptr || buttonPushedBackground == nullptr) {
        return;
    }

    TextButton* button = static_cast<TextButton*>(m_button.get());

    std::unique_ptr<ImageInfo> buttonImage =
        TextRenderer::getRenderedText(*buttonBackground, button->getText(), 0);
    std::unique_ptr<ImageInfo> buttonPushedImage =
        TextRenderer::getRenderedText(*buttonPushedBackground, button->getPushedText(), 0);

    initializeTexture(std::move(buttonImage), &m_textureID, true);
    initializeTexture(std::move(buttonPushedImage), &m_pushedTextureID, true);
}  // LCOV_EXCL_BR_LINE

void TextButtonDrawerEGL::doDraw()
{
    if (m_button->isPressedState()) {
        drawTexture(m_pushedTextureID, m_screenWidth, m_screenHeight);
    }
    else {
        drawTexture(m_textureID, m_screenWidth, m_screenHeight);
    }
}

TextButtonDrawerEGL::~TextButtonDrawerEGL()
{
    glDeleteTextures(1, &m_textureID);
    glDeleteTextures(1, &m_pushedTextureID);
}  // LCOV_EXCL_BR_LINE

// LCOV_EXCL_START
}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
   // LCOV_EXCL_STOP