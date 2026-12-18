package dev.huicat.farbound.mixin;

import net.minecraft.client.resources.language.ClientLanguage;
import net.minecraft.locale.Language;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Mixin(ClientLanguage.class)
abstract class LanguageMixin {
    // 只有 Loader 时，原版不会自动加载模组语言文件。先填入默认译文，后加载的资源包仍可覆盖。
    @ModifyVariable(method = "loadFrom", at = @At("STORE"), ordinal = 0)
    private static Map<String, String> farbound$translations(Map<String, String> entries, ResourceManager resources,
                                                            List<String> languages, boolean rtl) {
        String locale = languages.contains("zh_cn") ? "zh_cn" : "en_us";
        String path = "lang/" + locale + ".json";
        if (resources.getResource(ResourceLocation.fromNamespaceAndPath("farbound", path)).isPresent()) return entries;
        try (var stream = ClientLanguage.class.getResourceAsStream("/assets/farbound/" + path)) {
            Language.loadFromJson(stream, entries::put);
        } catch (IOException e) {
            System.getLogger("Farbound").log(System.Logger.Level.WARNING, "Cannot load " + path, e);
        }
        return entries;
    }
}
