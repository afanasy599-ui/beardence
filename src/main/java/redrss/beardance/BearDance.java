package redrss.beardance;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class BearDance implements ClientModInitializer {
	private static LocalPlayer dancer;
	private static int startTick;
	private static CameraType previousCamera;

	@Override
	public void onInitializeClient() {
		KeyMapping.Category category = KeyMapping.Category.register(
				Identifier.fromNamespaceAndPath("beardance", "main"));
		KeyMapping key = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.beardance.toggle", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, category));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (key.consumeClick()) {
				if (dancer != null) {
					stop(client);
				} else if (client.player != null) {
					start(client);
				}
			}
			if (dancer != null && shouldStop(client)) {
				stop(client);
			}
		});
	}

	private static void start(Minecraft client) {
		dancer = client.player;
		startTick = dancer.tickCount;
		previousCamera = client.options.getCameraType();
		client.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
	}

	private static void stop(Minecraft client) {
		dancer = null;
		client.options.setCameraType(previousCamera);
	}

	/** Танец прерывается, если игрок что-то делает (или вышел из мира). */
	private static boolean shouldStop(Minecraft client) {
		var o = client.options;
		return client.player != dancer
				|| !dancer.isAlive()
				|| dancer.isPassenger()
				|| o.keyUp.isDown() || o.keyDown.isDown()
				|| o.keyLeft.isDown() || o.keyRight.isDown()
				|| o.keyJump.isDown() || o.keyShift.isDown()
				|| o.keyAttack.isDown() || o.keyUse.isDown();
	}

	public static boolean isDancing(int entityId) {
		return dancer != null && dancer.getId() == entityId;
	}

	/** Сколько тиков идёт танец (с учётом долей тика для плавности). */
	public static float danceTime(float ageInTicks) {
		return Math.max(0.0F, ageInTicks - startTick);
	}
}
