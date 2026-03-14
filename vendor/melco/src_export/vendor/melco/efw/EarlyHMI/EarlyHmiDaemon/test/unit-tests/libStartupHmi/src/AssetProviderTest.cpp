/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyHMIDaemonLog.h"
#include "LogChecker.h"
#include "VehicleConfigReader.h"
#include <AssetProvider.h>
#include <MockIFileSystemProvider.h>
#include <SystemVarsProvider.h>
#include <cutils/properties.h>
#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

using com::mitsubishielectric::ahu::earlyhmi::lib::AssetProvider;
using com::mitsubishielectric::ahu::earlyhmi::lib::SystemVarsProvider;
using com::mitsubishielectric::ahu::vehicleconfig::impl::VehicleConfigReader;

using testing::_;
using testing::Return;

const std::string ASSETS_ROOT = "/test/hmiassets";
const std::string LK_ASSETS_PATH = "/vendor/etc/BootAnimation/";
const std::string LK_ASSETS_OVERRIDE = "LK_animation/";

void initSystemForTest(MockIFileSystemProvider& fileSystem)
{
    AssetProvider::getInstance().setBaseDir(ASSETS_ROOT);
    VehicleConfigReader::setReaderEnabled(true);
    SystemVarsProvider& systemVarsProvider = SystemVarsProvider::getInstance();
    systemVarsProvider.setDisplayResolution("1024x768");

    EXPECT_CALL(fileSystem, isFileReadable(_)).WillRepeatedly(Return(false));
    systemVarsProvider.setDisplayResolution("");
}

TEST(hmi_asset_provider, getAssetPathDefault)
{
    MockFileSystemHolder fileSystem;
    initSystemForTest(*fileSystem);

    fileSystem->expectReadable(ASSETS_ROOT + "/images/default/default/default/splash.png");
    property_set("persist.sys.locale", "de-DE");  // /images/default/de-DE/default doesn't exist

    AssetProvider& assetProvider = AssetProvider::getInstance();

    std::string path = assetProvider.getAssetPath("splash.png", AssetProvider::Image);

    EXPECT_EQ(path, ASSETS_ROOT + "/images/default/default/default/splash.png");
    clear_property();
}

TEST(hmi_asset_provider, getAssetPathByLang)
{
    MockFileSystemHolder fileSystem;
    initSystemForTest(*fileSystem);

    fileSystem->expectReadable(ASSETS_ROOT + "/images/default/default/default/splash.png");
    fileSystem->expectReadable(ASSETS_ROOT + "/images/default/en-US/default/splash.png");
    property_set("persist.sys.locale", "en-US");

    AssetProvider& assetProvider = AssetProvider::getInstance();

    std::string path = assetProvider.getAssetPath("splash.png", AssetProvider::Image);

    EXPECT_EQ(path, ASSETS_ROOT + "/images/default/en-US/default/splash.png");
    clear_property();
}

TEST(hmi_asset_provider, getAssetPathByBrand)
{
    MockFileSystemHolder fileSystem;
    initSystemForTest(*fileSystem);

    fileSystem->expectReadable(ASSETS_ROOT + "/animations/default/default/default/startup.zip");
    fileSystem->expectReadable(ASSETS_ROOT + "/animations/FIAT/default/default/startup.zip");
    fileSystem->expectReadable(ASSETS_ROOT + "/animations/FIAT/en-US/default/startup.zip");
    property_set("persist.sys.locale", "de-DE");

    AssetProvider& assetProvider = AssetProvider::getInstance();

    std::string path = assetProvider.getAssetPath("startup.zip", AssetProvider::Animation);

    EXPECT_EQ(path, ASSETS_ROOT + "/animations/FIAT/default/default/startup.zip");
    clear_property();
}

TEST(hmi_asset_provider, getAssetPathByBrandAndLang)
{
    MockFileSystemHolder fileSystem;
    initSystemForTest(*fileSystem);

    fileSystem->expectReadable(ASSETS_ROOT + "/animations/default/default/default/startup.zip");
    fileSystem->expectReadable(ASSETS_ROOT + "/animations/FIAT/default/default/startup.zip");
    fileSystem->expectReadable(ASSETS_ROOT + "/animations/FIAT/en-US/default/startup.zip");
    property_set("persist.sys.locale", "en-US");

    AssetProvider& assetProvider = AssetProvider::getInstance();

    std::string path = assetProvider.getAssetPath("startup.zip", AssetProvider::Animation);

    EXPECT_EQ(path, ASSETS_ROOT + "/animations/FIAT/en-US/default/startup.zip");
    clear_property();
}

