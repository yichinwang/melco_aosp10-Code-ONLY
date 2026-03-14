/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ComponentList.h"
#include <stdint.h>

#include "Component.h"
#include "EarlyHMIDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

ComponentList::ComponentList() {}

void ComponentList::add(std::shared_ptr<Component> comp)
{
    if (comp == nullptr) {
        MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::ComponentList_add_component_error);
        return;
    }
    m_components.push_back(comp);
}

std::shared_ptr<Component> ComponentList::searchVisibleContainsComponent(uint32_t x, uint32_t y)
{
    std::vector<std::shared_ptr<Component>>& components = getComponents();
    std::shared_ptr<Component> comp = nullptr;
    // 描画優先度が高い順に評価する
    for (auto component : components) {
        if (component->contains(x, y) && component->isVisible()) {
            comp = component;
        }
    }
    return comp;
}  // LCOV_EXCL_LINE

std::shared_ptr<Component> ComponentList::searchComponentById(uint32_t id)
{
    std::vector<std::shared_ptr<Component>>& components = getComponents();
    int componentCount = components.size();

    for (int i = 0; i < componentCount; i++) {
        std::shared_ptr<Component> comp = components.at(i);

        if (comp->getId() == id) {
            return comp;
        }
    }

    return nullptr;
}

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
