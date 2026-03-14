/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyHMIDaemonLog.h"
#include "LogChecker.h"
#include "VehicleConfigReader.h"
#include <SystemVarsProvider.h>
#include <cutils/properties.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

using com::mitsubishielectric::ahu::earlyhmi::impl::LogId::
    SystemVarsProvider_getCANArchitectureId_failed_to_create_reader;
using com::mitsubishielectric::ahu::earlyhmi::impl::LogId::
    SystemVarsProvider_getCANArchitectureId_failed_to_read_proxi;
using com::mitsubishielectric::ahu::earlyhmi::impl::LogId::
    SystemVarsProvider_initVehicleConfigProvider_Default;
using com::mitsubishielectric::ahu::earlyhmi::impl::LogId::
    SystemVarsProvider_initVehicleConfigProvider_PNet;
using com::mitsubishielectric::ahu::earlyhmi::impl::LogId::
    VehicleConfigProvider_getAudioBrandId_ret;
using com::mitsubishielectric::ahu::earlyhmi::impl::LogId::
    VehicleConfigProvider_getSdarsPresence_ret;
using com::mitsubishielectric::ahu::earlyhmi::impl::LogId::
    VehicleConfigProvider_getVehicleBrandId_ret;
using com::mitsubishielectric::ahu::earlyhmi::impl::LogId::
    VehicleConfigProvider_readProxi_failed_to_create_reader;
using com::mitsubishielectric::ahu::earlyhmi::impl::LogId::
    VehicleConfigProvider_readProxi_failed_to_read_proxi;
using com::mitsubishielectric::ahu::earlyhmi::impl::LogId::
    VehicleConfigProviderPNet_getVehicleBrandId_ret;
using com::mitsubishielectric::ahu::earlyhmi::lib::SystemVarsProvider;
using ::com::mitsubishielectric::ahu::earlyhmi::test::getLogChecker;
using com::mitsubishielectric::ahu::vehicleconfig::impl::VehicleConfigReader;

class System_Vars_Provider : public ::testing::Test {
protected:
    static void SetUpTestCase(){};
    static void TearDownTestCase(){};
};

TEST(hmi_asset_provider, getVehicleBrand)
{
    SystemVarsProvider& systemVarsProvider = SystemVarsProvider::getInstance();
    VehicleConfigReader::setReaderEnabled(true);
    VehicleConfigReader::setVehicleBrandId(10);
    getLogChecker().clear();
    systemVarsProvider.initVehicleConfig();
    std::string brand = systemVarsProvider.getVehicleBrand();
    EXPECT_TRUE(getLogChecker().check(VehicleConfigProvider_getVehicleBrandId_ret));
    EXPECT_EQ(brand, "JEEP");
}

TEST(hmi_asset_provider, getVehicleBrandWithoutReader)
{
    SystemVarsProvider& systemVarsProvider = SystemVarsProvider::getInstance();
    VehicleConfigReader::setReaderEnabled(false);
    getLogChecker().clear();
    systemVarsProvider.initVehicleConfig();
    std::string brand = systemVarsProvider.getVehicleBrand();
    EXPECT_TRUE(
        getLogChecker().check(SystemVarsProvider_getCANArchitectureId_failed_to_create_reader));
    EXPECT_EQ(brand, "FIAT");
}

TEST(hmi_asset_provider, getVehicleBrandGetByteError)
{
    SystemVarsProvider& systemVarsProvider = SystemVarsProvider::getInstance();
    VehicleConfigReader::setReaderEnabled(true);
    VehicleConfigReader::setGetByteError(1);
    getLogChecker().clear();
    systemVarsProvider.initVehicleConfig();
    std::string brand = systemVarsProvider.getVehicleBrand();
    EXPECT_TRUE(getLogChecker().check(VehicleConfigProvider_readProxi_failed_to_read_proxi));
    ASSERT_EQ(brand, "FIAT");
    VehicleConfigReader::setGetByteError(0);
}

