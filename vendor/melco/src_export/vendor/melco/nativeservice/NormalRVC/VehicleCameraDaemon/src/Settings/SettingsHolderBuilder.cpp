/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SettingsHolderBuilder.h"
#include <iostream>

#include "Settings/SettingsConstants.h"
#include "SettingsHolder.h"

#include "CpuComInteraction/GridlineSender.h"
#include "DataHandlers/AndroidPropertyHandler.h"
#include "DataHandlers/AndroidPropertyHandlerWithVcpuRequest.h"
#include "DataHandlers/StringSettingsHandler.h"
#include "DataHandlers/StubSettingHandler.h"
#include "DataHandlers/VcpuSettingHandler.h"
#include "Settings/DataHandlers/VcpuSettingHandlerDS.h"
#include "Settings/DataHandlers/VcpuSettingHandlerWithCommunication.h"
#include "Settings/StaticSettingWithVCpuNotificationHolder.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

SettingsHolderBuilder::SettingsHolderBuilder(
    CamType camType,
    CarlineType carline,
    IAndroidInit& androidInit,
    ICpuComClient& cpuComClient,
    ICmdStorage<common::CpuCommand, ICpuComHandler>& cmdStorage,
    IOptionCamTypeProvider& optionCamTypeProvider,
    Notifier<void (IPowerStateChangedListener::*)(bool)>& powerStateChangedNotifier)
    : mCamType{camType}
    , mCarline{carline}
    , mAndroidInit{androidInit}
    , mCpuComClient{cpuComClient}
    , mCmdStorage{cmdStorage}
    , mOptionCamTypeProvider{optionCamTypeProvider}
    , mPowerStateChangedNotifier{powerStateChangedNotifier}
{
}

std::shared_ptr<SettingsHolder> SettingsHolderBuilder::build()
{
    std::shared_ptr<SettingsHolder> settingHolder{nullptr};

    switch (mCarline) {
    case CarlineType::CL_RU:
        settingHolder = setupSettingsRu(mCamType);
        break;
    case CarlineType::CL_DS:
        settingHolder = setupSettingsDs(mCamType);
        break;
    case CarlineType::CL_DJ:
    case CarlineType::CL_D2:
    case CarlineType::CL_DP:
    case CarlineType::CL_DF:
    case CarlineType::CL_DD:
        settingHolder = setupSettingsHDCC(mCamType);
        break;
    case CarlineType::CL_DT:
        settingHolder = setupSettingsDt(mCamType);
        break;
    case CarlineType::CL_WL:
        settingHolder = setupSettingsWl(mCamType);
        break;
    case CarlineType::CL_DT25:
        settingHolder = setupSettingsDT25(mCamType);
        break;
    case CarlineType::CL_UNDEFINED:
    default:
        settingHolder = setupSettingsUndefined();
    }

    setupSettingsAUXCam(settingHolder);

    return settingHolder;
}