TEST(hmi_asset_provider, getAssetPathWithoutLang)
{
    MockFileSystemHolder fileSystem;
    initSystemForTest(*fileSystem);

    fileSystem->expectReadable(ASSETS_ROOT + "/images/default/default/default/splash.png");
    property_set("persist.sys.locale", "");
    property_set("ro.product.locale", "");

    AssetProvider& assetProvider = AssetProvider::getInstance();

    std::string path = assetProvider.getAssetPath("splash.png", AssetProvider::Image);

    EXPECT_EQ(path, ASSETS_ROOT + "/images/default/default/default/splash.png");
    clear_property();
}

TEST(hmi_asset_provider, getAssetPathDefaultLangText)
{
    MockFileSystemHolder fileSystem;
    initSystemForTest(*fileSystem);

    fileSystem->expectReadable(ASSETS_ROOT + "/strings/FIAT/default/default/disclaimer.txt");
    property_set("persist.sys.locale", "de-DE");

    AssetProvider& assetProvider = AssetProvider::getInstance();

    std::string path = assetProvider.getAssetPath("disclaimer.txt", AssetProvider::Text);

    EXPECT_EQ(path, ASSETS_ROOT + "/strings/FIAT/default/default/disclaimer.txt");
    clear_property();
}

TEST(hmi_asset_provider, getAssetPathByLangText)
{
    MockFileSystemHolder fileSystem;
    initSystemForTest(*fileSystem);

    fileSystem->expectReadable(ASSETS_ROOT + "/strings/FIAT/default/default/disclaimer.txt");
    fileSystem->expectReadable(ASSETS_ROOT + "/strings/FIAT/en-US/default/disclaimer.txt");
    property_set("persist.sys.locale", "en-US");

    AssetProvider& assetProvider = AssetProvider::getInstance();

    std::string path = assetProvider.getAssetPath("disclaimer.txt", AssetProvider::Text);

    EXPECT_EQ(path, ASSETS_ROOT + "/strings/FIAT/en-US/default/disclaimer.txt");
    clear_property();
}

TEST(hmi_asset_provider, getAssetPathDefaultText)
{
    MockFileSystemHolder fileSystem;
    initSystemForTest(*fileSystem);

    fileSystem->expectReadable(ASSETS_ROOT +
                               "/strings/default/default/default/disclaimerAccept.txt");
    property_set("persist.sys.locale", "de-DE");

    AssetProvider& assetProvider = AssetProvider::getInstance();

    std::string path = assetProvider.getAssetPath("disclaimerAccept.txt", AssetProvider::Text);

    EXPECT_EQ(path, ASSETS_ROOT + "/strings/default/default/default/disclaimerAccept.txt");
    clear_property();
}

TEST(hmi_asset_provider, getAssetPathByLangDefaultBrandText)
{
    MockFileSystemHolder fileSystem;
    initSystemForTest(*fileSystem);

    fileSystem->expectReadable(ASSETS_ROOT +
                               "/strings/default/default/default/disclaimerAccept.txt");
    fileSystem->expectReadable(ASSETS_ROOT + "/strings/default/en-US/default/disclaimerAccept.txt");
    property_set("persist.sys.locale", "en-US");

    AssetProvider& assetProvider = AssetProvider::getInstance();

    std::string path = assetProvider.getAssetPath("disclaimerAccept.txt", AssetProvider::Text);

    EXPECT_EQ(path, ASSETS_ROOT + "/strings/default/en-US/default/disclaimerAccept.txt");
    clear_property();
}

