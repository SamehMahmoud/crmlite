package com.crmlite.domains.contact.dto;

import java.util.List;

import org.springframework.data.domain.Page;

public class CompanyPageDTO {

    private final List<CompanyDTO> content;
    private final int page;
    private final int pageSize;
    private final long totalElements;
    private final int totalPages;
    private final boolean hasNext;
    private final boolean hasPrevious;

    public CompanyPageDTO(Page<CompanyDTO> companies) {
        this.content = companies.getContent();
        this.page = companies.getNumber();
        this.pageSize = companies.getSize();
        this.totalElements = companies.getTotalElements();
        this.totalPages = companies.getTotalPages();
        this.hasNext = companies.hasNext();
        this.hasPrevious = companies.hasPrevious();
    }

    public List<CompanyDTO> getContent() { return content; }
    public int getPage() { return page; }
    public int getPageSize() { return pageSize; }
    public long getTotalElements() { return totalElements; }
    public int getTotalPages() { return totalPages; }
    public boolean isHasNext() { return hasNext; }
    public boolean isHasPrevious() { return hasPrevious; }
}
