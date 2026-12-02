package com.crmlite.api.lead.entities;

public class LeadFormField{

    private String fieldName;
    private String fieldLabel;
    private boolean required;
    private String defaultValue;
    private FieldType type;
    private String[] options;
    
    public enum FieldType{
        EMAIL, PHONE, NUMERIC, TEXT, DROP_DOWN, LONG_TEXT, 
    }

    public LeadFormField() {
    }

    public LeadFormField(String fieldName, String fieldLabel, boolean required, String defaultValue, FieldType type) {
        this.fieldName = fieldName;
        this.fieldLabel = fieldLabel;
        this.required = required;
        this.defaultValue = defaultValue;
        this.type = type;
    }

    public String getFieldName() {
        return fieldName;
    }

    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }

    public String getFieldLabel() {
        return fieldLabel;
    }

    public void setFieldLabel(String fieldLabel) {
        this.fieldLabel = fieldLabel;
    }

    public boolean isRequired() {
        return required;
    }

    public void setRequired(boolean required) {
        this.required = required;
    }

    public String getDefaultValue() {
        return defaultValue;
    }

    public void setDefaultValue(String defaultValue) {
        this.defaultValue = defaultValue;
    }

    public FieldType getType() {
        return type;
    }

    public void setType(FieldType type) {
        this.type = type;
    }

    public void setOptions(String[] options) {
        this.options = options;
    }

    public String[] getOptions() {
        return options;
    }



}