TEST(hmi_asset_provider, getAssetPathFont)
{
    MockFileSystemHolder fileSystem;
    initSystemForTest(*fileSystem);

    fileSystem->expectReadable(ASSETS_ROOT + "/fonts/default/default/default/test.ttf");

    AssetProvider& assetProvider = AssetProvider::getInstance();

    std::string path = assetProvider.getAssetPath("test.ttf", AssetProvider::Font);

    EXPECT_EQ(path, ASSETS_ROOT + "/fonts/default/default/default/test.ttf");
}

TEST(hmi_asset_provider, getAssetPathFontEmptyScrenRes)
{
    MockFileSystemHolder fileSystem;
    initSystemForTest(*fileSystem);

    fileSystem->expectReadable(ASSETS_ROOT + "/fonts/default/default/default/test.ttf");
    fileSystem->expectReadable(ASSETS_ROOT + "/fonts/default/default/1024x768/test.ttf");

    AssetProvider& assetProvider = AssetProvider::getInstance();
    SystemVarsProvider& systemVarsProvider = SystemVarsProvider::getInstance();
    std::string tempResolution = systemVarsProvider.getDisplayResolution();
    systemVarsProvider.setDisplayResolution("");
    std::string path = assetProvider.getAssetPath("test.ttf", AssetProvider::Font);

    EXPECT_EQ(path, ASSETS_ROOT + "/fonts/default/default/default/test.ttf");
}

TEST(hmi_asset_provider, getAssetPathFontScreenRes)
{
    MockFileSystemHolder fileSystem;
    initSystemForTest(*fileSystem);
    SystemVarsProvider& systemVarsProvider = SystemVarsProvider::getInstance();
    systemVarsProvider.setDisplayResolution("1024x768");
    fileSystem->expectReadable(ASSETS_ROOT + "/fonts/default/default/default/test.ttf");
    fileSystem->expectReadable(ASSETS_ROOT + "/fonts/default/default/1024x768/test.ttf");

    AssetProvider& assetProvider = AssetProvider::getInstance();
    std::string path = assetProvider.getAssetPath("test.ttf", AssetProvider::Font);
    EXPECT_EQ(path, ASSETS_ROOT + "/fonts/default/default/1024x768/test.ttf");
    systemVarsProvider.setDisplayResolution("");
}

TEST(hmi_asset_provider, getLKAssetsPath)
{
    MockFileSystemHolder fileSystem;
    initSystemForTest(*fileSystem);

    AssetProvider& assetProvider = AssetProvider::getInstance();
    std::string path = assetProvider.getLkAssetPath("file.img");
    EXPECT_EQ(path, LK_ASSETS_PATH + "file.img");
}

TEST(hmi_asset_provider, getLKAssetsPathOverridden)
{
    MockFileSystemHolder fileSystem;
    initSystemForTest(*fileSystem);

    fileSystem->expectReadable(ASSETS_ROOT + "/" + LK_ASSETS_OVERRIDE + "file.img");

    AssetProvider& assetProvider = AssetProvider::getInstance();
    std::string path = assetProvider.getLkAssetPath("file.img");
    EXPECT_EQ(path, ASSETS_ROOT + "/" + LK_ASSETS_OVERRIDE + "file.img");
}

TEST(hmi_asset_provider, getPropertiesEmptyLocale)
{
    MockFileSystemHolder fileSystem;
    initSystemForTest(*fileSystem);

    fileSystem->expectReadable(ASSETS_ROOT + "/properties/default/default/default/layout.json");
    fileSystem->expectRead(ASSETS_ROOT + "/properties/default/default/default/layout.json",
                           "{\"testProp\": 7}");
    property_set("persist.sys.locale", "");
    property_set("ro.product.locale", "");

    AssetProvider& assetProvider = AssetProvider::getInstance();
    std::shared_ptr<BasicProperties> properties = assetProvider.getProperties("layout.json");

    EXPECT_EQ(7U, properties->getUIntParam("testProp", 8));
    clear_property();
}

