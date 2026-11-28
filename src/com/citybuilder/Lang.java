package com.citybuilder;
public class Lang {
    public static boolean isEn = false;
    public static String t(String ru, String en) { return isEn ? en : ru; }
}
