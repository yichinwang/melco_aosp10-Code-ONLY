// -*- C++ -*-
/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "conf/Conf.h"

namespace libgnssins {
namespace conf {

static const Conf gConf{false};

const Conf&
get()
{ return gConf; }

void
configure()
{ /* do nothing */ }

}  // namespace conf
}  // namespace libgnssins
