package com.airtribe.meditrack.interfaces;

import java.util.List;

public interface Searchable<T> {
    List<T> search(String keyword);

    default boolean containsIgnoreCase(String text,String keyword){
        return text != null && keyword != null
                && text.toLowerCase().contains(keyword.toLowerCase());
    }
}
