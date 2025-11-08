package com.yourcompany.automation.worker.executor;

import com.yourcompany.automation.worker.listener.TestResultListener;
import com.yourcompany.automation.worker.model.TestRunRequest;
import io.qameta.allure.testng.AllureTestNg;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.testng.TestNG;
import org.testng.xml.XmlClass;
import org.testng.xml.XmlSuite;
import org.testng.xml.XmlTest;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Manages the dynamic creation and execution of TestNG suites.
 */
@Component
@Slf4j
public class TestExecutionManager {

    private final DriverFactory driverFactory;
    private final TestResultListener testResultListener;

    @Autowired
    public TestExecutionManager(DriverFactory driverFactory, TestResultListener testResultListener) {
        this.driverFactory = driverFactory;
        this.testResultListener = testResultListener;
    }

    public void runTests(TestRunRequest request) {
        log.info("Executing tests filtered by groups: {}", request.getTags());
        TestResultListener.setCurrentRunId(request.getRunId());

        XmlSuite suite = new XmlSuite();
        suite.setName("Dynamic Test Suite for Run ID: " + request.getRunId());

        // Configure Parallel Execution using the corrected field name
        int threadCount = request.getThreadCount() > 0 ? request.getThreadCount() : 1;
        suite.setThreadCount(threadCount);
        suite.setParallel(XmlSuite.ParallelMode.METHODS);
        log.info("Test suite configured to run with {} threads in parallel mode: {}", threadCount, suite.getParallel());

        XmlTest test = new XmlTest(suite);
        test.setName("Regression Test Run");

        List<XmlClass> xmlClasses = new ArrayList<>();
        xmlClasses.add(new XmlClass("com.yourcompany.automation.worker.test.WebTests"));
        xmlClasses.add(new XmlClass("com.yourcompany.automation.worker.test.APITests"));

        if (request.getTags() != null && !request.getTags().isEmpty()) {
            test.setIncludedGroups(request.getTags());
            log.info("Filtering tests to include groups: {}", request.getTags());
        } else {
            log.warn("No specific tags provided, running all tests found.");
        }
        test.setXmlClasses(xmlClasses);

        // Pass parameters using the corrected field name
        test.addParameter("browserType", request.getTargetBrowser());

        // Run TestNG
        TestNG tng = new TestNG();

        // --- FIX 2: Set Output Directory on TestNG object ---
        tng.setOutputDirectory("/reports/testng-output");

        tng.setXmlSuites(Collections.singletonList(suite));
        tng.addListener(new AllureTestNg());
        tng.addListener(testResultListener);
        tng.setUseDefaultListeners(false);

        log.info("Starting TestNG execution for Run ID: {}", request.getRunId());
        try {
            tng.run();
            log.info("TestNG execution completed for Run ID: {}", request.getRunId());
        } catch (Exception e) {
            log.error("Exception during TestNG execution for Run ID: {}", request.getRunId(), e);
            testResultListener.forceFinalizeAndReport(request.getRunId(), e);
        }
    }
}