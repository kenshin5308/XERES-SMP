package com.plugincraft.pinoyabilities;

import com.plugincraft.pinoyabilities.commands.PinoyAbilitiesCommand;
import com.plugincraft.pinoyabilities.listeners.AbilityListener;
import com.plugincraft.pinoyabilities.listeners.CraftingListener;
import com.plugincraft.pinoyabilities.managers.ItemManager;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.inventory.*;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public final class PinoyAbilities extends JavaPlugin {

    private static PinoyAbilities instance;
    private ItemManager itemManager;

    private final ConcurrentHashMap<java.util.UUID, Long> wrathCooldowns = new ConcurrentHashMap<>();
    private long fiestaRitualCooldownUntil = 0;

    @Override
    public void onEnable() {
        instance = this;

        // --- Console Message --- //
        getLogger().info("==================================================");
        getLogger().info(" ");
        getLogger().info("  PinoyAbilities for XERES SMP");
        getLogger().info("  Version: " + getDescription().getVersion());
        getLogger().info("  Author: PluginCraft AI");
        getLogger().info(" ");
        getLogger().info("  Successfully enabled!");
        getLogger().info(" ");
        getLogger().info("==================================================");

        // --- Configuration --- //
        saveDefaultConfig();

        // --- Managers --- //
        this.itemManager = new ItemManager(this);

        // --- Commands & Listeners --- //
        registerCommands();
        registerListeners();

        // --- Recipes --- //
        loadRecipes();
    }

    @Override
    public void onDisable() {
        // --- Console Message --- //
        getLogger().info("==================================================");
        getLogger().info(" ");
        getLogger().info("  PinoyAbilities for XERES SMP");
        getLogger().info("  Successfully disabled!");
        getLogger().info(" ");
        getLogger().info("==================================================");

        // --- Cleanup --- //
        wrathCooldowns.clear();
        Bukkit.resetRecipes(); // Clean up custom recipes
    }

    public void reloadPlugin() {
        reloadConfig();
        Bukkit.resetRecipes();
        loadRecipes();
    }

    private void registerCommands() {
        Objects.requireNonNull(getCommand("pinoyabilities")).setExecutor(new PinoyAbilitiesCommand(this));
    }

    private void registerListeners() {
        Bukkit.getPluginManager().registerEvents(new AbilityListener(this), this);
        Bukkit.getPluginManager().registerEvents(new CraftingListener(this), this);
    }

    public void loadRecipes() {
        FileConfiguration config = getConfig();
        // Load Fiesta Blade Recipe
        if (config.getBoolean("fiesta-fury.enabled", true)) {
            try {
                NamespacedKey fiestaKey = new NamespacedKey(this, "fiesta_blade");
                ShapedRecipe fiestaRecipe = new ShapedRecipe(fiestaKey, itemManager.createFiestaBlade());

                fiestaRecipe.shape(config.getStringList("fiesta-fury.recipe.shape").toArray(new String[0]));

                for (String key : Objects.requireNonNull(config.getConfigurationSection("fiesta-fury.recipe.ingredients")).getKeys(false)) {
                    Material ingredient = Material.matchMaterial(Objects.requireNonNull(config.getString("fiesta-fury.recipe.ingredients." + key)));
                    if (ingredient != null) {
                        fiestaRecipe.setIngredient(key.charAt(0), ingredient);
                    }
                }
                Bukkit.addRecipe(fiestaRecipe);
            } catch (Exception e) {
                getLogger().severe("Could not load Fiesta Blade recipe! Check your config.yml.");
            }
        }

        // Load Lapu-Lapu's Wrath Recipe
        if (config.getBoolean("lapu-lapus-wrath.enabled", true)) {
            try {
                NamespacedKey wrathKey = new NamespacedKey(this, "wrath_mace");
                Material base = Material.matchMaterial(Objects.requireNonNull(config.getString("lapu-lapus-wrath.recipe.base")));
                Material addition = Material.matchMaterial(Objects.requireNonNull(config.getString("lapu-lapus-wrath.recipe.addition")));

                if (base != null && addition != null) {
                    SmithingTransformRecipe wrathRecipe = new SmithingTransformRecipe(
                            wrathKey,
                            itemManager.createWrathMace(),
                            new RecipeChoice.MaterialChoice(Material.NETHERITE_UPGRADE_SMITHING_TEMPLATE),
                            new RecipeChoice.MaterialChoice(base),
                            new RecipeChoice.MaterialChoice(addition)
                    );
                    Bukkit.addRecipe(wrathRecipe);
                }
            } catch (Exception e) {
                getLogger().severe("Could not load Lapu-Lapu's Wrath recipe! Check your config.yml.");
            }
        }
    }

    // --- Getters --- //
    public static PinoyAbilities getInstance() {
        return instance;
    }

    public ItemManager getItemManager() {
        return itemManager;
    }

    public ConcurrentHashMap<java.util.UUID, Long> getWrathCooldowns() {
        return wrathCooldowns;
    }

    public long getFiestaRitualCooldownUntil() {
        return fiestaRitualCooldownUntil;
    }

    public void setFiestaRitualCooldownUntil(long timestamp) {
        this.fiestaRitualCooldownUntil = timestamp;
    }
}
