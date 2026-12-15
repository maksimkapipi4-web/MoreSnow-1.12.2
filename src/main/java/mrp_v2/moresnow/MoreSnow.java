package mrp_v2.moresnow;

import net.minecraft.block.BlockSnow;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import java.util.Random;

@Mod(modid = "moresnow", name = "More Snow", version = "1.0")
public class MoreSnow {
    private final Random random = new Random();

    public MoreSnow() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.world.isRemote) return;
        World world = event.world;
        if (!(world instanceof WorldServer) || !world.isRaining()
                || world.getTotalWorldTime() % 20 != 0) return;

        for (net.minecraft.entity.player.EntityPlayer player : world.playerEntities) {
            int x = (int) player.posX + random.nextInt(17) - 8;
            int z = (int) player.posZ + random.nextInt(17) - 8;
            BlockPos pos = world.getHeight(new BlockPos(x, 0, z));

            Biome biome = world.getBiome(pos);
            if (!biome.canRain() || biome.getTemperature(pos) > 0.15F) continue;

            if (world.getBlockState(pos.down()).getBlock() == Blocks.SNOW_LAYER)
                pos = pos.down();

            IBlockState state = world.getBlockState(pos);
            if (state.getBlock() == Blocks.SNOW_LAYER) {
                int layers = state.getValue(BlockSnow.LAYERS);
                if (layers < 8)
                    world.setBlockState(pos, state.withProperty(BlockSnow.LAYERS, layers + 1), 2);
            } else if (Blocks.SNOW_LAYER.canPlaceBlockAt(world, pos)) {
                world.setBlockState(pos, Blocks.SNOW_LAYER.getDefaultState(), 2);
            }
        }
    }
            }