TEST(hmi_asset_provider, getPropertiesScreenResIsEmpty)
{
    MockFileSystemHolder fileSystem;
    initSystemForTest(*fileSystem);

    fileSystem->expectReadable(ASSETS_ROOT + "/properties/default/default/default/layout.json");
    fileSystem->expectRead(ASSETS_ROOT + "/properties/default/default/default/layout.json",
                           "{\"testProp\": 7}");

    AssetProvider& assetProvider = AssetProvider::getInstance();
    SystemVarsProvider& systemVarsProvider = SystemVarsProvider::getInstance();
    std::string tempResolution = systemVarsProvider.getDisplayResolution();
    systemVarsProvider.setDisplayResolution("");

    std::shared_ptr<BasicProperties> properties = assetProvider.getProperties("layout.json");
    systemVarsProvider.setDisplayResolution(tempResolution);

    EXPECT_EQ(7U, properties->getUIntParam("testProp", 8));
    systemVarsProvider.setDisplayResolution("");
}

TEST(hmi_asset_provider, getSplashFilePath)
{
    SystemVarsProvider::getInstance().setDisplayResolution("1024x768");
    AssetProvider& assetProvider = AssetProvider::getInstance();
    std::string path = assetProvider.getSplashFilePath();
    EXPECT_EQ(path, LK_ASSETS_PATH + "sp010001.img");
    SystemVarsProvider::getInstance().setDisplayResolution("");
}

TEST(hmi_asset_provider, getStartupAnimationFilePath)
{
    SystemVarsProvider::getInstance().setDisplayResolution("1024x768");
    VehicleConfigReader::setVehicleBrandId(10);
    AssetProvider& assetProvider = AssetProvider::getInstance();
    SystemVarsProvider::getInstance().initVehicleConfig();
    std::string path = assetProvider.getStartupAnimationFilePath();
    EXPECT_EQ(path, LK_ASSETS_PATH + "st100001.img");
    SystemVarsProvider::getInstance().setDisplayResolution("");
}

TEST(hmi_asset_provider, getStartupAnimationFilePath376)
{
    VehicleConfigReader::setVehicleBrandId(10);
    VehicleConfigReader::setVehicleLineConf(111);
    SystemVarsProvider::getInstance().setDisplayResolution("1024x768");
    SystemVarsProvider::getInstance().initVehicleConfig();
    AssetProvider& assetProvider = AssetProvider::getInstance();
    std::string path = assetProvider.getStartupAnimationFilePath();
    EXPECT_EQ(path, LK_ASSETS_PATH + "st10000100.img");
    VehicleConfigReader::setVehicleLineConf(0);
    path = assetProvider.getStartupAnimationFilePath();
    EXPECT_EQ(path, LK_ASSETS_PATH + "st10000100.img");
    VehicleConfigReader::setVehicleLineConf(0);
    SystemVarsProvider::getInstance().initVehicleConfig();
    SystemVarsProvider::getInstance().setDisplayResolution("");
}

TEST(hmi_asset_provider, getShutdownAnimationFilePath)
{
    MockFileSystemHolder fileSystem;
    initSystemForTest(*fileSystem);

    fileSystem->expectReadable(ASSETS_ROOT + "/animations/FIAT/en-US/default/shutdown.img");
    property_set("persist.sys.locale", "en-US");

    AssetProvider& assetProvider = AssetProvider::getInstance();
    std::string path = assetProvider.getShutdownAnimationFilePath();
    EXPECT_EQ(path, ASSETS_ROOT + "/animations/FIAT/en-US/default/shutdown.img");
    clear_property();
}

TEST(hmi_asset_provider, getShutdownAnimationFilePath376)
{
    MockFileSystemHolder fileSystem;
    initSystemForTest(*fileSystem);

    fileSystem->expectReadable(ASSETS_ROOT + "/animations/FIAT/default/1024x768/shutdown.img");
    fileSystem->expectReadable(ASSETS_ROOT + "/animations/FIAT_376/default/1024x768/shutdown.img");

    SystemVarsProvider& systemVarsProvider = SystemVarsProvider::getInstance();
    systemVarsProvider.setDisplayResolution("1024x768");

    VehicleConfigReader::setVehicleLineConf(111);
    systemVarsProvider.initVehicleConfig();
    AssetProvider& assetProvider = AssetProvider::getInstance();
    std::string path = assetProvider.getShutdownAnimationFilePath();
    EXPECT_EQ(path, ASSETS_ROOT + "/animations/FIAT_376/default/1024x768/shutdown.img");
    VehicleConfigReader::setVehicleLineConf(0);
    systemVarsProvider.initVehicleConfig();
    systemVarsProvider.setDisplayResolution("");
}

