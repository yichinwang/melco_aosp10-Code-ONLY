#include <BlackScreenSource.h>
#include <BootMarkerDecorator.h>
#include <ConnectorInformationHandler.h>
#include <Consts.h>
#include <CrtcInfoProvider.h>
#include <DisconnectedDisplay.h>
#include <DisplayController.h>
#include <DrawManager.h>
#include <DrmDevice.h>
#include <EarlyLog.h>
#include <EarlyMain.h>
#include <EarlyServerSocket.h>
#include <EventQueue.h>
#include <Executors.h>
#include <FrameBufferHandler.h>
#include <InEarlyMainEvent.h>
#include <MessageServer.h>
#include <ScreenHandler.h>
#include <SplashLastFrameSource.h>
#include <SysfsNode.h>
#include <TaskManager.h>

#include "AnimationReader.h"
#include "Clock.h"
#include "CompressedFrameReader.h"
#include "DeflateFrameDecompressor.h"
#include "FrameAllocator.h"
#include "FrameDecompressor.h"
#include "FrameReader.h"
#include "HeaderReader.h"
#include "LogConstants.h"
#include "NonCompressedFrameReader.h"
#include "PassiveFrameDecompressor.h"
#include "Rle24FrameDecompressor.h"
#include "SplashAnimationStorageDevice.h"
#include "StartupAnimationStorageDevice.h"
#include "TimeoutControl.h"
#include "Timer.h"

#include <chrono>

using namespace com::mitsubishielectric::ahu::earlymain::impl;
using namespace com::mitsubishielectric::ahu::earlymain::common;
using namespace com::mitsubishielectric::ahu::earlymain::lib;

using com::mitsubishielectric::ahu::common::SingleThreadExecutor;

namespace {
using namespace std::chrono_literals;
std::chrono::microseconds constexpr kEarlyCameraFinishedTimeout = 1500ms;
}  // namespace

