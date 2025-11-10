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
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Manages dynamic TestNG suites and executes each incoming job on a thread pool
 * so a single worker container can run multiple jobs concurrently.
 */
@Component
@Slf4j
public class TestExecutionManager {

    private final DriverFactory driverFactory;
    private final TestResultListener testResultListener;

    // Thread pool for concurrent job execution inside one worker container.
    // Configure size via WORKER_THREAD_POOL env var (default 5).
    private final ExecutorService executorService;

    @Autowired
    public TestExecutionManager(DriverFactory driverFactory, TestResultListener testResultListener) {
        this.driverFactory = driverFactory;
        this.testResultListener = testResultListener;
        int poolSize = Integer.parseInt(System.getenv().getOrDefault("WORKER_THREAD_POOL", "5"));
        this.executorService = Executors.newFixedThreadPool(poolSize);
        log.info("Worker initialized with thread pool size: {}", poolSize);
    }

    /**
     * Submit a test run for background execution on the pool.
     */
    public void runTests(TestRunRequest request) {
        log.info("Queueing execution for Run ID: {} (tags={}, threads={})",
                request.getRunId(), request.getTags(), request.getThreadCount());

        executorService.submit(() -> {
            try {
                executeTestSuite(request);
            } catch (Exception e) {
                log.error("Execution failed for Run ID: {}", request.getRunId(), e);
                testResultListener.forceFinalizeAndReport(request.getRunId(), e);
            }
        });
    }

    /**
     * Build a TestNG suite on the fly and execute it.
     */
    private void executeTestSuite(TestRunRequest request) {
        log.info("Executing Run ID: {} on thread {}", request.getRunId(), Thread.currentThread().getName());
        TestResultListener.setCurrentRunId(request.getRunId());

        XmlSuite suite = new XmlSuite();
        suite.setName("Dynamic Suite - Run " + request.getRunId());

        int threadCount = request.getThreadCount() > 0 ? request.getThreadCount() : 1;
        suite.setThreadCount(threadCount);
        suite.setParallel(XmlSuite.ParallelMode.METHODS);
        log.info("Suite configured with threadCount={} parallelMode={}", threadCount, suite.getParallel());

        XmlTest test = new XmlTest(suite);
        test.setName("Regression Test Run");

        List<XmlClass> xmlClasses = new ArrayList<>();
        xmlClasses.add(new XmlClass("com.yourcompany.automation.worker.test.WebTests"));
        xmlClasses.add(new XmlClass("com.yourcompany.automation.worker.test.APITests"));

        if (request.getTags() != null && !request.getTags().isEmpty()) {
            test.setIncludedGroups(request.getTags());
            log.info("Included groups: {}", request.getTags());
        }
        test.setXmlClasses(xmlClasses);

        // Pass parameters
        test.addParameter("browserType", request.getTargetBrowser());

        TestNG tng = new TestNG();
        tng.setOutputDirectory("/reports/testng-output/" + request.getRunId());
        tng.addListener(new AllureTestNg());
        tng.addListener(testResultListener);
        tng.setUseDefaultListeners(false);
        tng.setXmlSuites(Collections.singletonList(suite));

        log.info("Starting TestNG for Run ID: {} (container={})",
                request.getRunId(),
                System.getenv().getOrDefault("HOSTNAME", "local"));

        tng.run();

        log.info("Completed Run ID: {}", request.getRunId());
    }
}