TEST(hmi_asset_provider, getGetVehicleBrandZero)
{
    VehicleConfigReader::setReaderEnabled(true);
    VehicleConfigReader::setVehicleBrandId(0);
    SystemVarsProvider::getInstance().setDisplayResolution("1024x768");
    AssetProvider& assetProvider = AssetProvider::getInstance();
    SystemVarsProvider::getInstance().initVehicleConfig();
    std::string path = assetProvider.getStartupAnimationFilePath();
    EXPECT_EQ(path, LK_ASSETS_PATH + "st010001.img");
    SystemVarsProvider::getInstance().setDisplayResolution("");
}

TEST(hmi_asset_provider, getStartupAnimationFilePathPNet)
{
    VehicleConfigReader::setReaderEnabled(true);
    VehicleConfigReader::setVehicleBrandIdPNet(1);
    VehicleConfigReader::setCANArchitecture(3);
    VehicleConfigReader::setAudioBrandIdPNet(1);
    SystemVarsProvider::getInstance().setDisplayResolution("1024x768");
    SystemVarsProvider::getInstance().initVehicleConfig();
    auto assetProvider = new AssetProvider(ASSETS_ROOT);
    std::string path = assetProvider->getStartupAnimationFilePath();
    EXPECT_EQ(path, LK_ASSETS_PATH + "st081001.img");
    // reset proxi
    VehicleConfigReader::setAudioBrandIdPNet(0);
    VehicleConfigReader::setCANArchitecture(1);
    SystemVarsProvider::getInstance().setDisplayResolution("");
}

TEST(hmi_asset_provider, getStartupAnimationFilePathPNetUnbranded)
{
    VehicleConfigReader::setReaderEnabled(true);
    VehicleConfigReader::setVehicleBrandIdPNet(0);
    VehicleConfigReader::setCANArchitecture(3);
    VehicleConfigReader::setAudioBrandIdPNet(1);
    SystemVarsProvider::getInstance().setDisplayResolution("1024x768");
    SystemVarsProvider::getInstance().initVehicleConfig();
    auto assetProvider = new AssetProvider(ASSETS_ROOT);
    std::string path = assetProvider->getStartupAnimationFilePath();
    EXPECT_EQ(path, LK_ASSETS_PATH + "st991001.img");
    // reset proxi
    VehicleConfigReader::setAudioBrandIdPNet(0);
    VehicleConfigReader::setCANArchitecture(1);
    SystemVarsProvider::getInstance().setDisplayResolution("");
}

TEST(hmi_asset_provider, getStartupAnimationFilePathAtl)
{
    VehicleConfigReader::setReaderEnabled(true);
    VehicleConfigReader::setVehicleBrandId(1);
    VehicleConfigReader::setCANArchitecture(0);
    SystemVarsProvider::getInstance().setDisplayResolution("1024x768");
    SystemVarsProvider::getInstance().initVehicleConfig();
    auto assetProvider = new AssetProvider(ASSETS_ROOT);
    std::string path = assetProvider->getStartupAnimationFilePath();
    EXPECT_EQ(path, LK_ASSETS_PATH + "st010001.img");
    // reset proxi
    VehicleConfigReader::setCANArchitecture(1);
    SystemVarsProvider::getInstance().setDisplayResolution("");
}

TEST(hmi_asset_provider, getStartupAnimationFileUnknownPathCANArch)
{
    VehicleConfigReader::setReaderEnabled(true);
    VehicleConfigReader::setVehicleBrandId(1);
    VehicleConfigReader::setCANArchitecture(0);
    SystemVarsProvider::getInstance().setDisplayResolution("1024x768");
    SystemVarsProvider::getInstance().initVehicleConfig();
    auto assetProvider = new AssetProvider(ASSETS_ROOT);
    std::string path = assetProvider->getStartupAnimationFilePath();
    EXPECT_EQ(path, LK_ASSETS_PATH + "st010001.img");
    // reset proxi
    VehicleConfigReader::setCANArchitecture(1);
    SystemVarsProvider::getInstance().setDisplayResolution("");
}

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
