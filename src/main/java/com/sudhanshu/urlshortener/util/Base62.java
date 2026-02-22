package com.sudhanshu.urlshortener.util;

import java.security.SecureRandom;

public final class Base62 {
    //these both should be static-private and final because they should not be accessed outside and should not be modified also
    private static final char[] ALPHABET = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ".toCharArray();
    private static final SecureRandom RNG = new SecureRandom();

    private Base62(){} //Prevents instantiation. Utility classes shouldn’t be instantiated because they only provide static methods.

    public static String randomCode(int length){
        if (length<=0) throw new IllegalArgumentException("length must be >0");
        char[] buf = new char[length];
        for (int i=0; i<length; i++){
            buf[i] = ALPHABET[RNG.nextInt(ALPHABET.length)];
        }
        return new String(buf);
    }
}
