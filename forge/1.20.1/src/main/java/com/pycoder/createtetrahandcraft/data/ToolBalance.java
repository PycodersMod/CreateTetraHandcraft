package com.pycoder.createtetrahandcraft.data;

import com.google.gson.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Immutable snapshot. Overlay order is defaults, material, head default, head material. */
public final class ToolBalance {
    public record Material(double bonus, double base, int capacity, Integer tint) {}
    private final JsonObject root;
    private final Map<String, Map<String,Material>> byHead = new HashMap<>();

    public static ToolBalance bundled() {
        String file = "/data/create_tetra_handcraft/tool_properties/defaults.json";
        try (var in = new InputStreamReader(Objects.requireNonNull(ToolBalance.class.getResourceAsStream(file)),
                                           StandardCharsets.UTF_8)) {
            return new ToolBalance(JsonParser.parseReader(in).getAsJsonObject());
        } catch(IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private ToolBalance(JsonObject root) {
        this.root = root;
        if (!Set.of("values","materials","heads").equals(root.keySet()))
            throw new IllegalArgumentException("Expected values, materials and heads");
        var values = root.getAsJsonObject("values");
        for (String k : values.keySet()) number(values,k);
        for (String k : List.of("intake_mb","output_mb","reference_speed","head_hone","handle_hone","butt_hone",
                "durability_hone","wrap_low","wrap_medium","wrap_high","fluid_hone_mb","craft_hone"))
            number(values,k);
        byHead.put("", resolve(new JsonObject()));
        root.getAsJsonObject("heads").entrySet().forEach(e ->
                byHead.put(e.getKey(),resolve(e.getValue().getAsJsonObject())));
    }

    private Map<String,Material> resolve(JsonObject head) {
        var materials = root.getAsJsonObject("materials");
        var names = new HashSet<>(materials.keySet());
        names.addAll(head.keySet());
        names.add("default");
        Map<String,Material> result = new HashMap<>();
        for(String name : names) {
            var row = new JsonObject();
            for (var layer : List.of(materials,head)) {
                if(layer.has("default")) merge(row,layer.getAsJsonObject("default"));
                if(layer.has(name)) merge(row,layer.getAsJsonObject(name));
            }
            var tint = row.remove("tint");
            String color = tint == null ? "tetra" : tint.getAsString();
            if (!color.equals("tetra") && !color.matches("#[0-9a-fA-F]{6}"))
                throw new IllegalArgumentException("Expected tetra or #RRGGBB tint for "+name);
            if(!row.keySet().equals(Set.of("base","bonus","capacity")))
                throw new IllegalArgumentException("Invalid material properties for "+name);
            result.put(name,new Material(number(row,"bonus"),number(row,"base"),(int)number(row,"capacity"),
                    color.equals("tetra") ? null : Integer.parseInt(color.substring(1),16)));
        }
        return result;
    }

    private static double number(JsonObject o,String key) {
        var v=o.get(key);
        if(v==null || !v.isJsonPrimitive() || !v.getAsJsonPrimitive().isNumber())
            throw new IllegalArgumentException("Expected number for "+key);
        double n=v.getAsDouble();
        boolean integral=Set.of("capacity","fluid_hone_mb","craft_hone","intake_mb","output_mb").contains(key);
        if (!Double.isFinite(n) || n<0 || n>10000000 || (integral && n!=Math.rint(n))
                || (n==0 && (integral || key.equals("reference_speed") || key.equals("base"))))
            throw new IllegalArgumentException("Invalid "+key+": "+v);
        return n;
    }

    private static void merge(JsonObject target, JsonObject patch) {
        patch.entrySet().forEach(e -> {
            var old=target.get(e.getKey());
            if(old!=null && old.isJsonObject() && e.getValue().isJsonObject())
                merge(old.getAsJsonObject(),e.getValue().getAsJsonObject());
            else target.add(e.getKey(),e.getValue().deepCopy());
        });
    }

    public ToolBalance overlay(JsonObject patch) {
        var copy=root.deepCopy();
        merge(copy,patch);
        return new ToolBalance(copy);
    }

    public Material material(String name,String head) {
        var table=byHead.getOrDefault(head,byHead.get(""));
        return table.getOrDefault(name,table.get("default"));
    }

    public double value(String key) { return root.getAsJsonObject("values").get(key).getAsDouble(); }
    public String json() { return root.toString(); }
    public static ToolBalance parse(String json) { return new ToolBalance(JsonParser.parseString(json).getAsJsonObject()); }
}
