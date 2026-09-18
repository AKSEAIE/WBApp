package com.example.tbd.utilities;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.regex.Pattern;

import com.example.tbd.models.Object;
import com.example.tbd.models.PostObject;
import com.example.tbd.models.RequestObject;

public final class Validation {


    private Validation(){};

    public static boolean nameValidation(String value){
        Pattern namePattern = Pattern.compile("^[a-zA-Z]+$");
        return namePattern.matcher(value).find();
    }

    public static boolean fullNameValidation(String value){
        Pattern fullNamePattern = Pattern.compile("^[a-zA-Z]+(\\s[a-zA-Z]+)*$");
        return fullNamePattern.matcher(value).find();
    }

    public static String objectTypeValidation(String type){
         if(type.equalsIgnoreCase("SALE")){
            return "SALE";
        }
        else if(type.equalsIgnoreCase("REQUEST")){
            return "REQUEST";
        }

        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown object type: must be SALE or REQUEST");
    }

    // JPQL's TYPE() operator binds against the entity Class, not the discriminator string,
    // even though the discriminator values themselves are literally "SALE"/"REQUEST".
    public static Class<? extends Object> objectTypeToClass(String type){
        return objectTypeValidation(type).equals("SALE") ? PostObject.class : RequestObject.class;
    }

    public static boolean priceValidation(Double min, Double max){
        if(min == null){min = 0.00;}
        if(max == null){max = 10000000.00;}

        if(min < 0 || max > 10000000 || min > max){
            return false;
        }

        return true;
    }
}
