package cn.zimzaza4.slimefunzt.util;

import java.lang.reflect.Method;

import org.bukkit.entity.HumanEntity;
import org.bukkit.event.inventory.InventoryEvent;
import org.bukkit.inventory.Inventory;

import javax.annotation.Nullable;

/**
 * InventoryView 跨版本反射封装。
 * InventoryView 在 1.21 由类改为接口：编译期对它产生的 invokevirtual 方法引用，
 * 在另一侧版本的运行时里会抛 IncompatibleClassChangeError。因此所有对 view 的方法调用
 * （以及 event.getView() 本身）必须走反射，禁止在业务代码里直接持有 InventoryView 引用。
 */
public final class InventoryViewCompat {

    private InventoryViewCompat() {
    }

    @Nullable
    public static Object getView(InventoryEvent event) {
        try {
            Method m = InventoryEvent.class.getMethod("getView");
            return m.invoke(event);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    @Nullable
    public static Inventory getTopInventory(Object view) {
        return invokeInventory(view, "getTopInventory");
    }

    @Nullable
    public static Inventory getBottomInventory(Object view) {
        return invokeInventory(view, "getBottomInventory");
    }

    @Nullable
    public static HumanEntity getPlayer(Object view) {
        try {
            Method m = view.getClass().getMethod("getPlayer");
            Object result = m.invoke(view);
            return (HumanEntity) result;
        } catch (ReflectiveOperationException | ClassCastException e) {
            return null;
        }
    }

    @Nullable
    private static Inventory invokeInventory(Object view, String methodName) {
        try {
            Method m = view.getClass().getMethod(methodName);
            Object result = m.invoke(view);
            return (Inventory) result;
        } catch (ReflectiveOperationException | ClassCastException e) {
            return null;
        }
    }
}
