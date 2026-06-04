package net.ctfm.massandreltoabs.misc;

import net.minecraft.network.chat.Component;

import java.util.List;

public class ToolTipGenerator {
    public static String space= "item.massandreltoabs.";
    public static void addHoverTextBase(List<Component> list, boolean isShiftDown, String itemName){
        String toolTipBase = space+itemName+".tooltip_base";
        list.add(Component.translatable(toolTipBase));
    }
    public static void addHoverTextShift(List<Component> list, boolean isShiftDown, String itemName){
        String toolTipShiftConstant = space+itemName+".tooltip_constant_shift";
        String toolTipShiftHide = isShiftDown ? space+itemName+".tooltip_display_shift" : space+"*.tooltip_hide_shift";
        list.add(Component.translatable(toolTipShiftConstant));
        list.add(Component.translatable(toolTipShiftHide));
    }
}