std::shared_ptr<SettingsHolder> SettingsHolderBuilder::setupSettingsWl(CamType camType)
{
    std::shared_ptr<SettingsHolder> settingHolder{nullptr};

    if (camType == CamType::CT_DRVC) {
        settingHolder = std::make_shared<SettingsHolder>(mCmdStorage, mPowerStateChangedNotifier);

        auto delayVCpuHandler = std::make_unique<VcpuSettingHandler>(
            ESettingType::DELAY, EVehicleSettingStatus::OFF, WL_BACKUP_CAM_DELAY_INDEX);
        settingHolder->subscribeOnCpuCommand(WL_SETTING_REQUEST, WL_SETTING_NOTIFICATION,
                                             *delayVCpuHandler);
        settingHolder->setSettingProperty(ESettingType::DELAY, std::move(delayVCpuHandler));

        auto delayVirtualWallHandler = std::make_unique<VcpuSettingHandler>(
            ESettingType::VIRTUAL_WALL, EVehicleSettingStatus::OFF, WL_VIRTUAL_WALL_INDEX);
        settingHolder->subscribeOnCpuCommand(WL_SETTING_REQUEST, WL_SETTING_NOTIFICATION,
                                             *delayVirtualWallHandler);
        settingHolder->setSettingProperty(ESettingType::VIRTUAL_WALL,
                                          std::move(delayVirtualWallHandler));

        auto guidelineVCpuHandler = std::make_unique<VcpuSettingHandler>(
            ESettingType::DYNAMIC_GUIDELINE, EVehicleSettingStatus::ON, WL_DYNAMIC_GRID_INDEX);
        settingHolder->subscribeOnCpuCommand(WL_SETTING_REQUEST, WL_SETTING_NOTIFICATION,
                                             *guidelineVCpuHandler);

        settingHolder->setSettingProperty(ESettingType::DYNAMIC_GUIDELINE,
                                          std::move(guidelineVCpuHandler));
    }
    else if (camType == CamType::CT_SVC) {
        settingHolder = std::make_shared<SettingsHolder>(mCmdStorage, mPowerStateChangedNotifier);

        auto svcGuidelineVCpuHandler = std::make_unique<VcpuSettingHandler>(
            ESettingType::SVC_GUIDELINE, EVehicleSettingStatus::OFF, WL_SVC_GUIDELINES_INDEX);
        settingHolder->subscribeOnCpuCommand(WL_SETTING_REQUEST, WL_SETTING_NOTIFICATION,
                                             *svcGuidelineVCpuHandler);
        settingHolder->setSettingProperty(ESettingType::SVC_GUIDELINE,
                                          std::move(svcGuidelineVCpuHandler));

        auto delayVCpuHandler = std::make_unique<VcpuSettingHandler>(
            ESettingType::SVC_DELAY, EVehicleSettingStatus::OFF, WL_SVC_DELAY_INDEX);
        settingHolder->subscribeOnCpuCommand(WL_SETTING_REQUEST, WL_SETTING_NOTIFICATION,
                                             *delayVCpuHandler);
        settingHolder->setSettingProperty(ESettingType::SVC_DELAY, std::move(delayVCpuHandler));

        auto ffcGuidelineVCpuHandler = std::make_unique<VcpuSettingHandler>(
            ESettingType::FFC_GUIDELINE, EVehicleSettingStatus::ON, WL_FFC_GUIDELINES_INDEX);
        settingHolder->subscribeOnCpuCommand(WL_SETTING_REQUEST, WL_SETTING_NOTIFICATION,
                                             *ffcGuidelineVCpuHandler);
        settingHolder->setSettingProperty(ESettingType::FFC_GUIDELINE,
                                          std::move(ffcGuidelineVCpuHandler));

        auto delayVirtualWallHandler = std::make_unique<VcpuSettingHandler>(
            ESettingType::VIRTUAL_WALL, EVehicleSettingStatus::OFF, WL_VIRTUAL_WALL_INDEX);
        settingHolder->subscribeOnCpuCommand(WL_SETTING_REQUEST, WL_SETTING_NOTIFICATION,
                                             *delayVirtualWallHandler);
        settingHolder->setSettingProperty(ESettingType::VIRTUAL_WALL,
                                          std::move(delayVirtualWallHandler));

        auto guidelineVCpuHandler = std::make_unique<VcpuSettingHandler>(
            ESettingType::DYNAMIC_GUIDELINE, EVehicleSettingStatus::ON, WL_DYNAMIC_GRID_INDEX);
        settingHolder->subscribeOnCpuCommand(WL_SETTING_REQUEST, WL_SETTING_NOTIFICATION,
                                             *guidelineVCpuHandler);

        settingHolder->setSettingProperty(ESettingType::DYNAMIC_GUIDELINE,
                                          std::move(guidelineVCpuHandler));

        // Delete before implement ISettingManager interface for ParkSense
        auto parkSenseHandler = std::make_unique<StubSettingHandler>(ESettingType::PARK_SENSE,
                                                                     EVehicleSettingStatus::OFF);
        // Delete before implement ISettingManager interface for ParkSense
        settingHolder->setSettingProperty(ESettingType::PARK_SENSE, std::move(parkSenseHandler));
    }
    else if (camType == CamType::CT_FFC) {
        settingHolder = std::make_shared<SettingsHolder>(mCmdStorage, mPowerStateChangedNotifier);

        auto delayVCpuHandler = std::make_unique<VcpuSettingHandler>(
            ESettingType::DELAY, EVehicleSettingStatus::OFF, WL_BACKUP_CAM_DELAY_INDEX);
        settingHolder->subscribeOnCpuCommand(WL_SETTING_REQUEST, WL_SETTING_NOTIFICATION,
                                             *delayVCpuHandler);
        settingHolder->setSettingProperty(ESettingType::DELAY, std::move(delayVCpuHandler));

        auto ffcGuidelineVCpuHandler = std::make_unique<VcpuSettingHandler>(
            ESettingType::FFC_GUIDELINE, EVehicleSettingStatus::OFF, WL_FFC_GUIDELINES_INDEX);
        settingHolder->subscribeOnCpuCommand(WL_SETTING_REQUEST, WL_SETTING_NOTIFICATION,
                                             *ffcGuidelineVCpuHandler);
        settingHolder->setSettingProperty(ESettingType::FFC_GUIDELINE,
                                          std::move(ffcGuidelineVCpuHandler));

        auto guidelineVCpuHandler = std::make_unique<VcpuSettingHandler>(
            ESettingType::DYNAMIC_GUIDELINE, EVehicleSettingStatus::ON, WL_DYNAMIC_GRID_INDEX);
        settingHolder->subscribeOnCpuCommand(WL_SETTING_REQUEST, WL_SETTING_NOTIFICATION,
                                             *guidelineVCpuHandler);
        settingHolder->setSettingProperty(ESettingType::DYNAMIC_GUIDELINE,
                                          std::move(guidelineVCpuHandler));

        auto delayVirtualWallHandler = std::make_unique<VcpuSettingHandler>(
            ESettingType::VIRTUAL_WALL, EVehicleSettingStatus::OFF, WL_VIRTUAL_WALL_INDEX);
        settingHolder->subscribeOnCpuCommand(WL_SETTING_REQUEST, WL_SETTING_NOTIFICATION,
                                             *delayVirtualWallHandler);
        settingHolder->setSettingProperty(ESettingType::VIRTUAL_WALL,
                                          std::move(delayVirtualWallHandler));
    }

    return settingHolder;
}

