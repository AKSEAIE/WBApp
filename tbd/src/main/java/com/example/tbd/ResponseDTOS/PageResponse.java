package com.example.tbd.ResponseDTOS;

import java.util.List;
import java.util.function.Function;

import org.springframework.data.domain.Page;

/**
 * One slice of a list endpoint. Every collection that grows with use returns this rather than a
 * bare array, so a browse can never ask the database for the whole table.
 */
public class PageResponse<T> {

    private List<T> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
    private boolean last;

    public PageResponse(List<T> content, int page, int size, long totalElements, int totalPages, boolean last){
        this.content = content;
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
        this.totalPages = totalPages;
        this.last = last;
    }

    /** Maps a repository page of entities into a page of DTOs without losing the paging numbers. */
    public static <E, T> PageResponse<T> of(Page<E> page, Function<List<E>, List<T>> mapper){
        return new PageResponse<>(
                mapper.apply(page.getContent()),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast());
    }

    public List<T> getContent(){ return content; }
    public int getPage(){ return page; }
    public int getSize(){ return size; }
    public long getTotalElements(){ return totalElements; }
    public int getTotalPages(){ return totalPages; }
    public boolean isLast(){ return last; }
}
