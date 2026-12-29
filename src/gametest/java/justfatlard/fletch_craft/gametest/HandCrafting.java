package justfatlard.fletch_craft.gametest;

import justfatlard.pandorical.gametest.Pictures;
import justfatlard.pandorical.gametest.Smoke;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * A recipe laid out by hand, one right-click per cell, shows its result and gives it up when
 * taken, spending one of each ingredient: a three-by-three recipe and a two-wide one alike, and
 * on a bench opened again while it was still open.
 */
public final class HandCrafting implements FabricClientGameTest {

	@Override
	public void runTest(ClientGameTestContext context) {
		if (!Smoke.full()) return;
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			TestServerContext server = world.getServer();
			TestServerConnection connection = world.getConnection();

			BlockPos at = server.computeOnServer(s -> {
				BlockPos spawn = connection.getServerPlayer().blockPosition();
				return Pictures.dryGround(s.overworld(), spawn.getX(), spawn.getZ(), 16);
			});
			if (at == null) throw new AssertionError("no dry ground near spawn");
			server.runOnServer(s -> s.overworld().setBlockAndUpdate(at, Blocks.FLETCHING_TABLE.defaultBlockState()));
			Pictures.open(context, server, connection, at);

			server.runOnServer(s -> {
				ServerPlayer player = connection.getServerPlayer();
				AbstractContainerMenu menu = player.containerMenu;

				Item f = Items.FLINT, k = Items.STICK, e = Items.FEATHER, t = Items.STRING;
				craft(player, menu, "arrows", Items.ARROW, 24, new Item[] { f, f, f, k, k, k, e, e, e });
				// Two wide, laid in the right-hand two columns: the box can sit anywhere in the grid
				craft(player, menu, "a bow", Items.BOW, 1, new Item[] { null, k, t, null, k, t, null, k, t });
			});

			// The old bench's teardown runs inside the new one's opening, and must leave the new grid be
			server.runOnServer(s -> {
				ServerPlayer player = connection.getServerPlayer();
				AbstractContainerMenu was = player.containerMenu;
				player.gameMode.useItemOn(player, s.overworld(), ItemStack.EMPTY, InteractionHand.MAIN_HAND,
					new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false));
				if (player.containerMenu == was) throw new AssertionError("the bench did not open again while open");
				Item f = Items.FLINT, k = Items.STICK, e = Items.FEATHER;
				craft(player, player.containerMenu, "arrows on a bench opened again", Items.ARROW, 24,
					new Item[] { f, f, f, k, k, k, e, e, e });
			});

			// Closed with a pack that has room for some of what lies in the grid: the rest is dropped, and nothing is made of it
			server.runOnServer(s -> {
				ServerPlayer player = connection.getServerPlayer();
				// In creative the game throws away what does not fit.
				player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
				for (int slot = 0; slot < 36; slot++) player.getInventory().setItem(slot, new ItemStack(slot == 9 ? Items.FLINT : Items.COBBLESTONE, slot == 9 ? 40 : 64));
				player.containerMenu.getSlot(1).set(new ItemStack(Items.FLINT, 64));
				player.closeContainer();
			});
			context.waitTicks(5);
			server.runOnServer(s -> {
				ServerPlayer player = connection.getServerPlayer();
				int carried = player.getInventory().countItem(Items.FLINT);
				int dropped = player.level().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, player.getBoundingBox().inflate(16),
					item -> item.getItem().is(Items.FLINT)).stream().mapToInt(item -> item.getItem().getCount()).sum();
				if (carried != 64 || dropped != 40) throw new AssertionError("40 flint and 64 left on the bench came to " + carried + " carried and " + dropped + " dropped");
			});
		}
		System.out.println("[fletch-craft test] PASSED HandCrafting");
	}

	private static void craft(ServerPlayer player, AbstractContainerMenu menu, String what, Item result, int count, Item[] cells) {
		Inventory pack = player.getInventory();
		pack.clearContent();
		menu.setCarried(ItemStack.EMPTY);
		for (Item item : cells) {
			if (item != null && pack.countItem(item) == 0) pack.add(new ItemStack(item, 16));
		}

		for (int cell = 0; cell < 9; cell++) {
			Item item = cells[cell];
			if (item == null) continue;
			int from = packSlot(menu, pack, item);
			menu.clicked(from, 0, ContainerInput.PICKUP, player);
			menu.clicked(1 + cell, 1, ContainerInput.PICKUP, player);
			menu.clicked(from, 0, ContainerInput.PICKUP, player);
		}

		ItemStack shown = menu.getSlot(0).getItem();
		if (!shown.is(result) || shown.getCount() != count) {
			throw new AssertionError(what + " laid out by hand: expected " + count + " " + result + " shown, got " + shown);
		}

		menu.clicked(0, 0, ContainerInput.PICKUP, player);
		ItemStack taken = menu.getCarried();
		if (!taken.is(result) || taken.getCount() != count) {
			throw new AssertionError(what + " taken: expected " + count + " " + result + " on the cursor, got " + taken);
		}
		for (int slot = 1; slot <= 9; slot++) {
			if (!menu.getSlot(slot).getItem().isEmpty()) {
				throw new AssertionError(what + " taken: slot " + slot + " still holds " + menu.getSlot(slot).getItem());
			}
		}
		menu.setCarried(ItemStack.EMPTY);
	}

	/** The menu slot showing the pack's stack of this item. */
	private static int packSlot(AbstractContainerMenu menu, Inventory pack, Item item) {
		for (Slot slot : menu.slots) {
			if (slot.container == pack && slot.getItem().is(item)) return slot.index;
		}
		throw new AssertionError("no " + item + " in the pack as the menu shows it");
	}
}
