package adris.altoclef.mixins;

import adris.altoclef.eventbus.EventBus;
import adris.altoclef.eventbus.events.ChatMessageEvent;
import adris.altoclef.multiversion.MessageTypeVer;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.network.message.MessageHandler;
import net.minecraft.network.message.MessageType;
import net.minecraft.network.message.SignedMessage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


@Mixin(MessageHandler.class)
public final class ChatReadMixin {
    @Inject(
            method = "onChatMessage",
            at = @At("HEAD")
    )
    private void onChatMessage(SignedMessage message, GameProfile sender, MessageType.Parameters params, CallbackInfo ci) {
        String senderName = senderName(sender);
        ChatMessageEvent evt = new ChatMessageEvent(contentOf(message), senderName, MessageTypeVer.getMessageType(params));
        EventBus.publish(evt);
    }

    /** GameProfile 的 getName() 在较新 authlib 改为 name()；SignedMessage 的 getContent() 亦有变体。 */
    private static String senderName(Object profile) {
        for (String n : new String[]{"getName", "name"}) {
            try {
                java.lang.reflect.Method m = profile.getClass().getMethod(n);
                m.setAccessible(true);
                Object v = m.invoke(profile);
                if (v != null) return v.toString();
            } catch (Throwable ignored) { }
        }
        return "";
    }

    private static String contentOf(Object message) {
        Object content = null;
        for (String n : new String[]{"getContent", "content"}) {
            try {
                java.lang.reflect.Method m = message.getClass().getMethod(n);
                m.setAccessible(true);
                content = m.invoke(message);
                if (content != null) break;
            } catch (Throwable ignored) { }
        }
        if (content == null) return "";
        try {
            java.lang.reflect.Method gs = content.getClass().getMethod("getString");
            gs.setAccessible(true);
            Object v = gs.invoke(content);
            return v == null ? "" : v.toString();
        } catch (Throwable ignored) {
            return content.toString();
        }
    }
}