std::shared_ptr<SettingsHolder> SettingsHolderBuilder::setupSettingsHDCC(CamType camType)
{
    std::shared_ptr<SettingsHolder> settingHolder{nullptr};

    if (camType == CamType::CT_DRVC || camType == CamType::CT_ARVC ||
        camType == CamType::CT_TRSC_RVCM) {
        settingHolder = std::make_shared<SettingsHolder>(mCmdStorage, mPowerStateChangedNotifier);

        // DELAY
        settingHolder->setSettingProperty(
            ESettingType::DELAY,
            std::make_unique<AndroidPropertyHandler>(ESettingType::DELAY, mAndroidInit,
                                                     DELAY_PROPERTY, EVehicleSettingStatus::OFF));

        // DYNAMIC_GUIDELINE
        auto dynamicGuidelineVcpuHandler =
            std::make_unique<AndroidPropertyHandler>(ESettingType::DYNAMIC_GUIDELINE, mAndroidInit,
                                                     GUIDELINE_PROPERTY, EVehicleSettingStatus::ON);

        settingHolder->setSettingProperty(ESettingType::DYNAMIC_GUIDELINE,
                                          std::move(dynamicGuidelineVcpuHandler));

        // STATIC_GUIDELINE
        settingHolder->setSettingProperty(
            ESettingType::STATIC_GUIDELINE,
            std::make_unique<AndroidPropertyHandler>(ESettingType::STATIC_GUIDELINE, mAndroidInit,
                                                     STATIC_GUIDELINE_PROPERTY,
                                                     EVehicleSettingStatus::OFF));
    }
    else if (camType == CamType::CT_SVC || camType == CamType::CT_TRSC_CVPM) {
        settingHolder = std::make_shared<SettingsHolder>(mCmdStorage, mPowerStateChangedNotifier);

        settingHolder->setSettingProperty(
            ESettingType::SVC_DELAY,
            std::make_unique<AndroidPropertyHandler>(ESettingType::SVC_DELAY, mAndroidInit,
                                                     DELAY_PROPERTY, EVehicleSettingStatus::OFF));

        // SVC_GUIDELINE
        auto SVC_guidelineVcpuHandler = std::make_unique<VcpuSettingHandlerWithCommunication>(
            ESettingType::SVC_GUIDELINE, mAndroidInit, GUIDELINE_PROPERTY,
            EVehicleSettingStatus::ON, HDCC_SVC_DYNAMIC_GUIDELINE_INDEX,
            std::make_shared<GridlineSender>(mCpuComClient));

        settingHolder->subscribeOnCpuCommand(HDCC_GUIDELINE_REQUEST, HDCC_GUIDELINE_NOTIFICATION,
                                             *SVC_guidelineVcpuHandler);

        settingHolder->subscribeOnPowerStateChange(*SVC_guidelineVcpuHandler);

        settingHolder->setSettingProperty(ESettingType::SVC_GUIDELINE,
                                          std::move(SVC_guidelineVcpuHandler));

        // FFC_GUIDELINE
        auto FFC_guidelineVcpuHandler = std::make_unique<VcpuSettingHandlerWithCommunication>(
            ESettingType::FFC_GUIDELINE, mAndroidInit, FFC_GUIDELINE_PROPERTY,
            EVehicleSettingStatus::ON, HDCC_FFC_DYNAMIC_GUIDELINE_INDEX,
            std::make_shared<GridlineSender>(mCpuComClient));

        settingHolder->subscribeOnCpuCommand(HDCC_GUIDELINE_REQUEST, HDCC_GUIDELINE_NOTIFICATION,
                                             *FFC_guidelineVcpuHandler);

        settingHolder->subscribeOnPowerStateChange(*FFC_guidelineVcpuHandler);

        settingHolder->setSettingProperty(ESettingType::FFC_GUIDELINE,
                                          std::move(FFC_guidelineVcpuHandler));

        // DYNAMIC_CHMSL_CENTERLINE
        auto CHMSL_Centerline_guidelineVcpuHandler =
            std::make_unique<VcpuSettingHandlerWithCommunication>(
                ESettingType::DYNAMIC_CHMSL_CENTERLINE, mAndroidInit,
                DYNAMIC_CHMSL_CENTERLINE_PROPERTY, EVehicleSettingStatus::ON,
                CHMSL_D_DYNAMIC_GUIDELINE_INDEX, std::make_shared<GridlineSender>(mCpuComClient));

        settingHolder->subscribeOnCpuCommand(CHMSL_GUIDELINE_REQUEST, CHMSL_GUIDELINE_NOTIFICATION,
                                             *CHMSL_Centerline_guidelineVcpuHandler);

        settingHolder->subscribeOnPowerStateChange(*CHMSL_Centerline_guidelineVcpuHandler);

        settingHolder->setSettingProperty(ESettingType::DYNAMIC_CHMSL_CENTERLINE,
                                          std::move(CHMSL_Centerline_guidelineVcpuHandler));
    }
    // TODO: merge with next
    else if (camType == CamType::CT_CHMSL) {
        settingHolder = std::make_shared<SettingsHolder>(mCmdStorage, mPowerStateChangedNotifier);
        auto guidancelineHolder = std::make_unique<StaticSettingWithVCpuNotificationHolder>(
            ESettingType::CHMSL_GUIDANCELINE, EVehicleSettingStatus::ON,
            std::make_shared<GridlineSender>(mCpuComClient));

        if (guidancelineHolder && settingHolder) {
            settingHolder->subscribeOnPowerStateChange(*guidancelineHolder);
            settingHolder->setSettingProperty(ESettingType::CHMSL_GUIDANCELINE,
                                              std::move(guidancelineHolder));
        }
    }

    return settingHolder;
}  // namespace normalrvc

