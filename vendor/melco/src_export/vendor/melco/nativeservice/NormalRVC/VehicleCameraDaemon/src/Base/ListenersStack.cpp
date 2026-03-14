/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ListenersStack.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

ListenersStack::~ListenersStack()
{
    while (!this->empty()) {
        this->top()();
        this->pop();
    }
}

void ListenersStack::push(value_type creation, value_type deletion)
{
    creation();
    push(deletion);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
