/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AssetProvider.h"
#include "BasicProperties.h"
#include "EarlyHMIDaemonLog.h"
#include "ResourcePathProviderPNet.h"
#include "SystemContext.h"
#include "SystemVarsProvider.h"
#include <string>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

const std::string DEFAULT_BRAND = "default";
const std::string DEFAULT_LOCALE = "default";
const std::string DEFAULT_SCREEN_RESOLUTION = "default";

const std::string LK_ASSETS_BASE = "/vendor/etc/BootAnimation/";
const std::string LK_ASSETS_OVERRIDE = "LK_animation/";

const int8_t CAN_ARCHI_ATL = 1;
const int8_t CAN_ARCHI_PNET = 3;

AssetProvider::AssetProvider()
    : m_brand(SystemVarsProvider::getInstance().getVehicleBrand())
    , m_BaseDirMap({{Animation, "animations"},
                    {Image, "images"},
                    {Font, "fonts"},
                    {Text, "strings"},
                    {Properties, "properties"}})
    , m_resourcePathProvider()
{
    initResourcePathProvider();
}

std::string AssetProvider::getAssetPath(const std::string& assetName,
                                        AssetProvider::AssetType assetType)
{
    std::string assetPath;

    std::string brandName =
        (assetName == "shutdown.img" &&
         SystemVarsProvider::getInstance().getVehicleLineConfigId() == VEHICLE_LINE_376)
            ? "FIAT_376"
            : m_brand;

    MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::AssetProvider_get_asset_info, assetName);

    assetPath = getPathForBrand(brandName, assetName, assetType);

    if (assetPath.empty()) {
        assetPath = getPathForBrand(DEFAULT_BRAND, assetName, assetType);
    }

    MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::AssetProvider_found_asset_info, assetPath);

    return assetPath;
}  // LCOV_EXCL_LINE

std::string AssetProvider::getPathForBrand(const std::string& brand,
                                           const std::string& assetName,
                                           AssetType assetType)
{
    std::string locale = SystemVarsProvider::getInstance().getAndroidLocale();
    std::string assetPath;

    if (!locale.empty()) {
        assetPath = getPathForLocale(brand, locale, assetName, assetType);
    }
    if (assetPath.empty()) {
        assetPath = getPathForLocale(brand, DEFAULT_LOCALE, assetName, assetType);
    }

    return assetPath;
}  // LCOV_EXCL_LINE

std::string AssetProvider::getPathForLocale(const std::string& brand,
                                            const std::string& locale,
                                            const std::string& assetName,
                                            AssetType assetType)
{
    std::string screenRes = SystemVarsProvider::getInstance().getDisplayResolution();
    std::string assetPath;

    if (!screenRes.empty()) {
        assetPath = getPathForScreenRes(brand, locale, screenRes, assetName, assetType);
    }
    if (assetPath.empty()) {
        assetPath =
            getPathForScreenRes(brand, locale, DEFAULT_SCREEN_RESOLUTION, assetName, assetType);
    }

    return assetPath;
}  // LCOV_EXCL_LINE

std::string AssetProvider::getPathForScreenRes(const std::string& brand,
                                               const std::string& locale,
                                               const std::string& screenRes,
                                               const std::string& assetName,
                                               AssetType assetType)
{
    std::string assetPath;
    assetPath = m_baseDir + '/' + m_BaseDirMap[assetType] + '/' + brand + '/' + locale + '/' +
                screenRes + '/' + assetName;

    bool pathGood = SystemContext::getFileSystemProvider().isFileReadable(assetPath);

    MLOGD(impl::LogFuncId::EARLYHMI, impl::LogId::AssetProvider_check_asset_path_debug,
          (uint32_t)pathGood, assetPath);

    return pathGood ? assetPath : std::string();
}

AssetProvider& AssetProvider::getInstance()
{
    static AssetProvider instance;  // LCOV_EXCL_LINE
    return instance;
}

std::shared_ptr<BasicProperties> AssetProvider::getProperties(const std::string& assetName)
{
    auto resultProperties = std::make_shared<BasicProperties>();

    updatePropertiesForBrand(*resultProperties, DEFAULT_BRAND, assetName);
    updatePropertiesForBrand(*resultProperties, m_brand, assetName);

    return resultProperties;
}  // LCOV_EXCL_LINE

