package com.hbm.inventory.control_panel.nodes;

import java.util.Map;

import com.hbm.inventory.control_panel.Control;
import com.hbm.inventory.control_panel.DataValue;
import com.hbm.inventory.control_panel.DataValueFloat;
import com.hbm.inventory.control_panel.IControllable;
import com.hbm.inventory.control_panel.NodeConnection;
import com.hbm.inventory.control_panel.NodeDropdown;
import com.hbm.inventory.control_panel.NodeSystem;
import com.hbm.inventory.control_panel.NodeType;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;

public class NodeQueryBlock extends Node {

    private static final DataValueFloat ZERO = new DataValueFloat(0);

    public Control ctrl;

    public String blockPos = "";
    public String dataName = "";
    public NodeDropdown dataSelector;
    private BlockPos cachedPos = null;

    public NodeQueryBlock(float x, float y, Control ctrl) {
        super(x, y);
        this.ctrl = ctrl;
        this.evalCache = new DataValue[1];

        this.outputs.add(new NodeConnection("Output", this, outputs.size(), false, DataValue.DataType.GENERIC, ZERO));

        NodeDropdown blockPosSelector = new NodeDropdown(this, otherElements.size(), s -> {
            setBlockPos(s);
            dataName = "";
            setDataSelector();
            return null;
        }, () -> blockPos);
        this.otherElements.add(blockPosSelector);
        if (ctrl != null) {
            for (BlockPos pos : ctrl.connectedSet) {
                blockPosSelector.list.addItems(pos.getX() + ", " + pos.getY() + ", " + pos.getZ());
            }
        }

        dataSelector = new NodeDropdown(this, otherElements.size(), s -> {
            dataName = s;
            cacheValid = false;
            this.outputs.get(0).type = evaluate(0).getType();
            return null;
        }, () -> dataName);
        setDataSelector();
        this.otherElements.add(dataSelector);

        dataName = "";
        recalcSize();
    }

    private void setBlockPos(String pos) {
        this.blockPos = pos != null ? pos : "";
        this.cachedPos = parsePos(this.blockPos);
        this.cacheValid = false;
    }

    private static BlockPos parsePos(String pos) {
        if (pos == null || pos.isEmpty()) {
            return null;
        }
        String[] coords = pos.split(", ");
        if (coords.length != 3) {
            return null;
        }
        try {
            return new BlockPos(Integer.parseInt(coords[0].trim()), Integer.parseInt(coords[1].trim()), Integer.parseInt(coords[2].trim()));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void setDataSelector() {
        dataSelector.list.itemNames.clear();
        if (ctrl != null && cachedPos != null) {
            TileEntity tile = ctrl.panel.parent.getControlWorld().getTileEntity(cachedPos);
            if (tile instanceof IControllable) {
                IControllable te = (IControllable) tile;
                for (String key : te.getQueryData().keySet()) {
                    dataSelector.list.addItems(key);
                }
            }
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag, NodeSystem sys) {
        tag.setString("nodeType", "queryBlock");
        tag.setInteger("controlIdx", sys.parent.panel.controls.indexOf(sys.parent));
        tag.setString("blockPos", blockPos);
        tag.setString("dataName", dataName);

        return super.writeToNBT(tag, sys);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag, NodeSystem sys) {
        setBlockPos(tag.getString("blockPos"));
        dataName = tag.getString("dataName");
        super.readFromNBT(tag, sys);
    }

    @Override
    public DataValue evaluate(int inx) {
        if (cacheValid) {
            return evalCache[0];
        }
        cacheValid = true;

        if (ctrl != null && cachedPos != null && dataName != null && !dataName.isEmpty()) {
            TileEntity tile = ctrl.panel.parent.getControlWorld().getTileEntity(cachedPos);
            if (tile instanceof IControllable) {
                Map<String, DataValue> queryData = ((IControllable) tile).getQueryData();
                DataValue val = queryData.get(dataName);
                if (val != null) {
                    return evalCache[0] = val;
                }
            }
        }
        return evalCache[0] = ZERO;
    }

    public NodeQueryBlock setData(String blockPos) {
        setBlockPos(blockPos);
        return this;
    }

    @Override
    public NodeType getType() {
        return NodeType.INPUT;
    }

    @Override
    public String getDisplayName() {
        return "Query Block";
    }
}
