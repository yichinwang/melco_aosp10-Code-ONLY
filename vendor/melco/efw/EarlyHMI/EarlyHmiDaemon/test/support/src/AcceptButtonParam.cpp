/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AcceptButtonParam.h"
#include "AssetProvider.h"
#include "DisclaimerScreenProperties.h"
#include "SystemVarsProvider.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace impl {

using ::com::mitsubishielectric::ahu::earlyhmi::lib::AssetProvider;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::SystemVarsProvider;

AcceptButtonParam::AcceptButtonParam()
{
    // SystemVarsProvider& system = SystemVarsProvider::getInstance();
    DisclaimerScreenProperties layout(
        *AssetProvider::getInstance().getProperties("disclaimer-layout.json"));
    AcceptButtonParam::m_PosX = layout.getAcceptText()->getX();
    AcceptButtonParam::m_PosY = layout.getAcceptText()->getY();
    AcceptButtonParam::m_Time = 0;
}

int AcceptButtonParam::getX() { return AcceptButtonParam::m_PosX; }

int AcceptButtonParam::getY() { return AcceptButtonParam::m_PosY; }

int AcceptButtonParam::getTime() { return AcceptButtonParam::m_Time; }

void AcceptButtonParam::setTime(int time) { AcceptButtonParam::m_Time = time; }

}  // namespace impl
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com