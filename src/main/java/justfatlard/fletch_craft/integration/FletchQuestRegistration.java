package justfatlard.fletch_craft.integration;

import java.util.List;
import java.util.function.Predicate;
import justfatlard.village_quests.api.LessonApi;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * A fletcher teaching that the table in their house is a workshop.
 *
 * <p>Registered with Village Quests when that mod is present. The fletching
 * table has sat in fletchers' houses for years doing nothing, so nobody
 * right-clicks one; every lesson here is a thing it does that the player has
 * been doing the long way or not at all.
 *
 * <p>Every ratio quoted was read off this mod's recipe JSON and vanilla's, not
 * from either README.
 *
 * <p>This class must only be touched behind a mod-loaded check. It refers to
 * Village Quests types directly, so loading it without that mod present throws.
 */
public final class FletchQuestRegistration {
	private FletchQuestRegistration() {}

	private static Predicate<ItemStack> atLeast(Item item, int count) {
		return stack -> stack.is(item) && stack.getCount() >= count;
	}

	/**
	 * Any stripped wood, by id rather than by listing them. Every wood type and
	 * the bamboo block all strip on the table, and the set grows with the game.
	 */
	private static boolean isStripped(ItemStack stack) {
		Identifier id = BuiltInRegistries.ITEM.getKey(stack.getItem());
		return id != null && id.getPath().startsWith("stripped_");
	}

	public static void register() {
		LessonApi.register(new LessonApi.Craft(
			"fletch-craft:fletching",
			"fletcher",
			LessonApi.Policy.standard(),
			lessons(),
			new LessonApi.Openings(
				LessonApi.lines(
					"{former} has died, and I'm sorry. They were teaching you to use a fletching table, and I can teach you "
						+ "the rest. ",
					"I know {former} was teaching you fletching. I can carry on now that they've died. ",
					"You were {former}'s student. I'll start from where they stopped. "),
				LessonApi.lines(
					"I've got your next fletching lesson ready. Ask me for work when you want it.",
					"I can teach you something else about the fletching table. Ask me for work when you're ready.",
					"There's another fletching lesson for you. Ask me for work whenever you like."),
				LessonApi.lines(
					"{former} has died. They were teaching you fletching, weren't they? I can teach you the rest if you ask me "
						+ "for work.",
					"I heard about {former}. I'm a fletcher too, so ask me for work if you want to finish your lessons."),
				LessonApi.lines(
					"You know how to use a fletching table! Most people think it's only for show.",
					"I hear you know how to turn gravel into flint. It's useful, isn't it?",
					"{mentor} taught you fletching, didn't they? They're a good teacher.")),
			new LessonApi.Hooks() {
				@Override
				public void onGraduate(ServerPlayer player, ServerLevel world, LessonApi.Teacher teacher) {
					teacher.give(new ItemStack(Items.FLETCHING_TABLE));
					teacher.says("Here's a fletching table of your own. You've earned it!");
					teacher.laterInTheVillage("I heard you finished all the fletching lessons. You'll never run out of arrows "
						+ "now!", 0);
				}
			}));
	}

	private static List<LessonApi.Lesson> lessons() {
		return List.of(
			new LessonApi.Lesson(
				"I need 12 flint, and I'll show you an easy way to get it. Right-click a fletching table and put in 4 gravel, "
					+ "and you get 3 flint every time. There's a table where I work. So 16 gravel is enough for all 12.",
				"bring {name} 12 flint. 4 gravel makes 3 flint on a fletching table",
				"Thank you! That's 12 flint.",
				"When you dig up gravel, only about one block in ten drops flint. On the fletching table, 4 gravel always "
					+ "gives you 3.",
				"You can right-click any fletching table to use it, like a crafting table. It has its own recipes, and I'll "
					+ "show you some more of them.",
				Items.FLINT, atLeast(Items.FLINT, 12), 6),

			new LessonApi.Lesson(
				"Would you bring me a stripped log? Any wood will do. You don't need an axe for it: put a log on the fletching "
					+ "table and it comes out stripped.",
				"bring {name} a stripped log, made on a fletching table",
				"Thank you! That's just what I wanted.",
				"The fletching table strips any kind of log, and blocks of bamboo too. It saves wearing out your axe.",
				"It's good for sticks as well. One plank makes 3 sticks on the fletching table, but only 2 on a crafting table.",
				Items.STRIPPED_OAK_LOG, FletchQuestRegistration::isStripped, 6),

			new LessonApi.Lesson(
				"I need 4 string. You don't have to fight spiders for it: put a block of wool on the fletching table and it "
					+ "turns into 4 string.",
				"bring {name} 4 string. A block of wool makes 4 on a fletching table",
				"Thank you! That's enough string.",
				"Any color of wool turns into string on the fletching table. You need string for bows and fishing rods.",
				"So if you keep a few sheep and shear them, you'll always have string, and you won't have to go out at night "
					+ "for it.",
				Items.STRING, atLeast(Items.STRING, 4), 8),

			new LessonApi.Lesson(
				"Would you make me 32 arrows? Make them on the fletching table, because you get twice as many. Put in 3 flint, "
					+ "3 sticks and 3 feathers.",
				"bring {name} 32 arrows. 3 flint, 3 sticks and 3 feathers make 24 on a fletching table",
				"Thank you! That's 32 arrows.",
				"On the fletching table, 3 flint, 3 sticks and 3 feathers make 24 arrows. On a crafting table they'd only make "
					+ "12.",
				"Feathers are the hardest part to get, because they come from chickens. This way each feather makes 8 arrows.",
				Items.ARROW, atLeast(Items.ARROW, 32), 8),

			new LessonApi.Lesson(
				"This is the last lesson. Would you make me a crossbow on the fletching table? You need 3 sticks, 2 string and "
					+ "1 iron nugget. You don't need a tripwire hook.",
				"bring {name} a crossbow. 3 sticks, 2 string and an iron nugget make one on a fletching table",
				"Thank you! That's a good crossbow.",
				"On a crafting table, a crossbow takes a whole iron ingot and a tripwire hook. On the fletching table, all the "
					+ "iron you need is one nugget.",
				"There's a list of recipes at the side of the fletching table. Click one and it puts the pieces in for you "
					+ "from your bag. Hold shift when you click to put in as many as you can.",
				Items.CROSSBOW, stack -> stack.is(Items.CROSSBOW), 12));
	}
}
