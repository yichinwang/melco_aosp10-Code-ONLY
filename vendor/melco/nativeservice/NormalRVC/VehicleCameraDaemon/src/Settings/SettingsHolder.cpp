#include "SettingsHolder.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

SettingsHolder::SettingsHolder(
    ICmdStorage<common::CpuCommand, ICpuComHandler>& cmdStorage,
    Notifier<void (IPowerStateChangedListener::*)(bool)>& powerStateChangedNotifier)
    : mCmdStorage{cmdStorage}
    , mPowerStateChangedNotifier{powerStateChangedNotifier} {};

void SettingsHolder::setSettingProperty(ESettingType type,
                                        std::unique_ptr<ISettingHandler> property)
{
    mProperties[type] = std::move(property);
}

SettingsVariant SettingsHolder::getSetting(ESettingType type) const
{
    SettingsVariant resultVariant;
    auto resultIter = mProperties.find(type);
    if (resultIter != std::end(mProperties)) {
        resultVariant = resultIter->second->getValue();
    }
    return resultVariant;
}

bool SettingsHolder::setSetting(ESettingType type, const SettingsVariant& value) const
{
    bool status{false};

    auto resultIter = mProperties.find(type);
    if (resultIter != std::end(mProperties)) {
        resultIter->second->setValue(std::move(value));
        status = true;
    }

    return status;
}

bool SettingsHolder::setSettingBackup(ESettingType type, const SettingsVariant& value) const
{
    bool status{false};

    auto resultIter = mProperties.find(type);
    if (resultIter != std::end(mProperties)) {
        resultIter->second->setBackupValue(std::move(value));
        status = true;
    }

    return status;
}

void SettingsHolder::addHandler(ESettingType type, ISettingChangeListener& listener)
{
    auto resultIter = mProperties.find(type);
    if (resultIter != std::end(mProperties)) {
        resultIter->second->addHandler(listener);
    }
}

void SettingsHolder::removeHandler(ESettingType type, ISettingChangeListener& listener)
{
    auto resultIter = mProperties.find(type);
    if (resultIter != std::end(mProperties)) {
        resultIter->second->removeHandler(listener);
    }
}

void SettingsHolder::subscribeOnPowerStateChange(IPowerStateChangedListener& listener)
{
    mListenersStack.registerListener(mPowerStateChangedNotifier, listener);
}

void SettingsHolder::subscribeOnCpuCommand(common::CpuCommand requestCommand,
                                           common::CpuCommand notificationCommand,
                                           IVCpuDataListener& listener)
{
    auto cpuHandlerCommands = CpuHandlerCommands{requestCommand, notificationCommand};
    if (!mCpuSubscriptions.count(cpuHandlerCommands)) {
        mCpuSubscriptions[cpuHandlerCommands] =
            std::make_unique<CpuComHandlerSubscription>(requestCommand, notificationCommand);

        std::list<std::reference_wrapper<ICpuComHandler>> listeners{
            *mCpuSubscriptions[cpuHandlerCommands]};
        mListenersStack.registerVCpuListeners(mCmdStorage, listeners);
    }
    mListenersStack.registerListener(*mCpuSubscriptions[cpuHandlerCommands], listener);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
