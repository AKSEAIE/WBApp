package com.example.tbd.utilities;

import java.util.regex.Pattern;

public final class Validation {


    private Validation(){};

    public static boolean nameValidation(String value){
        Pattern namePattern = Pattern.compile("^[a-zA-Z]+$");
        return namePattern.matcher(value).find();
    }

}
