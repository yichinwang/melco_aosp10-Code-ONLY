/**
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "extnetd.h"
#include "extnetdimpl.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extnetservice {

ExtNetD::ExtNetD()
    : extnetdimpl_(std::make_unique<impl::ExtNetDImpl>(std::make_shared<utils::ApiWrapper>()))
{
}

ExtNetD::ExtNetD(ExtNetD::ExtNetDImplPtr ptr)
    : extnetdimpl_(std::move(ptr))
{
}

ExtNetD::~ExtNetD() = default;

void ExtNetD::start() { extnetdimpl_->start(); }

void ExtNetD::stop() { extnetdimpl_->stop(); }

}  // namespace extnetservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
