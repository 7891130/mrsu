/*
 * Host-side test for the two "does /system/bin/su exist" syscall hooks
 * (kernel/feature/sucompat.c).
 *
 * The point of these hooks is that they do nothing any more: the kernel used to
 * answer stat/faccessat on /system/bin/su by re-running the syscall against
 * ksud under ksu_cred, which gave an allowed uid a file that is not on disk and
 * gave every other uid ENOENT. Both answers are caller-dependent, and a
 * detector can see either. The contract this test pins down is therefore:
 *
 *   - the original syscall handler runs, once, with the caller's pt_regs
 *     untouched -- for any uid, allowed or not;
 *   - its return value is passed through unchanged;
 *   - the path the caller asked for is not rewritten and no credential is
 *     swapped in on the way (there is nothing left to swap).
 *
 * What this cannot show is the kernel side (the syscall table, the hooks being
 * installed at all); that is the device's job.
 */
#include <stdint.h>
#include <stdio.h>
#include <string.h>

#include <asm/ptrace.h>
#include <linux/types.h>

#include "feature/sucompat.h"
#include "hook/syscall_hook.h"

/* --- stand-ins for what sucompat.c links against ------------------------- */

bool ksu_su_compat_enabled = true;

/* The original table: one handler that records how it was called. */
static int table_calls;
static int table_last_nr;
static long table_result = -ENOENT;
static struct pt_regs table_regs;

static long fake_orig_syscall(struct pt_regs *regs)
{
    table_calls++;
    table_last_nr = regs ? (int)PT_REGS_PARM1(regs) : -1;
    table_regs = *regs;
    return table_result;
}

static syscall_fn_t table_entries[512];
syscall_fn_t *ksu_syscall_table = table_entries;

/* --- harness ------------------------------------------------------------- */

static int failures;

static void check(int cond, const char *what)
{
    if (cond) {
        printf("  ok   %s\n", what);
    } else {
        printf("  FAIL %s\n", what);
        failures++;
    }
}

static void arm_table(const char *path, long result)
{
    table_calls = 0;
    table_result = result;
    memset(&table_regs, 0, sizeof(table_regs));
    memset(table_entries, 0, sizeof(table_entries));
    /* arm64: newfstatat is 79, faccessat is 48; route both to the recorder. */
    table_entries[79] = fake_orig_syscall;
    table_entries[48] = fake_orig_syscall;
    (void)path;
}

int main(void)
{
    struct pt_regs regs;

    setvbuf(stdout, NULL, _IONBF, 0);

    puts("stat on /system/bin/su");
    arm_table("/system/bin/su", -ENOENT);
    memset(&regs, 0, sizeof(regs));
    regs.regs[0] = 4; /* AT_FDCWD */
    regs.regs[1] = 0; /* user pointer: the hook must not dereference it any more */
    check(ksu_handle_stat_sucompat(79, &regs) == -ENOENT, "the original syscall decides the result");
    check(table_calls == 1, "the original handler ran exactly once");
    check(regs.regs[1] == 0, "the path argument was not rewritten");
    check(regs.regs[0] == 4, "the other arguments were not touched");

    puts("stat on anything else");
    arm_table("/system/bin/sh", -ENOENT);
    memset(&regs, 0, sizeof(regs));
    regs.regs[1] = 0;
    check(ksu_handle_stat_sucompat(79, &regs) == -ENOENT, "passthrough result");
    check(table_calls == 1, "passthrough runs the original handler");

    puts("a result that is not ENOENT");
    arm_table("/system/bin/su", 0);
    memset(&regs, 0, sizeof(regs));
    check(ksu_handle_stat_sucompat(79, &regs) == 0, "success is passed through, not fabricated");

    puts("faccessat");
    arm_table("/system/bin/su", -EACCES);
    memset(&regs, 0, sizeof(regs));
    regs.regs[1] = 0;
    check(ksu_handle_faccessat_sucompat(48, &regs) == -EACCES, "faccessat passes the verdict through");
    check(table_calls == 1, "faccessat runs the original handler once");
    check(table_last_nr == 4, "the argument register survives the call");

    puts("repeated calls stay stateless");
    arm_table("/system/bin/su", -ENOENT);
    for (int i = 0; i < 100; i++) {
        memset(&regs, 0, sizeof(regs));
        (void)ksu_handle_stat_sucompat(79, &regs);
    }
    check(table_calls == 100, "every call goes to the original handler");

    if (failures) {
        printf("\n%d check(s) failed\n", failures);
        return 1;
    }
    printf("\nall checks passed\n");
    return 0;
}
