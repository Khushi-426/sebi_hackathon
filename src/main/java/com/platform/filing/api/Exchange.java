package com.platform.filing.api;

/**
 * The SME exchange a filing targets. Exchange differences are expressed as rule scoping and
 * export-format config (§7.3) — never as code branches.
 */
public enum Exchange {
    NSE_EMERGE,
    BSE_SME
}
