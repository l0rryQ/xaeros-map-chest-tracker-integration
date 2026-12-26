package fewwan.xaerosmapchesttrackerintegration.plugin;

import fewwan.xaerosmapchesttrackerintegration.util.CountUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import red.jackf.chesttracker.api.memory.Memory;
import red.jackf.chesttracker.api.memory.MemoryBank;
import red.jackf.chesttracker.api.memory.MemoryBankAccess;
import red.jackf.chesttracker.api.providers.ProviderUtils;
import red.jackf.whereisit.api.SearchRequest;
import red.jackf.whereisit.api.SearchResult;
import red.jackf.whereisit.client.api.WhereIsItClientPlugin;
import red.jackf.whereisit.client.api.events.OnResult;
import red.jackf.whereisit.client.api.events.OnResultsCleared;
import red.jackf.whereisit.client.api.events.SearchInvoker;
import xaero.common.minimap.waypoints.Waypoint;
import xaero.hud.minimap.BuiltInHudModules;
import xaero.hud.minimap.module.MinimapSession;
import xaero.hud.minimap.waypoint.WaypointColor;
import xaero.hud.minimap.waypoint.WaypointPurpose;
import xaero.hud.minimap.waypoint.set.WaypointSet;
import xaero.hud.minimap.world.MinimapWorld;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public class WhereIsItXaerosMapChestTrakerIntegrationPlugin implements WhereIsItClientPlugin {
    private static final String SUFFIX = " [CT]";
    private static final WaypointColor WAYPOINT_COLOR = WaypointColor.BLACK;
    private static boolean running = false;
    private static Item searchItem = null;

    private static Item getItemFromSearchRequest(SearchRequest request) {
        ListTag criterionList = request.toTag();

        for (Tag element : criterionList) {
            if (element instanceof CompoundTag compound) {
                if ("whereisit:item".equals(compound.getString("type").orElse(null))) {
                    Optional<String> itemId = compound.getString("item");
                    if (itemId.isPresent()) {
                        Identifier itemIdentifier = Identifier.tryParse(itemId.get());
                        if (itemIdentifier != null) {
                            return BuiltInRegistries.ITEM.getOptional(itemIdentifier).orElse(null);
                        }
                    }
                }
            }
        }

        return null;
    }

    public static boolean doSearch(SearchRequest request, Consumer<Collection<SearchResult>> collectionConsumer) {
        searchItem = getItemFromSearchRequest(request);
        return true;
    }

    private static WaypointSet getCurrentWaypointSet() {
        MinimapSession session = BuiltInHudModules.MINIMAP.getCurrentSession();
        if (session == null) return null;

        MinimapWorld world = session.getWorldManager().getCurrentWorld();
        if (world == null) return null;

        return world.getCurrentWaypointSet();
    }

    private static void onResults(Collection<SearchResult> results) {
        if (searchItem == null) return;
        running = true;

        WaypointSet waypointSet = getCurrentWaypointSet();
        if (waypointSet == null) return;

        Optional<Identifier> key = ProviderUtils.getPlayersCurrentKey();
        Optional<MemoryBank> optionalMemoryBank = MemoryBankAccess.INSTANCE.getLoaded();
        if (optionalMemoryBank.isEmpty()) return;
        MemoryBank memoryBank = optionalMemoryBank.get();

        for (SearchResult result : results) {
            BlockPos pos = result.pos();

            Optional<Memory> optionalMemory = memoryBank.getMemory(key, pos);
            if (optionalMemory.isEmpty()) continue;

            Memory memory = optionalMemory.get();
            int totalItemCount = CountUtils.countItemsOf(memory.items(), searchItem);

            String itemName = Component.translatable(searchItem.getDescriptionId()).getString();
            String waypointName = totalItemCount + " " + itemName + SUFFIX;
            String waypointLabel = totalItemCount <= 99 ? String.valueOf(totalItemCount) : "99";

            waypointSet.add(new Waypoint(pos.getX(), pos.getY(), pos.getZ(),
                    waypointName, waypointLabel, WAYPOINT_COLOR, WaypointPurpose.NORMAL, true));
        }
    }

    private static void onResultsCleared() {
        if (!running) return;
        running = false;
        searchItem = null;

        WaypointSet waypointSet = getCurrentWaypointSet();
        if (waypointSet == null) return;

        List<Waypoint> toRemove = new ArrayList<>();
        for (Waypoint waypoint : waypointSet.getWaypoints()) {
            if (waypoint.isTemporary() && waypoint.getName().endsWith(SUFFIX)) {
                toRemove.add(waypoint);
            }
        }
        waypointSet.removeAll(toRemove);
    }

    @Override
    public void load() {
        SearchInvoker.EVENT.register(WhereIsItXaerosMapChestTrakerIntegrationPlugin::doSearch);
        OnResult.EVENT.register(WhereIsItXaerosMapChestTrakerIntegrationPlugin::onResults);
        OnResultsCleared.EVENT.register(WhereIsItXaerosMapChestTrakerIntegrationPlugin::onResultsCleared);
    }
}
