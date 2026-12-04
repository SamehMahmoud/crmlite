package com.crmlite.web.forms;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import com.crmlite.api.lead.dto.LeadRequest;
import com.crmlite.api.lead.entities.LeadForm;
import com.crmlite.api.lead.entities.LeadFormField;

@Component
public class FormSubmissionFactory {

    public LeadRequest create(LeadForm form, Map<String, String> submittedValues) {
        LeadRequest request = new LeadRequest();
        request.setExtraAttributes(new LinkedHashMap<>());
        Map<String, String> values = submittedValues == null ? Map.of() : submittedValues;
        Set<String> assignedLeadFields = new HashSet<>();

        if (form == null) {
            throw invalidSubmission("This form has an invalid field configuration.");
        }

        if (form.getFields() != null) {
            for (LeadFormField field : form.getFields()) {
                if (field == null || field.getType() == null || field.getFieldName() == null || field.getFieldName().isBlank()) {
                    throw invalidSubmission("This form has an invalid field configuration.");
                }

                String leadField = resolveLeadField(field);
                if (leadField != null && !assignedLeadFields.add(leadField)) {
                    throw invalidSubmission("This form contains more than one " + leadField + " field.");
                }

                String value = values.get(field.getFieldName());
                value = value == null ? null : value.trim();
                if (value != null && value.isEmpty()) {
                    value = null;
                }
                if (value == null) {
                    if (field.isRequired()) {
                        throw invalidSubmission("Please complete the required field: " + field.getFieldLabel());
                    }
                    continue;
                }

                validateFieldValue(field, value);
                if (leadField == null) {
                    request.getExtraAttributes().put(field.getFieldName(), value);
                } else {
                    validateLeadFieldValue(leadField, value);
                    setLeadFieldValue(request, leadField, value);
                }
            }
        }

        if (request.getName() == null || request.getName().isBlank()) {
            throw invalidSubmission("This form must include a completed full name field.");
        }

        return request;
    }

    private void setLeadFieldValue(LeadRequest request, String fieldName, String value) {
        switch (fieldName) {
            case "name" -> request.setName(value);
            case "email" -> request.setEmail(value);
            case "phone" -> request.setPhone(value);
            case "companyName" -> request.setCompanyName(value);
            case "jobTitle" -> request.setJobTitle(value);
            case "website" -> request.setWebsite(value);
            case "budget" -> request.setBudget(new BigDecimal(value));
            default -> throw new IllegalArgumentException("Unknown Lead field: " + fieldName);
        }
    }

    private void validateFieldValue(LeadFormField field, String value) {
        if (field.getType() == LeadFormField.FieldType.DROP_DOWN) {
            boolean isValidOption = field.getOptions() != null && Arrays.stream(field.getOptions())
                    .filter(option -> option != null)
                    .map(String::trim)
                    .anyMatch(value::equals);
            if (!isValidOption) {
                throw invalidSubmission("Choose a valid option for " + field.getFieldLabel() + ".");
            }
        }

        if (field.getType() == LeadFormField.FieldType.EMAIL
                && !value.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw invalidSubmission("Enter a valid email address for " + field.getFieldLabel() + ".");
        }

        if (field.getType() == LeadFormField.FieldType.NUMERIC) {
            try {
                new BigDecimal(value);
            } catch (NumberFormatException exception) {
                throw invalidSubmission("Enter a valid number for " + field.getFieldLabel() + ".");
            }
        }
    }

    private void validateLeadFieldValue(String fieldName, String value) {
        int maxLength = switch (fieldName) {
            case "name" -> 200;
            case "email", "phone", "companyName", "jobTitle", "website" -> 100;
            default -> Integer.MAX_VALUE;
        };
        if (value.length() > maxLength) {
            throw invalidSubmission(fieldName + " must be at most " + maxLength + " characters.");
        }

        if (fieldName.equals("budget")) {
            try {
                BigDecimal budget = new BigDecimal(value).stripTrailingZeros();
                int integerDigits = Math.max(0, budget.precision() - budget.scale());
                if (integerDigits > 13 || budget.scale() > 2) {
                    throw invalidSubmission("Budget must fit in 15 digits with no more than 2 decimal places.");
                }
            } catch (NumberFormatException exception) {
                throw invalidSubmission("Enter a valid budget.");
            }
        }
    }

    private String resolveLeadField(LeadFormField field) {
        String fieldName = field.getFieldName();
        String normalizedName = normalize(fieldName);
        String mappedField = switch (normalizedName) {
            case "name", "fullname" -> "name";
            case "email", "workemail", "emailaddress" -> "email";
            case "phone", "phonenumber" -> "phone";
            case "company", "companyname" -> "companyName";
            case "jobtitle" -> "jobTitle";
            case "website" -> "website";
            case "budget" -> "budget";
            default -> null;
        };

        if (mappedField != null || !fieldName.matches("field_\\d+")) {
            return mappedField;
        }

        return switch (normalize(field.getFieldLabel())) {
            case "name", "fullname" -> "name";
            case "email", "workemail", "emailaddress" -> "email";
            case "phone", "phonenumber" -> "phone";
            case "company", "companyname" -> "companyName";
            case "jobtitle" -> "jobTitle";
            case "website" -> "website";
            case "budget" -> "budget";
            default -> null;
        };
    }

    private String normalize(String value) {
        return value == null ? "" : value.replaceAll("[^A-Za-z0-9]", "").toLowerCase(Locale.ROOT);
    }

    private ResponseStatusException invalidSubmission(String reason) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, reason);
    }
}
