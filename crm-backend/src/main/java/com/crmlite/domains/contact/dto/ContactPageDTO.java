package com.crmlite.domains.contact.dto;

import java.util.List;

import org.springframework.data.domain.Page;

public class ContactPageDTO {

    private final List<ContactPreviewDTO> content;
    private final int page;
    private final int pageSize;
    private final long totalElements;
    private final int totalPages;
    private final boolean hasNext;
    private final boolean hasPrevious;

    public ContactPageDTO(Page<ContactPreviewDTO> contacts) {
        this.content = contacts.getContent();
        this.page = contacts.getNumber();
        this.pageSize = contacts.getSize();
        this.totalElements = contacts.getTotalElements();
        this.totalPages = contacts.getTotalPages();
        this.hasNext = contacts.hasNext();
        this.hasPrevious = contacts.hasPrevious();
    }

    public List<ContactPreviewDTO> getContent() { return content; }
    public int getPage() { return page; }
    public int getPageSize() { return pageSize; }
    public long getTotalElements() { return totalElements; }
    public int getTotalPages() { return totalPages; }
    public boolean isHasNext() { return hasNext; }
    public boolean isHasPrevious() { return hasPrevious; }
}
