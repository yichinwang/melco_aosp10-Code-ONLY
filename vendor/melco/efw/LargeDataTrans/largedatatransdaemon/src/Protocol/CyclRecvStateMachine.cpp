/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CyclRecvStateMachine.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace largedatatrans {
namespace impl {

auto CyclRecvStateMachine::addState(const std::string& name,
                                    std::function<Event(CyclRecvContext&)> state) -> void
{
    mStateMachine.addState(name, state);
}

auto CyclRecvStateMachine::setInitialState(const std::string& name) -> void
{
    mStateMachine.setInitialState(name);
}
auto CyclRecvStateMachine::setFinalState(const std::string& name) -> void
{
    mStateMachine.setFinalState(name);
}
auto CyclRecvStateMachine::addTransition(const std::string& before,
                                         Event event,
                                         const std::string& after) -> void
{
    mStateMachine.addTransition(before, event, after);
}

auto CyclRecvStateMachine::run(CyclRecvContext& context) -> void { mStateMachine.run(context); }

}  // namespace impl
}  // namespace largedatatrans
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
