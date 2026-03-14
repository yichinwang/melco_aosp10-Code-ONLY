/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SettingsUnit.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

SettingsUnit::SettingsUnit(std::shared_ptr<IDispatcher> dispatcher,
                           std::unique_ptr<ISettingsHolderBuilder> settingsUnitBuilder)
    : mSettingSubscription{dispatcher}
    , mAuxButtonSubscription{dispatcher}
    , mSettingsHolder{settingsUnitBuilder->build()}
    , mSettingManager{new SettingManager{mSettingsHolder, mSettingSubscription,
                                         mAuxButtonSubscription}}
    , mGridlinesLVDSHandler{mSettingsHolder}
{
    if (mSettingsHolder) {
        mSettingsHolder->addHandler(ESettingType::DELAY, mSettingSubscription);
        mSettingsHolder->addHandler(ESettingType::DYNAMIC_GUIDELINE, mSettingSubscription);
        mSettingsHolder->addHandler(ESettingType::SVC_DELAY, mSettingSubscription);
        mSettingsHolder->addHandler(ESettingType::SVC_GUIDELINE, mSettingSubscription);
        mSettingsHolder->addHandler(ESettingType::FFC_GUIDELINE, mSettingSubscription);
        mSettingsHolder->addHandler(ESettingType::CHMSL_GUIDELINE, mSettingSubscription);
        mSettingsHolder->addHandler(ESettingType::DYNAMIC_CHMSL_CENTERLINE, mSettingSubscription);
        mSettingsHolder->addHandler(ESettingType::VIRTUAL_WALL, mSettingSubscription);
        mSettingsHolder->addHandler(ESettingType::SWING_DOORS, mSettingSubscription);
        mSettingsHolder->addHandler(ESettingType::STATIC_GUIDELINE, mSettingSubscription);

        mSettingsHolder->addHandler(ESettingType::AUX_1_BUTTON_NAME, mAuxButtonSubscription);
        mSettingsHolder->addHandler(ESettingType::AUX_2_BUTTON_NAME, mAuxButtonSubscription);
    }
}

void SettingsUnit::addSettingsSubscriptionListener(const android::sp<ISettingsListener>& listener)
{
    mSettingSubscription.addSubscriber(listener);
}

void SettingsUnit::removeSettingsSubscriptionListener(
    const android::sp<ISettingsListener>& listener)
{
    mSettingSubscription.removeSubscriber(listener);
}

void SettingsUnit::getSettingManager(android::sp<ISettingManager>& settingManager) const
{
    settingManager = mSettingManager;
}

SettingsVariant SettingsUnit::getSettingValue(ESettingType type) const
{
    SettingsVariant resultVariant;
    if (mSettingsHolder) {
        resultVariant = mSettingsHolder->getSetting(type);
    }
    return resultVariant;
}

void SettingsUnit::setSettingValue(ESettingType type, const SettingsVariant& value)
{
    if (mSettingsHolder) {
        mSettingsHolder->setSetting(type, std::move(value));
    }
}

void SettingsUnit::addHandler(ESettingType setting, ISettingChangeListener& listener)
{
    if (mSettingsHolder) {
        mSettingsHolder->addHandler(setting, listener);
    }
}

void SettingsUnit::removeHandler(ESettingType setting, ISettingChangeListener& listener)
{
    if (mSettingsHolder) {
        mSettingsHolder->removeHandler(setting, listener);
    }
}

std::shared_ptr<SettingsHolder> SettingsUnit::getSettingsHolderPtr() { return mSettingsHolder; }
