package justfatlard.fletch_craft.gametest;

import justfatlard.pandorical.gametest.CreativePlacing;
import justfatlard.pandorical.gametest.Smoke;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/**
 * This mod loads, its mixins bind, and a world comes up with it installed.
 *
 * <p>Nothing is asserted beyond getting there, and getting there proves most of it: a mixin that no
 * longer applies refuses the mod outright, a registration that throws takes the client down, and a
 * datapack that will not parse fails the world. Anything this mod can only be caught doing with a
 * player in hand belongs in the body of {@link Smoke#run}, added here when there is something
 * worth watching for.
 */
public final class SmokeTest implements FabricClientGameTest {
	private static final String MOD_ID = "fletch_craft";

	@Override
	public void runTest(ClientGameTestContext context) {
		Smoke.run(context, "fletch_craft", session -> {
			CreativePlacing.check(session, MOD_ID)
				.after(CreativeModeTabs.TOOLS_AND_UTILITIES, Items.STONE_HOE, item("flint_shovel"), item("flint_axe"), item("flint_hoe"))
				.after(CreativeModeTabs.TOOLS_AND_UTILITIES, Items.IRON_HOE, item("obsidian_shovel"), item("obsidian_axe"), item("obsidian_hoe"))
				.after(CreativeModeTabs.COMBAT, Items.STONE_SPEAR, item("flint_spear"))
				.after(CreativeModeTabs.COMBAT, Items.IRON_SPEAR, item("obsidian_spear"))
				.after(CreativeModeTabs.COMBAT, Items.STONE_AXE, item("flint_axe"))
				.after(CreativeModeTabs.COMBAT, Items.IRON_AXE, item("obsidian_axe"))
				.after(CreativeModeTabs.COMBAT, Items.TRIDENT, item("flint_throwing_knife"), item("obsidian_throwing_knife"))
				.verify();
		});
	}

	private static Item item(String name) {
		Identifier id = Identifier.fromNamespaceAndPath(MOD_ID, name);
		return BuiltInRegistries.ITEM.getOptional(id).orElseThrow(() -> new AssertionError(id + " is not a registered item"));
	}
}
