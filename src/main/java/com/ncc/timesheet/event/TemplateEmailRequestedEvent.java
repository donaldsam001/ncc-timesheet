package com.ncc.timesheet.event;

import java.util.Locale;
import java.util.Map;

public record TemplateEmailRequestedEvent(
        String recipient,
        String template,
        String subjectCode,
        Map<String, Object> variables,
        Locale locale
) {
    public TemplateEmailRequestedEvent {
        variables = Map.copyOf(variables);
    }
}
