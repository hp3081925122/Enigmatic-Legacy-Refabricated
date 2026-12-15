package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.gui.AcknowlegmentNameRenderer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vazkii.patchouli.client.book.gui.GuiBook;
import vazkii.patchouli.client.book.gui.GuiBookLanding;

/**
 * 在 Patchouli《致知之书》首页接管顶部标题横幅绘制，以动态显示扭曲/无限典籍书名。
 */
@Mixin(GuiBookLanding.class)
public abstract class MixinGuiBookLanding extends GuiBook {
    @Unique
    private AcknowlegmentNameRenderer customHeaderRenderer;

    public MixinGuiBookLanding() {
        super(null, null);
        throw new IllegalStateException("Mixin stub");
    }

    @Inject(method = "init", at = @At("RETURN"), require = 1)
    private void onInit(CallbackInfo info) {
        if (EnigmaticLegacy.MODID.equals(this.book.id.getNamespace())) {
            this.customHeaderRenderer = new AcknowlegmentNameRenderer(this, () -> this.font);
        }
    }

    @Inject(method = "drawHeader", at = @At("HEAD"), cancellable = true, require = 1, remap = false)
    private void onDrawHeader(GuiGraphicsExtractor graphics, CallbackInfo info) {
        if (EnigmaticLegacy.MODID.equals(this.book.id.getNamespace()) && this.customHeaderRenderer != null) {
            info.cancel();
            this.customHeaderRenderer.drawHeader(graphics);
        }
    }
}