TEST(hmi_asset_provider, getVehicleBrandGreaterThanMax)
{
    SystemVarsProvider& systemVarsProvider = SystemVarsProvider::getInstance();
    VehicleConfigReader::setReaderEnabled(true);
    VehicleConfigReader::setVehicleBrandId(20);
    getLogChecker().clear();
    systemVarsProvider.initVehicleConfig();
    std::string brand = systemVarsProvider.getVehicleBrand();
    EXPECT_TRUE(getLogChecker().check(VehicleConfigProvider_getVehicleBrandId_ret));
    EXPECT_EQ(brand, "FIAT");
}

TEST(hmi_asset_provider, getAndroidLocalePersist)
{
    property_set("ro.product.locale", "en-US");
    property_set("persist.sys.locale", "de-DE");
    SystemVarsProvider& systemVarsProvider = SystemVarsProvider::getInstance();

    std::string locale = systemVarsProvider.getAndroidLocale();

    EXPECT_EQ(locale, "de-DE");
    clear_property();
}

TEST(hmi_asset_provider, getAndroidLocaleReadonly)
{
    property_set("ro.product.locale", "en-US");
    property_set("persist.sys.locale", "");
    SystemVarsProvider& systemVarsProvider = SystemVarsProvider::getInstance();

    std::string locale = systemVarsProvider.getAndroidLocale();

    EXPECT_EQ(locale, "en-US");

    // need for other tests
    clear_property();
}

TEST(hmi_asset_provider, getDisplayResolution)
{
    SystemVarsProvider& systemVarsProvider = SystemVarsProvider::getInstance();
    systemVarsProvider.setDisplayResolution("1280x768");

    ASSERT_EQ(systemVarsProvider.getDisplayResolution(), "1280x768");
    SystemVarsProvider::getInstance().setDisplayResolution("");
}

TEST(hmi_asset_provider, getAudioBrandIdFailedToReadProxi)
{
    SystemVarsProvider& systemVarsProvider = SystemVarsProvider::getInstance();
    VehicleConfigReader::setReaderEnabled(true);
    VehicleConfigReader::setGetByteError(1);
    getLogChecker().clear();
    systemVarsProvider.initVehicleConfig();
    uint8_t audioBrand = systemVarsProvider.getAudioBrandId();
    EXPECT_TRUE(getLogChecker().check(VehicleConfigProvider_readProxi_failed_to_read_proxi));
    EXPECT_EQ(audioBrand, 0);
    VehicleConfigReader::setGetByteError(0);
}

TEST(hmi_asset_provider, getAudioBrandId)
{
    SystemVarsProvider& systemVarsProvider = SystemVarsProvider::getInstance();
    VehicleConfigReader::setReaderEnabled(true);
    getLogChecker().clear();
    systemVarsProvider.initVehicleConfig();
    uint8_t brand = systemVarsProvider.getAudioBrandId();
    EXPECT_TRUE(getLogChecker().check(VehicleConfigProvider_getAudioBrandId_ret));
    EXPECT_EQ(brand, 0);
}

TEST(hmi_asset_provider, getSdarsPresencePresent)
{
    SystemVarsProvider& systemVarsProvider = SystemVarsProvider::getInstance();
    VehicleConfigReader::setReaderEnabled(true);
    VehicleConfigReader::setSdarsPresence(true);
    getLogChecker().clear();
    systemVarsProvider.initVehicleConfig();
    bool present = systemVarsProvider.getSdarsPresence();
    EXPECT_TRUE(getLogChecker().check(VehicleConfigProvider_getSdarsPresence_ret));
    EXPECT_EQ(present, true);
}

TEST(hmi_asset_provider, getSdarsPresenceFalse)
{
    SystemVarsProvider& systemVarsProvider = SystemVarsProvider::getInstance();
    VehicleConfigReader::setReaderEnabled(true);
    VehicleConfigReader::setSdarsPresence(false);
    getLogChecker().clear();
    systemVarsProvider.initVehicleConfig();
    bool present = systemVarsProvider.getSdarsPresence();
    EXPECT_TRUE(getLogChecker().check(VehicleConfigProvider_getSdarsPresence_ret));
    EXPECT_EQ(present, false);
    VehicleConfigReader::setSdarsPresence(true);
}

