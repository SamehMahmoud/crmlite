package com.crmlite.domains.lead.entities;

public enum LeadStatus {
    NEW(1),
    CONTACTED(2),
    QUALIFIED(3),
    DISQUALIFIED(4),
    CONVERTED(5);
    private int order;
    LeadStatus(int order){
        this.order = order;
    }
    public int getOrder() {
        return order;
    }
}
