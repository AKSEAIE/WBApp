package com.example.tbd.utilities;

import java.util.regex.Pattern;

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

        throw new RuntimeException("Error could not be found");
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
