package dev.lifetotem;

import net.minecraft.block.Blocks;
import net.minecraft.enetity.equipmentSlot;
import net.minecraft.entity.player.playerentity;
import net.minecraft.item.Item;
import net.minecraft.item.Itemusagecontext;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraftuntil.actionresult;
import net.minecraft.until.math.blockpos;

public class LifeTotemItem extends Item {
    public LifeTotemItem(Settings settings) {
        super(settings);
    }

}

@override
public actionresult useonblock(Itemusagecontext context) {
    playerentity player = context.getplayer();
    var world = context.getworld();
    blockPos pos = context.getblockpos();

    // server side only for giltches
    if (player == null || world.isclient) {
        return actionresult.PASS;
    }
}
