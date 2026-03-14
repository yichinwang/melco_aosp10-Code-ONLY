/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ExporterNotifier.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

ExporterNotifier::ExporterNotifier(std::initializer_list<IConfigImporterListenerRef> listeners)
    : mListeners(listeners)
{
}

void ExporterNotifier::notify(const IConfigFilePtr configFile)
{
    for (auto listener : mListeners) {
        listener.get().onConfigImported(configFile);
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
