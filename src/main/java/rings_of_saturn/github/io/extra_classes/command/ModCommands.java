package rings_of_saturn.github.io.extra_classes.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.command.argument.ItemStackArgument;
import net.minecraft.command.argument.ItemStackArgumentType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import ringed_strawberry.github.io.spacelib.commands.util.CommandUtil;
import rings_of_saturn.github.io.extra_classes.entity.components.ModEntityComponents;
import rings_of_saturn.github.io.extra_classes.components.types.SpendableIntComponent;
import rings_of_saturn.github.io.extra_classes.item.custom.FakeItem;
import rings_of_saturn.github.io.extra_classes.util.ClassesUtil;

import java.util.Collection;
import java.util.HashSet;

import static com.mojang.brigadier.arguments.StringArgumentType.getString;
import static ringed_strawberry.github.io.spacelib.commands.util.CommandUtil.opCommand;
import static rings_of_saturn.github.io.extra_classes.ExtraClasses.MOD_ID;
import static rings_of_saturn.github.io.extra_classes.util.ModConstants.*;

public class ModCommands {
    private static final SimpleCommandExceptionType UNKNOWN_CLASS =
            new SimpleCommandExceptionType(Text.literal("Unknown class"));

    private static final SimpleCommandExceptionType ALREADY_HAS_CLASS =
            new SimpleCommandExceptionType(Text.literal("You already have a class"));

