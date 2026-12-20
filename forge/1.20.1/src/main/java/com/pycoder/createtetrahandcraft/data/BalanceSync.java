package com.pycoder.createtetrahandcraft.data;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.logging.LogUtils;
import com.pycoder.createtetrahandcraft.CreateTetraHandcraftMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.*;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.network.*;
import java.util.*;

public final class BalanceSync extends SimpleJsonResourceReloadListener {
    private static final String MOD = CreateTetraHandcraftMod.MOD_ID;
    private static final int MAX_JSON = 262144;
    private static final ToolBalance DEFAULTS = ToolBalance.bundled();
    private static volatile ToolBalance server = DEFAULTS;
    private static volatile ToolBalance client = DEFAULTS;
    private static final net.minecraftforge.network.simple.SimpleChannel CHANNEL =
            NetworkRegistry.newSimpleChannel(new ResourceLocation(MOD,"universal"),()->"1","1"::equals,"1"::equals);

    private BalanceSync() { super(new Gson(),"tool_properties"); }

    public static ToolBalance get(boolean clientSide) { return clientSide ? client : server; }

    private record Snapshot(String json) {}

    public static void register() {
        CHANNEL.messageBuilder(Snapshot.class,0,NetworkDirection.PLAY_TO_CLIENT)
                .encoder((msg,buf)->buf.writeUtf(msg.json(),MAX_JSON))
                .decoder(buf->new Snapshot(buf.readUtf(MAX_JSON)))
                .consumerMainThread((msg,context)->{client=ToolBalance.parse(msg.json());})
                .add();
        MinecraftForge.EVENT_BUS.addListener(BalanceSync::onReload);
        MinecraftForge.EVENT_BUS.addListener(BalanceSync::sync);
    }

    private static void onReload(AddReloadListenerEvent event) { event.addListener(new BalanceSync()); }

    private static void sync(OnDatapackSyncEvent event) {
        var msg=new Snapshot(server.json());
        if(event.getPlayer()!=null) CHANNEL.send(PacketDistributor.PLAYER.with(event::getPlayer),msg);
        else event.getPlayerList().getPlayers().forEach(p->CHANNEL.send(PacketDistributor.PLAYER.with(()->p),msg));
    }

    @Override protected void apply(Map<ResourceLocation,JsonElement> files, ResourceManager resources, ProfilerFiller profiler) {
        ToolBalance next=DEFAULTS;
        var ids=new TreeSet<ResourceLocation>(files.keySet());
        ids.removeIf(id->!MOD.equals(id.getNamespace()));
        var defaults=new ResourceLocation(MOD,"defaults");
        var ordered=new ArrayList<>(ids);
        if(ordered.remove(defaults)) ordered.add(0,defaults);
        for(var id:ordered) {
            try {
                var candidate=next.overlay(files.get(id).getAsJsonObject());
                if(candidate.json().getBytes(java.nio.charset.StandardCharsets.UTF_8).length>MAX_JSON)
                    throw new IllegalArgumentException("Balance data exceeds sync limit");
                next=candidate;
            } catch(RuntimeException e) {
                LogUtils.getLogger().error("Ignoring invalid CTH tool properties {}",id,e);
            }
        }
        server=next;
    }
}