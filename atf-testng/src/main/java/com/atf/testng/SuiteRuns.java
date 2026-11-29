package com.atf.testng;

import com.atf.core.RunConfiguration;
import com.atf.reporting.ReportRun;
import java.util.concurrent.ConcurrentHashMap;
import org.testng.ISuite;
import org.testng.xml.XmlSuite;

final class SuiteRuns {
    private static final ConcurrentHashMap<ISuite, ReportRun> RUNS = new ConcurrentHashMap<>();
    private SuiteRuns() { }

    static ReportRun acquire(ISuite suite) {
        requireSequential(suite.getXmlSuite());
        return RUNS.computeIfAbsent(suite, key -> new ReportRun(RunConfiguration.load(), key.getName()));
    }

    static void requireSequential(XmlSuite suite) {
        if (suite.getParallel() != XmlSuite.ParallelMode.NONE
                || suite.getTests().stream().anyMatch(test -> test.getParallel() != XmlSuite.ParallelMode.NONE))
            throw new IllegalArgumentException("This UI adapter requires sequential TestNG execution; remove parallel settings from both suite and test elements");
    }

    static void close(ISuite suite) { var run = RUNS.remove(suite); if (run != null) run.close(); }
}
