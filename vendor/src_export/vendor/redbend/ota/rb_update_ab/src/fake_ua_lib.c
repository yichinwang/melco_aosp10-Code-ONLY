#include "rb_ab_update_func.h"
#include "rb_ab_update_types.h"

int perform_update(const char *delta_path, struct UpdateEngineCallbacks callbacks) { return 0; }

/*
 * check_update - returns true if ota package passed via delta_path is
 * applicable
 */
int check_update(const char *zip_path) { return 0; }

/*
 * suspend a currently running update.
 */
void suspend_update() {}

/*
 * resume previsouly suspended update
 */
void resume_update() {}

/*
 * cancels a running update
 */
void cancel_update() {}