    private static final SuggestionProvider<ServerCommandSource> CLASS_SUGGESTIONS = CommandUtil.commandSuggestionText(new HashSet<>(KNOWN_CLASSES));

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(rootCommand());
            dispatcher.register(giveFakeItem(registryAccess));
        });
    }
    private static LiteralArgumentBuilder<ServerCommandSource> rootCommand() {
        return CommandManager.literal(ROOT_COMMAND)
                .then(classCommand())
                .then(manaCommand());
    }

    private static LiteralArgumentBuilder<ServerCommandSource> classCommand() {
        return CommandManager.literal(CLASS_COMMAND)
                .then(CommandManager.literal(CHOOSE_COMMAND)
                        .then(CommandManager.argument("className", StringArgumentType.word())
                                .suggests(CLASS_SUGGESTIONS)
                                .executes(ModCommands::chooseClass)))
                .then(opCommand("list")
                        .executes(context -> listClasses(context.getSource())))
                .then(opCommand("get")
                        .then(CommandManager.argument("targets", EntityArgumentType.players())
                                .executes(ModCommands::getPlayersClass)))
                .then(opCommand("set")
                        .then(CommandManager.argument("targets", EntityArgumentType.players())
                                .then(CommandManager.argument("className", StringArgumentType.word())
                                        .suggests(CLASS_SUGGESTIONS)
                                        .executes(ModCommands::setPlayersClass))))
                .then(opCommand(CLEAR_COMMAND)
                        .then(CommandManager.argument("targets", EntityArgumentType.players())
                                .executes(ModCommands::clearPlayersClass)));
    }

    private static LiteralArgumentBuilder<ServerCommandSource> manaCommand() {
        return CommandUtil.opCommand(MANA_COMMAND)
                .then(CommandManager.literal("get")
                        .then(CommandManager.argument("targets", EntityArgumentType.players())
                                .executes(ModCommands::getMana)))
                .then(CommandManager.literal("set")
                        .then(CommandManager.argument("targets", EntityArgumentType.players())
                                .then(CommandManager.argument("amount", IntegerArgumentType.integer(0))
                                        .executes(ModCommands::setMana))))
                .then(CommandManager.literal("refill")
                        .then(CommandManager.argument("targets", EntityArgumentType.players())
                                .executes(ModCommands::refillMana)));
    }

    private static int listClasses(ServerCommandSource source) {
        source.sendFeedback(
                () -> Text.literal("Known classes: " + String.join(", ", KNOWN_CLASSES)), false);
        return KNOWN_CLASSES.size();
    }

    private static int getPlayersClass(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        Collection<ServerPlayerEntity> targets = EntityArgumentType.getPlayers(context, "targets");
        for (ServerPlayerEntity player : targets) {
            Identifier classId = ClassesUtil.getClass(player);
            sourceFeedback(context, player.getName().getString() + "'s class is " + classId.getPath());
        }
        return targets.size();
    }

    private static int setPlayersClass(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        String className = getString(context, "className");
        if (!KNOWN_CLASSES.contains(className)) {
            throw UNKNOWN_CLASS.create();
        }

        Identifier classId = Identifier.of(MOD_ID, className);
        Collection<ServerPlayerEntity> targets = EntityArgumentType.getPlayers(context, "targets");
        for (ServerPlayerEntity player : targets) {
            ClassesUtil.setClass(player, classId);
            ModEntityComponents.MANA.get(player).applyClassDefaults(classId);
            sourceFeedback(context, "Set " + player.getName().getString() + "'s class to " + className);
        }
        return targets.size();
    }

    private static int getMana(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        Collection<ServerPlayerEntity> targets = EntityArgumentType.getPlayers(context, "targets");
        for (ServerPlayerEntity player : targets) {
            SpendableIntComponent mana = ModEntityComponents.MANA.get(player);
            sourceFeedback(context, player.getName().getString() + ": " + mana.getValue() + "/" + mana.getMaxValue());
        }
        return targets.size();
    }

    private static int setMana(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        int amount = IntegerArgumentType.getInteger(context, "amount");
        Collection<ServerPlayerEntity> targets = EntityArgumentType.getPlayers(context, "targets");
        for (ServerPlayerEntity player : targets) {
            SpendableIntComponent mana = ModEntityComponents.MANA.get(player);
            mana.setValue(amount);
            sourceFeedback(context, player.getName().getString() + ": " + mana.getValue() + "/" + mana.getMaxValue());
        }
        return targets.size();
    }

    private static int refillMana(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        Collection<ServerPlayerEntity> targets = EntityArgumentType.getPlayers(context, "targets");
        for (ServerPlayerEntity player : targets) {
            SpendableIntComponent mana = ModEntityComponents.MANA.get(player);
            mana.setValue(mana.getMaxValue());
            sourceFeedback(context, player.getName().getString() + ": " + mana.getValue() + "/" + mana.getMaxValue());
        }
        return targets.size();
    }

    private static void sourceFeedback(CommandContext<ServerCommandSource> context, String message) {
        context.getSource().sendFeedback(() -> Text.literal(message), false);
    }

    private static int chooseClass(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        ServerPlayerEntity player = context.getSource().getPlayerOrThrow();

        String className = getString(context, "className");
        if (!KNOWN_CLASSES.contains(className)) {
            throw UNKNOWN_CLASS.create();
        }
        if (ClassesUtil.hasClass(player)) {
            throw ALREADY_HAS_CLASS.create();
        }

        Identifier classId = Identifier.of(MOD_ID, className);
        ClassesUtil.setClass(player, classId);
        ModEntityComponents.MANA.get(player).applyClassDefaults(classId);

        sourceFeedback(context, "You are now a " + className);
        return 1;
    }

    private static int clearPlayersClass(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        Identifier classId = Identifier.of(DEFAULT_CLASS_VALUE);
        Collection<ServerPlayerEntity> targets = EntityArgumentType.getPlayers(context, "targets");
        for (ServerPlayerEntity player : targets) {
            ClassesUtil.setClass(player, classId);
            ModEntityComponents.MANA.get(player).applyClassDefaults(classId);
            sourceFeedback(context, "Cleared " + player.getName().getString() + "'s class");
        }
        return targets.size();
    }



    //give fake item

    public static LiteralArgumentBuilder<ServerCommandSource> giveFakeItem(CommandRegistryAccess commandRegistryAccess) {
               return opCommand("give_fake")
                        .then(CommandManager.argument("targets", EntityArgumentType.players())
                                .then((CommandManager.argument("item", ItemStackArgumentType.itemStack(commandRegistryAccess))
                                        .executes((context) -> giveFakeItem(context.getSource(),
                                                ItemStackArgumentType.getItemStackArgument(context, "item"),
                                                EntityArgumentType.getPlayers(context, "targets"), 1))).then(CommandManager.argument("count", IntegerArgumentType.integer(1))
                                        .executes((context) -> giveFakeItem(context.getSource(),
                                                ItemStackArgumentType.getItemStackArgument(context, "item"),
                                                EntityArgumentType.getPlayers(context, "targets"), IntegerArgumentType.getInteger(context, "count"))))));
    }

    private static int giveFakeItem(ServerCommandSource source, ItemStackArgument item, Collection<ServerPlayerEntity> targets, int count) throws CommandSyntaxException {
        ItemStack itemStack = FakeItem.fromStack(item.createStack(count, true));
        int maxCount = itemStack.getMaxCount();
        int j = maxCount * 100;
        if (count > j) {
            source.sendError(Text.translatable("commands.give.failed.toomanyitems", j, itemStack.toHoverableText()));
            return 0;
        } else {
            for(ServerPlayerEntity serverPlayerEntity : targets) {
                int counter = count;

                while(counter > 0) {
                    int l = Math.min(maxCount, counter);
                    counter -= l;
                    ItemStack itemStack2 = FakeItem.fromStack(item.createStack(count, true));
                    itemStack2.setCount(l);
                    boolean cantInsert = serverPlayerEntity.getInventory().insertStack(itemStack2);
                    if (cantInsert && itemStack2.isEmpty()) {
                        ItemEntity itemEntity = serverPlayerEntity.dropItem(itemStack, false);
                        if (itemEntity != null) {
                            itemEntity.setDespawnImmediately();
                        }

                        serverPlayerEntity.getEntityWorld().playSound(null, serverPlayerEntity.getX(), serverPlayerEntity.getY(), serverPlayerEntity.getZ(), SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.PLAYERS, 0.2F, ((serverPlayerEntity.getRandom().nextFloat() - serverPlayerEntity.getRandom().nextFloat()) * 0.7F + 1.0F) * 2.0F);
                        serverPlayerEntity.currentScreenHandler.sendContentUpdates();
                    } else {
                        ItemEntity itemEntity = serverPlayerEntity.dropItem(itemStack2, false);
                        if (itemEntity != null) {
                            itemEntity.resetPickupDelay();
                            itemEntity.setOwner(serverPlayerEntity.getUuid());
                        }
                    }
                }
            }

            if (targets.size() == 1) {
                source.sendFeedback(() -> Text.translatable("commands.give.success.single", count, itemStack.toHoverableText(), targets.iterator().next().getDisplayName()), true);
            } else {
                source.sendFeedback(() -> Text.translatable("commands.give.success.single", count, itemStack.toHoverableText(), targets.size()), true);
            }

            return targets.size();
        }
    }

}
