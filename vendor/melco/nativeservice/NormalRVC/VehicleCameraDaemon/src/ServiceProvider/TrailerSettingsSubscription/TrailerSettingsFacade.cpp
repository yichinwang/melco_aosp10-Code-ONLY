/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TrailerSettingsFacade.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

TrailerSettingsFacade::TrailerSettingsFacade(std::shared_ptr<IDispatcher> dispatcher,
                                             ICpuComHandlersStorage& cpuComHandlersStorage,
                                             ICpuComClient& cpuComClient)
    : mTrailerSettingsHandler{}
    , mTrailerConnectedStatusHandler{}
    , mTrailerSettingsSubscription{dispatcher}
    , mTrailerSettingsStatusSubscription{dispatcher}
    , mTrailerSettingsNotifier{cpuComClient}
    , mTrailerConnectedStatusHolder{}
    , mTrailerSettingsManager{new TrailerSettingsManager{
          mTrailerSettingsSubscription, mTrailerSettingsStatusSubscription,
          mTrailerSettingsNotifier, mTrailerConnectedStatusHolder}}
{
    mListenersStack.registerListener(mTrailerSettingsHandler, mTrailerSettingsSubscription);
    mListenersStack.registerListener(mTrailerConnectedStatusHandler,
                                     mTrailerSettingsStatusSubscription);
    mListenersStack.registerListener(mTrailerConnectedStatusHandler, mTrailerConnectedStatusHolder);

    std::list<std::reference_wrapper<ICpuComHandler>> cpuComListeners{
        mTrailerConnectedStatusHandler, mTrailerSettingsHandler};
    mListenersStack.registerVCpuListeners(cpuComHandlersStorage, std::move(cpuComListeners));
}

android::sp<ITrailerSettingsManager> TrailerSettingsFacade::getITrailerSettingsManager()
{
    return mTrailerSettingsManager;
}

void TrailerSettingsFacade::subscribeOnTrailerConnectedStatusListener(
    ITrailerConnectedStatusListener& listener)
{
    mListenersStack.registerListener(mTrailerConnectedStatusHandler, listener);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
