package com.atf.shop.flow;

/** The five source journey variants differ by account and evidence policy, never by browser. */
public enum ShopScenario {
    GUEST_API(false, true, false), GUEST_UI(false, false, false), GUEST_SINGLE_FLOW(false, false, true),
    NEW_ACCOUNT(true, true, false), EXISTING_ACCOUNT(true, true, false);

    private final boolean authenticated;
    private final boolean api;
    private final boolean unified;

    ShopScenario(boolean authenticated, boolean api, boolean unified) {
        this.authenticated = authenticated;
        this.api = api;
        this.unified = unified;
    }

    public boolean authenticated() { return authenticated; }

    public boolean api() { return api; }

    public boolean unified() { return unified; }
}