std::shared_ptr<SettingsHolder> SettingsHolderBuilder::setupSettingsRu(CamType camType)
{
    std::shared_ptr<SettingsHolder> settingHolder{nullptr};

    if (camType == CamType::CT_ARVC) {
        settingHolder = std::make_shared<SettingsHolder>(mCmdStorage, mPowerStateChangedNotifier);

        auto dynamicGuidelineVcpuHandler = std::make_unique<VcpuSettingHandlerWithCommunication>(
            ESettingType::DYNAMIC_GUIDELINE, mAndroidInit, GUIDELINE_PROPERTY,
            EVehicleSettingStatus::ON, DYNAMIC_GUIDELINE_INDEX,
            std::make_shared<GridlineSender>(mCpuComClient));

        settingHolder->subscribeOnCpuCommand(DS_GUIDELINE_REQUEST, DS_GUIDELINE_NOTIFICATION,
                                             *dynamicGuidelineVcpuHandler);

        settingHolder->subscribeOnPowerStateChange(*dynamicGuidelineVcpuHandler);

        settingHolder->setSettingProperty(ESettingType::DYNAMIC_GUIDELINE,
                                          std::move(dynamicGuidelineVcpuHandler));

        settingHolder->setSettingProperty(
            ESettingType::DELAY,
            std::make_unique<AndroidPropertyHandler>(ESettingType::DELAY, mAndroidInit,
                                                     DELAY_PROPERTY, EVehicleSettingStatus::OFF));
    }

    return settingHolder;
}

