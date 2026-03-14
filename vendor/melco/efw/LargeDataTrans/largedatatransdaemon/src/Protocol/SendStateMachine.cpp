/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SendStateMachine.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace largedatatrans {
namespace impl {

auto SendStateMachine::addState(const std::string& name, std::function<Event(SendContext&)> state)
    -> void
{
    mStateMachine.addState(name, state);
}

auto SendStateMachine::setInitialState(const std::string& name) -> void
{
    mStateMachine.setInitialState(name);
}
auto SendStateMachine::setFinalState(const std::string& name) -> void
{
    mStateMachine.setFinalState(name);
}
auto SendStateMachine::addTransition(const std::string& before,
                                     Event event,
                                     const std::string& after) -> void
{
    mStateMachine.addTransition(before, event, after);
}

auto SendStateMachine::run(SendContext& context) -> void { mStateMachine.run(context); }

}  // namespace impl
}  // namespace largedatatrans
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
