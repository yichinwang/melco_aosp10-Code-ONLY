/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FFCViewAWD4LOListener.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

FFCViewAWD4LOListener::FFCViewAWD4LOListener(std::weak_ptr<ICameraActor> FFCControl)
    : mFFCControl{FFCControl}
{
}

void FFCViewAWD4LOListener::onFFCViewAWD4LOStatusChanged(EFFC4LO FFCView4LO)
{
    auto FFCControl = mFFCControl.lock();
    if (FFCView4LO == EFFC4LO::FFC4LO || FFCView4LO == EFFC4LO::FFCNon4LO) {
        if (FFCControl) {
            FFCControl->enable();
        }
    }
    else {
        if (FFCControl) {
            FFCControl->disable();
        }
    }
}
