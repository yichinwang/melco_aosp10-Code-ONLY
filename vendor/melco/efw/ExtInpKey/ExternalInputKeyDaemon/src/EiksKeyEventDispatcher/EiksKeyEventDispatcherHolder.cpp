/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EiksKeyEventDispatcherHolder.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

EiksKeyEventDispatcherHolder::EiksKeyEventDispatcherHolder(IKeyEventProcessor& keyEventProcessor,
                                                           IKeyConverter& keyConverter)
    : mEiksSecondPartyAppKeyEventProcessor{keyEventProcessor, keyConverter}
{
}

auto EiksKeyEventDispatcherHolder::getEiksKeyEventProcessor() -> IEiksKeyEventProcessor&
{
    return mEiksSecondPartyAppKeyEventProcessor;
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
