package com.airtribe.meditrack.util;

import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.MedicalEntity;
import com.airtribe.meditrack.exception.InvalidDataException;

import java.util.*;
import java.util.function.Predicate;

public class DataStore <T extends MedicalEntity> implements Iterable<T>{
    private final Map<Integer, T> items = new LinkedHashMap<>();

    public void add(T item) throws InvalidDataException{
        if(item == null){
            throw new InvalidDataException("item","Cannot store null");
        }
        if(items.putIfAbsent(item.getId(),item) != null){
            throw new InvalidDataException("item","Duplicate Id : " + item.getId());
        }
    }
    public Optional<T> findById(int id){
        return Optional.ofNullable(items.get(id));
    }
    public boolean remove(int id) {
        return items.remove(id) != null;
    }

    public List<T> getAll() {
        return new ArrayList<>(items.values());
    }

    public List<T> findAll(Predicate<T> filter) {
        List<T> result = new ArrayList<>();
        for (T item : items.values()) {
            if (filter.test(item)) {
                result.add(item);
            }
        }
        return result;
    }

    public int size() {
        return items.size();
    }
    @Override
    public Iterator<T> iterator() {
        return items.values().iterator();
    }
}
