package rings_of_saturn.github.io.extra_classes.item.custom;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;
import rings_of_saturn.github.io.extra_classes.util.PhasingUtil;

public class PhaserItem extends Item {
    public PhaserItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        if(world instanceof ServerWorld) {
            PhasingUtil.addPhaseTicks(user, 40);
        }
        return super.use(world, user, hand);
    }
}
