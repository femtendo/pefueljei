package com.warships.pefueljei;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

/**
 * One row of the JEI tab: a fuel the Portable Engine accepts, and how long it burns.
 *
 * <p>Holds the registry id rather than the {@link Fluid} / {@link Item} itself so the same
 * record serves as both the network payload element and the JEI recipe object, and so value
 * equality (which JEI uses to identify recipes) does not depend on registry object identity.
 *
 * @param fluid       true if {@code id} names a fluid, false if it names an item
 * @param ticks       ticks this fuel actually burns for — a bucket for fluids, one item for items
 * @param superheated whether this fuel runs the engine superheated (x2 generated speed)
 */
public record FuelEntry(boolean fluid, ResourceLocation id, int ticks, boolean superheated) {

    public static final StreamCodec<FriendlyByteBuf, FuelEntry> STREAM_CODEC = StreamCodec.of(
            (buf, entry) -> {
                buf.writeBoolean(entry.fluid());
                buf.writeResourceLocation(entry.id());
                buf.writeVarInt(entry.ticks());
                buf.writeBoolean(entry.superheated());
            },
            buf -> new FuelEntry(buf.readBoolean(), buf.readResourceLocation(), buf.readVarInt(), buf.readBoolean()));

    /**
     * False when the sending server has a fuel this client's registries do not — both registries
     * are defaulted, so an unknown id silently becomes EMPTY / AIR rather than null.
     */
    public boolean isKnownHere() {
        return fluid ? asFluid() != Fluids.EMPTY : asItem() != Items.AIR;
    }

    public Fluid asFluid() {
        return BuiltInRegistries.FLUID.get(id);
    }

    public Item asItem() {
        return BuiltInRegistries.ITEM.get(id);
    }

    /**
     * JEI wants an id for recipe objects that are not vanilla {@code Recipe}s. Fluids and items
     * share an id namespace often enough (a fuel fluid and its bucket, say) that the kind has to
     * be part of the path.
     */
    public ResourceLocation uid() {
        return ResourceLocation.fromNamespaceAndPath(
                PeFuelJei.MODID,
                (fluid ? "fluid/" : "item/") + id.getNamespace() + "/" + id.getPath());
    }
}
