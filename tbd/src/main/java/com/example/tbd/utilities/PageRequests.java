package com.example.tbd.utilities;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/**
 * Turns the page/size a caller asked for into one the database is willing to answer.
 *
 * The clamp is the point: without an enforced ceiling a caller can simply ask for a size of a
 * million and the ceiling stops being a ceiling.
 */
public final class PageRequests {

    public static final int DEFAULT_SIZE = 20;
    public static final int MAX_SIZE = 100;

    private PageRequests(){}

    public static Pageable of(Integer page, Integer size){
        return PageRequest.of(clampPage(page), clampSize(size));
    }

    public static Pageable of(Integer page, Integer size, Sort sort){
        return PageRequest.of(clampPage(page), clampSize(size), sort);
    }

    private static int clampPage(Integer page){
        return page == null || page < 0 ? 0 : page;
    }

    private static int clampSize(Integer size){
        if(size == null || size < 1){
            return DEFAULT_SIZE;
        }
        return Math.min(size, MAX_SIZE);
    }
}