TEST(hmi_asset_provider, getSdarsPresenceFailedToReadProxi)
{
    SystemVarsProvider& systemVarsProvider = SystemVarsProvider::getInstance();
    VehicleConfigReader::setReaderEnabled(true);
    VehicleConfigReader::setGetByteError(1);
    getLogChecker().clear();
    systemVarsProvider.initVehicleConfig();
    bool sdarsPresence = systemVarsProvider.getSdarsPresence();
    EXPECT_TRUE(getLogChecker().check(VehicleConfigProvider_readProxi_failed_to_read_proxi));
    EXPECT_EQ(sdarsPresence, false);
    VehicleConfigReader::setGetByteError(0);
}

TEST(hmi_asset_provider, getDisplayResolutionId)
{
    SystemVarsProvider& systemVarsProvider = SystemVarsProvider::getInstance();
    systemVarsProvider.setDisplayResolution("1024x768");
    std::string displayResolutionId = systemVarsProvider.getDisplayResolutionId();
    EXPECT_EQ(displayResolutionId, "1");
    systemVarsProvider.setDisplayResolution("1200x1200");
    displayResolutionId = systemVarsProvider.getDisplayResolutionId();
    EXPECT_EQ(displayResolutionId, "0");
    SystemVarsProvider::getInstance().setDisplayResolution("");
}

TEST(hmi_asset_provider, getCANArchitectureId)
{
    SystemVarsProvider& systemVarsProvider = SystemVarsProvider::getInstance();
    VehicleConfigReader::setReaderEnabled(true);
    // set CAN architecture to Atl
    VehicleConfigReader::setCANArchitecture(1);
    systemVarsProvider.initVehicleConfig();
    int8_t canArchitecture = systemVarsProvider.getCANArchitectureId();
    EXPECT_EQ(canArchitecture, 1);
    // set CAN architecture to PNEt
    VehicleConfigReader::setCANArchitecture(3);
    systemVarsProvider.initVehicleConfig();
    canArchitecture = systemVarsProvider.getCANArchitectureId();
    EXPECT_EQ(canArchitecture, 3);
}

TEST(hmi_asset_provider, getCANArchitectureIdFailedToCreateReader)
{
    SystemVarsProvider& systemVarsProvider = SystemVarsProvider::getInstance();
    VehicleConfigReader::setReaderEnabled(false);
    getLogChecker().clear();
    systemVarsProvider.initVehicleConfig();
    uint8_t canArchitecture = systemVarsProvider.getCANArchitectureId();
    EXPECT_TRUE(
        getLogChecker().check(SystemVarsProvider_getCANArchitectureId_failed_to_create_reader));
}

TEST(hmi_asset_provider, getCANArchitectureIdReadProxiError)
{
    SystemVarsProvider& systemVarsProvider = SystemVarsProvider::getInstance();
    VehicleConfigReader::setReaderEnabled(true);
    VehicleConfigReader::setGetByteError(1);
    VehicleConfigReader::setCANArchitecture(0);
    getLogChecker().clear();
    systemVarsProvider.initVehicleConfig();
    uint8_t canArchitecture = systemVarsProvider.getCANArchitectureId();
    EXPECT_TRUE(
        getLogChecker().check(SystemVarsProvider_getCANArchitectureId_failed_to_read_proxi));
    EXPECT_EQ(canArchitecture, 0);
    VehicleConfigReader::setGetByteError(0);
}
TEST_F(System_Vars_Provider, getVehicleBrandPNet)
{
    VehicleConfigReader::setReaderEnabled(true);
    VehicleConfigReader::setVehicleBrandIdPNet(1);
    VehicleConfigReader::setCANArchitecture(3);
    getLogChecker().clear();
    SystemVarsProvider* systemVarsProvider = new SystemVarsProvider();
    uint8_t vehicleBrand = systemVarsProvider->getVehicleBrandId();
    EXPECT_TRUE(getLogChecker().check(SystemVarsProvider_initVehicleConfigProvider_PNet));
    EXPECT_EQ(vehicleBrand, 8);
}