std::shared_ptr<SettingsHolder> SettingsHolderBuilder::setupSettingsDs(CamType camType)
{
    std::shared_ptr<SettingsHolder> settingHolder{nullptr};

    if (camType == CamType::CT_ARVC) {
        settingHolder = setupSettingsRu(camType);

        auto staticGuidelineVcpuHandler = std::make_unique<VcpuSettingHandlerWithCommunication>(
            ESettingType::STATIC_GUIDELINE, mAndroidInit, STATIC_GUIDELINE_PROPERTY,
            EVehicleSettingStatus::OFF, STATIC_GUIDELINE_INDEX,
            std::make_shared<GridlineSender>(mCpuComClient));

        settingHolder->subscribeOnCpuCommand(DS_GUIDELINE_REQUEST, DS_GUIDELINE_NOTIFICATION,
                                             *staticGuidelineVcpuHandler);

        settingHolder->subscribeOnPowerStateChange(*staticGuidelineVcpuHandler);

        settingHolder->setSettingProperty(ESettingType::STATIC_GUIDELINE,
                                          std::move(staticGuidelineVcpuHandler));
    }

    return settingHolder;
}

std::shared_ptr<SettingsHolder> SettingsHolderBuilder::setupSettingsDt(CamType camType)
{
    std::shared_ptr<SettingsHolder> settingHolder{nullptr};

    switch (camType) {
    case CamType::CT_DRVC:
    case CamType::CT_TRSC_RVCM:
        settingHolder = setupSettingsHDCC(camType);
        break;
    case CamType::CT_SVC:
    case CamType::CT_TRSC_CVPM: {
        settingHolder = std::make_shared<SettingsHolder>(mCmdStorage, mPowerStateChangedNotifier);

        settingHolder->setSettingProperty(
            ESettingType::SVC_DELAY,
            std::make_unique<AndroidPropertyHandler>(ESettingType::SVC_DELAY, mAndroidInit,
                                                     DELAY_PROPERTY, EVehicleSettingStatus::OFF));

        // SVC_GUIDELINE
        auto SVC_guidelineVcpuHandler = std::make_unique<VcpuSettingHandlerWithCommunication>(
            ESettingType::SVC_GUIDELINE, mAndroidInit, GUIDELINE_PROPERTY,
            EVehicleSettingStatus::ON, HDCC_SVC_DYNAMIC_GUIDELINE_INDEX,
            std::make_shared<GridlineSender>(mCpuComClient));

        settingHolder->subscribeOnCpuCommand(HDCC_GUIDELINE_REQUEST, HDCC_GUIDELINE_NOTIFICATION,
                                             *SVC_guidelineVcpuHandler);

        settingHolder->subscribeOnPowerStateChange(*SVC_guidelineVcpuHandler);

        settingHolder->setSettingProperty(ESettingType::SVC_GUIDELINE,
                                          std::move(SVC_guidelineVcpuHandler));

        // FFC_GUIDELINE
        auto FFC_guidelineVcpuHandler = std::make_unique<VcpuSettingHandlerWithCommunication>(
            ESettingType::FFC_GUIDELINE, mAndroidInit, FFC_GUIDELINE_PROPERTY,
            EVehicleSettingStatus::ON, HDCC_FFC_DYNAMIC_GUIDELINE_INDEX,
            std::make_shared<GridlineSender>(mCpuComClient));

        settingHolder->subscribeOnCpuCommand(HDCC_GUIDELINE_REQUEST, HDCC_GUIDELINE_NOTIFICATION,
                                             *FFC_guidelineVcpuHandler);

        settingHolder->subscribeOnPowerStateChange(*FFC_guidelineVcpuHandler);

        settingHolder->setSettingProperty(ESettingType::FFC_GUIDELINE,
                                          std::move(FFC_guidelineVcpuHandler));

        // DYNAMIC_CHMSL_CENTERLINE
        auto CHMSL_Centerline_guidelineVcpuHandler =
            std::make_unique<VcpuSettingHandlerWithCommunication>(
                ESettingType::DYNAMIC_CHMSL_CENTERLINE, mAndroidInit,
                DYNAMIC_CHMSL_CENTERLINE_PROPERTY, EVehicleSettingStatus::ON,
                CHMSL_D_DYNAMIC_GUIDELINE_INDEX, std::make_shared<GridlineSender>(mCpuComClient));

        settingHolder->subscribeOnCpuCommand(CHMSL_GUIDELINE_REQUEST, CHMSL_GUIDELINE_NOTIFICATION,
                                             *CHMSL_Centerline_guidelineVcpuHandler);

        settingHolder->subscribeOnPowerStateChange(*CHMSL_Centerline_guidelineVcpuHandler);

        settingHolder->setSettingProperty(ESettingType::DYNAMIC_CHMSL_CENTERLINE,
                                          std::move(CHMSL_Centerline_guidelineVcpuHandler));
        break;
    }
    default:
        break;
    }

    return settingHolder;
}

