package com.mechnikitachi.miplorer;

import android.content.Context;
import android.content.SharedPreferences;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public final class OperationHistory {
    private static SharedPreferences prefs(Context c){return c.getSharedPreferences("miplorer_operation_history",Context.MODE_PRIVATE);}
    public static synchronized void add(Context c,String message){
        List<String> items=get(c);String stamp=DateFormat.getDateTimeInstance(DateFormat.SHORT,DateFormat.SHORT).format(new Date());items.add(0,stamp+" — "+message);while(items.size()>50)items.remove(items.size()-1);save(c,items);
    }
    public static synchronized List<String> get(Context c){List<String> result=new ArrayList<>();int count=prefs(c).getInt("count",0);for(int i=0;i<count;i++){String value=prefs(c).getString("item_"+i,null);if(value!=null)result.add(value);}return result;}
    public static synchronized void clear(Context c){prefs(c).edit().clear().apply();}
    private static void save(Context c,List<String> items){SharedPreferences.Editor e=prefs(c).edit().clear().putInt("count",items.size());for(int i=0;i<items.size();i++)e.putString("item_"+i,items.get(i));e.apply();}
}
