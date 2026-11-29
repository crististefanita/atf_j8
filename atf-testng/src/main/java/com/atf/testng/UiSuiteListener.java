package com.atf.testng;

import org.testng.ISuite;
import org.testng.ISuiteListener;

/** One report session per native TestNG suite; every invocation owns its browser. */
public final class UiSuiteListener implements ISuiteListener {
    @Override public void onStart(ISuite suite) { SuiteRuns.acquire(suite); }
    @Override public void onFinish(ISuite suite) { SuiteRuns.close(suite); }
}
