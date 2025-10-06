package com.yourcompany.automation.worker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import com.yourcompany.automation.worker.test.TestMessageSender;

@SpringBootApplication
public class TestRunnerWorkerApplication {

    public static void main(String[] args) {
        ApplicationContext context = SpringApplication.run(TestRunnerWorkerApplication.class, args);

        // Send test message
        TestMessageSender sender = context.getBean(TestMessageSender.class);

    }
}
