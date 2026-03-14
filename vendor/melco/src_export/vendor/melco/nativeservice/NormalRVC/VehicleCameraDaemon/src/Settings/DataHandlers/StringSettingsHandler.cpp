/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "StringSettingsHandler.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

StringSettingsHandler::StringSettingsHandler(ESettingType settingsType,
                                             IAndroidInit& propertyProvider,
                                             std::string propertyName,
                                             std::string defaultValue)
    : BaseSettingHandler{settingsType}
    , mPropertyProvider{propertyProvider}
    , mPropertyName{propertyName}
{
    std::string readValue;
    if (mPropertyProvider.propertyGet(propertyName, readValue)) {
        mResValue.set<std::string>(std::move(readValue));
    }
    else {
        mPropertyProvider.propertySet(propertyName, defaultValue);
        mResValue.set<std::string>(std::move(defaultValue));
    }
}

bool StringSettingsHandler::setValue(const SettingsVariant& value)
{
    bool result = false;
    auto inputValue = value.get<std::string>();
    auto storeValue = mResValue.get<std::string>();

    if (inputValue && storeValue && *inputValue != *storeValue) {
        mResValue.set<std::string>(std::move(*inputValue));
        mPropertyProvider.propertySet(mPropertyName, *inputValue);
        notifyListeners<&ISettingChangeListener::onSettingChanged>(mSettingsType, mResValue);

        result = true;
    }

    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
