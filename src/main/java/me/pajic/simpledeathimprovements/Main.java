package me.pajic.simpledeathimprovements;
import com.google.gson.*;
import java.nio.file.*;
import java.util.List;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import me.pajic.simpledeathimprovements.compat.AccessoriesCompat;

public final class Main implements ModInitializer {
    public static Config CONFIG = new Config();
    public enum Keep { ALL, LIST, NONE }
    public static final class Config {
        public boolean noItemSplatterOnDeath=true, noDeathItemDespawn=true;
        public boolean tryItemLavaSaveOnDeath=true, tryItemVoidSaveOnDeath=true;
        public boolean explosionResistantItems=true, playerDropMoreXpOnDeath=true;
        public int droppedExperiencePercent=80;
        public boolean keepArmorOnDeath=false, keepHotbarOnDeath=false;
        public List<String> armorDropList=List.of("minecraft:diamond_chestplate");
        public List<String> hotbarDropList=List.of("minecraft:diamond_pickaxe");
        public Keep keepAccessories=Keep.NONE;
        public List<String> accessoryKeepList=List.of("minecraft:diamond");
    }
    public static String getItemRl(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }
    @Override public void onInitialize() {
        var loader=FabricLoader.getInstance();
        var file=loader.getConfigDir().resolve("simple_death_improvements.json");
        var gson=new GsonBuilder().setPrettyPrinting().create();
        try {
            if (!Files.exists(file)) Files.writeString(file,gson.toJson(CONFIG));
            var c=gson.fromJson(Files.readString(file),Config.class);
            if(c==null || c.keepAccessories==null || c.armorDropList==null || c.hotbarDropList==null ||
                c.accessoryKeepList==null || c.droppedExperiencePercent<1 || c.droppedExperiencePercent>100)
                throw new IllegalArgumentException("Invalid settings in "+file);
            CONFIG=c;
        } catch (java.io.IOException e) {throw new java.io.UncheckedIOException(e);}
        if (loader.isModLoaded("accessories")) AccessoriesCompat.init();
    }
}
