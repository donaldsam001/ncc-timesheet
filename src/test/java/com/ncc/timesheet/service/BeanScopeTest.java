package com.ncc.timesheet.service;

import com.ncc.timesheet.service.util.UserSession;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class BeanScopeTest {
    @Autowired
    ApplicationContext context;

    @Test
    void shouldCreateNewPrototypeInstance(){
        UserSession bean1 = context.getBean(UserSession.class);
        UserSession bean2 = context.getBean(UserSession.class);

        assertNotSame(bean1, bean2);
        assertNotEquals(bean1.getId(), bean2.getId());
    }

    @Test
    void createSingletonInstance(){
        TimesheetService bean1 = context.getBean(TimesheetService.class);
        TimesheetService bean2 = context.getBean(TimesheetService.class);
        assertSame(bean1, bean2);
    }
}
