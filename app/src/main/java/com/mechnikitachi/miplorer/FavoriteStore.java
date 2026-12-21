package com.mechnikitachi.miplorer;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public final class FavoriteStore {
    public static final class Item {
        public final String type;
        public final String locator;
        public final Strinтдтштҳии7низп85м8ншинп оигьштшр6ьшишмнтни8гмпмщсшg tree;
        public final String label;
        Item(String type,String locator,String tree,String label){this.type=type;this.locator=locator;this.tree=tree;this.label=label;}
    }
    private static SharedPreferences prefs(Context c){return c.getSharedPreferences("miplorer_favorites",Context.MODE_PRIVATE);}
    public static synchronized boolean toggle(Context c,String type,String locator,String tree,String label){
        List<Item> items=get(c);for(Item item:items)if(item.locator.equals(locator)){remove(c,locator);return false;}
        items.add(new Item(type,locator,tree==null?"":tree,label==null||label.isEmpty()?locator:label));save(c,items);return true;
    }
    public static synchronized void remove(Context c,String locator){List<Item> items=get(c);List<Item> keep=new ArrayList<>();for(Item item:items)if(!item.locator.equals(locator))keep.add(item);save(c,keep);}
    public static synchronized List<Item> get(Context c){
        List<Item> result=new ArrayList<>();String raw=prefs(c).getString("items","[]");try{JSONArray array=new JSONArray(raw);for(int i=0;i<array.length();i++){JSONObject o=array.optJSONObject(i);if(o!=null)result.add(new Item(o.optString("type"),o.optString("locator"),o.optString("tree"),o.optString("label")));}}catch(Exception ignored){}return result;
    }
    private static void save(Context c,List<Item> items){JSONArray array=new JSONArray();for(Item item:items){JSONObject o=new JSONObject();try{o.put("type",item.type);o.put("locator",item.locator);o.put("tree",item.tree);o.put("label",item.label);array.put(o);}catch(Exception ignored){}}prefs(c).edit().putString("items",array.toString()).apply();}
}
