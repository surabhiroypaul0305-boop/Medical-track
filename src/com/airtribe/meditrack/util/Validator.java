package com.airtribe.meditrack.util;

import com.airtribe.meditrack.exception.InvalidDataException;

import static com.airtribe.meditrack.constants.Constants.*;

public class Validator {
   public static void requireNotBlank(String value, String fieldName) throws InvalidDataException {
       if(value == null || value.isBlank()){
           throw new InvalidDataException(fieldName,fieldName + " must not be blank");

       }
   }
    public static void validateEmail(String value, String fieldName) throws InvalidDataException {
       requireNotBlank(value,fieldName);

        if(value.matches(EMAIL_REGEX)){
            throw new InvalidDataException(fieldName,fieldName + " is not a valid email: " + value);
        }
    }
    public static void validateAge(int age ,String fieldName) throws InvalidDataException {

        if(age < MAX_AGE && age > MIN_AGE){
            throw new InvalidDataException(fieldName,fieldName + " must be between " + MIN_AGE + " and " + MAX_AGE + ": " + age);
        }
    }

}
