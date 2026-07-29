package com.warships.pefueljei.jei;

import com.warships.pefueljei.ClientFuelTable;
import com.warships.pefueljei.FuelEntry;
import com.warships.pefueljei.PeFuelJei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@JeiPlugin
public class PortableEngineFuelJeiPlugin implements IModPlugin {

    @Nullable
    private static IJeiRuntime runtime;

    @Override
    public ResourceLocation getPluginUid() {
        return PeFuelJei.id("jei_plugin");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(
                new PortableEngineFuelCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(PortableEngineFuelCategory.TYPE, ClientFuelTable.entries());
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        // All sixteen dyed engines share one block entity and one fuel table; looked up by id so
        // this compiles and runs without Create Simulated on the classpath.
        for (DyeColor colour : DyeColor.values()) {
            Item engine = BuiltInRegistries.ITEM.get(
                    ResourceLocation.fromNamespaceAndPath("simulated", colour.getName() + "_portable_engine"));
            if (engine != Items.AIR) {
                registration.addRecipeCatalyst(new ItemStack(engine), PortableEngineFuelCategory.TYPE);
            }
        }
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        runtime = jeiRuntime;
    }

    @Override
    public void onRuntimeUnavailable() {
        runtime = null;
    }

    /**
     * Pushes a freshly synced table into a JEI that has already loaded.
     *
     * <p>Hide-then-add-then-unhide rather than a plain add: {@link FuelEntry} is a record, so JEI
     * identifies rows by value. Rows whose burn time is unchanged get hidden and immediately
     * unhidden (no visible change, no duplicate), while rows that changed stay hidden in their
     * old form. {@link ClientFuelTable} skips the call entirely when nothing changed.
     */
    public static void refresh() {
        IJeiRuntime jei = runtime;
        if (jei == null) {
            // JEI has not loaded yet; registerRecipes will read the table when it does.
            return;
        }

        IRecipeManager recipes = jei.getRecipeManager();
        List<FuelEntry> stale = recipes.createRecipeLookup(PortableEngineFuelCategory.TYPE)
                .includeHidden()
                .get()
                .toList();
        recipes.hideRecipes(PortableEngineFuelCategory.TYPE, stale);

        List<FuelEntry> current = ClientFuelTable.entries();
        recipes.addRecipes(PortableEngineFuelCategory.TYPE, current);
        recipes.unhideRecipes(PortableEngineFuelCategory.TYPE, current);
    }
}