TEST_F(System_Vars_Provider, getVehicleBrandUnknownCANArchi)
{
    VehicleConfigReader::setReaderEnabled(true);
    VehicleConfigReader::setVehicleBrandId(2);
    VehicleConfigReader::setCANArchitecture(0);
    getLogChecker().clear();
    SystemVarsProvider* systemVarsProvider = new SystemVarsProvider();
    uint8_t vehicleBrand = systemVarsProvider->getVehicleBrandId();
    EXPECT_TRUE(getLogChecker().check(SystemVarsProvider_initVehicleConfigProvider_Default));
    EXPECT_EQ(vehicleBrand, 2);
}

TEST_F(System_Vars_Provider, getAudioBrandPNet)
{
    VehicleConfigReader::setReaderEnabled(true);
    VehicleConfigReader::setVehicleBrandId(2);
    VehicleConfigReader::setVehicleBrandIdPNet(1);
    VehicleConfigReader::setAudioBrandId(1);
    VehicleConfigReader::setAudioBrandIdPNet(3);
    VehicleConfigReader::setCANArchitecture(3);
    getLogChecker().clear();
    SystemVarsProvider* systemVarsProvider = new SystemVarsProvider();
    uint8_t audioBrand = systemVarsProvider->getAudioBrandId();
    EXPECT_TRUE(getLogChecker().check(SystemVarsProvider_initVehicleConfigProvider_PNet));
    EXPECT_EQ(audioBrand, 3);
    // reset proxi
    VehicleConfigReader::setVehicleBrandId(0);
    VehicleConfigReader::setVehicleBrandIdPNet(0);
    VehicleConfigReader::setAudioBrandId(0);
    VehicleConfigReader::setAudioBrandIdPNet(0);
    VehicleConfigReader::setCANArchitecture(1);
}

TEST_F(System_Vars_Provider, getSdarsPresencePNet)
{
    VehicleConfigReader::setReaderEnabled(true);
    VehicleConfigReader::setSdarsPresence(false);
    VehicleConfigReader::setSdarsPresencePNet(true);
    VehicleConfigReader::setCANArchitecture(3);
    getLogChecker().clear();
    SystemVarsProvider* systemVarsProvider = new SystemVarsProvider();
    bool sdarsPresence = systemVarsProvider->getSdarsPresence();
    EXPECT_TRUE(getLogChecker().check(SystemVarsProvider_initVehicleConfigProvider_PNet));
    EXPECT_EQ(sdarsPresence, true);
    // reset proxi
    VehicleConfigReader::setSdarsPresence(false);
    VehicleConfigReader::setSdarsPresencePNet(false);
}

TEST_F(System_Vars_Provider, getVehicleBrandPNetUnbranded)
{
    VehicleConfigReader::setReaderEnabled(true);
    VehicleConfigReader::setVehicleBrandIdPNet(0);
    VehicleConfigReader::setCANArchitecture(3);
    getLogChecker().clear();
    SystemVarsProvider* systemVarsProvider = new SystemVarsProvider();
    uint8_t vehicleBrand = systemVarsProvider->getVehicleBrandId();
    EXPECT_TRUE(getLogChecker().check(SystemVarsProvider_initVehicleConfigProvider_PNet));
    EXPECT_EQ(vehicleBrand, 0);
}

TEST_F(System_Vars_Provider, getVehicleBrandPNetUnknown)
{
    VehicleConfigReader::setReaderEnabled(true);
    VehicleConfigReader::setVehicleBrandIdPNet(4);
    VehicleConfigReader::setCANArchitecture(3);
    getLogChecker().clear();
    SystemVarsProvider* systemVarsProvider = new SystemVarsProvider();
    uint8_t vehicleBrand = systemVarsProvider->getVehicleBrandId();
    EXPECT_TRUE(getLogChecker().check(VehicleConfigProviderPNet_getVehicleBrandId_ret));
    EXPECT_TRUE(getLogChecker().check(SystemVarsProvider_initVehicleConfigProvider_PNet));
    EXPECT_EQ(vehicleBrand, 1);
}

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
