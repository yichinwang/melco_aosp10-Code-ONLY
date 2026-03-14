#include "GuidelinesLVDSHandler.h"

namespace com::mitsubishielectric::ahu::normalrvc {

GuidelinesLVDSHandler::GuidelinesLVDSHandler(std::shared_ptr<SettingsHolder> settingsHolder)
    : mSettingsHolder{settingsHolder}
{
}

void GuidelinesLVDSHandler::onDynamicGridSts(EDynamicGridSts status)
{
    if (mSettingsHolder) {
        auto savedValue = mSettingsHolder->getSetting(ESettingType::DYNAMIC_GUIDELINE);
        auto savedValuePtr = savedValue.get<EVehicleSettingStatus>();

        uint8_t status_int = static_cast<uint8_t>(status);
        uint8_t savedvalue_int = savedValuePtr != nullptr
                                     ? static_cast<uint8_t>(*savedValuePtr)
                                     : static_cast<uint8_t>(EVehicleSettingStatus::UNDEFINED);

        if (status_int != savedvalue_int) {
            if (status == EDynamicGridSts::ON)
                savedValue.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);
            else if (status == EDynamicGridSts::OFF)
                savedValue.set<EVehicleSettingStatus>(EVehicleSettingStatus::OFF);

            mSettingsHolder->setSettingBackup(ESettingType::DYNAMIC_GUIDELINE,
                                              std::move(savedValue));

            MLOGD(LogFuncId::NRVC, LogId::GuidelinesLVDSHandler_onDynamicGridSts_new_value,
                  static_cast<int32_t>(status), static_cast<int32_t>(savedvalue_int));
        }
    }
}

void GuidelinesLVDSHandler::onStaticGridSts(EStaticGridSts status)
{
    if (mSettingsHolder) {
        auto savedValue = mSettingsHolder->getSetting(ESettingType::STATIC_GUIDELINE);
        auto savedValuePtr = savedValue.get<EVehicleSettingStatus>();

        uint8_t status_int = static_cast<uint8_t>(status);
        uint8_t savedvalue_int = savedValuePtr != nullptr
                                     ? static_cast<uint8_t>(*savedValuePtr)
                                     : static_cast<uint8_t>(EVehicleSettingStatus::UNDEFINED);

        if (status_int != savedvalue_int) {
            if (status == EStaticGridSts::ON)
                savedValue.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);
            else if (status == EStaticGridSts::OFF)
                savedValue.set<EVehicleSettingStatus>(EVehicleSettingStatus::OFF);

            mSettingsHolder->setSettingBackup(ESettingType::STATIC_GUIDELINE, savedValue);

            MLOGD(LogFuncId::NRVC, LogId::GuidelinesLVDSHandler_onStaticGridSts_new_value,
                  static_cast<int32_t>(status), static_cast<int32_t>(savedvalue_int));
        }
    }
}

}  // namespace com::mitsubishielectric::ahu::normalrvc
