/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DisclaimerScreenProperties.h"
#include "EGLWindowManagerAndroid.h"
#include "app_consts.h"
#include <BootAnimationBase.h>
#include <ColorLayerComponent.h>
#include <EventQueue.h>
#include <MockIArchiveReaderImg.h>
#include <PlatformIntegration.h>
#include <SystemVarsProvider.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace test {

using ::testing::_;
using ::testing::Return;

using ::com::mitsubishielectric::ahu::earlyhmi::impl::DisclaimerScreenProperties;
using ::com::mitsubishielectric::ahu::earlyhmi::impl::appconsts::PARTS_ID_ACCEPT_BUTTON;
using namespace com::mitsubishielectric::ahu::earlyhmi::lib;

namespace testconst {
static const int UNKNOWN_PLATFORM = -1;
};

static const int32_t STUB_WIDTH = 1280;
static const int32_t STUB_HEIGHT = 768;

class MockEGLWindowManagerAndroid : public EGLWindowManagerAndroid {
    int32_t getWidth() const override { return STUB_WIDTH; }

    int32_t getHeight() const override { return STUB_HEIGHT; }
};

TEST(libStartupHMI_Platform_Integration, PlatformIntegrationGetPlatformByEnum)
{
    EXPECT_EQ(strcmp(PlatformIntegration::getPlatformByEnum(PlatformAndroid), "Android     "), 0);
    EXPECT_EQ(strcmp(PlatformIntegration::getPlatformByEnum(PlatformEarlyDrm), "EarlyDrm    "), 0);
    EXPECT_NE(
        strcmp(PlatformIntegration::getPlatformByEnum((PlatformType_t)testconst::UNKNOWN_PLATFORM),
               "Unknown    "),
        0);
}

TEST(libStartupHMI_Platform_Integration, PlatformIntegrationCreateEGLWindowManager)
{
    EXPECT_NE(PlatformIntegration::CreateEGLWindowManager(PlatformAndroid), nullptr);
    EXPECT_EQ(
        PlatformIntegration::CreateEGLWindowManager((PlatformType_t)testconst::UNKNOWN_PLATFORM),
        nullptr);
}

TEST(libStartupHMI_Platform_Integration, PlatformIntegrationCreateInputEventMonitor)
{
    std::shared_ptr<EventQueue> queue;
    EXPECT_NE(PlatformIntegration::CreateInputEventMonitor(PlatformAndroid, queue, 0, 0), nullptr);
    EXPECT_NE(PlatformIntegration::CreateInputEventMonitor(PlatformEarlyDrm, queue, 0, 0), nullptr);
    EXPECT_EQ(PlatformIntegration::CreateInputEventMonitor(
                  (PlatformType_t)testconst::UNKNOWN_PLATFORM, queue, 0, 0),
              nullptr);
}

TEST(libStartupHMI_Platform_Integration, PlatformIntegrationCreateImageDrawer)
{
    auto drawDestinationAndroid = std::make_shared<MockEGLWindowManagerAndroid>();

    std::shared_ptr<ImageComponent> image;
    std::shared_ptr<ImageLoader> imageLoader;
    EXPECT_NE(PlatformIntegration::CreateImageDrawer(PlatformAndroid, image, drawDestinationAndroid,
                                                     imageLoader),
              nullptr);
    EXPECT_EQ(PlatformIntegration::CreateImageDrawer((PlatformType_t)testconst::UNKNOWN_PLATFORM,
                                                     image, drawDestinationAndroid, imageLoader),
              nullptr);
}

TEST(libStartupHMI_Platform_Integration, PlatformIntegrationCreateButtonDrawer)
{
    auto drawDestinationAndroid = std::make_shared<MockEGLWindowManagerAndroid>();

    std::shared_ptr<AbstractButton> button;
    std::shared_ptr<ImageLoader> imageLoader;
    EXPECT_NE(PlatformIntegration::CreateButtonDrawer(PlatformAndroid, button,
                                                      drawDestinationAndroid, imageLoader),
              nullptr);
    EXPECT_EQ(PlatformIntegration::CreateButtonDrawer((PlatformType_t)testconst::UNKNOWN_PLATFORM,
                                                      button, drawDestinationAndroid, imageLoader),
              nullptr);
}

