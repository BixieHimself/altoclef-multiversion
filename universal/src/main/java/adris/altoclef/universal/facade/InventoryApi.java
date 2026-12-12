package adris.altoclef.universal.facade;

import adris.altoclef.universal.facade.FacadeTypes.ContainerView;
import adris.altoclef.universal.facade.FacadeTypes.ItemRef;
import adris.altoclef.universal.facade.FacadeTypes.SlotRef;

/**
 * 游戏侧门面：背包与已打开容器的读写意图。
 *
 * 核心要什么：StorageHelper 的 94 处 getItemStackInSlot、59 处 cursor、35 处 getGarbageSlot、
 * 25 处 closeScreen，以及 isChestOpen/isFurnaceOpen/isBigCraftingOpen、swapSlotWithHotbar、
 * getArmorStack、itemTargetsMetInventory、calculateInventoryFoodScore/fuelCount。
 * 门面只提供「快照 + 原子意图」；具体的 SlotActionType/ClickType 与 ScreenHandler 同步
 * （SlotClickMixin 的回执等待）留在分片，核心不感知 1.21 与 26.x 的屏幕基类差异。
 *
 * 约定：slot 索引一律是「容器快照里的 index」（即 ContainerView.slots().index()），
 * 分片负责与 MC 的 slotId 互转；hotbar 恒为 0-8，armor/offhand 用 SlotRef 的标志位区分。
 */
public interface InventoryApi {

    /** 核心要：玩家 36 格 + armor + offhand 的快照，等价 PlayerInventory 遍历。 */
    ContainerView playerInventory();

    /** 核心要：当前打开的容器快照（无容器时 screenId 为 "none"），供 StorageHelper 判定箱/炉/工作台。 */
    ContainerView openContainer();

    /** 核心要：是否开着某类容器，screenKind 取 chest/furnace/blast_furnace/smoker/crafting/player。 */
    boolean isOpen(String screenKind);

    /** 核心要：某格内容（StorageHelper.getItemStackInSlot），空返回 ItemRef 的 count=0 项。 */
    ItemRef stackInSlot(int slot);

    /** 核心要：光标持物（getItemStackInCursorSlot）。 */
    ItemRef cursorStack();

    /** 核心要：把 slot 与热bar 某格互换（swapSlotWithHotbar），分片等待服务端回执后返回。 */
    boolean swapWithHotbar(int slot, int hotbarSlot);

    /** 核心要：把 slot 的东西丢到光标再放下（拾取/搬运），返回是否成功完成整轮点击。 */
    boolean pickUpAll(int slot);

    boolean placeAllFromCursor(int slot);

    /** 核心要：从 slot 取一个（拆分堆叠），用于「只拿一个」的配方备料。 */
    boolean pickUpOne(int slot);

    /** 核心要：关闭当前屏幕（closeScreen），等价 client.setScreen(null)。 */
    void closeContainer();

    /** 核心要：找可当垃圾用的槽位（-1 表示没有），等价 getGarbageSlot。 */
    int garbageSlot();

    /** 核心要：统计背包中某物品总数（itemTargetsMetInventory / 建造材料计数）。 */
    int countItem(ItemRef item);

    /** 核心要：判断背包是否满足一组需求（忽略 NBT 或严格比对由 strict 决定）。 */
    boolean hasItems(java.util.List<ItemRef> required, boolean strict);

    /** 核心要：护甲是否已穿某部位，slot 取 head/chest/legs/feet。 */
    boolean isArmorEquipped(String slot, ItemRef expected);

    /** 核心要：把某 hotbar 槽的东西装备到对应护甲位（PreEquipItemChain）。 */
    boolean equipArmor(int hotbarSlot);

    /** 核心要：把某物品移到指定 hotbar 槽（含从容器里拿），返回是否到位。 */
    boolean moveToHotbar(ItemRef item, int hotbarSlot);

    /** 核心要：炉类进度与燃料（getFurnaceCookPercent/getSmokerFuel 等），无炉时返回 0。 */
    float cookProgress(String screenKind);

    ItemRef furnaceFuel(String screenKind);
}