void AssetProvider::updatePropertiesForBrand(BasicProperties& properties,
                                             const std::string& brand,
                                             const std::string& assetName)
{
    updatePropertiesForLocale(properties, brand, DEFAULT_LOCALE, assetName);

    std::string locale = SystemVarsProvider::getInstance().getAndroidLocale();
    if (!locale.empty()) {
        updatePropertiesForLocale(properties, brand,
                                  SystemVarsProvider::getInstance().getAndroidLocale(), assetName);
    }
}

void AssetProvider::updatePropertiesForLocale(BasicProperties& properties,
                                              const std::string& brand,
                                              const std::string& locale,
                                              const std::string& assetName)
{
    updatePropertiesForScreenRes(properties, brand, locale, DEFAULT_SCREEN_RESOLUTION, assetName);

    std::string screenRes = SystemVarsProvider::getInstance().getDisplayResolution();
    if (!screenRes.empty()) {
        updatePropertiesForScreenRes(properties, brand, locale, screenRes, assetName);
    }
}

void AssetProvider::updatePropertiesForScreenRes(BasicProperties& properties,
                                                 const std::string& brand,
                                                 const std::string& locale,
                                                 const std::string& screenRes,
                                                 const std::string& assetName)
{
    std::string assetPath = getPathForScreenRes(brand, locale, screenRes, assetName, Properties);

    if (!assetPath.empty()) {
        BasicProperties additionalProperties;
        std::string jsonString;

        SystemContext::getFileSystemProvider().readString(assetPath, jsonString);
        additionalProperties.readFrom(jsonString);

        properties.overrideWith(additionalProperties);
    }
}

/*!
 * @brief creates splash/animation path from filename
 * @return Full splash or animation file path
 */
const std::string AssetProvider::getLkAssetPath(const std::string& assetName)
{
    std::string assetPath = m_baseDir + '/' + LK_ASSETS_OVERRIDE + assetName;

    if (SystemContext::getFileSystemProvider().isFileReadable(assetPath)) {
        return assetPath;
    }

    return LK_ASSETS_BASE + assetName;
}

/*!
 * @brief creates splash filename according to proxy configuration
 * @return Splash Animation filename
 */
const std::string AssetProvider::getSplashFilePath()
{
    std::string filename = m_resourcePathProvider->getSplashFileName();

    std::string ret = getLkAssetPath(filename);
    MLOGD(impl::LogFuncId::EARLYHMI, impl::LogId::AssetProvider_getSplashFilePath, ret);
    return ret;
}  // LCOV_EXCL_LINE

/*!
 * @brief creates StartupAnimation filename according to vehicle brand and display resolution
 * @return StartupAnimation filename
 */
const std::string AssetProvider::getStartupAnimationFilePath()
{
    std::string filename = m_resourcePathProvider->getStartupAnimationFileName();

    std::string ret = getLkAssetPath(filename);
    MLOGD(impl::LogFuncId::EARLYHMI, impl::LogId::AssetProvider_getStartupAnimationFilePath, ret);
    return ret;
}  // LCOV_EXCL_LINE

/*!
 * @brief creates ShutdownAnimation filename according to proxy configuration
 * @return StartupAnimation filename
 */
const std::string AssetProvider::getShutdownAnimationFilePath()
{
    std::string ret = getAssetPath("shutdown.img", AssetProvider::Animation);
    MLOGD(impl::LogFuncId::EARLYHMI, impl::LogId::AssetProvider_getShutdownAnimationFilePath, ret);
    return ret;
}  // LCOV_EXCL_LINE

void AssetProvider::initResourcePathProvider()
{
    int8_t canArchitecture = SystemVarsProvider::getInstance().getCANArchitectureId();
    switch (canArchitecture) {
    case CAN_ARCHI_PNET:
        m_resourcePathProvider = new ResourcePathProviderPNet();
        MLOGD(impl::LogFuncId::EARLYHMI, impl::LogId::AssetProvider_initResourcePathProvider_PNet);
        break;
    case CAN_ARCHI_ATL:
        m_resourcePathProvider = new ResourcePathProvider();
        MLOGD(impl::LogFuncId::EARLYHMI, impl::LogId::AssetProvider_initResourcePathProvider_Atl);
        break;
    default:
        m_resourcePathProvider = new ResourcePathProvider();
        MLOGD(impl::LogFuncId::EARLYHMI,
              impl::LogId::AssetProvider_initResourcePathProvider_Default);
    }
}

AssetProvider::AssetProvider(const std::string& altPath)
    : AssetProvider()
{
    setBaseDir(altPath);
}

// LCOV_EXCL_START
}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
// LCOV_EXCL_STOP
