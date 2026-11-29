package com.zyj79.tiku;

import androidx.room.TypeConverter;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;

public class QuizConverters {
    @TypeConverter
    public static String stringsToJson(List<String> values) {
        JSONArray array = new JSONArray();
        if (values != null) for (String value : values) array.put(value);
        return array.toString();
    }

    @TypeConverter
    public static List<String> jsonToStrings(String json) {
        List<String> result = new ArrayList<>();
        if (json == null) return result;
        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) result.add(array.optString(i));
        } catch (JSONException ignored) {
            // Return an empty list for malformed or legacy values.
        }
        return result;
    }

    @TypeConverter
    public static String integersToJson(List<Integer> values) {
        JSONArray array = new JSONArray();
        if (values != null) for (Integer value : values) array.put(value);
        return array.toString();
    }

    @TypeConverter
    public static List<Integer> jsonToIntegers(String json) {
        List<Integer> result = new ArrayList<>();
        if (json == null) return result;
        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) result.add(array.optInt(i));
        } catch (JSONException ignored) {
            // Return an empty list for malformed or legacy values.
        }
        return result;
    }
}
