#include "stc_flash/opts.h"

extern "C" {
    Opts *parse_cli();

    void free_opts(Opts *opts);
}