TEST(libStartupHMI_Platform_Integration, PlatformIntegrationCreateColorLayerDrawer)
{
    auto drawDestinationAndroid = std::make_shared<MockEGLWindowManagerAndroid>();

    std::shared_ptr<ColorLayerComponent> component =
        std::make_shared<ColorLayerComponent>(0, 0, 0, true, 0x00000000);
    EXPECT_NE(PlatformIntegration::CreateColorLayerDrawer(PlatformAndroid, component,
                                                          drawDestinationAndroid),
              nullptr);
    EXPECT_EQ(PlatformIntegration::CreateColorLayerDrawer(
                  (PlatformType_t)testconst::UNKNOWN_PLATFORM, component, drawDestinationAndroid),
              nullptr);
}

TEST(libStartupHMI_Platform_Integration, PlatformIntegrationCreateTextDrawer)
{
    auto drawDestinationAndroid = std::make_shared<MockEGLWindowManagerAndroid>();

    TextProperties properties;
    std::shared_ptr<TextComponent> component =
        std::make_shared<TextComponent>(1, properties, true, 0);

    EXPECT_NE(
        PlatformIntegration::CreateTextDrawer(PlatformAndroid, component, drawDestinationAndroid),
        nullptr);
    EXPECT_EQ(PlatformIntegration::CreateTextDrawer((PlatformType_t)testconst::UNKNOWN_PLATFORM,
                                                    component, drawDestinationAndroid),
              nullptr);
}

TEST(libStartupHMI_Platform_Integration, PlatformIntegrationCreateTextButtonDrawer)
{
    auto drawDestinationAndroid = std::make_shared<MockEGLWindowManagerAndroid>();

    SystemVarsProvider& system = SystemVarsProvider::getInstance();
    DisclaimerScreenProperties layout(
        *AssetProvider::getInstance().getProperties("disclaimer-layout.json"));
    std::shared_ptr<ImageLoader> imageLoader;
    std::shared_ptr<TextButton> component = std::make_shared<TextButton>(
        PARTS_ID_ACCEPT_BUTTON, true, "acceptButton.png", "acceptButtonPush.png",
        *layout.getAcceptText(), *layout.getAcceptPushedText());

    EXPECT_NE(PlatformIntegration::CreateTextButtonDrawer(PlatformAndroid, component,
                                                          drawDestinationAndroid, imageLoader),
              nullptr);
    EXPECT_EQ(
        PlatformIntegration::CreateTextButtonDrawer((PlatformType_t)testconst::UNKNOWN_PLATFORM,
                                                    component, drawDestinationAndroid, imageLoader),
        nullptr);
}

TEST(libStartupHMI_Platform_Integration, PlatformIntegrationCreateBootAnimation)
{
    MockArchiveReaderImgHolder mArchiveReader;
    EXPECT_CALL(*mArchiveReader, readFile(_)).WillOnce(Return(nullptr));

    EXPECT_NE(PlatformIntegration::CreateBootAnimation(
                  PlatformAndroid, AssetProvider::getInstance().getStartupAnimationFilePath()),
              nullptr);

    EXPECT_CALL(*mArchiveReader, readFile(_)).WillOnce(Return(nullptr));
    EXPECT_NE(PlatformIntegration::CreateBootAnimation(
                  PlatformAndroid, AssetProvider::getInstance().getStartupAnimationFilePath()),
              nullptr);
    EXPECT_EQ(PlatformIntegration::CreateBootAnimation(
                  (PlatformType_t)testconst::UNKNOWN_PLATFORM,
                  AssetProvider::getInstance().getStartupAnimationFilePath()),
              nullptr);
}

}  // namespace test
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
