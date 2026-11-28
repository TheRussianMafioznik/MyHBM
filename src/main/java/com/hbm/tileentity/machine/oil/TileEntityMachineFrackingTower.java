package com.hbm.tileentity.machine.oil;

import com.hbm.blocks.ModBlocks;
import com.hbm.config.MachineConfig;
import com.hbm.entity.particle.EntityGasFX;
import com.hbm.forgefluid.FFUtils;
import com.hbm.forgefluid.ModForgeFluids;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.UpgradeManager;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemMachineUpgrade.UpgradeType;
import com.hbm.lib.Library;
import com.hbm.packet.AuxElectricityPacket;
import com.hbm.packet.FluidTankPacket;
import com.hbm.packet.PacketDispatcher;
import com.hbm.world.feature.OilSpot;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos.MutableBlockPos;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.capability.IFluidTankProperties;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class TileEntityMachineFrackingTower extends TileEntityOilDrillBase implements IControlReceiver {

    private final UpgradeManager upgradeManager = new UpgradeManager();
    private long lastSyncedPower = -1L;
    private boolean isWorking = false;

    public TileEntityMachineFrackingTower() {
        super(9);
        tanks[2] = new FluidTank(64000);
        tankTypes[2] = ModForgeFluids.fracksol;
    }

    public String getInventoryName() {
        return this.hasCustomInventoryName() ? this.getCustomName() : "container.frackingTower";
    }

    @Override
    public long getMaxPower() {
        return 5000000L;
    }

    public int speedLevel = 0;
    public int energyLevel = 0;
    public int overLevel = 0;

    public int getPowerReqEff() {
        int req = MachineConfig.powerConsumptionPerOperationFrackingTower;
        return (req + (this.speedLevel * req / 4) - (this.energyLevel * req / 4)) * this.overLevel;
    }

    public int getDelayEff() {
        int delay = MachineConfig.delayPerOperationFrackingTower;
        return Math.max((delay - (this.speedLevel * delay / 4) + (this.energyLevel * delay / 10)) / this.overLevel, 1);
    }

    @SuppressWarnings("deprecation")
    @Override
    public void update() {
        if (world.isRemote) {
            spawnFrackingEffects();
            return;
        }

        if (inventory.getSlots() < 9) {
            inventory.setSize(9);
        }

        upgradeManager.eval(inventory, 6, 8);
        this.speedLevel = Math.min(upgradeManager.getLevel(UpgradeType.SPEED), 3);
        this.energyLevel = Math.min(upgradeManager.getLevel(UpgradeType.POWER), 3);
        this.overLevel = Math.min(upgradeManager.getLevel(UpgradeType.OVERDRIVE), 3) + 1;

        int timer = getDelayEff();

        age++;
        age2++;
        if (age >= timer) {
            age = 0;
        }
        if (age2 >= 20) {
            age2 -= 20;
        }

        this.updateConnections();
        int tank0Amount = tanks[0].getFluidAmount();
        int tank1Amount = tanks[1].getFluidAmount();
        int tank2Amount = tanks[2].getFluidAmount();

        if (age2 == 9 || age2 == 19) {
            fillFluidInit(tanks[0]);
            fillFluidInit(tanks[1]);
        }

        if (FFUtils.fillFluidContainer(inventory, tanks[0], 1, 2)) {
            needsUpdate = true;
        }
        if (FFUtils.fillFluidContainer(inventory, tanks[1], 3, 4)) {
            needsUpdate = true;
        }

        if (needsUpdate) {
            needsUpdate = false;
        }
        power = Library.chargeTEFromItems(inventory, 0, power, getMaxPower());

        int prevWarning = warning;
        boolean wasWorking = this.isWorking;
        int powerReq = getPowerReqEff();

        if (power >= powerReq
                && tank2Amount >= MachineConfig.solutionConsumptionPerOperationFrackingTower
                && !(tank0Amount >= tanks[0].getCapacity() || tank1Amount >= tanks[1].getCapacity())) {

            if (age == timer - 1) {
                warning = 0;
                MutableBlockPos mPos = new MutableBlockPos(pos.getX(), pos.getY(), pos.getZ());
                int minY = Math.max(1, pos.getY() - 250);
                for (int y = pos.getY() - 1; y >= minY; y--) {
                    mPos.setY(y);
                    Block b = world.getBlockState(mPos).getBlock();
                    if (b == ModBlocks.oil_pipe) {
                        continue;
                    }

                    if ((b.isReplaceable(world, mPos) || b.getExplosionResistance(null) < 1000)
                            && !(b == ModBlocks.ore_oil || b == ModBlocks.ore_oil_empty || b == ModBlocks.ore_bedrock_oil || b == ModBlocks.ore_bedrock_block)) {
                        world.setBlockState(mPos.toImmutable(), ModBlocks.oil_pipe.getDefaultState());
                        this.isWorking = true;

                        if (y == minY) {
                            warning = 2;
                            this.isWorking = false;
                        }
                        break;

                    } else if (this.tanks[0].getFluidAmount() < this.tanks[0].getCapacity() && this.tanks[1].getFluidAmount() < this.tanks[1].getCapacity()) {

                        final int succNumber = succ(pos.getX(), y, pos.getZ());
                        if (succNumber != 0) {
                            this.isWorking = true;
                            if (succNumber == 1) {
                                int oilCollected = MachineConfig.oilPerDepositBlockMinFrackingTower
                                        + ((MachineConfig.oilPerDepositBlockMaxExtraFrackingTower > 0) ? world.rand.nextInt(MachineConfig.oilPerDepositBlockMaxExtraFrackingTower) : 0);
                                int gasCollected = MachineConfig.gasPerDepositBlockMinFrackingTower
                                        + ((MachineConfig.gasPerDepositBlockMaxExtraFrackingTower > 0) ? world.rand.nextInt(MachineConfig.gasPerDepositBlockMaxExtraFrackingTower) : 0);

                                this.tanks[0].fill(new FluidStack(tankTypes[0], oilCollected), true);
                                this.tanks[1].fill(new FluidStack(tankTypes[1], gasCollected), true);
                            } else {
                                int oilCollected = MachineConfig.oilPerBedrockDepositBlockMinFrackingTower
                                        + ((MachineConfig.oilPerBedrockDepositBlockMaxExtraFrackingTower > 0) ? world.rand.nextInt(MachineConfig.oilPerBedrockDepositBlockMaxExtraFrackingTower) : 0);
                                int gasCollected = MachineConfig.gasPerBedrockDepositBlockMinFrackingTower
                                        + ((MachineConfig.gasPerBedrockDepositBlockMaxExtraFrackingTower > 0) ? world.rand.nextInt(MachineConfig.gasPerBedrockDepositBlockMaxExtraFrackingTower) : 0);

                                this.tanks[0].fill(new FluidStack(tankTypes[0], oilCollected), true);
                                this.tanks[1].fill(new FluidStack(tankTypes[1], gasCollected), true);
                            }
                            needsUpdate = true;

                            tanks[2].drain(MachineConfig.solutionConsumptionPerOperationFrackingTower, true);

                            int destructionRangeInBlocks = MachineConfig.worldDestructionRangeFrackingTower;
                            if (destructionRangeInBlocks > 0) {
                                OilSpot.generateOilSpot(world, pos.getX(), pos.getZ(), destructionRangeInBlocks, 10);
                            }

                            break;
                        } else {
                            warning = 2;
                            this.isWorking = false;
                            break;
                        }

                    } else {
                        warning = 1;
                        this.isWorking = false;
                        break;
                    }
                }
            }

            power -= powerReq;
        } else {
            warning = 1;
            this.isWorking = false;
        }

        warning2 = 0;
        if (tanks[1].getFluidAmount() > 0) {
            if (inventory.getStackInSlot(5).getItem() == ModItems.fuse || inventory.getStackInSlot(5).getItem() == ModItems.screwdriver) {
                warning2 = 2;
                tanks[1].drain(50, true);
                needsUpdate = true;
                world.spawnEntity(new EntityGasFX(world, pos.getX() + 0.5F, pos.getY() + 19F, pos.getZ() + 0.5F, 0.0, 0.0, 0.0));
            } else {
                warning2 = 1;
            }
        }

        boolean fluidsChanged = tank0Amount != tanks[0].getFluidAmount() || tank1Amount != tanks[1].getFluidAmount() || tank2Amount != tanks[2].getFluidAmount();
        if (power != lastSyncedPower || fluidsChanged || prevWarning != warning || age2 == 0) {
            lastSyncedPower = power;
            PacketDispatcher.wrapper.sendToAllAround(new AuxElectricityPacket(pos, power),
                    new NetworkRegistry.TargetPoint(world.provider.getDimension(), pos.getX(), pos.getY(), pos.getZ(), 16));
            PacketDispatcher.wrapper.sendToAllAround(new FluidTankPacket(pos, new FluidTank[] { tanks[0], tanks[1], tanks[2] }),
                    new NetworkRegistry.TargetPoint(world.provider.getDimension(), pos.getX(), pos.getY(), pos.getZ(), 16));
        }
        if (wasWorking != this.isWorking || (this.isWorking && age2 == 0)) {
            net.minecraft.block.state.IBlockState state = world.getBlockState(pos);
            world.notifyBlockUpdate(pos, state, state, 3);
        }

        if (fluidsChanged) {
            markDirty();
        }
    }
    @SideOnly(Side.CLIENT)
    private void spawnFrackingEffects() {
        if (!this.isWorking || (world.getTotalWorldTime() & 1L) != 0L) {
            return;
        }
        if (world.getClosestPlayer(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 48.0D, false) == null) {
            return;
        }

        int oilStateId = Block.getStateId(ModBlocks.ore_oil.getDefaultState());
        int dirtStateId = Block.getStateId(ModBlocks.ore_oil_empty.getDefaultState());

        // Фонтанчики нефти и выбиваемой породы из трещин вокруг основания вышки
        for (int i = 0; i < 3; i++) {
            double angle = world.rand.nextDouble() * Math.PI * 2.0D;
            double dist = 1.8D + world.rand.nextDouble() * 3.0D;
            double px = pos.getX() + 0.5D + Math.cos(angle) * dist;
            double pz = pos.getZ() + 0.5D + Math.sin(angle) * dist;
            double py = pos.getY() + 0.15D;

            double vx = Math.cos(angle) * (0.04D + world.rand.nextDouble() * 0.06D);
            double vy = 0.22D + world.rand.nextDouble() * 0.16D;
            double vz = Math.sin(angle) * (0.04D + world.rand.nextDouble() * 0.06D);

            world.spawnParticle(EnumParticleTypes.BLOCK_CRACK, px, py, pz, vx, vy, vz, (i == 0) ? oilStateId : dirtStateId);
            if (i == 0) {
                world.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, px, py + 0.1D, pz, vx * 0.4D, 0.08D, vz * 0.4D);
            }
        }

        // Пар/давление гидроразрыва у устья скважины
        double cx = pos.getX() + 0.5D + (world.rand.nextDouble() - 0.5D) * 0.6D;
        double cz = pos.getZ() + 0.5D + (world.rand.nextDouble() - 0.5D) * 0.6D;
        world.spawnParticle(EnumParticleTypes.SMOKE_LARGE, cx, pos.getY() + 1.2D, cz, 0.0D, 0.06D, 0.0D);
    }

    @Override
    public boolean hasPermission(EntityPlayer player) {
        return this.isUseableByPlayer(player);
    }

    @Override
    public void receiveControl(NBTTagCompound data) {
        if (data.hasKey("isWorking")) {
            this.isWorking = data.getBoolean("isWorking");
        }
    }

    protected void updateConnections() {
        MutableBlockPos mPos = new MutableBlockPos();
        this.trySubscribe(world, mPos.setPos(pos.getX() + 1, pos.getY(), pos.getZ()), Library.POS_X);
        this.trySubscribe(world, mPos.setPos(pos.getX() - 1, pos.getY(), pos.getZ()), Library.NEG_X);
        this.trySubscribe(world, mPos.setPos(pos.getX(), pos.getY(), pos.getZ() + 1), Library.POS_Z);
        this.trySubscribe(world, mPos.setPos(pos.getX(), pos.getY(), pos.getZ() - 1), Library.NEG_Z);
    }

    public void fillFluidInit(FluidTank tank) {
        MutableBlockPos mPos = new MutableBlockPos();
        needsUpdate = FFUtils.fillFluid(this, tank, world, mPos.setPos(pos.getX() + 1, pos.getY(), pos.getZ()), 16000) || needsUpdate;
        needsUpdate = FFUtils.fillFluid(this, tank, world, mPos.setPos(pos.getX() - 1, pos.getY(), pos.getZ()), 16000) || needsUpdate;
        needsUpdate = FFUtils.fillFluid(this, tank, world, mPos.setPos(pos.getX(), pos.getY(), pos.getZ() + 1), 16000) || needsUpdate;
        needsUpdate = FFUtils.fillFluid(this, tank, world, mPos.setPos(pos.getX(), pos.getY(), pos.getZ() - 1), 16000) || needsUpdate;
    }

 @Override
 public FluidStack drain(FluidStack resource, boolean doDrain) {
     if (resource == null) {
         return null;
     }
     for (int i = 0; i < 2; i++) {
         if (resource.getFluid() == tankTypes[i]) {
             int prevAmount = tanks[i].getFluidAmount();
             FluidStack drained = tanks[i].drain(resource.amount, doDrain);
             if (tanks[i].getFluidAmount() != prevAmount) {
                 needsUpdate = true;
             }
             return drained;
         }
     }
     return null;
 }

 @Override
 public FluidStack drain(int maxDrain, boolean doDrain) {
     for (int i = 0; i < 2; i++) {
         if (tanks[i].getFluidAmount() > 0) {
             int prevAmount = tanks[i].getFluidAmount();
             FluidStack drained = tanks[i].drain(maxDrain, doDrain);
             if (tanks[i].getFluidAmount() != prevAmount) {
                 needsUpdate = true;
             }
             return drained;
         }
     }
     return null;
 }

    @Override
    public int fill(FluidStack resource, boolean doFill) {
        if (resource != null && resource.getFluid() == ModForgeFluids.fracksol) {
            return tanks[2].fill(resource, doFill);
        }
        return 0;
    }

    @Override
    public IFluidTankProperties[] getTankProperties() {
        return new IFluidTankProperties[] { tanks[0].getTankProperties()[0], tanks[1].getTankProperties()[0], tanks[2].getTankProperties()[0]};
    }

     @Override
    public void recievePacket(NBTTagCompound[] tags) {
        if (tags.length == 3) {
            tanks[0].readFromNBT(tags[0]);
            tanks[1].readFromNBT(tags[1]);
            tanks[2].readFromNBT(tags[2]);
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        compound.setBoolean("isWorking", this.isWorking);
        return super.writeToNBT(compound);
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        tankTypes[2] = ModForgeFluids.fracksol;
        this.isWorking = compound.getBoolean("isWorking");
        super.readFromNBT(compound);
    }

    @Override
    public NBTTagCompound getUpdateTag() {
        return this.writeToNBT(new NBTTagCompound());
    }

    @Override
    public net.minecraft.network.play.server.SPacketUpdateTileEntity getUpdatePacket() {
        return new net.minecraft.network.play.server.SPacketUpdateTileEntity(this.pos, 0, this.getUpdateTag());
    }

    @Override
    public void onDataPacket(net.minecraft.network.NetworkManager net, net.minecraft.network.play.server.SPacketUpdateTileEntity pkt) {
        this.readFromNBT(pkt.getNbtCompound());
    }

    @Override
    public AxisAlignedBB getRenderBoundingBox() {
        return TileEntity.INFINITE_EXTENT_AABB;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public double getMaxRenderDistanceSquared() {
        return 65536.0D;
    }
}
