/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "PlatformIntegration.h"

#include "ComponentDrawerEGL.h"

#include "BootAnimationBase.h"

#include "AnimationLoader.h"
#include "DrawDestination.h"
#include "FactoryAnimationLoader.h"
#include "OperationOverflow.h"
#include "platform/android/BootAnimation.h"
#include "platform/android/EGLWindowManagerAndroid.h"
#if 0
#include "platform/android/InputEventMonitorAndroid.h"
#endif

#if 0
#include "platform/edrm/BootAnimationEarlyDrm.h"
#include "platform/edrm/ComponentDrawerEarlyDrm.h"
#include "platform/edrm/EGLWindowManagerEarlyDrm.h"
#endif
#include "platform/edrm/InputEventMonitorEarlyDrm.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

/**
 * @defgroup libStartupHMI Startup HMI library
 * Library with simple HMI widgets suitable to display animations and static screens.
 */

/**
 * @defgroup MainDRM MainDRM platform
 * @ingroup libStartupHMI
 */

/**
 * @defgroup EarlyDRM EarlyDRM platform
 * @ingroup libStartupHMI
 */

/**
 * Provides platform name as text string with fixed length for LOGDOG logs
 *
 * @param platformNum type of platform
 * @return platform name as text string with fixed length
 */
const char* PlatformIntegration::getPlatformByEnum(PlatformType_t platformNum)
{
    // align output for LOGDOG output
    const size_t nlen = 12;
    static std::string str;  // LCOV_EXCL_LINE

    str.clear();

    switch (platformNum) {
    case PlatformAndroid:
        str = "Android";
        break;
    case PlatformEarlyDrm:
        str = "EarlyDrm";
        break;
    default:
        str = "Unknown";
        break;
    }

    size_t tmpLen = 0;
    overflow::isSub(nlen, str.length(), tmpLen);
    str.append(tmpLen, ' ');

    return str.c_str();
}

/**
 * @param platformNum type of platform
 * @return EGLWindowManager for given platform
 */
std::shared_ptr<EGLWindowManager> PlatformIntegration::CreateEGLWindowManager(
    PlatformType_t platformNum)
{
    switch (platformNum) {
    case PlatformAndroid:
        return std::make_shared<EGLWindowManagerAndroid>();
        break;
#if 0
    case PlatformEarlyDrm:
        return std::make_shared<EGLWindowManagerEarlyDrm>();
        break;
#endif
    default:
        return nullptr;
        break;
    }
}

/**
 * @param platformNum type of platform
 * @param eventQueue event queue to send events to
 * @param displayHeight height of the display
 * @param displayWidth width of the display
 * @return InputEventMonitor for given platform
 */
std::shared_ptr<InputEventMonitor> PlatformIntegration::CreateInputEventMonitor(
    PlatformType_t platformNum,
    std::shared_ptr<EventQueue> eventQueue,
    int32_t displayHeight,
    int32_t displayWidth)
{
    (void)displayHeight;
    (void)displayWidth;
    switch (platformNum) {
    // TODO: code for PlatformAndroid and PlatformEarlyDrm is the same, but if
    // one block is being used for more than one case statement, coverage is
    // being calculated incorrectly. Fix it or remove PlatformEarlyDrm at all
    case PlatformAndroid:
        return std::make_shared<InputEventMonitorEarlyDrm>(eventQueue);
        break;
    case PlatformEarlyDrm:
        return std::make_shared<InputEventMonitorEarlyDrm>(eventQueue);
        break;
    default:
        return nullptr;
        break;
    }
}

/**
 * @param platformNum type of platform
 * @param animationPath
 * @return BootAnimationBase for given platform
 */
std::unique_ptr<BootAnimationBase> PlatformIntegration::CreateBootAnimation(
    PlatformType_t platformNum,
    const std::string& animationPath)
{
    if (platformNum == PlatformAndroid) {
        FactoryAnimationLoader factoryAnimationLoader;
        std::shared_ptr<IFrameTaskSource> animationLoader =
            std::make_shared<AnimationLoader>(animationPath, factoryAnimationLoader);
        return std::make_unique<BootAnimation>(animationLoader);
    }
#if 0
    else if (platformNum == PlatformEarlyDrm) {
        return std::make_unique<BootAnimationEarlyDrm>(fps, animationPath);
    }
#endif
    return nullptr;
}

/**
 * @param platformNum type of platform
 * @param image
 * @param screenWidth
 * @param screenHeight
 * @param imageLoader
 * @return ImageDrawer for given platform
 */
std::shared_ptr<ComponentDrawerBase> PlatformIntegration::CreateImageDrawer(
    PlatformType_t platformNum,
    std::shared_ptr<ImageComponent> image,
    std::shared_ptr<DrawDestination> drawDestination,
    std::shared_ptr<ImageLoader> imageLoader)
{
    switch (platformNum) {
    case PlatformAndroid:
        return std::make_shared<ImageDrawerEGL>(image, (uint32_t)drawDestination->getWidth(),
                                                (uint32_t)drawDestination->getHeight(),
                                                imageLoader);
        break;
#if 0
    case PlatformEarlyDrm:
        return std::make_shared<ImageDrawerEarlyDrm>(
            image, (uint32_t)drawDestination->getWidth(), (uint32_t)drawDestination->getHeight(),
            imageLoader,
            (std::static_pointer_cast<EGLWindowManagerEarlyDrm>(drawDestination))->getEdrmDrawer());
        break;
#endif
    default:
        return nullptr;
        break;
    }
}

