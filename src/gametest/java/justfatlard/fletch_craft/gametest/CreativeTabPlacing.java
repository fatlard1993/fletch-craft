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
 * The knapped tools and weapons sit beside the vanilla tier each borrows its swing from, flint after
 * stone and obsidian after iron: tools after that tier's hoe, spears after its spear, axes again
 * among the combat axes, and the throwing knives after the trident. Never at the end of a tab.
 */
public final class CreativeTabPlacing implements FabricClientGameTest {
	private static final String MOD_ID = "fletch_craft";

	@Override
	public void runTest(ClientGameTestContext context) {
		Smoke.run(context, MOD_ID, session -> {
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
		System.out.println("[fletch-craft test] PASSED CreativeTabPlacing");
	}

	private static Item item(String name) {
		Identifier id = Identifier.fromNamespaceAndPath(MOD_ID, name);
		return BuiltInRegistries.ITEM.getOptional(id).orElseThrow(() -> new AssertionError(id + " is not a registered item"));
	}
}
