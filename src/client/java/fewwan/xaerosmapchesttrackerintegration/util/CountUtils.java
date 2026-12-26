package fewwan.xaerosmapchesttrackerintegration.util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

import java.util.List;

public class CountUtils {

    public static int countItemsOf(List<ItemStack> items, Item searchItem) {
        return items.stream()
                .mapToInt(stack -> countItemInStack(stack, searchItem))
                .sum();
    }

    private static int countItemInStack(ItemStack stack, Item searchItem) {
        int count = 0;

        if (stack.getItem() == searchItem) {
            count += stack.getCount();
        }

        ItemContainerContents containerComponent = stack.get(DataComponents.CONTAINER);
        if (containerComponent != null) {
            count += countItemsInContainer(containerComponent, searchItem) * stack.getCount();
        }

        return count;
    }

    private static int countItemsInContainer(ItemContainerContents container, Item searchItem) {
        return container.nonEmptyItemCopyStream()
                .mapToInt(stack -> countItemInStack(stack, searchItem))
                .sum();
    }
}