/**
 * @param platformNum type of platform
 * @param button
 * @param screenWidth
 * @param screenHeight
 * @param imageLoader
 * @return ButtonDrawer for given platform
 */
std::shared_ptr<ComponentDrawerBase> PlatformIntegration::CreateButtonDrawer(
    PlatformType_t platformNum,
    std::shared_ptr<AbstractButton> button,
    std::shared_ptr<DrawDestination> drawDestination,
    std::shared_ptr<ImageLoader> imageLoader)
{
    switch (platformNum) {
    case PlatformAndroid:
        return std::make_shared<ButtonDrawerEGL>(button, (uint32_t)drawDestination->getWidth(),
                                                 (uint32_t)drawDestination->getHeight(),
                                                 imageLoader);
        break;
#if 0
    case PlatformEarlyDrm:
        return std::make_shared<ButtonDrawerEarlyDrm>(
            button, (uint32_t)drawDestination->getWidth(), (uint32_t)drawDestination->getHeight(),
            imageLoader,
            (std::static_pointer_cast<EGLWindowManagerEarlyDrm>(drawDestination))->getEdrmDrawer());
        break;
#endif
    default:
        return nullptr;
        break;
    }
}

/**
 * @param platformNum type of platform
 * @param colorLayer ColorLayer component
 * @param screenWidth width of the display
 * @param screenHeight height of the display
 * @return ColorLayerDrawer for given platform
 */
std::shared_ptr<ComponentDrawerBase> PlatformIntegration::CreateColorLayerDrawer(
    PlatformType_t platformNum,
    std::shared_ptr<ColorLayerComponent> colorLayer,
    std::shared_ptr<DrawDestination> drawDestination)
{
    switch (platformNum) {
    case PlatformAndroid:
        return std::make_shared<ColorLayerDrawerEGL>(colorLayer,
                                                     (uint32_t)drawDestination->getWidth(),
                                                     (uint32_t)drawDestination->getHeight());
        break;
#if 0
    case PlatformEarlyDrm:
        return std::make_shared<ColorLayerDrawerEarlyDrm>(
            colorLayer, (uint32_t)drawDestination->getWidth(),
            (uint32_t)drawDestination->getHeight(),
            (std::static_pointer_cast<EGLWindowManagerEarlyDrm>(drawDestination))->getEdrmDrawer());
        break;
#endif
    default:
        return nullptr;
        break;
    }
}

std::shared_ptr<ComponentDrawerBase> PlatformIntegration::CreateTextDrawer(
    PlatformType_t platformNum,
    std::shared_ptr<TextComponent> textComp,
    std::shared_ptr<DrawDestination> drawDestination)
{
    switch (platformNum) {
    case PlatformAndroid:
        return std::make_shared<TextDrawerEGL>(textComp, (uint32_t)drawDestination->getWidth(),
                                               (uint32_t)drawDestination->getHeight());
        break;
#if 0
    case PlatformEarlyDrm:
        return std::make_shared<TextDrawerEarlyDrm>(
            textComp, (uint32_t)drawDestination->getWidth(), (uint32_t)drawDestination->getHeight(),
            (std::static_pointer_cast<EGLWindowManagerEarlyDrm>(drawDestination))->getEdrmDrawer());
        break;
#endif
    default:
        return nullptr;
        break;
    }
}

std::shared_ptr<ComponentDrawerBase> PlatformIntegration::CreateTextButtonDrawer(
    PlatformType_t platformNum,
    std::shared_ptr<AbstractButton> button,
    std::shared_ptr<DrawDestination> drawDestination,
    std::shared_ptr<ImageLoader> imageLoader)
{
    std::shared_ptr<ComponentDrawerBase> textButtonDrawer;
    switch (platformNum) {
    case PlatformAndroid:
        textButtonDrawer = std::make_shared<TextButtonDrawerEGL>(
            button, (uint32_t)drawDestination->getWidth(), (uint32_t)drawDestination->getHeight(),
            imageLoader);
        break;
#if 0
    case PlatformEarlyDrm:
        textButtonDrawer = std::make_shared<TextButtonDrawerEarlyDrm>(
            button, (uint32_t)drawDestination->getWidth(), (uint32_t)drawDestination->getHeight(),
            imageLoader,
            (std::static_pointer_cast<EGLWindowManagerEarlyDrm>(drawDestination))->getEdrmDrawer());
        break;
#endif
    default:
        textButtonDrawer = nullptr;
        break;
    }
    return textButtonDrawer;
}  // LCOV_EXCL_LINE

// LCOV_EXCL_START
}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
   // LCOV_EXCL_STOP