std::shared_ptr<SettingsHolder> SettingsHolderBuilder::setupSettingsDT25(CamType camType)
{
    std::shared_ptr<SettingsHolder> settingHolder{nullptr};

    if (camType == CamType::CT_DRVC || camType == CamType::CT_TRSC_RVCM ||
        camType == CamType::CT_CVADAS) {
        settingHolder = std::make_shared<SettingsHolder>(mCmdStorage, mPowerStateChangedNotifier);

        settingHolder->setSettingProperty(
            ESettingType::DELAY,
            std::make_unique<AndroidPropertyHandler>(ESettingType::DELAY, mAndroidInit,
                                                     DELAY_PROPERTY, EVehicleSettingStatus::OFF));

        settingHolder->setSettingProperty(
            ESettingType::STATIC_GUIDELINE,
            std::make_unique<AndroidPropertyHandler>(ESettingType::STATIC_GUIDELINE, mAndroidInit,
                                                     STATIC_GUIDELINE_PROPERTY,
                                                     EVehicleSettingStatus::OFF));

        settingHolder->setSettingProperty(ESettingType::DYNAMIC_GUIDELINE,
                                          std::make_unique<AndroidPropertyHandler>(
                                              ESettingType::DYNAMIC_GUIDELINE, mAndroidInit,
                                              GUIDELINE_PROPERTY, EVehicleSettingStatus::ON));
    }

    return settingHolder;
}

std::shared_ptr<SettingsHolder> SettingsHolderBuilder::setupSettingsUndefined()
{
    std::shared_ptr<SettingsHolder> settingHolder{
        std::make_shared<SettingsHolder>(mCmdStorage, mPowerStateChangedNotifier)};

    settingHolder->setSettingProperty(
        ESettingType::DELAY,
        std::make_unique<AndroidPropertyHandler>(ESettingType::DELAY, mAndroidInit, DELAY_PROPERTY,
                                                 EVehicleSettingStatus::OFF));

    auto dynamicGuidelineVcpuHandler = std::make_unique<AndroidPropertyHandlerWithVcpuRequest>(
        ESettingType::DYNAMIC_GUIDELINE, mAndroidInit, GUIDELINE_PROPERTY,
        EVehicleSettingStatus::ON, std::make_shared<GridlineSender>(mCpuComClient));

    settingHolder->subscribeOnPowerStateChange(*dynamicGuidelineVcpuHandler);
    settingHolder->setSettingProperty(ESettingType::DYNAMIC_GUIDELINE,
                                      std::move(dynamicGuidelineVcpuHandler));

    return settingHolder;
}

void SettingsHolderBuilder::setupSettingsAUXCam(std::shared_ptr<SettingsHolder> holder)
{
    if (holder) {
        auto otionalCameras = mOptionCamTypeProvider.getOrderedOptionCameras();

        auto aux1PresentIter = std::find(std::begin(otionalCameras), std::end(otionalCameras),
                                         EOptionCamType::OC_AUX1);
        if (aux1PresentIter != std::end(otionalCameras)) {
            holder->setSettingProperty(ESettingType::AUX_1_BUTTON_NAME,
                                       std::make_unique<StringSettingsHandler>(
                                           ESettingType::AUX_1_BUTTON_NAME, mAndroidInit,
                                           AUX1_BTN_NAME_PROPERTY, AUX1_BTN_DEFAULT_NAME));
        }

        auto aux2PresentIter = std::find(std::begin(otionalCameras), std::end(otionalCameras),
                                         EOptionCamType::OC_AUX2);
        if (aux2PresentIter != std::end(otionalCameras)) {
            holder->setSettingProperty(ESettingType::AUX_2_BUTTON_NAME,
                                       std::make_unique<StringSettingsHandler>(
                                           ESettingType::AUX_2_BUTTON_NAME, mAndroidInit,
                                           AUX2_BTN_NAME_PROPERTY, AUX2_BTN_DEFAULT_NAME));
        }
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
