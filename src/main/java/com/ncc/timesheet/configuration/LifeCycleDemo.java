package com.ncc.timesheet.configuration;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

public class LifeCycleDemo implements InitializingBean, DisposableBean {

    public LifeCycleDemo() {
        System.out.println("1. Constructor");
    }

    @PostConstruct
    public void postConstruct() {
        System.out.println("2. @PostConstruct - Bean initialized");
    }

    @Override
    public void afterPropertiesSet() {
        System.out.println("3. afterPropertiesSet() - Bean is ready to use");
    }

    public void customInit() {
        System.out.println("4. customInit() ");
    }

    @PreDestroy
    public void preDestroy() {
        System.out.println("5. @PreDestroy - Bean is destroying");
    }

    @Override
    public void destroy() {
        System.out.println("6. destroy()");
    }

    public void customDestroy() {
        System.out.println("7. customDestroy()");
    }
}
