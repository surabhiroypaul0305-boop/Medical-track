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

        if(!value.matches(EMAIL_REGEX)){
            throw new InvalidDataException(fieldName,fieldName + " is not a valid email: " + value);
        }
    }
    public static void validatePhone(String value, String fieldName) throws InvalidDataException {
        requireNotBlank(value,fieldName);

        if(!value.matches(PHONE_REGEX)){
            throw new InvalidDataException(fieldName,fieldName + " is not a valid phone number: " + value);
        }
    }
    public static void validateAge(int age ,String fieldName) throws InvalidDataException {

        if(age < MIN_AGE || age > MAX_AGE){
            throw new InvalidDataException(fieldName,fieldName + " must be between " + MIN_AGE + " and " + MAX_AGE + ": " + age);
        }
    }
    public static void requireNonNull(Object value, String fieldName) throws InvalidDataException {
        if (value == null) {
            throw new InvalidDataException(fieldName, fieldName + " must not be null");
        }
    }
    public static void validatePercentage(double value, String fieldName) throws InvalidDataException {
        if (Double.isNaN(value) || value < 0 || value > 100) {
            throw new InvalidDataException(fieldName, fieldName + " must be between 0 and 100: " + value);
        }
    }
}