int main()
{
    EarlyLogI(EARLYMAIN_TAG, "EARLYMAIN");
    StartupAnimationStorageDevice startupAnimDev;
    SplashAnimationStorageDevice splashDev;
    HeaderReader headerReader;
    FrameAllocator frameAllocator;

    auto nonCompressedFrReader = std::make_unique<NonCompressedFrameReader>(frameAllocator);
    auto compressedFrReader = std::make_unique<CompressedFrameReader>(frameAllocator);
    std::vector<std::unique_ptr<IFrameReader>> frameReaders;
    frameReaders.push_back(std::move(compressedFrReader));
    frameReaders.push_back(std::move(nonCompressedFrReader));
    FrameReader frameReader{std::move(frameReaders)};

    auto passiveDecompr = std::make_unique<PassiveFrameDecompressor>();
    auto deflateDecompr = std::make_unique<DeflateFrameDecompressor>(frameAllocator);
    auto rle24Decompr = std::make_unique<Rle24FrameDecompressor>(frameAllocator);
    std::vector<std::unique_ptr<IFrameDecompressor>> decompressors;
    decompressors.push_back(std::move(deflateDecompr));
    decompressors.push_back(std::move(rle24Decompr));
    decompressors.push_back(std::move(passiveDecompr));
    FrameDecompressor decompressor{std::move(decompressors)};

    AnimationReader animReader{startupAnimDev, splashDev, headerReader, frameReader, decompressor};

    std::unique_ptr<IAnimation> animation = animReader.readStartupAnimation();
    std::unique_ptr<IAnimation> splash = animReader.readSplashAnimation();

    auto animationReady = true;
    auto splashReady = true;

    if (animation == nullptr) {
        EarlyLogE(EARLYMAIN_TAG, "Startup anim is null");
        animationReady = false;
    }
    else {
        EarlyLogI(EARLYMAIN_TAG, "Startup anim OK");
    }

    if (splash == nullptr) {
        EarlyLogE(EARLYMAIN_TAG, "Splash anim is null");
        splashReady = false;
    }
    else {
        EarlyLogI(EARLYMAIN_TAG, "Splash anim OK");
    }

    DrmDevice drmDevice;
    ConnectorInformationHandler connectorInformationHandler(drmDevice);
    CrtcInfoProvider crtcInfoProvider(drmDevice);
    FrameBufferHandler frameBufferHandler(drmDevice);
    DrawManager drawManager;
    EventQueue eventQueue;
    SingleThreadExecutor threadExecutor{};
    std::unique_ptr<IAnimation> splashLastFrame;
    std::unique_ptr<IAnimation> blackScreenSource;
    SubscriptionManager subscriptionManager;

    TimeoutControl timeoutControl{eventQueue};
    Clock clock;
    Timer earlyCameraFinishedTimer{timeoutControl, clock, kEarlyCameraFinishedTimeout};

    EarlyServerSocket earlyServerSocket{SOCKET_NAME};
    SingleThreadExecutor socketThreadExecutor{};
    MessageReceiver messageReceiver(eventQueue, subscriptionManager);
    MessageServer messageServer{earlyServerSocket, socketThreadExecutor};

    const std::string shiftPositionNodePath{"/sys/devices/platform/vcpu-gpio/reverse_shift_vtm"};
    const std::string userStatusNodePath{"/sys/devices/platform/vcpu-gpio/mmi_on_off_vtm"};

    std::shared_ptr<ISysfsNode> shiftPositionNode{
        std::make_shared<SysfsNode>(shiftPositionNodePath, 1)};
    std::shared_ptr<ISysfsNode> userStatusNode{std::make_shared<SysfsNode>(userStatusNodePath, 1)};

    DisplayController displayController{drmDevice, connectorInformationHandler, crtcInfoProvider,
                                        frameBufferHandler, drawManager};

    const int isDisplayControllerFailed = displayController.init();

    if (isDisplayControllerFailed) {
        DisconnectedDisplay disconnectedDisplay{eventQueue};
        BootMarkerDecorator bootMarkerScreenHandler{disconnectedDisplay};
        EarlyMain early_main{eventQueue,
                             eventQueue,
                             subscriptionManager,
                             subscriptionManager,
                             messageServer,
                             messageReceiver,
                             shiftPositionNode,
                             userStatusNode,
                             bootMarkerScreenHandler,
                             disconnectedDisplay,
                             earlyCameraFinishedTimer};
        early_main.start();
    }
    else {
        const auto screenSize = drawManager.getScreenSize();
        blackScreenSource = std::make_unique<BlackScreenSource>(frameAllocator, screenSize.first,
                                                                screenSize.second);
        if (splashReady) {
            splashLastFrame = std::make_unique<SplashLastFrameSource>(*splash);
        }
        else {
            splash = std::make_unique<BlackScreenSource>(frameAllocator, screenSize.first,
                                                         screenSize.second);
            splashLastFrame = std::make_unique<BlackScreenSource>(frameAllocator, screenSize.first,
                                                                  screenSize.second);
        }
        if (!animationReady) {
            animation = std::make_unique<BlackScreenSource>(frameAllocator, screenSize.first,
                                                            screenSize.second);
        }

        std::unordered_map<ScreenHandlerState, std::unique_ptr<ITask>> taskMap;
        constexpr auto SPLASH_UPDATE_TIME_MS = 3000;
        constexpr auto ONE_FRAME_UPDATE_TIME_MS = 0;
        const auto animationUpdateTimeMs = static_cast<int>(1000.F / animation->getHeader().fps);
        taskMap.try_emplace(DISPLAY_BLACK_SCREEN,
                            std::make_unique<Task>(threadExecutor, eventQueue, displayController,
                                                   InEarlyMainEvent::blackScreenDisplayed,
                                                   *blackScreenSource, ONE_FRAME_UPDATE_TIME_MS));
        taskMap.try_emplace(DISPLAY_SPLASH,
                            std::make_unique<Task>(threadExecutor, eventQueue, displayController,
                                                   InEarlyMainEvent::splashTimeout, *splash,
                                                   SPLASH_UPDATE_TIME_MS));
        taskMap.try_emplace(DISPLAY_SPLASH_LAST_FRAME,
                            std::make_unique<Task>(threadExecutor, eventQueue, displayController,
                                                   InEarlyMainEvent::splashTimeout,
                                                   *splashLastFrame, ONE_FRAME_UPDATE_TIME_MS));
        taskMap.try_emplace(DISPLAY_ANIMATION,
                            std::make_unique<Task>(threadExecutor, eventQueue, displayController,
                                                   InEarlyMainEvent::startupAnimationDisplayed,
                                                   *animation, animationUpdateTimeMs));

        TaskManager taskManager{std::move(taskMap)};
        ScreenHandler screenHandler{taskManager, displayController};
        BootMarkerDecorator bootMarkerScreenHandler{screenHandler};
        EarlyMain early_main{eventQueue,
                             eventQueue,
                             subscriptionManager,
                             subscriptionManager,
                             messageServer,
                             messageReceiver,
                             shiftPositionNode,
                             userStatusNode,
                             bootMarkerScreenHandler,
                             screenHandler,
                             earlyCameraFinishedTimer};
        early_main.start();
    }

    return 0;
}
